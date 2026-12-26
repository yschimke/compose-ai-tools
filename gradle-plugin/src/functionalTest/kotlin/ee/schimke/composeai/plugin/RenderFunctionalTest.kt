package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.gradle.testkit.runner.GradleRunner

/**
 * `composePreviewRender` / `composePreviewRenderAll` wiring against a synthetic Compose Desktop
 * project. Real rendering is covered by `:samples:cmp:composePreviewRenderAll`, since the temp
 * project can't resolve the published `renderer-desktop` artifact.
 */
val RenderFunctionalTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()

      val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
      }

      /**
       * [extraPreviewNames] adds one `@Preview` per entry in its own file; empty by default so
       * `previews.single()` fixtures are unchanged.
       */
      fun createTestProject(extraPreviewNames: List<String> = emptyList()): File {
        val projectDir = tempDir.root

        File(projectDir, "settings.gradle.kts")
          .writeText(
            """
            pluginManagement {
                repositories {
                    gradlePluginPortal()
                    google()
                    mavenCentral()
                }
            }
            dependencyResolutionManagement {
                repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
                repositories {
                    google()
                    mavenCentral()
                }
            }
            rootProject.name = "test-render"
            """
              .trimIndent(),
          )

        File(projectDir, "build.gradle.kts")
          .writeText(
            """
            @file:Suppress("DEPRECATION")
            plugins {
                kotlin("jvm") version "2.2.21"
                kotlin("plugin.compose") version "2.2.21"
                id("org.jetbrains.compose") version "1.10.3"
                id("ee.schimke.composeai.preview")
            }
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(compose.material3)
                implementation(compose.uiTooling)
                implementation(compose.components.uiToolingPreview)
            }
            java {
                toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
            }
            """
              .trimIndent(),
          )

        File(projectDir, "gradle.properties").writeText("org.gradle.configuration-cache=true\n")

        val srcDir = File(projectDir, "src/main/kotlin/test")
        srcDir.mkdirs()
        File(srcDir, "ColorBoxes.kt")
          .writeText(
            """
            package test

            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            @Preview
            @Composable
            fun RedBoxPreview() {
                Box(modifier = Modifier.size(100.dp).background(Color.Red))
            }
            """
              .trimIndent(),
          )

        for (name in extraPreviewNames) {
          File(srcDir, "$name.kt")
            .writeText(
              """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Preview
          @Composable
          fun $name() {
              Box(modifier = Modifier.size(100.dp).background(Color.Blue))
          }
          """
                .trimIndent(),
            )
        }

        return projectDir
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("an id-filtered composePreviewRenderAll gates only on the previews it rendered") {
        // Issue #3730: the CLI now narrows the render with `-PcomposePreview.idFilter` instead of
        // rendering the whole module and dropping the rows afterwards. The post-condition has to
        // move
        // with it, or the very run the filter asked for fails on the PNGs it deliberately skipped.
        val projectDir = createTestProject(extraPreviewNames = listOf("BlueBoxPreview"))

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val manifestFile = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString<PreviewManifest>(manifestFile.readText())
        assertThat(manifest.previews).hasSize(2)
        val target = manifest.previews.first { it.functionName == "RedBoxPreview" }

        // Exactly what a narrowed render leaves behind: the requested preview's PNG, and nothing
        // for
        // the other one. (`-x composePreviewRender` stands in for the renderer, which this
        // synthetic
        // project can't resolve — see the class kdoc.)
        File(projectDir, "build/compose-previews/${target.captures.single().renderOutput}").also {
          it.parentFile.mkdirs()
          it.writeBytes(byteArrayOf(1, 2, 3))
        }

        // Unfiltered, that state is a genuine wiring failure and must still fail.
        val unfiltered =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewRenderAll", "-x", "composePreviewRender")
            .withPluginClasspath()
            .buildAndFail()
        assertThat(unfiltered.output).contains("render produced no output file")

        // Filtered to the preview that did render, the same state is exactly correct.
        val filtered =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewRenderAll",
              "-x",
              "composePreviewRender",
              "-PcomposePreview.idFilter==${target.id}",
            )
            .withPluginClasspath()
            .build()

        // SUCCESS, not UP-TO-DATE: the filters are declared inputs, so changing one re-runs the
        // check
        // rather than letting a previous run's marker stand in for it — which is how the narrowed
        // render appeared to pass a gate it had merely never reached.
        assertThat(filtered.task(":composePreviewRenderAll")?.outcome)
          .isEqualTo(org.gradle.testkit.runner.TaskOutcome.SUCCESS)
      }

      test(
        "composePreviewRenderAll fails loudly when render produces no PNGs for a non-empty manifest",
      ) {
        val projectDir = createTestProject()

        // Discover first so `previews.json` exists with real entries; that's
        // the precondition for the post-condition check. We run discovery
        // directly rather than going through composePreviewRenderAll so no PNGs
        // get produced as a side-effect.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val manifest = File(projectDir, "build/compose-previews/previews.json")
        assertThat(manifest.exists()).isTrue()

        // Force the failure mode: invoke `composePreviewRenderAll` but exclude the
        // render task. This mirrors the real-world regression where
        // `composePreviewRender` silently becomes NO-SOURCE — the aggregate task
        // still fires but no PNGs land on disk.
        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewRenderAll", "-x", "composePreviewRender", "--stacktrace")
            .withPluginClasspath()
            .buildAndFail()

        assertThat(result.output).contains("render produced no output file")
        assertThat(result.output).contains("NO-SOURCE")
      }

      test("composePreviewRenderAll fails loudly when render produces no data product output") {
        val projectDir = createTestProject()

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val manifestFile = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString<PreviewManifest>(manifestFile.readText())
        val preview = manifest.previews.single()
        val captureOutput = preview.captures.single().renderOutput
        File(projectDir, "build/compose-previews/$captureOutput").also {
          it.parentFile.mkdirs()
          it.writeBytes(byteArrayOf(1, 2, 3))
        }
        manifestFile.writeText(
          json.encodeToString(
            manifest.copy(
              previews =
                listOf(
                  preview.copy(
                    dataProducts =
                      listOf(
                        PreviewDataProduct(
                          kind = "render/scroll/long",
                          output = "data/render-scroll-long/${preview.id}.png",
                          cost = SCROLL_LONG_COST,
                        ),
                      ),
                  ),
                ),
            ),
          ),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewRenderAll", "-x", "composePreviewRender", "--stacktrace")
            .withPluginClasspath()
            .buildAndFail()

        assertThat(result.output).contains("render produced no output file")
        assertThat(result.output).contains(preview.id)
      }

      test("composePreviewRenderAll missing-renders=warn does not fail the build") {
        val projectDir = createTestProject()

        // Discover first so `previews.json` exists as `composePreviewRenderAll`'s
        // `inputs.file(...)` — same warmup the loud-failure tests above use. Without
        // it the task fails validation before the missing-renders policy is read.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewRenderAll",
              "-x",
              "composePreviewRender",
              "-PcomposePreview.missingRenders=warn",
              "--stacktrace",
            )
            .withPluginClasspath()
            .build()

        // The warn line carries the same diagnostic the throw used to ship —
        // so consumers grepping CI logs still see the missing-output signal,
        // they just don't get gated on it.
        assertThat(result.output).contains("missing-renders policy=warn")
        assertThat(result.output).contains("render produced no output file")
        // Validation marker is still written under warn so downstream tasks
        // that wire off the marker (pixel-test gates, baselines) keep running.
        assertThat(
            File(projectDir, "build/compose-previews/composePreviewRenderAll.validated").exists(),
          )
          .isTrue()
      }

      test("composePreviewRenderAll missing-renders=ignore stays silent") {
        val projectDir = createTestProject()

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewRenderAll",
              "-x",
              "composePreviewRender",
              "-PcomposePreview.missingRenders=ignore",
              "--stacktrace",
            )
            .withPluginClasspath()
            .build()

        // Ignore should not surface the "render produced no output file"
        // string anywhere in the log — the whole point of the policy is to
        // suppress the diagnostic for projects that accept some missing
        // previews as the steady state.
        assertThat(result.output).doesNotContain("render produced no output file")
        assertThat(
            File(projectDir, "build/compose-previews/composePreviewRenderAll.validated").exists(),
          )
          .isTrue()
      }

      test("composePreviewRenderAll missing-renders=garbage falls back to fail") {
        val projectDir = createTestProject()

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewRenderAll",
              "-x",
              "composePreviewRender",
              "-PcomposePreview.missingRenders=bogus",
              "--stacktrace",
            )
            .withPluginClasspath()
            .buildAndFail()

        // Typos must not silently widen the policy — anything we don't
        // recognise resolves to `fail` so the historical hard error still
        // catches whole-module classpath misconfig.
        assertThat(result.output).contains("render produced no output file")
      }
    }
}
