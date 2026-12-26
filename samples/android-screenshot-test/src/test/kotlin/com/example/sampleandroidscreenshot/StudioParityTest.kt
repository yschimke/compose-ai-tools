package com.example.sampleandroidscreenshot

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.onlyIf
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

private val RENDERS_DIR = File("build/compose-previews/renders")

/**
 * Distinguishes "not applicable" from "broken": both look like missing Parity renders, so the build
 * says which (`studioParity.required`). Skipping whenever they are missing would silently retire
 * the gate if the `-P` flag were dropped from CI. Only the all-missing case is decided here; a
 * single missing fixture fails in the test.
 */
private fun parityApplies(): Boolean =
  System.getProperty("studioParity.required") == "true" ||
    RENDERS_DIR.list().orEmpty().any { it.startsWith("Parity") && it.endsWith(".png") }

/**
 * Studio parity gate: diffs our renderer's output against Android Studio's.
 *
 * References under `src/screenshotTestDebug/reference/` come from Google's
 * `com.android.compose.screenshot` plugin (Layoutlib, the engine behind Studio's preview pane) and
 * are committed, so the test needs no Studio or network. Regenerate after changing a fixture:
 * ```
 * ./gradlew -Pandroid.experimental.enableScreenshotTest=true \
 *   :samples:android-screenshot-test:updateDebugScreenshotTest
 * ```
 *
 * Both engines' sizes are pinned exactly per preview; known divergences are written down with their
 * cause so a fix flips the test. Rationale:
 * [docs/STUDIO_PARITY.md](../../../../../../../docs/STUDIO_PARITY.md). Same-size pairs are also
 * compared by fraction of differing pixels, separating text anti-aliasing noise (under 1%) from
 * layout divergence (20%+).
 */
