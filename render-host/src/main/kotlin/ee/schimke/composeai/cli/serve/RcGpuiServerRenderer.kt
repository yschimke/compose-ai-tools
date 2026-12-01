/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ee.schimke.composeai.cli.serve

import ee.schimke.composeai.daemon.protocol.RemoteNamedValue
import java.io.File
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.time.Duration
import java.util.Properties
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

/**
 * Renders a captured Remote Compose document to PNG with the Rust GPUI player —
 * yschimke/rc-players' `rc-gpui-render` — for the serve viewer's `rust-gpui` chip.
 *
 * `rc-gpui-render` speaks `rc-render-jvm`'s contract in both modes, so this reuses
 * [RcJvmWorkerPool] (pointed at `rc-gpui-render --worker`) and the same one-shot flags. PNG only:
 * GPUI renders to a GPU raster surface (Vulkan / Lavapipe on Linux, Metal on macOS).
 *
 * The binary is found, in order:
 * 1. [SYS_PROP_BINARY] / [ENV_BINARY] — an explicit path, e.g. a local `cargo build`;
 * 2. `rc-gpui-render` on `PATH`;
 * 3. the cached release asset, `<cache>/composeai/rc-gpui-render/<version>/<asset>/bin/…`;
 * 4. otherwise downloaded on first render from the rc-players GitHub Release for [version] — the
 *    `rcplayers` version this module was built against — and verified against its `.sha256`.
 *    [SYS_PROP_DOWNLOAD]`=off` disables this.
 *
 * Supported on Linux (`x86_64`, `arm64`) and macOS (`arm64`). On headless Linux hosts without
 * `VK_ICD_FILENAMES` set, this automatically falls back to Mesa Lavapipe
 * (`/usr/share/vulkan/icd.d/lvp_icd*.json`) when present so `preview.coo.ee` and CI runners draw
 * with zero GPU hardware.
 */
// Public because `:server` call sites live in another module; not a widened API by intent.
public object RcGpuiServerRenderer {

  public const val LANE: String = "rust-gpui"
  public const val SYS_PROP_BINARY: String = "composeai.rcgpui.binary"
  public const val ENV_BINARY: String = "COMPOSEAI_RC_GPUI_RENDER"
  public const val SYS_PROP_DOWNLOAD: String = "composeai.rcgpui.download"
  public const val SYS_PROP_VERSION: String = "composeai.rcgpui.version"
  public const val SYS_PROP_RELEASE_BASE_URL: String = "composeai.rcgpui.releaseBaseUrl"
  /**
   * Where downloaded assets are kept; defaults to `$XDG_CACHE_HOME` or `~/.cache`, + `composeai`.
   */
  public const val SYS_PROP_CACHE_DIR: String = "composeai.rcgpui.cacheDir"

  private const val EXECUTABLE = "rc-gpui-render"
  private const val DEFAULT_RELEASE_BASE_URL =
    "https://github.com/yschimke/rc-players/releases/download"

  private const val RENDER_TIMEOUT_SECONDS = 60L
  private const val DOWNLOAD_TIMEOUT_SECONDS = 120L
  private const val DRAIN_FLUSH_MILLIS = 1000L

  private val LINUX_LAVAPIPE_ICDS =
    listOf(
      "/usr/share/vulkan/icd.d/lvp_icd.json",
      "/usr/share/vulkan/icd.d/lvp_icd.x86_64.json",
      "/usr/share/vulkan/icd.d/lvp_icd.aarch64.json",
    )

  @Volatile private var downloadFailure: String? = null
  @Volatile private var poolInstance: RcJvmWorkerPool? = null
  @Volatile private var poolBinary: File? = null

  /** The rc-players version whose asset this downloads: [SYS_PROP_VERSION], else the build's. */
  public fun version(): String =
    System.getProperty(SYS_PROP_VERSION)?.takeIf { it.isNotBlank() } ?: BUILT_AGAINST_VERSION

  private val BUILT_AGAINST_VERSION: String by lazy {
    Properties()
      .apply {
        RcGpuiServerRenderer::class.java.getResourceAsStream("rc-gpui-render.properties")?.use {
          load(it)
        }
      }
      .getProperty("version")
      .orEmpty()
  }

  /**
   * Release asset stem for the current host (`rc-gpui-render-<os>-<arch>`), or null on unsupported
   * platforms.
   */
  public fun assetName(): String? {
    val os = System.getProperty("os.name").orEmpty().lowercase()
    val arch = System.getProperty("os.arch").orEmpty().lowercase()
    return when {
      os.contains("linux") && (arch == "amd64" || arch == "x86_64") -> "rc-gpui-render-linux-x86_64"
      os.contains("linux") && (arch == "aarch64" || arch == "arm64") -> "rc-gpui-render-linux-arm64"
      os.contains("mac") && (arch == "aarch64" || arch == "arm64") -> "rc-gpui-render-macos-arm64"
      else -> null
    }
  }

