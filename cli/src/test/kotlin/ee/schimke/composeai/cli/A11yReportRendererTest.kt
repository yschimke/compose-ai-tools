package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.previewdata.A11Y_PAYLOAD_SCHEMA_V1
import ee.schimke.composeai.previewdata.AccessibilityEntry
import ee.schimke.composeai.previewdata.AccessibilityFinding
import ee.schimke.composeai.previewdata.CaptureResult
import ee.schimke.composeai.previewdata.ExtensionPayload
import ee.schimke.composeai.previewdata.PreviewInfo
import ee.schimke.composeai.previewdata.PreviewManifest
import ee.schimke.composeai.previewdata.PreviewModule
import ee.schimke.composeai.previewdata.PreviewParams
import ee.schimke.composeai.previewdata.PreviewResult
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import kotlin.io.path.createTempDirectory
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

/**
 * Unit coverage for the a11y strategy impl. The Gradle Tooling API path (the renders that produce
 * `accessibility.json`) isn't exercised here — we point [A11yReportRenderer.load] at a synthetic
 * on-disk JSON and verify the surrounding contract: it reads via the manifest pointer, populates
 * `dataExtensions["a11y"]` (the v2 carrier), reports `hasData`, and prints what `A11yCommand` used
 * to print directly.
 */
