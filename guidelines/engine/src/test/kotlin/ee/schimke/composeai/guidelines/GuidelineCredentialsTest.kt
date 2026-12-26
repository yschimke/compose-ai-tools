package ee.schimke.composeai.guidelines

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission

val GuidelineCredentialsTest by testSuite {
  testFixture {
    object {
      val dir = Files.createTempDirectory("credentials").toFile()
      val file = File(dir, "compose-preview/credentials.json")
      val secret = "sk-or-v1-not-a-real-key-1234"
    }
  }
    .closeWith {
      dir.deleteRecursively().let {}
    }
    .asContextForEach {
      test("the environment wins over the file") {
        GuidelineCredentials.store(file, secret)
        val resolved =
          GuidelineCredentials.openRouter(
            env = { if (it == GuidelineCredentials.ENV) " sk-or-env " else null },
            file = file,
          )
        assertThat(resolved)
          .isEqualTo(GuidelineCredentials.Resolved("sk-or-env", GuidelineCredentials.ENV))
      }

      test("a stored key is read back from the file when the environment has none") {
        GuidelineCredentials.store(file, "  $secret\n")
        val resolved = GuidelineCredentials.openRouter(env = { "" }, file = file)
        assertThat(resolved).isEqualTo(GuidelineCredentials.Resolved(secret, file.path))
        assertThat(resolved!!.masked).isEqualTo("…1234")
        assertThat(resolved.toString()).doesNotContain(secret)
      }

      test("the file is created owner-only") {
        GuidelineCredentials.store(file, secret)
        val permissions = Files.getPosixFilePermissions(file.toPath())
        assertThat(permissions)
          .containsExactly(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)
      }

      test("other providers' keys survive a store and a forget") {
        file.parentFile.mkdirs()
        file.writeText(
          """{"schema":"${GuidelineCredentials.SCHEMA_V1}","keys":{"other":"k-other"}}""",
        )
        GuidelineCredentials.store(file, secret)
        assertThat(GuidelineCredentials.forget(file)).isTrue()
        assertThat(GuidelineCredentials.forget(file)).isFalse()
        assertThat(file.readText()).contains("k-other")
        assertThat(file.readText()).doesNotContain(secret)
        assertThat(GuidelineCredentials.openRouter(env = { null }, file = file)).isNull()
      }

      test("an unreadable file is reported without quoting it") {
        file.parentFile.mkdirs()
        file.writeText("""{"keys": {"openrouter": "$secret" """)
        val warnings = mutableListOf<String>()
        assertThat(GuidelineCredentials.openRouter(env = { null }, file = file) { warnings += it })
          .isNull()
        assertThat(warnings).hasSize(1)
        assertThat(warnings.single()).doesNotContain(secret)
      }

      test("a key readable by others is still used, with a warning") {
        GuidelineCredentials.store(file, secret)
        Files.setPosixFilePermissions(
          file.toPath(),
          setOf(
            PosixFilePermission.OWNER_READ,
            PosixFilePermission.OWNER_WRITE,
            PosixFilePermission.OTHERS_READ,
          ),
        )
        val warnings = mutableListOf<String>()
        assertThat(
            GuidelineCredentials.openRouter(env = { null }, file = file) { warnings += it }?.key,
          )
          .isEqualTo(secret)
        assertThat(warnings.single()).contains("chmod 600")
      }

      test("a key with spaces or several lines is refused") {
        assertThat(GuidelineCredentials.validKey("sk-or a")).isFalse()
        assertThat(GuidelineCredentials.validKey("sk-or\nb")).isFalse()
        assertThat(GuidelineCredentials.validKey("")).isFalse()
        assertThat(GuidelineCredentials.validKey(secret)).isTrue()
      }

      test("the default location follows XDG, then HOME, and never the working directory") {
        val env = mutableMapOf<String, String>()
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { null }) { env[it] }).isNull()
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { "relative" }) { env[it] })
          .isNull()
        env["HOME"] = "/home/u"
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { null }) { env[it] })
          .isEqualTo(File("/home/u/.config/compose-preview/credentials.json"))
        env["XDG_CONFIG_HOME"] = "/xdg"
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { null }) { env[it] })
          .isEqualTo(File("/xdg/compose-preview/credentials.json"))
        // A relative override would land in the working directory: no file rather than that.
        env[GuidelineCredentials.FILE_ENV] = "credentials.json"
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { null }) { env[it] }).isNull()
        env[GuidelineCredentials.FILE_ENV] = "/elsewhere/keys.json"
        assertThat(GuidelineCredentials.defaultFileOrNull(prop = { null }) { env[it] })
          .isEqualTo(File("/elsewhere/keys.json"))
      }

      test("trust is per canonical project root and kept beside the key") {
        val project = File(dir, "app").apply { mkdirs() }
        val child = File(project, "nested").apply { mkdirs() }
        GuidelineCredentials.store(file, secret)
        assertThat(GuidelineCredentials.isTrusted(file, project)).isFalse()

        GuidelineCredentials.trust(file, File(project, "../app"))
        GuidelineCredentials.trust(file, project)
        assertThat(GuidelineCredentials.isTrusted(file, project)).isTrue()
        assertThat(GuidelineCredentials.isTrusted(file, child)).isFalse()
        assertThat(GuidelineCredentials.trustedProjects(file))
          .containsExactly(project.canonicalPath)
        assertThat(GuidelineCredentials.openRouter(env = { null }, file = file)?.key)
          .isEqualTo(secret)

        assertThat(GuidelineCredentials.untrust(file, project)).isTrue()
        assertThat(GuidelineCredentials.untrust(file, project)).isFalse()
        assertThat(GuidelineCredentials.isTrusted(file, project)).isFalse()
      }

      test("a key from the environment is not a stored one") {
        assertThat(GuidelineCredentials.Resolved("k", GuidelineCredentials.ENV).stored).isFalse()
        assertThat(GuidelineCredentials.Resolved("k", file.path).stored).isTrue()
      }

      test("a file that cannot be read is never overwritten by a change") {
        file.parentFile.mkdirs()
        val broken = """{"keys": {"other": "k-other" """
        file.writeText(broken)
        for (change in
          listOf<() -> Unit>(
            { GuidelineCredentials.store(file, secret) },
            { GuidelineCredentials.forget(file) },
            { GuidelineCredentials.trust(file, dir) },
            { GuidelineCredentials.untrust(file, dir) },
          )) {
          val failure = runCatching(change).exceptionOrNull()
          assertThat(failure).isInstanceOf(IllegalStateException::class.java)
          assertThat(failure!!.message).doesNotContain("k-other")
          assertThat(file.readText()).isEqualTo(broken)
        }
        // Another schema is left alone too.
        val future = """{"schema":"compose-preview-credentials/v2","keys":{"other":"k"}}"""
        file.writeText(future)
        assertThat(runCatching { GuidelineCredentials.store(file, secret) }.isFailure).isTrue()
        assertThat(file.readText()).isEqualTo(future)
      }

      test("an endpoint's key is stored under its origin and resolved from its own variable") {
        val provider = GuidelineCredentials.endpointProvider("HTTPS://Api.OpenAI.com/v1/")
        assertThat(provider).isEqualTo("endpoint:https://api.openai.com")
        assertThat(GuidelineCredentials.endpointProvider("http://localhost:11434/v1"))
          .isEqualTo("endpoint:http://localhost:11434")
        assertThat(runCatching { GuidelineCredentials.endpointProvider("ftp://x") }.isFailure)
          .isTrue()

        GuidelineCredentials.store(file, secret)
        GuidelineCredentials.store(file, "sk-endpoint-5678", provider)
        val stored =
          GuidelineCredentials.resolve(provider, GuidelineCredentials.MODEL_ENV, { null }, file)
        assertThat(stored!!.key).isEqualTo("sk-endpoint-5678")
        assertThat(stored.stored).isTrue()
        // OpenRouter's key is untouched, and never answers for the endpoint.
        assertThat(GuidelineCredentials.openRouter(env = { null }, file = file)?.key)
          .isEqualTo(secret)
        val other = GuidelineCredentials.endpointProvider("https://example.com/v1")
        assertThat(
            GuidelineCredentials.resolve(other, GuidelineCredentials.MODEL_ENV, { null }, file),
          )
          .isNull()

        val fromEnv =
          GuidelineCredentials.resolve(
            provider,
            GuidelineCredentials.MODEL_ENV,
            { if (it == GuidelineCredentials.MODEL_ENV) "sk-env" else null },
            file,
          )
        assertThat(fromEnv)
          .isEqualTo(GuidelineCredentials.Resolved("sk-env", GuidelineCredentials.MODEL_ENV))
        assertThat(fromEnv!!.stored).isFalse()
      }
    }
}
