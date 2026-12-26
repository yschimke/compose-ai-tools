package ee.schimke.composeai.remotecompose.json

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertFailsWith
import org.json.JSONArray
import org.json.JSONObject

val FloatEqualsProfileTest by testSuite {
  test("comparison emits standard float and integer expressions deterministically") {
    val source =
      source(
        comparison(),
        JSONObject()
          .put("type", "integerExpression")
          .put("name", "index")
          .put("value", "1 - @match"),
      )
    val bytes = RemoteComposeJson.compile(source.toString())
    assertThat(RemoteComposeJson.compile(source.toString())).isEqualTo(bytes)
    val dump = RemoteComposeJson.dump(bytes)
    assertThat(dump).contains("FloatExpression")
    assertThat(dump).contains("IntegerExpression")
  }

  for (profile in listOf<String?>(null, RemoteComposeJson.INTEGER_EXPRESSIONS_PROFILE)) {
    test("unextended profiles refuse float comparison: $profile") {
      val source = source(comparison())
      if (profile == null) source.remove("compilerProfile")
      else source.put("compilerProfile", profile)
      assertFailsWith<RemoteComposeJsonException> {
        RemoteComposeJson.compile(source.toString())
      }
    }
  }

  test("invalid operands and names are located refusals") {
    val invalid =
      listOf(
        comparison("@missing"),
        comparison("@page + 1"),
        comparison(true),
        comparison(JSONObject.NULL),
        comparison(1e100),
        comparison().put("name", "page"),
        comparison().put("name", "not a name"),
        comparison().put("extra", 1),
      )
    for (node in invalid) {
      val error =
        assertFailsWith<RemoteComposeJsonException> {
          RemoteComposeJson.compile(source(node).toString())
        }
      assertThat(error).hasMessageThat().contains("floatEquals")
      assertThat(error).hasMessageThat().contains("ContextPath")
    }
    assertFailsWith<RemoteComposeJsonException> {
      RemoteComposeJson.compile(source(comparison(), comparison()).toString())
    }
  }

  test("a domain-qualified float state is compared verbatim") {
    val document = source(comparison("@HA:sun.sun.elevation"))
    document
      .getJSONArray("root")
      .getJSONObject(0)
      .getJSONObject("variables")
      .put("HA:sun.sun.elevation", JSONObject().put("value", 1.25).put("export", true))
    val dump =
      RemoteComposeJson.dump(RemoteComposeJson.compile(document.toString()), pretty = false)
    assertThat(dump).contains("\"varName\":\"HA:sun.sun.elevation\"")
    assertThat(dump).contains("FloatExpression")
  }

  test("a comparison result is still a local identifier") {
    val error =
      assertFailsWith<RemoteComposeJsonException> {
        RemoteComposeJson.compile(source(comparison().put("name", "HA:match")).toString())
      }
    assertThat(error).hasMessageThat().contains("name must be an identifier")
  }

  for (declaration in
    listOf(
      JSONObject().put("type", "integerExpression").put("name", "other").put("value", "1"),
      JSONObject().put("type", "mutableString").put("name", "other").put("value", "1.25"),
    )) {
    test(
      "integer and text references cannot masquerade as floats: ${declaration.getString("type")}",
    ) {
      assertFailsWith<RemoteComposeJsonException> {
        RemoteComposeJson.compile(source(declaration, comparison("@other")).toString())
      }
    }
  }
}

private fun comparison(left: Any = "@page", right: Any = 1.25) =
  JSONObject().put("type", "floatEquals").put("name", "match").put("left", left).put("right", right)

private fun source(vararg nodes: JSONObject): JSONObject {
  val resources =
    JSONObject()
      .put("type", "resources")
      .put(
        "variables",
        JSONObject().put("page", JSONObject().put("value", 1.25).put("export", true)),
      )
  val root = JSONObject().put("type", "box").put("children", JSONArray(nodes.toList()))
  return JSONObject()
    .put("compilerProfile", RemoteComposeJson.STATE_PROFILE)
    .put("header", JSONObject().put("width", 100).put("height", 100))
    .put("root", JSONArray().put(resources).put(root))
}