val A11yReportRendererTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    testFixture {
      object {
        var savedOut: PrintStream? = null
        val workspace: File = createTempDirectory("a11y-renderer").toFile()
        val moduleDir: File = workspace.resolve("module").apply { mkdirs() }

        init {
          workspace.resolve("module/build/compose-previews").mkdirs()
        }

        val capturedOut: ByteArrayOutputStream = ByteArrayOutputStream()

        init {
          savedOut = System.out
          System.setOut(PrintStream(capturedOut))
        }

        fun writeReport(content: String) {
          moduleDir.resolve("build/compose-previews/accessibility.json").writeText(content)
        }

        fun module(): PreviewModule = PreviewModule(gradlePath = "sample", projectDir = moduleDir)

        fun manifest(
          reportsView: Map<String, String> = mapOf("a11y" to "accessibility.json"),
          previews: List<PreviewInfo> = emptyList(),
        ) =
          PreviewManifest(
            module = "sample",
            variant = "debug",
            previews = previews,
            dataExtensionReports = reportsView,
          )

        fun previewResult(id: String) =
          PreviewResult(
            id = id,
            module = "sample",
            functionName = id,
            className = "com.example.${id}Kt",
            sourceFile = null,
            params = PreviewParams(),
            captures = listOf(CaptureResult()),
          )

        /**
         * Build a `dataExtensions["a11y"]` payload with the given findings — the v2 way to attach
         * findings to a test fixture. Used in place of the dropped `copy(a11yFindings = ...)`.
         */
        fun PreviewResult.withA11yFindings(vararg findings: AccessibilityFinding): PreviewResult {
          val entry = AccessibilityEntry(previewId = id, findings = findings.toList())
          val payload =
            ExtensionPayload(
              schema = A11Y_PAYLOAD_SCHEMA_V1,
              payload = Json.encodeToJsonElement(AccessibilityEntry.serializer(), entry),
            )
          return copy(dataExtensions = dataExtensions + ("a11y" to payload))
        }
      }
    }
      .closeWith {
        savedOut?.let { System.setOut(it) }
        workspace.deleteRecursively()
      }
      .asContextForEach {
        test("load returns enabled modules and annotate fills findings") {
          writeReport(
            """
            {
              "module": "sample",
              "entries": [
                {
                  "previewId": "Foo",
                  "findings": [
                    {"level": "ERROR", "type": "TouchTargetSize",
                     "message": "24x24 below 48dp", "viewDescription": "Button"}
                  ]
                }
              ]
            }
            """
              .trimIndent(),
          )

          val renderer = A11yReportRenderer()
          val enabled = renderer.load(listOf(module() to manifest()), verbose = false)
          assertEquals(setOf("sample"), enabled)

          val foo = renderer.annotate(previewResult("Foo"), module())
          val fooEntry = foo.a11yEntry() ?: error("expected a11y entry on Foo")
          assertEquals(1, fooEntry.findings.size)
          assertEquals("ERROR", fooEntry.findings.first().level)
          assertTrue(renderer.hasData(foo))

          // Same module, different preview that has no entry in accessibility.json: the carrier
          // still
          // gets populated with an empty-findings entry (the "checks ran, found nothing" signal) so
          // downstream `hasData` returns true.
          val bar = renderer.annotate(previewResult("Bar"), module())
          assertEquals(emptyList(), bar.a11yEntry()?.findings)
          assertTrue(renderer.hasData(bar))
        }

        test("a partial report does not certify the previews it never checked") {
          // What a narrowed `compose-preview a11y --id Foo` leaves on disk (#3742). The empty-entry
          // fallback above is the right answer for a report that covers the module; here it would
          // manufacture a clean row for a preview ATF never rendered.
          writeReport(
            """
            {
              "module": "sample",
              "partial": true,
              "entries": [{"previewId": "Foo", "findings": []}]
            }
            """
              .trimIndent(),
          )

          val renderer = A11yReportRenderer()
          renderer.load(listOf(module() to manifest()), verbose = false)

          val foo = renderer.annotate(previewResult("Foo"), module())
          assertEquals(
            emptyList(),
            foo.a11yEntry()?.findings,
            "the fetched preview still reads clean",
          )
          assertTrue(renderer.hasData(foo))

          val bar = renderer.annotate(previewResult("Bar"), module())
          assertNull(bar.dataExtensions["a11y"], "an unchecked preview gets no carrier")
          assertFalse(
            renderer.hasData(bar),
            "null a11yEntry is the established 'checks didn't run'",
          )
        }

        test("an opted out preview helper receives no a11y carrier") {
          writeReport(
            """
            {
              "module": "sample",
              "entries": [{"previewId": "ButtonPreview", "findings": []}]
            }
            """
              .trimIndent(),
          )
          val helper =
            PreviewInfo(
              id = "ColorSchemeSpecimenPreview",
              functionName = "ColorSchemeSpecimenPreview",
              className = "com.example.PreviewsKt",
              includeInA11y = false,
            )
          val renderer = A11yReportRenderer()
          renderer.load(listOf(module() to manifest(previews = listOf(helper))), verbose = false)

          val result = renderer.annotate(previewResult(helper.id), module())

          assertNull(result.dataExtensions["a11y"])
          assertFalse(renderer.hasData(result))
        }

        test("module without a11y pointer is not annotated") {
          val renderer = A11yReportRenderer()
          renderer.load(listOf(module() to manifest(reportsView = emptyMap())), verbose = false)

          val result = renderer.annotate(previewResult("Foo"), module())
          assertNull(result.dataExtensions["a11y"])
          assertFalse(renderer.hasData(result))
        }

        /**
         * Locks in the `dataExtensions["a11y"]` carrier shape — schema string pinned, decoded body
         * matches the v1 `AccessibilityEntry`. External consumers (contrib scripting, third-party
         * tooling) read this path.
         */
        test(
          "annotate populates the dataExtensions a11y carrier with the AccessibilityEntry payload",
        ) {
          writeReport(
            """
            {
              "module": "sample",
              "entries": [
                {
                  "previewId": "Foo",
                  "annotatedPath": "annotated/Foo.a11y.png",
                  "findings": [
                    {"level": "ERROR", "type": "TouchTargetSize",
                     "message": "24x24 below 48dp"}
                  ]
                }
              ]
            }
            """
              .trimIndent(),
          )

          val renderer = A11yReportRenderer()
          renderer.load(listOf(module() to manifest()), verbose = false)
          val foo = renderer.annotate(previewResult("Foo"), module())

          val payload =
            foo.dataExtensions["a11y"] ?: error("expected dataExtensions[\"a11y\"] populated")
          assertEquals(A11Y_PAYLOAD_SCHEMA_V1, payload.schema)
          val decoded = Json.decodeFromJsonElement(AccessibilityEntry.serializer(), payload.payload)
          assertEquals("Foo", decoded.previewId)
          assertEquals(1, decoded.findings.size)
          assertEquals("ERROR", decoded.findings.first().level)
        }

        test("printAll renders findings count and per-row block") {
          writeReport(
            """
            {
              "module": "sample",
              "entries": [
                {
                  "previewId": "Foo",
                  "annotatedPath": "annotated/Foo.a11y.png",
                  "findings": [
                    {"level": "ERROR", "type": "TouchTargetSize",
                     "message": "24x24 below 48dp", "viewDescription": "Button"},
                    {"level": "WARNING", "type": "TextContrast",
                     "message": "Contrast 3.8:1 below 4.5:1"}
                  ]
                }
              ]
            }
            """
              .trimIndent(),
          )
          // annotated PNG resolves relative to the report file's parent, so place a file there.
          moduleDir.resolve("build/compose-previews/annotated").mkdirs()
          moduleDir.resolve("build/compose-previews/annotated/Foo.a11y.png").writeText("png")

          val renderer = A11yReportRenderer()
          renderer.load(listOf(module() to manifest()), verbose = false)
          val foo = renderer.annotate(previewResult("Foo"), module())

          renderer.printAll(listOf(foo))
          val output = capturedOut.toString()

          assertTrue("2 accessibility finding(s)" in output, "expected total count, got:\n$output")
          assertTrue("[ERROR] Foo · TouchTargetSize" in output, "missing ERROR row:\n$output")
          assertTrue("[WARNING] Foo · TextContrast" in output, "missing WARNING row:\n$output")
          assertTrue("annotated: " in output, "missing annotated PNG hint:\n$output")
          // Annotated path should print exactly once per preview, not per finding.
          assertEquals(1, output.lines().count { it.startsWith("      annotated:") })
        }

        test("thresholdExitCode trips on errors and ignores warnings unless requested") {
          val renderer = A11yReportRenderer()
          val errorRow =
            previewResult("Foo")
              .withA11yFindings(AccessibilityFinding(level = "ERROR", type = "X", message = "x"))
          val warningRow =
            previewResult("Bar")
              .withA11yFindings(AccessibilityFinding(level = "WARNING", type = "Y", message = "y"))

          assertEquals(2, renderer.thresholdExitCode(listOf(errorRow), failOn = "errors"))
          assertNull(renderer.thresholdExitCode(listOf(warningRow), failOn = "errors"))
          assertEquals(2, renderer.thresholdExitCode(listOf(warningRow), failOn = "warnings"))
          assertNull(renderer.thresholdExitCode(listOf(errorRow), failOn = "none"))
          assertNull(renderer.thresholdExitCode(listOf(errorRow), failOn = null))
          assertEquals(
            EXIT_UNKNOWN_FAIL_ON,
            renderer.thresholdExitCode(listOf(errorRow), failOn = "bogus"),
          )
        }
      }
  }
