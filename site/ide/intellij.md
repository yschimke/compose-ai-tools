---
title: IntelliJ & Android Studio
layout: default
parent: IDE plugins
nav_order: 2
permalink: /ide/intellij/
---

# IntelliJ & Android Studio plugins

Two independently installable IntelliJ Platform plugins built from
[`yschimke/compose-preview-ide`](https://github.com/yschimke/compose-preview-ide):

[GitHub Releases](https://github.com/yschimke/compose-preview-ide/releases){: .btn .btn-primary .fs-5 .mb-4 .mb-md-0 .mr-2 }
[GitHub](https://github.com/yschimke/compose-preview-ide){: .btn .fs-5 .mb-4 .mb-md-0 }

---

## Plugins

| Plugin | Plugin ID | What it does | Release asset |
| --- | --- | --- | --- |
| **Compose UI Builder** | `ee.schimke.composeai.ui-builder-poc` | Embedded visual screen & Wear widget editor inside IntelliJ / Android Studio, backed by [`yschimke/compose-ui-builder`](https://github.com/yschimke/compose-ui-builder). | `compose-ui-builder-intellij-plugin-<version>.zip` |
| **Compose Preview Simulator** | `ee.schimke.composeai.simulator` | Run and drive Android, Wear OS, car, and XR APKs in [`yschimke/android-simulator`](https://github.com/yschimke/android-simulator) without an emulator. No Compose, Jewel, or UI Builder dependency. | `compose-preview-simulator-intellij-plugin-<version>.zip` |

## Install

1. Download the plugin ZIP you want from
   [GitHub Releases](https://github.com/yschimke/compose-preview-ide/releases).
2. In IntelliJ IDEA or Android Studio, open **Settings → Plugins → ⚙️ → Install Plugin from Disk…**
   and select the downloaded ZIP.
3. Restart the IDE when prompted.

## Links

- **Source & issues:** [`yschimke/compose-preview-ide`](https://github.com/yschimke/compose-preview-ide)
- **UI Builder guide:** <https://ui.coo.ee/start>
- **Android Simulator guide:** <https://preview.coo.ee/simulator/>
- **All Compose Preview tools:** [Home](../..)
