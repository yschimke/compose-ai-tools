package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

val XrPinnedVersionsTest by testSuite {
  test("bakes independent XR component pins into the plugin") {
    assertThat(XrFakeVersions.renderer).matches("\\d+\\.\\d+\\.\\d+.*")
    assertThat(XrFakeVersions.composite).matches("\\d+\\.\\d+\\.\\d+.*")
  }
}
