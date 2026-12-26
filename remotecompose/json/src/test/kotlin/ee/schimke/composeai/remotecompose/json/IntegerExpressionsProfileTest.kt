package ee.schimke.composeai.remotecompose.json

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertFailsWith
import org.json.JSONArray
import org.json.JSONObject

val IntegerExpressionsProfileTest by testSuite {
  test("profile emits real integer expressions and a state layout") {
    val document =
      source(expression("low", "@page % 65536"), expression("index", "min(1, abs(@low))"))
    document
      .getJSONArray("root")
      .getJSONObject(1)
      .getJSONArray("children")
      .put(
        JSONObject()
          .put("type", "stateLayout")
          .put("indexId", "@index")
          .put("children", JSONArray().put(JSONObject().put("type", "box"))),
      )
    val bytes = RemoteComposeJson.compile(document.toString())
    val dump = RemoteComposeJson.dump(bytes)
    assertThat(dump).contains("IntegerExpression")
    assertThat(dump).contains("STATE_LAYOUT")
    assertThat(RemoteComposeJson.header(bytes).width).isEqualTo(100)
    assertThat(RemoteComposeJson.compile(document.toString())).isEqualTo(bytes)
  }

  test("stock documents keep their previous compilation path") {
    val document = source()
    document.remove("compilerProfile")
    val buffer =
      androidx.compose.remote.creation.json.RemoteComposeJsonParser.parseToByteBuffer(
        document.toString(),
      )
    val expected = ByteArray(buffer.remaining()).also { buffer.get(it) }
    assertThat(RemoteComposeJson.compile(document.toString())).isEqualTo(expected)
  }

  test("extension requires an explicit profile") {
    val document = source(expression("index", "@page + 1"))
    document.remove("compilerProfile")
    assertFailsWith<RemoteComposeJsonException> {
      RemoteComposeJson.compile(document.toString())
    }
  }

  for (profile in listOf("future-v2", "", 1, JSONObject.NULL, JSONObject())) {
    test("unknown and malformed profiles are refused even without extended nodes: '$profile'") {
      val document = source().put("compilerProfile", profile)
      val failure =
        assertFailsWith<RemoteComposeJsonException> {
          RemoteComposeJson.compile(document.toString())
        }
      assertThat(failure).hasMessageThat().contains("Unsupported compilerProfile")
    }
  }

  test("misspelled and forward integer references are refused") {
    refuses("unknown integer reference", expression("index", "@missing + 1"))
    refuses(
      "unknown integer reference",
      expression("index", "@later + 1"),
      expression("later", "2"),
    )
  }

  test("duplicate declarations cannot change a reference silently") {
    refuses("duplicate name", expression("page", "1"))
    refuses("duplicate name", expression("index", "1"), expression("index", "2"))
  }

  for (value in
    listOf(
      "",
      "1 +",
      "min(1)",
      "1 2",
      "min(1, 2, 3)",
      "(1 + 2",
      "1 + 2)",
      "1 & 2",
      "1.5",
      "sin(1)",
    )) {
    test("malformed expression stack and unsupported syntax are refused at compilation: '$value'") {
      refuses("integerExpression 'index'", expression("index", value))
    }
  }

  test("wire operand mask cannot truncate a long expression") {
    refuses("1–32 operands/operators", expression("index", (1..17).joinToString(" + ")))
    val document = source(expression("index", (1..16).joinToString(" + ")))
    assertThat(RemoteComposeJson.compile(document.toString()).size).isGreaterThan(64)
  }

  test("wrong function arities cannot cancel each other in the expression stack") {
    refuses("function requires", expression("index", "min(1, 2, 3) + max(4)"))
    refuses("unexpected comma", expression("index", "(1, 2) + 3"))
  }

  for (value in
    listOf(
      "-2147483648",
      "2147483647",
      "abs(-10)",
      "min(1, 2)",
      "max(1, 2)",
      "clamp(1, 2, 3)",
      "-@page",
      "@page / 65536",
    )) {
    test("all supported functions and negative integer extremes compile: $value") {
      assertThat(RemoteComposeJson.compile(source(expression("index", value)).toString()).size)
        .isGreaterThan(64)
    }
  }

  test("float references are not coerced to integer ids") {
    val document = source(expression("index", "@fraction + 1"))
    document
      .getJSONArray("root")
      .getJSONObject(0)
      .put("variables", JSONObject().put("fraction", 1.5))
    val failure =
      assertFailsWith<RemoteComposeJsonException> {
        RemoteComposeJson.compile(document.toString())
      }
    assertThat(failure).hasMessageThat().contains("unknown integer reference")
  }

  test("a domain-qualified state name is referenced verbatim and compiles like an identifier") {
    fun operations(name: String): String {
      val document = source(expression("low", "@$name % 65536"), expression("index", "abs(@low)"))
      document
        .getJSONArray("root")
        .getJSONObject(0)
        .put("integers", JSONObject().put(name, JSONObject().put("value", 3).put("export", true)))
      val dump = JSONObject(RemoteComposeJson.dump(RemoteComposeJson.compile(document.toString())))
      return dump.getJSONArray("operations").toString()
    }
    val qualified = operations("HA:sun.sun.state_int")
    assertThat(qualified).contains("\"varName\":\"HA:sun.sun.state_int\"")
    assertThat(qualified).doesNotContain("__qualified")
    assertThat(qualified.replace("HA:sun.sun.state_int", "state")).isEqualTo(operations("state"))
  }

  test("the alias of a qualified reference is not visible to later expressions") {
    val document =
      source(expression("low", "@HA:light.s0.state_int + 1"), expression("later", "@__qualified_0"))
    document
      .getJSONArray("root")
      .getJSONObject(0)
      .put("integers", JSONObject().put("HA:light.s0.state_int", 1))
    val failure =
      assertFailsWith<RemoteComposeJsonException> {
        RemoteComposeJson.compile(document.toString())
      }
    assertThat(failure).hasMessageThat().contains("unknown integer reference '@__qualified_0'")
  }

  for (value in listOf("@HA:", "@HA::page", "@:page", "@HA:page.", "@HA:1page", "@HA:a b")) {
    test("malformed qualified references are refused: $value") {
      refuses("integerExpression 'index'", expression("index", value))
    }
  }
}

private fun expression(name: String, value: String): JSONObject =
  JSONObject().put("type", "integerExpression").put("name", name).put("value", value)

private fun source(vararg expressions: JSONObject): JSONObject =
  JSONObject()
    .put("compilerProfile", RemoteComposeJson.INTEGER_EXPRESSIONS_PROFILE)
    .put("header", JSONObject().put("width", 100).put("height", 100))
    .put(
      "root",
      JSONArray()
        .put(
          JSONObject()
            .put("type", "resources")
            .put("integers", JSONObject().put("page", Int.MIN_VALUE)),
        )
        .put(JSONObject().put("type", "box").put("children", JSONArray(expressions.toList()))),
    )

private fun refuses(message: String, vararg expressions: JSONObject) {
  val failure =
    assertFailsWith<RemoteComposeJsonException> {
      RemoteComposeJson.compile(source(*expressions).toString())
    }
  assertThat(failure).hasMessageThat().contains(message)
}