  /** True on hosts with a prebuilt `rc-gpui-render` asset: Linux (x86_64/arm64) and macOS arm64. */
  public fun isSupportedHost(): Boolean = assetName() != null

  /**
   * True when a render can be attempted: a binary is already here, or this host can fetch one.
   * Cheap — it never downloads.
   */
  public fun isAvailable(): Boolean = isSupportedHost() && (locateLocal() != null || canDownload())

  /** Why [isAvailable] is false, for a 503 body. */
  public fun unavailableReason(): String =
    when {
      !isSupportedHost() ->
        "the rust-gpui lane needs Linux (x86_64/arm64) or macOS on Apple silicon (this host is " +
          "${System.getProperty("os.name")} ${System.getProperty("os.arch")})"
      downloadFailure != null -> "rc-gpui-render is unavailable: $downloadFailure"
      else ->
        "rc-gpui-render not found: set -D$SYS_PROP_BINARY or $ENV_BINARY, put it on PATH, " +
          "or allow the download (-D$SYS_PROP_DOWNLOAD)"
    }

  /**
   * Render [docBytes] at [spec]'s size and density with [seeds] applied, light or dark per [theme].
   * Results reuse [RcJvmServerRenderer.RenderResult] so `:server` handles all subprocess lanes with
   * one `when`.
   */
  public fun render(
    docBytes: ByteArray,
    spec: RcJvmRenderSpec,
    seeds: Map<String, RemoteNamedValue> = emptyMap(),
    theme: RcJvmServerRenderer.RenderTheme = RcJvmServerRenderer.RenderTheme.LIGHT,
  ): RcJvmServerRenderer.RenderResult {
    if (!isSupportedHost()) return RcJvmServerRenderer.RenderResult.Unavailable(unavailableReason())
    val binary =
      try {
        resolveBinary()
      } catch (e: IOException) {
        return RcJvmServerRenderer.RenderResult.Unavailable(
          "rc-gpui-render is unavailable: ${e.message}",
        )
      } ?: return RcJvmServerRenderer.RenderResult.Unavailable(unavailableReason())

    val seedLines = RcJvmServerRenderer.seedLines(seeds)
    val startNanos = System.nanoTime()
    fun secondsLeft(): Long =
      RENDER_TIMEOUT_SECONDS - (System.nanoTime() - startNanos) / 1_000_000_000L

    // The frame has no font-scale field, so scaled text takes the one-shot path, as for cmp-jvm.
    if (!spec.scalesText) {
      pool(binary)?.let { pool ->
        when (
          val pooled =
            pool.render(
              docBytes,
              spec,
              seedLines.joinToString("\n"),
              RcJvmServerRenderer.Format.PNG,
              theme,
              secondsLeft(),
            )
        ) {
          is RcJvmWorkerPool.PoolResult.Ok ->
            return RcJvmServerRenderer.RenderResult.Ok(pooled.bytes)
          is RcJvmWorkerPool.PoolResult.Failed ->
            return RcJvmServerRenderer.RenderResult.Failed(pooled.reason)
          is RcJvmWorkerPool.PoolResult.Unusable ->
            if (secondsLeft() <= 1) {
              return RcJvmServerRenderer.RenderResult.Failed(pooled.reason)
            }
        }
      }
    }
    return renderOneShot(binary, docBytes, spec, seedLines, theme, secondsLeft())
  }

  internal fun extraProcessEnv(
    osName: String = System.getProperty("os.name").orEmpty(),
    envLookup: (String) -> String? = System::getenv,
    icdExists: (String) -> Boolean = { File(it).isFile },
  ): Map<String, String> {
    if (!osName.lowercase().contains("linux")) return emptyMap()
    val forwarded = buildMap {
      envLookup("VK_DRIVER_FILES")?.takeIf { it.isNotBlank() }?.let { put("VK_DRIVER_FILES", it) }
      envLookup("VK_ICD_FILENAMES")?.takeIf { it.isNotBlank() }?.let { put("VK_ICD_FILENAMES", it) }
    }
    if (forwarded.isNotEmpty()) return forwarded
    val icd = LINUX_LAVAPIPE_ICDS.firstOrNull(icdExists) ?: return emptyMap()
    return mapOf("VK_ICD_FILENAMES" to icd)
  }

