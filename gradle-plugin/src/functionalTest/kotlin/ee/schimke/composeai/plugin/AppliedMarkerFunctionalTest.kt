package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome

/**
 * Exercises the `composePreviewApplied` task — the sidecar-JSON "applied" marker consumed by the VS
 * Code extension. Kept deliberately lean: the task has no Compose or AGP dependencies, so the test
 * project only needs `kotlin("jvm")` + the plugin. Much faster than [DiscoveryFunctionalTest].
 */
val AppliedMarkerFunctionalTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()
      val json = Json { ignoreUnknownKeys = true }

      fun createBareProject(): File {
        val projectDir = tempDir.root

        File(projectDir, "settings.gradle.kts")
          .writeText(
            """
            pluginManagement {
                repositories { gradlePluginPortal() }
            }
            rootProject.name = "marker-test"
            """
              .trimIndent(),
          )

        File(projectDir, "build.gradle.kts")
          .writeText(
            """
            plugins {
                kotlin("jvm") version "2.2.21"
                id("ee.schimke.composeai.preview")
            }
            """
              .trimIndent(),
          )

        // Configuration cache + Isolated Projects on by default — every
        // assertion in this file is implicitly an IP/CC-safety assertion.
        File(projectDir, "gradle.properties")
          .writeText(
            """
            org.gradle.configuration-cache=true
            org.gradle.unsafe.isolated-projects=true
            """
              .trimIndent(),
          )

        return projectDir
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("composePreviewApplied writes the sidecar JSON at a stable path") {
        val projectDir = createBareProject()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewApplied", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewApplied")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val marker = File(projectDir, "build/compose-previews/applied.json")
        assertThat(marker.exists()).isTrue()

        val parsed = json.decodeFromString<AppliedMarker>(marker.readText())
        assertThat(parsed.schema).isEqualTo("compose-preview-applied/v1")
        assertThat(parsed.modulePath).isEqualTo(":")
        assertThat(parsed.moduleName).isEqualTo("marker-test")
        assertThat(parsed.pluginVersion).isNotEmpty()
      }

      test("composePreviewApplied is UP-TO-DATE on repeat runs") {
        val projectDir = createBareProject()

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewApplied")
          .withPluginClasspath()
          .build()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewApplied")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewApplied")?.outcome).isEqualTo(TaskOutcome.UP_TO_DATE)
      }

      test("does not warn when Isolated Projects is enabled") {
        // createBareProject() sets org.gradle.unsafe.isolated-projects=true. A build that applies
        // the
        // plugin itself is supported under IP (IsolatedProjectsFunctionalTest), so there is nothing
        // to
        // warn about; only the auto-inject init script is IP-incompatible, and it warns on its own.
        val projectDir = createBareProject()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewApplied")
            .withPluginClasspath()
            .build()

        assertThat(result.output).doesNotContain("Isolated Projects is enabled")
      }

      test("configuration cache is reused across runs") {
        val projectDir = createBareProject()

        // First run stores the CC entry. `--info` surfaces the
        // "Configuration cache entry stored" / "reused" messages we want to
        // assert on — Gradle itself doesn't fail the build on an IP/CC
        // violation at this level, so we verify by output inspection.
        val first =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewApplied", "--info")
            .withPluginClasspath()
            .build()
        assertThat(first.output).contains("Configuration cache entry stored")

        val second =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewApplied", "--info")
            .withPluginClasspath()
            .build()
        // "reused" is the string Gradle prints when the cache hit is clean.
        // Anything that violated CC invariants during config would have
        // caused "discarded" or an outright failure — both of which we'd
        // catch here.
        assertThat(second.output).contains("Reusing configuration cache")
      }
    }
}

@Serializable
private data class AppliedMarker(
  val schema: String,
  val pluginVersion: String,
  val modulePath: String,
  val moduleName: String,
)
