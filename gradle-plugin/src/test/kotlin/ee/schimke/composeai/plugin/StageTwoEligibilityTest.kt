package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import org.gradle.testfixtures.ProjectBuilder

/**
 * Pins the contract of [ComposePreviewTasks.detectStageTwoIneligibilityFor] — the daemon-warm-time
 * predicate that keeps modules off in-process compile (stage 2,
 * `composePreview.daemon.compileInProcess`) when BTA can't safely drive their build.
 *
 * The KSP / KAPT / KMP branches are plain `hasPlugin(<id>)` string checks — exercised end-to-end by
 * the functional tests where the real plugins are on the TestKit classpath. These unit tests cover
 * the branch with actual logic: the `annotationProcessor`-dependency probe, which must read
 * declared dependencies (not mere configuration existence) and stay configuration-cache-safe.
 */
val StageTwoEligibilityTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("plain module with no processors is eligible") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        assertThat(ComposePreviewTasks.detectStageTwoIneligibilityFor(project)).isNull()
      }

      test("an empty annotationProcessor configuration does not disqualify") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        // The config exists (java/AGP create it) but carries no declared deps — the module isn't
        // actually annotation-processed, so it stays eligible.
        project.configurations.create("annotationProcessor")
        assertThat(ComposePreviewTasks.detectStageTwoIneligibilityFor(project)).isNull()
      }

      test("a declared annotationProcessor dependency falls back to stage 1") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        project.configurations.create("annotationProcessor")
        project.dependencies.add("annotationProcessor", "com.example:some-processor:1.0")

        val reason = ComposePreviewTasks.detectStageTwoIneligibilityFor(project)
        assertThat(reason).isNotNull()
        assertThat(reason).contains("annotationProcessor")
      }

      test("a per-variant annotationProcessor bucket is matched case-insensitively") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        // AGP creates `<variant>AnnotationProcessor` buckets; the probe matches the substring
        // regardless of the camelCase prefix.
        project.configurations.create("debugAnnotationProcessor")
        project.dependencies.add("debugAnnotationProcessor", "com.example:some-processor:1.0")

        assertThat(ComposePreviewTasks.detectStageTwoIneligibilityFor(project)).isNotNull()
      }

      test("compose, kotlinx-serialization and parcelize compile in the daemon") {
        assertThat(
            ComposePreviewTasks.unsupportedCompilerPlugins(
              listOf(
                "kotlin-compose-compiler-plugin-embeddable-2.3.20.jar",
                "kotlin-serialization-compiler-plugin-embeddable-2.3.20.jar",
                "kotlin-parcelize-compiler-2.3.20.jar",
              ),
            ),
          )
          .isNull()
      }

      test("any other compiler plugin falls back to stage 1, naming the jar") {
        val reason =
          ComposePreviewTasks.unsupportedCompilerPlugins(
            listOf(
              "kotlin-compose-compiler-plugin-embeddable-2.3.20.jar",
              "kotlin-allopen-compiler-plugin-embeddable-2.3.20.jar",
            ),
          )
        assertThat(reason).isNotNull()
        assertThat(reason).contains("kotlin-allopen-compiler-plugin-embeddable-2.3.20.jar")
      }

      test("the Kotlin JVM plugin's default scripting class path does not block the daemon") {
        // `kotlinCompilerPluginClasspathMain` of a plain kotlin("jvm") + Compose module, as KGP 2.4
        // resolves it: the scripting plugin and its libraries ride along on every JVM compilation.
        assertThat(
            ComposePreviewTasks.unsupportedCompilerPlugins(
              listOf(
                "kotlin-compose-compiler-plugin-embeddable-2.4.21.jar",
                "kotlin-scripting-compiler-embeddable-2.4.21.jar",
                "kotlin-scripting-compiler-impl-embeddable-2.4.21.jar",
                "kotlin-scripting-jvm-2.4.21.jar",
                "kotlin-scripting-common-2.4.21.jar",
                "kotlin-stdlib-2.4.21.jar",
                "kotlin-script-runtime-2.4.21.jar",
                "annotations-13.0.jar",
              ),
            ),
          )
          .isNull()
      }
    }
}
