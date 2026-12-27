package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Pins the command router: groups partition the non-core/meta commands cleanly, the flat dispatch
 * table and the router agree on the command set (no drift), and routing resolves both the grouped
 * form and the flat back-compat aliases.
 */
val CliRouterTest by testSuite {
  test("no-render is accepted for the documented Bazel bundle command only") {
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags("bazel", listOf("bundle", "--no-render")),
    )
    assertEquals(
      listOf("--no-render"),
      CliFlagValidation.unknownFlags("render", listOf("--no-render")),
    )
  }

  test("dispatch table matches the router's known commands") {
    assertEquals(
      CliRouter.KNOWN_FLAT,
      COMMANDS.keys,
      "COMMANDS and CliRouter.KNOWN_FLAT disagree — add/remove the command in both",
    )
  }

  test("every routed command has a flag allowlist") {
    assertEquals(CliRouter.KNOWN_FLAT, CliFlagValidation.BY_COMMAND.keys)
  }

  test("unknown flag validation is command specific and supports attached values") {
    assertEquals(
      listOf("--fitler", "--fail-on"),
      CliFlagValidation.unknownFlags(
        "render",
        listOf("--module", ":app", "--fitler=Button", "--fail-on", "warnings"),
      ),
    )
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "a11y",
        listOf("--module=:app", "--filter", "Button", "--fail-on=warnings"),
      ),
    )
  }

  test("a recognised value may look like a flag without becoming an unknown option") {
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags("render", listOf("--filter", "--literal-preview-name")),
    )
  }

  test("the note for an unknown flag is accurate about where it lands") {
    // A launcher forwards its argv; "(ignored)" would be false, because the server accepts the
    // flag and it takes effect there. A non-launcher really does ignore it.
    assertTrue(
      CliFlagValidation.unknownFlagNote("ui-builder", "--no-project")
        .contains("forwarded to the compose-preview-server binary"),
    )
    assertTrue(
      CliFlagValidation.unknownFlagNote("design", "--bogus")
        .contains("forwarded to the compose-preview-server binary"),
    )
    assertTrue(CliFlagValidation.unknownFlagNote("render", "--fitler").contains("(ignored)"))
  }

  test("flags the ui-builder help advertises are on its allowlist") {
    // `--no-project` is the server's packaged-catalogs mode, documented in the `ui-builder
    // --help` the server answers with — a warning on it read as a failure to launch the mode.
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags("ui-builder", listOf("--no-project", "--no-open")),
    )
    assertTrue(
      CliFlagValidation.FORWARDED_TO_SERVER ==
        setOf("serve", "browse", "ui-builder", "design", "a2ui"),
    )
  }

  test("ui-builder accepts every flag serve accepts") {
    // The server's `ui` command takes every `serve` flag, so a launcher that listed a hand-picked
    // subset warned about flags the documented command line actually takes. The two entries share
    // one set now; this pins that they cannot drift apart again.
    val serve = CliFlagValidation.BY_COMMAND.getValue("serve")
    val uiBuilder = CliFlagValidation.BY_COMMAND.getValue("ui-builder")
    assertEquals(
      emptySet(),
      serve - uiBuilder,
      "a serve flag missing from ui-builder would be reported as unrecognised by the launcher",
    )
  }

  test("the local MCP flags the server documents are known to the launcher") {
    // The exact flags from the friction report: documented by the 3.40.0 server, and previously
    // reported as unrecognised (and mis-described as ignored) by the CLI.
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "ui-builder",
        listOf(
          "--no-project",
          "--catalog-mcp",
          "--agent-grants",
          "--agent-grant-capabilities",
          "ui-builder-read,ui-builder-write,ui-builder-export",
        ),
      ),
    )
  }

  test("the a2ui command is a share launcher that knows its documented flags") {
    assertTrue("a2ui" in CliRouter.subcommandsOf("share"))
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "a2ui",
        listOf(
          "render",
          "--server",
          "https://preview.coo.ee",
          "--catalog",
          "a2ui-catalog",
          "--document",
          "doc.jsonl",
          "-o",
          "out.png",
          "--timeout",
          "60",
        ),
      ),
    )
  }

  test("the design command knows its documented flags") {
    // `design --help` documents the local replay lane; the launcher's allowlist omitted it, so
    // `design render --document doc.json --local` warned about the flags it was built around.
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "design",
        listOf(
          "--local",
          "--document",
          "doc.json",
          "--catalog",
          "wear-m3.bundle",
          "--assets",
          "assets",
          "--components",
          "m3-catalog=components.json",
        ),
      ),
    )
  }

  test("groups are disjoint and don't collide with core, meta, or group names") {
    val grouped = CliRouter.GROUPS.values.flatten()
    assertEquals(grouped.size, grouped.toSet().size, "a command appears in two groups")

    val core = CliRouter.CORE.toSet()
    val meta = CliRouter.META.toSet()
    assertTrue((grouped.toSet() intersect core).isEmpty(), "a grouped command is also core")
    assertTrue((grouped.toSet() intersect meta).isEmpty(), "a grouped command is also meta")
    // A group name must not also be a flat command, or `compose-preview <name>` is ambiguous.
    assertTrue(
      (CliRouter.GROUP_NAMES intersect CliRouter.KNOWN_FLAT).isEmpty(),
      "a group name collides with a command name",
    )
  }

  test("grouped form dispatches to the subcommand with the group token stripped") {
    assertEquals(
      CliRouter.Route.Run("a11y", listOf("--json")),
      CliRouter.route(arrayOf("inspect", "a11y", "--json")),
    )
    // A flag may precede the subcommand.
    assertEquals(
      CliRouter.Route.Run("record", listOf("--module", ":app", "--out", "r.gif")),
      CliRouter.route(arrayOf("capture", "--module", ":app", "record", "--out", "r.gif")),
    )
  }

  test("flat names remain valid back-compat aliases") {
    assertEquals(
      CliRouter.Route.Run("browse", listOf("--module", ":app")),
      CliRouter.route(arrayOf("browse", "--module", ":app")),
    )
    assertEquals(CliRouter.Route.Run("a11y", emptyList()), CliRouter.route(arrayOf("a11y")))
    assertEquals(
      CliRouter.Route.Run("render", listOf("--output", "out.png")),
      CliRouter.route(arrayOf("render", "--output", "out.png")),
    )
  }

  test("android-simulator is a core command and launch stays its trampoline") {
    assertTrue("android-simulator" in CliRouter.CORE)
    assertEquals(
      CliRouter.Route.Run("android-simulator", listOf("app.apk", "--control", "stdio")),
      CliRouter.route(arrayOf("android-simulator", "app.apk", "--control", "stdio")),
    )
    // The original name, flat and grouped, still routes: to the trampoline that runs the same code.
    assertEquals(
      CliRouter.Route.Run("launch", listOf("app.apk")),
      CliRouter.route(arrayOf("launch", "app.apk")),
    )
    assertEquals(
      CliRouter.Route.Run("launch", listOf("app.apk")),
      CliRouter.route(arrayOf("capture", "launch", "app.apk")),
    )
    // The simulator's own usage is the standalone binary's; launch's points there.
    assertTrue(LaunchCommand.USAGE.contains("an alias of `compose-preview android-simulator`"))
  }

  test("launch and android-simulator accept the same simulator flags") {
    val argv = listOf("app.apk", "--control", "stdio", "--launcher", "--pair", "w.apk", "--adb")
    assertEquals(emptyList(), CliFlagValidation.unknownFlags("launch", argv))
    assertEquals(emptyList(), CliFlagValidation.unknownFlags("android-simulator", argv))
    // `android-simulator dwf-runtime …` reads dwf-runtime's flags too.
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "android-simulator",
        listOf("dwf-runtime", "install", "--apk", "r.apk", "--force"),
      ),
    )
    // Paired project builds and session daemon flags are recognized too.
    assertEquals(
      emptyList(),
      CliFlagValidation.unknownFlags(
        "android-simulator",
        listOf(
          "start",
          "--session",
          "pair",
          "--timeout",
          "60000",
          "--window",
          "--project",
          ".",
          "--module",
          ":androidApp",
          "--pair-module",
          ":wearApp",
          "--firebase-emulator",
          "auth",
        ),
      ),
    )
  }

  test("unknown valued flag before a command still routes to that command for validation") {
    assertEquals(
      CliRouter.Route.Run("render", listOf("--fitler", "Button")),
      CliRouter.route(arrayOf("--fitler", "Button", "render")),
    )
    assertEquals(
      CliRouter.Route.Run("a11y", listOf("--fitler", "Button")),
      CliRouter.route(arrayOf("inspect", "--fitler", "Button", "a11y")),
    )
    // A value belonging to a known flag must not be recovered as the command.
    assertEquals(
      CliRouter.Route.Run("list", listOf("--fitler", "Button", "--filter", "render")),
      CliRouter.route(arrayOf("--fitler", "Button", "--filter", "render", "list")),
    )
  }

  test("ordinary unknown first positional stays an unknown command") {
    assertEquals(
      CliRouter.Route.Unknown("frobnicate"),
      CliRouter.route(arrayOf("frobnicate", "render")),
    )
  }

  test("group named alone or with an unknown subcommand prints its listing") {
    assertEquals(
      CliRouter.Route.GroupUsage("inspect", isError = false),
      CliRouter.route(arrayOf("inspect")),
    )
    assertEquals(
      CliRouter.Route.GroupUsage("inspect", isError = true),
      CliRouter.route(arrayOf("inspect", "bogus")),
    )
  }

  test("unknown command and no command are distinguished") {
    assertEquals(CliRouter.Route.Unknown("frobnicate"), CliRouter.route(arrayOf("frobnicate")))
    assertEquals(CliRouter.Route.NoCommand, CliRouter.route(arrayOf("--json")))
    assertEquals(CliRouter.Route.TopUsage(full = false), CliRouter.route(arrayOf("--help")))
    assertEquals(CliRouter.Route.TopUsage(full = true), CliRouter.route(arrayOf("--help", "--all")))
  }

  test("every non-core, non-meta command lives in exactly one group") {
    val ungrouped = (COMMANDS.keys - CliRouter.CORE.toSet() - CliRouter.META.toSet())
    val grouped = CliRouter.GROUPS.values.flatten().toSet()
    assertEquals(grouped, ungrouped, "commands missing from a group (or grouped but undispatched)")
  }

  test("the compose-render surface verbs route to the existing commands") {
    fun r(vararg args: String) = CliRouter.route(arrayOf(*args))
    assertEquals(CliRouter.Route.Run("a11y", listOf("--json")), r("check", "a11y", "--json"))
    assertEquals(
      CliRouter.Route.Run("guidelines", listOf("--module", ":app")),
      r("check", "--module", ":app", "guidelines"),
    )
    assertEquals(CliRouter.Route.GroupUsage("check", isError = false), r("check"))
    assertEquals(CliRouter.Route.GroupUsage("check", isError = true), r("check", "render"))

    assertEquals(CliRouter.Route.Run("list", listOf("--json")), r("list", "previews", "--json"))
    assertEquals(CliRouter.Route.Run("list", listOf("--json")), r("list", "--json"))
    assertEquals(CliRouter.Route.Run("devices", emptyList()), r("list", "devices"))
    assertEquals(
      CliRouter.Route.Run("show-resources", listOf("--module", ":app")),
      r("list", "--module", ":app", "resources"),
    )

    assertEquals(CliRouter.Route.Run("diff-semantics", listOf("a", "b")), r("diff", "a", "b"))
    assertEquals(CliRouter.Route.Run("update", listOf("--dry-run")), r("self-update", "--dry-run"))

    assertEquals(CliRouter.Route.Run("share-preview", listOf("out.png")), r("share", "out.png"))
    // A share group command still wins, and `share` alone still lists the group.
    assertEquals(CliRouter.Route.Run("serve", emptyList()), r("share", "serve"))
    assertEquals(CliRouter.Route.GroupUsage("share", isError = false), r("share"))
  }

  test("the surface verbs collide with no command") {
    val verbs = CliRouter.SURFACE_GROUPS.keys + CliRouter.SURFACE_RENAMES.keys
    assertTrue((verbs intersect CliRouter.KNOWN_FLAT).isEmpty())
    assertTrue((verbs intersect CliRouter.GROUP_NAMES).isEmpty())
    assertTrue(CliRouter.SURFACE_RENAMES.values.all { it in CliRouter.KNOWN_FLAT })
    assertTrue(CliRouter.LIST_KINDS.values.all { it in CliRouter.KNOWN_FLAT })
  }

  test("the compose-render help names only commands that route") {
    val commands =
      COMPOSE_RENDER_USAGE.lineSequence()
        .dropWhile { it.trim() != "Commands:" }
        .drop(1)
        .takeWhile { it.isNotBlank() }
        // A command line is indented by two; a wrapped description by more.
        .filter { it.startsWith("  ") && !it.startsWith("   ") }
        .map { it.trim().substringBefore(' ') }
        .toList()
    assertEquals(11, commands.size, commands.toString())
    for (command in commands) {
      assertTrue(CliRouter.route(arrayOf(command, "--help")) !is CliRouter.Route.Unknown, command)
    }
  }

  val retired =
    listOf(
      "show" to "compose-render show is now compose-render render",
      "devices" to "compose-render devices is now compose-render list devices",
      "show-resources" to "compose-render show-resources is now compose-render list resources",
      "a11y --json" to "compose-render a11y is now compose-render check a11y",
      "guidelines key status" to "compose-render guidelines is now compose-render check guidelines",
      "diff-semantics a b" to "compose-render diff-semantics is now compose-render diff",
      "share-preview out.png" to "compose-render share-preview is now compose-render share",
      "share share-preview out.png" to
        "compose-render share share-preview is now compose-render share",
      "update" to "compose-render update is now compose-render self-update",
      "render-matrix" to
        "compose-render render-matrix is now compose-render mcp call render_matrix",
      "record --out r.gif" to "compose-render record is now compose-render mcp call record_preview",
      "history list" to "compose-render history is now compose-render mcp call history_list",
      "profile p.json" to "compose-render profile was removed",
      "launch app.apk" to "compose-render launch is now android-simulator (install: ",
      "android-simulator app.apk" to "compose-render android-simulator is now android-simulator (",
      "setup dwf-runtime" to
        "compose-render setup dwf-runtime is now android-simulator dwf-runtime",
      "inspect" to "compose-render inspect was removed",
      "inspect a11y" to "compose-render inspect a11y is now compose-render check a11y",
      "inspect review" to "compose-render inspect review is now compose-render review",
      "capture bundle pack" to "compose-render capture bundle is now compose-render bundle",
    )
  for ((typed, message) in retired) {
    test("compose-render refuses `$typed` and names its replacement") {
      val args = typed.split(' ').toTypedArray()
      val route = CliRouter.route(args, invokedAs = CliName.CURRENT)
      assertTrue(route is CliRouter.Route.Retired, route.toString())
      assertTrue(route.message.startsWith(message), route.message)
      assertTrue(
        CliRouter.route(args, invokedAs = CliName.LEGACY) !is CliRouter.Route.Retired,
        "compose-preview keeps `$typed`",
      )
    }
  }

  for (typed in
    listOf(
      "render Home",
      "list",
      "list previews",
      "list devices",
      "list resources",
      "check",
      "check a11y",
      "check guidelines key status",
      "diff a b",
      "doctor",
      "bundle pack",
      "rc dump a.rc",
      "share",
      "share out.png",
      "share serve",
      "setup",
      "setup provision",
      "mcp serve",
      "self-update",
      "serve",
      "browse",
      "ui-builder",
      "design list",
      "a2ui render",
      "auth status",
      "review",
      "extensions list",
      "build-host --stdio",
      "version",
    )) {
    test("compose-render runs `$typed` as compose-preview does") {
      val args = typed.split(' ').toTypedArray()
      assertEquals(
        CliRouter.route(args, invokedAs = CliName.LEGACY),
        CliRouter.route(args, invokedAs = CliName.CURRENT),
      )
    }
  }

  test("compose-render's full help lists no retired command, and keeps the option reference") {
    val help = composeRenderFullUsage()
    val commands = help.substringBefore("\nOptions:\n")
    for (old in listOf("show ", "render-matrix ", "diff-semantics", "share-preview", "a11y  ")) {
      assertTrue(old !in commands, old)
    }
    assertTrue("--variant <name>" in help)
  }
}
