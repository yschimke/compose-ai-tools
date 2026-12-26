package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import kotlinx.serialization.json.Json
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome

val DiscoveryFunctionalTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()
      val json = Json { ignoreUnknownKeys = true }

      /**
       * @param kotlinVersion the Kotlin / Compose compiler for the fixture. Defaults to the oldest
       *   supported; tests about a bytecode shape a newer compiler emits name that version.
       */
      fun createCmpTestProject(
        kotlinVersion: String = "2.2.21",
        composeVersion: String = "1.10.3",
      ): File {
        val projectDir = tempDir.root

        // settings.gradle.kts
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
            rootProject.name = "test-project"
            """
              .trimIndent(),
          )

        // build.gradle.kts
        File(projectDir, "build.gradle.kts")
          .writeText(
            """
        @file:Suppress("DEPRECATION")
        plugins {
            kotlin("jvm") version "$kotlinVersion"
            kotlin("plugin.compose") version "$kotlinVersion"
            id("org.jetbrains.compose") version "$composeVersion"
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

        // Source file with previews
        val srcDir = File(projectDir, "src/main/kotlin/test")
        srcDir.mkdirs()
        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            @Preview
            @Composable
            fun RedBoxPreview() {
                Box(modifier = Modifier.size(100.dp).background(Color.Red)) {
                    Text("Red")
                }
            }

            @Preview
            @Composable
            fun BlueBoxPreview() {
                Box(modifier = Modifier.size(100.dp).background(Color.Blue)) {
                    Text("Blue")
                }
            }
            """
              .trimIndent(),
          )

        return projectDir
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("composePreviewDiscover finds annotated composables") {
        val projectDir = createCmpTestProject()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifestFile = File(projectDir, "build/compose-previews/previews.json")
        assertThat(manifestFile.exists()).isTrue()

        val manifest = json.decodeFromString<PreviewManifest>(manifestFile.readText())
        assertThat(manifest.previews).hasSize(2)

        val names = manifest.previews.map { it.functionName }
        assertThat(names).containsExactly("RedBoxPreview", "BlueBoxPreview")

        // Bare `@Preview` must serialize null on both axes so renderers wrap to intrinsic size.
        manifest.previews.forEach {
          assertThat(it.params.widthDp).isNull()
          assertThat(it.params.heightDp).isNull()
          assertThat(it.params.device).isNull()
          assertThat(it.params.showSystemUi).isFalse()
        }

        // At least one preview must carry `sourceFile` for the daemon's incremental discovery.
        assertThat(manifest.previews.any { !it.sourceFile.isNullOrBlank() }).isTrue()

        // …and a body line from the LineNumberTable. `RedBoxPreview` is declared first, and the
        // anchor
        // is inside its body (the `Box` line), so assert relationships rather than exact numbers.
        val red = manifest.previews.single { it.functionName == "RedBoxPreview" }
        val blue = manifest.previews.single { it.functionName == "BlueBoxPreview" }
        assertThat(red.bodyLine).isNotNull()
        assertThat(blue.bodyLine).isNotNull()
        assertThat(red.bodyLine!!).isGreaterThan(0)
        assertThat(blue.bodyLine!!).isGreaterThan(red.bodyLine!!)
        // No end line is recorded: inlined code makes it unreliable (see `PreviewInfo.bodyLine`).
      }

      test("componentLibraryPrefixes adds a library owner to component-target inference") {
        val projectDir = createCmpTestProject()
        // `BasicText` lives in `androidx.compose.foundation.text`, outside the built-in Material,
        // Wear
        // and Glimmer packages, so without the opt-in it is never a component target.
        File(projectDir, "build.gradle.kts")
          .appendText(
            """

            composePreview {
                componentLibraryPrefixes.add("androidx.compose.foundation.text.BasicTextKt")
            }
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .appendText(
            """

            @Preview
            @Composable
            fun BasicTextPreview() {
                Box(modifier = Modifier.size(100.dp)) {
                    androidx.compose.foundation.text.BasicText("Basic")
                }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val basic = manifest.previews.single { it.functionName == "BasicTextPreview" }
        assertThat(basic.componentTargets.map { it.className to it.functionName })
          .containsExactly("androidx.compose.foundation.text.BasicTextKt" to "BasicText")
        // The opt-in names one owner, not the package around it: the `Box` frame stays scaffolding.
        val red = manifest.previews.single { it.functionName == "RedBoxPreview" }
        assertThat(red.componentTargets.map { it.functionName }).containsExactly("Text")
      }

      test("a call to one overload is recorded as that overload, not the first of its name") {
        val projectDir = createCmpTestProject()
        // Material 3 has TextFieldState and String overloads of OutlinedTextField; the sticker
        // calls
        // the String one, and the record must describe that one.
        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .appendText(
            """

            @Preview
            @Composable
            fun OutlinedFieldPreview() {
                androidx.compose.material3.OutlinedTextField(value = "Text", onValueChange = {})
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val target =
          manifest.previews
            .single { it.functionName == "OutlinedFieldPreview" }
            .componentTargets
            .single()
        assertThat(target.functionName).isEqualTo("OutlinedTextField")
        assertThat(target.descriptor)
          .startsWith("(Ljava/lang/String;Lkotlin/jvm/functions/Function1;")
      }

      test(
        "a deprecated overload or factory is read from the class file and never becomes the record",
      ) {
        val projectDir = createCmpTestProject()
        File(projectDir, "build.gradle.kts")
          .appendText(
            """

            composePreview {
                componentLibraryPrefixes.add("test.lib.ChipsKt")
                componentLibraryPrefixes.add("test.lib.GaugeKt")
            }
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/lib/Chips.kt").apply {
          parentFile.mkdirs()
          writeText(
            """
            package test.lib

            import androidx.compose.runtime.Composable

            @Deprecated("Use the overload taking a label")
            @Composable
            fun Chip(text: String, enabled: Boolean = true) {}

            @Composable
            fun Chip(label: String, onClick: () -> Unit = {}, enabled: Boolean = true) {}
            """
              .trimIndent(),
          )
        }
        File(projectDir, "src/main/kotlin/test/lib/Gauge.kt").apply {
          writeText(
            """
            package test.lib

            import androidx.compose.runtime.Composable

            class GaugeState private constructor(val level: Float) {
                companion object { fun of(level: Float) = GaugeState(level) }
            }

            @Deprecated("Use GaugeState.of")
            @Composable
            fun rememberGaugeState(): GaugeState = GaugeState.of(0f)

            @Composable
            fun Gauge(state: GaugeState) {}
            """
              .trimIndent(),
          )
        }
        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .appendText(
            """

            @Suppress("DEPRECATION")
            @Preview
            @Composable
            fun ChipPreview() {
                test.lib.Chip(text = "Old")
            }

            @Suppress("DEPRECATION")
            @Preview
            @Composable
            fun GaugePreview() {
                test.lib.Gauge(state = test.lib.rememberGaugeState())
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val chip =
          manifest.previews.single { it.functionName == "ChipPreview" }.componentTargets.single()
        // The preview calls the deprecated overload, and that is what was invoked...
        assertThat(chip.deprecated).isTrue()
        // ...but every overload is carried, with the class file's deprecation on each.
        assertThat(chip.overloads.map { it.parameters.first().name to it.deprecated })
          .containsExactly("text" to true, "label" to false)

        val records =
          json.decodeFromString<ComponentRecordFile>(
            File(projectDir, "build/compose-previews/components.json").readText(),
          )
        val chipRecord = records.components.single { it.symbol.name == "Chip" }
        // The record never speaks for the deprecated form.
        assertThat(chipRecord.parameters.map { it.name })
          .containsExactly("label", "onClick", "enabled")
        assertThat(chipRecord.code?.call).isEqualTo("Chip(label = \"\")")

        // A deprecated `rememberGaugeState()` is no placeholder: the required state is not
        // writable.
        val gauge = records.components.single { it.symbol.name == "Gauge" }
        assertThat(gauge.parameters.single().noArgFactory).isNull()
        assertThat(gauge.code?.refusedReason).contains("state")
      }

      test("composePreviewDiscover records a parameter knob's literal default") {
        // Checks the knob-default reader against bytecode the real Compose compiler emits
        // (`PreviewKnobDefaultsTest` hand-assembles it), so a compiler change that moves defaults
        // turns
        // this red.
        val projectDir = createCmpTestProject()
        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            @Preview
            @Composable
            fun KnobbedPreview(
                title: String = "Shopping list",
                accentArgb: Long = 0xFF3366FF,
                itemCount: Int = 3,
                ratio: Float = 0.5f,
                enabled: Boolean = true,
                // A default that is an *expression*, not a literal: recorded as no default rather than
                // guessed at, because a viewer showing an invented value misreports the preview.
                computed: Int = itemCount + 1,
            ) {
                Box(modifier = Modifier.size((100 * ratio).dp).background(Color(accentArgb.toInt()))) {
                    Text(if (enabled) "${'$'}title ${'$'}itemCount ${'$'}computed" else "off")
                }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val knobs = manifest.previews.single { it.functionName == "KnobbedPreview" }.knobs

        assertThat(knobs.map { it.name to it.default })
          .containsExactly(
            "title" to "Shopping list",
            // An ARGB Long: the format has no Color kind.
            "accentArgb" to 0xFF3366FF.toString(),
            "itemCount" to "3",
            "ratio" to "0.5",
            // `iconst_1` for a Boolean is `true`; the declared type is the only thing that says so.
            "enabled" to "true",
            "computed" to null,
          )
          .inOrder()
      }

      test("desktop discovery names an APNG @AnimatedPreview apng and a GIF one gif") {
        // `@AnimatedPreview(format = Apng)` is named by its format on desktop; the GIF default
        // keeps
        // the existing name.
        val projectDir = createCmpTestProject()
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "AnimatedPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class AnimatedPreview(
                val durationMs: Int = 0,
                val frameIntervalMs: Int = 33,
                val showCurves: Boolean = true,
                val caption: String = "",
                val format: MotionFormat = MotionFormat.Gif,
            )

            enum class MotionFormat { Gif, Apng }
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/Motion.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.AnimatedPreview
            import ee.schimke.composeai.preview.MotionFormat

            @Preview
            @AnimatedPreview(durationMs = 300)
            @Composable
            fun GifMotionPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Gif") }
            }

            @Preview
            @AnimatedPreview(durationMs = 300, format = MotionFormat.Apng)
            @Composable
            fun ApngMotionPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Apng") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        // Desktop honours the format, so nothing is downgraded and nothing is warned about.
        assertThat(result.output).doesNotContain("asks for @AnimatedPreview(format = Apng)")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val gif =
          manifest.previews.single { it.functionName == "GifMotionPreview" }.captures.single()
        assertThat(gif.animation?.format).isEqualTo(MotionFormat.GIF)
        assertThat(gif.renderOutput).matches("renders/[^/]*GifMotionPreview[^/]*-[0-9a-f]{8}\\.gif")

        val apng =
          manifest.previews.single { it.functionName == "ApngMotionPreview" }.captures.single()
        assertThat(apng.animation?.format).isEqualTo(MotionFormat.APNG)
        assertThat(apng.renderOutput)
          .matches("renders/[^/]*ApngMotionPreview[^/]*-[0-9a-f]{8}\\.apng")
      }

      test("composePreviewDiscover expands @OverrideVariant into synthetic seeded previews") {
        val projectDir = createCmpTestProject()

        // Annotations are declared locally at their discovered FQN, so no preview-annotations
        // artifact
        // is needed. `@Repeatable` exercises the `.Container` path.
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "OverrideVariant.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class OverrideVariant(
                val name: String,
                val interaction: VariantInteraction = VariantInteraction.None,
                val interactionIndex: Int = 0,
                val booleans: Array<String> = [],
                val strings: Array<String> = [],
                val ints: Array<String> = [],
                val floats: Array<String> = [],
                val colors: Array<String> = [],
            )

            enum class VariantInteraction { None, Hovered, Focused, Pressed, Dragged }
            """
              .trimIndent(),
          )

        File(annDir, "AnimatedPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class AnimatedPreview(
                val durationMs: Int = 0,
                val frameIntervalMs: Int = 33,
                val showCurves: Boolean = true,
                val caption: String = "",
                val format: MotionFormat = MotionFormat.Gif,
            )

            enum class MotionFormat { Gif, Apng }
            """
              .trimIndent(),
          )

        File(annDir, "ScrollingPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class ScrollingPreview(
                val modes: Array<ScrollMode> = [ScrollMode.END],
                val maxScrollPx: Int = 0,
                val reduceMotion: Boolean = false,
                val axis: ScrollAxis = ScrollAxis.VERTICAL,
                val frameIntervalMs: Int = 80,
            )

            enum class ScrollMode { TOP, END, LONG, GIF }
            enum class ScrollAxis { VERTICAL, HORIZONTAL }
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Toggle.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.OverrideVariant
            import ee.schimke.composeai.preview.AnimatedPreview
            import ee.schimke.composeai.preview.ScrollMode
            import ee.schimke.composeai.preview.ScrollingPreview
            import ee.schimke.composeai.preview.VariantInteraction

            @Preview
            @OverrideVariant(name = "off", booleans = ["checked=false"])
            @OverrideVariant(name = "labelled", strings = ["label=Hi", "sub#1=Two"])
            @OverrideVariant(name = "hovered", interaction = VariantInteraction.Hovered)
            @OverrideVariant(
                name = "focused",
                interaction = VariantInteraction.Focused,
                interactionIndex = 1,
            )
            @OverrideVariant(name = "pressed", interaction = VariantInteraction.Pressed)
            @OverrideVariant(name = "dragged", interaction = VariantInteraction.Dragged)
            @Composable
            fun TogglePreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Toggle") }
            }

            @Preview
            @AnimatedPreview
            @OverrideVariant(name = "dragged", interaction = VariantInteraction.Dragged)
            @Composable
            fun AnimatedDraggedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Animated") }
            }

            @Preview
            @ScrollingPreview(modes = [ScrollMode.LONG, ScrollMode.GIF])
            @OverrideVariant(name = "dragged", interaction = VariantInteraction.Dragged)
            @Composable
            fun ProductOnlyDraggedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Scrolling") }
            }

            @Preview
            @ScrollingPreview(modes = [ScrollMode.TOP, ScrollMode.END])
            @OverrideVariant(name = "dragged", interaction = VariantInteraction.Dragged)
            @Composable
            fun MultiCaptureDraggedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Multi") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val toggles = manifest.previews.filter { it.functionName == "TogglePreview" }
        // Base preview + one synthetic seeded preview per `@OverrideVariant`.
        assertThat(toggles).hasSize(7)

        val base = toggles.single { it.overrides == null }
        assertThat(base.captures.single().renderOutput).doesNotContain("_VARIANT_")

        val off = toggles.single { it.overrides?.name == "off" }
        assertThat(off.id).endsWith("_VARIANT_off")
        assertThat(off.captures.single().renderOutput).contains("_VARIANT_off")
        assertThat(off.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(
              key = "checked",
              index = null,
              kind = OverrideSeedKind.BOOLEAN,
              raw = "false",
            ),
          )

        // Multiple typed seeds, including an indexed knob (`sub#1` → seedKey `sub[1]`).
        val labelled = toggles.single { it.overrides?.name == "labelled" }
        assertThat(labelled.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(key = "label", index = null, kind = OverrideSeedKind.STRING, raw = "Hi"),
            OverrideSeed(key = "sub", index = 1, kind = OverrideSeedKind.STRING, raw = "Two"),
          )

        val hovered = toggles.single { it.overrides?.name == "hovered" }
        assertThat(hovered.overrides!!.seeds).isEmpty()
        assertThat(hovered.overrides!!.interaction).isEqualTo(OverrideVariantInteraction.Hovered)
        assertThat(hovered.captures.single().hover).isEqualTo(HoverCapture(targetIndex = 0))
        assertThat(hovered.captures.single().focus).isNull()

        val focused = toggles.single { it.overrides?.name == "focused" }
        assertThat(focused.captures.single().focus).isEqualTo(FocusCapture(tabIndex = 1))
        assertThat(focused.captures.single().hover).isNull()

        val pressed = toggles.single { it.overrides?.name == "pressed" }
        assertThat(pressed.captures.single().focus)
          .isEqualTo(FocusCapture(tabIndex = 0, pressed = true))

        val dragged = toggles.single { it.overrides?.name == "dragged" }
        assertThat(dragged.overrides!!.interaction).isEqualTo(OverrideVariantInteraction.Dragged)
        assertThat(dragged.captures.single().drag).isEqualTo(DragCapture(targetIndex = 0))
        assertThat(dragged.captures.single().focus).isNull()

        val animatedDragged =
          manifest.previews.single {
            it.functionName == "AnimatedDraggedPreview" && it.overrides?.name == "dragged"
          }
        assertThat(animatedDragged.captures.single().animation).isNull()
        assertThat(animatedDragged.captures.single().drag).isEqualTo(DragCapture(targetIndex = 0))
        assertThat(animatedDragged.captures.single().renderOutput).contains("_VARIANT_dragged")
        assertThat(animatedDragged.captures.single().renderOutput).endsWith(".png")

        val productOnlyDragged =
          manifest.previews.single {
            it.functionName == "ProductOnlyDraggedPreview" && it.overrides?.name == "dragged"
          }
        assertThat(productOnlyDragged.captures.single().drag)
          .isEqualTo(DragCapture(targetIndex = 0))
        assertThat(productOnlyDragged.captures.single().renderOutput).contains("_VARIANT_dragged")
        assertThat(productOnlyDragged.captures.single().renderOutput).endsWith(".png")
        assertThat(productOnlyDragged.dataProducts).isEmpty()

        val multiCaptureDragged =
          manifest.previews.single {
            it.functionName == "MultiCaptureDraggedPreview" && it.overrides?.name == "dragged"
          }
        assertThat(multiCaptureDragged.captures).hasSize(1)
        assertThat(multiCaptureDragged.captures.single().drag)
          .isEqualTo(DragCapture(targetIndex = 0))
      }

      /**
       * The hoisted form: a matrix declared once on an annotation class. Asserts that hoisted
       * variants are found, that stacking two annotations is a **union** (2 + 1 = 3, not a
       * product), and that a name carried by both is emitted once.
       */
      test("composePreviewDiscover expands @OverrideVariant hoisted onto an annotation class") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "OverrideVariant.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class OverrideVariant(
                val name: String,
                val booleans: Array<String> = [],
                val strings: Array<String> = [],
                val ints: Array<String> = [],
                val floats: Array<String> = [],
                val colors: Array<String> = [],
            )
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Sized.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.OverrideVariant

            @OverrideVariant(name = "xs", strings = ["size=xs"])
            @OverrideVariant(name = "l", strings = ["size=l"])
            annotation class SizeMatrix

            @OverrideVariant(name = "square", strings = ["shape=square"])
            annotation class ShapeMatrix

            @Preview
            @SizeMatrix
            @ShapeMatrix
            @Composable
            fun SizedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Sized") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val sized = manifest.previews.filter { it.functionName == "SizedPreview" }
        // Base + three variants. Union, not product: two annotations carrying 2 and 1 cells give 3.
        assertThat(sized).hasSize(4)
        assertThat(sized.mapNotNull { it.overrides?.name }).containsExactly("xs", "l", "square")

        val xs = sized.single { it.overrides?.name == "xs" }
        assertThat(xs.id).endsWith("_VARIANT_xs")
        assertThat(xs.captures.single().renderOutput).contains("_VARIANT_xs")
        assertThat(xs.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(key = "size", index = null, kind = OverrideSeedKind.STRING, raw = "xs"),
          )

        // Reached twice (flattening and the explicit walk), still one variant.
        assertThat(sized.count { it.overrides?.name == "square" }).isEqualTo(1)
      }

      /**
       * `@PermissionPreview` (#3676): FQN-matched (declared locally), its `grants` parse into the
       * capture model on every capture of the function, and a malformed entry is dropped with a
       * warning while siblings survive. The warning matters: a silently dropped grant renders the
       * denied branch under a "granted" name.
       */
      test("composePreviewDiscover stamps @PermissionPreview grants onto every capture") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PermissionPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class PermissionPreview(val grants: Array<String> = [])
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Camera.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.PermissionPreview

            @Preview
            @Composable
            fun CameraDeniedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Denied") }
            }

            @Preview
            @PermissionPreview(
                grants = [
                    "android.permission.CAMERA=granted",
                    "android.permission.RECORD_AUDIO=DENIED",
                    "android.permission.ACCESS_FINE_LOCATION",
                ]
            )
            @Composable
            fun CameraGrantedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Granted") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // The un-annotated sibling stays clean — the annotation is per-function, not per-module.
        val denied = manifest.previews.single { it.functionName == "CameraDeniedPreview" }
        assertThat(denied.captures.single().permissions).isNull()

        val granted = manifest.previews.single { it.functionName == "CameraGrantedPreview" }
        assertThat(granted.captures).isNotEmpty()
        for (capture in granted.captures) {
          assertThat(capture.permissions)
            .isEqualTo(
              PermissionsCapture(
                grants =
                  mapOf(
                    "android.permission.CAMERA" to PermissionGrantCaptureState.GRANTED,
                    "android.permission.RECORD_AUDIO" to PermissionGrantCaptureState.DENIED,
                  ),
              ),
            )
        }

        // The third entry has no `=`, so it is dropped — loudly, naming the entry.
        assertThat(result.output).contains("@PermissionPreview")
        assertThat(result.output).contains("android.permission.ACCESS_FINE_LOCATION")
      }

      /**
       * Two hoisted matrices disagreeing about one cell: emitting both would overwrite one PNG with
       * the other.
       */
      test(
        "composePreviewDiscover keeps the first of a colliding @OverrideVariant name and warns",
      ) {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "OverrideVariant.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class OverrideVariant(
                val name: String,
                val booleans: Array<String> = [],
                val strings: Array<String> = [],
                val ints: Array<String> = [],
                val floats: Array<String> = [],
                val colors: Array<String> = [],
            )
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Clash.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.OverrideVariant

            @OverrideVariant(name = "wide", strings = ["size=xl"])
            annotation class FirstMatrix

            @OverrideVariant(name = "wide", strings = ["width=wide"])
            annotation class SecondMatrix

            @Preview
            @FirstMatrix
            @SecondMatrix
            @Composable
            fun ClashPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Clash") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        assertThat(result.output).contains("more than one @OverrideVariant named 'wide'")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val clash = manifest.previews.filter { it.functionName == "ClashPreview" }
        // Base + exactly one `wide`, seeded from the annotation that won.
        assertThat(clash).hasSize(2)
        assertThat(clash.single { it.overrides != null }.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(key = "size", index = null, kind = OverrideSeedKind.STRING, raw = "xl"),
          )
      }

      /**
       * `@PreviewAxis`: two axes multiply into their cross product minus the base cell. Asserts
       * multiplication (not union), the all-defaults cell is skipped, defaults are in props but not
       * seeds, and `namesEveryValue` names every cell.
       */
      test("composePreviewDiscover expands @PreviewAxis into the cross product") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PreviewAxis.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class PreviewAxis(
                val key: String,
                val values: Array<String>,
                val default: String = "",
                val kind: PreviewAxisKind = PreviewAxisKind.STRING,
                val slugs: Array<String> = [],
                val namesEveryValue: Boolean = false,
                val order: Int = 0,
            )

            enum class PreviewAxisKind { STRING, BOOLEAN, INT, FLOAT }
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Matrix.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.PreviewAxis

            @Preview
            @PreviewAxis(
                key = "size",
                values = ["xs", "s", "m"],
                default = "s",
                namesEveryValue = true,
                order = 1,
            )
            @PreviewAxis(key = "shape", values = ["round", "square"], order = 2)
            @Composable
            fun MatrixPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Matrix") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val matrix = manifest.previews.filter { it.functionName == "MatrixPreview" }
        // 3 sizes x 2 shapes = 6 cells, minus the all-defaults one, plus the base preview.
        assertThat(matrix).hasSize(6)
        assertThat(matrix.mapNotNull { it.overrides?.name })
          .containsExactly("xs", "xs-square", "s-square", "m", "m-square")

        // `size` names every cell (`s-square`, not `square`); `shape` only when off its default.
        val sSquare = matrix.single { it.overrides?.name == "s-square" }
        // A default value is never seeded — an unseeded knob already resolves to it…
        assertThat(sSquare.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(
              key = "shape",
              index = null,
              kind = OverrideSeedKind.STRING,
              raw = "square",
            ),
          )
        // …but it IS part of what the cell is, so it rides on the props.
        assertThat(sSquare.overrides!!.props.map { it.key to it.value })
          .containsExactly("size" to "s", "shape" to "square")

        val xsSquare = matrix.single { it.overrides?.name == "xs-square" }
        assertThat(xsSquare.overrides!!.seeds).hasSize(2)
        assertThat(xsSquare.overrides!!.props.map { it.key to it.value })
          .containsExactly("size" to "xs", "shape" to "square")

        // The base render is untouched: no seeds, no props, no `_VARIANT_` tag.
        val base = matrix.single { it.overrides == null }
        assertThat(base.captures.single().renderOutput).doesNotContain("_VARIANT_")
      }

      /**
       * Axes hoisted onto an annotation class multiply with a function's own — the composable case.
       */
      test("composePreviewDiscover multiplies hoisted @PreviewAxis with a direct one") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PreviewAxis.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class PreviewAxis(
                val key: String,
                val values: Array<String>,
                val default: String = "",
                val kind: PreviewAxisKind = PreviewAxisKind.STRING,
                val slugs: Array<String> = [],
                val namesEveryValue: Boolean = false,
                val order: Int = 0,
            )

            enum class PreviewAxisKind { STRING, BOOLEAN, INT, FLOAT }
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Hoisted.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.PreviewAxis
            import ee.schimke.composeai.preview.PreviewAxisKind

            @PreviewAxis(key = "shape", values = ["round", "square"], order = 1)
            annotation class ShapeAxis

            @Preview
            @ShapeAxis
            @PreviewAxis(
                key = "selected",
                values = ["true", "false"],
                default = "true",
                kind = PreviewAxisKind.BOOLEAN,
                slugs = ["on", "off"],
                order = 2,
            )
            @Composable
            fun HoistedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Hoisted") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val hoisted = manifest.previews.filter { it.functionName == "HoistedPreview" }
        // 2 shapes x 2 selected = 4 cells, minus the all-defaults one, plus the base: hoisted and
        // direct axes multiply.
        assertThat(hoisted).hasSize(4)
        assertThat(hoisted.mapNotNull { it.overrides?.name })
          .containsExactly("square", "off", "square-off")

        // `slugs` only renames; the seed keeps the BOOLEAN value.
        val off = hoisted.single { it.overrides?.name == "off" }
        assertThat(off.overrides!!.seeds)
          .containsExactly(
            OverrideSeed(
              key = "selected",
              index = null,
              kind = OverrideSeedKind.BOOLEAN,
              raw = "false",
            ),
          )
        assertThat(off.overrides!!.props.map { it.key to it.value })
          .containsExactly("shape" to "round", "selected" to "false")
      }

      /**
       * Three axis cases in one run:
       * - `Untyped` — a BOOLEAN axis with non-boolean values, which would bake duplicates of the
       *   base under false props.
       * - `Colliding` — two axes sharing a value name, racing for one output file.
       * - `Hoisted` — the documented flow, reached twice by design, which must NOT warn.
       */
      test("composePreviewDiscover rejects unusable @PreviewAxis declarations and warns") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PreviewAxis.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Repeatable
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class PreviewAxis(
                val key: String,
                val values: Array<String>,
                val default: String = "",
                val kind: PreviewAxisKind = PreviewAxisKind.STRING,
                val slugs: Array<String> = [],
                val namesEveryValue: Boolean = false,
                val order: Int = 0,
            )

            enum class PreviewAxisKind { STRING, BOOLEAN, INT, FLOAT }
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Bad.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp
            import ee.schimke.composeai.preview.PreviewAxis
            import ee.schimke.composeai.preview.PreviewAxisKind

            @Preview
            @PreviewAxis(
                key = "selected",
                values = ["on", "off"],
                kind = PreviewAxisKind.BOOLEAN,
            )
            @Composable
            fun UntypedPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Untyped") }
            }

            @Preview
            @PreviewAxis(key = "a", values = ["p", "q"], order = 1)
            @PreviewAxis(key = "b", values = ["p", "q"], order = 2)
            @Composable
            fun CollidingPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Colliding") }
            }

            @PreviewAxis(key = "shape", values = ["round", "square"])
            annotation class ShapeOnly

            @Preview
            @ShapeOnly
            @Composable
            fun HoistedOkPreview() {
                Box(modifier = Modifier.size(50.dp)) { Text("Hoisted") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // The BOOLEAN axis is ignored outright, so the function keeps only its base preview —
        // rather
        // than gaining a cell that bakes identically to it under a props claim.
        assertThat(result.output).contains("are not valid BOOLEAN literals")
        assertThat(manifest.previews.filter { it.functionName == "UntypedPreview" }).hasSize(1)

        // `a=q,b=p` and `a=p,b=q` both name themselves `q`; the second is dropped, `q-q` survives.
        assertThat(result.output).contains("collide on the name(s) q")
        val colliding = manifest.previews.filter { it.functionName == "CollidingPreview" }
        assertThat(colliding.mapNotNull { it.overrides?.name }).containsExactly("q", "q-q")

        // …and the correct hoisted case is silent about duplicates while still producing its cell.
        assertThat(result.output)
          .doesNotContain("declares @PreviewAxis(key = \"shape\") more than once")
        val hoisted = manifest.previews.filter { it.functionName == "HoistedOkPreview" }
        assertThat(hoisted.mapNotNull { it.overrides?.name }).containsExactly("square")
      }

      test("composePreviewDiscover aggregates @ColorCatalog tokens into catalog sheets") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "ColorCatalog.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class ColorCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Tokens.kt")
          .writeText(
            """
            package test

            import androidx.compose.ui.graphics.Color
            import ee.schimke.composeai.preview.ColorCatalog

            @ColorCatalog(group = "Brand") val Coral: Color = Color(0xFFFF6F61)
            @ColorCatalog(name = "Brand Gold", group = "Brand") val Gold: Color = Color(0xFFFFD700)
            @ColorCatalog(group = "Semantic") val Danger: Color = Color(0xFFC62828)
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val catalogs = manifest.previews.filter { it.params.kind == PreviewKind.CATALOG }

        // Two groups (Brand, Semantic) → two group sheets, plus a module-wide aggregate.
        assertThat(catalogs.map { it.id })
          .containsExactly("colorcatalog__Brand", "colorcatalog__Semantic", "colorcatalog__all")

        val brand = catalogs.first { it.id == "colorcatalog__Brand" }
        // `name` defaults to the property name (`Coral`); the explicit "Brand Gold" overrides it.
        assertThat(brand.params.catalogTokens.map { it.label })
          .containsExactly("Coral", "Brand Gold")
        assertThat(brand.params.catalogTokens.map { it.member }).containsExactly("Coral", "Gold")
        // Coordinates point at the file's synthetic `TokensKt` class for render-time reflection.
        assertThat(brand.params.catalogTokens.first().className).endsWith("TokensKt")

        // The module aggregate carries every token across both groups.
        assertThat(catalogs.first { it.id == "colorcatalog__all" }.params.catalogTokens).hasSize(3)
        // Colour tokens are tagged COLOR so the renderer picks the swatch layout.
        assertThat(brand.params.catalogTokens.map { it.tokenKind })
          .containsExactly(CatalogTokenKind.COLOR, CatalogTokenKind.COLOR)
      }

      test(
        "composePreviewDiscover attaches @CatalogComponent and @CatalogVariant identity to previews",
      ) {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "CatalogInventory.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class CatalogComponent(
              val id: String = "",
              val group: String = "",
              val caption: String = "",
              val reference: String = "",
              val parallel: String = "",
              val perBreakpoint: Boolean = false,
              val referenceSet: String = "",
              val noReference: String = "",
              val referenceContentsOnly: Boolean = true,
              val related: Array<String> = [],
            )

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class CatalogVariant(
              val of: String,
              val state: String = "",
              val caption: String = "",
              val props: Array<String> = [],
              val parallel: String = "",
              val reference: String = "",
              val referenceSet: String = "",
              val noReference: String = "",
              val referenceContentsOnly: Boolean = true,
            )

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FILE)
            annotation class CatalogGroup(val name: String, val section: String = "")
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/Catalog.kt")
          .writeText(
            """
            @file:CatalogGroup("Buttons", section = "Components")

            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview
            import ee.schimke.composeai.preview.CatalogComponent
            import ee.schimke.composeai.preview.CatalogGroup
            import ee.schimke.composeai.preview.CatalogVariant

            // Explicit slashed id + caption; group + section come from the file `@CatalogGroup`.
            @CatalogComponent(
              id = "Button/Filled",
              caption = "Highest emphasis; the primary action.",
              reference = "figma:AbCdEf/10:5",
              referenceSet = "figma:AbCdEf/10:1",
              referenceContentsOnly = false,
              parallel = "FilledButton",
              related = ["m3-samples==Samples", "wear-m3-catalog=Button/Filled"],
            )
            @Preview @Composable fun FilledButton() {}

            // A variant folded under the parent, tagged by state + a content-axis prop.
            @CatalogVariant(
              of = "Button/Filled",
              state = "pressed",
              props = ["content=icon+label"],
              caption = "Held press -> pressed state layer.",
            )
            @Preview @Composable fun FilledButtonPressed() {}

            // A variant with kit correspondence of its own. It is compared in its own right rather
            // than through its parent, so the pairing and the stated absence travel with the variant.
            @CatalogVariant(
              of = "Button/Filled",
              props = ["content=icon-only"],
              parallel = "CompactButton",
              noReference = "the kit exports no Text=No cell for this set",
              referenceContentsOnly = false,
            )
            @Preview @Composable fun FilledButtonIconOnly() {}

            // No arguments: id defaults to the function name, group to the file `@CatalogGroup`.
            @CatalogComponent
            @Preview @Composable fun PlainSticker() {}

            // Breakpoints: the export fans this into one component per breakpoint the function
            // rendered at. WHICH breakpoints is decided by the renders, not restated here.
            @CatalogComponent(id = "Layout/List", perBreakpoint = true)
            @Preview @Composable fun ListLayout() {}

            // No reference, but for a stated reason — which is not the same as nobody having looked.
            @CatalogComponent(
              id = "Button/Retired",
              noReference = "the kit files this under Deprecated and publishes no replacement",
            )
            @Preview @Composable fun RetiredButton() {}

            // No catalog annotation at all: stays out of the inventory (catalog == null).
            @Preview @Composable fun NotACatalogPreview() {}

            // A *member* preview: its `classInfo` is this object, not the file facade that carries
            // `@file:CatalogGroup`, so it must still resolve the file group by source file.
            object MemberStickers {
              @CatalogComponent
              @Preview @Composable fun MemberSticker() {}
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byFn = manifest.previews.associateBy { it.functionName }

        // Explicit component: slashed id + caption from the annotation, group/section from the
        // file.
        val filled = byFn.getValue("FilledButton").catalog
        assertThat(filled).isNotNull()
        assertThat(filled!!.role).isEqualTo(CatalogRole.COMPONENT)
        assertThat(filled.componentId).isEqualTo("Button/Filled")
        assertThat(filled.group).isEqualTo("Buttons")
        assertThat(filled.section).isEqualTo("Components")
        assertThat(filled.caption).isEqualTo("Highest emphasis; the primary action.")
        assertThat(filled.parallel).isEqualTo("FilledButton")
        // The two kit handles travel side by side: `reference` is the one node a parity run diffs
        // against, `referenceSet` the family a screen's sibling variant matches through.
        assertThat(filled.reference).isEqualTo("figma:AbCdEf/10:5")
        assertThat(filled.referenceSet).isEqualTo("figma:AbCdEf/10:1")
        assertThat(filled.referenceContentsOnly).isFalse()
        // Carried verbatim (the export parses them); a list because a component can have several
        // neighbours.
        assertThat(filled.related)
          .containsExactly("m3-samples==Samples", "wear-m3-catalog=Button/Filled")

        // Variant: parent id on componentId, state + parsed `key=value` prop, own caption.
        val pressed = byFn.getValue("FilledButtonPressed").catalog
        assertThat(pressed).isNotNull()
        assertThat(pressed!!.role).isEqualTo(CatalogRole.VARIANT)
        assertThat(pressed.componentId).isEqualTo("Button/Filled")
        assertThat(pressed.state).isEqualTo("pressed")
        assertThat(pressed.props).containsExactly(CatalogVariantProp("content", "icon+label"))
        // A variant that declares none stays silent, exactly like a component that declares none.
        assertThat(pressed.parallel).isNull()
        assertThat(pressed.reference).isNull()
        assertThat(pressed.noReference).isNull()
        assertThat(pressed.referenceContentsOnly).isTrue()

        // A component that declares no `related` records an empty list, never null -- the same
        // thing
        // an older `preview-annotations` with no such attribute produces.
        assertThat(byFn.getValue("PlainSticker").catalog!!.related).isEmpty()

        // Variant kit correspondence comes from the variant annotation, not the parent.
        val iconOnly = byFn.getValue("FilledButtonIconOnly").catalog
        assertThat(iconOnly).isNotNull()
        assertThat(iconOnly!!.role).isEqualTo(CatalogRole.VARIANT)
        assertThat(iconOnly.componentId).isEqualTo("Button/Filled")
        assertThat(iconOnly.parallel).isEqualTo("CompactButton")
        assertThat(iconOnly.noReference).isEqualTo("the kit exports no Text=No cell for this set")
        assertThat(iconOnly.referenceContentsOnly).isFalse()
        // The parent's own `parallel` is untouched by the variant declaring one.
        assertThat(filled.parallel).isEqualTo("FilledButton")

        // Defaulted component: id falls back to the function name, group to the file default.
        val plain = byFn.getValue("PlainSticker").catalog
        assertThat(plain).isNotNull()
        assertThat(plain!!.componentId).isEqualTo("PlainSticker")
        assertThat(plain.group).isEqualTo("Buttons")
        assertThat(plain.caption).isNull()
        assertThat(plain.parallel).isNull()
        assertThat(plain.reference).isNull()
        assertThat(plain.referenceSet).isNull()
        assertThat(plain.referenceContentsOnly).isTrue()
        // Said nothing either way, so `noReference` is silent too. This is the "nobody has looked
        // yet"
        // case the stated-absence assertion below has to stay distinguishable from.
        assertThat(plain.noReference).isNull()

        // A stated absence: still no reference, but the reason travels with the component, so a
        // consumer can tell a finding about the kit apart from an unfilled gap.
        val retired = byFn.getValue("RetiredButton").catalog
        assertThat(retired).isNotNull()
        assertThat(retired!!.reference).isNull()
        assertThat(retired.noReference)
          .isEqualTo("the kit files this under Deprecated and publishes no replacement")

        // The flag only; the export resolves the actual breakpoints from the renders.
        val list = byFn.getValue("ListLayout").catalog
        assertThat(list).isNotNull()
        assertThat(list!!.perBreakpoint).isTrue()

        // An un-argumented component keeps the folded default.
        assertThat(plain.perBreakpoint).isFalse()

        // A preview with no catalog annotation stays out of the inventory.
        assertThat(byFn.getValue("NotACatalogPreview").catalog).isNull()

        // A member-function preview still inherits the file `@CatalogGroup`, resolved by source
        // file
        // (its classInfo is the enclosing object, not the file facade the annotation lands on).
        val member = byFn.getValue("MemberSticker").catalog
        assertThat(member).isNotNull()
        assertThat(member!!.componentId).isEqualTo("MemberSticker")
        assertThat(member.group).isEqualTo("Buttons")
        assertThat(member.section).isEqualTo("Components")
      }

      test("composePreviewDiscover aggregates @TypographyCatalog tokens into type-style sheets") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "TypographyCatalog.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class TypographyCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/TypeTokens.kt")
          .writeText(
            """
            package test

            import androidx.compose.ui.text.TextStyle
            import androidx.compose.ui.unit.sp
            import ee.schimke.composeai.preview.TypographyCatalog

            @TypographyCatalog(group = "Display") val DisplayLarge: TextStyle = TextStyle(fontSize = 57.sp)
            @TypographyCatalog(name = "Body Large", group = "Body") val BodyL: TextStyle = TextStyle(fontSize = 16.sp)
            @TypographyCatalog(group = "Body") val Caption: TextStyle = TextStyle(fontSize = 11.sp)
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val catalogs = manifest.previews.filter { it.params.kind == PreviewKind.CATALOG }

        // Two groups (Display, Body) → two group sheets, plus a module-wide aggregate — namespaced
        // under `typographycatalog__` so they never collide with `@ColorCatalog` sheets.
        assertThat(catalogs.map { it.id })
          .containsExactly(
            "typographycatalog__Display",
            "typographycatalog__Body",
            "typographycatalog__all",
          )

        val body = catalogs.first { it.id == "typographycatalog__Body" }
        // `name` defaults to the property name (`Caption`); the explicit "Body Large" overrides it.
        assertThat(body.params.catalogTokens.map { it.label })
          .containsExactly("Body Large", "Caption")
        assertThat(body.params.catalogTokens.map { it.member }).containsExactly("BodyL", "Caption")
        // Type tokens are tagged TEXT_STYLE so the renderer picks the specimen layout, not a
        // swatch.
        assertThat(body.params.catalogTokens.map { it.tokenKind })
          .containsExactly(CatalogTokenKind.TEXT_STYLE, CatalogTokenKind.TEXT_STYLE)

        assertThat(catalogs.first { it.id == "typographycatalog__all" }.params.catalogTokens)
          .hasSize(3)
      }

      test(
        "composePreviewDiscover aggregates @ShapeCatalog and whole-object catalogs by field type",
      ) {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "Catalogs.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class ShapeCatalog(val name: String = "", val group: String = "")

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class ColorCatalog(val name: String = "", val group: String = "")

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class TypographyCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/ThemeTokens.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.shape.RoundedCornerShape
            import androidx.compose.material3.ColorScheme
            import androidx.compose.material3.Shapes
            import androidx.compose.material3.Typography
            import androidx.compose.material3.lightColorScheme
            import androidx.compose.ui.graphics.Shape
            import ee.schimke.composeai.preview.ColorCatalog
            import ee.schimke.composeai.preview.ShapeCatalog
            import ee.schimke.composeai.preview.TypographyCatalog

            // Single-token Shape vs whole Shapes — dispatched by field type.
            @ShapeCatalog(group = "Shape") val Pill: Shape = RoundedCornerShape(50)
            @ShapeCatalog(name = "Scale", group = "Shape") val BrandShapes: Shapes = Shapes()

            // Whole-object ColorScheme / Typography under the colour / type annotations.
            @ColorCatalog(name = "Scheme", group = "Palette") val BrandScheme: ColorScheme = lightColorScheme()
            @TypographyCatalog(name = "Scale", group = "Type") val BrandType: Typography = Typography()
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byId = manifest.previews.associateBy { it.id }

        // `@ShapeCatalog` sheet namespaced under `shapecatalog__`, carrying a single-Shape token
        // and a
        // whole-Shapes token tagged with distinct kinds.
        val shapeSheet = byId.getValue("shapecatalog__Shape")
        assertThat(shapeSheet.params.kind).isEqualTo(PreviewKind.CATALOG)
        assertThat(shapeSheet.params.catalogTokens.map { it.tokenKind })
          .containsExactly(CatalogTokenKind.SHAPE, CatalogTokenKind.SHAPES)

        // A `@ColorCatalog` on a whole `ColorScheme` is tagged COLOR_SCHEME (not COLOR).
        assertThat(byId.getValue("colorcatalog__Palette").params.catalogTokens.single().tokenKind)
          .isEqualTo(CatalogTokenKind.COLOR_SCHEME)
        // A `@TypographyCatalog` on a whole `Typography` is tagged TYPOGRAPHY (not TEXT_STYLE).
        assertThat(byId.getValue("typographycatalog__Type").params.catalogTokens.single().tokenKind)
          .isEqualTo(CatalogTokenKind.TYPOGRAPHY)
      }

      test("composePreviewDiscover recognises Remote Material whole-object catalogs") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "Catalogs.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class ColorCatalog(val name: String = "", val group: String = "")

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class TypographyCatalog(val name: String = "", val group: String = "")

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FIELD)
            annotation class ShapeCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )

        val remoteDir =
          File(projectDir, "src/main/kotlin/androidx/wear/compose/remote/material3").apply {
            mkdirs()
          }
        File(remoteDir, "RemoteThemeObjects.kt")
          .writeText(
            """
            package androidx.wear.compose.remote.material3

            class RemoteColorScheme
            class RemoteTypography
            class RemoteShapes
            """
              .trimIndent(),
          )

        File(projectDir, "src/main/kotlin/test/RemoteThemeTokens.kt")
          .writeText(
            """
            package test

            import androidx.wear.compose.remote.material3.RemoteColorScheme
            import androidx.wear.compose.remote.material3.RemoteShapes
            import androidx.wear.compose.remote.material3.RemoteTypography
            import ee.schimke.composeai.preview.ColorCatalog
            import ee.schimke.composeai.preview.ShapeCatalog
            import ee.schimke.composeai.preview.TypographyCatalog

            @ColorCatalog(group = "Remote") val Colors = RemoteColorScheme()
            @TypographyCatalog(group = "Remote") val Type = RemoteTypography()
            @ShapeCatalog(group = "Remote") val Shapes = RemoteShapes()
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byId = manifest.previews.associateBy { it.id }
        assertThat(byId.getValue("colorcatalog__Remote").params.catalogTokens.single().tokenKind)
          .isEqualTo(CatalogTokenKind.COLOR_SCHEME)
        assertThat(
            byId.getValue("typographycatalog__Remote").params.catalogTokens.single().tokenKind,
          )
          .isEqualTo(CatalogTokenKind.TYPOGRAPHY)
        assertThat(byId.getValue("shapecatalog__Remote").params.catalogTokens.single().tokenKind)
          .isEqualTo(CatalogTokenKind.SHAPES)
      }

      test("composePreviewDiscover emits a theme catalog sheet per @ThemeCatalog provider") {
        val projectDir = createCmpTestProject()

        // Declared locally; discovery reads only the class annotation, so a bare annotated class
        // suffices.
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "ThemeCatalog.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.CLASS)
            annotation class ThemeCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/Themes.kt")
          .writeText(
            """
            package test

            import ee.schimke.composeai.preview.ThemeCatalog

            @ThemeCatalog(name = "Brand Light") class BrandLightTheme
            @ThemeCatalog(name = "Brand Dark") class BrandDarkTheme
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val themes = manifest.previews.filter { it.params.kind == PreviewKind.THEME_CATALOG }

        // One sheet per provider, keyed `themecatalog__<sanitized name>`.
        assertThat(themes.map { it.id })
          .containsExactly("themecatalog__Brand_Light", "themecatalog__Brand_Dark")
        // The provider FQN travels on `wrapperClassName` — that's what the renderer resolves +
        // invokes.
        val light = themes.first { it.id == "themecatalog__Brand_Light" }
        assertThat(light.params.wrapperClassName).isEqualTo("test.BrandLightTheme")
        // `params.name` is the clean theme name (the renderer keys the per-theme token sidecar by
        // it);
        // the " theme" display label lives on `functionName`.
        assertThat(light.params.name).isEqualTo("Brand Light")
        assertThat(light.functionName).isEqualTo("Brand Light theme")
        // CMP/desktop can't render catalog sheets, so the capture is optional.
        assertThat(light.captures.single().optional).isTrue()
        // A theme sheet's subject is its theme, so it's fixed by construction.
        assertThat(themes.map { it.fixedTheme }).containsExactly(true, true)
      }

      test("composePreviewDiscover marks an @FixedTheme preview as theme-fixed") {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "FixedTheme.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class FixedTheme
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/Specimens.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview
            import ee.schimke.composeai.preview.FixedTheme

            // A specimen with no catalog section to speak for it — the annotation is the only signal.
            @FixedTheme
            @Preview @Composable fun BrandLightSpecimen() {}

            // Its ordinary neighbour keeps re-rendering under a theme override.
            @Preview @Composable fun ContactRow() {}
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byFn = manifest.previews.associateBy { it.functionName }
        assertThat(byFn.getValue("BrandLightSpecimen").fixedTheme).isTrue()
        assertThat(byFn.getValue("ContactRow").fixedTheme).isFalse()
      }

      test("composePreviewDiscover carries PreviewHelper a11y opt out") {
        val projectDir = createCmpTestProject()
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PreviewHelper.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class PreviewHelper(val includeInA11y: Boolean = true)
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/Helpers.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview
            import ee.schimke.composeai.preview.PreviewHelper

            @PreviewHelper(includeInA11y = false)
            @Preview @Composable fun ColorSchemeSpecimenPreview() {}

            @Preview @Composable fun ContactRow() {}
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byFn = manifest.previews.associateBy { it.functionName }
        assertThat(byFn.getValue("ColorSchemeSpecimenPreview").includeInA11y).isFalse()
        assertThat(byFn.getValue("ContactRow").includeInA11y).isTrue()
      }

      test(
        "composePreviewDiscover warns when a preview installs a theme under declared theme catalogs",
      ) {
        val projectDir = createCmpTestProject()

        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "ThemeCatalog.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.CLASS)
            annotation class ThemeCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )
        // Two declared themes give the module a theme axis. `AppTheme` installs the real
        // `MaterialTheme` with defaulted params, so the compiler emits the `MaterialTheme$default`
        // bridge the detector must match.
        File(projectDir, "src/main/kotlin/test/Themes.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.MaterialTheme
            import androidx.compose.runtime.Composable
            import ee.schimke.composeai.preview.ThemeCatalog

            @ThemeCatalog(name = "Brand Light") class BrandLightTheme
            @ThemeCatalog(name = "Brand Dark") class BrandDarkTheme

            @Composable
            fun AppTheme(content: @Composable () -> Unit) {
                MaterialTheme(content = content)
            }
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/ShadowingPreviews.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Preview
            @Composable
            fun ShadowedPreview() {
                AppTheme { Text("shadowed") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        // Names the preview and the hop through the app wrapper, so the fix is obvious from the
        // log.
        assertThat(result.output).contains("install a theme in their own body")
        assertThat(result.output).contains("test.ShadowingPreviewsKt.ShadowedPreview")
        assertThat(result.output).contains("AppTheme")
        // Advisory only — discovery still succeeds and the preview is still published.
        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews.map { it.functionName }).contains("ShadowedPreview")
      }

      test(
        "composePreviewDiscover stays quiet about body themes when no theme catalog is declared",
      ) {
        val projectDir = createCmpTestProject()

        // Same body-installed theme, but nothing declares a theme catalog — there is no theme axis
        // to
        // shadow, so this is just an ordinary app preview and must not be warned about.
        File(projectDir, "src/main/kotlin/test/Themes.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.MaterialTheme
            import androidx.compose.runtime.Composable

            @Composable
            fun AppTheme(content: @Composable () -> Unit) {
                MaterialTheme(content = content)
            }
            """
              .trimIndent(),
          )
        File(projectDir, "src/main/kotlin/test/ShadowingPreviews.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Preview
            @Composable
            fun ThemedPreview() {
                AppTheme { Text("fine") }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        assertThat(result.output).doesNotContain("install a theme in their own body")
      }

      test("composePreviewDiscover routes @WearThemeCatalog to its own kind and id namespace") {
        val projectDir = createCmpTestProject()

        // Both annotations declared locally (FQN match, no external artifact) so one project
        // exercises
        // the platform split.
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "ThemeCatalogs.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.CLASS)
            annotation class ThemeCatalog(val name: String = "", val group: String = "")

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.CLASS)
            annotation class WearThemeCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )
        // Same display name on both platforms: the id namespace must keep them apart.
        File(projectDir, "src/main/kotlin/test/Themes.kt")
          .writeText(
            """
            package test

            import ee.schimke.composeai.preview.ThemeCatalog
            import ee.schimke.composeai.preview.WearThemeCatalog

            @ThemeCatalog(name = "Brand", group = "B") class BrandPhoneTheme
            @WearThemeCatalog(name = "Brand", group = "B") class BrandWearTheme
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val byId = manifest.previews.associateBy { it.id }

        // Same name, distinct ids — the platform prefix, not the FQN disambiguator, separates them.
        val phone = byId.getValue("themecatalog__Brand")
        val wear = byId.getValue("wearthemecatalog__Brand")
        assertThat(phone.params.kind).isEqualTo(PreviewKind.THEME_CATALOG)
        assertThat(wear.params.kind).isEqualTo(PreviewKind.WEAR_THEME_CATALOG)
        // Each still points at its own provider — that's what the renderer resolves and wraps.
        assertThat(phone.params.wrapperClassName).isEqualTo("test.BrandPhoneTheme")
        assertThat(wear.params.wrapperClassName).isEqualTo("test.BrandWearTheme")
        // Everything else about the Wear entry matches the mobile shape
        // (name/label/group/optional), so
        // downstream consumers need no per-platform special-casing beyond the kind.
        assertThat(wear.params.name).isEqualTo("Brand")
        assertThat(wear.params.group).isEqualTo("B")
        assertThat(wear.functionName).isEqualTo("Brand theme")
        assertThat(wear.captures.single().optional).isTrue()
      }

      test(
        "composePreviewDiscover disambiguates theme catalog ids when two providers share a name",
      ) {
        val projectDir = createCmpTestProject()
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "ThemeCatalog.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.CLASS)
            annotation class ThemeCatalog(val name: String = "", val group: String = "")
            """
              .trimIndent(),
          )
        // Same display name in different groups; without FQN disambiguation both map to
        // `themecatalog__Light`.
        File(projectDir, "src/main/kotlin/test/Themes.kt")
          .writeText(
            """
            package test

            import ee.schimke.composeai.preview.ThemeCatalog

            @ThemeCatalog(name = "Light", group = "BrandA") class BrandALight
            @ThemeCatalog(name = "Light", group = "BrandB") class BrandBLight
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val themes = manifest.previews.filter { it.params.kind == PreviewKind.THEME_CATALOG }

        // Distinct ids (FQN-suffixed) → distinct render outputs, so neither sheet clobbers the
        // other.
        assertThat(themes.map { it.id })
          .containsExactly(
            "themecatalog__Light__test.BrandALight",
            "themecatalog__Light__test.BrandBLight",
          )
        assertThat(themes.map { it.captures.single().renderOutput }.toSet()).hasSize(2)
      }

      test("composePreviewDiscover is UP-TO-DATE on second run") {
        val projectDir = createCmpTestProject()

        // First run
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        // Second run — should be UP-TO-DATE
        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome)
          .isEqualTo(TaskOutcome.UP_TO_DATE)
      }

      test("composePreviewDiscover resolves multi-preview meta-annotations") {
        val projectDir = createCmpTestProject()

        // Define a custom meta-annotation that itself carries @Preview,
        // mirroring the @WearPreviewDevices / @PreviewParameterProvider pattern.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.material3.Text
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          // Custom multi-preview annotation — applies two @Preview variants
          @Preview(name = "Light", backgroundColor = 0xFFFFFFFF, showBackground = true)
          @Preview(name = "Dark", backgroundColor = 0xFF000000, showBackground = true)
          annotation class LightAndDark

          @LightAndDark
          @Composable
          fun ThemedBoxPreview() {
              Box(modifier = Modifier.size(100.dp).background(Color.Red)) {
                  Text("Red")
              }
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // @LightAndDark expands to two previews on the one function
        assertThat(manifest.previews).hasSize(2)
        assertThat(manifest.previews.map { it.functionName })
          .containsExactly("ThemedBoxPreview", "ThemedBoxPreview")
        val labels = manifest.previews.map { it.params.name }
        assertThat(labels).containsExactly("Light", "Dark")
      }

      test("composePreviewDiscover resolves nested meta-annotations") {
        val projectDir = createCmpTestProject()

        // Two levels of meta-annotation: @Outer → @Inner → @Preview
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Preview(name = "Inner")
          annotation class InnerPreview

          @InnerPreview
          annotation class OuterPreview

          @OuterPreview
          @Composable
          fun NestedPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews).hasSize(1)
        assertThat(manifest.previews[0].functionName).isEqualTo("NestedPreview")
        assertThat(manifest.previews[0].params.name).isEqualTo("Inner")
      }

      test("composePreviewDiscover handles cycles in meta-annotations without hanging") {
        val projectDir = createCmpTestProject()

        // A → B → A cycle. Neither carries @Preview directly.
        // Expected: no previews, no infinite loop / stack overflow.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @AnnotB
          annotation class AnnotA

          @AnnotA
          annotation class AnnotB

          @AnnotA
          @Composable
          fun CyclicPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews).isEmpty()
      }

      test("composePreviewDiscover hoists PreviewWrapperClass from a multi-preview annotation") {
        val projectDir = createCmpTestProject()

        // Our @PreviewWrapperClass stubbed at its real FQN, like the androidx @PreviewWrapper test
        // below.
        val annDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        annDir.mkdirs()
        File(annDir, "PreviewWrapperClass.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class PreviewWrapperClass(val wrapperClassName: String)
            """
              .trimIndent(),
          )

        // A multi-preview annotation that carries the wrapper once — no @PreviewWrapper on the
        // function. Discovery must hoist `wrapperClassName` onto every expansion.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp
          import ee.schimke.composeai.preview.PreviewWrapperClass

          @Preview(name = "Light", backgroundColor = 0xFFFFFFFF, showBackground = true)
          @Preview(name = "Dark", backgroundColor = 0xFF000000, showBackground = true)
          @PreviewWrapperClass("test.FontWrapper")
          annotation class FontPreview

          @FontPreview
          @Composable
          fun HoistedPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          // A wrapper declared directly on the function wins over the one hoisted from @FontPreview.
          @FontPreview
          @PreviewWrapperClass("test.OverrideWrapper")
          @Composable
          fun OverriddenPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }

          @Preview
          @Composable
          fun PlainPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        val hoisted = manifest.previews.filter { it.functionName == "HoistedPreview" }
        assertThat(hoisted).hasSize(2)
        // The wrapper declared once on @FontPreview lands on every expansion.
        assertThat(hoisted.map { it.params.wrapperClassName })
          .containsExactly("test.FontWrapper", "test.FontWrapper")

        // A direct @PreviewWrapperClass on the function overrides the hoisted one on every
        // expansion.
        val overridden = manifest.previews.filter { it.functionName == "OverriddenPreview" }
        assertThat(overridden).hasSize(2)
        assertThat(overridden.map { it.params.wrapperClassName })
          .containsExactly("test.OverrideWrapper", "test.OverrideWrapper")

        // A plain preview elsewhere in the module is unaffected.
        val plain = manifest.previews.single { it.functionName == "PlainPreview" }
        assertThat(plain.params.wrapperClassName).isNull()
      }

      test("composePreviewDiscover captures PreviewWrapper provider FQN") {
        val projectDir = createCmpTestProject()

        // @PreviewWrapper / PreviewWrapperProvider stubbed at the androidx FQN (absent from this
        // CMP
        //   version); the real types are source-compatible.
        val previewFqnDir = File(projectDir, "src/main/kotlin/androidx/compose/ui/tooling/preview")
        previewFqnDir.mkdirs()
        File(previewFqnDir, "PreviewWrapper.kt")
          .writeText(
            """
            package androidx.compose.ui.tooling.preview

            import androidx.compose.runtime.Composable
            import kotlin.reflect.KClass

            interface PreviewWrapperProvider {
                @Composable fun Wrap(content: @Composable () -> Unit)
            }

            @MustBeDocumented
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class PreviewWrapper(val wrapper: KClass<out PreviewWrapperProvider>)
            """
              .trimIndent(),
          )

        // A direct @Preview plus a multi-preview annotation on one function: the wrapper must reach
        // every preview.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.material3.Text
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.tooling.preview.PreviewWrapper
          import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
          import androidx.compose.ui.unit.dp

          class ThemeWrapper : PreviewWrapperProvider {
              @Composable override fun Wrap(content: @Composable () -> Unit) {
                  content()
              }
          }

          @Preview(name = "Light", backgroundColor = 0xFFFFFFFF, showBackground = true)
          @Preview(name = "Dark", backgroundColor = 0xFF000000, showBackground = true)
          annotation class LightAndDark

          @LightAndDark
          @PreviewWrapper(ThemeWrapper::class)
          @Composable
          fun WrappedPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red)) {
                  Text("x")
              }
          }

          @Preview
          @Composable
          fun PlainPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        val wrapped = manifest.previews.filter { it.functionName == "WrappedPreview" }
        assertThat(wrapped).hasSize(2)
        // Every expansion of the multi-preview carries the wrapper FQN.
        assertThat(wrapped.map { it.params.wrapperClassName })
          .containsExactly("test.ThemeWrapper", "test.ThemeWrapper")

        // Plain preview (no @PreviewWrapper) reports null.
        val plain = manifest.previews.single { it.functionName == "PlainPreview" }
        assertThat(plain.params.wrapperClassName).isNull()
      }

      test("composePreviewDiscover resolves device dimensions and disambiguates ids") {
        val projectDir = createCmpTestProject()

        // Multi-preview with two devices, no explicit name — mirrors @WearPreviewDevices.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Preview(device = "id:pixel_6")
          @Preview(device = "id:pixel_tablet")
          annotation class PhoneAndTablet

          @PhoneAndTablet
          @Composable
          fun MultiDevicePreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        assertThat(manifest.previews).hasSize(2)

        val phone = manifest.previews.single { it.params.device == "id:pixel_6" }
        assertThat(phone.params.widthDp).isEqualTo(411)
        // Pixel 6 = 1080x2400 px @ 420dpi → 411x914 dp.
        assertThat(phone.params.heightDp).isEqualTo(914)
        assertThat(phone.id).endsWith("_pixel_6")
        // `renderOutput` is `<readable>-<digest>.png`, so the device variant is the tail of the
        // readable part rather than of the whole leaf.
        assertThat(phone.captures.single().renderOutput)
          .matches("renders/.*_pixel_6-[0-9a-f]{8}\\.png")

        val tablet = manifest.previews.single { it.params.device == "id:pixel_tablet" }
        assertThat(tablet.params.widthDp).isEqualTo(1280)
        assertThat(tablet.params.heightDp).isEqualTo(800)
        assertThat(tablet.id).endsWith("_pixel_tablet")

        // The two variants must not collide on their captures' renderOutput.
        val renderOutputs = manifest.previews.flatMap { it.captures.map { c -> c.renderOutput } }
        assertThat(renderOutputs.toSet()).hasSize(renderOutputs.size)
      }

      test("composePreviewDiscover keeps render stems intact when a preview name contains a dot") {
        // Regression: a name containing a dot (`1.5x`) used to be split as an id segment,
        // collapsing
        // the filename to `5x`.
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Preview(name = "Font scale 1.0x", fontScale = 1.0f)
          @Composable
          fun FontScale100Preview() { Box(Modifier.size(50.dp).background(Color.Red)) }

          @Preview(name = "Font scale 1.5x", fontScale = 1.5f)
          @Composable
          fun FontScale150Preview() { Box(Modifier.size(50.dp).background(Color.Red)) }

          @Preview(name = "Font scale 2.0x", fontScale = 2.0f)
          @Composable
          fun FontScale200Preview() { Box(Modifier.size(50.dp).background(Color.Red)) }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // fontScale is captured per preview (the annotation knob the renderer honours via Density).
        assertThat(manifest.previews.map { it.params.fontScale }.toSet())
          .containsExactly(1.0f, 1.5f, 2.0f)

        // Every renderOutput leaf must still carry its own function name — none collapsed to a bare
        // fragment like `5x.png` — and all three stay distinct.
        val leaves =
          manifest.previews.associate {
            it.functionName to it.captures.single().renderOutput.substringAfterLast('/')
          }
        assertThat(leaves["FontScale100Preview"]).startsWith("FontScale100Preview_")
        assertThat(leaves["FontScale150Preview"]).startsWith("FontScale150Preview_")
        assertThat(leaves["FontScale200Preview"]).startsWith("FontScale200Preview_")
        assertThat(leaves.values.toSet()).hasSize(3)
      }

      test("composePreviewDiscover picks up @SettledPreview") {
        val projectDir = createCmpTestProject()

        // Annotations stubbed at their canonical FQN; discovery matches by FQN, not artifact.
        val settledFqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        settledFqnDir.mkdirs()
        File(settledFqnDir, "SettledPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class SettledPreview(val afterMs: Int = 0, val maxMs: Int = 1000)
            """
              .trimIndent(),
          )
        File(settledFqnDir, "AnimatedPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class AnimatedPreview(val durationMs: Int = 0, val frameIntervalMs: Int = 33)
            """
              .trimIndent(),
          )
        File(settledFqnDir, "FocusedPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class FocusedPreview(val indices: IntArray = [0])
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp
          import ee.schimke.composeai.preview.AnimatedPreview
          import ee.schimke.composeai.preview.FocusedPreview
          import ee.schimke.composeai.preview.SettledPreview

          // Hoisted onto a multi-preview annotation — the shape a catalog uses to settle every
          // sticker at once, which is the whole point of allowing ANNOTATION_CLASS as a target.
          @SettledPreview
          @Preview(name = "Light")
          @Preview(name = "Dark")
          annotation class StickerPreview

          @StickerPreview
          @Composable
          fun HoistedSettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          @Preview
          @SettledPreview(afterMs = 600, maxMs = 4000)
          @Composable
          fun ExactSettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }

          // Out-of-range knobs are clamped at discovery, so both renderers read one already-sane
          // window instead of clamping it differently in each.
          @Preview
          @SettledPreview(afterMs = -5, maxMs = 99999)
          @Composable
          fun ClampedSettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }

          @Preview
          @Composable
          fun UnsettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Magenta))
          }

          // A settle and a motion capture on ONE function want opposite ends of the same paused
          // clock — so each is now planned, and the renderers give the settled still a composition of
          // its own rather than the plan dropping it (issue #4244).
          @Preview
          @SettledPreview
          @AnimatedPreview(durationMs = 400)
          @Composable
          fun SettledPlusAnimatedPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Cyan))
          }

          // A focused capture spends its first 32ms laying out the tree the focus walk searches, so a
          // coordinate under that cannot be honoured on that path — discovery raises it rather than
          // letting the two backends capture different instants (issue #4247).
          @Preview
          @SettledPreview(afterMs = 8)
          @FocusedPreview
          @Composable
          fun SubFrameFocusSettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Yellow))
          }

          // …and a coordinate at or above the floor is left exactly as written.
          @Preview
          @SettledPreview(afterMs = 200)
          @FocusedPreview
          @Composable
          fun FocusSettledPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Gray))
          }

          // A MULTI-capture focus fan-out. Every step is a state the component passes through, so the
          // undriven capture has to survive alongside them — see the assertions below.
          @Preview
          @FocusedPreview(indices = [0, 1])
          @Composable
          fun FocusWalkPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Magenta))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // Hoisted onto the multi-preview annotation: every expansion inherits the settle.
        val hoisted = manifest.previews.filter { it.functionName == "HoistedSettledPreview" }
        assertThat(hoisted).hasSize(2)
        for (p in hoisted) {
          assertThat(p.captures.single().settle).isEqualTo(SettleCapture(afterMs = 0, maxMs = 1000))
        }

        val exact = manifest.previews.single { it.functionName == "ExactSettledPreview" }
        assertThat(exact.captures.single().settle)
          .isEqualTo(SettleCapture(afterMs = 600, maxMs = 4000))

        // afterMs < 0 degrades to auto; maxMs is capped at MAX_SETTLE_MS rather than trusted.
        val clamped = manifest.previews.single { it.functionName == "ClampedSettledPreview" }
        assertThat(clamped.captures.single().settle)
          .isEqualTo(SettleCapture(afterMs = 0, maxMs = MAX_SETTLE_MS))

        // A settled still keeps the plain name; `advanceTimeMillis` would add `_TIME_<n>ms`.
        assertThat(exact.captures.single().renderOutput).doesNotContain("_TIME_")
        assertThat(exact.captures.single().advanceTimeMillis).isNull()

        val unsettled = manifest.previews.single { it.functionName == "UnsettledPreview" }
        assertThat(unsettled.captures.single().settle).isNull()

        // @SettledPreview + @AnimatedPreview: both ship, rendered from separate compositions
        // (#4244).
        val paired = manifest.previews.single { it.functionName == "SettledPlusAnimatedPreview" }
        assertThat(paired.captures.any { it.settle != null }).isTrue()
        assertThat(paired.captures.any { it.animation != null }).isTrue()
        // …and never on the same capture: the settle rides the plain still, the animation its own
        // row.
        assertThat(paired.captures.none { it.settle != null && it.animation != null }).isTrue()

        // A sub-frame exact settle on a focused capture is raised to the focus setup floor (#4247).
        val subFrame = manifest.previews.single { it.functionName == "SubFrameFocusSettledPreview" }
        assertThat(subFrame.captures.mapNotNull { it.settle?.afterMs }.toSet())
          .isEqualTo(setOf(FOCUS_SETUP_FRAMES_MS))
        // Above the floor nothing is touched — the clamp is a floor, not a rewrite.
        val focused = manifest.previews.single { it.functionName == "FocusSettledPreview" }
        assertThat(focused.captures.mapNotNull { it.settle?.afterMs }.toSet()).isEqualTo(setOf(200))

        // A multi-capture walk keeps the resting picture too, so the component isn't published only
        // in
        // passing focus states.
        val walk = manifest.previews.single { it.functionName == "FocusWalkPreview" }
        assertThat(walk.captures.count { it.focus == null }).isEqualTo(1)
        assertThat(walk.captures.single { it.focus == null }.renderOutput).doesNotContain("_FOCUS_")
        assertThat(walk.captures.count { it.focus != null }).isEqualTo(2)
        assertThat(walk.captures.filter { it.focus != null }.map { it.renderOutput })
          .comparingElementsUsing(
            com.google.common.truth.Correspondence.from<String, String>(
              { actual, expected -> actual!!.contains(expected!!) },
              "contains",
            ),
          )
          .containsExactly("_FOCUS_0", "_FOCUS_1")
      }

      test("composePreviewDiscover picks up @CaptureGutter") {
        val projectDir = createCmpTestProject()

        val gutterFqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        gutterFqnDir.mkdirs()
        File(gutterFqnDir, "CaptureGutter.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class CaptureGutter(
              val all: Int = 0,
              val start: Int = -1,
              val top: Int = -1,
              val end: Int = -1,
              val bottom: Int = -1,
            )
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp
          import ee.schimke.composeai.preview.CaptureGutter

          // Hoisted onto a multi-preview annotation — a catalog whose elevated stickers share one
          // shadow level declares the gutter once, which is why ANNOTATION_CLASS is a target.
          @CaptureGutter(all = 4, bottom = 5)
          @Preview(name = "Light")
          @Preview(name = "Dark")
          annotation class ElevatedStickerPreview

          @ElevatedStickerPreview
          @Composable
          fun HoistedGutterPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          @Preview
          @CaptureGutter(start = 1, top = 2, end = 3, bottom = 4)
          @Composable
          fun PerEdgeGutterPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }

          // Out-of-range edges are clamped at discovery, so both backends read one already-sane
          // gutter instead of clamping it differently in each.
          @Preview
          @CaptureGutter(all = 9999, top = -3)
          @Composable
          fun ClampedGutterPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }

          // Every edge zero is what "no annotation" already means — recorded as nothing at all.
          @Preview
          @CaptureGutter(all = 0)
          @Composable
          fun ZeroGutterPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Cyan))
          }

          @Preview
          @Composable
          fun NoGutterPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Magenta))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // Hoisted onto the multi-preview annotation, so every expansion inherits it.
        val hoisted = manifest.previews.filter { it.functionName == "HoistedGutterPreview" }
        assertThat(hoisted).hasSize(2)
        for (p in hoisted) {
          assertThat(p.params.captureGutter)
            .isEqualTo(CaptureGutterDp(start = 4, top = 4, end = 4, bottom = 5))
        }

        // A per-edge declaration keeps each edge; `all` is only the fallback for an unset one.
        val perEdge = manifest.previews.single { it.functionName == "PerEdgeGutterPreview" }
        assertThat(perEdge.params.captureGutter)
          .isEqualTo(CaptureGutterDp(start = 1, top = 2, end = 3, bottom = 4))

        // Past the ceiling is capped; negative is floored at zero (no gutter on that edge).
        val clamped = manifest.previews.single { it.functionName == "ClampedGutterPreview" }
        assertThat(clamped.params.captureGutter)
          .isEqualTo(CaptureGutterDp(start = 64, top = 0, end = 64, bottom = 64))

        // An all-zero gutter is dropped rather than recorded as an inert field on every capture.
        val zero = manifest.previews.single { it.functionName == "ZeroGutterPreview" }
        assertThat(zero.params.captureGutter).isNull()

        val none = manifest.previews.single { it.functionName == "NoGutterPreview" }
        assertThat(none.params.captureGutter).isNull()
      }

      test("composePreviewDiscover picks up @ScrollingPreview") {
        val projectDir = createCmpTestProject()

        // @ScrollingPreview stubbed at its canonical FQN.
        val scrollingFqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        scrollingFqnDir.mkdirs()
        File(scrollingFqnDir, "ScrollingPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            enum class ScrollMode { TOP, END, LONG, GIF }
            enum class ScrollAxis { VERTICAL, HORIZONTAL }

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class ScrollingPreview(
                val modes: Array<ScrollMode> = [ScrollMode.END],
                val maxScrollPx: Int = 0,
                val reduceMotion: Boolean = false,
                val axis: ScrollAxis = ScrollAxis.VERTICAL,
                val frameIntervalMs: Int = 80,
            )
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp
          import ee.schimke.composeai.preview.ScrollAxis
          import ee.schimke.composeai.preview.ScrollMode
          import ee.schimke.composeai.preview.ScrollingPreview

          // Multi-preview meta-annotation to prove the scroll spec propagates to
          // every expansion, same pattern as the PreviewWrapper test.
          @Preview(name = "Light", backgroundColor = 0xFFFFFFFF, showBackground = true)
          @Preview(name = "Dark", backgroundColor = 0xFF000000, showBackground = true)
          annotation class LightAndDark

          @LightAndDark
          @ScrollingPreview(modes = [ScrollMode.END])
          @Composable
          fun EndScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          @Preview
          @ScrollingPreview(
              modes = [ScrollMode.LONG],
              maxScrollPx = 4000,
              reduceMotion = false,
              axis = ScrollAxis.HORIZONTAL,
          )
          @Composable
          fun LongScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }

          // Multi-mode fan-out: one preview function emits both an
          // unscrolled initial capture and a scroll-to-end capture,
          // disambiguated on disk by a _SCROLL_<mode> suffix.
          @Preview(name = "Scroll")
          @ScrollingPreview(modes = [ScrollMode.TOP, ScrollMode.END])
          @Composable
          fun TopAndEndScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Magenta))
          }

          // GIF-mode capture: single-mode annotation lands at .gif, not .png.
          @Preview(name = "Gif")
          @ScrollingPreview(modes = [ScrollMode.GIF], frameIntervalMs = 120)
          @Composable
          fun GifScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Cyan))
          }

          // Multi-mode with GIF sibling: each capture keeps its own
          // extension — .png for END, .gif for GIF.
          @Preview(name = "EndAndGif")
          @ScrollingPreview(modes = [ScrollMode.END, ScrollMode.GIF])
          @Composable
          fun EndAndGifScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Yellow))
          }

          @Preview
          @Composable
          fun PlainPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        val endPreviews = manifest.previews.filter { it.functionName == "EndScrollPreview" }
        assertThat(endPreviews).hasSize(2)
        // @ScrollingPreview applies to every @LightAndDark expansion with its source defaults, on
        // each
        //   capture. `frameIntervalMs` is read for every mode (stub default 80, matching
        //   DEFAULT_GIF_FRAME_INTERVAL_MS).
        for (p in endPreviews) {
          assertThat(p.captures).hasSize(1)
          assertThat(p.captures.first().scroll)
            .isEqualTo(
              ScrollCapture(
                mode = ScrollMode.END,
                axis = ScrollAxis.VERTICAL,
                maxScrollPx = 0,
                reduceMotion = false,
                frameIntervalMs = 80,
              ),
            )
        }

        val longPreview = manifest.previews.single { it.functionName == "LongScrollPreview" }
        // LONG alone yields only a data product, no static `renders/<id>.png` (#1524).
        assertThat(longPreview.captures).isEmpty()
        assertThat(longPreview.dataProducts.single().scroll)
          .isEqualTo(
            ScrollCapture(
              mode = ScrollMode.LONG,
              axis = ScrollAxis.HORIZONTAL,
              maxScrollPx = 4000,
              // The fixture sets reduceMotion = false, but LONG always flattens and records true.
              reduceMotion = true,
              frameIntervalMs = 80,
            ),
          )
        assertThat(longPreview.dataProducts.single().kind).isEqualTo("render/scroll/long")
        assertThat(longPreview.dataProducts.single().output)
          .matches("data/render-scroll-long/LongScrollPreview-[0-9a-f]{8}\\.png")

        val plain = manifest.previews.single { it.functionName == "PlainPreview" }
        assertThat(plain.captures.single().scroll).isNull()

        // Multi-mode: one capture per mode with `_SCROLL_<mode>` names, sorted by enum ordinal.
        val topAndEnd = manifest.previews.single { it.functionName == "TopAndEndScrollPreview" }
        assertThat(topAndEnd.captures).hasSize(2)
        assertThat(topAndEnd.captures.map { it.scroll?.mode })
          .containsExactly(ScrollMode.TOP, ScrollMode.END)
          .inOrder()
        // The package prefix is dropped from `renderOutput`; the digest sits between the readable
        // part
        // and `_SCROLL_<mode>`.
        val scrollOutputs = topAndEnd.captures.map { it.renderOutput }
        assertThat(scrollOutputs[0])
          .matches("renders/TopAndEndScrollPreview_Scroll-[0-9a-f]{8}_SCROLL_top\\.png")
        assertThat(scrollOutputs[1])
          .matches("renders/TopAndEndScrollPreview_Scroll-[0-9a-f]{8}_SCROLL_end\\.png")

        // Single-mode GIF becomes a data product (no suffix) and carries `frameIntervalMs`.
        val gifOnly = manifest.previews.single { it.functionName == "GifScrollPreview" }
        // GIF-only follows the same rule as LONG-only — pure data product, no static sibling.
        assertThat(gifOnly.captures).isEmpty()
        assertThat(gifOnly.dataProducts.single().scroll)
          .isEqualTo(
            ScrollCapture(
              mode = ScrollMode.GIF,
              axis = ScrollAxis.VERTICAL,
              maxScrollPx = 0,
              reduceMotion = false,
              frameIntervalMs = 120,
            ),
          )
        assertThat(gifOnly.dataProducts.single().kind).isEqualTo("render/scroll/gif")
        assertThat(gifOnly.dataProducts.single().output)
          .matches("data/render-scroll-gif/GifScrollPreview_Gif-[0-9a-f]{8}\\.gif")

        // Multi-mode with GIF sibling: END remains a normal capture; GIF moves
        // to a data product with its own `_SCROLL_gif` output path.
        val endAndGif = manifest.previews.single { it.functionName == "EndAndGifScrollPreview" }
        assertThat(endAndGif.captures).hasSize(1)
        assertThat(endAndGif.captures.map { it.scroll?.mode })
          .containsExactly(ScrollMode.END)
          .inOrder()
        assertThat(endAndGif.captures.single().renderOutput)
          .matches("renders/EndAndGifScrollPreview_EndAndGif-[0-9a-f]{8}\\.png")
        assertThat(endAndGif.dataProducts.single().scroll?.mode).isEqualTo(ScrollMode.GIF)
        assertThat(endAndGif.dataProducts.single().output)
          .matches(
            "data/render-scroll-gif/EndAndGifScrollPreview_EndAndGif-[0-9a-f]{8}_SCROLL_gif\\.gif",
          )
      }

      test("composePreviewDiscover rejects @CaptureGutter combined with @ScrollingPreview") {
        val projectDir = createCmpTestProject()

        val fqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        fqnDir.mkdirs()
        File(fqnDir, "CaptureGutter.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class CaptureGutter(
              val all: Int = 0,
              val start: Int = -1,
              val top: Int = -1,
              val end: Int = -1,
              val bottom: Int = -1,
            )
            """
              .trimIndent(),
          )
        File(fqnDir, "ScrollingPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            enum class ScrollMode { TOP, END, LONG, GIF }
            enum class ScrollAxis { VERTICAL, HORIZONTAL }

            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class ScrollingPreview(
                val modes: Array<ScrollMode> = [ScrollMode.END],
                val maxScrollPx: Int = 0,
                val reduceMotion: Boolean = false,
                val axis: ScrollAxis = ScrollAxis.VERTICAL,
                val frameIntervalMs: Int = 80,
            )
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp
          import ee.schimke.composeai.preview.CaptureGutter
          import ee.schimke.composeai.preview.ScrollMode
          import ee.schimke.composeai.preview.ScrollingPreview

          // The contradiction: a gutter says "the component draws past its own bounds", a scroll
          // capture has no such bounds. Rejected at discovery so the author removes one rather than
          // shipping a gutter some products keep and others drop.
          @CaptureGutter(all = 4, bottom = 5)
          @ScrollingPreview(modes = [ScrollMode.END])
          @Preview(name = "Guttered scroll")
          @Composable
          fun GutteredScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          // Even the degenerate empty-modes form is rejected: it declares @ScrollingPreview, which is
          // what the contract forbids alongside a gutter, even though it produces no scroll specs.
          @CaptureGutter(all = 4, bottom = 5)
          @ScrollingPreview(modes = [])
          @Preview(name = "Empty-modes guttered scroll")
          @Composable
          fun EmptyModesGutteredScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Yellow))
          }

          // Control: gutter alone is still discovered with its gutter intact.
          @CaptureGutter(all = 4, bottom = 5)
          @Preview(name = "Gutter only")
          @Composable
          fun GutterOnlyPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }

          // Control: scroll alone is still discovered as a scroll product.
          @ScrollingPreview(modes = [ScrollMode.LONG])
          @Preview(name = "Scroll only")
          @Composable
          fun ScrollOnlyPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }

          // Control: an all-zero gutter is equivalent to no annotation, so this is NOT the forbidden
          // combination — it survives as an ordinary scroll product.
          @CaptureGutter(all = 0)
          @ScrollingPreview(modes = [ScrollMode.LONG])
          @Preview(name = "Zero gutter scroll")
          @Composable
          fun ZeroGutterScrollPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Gray))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // Warn-and-skip, not a hard build failure — matches every other unsupported-combination
        // skip.
        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        assertThat(result.output).contains("test.PreviewsKt.GutteredScrollPreview")
        assertThat(result.output).contains("test.PreviewsKt.EmptyModesGutteredScrollPreview")
        assertThat(result.output)
          .contains("@CaptureGutter cannot be combined with @ScrollingPreview")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        // The rejection is on the annotation's presence, so empty modes are rejected too.
        assertThat(manifest.previews.map { it.functionName })
          .containsNoneOf("GutteredScrollPreview", "EmptyModesGutteredScrollPreview")

        // Each annotation alone is fine; only the combination is rejected.
        val gutterOnly = manifest.previews.single { it.functionName == "GutterOnlyPreview" }
        assertThat(gutterOnly.params.captureGutter)
          .isEqualTo(CaptureGutterDp(start = 4, top = 4, end = 4, bottom = 5))
        val scrollOnly = manifest.previews.single { it.functionName == "ScrollOnlyPreview" }
        assertThat(scrollOnly.dataProducts.single().kind).isEqualTo("render/scroll/long")

        // An all-zero gutter equals no annotation, so it's kept.
        val zeroGutterScroll =
          manifest.previews.single { it.functionName == "ZeroGutterScrollPreview" }
        assertThat(zeroGutterScroll.params.captureGutter).isNull()
        assertThat(zeroGutterScroll.dataProducts.single().kind).isEqualTo("render/scroll/long")
      }

      test("composePreviewDiscover records @PreviewParameter provider FQN") {
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.tooling.preview.PreviewParameter
          import androidx.compose.ui.tooling.preview.PreviewParameterProvider
          import androidx.compose.ui.unit.dp

          class ColorProvider : PreviewParameterProvider<Long> {
              override val values: Sequence<Long>
                  get() = sequenceOf(0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL)
          }

          @Preview(name = "Swatch")
          @Composable
          fun SwatchPreview(
              @PreviewParameter(ColorProvider::class) color: Long,
          ) {
              Box(modifier = Modifier.size(50.dp).background(Color(color.toInt())))
          }

          // Limit arg: annotation takes only the first entry.
          @Preview(name = "Limited")
          @Composable
          fun LimitedPreview(
              @PreviewParameter(ColorProvider::class, limit = 1) color: Long,
          ) {
              Box(modifier = Modifier.size(50.dp).background(Color(color.toInt())))
          }

          // No provider — must not surface a previewParameterProviderClassName.
          @Preview
          @Composable
          fun PlainPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Gray))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        val swatch = manifest.previews.single { it.functionName == "SwatchPreview" }
        assertThat(swatch.params.previewParameterProviderClassName).isEqualTo("test.ColorProvider")
        assertThat(swatch.params.previewParameterLimit).isEqualTo(Int.MAX_VALUE)

        val limited = manifest.previews.single { it.functionName == "LimitedPreview" }
        assertThat(limited.params.previewParameterProviderClassName).isEqualTo("test.ColorProvider")
        assertThat(limited.params.previewParameterLimit).isEqualTo(1)

        val plain = manifest.previews.single { it.functionName == "PlainPreview" }
        assertThat(plain.params.previewParameterProviderClassName).isNull()
        assertThat(plain.params.previewParameterLimit).isEqualTo(Int.MAX_VALUE)
      }

      test("composePreviewDiscover accepts a preview whose parameters are all defaulted") {
        val projectDir = createCmpTestProject()

        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp

            // The shape a production composable annotated @Preview in place almost always has.
            // Studio renders it by filling every parameter from Kotlin's synthetic ${'$'}default
            // bridge, and so does our renderer — discovery must not drop it.
            // `size` is a plain Int rather than a Color: an inline value class in the signature
            // mangles the JVM method name (DefaultedPreview-iJQMabo), which is orthogonal to the
            // rule under test.
            @Preview(name = "Defaulted")
            @Composable
            fun DefaultedPreview(modifier: Modifier = Modifier, size: Int = 50) {
                Box(modifier = modifier.size(size.dp).background(Color.Gray))
            }

            // Only SOME parameters defaulted: `label` is required, so an all-bits default mask
            // would pass it null and NPE at render. Must still be skipped.
            @Preview(name = "Partially defaulted")
            @Composable
            fun PartiallyDefaultedPreview(label: String, modifier: Modifier = Modifier) {
                Box(modifier = modifier.size(label.length.dp).background(Color.Gray))
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val functionNames = manifest.previews.map { it.functionName }
        assertThat(functionNames).contains("DefaultedPreview")
        assertThat(functionNames).doesNotContain("PartiallyDefaultedPreview")
      }

      test("composePreviewDiscover discovers private preview methods") {
        val projectDir = createCmpTestProject()

        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.unit.dp

            @Preview
            @Composable
            private fun PrivatePreview() {
                Box(modifier = Modifier.size(50.dp).background(Color.Red))
            }

            @Preview
            @Composable
            fun PublicPreview() {
                Box(modifier = Modifier.size(50.dp).background(Color.Blue))
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // Private previews are found via `ignoreMethodVisibility()` and invoked reflectively, so no
        // skip warning.
        assertThat(result.output).doesNotContain("skipping private @Preview")
        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews.map { it.functionName })
          .containsExactly("PrivatePreview", "PublicPreview")
      }

      test("composePreviewDiscover skips previews with unsupported parameters") {
        val projectDir = createCmpTestProject()

        File(projectDir, "src/main/kotlin/test/Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.ui.tooling.preview.PreviewParameter
            import androidx.compose.ui.tooling.preview.PreviewParameterProvider
            import androidx.compose.ui.unit.dp

            class IntProvider : PreviewParameterProvider<Int> {
                override val values: Sequence<Int> = sequenceOf(1)
            }

            @Preview
            @Composable
            fun UnsupportedArgPreview(value: String) {
                Box(modifier = Modifier.size(50.dp).background(Color.Red))
            }

            @Preview
            @Composable
            fun TooManyArgsPreview(
                @PreviewParameter(IntProvider::class) first: Int,
                second: Int,
            ) {
                Box(modifier = Modifier.size(50.dp).background(Color.Green))
            }

            @Preview
            @Composable
            fun SupportedPreview(
                @PreviewParameter(IntProvider::class) value: Int,
            ) {
                Box(modifier = Modifier.size(50.dp).background(Color(value)))
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // The warning lists all three admitted shapes, including fully-defaulted parameters.
        assertThat(result.output)
          .contains("parameter(s) that are neither @PreviewParameter-injected nor fully defaulted")
        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews.map { it.functionName }).containsExactly("SupportedPreview")
      }

      test("composePreviewDiscover keeps tile previews that take a Context parameter") {
        val projectDir = createCmpTestProject()

        // Tile @Preview stubbed at its real FQN (absent from this CMP version); the same path tile
        // previews hit when the parameter gate dropped them.
        val previewFqnDir = File(projectDir, "src/main/kotlin/androidx/wear/tiles/tooling/preview")
        previewFqnDir.mkdirs()
        File(previewFqnDir, "Preview.kt")
          .writeText(
            """
            package androidx.wear.tiles.tooling.preview

            @MustBeDocumented
            @Retention(AnnotationRetention.BINARY)
            @Repeatable
            @Target(AnnotationTarget.FUNCTION, AnnotationTarget.ANNOTATION_CLASS)
            annotation class Preview(val name: String = "")
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Tiles.kt")
        srcFile.writeText(
          """
          package test

          import androidx.wear.tiles.tooling.preview.Preview

          // Stand-in for `android.content.Context`. Discovery doesn't reflect
          // parameter types beyond @PreviewParameter, so any single non-Composer
          // parameter exercises the gate the same way the real tile-preview
          // signature does.
          class FakeContext

          // Multi-preview meta-annotation expanding to two tile previews — the
          // upstream WearTilesKotlin `MultiRoundDevicesWithFontScalePreviews`
          // shape, minimised. Exercises the multi-preview branch of the tile
          // exemption alongside the direct one below.
          @Preview(name = "Small Round")
          @Preview(name = "Large Round")
          annotation class MultiRoundTiles

          @MultiRoundTiles
          fun MetaTilePreview(context: FakeContext) = "stub"

          @Preview(name = "Direct")
          fun DirectTilePreview(context: FakeContext) = "stub"
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // Tile previews' `(Context)` parameter is supported, so no warning.
        assertThat(result.output).doesNotContain("MetaTilePreview' — method has parameter(s)")
        assertThat(result.output).doesNotContain("DirectTilePreview' — method has parameter(s)")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val tilePreviews =
          manifest.previews.filter {
            it.functionName == "MetaTilePreview" || it.functionName == "DirectTilePreview"
          }
        assertThat(tilePreviews.map { it.functionName })
          .containsExactly("MetaTilePreview", "MetaTilePreview", "DirectTilePreview")
        assertThat(tilePreviews.map { it.params.kind }.toSet()).containsExactly(PreviewKind.TILE)
      }

      test("renderOutput strips common package prefix and sanitises path-unsafe preview names") {
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp

          @Preview(name = "tile light (light)")
          @Composable
          fun TileLightStates() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          @Preview(name = "plain/with slash")
          @Composable
          fun TileDarkStates() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }
          """
            .trimIndent(),
        )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )

        val light = manifest.previews.single { it.functionName == "TileLightStates" }
        // `id` stays the full FQN; top-level functions live on the `<File>Kt` class.
        assertThat(light.id).isEqualTo("test.PreviewsKt.TileLightStates_tile light (light)")
        // `renderOutput` drops the package-and-class prefix, sanitises the variant suffix, and
        // appends
        // the id digest.
        assertThat(light.captures.single().renderOutput)
          .matches("renders/TileLightStates_tile_light_light-[0-9a-f]{8}\\.png")

        val dark = manifest.previews.single { it.functionName == "TileDarkStates" }
        assertThat(dark.captures.single().renderOutput)
          .matches("renders/TileDarkStates_plain_with_slash-[0-9a-f]{8}\\.png")
      }

      test("composePreviewDiscover re-runs when source changes") {
        val projectDir = createCmpTestProject()

        // First run
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        // Add a new preview
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.appendText(
          """

          @Preview
          @Composable
          fun GreenBoxPreview() {
              Box(modifier = Modifier.size(100.dp).background(Color.Green)) {
                  Text("Green")
              }
          }
          """
            .trimIndent(),
        )

        // Second run — should re-run and find 3 previews
        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews).hasSize(3)
      }

      /**
       * Regression (#157): nested Gradle paths like `:auth:composables` must write manifests under
       * the real subproject dir, which the CLI's `PreviewModule.projectDir` relies on.
       */
      test("composePreviewDiscover runs in a nested subproject") {
        val projectDir = tempDir.root

        // Root settings with a :auth:composables nested subproject.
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
            rootProject.name = "nested-test"
            include(":auth:composables")
            """
              .trimIndent(),
          )

        // Plugin applied only to the nested subproject (#157's layout).
        File(projectDir, "build.gradle.kts").writeText("")

        File(projectDir, "gradle.properties").writeText("org.gradle.configuration-cache=true\n")

        val childDir = File(projectDir, "auth/composables")
        childDir.mkdirs()
        File(childDir, "build.gradle.kts")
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

        val childSrc = File(childDir, "src/main/kotlin/nested")
        childSrc.mkdirs()
        File(childSrc, "Previews.kt")
          .writeText(
            """
            package nested

            import androidx.compose.ui.tooling.preview.Preview
            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            @Preview
            @Composable
            fun NestedPreview() {
                Box(modifier = Modifier.size(80.dp).background(Color.Magenta)) {
                    Text("nested")
                }
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(":auth:composables:composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":auth:composables:composePreviewDiscover")?.outcome)
          .isEqualTo(TaskOutcome.SUCCESS)

        // Under the real subproject dir, not a literal `auth:composables/` path.
        val manifestFile = File(childDir, "build/compose-previews/previews.json")
        assertThat(manifestFile.exists()).isTrue()

        // A stray `auth:composables/` dir would be the #157 bug.
        assertThat(File(projectDir, "auth:composables").exists()).isFalse()

        val manifest = json.decodeFromString<PreviewManifest>(manifestFile.readText())
        assertThat(manifest.previews).hasSize(1)
        assertThat(manifest.previews[0].functionName).isEqualTo("NestedPreview")
      }

      test("composePreviewDiscover finds public, internal, and private previews") {
        // `private` compiles to JVM private and `internal` to public with a `$module` mangle;
        // ClassGraph surfaces both and the renderer invokes the private one via `setAccessible`.
        // Assert
        // all three shapes.
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Preview
          @Composable
          fun PublicPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Red))
          }

          @Preview
          @Composable
          internal fun InternalPreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Green))
          }

          @Preview
          @Composable
          private fun PrivatePreview() {
              Box(modifier = Modifier.size(50.dp).background(Color.Blue))
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        assertThat(result.output).doesNotContain("skipping private @Preview")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        // Internal names are mangled, so match by prefix.
        val names = manifest.previews.map { it.functionName }
        assertThat(names).contains("PublicPreview")
        assertThat(names.any { it.startsWith("InternalPreview") }).isTrue()
        assertThat(names).contains("PrivatePreview")
        assertThat(manifest.previews).hasSize(3)
      }

      test("composePreviewDiscover infers cross-file target composable") {
        // `HomeScreen` in `HomeScreen.kt`, its `@Preview` in `Previews.kt`: inference finds the
        // single
        // project-local call and attaches it as the target.
        val projectDir = createCmpTestProject()

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "HomeScreen.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.background
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.size
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.unit.dp

            @Composable
            fun HomeScreen() {
                Box(modifier = Modifier.size(100.dp).background(Color.Red)) {
                    Text("home")
                }
            }
            """
              .trimIndent(),
          )

        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Preview
            @Composable
            fun HomeScreenPreview() {
                HomeScreen()
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val preview = manifest.previews.single { it.functionName == "HomeScreenPreview" }
        val target = preview.targets.single()
        assertThat(target.className).isEqualTo("test.HomeScreenKt")
        assertThat(target.functionName).isEqualTo("HomeScreen")
        // Single project-local composable call + matching name + cross-file → HIGH confidence.
        assertThat(target.confidence).isEqualTo(TargetConfidence.HIGH)
        assertThat(target.signals)
          .containsAtLeast(
            TargetSignal.SINGLE_PROJECT_COMPOSABLE_CALL,
            TargetSignal.NAME_MATCH,
            TargetSignal.CROSS_FILE,
          )
        // Source path resolves to the production file, not the preview file.
        assertThat(target.sourceFile).contains("HomeScreen.kt")
      }

      test("a capturing content lambda does not cost a preview its target") {
        // The preview calls one project composable (a sticker wrapper) whose content lambda calls
        // several more. A capturing lambda compiles to a `$lambda$N` method of the preview's own
        // class,
        // which the walk follows; its calls must not count as the preview's own, or extra
        // candidates
        // push the real one below the threshold.
        //
        // **Guards the invariant without reproducing the bug:** the compiler doesn't lift a lambda
        // this
        // small into that shape. The reproduction is m3-catalog's `ListDetailPaneScaffoldSticker`.
        val projectDir = createCmpTestProject()

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Composable
            fun Sticker(content: @Composable (Int) -> Unit) {
                content(1)
            }

            @Composable
            fun Pane(count: Int) {
                Text("pane ${'$'}count")
            }

            @Composable
            fun Caption(count: Int) {
                Text("caption ${'$'}count")
            }

            @Preview
            @Composable
            fun ScaffoldSticker(doubled: Boolean = false) = Sticker { count ->
                val scaled = if (doubled) count * 2 else count
                Pane(scaled)
                Caption(scaled)
            }
            """
              .trimIndent(),
          )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val preview = manifest.previews.single { it.functionName == "ScaffoldSticker" }
        // The knob is what makes the lambda capture, so this really is the shape under test.
        assertThat(preview.knobs.map { it.name }).containsExactly("doubled")

        // `Sticker` is the one composable the preview calls itself. `Pane` and `Caption` are the
        // inside
        // of that one thing, not two more subjects beside it.
        val target = preview.targets.single()
        assertThat(target.functionName).isEqualTo("Sticker")
        assertThat(target.signals).contains(TargetSignal.SINGLE_PROJECT_COMPOSABLE_CALL)
      }

      test(
        "composePreviewDiscover looks through theme and catalog lambdas and names mangled targets",
      ) {
        val projectDir = createCmpTestProject()

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "Components.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable

            @Composable
            fun HomeScreen() {
                Text("home")
            }

            @JvmInline
            value class ScreenValue(val value: Int)

            @Composable
            fun Screen(value: ScreenValue = ScreenValue(0)) {
                Text("${'$'}{value.value}")
            }
            """
              .trimIndent(),
          )

        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Composable
            fun DemoTheme(content: @Composable () -> Unit) {
                content()
            }

            @Composable
            fun Wrap(content: @Composable () -> Unit) {
                content()
            }

            @Preview
            @Composable
            fun ThemePreview() {
                DemoTheme { HomeScreen() }
            }

            @Preview
            @Composable
            fun WrapPreview() {
                Wrap { HomeScreen() }
            }

            @Preview
            @Composable
            fun MangledPreview() {
                Screen()
            }
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()
        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val themeTarget =
          manifest.previews.single { it.functionName == "ThemePreview" }.targets.single()
        val wrapTarget =
          manifest.previews.single { it.functionName == "WrapPreview" }.targets.single()
        assertThat(themeTarget.functionName).isEqualTo("HomeScreen")
        assertThat(wrapTarget.functionName).isEqualTo("HomeScreen")
        assertThat(themeTarget.sourceFile).contains("Components.kt")
        assertThat(wrapTarget.sourceFile).contains("Components.kt")
        assertThat(themeTarget.signals).contains(TargetSignal.WRAPPER_UNWRAPPED)
        assertThat(wrapTarget.signals).contains(TargetSignal.WRAPPER_UNWRAPPED)
        // `Screen(value: ScreenValue)` mentions a value class, so its JVM name is mangled. With the
        // source name recorded separately, the target must be kept.
        val mangled =
          manifest.previews.single { it.functionName == "MangledPreview" }.targets.single()
        assertThat(mangled.functionName).isEqualTo("Screen")
        assertThat(mangled.jvmName).startsWith("Screen-")
        assertThat(mangled.jvmName).isNotEqualTo(mangled.functionName)
        assertThat(mangled.descriptor).isNotNull()
        assertThat(mangled.signatureKnown).isTrue()

        // Unmangled targets record both names too, so consumers never need `jvmName ?:
        // functionName`.
        assertThat(themeTarget.jvmName).isEqualTo("HomeScreen")
        assertThat(themeTarget.descriptor).isNotNull()
      }

      /**
       * `Theme { Component() }` compiled by a Kotlin that stores a non-capturing lambda as a
       * **static method** of `ComposableSingletons$…` rather than its own class. Looking only for
       * the class made the theme the subject of every such preview. The wrapper isn't one
       * recognised by name, and the CamelCase-qualified preview name must count for its component.
       */
      test("composePreviewDiscover looks through a theme lambda stored as a static method") {
        val projectDir = createCmpTestProject(kotlinVersion = "2.4.10", composeVersion = "1.11.1")

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "Components.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable

            @Composable
            fun SessionCard(title: String) {
                Text(title)
            }
            """
              .trimIndent(),
          )

        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Composable
            fun DemoThemeFixed(content: @Composable () -> Unit) {
                content()
            }

            @Preview
            @Composable
            fun SessionCardPopulatedPreview() {
                DemoThemeFixed { SessionCard("Compose everywhere") }
            }
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        // Assert the shape: the singletons class exists and no `$lambda$…` class does.
        val classes = File(projectDir, "build/classes/kotlin/main/test").listFiles().orEmpty()
        assertThat(classes.map { it.name }).contains("ComposableSingletons\$PreviewsKt.class")
        assertThat(classes.filter { it.name.startsWith("ComposableSingletons\$PreviewsKt\$") })
          .isEmpty()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val target =
          manifest.previews
            .single { it.functionName == "SessionCardPopulatedPreview" }
            .targets
            .single()
        assertThat(target.functionName).isEqualTo("SessionCard")
        assertThat(target.sourceFile).contains("Components.kt")
        assertThat(target.signals)
          .containsAtLeast(TargetSignal.WRAPPER_UNWRAPPED, TargetSignal.NAME_MATCH)
        assertThat(target.parameters.map { it.name }).containsExactly("title")
      }

      /**
       * Two nested non-capturing lambdas (a sticker wrapping a frame). The outer reaches the inner
       * by a GETSTATIC on its field rather than the accessor, so the walk must follow field reads
       * to see the component two frames in (m3-catalog#317).
       */
      test("composePreviewDiscover looks through a lambda that another lambda holds") {
        val projectDir = createCmpTestProject(kotlinVersion = "2.4.10", composeVersion = "1.11.1")

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "Components.kt")
          .writeText(
            """
            package test

            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable

            @Composable
            fun CalendarCard(month: String) {
                Text(month)
            }
            """
              .trimIndent(),
          )

        File(srcDir, "Previews.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Composable
            fun Sticker(content: @Composable () -> Unit) {
                content()
            }

            @Composable
            fun DialogHost(content: @Composable () -> Unit) {
                content()
            }

            @Preview
            @Composable
            fun CalendarCardModalPreview() {
                Sticker { DialogHost { CalendarCard("March") } }
            }
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val target =
          manifest.previews
            .single { it.functionName == "CalendarCardModalPreview" }
            .targets
            .single()
        assertThat(target.functionName).isEqualTo("CalendarCard")
        assertThat(target.sourceFile).contains("Components.kt")
        assertThat(target.parameters.map { it.name }).containsExactly("month")
      }

      /**
       * A sticker for a container: `Sticker { Surface { Column { Heading(); Tile(); Icon() } } }`,
       * every lambda non-capturing. The walk counts all five project composables, and the survivor
       * penalty that leaves sank the container — the one the preview is named for — below the emit
       * threshold, so it had no target and dropped out of the component record
       * (homeassistant-remotecompose's `HaCardSurfaceSticker`, after its catalog went
       * multiplatform).
       */
      test("a sticker named for a container keeps the container as its target") {
        val projectDir = createCmpTestProject(kotlinVersion = "2.4.10", composeVersion = "1.11.1")

        val srcDir = File(projectDir, "src/main/kotlin/test")
        File(srcDir, "Previews.kt").delete()

        File(srcDir, "Sticker.kt")
          .writeText(
            """
            package test

            import androidx.compose.runtime.Composable

            @Composable
            fun Sticker(content: @Composable () -> Unit) {
                content()
            }
            """
              .trimIndent(),
          )

        File(srcDir, "Components.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Box
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable

            @Composable
            fun CardSurface(content: @Composable () -> Unit) {
                Box { content() }
            }

            @Composable
            fun CardHeading(title: String) {
                Text(title)
            }

            @Composable
            fun CardTile(name: String) {
                Text(name)
            }

            @Composable
            fun CardIcon(icon: String) {
                Text(icon)
            }
            """
              .trimIndent(),
          )

        File(srcDir, "CatalogPreviews.kt")
          .writeText(
            """
            package test

            import androidx.compose.foundation.layout.Column
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.tooling.preview.Preview

            @Preview
            @Composable
            fun CardSurfaceSticker() = Sticker {
                CardSurface {
                    Column {
                        CardHeading("Kitchen")
                        CardTile("Ceiling")
                        CardIcon("light")
                    }
                }
            }

            @Preview
            @Composable
            fun KitchenSticker() = Sticker {
                CardSurface {
                    Column {
                        CardHeading("Kitchen")
                        CardTile("Ceiling")
                        CardIcon("light")
                    }
                }
            }
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val target =
          manifest.previews.single { it.functionName == "CardSurfaceSticker" }.targets.single()
        assertThat(target.functionName).isEqualTo("CardSurface")
        assertThat(target.signals).contains(TargetSignal.NAME_MATCH)
        // Named for none of them, the same body is still too ambiguous to name a target.
        assertThat(manifest.previews.single { it.functionName == "KitchenSticker" }.targets)
          .isEmpty()
      }

      test("composePreviewDiscover emits no target when preview body is purely framework") {
        // A preview that only calls AndroidX Compose primitives (no project-local composable) gets
        // no
        // target — the inference should not invent one from theming / layout calls.
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp

          @Preview
          @Composable
          fun PrimitivesOnlyPreview() {
              Box(modifier = Modifier.size(40.dp).background(Color.Red))
          }
          """
            .trimIndent(),
        )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        assertThat(manifest.previews.single().targets).isEmpty()
      }

      test("composePreviewDiscover skips other previews as candidate targets") {
        // A preview function that calls a *sibling* preview (instead of the production composable)
        // should not surface that sibling as a target.
        val projectDir = createCmpTestProject()

        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.tooling.preview.Preview
          import androidx.compose.ui.unit.dp

          @Preview
          @Composable
          fun FirstPreview() {
              Box(modifier = Modifier.size(40.dp).background(Color.Red))
          }

          @Preview
          @Composable
          fun WrapperPreview() {
              FirstPreview()
          }
          """
            .trimIndent(),
        )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover", "--stacktrace")
          .withPluginClasspath()
          .build()

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val wrapper = manifest.previews.single { it.functionName == "WrapperPreview" }
        // FirstPreview itself is annotated @Preview, so it must be filtered out — no target
        // emitted.
        assertThat(wrapper.targets).isEmpty()
      }

      test("failOnEmpty fails the build and emits diagnostics when no previews exist") {
        val projectDir = createCmpTestProject()

        // A source with no @Preview but Compose on the classpath: the "scan found classes but no
        // @Preview" diagnostic path.
        val srcFile = File(projectDir, "src/main/kotlin/test/Previews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.foundation.background
          import androidx.compose.foundation.layout.Box
          import androidx.compose.foundation.layout.size
          import androidx.compose.material3.Text
          import androidx.compose.runtime.Composable
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.unit.dp

          @Composable
          fun NotAPreview() {
              Box(modifier = Modifier.size(100.dp).background(Color.Red)) {
                  Text("Red")
              }
          }
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewDiscover",
              "-PcomposePreview.failOnEmpty=true",
              "--stacktrace",
            )
            .withPluginClasspath()
            .buildAndFail()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.FAILED)
        // The failure message names the module so CI logs make the regression obvious.
        assertThat(result.output).contains("discovered 0 previews in module 'test-project'")
        // The class-dir listing and ClassGraph summary distinguish a wrong class dir from a wrong
        // FQN.
        assertThat(result.output).contains("composePreview: discovery failure diagnostics")
        assertThat(result.output).contains("classDirs (")
        assertThat(result.output).contains("ClassGraph scan:")
        // The sample had Compose classes but no @Preview — we should see the
        // "no known @Preview FQN seen" branch, not the "FQNs WERE seen" branch.
        assertThat(result.output).contains("no known @Preview FQN seen on any scanned method")
      }

      test("failOnEmpty is quiet when previews exist") {
        val projectDir = createCmpTestProject()

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewDiscover",
              "-PcomposePreview.failOnEmpty=true",
              "--stacktrace",
            )
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewDiscover")?.outcome).isEqualTo(TaskOutcome.SUCCESS)
        // Diagnostics only emit on the empty path; a populated run must not
        // spam the log with them.
        assertThat(result.output).doesNotContain("failOnEmpty diagnostics")
      }

      test("composePreviewDiscover keeps notification previews that take a Context parameter") {
        val projectDir = createCmpTestProject()

        // `@NotificationPreview` stubbed at its real FQN, like the tile test.
        val previewFqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        previewFqnDir.mkdirs()
        File(previewFqnDir, "NotificationPreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @MustBeDocumented
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class NotificationPreview
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/Notifications.kt")
        srcFile.writeText(
          """
          package test

          import ee.schimke.composeai.preview.NotificationPreview

          // Stand-in for `android.content.Context`. Discovery doesn't reflect parameter types beyond
          // @PreviewParameter, so any single non-Composer parameter exercises the bypass gate the same
          // way the real `(Context) -> Notification` signature does.
          class FakeContext

          @NotificationPreview
          fun SimpleNotificationPreview(context: FakeContext) = "stub"

          // Parameterless overload is also accepted (mirrors the tile-preview contract, since
          // `findNotificationPreviewMethod` falls back to the no-arg overload).
          @NotificationPreview
          fun NoArgNotificationPreview() = "stub"
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // The "unsupported parameters" warning must NOT fire for notification previews — their
        // (Context) parameter is part of the supported contract, same as tile previews.
        assertThat(result.output)
          .doesNotContain("SimpleNotificationPreview' — method has parameter(s)")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val notificationPreviews =
          manifest.previews.filter {
            it.functionName == "SimpleNotificationPreview" ||
              it.functionName == "NoArgNotificationPreview"
          }
        assertThat(notificationPreviews.map { it.functionName })
          .containsExactly("SimpleNotificationPreview", "NoArgNotificationPreview")
        assertThat(notificationPreviews.map { it.params.kind }.toSet())
          .containsExactly(PreviewKind.NOTIFICATION)
        // `widthDp` pinned to the 400dp sandbox (#1249).
        assertThat(notificationPreviews.map { it.params.widthDp }.toSet()).containsExactly(400)
        // One capture each: notifications get no dimensional fan-out.
        assertThat(notificationPreviews.map { it.captures.size }).containsExactly(1, 1)
        // Target inference is skipped for non-composable kinds, so `targets` stays empty.
        assertThat(notificationPreviews.flatMap { it.targets }).isEmpty()
      }

      test("composePreviewDiscover tags XrSubspacePreview functions as XR_SUBSPACE") {
        val projectDir = createCmpTestProject()

        // `@XrSubspacePreview` stubbed at its real FQN, keeping `androidx.xr.compose` off the
        // fixture
        // classpath.
        val previewFqnDir = File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview")
        previewFqnDir.mkdirs()
        File(previewFqnDir, "XrSubspacePreview.kt")
          .writeText(
            """
            package ee.schimke.composeai.preview

            @MustBeDocumented
            @Retention(AnnotationRetention.BINARY)
            @Target(AnnotationTarget.FUNCTION)
            annotation class XrSubspacePreview
            """
              .trimIndent(),
          )

        val srcFile = File(projectDir, "src/main/kotlin/test/XrPreviews.kt")
        srcFile.writeText(
          """
          package test

          import androidx.compose.runtime.Composable
          import ee.schimke.composeai.preview.XrSubspacePreview

          // The body would be a `Subspace { … }` in a real consumer; discovery is annotation-driven and
          // doesn't reflect the body, so an empty composable exercises the detection + kind assignment.
          @XrSubspacePreview
          @Composable
          fun MySpatialPreview() {}

          // A parameterized XR preview must be skipped — the XR renderer composes parameterless and has
          // no @PreviewParameter injection path.
          @XrSubspacePreview
          @Composable
          fun ParameterizedSpatialPreview(label: String) {}
          """
            .trimIndent(),
        )

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewDiscover", "--stacktrace")
            .withPluginClasspath()
            .build()

        // The "unsupported parameters" warning must NOT fire — XR previews bypass the
        // composable-param
        // check the same way tile / notification / glance do.
        assertThat(result.output).doesNotContain("MySpatialPreview' — method has parameter(s)")

        val manifest =
          json.decodeFromString<PreviewManifest>(
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val xrPreviews = manifest.previews.filter { it.functionName == "MySpatialPreview" }
        assertThat(xrPreviews.map { it.functionName }).containsExactly("MySpatialPreview")
        assertThat(xrPreviews.map { it.params.kind }.toSet())
          .containsExactly(PreviewKind.XR_SUBSPACE)
        // XR previews emit a single optional composite capture (baked out-of-band, so never
        // required),
        // in a subdir sanitised like the render task's. No data product or target inference.
        val xrCapture = xrPreviews.single().captures.single()
        val sanitizedId = xrPreviews.single().id.replace(Regex("[^A-Za-z0-9._-]"), "_")
        assertThat(xrCapture.renderOutput).isEqualTo("renders/$sanitizedId/composite.png")
        assertThat(xrCapture.optional).isTrue()
        assertThat(xrPreviews.single().dataProducts).isEmpty()
        assertThat(xrPreviews.flatMap { it.targets }).isEmpty()

        // The parameterized XR preview is rejected with a clear warning and never reaches the
        // manifest.
        assertThat(result.output)
          .contains("ParameterizedSpatialPreview' — XR subspace previews must be parameterless")
        assertThat(manifest.previews.map { it.functionName })
          .doesNotContain("ParameterizedSpatialPreview")
      }
    }
}
