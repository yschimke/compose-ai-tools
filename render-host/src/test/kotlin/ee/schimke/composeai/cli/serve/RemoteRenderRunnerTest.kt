package ee.schimke.composeai.cli.serve

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.DaemonLaunchDescriptor
import ee.schimke.composeai.daemon.protocol.RenderTier
import ee.schimke.composeai.render.session.RenderSessionConfig
import ee.schimke.composeai.render.session.subprocess.SubprocessRenderSessions
import ee.schimke.composeai.testsupport.skipTest
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

val RemoteRenderRunnerTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    test("the jailCommand runs render-run exec on the daemon's work directory") {
      val runner =
        RemoteRenderRunner(
          launcher = File("/opt/render-run/bin/render-run"),
          socket = File("/run/render/run.sock"),
          provided = listOf(File("/root/.m2/repository")),
        )
      assertEquals(
        listOf(
          "/opt/render-run/bin/render-run",
          "exec",
          "--socket",
          "/run/render/run.sock",
          "--workdir",
          "/tmp/serve-catalog-bundle-x",
          "--lane",
          "catalog:x",
          "--provided",
          "/root/.m2/repository",
          "--",
        ),
        runner.jailCommand(File("/tmp/serve-catalog-bundle-x"), "catalog:x"),
      )
    }

    test("a guest daemon keeps the server's sandbox pool size and boots workers on demand") {
      val runner = RemoteRenderRunner(File("/render-run"), File("/run.sock"))
      val server =
        mapOf(
          "composeai.daemon.sandboxCount" to "3",
          "composeai.daemon.sandboxBootTimeoutMs" to "1800000",
        )
      assertEquals(
        server + ("composeai.daemon.onDemandWorkerBoot" to "true"),
        runner.sandboxSystemProperties(server::get),
      )
      // The server's own choice wins; what it does not set is left to the daemon.
      val eager = mapOf("composeai.daemon.onDemandWorkerBoot" to "false")
      assertEquals(eager, runner.sandboxSystemProperties(eager::get))
    }

    test("the daemon is told where the guest keeps Robolectric's android-all") {
      val root = Files.createTempDirectory("render-run-m2").toFile()
      val repository = File(root, ".m2/repository")
      fun properties(vararg provided: File) =
        RemoteRenderRunner(File("/render-run"), File("/run.sock"), provided.toList())
          .robolectricSystemProperties(repository)
      try {
        // The guest provides the repository, but it holds no android-all.
        assertEquals(emptyMap(), properties(repository))
        val version =
          File(repository, "org/robolectric/android-all-instrumented/15-robolectric-1-i7")
        version.mkdirs()
        File(version, "android-all-instrumented-15-robolectric-1-i7.jar").writeText("jar")
        assertEquals(
          mapOf(
            "robolectric.offline" to "true",
            "robolectric.dependency.dir" to version.absolutePath,
          ),
          properties(File("/opt/lib-skiko"), repository),
        )
        // Not provided by the guest: naming it would ship it there.
        assertEquals(emptyMap(), properties(File("/opt/lib-skiko")))
        // Two versions: no guess at which one the render needs.
        val other = File(version.parentFile, "16-robolectric-2-i7").apply { mkdirs() }
        File(other, "android-all-instrumented-16-robolectric-2-i7.jar").writeText("jar")
        assertEquals(emptyMap(), properties(repository))
      } finally {
        root.deleteRecursively()
      }
    }

    test("a runner that is not installed gives no live lane, not a local daemon") {
      val root = java.nio.file.Files.createTempDirectory("render-run-missing").toFile()
      val bundle = File(root, "catalog.bundle").apply { writeBytes(byteArrayOf(0x50, 0x4b, 5, 6)) }
      val logs = mutableListOf<String>()
      val state =
        ServeBundleDaemon.materialize(
          bundle,
          File(root, "dest"),
          "imported",
          onLog = { logs += it },
          runner =
            RemoteRenderRunner(
              launcher = File(root, "render-run/bin/render-run"),
              socket = File(root, "run.sock"),
            ),
        )
      assertEquals(null, state)
      assertTrue(logs.single().contains("not executable"), logs.toString())
      // Refused before anything was extracted.
      assertTrue(!File(root, "dest").exists())
      root.deleteRecursively()
    }

    /**
     * A packed desktop bundle rendered live through a real `render-run serve`: bubblewrap, no
     * network, the work directory mirrored back. Opt-in, since it needs the runner running:
     * ```
     * render-run serve --socket $RENDER_RUN_SOCKET --state <dir> &
     * RENDER_RUN_LAUNCHER=<install>/bin/render-run RENDER_RUN_SOCKET=... \
     *   RENDER_RUN_E2E_BUNDLE=<bundle.zip> [RENDER_RUN_E2E_RESOURCES=<dir>] ./gradlew :render-host:test --tests '*RemoteRenderRunner*'
     * ```
     */
    test("a catalog daemon renders through render-run") {
      val launcher = System.getenv("RENDER_RUN_LAUNCHER")?.let(::File) ?: notConfigured("launcher")
      val socket = System.getenv("RENDER_RUN_SOCKET")?.let(::File) ?: notConfigured("socket")
      val bundle = System.getenv("RENDER_RUN_E2E_BUNDLE")?.let(::File) ?: notConfigured("bundle")
      val runner = RemoteRenderRunner(launcher, socket)
      assertEquals(null, runner.problem())
      useClasspathSidecarsUnlessInstalled()

      val destDir = Files.createTempDirectory("render-run-e2e").toFile()
      val state =
        ServeBundleDaemon.materialize(
          bundle,
          destDir,
          "e2e",
          // The catalog's rehydrated external resources (fonts), as the server passes them.
          extraClasspathDirs =
            listOfNotNull(System.getenv("RENDER_RUN_E2E_RESOURCES")?.let(::File)),
          runner = runner,
        ) ?: error("materialize returned null; run :cli:installDist for the daemon sidecars")
      val descriptor = Json {
        ignoreUnknownKeys = true
      }
        .decodeFromString(DaemonLaunchDescriptor.serializer(), state.descriptor.readText())
      assertEquals(runner.jailCommand(destDir, "catalog:e2e"), descriptor.jailCommand)

      val target = state.previews.first().id
      SubprocessRenderSessions.open(
          RenderSessionConfig(
            descriptorPath = state.descriptor,
            workspaceRoot = state.workspaceRoot,
            workspaceName = state.workspaceName,
            logSink = { line -> System.err.println("[daemon] $line") },
          ),
        )
        .use { session ->
          val png = AtomicReference<String?>(null)
          val latch = CountDownLatch(1)
          session
            .onNotification { method, params ->
              if (
                method == "renderFinished" &&
                  params?.get("id")?.jsonPrimitive?.contentOrNull == target
              ) {
                png.set(params["pngPath"]?.jsonPrimitive?.contentOrNull)
                latch.countDown()
              }
            }
            .use {
              session.renderNow(previewIds = listOf(target), tier = RenderTier.FULL)
              assertTrue(latch.await(180, TimeUnit.SECONDS), "no renderFinished for $target")
            }
          // Read as soon as the notification names it: the mirror delivered it first.
          val file = File(assertNotNullPath(png.get()))
          assertTrue(file.isFile && file.length() > 0, "rendered PNG missing on the host: $file")
          assertTrue(
            file.path.startsWith(destDir.path),
            "rendered outside the work directory: $file",
          )
        }
    }
  }

