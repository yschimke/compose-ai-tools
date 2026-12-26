package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A launcher for a command newer than the cached server replaces that cache with the newest
 * release, and leaves every server someone chose alone.
 */
val ServerMinimumVersionTest by testSuite {
  testFixture {
    object {
      val fresh = cached("3.72.0")

      fun cached(version: String) =
        ServerBinaryDiscovery.Choice(
          "/cache/preview-server/$version/bin/compose-preview-server",
          ServerBinaryDiscovery.CACHE,
        )

      fun check(
        choice: ServerBinaryDiscovery.Choice,
        minimum: String? = "3.72.0",
        requested: String? = null,
        provision: () -> ServerBinaryDiscovery.Choice? = { fresh },
        log: MutableList<String> = mutableListOf(),
      ) =
        ServerBinaryDiscovery.meetsMinimum(choice, minimum, "a2ui", requested, provision, log::add)
    }
  }
    .asContextForEach {
      test("a cached server older than the command is replaced by the newest") {
        val log = mutableListOf<String>()
        assertSame(fresh, check(cached("3.71.0"), log = log))
        assertTrue(log.single().contains("predates `a2ui` (added in 3.72.0)"), log.toString())
      }

      test("a cached server at or past the minimum is launched without a fetch") {
        val current = cached("3.72.0")
        assertSame(current, check(current, provision = { error("must not fetch") }))
        val newer = cached("3.80.1")
        assertSame(newer, check(newer, provision = { error("must not fetch") }))
      }

      test("a server someone chose is never second-guessed") {
        listOf(ServerBinaryDiscovery.FLAG, ServerBinaryDiscovery.ENV, "PATH").forEach { source ->
          val chosen = ServerBinaryDiscovery.Choice("/opt/old/compose-preview-server", source)
          assertSame(chosen, check(chosen, provision = { error("must not fetch") }), source)
        }
        // A release pinned with COMPOSE_PREVIEW_SERVER_VERSION is a choice too.
        val pinned = cached("3.60.0")
        assertSame(
          pinned,
          check(pinned, requested = "3.60.0", provision = { error("must not fetch") }),
        )
      }

      test("a failed fetch still launches the cached copy, and says so") {
        val old = cached("3.71.0")
        val log = mutableListOf<String>()
        assertSame(old, check(old, provision = { null }, log = log))
        assertEquals(2, log.size)
        assertTrue(log.last().contains("launching the cached 3.71.0"))
      }

      test("mcp serve replaces a cached MCP server older than the one this CLI pairs with") {
        // A local test kept launching a cached 4.12.0, which has no simulator tools, after 4.14.0
        // was out: the daily newest-release check had already run that day.
        val old =
          ServerBinaryDiscovery.Choice(
            "/cache/preview-mcp/4.12.0/bin/compose-preview-mcp",
            ServerBinaryDiscovery.CACHE,
          )
        val newest =
          ServerBinaryDiscovery.Choice(
            "/cache/preview-mcp/4.14.0/bin/compose-preview-mcp",
            ServerBinaryDiscovery.CACHE,
          )
        val log = mutableListOf<String>()
        val chosen =
          ServerBinaryDiscovery.meetsMinimum(
            old,
            McpCommand.MINIMUM_MCP_VERSION,
            McpCommand.MINIMUM_MCP_FEATURE,
            requested = null,
            provision = { newest },
            log = log::add,
          )
        assertSame(newest, chosen)
        assertTrue(
          log.single().contains("4.12.0 predates `simulator_reload files`"),
          log.toString(),
        )
      }

      test("a launcher with no minimum changes nothing") {
        val old = cached("3.10.0")
        assertSame(old, check(old, minimum = null, provision = { error("must not fetch") }))
      }
    }
}
