package ee.schimke.composeai.plugin

import de.infix.testBalloon.framework.core.TestSession
import de.infix.testBalloon.framework.core.testScope

/** One test at a time, in real time: each runs a Gradle build of its own. */
internal class FunctionalTestSession :
  TestSession(testConfig = DefaultConfiguration.testScope(isEnabled = false))
