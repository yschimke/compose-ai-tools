package ee.schimke.composeai.cli

/**
 * Command routing: top-level verbs, command groups (`compose-preview <group> <command>`), and the
 * pure [route] from argv to a [Route]. Every command stays callable by its original flat name;
 * groups are additive. [route] is side-effect-free so `CliRouterTest` can test every path, and that
 * test also pins `Main`'s factory table to this router.
 */
internal object CliRouter {
  /** Top-level commands shown first and not nested under a group. */
  val CORE: List<String> =
    listOf(
      "browse",
      "render",
      "show",
      "list",
      "show-resources",
      "doctor",
      "mcp",
      // A standalone feature rather than a preview verb: a whole APK on a simulated device.
      "android-simulator",
    )

  /**
   * Command groups, in display order. `compose-preview <group> <command>` dispatches to the
   * command; each command is also reachable by its bare flat name. A group named with no (or an
   * unknown) subcommand prints the group's listing.
   */
  val GROUPS: Map<String, List<String>> =
    linkedMapOf(
      "inspect" to
        listOf(
          "a11y",
          "diff-semantics",
          "devices",
          "extensions",
          // Design-guideline findings from a model, beside `a11y`'s deterministic ones.
          "guidelines",
          // `guidelines` judged by the agent running it (prompt mode) unless --backend says
          // otherwise.
          "review",
          "history",
          // Next to `history` on purpose: different branch and shape (see HistoryManifestCommand).
          "history-manifest",
          "profile",
          // Under `inspect` because `rc dump` / `rc header` look inside opaque `.rc` documents; `rc
          // compile` stays with them since it is one codec.
          "rc",
        ),
      // `launch` is `android-simulator` under its original name (a trampoline, see LaunchCommand):
      // it runs a whole APK rather than one preview, but captures the same way.
      "capture" to listOf("render-matrix", "render-cases", "record", "bundle", "launch"),
      // `build-host`, `ui-builder`, `design` and `a2ui` sit with `serve` because they are faces of
      // the same server binary: `build-host` is the Gradle half `serve` spawns, `ui-builder`
      // launches its `ui` command, and `design` / `a2ui` are clients of a running server.
      "share" to listOf("serve", "ui-builder", "design", "a2ui", "build-host", "share-preview"),
      "setup" to
        listOf("update", "provision", "dwf-runtime", "init-script", "pin", "auth", "bazel", "buck"),
    )

  /**
   * The `compose-render` surface's verbs that are not commands of their own (compose-agent-plugins
   * `docs/product-split.md`, "The `compose-render` command line"). Each routes to an existing
   * command, whose own name `compose-preview` keeps and `compose-render` refuses with its
   * replacement ([CliName.retired]):
   * - `check a11y|guidelines` is a group;
   * - `list previews|devices|resources` routes by its first word (bare `list` is `list previews`);
   * - `share <path>…` is `share-preview` unless the word after it is a `share` group command;
   * - `diff` is `diff-semantics` and `self-update` is `update`.
   */
  val SURFACE_GROUPS: Map<String, List<String>> =
    linkedMapOf("check" to listOf("a11y", "guidelines"))

  val SURFACE_RENAMES: Map<String, String> =
    mapOf("diff" to "diff-semantics", "self-update" to "update")

  val LIST_KINDS: Map<String, String> =
    mapOf("previews" to "list", "devices" to "devices", "resources" to "show-resources")

  /** Pseudo-commands that aren't backed by a `Command` class but are valid flat verbs. */
  val META: List<String> = listOf("version", "help")

  val GROUP_NAMES: Set<String> = GROUPS.keys

  /** Every command reachable by flat name (core + grouped + meta). */
  val KNOWN_FLAT: Set<String> = (CORE + GROUPS.values.flatten() + META).toSet()

  fun subcommandsOf(group: String): List<String> = GROUPS[group] ?: SURFACE_GROUPS[group].orEmpty()

  /** The group a flat command belongs to, or `null` for core/meta commands. */
  fun groupOf(command: String): String? = GROUPS.entries.firstOrNull { command in it.value }?.key

  /**
   * A routing decision for argv that has already passed the `--version` / empty-args short-circuit.
   */
  sealed interface Route {
    /** Run [command] with [args] (the command token, and any consumed group token, removed). */
    data class Run(val command: String, val args: List<String>) : Route

