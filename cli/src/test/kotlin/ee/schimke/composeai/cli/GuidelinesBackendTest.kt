package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.guidelines.GuidelineCredentials
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

val GuidelinesBackendTest by testSuite {
  testFixture {
    object {
      val envKey = GuidelineCredentials.Resolved("sk-env", GuidelineCredentials.ENV)
      val storedKey = GuidelineCredentials.Resolved("sk-file", "/home/u/.config/c.json")

      fun choose(
        requested: String? = null,
        review: Boolean = true,
        env: Map<String, String> = emptyMap(),
        key: GuidelineCredentials.Resolved? = null,
        trusted: Boolean = false,
        terminal: Boolean = false,
      ) = GuidelinesBackend.choose(requested, review, { env[it] }, key, trusted, terminal)
    }
  }
    .asContextForEach {
      test("an explicit backend is kept, and each command has its default") {
        assertEquals("openai", choose("openai", env = mapOf("CLAUDECODE" to "1")).backend)
        assertEquals("openrouter", choose(review = false).backend)
        assertEquals("prompt", choose(key = null).backend)
      }

      test("inside an agent the agent judges, whatever key is around") {
        val choice = choose(env = mapOf("CLAUDECODE" to "1"), key = envKey)
        assertEquals("prompt", choice.backend)
        assertTrue("CLAUDECODE" in choice.reason)
        assertNull(GuidelinesBackend.agentVariable { if (it == "CLAUDECODE") "0" else null })
      }

      test("a key in the environment is used, a stored one when trusted or askable") {
        assertEquals("openrouter", choose(key = envKey).backend)
        assertEquals("openrouter", choose(key = storedKey, trusted = true).backend)
        assertEquals("openrouter", choose(key = storedKey, terminal = true).backend)
        val untrusted = choose(key = storedKey)
        assertEquals("prompt", untrusted.backend)
        assertTrue("key trust" in untrusted.reason)
      }
    }
}
