package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

val ScreenGeneratorTest by testSuite {
  testFixture {
    object {
      val text =
        component(
          "Text",
          "androidx.compose.material3.Text",
          listOf(
            TargetParameter.Builder(name = "text", type = "String")
              .also { b -> b.typeFqn = "kotlin.String" }
              .build(),
          ),
        )

      val card =
        component(
          "Card",
          "androidx.compose.material3.Card",
          listOf(
            TargetParameter.Builder(name = "modifier", type = "Modifier")
              .also { b ->
                b.typeFqn = "androidx.compose.ui.Modifier"
                b.hasDefault = true
              }
              .build(),
            TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
              .also { b -> b.composableSlot = true }
              .build(),
          ),
        )

      val onClick =
        TargetParameter.Builder(name = "onClick", type = "() -> Unit")
          .also { b ->
            b.typeFqn = "kotlin.Function0"
            b.lambdaReturnTypeFqn = "kotlin.Unit"
          }
          .build()

      /**
       * `Icon(imageVector: ImageVector)`, as discovery records it: no literal answers for the icon.
       */
      val icon =
        component(
            "Icon",
            "androidx.compose.material3.Icon",
            listOf(
              TargetParameter.Builder(name = "imageVector", type = "ImageVector")
                .also { b -> b.typeFqn = "androidx.compose.ui.graphics.vector.ImageVector" }
                .build(),
              TargetParameter.Builder(name = "contentDescription", type = "String?")
                .also { b ->
                  b.typeFqn = "kotlin.String"
                  b.nullable = true
                }
                .build(),
            ),
          )
          .let { it.newBuilder().also { b -> b.code = ComponentSnippets.codeFor(it) }.build() }

      val lazyListScope = "androidx.compose.foundation.lazy.LazyListScope"
      val columnScope = "androidx.compose.foundation.layout.ColumnScope"

      /**
       * A container whose slot is a **DSL**: `{ Text(…) }` type-checks against `LazyListScope.() ->
       * Unit` but doesn't compile, since lazy children are declared with `item { … }`
       * (compose-preview-server#394).
       */
      val lazyColumn =
        component(
          "LazyColumn",
          "androidx.compose.foundation.lazy.LazyColumn",
          listOf(
            // A plain receiver lambda, not `composableSlot`.
            TargetParameter.Builder(name = "content", type = "LazyListScope.() -> Unit")
              .also { b -> b.scopeDslReceiver = lazyListScope }
              .build(),
          ),
        )

      /** `Card`, but with the receiver its slot really has, which [card] leaves unset. */
      val scopedCard =
        component(
          "ScopedCard",
          "androidx.compose.material3.ScopedCard",
          listOf(
            TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
              .also { b ->
                b.composableSlot = true
                b.composableSlotReceiver = columnScope
              }
              .build(),
          ),
        )

      val itemScope = "androidx.compose.foundation.lazy.LazyItemScope"
      val spec = "androidx.wear.compose.material3.lazy.TransformationSpec"

      val attested =
        SlotItem.Builder("item", lazyListScope).also { it.bodyScopeFqn = itemScope }.build()

      val wearFrame =
        ScreenGenerator.Frame(
          template =
            "val spec = rememberTransformationSpec()\n" +
              "ScreenScaffold(scrollState = listState) { contentPadding ->\n" +
              "  ${'$'}{content}\n" +
              "}",
          imports =
            listOf(
              "androidx.wear.compose.material3.ScreenScaffold",
              "androidx.wear.compose.material3.lazy.rememberTransformationSpec",
            ),
        )

      fun component(
        name: String,
        callable: String,
        parameters: List<TargetParameter>,
        call: String = "$name()",
        requiredOptIns: List<String> = emptyList(),
        androidxOptIns: List<String> = emptyList(),
      ) =
        ComponentRecord.Builder(
            canonicalId = "app/androidx.compose.material3.${name}Kt.$name",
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
            builder.parameters = parameters
            builder.signatureKnown = true
            builder.code =
              ComponentCode.Builder()
                .also { b ->
                  b.call = call
                  b.imports = listOf(callable)
                  b.requiredOptIns = requiredOptIns
                  b.androidxOptIns = androidxOptIns
                }
                .build()
          }
          .build()

      fun slotParameter(name: String, default: Boolean = false) =
        TargetParameter.Builder(name = name, type = "@Composable RowScope.() -> Unit")
          .also { b ->
            b.composableSlot = true
            b.hasDefault = default
          }
          .build()

      fun overload(vararg parameters: TargetParameter) =
        ComponentOverload.Builder().also { it.parameters = parameters.toList() }.build()

      /** Wear's `Button`: the record is its `label` overload, and `content` is another. */
      fun overloadedButton(vararg extra: ComponentOverload) =
        component(
            "Button",
            "androidx.wear.compose.material3.Button",
            listOf(
              onClick,
              slotParameter("secondaryLabel", default = true),
              slotParameter("label"),
            ),
            call = "Button(onClick = {}, label = {})",
          )
          .newBuilder()
          .also {
            it.overloads =
              listOf(
                overload(
                  onClick,
                  slotParameter("secondaryLabel", default = true),
                  slotParameter("label"),
                ),
                overload(onClick, slotParameter("content")),
              ) + extra
          }
          .build()

      fun buttonWith(slot: String) =
        ScreenDocument(
          name = "Screen",
          root =
            ScreenNode(
              "app/androidx.compose.material3.ButtonKt.Button",
              slots =
                mapOf(
                  slot to
                    listOf(ScreenNode(text.canonicalId, mapOf("text" to ScreenValue.Text("Go")))),
                ),
            ),
        )

      fun catalog(vararg records: ComponentRecord) =
        ComponentRecordFile.Builder(
            module = "app",
            variant = "debug",
            components = records.toList(),
          )
          .build()

      fun emitted(document: ScreenDocument, catalog: ComponentRecordFile) =
        ScreenGenerator.generate(document, catalog) as ScreenGenerator.Result.Emitted

      fun refusal(document: ScreenDocument, catalog: ComponentRecordFile) =
        (ScreenGenerator.generate(document, catalog) as ScreenGenerator.Result.Refused).reasons

      fun generated(
        document: ScreenDocument,
        catalog: ComponentRecordFile,
        preview: ScreenGenerator.Preview,
      ) =
        ScreenGenerator.generate(document, catalog, preview = preview)
          as ScreenGenerator.Result.Emitted

      fun previewRefusal(
        document: ScreenDocument,
        catalog: ComponentRecordFile,
        preview: ScreenGenerator.Preview,
      ) =
        (ScreenGenerator.generate(document, catalog, preview = preview)
            as ScreenGenerator.Result.Refused)
          .reasons

      /** The same nested card-and-text screen several preview tests generate from. */
      fun screen() =
        ScreenDocument(
          name = "HomeScreen",
          root =
            ScreenNode(
              componentId = card.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      ScreenNode(
                        text.canonicalId,
                        arguments = mapOf("text" to ScreenValue.Text("Hi")),
                      ),
                    ),
                ),
            ),
        )

      fun textNode(value: String) =
        ScreenNode(text.canonicalId, arguments = mapOf("text" to ScreenValue.Text(value)))

      fun list(item: SlotItem, vararg children: ScreenNode) =
        ScreenDocument(
          name = "HomeScreen",
          root =
            ScreenNode(
              componentId = lazyColumn.canonicalId,
              slots = if (children.isEmpty()) emptyMap() else mapOf("content" to children.toList()),
              slotItems = mapOf("content" to item),
            ),
        )

      /** `Card(modifier = Modifier.transformedHeight(<scope>, <spec>))` in one list item. */
      fun transformedItem(item: SlotItem, scope: ScreenValue, specValue: ScreenValue) =
        list(
          item,
          ScreenNode(
            card.canonicalId,
            arguments =
              mapOf(
                "modifier" to
                  ScreenValue.Chain(
                    ScreenValue.Reference(
                      "androidx.compose.ui.Modifier",
                      typeFqn = "androidx.compose.ui.Modifier",
                    ),
                    listOf(
                      ChainLink(
                        "androidx.wear.compose.material3.lazy.transformedHeight",
                        positional = listOf(scope, specValue),
                      ),
                    ),
                    "androidx.compose.ui.Modifier",
                  ),
              ),
          ),
        )

      fun generateItem(
        item: SlotItem,
        scope: ScreenValue = ScreenValue.ScopeRead.Builder(itemScope).build(),
        specValue: ScreenValue = ScreenValue.LocalRead.Builder("spec", spec).build(),
        locals: Map<String, String> = mapOf("spec" to spec),
      ) =
        ScreenGenerator.generate(
          transformedItem(item, scope, specValue),
          catalog(lazyColumn, card),
          expressionPackages = setOf("androidx.compose", "androidx.wear.compose"),
          locals = locals,
        )

      fun occurrences(source: String, text: String) =
        Regex(Regex.escape(text)).findAll(source).count()

      fun cells(count: Int) = column(*(0 until count).map { textNode("cell") }.toTypedArray())

      fun column(vararg children: ScreenNode) =
        ScreenDocument(
          name = "HomeScreen",
          root =
            ScreenNode(
              componentId = card.canonicalId,
              slots = mapOf("content" to children.toList()),
            ),
        )
    }
  }
    .asContextForEach {
      test("a node filling another overload's slot is called through that overload") {
        val source = emitted(buttonWith("content"), catalog(overloadedButton(), text)).source
        assertThat(source).contains("Button(onClick = {}) {")
        assertThat(source).contains("""Text(text = "Go")""")
        assertThat(source).doesNotContain("label =")
      }

      test("an argument typed as the parameter it is passed as keeps the record's own overload") {
        val vertical = "androidx.compose.foundation.layout.Arrangement.Vertical"
        val both = "androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical"
        fun arrangement(type: String) =
          TargetParameter.Builder(name = "verticalArrangement", type = type.substringAfterLast('.'))
            .also { b ->
              b.typeFqn = type
              b.hasDefault = true
            }
            .build()
        val dense =
          TargetParameter.Builder(name = "dense", type = "Boolean")
            .also { b -> b.typeFqn = "kotlin.Boolean" }
            .build()
        // The record's own overload takes `Arrangement.Vertical`; another takes the subtype
        // `spacedBy`
        // returns, and needs a `dense` its placeholder would invent.
        val column =
          component("Column", "androidx.compose.material3.Column", listOf(arrangement(vertical)))
            .newBuilder()
            .also {
              it.overloads =
                listOf(overload(arrangement(vertical)), overload(arrangement(both), dense))
            }
            .build()
        fun spaced(type: String) =
          ScreenDocument(
            name = "Screen",
            root =
              ScreenNode(
                column.canonicalId,
                mapOf(
                  "verticalArrangement" to
                    ScreenValue.Construct(
                      "androidx.compose.foundation.layout.Arrangement.spacedBy",
                      named = mapOf("space" to ScreenValue.Whole(4)),
                      typeFqn = type,
                    ),
                ),
              ),
          )
        // As its return type, the call looks inapplicable to the own overload and lands on the
        // other.
        fun source(type: String) =
          (ScreenGenerator.generate(
              spaced(type),
              catalog(column),
              expressionPackages = setOf("androidx.compose"),
            ) as ScreenGenerator.Result.Emitted)
            .source
        assertThat(source(both)).contains("dense = false")
        // As the parameter's type, which is what a projection now writes, the own overload stands.
        val source = source(vertical)
        assertThat(source).contains("Arrangement.spacedBy(space = 4)")
        assertThat(source).doesNotContain("dense")
      }

      test("the record's own overload stands when it takes what the node writes") {
        val source = emitted(buttonWith("label"), catalog(overloadedButton(), text)).source
        assertThat(source).contains("label = {")
      }

      test("an overload naming the slot as a value parameter is not one the children can fill") {
        val valueContent =
          TargetParameter.Builder(name = "content", type = "String")
            .also { b -> b.typeFqn = "kotlin.String" }
            .build()
        val source =
          emitted(
              buttonWith("content"),
              catalog(overloadedButton(overload(onClick, valueContent)), text),
            )
            .source
        assertThat(source).contains("Button(onClick = {}) {")
      }

      test(
        "an alternate overload is callable though the record's own needs what has no placeholder",
      ) {
        val state =
          TargetParameter.Builder(name = "state", type = "ButtonState")
            .also { b -> b.typeFqn = "app.ButtonState" }
            .build()
        val own = overloadedButton()
        val unplaceable =
          own
            .newBuilder()
            .also { b -> b.parameters = own.parameters + state }
            .build()
            .let { record ->
              record
                .newBuilder()
                .also { b ->
                  b.code =
                    ComponentCode.Builder()
                      .also { c ->
                        c.refusedReason = ComponentSnippets.refusalWith(record, emptySet())
                        c.imports = listOf(record.symbol.callable)
                      }
                      .build()
                }
                .build()
            }
        assertThat(unplaceable.code!!.refusedReason).isNotNull()
        val source = emitted(buttonWith("content"), catalog(unplaceable, text)).source
        assertThat(source).contains("Button(onClick = {}) {")
      }

      test("a node two overloads equally take is refused as Kotlin would refuse it") {
        val reasons =
          refusal(
            buttonWith("content"),
            catalog(
              overloadedButton(
                overload(onClick, slotParameter("content"), slotParameter("icon", default = true)),
              ),
              text,
            ),
          )
        assertThat(reasons.joinToString())
          .contains("has 2 overloads this node could call with `content`")
      }

      test("a screen binds the document's values and nests children into slots") {
        val screen =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = card.canonicalId,
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        ScreenNode(
                          text.canonicalId,
                          arguments = mapOf("text" to ScreenValue.Text("Hello")),
                        ),
                      ),
                  ),
              ),
          )

        val source = emitted(screen, catalog(card, text)).source

        // The user's value, not the placeholder `Text(text = "")` the call-site generator prints.
        assertThat(source).contains("""Text(text = "Hello")""")
        assertThat(source).contains("Card {")
        assertThat(source).contains("fun HomeScreen()")
        assertThat(source).contains("import androidx.compose.material3.Card")
        // `Text` inside `Card`'s `ColumnScope` slot is still imported by simple name: implicit
        // receivers add names, they don't evict imports.
        assertThat(source).contains("import androidx.compose.material3.Text")
        assertThat(source).doesNotContain("androidx.compose.material3.Text(text = ")
        // `modifier` is defaulted and untouched, so it is omitted rather than guessed at.
        assertThat(source).doesNotContain("modifier =")
      }

      test("no preview is emitted unless one is asked for") {
        // The annotation lives in an Android tooling dependency a consumer of this generator need
        // not
        // have, so the default has to stay "source that compiles wherever the screen does".
        val source = emitted(screen(), catalog(card, text)).source

        assertThat(source).doesNotContain("@Preview")
        assertThat(source).doesNotContain("androidx.compose.ui.tooling.preview")
      }

      test("a preview reproduces the design environment and calls the screen") {
        val source =
          generated(
              screen(),
              catalog(card, text),
              ScreenGenerator.Preview(
                widthDp = 411,
                heightDp = 914,
                fontScale = 1.3,
                locale = "en-US",
                darkMode = true,
              ),
            )
            .source

        assertThat(source).contains("import androidx.compose.ui.tooling.preview.Preview")
        assertThat(source).contains("widthDp = 411,")
        assertThat(source).contains("heightDp = 914,")
        // A Float literal: `@Preview.fontScale` is a Float, and an unsuffixed decimal is a Double.
        assertThat(source).contains("fontScale = 1.3f,")
        assertThat(source).contains("""locale = "en-US",""")
        assertThat(source).contains("showBackground = true,")
        assertThat(source).contains("uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,")
        // A wrapper, not an annotation on the screen: the screen stays callable without dragging a
        // preview onto every call site.
        assertThat(source).contains("private fun HomeScreenPreview() {")
        assertThat(source).contains("    HomeScreen()")
        assertThat(source.indexOf("fun HomeScreen()")).isLessThan(source.indexOf("@Preview"))
      }

      test("the screen sizes fan-out is a second wrapper carrying no environment") {
        val source =
          generated(
              screen(),
              catalog(card, text),
              ScreenGenerator.Preview(
                widthDp = 411,
                heightDp = 914,
                fontScale = 1.3,
                darkMode = true,
                screenSizes = true,
              ),
            )
            .source

        assertThat(source).contains("import androidx.compose.ui.tooling.preview.PreviewScreenSizes")
        assertThat(source).contains("@PreviewScreenSizes")
        assertThat(source).contains("private fun HomeScreenPreviewScreenSizesPreview() {")
        // The design's own frame stays on its own wrapper: a widthDp beside the multipreview would
        // override the very axis it varies, and a fontScale or uiMode would apply to all of them.
        val fanOut = source.substringAfter("@PreviewScreenSizes")
        assertThat(fanOut).doesNotContain("widthDp")
        assertThat(fanOut).doesNotContain("fontScale")
        assertThat(fanOut).doesNotContain("uiMode")
        // Both wrappers call the screen, and both come after it.
        assertThat(source.indexOf("fun HomeScreen()"))
          .isLessThan(source.indexOf("@PreviewScreenSizes"))
      }

      test("named devices become one Preview each, on one wrapper") {
        val source =
          generated(
              screen(),
              catalog(card, text),
              ScreenGenerator.Preview(
                widthDp = 411,
                heightDp = 914,
                fontScale = 1.3,
                darkMode = true,
                devices = listOf("id:pixel_6", "id:pixel_fold"),
              ),
            )
            .source

        assertThat(source).contains("private fun HomeScreenDevicesPreview() {")
        assertThat(source).contains("device = \"id:pixel_6\",")
        assertThat(source).contains("device = \"id:pixel_fold\",")
        // The design's own frame stays on its own wrapper: the device supplies width, height and
        // density, so a widthDp beside it would override the very thing being varied.
        val fanOut = source.substringAfter("private fun HomeScreenDevicesPreview")
        assertThat(fanOut).doesNotContain("widthDp")
        assertThat(fanOut).doesNotContain("fontScale")
        val devices = source.substringAfter("@Composable\nprivate fun HomeScreenPreview")
        assertThat(source.indexOf("fun HomeScreen()"))
          .isLessThan(source.indexOf("HomeScreenDevicesPreview"))
        assertThat(devices).isNotEmpty()
      }

      /**
       * The named set and androidx's multipreview are separate answers: a screen claiming only a
       * foldable gets only a foldable.
       */
      test("devices and the reference-size fan-out are independent") {
        val source =
          generated(
              screen(),
              catalog(card, text),
              ScreenGenerator.Preview(devices = listOf("id:pixel_fold"), screenSizes = false),
            )
            .source

        assertThat(source).contains("device = \"id:pixel_fold\",")
        assertThat(source).doesNotContain("PreviewScreenSizes")
      }

      /** Two identical previews are not two answers. */
      test("a repeated device is emitted once") {
        val source =
          generated(
              screen(),
              catalog(card, text),
              ScreenGenerator.Preview(devices = listOf("id:pixel_6", "id:pixel_6")),
            )
            .source

        assertThat(source.split("device = \"id:pixel_6\",")).hasSize(2)
      }

      /**
       * A shape check, not a catalog of ids (which would go stale): the value can't escape the
       * string literal.
       */
      test("a device that would escape its string literal is refused by name") {
        val refused =
          ScreenGenerator.generate(
            screen(),
            catalog(card, text),
            preview =
              ScreenGenerator.Preview(devices = listOf("id:pixel_6\", showBackground = evil()")),
          )

        assertThat(refused).isInstanceOf(ScreenGenerator.Result.Refused::class.java)
        assertThat((refused as ScreenGenerator.Result.Refused).reasons.single())
          .contains("is not a device specifier")
      }

      test("a component the device wrapper would shadow is qualified instead") {
        val clashing =
          component(
            "HomeScreenDevicesPreview",
            "androidx.compose.material3.HomeScreenDevicesPreview",
            emptyList(),
          )
        val document = ScreenDocument(name = "HomeScreen", root = ScreenNode(clashing.canonicalId))

        val source =
          generated(
              document,
              catalog(clashing),
              ScreenGenerator.Preview(devices = listOf("id:pixel_6")),
            )
            .source

        assertThat(source)
          .doesNotContain("import androidx.compose.material3.HomeScreenDevicesPreview")
        assertThat(source).contains("androidx.compose.material3.HomeScreenDevicesPreview()")
      }

      /** The fan-out is the caller's second question, not a thing every preview drags along. */
      test("a preview without the fan-out names neither the annotation nor the wrapper") {
        val source = generated(screen(), catalog(card, text), ScreenGenerator.Preview()).source

        assertThat(source).contains("@Preview")
        assertThat(source).doesNotContain("PreviewScreenSizes")
      }

      test("a component the fan-out wrapper would shadow is qualified instead") {
        // Same trap as the plain wrapper's: the emitted function is top-level, so it beats an
        // import
        // of the same simple name and the body's call would land on the wrapper that calls the
        // screen.
        val clashing =
          component(
            "HomeScreenPreviewScreenSizesPreview",
            "androidx.compose.material3.HomeScreenPreviewScreenSizesPreview",
            emptyList(),
          )
        val document = ScreenDocument(name = "HomeScreen", root = ScreenNode(clashing.canonicalId))

        val source =
          generated(document, catalog(clashing), ScreenGenerator.Preview(screenSizes = true)).source

        assertThat(source)
          .doesNotContain("import androidx.compose.material3.HomeScreenPreviewScreenSizesPreview")
        assertThat(source)
          .contains("androidx.compose.material3.HomeScreenPreviewScreenSizesPreview()")
      }

      test("a light design gets no uiMode rather than a light one") {
        // `@Preview` already previews light; naming it would claim the design said something it did
        // not, and `UI_MODE_NIGHT_NO` is not the same as "unspecified" to a device configuration.
        val source =
          generated(screen(), catalog(card, text), ScreenGenerator.Preview(darkMode = false)).source

        assertThat(source).doesNotContain("uiMode")
      }

      test("a locale that is not a language tag is refused rather than escaped into the file") {
        // The locale is wire data reaching a string literal. A quote would close it and continue in
        // code, so the shape is checked rather than trusted.
        val reasons =
          previewRefusal(
            screen(),
            catalog(card, text),
            ScreenGenerator.Preview(locale = """en", x="""),
          )

        assertThat(reasons.single()).contains("is not a language tag")
      }

      test("a nonsensical preview size or font scale is refused, and every problem is named") {
        val reasons =
          previewRefusal(
            screen(),
            catalog(card, text),
            ScreenGenerator.Preview(widthDp = 0, heightDp = -1, fontScale = 0.0),
          )

        assertThat(reasons).hasSize(3)
        assertThat(reasons.joinToString("\n")).contains("widthDp must be positive")
        assertThat(reasons.joinToString("\n")).contains("heightDp must be positive")
        assertThat(reasons.joinToString("\n")).contains("fontScale must be finite and positive")
      }

      test("a component named Preview is qualified only when a preview is emitted") {
        val previewComponent =
          component("Preview", "androidx.compose.material3.Preview", parameters = emptyList())
        val document =
          ScreenDocument(name = "HomeScreen", root = ScreenNode(previewComponent.canonicalId))

        // Without one, nothing has spent the name and the ordinary simple import stands.
        val plain = emitted(document, catalog(previewComponent)).source
        assertThat(plain).contains("import androidx.compose.material3.Preview")
        assertThat(plain).contains("    Preview()")

        // With one, the file's own `Preview` would make the call ambiguous, so the component is
        // called fully qualified instead — the same answer a two-package collision gets.
        val withPreview =
          generated(document, catalog(previewComponent), ScreenGenerator.Preview()).source
        assertThat(withPreview).doesNotContain("import androidx.compose.material3.Preview")
        assertThat(withPreview).contains("androidx.compose.material3.Preview()")
      }

      test("a component the preview wrapper would shadow is qualified instead") {
        // A top-level wrapper beats an import of the same simple name, so the body would call the
        // wrapper recursively.
        val clashing =
          component(
            "HomeScreenPreview",
            "androidx.compose.material3.HomeScreenPreview",
            emptyList(),
          )
        val document = ScreenDocument(name = "HomeScreen", root = ScreenNode(clashing.canonicalId))

        val source = generated(document, catalog(clashing), ScreenGenerator.Preview()).source

        assertThat(source).doesNotContain("import androidx.compose.material3.HomeScreenPreview")
        assertThat(source).contains("androidx.compose.material3.HomeScreenPreview()")
        assertThat(source).contains("private fun HomeScreenPreview() {")
      }

      test("a component the catalog no longer has is refused, not invented") {
        val screen = ScreenDocument("Screen", ScreenNode("app/com.example.GoneKt.Gone"))

        assertThat(refusal(screen, catalog(text)).single())
          .contains("no component `app/com.example.GoneKt.Gone`")
      }

      test("a component whose call site was refused stays refused here") {
        // The whole point of gating on `code`: every protection the call-site generator learned —
        // the
        // private, the generic, the collided — arrives here without being re-derived.
        val private =
          component("Secret", "com.example.Secret", emptyList(), call = "Secret()")
            .newBuilder()
            .also { builder ->
              builder.code =
                ComponentCode.Builder()
                  .also { b ->
                    b.refusedReason = "not public or internal, so a generated file cannot call it"
                  }
                  .build()
            }
            .build()
        val screen = ScreenDocument("Screen", ScreenNode(private.canonicalId))

        assertThat(refusal(screen, catalog(private)).single()).contains("not public or internal")
      }

      test("a call site refused only for a placeholder the node supplies is written") {
        assertThat(icon.code?.refusedReason).contains("required parameter `imageVector")
        val vector =
          ScreenValue.Reference(
            rootFqn = "androidx.compose.material.icons.Icons",
            members = listOf("Filled", "Home"),
            typeFqn = "androidx.compose.ui.graphics.vector.ImageVector",
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(icon.canonicalId, arguments = mapOf("imageVector" to vector)),
          )

        val result =
          ScreenGenerator.generate(
            screen,
            catalog(icon),
            expressionPackages = setOf("androidx.compose.material.icons"),
          )
        assertThat((result as? ScreenGenerator.Result.Refused)?.reasons.orEmpty()).isEmpty()
        val source = (result as ScreenGenerator.Result.Emitted).source
        assertThat(source).contains("Icon(")
        assertThat(source).contains("imageVector = ")
      }

      test("a nested type matches whether it is spelled with a dollar or a dot") {
        // The builder's foundation pack records `Alignment$Horizontal`; discovery writes the dot.
        val column =
          component(
            "Column",
            "androidx.compose.foundation.layout.Column",
            listOf(
              TargetParameter.Builder(name = "horizontalAlignment", type = "Alignment.Horizontal")
                .also {
                  it.typeFqn = "androidx.compose.ui.Alignment\$Horizontal"
                  it.hasDefault = true
                }
                .build(),
            ),
          )
        fun generate(typeFqn: String) =
          ScreenGenerator.generate(
            ScreenDocument(
              "Screen",
              ScreenNode(
                column.canonicalId,
                arguments =
                  mapOf(
                    "horizontalAlignment" to
                      ScreenValue.Reference(
                        rootFqn = "androidx.compose.ui.Alignment",
                        members = listOf("Start"),
                        typeFqn = typeFqn,
                      ),
                  ),
              ),
            ),
            catalog(column),
            expressionPackages = setOf("androidx.compose.ui"),
          )
        for (spelling in
          listOf(
            "androidx.compose.ui.Alignment.Horizontal",
            "androidx.compose.ui.Alignment\$Horizontal",
          )) {
          val result = generate(spelling)
          assertThat((result as? ScreenGenerator.Result.Refused)?.reasons.orEmpty()).isEmpty()
          assertThat((result as ScreenGenerator.Result.Emitted).source)
            .contains("horizontalAlignment = Alignment.Start")
        }
        assertThat(
            (generate("androidx.compose.ui.Alignment.Vertical") as ScreenGenerator.Result.Refused)
              .reasons
              .joinToString(),
          )
          .contains("and this value is a androidx.compose.ui.Alignment.Vertical")
      }

      test("a remembered placeholder beside a supplied argument imports its factory") {
        // The refusal is the icon; the state is answered by the `remember…` factory discovery
        // found,
        // which the generated file names by its simple name and so has to import.
        val picker =
          component(
              "IconPicker",
              "com.example.picker.IconPicker",
              listOf(
                TargetParameter.Builder(name = "imageVector", type = "ImageVector")
                  .also { b -> b.typeFqn = "androidx.compose.ui.graphics.vector.ImageVector" }
                  .build(),
                TargetParameter.Builder(name = "state", type = "PickerState")
                  .also { b ->
                    b.typeFqn = "com.example.picker.PickerState"
                    b.noArgFactory = "com.example.picker.rememberPickerState"
                  }
                  .build(),
              ),
            )
            .let { it.newBuilder().also { b -> b.code = ComponentSnippets.codeFor(it) }.build() }
        assertThat(picker.code?.refusedReason).contains("required parameter `imageVector")
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              picker.canonicalId,
              arguments =
                mapOf(
                  "imageVector" to
                    ScreenValue.Reference(
                      rootFqn = "androidx.compose.material.icons.Icons",
                      members = listOf("Filled", "Home"),
                      typeFqn = "androidx.compose.ui.graphics.vector.ImageVector",
                    ),
                ),
            ),
          )

        val source =
          (ScreenGenerator.generate(
              screen,
              catalog(picker),
              expressionPackages = setOf("androidx.compose.material.icons"),
            ) as ScreenGenerator.Result.Emitted)
            .source
        assertThat(source).contains("state = rememberPickerState()")
        assertThat(source).contains("import com.example.picker.rememberPickerState")
      }

      test("a call site refused for a placeholder the node does not supply stays refused") {
        val screen = ScreenDocument("Screen", ScreenNode(icon.canonicalId))

        assertThat(refusal(screen, catalog(icon)).single())
          .contains("no placeholder can be written for required parameter `imageVector")
      }

      test("a property the component does not declare is refused rather than dropped") {
        // Dropping it silently would generate a screen that compiles and is not the one designed.
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(text.canonicalId, arguments = mapOf("caption" to ScreenValue.Text("x"))),
          )

        assertThat(refusal(screen, catalog(text)).first()).contains("has no parameter `caption`")
      }

      test("a value of the wrong type is refused") {
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(text.canonicalId, arguments = mapOf("text" to ScreenValue.Bool(true))),
          )

        assertThat(refusal(screen, catalog(text)).first())
          .contains("kotlin.String, which Bool is not")
      }

      test("a domain type that renders like a Kotlin scalar does not accept a literal") {
        // The trap that bit the call-site generator twice: `com.example.String` renders as
        // `String`.
        val odd =
          component(
            "Odd",
            "com.example.Odd",
            listOf(
              TargetParameter.Builder(name = "value", type = "String")
                .also { b -> b.typeFqn = "com.example.String" }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(odd.canonicalId, arguments = mapOf("value" to ScreenValue.Text("x"))),
          )

        assertThat(refusal(screen, catalog(odd)).first()).contains("com.example.String")
      }

      test("text is escaped so ordinary characters cannot break the generated file") {
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              text.canonicalId,
              arguments =
                mapOf("text" to ScreenValue.Text("""a "quote", a ${'$'}var and a \ slash""")),
            ),
          )

        val source = emitted(screen, catalog(text)).source

        // `$` matters as much as `"`: unescaped it becomes a template for a variable that is not
        // there.
        assertThat(source).contains("""\"quote\"""")
        assertThat(source).contains("""\${'$'}var""")
        assertThat(source).contains("""\\ slash""")
      }

      test("content trails the call, and any other slot stays named") {
        // Being last in the record doesn't make a slot last in the signature; `content` is last by
        // convention and the only trailing lambda.
        val item =
          component(
            "ListItem",
            "androidx.compose.material3.ListItem",
            listOf(
              TargetParameter.Builder(name = "headlineContent", type = "() -> Unit")
                .also { b -> b.composableSlot = true }
                .build(),
              TargetParameter.Builder(name = "supportingContent", type = "() -> Unit")
                .also { b -> b.composableSlot = true }
                .build(),
            ),
          )
        val source =
          emitted(
              ScreenDocument(
                "Screen",
                ScreenNode(
                  card.canonicalId,
                  slots =
                    mapOf(
                      "content" to
                        listOf(
                          ScreenNode(
                            item.canonicalId,
                            slots =
                              mapOf(
                                "headlineContent" to listOf(textNode("Alex")),
                                "supportingContent" to listOf(textNode("Lunch?")),
                              ),
                          ),
                        ),
                    ),
                ),
              ),
              catalog(card, item, text),
            )
            .source
        assertThat(source).contains("    Card {\n")
        assertThat(source).contains("ListItem(headlineContent = {")
        assertThat(source).contains("}, supportingContent = {")
      }

      test("a member of an object is called through the object") {
        val field =
          component(
            "InputField",
            "androidx.compose.material3.SearchBarDefaults.InputField",
            listOf(
              TargetParameter.Builder(name = "query", type = "String")
                .also { b -> b.typeFqn = "kotlin.String" }
                .build(),
            ),
          )
        val source =
          emitted(
              ScreenDocument(
                "Screen",
                ScreenNode(field.canonicalId, arguments = mapOf("query" to ScreenValue.Text(""))),
              ),
              catalog(field),
            )
            .source
        assertThat(source).contains("import androidx.compose.material3.SearchBarDefaults\n")
        assertThat(source).contains("SearchBarDefaults.InputField(query = \"\")")
        assertThat(source)
          .doesNotContain("import androidx.compose.material3.SearchBarDefaults.InputField")
      }

      test("required opt-ins are applied to the generated file, not left to the caller") {
        val experimental =
          component(
            "Fancy",
            "androidx.compose.material3.Fancy",
            emptyList(),
            requiredOptIns = listOf("androidx.compose.material3.ExperimentalMaterial3Api"),
          )
        val screen = ScreenDocument("Screen", ScreenNode(experimental.canonicalId))

        val emitted = emitted(screen, catalog(experimental))

        // Imported, as written by hand; same-named markers from different packages stay qualified.
        assertThat(emitted.source).contains("@kotlin.OptIn(ExperimentalMaterial3Api::class)")
        assertThat(emitted.source)
          .contains("import androidx.compose.material3.ExperimentalMaterial3Api\n")
        assertThat(emitted.requiredOptIns)
          .containsExactly("androidx.compose.material3.ExperimentalMaterial3Api")
      }

      test("every problem is reported, not just the first") {
        // A builder wants the whole list to act on; fixing one error at a time is a bad loop.
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              card.canonicalId,
              arguments = mapOf("nope" to ScreenValue.Text("x")),
              slots = mapOf("content" to listOf(ScreenNode("app/com.example.GoneKt.Gone"))),
            ),
          )

        assertThat(refusal(screen, catalog(card))).hasSize(2)
      }

      test("a screen name that is not an identifier is refused") {
        assertThat(
            refusal(ScreenDocument("my screen", ScreenNode(text.canonicalId)), catalog(text)),
          )
          .containsExactly("screen name `my screen` is not a usable Kotlin function name")
      }

      test("two components sharing a simple name are called fully qualified") {
        // `com.a.Badge` and `com.b.Badge` both reduced to `Badge()` under two conflicting imports.
        fun badge(pkg: String) =
          component("Badge", "$pkg.Badge", emptyList()).let {
            it
              .newBuilder()
              .also { builder ->
                builder.canonicalId = "app/$pkg.BadgeKt.Badge"
                builder.symbol =
                  it.symbol
                    .newBuilder()
                    .also { b ->
                      b.jvmOwner = "$pkg.BadgeKt"
                      b.callable = "$pkg.Badge"
                    }
                    .build()
              }
              .build()
          }
        val a = badge("com.a")
        val b = badge("com.b")
        val card2 =
          card
            .newBuilder()
            .also { builder ->
              builder.parameters =
                listOf(
                  TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
                    .also { b -> b.composableSlot = true }
                    .build(),
                )
            }
            .build()
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              card2.canonicalId,
              slots =
                mapOf("content" to listOf(ScreenNode(a.canonicalId), ScreenNode(b.canonicalId))),
            ),
          )

        val source = emitted(screen, catalog(card2, a, b)).source

        assertThat(source).contains("com.a.Badge()")
        assertThat(source).contains("com.b.Badge()")
        assertThat(source).doesNotContain("import com.a.Badge")
        assertThat(source).doesNotContain("import com.b.Badge")
      }

      test("a component sharing the screen's own name is qualified, so the screen cannot recurse") {
        // `fun HomeScreen()` calling an imported `HomeScreen()` would shadow the import and call
        // itself — a stack overflow that compiles.
        val same =
          component("HomeScreen", "com.example.HomeScreen", emptyList()).let {
            it
              .newBuilder()
              .also { builder ->
                builder.canonicalId = "app/com.example.HomeScreenKt.HomeScreen"
                builder.symbol =
                  it.symbol.newBuilder().also { b -> b.callable = "com.example.HomeScreen" }.build()
              }
              .build()
          }
        val screen = ScreenDocument("HomeScreen", ScreenNode(same.canonicalId))

        val source = emitted(screen, catalog(same)).source

        assertThat(source).contains("com.example.HomeScreen()")
        assertThat(source).doesNotContain("import com.example.HomeScreen")
      }

      test("an Int value that does not fit is refused rather than silently wrapped") {
        // `Long.toInt()` turns 2147483648 into -2147483648: source that compiles carrying a number
        // nobody entered.
        val counted =
          component(
            "Counted",
            "com.example.Counted",
            listOf(
              TargetParameter.Builder(name = "count", type = "Int")
                .also { b -> b.typeFqn = "kotlin.Int" }
                .build(),
            ),
          )
        val tooBig =
          ScreenDocument(
            "Screen",
            ScreenNode(
              counted.canonicalId,
              arguments = mapOf("count" to ScreenValue.Whole(2147483648L)),
            ),
          )
        val fits =
          ScreenDocument(
            "Screen",
            ScreenNode(counted.canonicalId, arguments = mapOf("count" to ScreenValue.Whole(7L))),
          )

        assertThat(refusal(tooBig, catalog(counted)).first()).contains("count")
        assertThat(emitted(fits, catalog(counted)).source).contains("Counted(count = 7)")
      }

      test("children are refused for a slot a bare lambda cannot satisfy") {
        // A defaulted slot can be absent from `code.call` and still be uncallable with `{ children
        // }`:
        // two parameters have nothing to bind, and a non-Unit return has nothing to return.
        val dragging =
          component(
            "Dragging",
            "com.example.Dragging",
            listOf(
              TargetParameter.Builder(name = "onDrag", type = "(Float, Float) -> Unit")
                .also { b ->
                  b.hasDefault = true
                  b.composableSlot = true
                }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              dragging.canonicalId,
              slots = mapOf("onDrag" to listOf(ScreenNode(text.canonicalId))),
            ),
          )

        assertThat(refusal(screen, catalog(dragging, text)).first())
          .contains("bare lambda cannot satisfy")
      }

      test("a screen named after a Kotlin keyword is refused") {
        assertThat(
            refusal(ScreenDocument("when", ScreenNode(text.canonicalId)), catalog(text)).first(),
          )
          .contains("not a usable Kotlin function name")
      }

      test("a Float value that cannot survive narrowing is refused") {
        val sized =
          component(
            "Sized",
            "com.example.Sized",
            listOf(
              TargetParameter.Builder(name = "scale", type = "Float")
                .also { b -> b.typeFqn = "kotlin.Float" }
                .build(),
            ),
          )
        fun screen(v: Double) =
          ScreenDocument(
            "Screen",
            ScreenNode(sized.canonicalId, arguments = mapOf("scale" to ScreenValue.Fractional(v))),
          )

        // Past Float's range it becomes Infinity; below it, zero. Neither is the designed value.
        assertThat(refusal(screen(Double.MAX_VALUE), catalog(sized)).first()).contains("scale")
        assertThat(refusal(screen(1.0e-60), catalog(sized)).first()).contains("scale")
        // Non-finite is not a Kotlin literal at all.
        assertThat(refusal(screen(Double.NaN), catalog(sized)).first()).contains("scale")
        assertThat(emitted(screen(0.5), catalog(sized)).source).contains("Sized(scale = 0.5f)")
        // Zero is legitimate and must not be mistaken for an underflow.
        assertThat(emitted(screen(0.0), catalog(sized)).source).contains("Sized(scale = 0.0f)")
      }

      test("opt-in markers are qualified, so two of the same simple name stay distinct") {
        val a =
          component("A", "com.a.A", emptyList(), requiredOptIns = listOf("com.a.ExperimentalApi"))
            .let {
              it
                .newBuilder()
                .also { builder ->
                  builder.canonicalId = "app/com.a.AKt.A"
                  builder.symbol =
                    it.symbol.newBuilder().also { b -> b.callable = "com.a.A" }.build()
                }
                .build()
            }
        val b =
          component("B", "com.b.B", emptyList(), requiredOptIns = listOf("com.b.ExperimentalApi"))
            .let {
              it
                .newBuilder()
                .also { b3 ->
                  b3.canonicalId = "app/com.b.BKt.B"
                  b3.symbol =
                    it.symbol.newBuilder().also { builder -> builder.callable = "com.b.B" }.build()
                }
                .build()
            }
        val holder =
          card
            .newBuilder()
            .also { builder ->
              builder.parameters =
                listOf(
                  TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
                    .also { b -> b.composableSlot = true }
                    .build(),
                )
            }
            .build()
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              holder.canonicalId,
              slots =
                mapOf("content" to listOf(ScreenNode(a.canonicalId), ScreenNode(b.canonicalId))),
            ),
          )

        val source = emitted(screen, catalog(holder, a, b)).source

        // `@OptIn(ExperimentalApi::class, ExperimentalApi::class)` would not compile.
        assertThat(source)
          .contains("@kotlin.OptIn(com.a.ExperimentalApi::class, com.b.ExperimentalApi::class)")
      }

      test("a record from a newer schema is refused rather than read as this one") {
        val newer =
          ComponentRecordFile.Builder(module = "app", variant = "debug", components = listOf(text))
            .also { b -> b.schemaVersion = COMPONENT_RECORD_SCHEMA_VERSION + 1 }
            .build()

        assertThat(refusal(ScreenDocument("Screen", ScreenNode(text.canonicalId)), newer).first())
          .contains("newer than")
      }

      test("a package segment that is not a usable identifier is refused") {
        val result =
          ScreenGenerator.generate(
            ScreenDocument("Screen", ScreenNode(text.canonicalId)),
            catalog(text),
            packageName = "com.example.when",
          )

        assertThat((result as ScreenGenerator.Result.Refused).reasons.first()).contains("`when`")
      }

      test("Long MIN_VALUE is emitted by name, because its literal does not compile") {
        // `-9223372036854775808L` doesn't compile (the positive token overflows before unary
        // minus),
        // while `Int.MIN_VALUE` written that way does.
        val counted =
          component(
            "Counted",
            "com.example.Counted",
            listOf(
              TargetParameter.Builder(name = "total", type = "Long")
                .also { b -> b.typeFqn = "kotlin.Long" }
                .build(),
            ),
          )
        fun screen(v: Long) =
          ScreenDocument(
            "Screen",
            ScreenNode(counted.canonicalId, arguments = mapOf("total" to ScreenValue.Whole(v))),
          )

        assertThat(emitted(screen(Long.MIN_VALUE), catalog(counted)).source)
          .contains("Counted(total = kotlin.Long.MIN_VALUE)")
        assertThat(emitted(screen(Long.MAX_VALUE), catalog(counted)).source)
          .contains("Counted(total = 9223372036854775807L)")
        assertThat(emitted(screen(7L), catalog(counted)).source).contains("Counted(total = 7L)")
      }

      test("an all-underscore screen name is refused") {
        // `_` and `__` match every identifier regex and Kotlin reserves them: "Names _, __, ___,
        // ...
        // are reserved in Kotlin".
        assertThat(
            refusal(ScreenDocument("_", ScreenNode(text.canonicalId)), catalog(text)).first(),
          )
          .contains("not a usable Kotlin function name")
        assertThat(
            refusal(ScreenDocument("__", ScreenNode(text.canonicalId)), catalog(text)).first(),
          )
          .contains("not a usable Kotlin function name")
        // A leading underscore on an otherwise ordinary name is legal and must still be accepted.
        assertThat(
            emitted(ScreenDocument("_Screen", ScreenNode(text.canonicalId)), catalog(text)).source,
          )
          .contains("fun _Screen()")
      }

      test("an all-underscore package segment is refused") {
        val result =
          ScreenGenerator.generate(
            ScreenDocument("Screen", ScreenNode(text.canonicalId)),
            catalog(text),
            packageName = "com._.example",
          )

        assertThat((result as ScreenGenerator.Result.Refused).reasons.first()).contains("`_`")
      }

      test("an opt-in marker under a keyword package is escaped") {
        // ClassGraph reports the FQN unescaped, so a marker in a package Kotlin source spells
        // ``com.`when``` arrives as `com.when` and would emit an annotation that does not compile.
        val fancy =
          component(
            "Fancy",
            "com.example.Fancy",
            emptyList(),
            requiredOptIns = listOf("com.when.Api"),
          )

        val source =
          emitted(ScreenDocument("Screen", ScreenNode(fancy.canonicalId)), catalog(fancy)).source

        assertThat(source).contains("import com.`when`.Api\n")
        assertThat(source).contains("@kotlin.OptIn(Api::class)")
      }

      test("children of a slot the component never declared are still reported") {
        // The argument loop walks the component's own parameters, so a renamed slot is never
        // reached
        // and its subtree would go unreported — the unresolved-node gap, one level in.
        val holder =
          card
            .newBuilder()
            .also { builder ->
              builder.parameters =
                listOf(
                  TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
                    .also { b -> b.composableSlot = true }
                    .build(),
                )
            }
            .build()
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              holder.canonicalId,
              slots = mapOf("body" to listOf(ScreenNode("app/com.example.GoneKt.Gone"))),
            ),
          )

        val reasons = refusal(screen, catalog(holder))

        assertThat(reasons).hasSize(2)
        assertThat(reasons.joinToString()).contains("has no slot `body`")
        assertThat(reasons.joinToString()).contains("Gone")
      }

      test("children of an unsatisfiable slot are still reported") {
        // The third branch that rejects a node and could drop its subtree, after an unresolved id
        // and
        // a slot the component never declared.
        val dragging =
          component(
            "Dragging",
            "com.example.Dragging",
            listOf(
              TargetParameter.Builder(name = "onDrag", type = "(Float, Float) -> Unit")
                .also { b ->
                  b.hasDefault = true
                  b.composableSlot = true
                }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              dragging.canonicalId,
              slots = mapOf("onDrag" to listOf(ScreenNode("app/com.example.GoneKt.Gone"))),
            ),
          )

        val reasons = refusal(screen, catalog(dragging))

        assertThat(reasons).hasSize(2)
        assertThat(reasons.joinToString()).contains("bare lambda cannot satisfy")
        assertThat(reasons.joinToString()).contains("Gone")
      }

      test("a child inside a receiver slot is imported, like any other child") {
        // Reverses an earlier choice. Kotlin resolves simple names against implicit receivers
        // before
        // imports, so a scope member `Text` could outrank the import; the record has no receiver
        // members to check. But qualifying every descendant of a scoped slot made realistic screens
        // fully qualified, and named arguments blunt the hazard (a mismatch is a compile error, not
        // a
        // wrong screen). Checking it properly needs receiver members in the catalog.
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              card.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      ScreenNode(
                        text.canonicalId,
                        arguments = mapOf("text" to ScreenValue.Text("Hi")),
                      ),
                    ),
                ),
            ),
          )

        val source = emitted(screen, catalog(card, text)).source

        assertThat(source).contains("Text(text = \"Hi\")")
        assertThat(source).doesNotContain("androidx.compose.material3.Text(text = ")
        assertThat(source).contains("import androidx.compose.material3.Text")
        // The container it nests inside is spelled the same way, as it always was.
        assertThat(source).contains("    Card {")
        assertThat(source).contains("import androidx.compose.material3.Card")
      }

      test("a nullable composable slot accepts children") {
        // `(@Composable () -> Unit)?` renders as `(() -> Unit)?`, which the lambda-shape check
        // missed;
        // Kotlin accepts `{ … }` for it.
        val optional =
          component(
            "Optional",
            "com.example.Optional",
            listOf(
              TargetParameter.Builder(name = "content", type = "(() -> Unit)?")
                .also { b ->
                  b.hasDefault = true
                  b.composableSlot = true
                }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              optional.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      ScreenNode(
                        text.canonicalId,
                        arguments = mapOf("text" to ScreenValue.Text("Hi")),
                      ),
                    ),
                ),
            ),
          )

        val source = emitted(screen, catalog(optional, text)).source

        assertThat(source).contains("Optional {")
        assertThat(source).contains("Text(text = \"Hi\")")
      }

      test("an opt-in marker is emitted exactly as recorded, dollars and all") {
        // The producer already rebuilds nested marker names in source notation; the emitter must
        // not
        // rewrite `$` but must still quote segments that need it. Producer halves are in
        // `ComposableSignatureTest`.
        val nested =
          component(
            "Nested",
            "com.example.Nested",
            emptyList(),
            requiredOptIns = listOf("com.example.Api.Experimental"),
          )
        val dollar =
          component(
            "Dollar",
            "com.example.Dollar",
            emptyList(),
            requiredOptIns = listOf("com.example.Api${'$'}Experimental"),
          )

        assertThat(
            emitted(ScreenDocument("A", ScreenNode(nested.canonicalId)), catalog(nested)).source,
          )
          .contains("@kotlin.OptIn(Experimental::class)")
        assertThat(
            emitted(ScreenDocument("B", ScreenNode(dollar.canonicalId)), catalog(dollar)).source,
          )
          .contains("@kotlin.OptIn(`Api${'$'}Experimental`::class)")
      }

      test("a non-ASCII but valid Kotlin name is accepted") {
        // `Übersicht` and `画面` need no backticks in Kotlin. An ASCII-only rule refused documents
        // that
        // were never wrong.
        assertThat(
            emitted(ScreenDocument("Übersicht", ScreenNode(text.canonicalId)), catalog(text))
              .source,
          )
          .contains("fun Übersicht()")
        assertThat(
            emitted(ScreenDocument("画面", ScreenNode(text.canonicalId)), catalog(text)).source,
          )
          .contains("fun 画面()")
        assertThat(
            ScreenGenerator.generate(
              ScreenDocument("Screen", ScreenNode(text.canonicalId)),
              catalog(text),
              packageName = "généré.écran",
            ),
          )
          .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
      }

      test("a catalog older than the current schema is refused outright") {
        // Old-schema records can't express newer fields (e.g. context receivers), so they're
        // refused
        // wholesale and regenerated.
        val plain = component("Plain", "com.example.Plain", emptyList())
        val legacy =
          ComponentRecordFile.Builder(module = "app", variant = "debug", components = listOf(plain))
            .also { b -> b.schemaVersion = COMPONENT_RECORD_OPT_IN_MECHANISM_SCHEMA - 1 }
            .build()

        val reasons =
          (ScreenGenerator.generate(ScreenDocument("Screen", ScreenNode(plain.canonicalId)), legacy)
              as ScreenGenerator.Result.Refused)
            .reasons

        assertThat(reasons).hasSize(1)
        assertThat(reasons.single()).contains("Re-run discovery")
      }

      test("a conflicted non-slot parameter reports its children once, not twice") {
        // Both the slot-validation loop and the argument branch can reach these children. Walking
        // them
        // in both duplicates every reason and doubles the work per conflicted level.
        val labelled =
          component(
            "Labelled",
            "com.example.Labelled",
            listOf(
              TargetParameter.Builder(name = "label", type = "String")
                .also { b -> b.typeFqn = "kotlin.String" }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              labelled.canonicalId,
              arguments = mapOf("label" to ScreenValue.Text("hi")),
              slots = mapOf("label" to listOf(ScreenNode("app/com.example.GoneKt.Gone"))),
            ),
          )

        val reasons = refusal(screen, catalog(labelled))

        assertThat(reasons.filter { it.contains("Gone") }).hasSize(1)
      }

      test("a string too large for the constant pool is refused") {
        val labelled =
          component(
            "Labelled",
            "com.example.Labelled",
            listOf(
              TargetParameter.Builder(name = "label", type = "String")
                .also { b -> b.typeFqn = "kotlin.String" }
                .build(),
            ),
          )
        fun screen(value: String) =
          ScreenDocument(
            "Screen",
            ScreenNode(labelled.canonicalId, arguments = mapOf("label" to ScreenValue.Text(value))),
          )

        // A JVM string constant is length-prefixed with an unsigned short, so 65536 bytes cannot be
        // a
        // literal. The backend, not this generator, would have been the one to say so.
        assertThat(refusal(screen("a".repeat(65536)), catalog(labelled)).first()).contains("65535")
        // Measured in modified UTF-8, not characters: a 3-byte character reaches the limit in a
        // third
        // of the count.
        assertThat(refusal(screen("\u4e2d".repeat(21846)), catalog(labelled)).first())
          .contains("65535")
        assertThat(emitted(screen("a".repeat(65535)), catalog(labelled)).source)
          .contains("label = \"")
      }

      test(
        "a component named Composable is qualified, so it cannot collide with the wrapper's import",
      ) {
        // The generated file imports `androidx.compose.runtime.Composable`, so a same-named catalog
        // component would make it ambiguous.
        val clash =
          component("Composable", "com.example.Composable", emptyList()).let {
            it
              .newBuilder()
              .also { builder ->
                builder.canonicalId = "app/com.example.ComposableKt.Composable"
                builder.symbol =
                  it.symbol.newBuilder().also { b -> b.callable = "com.example.Composable" }.build()
              }
              .build()
          }

        val source =
          emitted(ScreenDocument("Screen", ScreenNode(clash.canonicalId)), catalog(clash)).source

        assertThat(source).contains("com.example.Composable()")
        assertThat(source).doesNotContain("import com.example.Composable")
        // The wrapper's own import is untouched.
        assertThat(source).contains("import androidx.compose.runtime.Composable")
      }

      test("a receiver slot imports its children by simple name") {
        // A scoped slot doesn't force qualification below it: `Column { Text("hi") }` with an
        // import is
        // ordinary Compose. A nullable slot is used because its receiver is invisible in the
        // rendered
        // type, proving nesting isn't consulted.
        val optional =
          component(
            "Optional",
            "com.example.Optional",
            listOf(
              TargetParameter.Builder(name = "content", type = "(ColumnScope.() -> Unit)?")
                .also { b ->
                  b.hasDefault = true
                  b.composableSlot = true
                  b.composableSlotReceiver = "androidx.compose.foundation.layout.ColumnScope"
                }
                .build(),
            ),
          )
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              optional.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      ScreenNode(
                        text.canonicalId,
                        arguments = mapOf("text" to ScreenValue.Text("Hi")),
                      ),
                    ),
                ),
            ),
          )

        val source = emitted(screen, catalog(optional, text)).source

        assertThat(source).contains("import androidx.compose.material3.Text")
        assertThat(source).contains("Text(text = \"Hi\")")
        assertThat(source).doesNotContain("androidx.compose.material3.Text(text = \"Hi\")")
      }

      test("an AndroidX marker is emitted under the AndroidX annotation, not kotlin OptIn") {
        // `kotlin.OptIn` rejects AndroidX markers, and AndroidX's `OptIn` takes a named
        // `markerClass`
        // array; they aren't interchangeable.
        val guarded =
          component(
            "Guarded",
            "com.example.Guarded",
            emptyList(),
            requiredOptIns =
              listOf("com.example.KotlinApi", "androidx.camera.core.ExperimentalLens"),
            androidxOptIns = listOf("androidx.camera.core.ExperimentalLens"),
          )

        val emitted =
          emitted(ScreenDocument("Screen", ScreenNode(guarded.canonicalId)), catalog(guarded))

        assertThat(emitted.source).contains("@kotlin.OptIn(KotlinApi::class)")
        assertThat(emitted.source)
          .contains("@androidx.annotation.OptIn(markerClass = [ExperimentalLens::class])")
        // The AndroidX marker is not also written under `kotlin.OptIn`, which would reject it.
        assertThat(emitted.source).doesNotContain("@kotlin.OptIn(androidx.camera")
        assertThat(emitted.source).doesNotContain("ExperimentalLens::class, ")
        // Both are still reported to the caller: the split is about which annotation carries them.
        assertThat(emitted.requiredOptIns)
          .containsExactly("com.example.KotlinApi", "androidx.camera.core.ExperimentalLens")
      }

      test("a parameter set as both a value and a slot is reported, and its children too") {
        val holder =
          card
            .newBuilder()
            .also { builder ->
              builder.parameters =
                listOf(
                  TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
                    .also { b -> b.composableSlot = true }
                    .build(),
                )
            }
            .build()
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              holder.canonicalId,
              arguments = mapOf("content" to ScreenValue.Text("oops")),
              slots = mapOf("content" to listOf(ScreenNode("app/com.example.GoneKt.Gone"))),
            ),
          )

        val reasons = refusal(screen, catalog(holder))

        assertThat(reasons.joinToString()).contains("both a value and a slot")
        assertThat(reasons.joinToString()).contains("Gone")
      }

      test("children of an unresolved node are still reported") {
        // A catalog that dropped a whole subtree should name every node it can no longer place.
        val holder =
          card
            .newBuilder()
            .also { builder ->
              builder.parameters =
                listOf(
                  TargetParameter.Builder(name = "content", type = "ColumnScope.() -> Unit")
                    .also { b -> b.composableSlot = true }
                    .build(),
                )
            }
            .build()
        val screen =
          ScreenDocument(
            "Screen",
            ScreenNode(
              holder.canonicalId,
              slots =
                mapOf(
                  "content" to
                    listOf(
                      ScreenNode(
                        "app/com.example.GoneKt.Gone",
                        slots =
                          mapOf(
                            "content" to listOf(ScreenNode("app/com.example.AlsoGoneKt.AlsoGone")),
                          ),
                      ),
                    ),
                ),
            ),
          )

        val reasons = refusal(screen, catalog(holder))

        assertThat(reasons).hasSize(2)
        assertThat(reasons.joinToString()).contains("AlsoGone")
      }

      test("a DSL slot declares each child through its receiver's member") {
        val source =
          emitted(
              list(SlotItem("item", lazyListScope), textNode("a"), textNode("b")),
              catalog(lazyColumn, text),
            )
            .source

        assertThat(source).contains("LazyColumn {")
        // One wrapper per child, not one around the lot: `item { a; b }` is a single list entry
        // holding two composables, which is a different screen from the two-row list designed.
        assertThat(source.split("item {")).hasSize(3)
        assertThat(source).contains("""Text(text = "a")""")
        assertThat(source).contains("""Text(text = "b")""")
        // `item` is a member supplied by the lambda's receiver. Importing it is the one thing that
        // turns a compiling file into a file that fails on its import line.
        assertThat(source).doesNotContain("import androidx.compose.foundation.lazy.LazyListScope")
        assertThat(source).doesNotContain("import androidx.compose.foundation.lazy.item")
      }

      test("an attested item scope is read as this, and a template local by its name") {
        val result = generateItem(attested)
        val source = (result as ScreenGenerator.Result.Emitted).source
        assertThat(source).contains("item {")
        assertThat(source).contains("Card(modifier = Modifier.transformedHeight(this, spec)")
        assertThat(source).contains("import androidx.wear.compose.material3.lazy.transformedHeight")
      }

      test("a scope read is refused where the item's scope is unattested or another") {
        val unattested = generateItem(SlotItem("item", lazyListScope))
        assertThat((unattested as ScreenGenerator.Result.Refused).reasons.joinToString())
          .contains("reads its receiver as $itemScope, but it composes under no receiver")

        val other =
          generateItem(attested, scope = ScreenValue.ScopeRead.Builder(columnScope).build())
        assertThat((other as ScreenGenerator.Result.Refused).reasons.joinToString())
          .contains("reads its receiver as $columnScope, but it composes under `$itemScope`")
      }

      test("a template local must be declared, at the type it is read as") {
        val undeclared = generateItem(attested, locals = emptyMap())
        assertThat((undeclared as ScreenGenerator.Result.Refused).reasons.joinToString())
          .contains("reads template local `spec` as $spec, but no template declares it")

        val mistyped = generateItem(attested, locals = mapOf("spec" to "app.OtherSpec"))
        assertThat((mistyped as ScreenGenerator.Result.Refused).reasons.joinToString())
          .contains("but the templates declare it as app.OtherSpec")
      }

      test("a frame is written around the root, and the root reads the locals it declares") {
        val source =
          (ScreenGenerator.generate(
              transformedItem(
                attested,
                ScreenValue.ScopeRead.Builder(itemScope).build(),
                ScreenValue.LocalRead.Builder("spec", spec).build(),
              ),
              catalog(lazyColumn, card),
              expressionPackages = setOf("androidx.compose", "androidx.wear.compose"),
              locals = mapOf("spec" to spec),
              frame = wearFrame,
            ) as ScreenGenerator.Result.Emitted)
            .source
        assertThat(source)
          .contains(
            "    val spec = rememberTransformationSpec()\n" +
              "    ScreenScaffold(scrollState = listState) { contentPadding ->\n" +
              "      LazyColumn {\n",
          )
        assertThat(source).contains("Card(modifier = Modifier.transformedHeight(this, spec)")
        assertThat(source).contains("import androidx.wear.compose.material3.ScreenScaffold")
        assertThat(source)
          .contains("import androidx.wear.compose.material3.lazy.rememberTransformationSpec")
      }

      test("a frame writes the root exactly once, and through no other hole") {
        fun refusals(template: String, imports: List<String> = emptyList()) =
          (ScreenGenerator.generate(
              list(attested, textNode("a")),
              catalog(lazyColumn, text),
              frame = ScreenGenerator.Frame(template, imports),
            ) as ScreenGenerator.Result.Refused)
            .reasons
        assertThat(refusals("Box {}")).contains("screen frame: writes `content` 0 times, not once")
        assertThat(refusals("${'$'}{content}\n${'$'}{content}"))
          .contains("screen frame: writes `content` 2 times, not once")
        assertThat(refusals("${'$'}{content} ${'$'}{edgeButton}"))
          .contains(
            "screen frame: `edgeButton` is not a hole this screen fills; it writes `content`",
          )
        assertThat(refusals("${'$'}{call(modifier = \"Modifier\")}").joinToString())
          .contains("a `call(…)` hole has no record to call")
        assertThat(refusals("${'$'}{content}", listOf("not a name")))
          .contains("screen frame: import `not a name` is not a qualified Kotlin name")
      }

      test("a frame writes each filled root slot into its own hole") {
        fun generate(template: String, slots: Map<String, List<ScreenNode>>) =
          ScreenGenerator.generate(
            list(attested, textNode("a")),
            catalog(lazyColumn, text),
            frame = ScreenGenerator.Frame(template),
            output = ScreenGenerator.Output.SCREEN,
            frameSlots = slots,
          )
        val source =
          (generate(
              "Scaffold(edgeButton = {\n  ${'$'}{edgeButton}\n}) {\n  ${'$'}{content}\n}\n${'$'}{overlays}",
              mapOf(
                "edgeButton" to listOf(textNode("Go")),
                "overlays" to listOf(textNode("one"), textNode("two")),
              ),
            )
              as ScreenGenerator.Result.Emitted)
            .source
        assertThat(source)
          .contains("    Scaffold(edgeButton = {\n      Text(text = \"Go\")\n    }) {")
        assertThat(source).contains("    }\n    Text(text = \"one\")\n    Text(text = \"two\")\n}")
        // A filled slot the frame has no hole for is refused, never dropped; so is a hole left
        // empty.
        assertThat(
            (generate("${'$'}{content}", mapOf("edgeButton" to listOf(textNode("Go"))))
                as ScreenGenerator.Result.Refused)
              .reasons,
          )
          .contains("screen frame: writes `edgeButton` 0 times, not once")
        assertThat(
            (generate("${'$'}{content}\n${'$'}{edgeButton}", emptyMap())
                as ScreenGenerator.Result.Refused)
              .reasons,
          )
          .contains(
            "screen frame: `edgeButton` is not a hole this screen fills; it writes `content`",
          )
        // `content` is the root's hole; a slot of that name would be dropped, so it is refused.
        assertThat(
            (generate("${'$'}{content}", mapOf("content" to listOf(textNode("x"))))
                as ScreenGenerator.Result.Refused)
              .reasons,
          )
          .containsExactly("frame slot `content` is the document's root, never a frame slot")
      }

      test("an extracted function cannot read a template local, which is out of its scope") {
        val label = ScreenValue.LocalRead.Builder("label", "kotlin.String").build()
        val document =
          ScreenDocument(
            name = "HomeScreen",
            root = ScreenNode("", function = "Label"),
            functions =
              listOf(
                ScreenFunction(
                  "Label",
                  emptyList(),
                  ScreenNode(text.canonicalId, arguments = mapOf("text" to label)),
                ),
              ),
          )
        val refused =
          ScreenGenerator.generate(
            document,
            catalog(text),
            locals = mapOf("label" to "kotlin.String"),
            frame = ScreenGenerator.Frame("val label = \"x\"\n${'$'}{content}"),
          )
        assertThat((refused as ScreenGenerator.Result.Refused).reasons.joinToString())
          .contains("reads template local `label` inside a function")
      }

      test("a frame import a declared name would shadow is refused") {
        val document =
          list(attested, textNode("a"))
            .copy(
              state =
                listOf(
                  ScreenState("rememberTransformationSpec", "kotlin.Int", ScreenValue.Whole(0)),
                ),
            )
        val refused =
          ScreenGenerator.generate(document, catalog(lazyColumn, text), frame = wearFrame)
        assertThat((refused as ScreenGenerator.Result.Refused).reasons)
          .contains(
            "screen frame: import `rememberTransformationSpec` would be shadowed by a name this " +
              "screen declares",
          )
      }

      test("a template local may not also be declared state, or be no identifier") {
        val document =
          transformedItem(
              attested,
              ScreenValue.ScopeRead.Builder(itemScope).build(),
              ScreenValue.LocalRead.Builder("spec", spec).build(),
            )
            .copy(state = listOf(ScreenState("spec", "kotlin.Int", ScreenValue.Whole(0))))
        val refused =
          ScreenGenerator.generate(
            document,
            catalog(lazyColumn, card),
            locals = mapOf("spec" to spec),
          )
        assertThat((refused as ScreenGenerator.Result.Refused).reasons)
          .contains("template local `spec` is also declared as state")
        val badName = generateItem(attested, locals = mapOf("spec" to spec, "not a name" to spec))
        assertThat((badName as ScreenGenerator.Result.Refused).reasons)
          .contains("template local `not a name` is not a usable Kotlin identifier")
      }

      for (name in listOf("Card", "androidx")) {
        test(
          "a template local may not shadow a component or a package root the screen writes: $name",
        ) {
          val refused = generateItem(attested, locals = mapOf("spec" to spec, name to spec))
          assertThat((refused as ScreenGenerator.Result.Refused).reasons)
            .contains(
              "template local `$name` has the name of a component or package root this screen " +
                "writes, and would shadow it",
            )
        }
      }

      test("a slot item may carry arguments, and takes no parentheses without them") {
        val keyed = SlotItem("item", lazyListScope, named = mapOf("key" to ScreenValue.Text("row")))
        assertThat(emitted(list(keyed, textNode("a")), catalog(lazyColumn, text)).source)
          .contains("""item(key = "row") {""")
        assertThat(
            emitted(list(SlotItem("item", lazyListScope), textNode("a")), catalog(lazyColumn, text))
              .source,
          )
          .doesNotContain("item()")
      }

      test("a slot item claiming the wrong scope is refused, naming both") {
        // `item` is only in scope in a `LazyListScope` lambda, so claiming it for a `ColumnScope`
        // slot
        // must be refused.
        val document =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = scopedCard.canonicalId,
                slots = mapOf("content" to listOf(textNode("a"))),
                slotItems = mapOf("content" to SlotItem("item", lazyListScope)),
              ),
          )

        assertThat(refusal(document, catalog(scopedCard, text)))
          .contains(
            "`ScopedCard`.`content` wraps its children in `item`, which is declared on " +
              "`$lazyListScope`, and this slot composes under `$columnScope`",
          )
      }

      test("a slot item on a slot with no receiver is refused too") {
        val document =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = card.canonicalId,
                slots = mapOf("content" to listOf(textNode("a"))),
                slotItems = mapOf("content" to SlotItem("item", lazyListScope)),
              ),
          )

        assertThat(refusal(document, catalog(card, text)))
          .contains(
            "`Card`.`content` wraps its children in `item`, which is declared on `$lazyListScope`, " +
              "and this slot composes under no receiver",
          )
      }

      test("a refused slot item still names what was inside it") {
        // Rejecting a node must not drop its subtree's problems: report them all in one export.
        val document =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = card.canonicalId,
                slots = mapOf("content" to listOf(ScreenNode("app/Gone.Gone"))),
                slotItems = mapOf("content" to SlotItem("item", lazyListScope)),
              ),
          )

        assertThat(refusal(document, catalog(card)))
          .contains("no component `app/Gone.Gone` in this catalog")
      }

      test("a slot item for a slot with no children names nothing and says so") {
        assertThat(refusal(list(SlotItem("item", lazyListScope)), catalog(lazyColumn)))
          .contains("`LazyColumn`.`content` wraps its children in a slot item and has no children")
      }

      test("a scope DSL slot with no slot item stays refused, rather than composing into it") {
        // Without a wrapper there's nothing to write the children as, so refuse rather than emit
        // uncompilable code.
        val document =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = lazyColumn.canonicalId,
                slots = mapOf("content" to listOf(textNode("a"))),
              ),
          )

        assertThat(refusal(document, catalog(lazyColumn, text)))
          .contains("`LazyColumn`.`content` is a parameter, not a @Composable slot")
      }

      test("a slot item whose member is not an identifier is refused rather than written") {
        // A `SlotItem` member is emitted as a name, so it's validated like every other name.
        assertThat(
            refusal(
              list(SlotItem("it.em", lazyListScope), textNode("a")),
              catalog(lazyColumn, text),
            ),
          )
          .contains(
            "`LazyColumn`.`content` names `it.em`, which cannot be written as a Kotlin identifier",
          )
      }

      /** A run of identical siblings becomes one `repeat` rather than N identical calls. */
      test("identical siblings are generated as one repeat") {
        val source = emitted(cells(12), catalog(card, text)).source

        assertThat(source).contains("kotlin.repeat(12) { _ ->")
        assertThat(occurrences(source, "Text(text = ")).isEqualTo(1)
      }

      test("two identical siblings are still written out, because two calls read fine") {
        val source = emitted(cells(2), catalog(card, text)).source

        assertThat(source).doesNotContain("repeat(")
        assertThat(occurrences(source, "Text(text = ")).isEqualTo(2)
      }

      /** Eight cells, one different: the longer values fold wins over identical-run folds. */
      test("a sibling differing in one literal folds the whole run into its values") {
        val cells =
          (0 until 8).map { index -> textNode(if (index == 3) "odd" else "cell") }.toTypedArray()
        val source = emitted(column(*cells), catalog(card, text)).source

        assertThat(source)
          .contains(
            "for (value in kotlin.collections.listOf(\"cell\", \"cell\", \"cell\", \"odd\", " +
              "\"cell\", \"cell\", \"cell\", \"cell\")) {",
          )
        assertThat(occurrences(source, "Text(text = value)")).isEqualTo(1)
        assertThat(source).doesNotContain("kotlin.repeat(")
      }

      /** A sibling differing in more than a literal breaks the run. */
      test("a sibling of another component breaks the run at itself and neither side is lost") {
        val cells =
          (0 until 8)
            .map { index ->
              if (index == 3) ScreenNode(card.canonicalId, slots = mapOf("content" to emptyList()))
              else textNode("cell")
            }
            .toTypedArray()
        val source = emitted(column(*cells), catalog(card, text)).source

        assertThat(source).contains("kotlin.repeat(3) { _ ->")
        assertThat(source).contains("kotlin.repeat(4) { _ ->")
        assertThat(occurrences(source, "Text(text = ")).isEqualTo(2)
      }

      /** Cells differing only in colour fold into a list (the contribution graph case). */
      test("cells differing only in one number become the list of those numbers") {
        val swatch =
          component(
            "Swatch",
            "androidx.compose.material3.Swatch",
            listOf(
              TargetParameter.Builder(name = "color", type = "Long")
                .also { b -> b.typeFqn = "kotlin.Long" }
                .build(),
            ),
          )
        val shades = listOf(0xFFEBEDF0L, 0xFF9BE9A8L, 0xFF40C463L, 0xFF30A14EL)
        val cells =
          shades
            .map { shade ->
              ScreenNode(swatch.canonicalId, arguments = mapOf("color" to ScreenValue.Whole(shade)))
            }
            .toTypedArray()
        val source = emitted(column(*cells), catalog(card, swatch)).source

        assertThat(source).contains("for (value in kotlin.collections.listOf(")
        assertThat(occurrences(source, "Swatch(color = value)")).isEqualTo(1)
      }

      /**
       * Numbers of different textual lengths may infer different types (`List<Int>` vs
       * `List<Any>`), so they're left alone.
       */
      test("numbers of unequal length are not folded into one list") {
        val swatch =
          component(
            "Swatch",
            "androidx.compose.material3.Swatch",
            listOf(
              TargetParameter.Builder(name = "color", type = "Long")
                .also { b -> b.typeFqn = "kotlin.Long" }
                .build(),
            ),
          )
        val cells =
          listOf(1L, 22L, 333L)
            .map { value ->
              ScreenNode(swatch.canonicalId, arguments = mapOf("color" to ScreenValue.Whole(value)))
            }
            .toTypedArray()
        val source = emitted(column(*cells), catalog(card, swatch)).source

        assertThat(source).doesNotContain("kotlin.collections.listOf(")
        assertThat(occurrences(source, "Swatch(color = ")).isEqualTo(3)
      }

      test("the folded body is the call it replaced, at one further indent") {
        val source = emitted(cells(4), catalog(card, text)).source

        assertThat(source)
          .contains("        kotlin.repeat(4) { _ ->\n            Text(text = \"cell\")\n        }")
      }

      test("a DSL slot is not folded, because item identity is not visible in the text") {
        val cells = (0 until 5).map { textNode("cell") }.toTypedArray()
        val source =
          emitted(list(SlotItem("item", lazyListScope), *cells), catalog(lazyColumn, text))

        assertThat(source.source).doesNotContain("repeat(")
        assertThat(occurrences(source.source, "item {")).isEqualTo(5)
      }

      /**
       * A document may declare state named `repeat` or `it`, so the fold writes `kotlin.repeat(n) {
       * _ -> … }`, which neither can capture.
       */
      for (name in listOf("it", "repeat")) {
        test("state named it or repeat does not capture the folded call or its parameter: $name") {
          val source =
            emitted(
                cells(6)
                  .copy(state = listOf(ScreenState(name, "kotlin.String", ScreenValue.Text("x")))),
                catalog(card, text),
              )
              .source

          assertThat(source).contains("kotlin.repeat(6) { _ ->")
          assertThat(occurrences(source, "Text(text = ")).isEqualTo(1)
        }
      }

      /**
       * An import whose simple name is `kotlin` would capture the qualifier, so such values are
       * written qualified instead. Not a refusal.
       */
      test("a value named kotlin is written qualified rather than imported") {
        val screen =
          column(
            ScreenNode(
              text.canonicalId,
              arguments =
                mapOf(
                  "text" to ScreenValue.Reference("app.theme.kotlin", typeFqn = "kotlin.String"),
                ),
            ),
          )

        val source =
          (ScreenGenerator.generate(
              screen,
              catalog(card, text),
              expressionPackages = setOf("app.theme"),
            ) as ScreenGenerator.Result.Emitted)
            .source

        assertThat(source).contains("Text(text = app.theme.kotlin)")
        assertThat(source).doesNotContain("import app.theme.kotlin")
      }

      /**
       * A state named `kotlin` is a local that captures the qualifier and can't be moved, so the
       * fold is disabled instead.
       */
      test("state named kotlin turns the fold off rather than refusing the document") {
        // Typed outside `kotlin` so the root isn't already in the shadowing set.
        val source =
          (ScreenGenerator.generate(
              cells(6)
                .copy(
                  state =
                    listOf(
                      ScreenState(
                        "kotlin",
                        "app.theme.Thing",
                        ScreenValue.Construct("app.theme.Thing", typeFqn = "app.theme.Thing"),
                      ),
                    ),
                ),
              catalog(card, text),
              expressionPackages = setOf("app.theme"),
            ) as ScreenGenerator.Result.Emitted)
            .source

        assertThat(source).doesNotContain("kotlin.repeat(")
        assertThat(occurrences(source, "Text(text = ")).isEqualTo(6)
      }

      /**
       * A placeholder's import of the record's parameter type (e.g. `app.kotlin`) is reserved the
       * same way.
       */
      test(
        "a constructed placeholder typed kotlin is refused, like every other import of that name",
      ) {
        val holder =
          component(
            "Holder",
            "androidx.compose.material3.Holder",
            listOf(
              TargetParameter.Builder(name = "state", type = "kotlin")
                .also { b ->
                  b.typeFqn = "app.kotlin"
                  b.noArgConstructible = true
                  b.hasDefault = false
                }
                .build(),
            ),
          )

        assertThat(
            refusal(
              ScreenDocument(name = "HomeScreen", root = ScreenNode(holder.canonicalId)),
              catalog(holder),
            ),
          )
          .contains(
            "`Holder`.`state` imports `kotlin`, which the generated file spends on its own scaffolding",
          )
      }

      /**
       * Same length isn't same type (`1000L` vs `10.0f`); a factory's arguments are where kinds can
       * mix.
       */
      test("numbers of one length but different kinds are not folded into one list") {
        val cells =
          listOf(
              ScreenValue.Whole(1000L),
              ScreenValue.Fractional32(10.0f),
              ScreenValue.Whole(2000L),
            )
            .map { argument ->
              ScreenNode(
                text.canonicalId,
                arguments =
                  mapOf(
                    "text" to
                      ScreenValue.Construct(
                        "app.theme.label",
                        positional = listOf(argument),
                        typeFqn = "kotlin.String",
                      ),
                  ),
              )
            }
            .toTypedArray()

        val source =
          (ScreenGenerator.generate(
              column(*cells),
              catalog(card, text),
              expressionPackages = setOf("app.theme"),
            ) as ScreenGenerator.Result.Emitted)
            .source

        assertThat(source).doesNotContain("kotlin.collections.listOf(")
        assertThat(occurrences(source, "Text(text = label(")).isEqualTo(3)
      }

      /**
       * An untyped literal takes its type from the call (`label(100)` against `Long`); lifted into
       * `listOf` it becomes `Int`. Only literals that state their type fold.
       */
      test("whole numbers without a suffix are not folded, because the call gave them their type") {
        val cells =
          listOf(100L, 200L, 300L)
            .map { argument ->
              ScreenNode(
                text.canonicalId,
                arguments =
                  mapOf(
                    "text" to
                      ScreenValue.Construct(
                        "app.theme.label",
                        positional = listOf(ScreenValue.Whole(argument)),
                        typeFqn = "kotlin.String",
                      ),
                  ),
              )
            }
            .toTypedArray()

        val source =
          (ScreenGenerator.generate(
              column(*cells),
              catalog(card, text),
              expressionPackages = setOf("app.theme"),
            ) as ScreenGenerator.Result.Emitted)
            .source

        assertThat(source).contains("label(100)")
        assertThat(source).doesNotContain("kotlin.collections.listOf(")
        assertThat(occurrences(source, "Text(text = label(")).isEqualTo(3)
      }
    }
}
