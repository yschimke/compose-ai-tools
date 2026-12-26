package ee.schimke.composeai.wear.preview

import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite

// Apart from the contents: Robolectric loads those again in its own class loader, where a suite
// declared beside them would register a second time.

val HostFramedWearWidgetDocumentTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 35 }) {
    robolectricTestSuite<HostFramedWearWidgetDocumentTestContent>("SDK 35")
  }

val CapturingWearWidgetPreviewTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 35 }) {
    robolectricTestSuite<CapturingWearWidgetPreviewTestContent>("SDK 35")
  }

val SeededWearWidgetPreviewTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 35 }) {
    robolectricTestSuite<SeededWearWidgetPreviewTestContent>("SDK 35")
  }
