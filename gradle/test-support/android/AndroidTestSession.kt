package ee.schimke.composeai.testsupport

import de.infix.testBalloon.framework.core.TestSession
import de.infix.testBalloon.framework.core.testScope

/**
 * For an Android module's unit tests, one at a time and in real time: Robolectric has one main
 * thread, and its class loader and `TestScope` don't agree on kotlinx-coroutines-test.
 */
internal class AndroidTestSession :
  TestSession(testConfig = DefaultConfiguration.testScope(isEnabled = false))
