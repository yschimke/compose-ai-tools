package com.example.samplewear

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import java.io.File

/**
 * End-to-end verification that a clean component can expose its public one-handed-gesture indicator
 * state for deterministic preview capture. Reads the files produced by
 * `:samples:wear:composePreviewRenderAll` (wired in via `composePreview { renderBeforeUnitTests =
 * true }`) and pixel-asserts that the hint-off vs hint-on renders differ.
 *
 * The two previews render the same `MediaGestureScreen`: one at rest and one with `showIndicators =
 * true`. Both paths use `OneHandedGestureClickIndicatorState.showIndicator()`; there is no
 * alternate hint UI to overlap the button content.
 */
val GestureHintPreviewPixelTest by testSuite {
  testFixture {
    object {
      val rendersDir = File("build/compose-previews/renders")
      val hintOffPng = renderFile(rendersDir, "MediaGestureScreenPreview_Media_hints_off")

      val hintOnPng =
        renderFile(rendersDir, "MediaGestureScreenHintPreview_Media_hints_on", "_TIME_800ms")
    }
  }
    .asContextForEach {
      test("hint-off and hint-on renders differ") {
        assertThat(hintOffPng.exists()).isTrue()
        assertThat(hintOnPng.exists()).isTrue()

        val offHash = hintOffPng.readBytes().contentHashCode()
        val onHash = hintOnPng.readBytes().contentHashCode()
        assertThat(offHash).isNotEqualTo(onHash)
      }
    }
}
