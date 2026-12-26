package ee.schimke.composeai.testsupport

import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.disable

/** For a suite or test that only runs where [condition] holds: reported as skipped elsewhere. */
internal fun onlyIf(condition: Boolean): TestConfig =
  if (condition) TestConfig else TestConfig.disable()

/** For a test that runs a shell script or a POSIX tool. */
internal val posixOnly: TestConfig =
  onlyIf(!System.getProperty("os.name").orEmpty().startsWith("Windows"))
