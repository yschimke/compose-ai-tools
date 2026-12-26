package ee.schimke.composeai.remotecompose.json

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import java.io.ByteArrayInputStream
import java.util.Base64
import javax.imageio.ImageIO
import kotlin.test.assertFailsWith
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.json.JSONArray
import org.json.JSONObject

/**
 * `remote-creation-core` alpha26 stores only PNG bitmaps; [RemoteComposeJson.compile] re-encodes
 * the other rasters a JVM decodes (a JPEG photo from the UI Builder) before the parser sees them.
 */
val BitmapsToPngTest by testSuite {
  testFixture {
    object {
      val jpeg: ByteArray =
        checkNotNull(object {}.javaClass.getResourceAsStream("/bitmaps/red-blue-8x4.jpg")).use {
          it.readBytes()
        }

      val png: ByteArray = Base64.getDecoder().decode(PNG_4X2)

      fun document(bitmaps: Any, profile: String? = RemoteComposeJson.STATE_PROFILE): String {
        val resources = JSONObject().put("type", "resources").put("bitmaps", bitmaps)
        val image =
          JSONObject()
            .put("type", "image")
            .put("bitmap", "@bitmaps.photo")
            .put("modifiers", JSONArray().put("fillMaxSize"))
        val box =
          JSONObject().put("type", "box").put("modifiers", JSONArray().put("fillMaxSize")).apply {
            if (profile == RemoteComposeJson.STATE_PROFILE) put("children", JSONArray().put(image))
          }
        return JSONObject()
          .apply { if (profile != null) put("compilerProfile", profile) }
          .put("header", JSONObject().put("width", 100).put("height", 100))
          .put("root", JSONArray().put(resources).put(box))
          .toString()
      }

      fun base64(bytes: ByteArray) =
        JSONObject().put("base64", Base64.getEncoder().encodeToString(bytes))

      fun dataUrl(bytes: ByteArray, mediaType: String) =
        JSONObject()
          .put("data", "data:$mediaType;base64," + Base64.getEncoder().encodeToString(bytes))

      /** The PNG the compiled document inlines, read back from its first PNG signature. */
      fun inlinedPng(document: ByteArray): ByteArray {
        val at = indexOf(document, PNG_SIGNATURE)
        assertThat(at).isAtLeast(0)
        return document.copyOfRange(at, document.size)
      }

      fun indexOf(haystack: ByteArray, needle: ByteArray): Int =
        (0..haystack.size - needle.size).firstOrNull { start ->
          needle.indices.all { haystack[start + it] == needle[it] }
        } ?: -1

      fun assertDecodesToFixture(document: ByteArray) {
        assertThat(indexOf(document, jpeg.copyOfRange(0, 64))).isEqualTo(-1)
        val image = ImageIO.read(ByteArrayInputStream(inlinedPng(document)))
        assertThat(image.width).isEqualTo(8)
        assertThat(image.height).isEqualTo(4)
        // JPEG is lossy: the left half is still mostly red, the right mostly blue.
        val left = image.getRGB(1, 1)
        val right = image.getRGB(6, 1)
        assertThat((left shr 16) and 0xFF).isGreaterThan(200)
        assertThat(left and 0xFF).isLessThan(60)
        assertThat(right and 0xFF).isGreaterThan(200)
        assertThat((right shr 16) and 0xFF).isLessThan(60)
      }
    }
  }
    .asContextForEach {
      test("a base64 JPEG compiles as a PNG of the same pixels") {
        val bytes = RemoteComposeJson.compile(document(JSONObject().put("photo", base64(jpeg))))
        assertDecodesToFixture(bytes)
        val ops = RemoteComposeJson.dump(bytes, pretty = false)
        assertThat(ops).contains("BitmapData")
        assertThat(ops).containsMatch("(?i)DrawBitmapScaled")
      }

      test("a JPEG data URL compiles, in every profile and in the array layouts") {
        val layouts =
          listOf(
            JSONObject().put("photo", dataUrl(jpeg, "image/jpeg")),
            JSONArray().put(JSONObject().put("photo", dataUrl(jpeg, "image/jpeg"))),
            JSONArray().put(JSONObject().put("name", "photo").put("value", base64(jpeg))),
            JSONArray().put(base64(jpeg).put("name", "photo")),
            // A bare base64 payload under `data`.
            JSONObject()
              .put("photo", JSONObject().put("data", Base64.getEncoder().encodeToString(jpeg))),
          )
        for (bitmaps in layouts) {
          for (profile in
            listOf(
              null,
              RemoteComposeJson.INTEGER_EXPRESSIONS_PROFILE,
              RemoteComposeJson.STATE_PROFILE,
            )) {
            assertDecodesToFixture(RemoteComposeJson.compile(document(bitmaps, profile)))
          }
        }
      }

      test("resources at the top level of the document are converted too") {
        val source =
          JSONObject()
            .put("header", JSONObject().put("width", 10).put("height", 10))
            .put("resources", JSONObject().put("bitmaps", JSONObject().put("photo", base64(jpeg))))
            .put("root", JSONObject().put("box", JSONObject()))
            .toString()
        assertDecodesToFixture(RemoteComposeJson.compile(source))
      }

      test("a PNG is inlined byte for byte and the source is not rewritten") {
        for (bitmap in listOf(base64(png), dataUrl(png, "image/png"))) {
          val source = document(JSONObject().put("photo", bitmap))
          val document = RemoteComposeJson.compile(source)
          assertThat(indexOf(document, png)).isAtLeast(0)
          // The parser read the caller's own text: the same bytes as the unconverted compile path.
          assertThat(document).isEqualTo(RemoteComposeJson.compile(source))
        }
        val parsed = Json.parseToJsonElement(document(JSONObject().put("photo", base64(png))))
        assertThat(BitmapsToPng.rewrite(parsed as JsonObject)).isNull()
      }

      test("garbage that decodes from base64 is refused naming the bitmap") {
        val garbage = "not an image at all, just text".toByteArray()
        val error =
          assertFailsWith<RemoteComposeJsonException> {
            RemoteComposeJson.compile(document(JSONObject().put("photo", base64(garbage))))
          }
        assertThat(error).hasMessageThat().contains("resources.bitmaps 'photo'")
        assertThat(error).hasMessageThat().contains("convert it to PNG")
      }

      test("a truncated JPEG is refused naming the bitmap") {
        val error =
          assertFailsWith<RemoteComposeJsonException> {
            RemoteComposeJson.compile(
              document(JSONObject().put("photo", base64(jpeg.copyOfRange(0, 20)))),
            )
          }
        assertThat(error).hasMessageThat().contains("resources.bitmaps 'photo'")
      }

      test("a payload that is not base64 is still the parser's own located refusal") {
        val error =
          assertFailsWith<RemoteComposeJsonException> {
            RemoteComposeJson.compile(
              document(JSONObject().put("photo", JSONObject().put("base64", "@@@"))),
            )
          }
        assertThat(error).hasMessageThat().contains("photo")
      }
    }
}

/** A 4×2 opaque red PNG. */
private const val PNG_4X2 =
  "iVBORw0KGgoAAAANSUhEUgAAAAQAAAACCAYAAAB/qH1jAAAAEklEQVR4nGP4z8DwHxkzoAsAAA8hD/EEN8afAAAAAElFTkSuQmCC"

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
