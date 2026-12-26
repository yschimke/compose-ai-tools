package ee.schimke.composeai.screen

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

val ScreenFunctionTest by testSuite {
  test("functions serialize and emit one definition with explicit callbacks") {
    val document = document()
    assertEquals(
      document,
      Json.decodeFromString(
        ScreenDocument.serializer(),
        Json.encodeToString(ScreenDocument.serializer(), document),
      ),
    )
    val source = emitted(document)
    assertTrue(
      "private fun Choice(label: kotlin.String, choose: () -> kotlin.Unit)" in source,
      source,
    )
    assertTrue("onClick = choose" in source, source)
    assertTrue("choose = { selected.value = \"chosen\" }" in source, source)
    assertEquals(1, Regex("private fun Choice").findAll(source).count())
  }

  test("a components file writes only internal component functions") {
    // The root's handler writes state; the root is not part of a components file, so neither is it.
    val document = document().copy(state = emptyList(), root = call().copy(handlers = emptyMap()))
    val result = components(document)
    assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
    val source = (result as ScreenGenerator.Result.Emitted).source
    assertTrue(
      "internal fun Choice(label: kotlin.String, choose: () -> kotlin.Unit)" in source,
      source,
    )
    assertTrue("onClick = choose" in source, source)
    assertFalse("fun FunctionScreen(" in source, source)
    assertFalse("private fun" in source, source)
  }

  test("a component in a components file may take the screen's name") {
    val document = document().copy(state = emptyList(), root = call().copy(handlers = emptyMap()))
    val named =
      document.copy(
        root = document.root.copy(function = "FunctionScreen"),
        functions = listOf(document.functions.single().copy(name = "FunctionScreen")),
      )
    refused(named, "available Kotlin")
    val result = components(named)
    assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
    assertTrue("internal fun FunctionScreen(" in (result as ScreenGenerator.Result.Emitted).source)
  }

  test("a components file needs components and no screen state") {
    val noFunctions = components(document().copy(state = emptyList(), functions = emptyList()))
    assertTrue(noFunctions is ScreenGenerator.Result.Refused, noFunctions.toString())
    val withState = components(document())
    assertTrue(withState is ScreenGenerator.Result.Refused, withState.toString())
    assertTrue(
      (withState as ScreenGenerator.Result.Refused).reasons.any { "hold state" in it },
      withState.toString(),
    )
  }

  test("repeated calls forward each row value into a shared function") {
    val doc = document()
    val loop =
      ScreenNode(
        "",
        repetition =
          ScreenRepetition(
            mapOf("caption" to "kotlin.String"),
            listOf(
              mapOf("caption" to ScreenValue.Text("One")),
              mapOf("caption" to ScreenValue.Text("Two")),
            ),
          ),
        slots = mapOf("body" to listOf(call(ScreenValue.RowRead("caption", "kotlin.String")))),
      )
    val source = emitted(doc.copy(root = loop))
    assertTrue("Choice(label = screenRow.field0" in source, source)
    assertEquals(1, Regex("private fun Choice").findAll(source).count())
  }

  test("every call checks arguments and callback kinds") {
    val doc = document()
    refused(doc.copy(root = doc.root.copy(arguments = emptyMap())), "missing parameter `label`")
    refused(
      doc.copy(root = doc.root.copy(arguments = mapOf("label" to ScreenValue.Bool(true)))),
      "which Bool is not",
    )
    refused(
      doc.copy(
        root =
          doc.root.copy(arguments = doc.root.arguments + ("extra" to ScreenValue.Text("lost"))),
      ),
      "no parameter `extra`",
    )
    refused(
      doc.copy(
        root =
          doc.root.copy(arguments = doc.root.arguments + ("choose" to ScreenValue.Text("bad"))),
      ),
      "supplies `choose` twice",
    )
    refused(
      doc.copy(
        root =
          doc.root.copy(
            handlers = emptyMap(),
            arguments = doc.root.arguments + ("choose" to ScreenValue.Bool(true)),
          ),
      ),
      "which Bool is not",
    )
  }

  test("function scopes refuse implicit row and state capture") {
    val doc = document()
    refused(body(doc, text(ScreenValue.RowRead("caption", "kotlin.String"))), "no such field")
    refused(
      body(doc, text(ScreenValue.StateRead("selected", "kotlin.String"))),
      "cannot capture screen state",
    )
    refused(
      body(doc, ScreenNode("button", handlers = doc.root.handlers.mapKeys { "onClick" })),
      "pass a callback",
    )
    refused(doc.copy(root = text(read("label"))), "does not declare that type")
    refused(body(doc, text(read("label", "kotlin.Boolean"))), "does not declare that type")
  }

  test("functions can forward parameters and callbacks to other definitions") {
    val doc = document()
    val forwarded =
      doc.functions
        .single()
        .copy(
          name = "Forward",
          root =
            ScreenNode(
              "",
              function = "Choice",
              arguments =
                mapOf("label" to read("label"), "choose" to read("choose", "kotlin.Function0")),
            ),
        )
    val source =
      emitted(
        doc.copy(root = doc.root.copy(function = "Forward"), functions = doc.functions + forwarded),
      )
    assertTrue("Choice(label = label, choose = choose)" in source, source)
  }

  test("recursive definitions refuse including uncalled definitions") {
    val doc = document()
    refused(body(doc, ScreenNode("", function = "Choice")), "recursive")
    val one = ScreenFunction("One", emptyList(), ScreenNode("", function = "Two"))
    val two = ScreenFunction("Two", emptyList(), ScreenNode("", function = "One"))
    refused(doc.copy(functions = doc.functions + one + two), "recursive")
    refused(doc.copy(root = doc.root.copy(function = "Missing")), "no generated function")
  }

  test("callback parameters cannot become composable slots or scalar values") {
    val doc = document()
    refused(
      body(
        doc,
        ScreenNode(
          "button",
          arguments =
            mapOf(
              "onClick" to read("choose", "kotlin.Function0"),
              "content" to read("choose", "kotlin.Function0"),
            ),
        ),
      ),
      "zero-argument Unit callback",
    )
    refused(body(doc, text(read("choose", "kotlin.Function0"))), "zero-argument Unit callback")
  }

  test("function names cannot collide with emitted preview declarations") {
    val doc = document()
    val preview = ScreenGenerator.Preview(screenSizes = true, devices = listOf("id:pixel_5"))
    assertTrue(generate(doc, preview) is ScreenGenerator.Result.Emitted)
    for (name in
      listOf(
        "Preview",
        "PreviewScreenSizes",
        "FunctionScreenPreview",
        "FunctionScreenPreviewScreenSizesPreview",
        "FunctionScreenDevicesPreview",
      )) {
      val candidate =
        doc.copy(
          functions =
            doc.functions + ScreenFunction(name, emptyList(), text(ScreenValue.Text("extra"))),
        )
      assertTrue(
        generate(candidate) is ScreenGenerator.Result.Emitted,
        "Without a preview, $name is available",
      )
      val result = generate(candidate, preview)
      assertTrue(result is ScreenGenerator.Result.Refused, "$name: $result")
      assertTrue(
        (result as ScreenGenerator.Result.Refused).reasons.any {
          name in it && "available Kotlin" in it
        },
      )
    }
  }

  test("function opt ins stay qualified in the chosen output package") {
    val doc =
      ScreenDocument(
        "OptInScreen",
        text(ScreenValue.Text("Root")),
        functions =
          listOf(
            ScreenFunction(
              "Gated",
              emptyList(),
              text(
                ScreenValue.Reference(
                  "example.caption",
                  typeFqn = "kotlin.String",
                  requiredOptIns = listOf("example.ExperimentalCaption"),
                ),
              ),
            ),
          ),
      )
    val result =
      ScreenGenerator.generate(
        doc,
        M3Palette.records,
        expressionPackages = M3Palette.expressionPackages + "example",
      )
    assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
    val source = (result as ScreenGenerator.Result.Emitted).source
    assertFalse("@OptIn(" in source, source)
    assertEquals(2, Regex("@kotlin\\.OptIn\\(").findAll(source).count(), source)
  }

  test("a components file annotates each component's opt ins once") {
    val gated =
      ScreenFunction(
        "Gated",
        emptyList(),
        text(
          ScreenValue.Reference(
            "example.caption",
            typeFqn = "kotlin.String",
            requiredOptIns = listOf("example.ExperimentalCaption"),
          ),
        ),
      )
    val result =
      ScreenGenerator.generate(
        ScreenDocument(
          "OptInScreen",
          ScreenNode("", function = "Gated"),
          functions = listOf(gated),
        ),
        M3Palette.records,
        expressionPackages = M3Palette.expressionPackages + "example",
        frame = null,
        output = ScreenGenerator.Output.COMPONENTS,
      )
    assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
    val source = (result as ScreenGenerator.Result.Emitted).source
    assertEquals(1, Regex("@kotlin\\.OptIn\\(").findAll(source).count(), source)
    assertTrue(
      "@kotlin.OptIn(ExperimentalCaption::class)\n@Composable\ninternal fun Gated(" in source,
      source,
    )
  }

  test("callback parameter cannot shadow kotlin in a repeated function body") {
    val doc =
      ScreenDocument(
        "CallbackScreen",
        text(ScreenValue.Text("Root")),
        functions =
          listOf(
            ScreenFunction(
              "Repeated",
              listOf(ScreenParameter.Callback("kotlin")),
              ScreenNode(
                "",
                repetition =
                  ScreenRepetition(
                    mapOf("modifier" to "androidx.compose.ui.Modifier"),
                    emptyList(),
                  ),
                slots = mapOf("body" to listOf(text(ScreenValue.Text("Row")))),
              ),
            ),
          ),
      )
    refused(doc, "shadow")
  }

  test("names and types cannot corrupt declarations or capture calls") {
    val doc = document()
    refused(doc.copy(functions = doc.functions + doc.functions), "must be unique")
    refused(
      doc.copy(functions = listOf(doc.functions.single().copy(name = "FunctionScreen"))),
      "available Kotlin",
    )
    refused(
      doc.copy(
        functions =
          listOf(
            doc.functions
              .single()
              .copy(parameters = listOf(ScreenParameter.Value("kotlin", "kotlin.String"))),
          ),
      ),
      "shadow",
    )
    refused(
      doc.copy(
        functions =
          listOf(
            doc.functions
              .single()
              .copy(parameters = listOf(ScreenParameter.Value("label", "kotlin.String);bad()"))),
          ),
      ),
      "concrete qualified",
    )
    refused(doc.copy(root = doc.root.copy(componentId = "text")), "cannot also call")
    refused(
      doc.copy(root = doc.root.copy(repetition = ScreenRepetition(emptyMap(), emptyList()))),
      "cannot also",
    )
  }
}

