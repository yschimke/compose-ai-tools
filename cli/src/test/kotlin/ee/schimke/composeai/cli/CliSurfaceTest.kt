package ee.schimke.composeai.cli

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** The `compose-render` shared options, and the old name left alone. */
class CliSurfaceTest {
  private fun render(command: String, vararg args: String): List<String> =
    assertIs<CliSurface.Result.Args>(
        CliSurface.normalize(command, args.toList(), invokedAs = CliName.CURRENT),
      )
      .args

  private fun error(command: String, vararg args: String): String =
    assertIs<CliSurface.Result.Error>(
        CliSurface.normalize(command, args.toList(), invokedAs = CliName.CURRENT),
      )
      .message

  @Test
  fun `a positional names the preview`() {
    assertEquals(
      listOf("--json", "--preview", "HomeScreen"),
      render("render", "HomeScreen", "--json"),
    )
    assertEquals(
      listOf("--module", ":app", "--preview", "Home"),
      render("list", "--module", ":app", "Home"),
    )
    assertEquals(
      listOf("--id", "com.example.HomeKt.Home"),
      render("a11y", "--exact", "com.example.HomeKt.Home"),
    )
    assertEquals(
      listOf("--fail-on", "warnings", "--preview", "Home"),
      render("review", "Home", "--fail-on", "warnings"),
    )
  }

  @Test
  fun `a flag value is never taken for a preview`() {
    assertEquals(
      listOf("--module", ":app", "--filter", "Home"),
      render("render", "--module", ":app", "--filter", "Home"),
    )
  }

  @Test
  fun `guidelines subcommands are not preview names`() {
    assertEquals(listOf("key", "set"), render("guidelines", "key", "set"))
    assertEquals(listOf("models", "--json"), render("guidelines", "models", "--json"))
    assertEquals(listOf("--preview", "Home"), render("guidelines", "Home"))
  }

  @Test
  fun `one preview per run, named once`() {
    assertTrue("--filter" in error("render", "Home", "Settings"))
    assertTrue("name the preview once" in error("render", "Home", "--preview", "Other"))
    assertEquals("--exact needs a preview id", error("render", "--exact"))
  }

  @Test
  fun `-o is --output where the command takes --output`() {
    assertEquals(
      listOf("--output", "out.png", "--preview", "Home"),
      render("render", "Home", "-o", "out.png"),
    )
    assertEquals(listOf("--output=out.png"), render("render", "-o=out.png"))
    assertEquals("-o needs a path", error("render", "-o"))
    // A command that reads -o itself keeps it.
    assertEquals(listOf("-o", "x.png"), render("bundle", "-o", "x.png"))
  }

  @Test
  fun `-v is progress and -vv the full build output on the preview commands`() {
    assertEquals(listOf("--progress"), render("render", "-v"))
    assertEquals(listOf("--verbose"), render("render", "-vv"))
    assertEquals(listOf("-v"), render("bundle", "-v"))
  }

  @Test
  fun `the normalized flags pass validation`() {
    for (command in CliSurface.PREVIEW_COMMANDS) {
      val args = render(command, "Home", "-v", "-vv")
      assertEquals(emptyList(), CliFlagValidation.unknownFlags(command, args), command)
    }
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "render",
        render("render", "Home", "-o", "out.png", "--exact"),
      ),
    )
  }

  @Test
  fun `compose-preview keeps its own flags`() {
    val args = listOf("Home", "-v", "-o", "x.png", "--exact")
    assertEquals(
      CliSurface.Result.Args(args),
      CliSurface.normalize("render", args, invokedAs = CliName.LEGACY),
    )
  }

  @Test
  fun `guidelines exit codes follow the shared table under compose-render only`() {
    // ok, findings at --fail-on, failed, waiting for replies
    assertEquals(listOf(0, 2, 1, 4), listOf(0, 1, 2, 3).map { guidelinesExit(it, CliName.CURRENT) })
    assertEquals(listOf(0, 1, 2, 3), listOf(0, 1, 2, 3).map { guidelinesExit(it, CliName.LEGACY) })
  }

  @Test
  fun `a selector is refused in guidelines handoff mode rather than ignored`() {
    assertEquals(null, handoffSelectorProblem(false, "Home", null, null, null))
    assertEquals(null, handoffSelectorProblem(true, null, null, null, null))
    val problem = handoffSelectorProblem(true, "Home", null, "Set", null)!!
    assertTrue(problem.startsWith("a preview name, --filter cannot narrow a handoff run"), problem)
  }

  @Test
  fun `after -- every word is a preview name on the preview commands`() {
    assertEquals(listOf("--json", "--preview", "Home"), render("render", "--json", "--", "Home"))
    assertEquals(listOf("--id", "-odd-id"), render("render", "--exact", "--", "-odd-id"))
    assertTrue("--filter" in error("render", "--", "A", "B"))
    // Other commands pass `--` and what follows through untouched.
    assertEquals(listOf("--", "-x"), render("bundle", "--", "-x"))
  }
}
