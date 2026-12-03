---
title: Android simulator
layout: default
nav_order: 4.5
has_children: true
permalink: /simulator/
---

{% assign ev = "https://raw.githubusercontent.com/yschimke/compose-ai-tools/main/docs/design/evidence/simulator-launch" %}

# Android simulator

`compose-preview android-simulator` runs a whole Android app — a debug APK, as
you'd install it on a device — in [Robolectric's simulator][robolectric-sim]. You get a
desktop window you drive with the mouse and keyboard, or a JSON-lines control
channel an agent drives. No emulator, no device, no `adb`, no GPU. It boots in
seconds, runs headless in CI and cloud sandboxes, and its system UI answers
questions an emulator would make you click through by hand.

```sh
compose-preview android-simulator app-debug.apk                      # a window
compose-preview android-simulator app-debug.apk --control stdio      # an agent drives it
compose-preview android-simulator app-debug.apk --launcher           # over a home screen
compose-preview android-simulator phone.apk --pair watch.apk         # a phone and its watch
compose-preview android-simulator --adb                              # a device adb and Studio see
```

`compose-preview launch` is the command's original name. It's still there as
an alias that takes the same flags, so existing scripts and MCP hosts keep
working.

{: .warning }
The simulator is a prototype that grows quickly. This page says what you can
test with it today and where the gaps are. The flag-by-flag and
command-by-command reference is
[`docs/SIMULATOR.md`][ref].

## Install

