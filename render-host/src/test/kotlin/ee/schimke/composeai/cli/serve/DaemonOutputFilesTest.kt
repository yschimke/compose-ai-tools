package ee.schimke.composeai.cli.serve

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import okio.FileSystem

class DaemonOutputFilesTest {
  private val workspace: File = Files.createTempDirectory("daemon-output").toFile()
  private val outside: File = Files.createTempDirectory("daemon-outside").toFile()
  private val logged = mutableListOf<String>()

  private fun files(maxBytes: Long = DaemonOutputFiles.MAX_DAEMON_OUTPUT_BYTES) =
    DaemonOutputFiles(FileSystem.SYSTEM, { workspace.absolutePath }, { logged += it }, maxBytes)

  @Test
  fun `a file the daemon wrote in its workspace is read`() {
    val png =
      File(workspace, "renders/a.png").apply {
        parentFile.mkdirs()
        writeBytes(byteArrayOf(1, 2))
      }
    assertContentEquals(byteArrayOf(1, 2), files().readBytes(png.absolutePath))
    assertEquals(
      "{}",
      files().readUtf8(File(workspace, "renders/a.png").also { it.writeText("{}") }.path),
    )
  }

  @Test
  fun `a path outside the workspace is refused`() {
    val secret = File(outside, "secret").apply { writeText("token") }
    assertNull(files().readBytes(secret.absolutePath))
    assertNull(files().readBytes("/proc/self/environ"))
    assertNull(files().readBytes("/etc/hostname"))
  }

  @Test
  fun `dot-dot out of the workspace is refused`() {
    File(outside, "secret").writeText("token")
    val escaping = "${workspace.absolutePath}/renders/../../${outside.name}/secret"
    File(workspace, "renders").mkdirs()
    assertNull(files().readBytes(escaping))
  }

  @Test
  fun `a symlink in the workspace pointing out of it is refused`() {
    val secret = File(outside, "secret").apply { writeText("token") }
    val link = File(workspace, "renders/link.png").toPath()
    link.parent.toFile().mkdirs()
    Files.createSymbolicLink(link, secret.toPath())
    assertNull(files().readBytes(link.toString()))
  }

  @Test
  fun `the workspace itself, a directory and an oversized file are refused`() {
    assertNull(files().readBytes(workspace.absolutePath))
    val dir = File(workspace, "renders").apply { mkdirs() }
    assertNull(files().readBytes(dir.absolutePath))
    val big = File(workspace, "big.png").apply { writeBytes(ByteArray(10)) }
    assertNull(files(maxBytes = 9).readBytes(big.absolutePath))
    assertContentEquals(ByteArray(10), files(maxBytes = 10).readBytes(big.absolutePath))
  }

  @Test
  fun `a missing, blank or null path is no output`() {
    assertNull(files().readBytes(null))
    assertNull(files().readBytes(""))
    assertNull(files().readBytes(File(workspace, "missing.png").absolutePath))
  }
}
