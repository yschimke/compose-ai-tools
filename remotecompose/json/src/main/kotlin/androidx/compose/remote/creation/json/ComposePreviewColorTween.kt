package androidx.compose.remote.creation.json

import androidx.compose.remote.core.operations.Utils
import androidx.compose.remote.core.operations.utilities.AnimatedFloatExpression
import org.json.JSONException

/**
 * A named colour between two colours: `{"type": "colorTween", "name": "track", "from":
 * "@colors.outline", "to": "@colors.primary", "fraction": "@checked"}`, then `@colors.track`
 * wherever a colour is read (text, paint, background).
 *
 * Lowered as creation-compose lowers `RemoteColor` tweens, so a design reproduces Wear Remote
 * Material 3's selection colours op for op: a `ColorExpression` tween between the two colour ids.
 * The fraction is a number, a scalar float reference, or an integer reference (a boolean state),
 * which becomes `ifElse(1, 0, value)` as `RemoteBoolean.toRemoteFloat` writes it.
 */
internal object ComposePreviewColorTween {
  private val keys = setOf("type", "name", "from", "to", "fraction")

  fun install(parser: RemoteComposeJsonParser) {
    parser.registerComponentParser("colorTween") { component, _, writer, current ->
      val name = component.optString("name")
      try {
        require(ComposePreviewNames.stateName.matches(name)) {
          "name must be an identifier or a domain-qualified name"
        }
        require(component.keySet().all { it in keys }) {
          "only type, name, from, to and fraction are supported"
        }
        require(name !in current.mColors) { "duplicate colour '$name'" }
        fun colour(key: String): Short {
          val value = component.opt(key)
          require(
            value is String && (value.startsWith("@colors.") || value.startsWith("\$colors.")),
          ) {
            "$key must be a @colors reference"
          }
          return current.parseColor(value).toShort()
        }
        val from = colour("from")
        val to = colour("to")
        val fraction =
          when (val value = component.opt("fraction")) {
            is Number ->
              value.toFloat().also {
                require(it.isFinite() && it in 0f..1f) { "fraction must be within 0..1" }
              }
            is String -> {
              require(ComposePreviewNames.stateReference.matches(value)) {
                "fraction must be a number or a @state reference"
              }
              val variable = value.drop(1)
              val integer = current.mIntegerVariables[variable]
              val scalar = current.mVariables[variable]
              when {
                integer != null ->
                  writer.floatExpression(
                    0f,
                    1f,
                    Utils.asNan(integer.toInt()),
                    AnimatedFloatExpression.IFELSE,
                  )
                scalar != null && scalar.isNaN() -> scalar
                else -> throw IllegalArgumentException("fraction: unknown reference '$value'")
              }
            }
            else ->
              throw IllegalArgumentException("fraction must be a number or a @state reference")
          }
        val id = writer.addColorExpression(from, to, fraction).toInt()
        current.mColors[name] = id
        current.recordVariable(name, id)
      } catch (e: RuntimeException) {
        throw JSONException("${current.contextPathString}: colorTween '$name': ${e.message}", e)
      }
    }
  }
}