private fun text(value: ScreenValue) = ScreenNode("text", arguments = mapOf("text" to value))

private fun read(name: String, type: String = "kotlin.String") =
  ScreenValue.ParameterRead(name, type)

private fun call(label: ScreenValue = ScreenValue.Text("First")) =
  ScreenNode(
    "",
    function = "Choice",
    arguments = mapOf("label" to label),
    handlers = mapOf("choose" to listOf(ScreenAction.Set("selected", ScreenValue.Text("chosen")))),
  )

private fun document() =
  ScreenDocument(
    "FunctionScreen",
    call(),
    state = listOf(ScreenState("selected", "kotlin.String", ScreenValue.Text("initial"))),
    functions =
      listOf(
        ScreenFunction(
          "Choice",
          listOf(
            ScreenParameter.Value("label", "kotlin.String"),
            ScreenParameter.Callback("choose"),
          ),
          ScreenNode(
            "button",
            arguments = mapOf("onClick" to read("choose", "kotlin.Function0")),
            slots = mapOf("content" to listOf(text(read("label")))),
          ),
        ),
      ),
  )

private fun generate(document: ScreenDocument, preview: ScreenGenerator.Preview? = null) =
  ScreenGenerator.generate(
    document,
    M3Palette.records,
    expressionPackages = M3Palette.expressionPackages,
    preview = preview,
  )

private fun emitted(document: ScreenDocument): String {
  val result = generate(document)
  assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
  return (result as ScreenGenerator.Result.Emitted).source
}

private fun refused(document: ScreenDocument, reason: String) {
  val result = generate(document)
  assertTrue(result is ScreenGenerator.Result.Refused, result.toString())
  assertTrue(
    (result as ScreenGenerator.Result.Refused).reasons.any { reason in it },
    result.toString(),
  )
}

private fun body(document: ScreenDocument, root: ScreenNode) =
  document.copy(functions = listOf(document.functions.single().copy(root = root)))

private fun components(document: ScreenDocument) =
  ScreenGenerator.generate(
    document,
    M3Palette.records,
    expressionPackages = M3Palette.expressionPackages,
    frame = null,
    output = ScreenGenerator.Output.COMPONENTS,
  )
