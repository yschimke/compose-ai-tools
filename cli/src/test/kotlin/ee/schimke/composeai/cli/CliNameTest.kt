package ee.schimke.composeai.cli

import java.nio.file.Files
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CliNameTest {
  private val day = LocalDate.of(2026, 12, 1)

  @Test
  fun `the compose-render launcher names itself, anything else is the alias`() {
    assertEquals("compose-render", CliName.invokedAs { "compose-render" })
    assertEquals("compose-preview", CliName.invokedAs { null })
    assertEquals("compose-preview", CliName.invokedAs { " " })
  }

  @Test
  fun `only the alias gets a notice, and never for mcp, version or help`() {
    assertNull(CliName.notice("render", "compose-render"))
    for (quiet in listOf("mcp", "version", "help")) assertNull(
      CliName.notice(quiet, "compose-preview"),
    )
    val render = CliName.notice("render", "compose-preview")!!
    assertTrue("run `compose-render render ...`" in render, render)
  }

  @Test
  fun `simulator commands point at the android-simulator command`() {
    for (command in listOf("android-simulator", "launch")) {
      val text = CliName.notice(command, "compose-preview")!!
      assertTrue("run `android-simulator ...`" in text, text)
      assertTrue("android-simulator/main/scripts/install.sh" in text, text)
    }
    val dwf = CliName.notice("dwf-runtime", "compose-preview")!!
    assertTrue("run `android-simulator dwf-runtime ...`" in dwf, dwf)
  }

  @Test
  fun `server commands point at the compose-preview-server command`() {
    for (command in listOf("serve", "browse", "ui-builder", "design", "a2ui")) {
      val text = CliName.notice(command, "compose-preview")!!
      assertTrue("compose-preview-server" in text, text)
      assertTrue("compose-preview-server/main/scripts/install.sh" in text, text)
    }
  }

  @Test
  fun `the notice prints once a day per command, at a terminal, unless silenced`() {
    val stamps = Files.createTempDirectory("cli-notices").toFile()
    val printed = mutableListOf<String>()
    fun warn(
      command: String = "render",
      interactive: Boolean = true,
      env: Map<String, String> = emptyMap(),
      today: LocalDate = day,
    ) =
      CliName.warnIfDeprecated(
        command,
        invokedAs = "compose-preview",
        env = env::get,
        interactive = interactive,
        stampDir = stamps,
        today = today,
        err = printed::add,
      )

    warn(interactive = false)
    warn(env = mapOf(CliName.SILENCE_ENV to "1"))
    assertEquals(0, printed.size, "pipes and the silence variable print nothing")

    warn()
    warn()
    assertEquals(1, printed.size, "once a day for one command")
    warn(command = "show")
    assertEquals(2, printed.size, "each command has its own day")
    warn(today = day.plusDays(1))
    assertEquals(3, printed.size, "and prints again the next day")
  }
}
