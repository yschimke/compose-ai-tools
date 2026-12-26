package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*

val ResourceXmlClassifierTest by testSuite {
  test("vector tag classifies as VECTOR") {
    val xml =
      """
      <vector xmlns:android="http://schemas.android.com/apk/res/android"
          android:width="48dp" android:height="48dp"
          android:viewportWidth="48" android:viewportHeight="48">
        <path android:pathData="M0,0 L48,0 L48,48 L0,48 Z" android:fillColor="#FF0000" />
      </vector>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream())).isEqualTo(ResourceType.VECTOR)
  }

  test("animated-vector tag classifies as ANIMATED_VECTOR") {
    val xml =
      """
      <animated-vector xmlns:android="http://schemas.android.com/apk/res/android"
          xmlns:aapt="http://schemas.android.com/aapt">
        <aapt:attr name="android:drawable">
          <vector android:width="24dp" android:height="24dp"
              android:viewportWidth="24" android:viewportHeight="24" />
        </aapt:attr>
      </animated-vector>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream()))
      .isEqualTo(ResourceType.ANIMATED_VECTOR)
  }

  test("adaptive-icon tag classifies as ADAPTIVE_ICON") {
    val xml =
      """
      <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/ic_launcher_background" />
        <foreground android:drawable="@drawable/ic_launcher_foreground" />
      </adaptive-icon>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream()))
      .isEqualTo(ResourceType.ADAPTIVE_ICON)
  }

  test("adaptive-icon with monochrome layer is detected") {
    val xml =
      """
      <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/ic_launcher_background" />
        <foreground android:drawable="@drawable/ic_launcher_foreground" />
        <monochrome android:drawable="@drawable/ic_launcher_foreground" />
      </adaptive-icon>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.hasMonochromeLayer(xml.byteInputStream())).isTrue()
  }

  test("adaptive-icon without monochrome layer is not detected") {
    val xml =
      """
      <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/ic_launcher_background" />
        <foreground android:drawable="@drawable/ic_launcher_foreground" />
      </adaptive-icon>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.hasMonochromeLayer(xml.byteInputStream())).isFalse()
  }

  test("hasMonochromeLayer is false for non-adaptive-icon roots") {
    val xml = "<vector><monochrome /></vector>"
    assertThat(ResourceXmlClassifier.hasMonochromeLayer(xml.byteInputStream())).isFalse()
  }

  test("hasMonochromeLayer is false for malformed xml") {
    assertThat(ResourceXmlClassifier.hasMonochromeLayer("<adaptive-icon this is".byteInputStream()))
      .isFalse()
  }

  test("unknown root tag returns null") {
    val xml = """<shape xmlns:android="http://schemas.android.com/apk/res/android" />"""
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream())).isNull()
  }

  test("selector returns null - out of scope for initial catalogue") {
    val xml =
      """
      <selector xmlns:android="http://schemas.android.com/apk/res/android">
        <item android:state_pressed="true" android:drawable="@color/black" />
        <item android:drawable="@color/white" />
      </selector>
      """
        .trimIndent()
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream())).isNull()
  }

  test("comments and whitespace in the prolog are skipped") {
    val xml = "<?xml version='1.0' encoding='utf-8'?>\n<!-- header -->\n\n<vector />"
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream())).isEqualTo(ResourceType.VECTOR)
  }

  test("empty input returns null") {
    assertThat(ResourceXmlClassifier.classify("".byteInputStream())).isNull()
  }

  test("malformed xml returns null instead of throwing") {
    val xml = "<vector this is not valid"
    assertThat(ResourceXmlClassifier.classify(xml.byteInputStream())).isNull()
  }
}
