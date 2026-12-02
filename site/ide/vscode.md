---
title: VS Code
layout: default
parent: IDE plugins
nav_order: 1
permalink: /ide/vscode/
---

# Compose Preview for VS Code

Live preview rendering for Jetpack Compose and Compose Multiplatform `@Preview` functions directly
inside **VS Code**, **Cursor**, **Windsurf**, and **VSCodium** — without Android Studio and without
editing your project's Gradle files.

[VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=yuri-schimke.compose-preview){: .btn .btn-primary .fs-5 .mb-4 .mb-md-0 .mr-2 }
[Open VSX](https://open-vsx.org/extension/yuri-schimke/compose-preview){: .btn .fs-5 .mb-4 .mb-md-0 .mr-2 }
[GitHub](https://github.com/yschimke/compose-preview-vscode){: .btn .fs-5 .mb-4 .mb-md-0 }

---

## Install

1. Open the **Extensions** view (`Ctrl+Shift+X` / `Cmd+Shift+X`).
2. Search for **Compose Preview** (`yuri-schimke.compose-preview`) and click **Install**.
3. Open any Kotlin file containing `@Preview` composables and open the Compose Preview panel.

## How it works

- Drives the [`ee.schimke.composeai.preview`](https://central.sonatype.com/artifact/ee.schimke.composeai/compose-preview-plugin)
  Gradle plugin through the Gradle Tooling API.
- Scans compiled classes for `@Preview` annotations (including transitive multi-preview
  meta-annotations), renders them to PNG via the warm render daemon, and displays them inline in a
  webview.
- Works alongside AI coding agents (`compose-render` plugin) using the same underlying render
  toolchain.

## Links

- **Source & issues:** [`yschimke/compose-preview-vscode`](https://github.com/yschimke/compose-preview-vscode)
- **All Compose Preview tools:** [Home](../..)
