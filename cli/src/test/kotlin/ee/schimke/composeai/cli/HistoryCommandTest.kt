package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.history.HistoryEntry
import ee.schimke.composeai.daemon.history.HistorySourceInfo
import ee.schimke.composeai.daemon.history.LocalFsHistorySource
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import javax.imageio.ImageIO
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Coverage for `compose-preview history list|read|diff` over a seeded local FS archive. */
val HistoryCommandTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    testFixture {
      object {
        var savedOut: PrintStream? = null
        val historyDir: Path = Files.createTempDirectory("history-cmd-test")
        val capturedOut: ByteArrayOutputStream = ByteArrayOutputStream()

        init {
          savedOut = System.out
          System.setOut(PrintStream(capturedOut))
        }

        fun output(): String = capturedOut.toString()

        /** Seeds one entry; returns its id. */
        fun seed(
          id: String,
          previewId: String,
          bytes: ByteArray,
          timestamp: String,
          a11yHierarchy: Boolean = false,
          semantics: JsonElement? = null,
          a11yAtf: JsonElement? = null,
          theme: JsonElement? = null,
        ): String {
          val source = LocalFsHistorySource(historyDir)
          val entry =
            HistoryEntry(
              id = id,
              previewId = previewId,
              module = ":t",
              timestamp = timestamp,
              pngHash = LocalFsHistorySource.sha256Hex(bytes),
              pngSize = bytes.size.toLong(),
              pngPath = "$id.png",
              producer = "daemon",
              trigger = "renderNow",
              source = HistorySourceInfo(kind = "fs", id = "fs:${historyDir.toAbsolutePath()}"),
              renderTookMs = 1L,
              a11yHierarchy =
                if (a11yHierarchy)
                  Json.parseToJsonElement(
                    """{"nodes":[{"label":"x","boundsInScreen":"0,0,1,1"}]}""",
                  )
                else null,
              semantics = semantics,
              a11yAtf = a11yAtf,
              theme = theme,
            )
          source.write(entry, bytes)
          return id
        }

        fun themePayload(primary: String): JsonElement =
          Json.parseToJsonElement(
            """{"resolvedTokens":{"colorScheme":{"primary":"$primary"},"typography":{},"shapes":{}},"consumers":[]}""",
          )

        fun semanticsPayload(text: String): JsonElement =
          Json.parseToJsonElement(
            """{"root":{"nodeId":"1","boundsInRoot":"0,0,100,50","testTag":"greeting","text":"$text"}}""",
          )

        /** A solid 8×8 opaque PNG of [rgb] (`0xRRGGBB`). */
        fun solidPng(rgb: Int): ByteArray = pngOf { _, _ -> rgb }

        /** An 8×8 opaque PNG sampling [rgbAt] (`0xRRGGBB`) per pixel. */
        fun pngOf(rgbAt: (x: Int, y: Int) -> Int): ByteArray {
          val img = BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB)
          for (y in 0 until 8) for (x in 0 until 8) img.setRGB(x, y, rgbAt(x, y))
          return ByteArrayOutputStream().use { out ->
            ImageIO.write(img, "png", out)
            out.toByteArray()
          }
        }
      }
    }
      .closeWith {
        savedOut?.let { System.setOut(it) }
        historyDir.toFile().deleteRecursively()
      }
      .asContextForEach {
        test("list --json emits versioned envelope newest-first") {
          seed(
            "20260430-100000-aaaaaaaa",
            "com.example.A",
            "v1".toByteArray(),
            "2026-04-30T10:00:00Z",
          )
          seed(
            "20260430-100100-bbbbbbbb",
            "com.example.A",
            "v2".toByteArray(),
            "2026-04-30T10:01:00Z",
          )

          HistoryCommand(listOf("list", "--history-dir", historyDir.toString(), "--json")).run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(JsonPrimitive(HistoryCommand.HISTORY_SCHEMA), payload["schema"])
          assertEquals(2, payload["total"]?.jsonPrimitive?.content?.toInt())
          val ids =
            payload["entries"]!!.jsonArray.map { it.jsonObject["id"]?.jsonPrimitive?.content }
          assertEquals(
            listOf("20260430-100100-bbbbbbbb", "20260430-100000-aaaaaaaa"),
            ids,
            "newest-first",
          )
        }

        test("read --json returns metadata, pngPath and dataProducts") {
          val id =
            seed(
              "20260430-100000-cccccccc",
              "com.example.Card",
              "x".toByteArray(),
              "2026-04-30T10:00:00Z",
              a11yHierarchy = true,
            )

          HistoryCommand(listOf("read", id, "--history-dir", historyDir.toString(), "--json")).run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(JsonPrimitive(HistoryCommand.HISTORY_SCHEMA), payload["schema"])
          assertEquals(id, payload["entry"]!!.jsonObject["id"]?.jsonPrimitive?.content)
          assertTrue(payload["pngPath"]?.jsonPrimitive?.content?.endsWith(".png") == true)
          val data = payload["dataProducts"]!!.jsonArray.map { it.jsonPrimitive.content }
          assertTrue("a11y/hierarchy" in data, "expected a11y/hierarchy in $data")
        }

        test("diff --json reports pngHashChanged for differing renders") {
          val from =
            seed(
              "20260430-100000-d0d0d0d0",
              "com.example.A",
              "v1".toByteArray(),
              "2026-04-30T10:00:00Z",
            )
          val to =
            seed(
              "20260430-100100-e1e1e1e1",
              "com.example.A",
              "v2".toByteArray(),
              "2026-04-30T10:01:00Z",
            )

          HistoryCommand(listOf("diff", from, to, "--history-dir", historyDir.toString(), "--json"))
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(JsonPrimitive(HistoryCommand.HISTORY_SCHEMA), payload["schema"])
          assertEquals(true, payload["pngHashChanged"]?.jsonPrimitive?.content?.toBoolean())
        }

        test("diff --mode pixel reports diffPx and ssim and writes a marked PNG") {
          // 8×8 all-black vs. top 4 rows white → exactly 32/64 pixels differ.
          val from =
            seed(
              "20260430-100000-aa00aa00",
              "com.example.A",
              solidPng(0x000000),
              "2026-04-30T10:00:00Z",
            )
          val to =
            seed(
              "20260430-100100-bb11bb11",
              "com.example.A",
              pngOf { _, y -> if (y < 4) 0xFFFFFF else 0x000000 },
              "2026-04-30T10:01:00Z",
            )

          HistoryCommand(
              listOf(
                "diff",
                from,
                to,
                "--mode",
                "pixel",
                "--history-dir",
                historyDir.toString(),
                "--json",
              ),
            )
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals("pixel", payload["mode"]?.jsonPrimitive?.content)
          assertEquals(32L, payload["diffPx"]?.jsonPrimitive?.content?.toLong())
          assertTrue((payload["ssim"]?.jsonPrimitive?.content?.toDouble() ?: 1.0) < 0.99)
          val diffPngPath = payload["diffPngPath"]!!.jsonPrimitive.content
          assertTrue(diffPngPath.contains(".diffs"), "diff PNG under .diffs/: $diffPngPath")
          assertTrue(Files.exists(Path.of(diffPngPath)), "diff PNG written")
        }

        test("diff --mode semantics reports field changes on the same node") {
          val from =
            seed(
              "20260430-100000-5e11a000",
              "com.example.A",
              "v1".toByteArray(),
              "2026-04-30T10:00:00Z",
              semantics = semanticsPayload("Hello"),
            )
          val to =
            seed(
              "20260430-100100-5e11b111",
              "com.example.A",
              "v2".toByteArray(),
              "2026-04-30T10:01:00Z",
              semantics = semanticsPayload("World"),
            )

          HistoryCommand(
              listOf(
                "diff",
                from,
                to,
                "--mode",
                "semantics",
                "--history-dir",
                historyDir.toString(),
                "--json",
              ),
            )
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals("semantics", payload["mode"]?.jsonPrimitive?.content)
          val delta = payload["semanticsDelta"]!!.jsonObject
          assertEquals("compose-semantics-diff/v1", delta["schema"]?.jsonPrimitive?.content)
          val changed = delta["changed"]!!.jsonArray
          assertEquals(1, changed.size)
          val change = changed[0].jsonObject["changes"]!!.jsonArray[0].jsonObject
          assertEquals("text", change["field"]?.jsonPrimitive?.content)
          assertEquals("Hello", change["from"]?.jsonPrimitive?.content)
          assertEquals("World", change["to"]?.jsonPrimitive?.content)
        }

        test("diff --mode data rolls up semantics and theme deltas") {
          val from =
            seed(
              "20260430-100000-da7a0000",
              "com.example.A",
              "v1".toByteArray(),
              "2026-04-30T10:00:00Z",
              semantics = semanticsPayload("Hello"),
              theme = themePayload("0xFF6750A4"),
            )
          val to =
            seed(
              "20260430-100100-da7a1111",
              "com.example.A",
              "v2".toByteArray(),
              "2026-04-30T10:01:00Z",
              semantics = semanticsPayload("World"),
              theme = themePayload("0xFFB3261E"),
            )

          HistoryCommand(
              listOf(
                "diff",
                from,
                to,
                "--mode",
                "data",
                "--history-dir",
                historyDir.toString(),
                "--json",
              ),
            )
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals("data", payload["mode"]?.jsonPrimitive?.content)
          val delta = payload["dataDelta"]!!.jsonObject
          assertEquals("history-data-diff/v1", delta["schema"]?.jsonPrimitive?.content)
          // semantics section: text changed.
          val semChange =
            delta["semantics"]!!
              .jsonObject["changed"]!!
              .jsonArray[0]
              .jsonObject["changes"]!!
              .jsonArray[0]
              .jsonObject
          assertEquals("World", semChange["to"]?.jsonPrimitive?.content)
          // theme section: primary colour token changed. a11y wasn't captured → section is null.
          val themeChange = delta["theme"]!!.jsonObject["colorScheme"]!!.jsonArray[0].jsonObject
          assertEquals("primary", themeChange["token"]?.jsonPrimitive?.content)
          assertEquals("0xFFB3261E", themeChange["to"]?.jsonPrimitive?.content)
        }

        test("diff --mode pixel honours --out") {
          val from =
            seed(
              "20260430-100000-cc22cc22",
              "com.example.A",
              solidPng(0x102030),
              "2026-04-30T10:00:00Z",
            )
          val to =
            seed(
              "20260430-100100-dd33dd33",
              "com.example.A",
              solidPng(0x405060),
              "2026-04-30T10:01:00Z",
            )
          val outPng = historyDir.resolve("my-diff.png")

          HistoryCommand(
              listOf(
                "diff",
                from,
                to,
                "--mode",
                "pixel",
                "--out",
                outPng.toString(),
                "--history-dir",
                historyDir.toString(),
                "--json",
              ),
            )
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(outPng.toString(), payload["diffPngPath"]?.jsonPrimitive?.content)
          assertTrue(Files.exists(outPng), "marked PNG written to --out path")
        }

        test("read resolves the id when a valued option precedes it") {
          val id =
            seed(
              "20260430-100000-ffffffff",
              "com.example.A",
              "x".toByteArray(),
              "2026-04-30T10:00:00Z",
            )

          // --history-dir's value sits between the subcommand and the id.
          HistoryCommand(listOf("read", "--history-dir", historyDir.toString(), id, "--json")).run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(id, payload["entry"]!!.jsonObject["id"]?.jsonPrimitive?.content)
        }

        test("diff resolves both ids when --mode precedes them") {
          val from =
            seed(
              "20260430-100000-a1a1a1a1",
              "com.example.A",
              "v1".toByteArray(),
              "2026-04-30T10:00:00Z",
            )
          val to =
            seed(
              "20260430-100100-b2b2b2b2",
              "com.example.A",
              "v2".toByteArray(),
              "2026-04-30T10:01:00Z",
            )

          HistoryCommand(
              listOf(
                "diff",
                "--mode",
                "metadata",
                "--history-dir",
                historyDir.toString(),
                from,
                to,
                "--json",
              ),
            )
            .run()
          val payload = Json.parseToJsonElement(output()).jsonObject

          assertEquals(true, payload["pngHashChanged"]?.jsonPrimitive?.content?.toBoolean())
        }

        test("list on a missing history dir emits an empty envelope") {
          val missing = historyDir.resolve("nope")
          HistoryCommand(listOf("list", "--history-dir", missing.toString(), "--json")).run()
          val payload = Json.parseToJsonElement(output()).jsonObject
          assertEquals(0, payload["total"]?.jsonPrimitive?.content?.toInt())
          assertTrue(payload["entries"]!!.jsonArray.isEmpty())
        }
      }
  }
