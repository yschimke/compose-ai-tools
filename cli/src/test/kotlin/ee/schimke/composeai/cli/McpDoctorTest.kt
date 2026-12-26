package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

val McpDoctorTest by testSuite {
  testFixture {
    object {
      val tempDirs = mutableListOf<File>()

      fun newTempDir(): File {
        val dir = Files.createTempDirectory("mcp-doctor-test").toFile()
        tempDirs += dir
        return dir
      }

      fun writeDescriptor(dir: File, body: String): File {
        val f = File(dir, "daemon-launch.json")
        f.writeText(body)
        return f
      }

      fun descriptorWithBta(reason: String?): String {
        val value = reason?.let { "\"$it\"" } ?: "null"
        return """
      {"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION,
       "btaCompile": {"moduleName": "shared", "ineligibilityReason": $value}}
      """
      }
    }
  }
    .closeWith {
      tempDirs.forEach { it.deleteRecursively() }
    }
    .asContextForEach {
      test("missing descriptor reports run-mcp-install") {
        val state = inspectDescriptor("app", File(newTempDir(), "daemon-launch.json"))
        assertEquals("missing", state.status)
        assertEquals("run-mcp-install", state.verdict)
        assertEquals(listOf("descriptor.present"), state.findings.map { it.id })
      }

      test("corrupt descriptor reports run-mcp-install") {
        val f = writeDescriptor(newTempDir(), "{ not valid json")
        val state = inspectDescriptor("app", f)
        assertEquals("corrupt", state.status)
        assertEquals("run-mcp-install", state.verdict)
        assertEquals("descriptor.parse", state.findings.single().id)
      }

      test("disabled descriptor reports run-mcp-install") {
        val f =
          writeDescriptor(
            newTempDir(),
            """{"enabled": false, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION}""",
          )
        val state = inspectDescriptor("app", f)
        assertEquals("disabled", state.status)
        assertEquals("run-mcp-install", state.verdict)
        assertTrue(state.findings.any { it.id == "descriptor.enabled" })
      }

      test("schema mismatch reports run-mcp-install") {
        val bumped = EXPECTED_DESCRIPTOR_SCHEMA_VERSION + 1
        val f = writeDescriptor(newTempDir(), """{"enabled": true, "schemaVersion": $bumped}""")
        val state = inspectDescriptor("app", f)
        assertEquals("stale", state.status)
        assertEquals("run-mcp-install", state.verdict)
        val finding = state.findings.single { it.id == "descriptor.schema" }
        assertTrue(finding.message.contains("schemaVersion=$bumped"))
      }

      test("missing launcher reports run-mcp-install") {
        val f =
          writeDescriptor(
            newTempDir(),
            """
        {"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION,
         "javaLauncher": "/no/such/path/to/java"}
        """
              .trimIndent(),
          )
        val state = inspectDescriptor("app", f)
        assertEquals("run-mcp-install", state.verdict)
        assertNotNull(state.findings.singleOrNull { it.id == "descriptor.launcher" })
      }

      test("missing manifest is a non-blocking warning") {
        // Build a present, executable launcher so the only finding is the manifest one.
        val dir = newTempDir()
        val launcher = File(dir, "java").apply { writeText("#!/bin/sh\nexit 0\n") }
        launcher.setExecutable(true)
        val f =
          writeDescriptor(
            dir,
            """
        {"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION,
         "javaLauncher": "${launcher.absolutePath}",
         "manifestPath": "/no/such/previews.json"}
        """
              .trimIndent(),
          )
        val state = inspectDescriptor("app", f)
        assertEquals("ok", state.verdict)
        assertEquals("ok", state.status)
        val finding = state.findings.single { it.id == "descriptor.manifest" }
        assertEquals("warning", finding.level)
      }

      test("clean descriptor reports ok") {
        val dir = newTempDir()
        val launcher = File(dir, "java").apply { writeText("") }
        launcher.setExecutable(true)
        val manifest = File(dir, "previews.json").apply { writeText("[]") }
        val f =
          writeDescriptor(
            dir,
            """
        {"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION,
         "javaLauncher": "${launcher.absolutePath}",
         "manifestPath": "${manifest.absolutePath}"}
        """
              .trimIndent(),
          )
        val state = inspectDescriptor("app", f)
        assertEquals("ok", state.verdict)
        assertEquals("ok", state.status)
        assertTrue(state.findings.isEmpty())
      }

      test("aggregate verdict picks worst per-module verdict") {
        val ok = DoctorState("a", File("/tmp/a"), status = "ok", enabled = true, verdict = "ok")
        val install =
          DoctorState(
            "b",
            File("/tmp/b"),
            status = "missing",
            enabled = false,
            verdict = "run-mcp-install",
          )
        assertEquals("ok", aggregateVerdict(listOf(ok)))
        assertEquals("run-mcp-install", aggregateVerdict(listOf(ok, install)))
        assertEquals("run-mcp-install", aggregateVerdict(listOf(install)))
      }

      test("a KSP module is reported as compiling through Gradle without changing the verdict") {
        val reason = "com.google.devtools.ksp plugin applied (stage 2 doesn't drive KSP yet)"
        val state =
          inspectDescriptor("shared", writeDescriptor(newTempDir(), descriptorWithBta(reason)))
        assertEquals("ok", state.verdict)
        val finding = state.findings.single { it.id == "compile.in-process" }
        assertEquals("warning", finding.level)
        assertTrue(finding.message.contains(reason))
        assertTrue(finding.message.contains("annotation processors"))
      }

      test("a module that compiles in process gets no in-process finding") {
        val state = inspectDescriptor("app", writeDescriptor(newTempDir(), descriptorWithBta(null)))
        assertTrue(state.findings.none { it.id == "compile.in-process" })
      }

      test("a descriptor without btaCompile gets no in-process finding") {
        val f =
          writeDescriptor(
            newTempDir(),
            """{"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION}""",
          )
        assertTrue(inspectDescriptor("app", f).findings.none { it.id == "compile.in-process" })
      }

      test("doctor check warns for a KSP module and passes an eligible one") {
        val ksp =
          inProcessCompileCheck(
            ":shared",
            writeDescriptor(
              newTempDir(),
              descriptorWithBta("com.google.devtools.ksp plugin applied"),
            ),
          )
        assertNotNull(ksp)
        assertEquals("warning", ksp.status)
        assertEquals("project.shared.in-process-compile", ksp.id)

        val ok =
          inProcessCompileCheck(":app", writeDescriptor(newTempDir(), descriptorWithBta(null)))
        assertNotNull(ok)
        assertEquals("ok", ok.status)
      }

      test("doctor check is silent when the descriptor has no btaCompile to judge by") {
        val absent =
          writeDescriptor(
            newTempDir(),
            """{"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION}""",
          )
        assertEquals(null, inProcessCompileCheck(":app", absent))
        val explicitNull =
          writeDescriptor(
            newTempDir(),
            """{"enabled": true, "schemaVersion": $EXPECTED_DESCRIPTOR_SCHEMA_VERSION, "btaCompile": null}""",
          )
        assertEquals(null, inProcessCompileCheck(":app", explicitNull))
      }

      test("doctor check is silent before mcp install writes a descriptor") {
        assertEquals(null, inProcessCompileCheck(":app", File(newTempDir(), "daemon-launch.json")))
      }
    }
}
