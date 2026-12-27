package ee.schimke.composeai.cli

import kotlin.system.exitProcess

/**
 * Flat command dispatch table: which verbs exist and how each is constructed. [CliRouter] decides
 * what to run; `CliRouterTest` pins these keys to [CliRouter.KNOWN_FLAT].
 */
internal val COMMANDS: Map<String, (List<String>) -> Unit> =
  mapOf(
    "show" to { a -> runProjectPreviewCommand("show", a) },
    "show-resources" to { a -> ShowResourcesCommand(a).run() },
    "list" to { a -> runProjectPreviewCommand("list", a) },
    "render" to { a -> runProjectPreviewCommand("render", a) },
    "render-matrix" to { a -> RenderMatrixCommand(a).run() },
    "render-cases" to { a -> RenderCasesCommand(a).run() },
    "record" to { a -> RecordPreviewCommand(a).run() },
    "android-simulator" to { a -> SimulatorLauncherCommand(a).run() },
    // The original name of `android-simulator`, kept as a trampoline to it.
    "launch" to { a -> LaunchCommand(a).run() },
    "a11y" to { a -> A11yCommand(a).run() },
    "guidelines" to
      { a ->
        when (a.firstOrNull()) {
          "key" -> GuidelinesKeyCommand(a.drop(1)).run()
          "models" -> GuidelinesModelsCommand(a.drop(1)).run()
          else -> GuidelinesCommand(a).run()
        }
      },
    "review" to { a -> GuidelinesCommand(a, review = true).run() },
    "diff-semantics" to { a -> SemanticsDiffCommand(a).run() },
    "history" to { a -> HistoryCommand(a).run() },
    "history-manifest" to { a -> HistoryManifestCommand(a).run() },
    "extensions" to { a -> ExtensionsCommand(a).run() },
    "profile" to { a -> ProfileCommand(a).run() },
    "doctor" to { a -> DoctorCommand(a).run() },
    "devices" to { a -> DevicesCommand(a).run() },
    "browse" to { a -> BrowseCommand(a).run() },
    "serve" to { a -> ServeCommand(a).run() },
    "ui-builder" to { a -> UiBuilderCommand(a).run() },
    "design" to { a -> DesignCommand(a).run() },
    "a2ui" to { a -> A2uiCommand(a).run() },
    "bazel" to { a -> BazelCommand(a).run() },
    "buck" to { a -> BazelCommand(a + listOf("--build-system", "buck")).run() },
    "build-host" to { a -> BuildHostCommand(a).run() },
    "share-preview" to { a -> SharePreviewCommand(a).run() },
    "bundle" to { a -> BundleCommand(a).run() },
    "rc" to { a -> RcCommand(a).run() },
    "mcp" to { a -> McpCommand(a).run() },
    "update" to { a -> UpdateCommand(a).run() },
    "provision" to { a -> ProvisionCommand(a).run() },
    "dwf-runtime" to { a -> SimulatorLauncherCommand(listOf("dwf-runtime") + a).run() },
    "init-script" to { a -> InitScriptCommand(a).run() },
    "pin" to { a -> PinCommand(a).run() },
    "auth" to { a -> AuthCommand(a).run() },
    "version" to { _ -> println("${CliName.invokedAs()} $BUNDLE_VERSION") },
    "help" to { a -> printUsage(full = "--all" in a) },
  )

