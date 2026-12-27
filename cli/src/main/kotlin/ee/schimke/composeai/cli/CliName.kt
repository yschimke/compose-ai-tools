package ee.schimke.composeai.cli

import ee.schimke.composeai.io.composeAiCacheDir
import java.io.File
import java.time.LocalDate

/**
 * The name this CLI was started as, and the one-line deprecation notice the old name prints.
 *
 * The distribution ships two launchers for the same main class: `bin/compose-render`, the name
 * going forward, and `bin/compose-preview`, kept as an alias for the deprecation window
 * (compose-agent-plugins' `docs/product-split.md`, step 5). The `compose-render` launcher sets
 * [PROPERTY]; a JVM started any other way is the alias.
 *
 * The notice goes to stderr, at most once a day per command, and only to a person at a terminal:
 * agents, hooks, MCP hosts and scripts read stdout and stderr through pipes, and a line they did
 * not ask for is noise there. They learn the new names from the skills instead.
 */
internal object CliName {
  /** System property the `compose-render` launcher sets to its own name. */
  const val PROPERTY: String = "composeai.cli.name"

  const val CURRENT: String = "compose-render"

  const val LEGACY: String = "compose-preview"

  /** Set to anything to silence the notice. */
  const val SILENCE_ENV: String = "COMPOSE_PREVIEW_NO_DEPRECATION"

  /**
   * Commands that print no notice: the agent-facing MCP entry, and the version and help answers.
   */
  private val QUIET: Set<String> = setOf("mcp", "version", "help")

  private data class MovedCommand(
    val replacement: String,
    val binary: String,
    val install: String,
  )

  private const val SIMULATOR_INSTALL: String =
    "curl -fsSL https://raw.githubusercontent.com/yschimke/android-simulator/main/scripts/install.sh | bash"

  private const val SERVER_INSTALL: String =
    "curl -fsSL https://raw.githubusercontent.com/yschimke/compose-preview-server/main/scripts/install.sh | bash"

  /** Commands that now belong to another binary, and the command line that replaces them. */
  private val MOVED: Map<String, MovedCommand> =
    mapOf(
      "android-simulator" to
        MovedCommand("android-simulator", "android-simulator", SIMULATOR_INSTALL),
      "launch" to MovedCommand("android-simulator", "android-simulator", SIMULATOR_INSTALL),
      "dwf-runtime" to
        MovedCommand("android-simulator dwf-runtime", "android-simulator", SIMULATOR_INSTALL),
      "serve" to
        MovedCommand("compose-preview-server serve", "compose-preview-server", SERVER_INSTALL),
      "browse" to
        MovedCommand("compose-preview-server serve", "compose-preview-server", SERVER_INSTALL),
      "ui-builder" to
        MovedCommand("compose-preview-server ui", "compose-preview-server", SERVER_INSTALL),
      "design" to
        MovedCommand("compose-preview-server design", "compose-preview-server", SERVER_INSTALL),
      "a2ui" to
        MovedCommand("compose-preview-server a2ui", "compose-preview-server", SERVER_INSTALL),
    )

  /**
   * Names `compose-render` no longer accepts, and what replaces each. `compose-preview` keeps them
   * all for its deprecation window. `serve`, `browse`, `ui-builder`, `design`, `a2ui`, `auth`,
   * `review` and `extensions` still run under both names (#6794 says what each waits for).
   */
  private val RETIRED: Map<String, String> =
    mapOf(
      "show" to "$CURRENT render",
      "devices" to "$CURRENT list devices",
      "show-resources" to "$CURRENT list resources",
      "a11y" to "$CURRENT check a11y",
      "guidelines" to "$CURRENT check guidelines",
      "diff-semantics" to "$CURRENT diff",
      "share-preview" to "$CURRENT share",
      "update" to "$CURRENT self-update",
      "render-matrix" to "$CURRENT mcp call render_matrix",
      "record" to "$CURRENT mcp call record_preview",
      "history" to "$CURRENT mcp call history_list",
      "android-simulator" to MOVED.getValue("android-simulator").replacement,
      "launch" to MOVED.getValue("launch").replacement,
      "dwf-runtime" to MOVED.getValue("dwf-runtime").replacement,
    )

  /** Groups that only gathered older names; their commands are called directly now. */
  private val RETIRED_GROUPS: Set<String> = setOf("inspect", "capture")

  /**
   * The line `compose-render` prints for a retired [command], or null while it still runs. [group]
   * is the group word typed before it, if any; [command] is null for a group named alone.
   */
  fun retired(command: String?, group: String? = null, invokedAs: String): String? {
    if (invokedAs != CURRENT) return null
    val old = listOfNotNull(CURRENT, group, command).joinToString(" ")
    if (command == "profile") {
      return "$old was removed: put its commands and flags in a shell script"
    }
    val replacement =
      command?.let(RETIRED::get)
        ?: when {
          group !in RETIRED_GROUPS -> return null
          command == null -> return "$old was removed: run `$CURRENT help` for the commands"
          else -> MOVED[command]?.replacement ?: "$CURRENT $command"
        }
    val install = MOVED[command]?.let { " (install: ${it.install})" }.orEmpty()
    return "$old is now $replacement$install"
  }

  /** The name this process was started as. */
  fun invokedAs(property: (String) -> String? = System::getProperty): String =
    property(PROPERTY)?.takeIf { it.isNotBlank() } ?: LEGACY

  /** The notice for running [command] as [invokedAs], or null when it needs none. */
  fun notice(command: String, invokedAs: String): String? {
    if (invokedAs != LEGACY || command in QUIET) return null
    val moved = MOVED[command]
    return if (moved != null) {
      "$LEGACY $command now ships as the ${moved.binary} command: run `${moved.replacement} ...` " +
        "(install: ${moved.install}). This alias goes away in a later release."
    } else if (command == "profile") {
      "$LEGACY is now $CURRENT, which has no profile command: put its commands and flags in a " +
        "shell script. The $LEGACY name goes away in a later release."
    } else {
      val replacement = RETIRED[command] ?: "$CURRENT $command"
      "$LEGACY is now $CURRENT: run `$replacement ...`. " +
        "The $LEGACY name goes away in a later release."
    }
  }

  /**
   * Print [notice] for [command] when a person is at a terminal, nothing has silenced it and it has
   * not been printed for this command today.
   */
  fun warnIfDeprecated(
    command: String,
    invokedAs: String = invokedAs(),
    env: (String) -> String? = System::getenv,
    interactive: Boolean = isInteractive(),
    stampDir: File = composeAiCacheDir("cli-notices"),
    today: LocalDate = LocalDate.now(),
    err: (String) -> Unit = System.err::println,
  ) {
    val text = notice(command, invokedAs) ?: return
    if (!interactive || !env(SILENCE_ENV).isNullOrEmpty()) return
    val stamp = File(stampDir, command)
    val day = today.toString()
    if (runCatching { stamp.readText().trim() }.getOrNull() == day) return
    err(text)
    runCatching {
      stampDir.mkdirs()
      stamp.writeText(day)
    }
  }

  /**
   * Whether a person is likely at a terminal. Before JDK 22 a console exists only when stdin and
   * stdout are both terminals; from 22 it always exists and `isTerminal` says whether it is one.
   */
  private fun isInteractive(): Boolean {
    val console = System.console() ?: return false
    return runCatching { console.javaClass.getMethod("isTerminal").invoke(console) as Boolean }
      .getOrDefault(true)
  }
}