  private fun renderOneShot(
    binary: File,
    docBytes: ByteArray,
    spec: RcJvmRenderSpec,
    seedLines: List<String>,
    theme: RcJvmServerRenderer.RenderTheme,
    timeoutSeconds: Long,
  ): RcJvmServerRenderer.RenderResult {
    val input = File.createTempFile("rcgpui-in-", ".rc")
    val output = File.createTempFile("rcgpui-out-", ".png")
    val seedsFile =
      seedLines
        .takeIf { it.isNotEmpty() }
        ?.let { lines ->
          File.createTempFile("rcgpui-seeds-", ".txt").also {
            it.writeText(lines.joinToString("\n"))
          }
        }
    try {
      input.writeBytes(docBytes)
      output.delete()
      val command = buildList {
        add(binary.absolutePath)
        addAll(listOf("--input", input.absolutePath, "--output", output.absolutePath))
        addAll(listOf("--width", spec.widthPx.toString(), "--height", spec.heightPx.toString()))
        addAll(listOf("--density", spec.density.toString()))
        addAll(listOf("--fontScale", spec.fontScale.toString()))
        addAll(listOf("--theme", theme.wire))
        if (seedsFile != null) addAll(listOf("--seeds", seedsFile.absolutePath))
      }
      val env = extraProcessEnv()
      val process =
        ProcessBuilder(command)
          .renderChild()
          .apply { env.forEach { (k, v) -> environment()[k] = v } }
          .redirectErrorStream(true)
          .start()
          .also { it.outputStream.close() }
      val log = StringBuilder()
      val drain = Thread {
        process.inputStream.bufferedReader().forEachLine { log.appendLine(it) }
      }
        .apply {
          isDaemon = true
          start()
        }
      if (!process.waitFor(timeoutSeconds.coerceAtLeast(1), TimeUnit.SECONDS)) {
        process.destroyForcibly()
        drain.join(DRAIN_FLUSH_MILLIS)
        return RcJvmServerRenderer.RenderResult.Failed(
          "$LANE render timed out after ${timeoutSeconds}s",
        )
      }
      drain.join(DRAIN_FLUSH_MILLIS)
      if (process.exitValue() != 0 || !output.isFile || output.length() == 0L) {
        val tail = log.toString().trim().lines().lastOrNull()?.take(300).orEmpty()
        return RcJvmServerRenderer.RenderResult.Failed(
          "$LANE render failed (exit ${process.exitValue()})" +
            tail.takeIf { it.isNotEmpty() }?.let { ": $it" }.orEmpty(),
        )
      }
      return RcJvmServerRenderer.RenderResult.Ok(output.readBytes())
    } finally {
      input.delete()
      output.delete()
      seedsFile?.delete()
    }
  }

  private fun pool(binary: File): RcJvmWorkerPool? {
    if (!RcJvmWorkerPool.isEnabled()) return null
    poolInstance
      ?.takeIf { poolBinary == binary }
      ?.let {
        return it
      }
    return synchronized(this) {
      poolInstance?.takeIf { poolBinary == binary }
        ?: RcJvmWorkerPool(
            classpath = emptyList(),
            javaBin = "",
            extraJvmArgs = emptyList(),
            maxWorkers = RcJvmWorkerPool.configuredWorkers(),
            maxRendersPerWorker = RcJvmWorkerPool.configuredMaxRenders(),
            maxWorkerAgeMillis = RcJvmWorkerPool.configuredMaxAgeMillis(),
            renderTimeoutSeconds = RENDER_TIMEOUT_SECONDS,
            workerCommand = listOf(binary.absolutePath, "--worker"),
            lane = LANE,
            workerEnv = extraProcessEnv(),
          )
          .also { created ->
            poolInstance?.close()
            poolInstance = created
            poolBinary = binary
            Runtime.getRuntime()
              .addShutdownHook(Thread({ created.close() }, "rcgpui-pool-shutdown"))
          }
    }
  }

  /** Releases every pooled worker. Exposed for tests and for an explicit serve shutdown. */
  public fun shutdownPool() {
    synchronized(this) {
      poolInstance?.close()
      poolInstance = null
      poolBinary = null
    }
  }

  /** [shutdownPool], and forget a remembered download failure. */
  internal fun resetForTests() {
    shutdownPool()
    downloadFailure = null
  }

  /** An explicit binary, one on `PATH`, or a cached asset; never downloads. */
  internal fun locateLocal(): File? {
    val explicit =
      System.getProperty(SYS_PROP_BINARY)?.takeIf { it.isNotBlank() }
        ?: System.getenv(ENV_BINARY)?.takeIf { it.isNotBlank() }
    if (explicit != null) return File(explicit).takeIf { it.canExecute() }
    System.getenv("PATH")
      ?.split(File.pathSeparator)
      ?.map { File(it, EXECUTABLE) }
      ?.firstOrNull { it.isFile && it.canExecute() }
      ?.let {
        return it
      }
    return cachedBinary()?.takeIf { it.canExecute() }
  }

