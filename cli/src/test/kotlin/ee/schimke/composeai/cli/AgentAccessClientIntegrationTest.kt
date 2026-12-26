package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.skipTest
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The CLI's grant client against a real preview server, so the two independently declared halves of
 * the wire protocol are checked against each other. The server is the launched distribution (no jar
 * to link), and the operator half goes through the real HTML form, exercising the CSRF seal and
 * token query too. See [ServeDistributionHarness] for setup and skipping.
 */
val AgentAccessClientIntegrationTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    testFixture {
      object {
        var session: ServeDistributionHarness.Session? = null

        /**
         * The server's bearer header, written as a literal and asserted against what the running
         * server accepts.
         */
        val tokenHeader = "X-Compose-Preview-Token"

        init {
          // Skip decided once, before any case does work, so a machine with no server reports one
          // clear
          // reason per test rather than a failure part-way through a flow.
          if (ServeDistributionHarness.binary == null) {
            check(!ServeDistributionHarness.required) { ServeDistributionHarness.skipReason() }
            skipTest(ServeDistributionHarness.skipReason())
          }
        }

        /** The running server, or a skipped test. */
        fun serve(): ServeDistributionHarness.Session {
          val live = session
          if (live != null) return live
          val started = ServeDistributionHarness.start()
          if (started == null) {
            check(!ServeDistributionHarness.required) { ServeDistributionHarness.skipReason() }
            skipTest(ServeDistributionHarness.skipReason())
          }
          session = started
          return started
        }

        fun client() = AgentAccessClient(serve().origin)

        fun unsaveableStore(): AgentAccessStore =
          UnsaveableStore(
            File(
              Files.createTempDirectory("auth-store-ro").toFile().also { it.deleteOnExit() },
              "agent-access.json",
            ),
          )

        /**
         * A credential store on a throwaway path, so a test never touches the caller's real one.
         */
        fun tempStore(): AgentAccessStore =
          AgentAccessStore(
            file =
              File(
                Files.createTempDirectory("auth-store").toFile().also { it.deleteOnExit() },
                "agent-access.json",
              ),
            warn = {},
          )

        fun <T> ok(result: AgentAccessClient.Result<T>): T =
          when (result) {
            is AgentAccessClient.Result.Ok -> result.value
            is AgentAccessClient.Result.Err -> error("expected success, got: ${result.reason}")
          }
      }
    }
      .closeWith {
        session?.close()
        session = null
      }
      .asContextForEach {
        test("the client's request and the server's response agree") {
          val opened = ok(client().open(label = "fix #1", scope = "live", ttlSeconds = 1800))
          assertTrue(opened.requestId.isNotEmpty())
          assertTrue(opened.deviceSecret.isNotEmpty())
          assertEquals(9, opened.userCode.length)
          assertEquals("live", opened.requestedScope)
          assertEquals(1800, opened.requestedTtlSeconds)
          assertEquals("playground", opened.maxScope)
          assertTrue(opened.approveUrl.startsWith("${serve().origin}/agent-access/"))
          assertTrue(opened.pollUrl.endsWith("/agent-access/poll"))
          assertTrue(opened.pollIntervalSeconds > 0)
          // The label the human will read is the one the client sent — read off the page they read
          // it
          // from, which is also the check that `approveUrl` points somewhere real.
          assertTrue(serve().approvalPage(opened.requestId).contains("fix #1"))
        }

        test("poll transitions pending to approved and yields a usable token") {
          val c = client()
          val opened = ok(c.open(label = "fix #2", scope = "live", ttlSeconds = 900))
          assertEquals("pending", ok(c.poll(opened.requestId, opened.deviceSecret)).status)

          // The human's half, through the real approval form.
          serve().approve(opened.requestId, scope = "live", ttlSeconds = 900)

          val approved = ok(c.poll(opened.requestId, opened.deviceSecret))
          assertEquals("approved", approved.status)
          assertEquals(listOf("preview", "live"), approved.scopes)
          // The drift this file is for, at its sharpest: the header name is written down on both
          // sides
          // and nothing but this comparison holds them together.
          assertEquals(tokenHeader, approved.tokenHeader)
          val token = approved.token!!

          val who = ok(c.whoami(token))
          assertTrue(who.active)
          assertEquals("fix #2", who.label)
          assertEquals(12, who.fingerprint!!.length)

          assertTrue(ok(c.revoke(token)).revoked)
          assertFalse(ok(c.whoami(token)).active)
        }

        test("a denied request reads as denied on the client") {
          val c = client()
          val opened = ok(c.open(label = "", scope = "", ttlSeconds = 600))
          serve().deny(opened.requestId)
          assertEquals("denied", ok(c.poll(opened.requestId, opened.deviceSecret)).status)
        }

        test("a wrong device secret reads as unknown and carries no token") {
          val c = client()
          val opened = ok(c.open(label = "", scope = "preview", ttlSeconds = 600))
          serve().approve(opened.requestId, scope = "preview", ttlSeconds = 600)
          val polled = ok(c.poll(opened.requestId, "not-the-secret"))
          assertEquals("unknown", polled.status)
          assertEquals(null, polled.token)
        }

        test("auth status collects a request left behind by --no-wait") {
          // The whole promise of `--no-wait`: print the link, exit, and let a later command finish
          // the
          // job. It only holds if the request was persisted and something actually polls it.
          val c = client()
          val opened = ok(c.open(label = "left behind", scope = "live", ttlSeconds = 900))
          val store = tempStore()
          store.savePending(
            AgentAccessStore.Pending(
              origin = c.origin,
              requestId = opened.requestId,
              deviceSecret = opened.deviceSecret,
              userCode = opened.userCode,
              approveUrl = opened.approveUrl,
              label = "left behind",
              expiresAtMillis = System.currentTimeMillis() + opened.expiresInSeconds * 1000,
            ),
          )
          // Nothing to show yet — and, importantly, nothing lost.
          AuthCommand(listOf("status", "--server", c.origin), store).run()
          assertNull(store.tokenFor(c.origin))
          assertNotNull(store.pendingFor(c.origin))

          serve().approve(opened.requestId, scope = "live", ttlSeconds = 900)

          AuthCommand(listOf("status", "--server", c.origin), store).run()
          assertNotNull(store.tokenFor(c.origin), "the approved token should have been collected")
          assertNull(
            store.pendingFor(c.origin),
            "the collected request should not still be pending",
          )
          assertEquals("left behind", store.entryFor(c.origin)?.label)
        }

        test("auth status drops a grant the server no longer honours") {
          val c = client()
          val opened = ok(c.open(label = "revoked soon", scope = "live", ttlSeconds = 900))
          serve().approve(opened.requestId, scope = "live", ttlSeconds = 900)
          val token = ok(c.poll(opened.requestId, opened.deviceSecret)).token!!
          val store = tempStore()
          store.save(
            AgentAccessStore.Entry(
              origin = c.origin,
              token = token,
              scopes = listOf("preview", "live"),
              expiresAtMillis = System.currentTimeMillis() + 900_000,
            ),
          )
          // Still live: status leaves it alone.
          AuthCommand(listOf("status", "--server", c.origin), store).run()
          assertNotNull(store.tokenFor(c.origin))

          // The grant is revoked server-side. Local expiry has not moved, so only asking the server
          // can
          // tell — which is the property under test. It is revoked through the agent's own route
          // rather
          // than the operator page: who pulled the plug is not what `status` is being asked about,
          // and
          // the operator route needs a grant id the client is never told.
          ok(c.revoke(token))
          AuthCommand(listOf("status", "--server", c.origin), store).run()
          assertNull(
            store.tokenFor(c.origin),
            "a revoked grant should not still be reported as held",
          )
        }

        test("a failed save leaves the device secret in place to try again") {
          // Dropping the pending record before the grant is safely stored loses the only thing that
          // can
          // re-poll for the token — and the human-readable path never prints the token itself, so
          // the
          // grant would be live on the server with nothing left able to redeem it.
          val c = client()
          val opened = ok(c.open(label = "unwritable", scope = "live", ttlSeconds = 900))
          val wedged = unsaveableStore()
          wedged.savePending(
            AgentAccessStore.Pending(
              origin = c.origin,
              requestId = opened.requestId,
              deviceSecret = opened.deviceSecret,
              expiresAtMillis = System.currentTimeMillis() + 600_000,
            ),
          )
          assertNotNull(wedged.pendingFor(c.origin))
          serve().approve(opened.requestId, scope = "live", ttlSeconds = 900)

          // The store cannot write, so collection fails — and must not take the secret down with
          // it.
          AuthCommand(listOf("status", "--server", c.origin), wedged).run()
          assertNull(wedged.tokenFor(c.origin))
          assertNotNull(
            wedged.pendingFor(c.origin),
            "a failed save must leave the device secret in place",
          )
          // Proof the secret is still good: the server will hand the token over again.
          assertEquals("approved", ok(c.poll(opened.requestId, opened.deviceSecret)).status)
        }

        test("plaintext to a non-loopback host is refused before anything is sent") {
          val e =
            assertFailsWith<IllegalArgumentException> { AgentAccessClient("http://preview.coo.ee") }
          assertTrue(e.message!!.contains("plaintext"))
        }

        test("a URL carrying credentials is refused") {
          assertFailsWith<IllegalArgumentException> {
            AgentAccessClient("https://u:p@preview.coo.ee")
          }
        }

        test("a json request still prints its secret with nowhere to store credentials") {
          // `--json` prints the device secret so the caller can poll; a missing store must not
          // abort
          // before printing it, or the approval can never be collected.
          val out = java.io.ByteArrayOutputStream()
          val original = System.out
          try {
            System.setOut(java.io.PrintStream(out, true))
            AuthCommand(
                listOf(
                  "request",
                  "--server",
                  client().origin,
                  "--json",
                  "--no-wait",
                  "--scope",
                  "preview",
                ),
                injectedStore = null,
                openStore = { throw NoCredentialHomeException() },
              )
              .run()
          } finally {
            System.setOut(original)
          }
          val line = out.toString().trim().lines().last()
          assertTrue(line.startsWith("{"), "expected a JSON line, got: $line")
          assertTrue(line.contains("deviceSecret"), "the secret must be printed: $line")
          assertTrue(line.contains("approveUrl"), "the approval link must be printed: $line")
        }
      }
  }

/**
 * A store that reads normally but can't save a grant (full disk, read-only config) when the token
 * arrives.
 */
private class UnsaveableStore(file: File) : AgentAccessStore(file = file, warn = {}) {
  override fun save(entry: Entry): Boolean = false
}
