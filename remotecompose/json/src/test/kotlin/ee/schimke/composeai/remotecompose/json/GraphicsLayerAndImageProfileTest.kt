package ee.schimke.composeai.remotecompose.json

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertFailsWith
import org.json.JSONArray
import org.json.JSONObject

val GraphicsLayerAndImageProfileTest by testSuite {
  testFixture {
    object {
      val door = JSONObject().put("base64", PNG_4X2)

      fun document(
        vararg children: JSONObject,
        bitmaps: JSONObject = JSONObject(),
        profile: String? = RemoteComposeJson.STATE_PROFILE,
      ): String {
        val resources =
          JSONObject()
            .put("type", "resources")
            .put("bitmaps", bitmaps)
            .put(
              "integers",
              JSONObject().put("open", JSONObject().put("value", 1).put("export", true)),
            )
            .put(
              "variables",
              JSONObject().put("angle", JSONObject().put("value", 0.5).put("export", true)),
            )
        val box =
          JSONObject()
            .put("type", "box")
            .put("modifiers", JSONArray().put("fillMaxSize"))
            .put("children", JSONArray(children.toList()))
        return JSONObject()
          .apply { if (profile != null) put("compilerProfile", profile) }
          .put("header", JSONObject().put("width", 100).put("height", 100))
          .put("root", JSONArray().put(resources).put(box))
          .toString()
      }

      fun layered(layer: JSONObject) =
        JSONObject()
          .put("type", "box")
          .put(
            "modifiers",
            JSONArray().put(JSONObject().put("graphicsLayer", layer)).put("fillMaxSize"),
          )

      fun operations(source: String): List<JSONObject> {
        val dump =
          JSONObject(RemoteComposeJson.dump(RemoteComposeJson.compile(source), pretty = false))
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

      fun layerOf(source: String): JSONObject =
        operations(source).single {
          it.optString("type").contains("GraphicsLayer", ignoreCase = true)
        }

      fun image(contentScale: String? = "crop", bitmap: String = "@bitmaps.door") =
        JSONObject()
          .put("type", "image")
          .put("bitmap", bitmap)
          .apply { if (contentScale != null) put("contentScale", contentScale) }
          .put("modifiers", JSONArray().put("fillMaxSize"))
    }
  }
    .asContextForEach {
      test("the state profile writes rotation about X, the transform origin and camera distance") {
        val layer =
          layerOf(
            document(
              layered(
                JSONObject()
                  .put("rotationX", 86)
                  .put("transformOriginY", 0)
                  .put("cameraDistance", 12)
                  .put("alpha", 0.5),
              ),
            ),
          )
        assertThat(layer.getDouble("rotationX")).isEqualTo(86.0)
        assertThat(layer.getDouble("transformOriginY")).isEqualTo(0.0)
        assertThat(layer.getDouble("cameraDistance")).isEqualTo(12.0)
        assertThat(layer.getDouble("alpha")).isEqualTo(0.5)
      }

      test("the unextended parser drops rotation about X, which is what the profile fixes") {
        val layer =
          layerOf(
            document(layered(JSONObject().put("rotationX", 86).put("alpha", 0.5)), profile = null),
          )
        // The operation's default, whatever the source said; alpha is one of the six it maps.
        assertThat(layer.getDouble("rotationX")).isEqualTo(0.0)
        assertThat(layer.getDouble("alpha")).isEqualTo(0.5)
      }

      test("a graphicsLayer value may read state") {
        val ops = operations(document(layered(JSONObject().put("rotationX", "@angle * 86"))))
        // The expression the player evaluates each frame, rather than a number fixed at compile
        // time.
        assertThat(ops.map { it.optString("type") }).contains("FloatExpression")
        assertThat(ops.count { it.optString("type") == "GraphicsLayerModifierOperation" })
          .isEqualTo(1)
      }

      test("an unknown graphicsLayer attribute is a located refusal") {
        val error =
          assertFailsWith<RemoteComposeJsonException> {
            RemoteComposeJson.compile(document(layered(JSONObject().put("rotation", 4))))
          }
        assertThat(error).hasMessageThat().contains("graphicsLayer has no attribute 'rotation'")
      }

      test("an image component draws a declared bitmap scaled into the component") {
        val ops = operations(document(image(), bitmaps = JSONObject().put("door", door)))
        val types = ops.map { it.optString("type") }
        assertThat(types.any { it.contains("BitmapData", ignoreCase = true) }).isTrue()
        val draw = ops.single {
          it.optString("type").contains("DrawBitmapScaled", ignoreCase = true)
        }
        assertThat(draw.toString()).containsMatch("(?i)\"scaleType\":5|CROP")
      }

      test("image refusals name the bitmap") {
        val invalid =
          listOf(
            image(bitmap = "@bitmaps.missing"),
            image(bitmap = "door"),
            image(contentScale = "stretch"),
            image().put("extra", 1),
          )
        for (node in invalid) {
          val error =
            assertFailsWith<RemoteComposeJsonException> {
              RemoteComposeJson.compile(document(node, bitmaps = JSONObject().put("door", door)))
            }
          assertThat(error).hasMessageThat().contains("image '")
        }
      }

      for (profile in listOf<String?>(null, RemoteComposeJson.INTEGER_EXPRESSIONS_PROFILE)) {
        test("unextended profiles have no image component: $profile") {
          assertFailsWith<RemoteComposeJsonException> {
            RemoteComposeJson.compile(
              document(image(), bitmaps = JSONObject().put("door", door), profile = profile),
            )
          }
        }
      }
    }
}

/** A 4×2 opaque red PNG. */
private const val PNG_4X2 =
  "iVBORw0KGgoAAAANSUhEUgAAAAQAAAACCAYAAAB/qH1jAAAAEklEQVR4nGP4z8DwHxkzoAsAAA8hD/EEN8afAAAAAElFTkSuQmCC"
