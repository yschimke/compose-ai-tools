package ee.schimke.composeai.previewdriver

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.skipUnless
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.gradle.tooling.BuildException
import org.gradle.tooling.GradleConnector
import org.gradle.tooling.model.GradleProject

/**
 * Against a real Gradle build, preview discovery must not realize the whole task graph (see #1620).
 * `:native` registers a task whose configuration action throws, standing in for an expensive
 * toolchain-provisioning task. On one Tooling-API connection:
 * 1. [DiscoverPreviewModulesAction] never realizes it, so it completes (empty, as no plugin is
 *    applied).
 * 2. The `GradleProject` model realizes every task and fails, keeping the repro honest.
 */
val DiscoverPreviewModulesIntegrationTest by testSuite {
  testFixture {
    object {
      val gradleHome: String = System.getProperty("composeai.test.gradleHome", "")

      val workspace: File =
        File.createTempFile("task-graph-repro", "").let {
          it.delete()
          it.mkdirs()
          it
        }

      fun seedBuild() {
        File(workspace, "settings.gradle.kts")
          .writeText(
            """
            rootProject.name = "task-graph-repro"
            include(":ui")
            include(":native")
            """
              .trimIndent(),
          )
        File(workspace, "build.gradle.kts").writeText("")

        File(workspace, "ui").mkdirs()
        File(workspace, "ui/build.gradle.kts").writeText("")

        File(workspace, "native").mkdirs()
        // The lambda is the task's configuration action, which Gradle runs only when the task is
        // *realized*. Lazy registration means merely configuring the project (what a model query
        // does)
        // is fine — realizing the task is what trips it. That's exactly the distinction under test.
        File(workspace, "native/build.gradle.kts")
          .writeText(
            """
            tasks.register("nativeCompile") {
                throw GradleException("config-time toolchain provisioning blocked")
            }
            """
              .trimIndent(),
          )
      }
    }
  }
    .closeWith {
      workspace.deleteRecursively()
    }
    .asContextForEach {
      test("discovery completes while GradleProject blows up on the poison module") {
        skipUnless(gradleHome.isNotEmpty() && File(gradleHome).isDirectory) {
          "Gradle installation dir not surfaced via composeai.test.gradleHome — skipping"
        }
        seedBuild()

        GradleConnector.newConnector()
          .useInstallation(File(gradleHome))
          .forProjectDirectory(workspace)
          .connect()
          .use { connection ->
            // The fix: completes without realizing :native's poison task.
            val discovered = connection.action(DiscoverPreviewModulesAction()).run()
            assertEquals(emptyList(), discovered.modules.map { it.gradlePath })

            // Control: the old `GradleProject` discovery path realizes the task graph and dies.
            val failure = runCatching {
              connection.model(GradleProject::class.java).get()
            }
              .exceptionOrNull()
            assertTrue(
              failure is BuildException,
              "expected GradleProject query to fail by realizing :native's task, got $failure",
            )
          }
      }
    }
}
