package ee.schimke.composeai.screen

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The source pane's highlighting.
 *
 * Rewritten when generation moved to the real `discovery.ScreenGenerator`: the spans used to be
 * emitted by codegen, which no longer exists here, so [SourceHighlighter] lexes instead. The
 * **tiling invariant** is carried over unchanged — it is what a renderer relies on, and it is the
 * assertion that catches an off-by-one before it becomes one wrongly coloured character.
 */
val ScreenTokensTest by testSuite {
  test("a generated screen tiles exactly") {
    assertTiles(
      """
      import androidx.compose.material3.Button

      @Composable
      fun MyScreen() {
          Button(onClick = {}, enabled = false) { Text("Open") }
      }
      """
        .trimIndent(),
    )
  }

  test("the empty source has no tokens, and tiling still holds") {
    assertEquals(emptyList<SourceToken>(), SourceHighlighter.tokenize(""))
    assertTiles("")
  }

  test("keywords, annotations, calls, strings and numbers are distinguished") {
    val tokens = kinds("""fun f() { Button(enabled = true, n = 42) { Text("Open") } }""")
    assertTrue("fun" to SourceTokenKind.KEYWORD in tokens, tokens.toString())
    assertTrue("Button" to SourceTokenKind.CALL in tokens, tokens.toString())
    assertTrue("true" to SourceTokenKind.KEYWORD in tokens, tokens.toString())
    assertTrue("42" to SourceTokenKind.NUMBER in tokens, tokens.toString())
    // The quotes belong to the literal, so a renderer colours them with it.
    assertTrue("\"Open\"" to SourceTokenKind.STRING in tokens, tokens.toString())
    assertTrue(
      "@Composable" to SourceTokenKind.ANNOTATION in kinds("@Composable\nfun f()"),
      kinds("@Composable\nfun f()").toString(),
    )
  }

  test("a string containing an escaped quote does not end early") {
    val source = """Text("a \" b")"""
    assertTrue(""""a \" b"""" to SourceTokenKind.STRING in kinds(source), kinds(source).toString())
    assertTiles(source)
  }

  test("a dp literal keeps its property read out of the number") {
    // `4.0.dp` is the number `4.0` and a plain `.dp`. Swallowing the property into the literal
    // would colour it as a number, which is the one thing it is not.
    val tokens = kinds("padding(4.0.dp)")
    assertTrue("4.0" to SourceTokenKind.NUMBER in tokens, tokens.toString())
    assertTiles("padding(4.0.dp)")
  }

  test("comments are whole, and a generator refusal comment is one token") {
    val line = "  // TODO unknown component\n  Button()"
    assertTrue(
      "// TODO unknown component" to SourceTokenKind.COMMENT in kinds(line),
      kinds(line).toString(),
    )
    assertTiles(line)
    val block = "value /* TODO not valid */ next"
    assertTrue(
      "/* TODO not valid */" to SourceTokenKind.COMMENT in kinds(block),
      kinds(block).toString(),
    )
    assertTiles(block)
  }
}

private fun kinds(source: String): List<Pair<String, SourceTokenKind>> =
  SourceHighlighter.tokenize(source).map { source.substring(it.start, it.end) to it.kind }

private fun assertTiles(source: String) {
  val tokens = SourceHighlighter.tokenize(source)
  var at = 0
  tokens.forEach { token ->
    assertEquals(at, token.start, "tokens must be contiguous from $at")
    assertTrue(token.end > token.start, "token must be non-empty")
    at = token.end
  }
  assertEquals(source.length, at, "tokens must cover the whole source")
  // …and the text a renderer draws is exactly the source, in order.
  assertEquals(source, tokens.joinToString("") { source.substring(it.start, it.end) })
}
