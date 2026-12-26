package ee.schimke.composeai.render.session.subprocess

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.RenderTier
import ee.schimke.composeai.render.session.RenderSessionConfig
import ee.schimke.composeai.testsupport.TempFolder
import ee.schimke.composeai.testsupport.skipTest
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Proves the `daemon-launch.json` schema is a contract independent of the Gradle plugin: a
 * non-Gradle build (Amper, Bazel, a shell script) can author a descriptor by hand and drive a
 * `RenderSession`.
 *
 * Reuses `:samples:cmp:composePreviewDiscover`'s `previews.json` (discovery is not yet extracted;
 * see `docs/NON_GRADLE_INTEGRATION.md`) but not the plugin's daemon task. Proves that the
 * descriptor can be rebuilt field by field, that `SubprocessRenderSessions.open(...)` completes
 * `initialize` with it, and that `renderNow` produces a real PNG from it.
 *
 * Self-skips when the prerequisite Gradle outputs are missing; CI runs the pre-step.
 */
val NonGradleContractTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()

      val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
      }

      /**
       * Rewrites `renderOutput` paths in a copied `previews.json` so PNGs land in our tmp output
       * dir, as a non-Gradle integration would.
       */
      fun rewritePreviewsForTmp(rawJson: String, renderOutputDir: File): String {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val previews = root["previews"]!!.jsonArray
        val rewritten = previews.map { previewElement ->
          val preview = previewElement.jsonObject
          val captures =
            preview["captures"]?.jsonArray?.map { captureElement ->
              val capture = captureElement.jsonObject
              // The renderer treats `renderOutput` as relative-to-outputDir; normalising the
              // path to the leaf filename gives the daemon a clean "renders/<file>.png" to write
              // under `composeai.render.outputDir`.
              val originalOutput = capture["renderOutput"]?.jsonPrimitive?.contentOrNull
              val leaf =
                originalOutput?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                  ?: "${preview["id"]!!.jsonPrimitive.content}.png"
              JsonObject(capture + ("renderOutput" to JsonPrimitive("renders/$leaf")))
            }
          JsonObject(
            preview +
              ("captures" to JsonArray(captures ?: emptyList())) +
              ("module" to JsonPrimitive(":non-gradle-fixture")),
          )
        }
        return json.encodeToString(
          JsonObject.serializer(),
          JsonObject(root + ("previews" to JsonArray(rewritten))),
        )
      }

      fun JsonObject.classpathList(): List<String> =
        this["classpath"]!!.jsonArray.map { it.jsonPrimitive.content }

      /**
       * The first preview id in [previewsJson] without a `@PreviewParameter` provider; the
       * standalone daemon resolves composables by raw name.
       */
      fun pickVanillaPreviewId(previewsJson: File): String? {
        val parsed = json.parseToJsonElement(previewsJson.readText()).jsonObject
        return parsed["previews"]!!
          .jsonArray
          .firstOrNull { previewElement ->
            val preview = previewElement.jsonObject
            val providerName =
              preview["params"]?.jsonObject?.get("previewParameterProviderClassName")?.jsonPrimitive
            providerName == null || providerName.contentOrNull == null
          }
          ?.jsonObject
          ?.get("id")
          ?.jsonPrimitive
          ?.content
      }

      /**
       * Hand-written `daemon-launch.json`, kept structural (no `@Serializable` class) to show the
       * bare contract a non-Kotlin producer would write.
       */
      fun writeDescriptor(
        modulePath: String,
        variant: String,
        mainClass: String,
        classpath: List<String>,
        jvmArgs: List<String>,
        moduleDir: File,
        workspaceRoot: File,
        previewsJsonPath: File,
        renderOutputDir: File,
        historyDir: File,
      ): JsonObject = buildJsonObject {
        // 2, not the stale 1 this carried: the writer moved to v2 and nothing made the test follow,
        // because `open` read the version without checking it. It does now (#5105), so a
        // hand-written
        // producer pinning the wrong version is refused — which is exactly what this descriptor
        // was.
        put("schemaVersion", JsonPrimitive(2))
        put("modulePath", JsonPrimitive(modulePath))
        put("variant", JsonPrimitive(variant))
        put("enabled", JsonPrimitive(true))
        put("mainClass", JsonPrimitive(mainClass))
        put("javaLauncher", JsonPrimitive(null as String?))
        put("classpath", JsonArray(classpath.map { JsonPrimitive(it) }))
        put("jvmArgs", JsonArray(jvmArgs.map { JsonPrimitive(it) }))
        put(
          "systemProperties",
          buildJsonObject {
            put("composeai.daemon.protocolVersion", JsonPrimitive("1"))
            put("composeai.daemon.modulePath", JsonPrimitive(modulePath))
            put("composeai.daemon.moduleId", JsonPrimitive(modulePath))
            put("composeai.daemon.moduleProjectDir", JsonPrimitive(moduleDir.absolutePath))
            put("composeai.daemon.workspaceRoot", JsonPrimitive(workspaceRoot.absolutePath))
            put("composeai.daemon.previewsJsonPath", JsonPrimitive(previewsJsonPath.absolutePath))
            put("composeai.harness.previewsManifest", JsonPrimitive(previewsJsonPath.absolutePath))
            put("composeai.render.outputDir", JsonPrimitive(renderOutputDir.absolutePath))
            put("composeai.daemon.historyDir", JsonPrimitive(historyDir.absolutePath))
            put("composeai.daemon.idleTimeoutMs", JsonPrimitive("5000"))
          },
        )
        put("workingDirectory", JsonPrimitive(moduleDir.absolutePath))
        put("manifestPath", JsonPrimitive(previewsJsonPath.absolutePath))
      }

      /**
       * Walks up from the working dir to the repo's `settings.gradle.kts`, since descriptor paths
       * must be absolute.
       */
      fun locateRepoRoot(): File {
        var dir: File? = File(".").canonicalFile
        while (dir != null) {
          if (File(dir, "settings.gradle.kts").isFile) return dir
          dir = dir.parentFile
        }
        error("Could not locate repo root above ${File(".").canonicalFile}")
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("synthesised descriptor drives a real render via RenderSession") {
        val repoRoot = locateRepoRoot()
        val sampleProjectDir = File(repoRoot, "samples/cmp")
        val previewsJson = File(sampleProjectDir, "build/compose-previews/previews.json")
        val gradlePluginDescriptor =
          File(sampleProjectDir, "build/compose-previews/daemon-launch.json")

        if (!previewsJson.isFile || !gradlePluginDescriptor.isFile) {
          skipTest(
            "run `:samples:cmp:composePreviewDiscover " +
              ":samples:cmp:composePreviewDaemonStart` first to produce the reference inputs.",
          )
        }

        // Treat the plugin's descriptor as a parts list; another build system would resolve the
        // same
        // parts.
        val referenceDescriptor =
          json.parseToJsonElement(gradlePluginDescriptor.readText()).jsonObject
        val classpath = referenceDescriptor.classpathList()
        val jvmArgs = referenceDescriptor["jvmArgs"]!!.jsonArray.map { it.jsonPrimitive.content }
        val mainClass = referenceDescriptor["mainClass"]!!.jsonPrimitive.content

        // 2. Synthesise a *fresh* descriptor in a tmp dir — render outputs land here too, so the
        // test
        //    doesn't trample the on-disk gradle outputs. This is what makes the test independent of
        //    the gradle plugin: the descriptor we open against is one we wrote field-by-field.
        val moduleDir = tempDir.newFolder("module")
        val renderOutputDir = File(moduleDir, "build/compose-previews/renders").apply { mkdirs() }
        val historyDir = File(moduleDir, ".compose-preview-history").apply { mkdirs() }
        val previewsJsonCopy = File(moduleDir, "build/compose-previews/previews.json")
        previewsJsonCopy.parentFile.mkdirs()
        previewsJsonCopy.writeText(rewritePreviewsForTmp(previewsJson.readText(), renderOutputDir))

        val descriptorFile = File(moduleDir, "build/compose-previews/daemon-launch.json")
        descriptorFile.writeText(
          writeDescriptor(
              modulePath = ":non-gradle-fixture",
              variant = "desktop",
              mainClass = mainClass,
              classpath = classpath,
              jvmArgs = jvmArgs,
              moduleDir = moduleDir,
              workspaceRoot = repoRoot,
              previewsJsonPath = previewsJsonCopy,
              renderOutputDir = renderOutputDir,
              historyDir = historyDir,
            )
            .toString(),
        )

        // Open the session and render a vanilla preview. `@PreviewParameter` previews are skipped:
        // the
        // standalone path doesn't expand providers.
        val target =
          pickVanillaPreviewId(previewsJsonCopy)
            ?: error("previews.json must contain at least one non-parameterised preview")

        SubprocessRenderSessions.open(
            RenderSessionConfig(
              descriptorPath = descriptorFile,
              workspaceRoot = repoRoot,
              workspaceName = "compose-ai-tools",
              // Surface daemon stderr in the test report so a render failure is debuggable without
              // re-running with extra flags.
              logSink = { line -> System.err.println("[daemon] $line") },
            ),
          )
          .use { session ->
            // The synthesised descriptor's modulePath round-trips through the daemon — proves the
            // session is bound to the descriptor we wrote, not to any ambient state.
            assertThat(session.modulePath).isEqualTo(":non-gradle-fixture")
            assertThat(session.initializeResult.daemonVersion).isNotEmpty()

            // `renderNow` is async: the response acknowledges the queue, the PNG arrives later via
            // a
            // `renderFinished` notification. Register a listener *before* calling renderNow so we
            // don't race the daemon dispatching the notification.
            val finishedParams = AtomicReference<JsonObject?>(null)
            val latch = CountDownLatch(1)
            session
              .onNotification { method, params ->
                if (method == "renderFinished" && params != null) {
                  val id = params["id"]?.jsonPrimitive?.contentOrNull
                  if (id == target) {
                    finishedParams.set(params)
                    latch.countDown()
                  }
                }
              }
              .use {
                val queueAck =
                  session.renderNow(previewIds = listOf(target), tier = RenderTier.FULL)
                assertWithMessage(
                    "renderNow should queue our target id, got rejected=${queueAck.rejected}",
                  )
                  .that(queueAck.rejected.map { it.id })
                  .doesNotContain(target)

                // 60s is generous — desktop cold start is ~2s; the rest is render time. Failing
                // here
                // means the daemon didn't dispatch renderFinished, which is almost always a
                // render-side
                // crash captured in the stderr logSink above.
                assertWithMessage("daemon should emit renderFinished for $target within 60s")
                  .that(latch.await(60, TimeUnit.SECONDS))
                  .isTrue()
              }

            val params =
              finishedParams.get() ?: error("renderFinished notification missing pngPath payload")
            val pngPath =
              params["pngPath"]?.jsonPrimitive?.contentOrNull
                ?: error("renderFinished params missing pngPath: $params")
            val png = File(pngPath)
            assertWithMessage("rendered PNG must exist on disk: $pngPath").that(png.isFile).isTrue()
            assertThat(png.length()).isGreaterThan(0L)
          }
      }
    }
}
