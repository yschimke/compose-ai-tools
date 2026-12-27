---
title: Install
layout: default
nav_order: 2
permalink: /install/
---

# Install

**New here? Start at the [home page](../).** This page is the reference for the
parts this repository owns: the CLI's build integration, the Gradle plugin,
CI, and requirements.

| You want | Go to |
|---|---|
| Your coding agent rendering previews (Claude Code, Codex, Antigravity, Cursor) | The `compose-render` plugin from [compose-agent-plugins](https://github.com/yschimke/compose-agent-plugins); the commands are under [Agents](#agents) |
| The Android Simulator (desktop or agent) | [Get started](../#get-started) on the home page |
| Any other agent, or just the CLI | `install.sh`, under [CLI](#cli); flags, `npx skills` and updating are in [compose-render setup](https://github.com/yschimke/skills/blob/main/skills/compose-preview/references/setup.md) |
| Other hosts, and per-host MCP wiring | [host setup](https://github.com/yschimke/compose-agent-plugins/blob/main/docs/host-setup.md) |
| The local vs hosted MCP server, and the one hosted URL | [Agents & MCP](../mcp/#two-mcp-servers-local-and-hosted) |

## CLI

The `compose-render` binary works against any Compose project with **no
build edits** — it injects the preview plugin at runtime via a bundled
Gradle init script. Install it with its own installer:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/scripts/install.sh | bash -s -- --cli-only
```

(Without `--cli-only` the same script also installs the agent skills.)

Then:

```sh
compose-render doctor    # check Java + project compatibility
compose-render list      # scan @Preview annotations
compose-render render    # render every @Preview to PNG
compose-render browse    # Storybook-like local component browser
compose-render mcp call render_matrix --schema  # one preview across a grid: its arguments
compose-render mcp call render_matrix --input args.json
compose-render render-cases remote-document-cases.json --id com.example.MyRemotePreview \
    --contact-sheet                             # Remote Compose documents with their data
```

`render-cases` draws Remote Compose documents someone else produced, each with its own named values,
size and light or dark mode, on the Android lane, so each plays on the platform's own player under
Robolectric. The file is compose-preview-contracts' `RemoteDocumentCasesV1`
(`compose-preview/remote-document-cases/v1`): each case's `id`, `document`, `widthDp`, `heightDp`,
`dark`, `profile` and `namedValues`, in the daemon's own vocabulary. Each case replays in place of a
host Remote Compose preview, so `--id` names one in a module with the Remote Compose connector on
its render classpath. Livery's `renderLiveryPreviews` writes one for every template in a catalog
(`remote-document-cases.json`); `--player` picks `androidx-embedded` (the
default), `androidx-view` or `cmp-android`.

`browse` scans every valid preview module and starts a loopback-only server. When a conventional
executable CMP Wasm browser project owns the previews or depends on their module (including the
common `:shared:ui` → `:webApp` split), its distribution is built and attached automatically.
Java/Android-only composables remain available as rendered snapshots with their sample source.
`--module :shared:ui` is an optional narrowing control, not required setup.

Because the CLI auto-injects, projects that already apply
`com.android.application` / `com.android.library` / `org.jetbrains.compose`
work without touching `build.gradle.kts`. Projects that already declare the
plugin are detected and left alone, so mixed setups don't conflict.

## Pinning one version for every entrypoint

compose-render reaches a project through several doors — the CLI, the VS Code
extension, the CI actions, an explicitly applied Gradle plugin — and by default
each one uses whatever version *it* was installed at. On a project with more
than one door in use that drifts, and a CLI newer than the plugin it's driving
fails in a way that reads like a project misconfiguration ("no modules have the
compose-preview plugin applied") rather than the version skew it is.

Pin the project once:

```sh
compose-render pin --cli      # pin to the CLI you just installed
compose-render pin 1.1.0      # …or to a specific release
compose-render pin            # show the pin, and whether your CLI matches
```

That writes a single line to your `gradle.properties`:

```properties
composePreview.version=1.1.0
```

From then on the CLI auto-injects **that** plugin version, the VS Code extension
applies it too, and CI installs it with `version: pin` on the
[`install`](https://github.com/yschimke/compose-ai-tools/tree/main/.github/actions/install)
action (the [`apply`](https://github.com/yschimke/compose-ai-tools/tree/main/.github/actions/apply)
action's default `cli-version: auto` picks it up with no workflow change). If a
project already pins `composePreviewCli` in `gradle/libs.versions.toml`, that's
read as a pin too — nothing to add.

`compose-render doctor` reports the pin, its source, and whether the CLI on your
`$PATH` matches it. Unpinned projects keep working exactly as before; the pin is
opt-in.

The pin governs the **auto-injected** plugin — the zero-config path above. A module
that declares `id("ee.schimke.composeai.preview") version "…"` itself keeps its own
version, and `compose-render pin` never edits build scripts or version catalogs:
auto-inject already leaves such a module alone, so its declaration is the single
source of truth there. Full model:
[VERSION_PIN.md](https://github.com/yschimke/compose-ai-tools/blob/main/docs/VERSION_PIN.md).

## Builds that apply AGP via a convention plugin

If your build supplies the Android Gradle Plugin through an **included build's
convention plugin** — the `build-logic` / `gradle/conventions` pattern used by
[Now in Android](https://github.com/android/nowinandroid), AndroidX, and
similar repos — auto-inject **cannot** apply the preview plugin, and discovery
will report `0 modules` with failures like:

```
NoClassDefFoundError: com/android/build/api/variant/AndroidComponentsExtension
```

This is a classloader limitation, not a bug. With the convention-plugin layout
AGP is applied by the included build, so AGP's classes live on the *convention
plugin's* classloader. Auto-inject can only add the preview plugin to each
project's **own** buildscript classpath — a sibling classloader that can't see
AGP — so the plugin throws the moment it touches `AndroidComponentsExtension`.
There is no Gradle init-script API to contribute a dependency to an included
build's classpath, so auto-inject genuinely can't reach AGP here.

**Apply the plugin from your convention plugin instead.** That puts it on the
same classloader as AGP, where it renders correctly. The CLI then detects the
included-build apply and skips auto-inject automatically (no
`--no-auto-inject` needed).

1. Add the preview plugin's **marker artifact** to your `build-logic` build's
   dependencies. This is the key step: it puts the plugin on the convention
   build's *runtime* classpath, so the compiled convention plugin can apply it
   by id. (Declaring it in `build-logic`'s `plugins {}` block with `apply
   false` only resolves it for that build script — not for the convention
   plugin applied to your app modules, which fails with `Plugin with id … not
   found`.) The marker coordinate is `<id>:<id>.gradle.plugin:<version>`:

   ```kotlin
   // build-logic/.../build.gradle.kts (the convention build)
   plugins {
       `kotlin-dsl`
   }
   dependencies {
       implementation(
           "ee.schimke.composeai.preview:ee.schimke.composeai.preview.gradle.plugin:<latest>"
       )
   }
   ```

   Make sure `build-logic`'s repositories include where the plugin is
   published (`mavenCentral()` / `gradlePluginPortal()`).

2. Apply it from your convention plugin alongside AGP:

   ```kotlin
   // build-logic/.../YourAndroidConventionPlugin.kt
   override fun apply(target: Project) = with(target) {
       pluginManager.apply("com.android.library") // or the AGP plugin you use
       pluginManager.apply("ee.schimke.composeai.preview")
       // …rest of your convention…
   }
   ```

3. Run the CLI as usual — it sees the included build provides the plugin and
   leaves your build alone:

   ```sh
   compose-render render
   ```

This is the explicit "apply manually via your convention plugin" integration
mode: auto-inject is the zero-config convenience for the common
`plugins { id("com.android.application") }` layout; the convention-plugin
layout opts out of it by design.

## Gradle plugin (version-pinned)

If you'd rather wire it into your build explicitly, the plugin is published
to [Maven Central](https://central.sonatype.com/artifact/ee.schimke.composeai/compose-preview-plugin)
— no auth, no PAT.

```kotlin
// <module>/build.gradle.kts
plugins {
    id("ee.schimke.composeai.preview") version "<latest>"
}
```

Pin the version shown on Maven Central. (The in-repo `samples/` apply it
*without* a version because they resolve it from this repository's own
included build — that's not drop-in for an external project.)

```sh
./gradlew :app:composePreviewDiscover    # scan @Preview annotations
./gradlew :app:composePreviewRenderAll   # render every @Preview to PNG
```

### Rendering a subset

Iterating on one screen? Narrow the render to a single preview (or a glob) so
an unrelated broken preview can't poison the run:

```sh
./gradlew :desktopApp:composePreviewRender --preview '*ExportHelpDialogPreview'
# or, as a Gradle property: -PcomposePreview.filter='*ExportHelpDialogPreview'
```

`--preview` selects whole `@Preview` **functions**. To skip one member of a
function's fan-out — a multipreview member, or one of several `@Preview`
annotations, which share a function name but have distinct ids — exclude it by id
instead:

```sh
./gradlew :desktopApp:composePreviewRender --exclude-preview-id '*_Dark'
# or, as a Gradle property: -PcomposePreview.idExclude='*_Dark'
```

Ids take the same pattern syntax as `--preview` (a `*`/`?` glob, or a plain
substring). `--preview-id` is the positive form ("render only these"); prefer
`--exclude-preview-id` when you're deferring part of a fan-out, since a stale
pattern then renders too much rather than dropping a preview you wanted. Either
way a filtered run is never stored in the build cache, since its render directory
is only part of the module's output.

One fan-out has no ids to name: a `@PreviewParameter` provider's rows exist only
once the renderer enumerates the provider, so discovery lists the parameterized
function as a single preview. Those are skipped by **label** — the token in
`<stem>_<label>.png`, matched case-insensitively:

```sh
./gradlew :desktopApp:composePreviewRender --exclude-preview-row 'Dark,ExtraDark'
# or, as a Gradle property: -PcomposePreview.rowExclude='Dark,ExtraDark'
```

A row exclusion never empties a preview's rows: if every row matches, they all
render, so nothing can silently produce a preview with no pixels.

All four filters work on both backends. An Android module renders through a
Robolectric test task rather than the desktop one, and it reads the same options
and the same `composePreview.*` properties.

### Using the init script directly

For direct `./gradlew` use with the auto-inject script (e.g. a CI step that
needs extra Gradle flags), materialise the init script once and thread its
path through each invocation:

```sh
INIT_SCRIPT="$(compose-render init-script --path)"
./gradlew --init-script "$INIT_SCRIPT" :app:composePreviewRenderAll
```

## VS Code extension

Published to the
[VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=yuri-schimke.compose-preview)
and [Open VSX](https://open-vsx.org/extension/yuri-schimke/compose-preview)
(VSCodium / Cursor / Windsurf). Open the Extensions view (⇧⌘X /
Ctrl+Shift+X), search **Compose Preview**, click *Install*. It auto-injects
on every Gradle invocation it makes — no project changes needed.

## Agents

Claude Code and Codex take one plugin per tool: `compose-render` (render your previews),
`android-simulator` (run your app) and `compose-ui-builder` (design screens), and Cursor, Antigravity
and OpenCode take the same plugins from their installers' `--plugin` option.

Claude Code:

```text
/plugin marketplace add yschimke/compose-agent-plugins
/plugin install compose-render@compose-agent-plugins
```

(add `android-simulator@compose-agent-plugins` to run your app without an emulator, or
`compose-ui-builder@compose-agent-plugins` to design screens; they combine).

Codex:

```sh
codex plugin marketplace add yschimke/compose-agent-plugins
```

then enable `compose-render` (and optionally `android-simulator`, `compose-ui-builder`) from
`/plugins`.

Antigravity (the same per-tool plugins), then restart Antigravity:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-agent-plugins/main/scripts/antigravity-install.py | python3 - --plugin compose-render --plugin android-simulator
```

Cursor (the same per-tool plugins), then Developer: Reload Window:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-agent-plugins/main/scripts/cursor-install.py | python3 - --plugin compose-render --plugin android-simulator
```

Any other agent (Gemini CLI, Copilot, …), or no plugin system — each tool's own installer, then
the skills:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/scripts/install.sh | bash -s -- --cli-only  # compose-render
curl -fsSL https://raw.githubusercontent.com/yschimke/android-simulator/main/scripts/install.sh | bash                 # android-simulator (optional)
npx skills add yschimke/skills --global --yes --skill compose-preview --skill compose-design-review --skill android-simulator
```

Then ask your agent to render one of your previews. An agent that can only
fetch URLs can read the
[`compose-preview` skill](https://github.com/yschimke/skills/blob/main/skills/compose-preview/SKILL.md),
which checks for `compose-render` and bootstraps it if missing. Other hosts and MCP
registration are in the
[host setup notes](https://github.com/yschimke/compose-agent-plugins/blob/main/docs/host-setup.md);
what `compose-render mcp install` writes is on [Agents & MCP](../mcp/#register-the-local-server).

## CI / GitHub Actions

Composite actions for pipelines:

- [`install`](https://github.com/yschimke/compose-ai-tools/tree/main/.github/actions/install) — pin the CLI on `$PATH`. `version: pin` reads the project's own [version pin](#pinning-one-version-for-every-entrypoint); `version: catalog` tracks a specific catalog key (Renovate recipe included).
- [`apply`](https://github.com/yschimke/compose-ai-tools/tree/main/.github/actions/apply) — unified pipeline: baselines on push, before/after PR comments, a11y + notification surfaces.

There's also a reusable, preview-gated AI PR-review workflow (Codex / Claude
/ Gemini): see
[PR review workflow](https://github.com/yschimke/compose-ai-tools/blob/main/docs/PR_REVIEW_WORKFLOW.md).

### Speeding up preview CI

Rendering is the long pole. Two levers, both about parallelism:

- **Sharding (on by default).** `composePreview { shards }` fans a module's
  previews across parallel JVM forks. The default is `0` (auto): the plugin
  sizes the fork count from the discovered preview cost and the runner's cores
  + memory, and only shards when the predicted saving is worth the extra JVM
  cold-starts — so small modules stay single-fork and heavy ones (many
  previews, GIF/animated captures) fan out automatically. Set `shards = 1` to
  force it off, or a fixed `≥ 2` to pin it. No workflow changes needed; auto
  sizing engages on the first CI run because the pipeline discovers previews in
  a separate Gradle pass before rendering.
- **Bigger runners.** Auto sharding is capped at `cores − 1` forks (leaving one
  core for the Gradle daemon), so it can only go as wide as the runner is. The
  default `runs-on: ubuntu-latest` is 2 vCPU on private repos (no sharding) and
  4 vCPU on public ones (up to 3 forks). For a large preview suite, point the
  preview job at a 4- or 8-vCPU runner — that's where the two levers compound
  into real wall-clock savings. RAM scales with cores on GitHub-hosted runners,
  which keeps the per-fork memory bound out of the way.

## Render classpath conflicts

The render JVM classpath is built from a **single** resolved dependency graph:
the plugin's renderer configuration `extendsFrom` your module's unit-test
runtime classpath (and its `screenshotTest` runtime classpath, when Google's
screenshot plugin is applied), so Gradle picks one version per module across
the renderer's dependencies and your own. Only entries that exist nowhere else
— the unit-test merged `R.jar`, generated class dirs — are appended from AGP's
test task on top.

Before this, those graphs were resolved separately and concatenated, which put
two versions of the same module in front of one classloader. Java loads the
first match per class, so a class from the winning jar could link against a
sibling only the other version defined, and you'd get a `NoSuchFieldError` or
`NoSuchMethodError` in an unrelated `<clinit>` — e.g. two `bcprov-jdk18on`
jars failing every accessibility preview inside BouncyCastle's post-quantum
`KeyFactorySpi`.

A guard runs before each render and reports any module still present at more
than one version, naming each version and the jar that wins:

| Property | Default | Effect |
| --- | --- | --- |
| `composePreview.classpathDuplicates` | `warn` | `fail` turns a duplicate into a build error (good for CI); `off` silences the check. |
| `composePreview.legacyClasspathUnion` | `false` | `true` restores the old concatenated classpath. Escape hatch only — set it if a render suddenly can't find a class that lives solely on your unit-test classpath, and please file an issue. |

If the guard reports a duplicate module, align it in your own build with a
version force, or exclude it from whichever graph shouldn't carry it.

### Split families

A second check covers libraries published as **several coordinates with no BOM**
— `org.bouncycastle:bcprov`/`bcutil`/`bcpkix` is the usual offender. Gradle
aligns a module against itself and nothing further, so the graph can settle on
`bcprov-jdk18on:1.85` while leaving `bcutil-jdk18on:1.84`: one version per
coordinate, no conflict to resolve, and classes that still don't agree at
runtime. That's what failed every accessibility preview in
[homeassistant-remotecompose#495](https://github.com/yschimke/homeassistant-remotecompose/issues/495).

The fix is a virtual platform, which states that the coordinates move together
and lets normal conflict resolution pick the highest version any member asks
for:

```kotlin
abstract class BouncyCastleAlignmentRule : ComponentMetadataRule {
  override fun execute(context: ComponentMetadataContext) {
    val id = context.details.id
    if (id.group == "org.bouncycastle") {
      context.details.belongsTo("org.bouncycastle:bouncycastle-virtual-platform:${id.version}")
    }
  }
}

dependencies { components.all(BouncyCastleAlignmentRule::class.java) }
```

Prefer that over `useVersion("1.84")`: a force goes stale, and silently becomes
a *downgrade* the moment one member's floor moves (Robolectric's did).

The plugin reports this rather than applying it. `ComponentMetadataRule`s
register on `DependencyHandler`, so they apply to **every** configuration in the
module — including your `releaseRuntimeClasspath`. Aligning a family upward is
usually right for a render classpath and isn't a preview tool's call to make for
a shipped app, so the decision stays yours.

### Keeping a module off the render graph

Sharing one graph with your unit-test classpath is what keeps a single coherent
version of each module in front of the render classloader — but it also means
the render configuration inherits **your** constraints. If your build applies a
platform whose constraints are `strictly(v)` + `reject("(v,")`, every renderer
dependency above one of those pins becomes a conflict Gradle cannot solve, and
the render configuration fails to resolve before a single preview renders.

`renderGraph` removes a module from the configurations the plugin owns, leaving
your own build exactly as it was:

```kotlin
composePreview {
  renderGraph {
    exclude(group = "com.example", module = "version-constraints")
  }
}
```

In a Groovy build script, the usual map form:

```groovy
composePreview {
  renderGraph {
    exclude group: 'com.example', module: 'version-constraints'
  }
}
```

Either half may be omitted, exactly as in Gradle's own
`Configuration.exclude(group:, module:)`: `group` alone drops the whole group,
`module` alone drops that name wherever it comes from.

| Property | Default | Effect |
| --- | --- | --- |
| `composePreview.renderGraphExcludes` | *(none)* | Comma-separated `group:module` coordinates, for a build script you can't edit — a CLI-driven render where the plugin is auto-injected, or one CI job. Additive with the DSL. |

```
./gradlew composePreviewRender -PcomposePreview.renderGraphExcludes=com.example:version-constraints
```

The exclusions land on the configurations the plugin creates — the Android
render config, its daemon superset, and the two desktop equivalents — and never
on the configurations your build declares, so a normal build and everything your
platform guarantees it are untouched. The Kotlin-build-tools configurations are
deliberately not covered: they are standalone compiler classpaths that never
inherit your graph.

This is a scalpel, not a switch. Excluding something the renderer genuinely
needs trades an unresolvable configuration for a `ClassNotFoundException` on the
render JVM; `--info` prints one line per configuration naming what was excluded.

## Requirements

Java 17+, Gradle 8.13+, AGP 8.13.0+ (Android), Kotlin 2.0.21+, Compose
Multiplatform 1.10.3+ (Desktop). The bottom edge of this envelope is
exercised on every push by the
[`agp8-min` job](https://github.com/yschimke/compose-ai-tools/blob/main/.github/workflows/integration.yml).

Running an agent in a cloud sandbox (Claude Code on the web, etc.)? See the
[cloud sandbox setup](https://github.com/yschimke/skills/blob/main/skills/compose-preview/references/agent-cloud.md)
for the network allowlist and `install.sh --android-sdk` Setup recipe.
</content>
