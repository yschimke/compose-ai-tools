package ee.schimke.composeai.testsupport

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.TestSession
import de.infix.testBalloon.framework.core.coroutineContext
import de.infix.testBalloon.framework.core.testScope
import kotlinx.coroutines.Dispatchers

/**
 * Compiled into every module's tests: they all run concurrently, in real time. A suite that changes
 * something the whole JVM shares, such as `System.out` or a system property, asks for `compartment
 * = { TestCompartment.Sequential }`, where nothing runs beside it.
 *
 * Tests block on files, processes and sockets, so they run on IO threads and leave
 * `Dispatchers.Default` to the code under test.
 */
internal class ComposeAiTestSession :
  TestSession(
    testConfig =
      DefaultConfiguration.coroutineContext(
          Dispatchers.IO.limitedParallelism(maxOf(2, Runtime.getRuntime().availableProcessors())),
        )
        .testScope(isEnabled = false),
    defaultCompartment = { TestCompartment.Concurrent },
  )
