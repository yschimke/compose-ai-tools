package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

val KmpAndroidSiblingTargetTest by testSuite {
  test("androidx desktop sibling maps to android sibling") {
    assertThat(
        AndroidPreviewSupport.kmpAndroidSiblingName(
          "androidx.lifecycle",
          "lifecycle-viewmodel-desktop",
        ),
      )
      .isEqualTo("lifecycle-viewmodel-android")
  }

  test("androidx jvmstubs sibling maps to android sibling") {
    assertThat(
        AndroidPreviewSupport.kmpAndroidSiblingName("androidx.savedstate", "savedstate-jvmstubs"),
      )
      .isEqualTo("savedstate-android")
  }

  test("jetbrains compose desktop sibling maps to android sibling") {
    assertThat(
        AndroidPreviewSupport.kmpAndroidSiblingName("org.jetbrains.compose.ui", "ui-desktop"),
      )
      .isEqualTo("ui-android")
  }

  test("unscoped desktop artifact is not rewritten") {
    assertThat(
        AndroidPreviewSupport.kmpAndroidSiblingName(
          "org.jetbrains.kotlinx",
          "kotlinx-coroutines-swing-desktop",
        ),
      )
      .isNull()
  }

  test("non sibling artifact is not rewritten") {
    assertThat(
        AndroidPreviewSupport.kmpAndroidSiblingName(
          "org.jetbrains.compose.ui",
          "ui-tooling-preview",
        ),
      )
      .isNull()
  }
}
