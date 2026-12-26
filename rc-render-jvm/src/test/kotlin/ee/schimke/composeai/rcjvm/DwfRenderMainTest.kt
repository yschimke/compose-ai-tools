package ee.schimke.composeai.rcjvm

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.RemoteNamedValue
import ee.schimke.composeai.data.remotecompose.RemoteComposeDeclarationsPayload
import ee.schimke.composeai.rccreation.dwf.DwfVariables
import ee.schimke.composeai.rcplayer.runtime.RcNamedValue
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import kotlinx.serialization.json.Json
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image

val DwfRenderMainTest by testSuite {
  testFixture {
    object {
      val temp = TempFolder()
      val json = Json { ignoreUnknownKeys = true }

      fun pixelHash(bitmap: Bitmap): Long {
        var h = 1125899906842597L
        for (y in 0 until bitmap.height step 3) {
          for (x in 0 until bitmap.width step 3) {
            h = 31L * h + bitmap.getColor(x, y).toLong()
          }
        }
        return h
      }
    }
  }
    .closeWith {
      temp.close()
    }
    .asContextForEach {
      test("renders dwf preview with resources and emits rc and knob sidecars") {
        val root = temp.newFolder("dwf-preview")
        val resDir = File(root, "res").apply { mkdirs() }
        File(resDir, "values").mkdirs()
        File(resDir, "values/strings.xml")
          .writeText(
            """
            <resources>
              <string name="wf_subtitle">CHRONO</string>
            </resources>
            """
              .trimIndent(),
          )
        File(resDir, "values/colors.xml")
          .writeText(
            """
            <resources>
              <color name="dial_bg">#FF0D1420</color>
            </resources>
            """
              .trimIndent(),
          )
        File(resDir, "drawable").mkdirs()
        File(resDir, "drawable/ic_bolt.xml")
          .writeText(
            """
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
              <path android:fillColor="#FFFFC107" android:pathData="M7,2 L17,2 L13,10 L18,10 L9,22 L11,13 L6,13 Z" />
            </vector>
            """
              .trimIndent(),
          )
        File(resDir, "raw").mkdirs()
        File(resDir, "raw/watchface.xml")
          .writeText(
            """
            <WatchFace width="450" height="450" clipShape="CIRCLE">
              <Metadata key="PREVIEW_TIME" value="10:10:30" />
              <UserConfigurations>
                <ColorConfiguration id="accent" displayName="Accent" defaultValue="mint">
                  <ColorOption id="mint" displayName="Mint" colors="#FF00E676" />
                </ColorConfiguration>
                <BooleanConfiguration id="show_seconds" displayName="Show Seconds" defaultValue="true" />
              </UserConfigurations>
              <Scene backgroundColor="@color/dial_bg">
                <Variant mode="AMBIENT" target="backgroundColor" value="#FF000000" />
                <PartDraw x="16" y="16" width="418" height="418">
                  <Arc centerX="209" centerY="209" width="390" height="390" startAngle="0" endAngle="220">
                    <Transform target="endAngle" value="clamp([STEP_PERCENT] * 3.6, 0, 360)" />
                    <Stroke color="[CONFIGURATION.accent.0]" thickness="14" cap="ROUND" />
                  </Arc>
                </PartDraw>
                <PartImage x="209" y="56" width="32" height="32" resource="@drawable/ic_bolt" />
                <PartText x="125" y="96" width="200" height="36">
                  <Text align="CENTER">
                    <Font size="20" weight="BOLD" color="#FFB0BEC5">@string/wf_subtitle</Font>
                  </Text>
                </PartText>
                <DigitalClock x="105" y="140" width="240" height="60">
                  <TimeText format="HH:mm" hourFormat="TWENTY_FOUR" align="CENTER">
                    <Font size="44" weight="BOLD" color="#FFFFFFFF" />
                  </TimeText>
                </DigitalClock>
                <ComplicationSlot x="145" y="295" width="160" height="64" slotId="1"
                    supportedTypes="SHORT_TEXT RANGED_VALUE" defaultSystemProvider="STEP_COUNT"
                    defaultSystemProviderType="SHORT_TEXT">
                  <Complication type="SHORT_TEXT">
                    <PartText x="0" y="0" width="160" height="64">
                      <Text align="CENTER">
                        <Font size="24" color="#FF80CBC4">
                          <Parameter expression="[COMPLICATION.TEXT]" />
                        </Font>
                      </Text>
                    </PartText>
                  </Complication>
                </ComplicationSlot>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )

        val previewsRoot = File(root, "compose-previews").apply { mkdirs() }
        val previewsJson = File(previewsRoot, "previews.json")
        previewsJson.writeText(
          """
          {
            "previews": [
              {
                "id": "dwf__raw_watchface",
                "functionName": "watchface",
                "params": {
                  "name": "watchface",
                  "widthDp": 450,
                  "heightDp": 450,
                  "density": 1.0,
                  "dwfAssetPath": "raw/watchface.xml"
                },
                "captures": [
                  { "renderOutput": "dwf-renders/dwf__raw_watchface.png" }
                ]
              }
            ]
          }
          """
            .trimIndent(),
        )

        val outDir = File(previewsRoot, "dwf-renders")
        val count = renderDwfPreviews(previewsJson, outDir, listOf(resDir))
        assertThat(count).isEqualTo(1)

        val pngFile = File(outDir, "dwf__raw_watchface.png")
        val rcFile = File(outDir, "dwf__raw_watchface.rc")
        val knobsFile = File(outDir, "dwf__raw_watchface.remotecompose.json")
        assertThat(pngFile.isFile).isTrue()
        assertThat(rcFile.isFile).isTrue()
        assertThat(knobsFile.isFile).isTrue()

        val decodedImg = Image.makeFromEncoded(pngFile.readBytes())
        assertThat(decodedImg.width).isEqualTo(450)
        assertThat(decodedImg.height).isEqualTo(450)

        val payload = json.decodeFromString<RemoteComposeDeclarationsPayload>(knobsFile.readText())
        assertThat(payload.capturePlayer).isEqualTo("cmp-jvm")
        val byName = payload.declarations.associateBy { it.name }
        assertThat(byName[DwfVariables.IS_AMBIENT]?.default)
          .isEqualTo(RemoteNamedValue.BooleanValue(false))
        assertThat(byName[DwfVariables.colorThemeKey("accent", 0)]?.default)
          .isEqualTo(RemoteNamedValue.ColorValue("#FF00E676"))
        assertThat(byName[DwfVariables.STEP_COUNT]?.default)
          .isInstanceOf(RemoteNamedValue.IntValue::class.java)
        assertThat(byName[DwfVariables.complicationTextKey(1)]?.default)
          .isInstanceOf(RemoteNamedValue.StringValue::class.java)

        // Re-rendering the emitted .rc with a different theme color changes the pixels.
        val recoloredPng =
          renderDwfDocumentToPng(
            bytes = rcFile.readBytes(),
            widthPx = 450,
            heightPx = 450,
            seeds =
              mapOf(
                DwfVariables.colorThemeKey("accent", 0) to RcNamedValue.Color(0xFFFF1744.toInt()),
              ),
          )
        val bmpDefault = Bitmap.makeFromImage(decodedImg)
        val bmpRecolored = Bitmap.makeFromImage(Image.makeFromEncoded(recoloredPng))
        assertThat(pixelHash(bmpRecolored)).isNotEqualTo(pixelHash(bmpDefault))
      }

      test("compiles apk dwf directory to rc and manifest") {
        val workDir = temp.newFolder("apk-dwf")
        val wfDir = File(workDir, "watchfaces").apply { mkdirs() }
        File(wfDir, "chrono.xml")
          .writeText(
            """
            <WatchFace width="450" height="450" clipShape="CIRCLE">
              <Scene backgroundColor="#FF000000">
                <ComplicationSlot x="140" y="280" width="170" height="60" slotId="10"
                    supportedTypes="SHORT_TEXT RANGED_VALUE" defaultSystemProvider="WATCH_BATTERY"
                    defaultSystemProviderType="RANGED_VALUE">
                  <Complication type="RANGED_VALUE">
                    <PartText x="0" y="0" width="170" height="60">
                      <Text><Font size="22" color="#FFFFFFFF"><Parameter expression="[COMPLICATION.TEXT]" /></Font></Text>
                    </PartText>
                  </Complication>
                </ComplicationSlot>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )
        File(workDir, "watchfaces-input.json")
          .writeText(
            """[{"id":"com.example.wf/raw/chrono","label":"Chrono DWF","xmlFile":"watchfaces/chrono.xml"}]""",
          )

        val manifest = compileApkWatchFaces(workDir)
        assertThat(manifest.watchFaces).hasSize(1)
        val entry = manifest.watchFaces.single()
        assertThat(entry.id).isEqualTo("com.example.wf/raw/chrono")
        assertThat(entry.label).isEqualTo("Chrono DWF")
        assertThat(File(workDir, entry.rcFile).isFile).isTrue()
        assertThat(entry.slots).hasSize(1)
        assertThat(entry.slots.single().id).isEqualTo(10)
        assertThat(entry.slots.single().supportedTypes).containsExactly(3, 5).inOrder()
      }

      test("compiles apk dwf with overridable forecast weather variables") {
        val workDir = temp.newFolder("apk-dwf-weather")
        val wfDir = File(workDir, "watchfaces").apply { mkdirs() }
        File(wfDir, "weather_face.xml")
          .writeText(
            """
            <WatchFace width="450" height="450" clipShape="CIRCLE">
              <Scene backgroundColor="#FF000000">
                <PartText x="40" y="140" width="370" height="70">
                  <Text>
                    <Font size="44" color="#FFFFFFFF">
                      <Template>%d / %d<Parameter expression="[WEATHER.HOURS.1.TEMPERATURE]" /><Parameter expression="[WEATHER.DAYS.1.TEMPERATURE_HIGH]" /></Template>
                    </Font>
                  </Text>
                </PartText>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )

        val manifest = compileApkWatchFaces(workDir)
        val rcBytes = File(workDir, manifest.watchFaces.single().rcFile).readBytes()
        val defaultPng = renderDwfDocumentToPng(bytes = rcBytes, widthPx = 450, heightPx = 450)
        val overriddenPng =
          renderDwfDocumentToPng(
            bytes = rcBytes,
            widthPx = 450,
            heightPx = 450,
            seeds =
              mapOf(
                DwfVariables.weatherHourTemperatureKey(1) to RcNamedValue.FloatValue(5f),
                DwfVariables.weatherDayTempHighKey(1) to RcNamedValue.FloatValue(34f),
              ),
          )
        val bmpDefault = Bitmap.makeFromImage(Image.makeFromEncoded(defaultPng))
        val bmpOverridden = Bitmap.makeFromImage(Image.makeFromEncoded(overriddenPng))
        assertThat(pixelHash(bmpOverridden)).isNotEqualTo(pixelHash(bmpDefault))
      }

      test("renders part image with named tint color and dynamic alpha transform") {
        val workDir = temp.newFolder("apk-dwf-tint")
        val resDir = File(workDir, "res").apply { mkdirs() }
        val drawableDir = File(resDir, "drawable").apply { mkdirs() }
        val wfDir = File(workDir, "watchfaces").apply { mkdirs() }

        val whiteImg =
          java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        val g = whiteImg.createGraphics()
        g.color = java.awt.Color(255, 255, 255, 255)
        g.fillRect(0, 0, 64, 64)
        g.dispose()
        javax.imageio.ImageIO.write(whiteImg, "PNG", File(drawableDir, "logo.png"))

        File(wfDir, "tint_face.xml")
          .writeText(
            """
            <WatchFace width="450" height="450" clipShape="CIRCLE">
              <UserConfigurations>
                <ColorConfiguration id="accent" displayName="Accent" defaultValue="0">
                  <ColorOption id="0" displayName="Lime" colors="#BAFA08 #9099A6 #1B1E24" />
                  <ColorOption id="1" displayName="Cyan" colors="#0EDBFF #9099A6 #1B1E24" />
                </ColorConfiguration>
                <ListConfiguration id="showGroup" displayName="Show Group" defaultValue="0">
                  <ListOption id="0" displayName="Show" />
                  <ListOption id="1" displayName="Hide" />
                </ListConfiguration>
                <ListConfiguration id="showLogo" displayName="Show Logo" defaultValue="0">
                  <ListOption id="0" displayName="Show" />
                  <ListOption id="1" displayName="Hide" />
                </ListConfiguration>
              </UserConfigurations>
              <Scene backgroundColor="#FF000000">
                <Group x="100" y="100" width="250" height="250">
                  <Variant mode="AMBIENT" target="alpha" value="0" />
                  <Transform target="alpha" value="[CONFIGURATION.showGroup] == 0 ? 255 : 0" />
                  <PartImage x="0" y="0" width="250" height="250" tintColor="[CONFIGURATION.accent.0]">
                    <Variant mode="AMBIENT" target="alpha" value="0" />
                    <Transform target="alpha" value="[CONFIGURATION.showLogo] == 0 ? 255 : 0" />
                    <Image resource="logo" />
                  </PartImage>
                </Group>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )

        val manifest = compileApkWatchFaces(workDir)
        val rcBytes = File(workDir, manifest.watchFaces.single().rcFile).readBytes()
        val png = renderDwfDocumentToPng(bytes = rcBytes, widthPx = 450, heightPx = 450)
        val bmp = Bitmap.makeFromImage(Image.makeFromEncoded(png))
        val centerColor = bmp.getColor(225, 225)
        val r = (centerColor ushr 16) and 0xFF
        val gr = (centerColor ushr 8) and 0xFF
        val b = centerColor and 0xFF
        assertThat(r).isGreaterThan(150)
        assertThat(gr).isGreaterThan(220)
        assertThat(b).isLessThan(30)

        val cyanPng =
          renderDwfDocumentToPng(
            bytes = rcBytes,
            widthPx = 450,
            heightPx = 450,
            seeds = mapOf(DwfVariables.configKey("accent") to RcNamedValue.Integer(1)),
          )
        val cyanColor = Bitmap.makeFromImage(Image.makeFromEncoded(cyanPng)).getColor(225, 225)
        assertThat((cyanColor ushr 16) and 0xFF).isLessThan(30)
        assertThat((cyanColor ushr 8) and 0xFF).isGreaterThan(200)
        assertThat(cyanColor and 0xFF).isGreaterThan(220)
      }

      test("clips complication slot to bounding shape") {
        val workDir = temp.newFolder("dwf-comp-clip")
        val wfDir = File(workDir, "watchfaces").apply { mkdirs() }
        File(wfDir, "comp_clip.xml")
          .writeText(
            """
            <WatchFace width="450" height="450" clipShape="CIRCLE">
              <Scene backgroundColor="#FF000000">
                <ComplicationSlot x="175" y="175" width="100" height="100" slotId="1"
                    supportedTypes="SHORT_TEXT">
                  <DefaultProviderPolicy defaultSystemProvider="STEP_COUNT"
                      defaultSystemProviderType="SHORT_TEXT" />
                  <BoundingOval x="0" y="0" width="100" height="100" />
                  <Complication type="SHORT_TEXT">
                    <PartDraw x="0" y="0" width="100" height="100">
                      <Ellipse x="0" y="0" width="100" height="100">
                        <Stroke thickness="20" color="#FFFFFFFF" />
                      </Ellipse>
                    </PartDraw>
                  </Complication>
                </ComplicationSlot>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )

        val manifest = compileApkWatchFaces(workDir)
        val rcBytes = File(workDir, manifest.watchFaces.single().rcFile).readBytes()
        val png = renderDwfDocumentToPng(bytes = rcBytes, widthPx = 450, heightPx = 450)
        val bmp = Bitmap.makeFromImage(Image.makeFromEncoded(png))

        // Inside the 100x100 oval's inner 10px stroke ring (x=178, y=225 -> 3px inside left edge):
        // white.
        assertThat(bmp.getColor(178, 225) and 0xFF).isGreaterThan(200)
        // Outside the 100x100 oval (x=171, y=225 -> 4px outside left edge, within 10px
        // half-stroke):
        // clipped to black.
        assertThat(bmp.getColor(171, 225) and 0xFF).isLessThan(20)
      }

      test("system provider complication draws default bullseye icon") {
        val workDir = temp.newFolder("dwf-mono-default")
        val wfDir = File(workDir, "watchfaces").apply { mkdirs() }
        File(wfDir, "mono_default.xml")
          .writeText(
            """
            <WatchFace width="450" height="450">
              <Scene backgroundColor="#FF000000">
                <ComplicationSlot x="177" y="177" width="96" height="96" slotId="1"
                    supportedTypes="SHORT_TEXT">
                  <DefaultProviderPolicy defaultSystemProvider="STEP_COUNT"
                      defaultSystemProviderType="SHORT_TEXT" />
                  <BoundingBox x="0" y="0" width="96" height="96" />
                  <Complication type="SHORT_TEXT">
                    <PartImage x="0" y="0" width="96" height="96">
                      <Image resource="[COMPLICATION.MONOCHROMATIC_IMAGE]" />
                    </PartImage>
                  </Complication>
                </ComplicationSlot>
              </Scene>
            </WatchFace>
            """
              .trimIndent(),
          )

        val manifest = compileApkWatchFaces(workDir)
        val rcBytes = File(workDir, manifest.watchFaces.single().rcFile).readBytes()
        val png = renderDwfDocumentToPng(bytes = rcBytes, widthPx = 450, heightPx = 450)
        val bmp = Bitmap.makeFromImage(Image.makeFromEncoded(png))

        // The 48px icon is drawn at 2x; its centre is (225, 225).
        // Centre dot (radius 7 -> 14px): white.
        assertThat(bmp.getColor(225, 225) and 0xFF).isGreaterThan(200)
        // Gap between dot and ring (radius 10 -> 20px): black.
        assertThat(bmp.getColor(245, 225) and 0xFF).isLessThan(40)
        // Ring on the diagonal (radius 15 -> 30px): white.
        assertThat(bmp.getColor(246, 246) and 0xFF).isGreaterThan(200)
      }

      test("resolves custom font bytes and skips system families") {
        val resDir = temp.newFolder("res-font")
        val fontDir = File(resDir, "font").apply { mkdirs() }
        val bytes = byteArrayOf(0x00, 0x01, 0x00, 0x00)
        File(fontDir, "digital7.ttf").writeBytes(bytes)

        val resolver = DwfResourceDirectoryResolver(listOf(resDir))
        assertThat(resolver.resolveFontFamily("digital7")).isEqualTo("digital7")
        assertThat(resolver.resolveFontBytes("digital7")).isEqualTo(bytes)
        assertThat(resolver.resolveFontBytes("@font/digital7")).isEqualTo(bytes)
        assertThat(resolver.resolveFontBytes("SYNC_TO_DEVICE")).isNull()
      }

      test("serves the watch faces own fonts to the player") {
        val resDir = temp.newFolder("res-own-font")
        File(resDir, "font").mkdirs()
        File(resDir, "font/digital7.ttf").writeBytes(byteArrayOf(0x00, 0x01, 0x00, 0x00))
        val base =
          object : ee.schimke.composeai.rcplayer.compose.RcTypefaceLoader {
            override val families: Set<String> = setOf("Roboto Flex")

            override fun typeface(
              family: String,
              variations: ee.schimke.composeai.rcplayer.compose.RcFontVariations?,
            ): androidx.compose.ui.text.font.FontFamily =
              androidx.compose.ui.text.font.FontFamily.Monospace
          }

        val loader = DwfResourceTypefaces(listOf(resDir), base)

        // `<Font family="digital7">` compiles to `RemoteTypeface.Named("digital7")`; the player
        // must
        // find that name, or it draws the system face.
        assertThat(loader.families).containsExactly("Roboto Flex", "digital7")
        val own = loader.typeface("digital7", null)
        assertThat(own).isInstanceOf(androidx.compose.ui.text.font.FontListFontFamily::class.java)
        val font = (own as androidx.compose.ui.text.font.FontListFontFamily).fonts.single()
        assertThat((font as androidx.compose.ui.text.platform.LoadedFont).identity)
          .isEqualTo("dwf-res:digital7")
        assertThat(
            loader.typeface("@font/digital7", null),
          )
          .isSameInstanceAs(own)
        // Everything else is the base loader's.
        assertThat(
            loader.typeface("Roboto Flex", null),
          )
          .isEqualTo(androidx.compose.ui.text.font.FontFamily.Monospace)
      }

      test("single face mode seeds typed named value overrides") {
        val dir = temp.newFolder("single-face")
        val xml = File(dir, "watchface.xml")
        xml.writeText(
          """
          <WatchFace width="450" height="450"><Scene backgroundColor="#FF000000">
            <PartDraw x="0" y="0" width="450" height="450">
              <Variant mode="AMBIENT" target="alpha" value="0"/>
              <Rectangle x="150" y="150" width="100" height="100"><Fill color="#FFFFFFFF"/></Rectangle>
            </PartDraw>
            <Group x="0" y="0" width="450" height="450">
              <Condition><Expressions><Expression name="hr">[HEART_RATE] &gt; 100</Expression></Expressions>
                <Compare expression="hr"><PartDraw x="0" y="0" width="450" height="450"><Rectangle x="300" y="150" width="50" height="50"><Fill color="#FFFF0000"/></Rectangle></PartDraw></Compare>
              </Condition>
            </Group>
          </Scene></WatchFace>
          """
            .trimIndent(),
        )
        fun render(vararg set: String): Bitmap =
          Bitmap.makeFromImage(
            Image.makeFromEncoded(
              renderDwfFaceFile(xml, emptyList(), parseDwfSetArgs(set.toList())).png,
            ),
          )
        val base = render()
        assertThat(base.getColor(200, 200) and 0xFFFFFF).isEqualTo(0xFFFFFF)
        assertThat(base.getColor(320, 170) and 0xFFFFFF).isEqualTo(0)
        val ambient = render("dwf.is_ambient=true")
        assertThat(ambient.getColor(200, 200) and 0xFFFFFF).isEqualTo(0)
        val hr = render("metrics.heart_rate=120")
        assertThat(hr.getColor(320, 170) and 0xFFFFFF).isEqualTo(0xFF0000)

        val unknown =
          runCatching { render("dwf.no_such_value=1") }.exceptionOrNull() as IllegalStateException
        assertThat(unknown.message).contains("does not declare 'dwf.no_such_value'")
        assertThat(unknown.message).contains("dwf.is_ambient")
        val badValue = runCatching { render("metrics.heart_rate=fast") }.exceptionOrNull()
        assertThat(badValue).isInstanceOf(IllegalStateException::class.java)
      }
    }
}
