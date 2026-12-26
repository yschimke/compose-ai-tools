package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import kotlin.test.assertFailsWith

val PreviewDiscoveryCliTest by testSuite {
  testFixture {
    object {
      val baseArgs =
        arrayOf("--module", "m", "--variant", "v", "--project-directory", "/proj", "--out", "/out")
    }
  }
    .asContextForEach {
      test("parse fills every Input field from the canonical arg shape") {
        val parsed =
          PreviewDiscoveryCli.parse(
            arrayOf(
              "--classes",
              "/tmp/a${File.pathSeparator}/tmp/b",
              "--dependency-jars",
              "/tmp/c.jar",
              "--source-files",
              "/tmp/x.kt${File.pathSeparator}/tmp/y.kt",
              "--module",
              ":app",
              "--variant",
              "debug",
              "--project-directory",
              "/tmp/project",
              "--fail-on-empty",
              "--out",
              "/tmp/previews.json",
            ),
          )

        assertThat(parsed.input.classDirs.map { it.path })
          .containsExactly("/tmp/a", "/tmp/b")
          .inOrder()
        assertThat(parsed.input.dependencyJars.map { it.path }).containsExactly("/tmp/c.jar")
        assertThat(parsed.input.sourceFiles.map { it.path })
          .containsExactly("/tmp/x.kt", "/tmp/y.kt")
          .inOrder()
        assertThat(parsed.input.moduleName).isEqualTo(":app")
        assertThat(parsed.input.variantName).isEqualTo("debug")
        assertThat(parsed.input.projectDirectory.path).isEqualTo("/tmp/project")
        assertThat(parsed.input.failOnEmpty).isTrue()
        assertThat(parsed.outFile.path).isEqualTo("/tmp/previews.json")
      }

      test("repeated --classes accumulates") {
        val parsed =
          PreviewDiscoveryCli.parse(
            arrayOf(
              "--classes",
              "/a",
              "--classes",
              "/b",
              "--module",
              "m",
              "--variant",
              "v",
              "--project-directory",
              "/proj",
              "--out",
              "/out",
            ),
          )

        assertThat(parsed.input.classDirs.map { it.path }).containsExactly("/a", "/b").inOrder()
      }

      test("project jars remain separate from filtered dependencies") {
        val parsed =
          PreviewDiscoveryCli.parse(
            baseArgs +
              arrayOf(
                "--project-jars",
                "/app.jar${File.pathSeparator}/generated.jar",
                "--project-jars",
                "/other.jar",
                "--dependency-jars",
                "/runtime.jar",
              ),
          )
        assertThat(parsed.input.projectClassJars.map { it.path })
          .containsExactly("/app.jar", "/generated.jar", "/other.jar")
          .inOrder()
        assertThat(parsed.input.dependencyJars.map { it.path }).containsExactly("/runtime.jar")
      }

      test("--fail-on-empty defaults to false when absent") {
        val parsed =
          PreviewDiscoveryCli.parse(
            arrayOf(
              "--module",
              "m",
              "--variant",
              "v",
              "--project-directory",
              "/proj",
              "--out",
              "/out",
            ),
          )
        assertThat(parsed.input.failOnEmpty).isFalse()
      }

      test("--catalog-render-supported defaults to true (Android semantics)") {
        assertThat(PreviewDiscoveryCli.parse(baseArgs).input.catalogRenderSupported).isTrue()
      }

      test("--catalog-render-supported false marks the desktop backend") {
        val parsed =
          PreviewDiscoveryCli.parse(baseArgs + arrayOf("--catalog-render-supported", "false"))
        assertThat(parsed.input.catalogRenderSupported).isFalse()
      }

      test("--catalog-render-supported rejects a non-boolean value") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(baseArgs + arrayOf("--catalog-render-supported", "maybe"))
          }
        assertThat(error.message).contains("must be 'true' or 'false'")
      }

      test(
        "--animated-preview-apng-supported defaults to false (pre-3_13 Android renderer writes GIF)",
      ) {
        assertThat(PreviewDiscoveryCli.parse(baseArgs).input.animatedPreviewApngSupported).isFalse()
      }

      test("--animated-preview-apng-supported true marks a backend that honours the format") {
        val parsed =
          PreviewDiscoveryCli.parse(baseArgs + arrayOf("--animated-preview-apng-supported", "true"))
        assertThat(parsed.input.animatedPreviewApngSupported).isTrue()
      }

      test("--animated-preview-apng-supported rejects a non-boolean value") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(
              baseArgs + arrayOf("--animated-preview-apng-supported", "apng"),
            )
          }
        assertThat(error.message).contains("must be 'true' or 'false'")
      }

      test("--wear defaults to false (non-Wear backend)") {
        assertThat(PreviewDiscoveryCli.parse(baseArgs).input.isWear).isFalse()
      }

      test("--wear true opts a non-Gradle Wear target into wear-density retargeting") {
        assertThat(PreviewDiscoveryCli.parse(baseArgs + arrayOf("--wear", "true")).input.isWear)
          .isTrue()
      }

      test("--wear rejects a non-boolean value") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(baseArgs + arrayOf("--wear", "watch"))
          }
        assertThat(error.message).contains("must be 'true' or 'false'")
      }

      test("--retarget-wear-previews defaults to true") {
        assertThat(PreviewDiscoveryCli.parse(baseArgs).input.retargetWearPreviews).isTrue()
      }

      test(
        "--retarget-wear-previews false opts a Wear widget module out of the watch-canvas retarget",
      ) {
        val parsed =
          PreviewDiscoveryCli.parse(
            baseArgs + arrayOf("--wear", "true", "--retarget-wear-previews", "false"),
          )
        assertThat(parsed.input.isWear).isTrue()
        assertThat(parsed.input.retargetWearPreviews).isFalse()
      }

      test("--retarget-wear-previews rejects a non-boolean value") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(baseArgs + arrayOf("--retarget-wear-previews", "sometimes"))
          }
        assertThat(error.message).contains("must be 'true' or 'false'")
      }

      test("missing --module errors with a clear message") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(
              arrayOf("--variant", "v", "--project-directory", "/p", "--out", "/o"),
            )
          }
        assertThat(error.message).contains("--module is required")
      }

      test("unknown argument errors") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(arrayOf("--bogus", "v"))
          }
        assertThat(error.message).contains("--bogus")
      }

      test("flag without value errors") {
        val error =
          assertFailsWith<PreviewDiscoveryCli.ArgError> {
            PreviewDiscoveryCli.parse(arrayOf("--module"))
          }
        assertThat(error.message).contains("--module requires a value")
      }

      test("splitPathList drops empties so build-system-passed empty inputs are harmless") {
        val parsed =
          PreviewDiscoveryCli.parse(
            arrayOf(
              // Bazel `$(locations …)` substitutions can produce an empty leading segment when the
              // input set is empty — the CLI must tolerate that without spurious File("") entries.
              "--classes",
              "${File.pathSeparator}/a${File.pathSeparator}${File.pathSeparator}/b",
              "--module",
              "m",
              "--variant",
              "v",
              "--project-directory",
              "/p",
              "--out",
              "/o",
            ),
          )
        assertThat(parsed.input.classDirs.map { it.path }).containsExactly("/a", "/b").inOrder()
      }
    }
}
