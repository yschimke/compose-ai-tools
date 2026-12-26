package ee.schimke.composeai.bundle

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

val TrustStoreRunnerTest by testSuite {
  test("a guest entry requires the guest, and narrows a broader entry rather than widening") {
    val store =
      TrustStore(
        branches =
          listOf(
            TrustedBranch("yschimke/*", "design-artifacts/*"),
            TrustedBranch("yschimke/imports-out", "design-artifacts/*", TrustedBranch.RUNNER_GUEST),
          ),
      )
    assertTrue(store.trustsBranch("yschimke/imports-out", "design-artifacts/x"))
    assertTrue(store.requiresGuest("yschimke/imports-out", "design-artifacts/x"))
    assertFalse(store.requiresGuest("yschimke/m3-catalog-out", "design-artifacts/x"))
  }

  test("the runner round-trips and a null runner stays off the page") {
    val store =
      TrustStore(
        branches =
          listOf(
            TrustedBranch("a/b", "*"),
            TrustedBranch("c/d", "*", TrustedBranch.RUNNER_GUEST),
          ),
      )
    val text = TrustStore.encode(store)
    assertEquals(1, Regex("\"runner\"").findAll(text).count(), text)
    assertEquals(store, TrustStore.parse(text))
    // Files written before the runner existed still parse, as entries that run anywhere.
    assertNull(
      TrustStore.parse("""{"branches":[{"repo":"a/b","branch":"*"}]}""").branches[0].runner,
    )
  }

  test("an unknown runner is refused") {
    assertNotNull(TrustStore.validateBranch(TrustedBranch("a/b", "*", "host")))
    assertNull(TrustStore.validateBranch(TrustedBranch("a/b", "*", TrustedBranch.RUNNER_GUEST)))
  }
}
