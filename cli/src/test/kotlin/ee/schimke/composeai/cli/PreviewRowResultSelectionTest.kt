package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.previewdata.Capture
import ee.schimke.composeai.previewdata.CaptureResult
import ee.schimke.composeai.previewdata.PreviewInfo
import ee.schimke.composeai.previewdata.PreviewManifest
import ee.schimke.composeai.previewdata.PreviewModule
import ee.schimke.composeai.previewdata.PreviewParams
import ee.schimke.composeai.previewdata.PreviewResult
import ee.schimke.composeai.previewdata.PreviewResultBuilder
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

/**
 * A `@PreviewParameter` row id must select its row on `show` / `list` / `render`, not just `serve`.
 * The id is derived once by `PreviewParameterFanout`, carried as [CaptureResult.parameterRowId],
 * and matched by [selectRequestedResults] — the same derivation `serve` uses (pinned by
 * [serve and the rendered results agree on every row id]). Driven against a real fan-out on disk so
 * the ids are shown to survive the builder.
 */
val PreviewRowResultSelectionTest by testSuite {
  testFixture {
    object {
      val tempDir: File = Files.createTempDirectory("preview-row-selection-test").toFile()
      val json = Json { encodeDefaults = true }

      fun module(name: String = ":app"): PreviewModule =
        PreviewModule(
          gradlePath = name,
          projectDir =
            tempDir.resolve(name.trim(':')).apply {
              resolve("build/compose-previews/renders").mkdirs()
            },
        )

      fun preview(id: String, parameterized: Boolean = true) =
        PreviewInfo(
          id = id,
          functionName = id.substringBefore('_'),
          className = "com.example.PreviewsKt",
          params =
            PreviewParams(
              previewParameterProviderClassName =
                if (parameterized) "com.example.SwatchProvider" else null,
            ),
          captures = listOf(Capture(renderOutput = "renders/$id.png")),
        )

      /** Writes `previews.json` plus one PNG per [renders] leaf name, and builds the results. */
      fun results(
        module: PreviewModule,
        previews: List<PreviewInfo>,
        renders: List<String>,
      ): List<PreviewResult> {
        val dir = module.projectDir.resolve("build/compose-previews")
        dir
          .resolve("previews.json")
          .writeText(
            json.encodeToString(
              PreviewManifest.serializer(),
              PreviewManifest(module = module.gradlePath, variant = "debug", previews = previews),
            ),
          )
        renders.forEach { dir.resolve("renders/$it").writeBytes(it.toByteArray()) }
        return PreviewResultBuilder.build(
          listOf(module to PreviewResultBuilder.readManifest(module)!!),
        )
      }

      fun swatchResults(module: PreviewModule = module()): List<PreviewResult> =
        results(
          module,
          listOf(preview("Swatch")),
          listOf("Swatch_PARAM_0.png", "Swatch_PARAM_1.png", "Swatch_Crimson.png"),
        )

      fun rowIds(results: List<PreviewResult>): List<String?> = results.flatMap { r ->
        r.captures.map { it.parameterRowId }
      }
    }
  }
    .closeWith {
      tempDir.deleteRecursively()
    }
    .asContextForEach {
      /** The premise the whole fix rests on: the per-value captures carry addressable ids. */
      test("expanded fan-out captures carry their row ids") {
        assertEquals(
          listOf("Swatch_PARAM_0", "Swatch_PARAM_1", "Swatch_Crimson"),
          rowIds(swatchResults()),
        )
      }

      /** The reproduce case: `compose-preview show --id Swatch_PARAM_1`. */
      test("a row id selects exactly its row on show") {
        val filtered = FilteringCommand(listOf("--id", "Swatch_PARAM_1")).filter(swatchResults())

        assertEquals(listOf("Swatch"), filtered.map { it.id })
        assertEquals(listOf("Swatch_PARAM_1"), rowIds(filtered))
        // The back-compat mirror follows the surviving capture, or `--output` would copy another
        // row.
        assertEquals("Swatch_PARAM_1.png", File(filtered.single().pngPath!!).name)
      }

      /**
       * `list` and `render` filter through the same rule, one step earlier (no `--changed-only`).
       */
      test("a row id selects exactly its row on list and render") {
        val filtered =
          selectRequestedResults(swatchResults(), exactId = "Swatch_Crimson", filter = null)

        assertEquals(listOf("Swatch_Crimson"), rowIds(filtered))
      }

      /** Asking for the parameterized preview itself still means asking for all of its states. */
      test("the base id keeps every row") {
        val filtered = FilteringCommand(listOf("--id", "Swatch")).filter(swatchResults())

        assertEquals(
          listOf("Swatch_PARAM_0", "Swatch_PARAM_1", "Swatch_Crimson"),
          rowIds(filtered),
          "--id Swatch must not be narrowed to one row",
        )
      }

      /** `--filter` is a case-insensitive substring of the final row id, matching no base id. */
      test("a substring selector narrows to the rows it names") {
        assertEquals(
          listOf("Swatch_Crimson"),
          rowIds(FilteringCommand(listOf("--filter", "crimson")).filter(swatchResults())),
        )
        assertEquals(
          listOf("Swatch_PARAM_0", "Swatch_PARAM_1"),
          rowIds(FilteringCommand(listOf("--preview", "PARAM_")).filter(swatchResults())),
        )
      }

      /**
       * A real `Swatch_Dark` and a parameterized `Swatch` with a `Dark` value: `--id Swatch_Dark`
       * names the real preview and turns the row lane off. `--id` only; substring selectors must
       * not inherit this.
       */
      test("an exact id that names a real preview wins over a row of the same name") {
        val module = module()
        val all =
          results(
            module,
            listOf(preview("Swatch"), preview("Swatch_Dark", parameterized = false)),
            listOf("Swatch_Dark.png", "Swatch_Crimson.png"),
          )

        val filtered = FilteringCommand(listOf("--id", "Swatch_Dark")).filter(all)

        assertEquals(listOf("Swatch_Dark"), filtered.map { it.id })
        assertEquals(
          listOf<String?>(null),
          rowIds(filtered),
          "the declared preview, not Swatch's row",
        )
      }

      /**
       * A row id nothing rendered still selects nothing — the row lane is not "keep everything".
       */
      test("a row id that no fan-out produced matches nothing") {
        assertTrue(
          FilteringCommand(listOf("--id", "Swatch_Teal")).filter(swatchResults()).isEmpty(),
        )
      }

      /** The selectors intersect, so an unsatisfiable pair still selects nothing. */
      test("an intersecting filter still applies to a row id") {
        assertEquals(
          listOf("Swatch_PARAM_1"),
          rowIds(
            FilteringCommand(listOf("--id", "Swatch_PARAM_1", "--filter", "Swatch"))
              .filter(swatchResults()),
          ),
        )
        assertTrue(
          FilteringCommand(listOf("--id", "Swatch_PARAM_1", "--filter", "Unrelated"))
            .filter(swatchResults())
            .isEmpty(),
        )
      }

      /**
       * Anti-drift: `serve` routes on these ids and the result commands select on them, so a
       * disagreement would return a different row. With `Swatch` and `Swatch_Dark` both real,
       * `Swatch_Dark_Alice.png` is `Swatch_Dark`'s row, not `Swatch`'s `Dark_Alice`.
       */
      test("serve and the rendered results agree on every row id") {
        val module = module()
        val previews = listOf(preview("Swatch"), preview("Swatch_Dark"))
        val all =
          results(
            module,
            previews,
            listOf(
              "Swatch_PARAM_0.png",
              "Swatch_Crimson.png",
              "Swatch_Dark.png",
              "Swatch_Dark_Alice.png",
            ),
          )

        val claimed = ee.schimke.composeai.cli.serve.ServeParameterRows.claimedOutputs(previews)
        for (preview in previews) {
          val serveIds =
            ee.schimke.composeai.cli.serve.ServeParameterRows.rowsFor(
                preview = preview,
                moduleDir = module.projectDir,
                siblingOutputs = claimed,
              )
              .map { it.id }
          val resultIds =
            all.single { it.id == preview.id }.captures.mapNotNull { it.parameterRowId }
          assertEquals(
            serveIds,
            resultIds,
            "row ids for ${preview.id} must not depend on who asked",
          )
        }

        assertEquals(
          listOf("Swatch_PARAM_0", "Swatch_Crimson", "Swatch_Dark_Alice"),
          rowIds(all).filterNotNull(),
          "a longer-stemmed sibling owns its own fan-out on both sides",
        )
      }
    }
}

/** A command with no behaviour of its own — a seam onto the base class's `--id` filtering. */
private class FilteringCommand(args: List<String>) : Command(args) {
  override fun run() = Unit

  fun filter(all: List<PreviewResult>): List<PreviewResult> = applyFilters(all)
}
