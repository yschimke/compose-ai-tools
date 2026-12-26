package ee.schimke.composeai.testsupport

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract
import org.opentest4j.TestAbortedException

/** Ends the running test and reports it as skipped, with [reason]. */
internal fun skipTest(reason: String): Nothing = throw TestAbortedException(reason)

/**
 * Reports the running test as skipped unless [condition] holds. For what only the test itself can
 * find out; where the answer is known beforehand, use `testConfig = onlyIf(…)`.
 */
@OptIn(ExperimentalContracts::class)
internal inline fun skipUnless(condition: Boolean, reason: () -> String = { "" }) {
  contract { returns() implies condition }
  if (!condition) skipTest(reason())
}
