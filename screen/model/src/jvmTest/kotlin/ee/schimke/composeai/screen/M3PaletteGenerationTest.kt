package ee.schimke.composeai.screen

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.ScreenDocument
import ee.schimke.composeai.discovery.ScreenGenerator
import ee.schimke.composeai.discovery.ScreenNode
import ee.schimke.composeai.discovery.ScreenValue
import kotlin.test.assertTrue

/**
 * The builder's palette through the real generator: `discovery.ScreenDocument` and
 * `ComponentRecordFile` in, `discovery.ScreenGenerator` source out, with no browser-only code path.
 */
val M3PaletteGenerationTest by testSuite {
  testFixture {
    object {
      val records = M3Palette.records

      fun generate(document: ScreenDocument) =
        ScreenGenerator.generate(
          document,
          records,
          packageName = "generated.screen",
          // The palette's own allow-list, not a copy: the builder passes exactly this, so a
          // component
          // added without widening it fails here rather than in the browser.
          expressionPackages = M3Palette.expressionPackages,
        )

      /**
       * A two-chip modifier chain, taken from [M3Palette.modifierLinks] so the test exercises the
       * links the builder actually offers.
       */
      fun fillMaxWidthAndPadding(): ScreenValue =
        ScreenValue.Chain(
          receiver = M3Palette.modifierReceiver,
          links =
            // The links at 8, named explicitly: `padding` is now a function of the amount, and the
            // point of this test is that whatever amount it carries reaches the source as a `Dp`.
            listOf("fillMaxWidth", "padding(8)").map { label ->
              M3Palette.modifierLinks(8).first { it.first == label }.second
            },
          typeFqn = "androidx.compose.ui.Modifier",
        )
    }
  }
    .asContextForEach {
      test("a scaffold holding a column, a card and a button generates that screen") {
        // The screen the builder is driven through by hand, as a document.
        val document =
          ScreenDocument(
            name = "MyScreen",
            root =
              ScreenNode(
                componentId = "scaffold",
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        ScreenNode(
                          componentId = "column",
                          arguments = mapOf("modifier" to fillMaxWidthAndPadding()),
                          slots =
                            mapOf(
                              "content" to
                                listOf(
                                  ScreenNode(
                                    componentId = "card",
                                    slots =
                                      mapOf(
                                        "content" to
                                          listOf(
                                            ScreenNode(
                                              componentId = "button",
                                              slots =
                                                mapOf(
                                                  "content" to
                                                    listOf(
                                                      ScreenNode(
                                                        componentId = "text",
                                                        arguments =
                                                          mapOf("text" to ScreenValue.Text("Open")),
                                                      ),
                                                    ),
                                                ),
                                            ),
                                          ),
                                      ),
                                  ),
                                ),
                            ),
                        ),
                      ),
                  ),
              ),
          )

        val result = generate(document)
        // Print the refusals rather than a bare assertion failure — they are the generator's own
        // account of what it could not prove, and that is what a builder shows its user.
        if (result is ScreenGenerator.Result.Refused) {
          println("REFUSED:\n  " + result.reasons.joinToString("\n  "))
        }
        assertTrue(result is ScreenGenerator.Result.Emitted, "expected an emitted screen")
        val source = (result as ScreenGenerator.Result.Emitted).source
        println(source)
        assertTrue(source.contains("Scaffold("), source)
        assertTrue(source.contains("ElevatedCard {"), source)
        assertTrue(source.contains("Button("), source)
        assertTrue(source.contains("\"Open\""), source)

        // Every component by its **simple** name, imported once. All but the root sit inside a
        // slot,
        // and the generator used to qualify those, so a whole screen came out written in full. A
        // `contains("Text(")` would pass either way — `androidx.compose.material3.Text(` ends in
        // the
        // same characters — so the absence of the qualified spelling is what actually pins this.
        listOf("Scaffold", "Column", "ElevatedCard", "Button", "Text").forEach { name ->
          assertTrue(source.contains(".$name\n"), "no import for $name in:\n$source")
        }
        assertTrue(!source.contains("androidx.compose.material3.Text(text ="), source)
        assertTrue(!source.contains("androidx.compose.material3.ElevatedCard("), source)

        // `Modifier.padding` takes `Dp`. The palette used to pass a bare `Int`, and since a chain
        // link's arguments are not checked against a real signature, `padding(8)` was emitted
        // happily
        // and only the Kotlin compiler objected.
        assertTrue(source.contains("padding(8.dp)"), source)
      }
    }
}
