package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val PinCommandTest by testSuite {
  testFixture {
    object {
      val tempDirs = mutableListOf<File>()

      fun tempDir(): File =
        Files.createTempDirectory("compose-preview-pin-cmd-").toFile().also { tempDirs += it }

      fun run(
        args: List<String>,
        root: File,
        cliVersion: String = "1.1.0",
        // Defaults to [cliVersion], which is the state on every release that publishes to Central.
        // The tests that pass it separately are the ones covering a release that did not.
        mavenLineVersion: String = cliVersion,
      ): Sink {
        val sink = Sink()
        PinCommand(
            args = args,
            projectRoot = root,
            cliVersion = cliVersion,
            mavenLineVersion = mavenLineVersion,
            env = { null },
            stdout = { sink.out += it },
            stderr = { sink.err += it },
          )
          .run()
        return sink
      }
    }
  }
    .closeWith {
      tempDirs.forEach { it.deleteRecursively() }
    }
    .asContextForEach {
      test("bare pin reports that nothing is pinned") {
        val sink = run(emptyList(), tempDir())
        val text = sink.out.joinToString("\n")
        assertTrue(text.contains("No version pin"), text)
        assertTrue(text.contains("1.1.0"), text)
      }

      test("pin --cli writes the running CLI version") {
        val root = tempDir()
        run(listOf("--cli"), root, cliVersion = "1.1.0")
        assertEquals("1.1.0", readGradlePropertiesPin(root))
      }

      test("pin --cli writes the Maven line, not the CLI's own version") {
        // The distinction only exists on a release whose Central publish `maven-publish-guard`
        // skipped: the CLI is 1.1.0 but no artifact was published at 1.1.0, so a pin naming it
        // resolves nothing. What `--cli` means to a user — "make this project use my CLI" — is
        // satisfied by the version that CLI actually injects, which is the Maven line.
        val root = tempDir()
        run(listOf("--cli"), root, cliVersion = "1.1.0", mavenLineVersion = "1.0.9")
        assertEquals("1.0.9", readGradlePropertiesPin(root))
      }

      test("an explicit version always wins over the Maven line") {
        // `--cli` is the only path that substitutes anything. A version the user typed is written
        // verbatim, whether or not it is the one this CLI would have chosen.
        val root = tempDir()
        run(listOf("1.2.3"), root, cliVersion = "1.1.0", mavenLineVersion = "1.0.9")
        assertEquals("1.2.3", readGradlePropertiesPin(root))
      }

      test("pin with an explicit version writes it and strips a leading v") {
        val root = tempDir()
        run(listOf("v1.0.5"), root)
        assertEquals("1.0.5", readGradlePropertiesPin(root))
      }

      test("bare pin reports the pin and its source") {
        val root = tempDir()
        File(root, "gradle.properties").writeText("composePreview.version=1.0.5\n")
        val sink = run(emptyList(), root, cliVersion = "1.1.0")
        val text = sink.out.joinToString("\n")
        assertTrue(text.contains("1.0.5"), text)
        assertTrue(text.contains("gradle.properties"), text)
        // The CLI disagrees with the pin, so the report says so.
        assertTrue(sink.err.any { it.contains("1.0.5") && it.contains("1.1.0") }, "${sink.err}")
      }

      test("writing a pin does not also emit the skew warning") {
        // The user just said which version they want; warning in the same breath reads as failure.
        val root = tempDir()
        val sink = run(listOf("1.0.5"), root, cliVersion = "1.1.0")
        assertTrue(sink.err.none { it.contains("compose-preview note") }, "${sink.err}")
        assertTrue(sink.err.none { it.contains("compose-preview warning") }, "${sink.err}")
      }

      test("pin --remove clears the pin") {
        val root = tempDir()
        File(root, "gradle.properties").writeText("a=1\ncomposePreview.version=1.0.5\n")
        run(listOf("--remove"), root)
        assertEquals(null, readGradlePropertiesPin(root))
        assertTrue(File(root, "gradle.properties").readText().contains("a=1"))
      }

      test("--remove says so when a catalog pin still keeps the project pinned") {
        // `pin` never rewrites a catalog, so "removed" alone would be a lie the next command
        // exposes.
        val root = tempDir()
        File(root, "gradle.properties").writeText("composePreview.version=1.0.5\n")
        File(root, "gradle").mkdirs()
        File(root, "gradle/libs.versions.toml")
          .writeText("[versions]\ncomposePreviewCli = \"1.0.0\"\n")
        val sink = run(listOf("--remove"), root)
        assertEquals(null, readGradlePropertiesPin(root))
        val err = sink.err.joinToString("\n")
        assertTrue(err.contains("still pinned to 1.0.0"), err)
        assertTrue(err.contains("by hand"), err)
        // …and the report agrees rather than claiming the project is unpinned.
        assertTrue(sink.out.joinToString("\n").contains("1.0.0"), "${sink.out}")
      }

      test("--json reports the resolved state") {
        val root = tempDir()
        File(root, "gradle.properties").writeText("composePreview.version=1.0.5\n")
        val sink = run(listOf("--json"), root, cliVersion = "1.1.0")
        val json = sink.out.joinToString("\n")
        assertTrue(json.contains("\"pinned\": true"), json)
        assertTrue(json.contains("\"version\": \"1.0.5\""), json)
        assertTrue(json.contains("\"cliVersion\": \"1.1.0\""), json)
        assertTrue(json.contains("\"matchesCli\": false"), json)
      }

      test("--json on an unpinned project reports nulls and a matching CLI") {
        val sink = run(listOf("--json"), tempDir(), cliVersion = "1.1.0")
        val json = sink.out.joinToString("\n")
        assertTrue(json.contains("\"pinned\": false"), json)
        assertTrue(json.contains("\"version\": null"), json)
        // Nothing to disagree with, so an unpinned project is never "mismatched".
        assertTrue(json.contains("\"matchesCli\": true"), json)
      }

      test("a written pin is what auto-inject then injects") {
        // The end-to-end promise of the feature: pin, then every Gradle invocation applies that
        // plugin.
        val root = tempDir()
        val storage = tempDir()
        run(listOf("0.9.9"), root)
        val args =
          autoInjectInitScriptArgs(
            args = emptyList(),
            storageDir = storage,
            env = { null },
            projectRoot = root,
            stderr = {},
          )
        assertFalse(args.isEmpty(), "expected auto-inject to stay on")
        assertTrue(File(args[1]).readText().contains("val pluginVersion = \"0.9.9\""))
      }
    }
}

private class Sink {
  val out = mutableListOf<String>()
  val err = mutableListOf<String>()
}