  private fun canDownload(): Boolean =
    !System.getProperty(SYS_PROP_DOWNLOAD).equals("off", ignoreCase = true) &&
      version().isNotEmpty() &&
      downloadFailure == null &&
      (System.getProperty(SYS_PROP_BINARY) ?: System.getenv(ENV_BINARY)).isNullOrBlank()

  private fun cacheRoot(): File? {
    System.getProperty(SYS_PROP_CACHE_DIR)
      ?.takeIf { it.isNotBlank() }
      ?.let {
        return File(it)
      }
    val xdg = System.getenv("XDG_CACHE_HOME")?.takeIf { it.isNotBlank() }
    val base = xdg?.let(::File) ?: System.getProperty("user.home")?.let { File(it, ".cache") }
    return base?.let { File(it, "composeai/rc-gpui-render") }
  }

  private fun cachedBinary(): File? {
    val v = version().takeIf { it.isNotEmpty() } ?: return null
    val asset = assetName() ?: return null
    return cacheRoot()?.let { File(it, "$v/$asset/bin/$EXECUTABLE") }
  }

  private fun resolveBinary(): File? {
    locateLocal()?.let {
      return it
    }
    if (!canDownload()) return null
    return synchronized(this) {
      locateLocal()
        ?: try {
          download()
        } catch (e: IOException) {
          downloadFailure = e.message ?: e.toString()
          throw e
        }
    }
  }

  /**
   * Fetch, verify and unpack [version]'s asset into the cache. Unpacked beside its destination and
   * renamed into place, so a crash mid-download never leaves a half-written binary that
   * [locateLocal] would then trust.
   */
  private fun download(): File {
    val v = version()
    val asset = assetName() ?: throw IOException(unavailableReason())
    val target = cachedBinary() ?: throw IOException("no cache directory (HOME unset)")
    val versionDir = target.parentFile.parentFile.parentFile
    val base =
      (System.getProperty(SYS_PROP_RELEASE_BASE_URL)?.takeIf { it.isNotBlank() }
          ?: DEFAULT_RELEASE_BASE_URL)
        .trimEnd('/')
    val url = "$base/v$v/$asset.zip"
    val client =
      HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(30))
        .build()

    fun fetch(from: String): ByteArray {
      val response =
        try {
          client.send(
            HttpRequest.newBuilder(URI.create(from))
              .timeout(Duration.ofSeconds(DOWNLOAD_TIMEOUT_SECONDS))
              .GET()
              .build(),
            HttpResponse.BodyHandlers.ofByteArray(),
          )
        } catch (e: InterruptedException) {
          Thread.currentThread().interrupt()
          throw IOException("download of $from interrupted", e)
        }
      if (response.statusCode() != 200) {
        throw IOException(
          "could not download $from (HTTP ${response.statusCode()}); rc-players $v may predate " +
            "rc-gpui-render — set -D$SYS_PROP_VERSION to a release that ships $asset.zip",
        )
      }
      return response.body()
    }

    val zip = fetch(url)
    val expected =
      String(fetch("$url.sha256"), Charsets.UTF_8).trim().split(Regex("\\s+")).firstOrNull()
    val actual =
      MessageDigest.getInstance("SHA-256").digest(zip).joinToString("") { "%02x".format(it) }
    if (expected == null || !expected.equals(actual, ignoreCase = true)) {
      throw IOException("$asset.zip checksum mismatch (expected $expected, got $actual)")
    }

    versionDir.mkdirs()
    val staging = Files.createTempDirectory(versionDir.toPath(), ".download-").toFile()
    try {
      unzip(zip, staging, asset)
      val staged = File(staging, "$asset/bin/$EXECUTABLE")
      if (!staged.isFile) throw IOException("$asset.zip has no $asset/bin/$EXECUTABLE")
      staged.setExecutable(true)
      val destination = File(versionDir, asset)
      destination.deleteRecursively()
      Files.move(
        File(staging, asset).toPath(),
        destination.toPath(),
        StandardCopyOption.ATOMIC_MOVE,
      )
    } finally {
      staging.deleteRecursively()
    }
    if (!target.canExecute()) throw IOException("unpacked $target is not executable")
    return target
  }

  private fun unzip(bytes: ByteArray, into: File, asset: String) {
    val root = into.canonicalFile
    ZipInputStream(bytes.inputStream()).use { zip ->
      while (true) {
        val entry = zip.nextEntry ?: break
        val out = File(root, entry.name).canonicalFile
        if (!out.toPath().startsWith(root.toPath())) {
          throw IOException("$asset.zip entry escapes the archive: ${entry.name}")
        }
        if (entry.isDirectory) {
          out.mkdirs()
        } else {
          out.parentFile.mkdirs()
          out.outputStream().use { zip.copyTo(it) }
        }
      }
    }
  }
}
