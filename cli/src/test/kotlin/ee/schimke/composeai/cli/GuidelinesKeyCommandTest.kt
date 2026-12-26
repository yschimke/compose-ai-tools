package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.guidelines.GuidelineCredentials
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val GuidelinesKeyCommandTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    testFixture {
      object {
        val dir = Files.createTempDirectory("guidelines-key").toFile()
        val file = File(dir, "credentials.json")
        val secret = "sk-or-v1-not-a-real-key-9876"

        fun command(
          vararg args: String,
          env: Map<String, String> = emptyMap(),
          key: String? = secret,
        ) = GuidelinesKeyCommand(args.toList(), env = { env[it] }, file = file, readKey = { key })

        fun stdout(block: () -> Int): Pair<Int, String> {
          val captured = ByteArrayOutputStream()
          val original = System.out
          System.setOut(PrintStream(captured, true))
          try {
            return block() to captured.toString()
          } finally {
            System.setOut(original)
          }
        }
      }
    }
      .closeWith {
        dir.deleteRecursively().let {}
      }
      .asContextForEach {
        test("set stores the key and status shows only its tail") {
          val (setCode, setOut) = stdout { command("set").set() }
          assertEquals(0, setCode)
          assertFalse(secret in setOut)
          assertEquals(secret, GuidelineCredentials.openRouter(env = { null }, file = file)?.key)

          val (code, out) = stdout { command("status").status() }
          assertEquals(0, code)
          assertTrue("…9876" in out)
          assertTrue(file.path in out)
          assertFalse(secret in out)
        }

        test("status says when the environment overrides the file") {
          stdout { command("set").set() }
          val (_, out) =
            stdout {
              command("status", "--json", env = mapOf(GuidelineCredentials.ENV to "sk-or-env-abcd"))
                .status()
            }
          assertTrue("\"source\":\"${GuidelineCredentials.ENV}\"" in out)
          assertFalse("sk-or-env-abcd" in out)
          assertFalse(secret in out)
        }

        test("forget removes the key and status then exits 1") {
          stdout { command("set").set() }
          assertEquals(0, stdout { command("forget").forget() }.first)
          assertEquals(1, stdout { command("status").status() }.first)
        }

        test("a key that is not one word is refused and nothing is written") {
          assertEquals(1, command("set", key = "two words").set())
          assertEquals(1, command("set", key = null).set())
          assertFalse(file.exists())
        }

        test("an untrusted project is refused without a terminal and nothing is remembered") {
          stdout { command("set").set() }
          val project = File(dir, "app").apply { mkdirs() }
          assertFalse(GuidelinesKeyCommand.confirmTrust(file, project, ask = null))
          assertFalse(GuidelineCredentials.isTrusted(file, project))
        }

        test("answering yes trusts the project once and for all, anything else declines") {
          stdout { command("set").set() }
          val project = File(dir, "app").apply { mkdirs() }
          var asked = 0
          assertFalse(
            GuidelinesKeyCommand.confirmTrust(file, project) {
              asked++
              ""
            },
          )
          assertFalse(GuidelineCredentials.isTrusted(file, project))
          assertTrue(
            GuidelinesKeyCommand.confirmTrust(file, project) {
              asked++
              "y"
            },
          )
          assertTrue(
            GuidelinesKeyCommand.confirmTrust(file, project) {
              asked++
              "n"
            },
          )
          assertEquals(2, asked)
        }

        test("trust and untrust take a directory") {
          stdout { command("set").set() }
          val project = File(dir, "app").apply { mkdirs() }
          assertEquals(0, stdout { command("trust", project.path).trust() }.first)
          assertTrue(GuidelineCredentials.isTrusted(file, project))
          val (_, out) = stdout { command("status").status() }
          assertTrue(project.canonicalPath in out)
          assertEquals(0, stdout { command("untrust", project.path).untrust() }.first)
          assertFalse(GuidelineCredentials.isTrusted(file, project))
          assertEquals(1, stdout { command("trust", File(dir, "missing").path).trust() }.first)
        }

        test("--for keeps an endpoint's key apart from OpenRouter's") {
          stdout { command("set").set() }
          val url = "http://localhost:11434/v1"
          val (code, out) = stdout { command("set", "--for", url, key = "sk-local-4321").set() }
          assertEquals(0, code)
          assertTrue(url in out)
          val provider = GuidelineCredentials.endpointProvider(url)
          assertEquals(
            "sk-local-4321",
            GuidelineCredentials.resolve(provider, GuidelineCredentials.MODEL_ENV, { null }, file)
              ?.key,
          )
          assertEquals(secret, GuidelineCredentials.openRouter(env = { null }, file = file)?.key)
          // --for may come before the subcommand.
          val (_, status) = stdout { command("--for", url, "status").status() }
          assertTrue("…4321" in status)
          assertEquals(0, stdout { command("forget", "--for", url).forget() }.first)
          assertEquals(secret, GuidelineCredentials.openRouter(env = { null }, file = file)?.key)
        }

        test("an untrusted refusal names the variable that would supply the key") {
          stdout { command("set").set() }
          val project = File(dir, "app").apply { mkdirs() }
          val errors = java.io.ByteArrayOutputStream()
          val original = System.err
          System.setErr(PrintStream(errors, true))
          try {
            GuidelinesKeyCommand.confirmTrust(
              file,
              project,
              GuidelineCredentials.MODEL_ENV,
              ask = null,
            )
          } finally {
            System.setErr(original)
          }
          assertTrue(GuidelineCredentials.MODEL_ENV in errors.toString())
          assertFalse(GuidelineCredentials.ENV in errors.toString())
        }
      }
  }
