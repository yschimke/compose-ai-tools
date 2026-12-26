package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.previewdata.Capture
import ee.schimke.composeai.previewdata.CaptureResult
import ee.schimke.composeai.previewdata.PreviewDataProduct
import ee.schimke.composeai.previewdata.PreviewInfo
import ee.schimke.composeai.previewdata.PreviewManifest
import ee.schimke.composeai.previewdata.PreviewModule
import ee.schimke.composeai.previewdata.PreviewResult
import ee.schimke.composeai.previewdata.ScrollCapture
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

val PreviewListResponseTest by testSuite {
  test("envelope pins schema and round-trips captures") {
    val response =
      PreviewListResponse(
        previews =
          listOf(
            PreviewResult(
              id = "Preview_A",
              module = "sample-android",
              projectDirectory = "/workspace/components/sample-android",
              functionName = "PreviewA",
              className = "com.example.PreviewsKt",
              sourceFile = "Previews.kt",
              captures =
                listOf(
                  CaptureResult(
                    advanceTimeMillis = 0L,
                    pngPath = "/abs/A_TIME_0ms.png",
                    sha256 = "deadbeef",
                    changed = true,
                  ),
                  CaptureResult(
                    advanceTimeMillis = 500L,
                    pngPath = "/abs/A_TIME_500ms.png",
                    sha256 = "feedface",
                    changed = false,
                  ),
                ),
              pngPath = "/abs/A_TIME_0ms.png",
              sha256 = "deadbeef",
              changed = true,
            ),
          ),
        counts = PreviewCounts(total = 1, changed = 1, unchanged = 0, missing = 0),
      )

    val text = json.encodeToString(PreviewListResponse.serializer(), response)
    val parsed = json.decodeFromString(PreviewListResponse.serializer(), text)
    assertEquals(response, parsed)

    // Schema is the agent contract — keep it greppable without parsing.
    assertTrue("\"schema\":\"$SHOW_LIST_SCHEMA\"" in text)
    // Multi-capture fan-out is faithfully serialised.
    assertEquals(2, parsed.previews.single().captures.size)
    assertEquals(500L, parsed.previews.single().captures[1].advanceTimeMillis)
    assertEquals(
      "/workspace/components/sample-android",
      parsed.previews.single().projectDirectory,
    )
  }

  test("default schema field pins to compose-preview-show v2") {
    // Bumped from v1 to v2 when `PreviewResult.a11yFindings` + `a11yAnnotatedPath` were
    // dropped from the wire format — agents that read either field break here, that's the
    // point. Findings + annotated path now live on `dataExtensions["a11y"]` (see
    // `A11yReportRendererTest`).
    val response = PreviewListResponse(previews = emptyList())
    assertEquals("compose-preview-show/v2", response.schema)
  }

  test("brief response drops null and default fields") {
    // encodeDefaults=false on the brief encoder is the lever that makes
    // this work — verify it actually fires.
    val response =
      BriefPreviewListResponse(
        previews =
          listOf(
            BriefPreviewResult(
              id = "P",
              captures = listOf(BriefCapture(png = "/p.png", sha = "abcdef012345", changed = true)),
            ),
          ),
        counts = PreviewCounts(total = 1, changed = 1, unchanged = 0, missing = 0),
      )
    val brief = Json.encodeToString(BriefPreviewListResponse.serializer(), response)

    // Schema and core fields are present.
    assertTrue(""""schema":"$SHOW_LIST_BRIEF_SCHEMA"""" in brief)
    assertTrue(""""id":"P"""" in brief)
    assertTrue(""""png":"/p.png"""" in brief)
    // Nulls / unspecified optionals are absent.
    assertTrue("\"module\"" !in brief)
    assertTrue("\"a11y\"" !in brief)
    assertTrue("\"time\"" !in brief)
    assertTrue("\"scroll\"" !in brief)
  }

  test("manifest with old-shape renderOutput still parses via ignoreUnknownKeys") {
    // Pre-multi-capture manifests had `renderOutput` directly on
    // `PreviewInfo`. New CLI types don't carry that field; verify they
    // still parse without throwing (it's just dropped).
    val legacy =
      """
      {
        "module":"m",
        "variant":"debug",
        "previews":[{
          "id":"X","functionName":"X","className":"K",
          "params":{"name":null,"group":"g"},
          "renderOutput":"renders/X.png"
        }]
      }
      """
        .trimIndent()
    val parsed = json.decodeFromString(PreviewManifest.serializer(), legacy)
    assertEquals("X", parsed.previews.single().id)
    assertEquals("g", parsed.previews.single().params.group)
    // Default capture list is a single empty capture.
    assertEquals(1, parsed.previews.single().captures.size)
  }

  test("scroll artifact data products surface as preview captures") {
    val projectDir = Files.createTempDirectory("preview-result-test").toFile()
    // `@ScrollingPreview(modes = [LONG])` with nothing else now produces a manifest with NO
    // static capture and just the data product (issue #1524). The data product surfaces as
    // the result's single capture.
    val long =
      projectDir.resolve("build/compose-previews/data/render-scroll-long/LongPreview.png").also {
        it.parentFile.mkdirs()
        it.writeBytes(byteArrayOf(4, 5, 6))
      }
    val manifest =
      PreviewManifest(
        module = "app",
        variant = "debug",
        previews =
          listOf(
            PreviewInfo(
              id = "com.example.LongPreview",
              functionName = "LongPreview",
              className = "com.example.PreviewsKt",
              captures = emptyList(),
              dataProducts =
                listOf(
                  PreviewDataProduct(
                    kind = "render/scroll/long",
                    output = "data/render-scroll-long/${long.name}",
                    mediaTypes = listOf("image/png"),
                    scroll = ScrollCapture(mode = "LONG"),
                  ),
                ),
            ),
          ),
      )

    val result =
      PreviewListResponseResultHarness()
        .results(PreviewModule("app", projectDir), manifest)
        .single()

    assertEquals(long.canonicalFile.absolutePath, result.pngPath)
    assertEquals(1, result.captures.size)
    assertEquals(long.canonicalFile.absolutePath, result.captures.single().pngPath)
    assertEquals("LONG", result.captures.single().scroll?.mode)
  }

  test("missing scroll artifact data products keep static preview capture") {
    val projectDir = Files.createTempDirectory("preview-result-test").toFile()
    val clean =
      projectDir.resolve("build/compose-previews/renders/LongPreview.png").also {
        it.parentFile.mkdirs()
        it.writeBytes(byteArrayOf(1, 2, 3))
      }
    val manifest =
      PreviewManifest(
        module = "app",
        variant = "debug",
        previews =
          listOf(
            PreviewInfo(
              id = "com.example.LongPreview",
              functionName = "LongPreview",
              className = "com.example.PreviewsKt",
              captures = listOf(Capture(renderOutput = "renders/${clean.name}")),
              dataProducts =
                listOf(
                  PreviewDataProduct(
                    kind = "render/scroll/long",
                    output = "data/render-scroll-long/${clean.name}",
                    mediaTypes = listOf("image/png"),
                    scroll = ScrollCapture(mode = "LONG"),
                  ),
                ),
            ),
          ),
      )

    val result =
      PreviewListResponseResultHarness()
        .results(PreviewModule("app", projectDir), manifest)
        .single()

    assertEquals(clean.canonicalFile.absolutePath, result.pngPath)
    assertEquals(1, result.captures.size)
    assertEquals(clean.canonicalFile.absolutePath, result.captures.single().pngPath)
    assertEquals(null, result.captures.single().scroll)
  }
}

private val json = Json {
  prettyPrint = false
  encodeDefaults = true
  ignoreUnknownKeys = true
}

private class PreviewListResponseResultHarness : Command(emptyList()) {
  override fun run() = Unit

  fun results(module: PreviewModule, manifest: PreviewManifest): List<PreviewResult> =
    buildResults(listOf(module to manifest))
}
