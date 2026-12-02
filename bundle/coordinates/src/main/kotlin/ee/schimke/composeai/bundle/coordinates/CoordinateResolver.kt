package ee.schimke.composeai.bundle.coordinates

import ee.schimke.composeai.bundle.BundleReader
import ee.schimke.composeai.io.SystemFileSystem
import ee.schimke.composeai.io.composeAiCacheDir
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.jvm.javaio.copyTo
import java.io.File
import kotlinx.coroutines.runBlocking
import okio.ByteString.Companion.encodeUtf8
import okio.FileSystem
import okio.HashingSink
import okio.Path.Companion.toPath
import okio.blackholeSink
import okio.buffer
import okio.openZip

/**
 * Resolves a bundle's detached `maven` coordinates (#1632) into local jar files for a player's
 * classpath.
 *
 * Searches local repositories first (`~/.m2/repository`, the Gradle `modules-2` cache, and
 * [downloadCacheDir]), then, when [networkEnabled], [remoteRepositories]. Downloads are cached in
 * Maven layout under a per-sha256 bucket so two builds of one `-SNAPSHOT` never overwrite each
 * other.
 *
 * By default a v4 `sha256` mismatch is a loud warning, not an error: an almost-compatible jar beats
 * no preview. With [requireVerified] (the server's live lane, which EXECUTES the jars) a mismatch
 * or a coordinate with no recorded hash resolves to no file instead, so a repository a bundle names
 * cannot substitute bytes: the hash pins them. Nothing here throws on a miss; it warns and returns
 * null. Transient failures (429, 5xx, dropped connections) are retried with backoff, and the
 * warning names what the network answered.
 */