fun main(args: Array<String>) {
  if (args.isEmpty()) {
    printUsage()
    exitProcess(0)
  }

  // `--version` / `-V` short-circuit ahead of command parsing — works alongside any other flags
  // so `compose-preview --version --json` still answers the version question. Mirror Unix
  // convention (`-V` not `-v`, since `-v` is `--verbose` everywhere else in this CLI).
  if (args.any { it == "--version" || it == "-V" }) {
    println("${CliName.invokedAs()} $BUNDLE_VERSION")
    exitProcess(0)
  }

  // Before any command runs, so modules that read the older offline properties honour the switch.
  NetworkPolicy.applyToProcess()

  when (val route = CliRouter.route(args)) {
    is CliRouter.Route.Run -> {
      val args =
        when (val surface = CliSurface.normalize(route.command, route.args)) {
          is CliSurface.Result.Args -> surface.args
          is CliSurface.Result.Error -> {
            System.err.println("${CliName.CURRENT} ${route.command}: ${surface.message}")
            exitProcess(1)
          }
        }
      for (flag in CliFlagValidation.unknownFlags(route.command, args)) {
        System.err.println(CliFlagValidation.unknownFlagNote(route.command, flag))
      }
      CliName.warnIfDeprecated(route.command)
      try {
        COMMANDS.getValue(route.command).invoke(args)
      } catch (e: NoCredentialHomeException) {
        // Handled at this one boundary so every consumer of the grant store (not just
        // `AuthCommand`) prints the remedy instead of a stack trace.
        System.err.println("compose-preview: ${e.message}")
        exitProcess(1)
      } catch (e: NetworkDisabledException) {
        // One boundary for every refused outbound path: the message names the switch and remedy.
        System.err.println("compose-preview: ${e.message}")
        exitProcess(1)
      }
    }
    is CliRouter.Route.GroupUsage -> {
      printGroupUsage(route.group)
      exitProcess(if (route.isError) 1 else 0)
    }
    is CliRouter.Route.Retired -> {
      System.err.println(route.message)
      exitProcess(1)
    }
    is CliRouter.Route.TopUsage -> printUsage(full = route.full)
    CliRouter.Route.NoCommand -> {
      System.err.println("No command specified.")
      printUsage()
      exitProcess(1)
    }
    is CliRouter.Route.Unknown -> {
      System.err.println("Unknown command: ${route.command}")
      printUsage()
      exitProcess(1)
    }
  }
}

/**
 * `compose-render`'s short help: the simplified surface only (compose-agent-plugins
 * `docs/product-split.md`, "The `compose-render` command line"). Anything more complex is an MCP
 * tool, reached from the command line with `mcp call`. `help --all` adds the commands on their way
 * to other binaries and the shared option reference.
 */
internal val COMPOSE_RENDER_USAGE: String =
  """
  compose-render — render Compose @Previews to PNG outside Android Studio

  Usage: compose-render <command> [options]

  Commands:
    render  [<preview>]                   Render and report each preview; -o <path> writes one
    list    [previews|devices|resources]  What can be rendered, and on what
    check   a11y|guidelines [<preview>]   Accessibility (ATF) or design-guideline findings
    diff                                  Semantic diff between two renders
    doctor                                Check Java, Gradle and the project before editing them
    bundle  pack|inspect|extract|render|verify
                                          Self-contained preview bundles
    rc      compile|dump|header           Remote Compose documents
    share   [<path>…]                     Share renders as a gist or capture branch
    setup   provision|pin|init-script|bazel|buck
                                          Install and wire up the render toolchain
    mcp     serve|call|install|doctor     The MCP server; `mcp call <tool>` runs any MCP tool once
    self-update                           Update this command

  Anything more complex (render matrices, recordings, data products, history) is an MCP tool:
    compose-render mcp call --list
    compose-render mcp call render_matrix --input args.json

  <preview> is an id, Class.function, function name or substring (--exact: an exact id;
  --filter <substring> selects several). Common options: --module <m>, --json, -o <path>,
  -v (progress) / -vv (full Gradle output). Exit codes: 0 ok, 1 tool or build error, 2 a render
  failed or a --fail-on threshold tripped, 3 nothing matched, 4 waiting for input.
  Each command's --help lists its own options; `help --all` has the full option reference.
  """
    .trimIndent()

/**
 * Print a single group's command listing (`compose-preview <group>` with no/unknown subcommand).
 */
private fun printGroupUsage(group: String) {
  val subs = CliRouter.subcommandsOf(group)
  val name = CliName.invokedAs()
  println(
    """
    $name $group — ${subs.joinToString(", ")}

    Usage: $name $group <command> [options]
           (each is also callable directly, e.g. `$name ${subs.firstOrNull() ?: ""}`)

    Run `$name help --all` for the full command + flag reference.
    """
      .trimIndent(),
  )
}

/**
 * Tiered help: a short core view by default, the full command and flag reference with `help --all`.
 */
