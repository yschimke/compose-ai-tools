package ee.schimke.composeai.preview.splash

import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite

// Apart from the contents: Robolectric loads those again in its own class loader, where a suite
// declared beside them would register a second time.

val AnimatedSplashScreenSurfaceTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 33 }) {
    robolectricTestSuite<AnimatedSplashScreenSurfaceTestContent>("SDK 33")
  }

val SplashScreenSurfaceTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 33 }) {
    robolectricTestSuite<SplashScreenSurfaceTestContent>("SDK 33")
  }
