package ee.schimke.composeai.remotecompose.json

import com.google.common.truth.Truth.assertThat
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertThrows
import org.junit.Test

class ColorTweenProfileTest {
  private fun tween(fraction: Any = "@HA:light.kitchen.is_on") =
    JSONObject()
      .put("type", "colorTween")
      .put("name", "fill")
      .put("from", "@colors.USER:WearM3.surfaceContainer")
      .put("to", "@colors.USER:WearM3.primaryContainer")
      .put("fraction", fraction)

  private fun source(
    tween: JSONObject,
    profile: String? = RemoteComposeJson.STATE_PROFILE,
  ): JSONObject {
    val resources =
      JSONObject()
        .put("type", "resources")
        .put(
          "colors",
          JSONObject()
            .put("USER:WearM3.surfaceContainer", "#FF332E3C")
            .put("USER:WearM3.primaryContainer", "#FF4D3D76"),
        )
        .put(
          "integers",
          JSONObject()
            .put("HA:light.kitchen.is_on", JSONObject().put("value", 1).put("export", true)),
        )
        .put(
          "variables",
          JSONObject().put("level", JSONObject().put("value", 0.25).put("export", true)),
        )
    val box =
      JSONObject()
        .put("type", "box")
        .put("modifiers", JSONArray().put(JSONObject().put("background", "@colors.fill")))
        .put(
          "children",
          JSONArray()
            .put(JSONObject().put("type", "text").put("value", "On").put("color", "@colors.fill")),
        )
    return JSONObject()
      .apply { if (profile != null) put("compilerProfile", profile) }
      .put("header", JSONObject().put("width", 100).put("height", 100))
      .put("root", JSONArray().put(resources).put(tween).put(box))
  }

  private fun operations(source: JSONObject): List<JSONObject> {
    val dump =
      JSONObject(
        RemoteComposeJson.dump(RemoteComposeJson.compile(source.toString()), pretty = false),
      )
    val found = mutableListOf<JSONObject>()
    fun walk(value: Any?) {
      when (value) {
        is JSONObject -> {
          if (value.has("type")) found += value
          value.keys().forEach { walk(value.get(it)) }
        }
        is JSONArray -> for (i in 0 until value.length()) walk(value.get(i))
      }
    }
    walk(dump.getJSONArray("operations"))
    return found
  }

  /**
   * Wear Remote Material 3's RemoteSwitchButton, captured with `checked` bound to
   * `HA:light.kitchen.is_on`, writes `FloatExpression (0.0 1.0 [is_on] ifElse)` and then
   * `ColorExpression tween([surfaceContainer], [primaryContainer], [that float])`.
   */
  @Test
  fun `a boolean state drives a tween as RemoteSwitchButton writes it`() {
    val ops = operations(source(tween()))
    val isOn = ops.single { it.optString("varName") == "HA:light.kitchen.is_on" }.getInt("varId")
    val fraction = ops.single {
      it.optString("type") == "FloatExpression" &&
        it.getJSONArray("srcValues").toString() == "[0,1,\"@$isOn\",\"@3211290\"]"
    }
    val colour = ops.single { it.optString("type") == "ColorExpression" }
    assertThat(colour.getString("mode")).isEqualTo("TWEEN")
    val surface =
      ops.single { it.optString("varName") == "USER:WearM3.surfaceContainer" }.getInt("varId")
    val primary =
      ops.single { it.optString("varName") == "USER:WearM3.primaryContainer" }.getInt("varId")
    assertThat(colour.getJSONArray("startColor").getDouble(0)).isEqualTo(surface.toDouble())
    assertThat(colour.getJSONArray("endColor").getDouble(0)).isEqualTo(primary.toDouble())
    assertThat(colour.getJSONArray("tween").getString(0)).isEqualTo("@${fraction.getInt("id")}")
  }

  @Test
  fun `a float reference or a number is the fraction as given`() {
    for (fraction in listOf<Any>("@level", 0.5)) {
      val colour =
        operations(source(tween(fraction))).single { it.optString("type") == "ColorExpression" }
      assertThat(colour.getString("mode")).isEqualTo("TWEEN")
    }
  }

  @Test
  fun `unextended profiles refuse colour tweens`() {
    for (profile in listOf<String?>(null, RemoteComposeJson.INTEGER_EXPRESSIONS_PROFILE)) {
      assertThrows(RemoteComposeJsonException::class.java) {
        RemoteComposeJson.compile(source(tween(), profile).toString())
      }
    }
  }

  @Test
  fun `malformed tweens are located refusals`() {
    val invalid =
      listOf(
        tween("@missing"),
        tween(2.0),
        tween(true),
        tween().put("from", "#FF000000"),
        tween().put("to", "@colors.missing"),
        tween().put("name", "USER:WearM3.surfaceContainer"),
        tween().put("name", "not a name"),
        tween().put("extra", 1),
      )
    for (node in invalid) {
      val error =
        assertThrows(RemoteComposeJsonException::class.java) {
          RemoteComposeJson.compile(source(node).toString())
        }
      assertThat(error).hasMessageThat().contains("colorTween")
    }
  }
}