private fun printUsage(full: Boolean = false) {
  if (full) {
    printFullUsage()
    return
  }
  if (CliName.invokedAs() == CliName.CURRENT) {
    println(COMPOSE_RENDER_USAGE)
    return
  }
  println(
    """
    compose-preview — Compose Preview CLI

    Usage: compose-preview [options] <command> [options]

    Core commands:
      browse           Discover @Previews and open the streamlined component browser
      render           Render every @Preview to PNG; --output copies one match to disk
      show             Discover + render previews; print id, path, sha256, changed flag
      list             List discovered previews
      show-resources   Render Android XML resource previews (vector / adaptive-icon / …)
      doctor           Verify Java 17 + Compose/AGP environment before editing Gradle files
      mcp              MCP server lifecycle for agents: serve | call | install | doctor
      android-simulator
                       Run an APK in Robolectric's simulator: no emulator, no device
      version          Print the installed bundle version and exit
      help             Show this message (`help --all` for every command + flag)

    Command groups (each command is also callable directly by its name):
      inspect   a11y · guidelines · diff-semantics · devices · extensions · history · profile · rc
      capture   render-matrix · record · bundle · launch (= android-simulator)
      share     serve · ui-builder · design · share-preview
      setup     update · provision · init-script · pin · auth · bazel · buck
    Run `compose-preview <group>` to list a group, or `help --all` for every command + flag.

    Project builds: Gradle settings/wrapper first, then a Buck2 project or Bazel workspace.
      list/render/show accept --target <label> and --build-system auto|gradle|bazel|buck.

    Common options: --module <name>, --filter <pattern>, --id <exact>,
      --preview <ref>, --json, --output <path>, --verbose/-v. Full list under
      `help --all`.
    """
      .trimIndent(),
  )
}

private fun printFullUsage() {
  println(if (CliName.invokedAs() == CliName.CURRENT) composeRenderFullUsage() else FULL_USAGE)
}

/**
 * `compose-render help --all`: the short help, the commands on their way to other binaries, and the
 * option reference both names share.
 */
internal fun composeRenderFullUsage(): String {
  val options = FULL_USAGE.substring(FULL_USAGE.indexOf("\nOptions:\n"))
  return COMPOSE_RENDER_USAGE +
    """


    Still here until they move out or fold into the commands above:
      serve, browse, ui-builder, design, a2ui    → compose-preview-server
      auth                                       → compose-catalog
      review, extensions, history-manifest, render-cases, build-host
    """
      .trimIndent() +
    "\n" +
    options
}

