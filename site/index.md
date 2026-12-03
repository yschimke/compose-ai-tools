---
title: Home
layout: default
nav_order: 1
description: "Compose Preview, Android Simulator, Compose UI Builder, and companion tools for rendering, designing, and testing Compose UI outside Android Studio."
permalink: /
---

# Compose Preview Suite

**Build, preview, design, and run Jetpack Compose & Android UI outside Android Studio — built for both developers and AI coding agents.**

Start with the tool you need. Each product ships independently with its own CLI, MCP server, and release train — and they work together without duplicating anything.

[Explore the tools](#the-tools){: .btn .btn-primary .fs-5 .mb-4 .mb-md-0 .mr-2 }
[Get started](#get-started){: .btn .fs-5 .mb-4 .mb-md-0 .mr-2 }
[UI Builder](https://ui.coo.ee/start){: .btn .fs-5 .mb-4 .mb-md-0 .mr-2 }
[Android Simulator](https://preview.coo.ee/simulator/){: .btn .fs-5 .mb-4 .mb-md-0 .mr-2 }
[Livery](https://livery.coo.ee/){: .btn .fs-5 .mb-4 .mb-md-0 }

---

## The tools

| Tool | What it does | Start / Live | Code |
| --- | --- | --- | --- |
| **Compose Render** (`compose-render`) | Render `@Preview` composables (Android & CMP Desktop) to PNG and structured data products (a11y, layout, theme, recomposition) offline via CLI or Gradle plugin. | [Install & guide](./install/) · [Reference](./reference/) | [`yschimke/compose-ai-tools`](https://github.com/yschimke/compose-ai-tools) · [Daemon](https://github.com/yschimke/compose-preview-daemon) · [Local MCP](https://github.com/yschimke/compose-preview-mcp) |
| **Android Simulator** (`android-simulator`) | Run a whole Android, Wear OS, car, or XR APK on the JVM without an emulator — desktop window, agent stdio/MCP control, live reload, and `androidTest` suites. | [Simulator guide](https://preview.coo.ee/simulator/) · [sim.coo.ee](https://sim.coo.ee/) | [`yschimke/android-simulator`](https://github.com/yschimke/android-simulator) |
| **Compose UI Builder** (`compose-ui-builder`) | Design screens and Wear widgets visually (or with an agent) from real Material 3 & Wear catalogs, then export Figma-compatible SVG or readable Compose source. | [UI Builder guide](https://ui.coo.ee/start) · [ui.coo.ee](https://ui.coo.ee/) | [`yschimke/compose-ui-builder`](https://github.com/yschimke/compose-ui-builder) |
| **Compose Preview Server** (`compose-preview-server`) | Host browsable component catalogs, live interactive preview sessions, the Compose playground, and the hosted catalog MCP server. | [preview.coo.ee](https://preview.coo.ee/) | [`yschimke/compose-preview-server`](https://github.com/yschimke/compose-preview-server) |
| **Agent Plugins & Skills** | One-command setup for Claude Code, Codex, Antigravity, Cursor, Gemini CLI, and OpenCode — targeted plugins per tool (`compose-render`, `android-simulator`, `compose-ui-builder`). | [Host setup](https://github.com/yschimke/compose-agent-plugins/blob/main/docs/host-setup.md) · [MCP](./mcp/) | [`yschimke/compose-agent-plugins`](https://github.com/yschimke/compose-agent-plugins) · [`yschimke/skills`](https://github.com/yschimke/skills) |
| **Editor Extensions** | Inline Compose previews in VS Code / Cursor / Windsurf, plus UI Builder and Simulator plugins for IntelliJ & Android Studio. | [VS Code](./ide/vscode/) · [IntelliJ & Android Studio](./ide/intellij/) | [`yschimke/compose-preview-vscode`](https://github.com/yschimke/compose-preview-vscode) · [`yschimke/compose-preview-ide`](https://github.com/yschimke/compose-preview-ide) |
| **Livery** | Server-driven Remote Compose templates for mobile, launcher widgets, Wear OS, and web — signed manifests, contract binding, offline-first cache. | [livery.coo.ee](https://livery.coo.ee/) | [`yschimke/livery`](https://github.com/yschimke/livery) |
| **Watch Face Tools** | Pure-Kotlin Watch Face Format (WFF) parser, validator, browser-capable APK packager, and Wear OS Watch Face Push marketplace tooling. | [Watch Face guide](https://github.com/yschimke/watchface-tools#readme) | [`yschimke/watchface-tools`](https://github.com/yschimke/watchface-tools) |

---

## Get started

Pick where you'll use it. Each route covers both **Compose Preview** (render your `@Preview`s to
PNG) and the **Android Simulator** (run a whole app with no emulator); install either or both.

### With an agent that takes plugins

**Claude Code** — one plugin per tool; they combine without duplicating anything:

```text
/plugin marketplace add yschimke/compose-agent-plugins
/plugin install compose-render@compose-agent-plugins       # Compose Preview: render your previews
/plugin install android-simulator@compose-agent-plugins    # Android Simulator: run your app
/plugin install compose-ui-builder@compose-agent-plugins   # optional: design screens from the catalogs
```

**Codex** — `codex plugin marketplace add yschimke/compose-agent-plugins`, then enable
`compose-render`, `android-simulator` and/or `compose-ui-builder` from `/plugins`.

**Cursor** — the same per-tool plugins, from an installer, then Developer: Reload Window:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-agent-plugins/main/scripts/cursor-install.py | python3 - --plugin compose-render --plugin android-simulator
```

**Antigravity** — the same per-tool plugins, from an installer, then restart Antigravity:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-agent-plugins/main/scripts/antigravity-install.py | python3 - --plugin compose-render --plugin android-simulator
```

A plugin brings the skills and MCP servers. On first use its setup skill checks for the command it
needs — `compose-render` (Java 17) or `android-simulator` (Java 21) — and offers to install just that
command. Then ask your agent to *render one of my previews* or *launch my app in
the simulator*. OpenCode (whose installer takes the same `--plugin` options) and other hosts:
[host setup](https://github.com/yschimke/compose-agent-plugins/blob/main/docs/host-setup.md).

### With any other agent (Gemini CLI, Copilot, …)

Each tool is its own command with its own installer; install the ones you want, then the skills
that tell your agent how to use them:

```sh
curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/scripts/install.sh | bash -s -- --cli-only  # compose-render
curl -fsSL https://raw.githubusercontent.com/yschimke/android-simulator/main/scripts/install.sh | bash                 # android-simulator
npx skills add yschimke/skills --global --yes --skill compose-preview --skill compose-design-review --skill android-simulator
```

Without Node, `curl -fsSL https://raw.githubusercontent.com/yschimke/skills/main/scripts/install.sh | bash`
installs the skills (and `compose-render` with them). Register the MCP servers: `compose-render mcp
install` adds the render server to the hosts it detects, and the simulator's is a stdio server with
command `android-simulator` and arguments `mcp serve`. An agent that can only fetch URLs can start
from the [`compose-preview` skill](https://github.com/yschimke/skills/blob/main/skills/compose-preview/SKILL.md),
which bootstraps `compose-render`.

### On your desktop (no agent)

**Compose Preview**

- **VS Code** (or Cursor / Windsurf / VSCodium): install **Compose Preview** from the
  [Marketplace](https://marketplace.visualstudio.com/items?itemName=yuri-schimke.compose-preview) or
  [Open VSX](https://open-vsx.org/extension/yuri-schimke/compose-preview). No project changes.
- **IntelliJ IDEA / Android Studio**: see [IntelliJ & Android Studio](./ide/intellij/).
- **CLI**: `curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/scripts/install.sh | bash -s -- --cli-only`
  installs `compose-render`; then `compose-render render` or `compose-render browse` in your
  project. No build edits.

**Android Simulator**

- **Installers** that bring their own Java, from the
  [latest release](https://github.com/yschimke/android-simulator/releases/latest): `.dmg` (macOS,
  Apple silicon), `.msi` (Windows), `.deb` (Debian / Ubuntu); Arch has `android-simulator-bin`
  ([Linux packages](https://github.com/yschimke/android-simulator/blob/main/docs/desktop-linux.md)).
- **Script** (needs Java 21): `curl -fsSL https://raw.githubusercontent.com/yschimke/android-simulator/main/scripts/install.sh | bash`.
- Then `android-simulator app-debug.apk` opens your app in a window. It needs an Android SDK
  platform (Android Studio's, or `sdkmanager "platforms;android-36"`). More in the
  [simulator guide](./simulator/).

### Updating each CLI

| Tool | Install | Updates |
| --- | --- | --- |
| `compose-render` (`compose-preview` is its deprecated alias) | `curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/scripts/install.sh \| bash -s -- --cli-only` | **Manual** (`compose-render self-update` / re-run `install.sh`); **Fixed** via `install.sh <version>` |
| `compose-preview-mcp` | Auto-fetched by `compose-render mcp serve` | **Auto** (daily refresh); **Fixed** via `COMPOSE_PREVIEW_MCP_VERSION` |
| `android-simulator` | `curl -fsSL https://raw.githubusercontent.com/yschimke/android-simulator/main/scripts/install.sh \| bash` | **Manual** (`android-simulator self-update` or OS package); **Fixed** via `install.sh <version>` |
| `compose-preview-server` | `curl -fsSL https://raw.githubusercontent.com/yschimke/compose-preview-server/main/scripts/install.sh \| bash` | **Manual** (re-run `install.sh`); **Fixed** via `install.sh <version>` |
| `compose-ui-builder` | `curl -fsSL https://raw.githubusercontent.com/yschimke/compose-ui-builder/main/scripts/install.sh \| bash` | **Manual** (re-run `install.sh` or desktop installer); hosted `ui.coo.ee` is **Auto** |

### Gradle plugin (no agent required)

Prefer a version-pinned plugin in your build? It's on
[Maven Central](https://central.sonatype.com/artifact/ee.schimke.composeai/compose-preview-plugin)
— no auth, no token. Replace `<published-version>` with the version shown there.

<!-- published-plugin-version-example -->
```kotlin
// <module>/build.gradle.kts
plugins {
    id("ee.schimke.composeai.preview") version "<published-version>"
}
```

```sh
./gradlew :app:composePreviewRenderAll   # render every @Preview to PNG
```

Render filters, CI recipes and requirements are on the [Install page](./install/).

---

## More

- **[PR review & preview CI](https://github.com/yschimke/compose-ai-tools/tree/main/.github/actions/apply)** — before/after renders posted on every pull request (`compose-review` plugin).
- **[Data products](./reference/)** — accessibility findings, layout trees, theme tokens, recomposition heat maps, drawn text, and more.
- **[Daemon](./daemon/)** — long-lived renderer that keeps Robolectric / Compose Desktop warm.
- **[How it works](https://github.com/yschimke/compose-ai-tools/blob/main/docs/HOW_IT_WORKS.md)** · **[Benchmarks](https://github.com/yschimke/compose-ai-tools/blob/main/docs/BENCHMARKS.md)** · **[Samples](https://github.com/yschimke/compose-ai-tools/tree/compose-preview/main)** · **[License](https://github.com/yschimke/compose-ai-tools/blob/main/LICENSE)** (Apache 2.0).