val StudioParityTest by testSuite {
  testFixture {
    object {
      val referenceDir = File("src/screenshotTestDebug/reference")
      val reportDir = File("build/studio-parity")

      /**
       * Layoutlib's rounding, for reference while reading the table: an explicit fixed axis rounds
       * half-up (`dp × density + 0.5`) while catalog device frames keep their resolved pixel sizes.
       */
      val expectations =
        mapOf(
          // --- agree exactly on geometry ---------------------------------------------------------
          // Wrapped axes: both measure the probe's intrinsic 160×80dp at 2.625×.
          "ParityWrapPreview" to Parity(420 to 210, 420 to 210, maxDiffFraction = 0.01),
          // Device frames resolve to whole pixels, so the rounding rules can't diverge.
          "ParityPhoneDevicePreview" to Parity(1080 to 2340, 1080 to 2340, maxDiffFraction = 0.01),
          "ParityDeviceSpecPreview" to Parity(720 to 1280, 720 to 1280, maxDiffFraction = 0.01),

          // Explicit fixed axes use Studio's half-up pixel rounding.
          "ParityDayPreview" to Parity(525 to 263, 525 to 263),
          "ParityNightPreview" to Parity(525 to 263, 525 to 263),
          "ParityFontScalePreview" to Parity(525 to 263, 525 to 263),
          "ParityLocalePreview" to Parity(525 to 263, 525 to 263),
          "ParityBackgroundPreview" to Parity(315 to 158, 315 to 158),
          // Fixed frames measure content with tight constraints, so preferred-size children fill
          // the
          // requested frame just as they do in Studio.
          "ParityFixedPreview" to Parity(525 to 263, 525 to 263),
          "ParityFixedWidthPreview" to Parity(630 to 210, 630 to 210),
          // Round Wear device previews are circularly clipped with transparent corners.
          "ParityWearDevicePreview" to Parity(384 to 384, 384 to 384),
          // Defaulted value parameters compile to a `$default` bridge; the point is that both
          // engines
          // find the preview. Looser tolerance because glyph-edge noise on this small frame is
          // ~2.5%,
          // all in the one text row.
          "ParityDefaultedParamsPreview" to Parity(154 to 163, 154 to 163, maxDiffFraction = 0.03),
        )

      /** `<Function>_<preview name>_<hash>_<index>.png` → function name. */
      fun collectReferences(): Map<String, File> =
        referenceDir
          .walkTopDown()
          .filter { it.isFile && it.extension == "png" }
          .mapNotNull { file ->
            // `\w` matches `_`, so a greedy group swallows the preview name and hash too — the
            // function name is the part before the *first* underscore.
            Regex("""^([A-Za-z0-9]+)_.*\.png$""").find(file.name)?.groupValues?.get(1)?.let {
              it to file
            }
          }
          .toMap()

      /** `<Function>_<sanitised preview name>.png` → function name. */
      fun collectOurRenders(): Map<String, File> =
        (RENDERS_DIR.listFiles() ?: emptyArray())
          .filter { it.extension == "png" }
          .associateBy { it.name.substringBefore('_') }

      /**
       * Fraction of pixels differing by more than a rasterisation-noise threshold on any channel.
       */
      fun differingFraction(a: BufferedImage, b: BufferedImage): Double {
        var differing = 0L
        for (y in 0 until a.height) {
          for (x in 0 until a.width) {
            val p = a.getRGB(x, y)
            val q = b.getRGB(x, y)
            if (p == q) continue
            val delta =
              maxOf(
                kotlin.math.abs(((p shr 16) and 0xff) - ((q shr 16) and 0xff)),
                kotlin.math.abs(((p shr 8) and 0xff) - ((q shr 8) and 0xff)),
                kotlin.math.abs((p and 0xff) - (q and 0xff)),
                kotlin.math.abs(((p ushr 24) and 0xff) - ((q ushr 24) and 0xff)),
              )
            if (delta > 8) differing++
          }
        }
        return differing.toDouble() / (a.width.toLong() * a.height).toDouble()
      }

      /** Layoutlib on the left, ours on the right — the artifact a reviewer actually looks at. */
      fun writeSideBySide(name: String, a: BufferedImage, b: BufferedImage) {
        val gap = 16
        val width = a.width + b.width + gap * 3
        val height = maxOf(a.height, b.height) + gap * 2
        val sheet = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g = sheet.createGraphics()
        g.color = java.awt.Color.WHITE
        g.fillRect(0, 0, width, height)
        g.drawImage(a, gap, gap, null)
        g.drawImage(b, gap * 2 + a.width, gap, null)
        g.dispose()
        ImageIO.write(sheet, "png", File(reportDir, "$name.png"))
      }

      fun BufferedImage.size() = "${width}x$height"

      fun Pair<Int, Int>.pretty() = "${first}x$second"

      fun percent(fraction: Double) = "%.1f%%".format(fraction * 100)
    }
  }
    .asContextForEach {
      test(
        "our renders match Android Studio's Layoutlib output, or diverge only in known ways",
        testConfig = onlyIf(parityApplies()),
      ) {
        val references = collectReferences()
        val ours = collectOurRenders()
        assertThat(ours.keys.any { it.startsWith("Parity") }).isTrue()
        assertThat(references.keys).isNotEmpty()

        reportDir.mkdirs()
        val failures = mutableListOf<String>()

        expectations.forEach { (name, expected) ->
          val reference = references[name]
          val our = ours[name]
          if (reference == null) {
            failures += "$name: no Layoutlib reference (regenerate with updateDebugScreenshotTest)"
            return@forEach
          }
          if (our == null) {
            failures += "$name: our renderer produced no PNG"
            return@forEach
          }
          val a = ImageIO.read(reference)
          val b = ImageIO.read(our)
          writeSideBySide(name, a, b)

          if ((a.width to a.height) != expected.layoutlib) {
            failures +=
              "$name: Layoutlib rendered ${a.size()}, expected ${expected.layoutlib.pretty()}"
          }
          if ((b.width to b.height) != expected.ours) {
            failures +=
              "$name: our renderer produced ${b.size()}, expected ${expected.ours.pretty()}"
          }
          if (a.width == b.width && a.height == b.height) {
            val fraction = differingFraction(a, b)
            if (fraction > expected.maxDiffFraction) {
              failures +=
                "$name: ${percent(fraction)} of pixels differ from Layoutlib, allowed " +
                  percent(expected.maxDiffFraction)
            }
          }
        }

        // A fixture added to [StudioParityMatrix] without an entry here would otherwise be rendered
        // by
        // both engines and compared by neither.
        val unexpected = references.keys.filter { it.startsWith("Parity") } - expectations.keys
        if (unexpected.isNotEmpty()) {
          failures += "no parity expectation declared for: ${unexpected.sorted()}"
        }

        assertThat(failures).isEmpty()
      }

      test("the known divergences are still exactly the ones we have written down") {
        // Guards the table itself: if a renderer fix closes a divergence, the entry above must be
        // updated in the same change rather than left claiming a difference that no longer exists.
        val declared = expectations.filterValues { it.divergence != null }.keys
        assertThat(declared).isEmpty()
      }
    }
}

/** What we expect of one preview when rendered by both engines. */
private data class Parity(
  val layoutlib: Pair<Int, Int>,
  val ours: Pair<Int, Int>,
  /** Max fraction of differing pixels, when both engines agree on size. */
  val maxDiffFraction: Double = 0.02,
  /** Non-null when the two engines are known to disagree — the reason, and its issue. */
  val divergence: String? = null,
)
