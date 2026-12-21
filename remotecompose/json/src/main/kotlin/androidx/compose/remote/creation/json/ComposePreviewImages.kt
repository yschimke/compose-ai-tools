package androidx.compose.remote.creation.json

import androidx.compose.remote.core.operations.ImageAttribute
import androidx.compose.remote.creation.RemoteComposeWriter
import org.json.JSONException

/**
 * A picture as a layout component: `{"type": "image", "bitmap": "@bitmaps.door", "contentScale":
 * "crop", "modifiers": [...]}`, drawing a bitmap the document's `resources.bitmaps` declares.
 *
 * AndroidX's JSON parser inlines `resources.bitmaps` (base64 or a `data:` URL) into the document —
 * only PNG since alpha26, so `RemoteComposeJson.compile` first re-encodes a JPEG or other decodable
 * raster as PNG (`BitmapsToPng`) — but nothing in the authoring dialect can then name one:
 * `drawScaledBitmap`'s `image` resolves as text, and only 3D textures read the bitmap names. This
 * is the missing read, written as creation-compose's `RemoteImage` lowers: a canvas the size of the
 * component that draws the whole bitmap scaled into it.
 *
 * `contentScale` is Compose's name (`fit`, `crop`, `fillBounds`, `inside`, `fillWidth`,
 * `fillHeight`, `none`); the default is `fit`, as `RemoteImage`'s.
 */
internal object ComposePreviewImages {
  private val keys =
    setOf("type", "id", "bitmap", "contentScale", "contentDescription", "modifiers")

  private val scales: Map<String, Int> =
    mapOf(
      "none" to RemoteComposeWriter.IMAGE_SCALE_NONE,
      "inside" to RemoteComposeWriter.IMAGE_SCALE_INSIDE,
      "fillwidth" to RemoteComposeWriter.IMAGE_SCALE_FILL_WIDTH,
      "fillheight" to RemoteComposeWriter.IMAGE_SCALE_FILL_HEIGHT,
      "fit" to RemoteComposeWriter.IMAGE_SCALE_FIT,
      "crop" to RemoteComposeWriter.IMAGE_SCALE_CROP,
      "fillbounds" to RemoteComposeWriter.IMAGE_SCALE_FILL_BOUNDS,
    )

  fun install(parser: RemoteComposeJsonParser) {
    parser.registerComponentParser("image") { component, modifier, writer, current ->
      val reference = component.optString("bitmap")
      try {
        require(component.keySet().all { it in keys }) {
          "only type, id, bitmap, contentScale, contentDescription and modifiers are supported"
        }
        val name =
          when {
            reference.startsWith("@bitmaps.") -> reference.removePrefix("@bitmaps.")
            reference.startsWith("\$bitmaps.") -> reference.removePrefix("\$bitmaps.")
            else -> throw IllegalArgumentException("bitmap must be a @bitmaps reference")
          }
        val id =
          current.mBitmapIds[name]
            ?: throw IllegalArgumentException(
              "no bitmap '$name' in resources.bitmaps (declared: ${current.mBitmapIds.keys})",
            )
        val scaleName = component.optString("contentScale", "fit")
        val scale =
          scales[scaleName.lowercase()]
            ?: throw IllegalArgumentException(
              "contentScale '$scaleName' is not one of fit, crop, fillBounds, inside, " +
                "fillWidth, fillHeight or none",
            )
        val description = component.optString("contentDescription", "").ifEmpty { null }
        writer.startCanvas(modifier)
        val width = writer.addComponentWidthValue()
        val height = writer.addComponentHeightValue()
        writer.drawScaledBitmap(
          id,
          0f,
          0f,
          writer.bitmapAttribute(id, ImageAttribute.IMAGE_WIDTH),
          writer.bitmapAttribute(id, ImageAttribute.IMAGE_HEIGHT),
          0f,
          0f,
          width,
          height,
          scale,
          1f,
          description,
        )
        writer.endCanvas()
      } catch (e: RuntimeException) {
        throw JSONException("${current.contextPathString}: image '$reference': ${e.message}", e)
      }
    }
  }
}
