package com.example.designcatalogwearm3

import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite

// Apart from the contents: Robolectric loads those again in its own class loader, where a suite
// declared beside them would register a second time.

val CatalogInteractivityTest by
  testSuite(testConfig = TestConfig.robolectric { sdk = 35 }) {
    robolectricTestSuite<CatalogInteractivityTestContent>("SDK 35")
  }
