package ee.schimke.composeai.cli

/**
 * The shared options of the `compose-render` command line (compose-agent-plugins
 * `docs/product-split.md`, "Shared options"), rewritten onto the flags the commands already read.
 * Applied only when the CLI runs as `compose-render`: `compose-preview` keeps its flags for the
 * deprecation window. Every older spelling still works under both names.
 * - `<preview>` positional: the `--preview` matching rule (id, `Class.function`, function name or
 *   substring); with `--exact`, an exact id (`--id`).
 * - `-o <path>`: `--output <path>`, wherever a command takes `--output` and not `-o` itself.
 * - `-v` / `-vv`: progress lines (`--progress`) / full Gradle output (`--verbose`), on the preview
 *   commands. `compose-preview` keeps `-v` as `--verbose`.
 */
internal object CliSurface {

  /** The preview commands: the ones that select previews and drive a Gradle render. */
  val PREVIEW_COMMANDS: Set<String> =
    setOf("render", "show", "list", "a11y", "guidelines", "review")

  /** `guidelines key …` and `guidelines models` are subcommands, not preview names. */
  private val GUIDELINES_SUBCOMMANDS = setOf("key", "models")

  sealed interface Result {
    data class Args(val args: List<String>) : Result

    data class Error(val message: String) : Result
  }

  fun normalize(
    command: String,
    args: List<String>,
    invokedAs: String = CliName.invokedAs(),
  ): Result {
    if (invokedAs != CliName.CURRENT) return Result.Args(args)
    if (command == "guidelines" && CliFlags.firstPositional(args) in GUIDELINES_SUBCOMMANDS) {
      return Result.Args(args)
    }
    val allowed = CliFlagValidation.BY_COMMAND[command].orEmpty()
    val out = mutableListOf<String>()
    val previews = mutableListOf<String>()
    val preview = command in PREVIEW_COMMANDS
    var exact = false
    var index = 0
    while (index < args.size) {
      val arg = args[index]
      when {
        arg == "--" -> {
          // Everything after `--` is an operand: a preview name on the preview commands (so a name
          // may start with `-`), passed through as it is everywhere else.
          val rest = args.subList(index + 1, args.size)
          if (preview) previews += rest else out += args.subList(index, args.size)
          break
        }
        preview && arg == "--exact" -> exact = true
        preview && arg == "-vv" -> out += "--verbose"
        preview && arg == "-v" -> out += "--progress"
        (arg == "-o" || arg.startsWith("-o=")) && "--output" in allowed && "-o" !in allowed -> {
          if (arg == "-o") {
            val value = args.getOrNull(index + 1) ?: return Result.Error("-o needs a path")
            out += listOf("--output", value)
            index++
          } else {
            out += "--output=${arg.removePrefix("-o=")}"
          }
        }
        arg in CliFlags.VALUE_FLAGS -> {
          out += arg
          args.getOrNull(index + 1)?.let { out += it }
          index++
        }
        arg.startsWith("-") -> out += arg
        preview -> previews += arg
        else -> out += arg
      }
      index++
    }
    if (previews.isEmpty()) {
      return if (exact) Result.Error("--exact needs a preview id") else Result.Args(out)
    }
    if (previews.size > 1) {
      return Result.Error(
        "name one preview (got ${previews.joinToString(" ")}); " +
          "--filter <substring> selects several",
      )
    }
    val flag = if (exact) "--id" else "--preview"
    if (out.any { it == flag || it.startsWith("$flag=") }) {
      return Result.Error("name the preview once: either `${previews.single()}` or $flag")
    }
    return Result.Args(out + listOf(flag, previews.single()))
  }
}