The simulator is its own command, `android-simulator`; `compose-preview android-simulator` runs the
same thing through the preview CLI. Desktop installers (`.dmg`, `.msi`, `.deb`, Arch), the install
script, and the `android-simulator` agent plugin are all under
[Get started](../#get-started). With the standalone command, drop the `compose-preview` prefix
from the examples on this page: `android-simulator app-debug.apk`.

## Requirements

- **Java 21+** for the simulator JVM (`--java <jdk>` or
  `COMPOSE_PREVIEW_SIMULATOR_JAVA`). The CLI itself still runs on Java 17.
- **An Android SDK platform** for its `android.jar`: `ANDROID_HOME`, or
  `sdk.dir` in `local.properties`.
- **A debug APK.** The first run converts the APK's dex to JVM classes once and
  caches it by content, so later runs start in seconds. `--prepare` converts
  and caches without starting the app.

Robolectric and its native graphics come from the same Android daemon sidecar
that Android previews render with, at the same pinned version.

## Driving it

**By hand.** Clicks are taps, drags are swipes, and right-click is Back. The
window can be resized and zoomed (⌘/Ctrl `=` / `-` / `0`).

**From an agent.** `--control stdio` reads one JSON command per line on stdin
and writes one JSON object per line on stdout: `tap` (by text, resource id or
coordinates), `swipe`, `type`, `key`, `screenshot`, `hierarchy`, `find`,
starting activities and services, sending broadcasts, querying providers, and
much more. The window stays up while the agent works: every tap is drawn as a
ring and every swipe as a trail, on an overlay that never shows up in the
agent's own screenshots. Pass `--headless` to drop the window. It's also the
default when there's no display.

```
→ {"id":1,"cmd":"tap","text":"Open Now Playing"}
← {"event":"activity","state":"resumed","activity":"com.example.NowPlayingActivity",…}
← {"id":1,"ok":true,"result":{"x":183.5,"y":348,"node":{…}}}
→ {"id":2,"cmd":"screenshot","path":"/tmp/now-playing.png"}
← {"id":2,"ok":true,"result":{"width":540,"height":960,"path":"/tmp/now-playing.png"}}
```

![An agent's tap and swipe drawn over the window]({{ ev }}/agent-tap.png)

**From an MCP host.** The local MCP server (`compose-preview mcp serve`, see
[Agents & MCP](../mcp/)) wraps the control channel as its own set of tools,
each titled "Android simulator: …" so they read apart from the preview tools:

| Tool | Does |
| --- | --- |
| `android_simulator_launch` | starts an APK (or a Gradle `project`, a watch face, a pair) and returns a simulator id |
| `android_simulator_command` | sends one control-channel command and returns its result and events |
| `android_simulator_screenshot` | the display as an image |
| `android_simulator_watchface_snapshot` | a watch face's status and a frame |
| `android_simulator_logs` | the tail of the app's logcat and Robolectric's log |
| `android_simulator_restart` / `_update` / `_reload` | a fresh JVM, a rebuilt APK, or a hot-swapped edit |
| `android_simulator_adb` | adb against a simulator launched with `adb` |
| `android_simulator_stop` | ends one |

Earlier MCP releases called these `simulator_*`. Those names still work but
are no longer listed.

**As a device.** `--adb` makes the simulator a device that `adb` and Android
Studio see, the way they see an emulator (`emulator-5554`): `adb install`,
`shell`, `push` / `pull`, the emulator console, and the gRPC endpoint that
Studio's Running Devices window streams over.

**From a script.** `--scenario <file>` replays a JSON or YAML list of control
commands headlessly. Each step can save a snapshot and assert on the result.
The run writes `report.json` and exits `2` if any step fails, so you can run it
as a CI check.

## What you can test

### Runtime permissions

Every way an app asks — `ActivityResultContracts.RequestPermission` /
`RequestMultiplePermissions`, `requestPermissions`, `ActivityCompat`,
Accompanist — is answered in place of the system dialog. The result reaches
the app the same way the dialog's does. The permission controller's own rules
apply as they do on a device:

- not in the manifest → denied;
- denied twice → "don't ask again" until `grant` or `reset`;
- group grants (contacts, calendar, nearby devices, …);
- `POST_NOTIFICATIONS` below Android 13 → ignored;
- fine location without coarse → ignored;
- background location before foreground → ignored.

`shouldShowRequestPermissionRationale` follows the deny count.

With the `ask` policy, the request waits for your answer, so you can test each
branch of the app's permission flow: `grant`, `deny`, `dismiss`,
`approximate` (coarse location only) and `selected` (Android 14's partial
photo access).

```
→ {"cmd":"permissions","policy":"ask"}
← {"event":"permissions","state":"waiting","ask":["…ACCESS_FINE_LOCATION","…ACCESS_COARSE_LOCATION"],…}
→ {"cmd":"permissions","answer":"approximate"}
← {"event":"permissions","state":"answered","granted":["…ACCESS_COARSE_LOCATION"],"denied":["…ACCESS_FINE_LOCATION"],…}
```

Biometric and device-credential prompts, Credential Manager, voice input, the
document and photo pickers, and the share sheet are answered the same way:
each one raises an event and waits for a policy or an answer.

### Sign-in, backup and restore

Google Play checks that an app survives a move to a new phone: its data comes
back, and a signed-in user is still signed in. Each part runs in the simulator:

- **Sign in with Google.** Credential Manager's `GetGoogleIdOption` and
  `GetSignInWithGoogleOption` are answered with the device's Google account
  (the `auth` command's, `simulator@example.com` by default), with an ID token
  for the app's server client id and nonce. A first-time user is told apart
  from a returning one (`filterByAuthorizedAccounts`), and a signed-out device
  has no account. Saved passwords and passkeys use the same `credentials`
  command.
- **Firebase Auth.** An app that hands that token to Firebase signs in end to
  end against the Auth emulator (`--firebase-emulator auth=9099`), which
  accepts a token nobody signed. Real Firebase does not.
- **Zero-tap sign-in restore.** Restore Credentials
  (`CreateRestoreCredentialRequest`, `GetRestoreCredentialOption`) keep one
  restore key per app. A key backed up to the cloud needs a screen lock:
  `--screen-lock` starts with one, which is also how a test run gets one.
  `--play-services outdated` shows how the app behaves where Play services is
  too old for Restore Credentials.
- **Backup.** `backup` writes what Android's auto backup would take, by the
  manifest's `allowBackup`, `dataExtractionRules` and `fullBackupContent`, and
  lists every file it left out, with why: `no_backup/`, a cloud backup without a
  screen lock, an excluded path.
- **Restore.** `restore` starts the app on a new phone, a fresh simulator with
  an empty keystore, from that backup: its files, its Block Store entries and
  its restore key come back as the transport (`cloud`, `d2d`, `reinstall`)
  carries them.

```
→ {"cmd":"biometric","secure":true}
→ {"cmd":"backup","to":"/tmp/set","transport":"cloud"}
← {"result":{"rules":"dataExtractionRules <cloud-backup>","files":4,"excluded":[{"file":"root:no_backup/credential_vault_dek.json","why":"no_backup/ is never backed up"},…],…}}
→ {"cmd":"restore","from":"/tmp/set"}
```

### Notifications

With `--launcher`, a phone gets a **status bar**, a **notification shade** and
**heads-up** cards. Each is a system window above the app, so screenshots show
it and it takes touches. Notifications are inflated from their own
`RemoteViews`, so `MessagingStyle`, `BigPictureStyle`, progress, actions and
custom views draw as they do on a device. In the shade you can:

- tap a notification to send its content intent (auto-cancel is honored);
- press its actions;
- type an inline reply that fills the `RemoteInput`;
- expand or collapse it;
- swipe to dismiss it, or Clear all.

A `MediaStyle` notification shows as the Android 13+ media player, and its
buttons send the player's actions.

![Status bar, heads-up, the shade, an inline reply and an expanded picture]({{ ev }}/phone-shade.png)

The notification stream is also on the control channel for every app, with or
without `--launcher`:

- `notification` events report each post, update and removal;
- `notifications` lists them, and each entry says whether a device would hide
  it (blocked channel, `POST_NOTIFICATIONS` denied);
- `notification` acts on one by key: `tap`, `action`, `reply`, `dismiss` or
  `snooze`.

```
→ {"cmd":"permissions","grant":["android.permission.POST_NOTIFICATIONS"]}
→ {"cmd":"broadcast","intent":{"action":"com.example.POST_NOTIFICATIONS","component":".NotificationDemoReceiver"}}
← {"event":"headsUp","key":"1"}
→ {"cmd":"notification","key":"1","op":"reply","text":"Sounds good"}
```

### Launcher widgets and shortcuts

`--launcher` also puts a **home screen** under the app. HOME and Back from the
app's root go there, its icons bring the app's task back, and a long press
shows the app's static and dynamic shortcuts. `--widget <provider>`
(repeatable) starts with one of the app's **app widgets** already placed.

The home screen hosts widgets the way a launcher and `AppWidgetService` do
between them:

1. **Bind** — `APPWIDGET_ENABLED` and `APPWIDGET_UPDATE` reach the app's receiver.
   `GlanceAppWidgetReceiver` takes the same path.
2. **Configure** — runs the configure activity. `RESULT_OK` places the widget;
   anything else removes it.
3. **Size** — sends `APPWIDGET_OPTIONS_CHANGED` with `OPTION_APPWIDGET_SIZES`, so
   responsive `RemoteViews` pick their layout.
4. **Draw** — the framework's own `AppWidgetHostView` draws the widget.
5. **Resize** — resizing stays within `minResize*` / `maxResize*`.
6. **Pin** — `requestPinAppWidget` and `requestPinShortcut` show a confirm sheet
   (`pin` `accept` / `reject`).

Taps on a widget send its `setOnClickPendingIntent`, checked-change response
or collection fill-in intent as the system does. That includes Glance's
`actionRunCallback`, which recomposes in its WorkManager session and arrives as
an `updated` event. Collection widgets bind their `RemoteViewsService`, and the
picker shows each provider's generated preview, preview layout or preview
image, the same fallback Launcher3 uses.

![A widget placed from the picker, its resize frame, and resized by its handle]({{ ev }}/launcher-widget-resize.png)

![A Glance widget's actionRunCallback counting taps]({{ ev }}/launcher-glance-callback.png)

```
→ {"cmd":"widget","action":"add","provider":"TaskListWidgetReceiver"}
← {"event":"widget","state":"configuring","widgetId":1,…}
→ {"cmd":"tap","textContains":"Work task 2"}
← {"event":"widget","state":"updated","widgetId":1,"partial":true,"reason":"click",…}
→ {"cmd":"widget","action":"resize","widgetId":1,"spanX":4,"spanY":4}
```

### And more

The [reference][ref] covers each of these in detail:

- **Display and device state.** Device presets (phone, foldable, tablet,
  desktop), fold postures, rotation, dark mode, font scale and locale.
  Secondary displays (`--display`) for `Presentation` and launch-display
  activities.
- **Network.** Wi-Fi, cellular, offline, captive portal and airplane mode, each
  as the app's `ConnectivityManager` reports it. Bluetooth LE peripherals the
  agent puts in range. Google Play services availability states.
- **Background work.** Alarms, jobs, WorkManager and downloads, all on the
  simulated clock.
- **System UI.** The navigation bar, the lock screen, picture-in-picture, the
  on-screen keyboard and predictive back.
- **Several apps on one device.** `--install other.apk` adds apps that share
  broadcasts, providers, App Functions and App Actions.
- **Live reload.** `--project <dir>` builds the app. `reload` hot-swaps a
  composable edit into the running app, and `--live` reloads on every save.
  `restart` and `update` replace the app in a fresh JVM and keep its data.
- **Firebase.** `--firebase-emulator` connects Auth, Firestore, Realtime
  Database, Storage and Functions to a real Firebase Local Emulator Suite
  (`auto`, explicit ports, or a `firebase.json` that starts and tears down
  `firebase emulators:start`), `10.0.2.2` routes to host loopback, and the
  `firebase` command drives emulator seeding/clearing, local FCM push/token
  delivery, Remote Config overrides, Analytics and Crashlytics. Sign in with
  Google into Firebase Auth works end to end against the Auth emulator
  ([above](#sign-in-backup-and-restore)).
- **Other form factors.** Wear OS (see [Wear OS](./wear/)), Jetpack Compose
  Glimmer glasses, and Android XR in Home Space.

## Gaps

What runs: Compose and View apps over the framework Robolectric shadows, with
their real `Application.onCreate()`: Hilt, Koin, Metro, WorkManager, Room,
`androidx.startup` and Firebase start-up. Now in Android, Confetti, Home
Assistant, Cadence and MeshCore run from their debug APKs.

What doesn't, or not yet:

| Area | Gap |
| --- | --- |
| Native code | Android `.so` files don't load. The exceptions are libraries with a host build in [`host-natives`][host-natives]: graphics-path, sqlite-bundled, Ink, zstd-jni, JNA, libsignal, Filament and Rive. |
| GPU | No video or camera, and Java's own `GLES20` calls do nothing. `TextureView` and `SurfaceView` work for software and hardware canvases, and GL from a library with a host build (Filament, Rive) renders through the host's EGL. |
| Play services | Not run: its common clients (sign-in, Block Store, Restore Credentials, location, Maps, billing and more) are simulated in its place, and an API without one reports `API_UNAVAILABLE`. A Sign in with Google token is signed by nobody, so only the Firebase Auth emulator accepts it. |
| Processes and tasks | One task. Each `android:process` an app declares runs in a JVM of its own, but activities stay in the default process. No recents or task switching, and `am kill` / `force-stop` / `pm clear` are only partial. |
| Permissions | No dialog on screen: the agent answers in its place. Groups are approximated, and the activity isn't paused while a request waits. |
| Notifications | No notification history, per-channel settings, conversation or bubble sections, Do Not Disturb, sounds or vibration. Quick settings are four fixed tiles, not the app's own `TileService`s. |
| Home screen | Only the app's own widgets and shortcuts: one package. No wallpaper picker, keyguard or search widgets, or dragging a widget between cells. Network-backed widgets show their placeholder where the sandbox blocks the host. |
| Lock screen | A screen lock can be set (`--screen-lock`, or `biometric` `secure`), but there is no pattern or password to enter, no fingerprint unlock, and no lock screen widgets or shortcuts. |
| Backup | Auto backup's rules are applied, but a key/value `BackupAgent` isn't run, and a backup is taken when asked, not on a schedule. |
| Background work | No Doze, App Standby buckets or battery optimisation. Downloads have no notification. |
| Packaging | Split APKs (`.apks`, `.apkm`, `.xapk`) are merged into one, but a feature module's manifest isn't, so its components aren't declared. An `.aab` needs `bundletool build-apks` first. Encrypted `.apkm` and protected APKs are out, and hot reload needs a debug (non-R8) build. |
| Fidelity | Robolectric's native graphics, not a device GPU: close, but not pixel-identical. Stack traces say `Unknown Source` for app frames. |
| SDK levels | One of Robolectric's supported levels (`--sdk`, default 36), fetched on first use. |

The full list, with the reasons, is under
[Constraints][constraints] in the reference. Open gaps are tracked as
[issues][issues].

[robolectric-sim]: https://github.com/robolectric/robolectric/tree/master/simulator
[ref]: https://github.com/yschimke/android-simulator/blob/main/docs/SIMULATOR.md
[constraints]: https://github.com/yschimke/android-simulator/blob/main/docs/SIMULATOR.md#constraints
[host-natives]: https://github.com/yschimke/android-simulator/blob/main/host-natives/index.json
[issues]: https://github.com/yschimke/android-simulator/issues
