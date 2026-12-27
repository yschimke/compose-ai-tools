package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*
import ee.schimke.composeai.testsupport.TempFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipInputStream
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome

/**
 * End-to-end coverage for `composePreviewBundle`: the output is a valid PNG and a valid zip; it
 * contains `bundle.json`, `previews.json`, `classes/app.jar`, `report.json`; selection filters the
 * manifest; minimization drops an unselected preview's class; and a single-preview bundle stays
 * under the size budget.
 */
val BundleFunctionalTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()
      val json = Json { ignoreUnknownKeys = true }

      /** Previews in two classes (`RedKt`, `BlueKt`) so minimization can be shown to drop one. */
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
            rootProject.name = "test-bundle"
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
        File(srcDir, "Red.kt")
          .writeText(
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
            fun RedBoxPreview() {
                Box(modifier = Modifier.size(100.dp).background(Color.Red))
            }
            """
              .trimIndent(),
          )
        File(srcDir, "Blue.kt")
          .writeText(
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
            fun BlueBoxPreview() {
                Box(modifier = Modifier.size(100.dp).background(Color.Blue))
            }
            """
              .trimIndent(),
          )

        return projectDir
      }

      /** A tiny solid-colour PNG, distinct per [rgb], for seeding fake renders. */
      fun solidPng(rgb: Int): ByteArray {
        val img = java.awt.image.BufferedImage(2, 2, java.awt.image.BufferedImage.TYPE_INT_RGB)
        for (y in 0 until 2) for (x in 0 until 2) img.setRGB(x, y, rgb and 0xFFFFFF)
        val baos = java.io.ByteArrayOutputStream()
        javax.imageio.ImageIO.write(img, "png", baos)
        return baos.toByteArray()
      }

      fun listEntries(file: File): Set<String> = listEntries(extractZipBytes(file))

      fun listEntries(zipBytes: ByteArray): Set<String> {
        val names = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zin ->
          while (true) {
            val entry = zin.nextEntry ?: break
            names += entry.name
            zin.closeEntry()
          }
        }
        return names
      }

      fun readZipEntry(file: File, name: String): ByteArray? =
        readZipEntry(extractZipBytes(file), name)

      fun readZipEntry(zipBytes: ByteArray, name: String): ByteArray? {
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zin ->
          while (true) {
            val entry = zin.nextEntry ?: break
            if (entry.name == name) {
              val out = zin.readBytes()
              zin.closeEntry()
              return out
            }
            zin.closeEntry()
          }
        }
        return null
      }

      fun extractZipBytes(file: File): ByteArray {
        val bytes = file.readBytes()
        if (bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) return bytes
        // PNG header — walk chunks to IEND.
        var offset = 8
        while (offset < bytes.size) {
          val length =
            ((bytes[offset].toInt() and 0xff) shl 24) or
              ((bytes[offset + 1].toInt() and 0xff) shl 16) or
              ((bytes[offset + 2].toInt() and 0xff) shl 8) or
              (bytes[offset + 3].toInt() and 0xff)
          val type = String(bytes, offset + 4, 4, Charsets.US_ASCII)
          offset += 4 + 4 + length + 4
          if (type == "IEND") return bytes.copyOfRange(offset, bytes.size)
        }
        error("PNG IEND not found in $file")
      }

      fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        outer@ for (i in 0..haystack.size - needle.size) {
          for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
          }
          return i
        }
        return -1
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test("composePreviewBundle produces a PNG+ZIP polyglot") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
            .withPluginClasspath()
            .build()

        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(bundle.exists()).isTrue()
        val bytes = bundle.readBytes()

        // 1. PNG signature.
        assertThat(bytes.take(8))
          .containsExactly(
            (-119).toByte(),
            'P'.code.toByte(),
            'N'.code.toByte(),
            'G'.code.toByte(),
            '\r'.code.toByte(),
            '\n'.code.toByte(),
            26.toByte(),
            '\n'.code.toByte(),
          )
          .inOrder()

        // 2. ZIP EOCD signature appears somewhere in the trailing bytes.
        val zipEocd = byteArrayOf(0x50, 0x4B, 0x05, 0x06)
        val eocdIndex = indexOf(bytes, zipEocd)
        assertThat(eocdIndex).isGreaterThan(0)

        // 3. Bundle entries — manifest + filtered previews + minimized module jar + audit report.
        val entries = listEntries(bundle)
        assertThat(entries)
          .containsAtLeast("bundle.json", "previews.json", "classes/app.jar", "report.json")
        // 4. No `libs/` directory: third-party jars must be listed as Maven coords, not inlined.
        //    (Project deps would land under `libs/`, but the synthetic test project has none.)
        val libsEntries = entries.filter { it.startsWith("libs/") }
        assertThat(libsEntries).isEmpty()
      }

      /**
       * Size budget for a single-preview bundle: 500 KB. A coordinate-mode bundle is tens of KB;
       * the guard fires when a change starts shipping the dependency graph inside every bundle
       * (embedding Compose jars, or inlining a project jar unminimized), which at N previews means
       * gigabytes.
       *
       * This fixture has no project dependencies, so it only covers the coordinate path; an
       * inlined-project-jar fixture is a follow-up.
       */
      test("single-preview bundle stays under the 500 KB budget") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(bundle.exists()).isTrue()

        val budgetBytes = 500L * 1024
        val message =
          "single-preview bundle ${bundle.name} is ${bundle.length() / 1024} KB, over the 500 KB " +
            "budget — a per-preview bundle must not carry the module's full dependency graph"
        assertWithMessage(message).that(bundle.length()).isAtMost(budgetBytes)
      }

      test("composePreviewBundle bakes a PNG per selected preview into previews dir") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"
        val blueId = "test.BlueKt.BlueBoxPreview"

        // Phase 1 — discover so previews.json exists; that's where each capture's module-relative
        // renderOutput path comes from.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        assertThat(previewsJson.exists()).isTrue()
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())

        // Seed a distinct dummy PNG per preview, mimicking a prior render (the published renderer
        // isn't
        // available here).
        val rendersDir = File(projectDir, "build/compose-previews/renders").apply { mkdirs() }
        val seeded = mutableMapOf<String, ByteArray>()
        var tint = 0
        for (preview in manifest.previews) {
          val name =
            preview.captures.first().renderOutput.substringAfterLast('/').ifEmpty {
              "${preview.id}.png"
            }
          val bytes = solidPng(0x202020 + (tint++ * 0x303030))
          File(rendersDir, name).writeBytes(bytes)
          seeded[preview.id] = bytes
        }

        // Phase 3 — pack both previews (red is the cover).
        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewBundle",
              "-PbundlePreviewIds=$redId,$blueId",
              "--stacktrace",
            )
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val entries = listEntries(bundle)
        // Every selected preview is baked under the well-known previews/ directory, keyed by id.
        assertThat(entries).containsAtLeast("previews/$redId.png", "previews/$blueId.png")

        val coverEntry = readZipEntry(bundle, "previews/$redId.png")
        assertThat(coverEntry).isNotNull()
        assertThat(coverEntry!!.toList()).isEqualTo(seeded[redId]!!.toList())
        assertThat(readZipEntry(bundle, "previews/$blueId.png")!!.toList())
          .isEqualTo(seeded[blueId]!!.toList())

        // The polyglot's leading PNG (everything before the appended zip) is byte-identical to the
        // cover preview's baked entry — the front image is just a mirror of previews/<coverId>.png.
        val allBytes = bundle.readBytes()
        val leadingPng = allBytes.copyOfRange(0, allBytes.size - extractZipBytes(bundle).size)
        assertThat(leadingPng.toList()).isEqualTo(coverEntry.toList())
      }

      test("composePreviewBundle packs the per-preview override sidecar (v8)") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        // Discover so previews.json (and each capture's renderOutput stem) exists.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val rendersDir = File(projectDir, "build/compose-previews/renders").apply { mkdirs() }

        // Seed the red preview's PNG plus an `<stem>.overrides.json` sidecar (as the render step
        // would
        // for a preview that called `previewOverride*`); the blue preview gets only a PNG (no
        // knobs).
        val overridesJson =
          """{"declarations":[{"key":"label","type":"string","label":"label",""" +
            """"default":{"kind":"string","value":"Tap me"},""" +
            """"current":{"kind":"string","value":"Tap me"}}]}"""
        for (preview in manifest.previews) {
          val stem =
            preview.captures
              .first()
              .renderOutput
              .substringAfterLast('/')
              .removeSuffix(".png")
              .ifEmpty {
                preview.id
              }
          File(rendersDir, "$stem.png").writeBytes(solidPng(0x202020))
          if (preview.id == redId) {
            File(rendersDir, "$stem.overrides.json").writeText(overridesJson)
          }
        }

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle)).contains("previews/$redId.overrides.json")
        assertThat(String(readZipEntry(bundle, "previews/$redId.overrides.json")!!, Charsets.UTF_8))
          .isEqualTo(overridesJson)
      }

      test("composePreviewBundle carries a failed preview error sidecar") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val red = manifest.previews.single { it.id == redId }
        val output = File(projectDir, "build/compose-previews/${red.captures.first().renderOutput}")
        output.parentFile.mkdirs()
        val errorJson =
          """{"schema":"compose-preview-error/v1","exception":"java.lang.NoSuchMethodError","message":"boom","stackTrace":"trace"}"""
        File(output.parentFile, "${output.name}.error.json").writeText(errorJson)

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(String(readZipEntry(bundle, "previews/$redId.error.json")!!, Charsets.UTF_8))
          .isEqualTo(errorJson)
        assertThat(listEntries(bundle)).doesNotContain("previews/$redId.png")
      }

      test("composePreviewBundle packs a discovered SVG as raw svg IR") {
        val projectDir = createTestProject()
        // An SVG in module resources becomes a `kind=SVG` preview whose raw `.svg` the bundle must
        // carry as IR.
        val svg =
          """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><rect width="24" height="24"/></svg>"""
        File(projectDir, "src/main/resources/svg").apply { mkdirs() }
        File(projectDir, "src/main/resources/svg/badge.svg").writeText(svg)
        val svgId = "svg__svg_badge"

        // Discover separately so `processResources` stages the `.svg` first.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val svgPreview = manifest.previews.singleOrNull { it.id == svgId }
        assertThat(svgPreview).isNotNull()
        assertThat(svgPreview!!.params.kind).isEqualTo(PreviewKind.SVG)

        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$svgId", "--stacktrace")
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        // The raw SVG travels verbatim under `ir/<id>.svg`, so a player can re-render it with zero
        // consumer bytecode.
        assertThat(listEntries(bundle)).contains("ir/$svgId.svg")
        assertThat(String(readZipEntry(bundle, "ir/$svgId.svg")!!, Charsets.UTF_8)).isEqualTo(svg)
      }

      test("composePreviewBundle packs the per-sheet catalog-token sidecar") {
        val projectDir = createTestProject()

        // Plant a `@ColorCatalog` token so discovery emits a real `PreviewKind.CATALOG` sheet (the
        // annotation is matched by FQN, declared locally so the test needs no external artifact).
        val annDir =
          File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview").apply { mkdirs() }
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
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val catalogId =
          manifest.previews
            .first { it.params.kind == PreviewKind.CATALOG }
            .id
            .also { assertThat(it).isEqualTo("colorcatalog__Brand") }

        // `--build-cache`, asserting on content so SUCCESS and FROM_CACHE both pass.
        fun pack() {
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$catalogId", "--build-cache")
            .withPluginClasspath()
            .build()
        }

        // Pack once BEFORE the sidecar exists: the bundle carries no catalog-token entry.
        pack()
        var bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle)).doesNotContain("previews/$catalogId.catalog.json")

        // Seed a catalog-token sidecar as the renderer would, then re-pack: it's a tracked input,
        // so
        // the task must re-pack rather than stay UP-TO-DATE.
        val catalogJson =
          """{"schema":"compose-preview-catalog-tokens/v1","previewId":"$catalogId",""" +
            """"tokens":[{"label":"Coral","className":"test.TokensKt","member":"Coral",""" +
            """"kind":"COLOR","color":{"hex":"#FFFF6F61","argb":-37023}}]}"""
        File(projectDir, "build/compose-previews/data/catalog-tokens")
          .apply { mkdirs() }
          .also { File(it, "$catalogId.catalog.json").writeText(catalogJson) }

        pack()
        bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle)).contains("previews/$catalogId.catalog.json")
        assertThat(
            String(readZipEntry(bundle, "previews/$catalogId.catalog.json")!!, Charsets.UTF_8),
          )
          .isEqualTo(catalogJson)
      }

      test("composePreviewBundle packs the per-theme catalog-token sidecar") {
        val projectDir = createTestProject()

        // A `@ThemeCatalog` provider (annotation declared locally) yields a THEME_CATALOG sheet;
        // guards
        // theme sidecars being carried, not just CATALOG ones (#2179).
        val annDir =
          File(projectDir, "src/main/kotlin/ee/schimke/composeai/preview").apply { mkdirs() }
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
            """
              .trimIndent(),
          )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewsJson = File(projectDir, "build/compose-previews/previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val themeId =
          manifest.previews
            .first { it.params.kind == PreviewKind.THEME_CATALOG }
            .id
            .also { assertThat(it).isEqualTo("themecatalog__Brand_Light") }

        fun pack() {
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$themeId", "--build-cache")
            .withPluginClasspath()
            .build()
        }

        // Seed the per-theme sidecar as `CatalogTokenSidecar.writeResolved` would, then pack.
        val themeJson =
          """{"schema":"compose-preview-catalog-tokens/v1","previewId":"$themeId",""" +
            """"theme":"Brand Light","tokens":[{"label":"primary","kind":"COLOR",""" +
            """"color":{"hex":"#FFFF6F61","argb":-37023}}]}"""
        File(projectDir, "build/compose-previews/data/catalog-tokens")
          .apply { mkdirs() }
          .also { File(it, "$themeId.catalog.json").writeText(themeJson) }

        pack()
        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle)).contains("previews/$themeId.catalog.json")
        assertThat(String(readZipEntry(bundle, "previews/$themeId.catalog.json")!!, Charsets.UTF_8))
          .isEqualTo(themeJson)
      }

      test("composePreviewBundle re-packs when renders appear after a render-less pack") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        // `--build-cache`, asserting on content: if renders were untracked the second pack would
        // stay
        // render-less, which the content check catches regardless of outcome.
        fun pack() {
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--build-cache")
            .withPluginClasspath()
            .build()
        }

        // Pack once with no renders on disk: bundle is well-formed but bakes nothing.
        pack()
        var bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle).none { it.startsWith("previews/") }).isTrue()

        // Discover, seed a render, re-pack: tracked renders must invalidate the render-less bundle.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()
        val manifest =
          json.decodeFromString(
            PreviewManifest.serializer(),
            File(projectDir, "build/compose-previews/previews.json").readText(),
          )
        val redOutput = manifest.previews.first { it.id == redId }.captures.first().renderOutput
        val rendersDir = File(projectDir, "build/compose-previews/renders").apply { mkdirs() }
        File(rendersDir, redOutput.substringAfterLast('/')).writeBytes(solidPng(0x336699))

        pack()
        bundle = File(projectDir, "build/compose-previews/bundle.png")
        assertThat(listEntries(bundle)).contains("previews/$redId.png")
      }

      test("include-data-extensions carries the named report sidecars under extensions") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        // Discover, then inject a `dataExtensionReports` pointer and its report, mimicking an
        // extension's aggregate step. Pack runs exclude `composePreviewDiscover`, which would
        // otherwise
        // regenerate `previews.json` and drop the pointer.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewOutputDir = File(projectDir, "build/compose-previews")
        val previewsJson = File(previewOutputDir, "previews.json")
        val manifest = json.decodeFromString(PreviewManifest.serializer(), previewsJson.readText())
        val withReports =
          manifest.copy(dataExtensionReports = mapOf("a11y" to "accessibility.json"))
        previewsJson.writeText(json.encodeToString(PreviewManifest.serializer(), withReports))
        // A module-wide report keyed by previewId — entries for the cover (red) AND a non-selected
        // preview (blue). Carriage must slice it to the cover only.
        val blueId = "test.BlueKt.BlueBoxPreview"
        val reportBody =
          """{"module":":","entries":[""" +
            """{"previewId":"$redId","findings":[{"level":"warning"}]},""" +
            """{"previewId":"$blueId","findings":[{"level":"error"}]}]}"""
        File(previewOutputDir, "accessibility.json").writeText(reportBody)

        // Off by default: a plain pack must NOT carry the report even though the manifest names it.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments(
            "composePreviewBundle",
            "-PbundlePreviewIds=$redId",
            "-x",
            "composePreviewDiscover",
            "--stacktrace",
          )
          .withPluginClasspath()
          .build()
        val plainBundle = File(previewOutputDir, "bundle.png")
        assertThat(listEntries(plainBundle).none { it.startsWith("extensions/") }).isTrue()

        // Opt-in: the report is carried under extensions/<id>.json and recorded in the manifest.
        val result =
          GradleRunner.create()
            .withProjectDir(projectDir)
            .withArguments(
              "composePreviewBundle",
              "-PbundlePreviewIds=$redId",
              "-PbundleIncludeDataExtensions=true",
              "-x",
              "composePreviewDiscover",
              "--stacktrace",
            )
            .withPluginClasspath()
            .build()
        assertThat(result.task(":composePreviewBundle")?.outcome).isEqualTo(TaskOutcome.SUCCESS)

        val bundle = File(previewOutputDir, "bundle.png")
        assertThat(listEntries(bundle)).contains("extensions/a11y.json")
        // The carried report is sliced to the cover (red) preview, keeping top-level fields.
        val carriedReport =
          json
            .parseToJsonElement(
              readZipEntry(bundle, "extensions/a11y.json")!!.toString(Charsets.UTF_8),
            )
            .jsonObject
        val entryIds =
          carriedReport["entries"]!!.jsonArray.map {
            it.jsonObject["previewId"]!!.jsonPrimitive.content
          }
        assertThat(entryIds).containsExactly(redId)
        assertThat(carriedReport["module"]!!.jsonPrimitive.content).isEqualTo(":")

        val bundleManifest =
          json
            .parseToJsonElement(readZipEntry(bundle, "bundle.json")!!.toString(Charsets.UTF_8))
            .jsonObject
        assertThat(bundleManifest["schemaVersion"]!!.jsonPrimitive.int)
          .isEqualTo(BUNDLE_SCHEMA_VERSION)
        val carried = bundleManifest["dataExtensions"]!!.jsonArray
        assertThat(carried).hasSize(1)
        assertThat(carried.first().jsonObject["extensionId"]!!.jsonPrimitive.content)
          .isEqualTo("a11y")
        assertThat(carried.first().jsonObject["path"]!!.jsonPrimitive.content)
          .isEqualTo("extensions/a11y.json")

        // The bundled pointer is rewritten to the in-bundle path.
        val bundledPreviews =
          json.decodeFromString(
            PreviewManifest.serializer(),
            readZipEntry(bundle, "previews.json")!!.toString(Charsets.UTF_8),
          )
        assertThat(bundledPreviews.dataExtensionReports)
          .containsExactly("a11y", "extensions/a11y.json")
      }

      test("include-data-extensions falls back to the conventional report path") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        // Discover leaves `dataExtensionReports` empty; the pack must find `accessibility.json` via
        // the
        // conventional fallback.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewDiscover")
          .withPluginClasspath()
          .build()

        val previewOutputDir = File(projectDir, "build/compose-previews")
        File(previewOutputDir, "accessibility.json")
          .writeText("""{"module":":","entries":[{"previewId":"$redId","findings":[]}]}""")

        // No previews.json edit, so composePreviewDiscover stays up to date — no `-x` needed.
        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments(
            "composePreviewBundle",
            "-PbundlePreviewIds=$redId",
            "-PbundleIncludeDataExtensions=true",
            "--stacktrace",
          )
          .withPluginClasspath()
          .build()

        val bundle = File(previewOutputDir, "bundle.png")
        assertThat(listEntries(bundle)).contains("extensions/a11y.json")
        val carried =
          json
            .parseToJsonElement(readZipEntry(bundle, "bundle.json")!!.toString(Charsets.UTF_8))
            .jsonObject["dataExtensions"]!!
            .jsonArray
            .map { it.jsonObject["extensionId"]!!.jsonPrimitive.content }
        assertThat(carried).contains("a11y")
      }

      test("composePreviewBundle filters previews_json to selected ids") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val previewsJson = readZipEntry(bundle, "previews.json")
        assertThat(previewsJson).isNotNull()
        val manifest =
          json.decodeFromString(
            PreviewManifest.serializer(),
            previewsJson!!.toString(Charsets.UTF_8),
          )
        assertThat(manifest.previews.map { it.id }).containsExactly(redId)
      }

      test("minimization drops non-selected preview classes from the module jar") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val appJarBytes = readZipEntry(bundle, "classes/app.jar")
        assertThat(appJarBytes).isNotNull()

        val classesInAppJar = listEntries(appJarBytes!!).filter { it.endsWith(".class") }.toSet()
        // RedKt must be present (it's the selected preview's enclosing class).
        assertThat(classesInAppJar).contains("test/RedKt.class")
        // BlueKt must NOT be present — it's unreachable from RedBoxPreview's closure.
        assertThat(classesInAppJar).doesNotContain("test/BlueKt.class")
      }

      test("module runtime resources are packed into the app jar for a live re-render") {
        // Bundles must carry processed resources so a daemon can re-render previews that load
        // classpath
        // resources. Guards the config-cache trap where the configuration-time probe snapshot was
        // null
        // on a clean build; the execution-time collection fixes it.
        val projectDir = createTestProject()
        File(projectDir, "src/main/resources/data").apply { mkdirs() }
        File(projectDir, "src/main/resources/data/marker.txt").writeText("live-resource")
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId", "--stacktrace")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val appJarBytes = readZipEntry(bundle, "classes/app.jar")
        assertThat(appJarBytes).isNotNull()
        val entries = listEntries(appJarBytes!!)
        assertThat(entries).contains("data/marker.txt")
        assertThat(readZipEntry(appJarBytes, "data/marker.txt")!!.toString(Charsets.UTF_8))
          .isEqualTo("live-resource")
      }

      test("minimization report counts entry classes and dropped deps") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val reportBytes = readZipEntry(bundle, "report.json")
        assertThat(reportBytes).isNotNull()
        val report =
          json.decodeFromString(
            MinimizationReport.serializer(),
            reportBytes!!.toString(Charsets.UTF_8),
          )

        assertThat(report.entryClassFqns).containsExactly("test.RedKt")
        // Module: 1 kept (RedKt) out of 2 (RedKt + BlueKt).
        assertThat(report.moduleClasses.totalClasses).isEqualTo(2)
        assertThat(report.moduleClasses.reachableClasses).isEqualTo(1)
        // Deps: at least one Maven dep contributed reachable classes
        // (compose-runtime/ui/foundation).
        val kept = report.dependencies.count { it.kept }
        assertThat(kept).isGreaterThan(0)
        // At least one dependency was dropped; otherwise the closure is far too wide.
        val dropped = report.dependencies.count { !it.kept }
        assertThat(dropped).isGreaterThan(0)
      }

      test("bundle manifest lists Maven coordinates not inlined jars") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val bundleJsonBytes = readZipEntry(bundle, "bundle.json")
        assertThat(bundleJsonBytes).isNotNull()
        val classpathArray =
          json
            .parseToJsonElement(bundleJsonBytes!!.toString(Charsets.UTF_8))
            .jsonObject["classpath"]!!
            .jsonArray

        val kinds = classpathArray.map { it.jsonObject["kind"]!!.jsonPrimitive.content }
        // First entry is always the inlined consumer module.
        assertThat(kinds.first()).isEqualTo("module")
        // The rest should be Maven coords — synthetic test project has no project deps.
        val nonModuleKinds = kinds.drop(1).toSet()
        assertThat(nonModuleKinds).contains("maven")
        assertThat(nonModuleKinds).doesNotContain("project")

        // Spot-check at least one well-formed Maven entry (compose-runtime is a near-certainty).
        val mavenEntries = classpathArray.filter {
          it.jsonObject["kind"]!!.jsonPrimitive.content == "maven"
        }
        assertThat(mavenEntries).isNotEmpty()
        val first = mavenEntries.first().jsonObject
        assertThat(first["group"]!!.jsonPrimitive.content).isNotEmpty()
        assertThat(first["artifact"]!!.jsonPrimitive.content).isNotEmpty()
        assertThat(first["version"]!!.jsonPrimitive.content).isNotEmpty()
        assertThat(first["type"]!!.jsonPrimitive.content).isEqualTo("jar")
        // v4: every referenced (detached) coordinate carries a content hash so a player can verify
        // the
        // bytes after re-resolving from any source. 64 lowercase hex chars = SHA-256.
        val sha = first["sha256"]!!.jsonPrimitive.content
        assertThat(sha).matches("[0-9a-f]{64}")
      }

      test("bundle manifest records the extra repositories its coordinates need") {
        // Repositories are recorded (v9) so players can re-resolve coordinates from non-default
        // repos
        // (#4259 / #4265). `content { includeGroup }` targets an unused group so the repo is
        // declared
        // but never consulted.
        val projectDir = createTestProject()
        val settings = File(projectDir, "settings.gradle.kts")
        settings.appendText(
          """

          dependencyResolutionManagement {
              repositories {
                  maven {
                      url = uri("https://androidx.dev/snapshots/builds/16113093/artifacts/repository")
                      content { includeGroup("com.example.nothing") }
                  }
              }
          }
          """
            .trimIndent(),
        )

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=test.RedKt.RedBoxPreview")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val manifest =
          json
            .parseToJsonElement(readZipEntry(bundle, "bundle.json")!!.toString(Charsets.UTF_8))
            .jsonObject
        val repositories = manifest["repositories"]!!.jsonArray.map { it.jsonPrimitive.content }

        // The extra one, and not Central or Google, which every player already tries. Not an exact
        // list: CI's init scripts add mirrors to the build, and those are recorded too.
        assertThat(repositories)
          .contains("https://androidx.dev/snapshots/builds/16113093/artifacts/repository")
        assertThat(repositories)
          .containsNoneOf(
            "https://repo1.maven.org/maven2",
            "https://repo.maven.apache.org/maven2",
            "https://dl.google.com/dl/android/maven2",
            "https://maven.google.com",
          )
      }

      test("embed-deps pack carries reachable jars in libs and marks resolution embedded") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments(
            "composePreviewBundle",
            "-PbundlePreviewIds=$redId",
            "-PbundleEmbedDeps=true",
          )
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val entries = listEntries(bundle)
        // Embedded mode carries the reachable third-party jars inside the bundle's `libs/`.
        val libsEntries = entries.filter { it.startsWith("libs/") && it.endsWith(".jar") }
        assertThat(libsEntries).isNotEmpty()

        val manifest =
          json
            .parseToJsonElement(readZipEntry(bundle, "bundle.json")!!.toString(Charsets.UTF_8))
            .jsonObject
        // Compare against the schema constant so version bumps don't stale this.
        assertThat(manifest["schemaVersion"]!!.jsonPrimitive.int).isEqualTo(BUNDLE_SCHEMA_VERSION)
        assertThat(manifest["resolution"]!!.jsonPrimitive.content).isEqualTo("embedded")
        assertThat(manifest["producer"]!!.jsonPrimitive.content).isEqualTo("gradle")

        val kinds =
          manifest["classpath"]!!.jsonArray.map { it.jsonObject["kind"]!!.jsonPrimitive.content }
        // First entry is still the inlined consumer module; the third-party deps are now
        // `embedded`,
        // not `maven` — that's the whole point of the mode.
        assertThat(kinds.first()).isEqualTo("module")
        assertThat(kinds).contains("embedded")
        assertThat(kinds).doesNotContain("maven")

        // Every `embedded` entry's `inlinedAs` must point at a real `libs/` zip entry.
        val embeddedPaths =
          manifest["classpath"]!!
            .jsonArray
            .filter { it.jsonObject["kind"]!!.jsonPrimitive.content == "embedded" }
            .map { it.jsonObject["inlinedAs"]!!.jsonPrimitive.content }
        assertThat(embeddedPaths).isNotEmpty()
        assertThat(entries).containsAtLeastElementsIn(embeddedPaths)
      }

      test("default pack stays coordinates with no libs directory") {
        val projectDir = createTestProject()
        val redId = "test.RedKt.RedBoxPreview"

        GradleRunner.create()
          .withProjectDir(projectDir)
          .withArguments("composePreviewBundle", "-PbundlePreviewIds=$redId")
          .withPluginClasspath()
          .build()

        val bundle = File(projectDir, "build/compose-previews/bundle.png")
        val manifest =
          json
            .parseToJsonElement(readZipEntry(bundle, "bundle.json")!!.toString(Charsets.UTF_8))
            .jsonObject
        assertThat(manifest["resolution"]!!.jsonPrimitive.content).isEqualTo("coordinates")
        assertThat(listEntries(bundle).filter { it.startsWith("libs/") }).isEmpty()
      }
    }
}
