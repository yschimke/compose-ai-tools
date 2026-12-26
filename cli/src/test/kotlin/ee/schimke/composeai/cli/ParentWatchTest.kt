package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.posixOnly
import ee.schimke.composeai.testsupport.skipUnless
import java.util.concurrent.TimeUnit
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * `build-host --stdio` must notice its server has gone even when stdin stays open, or it runs on
 * under PID 1 (yschimke/compose-ai-tools#6364).
 */
val ParentWatchTest by testSuite {
  testFixture {
    object {
      val self = ProcessHandle.current()
    }
  }
    .asContextForEach {
      test("a live parent that is still ours is not gone") {
        val parent = self.parent().orElse(null)
        skipUnless(parent != null)
        assertFalse(ParentWatch.parentGone(parent, self.parent().orElse(null)))
      }

      test("no parent at the start is never reported gone") {
        assertFalse(ParentWatch.parentGone(null, null))
      }

      test("being reparented counts as gone even while the old parent lives") {
        val parent = self.parent().orElse(null)
        skipUnless(parent != null)
        // Here "current" is ourselves: any handle other than the original parent.
        assertTrue(ParentWatch.parentGone(parent, self))
        assertTrue(ParentWatch.parentGone(parent, null))
      }

      test("a parent that exited is gone", testConfig = posixOnly) {
        val process = ProcessBuilder("sh", "-c", "sleep 300").start()
        val handle = process.toHandle()
        assertFalse(ParentWatch.parentGone(handle, handle))
        process.destroyForcibly()
        assertTrue(process.waitFor(5, TimeUnit.SECONDS))
        assertTrue(ParentWatch.parentGone(handle, handle))
      }
    }
}
