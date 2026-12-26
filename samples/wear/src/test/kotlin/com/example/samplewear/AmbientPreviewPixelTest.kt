package com.example.samplewear

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import java.io.File

/**
 * `@AmbientPreview` must drive `LocalAmbientModeManager` through the renderer: the Interactive and
 * Ambient renders must differ. Catches the override not being honoured, the annotation being
 * dropped by discovery, or the sample no longer reading the manager.
 */
val AmbientPreviewPixelTest by testSuite {
  testFixture {
    object {
      val rendersDir = File("build/compose-previews/renders")

      val interactivePng =
        renderFile(rendersDir, "AmbientStatusInteractivePreview_Ambient_body_interactive")

      val ambientPng = renderFile(rendersDir, "AmbientStatusAmbientPreview_Ambient_body_ambient")
    }
  }
    .asContextForEach {
      /**
       * Both PNGs must exist and differ — same composition body, the only difference is the
       * `@AmbientPreview` annotation on one of them. If they hash-match, the renderer didn't apply
       * the connector's `AmbientOverrideExtension` for the annotated variant and the body fell back
       * to `AmbientMode.Interactive` for both.
       */
      test("Interactive and Ambient renders differ") {
        assertThat(interactivePng.exists()).isTrue()
        assertThat(ambientPng.exists()).isTrue()

        val interactiveHash = interactivePng.readBytes().contentHashCode()
        val ambientHash = ambientPng.readBytes().contentHashCode()
        assertThat(interactiveHash).isNotEqualTo(ambientHash)
      }
    }
}
