package androidx.compose.remote.creation.json

import androidx.compose.remote.core.operations.layout.modifiers.GraphicsLayerModifierOperation as Op
import androidx.compose.remote.creation.modifiers.GraphicsLayerModifier
import org.json.JSONException

/**
 * `graphicsLayer` with every float attribute `remote-core` plays: `{"graphicsLayer": {"rotationX":
 * 86, "transformOriginY": 0, "cameraDistance": 12, "alpha": "@fade"}}`.
 *
 * AndroidX's JSON parser maps six keys (`scaleX`, `scaleY`, `rotationZ`, `translationX`,
 * `translationY`, `alpha`) and silently drops the rest, so a door rotated about its top edge by
 * `rotationX` compiled to an unrotated one. The operation itself (`GraphicsLayerModifierOperation`)
 * has carried rotation about X and Y, the transform origin, translation in Z, shadow elevation and
 * camera distance all along; this writes them the way creation-compose's `graphicsLayer` does.
 *
 * A value is anything the parser reads as a float: a number, a `@` reference or an infix
 * expression. An unknown key is refused by name rather than dropped.
 */
internal object ComposePreviewGraphicsLayer {
  /** Attribute ids by lower-cased key, as the parser matches modifier keys. */
  private val attributes: Map<String, Int> =
    mapOf(
      "scalex" to Op.SCALE_X,
      "scaley" to Op.SCALE_Y,
      "rotationx" to Op.ROTATION_X,
      "rotationy" to Op.ROTATION_Y,
      "rotationz" to Op.ROTATION_Z,
      "transformoriginx" to Op.TRANSFORM_ORIGIN_X,
      "transformoriginy" to Op.TRANSFORM_ORIGIN_Y,
      "translationx" to Op.TRANSLATION_X,
      "translationy" to Op.TRANSLATION_Y,
      "translationz" to Op.TRANSLATION_Z,
      "shadowelevation" to Op.SHADOW_ELEVATION,
      "alpha" to Op.ALPHA,
      "cameradistance" to Op.CAMERA_DISTANCE,
    )

  fun install(parser: RemoteComposeJsonParser) {
    parser.registerModifierParser("graphicsLayer") { json, key, modifier, current ->
      val layer =
        json.optJSONObject(key)
          ?: throw JSONException("${current.contextPathString}: graphicsLayer must be an object")
      val element = GraphicsLayerModifier()
      for (name in layer.keys()) {
        val attribute =
          attributes[name.lowercase()]
            ?: throw JSONException(
              "${current.contextPathString}: graphicsLayer has no attribute '$name' " +
                "(one of scaleX, scaleY, rotationX, rotationY, rotationZ, transformOriginX, " +
                "transformOriginY, translationX, translationY, translationZ, shadowElevation, " +
                "alpha, cameraDistance)",
            )
        element.setFloatAttribute(attribute, current.parseFloat(layer.get(name)))
      }
      modifier.then(element)
    }
  }
}
