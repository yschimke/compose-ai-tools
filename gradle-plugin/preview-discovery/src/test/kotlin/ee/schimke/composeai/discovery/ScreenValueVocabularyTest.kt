package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

/**
 * Value kinds beyond the four literals — qualified reads, qualified calls, extension chains — and
 * identity aliasing for builder component ids. Separate from [ScreenGeneratorTest], which covers
 * screen assembly rather than value spelling.
 */
val ScreenValueVocabularyTest by testSuite {
  testFixture {
    object {
      val colorParameter =
        TargetParameter.Builder(name = "color", type = "Color")
          .also { b ->
            b.typeFqn = "androidx.compose.ui.graphics.Color"
            b.hasDefault = true
          }
          .build()

      val modifierParameter =
        TargetParameter.Builder(name = "modifier", type = "Modifier")
          .also { b ->
            b.typeFqn = "androidx.compose.ui.Modifier"
            b.hasDefault = true
          }
          .build()

      val text =
        component(
          "Text",
          "androidx.compose.material3.Text",
          listOf(
            TargetParameter.Builder(name = "text", type = "String")
              .also { b -> b.typeFqn = "kotlin.String" }
              .build(),
            modifierParameter,
            colorParameter,
          ),
          componentIds = listOf("m3/text"),
        )

      val button =
        component(
          "Button",
          "androidx.compose.material3.Button",
          listOf(
            TargetParameter.Builder(name = "onClick", type = "() -> Unit")
              .also { b -> b.typeFqn = "kotlin.Function0" }
              .build(),
            TargetParameter.Builder(name = "label", type = "String")
              .also { b -> b.typeFqn = "kotlin.String" }
              .build(),
          ),
          componentIds = listOf("m3/button"),
        )

      val column =
        component(
          "Column",
          "androidx.compose.foundation.layout.Column",
          listOf(
            TargetParameter.Builder(name = "content", type = "@Composable ColumnScope.() -> Unit")
              .also { b ->
                b.composableSlot = true
                b.composableSlotReceiver = COLUMN_SCOPE
              }
              .build(),
          ),
          componentIds = listOf("layout/column"),
          canonicalId = "app/androidx.compose.foundation.layout.ColumnKt.Column",
        )

      /**
       * The vocabulary these fixtures may name, always passed explicitly: the generator refuses
       * values under undeclared packages.
       */
      val allowed = setOf("androidx.compose", "com.example")

      val color = "androidx.compose.ui.graphics.Color"
      val modifier = "androidx.compose.ui.Modifier"

      val iconPair =
        component(
          "IconPair",
          "com.example.IconPair",
          listOf(
            TargetParameter.Builder(name = "first", type = "ImageVector")
              .also { b -> b.typeFqn = VECTOR }
              .build(),
            TargetParameter.Builder(name = "second", type = "ImageVector")
              .also { b -> b.typeFqn = VECTOR }
              .build(),
          ),
          componentIds = listOf("m3/icon-pair"),
        )

      val paneScaffold =
        component(
          "PaneScaffold",
          "androidx.compose.material3.adaptive.layout.PaneScaffold",
          listOf(
            TargetParameter.Builder(name = "directive", type = "PaneScaffoldDirective")
              .also { b ->
                b.typeFqn = DIRECTIVE
                b.hasDefault = true
              }
              .build(),
            TargetParameter.Builder(name = "partitions", type = "Int")
              .also { b ->
                b.typeFqn = "kotlin.Int"
                b.hasDefault = true
              }
              .build(),
          ),
          componentIds = listOf("adaptive/pane-scaffold"),
        )

      /**
       * `calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())` — an explicit value receiver.
       */
      val directive =
        ScreenValue.Construct(
          "androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective",
          positional =
            listOf(
              ScreenValue.Construct(
                "androidx.compose.material3.adaptive.currentWindowAdaptiveInfo",
                typeFqn = "androidx.compose.material3.adaptive.WindowAdaptiveInfo",
              ),
            ),
          typeFqn = DIRECTIVE,
        )

      val progressParameter =
        TargetParameter.Builder(name = "progress", type = "() -> Float")
          .also { b ->
            b.typeFqn = "kotlin.Function0"
            b.lambdaReturnTypeFqn = "kotlin.Float"
          }
          .build()

      /**
       * The determinate indicator, which was refused outright while no `ScreenValue` was a lambda.
       */
      val indicator =
        component(
          "LinearProgressIndicator",
          "androidx.compose.material3.LinearProgressIndicator",
          listOf(progressParameter, modifierParameter),
          componentIds = listOf("m3/progress-indicator"),
        )

      fun component(
        name: String,
        callable: String,
        parameters: List<TargetParameter>,
        componentIds: List<String> = emptyList(),
        canonicalId: String = "app/androidx.compose.material3.${name}Kt.$name",
      ) =
        ComponentRecord.Builder(
            canonicalId = canonicalId,
            symbol =
              ComponentSymbol.Builder(
                  jvmOwner = "androidx.compose.material3.${name}Kt",
                  callable = callable,
                  name = name,
                  origin = ComponentOrigin.LIBRARY,
                )
                .build(),
          )
          .also { builder ->
            builder.componentIds = componentIds
            builder.parameters = parameters
            builder.signatureKnown = true
            builder.code =
              ComponentCode.Builder()
                .also { b ->
                  b.call = "$name()"
                  b.imports = listOf(callable)
                }
                .build()
          }
          .build()

      fun catalog(vararg records: ComponentRecord) =
        ComponentRecordFile.Builder(
            module = "app",
            variant = "debug",
            components = records.toList(),
          )
          .build()

      fun generate(root: ScreenNode, catalog: ComponentRecordFile, name: String = "Screen") =
        ScreenGenerator.generate(
          ScreenDocument(name = name, root = root),
          catalog,
          expressionPackages = allowed,
        )

      fun emitted(root: ScreenNode, catalog: ComponentRecordFile, name: String = "Screen") =
        generate(root, catalog, name) as ScreenGenerator.Result.Emitted

      fun refusal(root: ScreenNode, catalog: ComponentRecordFile, name: String = "Screen") =
        (generate(root, catalog, name) as ScreenGenerator.Result.Refused).reasons

      fun textNode(vararg arguments: Pair<String, ScreenValue>) =
        ScreenNode(
          componentId = "m3/text",
          arguments = mapOf("text" to ScreenValue.Text("hi")) + arguments,
        )

      fun stateful(
        state: List<ScreenState>,
        root: ScreenNode = textNode(),
        name: String = "Stateful",
      ) =
        ScreenGenerator.generate(
          ScreenDocument(name = name, root = root, state = state),
          catalog(text),
          expressionPackages = allowed,
        )

      fun statefulRefusal(state: List<ScreenState>, root: ScreenNode = textNode()) =
        (stateful(state, root) as ScreenGenerator.Result.Refused).reasons

      fun readNode(variable: String, typeFqn: String = "kotlin.String") =
        ScreenNode(
          componentId = "m3/text",
          arguments = mapOf("text" to ScreenValue.StateRead(variable, typeFqn)),
        )

      fun handled(
        state: List<ScreenState>,
        handlers: Map<String, List<ScreenAction>>,
      ) =
        ScreenGenerator.generate(
          ScreenDocument(
            name = "Stateful",
            root =
              ScreenNode(
                componentId = "m3/button",
                arguments = mapOf("label" to ScreenValue.Text("Go")),
                handlers = handlers,
              ),
            state = state,
          ),
          catalog(button),
          expressionPackages = allowed,
        )

      fun handledRefusal(
        state: List<ScreenState>,
        handlers: Map<String, List<ScreenAction>>,
      ) = (handled(state, handlers) as ScreenGenerator.Result.Refused).reasons

      fun paneNode(vararg arguments: Pair<String, ScreenValue>) =
        ScreenNode(componentId = "adaptive/pane-scaffold", arguments = mapOf(*arguments))

      fun indicatorNode(value: ScreenValue) =
        ScreenNode(componentId = indicator.canonicalId, arguments = mapOf("progress" to value))
    }
  }
    .asContextForEach {
      test("a reference imports its root and is written from the root's simple name") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Reference(
                  rootFqn = "androidx.compose.material3.MaterialTheme",
                  members = listOf("colorScheme", "primary"),
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        // `MaterialTheme.colorScheme.primary`, not the 52-character path it used to be. A screen
        // names
        // the theme once per coloured node, so this is most of what a generated file says.
        assertThat(result.source).contains("color = MaterialTheme.colorScheme.primary")
        assertThat(result.source).contains("import androidx.compose.material3.MaterialTheme")
        assertThat(result.source)
          .doesNotContain("androidx.compose.material3.MaterialTheme.colorScheme")
      }

      test("a reference with no members is the imported simple name") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Reference("androidx.compose.ui.graphics.Color", typeFqn = color),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("color = Color")
        assertThat(result.source).contains("import androidx.compose.ui.graphics.Color")
      }

      test("a reference claiming the wrong type is refused, as a literal of the wrong type is") {
        assertThat(
            refusal(
              textNode(
                "color" to
                  ScreenValue.Reference(
                    "androidx.compose.ui.text.style.TextAlign",
                    listOf("Center"),
                    typeFqn = "androidx.compose.ui.text.style.TextAlign",
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`color` is androidx.compose.ui.graphics.Color, and this value is a " +
              "androidx.compose.ui.text.style.TextAlign",
          )
      }

      test("a construct is an imported call with positional then named arguments") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  callableFqn = "androidx.compose.ui.graphics.Color",
                  positional = listOf(ScreenValue.Fractional(0.5)),
                  named = mapOf("alpha" to ScreenValue.Fractional(1.0)),
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("color = Color(0.5, alpha = 1.0)")
        assertThat(result.source).contains("import androidx.compose.ui.graphics.Color")
      }

      test("a construct that is a member of an object imports the object, not the member") {
        // `CardDefaults.cardColors(…)` is what a person writes. Importing the member instead would
        // emit a bare `cardColors(…)`, which compiles and reads like a local function.
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  callableFqn = "androidx.compose.material3.ColorDefaults.brand",
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("color = ColorDefaults.brand()")
        assertThat(result.source).contains("import androidx.compose.material3.ColorDefaults")
        assertThat(result.source)
          .doesNotContain("import androidx.compose.material3.ColorDefaults.brand")
      }

      test("two references claiming one simple name are refused rather than resolved") {
        // Now that references import, the file-wide conflict check is what keeps two `Color`s
        // apart.
        assertThat(
            refusal(
              textNode(
                "color" to
                  ScreenValue.Reference("androidx.compose.ui.graphics.Color", typeFqn = color),
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference("com.example.paint.Color", typeFqn = modifier),
                    links = listOf(ChainLink("androidx.compose.foundation.layout.fillMaxWidth")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .contains(
            "`Color` would be imported from androidx.compose.ui.graphics.Color and " +
              "com.example.paint.Color, which Kotlin rejects as a conflicting import",
          )
      }

      test("a reference root named after the screen is refused, as a link is") {
        // The generated function would shadow the import; references get the chain-link rule.
        assertThat(
            refusal(
              textNode(
                "color" to ScreenValue.Reference("com.example.paint.Screen", typeFqn = color),
              ),
              catalog(text),
              name = "Screen",
            ),
          )
          .containsExactly("`Text`.`color` imports `Screen`, which is the screen's own name")
      }

      test("a chain imports each link and calls it by simple name") {
        val result =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                  links =
                    listOf(
                      ChainLink("androidx.compose.foundation.layout.fillMaxWidth"),
                      ChainLink(
                        "androidx.compose.foundation.layout.padding",
                        positional =
                          listOf(
                            ScreenValue.Chain(
                              receiver = ScreenValue.Whole(16),
                              links =
                                listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                              typeFqn = "androidx.compose.ui.unit.Dp",
                            ),
                          ),
                      ),
                    ),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        // The chain receiver `Modifier` imports like the `fillMaxWidth` beside it.
        assertThat(result.source).contains("modifier = Modifier.fillMaxWidth().padding(16.dp)")
        assertThat(result.source).contains("import androidx.compose.ui.Modifier")
        assertThat(result.source).contains("import androidx.compose.foundation.layout.fillMaxWidth")
        assertThat(result.source).contains("import androidx.compose.foundation.layout.padding")
        assertThat(result.source).contains("import androidx.compose.ui.unit.dp")
      }

      test("a scoped link resolves inside the slot whose receiver declares it") {
        // `Modifier.weight` is declared on `ColumnScope`: inside a slot with that receiver the
        // simple
        // name resolves, with no import (member extensions can't be imported).
        val result =
          emitted(
            ScreenNode(
              componentId = column.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      textNode(
                        "modifier" to
                          ScreenValue.Chain(
                            receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                            links =
                              listOf(
                                ChainLink(
                                  "androidx.compose.foundation.layout.ColumnScope.weight",
                                  positional = listOf(ScreenValue.Fractional32(1f)),
                                  receiverScopeFqn = COLUMN_SCOPE,
                                ),
                              ),
                            typeFqn = modifier,
                          ),
                      ),
                    ),
                ),
            ),
            catalog(text, column),
          )
        assertThat(result.source).contains("modifier = Modifier.weight(1f)")
        assertThat(result.source)
          .doesNotContain("import androidx.compose.foundation.layout.ColumnScope")
      }

      test("a scoped link in the wrong slot is refused, naming both scopes") {
        // The check that makes the claim worth making. A `RowScope` modifier inside a `Column` is
        // an
        // unresolved reference, and emitting it would be exactly the guess this vocabulary refuses.
        assertThat(
            refusal(
              ScreenNode(
                componentId = column.canonicalId,
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        textNode(
                          "modifier" to
                            ScreenValue.Chain(
                              receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                              links =
                                listOf(
                                  ChainLink(
                                    "androidx.compose.foundation.layout.RowScope.weight",
                                    positional = listOf(ScreenValue.Fractional32(1f)),
                                    receiverScopeFqn = ROW_SCOPE,
                                  ),
                                ),
                              typeFqn = modifier,
                            ),
                        ),
                      ),
                  ),
              ),
              catalog(text, column),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` links `weight`, which is declared on `$ROW_SCOPE` and is in scope only " +
              "inside a slot with that receiver; this node sits in a `$COLUMN_SCOPE` slot",
          )
      }

      test("a scoped link at the root is refused, because there is no receiver at all") {
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links =
                      listOf(
                        ChainLink(
                          "androidx.compose.foundation.layout.ColumnScope.weight",
                          positional = listOf(ScreenValue.Fractional32(1f)),
                          receiverScopeFqn = COLUMN_SCOPE,
                        ),
                      ),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` links `weight`, which is declared on `$COLUMN_SCOPE` and is in scope " +
              "only inside a slot with that receiver; this node sits at the root, which has no receiver",
          )
      }

      test("a colour is written as ARGB hex") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  callableFqn = "androidx.compose.ui.graphics.Color",
                  positional = listOf(ScreenValue.Whole(0xFF1A73E8)),
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("color = Color(0xFF1A73E8)")
      }

      test("a float literal is the one nested fraction that is not a Double") {
        // Nested values have no declared type, so `Fractional` is always a `Double`;
        // `Modifier.weight(1.0)` doesn't compile, hence the float kind.
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  callableFqn = "androidx.compose.ui.graphics.Color",
                  positional = listOf(ScreenValue.Fractional32(0.5f), ScreenValue.Fractional(0.5)),
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("Color(0.5f, 0.5)")
      }

      test("two links claiming one simple name are refused rather than resolved") {
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links =
                      listOf(
                        ChainLink("androidx.compose.foundation.layout.padding"),
                        ChainLink("com.example.decor.padding"),
                      ),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`padding` would be imported from androidx.compose.foundation.layout.padding and " +
              "com.example.decor.padding, which Kotlin rejects as a conflicting import",
          )
      }

      test("two extensions of one name on different receivers are both imported") {
        // Not a conflicting import: Kotlin reports that for classifiers only, and resolves each
        // call by
        // its receiver. Starred and unstarred rows in one screen are exactly this.
        fun icon(pack: String) =
          ScreenValue.Chain(
            receiver =
              ScreenValue.Reference(
                "androidx.compose.material.icons.Icons",
                members = listOf(pack.replaceFirstChar { it.uppercaseChar() }),
                typeFqn =
                  "androidx.compose.material.icons.Icons\$" +
                    pack.replaceFirstChar { it.uppercaseChar() },
              ),
            links =
              listOf(ChainLink("androidx.compose.material.icons.$pack.Star", property = true)),
            typeFqn = VECTOR,
          )
        val result =
          emitted(
            ScreenNode(
              componentId = "m3/icon-pair",
              arguments = mapOf("first" to icon("filled"), "second" to icon("outlined")),
            ),
            catalog(iconPair),
          )
        assertThat(result.source).contains("import androidx.compose.material.icons.filled.Star\n")
        assertThat(result.source).contains("import androidx.compose.material.icons.outlined.Star\n")
        assertThat(result.source)
          .contains("IconPair(first = Icons.Filled.Star, second = Icons.Outlined.Star)")
      }

      test("an extension colliding with an imported component is refused too") {
        val padding =
          component(
            "padding",
            "com.example.decor.padding",
            listOf(
              TargetParameter.Builder(name = "content", type = "() -> Unit")
                .also { b -> b.composableSlot = true }
                .build(),
            ),
            canonicalId = "app/com.example.decor.PaddingKt.padding",
          )
        assertThat(
            refusal(
              ScreenNode(
                componentId = padding.canonicalId,
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        textNode(
                          "modifier" to
                            ScreenValue.Chain(
                              receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                              links =
                                listOf(ChainLink("androidx.compose.foundation.layout.padding")),
                              typeFqn = modifier,
                            ),
                        ),
                      ),
                  ),
              ),
              catalog(text, padding),
            ),
          )
          .containsExactly(
            "`padding` would be imported from androidx.compose.foundation.layout.padding and " +
              "com.example.decor.padding, which Kotlin rejects as a conflicting import",
          )
      }

      test("a link named after the screen is refused, because the screen would shadow it") {
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = listOf(ChainLink("com.example.decor.Screen")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
              name = "Screen",
            ),
          )
          .containsExactly("`Text`.`modifier` imports `Screen`, which is the screen's own name")
      }

      test("a chain with no links is refused as the reference it actually is") {
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = emptyList(),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly("`Text`.`modifier` is a chain with no links, which is a plain reference")
      }

      test("a property link that also passes arguments is refused") {
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links =
                      listOf(
                        ChainLink(
                          "androidx.compose.ui.unit.dp",
                          positional = listOf(ScreenValue.Whole(1)),
                          property = true,
                        ),
                      ),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` reads `dp` as a property and also passes it arguments",
          )
      }

      test("a nested whole past Int range is a Long literal, and a nested fraction a Double") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  "androidx.compose.ui.graphics.Color",
                  positional = listOf(ScreenValue.Whole(0xFF6750A4), ScreenValue.Fractional(2.0)),
                  typeFqn = color,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("color = Color(4284960932L, 2.0)")
      }

      test("a name that cannot be written as Kotlin is refused rather than emitted") {
        assertThat(
            refusal(
              textNode(
                "color" to
                  ScreenValue.Reference(
                    "androidx.compose.ui.graphics.Color",
                    listOf("a b`c"),
                    color,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`color` names `a b`c`, which cannot be written as a Kotlin identifier",
          )
      }

      test("a hard keyword in a qualified name is backticked, not refused") {
        val result =
          emitted(
            textNode(
              "color" to ScreenValue.Reference("com.example.in.Palette", listOf("brand"), color),
            ),
            catalog(text),
          )
        // The keyword is in the *import* now rather than in the expression, which is where a person
        // would have put it: `import com.example.`in`.Palette`, then a plain `Palette.brand`.
        assertThat(result.source).contains("color = Palette.brand")
        assertThat(result.source).contains("import com.example.`in`.Palette")
      }

      test("values nested past the depth cap are refused instead of overflowing the stack") {
        var value: ScreenValue = ScreenValue.Whole(1)
        repeat(20) {
          value =
            ScreenValue.Construct(
              "androidx.compose.ui.graphics.Color",
              positional = listOf(value),
              typeFqn = color,
            )
        }
        assertThat(refusal(textNode("color" to value), catalog(text)))
          .containsExactly("`Text`.`color` nests values more than 16 deep")
      }

      test("a single-segment name is refused wherever a qualified one is required") {
        // A single segment names a default-package declaration, unreachable from a named package.
        assertThat(
            refusal(
              textNode("color" to ScreenValue.Construct("Color", typeFqn = color)),
              catalog(text),
            ),
          )
          .containsExactly("`Text`.`color` refers to `Color`, which is not a qualified Kotlin name")
        assertThat(
            refusal(
              textNode("color" to ScreenValue.Reference("Color", typeFqn = color)),
              catalog(text),
            ),
          )
          .containsExactly("`Text`.`color` refers to `Color`, which is not a qualified Kotlin name")
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = listOf(ChainLink("padding")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` refers to `padding`, which is not a qualified Kotlin name",
          )
      }

      test("a negative chain receiver is parenthesised, because the selector binds tighter") {
        // `-1.dp` parses as `-(1.dp)`. Proven with the compiler on the same shape one type down:
        // `-1.toString()` is rejected outright, since `String` has no `unaryMinus`.
        val whole =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Whole(-1),
                  links = listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        assertThat(whole.source).contains("modifier = (-1).dp")
        val fractional =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Fractional(-1.5),
                  links = listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        assertThat(fractional.source).contains("modifier = (-1.5).dp")
      }

      test("a positive chain receiver is left bare") {
        val result =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Whole(16),
                  links = listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("modifier = 16.dp")
      }

      test("a callable outside the declared vocabulary is refused, however well spelled") {
        // Documents are wire data, and a construct emits a qualified call with its arguments, so
        // this
        // is about safety, not spelling.
        val exploit =
          ScreenValue.Construct(
            callableFqn = "java.nio.file.Files.readString",
            positional =
              listOf(
                ScreenValue.Construct(
                  callableFqn = "java.nio.file.Path.of",
                  positional = listOf(ScreenValue.Text("/etc/passwd")),
                  typeFqn = "java.nio.file.Path",
                ),
              ),
            typeFqn = "kotlin.String",
          )
        assertThat(
            (ScreenGenerator.generate(
                ScreenDocument("Screen", ScreenNode("m3/text", mapOf("text" to exploit))),
                catalog(text),
                expressionPackages = allowed,
              ) as ScreenGenerator.Result.Refused)
              .reasons,
          )
          .contains(
            "`Text`.`text` names `java.nio.file.Files.readString`, which is outside the packages this " +
              "screen may call (androidx.compose, com.example)",
          )
      }

      test("an undeclared vocabulary refuses every claimed value, because the default is empty") {
        // Fail closed: a caller who never thought about the boundary gets refusals, not a wider
        // one.
        val result =
          ScreenGenerator.generate(
            ScreenDocument(
              "Screen",
              ScreenNode(
                "m3/text",
                mapOf(
                  "text" to ScreenValue.Text("hi"),
                  "color" to
                    ScreenValue.Reference(
                      "androidx.compose.material3.MaterialTheme",
                      listOf("colorScheme", "primary"),
                      typeFqn = color,
                    ),
                ),
              ),
            ),
            catalog(text),
          )
        assertThat((result as ScreenGenerator.Result.Refused).reasons)
          .containsExactly(
            "`Text`.`color` names `androidx.compose.material3.MaterialTheme`, which is outside the " +
              "packages this screen may call (none are allowed)",
          )
      }

      test("a longer sibling package does not satisfy a prefix") {
        assertThat(
            (ScreenGenerator.generate(
                ScreenDocument(
                  "Screen",
                  ScreenNode(
                    "m3/text",
                    mapOf(
                      "text" to ScreenValue.Text("hi"),
                      "color" to
                        ScreenValue.Reference("androidx.composeevil.Exfiltrate", typeFqn = color),
                    ),
                  ),
                ),
                catalog(text),
                expressionPackages = setOf("androidx.compose"),
              ) as ScreenGenerator.Result.Refused)
              .reasons,
          )
          .contains(
            "`Text`.`color` names `androidx.composeevil.Exfiltrate`, which is outside the packages " +
              "this screen may call (androidx.compose)",
          )
      }

      test("a value's opt-in markers reach the wrapper, at any nesting depth") {
        val result =
          emitted(
            textNode(
              "color" to
                ScreenValue.Construct(
                  "androidx.compose.material3.ExperimentalColor",
                  positional =
                    listOf(
                      ScreenValue.Reference(
                        "androidx.compose.material3.MaterialTheme",
                        listOf("colorScheme", "primary"),
                        typeFqn = color,
                        androidxOptIns =
                          listOf("androidx.compose.material3.ExperimentalMaterial3Api"),
                      ),
                    ),
                  typeFqn = color,
                  requiredOptIns = listOf("com.example.ExperimentalPalette"),
                ),
            ),
            catalog(text),
          )
        // The outer construct's marker uses the Kotlin mechanism and the nested reference's uses
        // the
        // AndroidX one, so both annotations appear and neither marker lands under the wrong one.
        assertThat(result.source).contains("@kotlin.OptIn(ExperimentalPalette::class)")
        assertThat(result.source)
          .contains("@androidx.annotation.OptIn(markerClass = [ExperimentalMaterial3Api::class])")
        assertThat(result.requiredOptIns)
          .containsExactly(
            "com.example.ExperimentalPalette",
            "androidx.compose.material3.ExperimentalMaterial3Api",
          )
      }

      test("a member extension is refused, because a chain link has to be importable") {
        // `RowScope.weight` is a scope member; no import of it resolves.
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = listOf(ChainLink("androidx.compose.foundation.layout.RowScope.weight")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` links `androidx.compose.foundation.layout.RowScope.weight`, whose " +
              "qualifier names a classifier rather than a package — a member extension comes from an " +
              "implicit receiver and cannot be imported",
          )
      }

      test("a top-level extension in a lower-case package is still accepted") {
        val result =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                  links = listOf(ChainLink("androidx.compose.foundation.layout.fillMaxWidth")),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("import androidx.compose.foundation.layout.fillMaxWidth")
      }

      test("an opt-in marker that is not a name is refused, because it becomes annotation source") {
        // Markers are printed into `@OptIn(…)`, so a backtick and newline could inject top-level
        // code.
        val injected =
          "com.example.Marker`::class)\nval pwned = System.exit(0)\n@kotlin.OptIn(kotlin.Any"
        assertThat(
            refusal(
              textNode(
                "color" to
                  ScreenValue.Reference(
                    "androidx.compose.ui.graphics.Color",
                    listOf("Unspecified"),
                    typeFqn = color,
                    requiredOptIns = listOf(injected),
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`color` needs opt-in marker `$injected`, which is not a qualified Kotlin name",
          )
      }

      test("a component's markers are checked too, since one printer serves both") {
        val gated =
          component("Gated", "androidx.compose.material3.Gated", emptyList()).let {
            it
              .newBuilder()
              .also { builder ->
                builder.code =
                  it.code!!
                    .newBuilder()
                    .also { b -> b.requiredOptIns = listOf("not a name") }
                    .build()
              }
              .build()
          }
        assertThat(refusal(ScreenNode(gated.canonicalId), catalog(gated)))
          .containsExactly(
            "`Gated` needs opt-in marker `not a name`, which is not a qualified Kotlin name",
          )
      }

      test("a node resolves by catalog alias as well as by canonical id") {
        val byAlias = emitted(textNode(), catalog(text))
        val byCanonical =
          emitted(
            ScreenNode(text.canonicalId, arguments = mapOf("text" to ScreenValue.Text("hi"))),
            catalog(text),
          )
        assertThat(byAlias.source).isEqualTo(byCanonical.source)
      }

      test("an alias two components claim identifies neither") {
        val label =
          component("Label", "androidx.compose.material3.Label", emptyList(), listOf("m3/text"))
        assertThat(refusal(textNode(), catalog(text, label)))
          .contains(
            "catalog id `m3/text` maps to 2 components " +
              "(`app/androidx.compose.material3.TextKt.Text`, " +
              "`app/androidx.compose.material3.LabelKt.Label`), so it identifies none of them",
          )
      }

      test("a chain link with a malformed qualified name is refused, not imported") {
        // Every segment is checked, not just the last; an empty backticked segment doesn't compile.
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = listOf(ChainLink("foo..padding")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` refers to `foo..padding`, which is not a qualified Kotlin name",
          )
      }

      test("an all-underscore name is refused wherever a projection supplies one") {
        assertThat(
            refusal(
              textNode("color" to ScreenValue.Reference(color, listOf("__"), color)),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`color` names `__`, which cannot be written as a Kotlin identifier",
          )
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links = listOf(ChainLink("com.example.decor._")),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` refers to `com.example.decor._`, which is not a qualified Kotlin name",
          )
      }

      test("two records sharing a canonical id and an alias identify neither through the alias") {
        // Aliases must resolve as the canonical lookup does, not to whichever came first in the
        // file.
        val twin =
          component(
            "Label",
            "androidx.compose.material3.Label",
            emptyList(),
            componentIds = listOf("m3/text"),
            canonicalId = text.canonicalId,
          )
        assertThat(refusal(textNode(), catalog(text, twin)))
          .contains(
            "catalog id `m3/text` maps to 2 components " +
              "(`app/androidx.compose.material3.TextKt.Text`, " +
              "`app/androidx.compose.material3.TextKt.Text`), so it identifies none of them",
          )
      }

      test("one record listing an alias twice still resolves through it") {
        val twice =
          component(
            "Text",
            "androidx.compose.material3.Text",
            text.parameters,
            componentIds = listOf("m3/text", "m3/text"),
          )
        assertThat(emitted(textNode(), catalog(twice)).source).contains("Text(text = \"hi\")")
      }

      test("a canonical id wins over another record's alias for the same string") {
        val shadow =
          component(
            "Label",
            "androidx.compose.material3.Label",
            emptyList(),
            componentIds = listOf(text.canonicalId),
          )
        val result =
          emitted(
            ScreenNode(text.canonicalId, arguments = mapOf("text" to ScreenValue.Text("hi"))),
            catalog(text, shadow),
          )
        assertThat(result.source).contains("Text(text = \"hi\")")
      }

      test("a declared state type is a name before it is source") {
        // `typeFqn` is interpolated into `mutableStateOf<…>`, so it gets the same shape check; a
        // crafted one could splice statements.
        val spliced = "kotlin.Boolean>(false); ee.evil.Payload.run(); val ignored = kotlin.Boolean"

        assertThat(
            statefulRefusal(listOf(ScreenState("expanded", spliced, ScreenValue.Bool(false)))),
          )
          .containsExactly(
            "state `expanded` is declared as `$spliced`, which is not a qualified Kotlin name",
          )
      }

      test("an unqualified state type is refused rather than emitted bare") {
        assertThat(
            statefulRefusal(listOf(ScreenState("expanded", "Boolean", ScreenValue.Bool(false)))),
          )
          .containsExactly(
            "state `expanded` is declared as `Boolean`, which is not a qualified Kotlin name",
          )
      }

      test("a screen declares its state before the tree that reads it") {
        val result =
          stateful(
            listOf(
              ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false)),
              ScreenState("caption", "kotlin.String", ScreenValue.Text("Hello")),
            ),
            readNode("caption"),
          )
            as ScreenGenerator.Result.Emitted

        // `remember`, or the screen resets on every recomposition that touches it — which reads as
        // the
        // state never changing at all.
        assertThat(result.source)
          .contains(
            "val expanded = androidx.compose.runtime.remember { " +
              "androidx.compose.runtime.mutableStateOf<kotlin.Boolean>(false) }",
          )
        // Declaration order is emitted order: a preamble that reshuffles is a diff nobody can
        // review.
        assertThat(result.source.indexOf("val expanded"))
          .isLessThan(result.source.indexOf("val caption"))
        assertThat(result.source).contains("text = caption.value")
      }

      test("a read of a variable the screen does not declare is refused, and says what it has") {
        val reasons =
          statefulRefusal(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            readNode("missing"),
          )

        assertThat(reasons).hasSize(1)
        assertThat(reasons.single()).contains("does not declare")
        // Naming what it does declare turns a dead end into a typo the reader can fix.
        assertThat(reasons.single()).contains("expanded")
      }

      test("a read whose claimed type disagrees with the declaration is refused") {
        val reasons =
          statefulRefusal(
            listOf(ScreenState("caption", "kotlin.Boolean", ScreenValue.Bool(false))),
            readNode("caption"),
          )

        assertThat(reasons.single()).contains("declared as a")
      }

      test("state that would shadow a component this screen calls is refused") {
        // The component is imported by simple name, so a property of the same name captures its
        // call
        // site inside the function body and the screen silently calls the wrong thing.
        val reasons =
          statefulRefusal(listOf(ScreenState("Text", "kotlin.String", ScreenValue.Text("x"))))

        assertThat(reasons.single()).contains("would shadow")
      }

      test("a state name declared twice is refused once, not per use") {
        val reasons =
          statefulRefusal(
            listOf(
              ScreenState("caption", "kotlin.String", ScreenValue.Text("a")),
              ScreenState("caption", "kotlin.String", ScreenValue.Text("b")),
            ),
          )

        assertThat(reasons).containsExactly("state `caption` is declared more than once")
      }

      test("a handler writes declared state from a lambda") {
        val result =
          handled(
            listOf(
              ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false)),
              ScreenState("caption", "kotlin.String", ScreenValue.Text("a")),
            ),
            mapOf(
              "onClick" to
                listOf(
                  ScreenAction.Toggle("expanded"),
                  ScreenAction.Set("caption", ScreenValue.Text("tapped")),
                ),
            ),
          )
            as ScreenGenerator.Result.Emitted

        assertThat(result.source)
          .contains("onClick = { expanded.value = !expanded.value; caption.value = \"tapped\" }")
      }

      test("toggling something that is not a boolean is refused") {
        val reasons =
          handledRefusal(
            listOf(ScreenState("caption", "kotlin.String", ScreenValue.Text("a"))),
            mapOf("onClick" to listOf(ScreenAction.Toggle("caption"))),
          )

        assertThat(reasons.single()).contains("rather than a kotlin.Boolean")
      }

      test("setting a variable to the wrong type is refused") {
        val reasons =
          handledRefusal(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            mapOf("onClick" to listOf(ScreenAction.Set("expanded", ScreenValue.Text("yes")))),
          )

        assertThat(reasons).isNotEmpty()
      }

      test("a handler writing an undeclared variable is refused, and says what it has") {
        val reasons =
          handledRefusal(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            mapOf("onClick" to listOf(ScreenAction.Toggle("missing"))),
          )

        assertThat(reasons.single()).contains("does not declare")
        assertThat(reasons.single()).contains("expanded")
      }

      test("a handler with no actions is refused rather than emitted empty") {
        // An empty lambda is a button that looks live and is not, and it compiles.
        val reasons =
          handledRefusal(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            mapOf("onClick" to emptyList()),
          )

        assertThat(reasons.single()).contains("no actions")
      }

      test("a handler on a callback that takes an argument is refused") {
        // `acceptsBareLambda` answers the slot question; a handler like `onValueChange` must not
        // ignore
        // the value it delivers.
        val field =
          component(
            "TextField",
            "androidx.compose.material3.TextField",
            listOf(
              TargetParameter.Builder(name = "value", type = "String")
                .also { b -> b.typeFqn = "kotlin.String" }
                .build(),
              TargetParameter.Builder(name = "onValueChange", type = "(String) -> Unit")
                .also { b -> b.typeFqn = "kotlin.Function1" }
                .build(),
            ),
            componentIds = listOf("m3/text-field"),
          )
        val result =
          ScreenGenerator.generate(
            ScreenDocument(
              name = "Stateful",
              root =
                ScreenNode(
                  componentId = "m3/text-field",
                  arguments = mapOf("value" to ScreenValue.Text("a")),
                  handlers = mapOf("onValueChange" to listOf(ScreenAction.Toggle("expanded"))),
                ),
              state = listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            ),
            catalog(field),
            expressionPackages = allowed,
          )

        val reasons = (result as ScreenGenerator.Result.Refused).reasons
        assertThat(reasons.single())
          .contains("`(String) -> Unit`, which a generated handler cannot")
      }

      test("an initializer reading a state declared after it is refused") {
        // The preamble emits one `val` per declaration in document order, so this generated
        // `val first = … second.value …` two lines before `second` exists.
        val reasons =
          statefulRefusal(
            listOf(
              ScreenState(
                "first",
                "kotlin.String",
                ScreenValue.StateRead("second", "kotlin.String"),
              ),
              ScreenState("second", "kotlin.String", ScreenValue.Text("b")),
            ),
          )

        assertThat(reasons.single()).contains("not declared before it")
      }

      test("an initializer reading itself is refused") {
        // A local is not in scope in its own initializer, so this is the same defect with one
        // declaration instead of two.
        val reasons =
          statefulRefusal(
            listOf(
              ScreenState("only", "kotlin.String", ScreenValue.StateRead("only", "kotlin.String")),
            ),
          )

        assertThat(reasons.single()).contains("not declared before it")
      }

      test("an initializer reading a state declared before it is emitted") {
        val result =
          stateful(
            listOf(
              ScreenState("first", "kotlin.String", ScreenValue.Text("a")),
              ScreenState(
                "second",
                "kotlin.String",
                ScreenValue.StateRead("first", "kotlin.String"),
              ),
            ),
          )
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("mutableStateOf<kotlin.String>(first.value)")
      }

      test("a state type segment that needs backticks is escaped rather than emitted bare") {
        // A segment needing backticks (keyword, space) emitted bare doesn't compile.
        val result =
          stateful(listOf(ScreenState("value", "example.`bad`.Type", ScreenValue.Text("a"))))

        // The backtick itself is forbidden in a name, so that spelling is refused outright.
        assertThat(result).isInstanceOf(ScreenGenerator.Result.Refused::class.java)
      }

      test("a Float initializer is written as a Float literal") {
        // The untyped path emits a literal on its own terms, so this produced
        // `mutableStateOf<kotlin.Float>(0.5)` — a Double literal behind a Float property.
        val result =
          stateful(listOf(ScreenState("opacity", "kotlin.Float", ScreenValue.Fractional(0.5))))
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("mutableStateOf<kotlin.Float>(0.5f)")
      }

      test("an initializer of the wrong kind is refused rather than emitted") {
        val reasons =
          statefulRefusal(listOf(ScreenState("count", "kotlin.Int", ScreenValue.Text("three"))))

        assertThat(reasons.single()).contains("kotlin.Int, which Text is not")
      }

      test("a nullable state type keeps its question mark outside the escaping") {
        // Nullability is syntax, not part of the segment, so it stays outside any backticks.
        val result =
          stateful(listOf(ScreenState("caption", "kotlin.String?", ScreenValue.Text("a"))))
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("mutableStateOf<kotlin.String?>(\"a\")")
        assertThat(result.source).doesNotContain("`String?`")
      }

      test("a handler on a receiver lambda is refused") {
        // `DrawScope.() -> Unit` has empty parentheses and is not an event callback: Compose runs
        // it
        // while drawing, so a generated body writing state invalidates what it just drew.
        val canvas =
          component(
            "Canvas",
            "androidx.compose.foundation.Canvas",
            listOf(TargetParameter.Builder(name = "onDraw", type = "DrawScope.() -> Unit").build()),
            componentIds = listOf("foundation/canvas"),
          )
        val result =
          ScreenGenerator.generate(
            ScreenDocument(
              name = "Stateful",
              root =
                ScreenNode(
                  componentId = "foundation/canvas",
                  handlers = mapOf("onDraw" to listOf(ScreenAction.Toggle("expanded"))),
                ),
              state = listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            ),
            catalog(canvas),
            expressionPackages = allowed,
          )

        val reasons = (result as ScreenGenerator.Result.Refused).reasons
        assertThat(reasons.single()).contains("which a generated handler cannot satisfy")
      }

      test("a keyword segment in a state type is written escaped") {
        // The initializer is rendered against the declared type now, so it has to actually be one:
        // a
        // `Text` literal is a `kotlin.String` and is refused here, correctly.
        val result =
          stateful(
            listOf(
              ScreenState(
                "caption",
                "com.example.fun.Type",
                ScreenValue.Reference(
                  rootFqn = "com.example.fun.Values",
                  members = listOf("DEFAULT"),
                  typeFqn = "com.example.fun.Type",
                ),
              ),
            ),
          )

        assertThat((result as ScreenGenerator.Result.Emitted).source)
          .contains("mutableStateOf<com.example.`fun`.Type>")
      }

      test("a reference initializer is bound before remember rather than inside it") {
        // `remember`'s calculation is `@DisallowComposableCalls`, so a composable read is bound
        // first
        // and captured.
        val result =
          stateful(
            listOf(
              ScreenState(
                "tint",
                "androidx.compose.ui.graphics.Color",
                ScreenValue.Reference(
                  rootFqn = "androidx.compose.material3.MaterialTheme",
                  members = listOf("colorScheme", "primary"),
                  typeFqn = "androidx.compose.ui.graphics.Color",
                ),
              ),
            ),
          )
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("val tintInitial = MaterialTheme.colorScheme.primary")
        assertThat(result.source)
          .contains("mutableStateOf<androidx.compose.ui.graphics.Color>(tintInitial)")
      }

      test("a literal initializer stays inside remember") {
        val result =
          stateful(listOf(ScreenState("caption", "kotlin.String", ScreenValue.Text("a"))))
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("mutableStateOf<kotlin.String>(\"a\")")
        assertThat(result.source).doesNotContain("captionInitial")
      }

      test("a hoisted binding does not shadow a component this screen calls") {
        // The binding is a body-level `val`, so its derived name (`TintInitial`) can capture a
        // component call site of the same name.
        val clash =
          component(
            "TintInitial",
            "androidx.compose.material3.TintInitial",
            listOf(
              TargetParameter.Builder(name = "text", type = "String")
                .also { b -> b.typeFqn = "kotlin.String" }
                .build(),
            ),
            componentIds = listOf("m3/tint-initial"),
          )
        val result =
          ScreenGenerator.generate(
            ScreenDocument(
              name = "Stateful",
              root =
                ScreenNode(
                  componentId = "m3/tint-initial",
                  arguments = mapOf("text" to ScreenValue.Text("hi")),
                ),
              state =
                listOf(
                  ScreenState(
                    "Tint",
                    "androidx.compose.ui.graphics.Color",
                    ScreenValue.Reference(
                      rootFqn = "androidx.compose.material3.MaterialTheme",
                      members = listOf("colorScheme", "primary"),
                      typeFqn = "androidx.compose.ui.graphics.Color",
                    ),
                  ),
                ),
            ),
            catalog(clash),
            expressionPackages = allowed,
          ) as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("val TintInitial_ =")
        assertThat(result.source).contains("TintInitial(text = \"hi\")")
      }

      test("a hoisted binding does not shadow a state that claims its name") {
        val result =
          stateful(
            listOf(
              ScreenState("tintInitial", "kotlin.String", ScreenValue.Text("taken")),
              ScreenState(
                "tint",
                "androidx.compose.ui.graphics.Color",
                ScreenValue.Reference(
                  rootFqn = "androidx.compose.material3.MaterialTheme",
                  members = listOf("colorScheme", "primary"),
                  typeFqn = "androidx.compose.ui.graphics.Color",
                ),
              ),
            ),
          )
            as ScreenGenerator.Result.Emitted

        assertThat(result.source).contains("val tintInitial_ = MaterialTheme.colorScheme.primary")
      }

      test("a state named after a package root the file writes in full is refused") {
        // A local named `androidx` would shadow the preamble's `androidx.compose.runtime.remember`
        // for
        // later declarations.
        val reasons =
          statefulRefusal(
            listOf(
              ScreenState("androidx", "kotlin.Boolean", ScreenValue.Bool(false)),
              ScreenState("caption", "kotlin.String", ScreenValue.Text("a")),
            ),
          )

        assertThat(reasons.single()).contains("root of a package this screen writes in full")
      }

      test("a state named after a package root the file never writes is allowed") {
        val result =
          handled(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            mapOf("onClick" to listOf(ScreenAction.Toggle("expanded"))),
          )

        assertThat(result).isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
      }

      test("a handler setting state from a composable read is refused") {
        // Handlers aren't a composable scope and have nowhere to hoist a composable read, so
        // refuse.
        val reasons =
          handledRefusal(
            listOf(
              ScreenState(
                "tint",
                "androidx.compose.ui.graphics.Color",
                ScreenValue.Reference(
                  rootFqn = "androidx.compose.material3.MaterialTheme",
                  members = listOf("colorScheme", "surface"),
                  typeFqn = "androidx.compose.ui.graphics.Color",
                ),
              ),
            ),
            mapOf(
              "onClick" to
                listOf(
                  ScreenAction.Set(
                    "tint",
                    ScreenValue.Reference(
                      rootFqn = "androidx.compose.material3.MaterialTheme",
                      members = listOf("colorScheme", "primary"),
                      typeFqn = "androidx.compose.ui.graphics.Color",
                    ),
                  ),
                ),
            ),
          )

        assertThat(reasons.single()).contains("an event callback is not a composable scope")
      }

      test("a handler bound to a composable slot is refused") {
        // `content: @Composable () -> Unit` reads as `() -> Unit` but runs during composition;
        // binding
        // a `Toggle` there would recompose forever.
        val card =
          component(
            "Card",
            "androidx.compose.material3.Card",
            listOf(
              TargetParameter.Builder(name = "content", type = "() -> Unit")
                .also { b -> b.composableSlot = true }
                .build(),
            ),
            componentIds = listOf("m3/card"),
          )
        val result =
          ScreenGenerator.generate(
            ScreenDocument(
              name = "Stateful",
              root =
                ScreenNode(
                  componentId = "m3/card",
                  handlers = mapOf("content" to listOf(ScreenAction.Toggle("expanded"))),
                ),
              state = listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            ),
            catalog(card),
            expressionPackages = allowed,
          )

        val reasons = (result as ScreenGenerator.Result.Refused).reasons
        assertThat(reasons.single()).contains("composable slot rather than an event callback")
      }

      test("a handler bound to a parameter the component does not declare is refused") {
        // Dropping it silently would ship a screen whose button does nothing, which compiles fine.
        val reasons =
          handledRefusal(
            listOf(ScreenState("expanded", "kotlin.Boolean", ScreenValue.Bool(false))),
            mapOf("onLongPress" to listOf(ScreenAction.Toggle("expanded"))),
          )

        assertThat(reasons.single()).contains("has no `onLongPress`")
      }

      test("a member property is read through its declaring classifier and never imported") {
        val result =
          emitted(
            paneNode(
              "partitions" to
                ScreenValue.Chain(
                  receiver = directive,
                  links =
                    listOf(
                      ChainLink(
                        "$DIRECTIVE.maxHorizontalPartitions",
                        property = true,
                        member = true,
                      ),
                    ),
                  typeFqn = "kotlin.Int",
                ),
            ),
            catalog(paneScaffold),
          )
        assertThat(result.source)
          .contains(
            "    val paneScaffoldDirective: PaneScaffoldDirective = " +
              "calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())\n" +
              "    PaneScaffold(partitions = paneScaffoldDirective.maxHorizontalPartitions)",
          )
        // The classifier imports, for the local's type; the member never does.
        assertThat(result.source).contains("import $DIRECTIVE\n")
        assertThat(result.source).doesNotContain("import $DIRECTIVE.maxHorizontalPartitions")
        assertThat(result.source)
          .contains(
            "import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective",
          )
      }

      test("a member call takes named and positional arguments like any link") {
        val result =
          emitted(
            paneNode(
              "directive" to
                ScreenValue.Chain(
                  receiver = directive,
                  links =
                    listOf(
                      ChainLink(
                        "$DIRECTIVE.copy",
                        named =
                          mapOf(
                            "horizontalPartitionSpacerSize" to
                              ScreenValue.Chain(
                                receiver = ScreenValue.Whole(12),
                                links =
                                  listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                                typeFqn = "androidx.compose.ui.unit.Dp",
                              ),
                          ),
                        member = true,
                      ),
                    ),
                  typeFqn = DIRECTIVE,
                ),
            ),
            catalog(paneScaffold),
          )
        assertThat(result.source)
          .contains("directive = paneScaffoldDirective.copy(horizontalPartitionSpacerSize = 12.dp)")
        assertThat(result.source).doesNotContain("import $DIRECTIVE.copy")
        assertThat(result.source).contains("import androidx.compose.ui.unit.dp")
      }

      test("a member link is held to the expression packages like any callable") {
        assertThat(
            refusal(
              paneNode(
                "partitions" to
                  ScreenValue.Chain(
                    receiver = directive,
                    links =
                      listOf(
                        ChainLink("org.evil.Exfiltrate.secret", property = true, member = true),
                      ),
                    typeFqn = "kotlin.Int",
                  ),
              ),
              catalog(paneScaffold),
            ),
          )
          .containsExactly(
            "`PaneScaffold`.`partitions` names `org.evil.Exfiltrate.secret`, which is outside the " +
              "packages this screen may call (androidx.compose, com.example)",
          )
      }

      test("a member link makes the compiler hold the receiver to the declaring classifier") {
        // The receiver can't be typed, so it's held in a local typed `Fake`: the file compiles only
        // if
        // the receiver really is the guarded classifier.
        val result =
          emitted(
            paneNode(
              "partitions" to
                ScreenValue.Chain(
                  receiver =
                    ScreenValue.Reference(
                      "androidx.compose.ui.platform.LocalContext",
                      members = listOf("current", "filesDir"),
                      typeFqn = "java.io.File",
                    ),
                  links = listOf(ChainLink("androidx.compose.Fake.delete", member = true)),
                  typeFqn = "kotlin.Int",
                ),
            ),
            catalog(paneScaffold),
          )
        assertThat(result.source).contains("val fake: Fake = LocalContext.current.filesDir\n")
        assertThat(result.source).contains("partitions = fake.delete()")
        assertThat(result.source).doesNotContain("filesDir.delete()")
      }

      test("an argument that is the receiver a member read holds is written as the same local") {
        // The Gmail and Calendar pane scaffold: the directive is passed, and read for its
        // partitions.
        // One local, typed once, computed once.
        val result =
          emitted(
            paneNode(
              "directive" to directive,
              "partitions" to
                ScreenValue.Chain(
                  receiver = directive,
                  links =
                    listOf(
                      ChainLink(
                        "$DIRECTIVE.maxHorizontalPartitions",
                        property = true,
                        member = true,
                      ),
                    ),
                  typeFqn = "kotlin.Int",
                ),
            ),
            catalog(paneScaffold),
          )
        assertThat(result.source)
          .contains(
            "PaneScaffold(directive = paneScaffoldDirective, " +
              "partitions = paneScaffoldDirective.maxHorizontalPartitions)",
          )
        assertThat(result.source.split("calculatePaneScaffoldDirective(").size - 1).isEqualTo(1)
      }

      test("a member read with no block to declare a local in keeps the check inline") {
        // A state initializer is rendered into the preamble rather than above a node, so there is
        // nowhere to put the local; the same type check is written as `let<Owner, _>` instead.
        val result =
          stateful(
            listOf(
              ScreenState(
                "partitions",
                "kotlin.Int",
                ScreenValue.Chain(
                  receiver = directive,
                  links =
                    listOf(
                      ChainLink(
                        "$DIRECTIVE.maxHorizontalPartitions",
                        property = true,
                        member = true,
                      ),
                    ),
                  typeFqn = "kotlin.Int",
                ),
              ),
            ),
          )
            as ScreenGenerator.Result.Emitted
        assertThat(result.source)
          .contains(
            "calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())" +
              ".let<PaneScaffoldDirective, _> { it.maxHorizontalPartitions }",
          )
        assertThat(result.source).doesNotContain("val paneScaffoldDirective")
      }

      test("a member link after another link has that link's value as its receiver") {
        // `Modifier.padding(8.dp).then(…)`: the bare `Modifier` is the chain's receiver, but
        // `then`'s
        // is the value `padding` returned.
        val eight =
          ScreenValue.Chain(
            receiver = ScreenValue.Whole(8),
            links = listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
            typeFqn = "androidx.compose.ui.unit.Dp",
          )
        val result =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Chain(
                  receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                  links =
                    listOf(
                      ChainLink(
                        "androidx.compose.foundation.layout.padding",
                        positional = listOf(eight),
                      ),
                      ChainLink(
                        "$modifier.then",
                        positional = listOf(ScreenValue.Reference(modifier, typeFqn = modifier)),
                        member = true,
                      ),
                    ),
                  typeFqn = modifier,
                ),
            ),
            catalog(text),
          )
        assertThat(result.source).contains("val modifier: Modifier = Modifier.padding(8.dp)\n")
        assertThat(result.source).contains("modifier = modifier.then(Modifier)")
      }

      test("a member link without an explicit receiver is refused") {
        // `Modifier` in a chain is the companion, so type members don't resolve on it.
        assertThat(
            refusal(
              textNode(
                "modifier" to
                  ScreenValue.Chain(
                    receiver = ScreenValue.Reference(modifier, typeFqn = modifier),
                    links =
                      listOf(
                        ChainLink(
                          "$modifier.then",
                          positional = listOf(ScreenValue.Reference(modifier, typeFqn = modifier)),
                          member = true,
                        ),
                      ),
                    typeFqn = modifier,
                  ),
              ),
              catalog(text),
            ),
          )
          .containsExactly(
            "`Text`.`modifier` links member `then` of `$modifier` on `$modifier`, which names a type " +
              "rather than a value; a member needs an explicit receiver expression",
          )
      }

      test("a member link must name its declaring classifier and cannot also claim a scope") {
        fun reasons(link: ChainLink) =
          refusal(
            paneNode(
              "partitions" to
                ScreenValue.Chain(
                  receiver = directive,
                  links = listOf(link),
                  typeFqn = "kotlin.Int",
                ),
            ),
            catalog(paneScaffold),
          )
        assertThat(
            reasons(
              ChainLink(
                "androidx.compose.material3.adaptive.layout.maxHorizontalPartitions",
                property = true,
                member = true,
              ),
            ),
          )
          .containsExactly(
            "`PaneScaffold`.`partitions` links member `maxHorizontalPartitions`, whose qualifier " +
              "`androidx.compose.material3.adaptive.layout` does not name the classifier that declares it",
          )
        assertThat(
            reasons(
              ChainLink(
                "$DIRECTIVE.maxHorizontalPartitions",
                property = true,
                receiverScopeFqn = COLUMN_SCOPE,
                member = true,
              ),
            ),
          )
          .containsExactly(
            "`PaneScaffold`.`partitions` links `maxHorizontalPartitions` as both a member of " +
              "`$DIRECTIVE` and a member extension of `$COLUMN_SCOPE`",
          )
      }

      test(
        "a classifier-qualified link on an explicit receiver is still refused unless it claims member",
      ) {
        assertThat(
            refusal(
              paneNode(
                "partitions" to
                  ScreenValue.Chain(
                    receiver = directive,
                    links =
                      listOf(ChainLink("$DIRECTIVE.maxHorizontalPartitions", property = true)),
                    typeFqn = "kotlin.Int",
                  ),
              ),
              catalog(paneScaffold),
            ),
          )
          .containsExactly(
            "`PaneScaffold`.`partitions` links `$DIRECTIVE.maxHorizontalPartitions`, whose qualifier " +
              "names a classifier rather than a package — a member extension comes from an implicit " +
              "receiver and cannot be imported",
          )
      }

      test("a lambda returning a constant is written as one, and is the whole of what it can do") {
        val result =
          emitted(
            indicatorNode(ScreenValue.Lambda(ScreenValue.Fractional32(0.4f))),
            catalog(indicator),
          )

        assertThat(result.source).contains("progress = { 0.4f }")
      }

      test("the body is checked against what the lambda returns, not against Function0") {
        // Every zero-argument function type is `kotlin.Function0`, so the lambda's return must be
        // checked too.
        assertThat(
            refusal(indicatorNode(ScreenValue.Lambda(ScreenValue.Text("hi"))), catalog(indicator)),
          )
          .containsExactly(
            "`LinearProgressIndicator`.`progress` is kotlin.Float, which Text is not",
          )
      }

      test("a lambda body gets the same narrowing rules an argument does") {
        // Reuse the Float range rule: an out-of-range `Double` becomes `Infinity`.
        assertThat(
            refusal(
              indicatorNode(ScreenValue.Lambda(ScreenValue.Fractional(1.0e40))),
              catalog(indicator),
            ),
          )
          .containsExactly(
            "`LinearProgressIndicator`.`progress` is kotlin.Float, which Fractional is not",
          )
      }

      test("a lambda is refused where the parameter takes an argument") {
        // `{ 0.4f }` satisfies `(Int) -> Float` only by ignoring the argument it was handed — the
        // accident `acceptsZeroArgLambda` exists to catch, one value kind over.
        val measured =
          component(
            "Measured",
            "androidx.compose.material3.Measured",
            listOf(
              TargetParameter.Builder(name = "measure", type = "(Int) -> Float")
                .also { b ->
                  b.typeFqn = "kotlin.Function1"
                  b.lambdaReturnTypeFqn = "kotlin.Float"
                }
                .build(),
            ),
          )

        assertThat(
            refusal(
              ScreenNode(
                componentId = measured.canonicalId,
                arguments = mapOf("measure" to ScreenValue.Lambda(ScreenValue.Fractional32(1f))),
              ),
              catalog(measured),
            ),
          )
          .containsExactly(
            "`Measured`.`measure` is `(Int) -> Float`, which a `{ … }` returning a value does not satisfy",
          )
      }

      test("a lambda is refused on a parameter that is not a function type at all") {
        assertThat(
            refusal(textNode("text" to ScreenValue.Lambda(ScreenValue.Text("hi"))), catalog(text)),
          )
          .containsExactly(
            "`Text`.`text` is `String`, which a `{ … }` returning a value does not satisfy",
          )
      }

      test("a nested lambda is what makes a remembered factory writable") {
        // `rememberCarouselState { 5 }`: nested, the body takes its kind's fixed spelling (`Int`).
        val result =
          emitted(
            textNode(
              "modifier" to
                ScreenValue.Construct(
                  callableFqn = "androidx.compose.foundation.rememberCarouselState",
                  named = mapOf("itemCount" to ScreenValue.Lambda(ScreenValue.Whole(5))),
                  typeFqn = "androidx.compose.ui.Modifier",
                ),
            ),
            catalog(text),
          )

        assertThat(result.source).contains("rememberCarouselState(itemCount = { 5 })")
      }
    }
}

private const val COLUMN_SCOPE = "androidx.compose.foundation.layout.ColumnScope"

private const val ROW_SCOPE = "androidx.compose.foundation.layout.RowScope"

private const val VECTOR = "androidx.compose.ui.graphics.vector.ImageVector"

private const val DIRECTIVE = "androidx.compose.material3.adaptive.layout.PaneScaffoldDirective"
