package ee.schimke.composeai.guidelines

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.guidelines.protocol.GuidelineEvidenceNeedV1

val WidgetFontScaleCapTest by testSuite {
  testFixture {
    object {
      val wearWidget =
        PreviewSubject(
          previewId = "w",
          surface = GuidelineSurfaces.WIDGET,
          profile = GuidelineSurfaces.WEAR_WIDGETS_PROFILE,
        )

      val launcherWidget = PreviewSubject(previewId = "l", surface = GuidelineSurfaces.WIDGET)
      val screen = PreviewSubject(previewId = "s", surface = GuidelineSurfaces.SCREEN)

      fun need(fontScale: Double?) =
        GuidelineEvidenceNeedV1.Builder(GuidelineEvidenceNeedV1.KIND_RENDER)
          .apply {
            this.fontScale = fontScale
            reason = "text at a large font scale"
          }
          .build()
    }
  }
    .asContextForEach {
      test("a widget's check scale is lower on Wear than elsewhere") {
        assertThat(
            GuidelineSurfaces.checkFontScale(
              GuidelineSurfaces.WIDGET,
              GuidelineSurfaces.WEAR_WIDGETS_PROFILE,
            ),
          )
          .isEqualTo(1.24)
        assertThat(GuidelineSurfaces.checkFontScale(GuidelineSurfaces.WIDGET, null)).isEqualTo(1.5)
        assertThat(GuidelineSurfaces.checkFontScale(GuidelineSurfaces.SCREEN, null)).isNull()
      }

      test("a render need past a widget's check scale is held to it, and nothing else changes") {
        // The triage's large-font offer asks for 1.5x; a model may ask for 2x.
        assertThat(need(1.5).cappedFor(wearWidget).fontScale).isEqualTo(1.24)
        assertThat(need(2.0).cappedFor(launcherWidget).fontScale).isEqualTo(1.5)
        assertThat(need(2.0).cappedFor(wearWidget).reason).isEqualTo("text at a large font scale")
      }

      test("needs within the check scale, without a font scale, or for a screen pass unchanged") {
        val within = need(1.1)
        assertThat(within.cappedFor(wearWidget)).isSameInstanceAs(within)
        val none = need(null)
        assertThat(none.cappedFor(wearWidget)).isSameInstanceAs(none)
        val large = need(2.0)
        assertThat(large.cappedFor(screen)).isSameInstanceAs(large)
      }
    }
}
