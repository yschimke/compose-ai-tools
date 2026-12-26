package ee.schimke.composeai.plugin.tooling

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertNull

val AarManifestReaderTest by testSuite {
  test("reads package and integer minSdk") {
    val parsed =
      AarManifestReader.parse(
        """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="ai.koog.agents">
            <uses-sdk android:minSdkVersion="35" />
        </manifest>
        """
          .trimIndent(),
      )
    assertEquals("ai.koog.agents", parsed.packageName)
    assertEquals(35, parsed.minSdk)
  }

  test("missing uses-sdk yields null minSdk") {
    val parsed =
      AarManifestReader.parse(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example" />""",
      )
    assertEquals("com.example", parsed.packageName)
    assertNull(parsed.minSdk)
  }

  test("codename minSdk is treated as unknown") {
    val parsed =
      AarManifestReader.parse(
        """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example">
            <uses-sdk android:minSdkVersion="VanillaIceCream" />
        </manifest>
        """
          .trimIndent(),
      )
    assertNull(parsed.minSdk)
  }

  test("malformed xml does not throw") {
    val parsed = AarManifestReader.parse("not xml <<<")
    assertNull(parsed.packageName)
    assertNull(parsed.minSdk)
  }

  test("blank package is reported as null") {
    val parsed =
      AarManifestReader.parse(
        """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">
            <uses-sdk android:minSdkVersion="21" />
        </manifest>
        """
          .trimIndent(),
      )
    assertNull(parsed.packageName)
    assertEquals(21, parsed.minSdk)
  }
}