private val FULL_USAGE: String =
  """
  compose-preview — Compose Preview CLI

  Usage: compose-preview [options] <command> [options]

  Commands are grouped (inspect · capture · share · setup); run `compose-preview <group>` to
  list one. Every command below is also reachable as `compose-preview <group> <command>`.

  Commands:
    show             Discover and render previews; print id, path, sha256, changed flag
    show-resources   Render Android XML resource previews (vector, animated-vector,
                     adaptive-icon); same id/path/sha/changed shape as `show`. Sibling
                     command, separate from `show` because the workflows are disjoint —
                     see also `compose-preview-show-resources/v1` JSON envelope.
    list             List discovered previews
    render           Render previews; with --output copies a single match to disk.
                     --bundle additionally packs each module's previews into a
                     portable PNG+ZIP bundle (off by default). --format svg emits
                     the editable compose/figma-svg vector per preview (into
                     renders/<id>.svg, or --output for a single match) alongside
                     the PNGs — driven through a short-lived render daemon. Combine
                     --format svg --bundle to inject the vectors into each module's
                     bundle.png as previews/<id>.figma.svg.
    render-matrix    Render one preview across a cross-product of display axes
                     (--device/--locale/--ui-mode/--font-scale); per-cell hashes +
                     optional --contact-sheet grid PNG.
    record           Record a scripted session against an already-compiled @Preview into a
                     GIF/APNG/MP4/WebM. One command, no daemon/MCP knowledge:
                       compose-preview record --preview <ref> --script <file.json> --out <file>
                     --preview takes an id, a `Class.function` reference, or a unique substring;
                     --script is a JSON array of RecordingScriptEvent (tap/drag/pinch/keys, the
                     same vocabulary MCP record_preview uses). The encoder is picked from the
                     --out extension unless --format is given. gif/apng are always available
                     (pure-JVM); mp4/webm need ffmpeg on PATH. Scripts may include Maestro-style
                     assert.visible / assert.notVisible events (with a target); a failed assertion
                     still writes the recording but exits non-zero (code 2).
    android-simulator
                     Run an APK in Robolectric's simulator: a window driven by mouse and keyboard,
                     or with --control stdio a JSON-lines channel to tap, type, screenshot,
                     read the UI hierarchy, start activities/services and send broadcasts.
                     The APK's dex is converted once and cached. Needs Java 21+ and an
                     Android SDK. `android-simulator dwf-runtime` manages the Wear watch-face
                     runtime it uses. See preview.coo.ee/start/simulator/ and docs/SIMULATOR.md.
    launch           The original name of `android-simulator`: the same command and flags.
    a11y             Render previews with the a11y data extension on and
                     print ATF findings. `show --with-extension a11y` runs the same
                     daemon pass; `a11y` also exits non-zero when ATF data is
                     unavailable.
    review           Review rendered previews against their catalog's design guidelines.
                     --backend auto (the default) picks prompt inside an agent session,
                     OpenRouter with a usable key, prompt otherwise, and says why.
                     prompt: the agent running the command is the model: writes each
                     request to build/compose-previews/review/<id>/request.md with its
                     pictures, reads <id>/reply.json on the next run, and writes the
                     follow-up when a reply asks for more evidence. Exits 3 while
                     requests wait for replies. openrouter: as `guidelines`, capped at
                     $0.25 unless --max-cost says otherwise. openai: an OpenAI-compatible
                     endpoint, --base-url <url> (version path included) and --model <id>,
                     key from COMPOSE_PREVIEW_MODEL_KEY or `guidelines key set --for <url>`
                     (none needed on localhost); it reports no cost. Same selection flags
                     as render/show; every `guidelines` flag also applies
    guidelines       Check rendered previews against their catalog's design guidelines
                     (ui-builder.guidelines.json) with a model through OpenRouter, in
                     batches; key from COMPOSE_PREVIEW_OPENROUTER_KEY, else the file
                     `guidelines key set` stores (`guidelines key status|forget`);
                     `guidelines models` lists the --model ids that read pictures. Flags: --model,
                     --max-cost, --rounds, --request-timeout <seconds> (default 300),
                     --concurrency <n> (requests in flight, default 4; 1 is one at a
                     time), --idle-timeout <seconds> (a stream with no token, default
                     120), --no-stream, --provider-sort price|throughput|latency,
                     --preferred-max-latency <s>, --preferred-min-throughput <tok/s>,
                     --reasoning-effort none|minimal|low|medium|high|xhigh|max|default
                     (default low; default sends none, the model's own),
                     --no-triage, --annotate, --guidelines <file|url>,
                     --estimate (print the requests and their predicted cost, and how
                     many previews --max-cost reaches; asks no model and needs no key),
                     --max-variants <n|size-class> (ask n sizes of each preview, largest
                     and smallest first, or the largest in each width class; named
                     variants and themes are always asked; the rest are reported as
                     covered by the size asked; default every size),
                     --checker vision|jev (default vision; jev is EXPERIMENTAL: Jev
                     decides each rule from the render and the text, starting minimal
                     and asking for a11y/source/facts over --rounds (default 3), and
                     leaves rules it cannot tell unchecked),
                     --recheck-model <id> (jev only: ask this vision model again
                     what Jev left unchecked or answered below --recheck-below,
                     default 0.8),
                     --compare-with <guidelines.json> (verdicts vs another run's),
                     --surface / --profile (default: each preview's manifest entry),
                     --previews-json / --renders-dir / --a11y-json /
                     --source-root (no Gradle), --json, --fail-on. Exits 1 on findings
                     at --fail-on, 2 when a model request failed (previews unchecked)
    diff-semantics   Diff two compose/semantics trees (base vs head) and report what
                     changed semantically — a cheap, pixel-free regression signal:
                     `compose-preview diff-semantics <base> <head> [--json] [--fail-on-change]`
    history          Inspect archived render history: `history list|read|diff` over the
                     local filesystem archive or a `--ref` reporting branch
    extensions       Introspect registered data extensions (`extensions list`)
    profile          Run a saved JSON profile: `compose-preview profile <path.json>`. A
                     profile bundles `extensions`, `filter`, `failOn`, and a chosen `report`
                     extension into a single file teams can re-run. Forwards through
                     `ReportCommand`; later flags override profile fields.
    doctor           Verify Java 17 + Compose/AGP environment before editing Gradle files
    devices          List known @Preview(device=...) ids and resolved geometry
    rc               Remote Compose JSON codec, offline (no daemon, no Gradle, no project),
                     plus `upload` to share a document:
                       rc compile <doc.json> -o <doc.rc>   authoring JSON -> binary document
                       rc dump <doc.rc> [--compact] [-o f] binary document -> document JSON
                       rc dump <dir> [--compact]           every .rc under <dir>, in place
                       rc header <doc.rc> [--json]         declared header only, no inflate
                       rc upload <doc.rc> [--serve-url URL] [--name LABEL] [--json]
                                                           expiring permalink on a serve
                                                           --accept-docs host
                     The two JSON dialects are NOT inverses: `compile` reads AndroidX's
                     AUTHORING dialect (remote_compose_schema.json — named resources, infix
                     expressions, modifier shorthands); `dump` writes the DOCUMENT dialect,
                     the operation stream, for reading and diffing. Dumping a compiled
                     document does not give back its source.
    browse           Discover local @Previews and serve the streamlined component browser.
                     Implies local discovery and hides renderer, comparison, history and
                     administration tooling. Use --module when several modules have previews.
    serve            Start a local HTTP server that renders one module's previews on demand and
                     serves them as PNGs with overrides, so you can open or share a network-local
                     link to a specific preview. Read-only; loopback by default, --lan to expose.
                     The shareable link carries an unguessable token (see `serve --help`).
    ui-builder       Build this project's previews and open the Compose UI builder against
                     them, so exported code calls your composables. Launches the preview
                     server's `ui` command; see `ui-builder --help` for its options.
    design           Get a UI-builder design out of a running server: `design render <id>` for a
                     PNG or SVG, `design export <id>` for the generated Kotlin, `design get` for
                     the document, `design list` for what you can see. Launches the preview
                     server's `design` command, which is a client rather than a server: it needs
                     a `--server` that is already up, and exits non-zero when an export is
                     refused, so it composes in CI. See `design --help`.
    a2ui             Render an A2UI document through a running server's playground:
                     `a2ui render --document doc.jsonl -o out.png` draws it with the real
                     Material A2UI catalog. Launches the preview server's `a2ui` command, a
                     client like `design` that needs a `--server` already up. See `a2ui --help`.
    share-preview    Share rendered previews (a markdown report + images, or a directory of
                     PNGs) somewhere openable. Picks the mechanism by what's available: a gist
                     when the GitHub CLI is installed + authenticated, otherwise a push to a
                     per-branch capture branch through the project remote (works in hosted
                     sessions with no `gh`/token). `--mechanism` forces gist|branch.
    bundle           Pack selected previews + minimal classpath into a portable PNG+ZIP polyglot
    mcp              MCP server lifecycle: serve | call | install | doctor (see `mcp help`)
    update           Re-run the bootstrap installer to pull the latest release
                     (--no-modify-path leaves shell startup files alone)
    provision        Fetch everything a render downloads on first use (render daemons, Skiko
                     native, Robolectric's android-all jar, optionally the preview / MCP
                     servers) into ${'$'}{XDG_CACHE_HOME:-~/.cache}/composeai and print the paths
                     and environment for an offline run: `provision [--desktop] [--android]
                     [--server] [--mcp] [--xr] [--host-natives] [--all] [--android-sdk <n>]
                     [--json]`
    bazel            init | list | prepare | render for an existing Compose JVM target.
                     Run `compose-preview bazel --help` for setup and build configuration.
    buck             The same for a Buck2 JVM or Android library, collected through BXL.
    init-script      Materialise the bundled auto-inject init script and print the path
                     (--path, default) or its rendered body (--print). Useful for driving
                     Gradle directly with the same `--init-script` body the CLI uses
                     internally.
    pin              Show or set the project's compose-preview version pin — one version,
                     honoured by the CLI, the VS Code extension and the install / apply
                     GitHub actions. `pin` reports; `pin <version>` / `pin --cli` writes
                     `composePreview.version` into gradle.properties; `pin --remove` clears
                     it.
    auth             Ask a human to grant this agent temporary access to a preview server:
                     `auth request --server <url>` prints a link plus a verification code, waits
                     for the approval, and stores the short-lived token it gets back. Also
                     `auth status`, `auth token`, `auth revoke`. Use this instead of asking for
                     the server's own --token, which is permanent and unscoped.
    version          Print the installed bundle version and exit
    help             Show this help message

  For agents (MCP):
    `compose-preview mcp install|serve` drives the same renders as a push-based, token-frugal
    loop and adds structured data products — accessibility, semantics, layout trees,
    recomposition, live preview state, history. Those data products are also reachable one-shot
    from the commands above (a11y, diff-semantics, history, extensions, record), so MCP is the
    richer surface for an agent loop, not the only way to get the data.

  Options:
    --module <name>      Target module (default: auto-detect all)
    --filter <pattern>   Case-insensitive substring match on preview id. Narrows the Gradle
                         render itself, not just the printed rows: only the matching
                         previews are rendered, and only in the modules that declare them.
                         Previews outside the match keep whatever PNG the last run wrote.
    --id <exact>         Exact match on preview id (narrows the render like --filter)
    --preview <ref>      Preview reference — the loose selector, honoured by render, show,
                         list, show-resources, a11y, render-matrix and serve. Selects a
                         preview when the reference equals its id, equals
                         `<className>.<functionName>`, equals its bare function name, or is
                         a case-insensitive substring of its id (the --filter rule). It may
                         therefore match several previews — `--preview Foo` also takes
                         `FooBar`; reach for --id when exactly one is meant. Combining the
                         three intersects them — every selector you pass has to match — on
                         every command that selects a *set*, render-matrix and serve
                         included. Narrows the Gradle render like --id / --filter on the
                         preview render commands; show-resources filters its output only,
                         since the resource render task is not scoped by any of the three.
                         `record` is the exception, because it needs exactly one preview:
                         --id beats --preview beats --filter — a fixed order, not the order
                         you typed them — and it resolves that one alone, in stages,
                         erroring on an ambiguous reference. So `record --filter Foo --id
                         Bar` records Bar. `history --preview` is a different flag again: an
                         exact
                         preview-id filter over archived entries.
    --id-file <path>     a11y / guidelines: the previews to check, one exact id per line
                         (a set-shaped --id; intersects with the other selectors and
                         narrows the render the same way). An empty or unreadable file is
                         an error, never "every preview".
    --json              Emit JSON (show, list, a11y, devices)
    --brief              JSON only: drop functionName/className/sourceFile/params
    --changed-only       JSON only (show, a11y): drop previews with no changed capture
    --output <path>      Copy a single matched preview to this path (render; the PNG, or the
                         .svg under --format svg)
    --script <path>      record: JSON array of RecordingScriptEvent driving the session
    --out <path>         record: write the encoded recording here (extension auto-selects the
                         format unless --format is set)
    --format <fmt>       render: png (default) | svg — svg emits the editable compose/figma-svg
                         vector per preview (daemon-driven). record: gif | apng | mp4 | webm.
                         gif/apng always available (pure-JVM); mp4/webm need ffmpeg on PATH
    --fps <n>            record: frames per second of the virtual playback clock (default 30)
    --scale <f>          record: capture scale multiplier (default 1.0)
    --overrides <k=v,…>  record: per-render overrides, e.g. touchOverlay=true (also device,
                         localeTag, fontScale, density, widthPx, heightPx, inspectionMode,
                         clockEpochMillis=<epoch-ms> to pin a fake wall clock)
    --bundle             render: after rendering, pack each module's previews into a portable
                         PNG+ZIP bundle at <module>/build/compose-previews/bundle.png. Opt-in —
                         adds a classpath closure walk + jar minimization on top of the render.
    --embed-deps         render (with --bundle): embed reachable third-party jars in the bundle
                         instead of referencing Maven coordinates. Bigger file, renders offline.
    --images[=<mode>]    show: emit rendered PNGs inline using the terminal's image protocol.
                         Default `auto` — on by default in an interactive TTY when a
                         kitty-graphics-capable terminal is detected (`KITTY_WINDOW_ID`,
                         `TERM_PROGRAM` ∈ {WezTerm, ghostty}, or `TERM=xterm-kitty`); silent
                         on every other terminal. Modes: `auto`, `kitty` (force; still
                         TTY-gated), `off` (explicit silence). Multi-capture previews
                         (paused-clock animation frames) emit as a native kitty animation;
                         inter-frame gaps come from `advanceTimeMillis` deltas so playback
                         matches the simulated clock. Always off when stdout is piped or
                         `--json` is set so escape sequences don't pollute captured output.
    --link[=<surface>]   show: print a deep link per preview that opens it in the ChatGPT /
                         Codex sidebar library app (previews_library). Surfaces: desktop
                         (default, codex://), mobile (chatgpt://), web (https://chatgpt.com).
                         Needs the plugin id: --openai-plugin-id <id> [--openai-marketplace
                         <name>], or COMPOSE_PREVIEW_OPENAI_PLUGIN_ID [/ _MARKETPLACE]; without
                         one it says so and prints no link. Text output adds `link:` lines;
                         --json adds a `link` field to each preview.
    --progress           Print per-task milestone/heartbeat lines to stderr
    --verbose, -v        Show full Gradle build output (implies --progress)
    --timeout <seconds>  Gradle build timeout (default: 600)
    --fail-on <level>    a11y: exit non-zero on 'errors' or 'warnings' (default: mirror Gradle)
    --with-extension <id>
                         Enable a data extension for this run (repeatable; comma-separated
                         values accepted). Forwards as `-PcomposePreview.activeExtensions
                         =<comma-list>`. `a11y` is daemon-produced: `show` and `render`
                         with `--with-extension a11y` run the same short-lived daemon pass
                         as `compose-preview a11y` (fetch ATF, write accessibility.json).
                         A plain `show` does not attach a leftover accessibility.json.
                         `compose-preview a11y` exits non-zero when ATF data is unavailable.
    --force=<reason>     Sanctioned escape hatch when a render looks stale: passes
                         --rerun-tasks to Gradle so every input task re-executes. Does NOT
                         run :clean and does NOT touch build/classes/. Each use is logged
                         with a pointer to issue #924 — please report the freshness gap.
    --missing-renders <fail|warn|ignore>
                         Forwarded as `-PcomposePreview.missingRenders=<value>`. Controls
                         how `composePreviewRenderAll` reacts when a preview is listed in
                         the manifest but produced no PNG: `fail` (Gradle plugin default —
                         throws), `warn` (logs + keeps going), `ignore` (silent). Useful
                         for multi-module CI where a handful of stubborn previews would
                         otherwise gate the whole run.
    --variant <name>     Forwarded as `-PcomposePreview.variant=<name>` to every Gradle
                         invocation (model queries and task runs). Pins which AGP variant
                         the plugin attaches its `composePreview*` tasks to in each
                         module — used to disambiguate flavored apps (e.g.
                         `--variant demoDebug`). Without this flag the plugin defaults to
                         `debug` with a build-type suffix fallback, so flavorless modules
                         pick `debug` and flavored modules pick the first `*Debug` variant
                         AGP enumerates (issue #1546). A module whose only variant is not
                         `debug` (a release-only Android library) uses that variant.
    --gradle-arg <arg>   Extra argument forwarded to every Gradle invocation (repeatable),
                         for example `--gradle-arg=-PcomposePreview.rcPlayer=view`. Also
                         accepted by `android-simulator` (`launch`).
    --daemon             doctor: also spawn each module's preview daemon and confirm the
                         `initialize` round-trip succeeds. Adds ~600ms (Desktop) or 3-10s
                         (Android/Robolectric) per module — opt-in because plain `doctor`
                         stays cheap.
    --no-auto-inject     Skip auto-injecting the `ee.schimke.composeai.preview` plugin
                         via a Gradle init script. By default the CLI ships a bundled
                         init script and passes it via `--init-script` on every Gradle
                         invocation, so projects that already apply
                         `com.android.application`, `com.android.library`, or
                         `org.jetbrains.compose` pick up the preview plugin without an
                         edit to `build.gradle.kts`. Set this when the plugin is
                         already wired manually and you don't want the bundled
                         classpath dependency added. `COMPOSE_PREVIEW_NO_AUTO_INJECT=1`
                         is an equivalent environment-variable escape hatch.

  Settings: ~/.compose-preview/settings.json (or COMPOSE_PREVIEW_SETTINGS_FILE) is
  the file the MCP server's settings_update writes; the CLI reads it and never writes
  it. device, darkTheme, fontScale and locale fill whatever render-matrix's axes and
  record's --overrides leave unset (an explicit flag always wins). show and render
  draw each preview as declared and say so when those settings are set. Other keys
  are ignored; a malformed file warns and the defaults apply.

  OSC 9;4 terminal progress (native taskbar/tab progress bar) is on by
  default in a TTY and auto-disables when stdout is piped or redirected.

  JSON output is wrapped in {schema, previews, counts?} (schema:
  compose-preview-show/v1). Each preview includes a `captures[]` array
  with per-capture pngPath/sha256/changed/advanceTimeMillis/scroll.
  For back-compat the top-level pngPath/sha256/changed mirror the first
  capture. State persisted per module under
  <module>/build/compose-previews/.cli-state.json (wiped on `clean`).

  Exit codes: 0 success, 1 build/CLI error, 2 render failure or a11y
  threshold tripped, 3 no previews found / matched.
  """
    .trimIndent()