public class CoordinateResolver(
  private val repositoryRoots: List<File> = defaultRepositoryRoots(),
  private val warn: (String) -> Unit = { System.err.println("compose-preview: $it") },
  private val networkEnabled: Boolean = defaultNetworkEnabled(),
  private val remoteRepositories: List<String> = DEFAULT_REMOTE_REPOSITORIES,
  private val downloadCacheDir: File = defaultDownloadCacheDir(),
  private val fileSystem: FileSystem = SystemFileSystem,
  /**
   * Use only bytes whose sha256 matches the coordinate's recorded hash. A coordinate without one,
   * or whose only copies mismatch, resolves to `file = null` (a mismatch also sets `mismatch`).
   */
  private val requireVerified: Boolean = false,
) {

  /**
   * The pre-[requireVerified] constructor, kept for binary compatibility. Its defaults are the
   * primary constructor's so Kotlin also keeps the old synthetic default-argument bridge
   * (`…FileSystem, int, DefaultConstructorMarker`) that callers omitting arguments compiled to.
   */
  @Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
  public constructor(
    repositoryRoots: List<File> = defaultRepositoryRoots(),
    warn: (String) -> Unit = { System.err.println("compose-preview: $it") },
    networkEnabled: Boolean = defaultNetworkEnabled(),
    remoteRepositories: List<String> = DEFAULT_REMOTE_REPOSITORIES,
    downloadCacheDir: File = defaultDownloadCacheDir(),
    fileSystem: FileSystem = SystemFileSystem,
  ) : this(
    repositoryRoots,
    warn,
    networkEnabled,
    remoteRepositories,
    downloadCacheDir,
    fileSystem,
    requireVerified = false,
  )

  /** How a retry waits; replaced in tests. */
  internal var sleeper: (Long) -> Unit = { Thread.sleep(it) }

  /** Outcome of resolving one coordinate. [file] is null when nothing was found or downloaded. */
  public data class Resolution(
    val coordinate: BundleReader.ClasspathEntry.Maven,
    val file: File?,
    val verified: Boolean,
    val mismatch: Boolean,
    /** True when [file] came from a remote repository rather than a pre-existing local one. */
    val downloaded: Boolean = false,
  )

  /** Resolve [coords] to jars, one [Resolution] per input in order, warning on misses. */
  public fun resolveAll(coords: List<BundleReader.ClasspathEntry.Maven>): List<Resolution> =
    coords.map {
      resolve(it)
    }

  public fun resolve(coord: BundleReader.ClasspathEntry.Maven): Resolution {
    val candidates = locate(coord)
    val expected = coord.sha256

    // A local copy whose bytes match the recorded hash is the ideal outcome — done.
    if (expected != null) {
      candidates
        .firstOrNull { sha256Hex(it).equals(expected, ignoreCase = true) }
        ?.let {
          return Resolution(coord, file = it, verified = true, mismatch = false)
        }
    } else if (requireVerified) {
      warn(
        "refusing ${coord.group}:${coord.artifact}:${coord.version}: the bundle records no sha256 " +
          "for it, and this resolver only uses verified bytes.",
      )
      return Resolution(coord, file = null, verified = false, mismatch = false)
    } else if (candidates.isNotEmpty()) {
      // No hash to disambiguate with — first local candidate, unverifiable.
      return Resolution(coord, file = candidates.first(), verified = false, mismatch = false)
    }

    // Nothing local matched: try the network before settling, unless an earlier complete search
    // already proved no repository serves these bytes (see [noMatchMarker]).
    val fetchFailures = mutableListOf<FetchFailure>()
    val marker = noMatchMarker(coord)
    // Strict only: the marker says verified bytes are unavailable, not that a lenient resolver
    // (which takes mismatched bytes with a warning) has nothing to download.
    val knownMiss = requireVerified && marker != null && isRegularFile(marker)
    if (knownMiss) {
      warn(
        "not searching remote repositories for ${coord.group}:${coord.artifact}:" +
          "${coord.version}: an earlier search found no copy matching the bundle's $expected.",
      )
    }
    if (networkEnabled && !knownMiss) {
      // Strict: a repository serving other bytes is skipped, not the end of the search; a later
      // repository may hold the recorded build (two builds of one -SNAPSHOT, say).
      var rejectedDownload = false
      val accept: (File) -> Boolean =
        if (requireVerified && expected != null) {
          { file ->
            sha256Hex(file).equals(expected, ignoreCase = true).also {
              if (!it) {
                rejectedDownload = true
                warn(
                  "skipping a copy of ${coord.group}:${coord.artifact}:${coord.version} " +
                    "(${sha256Hex(file)}) that does not match the bundle's $expected",
                )
              }
            }
          }
        } else {
          { true }
        }
      val fetched = download(coord, fetchFailures, accept)
      // A platform-classified artifact (JavaFX's `-linux`, LWJGL's `-natives-linux`): the bundle
      // records no classifier, only the bytes' hash, so the plain artifact is another file. Only
      // bytes matching that hash are taken, so probing names can never pick the wrong one. Probed
      // only when a repository served the plain artifact and its bytes differed: an artifact
      // nobody serves, or a repository throttling us, is not one to send twenty more requests.
      val servedOtherBytes =
        rejectedDownload || (fetched != null && !sha256Hex(fetched).equals(expected, true))
      if (expected != null && servedOtherBytes) {
        val probeFailures = mutableListOf<FetchFailure>()
        (downloadClassified(coord, expected, probeFailures)
            ?: downloadModuleVariant(coord, expected, probeFailures))
          ?.let {
            return Resolution(
              coord,
              file = it,
              verified = true,
              mismatch = false,
              downloaded = true,
            )
          }
        // A complete answer: a repository served other bytes, and no classifier or module variant
        // matched either. Without a transient failure that is final for a release, so record it
        // and skip the whole search next time (a Bazel jar transformed under its coordinate, say).
        // Strict only: there [download] rejects mismatched bytes and so tries every repository
        // and file name, where a lenient one stops at the first artifact served.
        if (
          requireVerified &&
            fetched == null &&
            marker != null &&
            (fetchFailures + probeFailures).none { it.transient }
        ) {
          writeNoMatchMarker(marker)
        }
      }
      if (fetched == null && rejectedDownload) {
        if (candidates.isEmpty()) {
          warn(
            "refusing ${coord.group}:${coord.artifact}:${coord.version}: no repository serves " +
              "bytes matching the bundle's $expected.",
          )
          return Resolution(coord, file = null, verified = false, mismatch = true)
        }
      }
      if (fetched != null) {
        if (expected == null || sha256Hex(fetched).equals(expected, ignoreCase = true)) {
          return Resolution(
            coord,
            file = fetched,
            verified = expected != null,
            mismatch = false,
            downloaded = true,
          )
        }
        if (requireVerified) {
          warn(
            "refusing ${coord.group}:${coord.artifact}:${coord.version}: the downloaded copy " +
              "(${sha256Hex(fetched)}) does not match the bundle's $expected.",
          )
          return Resolution(coord, file = null, verified = false, mismatch = true)
        }
        // Mismatched download: warn but keep it.
        warn(
          "hash mismatch for ${coord.group}:${coord.artifact}:${coord.version} — downloaded copy " +
            "(${sha256Hex(fetched)}) does not match the bundle's $expected. Rendering with it anyway.",
        )
        return Resolution(
          coord,
          file = fetched,
          verified = false,
          mismatch = true,
          downloaded = true,
        )
      }
    }

    // A recorded miss is the same answer the search that recorded it gave: a mismatch.
    if (knownMiss && candidates.isEmpty()) {
      warn(
        "refusing ${coord.group}:${coord.artifact}:${coord.version}: no repository serves " +
          "bytes matching the bundle's $expected.",
      )
      return Resolution(coord, file = null, verified = false, mismatch = true)
    }

    // Nothing usable from the network. Fall back to a local mismatch if we have one, else give up.
    if (candidates.isNotEmpty() && requireVerified) {
      warn(
        "refusing ${coord.group}:${coord.artifact}:${coord.version}: no local or remote copy " +
          "matches the bundle's $expected.",
      )
      return Resolution(coord, file = null, verified = false, mismatch = true)
    }
    if (candidates.isNotEmpty()) {
      val fallback = candidates.first()
      warn(
        "hash mismatch for ${coord.group}:${coord.artifact}:${coord.version} — bundle expected " +
          "$expected but no local or remote copy matched (using ${fallback.name}, " +
          "${sha256Hex(fallback)}). Rendering with the local copy anyway; the preview may differ " +
          "slightly from the original.",
      )
      return Resolution(coord, file = fallback, verified = false, mismatch = true)
    }
    warn(
      "could not resolve ${coord.group}:${coord.artifact}:${coord.version} from any local " +
        "repository${if (networkEnabled) " or remote repository" else ""}" +
        describeFetchFailures(fetchFailures) +
        "; the preview may fail to render if it needs this dependency. Re-pack with " +
        "--embed-deps for an offline bundle.",
    )
    return Resolution(coord, file = null, verified = false, mismatch = false)
  }

  /**
   * All candidate jars for [coord] across [repositoryRoots] and [downloadCacheDir], in search
   * order. May hold several; [resolve] picks by hash.
   */
  private fun locate(coord: BundleReader.ClasspathEntry.Maven): List<File> {
    val found = mutableListOf<File>()
    // The download cache is searched too, so earlier downloads resolve offline.
    for (root in repositoryRoots + downloadCacheDir) {
      if (!isDirectory(root)) continue
      // Recorded type first, then `.aar` (see [candidateFileNames]).
      for (fileName in candidateFileNames(coord)) {
        // Maven layout: <root>/<group as path>/<artifact>/<version>/<artifact>-<version>.<ext>
        val mavenVersionDir =
          File(root, "${coord.group.replace('.', '/')}/${coord.artifact}/${coord.version}")
        val mavenPath = File(mavenVersionDir, fileName)
        if (isRegularFile(mavenPath)) found += mavenPath
        // [download]'s per-sha256 buckets, one level deeper.
        found += subdirectoryHits(mavenVersionDir, fileName)
        // Gradle modules-2: <root>/<group>/<artifact>/<version>/<sha1>/<fileName>.
        found +=
          subdirectoryHits(
            File(root, "${coord.group}/${coord.artifact}/${coord.version}"),
            fileName,
          )
      }
      // Gradle stores a Gradle-module-metadata variant under the variant's own file name
      // (`ui-text.aar` for androidx.compose.ui:ui-text-android), not `<artifact>-<version>`. Last,
      // so an exact name is always preferred; [resolve]'s hash check still picks among them.
      found +=
        gradleVariantHits(coord, File(root, "${coord.group}/${coord.artifact}/${coord.version}"))
      // A platform-classified copy [downloadClassified] cached in its sha256 bucket. Only one
      // whose bytes match the recorded hash is a candidate: a classified jar is never the
      // artifact on its own say-so, and never a fallback for an unhashed or mismatched one.
      val expected = coord.sha256
      if (expected != null && !isSnapshot(coord.version)) {
        val mavenVersionDir =
          File(root, "${coord.group.replace('.', '/')}/${coord.artifact}/${coord.version}")
        val extension = coord.type.ifBlank { "jar" }
        found +=
          PLATFORM_CLASSIFIERS.flatMap { classifier ->
              subdirectoryHits(
                mavenVersionDir,
                "${coord.artifact}-${coord.version}-$classifier.$extension",
              )
            }
            .filter { file ->
              materializeAll(file).any { sha256Hex(it).equals(expected, ignoreCase = true) }
            }
        // A Gradle module variant [downloadModuleVariant] cached (guava's `-android` jar), same
        // rule: a candidate only when its bytes match.
        found +=
          fileSystem
            .listOrNull(File(mavenVersionDir, "$expected/variant").path.toPath())
            .orEmpty()
            .map { it.toFile() }
            // An AAR variant (moko's `-debug.aar`) is verified through the jars it carries.
            .filter { file ->
              isRegularFile(file) &&
                materializeAll(file).any { sha256Hex(it).equals(expected, ignoreCase = true) }
            }
      }
    }
    // The bundle's sha256 for an `.aar` is of its extracted `classes.jar`.
    return found.flatMap { materializeAll(it) }
  }

  /**
   * [file]'s metadata, following symlinks: okio reports a symlink itself (neither a regular file
   * nor a directory), and a symlinked jar is how Bazel stages runfiles and sandbox inputs.
   */
  private fun followedMetadata(file: File): okio.FileMetadata? {
    val path = file.path.toPath()
    val metadata = fileSystem.metadataOrNull(path) ?: return null
    if (metadata.symlinkTarget == null) return metadata
    return runCatching { fileSystem.metadataOrNull(fileSystem.canonicalize(path)) }.getOrNull()
  }

  private fun isRegularFile(file: File): Boolean = followedMetadata(file)?.isRegularFile == true

  private fun isDirectory(file: File): Boolean = followedMetadata(file)?.isDirectory == true

  /** Every `<versionDir>/<*>/<fileName>`, one directory level only (never a filesystem walk). */
  private fun subdirectoryHits(versionDir: File, fileName: String): List<File> {
    if (!isDirectory(versionDir)) return emptyList()
    return fileSystem
      .listOrNull(versionDir.path.toPath())
      .orEmpty()
      .map { it.toFile() }
      .filter { isDirectory(it) }
      .mapNotNull { dir -> File(dir, fileName).takeIf { isRegularFile(it) } }
  }

  /**
   * Every `<versionDir>/<sha1>/<name>.<ext>` that [isGradleVariantFileName] accepts: a primary
   * artifact Gradle stored under its variant's file name.
   */
  private fun gradleVariantHits(
    coord: BundleReader.ClasspathEntry.Maven,
    versionDir: File,
  ): List<File> {
    if (!isDirectory(versionDir)) return emptyList()
    return fileSystem
      .listOrNull(versionDir.path.toPath())
      .orEmpty()
      .map { it.toFile() }
      .filter { isDirectory(it) }
      .flatMap { dir -> fileSystem.listOrNull(dir.path.toPath()).orEmpty().map { it.toFile() } }
      .filter { isGradleVariantFileName(coord, it.name) && isRegularFile(it) }
      .sortedBy { it.path }
  }

  /**
   * Download [coord]'s artifact from the first [remoteRepositories] entry that serves it into
   * [downloadCacheDir] and return the cached file, or null on any failure. Only reached when no
   * cached copy matched.
   */
  private fun download(
    coord: BundleReader.ClasspathEntry.Maven,
    failures: MutableList<FetchFailure>,
    accept: (File) -> Boolean = { true },
    fileNames: List<String> = candidateFileNames(coord),
  ): File? {
    val versionDir = "${coord.group.replace('.', '/')}/${coord.artifact}/${coord.version}"
    // Bucketed by the expected sha256 (a per-content partition, not a claim about the file): every
    // build of a snapshot has the same literal file name. Unhashed coordinates stay flat.
    val cacheRel = coord.sha256?.let { "$versionDir/$it" } ?: versionDir
    for (fileName in fileNames) {
      // Cached under the literal name even when a timestamped snapshot was served.
      val dest = File(downloadCacheDir, "$cacheRel/$fileName")
      for (base in remoteRepositories) {
        val remoteName = remoteFileName(base, coord, versionDir, fileName)
        val url = base.trimEnd('/') + "/" + versionDir + "/" + remoteName
        val failure = fetchTo(url, dest)
        if (failure == null) {
          // Every jar an AAR carries, `classes.jar` first: a bundle records each under the AAR's
          // coordinate, so the one whose bytes match the recorded hash is the one asked for.
          val jars = materializeAll(dest)
          val expected = coord.sha256
          val matching = expected?.let { e -> jars.firstOrNull { sha256Hex(it).equals(e, true) } }
          val materialized = matching ?: jars.firstOrNull()
          if (materialized == null || accept(materialized)) return materialized
          // Rejected bytes must not stay in the cache to be found locally next time.
          dest.delete()
          continue
        }
        failures += failure
      }
    }
    return null
  }

  /**
   * [coord]'s artifact under one of the [PLATFORM_CLASSIFIERS] whose bytes hash to [expected], or
   * null. Releases only: a snapshot's classified file names are timestamped per classifier.
   */
  private fun downloadClassified(
    coord: BundleReader.ClasspathEntry.Maven,
    expected: String,
    failures: MutableList<FetchFailure>,
  ): File? {
    if (isSnapshot(coord.version)) return null
    val extension = coord.type.ifBlank { "jar" }
    val names = PLATFORM_CLASSIFIERS.map { "${coord.artifact}-${coord.version}-$it.$extension" }
    // Misses here are expected (most names 404) and say nothing about the plain artifact; they are
    // collected only so a transient one keeps [resolve] from recording a miss.
    return download(coord, failures, { sha256Hex(it).equals(expected, true) }, names)?.also {
      warn(
        "resolved ${coord.group}:${coord.artifact}:${coord.version} as ${it.name}, " +
          "the platform variant matching the bundle's sha256",
      )
    }
  }

  /**
   * The file name [base] serves for [coord]: [fileName] for a release, the timestamped unique
   * snapshot name from `maven-metadata.xml` for a `-SNAPSHOT` (the literal name 404s; #4259
   * / #4265). Falls back to [fileName] on anything unexpected.
   */
  private fun remoteFileName(
    base: String,
    coord: BundleReader.ClasspathEntry.Maven,
    versionDir: String,
    fileName: String,
  ): String {
    if (!isSnapshot(coord.version)) return fileName
    val extension = fileName.substringAfterLast('.', missingDelimiterValue = "")
    val metadata = fetchText(base.trimEnd('/') + "/" + versionDir + "/maven-metadata.xml")
    val timestamped = metadata?.let { snapshotVersion(it, extension) } ?: return fileName
    return "${coord.artifact}-$timestamped.$extension"
  }

  /** GET [url] as text, or null on a non-2xx / transport error. */
  private fun fetchText(url: String): String? =
    try {
      ktorOkHttpClient().use { client ->
        runBlocking {
          client.prepareGet(url).execute { response ->
            if (response.status.isSuccess()) response.bodyAsText() else null
          }
        }
      }
    } catch (_: Exception) {
      null
    }

  /**
   * Extract an `.aar`'s `classes.jar` to the cache and return it; other files pass through. Null
   * for a resource-only `.aar` or an extraction error.
   */
  /**
   * [materialize]'s `classes.jar`, then every jar an AAR carries under `libs/` (emoji2's
   * `libs/repackaged.jar`), each extracted beside it and keyed on the AAR's content. A bundle
   * records each of those jars under the AAR's own coordinate, with that jar's hash. A plain jar is
   * itself.
   */
  private fun materializeAll(file: File): List<File> {
    val classes = materialize(file)
    if (!file.name.endsWith(".aar", ignoreCase = true)) return listOfNotNull(classes)
    val libs =
      try {
        val aar = fileSystem.openZip(file.path.toPath())
        val libsDir = "libs".toPath()
        if (!aar.exists(libsDir)) emptyList()
        else
          aar
            .list(libsDir)
            .filter { it.name.endsWith(".jar") }
            .sortedBy { it.name }
            .mapNotNull { entry ->
              val dest = File(downloadCacheDir, "extracted/${sha256Hex(file)}/libs/${entry.name}")
              val destPath = dest.path.toPath()
              if ((fileSystem.metadataOrNull(destPath)?.size ?: 0L) == 0L) {
                dest.parentFile?.mkdirs()
                aar.source(entry).use { source ->
                  fileSystem.sink(destPath).buffer().use { it.writeAll(source) }
                }
              }
              dest.takeIf { (fileSystem.metadataOrNull(destPath)?.size ?: 0L) > 0L }
            }
      } catch (_: Exception) {
        emptyList()
      }
    return listOfNotNull(classes) + libs
  }

  /**
   * The file one of [coord]'s Gradle module metadata variants names whose bytes hash to [expected],
   * or null. Guava's `33.2.1-jre` sends Android consumers to
   * `../33.2.1-android/guava-33.2.1-android.jar`, so a bundle built for Android records that jar's
   * hash under the `-jre` coordinate. Only the `files[].url` of the version's own `.module` are
   * tried (no `available-at` hop), and only bytes matching the hash are taken.
   */
  private fun downloadModuleVariant(
    coord: BundleReader.ClasspathEntry.Maven,
    expected: String,
    failures: MutableList<FetchFailure>,
  ): File? {
    if (isSnapshot(coord.version)) return null
    val versionDir = "${coord.group.replace('.', '/')}/${coord.artifact}/${coord.version}"
    val cacheRel = "$versionDir/$expected"
    val moduleFile = File(downloadCacheDir, "$cacheRel/${coord.artifact}-${coord.version}.module")
    val module =
      remoteRepositories.firstNotNullOfOrNull { base ->
        val url = "${base.trimEnd('/')}/$versionDir/${coord.artifact}-${coord.version}.module"
        val failure = fetchTo(url, moduleFile)
        if (failure == null) runCatching { moduleFile.readText() }.getOrNull()
        else {
          failures += failure
          null
        }
      } ?: return null
    val extension = coord.type.ifBlank { "jar" }
    val candidates =
      moduleVariantFileUrls(module)
        .filter { it.endsWith(".$extension") || it.endsWith(".jar") }
        .mapNotNull { normalizeRelative(versionDir, it) }
        .distinct()
    for (path in candidates) {
      val dest = File(downloadCacheDir, "$cacheRel/variant/${path.substringAfterLast('/')}")
      for (base in remoteRepositories) {
        fetchTo("${base.trimEnd('/')}/$path", dest)?.let {
          failures += it
          continue
        }
        val match = materializeAll(dest).firstOrNull { sha256Hex(it).equals(expected, true) }
        if (match != null) {
          warn(
            "resolved ${coord.group}:${coord.artifact}:${coord.version} as $path, the Gradle " +
              "module variant matching the bundle's sha256",
          )
          return match
        }
        dest.delete()
      }
    }
    return null
  }

  /**
   * Where [resolve] records that no remote repository serves bytes matching [coord]'s recorded
   * hash, or null when such a record would not hold: no hash, or a snapshot whose bytes can change.
   * A release's published bytes cannot, so the record is permanent for that coordinate and hash —
   * and for the artifact type and the [remoteRepositories] searched: it is named for them, so a
   * resolver given another repository (a bundle's own, an operator's extra) searches afresh. Only a
   * strict resolver honours it.
   */
  private fun noMatchMarker(coord: BundleReader.ClasspathEntry.Maven): File? {
    val expected = coord.sha256 ?: return null
    if (isSnapshot(coord.version)) return null
    val versionDir = "${coord.group.replace('.', '/')}/${coord.artifact}/${coord.version}"
    val repositories =
      remoteRepositories
        .map { it.trimEnd('/') }
        // In order: the first repository serving `.module` metadata decides the variants tried.
        .distinct()
        .joinToString("\n")
        .encodeUtf8()
        .sha256()
        .hex()
        .take(16)
    // The type picks the file names searched (an `aar` and a `jar` search differ), so it is part
    // of the identity too.
    val type = coord.type.ifBlank { "jar" }
    return File(downloadCacheDir, "$versionDir/$expected/$NO_MATCH_MARKER-$type-$repositories")
  }

  private fun writeNoMatchMarker(marker: File) {
    runCatching {
      marker.parentFile?.mkdirs()
      fileSystem.write(marker.path.toPath()) {
        writeUtf8("No remote repository served bytes matching this sha256.\n")
      }
    }
  }

  private fun materialize(file: File): File? {
    if (!file.name.endsWith(".aar", ignoreCase = true)) return file
    // Keyed on content, never path: snapshot AARs share a literal path, and a path-keyed
    // extraction served one catalog another's stale `classes.jar` (compose-preview-server#187).
    val dest = File(downloadCacheDir, "extracted/${sha256Hex(file)}/classes.jar")
    val destPath = dest.path.toPath()
    if ((fileSystem.metadataOrNull(destPath)?.size ?: 0L) > 0L) return dest
    return try {
      val aar = fileSystem.openZip(file.path.toPath())
      val entry = "classes.jar".toPath()
      if (!aar.exists(entry)) return null
      dest.parentFile?.mkdirs()
      aar.source(entry).use { source ->
        fileSystem.sink(destPath).buffer().use { it.writeAll(source) }
      }
      dest.takeIf { (fileSystem.metadataOrNull(destPath)?.size ?: 0L) > 0L }
    } catch (_: Exception) {
      null
    }
  }

  /** Why one URL gave no bytes, how many attempts it had, and whether the cause was transient. */
  internal data class FetchFailure(
    val url: String,
    val reason: String,
    val transient: Boolean,
    val notFound: Boolean = false,
    val retryAfterMs: Long? = null,
    val attempts: Int = 1,
  )

  /**
   * GET [url] → [dest]: null on a non-empty 2xx, else why not. Transient failures are retried up to
   * [MAX_ATTEMPTS] (Maven Central throttles a cold classpath's burst with 429); a 404 is final.
   */
  private fun fetchTo(url: String, dest: File): FetchFailure? {
    var attempt = 0
    while (true) {
      attempt++
      val failure = fetchOnce(url, dest) ?: return null
      if (!failure.transient || attempt >= MAX_ATTEMPTS) return failure.copy(attempts = attempt)
      sleeper(backoffMs(attempt, failure.retryAfterMs))
    }
  }

  private fun fetchOnce(url: String, dest: File): FetchFailure? {
    val destPath = dest.path.toPath()
    return try {
      dest.parentFile?.mkdirs()
      val failure =
        ktorOkHttpClient().use { client ->
          runBlocking {
            client.prepareGet(url).execute { response ->
              if (response.status.isSuccess()) {
                val written =
                  fileSystem.sink(destPath).buffer().use { sink ->
                    response.bodyAsChannel().copyTo(sink.outputStream())
                  }
                // A connection dropped mid-body can surface as a clean end of stream, so the
                // declared length is the only proof the whole artifact arrived.
                val declared = response.contentLength()
                if (declared != null && written != declared) {
                  FetchFailure(
                    url,
                    "a body cut off at $written of $declared bytes",
                    transient = true,
                  )
                } else {
                  null
                }
              } else {
                val code = response.status.value
                FetchFailure(
                  url = url,
                  reason = "HTTP $code ${response.status.description}".trim(),
                  transient = code == 429 || code >= 500,
                  notFound = code == 404 || code == 410,
                  retryAfterMs = response.headers["Retry-After"]?.let(::retryAfterMs),
                )
              }
            }
          }
        }
      when {
        failure != null -> {
          fileSystem.delete(destPath, mustExist = false)
          failure
        }
        (fileSystem.metadataOrNull(destPath)?.size ?: 0L) > 0L -> null
        else -> {
          fileSystem.delete(destPath, mustExist = false)
          FetchFailure(url, "an empty body", transient = false)
        }
      }
    } catch (e: Exception) {
      fileSystem.delete(destPath, mustExist = false)
      // Transport errors (reset, timeout, dropped tunnel) are transient.
      FetchFailure(url, transportReason(e), transient = true)
    }
  }

  private fun sha256Hex(file: File): String =
    fileSystem.source(file.path.toPath()).buffer().use { source ->
      val hashing = HashingSink.sha256(blackholeSink())
      hashing.buffer().use { it.writeAll(source) }
      hashing.hash.hex()
    }

  public companion object {
    /** Maven Central + Google Maven, the two repos that serve almost every Compose/AndroidX dep. */
    public val DEFAULT_REMOTE_REPOSITORIES: List<String> =
      listOf("https://repo1.maven.org/maven2", "https://dl.google.com/dl/android/maven2")

    /**
     * Attempts per URL, the first included. Only transient answers are retried (a 404 is final);
     * four attempts give a dropped connection a 7s window (1s, 2s, 4s).
     */
    internal const val MAX_ATTEMPTS: Int = 4

    /** The file name of [noMatchMarker]'s record. */
    internal const val NO_MATCH_MARKER: String = "no-match"

    /** The longest a server's `Retry-After` is honoured for; past it, the retry is not worth it. */
    internal const val MAX_RETRY_AFTER_MS: Long = 10_000L

    /** 1s, 2s, 4s: doubling from one second, unless the server said how long to wait. */
    internal fun backoffMs(attempt: Int, retryAfterMs: Long?): Long =
      retryAfterMs?.coerceIn(0L, MAX_RETRY_AFTER_MS) ?: (1_000L shl (attempt - 1))

    /**
     * A transport failure an operator can act on. ktor's `ClosedByteChannelException` only says the
     * stream closed, so the deepest cause (timeout, reset, TLS…) is named beside it.
     */
    internal fun transportReason(e: Throwable): String {
      fun describe(t: Throwable) = "${t.javaClass.simpleName}: ${t.message ?: "no message"}"
      var root = e
      val seen = mutableSetOf<Throwable>(e)
      while (true) {
        val next = root.cause ?: break
        if (!seen.add(next)) break
        root = next
      }
      return if (root === e) describe(e) else "${describe(e)} (caused by ${describe(root)})"
    }

    /** `Retry-After` in its delta-seconds form; the HTTP-date form falls back to the backoff. */
    internal fun retryAfterMs(header: String): Long? =
      header.trim().toLongOrNull()?.takeIf { it >= 0 }?.times(1_000L)

    /**
     * The "could not resolve" warning's tail: the first non-404 failure (the actionable one), or
     * that every repository answered 404.
     */
    internal fun describeFetchFailures(failures: List<FetchFailure>): String {
      if (failures.isEmpty()) return ""
      val telling = failures.firstOrNull { !it.notFound }
      if (telling == null)
        return " (not found in any of ${failures.map { host(it.url) }.distinct().size} remote repositories)"
      val tries = if (telling.attempts > 1) " after ${telling.attempts} attempts" else ""
      return " (${host(telling.url)} answered ${telling.reason}$tries)"
    }

    private fun host(url: String): String =
      url.substringAfter("://").substringBefore('/').ifEmpty { url }

    /**
     * `<artifact>-<version>.<ext>` names to try: the recorded type, then `.aar` (older bundles
     * recorded Android deps as `jar`, and AndroidX ships `.aar`).
     */
    private fun candidateFileNames(coord: BundleReader.ClasspathEntry.Maven): List<String> =
      listOf(coord.type.ifBlank { "jar" }, "aar").distinct().map {
        "${coord.artifact}-${coord.version}.$it"
      }

    /**
     * The platform classifiers published artifacts commonly carry, tried in order when a bundle's
     * coordinate (which records no classifier) hashes to none of its plain files: OpenJFX (`linux`,
     * `mac`, `win`, …), LWJGL (`natives-*`) and the os-maven-plugin style (`linux-x86_64`, …).
     * Linux first, since that is where servers render.
     */
    internal val PLATFORM_CLASSIFIERS: List<String> =
      listOf(
        "linux",
        "linux-aarch64",
        "linux-x86_64",
        "linux-aarch_64",
        "linux-x64",
        "linux-arm64",
        "natives-linux",
        "natives-linux-arm64",
        "mac",
        "mac-aarch64",
        "osx-x86_64",
        "osx-aarch_64",
        "macos",
        "macos-arm64",
        "natives-macos",
        "natives-macos-arm64",
        "win",
        "win-x86",
        "windows-x86_64",
        "natives-windows",
      )

    /** Every `files[].url` a Gradle module metadata document names, in document order. */
    internal fun moduleVariantFileUrls(moduleJson: String): List<String> =
      MODULE_FILES_BLOCK.findAll(moduleJson)
        .flatMap { block -> MODULE_URL.findAll(block.groupValues[1]).map { it.groupValues[1] } }
        .toList()

    /**
     * [relative], a url relative to [versionDir] (`../33.2.1-android/x.jar`), as a repository path,
     * or null if it escapes the repository or is absolute.
     */
    internal fun normalizeRelative(versionDir: String, relative: String): String? {
      if (relative.contains("://") || relative.startsWith("/")) return null
      val parts = versionDir.split('/').toMutableList()
      for (segment in relative.split('/')) {
        when (segment) {
          "",
          "." -> Unit
          ".." -> if (parts.isEmpty()) return null else parts.removeAt(parts.lastIndex)
          else -> parts += segment
        }
      }
      return parts.joinToString("/").takeIf { it.isNotEmpty() }
    }

    private val MODULE_FILES_BLOCK =
      Regex(""""files"\s*:\s*\[(.*?)\]""", RegexOption.DOT_MATCHES_ALL)
    private val MODULE_URL = Regex(""""url"\s*:\s*"([^"]+)"""")

    private val NON_BINARY_CLASSIFIERS =
      listOf("-sources", "-javadoc", "-samples", "-tests", "-test-fixtures")

    /**
     * Whether [name] in a Gradle cache hash directory is [coord]'s primary artifact under a
     * variant's own file name (`ui-text.aar` for `ui-text-android`): the recorded type or `.aar`,
     * not the exact `<artifact>-<version>` name (searched first), and no classifier artifact, which
     * is `<artifact>-<version>-<classifier>` (`-tests`, `-test-fixtures`) or a sources, javadoc or
     * samples file.
     */
    internal fun isGradleVariantFileName(
      coord: BundleReader.ClasspathEntry.Maven,
      name: String,
    ): Boolean {
      val extension =
        listOf(coord.type.ifBlank { "jar" }, "aar")
          .distinct()
          .map { ".$it" }
          .firstOrNull { name.endsWith(it) } ?: return false
      val stem = name.removeSuffix(extension)
      return name !in candidateFileNames(coord) &&
        !stem.startsWith("${coord.artifact}-${coord.version}-") &&
        NON_BINARY_CLASSIFIERS.none { stem.endsWith(it) }
    }

    /** A Maven snapshot version — the only kind whose artifact file name isn't the version. */
    public fun isSnapshot(version: String): Boolean = version.endsWith("-SNAPSHOT")

    /**
     * The unique-snapshot version (`1.0.0-20260818.194125-1`) a version-level `maven-metadata.xml`
     * publishes for [extension], or null. A regex scan (no XML parser dependency) that skips
     * classifier blocks.
     */
    public fun snapshotVersion(metadataXml: String, extension: String): String? =
      SNAPSHOT_VERSION_BLOCK.findAll(metadataXml)
        .map { it.groupValues[1] }
        .filterNot { "<classifier>" in it }
        .firstOrNull { tagValue(it, "extension").equals(extension, ignoreCase = true) }
        ?.let { tagValue(it, "value") }
        ?.takeIf { it.isNotBlank() }

    private val SNAPSHOT_VERSION_BLOCK =
      Regex("""<snapshotVersion>(.*?)</snapshotVersion>""", RegexOption.DOT_MATCHES_ALL)

    private fun tagValue(block: String, tag: String): String? =
      Regex("""<$tag>(.*?)</$tag>""", RegexOption.DOT_MATCHES_ALL)
        .find(block)
        ?.groupValues
        ?.get(1)
        ?.trim()

    /**
     * Default local repositories: `maven.repo.local`, `~/.m2/repository`, the Gradle `modules-2`
     * cache (honouring `GRADLE_USER_HOME`) and the legacy download cache. Missing roots are
     * skipped.
     */
    public fun defaultRepositoryRoots(): List<File> {
      val home = System.getProperty("user.home")?.let(::File)
      val roots = mutableListOf<File>()
      System.getProperty("maven.repo.local")?.let { roots += File(it) }
      if (home != null) roots += File(home, ".m2/repository")
      val gradleHome =
        System.getenv("GRADLE_USER_HOME")?.let(::File) ?: home?.let { File(it, ".gradle") }
      if (gradleHome != null) roots += File(gradleHome, "caches/modules-2/files-2.1")
      legacyDownloadCacheDir()?.let { roots += it }
      return roots
    }

    /**
     * On unless `composeai.bundle.offline=true` or `COMPOSE_PREVIEW_OFFLINE=1`, or the hard switch
     * `COMPOSE_PREVIEW_NO_NETWORK=1` / `-Dcomposeai.network=off` (the CLI's `NetworkPolicy`, read
     * here too so a caller outside the CLI honours it).
     */
    public fun defaultNetworkEnabled(): Boolean {
      if (System.getProperty("composeai.bundle.offline").toBoolean()) return false
      if (System.getenv("COMPOSE_PREVIEW_OFFLINE") == "1") return false
      val noNetwork = System.getenv("COMPOSE_PREVIEW_NO_NETWORK")?.trim()?.lowercase()
      if (noNetwork == "1" || noNetwork == "true") return false
      val network = System.getProperty("composeai.network")?.trim()?.lowercase()
      if (network == "off" || network == "false" || network == "none") return false
      return true
    }

    /** Where downloaded coordinate jars are cached (Maven layout). Override-able for tests. */
    public fun defaultDownloadCacheDir(): File {
      System.getProperty("composeai.bundle.cacheDir")?.let {
        return File(it)
      }
      return composeAiCacheDir("bundle-deps")
    }

    /** Pre-XDG download cache, kept as a read-only search root so old downloads resolve offline. */
    private fun legacyDownloadCacheDir(): File? =
      System.getProperty("user.home")?.let { File(it, ".cache/compose-preview/bundle-deps") }
  }
}
