package ee.schimke.composeai.screen

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.ScreenDocument
import ee.schimke.composeai.discovery.ScreenGenerator
import ee.schimke.composeai.discovery.ScreenNode
import ee.schimke.composeai.discovery.ScreenValue
import kotlin.test.assertTrue

/**
 * Four real `@Preview` screens from four sample apps, rebuilt as builder documents: the palette's
 * acceptance test. Generated source won't be identical (originals call their own composables and
 * strings), but padding, modifiers and arguments should match.
 */
val M3PaletteScreenTest by testSuite {

  /**
   * `samples/android-library` — `LibraryGreetingPreview`: `Surface {
   * Column(Modifier.padding(16.dp)) { Text(…) } }`, pinning the 16dp padding.
   */
  test("library greeting") {
    val screen =
      ScreenDocument(
        name = "LibraryGreeting",
        root =
          ScreenNode(
            "surface",
            slots =
              mapOf(
                "content" to
                  listOf(
                    ScreenNode(
                      "column",
                      arguments = mapOf("modifier" to modifier("padding(16)")),
                      slots = mapOf("content" to listOf(text("Library: Hello"))),
                    ),
                  ),
              ),
          ),
      )

    val source = source(screen)
    assertTrue(source.contains("Modifier.padding(16.dp)"), source)
    assertTrue(source.contains("""Text(text = "Library: Hello")"""), source)
  }

  /**
   * `samples/android` — `PermissionGatedCameraScreen`, denied branch: a themed surface colour,
   * `spacedBy`, two typography styles and button content padding.
   */
  test("camera permission denied") {
    val screen =
      ScreenDocument(
        name = "CameraPermission",
        root =
          ScreenNode(
            "surface",
            arguments = mapOf("color" to color("background")),
            slots =
              mapOf(
                "content" to
                  listOf(
                    ScreenNode(
                      "column",
                      arguments =
                        mapOf(
                          "modifier" to modifier("fillMaxWidth", "padding(16)"),
                          "verticalArrangement" to M3Palette.spacedBy(12),
                        ),
                      slots =
                        mapOf(
                          "content" to
                            listOf(
                              text("Camera access", style = "titleMedium"),
                              text(
                                "We need camera permission to capture photos.",
                                style = "bodyMedium",
                              ),
                              ScreenNode(
                                "button",
                                arguments =
                                  mapOf(
                                    "contentPadding" to
                                      M3Palette.paddingValues(horizontal = 16, vertical = 8),
                                  ),
                                slots = mapOf("content" to listOf(text("Grant camera access"))),
                              ),
                            ),
                        ),
                    ),
                  ),
              ),
          ),
      )

    val source = source(screen)
    assertTrue(source.contains("color = MaterialTheme.colorScheme.background"), source)
    assertTrue(source.contains("Modifier.fillMaxWidth().padding(16.dp)"), source)
    assertTrue(source.contains("Arrangement.spacedBy(12.dp)"), source)
    assertTrue(source.contains("MaterialTheme.typography.titleMedium"), source)
    assertTrue(source.contains("PaddingValues(horizontal = 16.dp, vertical = 8.dp)"), source)
  }

  /**
   * `samples/design-catalog-m3` — `AppScaffoldTemplate`: a `Scaffold` filling `topBar`,
   * `floatingActionButton` and `content`, which needs per-slot drop targets.
   */
  test("app scaffold template") {
    val screen =
      ScreenDocument(
        name = "AppScaffold",
        root =
          ScreenNode(
            "scaffold",
            slots =
              mapOf(
                "topBar" to
                  listOf(
                    ScreenNode(
                      "top-app-bar",
                      slots = mapOf("title" to listOf(text("Inbox"))),
                    ),
                  ),
                "floatingActionButton" to
                  listOf(ScreenNode("fab", slots = mapOf("content" to listOf(text("+"))))),
                "content" to
                  listOf(
                    ScreenNode(
                      "column",
                      arguments = mapOf("modifier" to modifier("fillMaxSize")),
                      slots =
                        mapOf(
                          "content" to
                            listOf(
                              ScreenNode(
                                "list-item",
                                slots =
                                  mapOf(
                                    "headlineContent" to listOf(text("Alex Kim")),
                                    "supportingContent" to listOf(text("Lunch at one?")),
                                  ),
                              ),
                              ScreenNode("divider"),
                              ScreenNode(
                                "list-item",
                                slots =
                                  mapOf(
                                    "headlineContent" to listOf(text("Design team")),
                                    "supportingContent" to listOf(text("Specs are up")),
                                  ),
                              ),
                            ),
                        ),
                    ),
                  ),
              ),
          ),
      )

    val source = source(screen)
    assertTrue(source.contains("TopAppBar(title = {"), source)
    assertTrue(source.contains("FloatingActionButton("), source)
    assertTrue(source.contains("ListItem("), source)
    assertTrue(source.contains("HorizontalDivider("), source)
    // `TopAppBar` is experimental; `ExperimentalMaterial3Api` uses Kotlin's `@RequiresOptIn`, so it
    // goes under `kotlin.OptIn` (the generator splits markers by mechanism).
    assertTrue(source.contains("@kotlin.OptIn(ExperimentalMaterial3Api::class)"), source)
  }
}

private fun generate(document: ScreenDocument): ScreenGenerator.Result =
  ScreenGenerator.generate(
    document,
    M3Palette.records,
    packageName = "generated.screen",
    expressionPackages = M3Palette.expressionPackages,
  )

private fun source(document: ScreenDocument): String {
  val result = generate(document)
  if (result is ScreenGenerator.Result.Refused) {
    throw AssertionError("refused:\n  " + result.reasons.joinToString("\n  "))
  }
  return (result as ScreenGenerator.Result.Emitted).source.also { println(it) }
}

private fun modifier(vararg links: String, paddingDp: Int = 16): ScreenValue {
  val available = M3Palette.modifierLinks(paddingDp)
  return ScreenValue.Chain(
    receiver = M3Palette.modifierReceiver,
    links = links.map { label -> available.first { it.first == label }.second },
    typeFqn = "androidx.compose.ui.Modifier",
  )
}

private fun text(value: String, style: String? = null): ScreenNode =
  ScreenNode(
    "text",
    arguments =
      buildMap {
        put("text", ScreenValue.Text(value))
        if (style != null) {
          put(
            "style",
            M3Palette.choicesFor("androidx.compose.ui.text.TextStyle")
              .first { it.first == style }
              .second,
          )
        }
      },
  )

private fun color(name: String): ScreenValue =
  M3Palette.choicesFor("androidx.compose.ui.graphics.Color").first { it.first == name }.second
