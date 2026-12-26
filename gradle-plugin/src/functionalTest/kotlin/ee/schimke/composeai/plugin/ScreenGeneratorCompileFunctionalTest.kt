package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.ChainLink
import ee.schimke.composeai.discovery.ComponentRecordFile
import ee.schimke.composeai.discovery.ScreenAction
import ee.schimke.composeai.discovery.ScreenDocument
import ee.schimke.composeai.discovery.ScreenFunction
import ee.schimke.composeai.discovery.ScreenGenerator
import ee.schimke.composeai.discovery.ScreenNode
import ee.schimke.composeai.discovery.ScreenParameter
import ee.schimke.composeai.discovery.ScreenRepetition
import ee.schimke.composeai.discovery.ScreenSelection
import ee.schimke.composeai.discovery.ScreenState
import ee.schimke.composeai.discovery.ScreenValue
import ee.schimke.composeai.discovery.SlotItem
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import kotlinx.serialization.json.Json
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome

/**
 * End-to-end: a builder document plus components a real build discovered yields a screen the Kotlin
 * compiler accepts. `ComponentCallSiteCompileFunctionalTest` proves a component can be called; this
 * proves a screen can be composed (values bound, slots nested). Nothing is hand-fed: the catalog is
 * what `composePreviewDiscover` wrote.
 */
val ScreenGeneratorCompileFunctionalTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()
      val json = Json { ignoreUnknownKeys = true }

      fun createTestProject(): File {
        val projectDir = tempDir.root

        File(projectDir, "settings.gradle.kts")
          .writeText(
            """
            pluginManagement {
                repositories {
                    gradlePluginPortal()
                    google()
                    mavenCentral()
                }
            }
            dependencyResolutionManagement {
                repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
                repositories {
                    google()
                    mavenCentral()
                }
            }
            rootProject.name = "test-screen-generator"
            """
              .trimIndent(),
          )

        File(projectDir, "build.gradle.kts")
          .writeText(
            """
            @file:Suppress("DEPRECATION")
            plugins {
                kotlin("jvm") version "2.2.21"
                kotlin("plugin.compose") version "2.2.21"
                id("org.jetbrains.compose") version "1.10.3"
                id("ee.schimke.composeai.preview")
            }
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(compose.material3)
                implementation(compose.uiTooling)
                implementation(compose.components.uiToolingPreview)
            }
            java {
                toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
            }
            """
              .trimIndent(),
          )

        File(projectDir, "gradle.properties").writeText("org.gradle.configuration-cache=true\n")

        val srcDir = File(projectDir, "src/main/kotlin/test")
        srcDir.mkdirs()
        File(srcDir, "Components.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.lazy.LazyColumn
            import androidx.compose.foundation.lazy.LazyListScope
            import androidx.compose.material3.Button
            import androidx.compose.material3.Card
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Preview
            @Composable
            fun LabelPreview() {
                Text(text = "Hello")
            }

            @Preview
            @Composable
            fun ActionPreview() {
                Button(onClick = {}) { Text(text = "Go") }
            }

            @Preview
            @Composable
            fun ContainerPreview() {
                Card { Text(text = "Inside") }
            }

            // A scope DSL: `content` is a receiver lambda and is NOT `@Composable`, so its children
            // are declared with `item { … }` rather than composed into it. `LazyColumn` itself is not
            // a discovery target — inference scopes library components to the material packages — so
            // the shape is carried by a project-local wrapper, which is discovered like any other.
            @Composable
            fun Feed(content: LazyListScope.() -> Unit) {
                LazyColumn(content = content)
            }

            @Preview
            @Composable
            fun FeedPreview() {
                Feed { item { Text(text = "Row") } }
            }

            // A determinate progress indicator: the shape refused while no `ScreenValue` was a
            // lambda. `LinearProgressIndicator` itself is not a discovery target here, so the shape is
            // carried by a project-local wrapper, exactly as `Feed` carries the lazy one.
            @Composable
            fun Gauge(progress: () -> Float) {
                Text(text = progress().toString())
            }

            @Preview
            @Composable
            fun GaugePreview() {
                Gauge(progress = { 0.4f })
            }
            """
              .trimIndent(),
          )

        return projectDir
      }

      fun runGradle(projectDir: File, vararg arguments: String) =
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments(*arguments)
          .withPluginClasspath()
          .build()

      /** `<module>/<jvmOwner>.<name>`, the id a builder stores when a component is placed. */
      fun idOf(components: ComponentRecordFile, name: String): String {
        val record =
          components.components.firstOrNull { it.symbol.name == name && it.code?.call != null }
        assertWithMessage(
            "no usable `%s` in the discovered catalog; components were %s",
            name,
            components.components.map {
              "${it.symbol.name}=${it.code?.call ?: it.code?.refusedReason}"
            },
          )
          .that(record)
          .isNotNull()
        return record!!.canonicalId
      }

      fun verifyTypedRepetition(useFunction: Boolean) {
        val evidenceName =
          if (useFunction) "function-repetition-evidence" else "repetition-evidence"
        val projectDir = createTestProject()
        val buildFile = File(projectDir, "build.gradle.kts")
        buildFile.writeText(
          "@file:OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)\n" +
            buildFile.readText(),
        )
        buildFile.appendText(
          "\ndependencies { testImplementation(compose.uiTest); testImplementation(\"junit:junit:4.13.2\") }\n",
        )
        runGradle(projectDir, "composePreviewDiscover")
        val components =
          json.decodeFromString(
            ComponentRecordFile.serializer(),
            File(projectDir, "build/compose-previews/components.json").readText(),
          )
        fun label(value: ScreenValue) = ScreenNode(idOf(components, "Text"), mapOf("text" to value))
        val loop =
          ScreenNode(
            "",
            repetition =
              ScreenRepetition(
                linkedMapOf(
                  "label" to "kotlin.String",
                  "selection" to "kotlin.String",
                  "inset" to "kotlin.Float",
                ),
                listOf("Alpha", "Beta", "Gamma").mapIndexed { index, name ->
                  mapOf(
                    "label" to ScreenValue.Text(name),
                    "selection" to ScreenValue.Text("Selected $name"),
                    "inset" to ScreenValue.Fractional32(index * 8f),
                  )
                },
              ),
            slots =
              mapOf(
                "body" to
                  listOf(
                    ScreenNode(
                      idOf(components, "Button"),
                      slots =
                        mapOf(
                          "content" to listOf(label(ScreenValue.RowRead("label", "kotlin.String"))),
                        ),
                      handlers =
                        mapOf(
                          "onClick" to
                            listOf(
                              ScreenAction.Set(
                                "selection",
                                ScreenValue.RowRead("selection", "kotlin.String"),
                              ),
                            ),
                        ),
                    ),
                  ),
              ),
          )
        val modifierType = "androidx.compose.ui.Modifier"
        val definition =
          ScreenFunction(
            "RowChoice",
            listOf(
              ScreenParameter.Value("caption", "kotlin.String"),
              ScreenParameter.Value("modifier", modifierType),
              ScreenParameter.Callback("onSelect"),
            ),
            ScreenNode(
              idOf(components, "Button"),
              arguments =
                mapOf(
                  "modifier" to ScreenValue.ParameterRead("modifier", modifierType),
                  "onClick" to ScreenValue.ParameterRead("onSelect", "kotlin.Function0"),
                ),
              slots =
                mapOf(
                  "content" to listOf(label(ScreenValue.ParameterRead("caption", "kotlin.String"))),
                ),
            ),
          )
        val call =
          ScreenNode(
            "",
            function = "RowChoice",
            arguments =
              mapOf(
                "caption" to ScreenValue.RowRead("label", "kotlin.String"),
                "modifier" to
                  ScreenValue.Chain(
                    ScreenValue.Reference("androidx.compose.ui.Modifier", typeFqn = modifierType),
                    listOf(
                      ChainLink(
                        "androidx.compose.foundation.layout.padding",
                        positional =
                          listOf(
                            ScreenValue.Chain(
                              ScreenValue.RowRead("inset", "kotlin.Float"),
                              listOf(ChainLink("androidx.compose.ui.unit.dp", property = true)),
                              "androidx.compose.ui.unit.Dp",
                            ),
                          ),
                      ),
                    ),
                    modifierType,
                  ),
              ),
            handlers =
              mapOf(
                "onSelect" to
                  listOf(
                    ScreenAction.Set(
                      "selection",
                      ScreenValue.RowRead("selection", "kotlin.String"),
                    ),
                  ),
              ),
          )
        val repeated = if (useFunction) loop.copy(slots = mapOf("body" to listOf(call))) else loop
        val screen =
          ScreenDocument(
            "RepeatedScreen",
            ScreenNode(
              idOf(components, "Card"),
              slots =
                mapOf(
                  "content" to
                    listOf(repeated, label(ScreenValue.StateRead("selection", "kotlin.String"))),
                ),
            ),
            listOf(ScreenState("selection", "kotlin.String", ScreenValue.Text("Nothing selected"))),
            functions = if (useFunction) listOf(definition) else emptyList(),
          )
        val result =
          ScreenGenerator.generate(
            screen,
            components,
            packageName = "generated",
            expressionPackages = setOf("androidx.compose"),
          )
        assertWithMessage(result.toString())
          .that(result)
          .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
        val source = (result as ScreenGenerator.Result.Emitted).source
        assertThat(source).contains(".forEach { screenRow ->")
        if (useFunction) {
          assertThat(source).contains("private fun RowChoice(")
          assertThat(source).contains("onClick = onSelect")
          assertThat(source).contains("modifier = Modifier.padding(screenRow.field2.dp)")
        }
        val generated = File(projectDir, "src/main/kotlin/generated").apply { mkdirs() }
        File(generated, "RepeatedScreen.kt").writeText(source)
        val tests = File(projectDir, "src/test/kotlin/generated").apply { mkdirs() }
        File(tests, "RepetitionInteractionTest.kt")
          .writeText(
            """
        package generated
        import androidx.compose.ui.test.*
        import androidx.compose.ui.graphics.asSkiaBitmap
        import androidx.compose.runtime.CompositionLocalProvider
        import androidx.compose.ui.platform.LocalDensity
        import androidx.compose.ui.unit.Density
        import org.junit.Test
        @OptIn(ExperimentalTestApi::class)
        class RepetitionInteractionTest {
          @Test fun densityOne() = verify(1)
          @Test fun densityTwo() = verify(2)
          private fun verify(density: Int) = runDesktopComposeUiTest {
            fun capture(name: String) {
              val directory = java.io.File("build/$evidenceName").apply { mkdirs() }
              val bitmap = onRoot().captureToImage().asSkiaBitmap()
              val png = org.jetbrains.skia.Image.makeFromBitmap(bitmap)
                .encodeToData(org.jetbrains.skia.EncodedImageFormat.PNG)!!
              java.io.File(directory, "density-" + density + "-" + name + ".png").writeBytes(png.bytes)
            }
            setContent {
              CompositionLocalProvider(LocalDensity provides Density(density.toFloat())) {
                androidx.compose.material3.MaterialTheme { RepeatedScreen() }
              }
            }
            onNodeWithText("Nothing selected").assertExists()
            if ($useFunction) {
              for ((index, name) in listOf("Alpha", "Beta", "Gamma").withIndex()) {
                org.junit.Assert.assertEquals("authored row inset", index * 8f * density,
                  onNodeWithText(name).fetchSemanticsNode().boundsInRoot.left, .01f)
              }
            }
            capture("initial")
            for (name in listOf("Alpha", "Beta", "Gamma", "Alpha")) {
              onNodeWithText(name).performTouchInput { click() }
              waitForIdle()
              onNodeWithText("Selected " + name).assertExists()
              onNodeWithText("Nothing selected").assertDoesNotExist()
              capture(name)
            }
          }
        }
        """
              .trimIndent(),
          )
        val run = runGradle(projectDir, "test", "--tests", "generated.RepetitionInteractionTest")
        assertThat(run.task(":test")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        File(projectDir, "build/$evidenceName")
          .copyRecursively(File("build/$evidenceName"), overwrite = true)
        File("build/$evidenceName/RepeatedScreen.kt.txt").writeText(source)
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("a screen composed from discovered components compiles") {
        val projectDir = createTestProject()

        val discover = runGradle(projectDir, "composePreviewDiscover")
        assertThat(discover.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        val components =
          json.decodeFromString(
            ComponentRecordFile.serializer(),
            File(projectDir, "build/compose-previews/components.json").readText(),
          )

        // The document a builder would hold after someone dropped a Card on the canvas, typed a
        // heading into a Text, and put a Button under it with its own label.
        val screen =
          ScreenDocument(
            name = "HomeScreen",
            root =
              ScreenNode(
                componentId = idOf(components, "Card"),
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        ScreenNode(
                          componentId = idOf(components, "Text"),
                          arguments =
                            mapOf(
                              "text" to ScreenValue.Text("Good morning"),
                              // `Modifier.weight` is declared on `ColumnScope` and this `Text` is
                              // in
                              // `Card`'s `ColumnScope` slot; the generator checks the claim and the
                              // compile settles it.
                              "modifier" to
                                ScreenValue.Chain(
                                  receiver =
                                    ScreenValue.Reference(
                                      "androidx.compose.ui.Modifier",
                                      typeFqn = "androidx.compose.ui.Modifier",
                                    ),
                                  links =
                                    listOf(
                                      ChainLink(
                                        "androidx.compose.foundation.layout.ColumnScope.weight",
                                        positional = listOf(ScreenValue.Fractional32(1f)),
                                        receiverScopeFqn =
                                          "androidx.compose.foundation.layout.ColumnScope",
                                      ),
                                    ),
                                  typeFqn = "androidx.compose.ui.Modifier",
                                ),
                            ),
                        ),
                        ScreenNode(
                          componentId = idOf(components, "Button"),
                          slots =
                            mapOf(
                              "content" to
                                listOf(
                                  ScreenNode(
                                    componentId = idOf(components, "Text"),
                                    arguments =
                                      mapOf(
                                        "text" to ScreenValue.Text("Continue"),
                                        // A `Modifier` member on `padding`'s result, held in a
                                        // local
                                        // typed `Modifier` so the compiler checks the receiver.
                                        "modifier" to
                                          ScreenValue.Chain(
                                            receiver =
                                              ScreenValue.Reference(
                                                "androidx.compose.ui.Modifier",
                                                typeFqn = "androidx.compose.ui.Modifier",
                                              ),
                                            links =
                                              listOf(
                                                ChainLink(
                                                  "androidx.compose.foundation.layout.padding",
                                                  positional =
                                                    listOf(
                                                      ScreenValue.Chain(
                                                        receiver = ScreenValue.Whole(4),
                                                        links =
                                                          listOf(
                                                            ChainLink(
                                                              "androidx.compose.ui.unit.dp",
                                                              property = true,
                                                            ),
                                                          ),
                                                        typeFqn = "androidx.compose.ui.unit.Dp",
                                                      ),
                                                    ),
                                                ),
                                                ChainLink(
                                                  "androidx.compose.ui.Modifier.then",
                                                  positional =
                                                    listOf(
                                                      ScreenValue.Reference(
                                                        "androidx.compose.ui.Modifier",
                                                        typeFqn = "androidx.compose.ui.Modifier",
                                                      ),
                                                    ),
                                                  member = true,
                                                ),
                                              ),
                                            typeFqn = "androidx.compose.ui.Modifier",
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

        val result =
          ScreenGenerator.generate(
            screen,
            components,
            expressionPackages = setOf("androidx.compose"),
            // The device fan-out rides here because only a real compile can prove `@Preview` is
            // repeatable on the classpath.
            preview = ScreenGenerator.Preview(devices = listOf("id:pixel_6", "id:pixel_fold")),
          )
        val emitted =
          assertWithMessage(
              "generation refused: %s",
              (result as? ScreenGenerator.Result.Refused)?.reasons,
            )
            .that(result)
            .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
            .let { result as ScreenGenerator.Result.Emitted }

        // The designed values reached the source, rather than the placeholders a call site prints.
        assertThat(emitted.source).contains("""Text(text = "Good morning""")
        // A scoped modifier, by simple name and imported nowhere: `weight` is a member of
        // `ColumnScope`
        // and comes from the lambda's receiver, so an import of it would not resolve.
        assertThat(emitted.source).contains("modifier = Modifier.weight(1f)")
        assertThat(emitted.source)
          .doesNotContain("import androidx.compose.foundation.layout.ColumnScope")
        assertThat(emitted.source).contains("""Text(text = "Continue", """)
        assertThat(emitted.source).contains("val modifier: Modifier = Modifier.padding(4.dp)\n")
        assertThat(emitted.source).contains("modifier = modifier.then(Modifier)")
        // Simple-name imports even inside receiver slots; the `contains` checks above pass either
        // way,
        // so these distinguish the spellings and the compile proves resolution.
        assertThat(emitted.source).contains("import androidx.compose.material3.Text")
        assertThat(emitted.source).doesNotContain("androidx.compose.material3.Text(text = ")
        // Stock Material 3 needs no opt-in; reading the meta-annotation closure wrongly reported
        // Compose internals. `ComposableSignatureTest` covers the same on fixtures.
        assertThat(emitted.requiredOptIns).isEmpty()
        assertThat(emitted.source).doesNotContain("@OptIn")
        // Two stacked `@Preview`s on one wrapper, which the compile below is the real check on.
        assertThat(emitted.source).contains("""device = "id:pixel_6"""")
        assertThat(emitted.source).contains("""device = "id:pixel_fold"""")
        assertThat(emitted.source).contains("private fun HomeScreenDevicesPreview() {")

        val generated = File(projectDir, "src/main/kotlin/generated")
        generated.mkdirs()
        File(generated, "HomeScreen.kt").writeText(emitted.source)

        // `GradleRunner.build()` throws on failure, so reaching this line is the gate: the Kotlin
        // compiler accepted a screen assembled entirely from the discovered catalog.
        val compile = runGradle(projectDir, "compileKotlin")
        assertThat(compile.task(":compileKotlin")?.outcome)
          .isIn(listOf(TaskOutcome.SUCCESS, TaskOutcome.FROM_CACHE))
      }

      test("state selection compiles and switches real Compose branches after a click") {
        val projectDir = createTestProject()
        val buildFile = File(projectDir, "build.gradle.kts")
        buildFile.writeText(
          "@file:OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)\n" +
            buildFile.readText(),
        )
        File(projectDir, "build.gradle.kts")
          .appendText(
            """

            dependencies {
              testImplementation(compose.uiTest)
              testImplementation("junit:junit:4.13.2")
            }
            """
              .trimIndent(),
          )
        runGradle(projectDir, "composePreviewDiscover")
        val components =
          json.decodeFromString(
            ComponentRecordFile.serializer(),
            File(projectDir, "build/compose-previews/components.json").readText(),
          )
        fun label(text: String) =
          ScreenNode(idOf(components, "Text"), mapOf("text" to ScreenValue.Text(text)))
        fun button(text: String, value: Long) =
          ScreenNode(
            idOf(components, "Button"),
            slots = mapOf("content" to listOf(label(text))),
            handlers =
              mapOf("onClick" to listOf(ScreenAction.Set("page", ScreenValue.Whole(value)))),
          )
        val screen =
          ScreenDocument(
            name = "SelectedScreen",
            state = listOf(ScreenState("page", "kotlin.Int", ScreenValue.Whole(10))),
            root =
              ScreenNode(
                idOf(components, "Card"),
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        button("Show second", 20),
                        button("Show unknown", 30),
                        ScreenNode(
                          "",
                          selection =
                            ScreenSelection(
                              ScreenValue.StateRead("page", "kotlin.Int"),
                              mapOf(
                                "first" to ScreenValue.Whole(10),
                                "second" to ScreenValue.Whole(20),
                              ),
                              "fallback",
                            ),
                          slots =
                            mapOf(
                              "first" to listOf(label("First")),
                              "second" to listOf(label("Second")),
                              "fallback" to listOf(label("Unknown page")),
                            ),
                        ),
                      ),
                  ),
              ),
          )
        val result =
          ScreenGenerator.generate(
            screen,
            components,
            packageName = "generated",
            expressionPackages = setOf("androidx.compose"),
          )
        assertWithMessage(result.toString())
          .that(result)
          .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
        val generated = File(projectDir, "src/main/kotlin/generated").apply { mkdirs() }
        File(generated, "SelectedScreen.kt")
          .writeText((result as ScreenGenerator.Result.Emitted).source)
        val tests = File(projectDir, "src/test/kotlin/generated").apply { mkdirs() }
        File(tests, "SelectionInteractionTest.kt")
          .writeText(
            """
            package generated
            import androidx.compose.ui.test.*
            import androidx.compose.ui.graphics.asSkiaBitmap
            import org.junit.Test
            @OptIn(ExperimentalTestApi::class)
            class SelectionInteractionTest {
              @Test fun changesBranches() = runDesktopComposeUiTest {
                fun capture(name: String) {
                  val directory = java.io.File("build/selection-evidence").apply { mkdirs() }
                  val bitmap = onRoot().captureToImage().asSkiaBitmap()
                  val png = org.jetbrains.skia.Image.makeFromBitmap(bitmap)
                    .encodeToData(org.jetbrains.skia.EncodedImageFormat.PNG)!!
                  java.io.File(directory, name).writeBytes(png.bytes)
                }
                setContent { androidx.compose.material3.MaterialTheme { SelectedScreen() } }
                onNodeWithText("First").assertExists()
                onNodeWithText("Second").assertDoesNotExist()
                capture("first.png")
                onNodeWithText("Show second").performClick()
                waitForIdle()
                onNodeWithText("Second").assertExists()
                onNodeWithText("First").assertDoesNotExist()
                capture("second.png")
                onNodeWithText("Show unknown").performClick()
                waitForIdle()
                onNodeWithText("Unknown page").assertExists()
                onNodeWithText("Second").assertDoesNotExist()
              }
            }
            """
              .trimIndent(),
          )
        val run = runGradle(projectDir, "test", "--tests", "generated.SelectionInteractionTest")
        assertThat(run.task(":test")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        File(projectDir, "build/selection-evidence")
          .copyRecursively(File("build/selection-evidence"), overwrite = true)
        File("build/selection-evidence/SelectedScreen.kt.txt").writeText(result.source)
      }

      test("typed repetition compiles and each row callback selects its own value") {
        verifyTypedRepetition(useFunction = false)
      }

      test("reusable composables preserve row arguments modifiers and callback instances") {
        verifyTypedRepetition(useFunction = true)
      }

      test("a lazy list built through its scope's DSL compiles") {
        // A `LazyListScope.() -> Unit` slot accepts `{ Text(…) }` by type but doesn't compile; such
        // containers had no records before (compose-preview-server#394). The compile settles it.
        val projectDir = createTestProject()

        val discover = runGradle(projectDir, "composePreviewDiscover")
        assertThat(discover.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        val components =
          json.decodeFromString(
            ComponentRecordFile.serializer(),
            File(projectDir, "build/compose-previews/components.json").readText(),
          )

        // Discovery, not this test, is what says the slot is a scope DSL — and it is the signal
        // that
        // makes the container fillable at all.
        val feed = components.components.single { it.symbol.name == "Feed" }
        val content = feed.parameters.single { it.name == "content" }
        assertThat(content.composableSlot).isFalse()
        assertThat(content.scopeDslReceiver)
          .isEqualTo("androidx.compose.foundation.lazy.LazyListScope")

        val screen =
          ScreenDocument(
            name = "FeedScreen",
            root =
              ScreenNode(
                componentId = idOf(components, "Feed"),
                slots =
                  mapOf(
                    "content" to
                      listOf(
                        ScreenNode(
                          componentId = idOf(components, "Text"),
                          arguments = mapOf("text" to ScreenValue.Text("First")),
                        ),
                        ScreenNode(
                          componentId = idOf(components, "Text"),
                          arguments = mapOf("text" to ScreenValue.Text("Second")),
                        ),
                      ),
                  ),
                slotItems =
                  mapOf(
                    "content" to SlotItem("item", "androidx.compose.foundation.lazy.LazyListScope"),
                  ),
              ),
          )

        val result =
          ScreenGenerator.generate(
            screen,
            components,
            expressionPackages = setOf("androidx.compose"),
          )
        val emitted =
          assertWithMessage(
              "generation refused: %s",
              (result as? ScreenGenerator.Result.Refused)?.reasons,
            )
            .that(result)
            .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
            .let { result as ScreenGenerator.Result.Emitted }

        // One wrapper per child: two rows, not one entry holding two composables.
        assertThat(emitted.source.split("item {")).hasSize(3)
        assertThat(emitted.source).contains("""Text(text = "First")""")
        // `item` comes from the lambda's receiver, so importing it is what would break the file.
        assertThat(emitted.source).doesNotContain("import androidx.compose.foundation.lazy.item")

        val generated = File(projectDir, "src/main/kotlin/generated")
        generated.mkdirs()
        File(generated, "FeedScreen.kt").writeText(emitted.source)

        val compile = runGradle(projectDir, "compileKotlin")
        assertThat(compile.task(":compileKotlin")?.outcome)
          .isIn(listOf(TaskOutcome.SUCCESS, TaskOutcome.FROM_CACHE))
      }

      test("a lambda returning a constant compiles where the parameter takes one") {
        // `progress: () -> Float` used to be refused; the compile confirms `{ 0.4f }` is what it
        // takes.
        val projectDir = createTestProject()

        val discover = runGradle(projectDir, "composePreviewDiscover")
        assertThat(discover.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        val components =
          json.decodeFromString(
            ComponentRecordFile.serializer(),
            File(projectDir, "build/compose-previews/components.json").readText(),
          )

        // Discovery states the return type; this test reads it rather than asserting it into being.
        val gauge = components.components.single { it.symbol.name == "Gauge" }
        val progress = gauge.parameters.single { it.name == "progress" }
        assertThat(progress.typeFqn).isEqualTo("kotlin.Function0")
        assertThat(progress.lambdaReturnTypeFqn).isEqualTo("kotlin.Float")

        val screen =
          ScreenDocument(
            name = "GaugeScreen",
            root =
              ScreenNode(
                componentId = idOf(components, "Gauge"),
                arguments = mapOf("progress" to ScreenValue.Lambda(ScreenValue.Fractional32(0.4f))),
              ),
          )

        val result =
          ScreenGenerator.generate(
            screen,
            components,
            expressionPackages = setOf("androidx.compose"),
          )
        val emitted =
          assertWithMessage(
              "generation refused: %s",
              (result as? ScreenGenerator.Result.Refused)?.reasons,
            )
            .that(result)
            .isInstanceOf(ScreenGenerator.Result.Emitted::class.java)
            .let { result as ScreenGenerator.Result.Emitted }

        assertThat(emitted.source).contains("progress = { 0.4f }")

        val generated = File(projectDir, "src/main/kotlin/generated")
        generated.mkdirs()
        File(generated, "GaugeScreen.kt").writeText(emitted.source)

        val compile = runGradle(projectDir, "compileKotlin")
        assertThat(compile.task(":compileKotlin")?.outcome)
          .isIn(listOf(TaskOutcome.SUCCESS, TaskOutcome.FROM_CACHE))
      }
    }
}
