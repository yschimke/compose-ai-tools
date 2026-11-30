package ee.schimke.composeai.cli

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * `compose-render render` reports like `show` unless it is asked to write a file; the old
 * `compose-preview render` and every other command are left alone.
 */
class RenderReportTest {
  private fun under(name: String, vararg args: String, command: String = "render") =
    previewCommandFor(command, args.toList(), invokedAs = name)

  @Test
  fun `compose-render render reports each preview`() {
    assertEquals("show", under(CliName.CURRENT))
    assertEquals("show", under(CliName.CURRENT, "--json", "--changed-only"))
    assertEquals("show", under(CliName.CURRENT, "--preview", "Home", "--format", "png"))
  }

  @Test
  fun `writing a file keeps render's own behaviour`() {
    for (args in
      listOf(
        arrayOf("--output", "out.png"),
        arrayOf("--output=out/"),
        arrayOf("--bundle"),
        arrayOf("--bundle", "--embed-deps"),
        arrayOf("--format", "svg"),
        arrayOf("--format=SVG"),
        // An unsupported format must reach `render`, which rejects it.
        arrayOf("--format", "jpeg"),
        arrayOf("--format=svgg"),
      )) {
      assertEquals("render", under(CliName.CURRENT, *args), args.joinToString(" "))
    }
  }

  @Test
  fun `the old name and the other commands are unchanged`() {
    assertEquals("render", under(CliName.LEGACY))
    assertEquals("render", under(CliName.LEGACY, "--json"))
    assertEquals("show", under(CliName.CURRENT, command = "show"))
    assertEquals("list", under(CliName.CURRENT, command = "list"))
  }

  @Test
  fun `the report flags are accepted on render`() {
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags("render", listOf("--json", "--changed-only", "--images=off")),
    )
  }

  @Test
  fun `compose-render render help describes both modes`() {
    val help = projectPreviewCommandHelp("render", invokedAs = CliName.CURRENT)
    assertTrue(help.startsWith("compose-render render — render previews and report"), help)
    assertTrue("--changed-only" in help, help)
    assertTrue(
      "--output <file.png | dir/>, --format svg, --bundle: write files instead" in help,
      help,
    )
    assertTrue("compose-preview" !in help, help)
    val legacy = projectPreviewCommandHelp("render", invokedAs = CliName.LEGACY)
    assertTrue(legacy.startsWith("compose-preview render — render previews to PNG"), legacy)
  }
}