    /** Print a group's command listing. [isError] when an unknown subcommand was given (exit 1). */
    data class GroupUsage(val group: String, val isError: Boolean) : Route

    /** Top-level `--help` with no command. */
    data class TopUsage(val full: Boolean) : Route

    /** No command token and not a help request (exit 1). */
    data object NoCommand : Route

    /** A leading token that isn't a known command or group (exit 1). */
    data class Unknown(val command: String) : Route

    /** A name `compose-render` no longer accepts; [message] names its replacement (exit 1). */
    data class Retired(val message: String) : Route
  }

  private val SURFACE_VERBS: Set<String> = SURFACE_GROUPS.keys + SURFACE_RENAMES.keys

  fun route(args: Array<String>, invokedAs: String = CliName.invokedAs()): Route {
    val commandIndex = findCommandIndex(args, KNOWN_FLAT + GROUP_NAMES + SURFACE_VERBS)
    if (commandIndex < 0) {
      return if ("--help" in args || "-h" in args) Route.TopUsage(full = "--all" in args)
      else Route.NoCommand
    }

    val command = args[commandIndex]
    val rest = args.toMutableList().apply { removeAt(commandIndex) }

    if (command !in GROUPS) {
      CliName.retired(command, invokedAs = invokedAs)?.let {
        return Route.Retired(it)
      }
    }
    SURFACE_RENAMES[command]?.let {
      return Route.Run(it, rest)
    }
    if (command == "list") {
      val kindIndex = CliFlags.findCommandIndex(rest.toTypedArray())
      val target = rest.getOrNull(kindIndex)?.let(LIST_KINDS::get)
      if (target != null) {
        return Route.Run(target, rest.toMutableList().apply { removeAt(kindIndex) })
      }
    }
    if (command == "share") {
      val subIndex = CliFlags.findCommandIndex(rest.toTypedArray())
      val sub = rest.getOrNull(subIndex)
      if (sub != null && sub !in subcommandsOf("share")) return Route.Run("share-preview", rest)
    }

    val groupSubs = SURFACE_GROUPS[command] ?: GROUPS[command]
    if (groupSubs != null) {
      val subIndex = findCommandIndex(rest.toTypedArray(), groupSubs.toSet())
      val sub = if (subIndex >= 0) rest[subIndex] else null
      // `check a11y` is the new spelling, so only the older groups can hold a retired name.
      if (command in GROUPS) {
        CliName.retired(sub, group = command, invokedAs = invokedAs)?.let {
          return Route.Retired(it)
        }
      }
      if (sub != null && sub in groupSubs) {
        val subArgs = rest.toMutableList().apply { removeAt(subIndex) }
        return Route.Run(sub, subArgs)
      }
      // Group named alone → its listing (exit 0); group + unknown subcommand → listing + exit 1.
      return Route.GroupUsage(command, isError = sub != null)
    }

    return if (command in KNOWN_FLAT) Route.Run(command, rest) else Route.Unknown(command)
  }

  /**
   * Locate a command, keeping the unknown-command result for ordinary positionals. One recoverable
   * ambiguity: an unknown option's value before the command looks like the command to
   * [CliFlags.findCommandIndex], so continue to the first known command and let per-command
   * validation report the real problem (`--fitler Foo render` warns about `--fitler`).
   */
  private fun findCommandIndex(args: Array<String>, candidates: Set<String>): Int {
    val first = CliFlags.findCommandIndex(args)
    if (first < 0 || args[first] in candidates) return first

    val previous = args.getOrNull(first - 1) ?: return first
    val previousFlag = previous.substringBefore('=')
    val firstCouldBeUnknownFlagValue =
      previous.startsWith("-") && '=' !in previous && previousFlag !in CliFlags.VALUE_FLAGS
    if (!firstCouldBeUnknownFlagValue) return first

    var index = first + 1
    while (index < args.size) {
      val arg = args[index]
      when {
        arg in CliFlags.VALUE_FLAGS -> index += 2
        arg.startsWith("-") -> index++
        arg in candidates -> return index
        else -> index++
      }
    }
    return first
  }
}
