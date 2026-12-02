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
    } else {
      "$LEGACY is now $CURRENT: run `$CURRENT $command ...`. " +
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
