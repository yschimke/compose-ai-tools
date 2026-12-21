package ee.schimke.composeai.remotecompose.json

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Base64
import javax.imageio.ImageIO
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Re-encode every inline `resources.bitmaps` picture that is not already a PNG as one, before
 * AndroidX's parser reads them.
 *
 * Since `remote-creation-core` 1.0.0-alpha26, `ResourceParser.parseBitmaps` writes only PNG bytes
 * into `BitmapData` and refuses anything else ("only PNG is supported, and this is a JPEG").
 * Authors and the UI Builder's lowering inline photos as JPEG, so [RemoteComposeJson.compile]
 * decodes such a raster with `javax.imageio` (JPEG, GIF, BMP and WBMP on a stock JDK) and inlines
 * the PNG encoding of the same pixels in its place.
 *
 * - A PNG is left exactly as written: the document text is only rewritten when some bitmap changed.
 * - Both inline shapes are handled, `{"base64": …}` and `{"data": "data:image/jpeg;base64,…"}` (the
 *   `data` value may also be bare base64), in every layout `parseBitmaps` accepts: a name→bitmap
 *   object, or an array of `{"name": bitmap}`, `{"name": …, "value": bitmap}` or `{"name": …,
 *   "base64": …}` entries.
 * - A payload this step cannot interpret as base64 (or a `data:` URL that isn't `;base64`), and a
 *   `file` reference, are passed through untouched, so the parser's own located message still
 *   reports them.
 * - A payload that decodes but is neither a PNG nor a raster the JVM reads is refused with a
 *   [RemoteComposeJsonException] naming the bitmap.
 *
 * `javax.imageio` ignores EXIF orientation, as AndroidX's own JVM decoding did: a photo whose
 * camera stored it rotated draws as stored.
 */
internal object BitmapsToPng {

  /** [document] with every non-PNG inline bitmap re-encoded as PNG, or `null` if none needed it. */
  fun rewrite(document: JsonObject): JsonObject? {
    var changed = false
    val rewritten = walk(document, parentKey = null) { changed = true }
    return if (changed) rewritten as JsonObject else null
  }

  /**
   * A resources block is wherever the parser reads one: the document's or a component's `resources`
   * member, or a `{"type": "resources", …}` component, at any depth.
   */
  private fun walk(element: JsonElement, parentKey: String?, onChange: () -> Unit): JsonElement =
    when (element) {
      is JsonArray -> JsonArray(element.map { walk(it, parentKey = null, onChange) })
      is JsonObject -> {
        val block =
          parentKey == "resources" || (element["type"] as? JsonPrimitive)?.content == "resources"
        val inner = if (block) rewriteBlock(element, onChange) else element
        JsonObject(
          inner.mapValues { (key, value) ->
            if (block && key == "bitmaps") value else walk(value, key, onChange)
          },
        )
      }
      else -> element
    }

  private fun rewriteBlock(resources: JsonObject, onChange: () -> Unit): JsonObject {
    val bitmaps = resources["bitmaps"] ?: return resources
    val rewritten =
      when (bitmaps) {
        is JsonObject ->
          JsonObject(bitmaps.mapValues { (name, value) -> bitmap(name, value, onChange) })
        is JsonArray -> JsonArray(bitmaps.map { entry(it, onChange) })
        else -> return resources
      }
    return JsonObject(resources.toMutableMap().apply { put("bitmaps", rewritten) })
  }

  /** One element of the array layout, mirroring `parseBitmaps`' three entry shapes. */
  private fun entry(element: JsonElement, onChange: () -> Unit): JsonElement {
    if (element !is JsonObject) return element
    val name = (element["name"] as? JsonPrimitive)?.content
    return when {
      name == null && element.size == 1 -> {
        val (key, value) = element.entries.single()
        JsonObject(mapOf(key to bitmap(key, value, onChange)))
      }
      name != null && "value" in element ->
        JsonObject(
          element.toMutableMap().apply {
            put("value", bitmap(name, element.getValue("value"), onChange))
          },
        )
      name != null -> bitmap(name, element, onChange)
      else -> element
    }
  }

  private fun bitmap(name: String, value: JsonElement, onChange: () -> Unit): JsonElement {
    if (value !is JsonObject) return value
    val field =
      when {
        "base64" in value -> "base64"
        "data" in value -> "data"
        else -> return value
      }
    val text = (value[field] as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return value
    val comma = text.indexOf(',')
    val dataUrl = text.startsWith("data:") && comma >= 0
    if (dataUrl && !text.substring(0, comma).endsWith(";base64")) return value
    val payload = if (dataUrl) text.substring(comma + 1) else text
    val bytes =
      try {
        Base64.getMimeDecoder().decode(payload)
      } catch (_: IllegalArgumentException) {
        return value
      }
    if (isPng(bytes)) return value
    val png = toPng(name, bytes)
    val encoded = Base64.getEncoder().encodeToString(png)
    onChange()
    return JsonObject(
      value.toMutableMap().apply {
        put(field, JsonPrimitive(if (dataUrl) "data:image/png;base64,$encoded" else encoded))
      },
    )
  }

  private fun toPng(name: String, bytes: ByteArray): ByteArray {
    val image =
      try {
        ImageIO.read(ByteArrayInputStream(bytes))
      } catch (e: IOException) {
        throw refusal(name, bytes, e.message)
      } catch (e: RuntimeException) {
        throw refusal(name, bytes, e.message)
      } ?: throw refusal(name, bytes, null)
    val out = ByteArrayOutputStream()
    if (!ImageIO.write(image, "png", out)) throw refusal(name, bytes, "no PNG writer")
    return out.toByteArray()
  }

  private fun refusal(name: String, bytes: ByteArray, detail: String?): RemoteComposeJsonException {
    val kind =
      if (isJpeg(bytes)) "a JPEG this JVM cannot decode"
      else "not a PNG or a raster image this compiler decodes (JPEG, GIF, BMP)"
    val head = bytes.take(8).joinToString(" ") { "%02x".format(it) }
    return RemoteComposeJsonException(
      "Not a valid RemoteCompose JSON document: resources.bitmaps '$name' is $kind " +
        "(${bytes.size} bytes, starting $head${if (detail != null) "; $detail" else ""}); " +
        "convert it to PNG",
    )
  }

  private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

  private fun isPng(bytes: ByteArray): Boolean =
    bytes.size >= PNG_SIGNATURE.size && PNG_SIGNATURE.indices.all { bytes[it] == PNG_SIGNATURE[it] }

  private fun isJpeg(bytes: ByteArray): Boolean =
    bytes.size >= 3 &&
      bytes[0] == 0xFF.toByte() &&
      bytes[1] == 0xD8.toByte() &&
      bytes[2] == 0xFF.toByte()
}