/**
 * The daemon sidecars: a `:cli:installDist` app home when there is one, else this test JVM's own
 * classpath, which carries the released desktop daemon (`testImplementation(daemon-desktop)`).
 */
private fun useClasspathSidecarsUnlessInstalled() {
  if (System.getProperty("composeai.cli.appHome") != null) return
  val installed = File("../cli/build/install/compose-preview").canonicalFile
  if (File(installed, "lib-daemon-desktop").isDirectory) {
    System.setProperty("composeai.cli.appHome", installed.path)
    return
  }
  val jars =
    System.getProperty("java.class.path")
      .split(File.pathSeparator)
      .map(::File)
      .filter { it.isFile && it.name.endsWith(".jar") }
      // Two jars may share a file name; the first wins, as on the classpath.
      .distinctBy { it.name }
  val root = Files.createTempDirectory("render-run-e2e-sidecars").toFile()
  fun dir(name: String, pick: (File) -> Boolean) =
    File(root, name).apply {
      mkdirs()
      jars.filter(pick).forEach {
        Files.createSymbolicLink(File(this, it.name).toPath(), it.toPath())
      }
    }
  val skiko = dir("skiko") { it.name.startsWith("skiko-awt-runtime-") }
  val daemon = dir("lib-daemon-desktop") { !it.name.startsWith("skiko-awt-runtime-") }
  val renderer = dir("lib-renderer") { it.name.startsWith("renderer-desktop") }
  System.setProperty("composeai.cli.libDaemonDesktopDir", daemon.path)
  System.setProperty("composeai.cli.libRendererDir", renderer.path)
  System.setProperty("composeai.cli.skikoDir", skiko.path)
}

private fun assertNotNullPath(path: String?): String =
  requireNotNull(path) { "renderFinished carried no pngPath" }

private fun notConfigured(what: String): Nothing = skipTest("no $what configured")
