package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** `bundle render`'s Android flags, which a Bazel `compose_preview` render passes. */
val BundleRenderAndroidFlagsTest by testSuite {
  test("clock packages split trim and drop blanks and duplicates") {
    assertEquals(
      listOf("com.example.app.", "com.example.lib."),
      bundleRenderClockPackages(" com.example.app., ,com.example.lib.,com.example.app.,."),
    )
  }

  test("absent or blank clock packages pin nothing") {
    assertEquals(emptyList(), bundleRenderClockPackages(null))
    assertEquals(emptyList(), bundleRenderClockPackages(""))
  }

  test("the bundle path stays the first positional with the android flags before it") {
    val args =
      listOf(
        "--android-sdk",
        "36",
        "--android-jar",
        "sdk/android.jar",
        "--clock-packages",
        "com.example.",
        "out/ui.bundle.png",
        "--output",
        "out/renders",
      )
    assertEquals("out/ui.bundle.png", CliFlags.firstPositional(args))
  }

  for (flag in listOf("--android-sdk", "--android-jar", "--clock-packages")) {
    test("the android flags are known bundle options: $flag") {
      assertTrue(flag in CliFlags.VALUE_FLAGS, flag)
    }
  }
}
