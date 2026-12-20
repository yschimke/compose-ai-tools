# Design catalogs — code-led sticker sheets per component system

A **design catalog** is a `samples/` module whose `@Preview`s exist to be
exported as an importable **sticker sheet**: every component of a system
(Compose M3, Wear Compose M3, Glimmer, Glance/Wear widgets) rendered in its
primary modes, in two variants (the `ideal` capture and the
`compose/semantics-wireframe` `layout` view), with the system's design tokens
(`compose/theme`) and accessibility findings (`a11y/*`) extracted from the
render.

The renderer here is the source of truth; the importable bundle is assembled by
[`@design-parity/catalog-export`](https://github.com/yschimke/design-parity/tree/main/packages/catalog-export),
and the workflow was documented by the `compose-design-catalog` skill, since
removed from [yschimke/skills](https://github.com/yschimke/skills) (it remains in
that repository's git history). Published Figma kits are
seed/reference only — a kit/render divergence is a bug in the kit.

## Why a dedicated module per system

`@Preview` discovery is local-module only: the renderer sees previews compiled
into a module, not previews that live inside a library. So each system needs a
module that depends on its library and authors **one `@Preview` per component ×
primary mode**. Encode the modes with a shared multipreview annotation
(`@CatalogModes` → light + dark) and add per-component `@Preview`s for the states
and breakpoints that matter.

## Modules

| Module | System | Status |
| --- | --- | --- |
| `samples/design-catalog-m3` | Compose Material 3 (+ Adaptive, planned) | ✅ template |
| `samples/design-catalog-wear-m3` | Wear Compose M3 | ✅ |
| `samples/design-catalog-glimmer` | Glimmer (Android XR) | planned (see `samples/xr-glimmer`) |
| `samples/design-catalog-glance` | Glance app widgets + Wear widgets | planned |

The **Remote Compose** catalog (`remote-m3`) is no longer one of them: it lives in
[yschimke/wear-m3-catalog](https://github.com/yschimke/wear-m3-catalog) as
`:remote-catalog`, co-located with the Wear catalog it is paired against and the kit
both reproduce (#4588, and "Why the Remote catalog left this repo" below). What stayed
here is everything the sheet was built *with*: `:samples:remotecompose` (the demo of the
two *ways* to preview Remote Compose), `:third-party-rc-embedded-player`,
`:data-remotecompose-connector`, `rc-compare` and the CMP/Wasm lane.

Its rendering contract is unchanged by the move and still worth knowing here, because
this repo's player work is scored against it: each sticker is a real `RemoteDocument`
built by `RemotePreview` and rasterised by the player, with a single primary mode — the
document carries explicit colours, so there is no light/dark split. That mode is
**dark**, from the dark-first `RemoteMaterialTheme`, so like the Wear stickers the
captures are transparent with light content. The spec tags it (`modes: ["dark"]` +
`display.surface: "dark"`); leave the surface off and the preview server's fallback
heuristic (a `wear`/`watch` id token, which `remote-m3` doesn't carry) picks the default
white stage and the white `RemoteIcon` / `RemoteText` stickers disappear into it.

An **app-modelled** catalog — one whose stickers render a real app's own surfaces
rather than a component library's widgets — lives in that app's repo instead of
here (e.g. the Confetti app publishes its own mobile + Wear sheets via the reusable
workflow below); this repo's catalogs are the per-component-system sheets.

Each module carries a `catalog.spec.json` (the Phase-0 inventory: groups,
captions, primary modes, breakpoints, and the seed-kit frame per component).

### Declare a hero (`display.hero`)

`display.hero` names the preview the preview server's front door features on the
system's card — a componentId (`"Template/AppScaffold"`) or a preview-function
name. **Declare one, and make it a screen.** With no declaration the server falls
back to `ServeWeb.representativePreviewId`, which prefers a `Screens`-section
preview and otherwise settles on a canonical filled button; a component-library
catalog has no `Screens` section, so its front door ends up advertising a lone
button — true to the inventory, useless as a shop window. Each catalog here
therefore points its hero at its full-screen scaffold template:
`compose-m3` → `Template/AppScaffold`, `wear-m3` → `Template/TimeText` (and
`remote-m3`, in its own repo now, → `Template/WatchScreen`). A hero that resolves to
nothing is silent
(the server just falls through), so `validateSpec` resolves it against the spec's
componentIds, the module's `@CatalogComponent` ids, and its `@Preview` names —
and the `validate-samples` test runs that over every catalog in this repo.

A `@CatalogVariant` preview function (or a spec `variants[].preview`) works as a
hero only when the catalog publishes a live path (`--publish-live-bundle`, or a
buildable source). A variant publishes under its parent's id
(`card__ideal__default__content-action` for a variant of `Card`), so the server
finds it only through the daemon preview id the live path stamps on each image.
Without one it falls through to the server's own pick — glimmer-catalog's
`CardActionSticker` hero led with a lone Button this way. `validateSpec` rejects
such a hero with `liveBundle: false`, warns when the live path is unknown (the
plain `validate-catalog-spec` run), and accepts it with `liveBundle: true`
(`--live-bundle`); the export repeats the check where the publish flags are known.

## Delivery branches

The [`design-artifacts`](../../.github/workflows/design-artifacts.yml) workflow
runs **on every merge to `main` that touches a catalog** (`samples/design-catalog-*`,
`samples/cmp-wasm-catalog`) or the export driver's lock (`.github/design-artifacts-driver/`),
plus every Monday, after a release
([`post-release-design-artifacts`](../../.github/workflows/post-release-design-artifacts.yml)
picks the finished release run up via `workflow_run`, so the renders run alongside
the release rather than inside it), and on demand via `workflow_dispatch`. A merge-triggered run is scoped by its `changes` job to only
the systems whose inputs moved — the mapping lives in
[`scope-systems.sh`](../../scripts/design-artifacts/scope-systems.sh) and is
guarded by `test-scope-systems.sh` in CI — so a one-catalog change regenerates one
branch rather than paying for every system. Measured over the last 25 successful
runs: a scoped push-triggered render is 8–29 min (median ~14); a full all-systems
`workflow_dispatch` is 31–38 min.

### Each lane is scoped against what it last rendered, not against one push

The scope decision itself lives in
[`scope-step.sh`](../../scripts/design-artifacts/scope-step.sh), with
`scope-systems.sh` supplying only this repository's path→lane table. It diffs each
lane from **the commit that lane was last rendered from**, and that is not a detail:
scoping every lane to `github.event.before..$GITHUB_SHA` drops a lane's republish
permanently, silently, with every byte of the change committed on `main`.

The mechanism is the concurrency group. `cancel-in-progress: false` protects the
*in-progress* run, not the *pending* one — GitHub keeps at most one pending run per
group, so a newly queued run cancels the one already waiting. The cancelled run's
lanes are never re-rendered, because the run that replaced it scopes to its own
push, which touched something else. That is not hypothetical: it is why
`design-artifacts/wear-m3-catalog` served a pre-correction `ui-builder.json` for
four days in September 2026 (issue #5438).

Two changes close it:

- **Per-lane concurrency groups.** Each render job takes
  `design-artifacts-<ref>-<system>` rather than the workflow taking one bucket for
  the whole repository, so the lanes queue independently and none can evict
  another. Necessary, not sufficient — a genuine cancellation or a failed run still
  drops that lane.
- **A self-healing baseline.** Every successful publish records the rendered commit
  as the ref `refs/design-artifacts/source/<system>`
  ([`mark-published-source.sh`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/mark-published-source.sh)),
  and the next run's scope resolves it
  ([`published-source.sh`](../../scripts/design-artifacts/published-source.sh))
  and diffs from there. A dropped run is picked up by the *next* push whatever that
  push touched. A ref rather than the delivery branch's own history because the
  publish runs `SKIP_IF_UNCHANGED=1`: a render whose output is byte-identical
  commits nothing, and reading the baseline off the branch would leave it pinned at
  the last commit that changed bytes — so a shared-input edit that moves no pixel
  would re-scope every later push to every lane, forever.

Every unresolvable answer regenerates: a compare the API truncates at its 300-file
cap, a baseline that is not an ancestor of `HEAD`, a lane that has never published.
Publishing a fresh bundle is never wrong; skipping a stale one is.

A `workflow_dispatch` takes a **`systems`** input (comma-separated, empty ⇒ all), so
the manual remedy for one stale lane costs one render rather than every catalog in
the repository.

Callers in other repositories get the marker ref for free — the reusable workflow
writes it — and can adopt the same scope by pointing `scope-step.sh`'s
`SCOPE_MAPPER` at their own lane table. The header of
[`design-artifacts-reusable.yml`](../../.github/workflows/design-artifacts-reusable.yml)
carries the recipe.

Two inputs let such a caller hand both jobs to the reusable workflow, and each takes a
runner hop or a wait off the critical path — on m3-catalog's green run 38136351633,
queue waits were ~72 of 134.5 minutes, across five sequential job hops:

- **`scope-mapper`** runs `scope-step.sh` inside the reusable workflow's `driver` job,
  which every run pays for anyway, so the caller needs no `Scope` job of its own. A
  lane that scopes out stops at `driver`; nothing downstream starts or takes a
  concurrency group.
- **`supersede-stale-runs`** moves concurrency into the reusable workflow, per job. A
  newer run's render shards and merge **cancel** the older run's, so a push no longer
  waits behind a render that is about to be overwritten; the publish job **queues**
  and is never cut off, because it is three pushes (catalog, source marker, history)
  and stopping between them leaves the marker or the timeline a publish behind. The
  caller must drop its own job-level `concurrency:` for the lane at the same time —
  a caller's group wraps the whole called workflow, so while it is there the two
  runs never meet in these groups.

A cancelled render is safe for the reason above: the marker still names what the
lane was last published from, so the next run re-scopes it.

Renderer / plugin / CLI changes are deliberately **not** in that push trigger:
they do change the rendered output, but they're touched by most merges, so the
weekly cron and the release chain absorb that drift instead. Dispatch manually if
a renderer change needs to reach the delivery branches before Monday.

Each run renders the catalog module with `compose-preview bundle pack --with-semantics`, runs the
`@design-parity/catalog-export` driver
(`scripts/generate-design-catalog.mjs`), and publishes the importable bundle
to a **`design-artifacts/<system>`** branch — `design-artifacts/compose-m3`,
`design-artifacts/wear-m3`, … — that a designer pulls into Figma / Stitch /
Claude Design. The branch holds only the generated bundle (`catalog.json`,
`tokens.dtcg.json`, `figma-variables.json`, `components.json` — the discovered
component record, declared as `componentsFile` — `ui-builder.json`, the generated
**builder catalog**, declared as `uiBuilderFile` and present only for a catalog
that authors a `ui-builder.policy.json`
([`UI_BUILDER_CATALOG_POLICY.md`](UI_BUILDER_CATALOG_POLICY.md)) — `images/` PNGs,
and `figma/` — the per-sticker layered **`compose/figma-svg`** vectors),
regenerated from the code on each catalog change so it never drifts. Each component ships both the raster PNG (in
`images/`) and its editable vector (`figma/<slug>.svg`): import the PNG for a
pixel reference or the SVG for a real editable component — fills, strokes, corner
radii, and text are live layers, not a flattened screenshot. The SVG is the same
layered `compose/figma-svg` export produced per preview; the catalog pipeline
carries it in the bundle (`previews/<id>.figma.svg`) and copies it onto the
branch, exactly as it does the schematic `wireframes/`.

A catalog with a trusted executable live lane defers those vectors instead, and **this is the
default**: `defer-figma-svg` is `true` unless a caller sets it false. CI still captures the vectors
transiently, so coverage and the PNG↔SVG pairing are validated from the same render, but
`catalog.json` publishes each image's `figmaSvg` as `/<system>/render/<id>.svg`. After any
per-preview split has used the vector bounds to crop its cover, the workflow removes `.figma.svg`
and `.figma-raster/` sidecars from every published executable bundle; the live daemon regenerates
and caches the editable vector on its first request. Hybrid vectors remain static under `figma/` for
now because their `<image>` layers need sibling raster crops, which the single-response live SVG
route does not yet expose.

Deferral needs a daemon to answer the request, so it applies only alongside `publish-live-bundle:
true`. Because the input now defaults on, a **baked-only catalog reaches the workflow with it set
without having asked for it** — so there it is ignored with a notice and static vectors are
published exactly as before, rather than failing the run. (Until 2026-09-02 the input defaulted off
and the combination was a hard error; a caller that deliberately set it on a static catalog would
have been told so. That guard is gone, because with the default on it would have failed every
caller that never opted in.)

**A live catalog that wants static vectors must now say so** — set `defer-figma-svg: false`.
Leaving the input out is what changed meaning.

Components carrying an `@InteractionPreview` or `@AnimatedPreview` also ship the
animated capture itself, under **`motion/`**. Both renderer backends produce them —
`@InteractionPreview` used to be desktop-only, and on an Android or Wear catalog it
produced no capture *and* took the component's ordinary still down with it
([#4215](https://github.com/yschimke/compose-ai-tools/issues/4215)); see
[Motion captures](https://preview.coo.ee/start/reference/motion/) for
what the two backends share and what stays per-backend. It is named from the sticker it sits
beside — `images/switch-on/ideal__default__dark.png` publishes its capture as
`motion/switch-on/ideal__default__dark.apng` — so the two cannot drift apart, and a
function carrying both kinds keeps them separate with an `__interaction` segment.
`catalog.json` declares them on `components[].motion[]`, a sibling axis to `images[]`
rather than more entries inside it: everything in `images[]` is a still and every
consumer assumes it, so a 114-frame recording pasted in there would publish its first
frame and silently drop the point. Each entry carries the `kind`
(`interaction` / `animation`), the caption its annotation declared, and the `theme` of
the sticker it accompanies.

The Wear catalog's `SwitchButton/On` is the standing example — a `targets = [0, 0]`
toggle recorded on the Robolectric lane, framed to the same 217×136 box as the still it
sits beside:

![The Wear SwitchButton interaction capture, frame by frame: at rest (on), thumb travelling, settled off, travelling back, back at rest](../images/interaction-preview-wear-switch-filmstrip.png)

The capture itself is
[`interaction-preview-wear-switch.apng`](../images/interaction-preview-wear-switch.apng)
— 114 frames at an exact `1/60` delay — and it publishes *beside* the component's
ordinary still, not instead of it:

![The SwitchButton still, on state, 217×136](../images/interaction-preview-wear-switch-still.png)

Neither end state's still can show the travel between them, which is the whole reason
the capture exists; and a motion capture that fails now reports itself beside its own
output rather than deleting that still.

**Motion is collected per component**, and that is the one thing to get right when
authoring it. `motionPreviewFor` reads a component's own `@Preview` by default, so an
`@AnimatedPreview` / `@InteractionPreview` sitting beside the `@CatalogComponent` needs
no wiring at all. A recording on a function **no component claims** publishes nowhere:
it renders, the join has nothing to fold it onto, and the catalog ships with no Motion
section. Two situations push a recording onto its own function and into exactly that
trap — a component with `@OverrideVariant` cells (a motion annotation rides every cell
and the animated path ignores their knobs, so one recording publishes N byte-identical
times), and a capture needing a pinned canvas (`widthDp` + `heightDp`, since every
frame must share one size) that the wrapped, cropped sticker cannot use. Name the
separate function from the component instead — `@CatalogComponent(motionPreview =
"SwitchTransitionMotion")`, or a `catalog.spec.json` component's `motionPreview`, which
wins over the annotation like every other spec field. The named function needs no
`@CatalogComponent` of its own: it adds no card and no kit node, it only supplies the
bytes. The export **warns** when it finds a declared capture no component claims —
`motion: N @Preview function(s) declare captures that no catalog component claims` —
because the silent version of this cost `wear-m3-catalog` all five of its recordings on
every green run from the day they were authored.

The preview server offers them on the component page as a **Motion** chip beside the
still, never as the default frame. That is a deliberate reading of what a capture is
for: most readers open a component page to look at the component, and an APNG begins
playing the moment its `src` is assigned — so the bytes are requested on the lane's
first entry rather than at page load, and leaving the lane drops the `src` again
instead of hiding a capture that would keep looping. A preview publishing more than
one gets a picker; `?mode=motion` names the lane, so a capture is linkable and
Back/Forward step through it like any other lane.

For editable Figma layers the per-sticker `figma/<slug>.svg` is the
`compose/figma-svg` export (see the `FigmaLayeredSvg` KDoc in
`:data-layoutinspector-core` for the emitted layer shape); the design-parity
`figma-plugin` imports it as native component sets. An agent can also push
rendered *variant matrices* onto a Figma canvas via the Figma MCP server for
live review.

`tokens.dtcg.json` has a second consumer beside the design tools: the preview
server reads it back and paints that system's own pages in its own colours —
see [the catalog palette](../public-preview-server.md#the-page-wears-the-catalogs-own-palette).
Publishing a catalog with a new brand colour therefore re-themes its pages too,
with nothing to change on the server.

### Per-theme token sets

`tokens.dtcg.json` is the **system** token set: the one resolved theme the stickers were rendered
under. A module that declares `@ThemeCatalog` / `@WearThemeCatalog` providers ships more than one,
and each is published beside it as `themes/<provider-fqn>.dtcg.json`, listed in `catalog.json`:

```jsonc
"tokensFile": "tokens.dtcg.json",          // the system's own tokens
"themes": [
  { "id": "com.example.WearCoralThemeCatalog", "name": "Coral", "group": "Wear",
    "tokensFile": "themes/com.example.wearcoralthemecatalog.dtcg.json" }
]
```

Nothing new is rendered for these. Each theme's specimen sheet already resolved its own
`MaterialTheme` — colours **and** typeface, since a theme is free to swap the type scale — and the
renderer writes them into the bundle as a theme-tagged `previews/<id>.catalog.json` sidecar
(issue #2179). The export driver reads them back per theme
([`catalog-themes.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/catalog-themes.mjs) over design-parity's
`themeTokenSetsFromBundle`) and publishes one file each.

Two details are load-bearing:

- **A theme's id is its provider FQN**, because that is what a preview server addresses it by
  (`?theme=theme:<providerFqn>`) — so a published token set can be joined to the theme a page is
  showing. A theme whose FQN can't be resolved from `previews.json` is **not published**: an entry
  keyed on anything else is data no consumer can attach to a theme, and the driver warns rather than
  shipping it silently.
- **`dark` comes from the theme's own resolved surface**, the colour the renderer actually composed
  that specimen on — `surface`, else `background`, composited over white if it carries alpha. It is
  decided here rather than left to consumers precisely because the field exists to stop each of them
  re-deriving it and disagreeing. The rule is *relative luminance < 0.45*, the same one the preview
  server's `ServeThemeCss` uses to decide which mode a catalog baked, so the published flag and the
  server's own palette projection can never contradict each other; if one moves, both move. Note
  that this is a luminance, not a lightness — it crosses at about `#b3b3b3`, so a mid-grey surface
  counts as dark. A theme that published no surface at all leaves the field absent, since nothing
  can answer for it.

A folded section does **not** bring its themes with it. `themes/` is catalog-level despite being
nested, so [`merge-catalog-section.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/merge-catalog-section.mjs)
skips it the way it skips the top-level `tokens.dtcg.json`: the host's `catalog.json` describes the
host's themes, and a borrowed system's theme is one the host cannot render.

Until these existed, the theme sheets' tokens were merged into `tokens.dtcg.json` along with the
system's own. Because M3 role labels repeat across themes, that made a system's published `primary`
whichever sheet the bundle happened to yield last; splitting them fixed the system set as well as
adding the themes.

### Themes an imported project cannot declare (`themes` in `catalog.spec.json`)

Every mechanism above starts at a `@ThemeCatalog` provider, which is an annotation from this
toolchain. An **import** — somebody else's repository, built by
[`compose-preview-imports`](https://github.com/yschimke/compose-preview-imports) without their
involvement — has no dependency on it and never will. So for as long as themes were annotation-only,
every imported catalog served an **empty Theme control**: not because the upstream had one theme, but
because nothing could say it had more. Pocket Casts ships nine palettes, Twine twelve, and
Thunderbird's Bolt two brands crossed with light and dark; `preview.coo.ee` could show none of them,
even though each import now publishes an executable live bundle that could re-render under any of
them on request.

A spec's `themes[]` closes it, the same way `groups` closes the missing `@CatalogComponent`
annotations: the inventory is written down in the import, and
[`generate-theme-catalogs.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/generate-theme-catalogs.mjs) writes
the providers into the **throwaway checkout** before anything compiles — beside the module's own
sources, so an `internal` theme composable (Twine's `AppTheme`) is reachable. Discovery then scans an
ordinary module that declares its themes, and nothing downstream learns that an import exists: the
chips, `?theme=theme:<providerFqn>`, and one `themes/<fqn>.dtcg.json` per theme all follow.

An entry is a **shape**, not a snippet, because across fifteen imports the upstreams reach for the
same four — and a shape carries what a snippet throws away: which themes are one family, which are
light and which dark, and what a reviewer is agreeing to in the import's pull request. The shapes are
in [`theme-adapters.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/theme-adapters.mjs), which is pure and
unit-tested without an `npm ci`:

| `kind` | The upstream shape | Seen in |
| --- | --- | --- |
| `enum` | one theme composable over an enum's constants — `AppThemeWithBackground(LIGHT) { }` | Pocket Casts (9), Twine (12) |
| `functions` | a whole composable per theme — `ThunderbirdBoltTheme { }` | Thunderbird's Bolt (2 brands) |
| `modes` | one composable with a boolean dark parameter — `ElementTheme(darkTheme = true) { }` | Element X, Bitwarden |
| `arguments` | one composable, a named-argument list per theme | the general form of the three above |
| `wrapper` | a raw Kotlin body | the escape hatch |

```json
"themes": [
  { "kind": "enum", "group": "Pocket Casts",
    "composable": "au.com.shiftyjelly.pocketcasts.compose.AppThemeWithBackground",
    "enum": "au.com.shiftyjelly.pocketcasts.ui.theme.Theme.ThemeType",
    "values": ["LIGHT", "DARK", "EXTRA_DARK", "ELECTRIC"] }
]
```

Wear entries set `"wear": true`, which emits `@WearThemeCatalog` and selects the Wear specimen
instead of the mobile Material 3 specimen:

```json
{ "kind": "wrapper", "wear": true, "name": "Material",
  "wrapper": "MaterialTheme { content() }",
  "imports": ["androidx.wear.compose.material3.MaterialTheme"] }
```

The generated source needs `preview-annotations` on its compile classpath. That artifact ships on
the compose-preview-daemon release line, so the workflow reads the daemon pin embedded in an
installed CLI (or the driver's daemon pin when building the CLI from source); the CLI/plugin
version is deliberately not used as its Maven version.

Two decisions worth stating, because both look like omissions:

- **The constants are listed, not reflected.** Generation runs before the upstream compiles, so
  there is nothing to reflect against — and a listed constant that does not exist fails the module's
  compile *by name*, which is a better error than a catalog that is quietly one palette short.
- **Nothing extra is baked.** The generated themes are a *live* axis: the switcher re-renders through
  the published bundle and the serve host's theme cache, exactly as `modePriority`'s deferred
  palettes do. Baking nine palettes × every component is the cost that design was built to avoid, and
  an import — re-rendered nightly for a project we do not control — is the last place to pay it.

**Where providers are generated.** A spec that renders one `module` generates there. An import that
renders every module, like tunjid/heron, lists `themeModules` instead:

```json
"themeModules": [":feature:home", ":feature:profile", ":ui:sheets"]
```

Every listed module gets the same providers, so each rendered module offers the same Theme control,
and a theme's id (its provider FQN) is the same in all of them. List only modules whose classpath
sees the theme composable: a provider compiles in the module it is written into. Which modules those
are is a fact about the upstream's dependency graph. A reviewer can check it against the build, but
nothing build-free can infer it, so the import states it.

The source set follows the render lane. The Android lane prefers `androidMain`, as before. The
desktop lane uses `desktopMain`, else `jvmMain`, else `commonMain`, because its JVM target never
compiles `androidMain` (Compose Multiplatform ships `PreviewWrapperProvider` for desktop). The
generated dependencies go into the configuration that compiles that source set: `implementation`
for a plain `src/main`, and `<sourceSet>Implementation` for a KMP one, since a KMP module has no
top-level `implementation`.

First-party catalogs annotate their providers beside the code and omit `themes` entirely. The step
runs for them too and is a no-op, so the seam is not import-only by construction; it is import-only
by who needs it.

### Themes an app installs itself (theme pinning)

A theme provider wraps a preview from the **outside**, but an app's previews usually install the
app's own theme further in. tunjid/heron's routes go `RoutePreview → AppScaffold → AppTheme(theme =
Theme.fromOrdinal(prefs))`, and the innermost `MaterialTheme` wins, so every chip of a Theme control
renders the same pixels. `PreviewThemeShadowing` warns about exactly this. Before pinning, nothing
could fix it from outside the upstream's source.

Theme pinning reverses that precedence. It is **opt-in**: the Gradle plugin enables it for a build
that sets `composePreview.themePinning=true`, which the import pipeline sets in its throwaway
checkout. A first-party build that does not set it compiles exactly as before.

- **`theme-pin-runtime`** declares `PreviewMaterialTheme`, a drop-in for each Material 3
  `MaterialTheme` overload with the same parameters and defaults, so it compiles to the identical
  JVM descriptor. It prefers a scheme pinned in `LocalPinnedColorScheme`. `PinMaterialTheme { }`
  pins the scheme in effect around its content.
- **`theme-pin-compiler-plugin`** changes the owner of each
  `INVOKESTATIC androidx/compose/material3/MaterialThemeKt.MaterialTheme` the module's own
  compilation emits to `PreviewMaterialThemeKt`. Everything else in the instruction stays as it was.
  It works at class generation rather than in IR because the Compose compiler rewrites every
  composable call's signature during its own IR lowering, and the order IR extensions run in is not
  fixed. Library code is never touched; only calls the module compiles are.
- **The Gradle plugin** adds the runtime to the runtime-only bucket of each JVM / Android render
  compilation (`runtimeOnly`, or a KMP `jvm` / `desktop` / `android` target's `<target>MainRuntimeOnly`),
  and attaches the compiler plugin to exactly those compilations. A compilation that would get one
  without the other gets neither, so a redirected call never meets a missing method.

The import pipeline turns it on by itself. When a spec declares `themes`, the "Generate declared
theme providers" step reads the plugin version the installed CLI injects (`mavenLineVersion`). If
that version publishes `theme-pin-runtime` on Maven Central, the step writes
`composePreview.themePinning=true` into the checkout's `gradle.properties` and passes
`--theme-pin-version` to
[`generate-theme-catalogs.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/generate-theme-catalogs.mjs). The
generator then wraps each Material 3 provider's `content()` in `PinMaterialTheme` and adds the
runtime to the module's compile classpath. On a CLI that predates it, both are skipped with a notice,
and the import renders exactly as before.

A generated provider then calls the app's own theme with the selected palette and pins it:
`AppTheme(theme = Agami) { PinMaterialTheme { content() } }`. The app's theme reaches `MaterialTheme`
through the redirect too, so the pinned scheme is the selected palette, and every `AppTheme` the
preview installs further in renders with it. Only the colour scheme is pinned; typography and shapes
stay whatever each nested theme sets.

**The Kotlin gate.** A compiler plugin links against compiler internals, which change between Kotlin
lines. The compiler plugin is built with this repository's `kotlin` from the version catalog, which is
baked into the Gradle plugin as `themePinKotlin`. It is attached only to a consumer on the same
`major.minor` line. Any other line logs a warning and renders without pinning rather than risk a
compiler crash. Supporting a new Kotlin line means building and testing the compiler plugin against
it.

With pinning on and no theme selected, `PreviewMaterialTheme` passes through unchanged. All 74 of
`:samples:cmp`'s renders are byte-identical with the property on and off.

### Delivery-branch history

Each publish **appends a commit on top of the branch tip** rather than
force-pushing a fresh orphan, so `design-artifacts/<system>` carries a
per-regeneration history — the same shape `compose-preview/main` has always had,
and via the same helper
([`push-branch.sh`](../../.github/actions/apply/lib/push-branch.sh)). That makes
the branch answerable to ordinary git questions:

```bash
git fetch origin design-artifacts/compose-m3
git log --oneline origin/design-artifacts/compose-m3
# when did this sticker last change, and against which source commit?
git log --oneline origin/design-artifacts/compose-m3 -- images/button-filled/
```

Each commit subject names the render date **and the short `main` SHA the bundle
was rendered from** (`chore(design-artifacts): regenerate compose-m3 catalog
(2026-08-06, 1a2b3c4d)`), so a sticker that moved can be traced back to the
source change that moved it.

A run whose output tree is byte-identical to the tip pushes **nothing**
(`SKIP_IF_UNCHANGED=1`), so the weekly cron doesn't accumulate empty commits —
a commit on these branches always means the rendered output actually changed.

The publisher also rolls `preview-index.json` forward atomically with the commit. Its `current`
inventory names the previews in this publish; on the next publish that inventory is promoted under
the actual parent SHA and the oldest entry is trimmed. The preview server can therefore omit
catalog-wide revisions that predate a particular preview with one small manifest read, rather than
fetching and parsing every historical `catalog.json`. The index is carried unchanged during the
byte-identical check, so this derived metadata cannot manufacture an otherwise-empty publish.

The storage cost is modest despite each commit being a full ~60 MB snapshot,
because unchanged PNGs are the same blob and git stores them once.
`compose-preview/main` is the worked example: 770 commits of a ~69 MB tree
occupy ~84 MB of packed objects in total. If a branch ever does need resetting,
a manual force-push still works — nothing in the pipeline depends on the history
being contiguous.

### Catalog change feed

`serve` exposes that publication history as RSS at `/<system>/feed.xml` (and `/feed.xml` on a
top-level catalog site). The outer order is delivery-branch commit ancestry, newest first. One feed
item is one publication batch; changes inside it retain the current catalog's authored component
order, with deleted previews appended in their former order. The item records:

- added and deleted preview images;
- changed preview blobs with immutable before/after images pinned to the two delivery commits;
- catalog placement/axis metadata changes; and
- added, removed, or changed design references with immutable before/after reference images and
  their old/new published match score.

One entry is one **component and change kind**, not one preview. A publication that moves a
component moves every variant of it — `Media/PlayerScreen` is four states across five screen sizes,
so one source fix produced twenty entries and forty images in a single item — so a group of more
than one shows the first variant's images and names the rest as links, each pinned to that
publication (`/p/<id>?at=<sha>`, and `/compare/<id>?reference=…&at=<sha>` for a design reference).
Nothing is dropped: the count is in the entry's own line and every collapsed variant is still named.
Past a couple of dozen links the tail becomes a count rather than a list. Images lead with **after**:
the interesting half of a change is what it looks like now, and a reader that shows only the first
image was showing the superseded render.

Every catalog page's footer links this document as **Changelog** and its `<head>` declares it as the
page's RSS alternate, so a visitor finds the history from the page it is about rather than having to
know the URL. The entry is dropped for a session the feed does not serve — a locally served module
has no delivery branch to have a history on — and on a server started with the lane off.

Feed work is demand-activated. The first request returns the last cached document (or an empty,
valid RSS document on a cold cache) and queues a background partial-clone history pass that omits
PNG blobs. Each later request renews an interest lease without starting another fetch; the polling
cadence owns subsequent refreshes. After `--catalog-feed-idle-timeout` seconds with no request, the
worker stops polling that feed but retains its XML and Git objects; a later request reactivates it
and catches up. Generated URLs retain the server-controlled catalog session and access token when
required. Address-specific state is capped, with expired addresses evicted first, and the XML cache
has a schema version so a server upgrade cannot serve an obsolete document indefinitely. The
default timeout is seven days, `0` disables the lane, and
`--catalog-feed-cache <dir>` overrides the durable cache location (otherwise it lives beside
`--catalogs-file` on a deployed box).

The score delta is deliberately described as the **published match before/after**, not as causal
attribution: when the Compose render and Figma raster changed in the same publication, two scores
cannot say which change caused which part of the movement. A future four-way scorer can add that
attribution without changing the feed's commit ordering or preview identities.

## Publishing from another repo (reusable workflow)

A consumer repo that owns a `catalog.spec.json` + a renderable `@Preview` module
(an app modelling its own surfaces, like the Confetti catalog) doesn't need to
copy this job. The reusable
[`design-artifacts-reusable.yml`](../../.github/workflows/design-artifacts-reusable.yml)
(`on: workflow_call`) does the whole pipeline — install CLI → **validate spec** →
render module(s) → generate → force-push `design-artifacts/<system>` — behind one
`uses:` call:

```yaml
# .github/workflows/design-artifacts.yml in the consumer repo
on:
  schedule: [{ cron: '0 6 * * 1' }]
  workflow_dispatch:
jobs:
  publish:
    if: ${{ github.repository == 'you/your-repo' }}   # don't let forks push
    permissions:
      contents: write
    uses: yschimke/compose-ai-tools/.github/workflows/design-artifacts-reusable.yml@main
    with:
      system: your-system         # → design-artifacts/your-system, served at /your-system/
      spec: catalog.spec.json
      module: ':app'
      # extra-module: ':your-components'   # optional, folded in via --extra-renders
      # extra-split-mode: full             # give that module its own live lane (see below)
      # desktop-render: true               # for a CMP desktop (Skiko) render
    secrets: inherit               # optional; only for buildfetch_ro_token
```

Author the spec with `init-catalog-spec` and check it with `validate-catalog-spec`
(see below) before the first run.

To publish every Gradle module that applies `ee.schimke.composeai.preview`, omit `module` (or set
`modules: all` explicitly):

```yaml
    with:
      system: your-system
      spec: catalog.spec.json
      modules: all
      publish-live-bundle: true
      split-per-preview: true
      split-mode: full
```

The workflow discovers the same repository-wide module set as `compose-preview list`, then packs
one bundle per module. The authored spec and `@CatalogComponent` annotations remain the curation and
metadata overrides. Every remaining still-backed preview receives a generated entry grouped first
by Gradle module (catalog section) and then by `@Preview(group = …)` (`Previews` when no group was
declared). Animated/interaction captures attached to those previews travel with the generated
entry, including GIF/APNG artifacts. If two modules use the same preview function name, the
spec-preferred/primary module keeps the unqualified name and later modules receive a stable
`<module>::<function>` join key.

Generated entries are held to the same completeness gate as authored ones, which is usually right and
occasionally not: an app's synthetic Activity renders capture no semantics by their nature. Name them
in [`completeness.exemptSemantics`](#renders-with-no-semantics-completenessexemptsemantics) rather
than reaching for `--allow-incomplete`.

Executable bundles retain distinct module classpaths, so repository-wide publication never merges
them. With `publish-live-bundle: true`, `catalog.json` carries a `liveBundles[]` descriptor for each
module (and the primary legacy `liveBundle` for older servers). Additional modules receive a stable,
collision-safe preview-id prefix before their executable bundle is split. A trusted serve host
fetches and rehydrates every module atomically, then routes each catalog preview to its owning
module daemon; equal ids such as `activity__MainActivity` therefore remain distinct and live.
Module artifacts use a Gradle-path-derived key (for example `:tv` → `module_3a7476`) rather than a
discovery-list index, so adding or reordering an unrelated module does not move existing bundle or
per-preview URLs.

`split-per-preview: true` may use `full` or `full-shared-classpath` for this mode (see
[Per-preview split modes](#per-preview-split-modes) for what each costs, and the bound the default
enforces). Each additional module's split remains self-contained—the primary module's
external-resource pool is not a shared classpath. Static repository-wide publication still supports `split-mode: view-only` without live
bundles. Repository-wide mode continues to require `render-shards: 1` and does not combine with
`extra-module`, since both are separate fan-out mechanisms.

The playground exposes each module bundle as an independent compile target. A handoff from a
preview carries its `sourceModule` and preselects that module's classpath; the primary target keeps
the historical plain system id, while additional targets are module-qualified.

For the two bespoke needs a catalog like MeshCore has, the reusable workflow
exposes generic hooks rather than forcing a copy: `stage-font-globs` stages
bundled faces into fontconfig before rendering (so a desktop render resolves
CJK/Arabic glyphs from the app's fonts), and `fold-artifact` + `fold-bundle` +
`fold-spec` + `fold-section` fold a **caller-produced** bundle in as its own
top-level section after generate. A caller runs its bespoke lane (e.g. re-theming
a sibling catalog) in a prior job that uploads the bundle artifact, then passes it
to the reusable workflow — so the render/generate/publish stays shared while the
bespoke step lives in the caller. A Wasm tier still needs a bespoke workflow.

`rc-fonts-dir` is the Remote Compose counterpart for the CMP/Wasm parity lane
(`rc-cmp-wasm-lane`). A document that names a face no device ships —
`RemoteFontFamily.Named("digital7")` — finds no `DataFont` in the vendored player
manifest and fails that gate. Point `rc-fonts-dir` at a directory in the caller's
checkout holding a `fonts.json` in the players' manifest format (the one rc-players'
`RcManifestTypefaceLoader` reads) and the files it names:

```yaml
      rc-cmp-wasm-lane: true
      rc-fonts-dir: card-fonts   # card-fonts/fonts.json + card-fonts/digital7.ttf, …
```

List only the families the vendored manifest lacks. The workflow merges them into the
staged player distribution (`.github/scripts/merge-rc-host-fonts.mjs`): caller families
come first and win a name clash, and their files are copied under `fonts/host/` so a
caller file never replaces a vendored face. A missing `fonts.json`, a missing file, or a
file that resolves outside the directory fails the step. The TypeScript player column and
the harness-rendered lanes (cmp-android, cmp-jvm, the embedded players) keep their own
manifests. The script ships with the driver revision a run executes, so an external caller
needs a driver pin at a release that carries it.

### Per-preview split modes

`split-per-preview: true` writes one addressable bundle per preview under
`bundle/previews/<id>.png`. `split-mode` decides what each of them carries:

| mode | each bundle carries | live re-render | cost |
| --- | --- | --- | --- |
| `auto` (default) | as `full` | yes | as `full`, but the publish **fails** above the carriage bound (below) |
| `full` | its own copy of the shared re-render carriage | yes | carriage × preview count |
| `full-shared-classpath` | a hash-verified `externalClasspath` pointer; `classes/app.jar` is published once into `bundle/res/` | yes, server-hydrated | carriage once |
| `view-only` | baked image + sidecars, no classpath | no | tens of KB per bundle |

The live modes require `publish-live-bundle: true`.

**Why the default fails instead of adapting.** A `full` split copies the shared carriage —
`classes/app.jar`, `libs/`, the Android `resources.ap_` payload — into every bundle, so its size is
a function of the **preview count**, not of the backend. "Only `app.jar` repeats" is ~600 KB per
preview: 17 MB at 88 previews, 790 MB at ~1,300. And because any catalog edit rewrites `app.jar`,
each publish rewrites all N copies and lays down a fresh git delta chain, so the delivery branch
grows by the repeated size *every time* — while the branch tip keeps looking fine, because git
deltas near-identical polyglots well within one snapshot. m3-catalog took the default for 76 green
publishes and reached a 2.52 GiB clone (#4211).

So `bundle split` measures the carriage and the workflow gates on it: once the repeated payload is
**≥ 50% of everything the split wrote**, `split-mode: auto` fails the publish with the numbers and
the two options. `auto` splits exactly as `full` always did — nothing about an existing delivery
branch changes shape underneath its consumers — and an explicit mode is never failed, only
reported. What the bound buys is that a large catalog cannot take the expensive default without
someone deciding to.

The decision is genuinely the catalog owner's, which is why it is forced rather than made: pooled
per-preview bundles are **not offline-executable from a bare download** (see
`docs/portable-bundles.md`, "Shared per-preview classpath"), so a consumer that fetches one preview
and expects it to run would break on a threshold crossing it never opted into. On m3-catalog the
trade was 15.7× (789.7 MB → 50.4 MB) with the live lane intact.

Measure it yourself on any packed sheet:

```bash
compose-preview bundle split sheet.png -o /tmp/split --carriage-report /tmp/carriage.json
```

The command prints the carriage share and names the remedy for the mode it ran in; the JSON is what
the workflow gate reads.

#### Giving `extra-module` its own live lane

An `extra-module` render exists to **override** same-named functions in the primary
render — an Android-only render of a control CMP can't draw, folded into an
otherwise-CMP catalog. Its previews are pixels-only, because the daemon serving the
catalog runs the *primary* bundle and would redraw those functions differently.

That is the wrong answer for a supplement that mostly **adds**. A module whose
`@Preview`s the primary module doesn't carry at all overrides nothing, so there is no
disagreement to protect against — yet those stickers still got no `previewId`, hence
no daemon twin, hence a viewer that told visitors to "Enable a local preview server"
for a catalog that already has one. On meshcore-mobile that was 32 of 70 components:
its whole `Screens` section lives in `:meshcore-components`.

`extra-split-mode: full` fixes that half:

- the supplement is split per preview **with** its re-render classpath;
- the driver aliases only its extra-**only** functions. A function present in both
  bundles is a true override and stays baked-only, exactly as before;
- serve reaches those ids through the per-preview pool — its shared monolithic daemon
  answers `NotFound` for an id it never listed, and `renderDaemon` falls through.

The supplement is split from the **raw** render, not from an externalised copy, and
that is load-bearing: `ServeCatalogStore` rehydrates exactly one `externalResources`
manifest — the primary `liveBundle`'s — and hands that single materialized directory
to every pooled per-preview daemon. Externalising the supplement into the same
content-addressed `bundle/res/` pool would publish blobs nobody materializes for any
resource the primary doesn't also declare, so a supplement carrying its own faces
would yield daemons that start with a missing classpath entry. Self-contained
per-preview bundles cost duplication and owe nothing to the pool.

Requires `publish-live-bundle: true` and `split-per-preview: true`. It costs one
pooled daemon per supplement preview actually opened, plus the per-preview bundle
weight, so leave it off for a supplement that only overrides — it would add weight and
change nothing.

Known gap: `ServeCatalogLiveHost.mergeDeclaredKnobs` grafts knob / focus / gesture
metadata from the **monolithic** daemon's preview list, which by definition can't
contain a supplement-only id. Those previews get their display-axis overrides (size,
device, locale, font scale, orientation) but not author-declared knobs beyond whatever
the catalog's own `previews/<id>.overrides.json` sidecar carries.

### Convention: the reference caller drives common features

**meshcore-mobile is the reference consumer of the reusable workflow, and it
drives what "common" means.** When a caller needs a new catalog-pipeline
capability, the rule is: **add it as a generic input to the reusable workflow and
consume it from the caller — never fork a bespoke copy of the pipeline.** That is
how font-staging, section fold-in, two-module validation, and the live-bundle /
per-preview-split lanes each became reusable inputs after MeshCore first needed
them. The test for "generic" is whether it's a capability any catalog could want
(it belongs upstream) versus machinery specific to one repo's internals — a
**Wasm tier**, a **build-from-source CLI to publish HEAD's renderer**, a
**release-runtime Maven-Central gate** — which stays in that repo's own workflow.
The payoff is that every consumer's pipeline can't silently drift from the shared
one; the cost is one small upstream input per new feature, paid by the caller
that introduces it.

### Publishing a prebuilt typed catalog

A **typed catalog** (a typed pair — `components.json` plus a `ui-builder.json` selecting the
`compose-component-records` v1 export — and a catalog renderer archive) renders no `@Preview`, so
it does not go through `design-artifacts-reusable.yml`. Its sibling,
[`typed-catalog-artifacts-reusable.yml`](../../.github/workflows/typed-catalog-artifacts-reusable.yml),
takes the prebuilt inputs (an artifact the caller uploaded, or a `build-command`), assembles the
same branch layout with the export driver's publishers
([`scripts/design-artifacts/assemble-typed-catalog.mjs`](../../scripts/design-artifacts/assemble-typed-catalog.mjs)),
validates it, and pushes `design-artifacts/<system>` to `<caller>-out` from a separate job, only
from `main` and only while the run's commit is still its tip. It replaced the per-catalog copies
wear-m3-catalog and m3-catalog grew for their typed pilots.

A served typed catalog needs **at least one image**: compose-preview-server refuses a catalog with
no baked image and no deferred preview ("catalog had no usable images"), and a typed catalog has
no daemon preview id to defer to. `require-images` (on by default) fails a run that supplies none.

## Rendering a catalog

```sh
# --module is the Gradle path (leading colon optional), not the bare name —
# the resolver maps it to a directory (`samples/design-catalog-m3`).
compose-preview show --module samples:design-catalog-m3 \
  --with-extension a11y,theme,semantics,semantics-wireframe --json \
  > /tmp/m3-show.json
```

- `capture` PNGs → the `ideal` variant.
- `compose/semantics-wireframe` → the `layout` (bordered) variant.
- `compose/theme` → the token set; `compose/semantics` → bounds / padding /
  `textOverflow` (maxLines); `a11y/atf` + `a11y/touchTargets` → greenlines.

Feed the result through `@design-parity/catalog-export` to produce the importable
bundle, and commit it to the system's `design-artifacts/<system>` delivery
branch.

## Two lanes: one composable, not two

Every catalog sticker is rendered on **two** surfaces — the baked snapshot /
one-shot `/render` that produces the published sticker sheet, and the held Live
Compose session (plus the in-browser wasm tier for `compose-m3`). Both lanes
compose the **same** component, with the same handlers wired.

They used to not. A single `interactive` flag derived from
`LocalInspectionMode.current` picked a stateful control on the live lane and an
inert look-alike on the baked one, so the published PNG was not always a
photograph of the component that actually runs. That branch is gone (issue
#3674): `:samples:design-catalog-m3-shared`'s `CatalogComponent(id)` takes no
lane parameter, and the Wear sheet's `catalogInteractive()` has been deleted.

What makes the baked capture deterministic without a branch is that **a static
render never clicks anything**. A correctly-authored stateful control sits at
its initial value, and that initial value is the seeded
`catalogOverride*` / `previewOverride*` knob — which is exactly what the
`@OverrideVariant` folds (`switch-on` → `off`, `checkbox-checked` →
`unchecked`) depend on. Time-based animation is pinned by the renderer's paused
clock, not by a lane check. If you find yourself reaching for
`LocalInspectionMode` to keep a capture still, the component's state is not
hoisted far enough.

Two families resolve the lane tension by **choosing one composable on merit**
rather than branching:

- **Cards** compose the plain (non-clickable) overload everywhere. The
  clickable overload would add a clickable node to the semantics tree, and that
  tree is itself published — the `a11y/touchTargets` greenlines and the
  `compose/semantics-wireframe` layout variant both describe it. A card click
  tally is not worth invalidating those.
- **Progress** composes the determinate overload everywhere. The indeterminate
  ring is a genuinely different composable, not a state of the same one; if the
  sheet wants to show it, it should get its own catalog id the way the Wear
  sheet already does (`Progress/Circular` + `Progress/Circular/Indeterminate`),
  which is an inventory change rather than a lane check.

**Focused stickers use real input, not forged interactions — on every sheet.**
All three drive them with `@FocusedPreview(indices = [0])`, which performs a real
`FocusManager.moveFocus` walk with `LocalInputModeManager` flipped to Keyboard
mode (both render hosts need that: Robolectric's environment is permanently
Touch, and Compose Desktop's default host refuses focus to a
`Focusability.SystemDefined` focusable for the same reason). That proves the
component can actually *receive* the state, which emitting a bare
`FocusInteraction.Focus` into a hand-made `MutableInteractionSource` never did
(issue #3672). The M3 inset focus ring is the visible proof: forged, it rendered
as a hairline; driven, it draws the full ring.

**Pressed stickers dispatch a real press, by whichever channel the host has.**
`@FocusedPreview(pressed = true)` presses whatever the focus walk landed on:
- **Android** sends an *indirect* pointer event (`sendIndirectPointerEvent`) —
  the XR-Glasses channel, which routes to the focused composable. If no
  indirect-pointer modifier consumes the event, the renderer falls back to a
  focused `DPAD_CENTER` key-down. Wear M3 takes that path: its `Button` is built
  from `combinedClickable`, which owns focused key input but has no
  indirect-pointer handler.
- **CMP/desktop** has no indirect-pointer channel, so the renderer dispatches an
  ordinary pointer down onto the focused element's bounds. Hit-tested like a
  real click, so the pressed state can only appear if the component itself
  consumed it.

**A pressed capture has to be *settled*, not just dispatched.** Material's press
affordance is `material-ripple`, which on Android is a platform `RippleDrawable`
rather than a Compose animation — so the renderer's paused-clock advance does
nothing for it, and `RobolectricRenderTest` settles it separately, in
`settlePressedRipple`, for a `focus.pressed` capture.

Settling it needs more than time. From Android 12 a `RippleDrawable` defaults to
`STYLE_PATTERNED`, whose enter animation runs through
`RippleAnimationSession.enterHardware` → `RenderNodeAnimator` — the native
RenderThread, which Robolectric does not have. On this host that animation
therefore never advances at all, however long anything waits:
`:samples:design-catalog-wear-m3`'s `ButtonPressed` measured #D4C8EC (pixel-identical
to the focus-only capture) across 5000ms of idled looper time, 810ms of real
`Thread.sleep`, 500ms of Compose `mainClock`, and four extra hardware captures
500ms apart. So `settlePressedRipple` first forces the drawable onto the software
path (`RippleDrawable.setForceSoftware(true)`, reached reflectively), which runs
ordinary `ValueAnimator`s off the main looper, then steps it: draw each
`RippleHostView` offscreen — the session's animators start lazily from `draw()` —
and idle one frame, repeated over `PRESS_SETTLE_MS`.

**The point of this is reproducibility.** With the hardware path, whether a
pressed sticker showed a press came down to how many previews had rendered ahead
of it in the same JVM: `ButtonPressed` measured #C2B5DB with 3 preview rows ahead
of it, #D5C8EC with 11, and #D4C8EC behind the full 50-row catalog at
`shards = 1`. Since `composePreview.shards` auto-sizes off a `previews.json` that
a cold CI checkout does not have, that made the same commit publish different
pixels from different jobs. On the software path the same #C5B8DE renders at
400ms, 1600ms and 5000ms of settle, rendered on its own and behind the whole
catalog. `PressedRippleSoftwarePathTest` in `:renderer-android` pins the hidden
platform method the workaround leans on, so a `compileSdk` or Robolectric bump
that removes it fails loudly instead of quietly restoring the coin-flip. The
cost is a fidelity one and it is small: a real device draws the patterned (AGSL)
ripple and this publishes the software one, a few units per channel apart — and
the alternative on this host is no ripple at all.

This is why a hand-seeded `PressInteraction` is not an alternative to the
annotation on Android: it produces no settle at all, so it renders as no press.
`:samples:design-catalog-wear-m3` used one until it was found to be publishing a
resting button as its `pressed` variant. `WearFocusedPressPixelTest` is the guard
— the pressed capture must differ from *both* the focused and the resting one,
which catches a press that never happened and one that happened but did not
paint.

Note `pressed = true` necessarily focuses *and* presses, so a pressed capture may
carry a focus indicator alongside the pressed state layer; Material's state layer
resolves to the topmost interaction, so the press is what dominates.

**No sticker may ship a dead handler.** Components that carry state — switch,
checkbox, radio, filter chip, slider, segmented button, text fields, Wear's
`SwitchButton` / `CheckboxButton` — own it and mutate it, unconditionally.

Everything else takes the **click tally** as its default: `counted` /
`wearCounted` / `countedRemote` append `(n)` to the label, `Filled` →
`Filled (1)`. The tally is what keeps the baked capture stable without a lane
check: at `n == 0` it renders the bare label, and a static render never clicks,
so the published PNG is the `n == 0` frame by construction. Prefer it over a
bespoke affordance — it reads the same across all three sheets, and it composes
over a label that is itself bound (remote-m3's named-value button counts on top
of its override rather than replacing it).

Three kinds of exception, all deliberate:

- **Disabled** stickers stay inert — unresponsiveness is the state they document.
- The **icon buttons** carry no label at all. They read as a favourite toggle
  instead: Wear tints the glyph, remote-m3 tweens the container colour.
- `Card/Slots` stays inert on both lanes because it is a slot **host**: the
  structured-screen builder drops real components into its regions, and a
  card-wide click target over them would swallow the taps meant for those
  children — making the filled card less interactive, not more.

`remote-m3` gets there differently, because a `RemoteDocument` is replayed by a
player rather than recomposed. `hostAction(...)` — what every button on that
sheet used to carry — posts a payload *out* of the document and changes nothing
inside it, so the player had nothing to repaint. `countedRemote` instead pairs a
`rememberMutableRemoteInt` with a `valueChange` action and a label expression
conditional on that counter, so the click is resolved **inside** the document,
with no host round-trip. `hostAction` remains the right tool when a component
genuinely means "tell the host" rather than "change me", and stays in the file
documented as such — but nothing in the catalog uses it any more.

Guarded by `CatalogInteractivityTest` in the shared M3 module (desktop
`runComposeUiTest`) and the Wear module (Robolectric + `createComposeRule`).
Each now asserts the property that replaced the lane split: a sticker composes
the **same** control under either `LocalInspectionMode` value, presents the same
initial frame in both, and still responds to input — so a regression that
reintroduces an inspection-mode branch fails the test rather than silently
publishing a look-alike. `InteractiveActionCaptureTest` covers the remote sheet,
reading the encoded `.rc` sidecar because the counter branch is invisible in a
static raster by construction.

## Wireframes

Each component ships an **editable SVG wireframe** (`wireframes/<slug>.svg`,
linked from `index.html`) so a developer can adopt the structure in a vector
tool instead of tracing a screenshot. It is built from the **layout-inspector
tree** (`previews/<id>.layout.json`, carried by `bundle pack --with-semantics`):
a walk of every `LayoutNode`, so it captures the slot containers and each node's
resolved design tokens — background / border colour, per-corner radius, padding —
not just the a11y controls. Where a render carried no tree, the driver falls back
to the older a11y-greenline wireframe (touch-target rects only).

The difference is the slots. For an M3 `SegmentedButton` the a11y wireframe (#2)
can only draw the two radio touch targets; the layout wireframe (#3) draws the
real pill shape, the selected-segment fill, and labels each region with its
resolved token:

![Rendered preview vs semantics wireframe vs layout-inspector wireframe, for
SegmentedButton and AssistChip](layout-wireframe-evidence.png)

(That evidence capture predates the feature-scoping pass below — `SegmentedButton`
and `AssistChip` are no longer in the `compose-m3` inventory. It is kept because
what it illustrates is the wireframe *tiers*, not those two components.)

## Scaffold templates

Beyond the per-component stickers, each catalog ships a **Scaffold templates**
group: full-screen, pre-built screen skeletons an app copies whole, captured as
a real screenshot (PNG, plus the layered `compose/figma-svg` vector). They sit on
their own full-screen frame rather than the centred component sticker:

- **Compose M3** — `FullScreenM3` places a template on a phone with
  `showSystemUi = true`, so the renderer's `SystemBarsFrame` paints the OS status
  bar (clock, battery) and gesture-pill nav around it; the wrapper reserves
  `SYSTEM_BAR_INSET` top/bottom so the app's own chrome clears that overlay. The
  `Template/AppScaffold` template is a `TopAppBar` + list + FAB — the canonical
  "full screen layout with a status bar", rendered light + dark.
- **Wear M3** — `WearScaffoldTemplate` (an alias of `FullScreenWear`) supplies the
  dark theme *and* the `AppScaffold`, including the curved `TimeText` status strip
  frozen at `10:10` for deterministic renders. A template composes its own
  `ScreenScaffold` under it and must **not** add another `AppScaffold` — nesting a
  second one would draw a second status strip. Every full-screen Wear capture
  carries the strip, templates and stickers alike: a Wear screen without its clock
  isn't the screen an app copies, since the strip reserves the curved top margin
  the content lays out around. (`ScreenScaffold` still hides the strip once a list
  is scrolled away from the top, so a `@ScrollingPreview(END)` capture legitimately
  shows no clock.) Two template variants cover the status-strip archetypes:
  `Template/TimeText` (base list screen) and `Template/PageIndicator` (horizontal
  pager + `HorizontalPageIndicator`), each captured at every round breakpoint. A
  third, `Template/EdgeButton`, was dropped in the feature-scoping pass below — the
  `EdgeButton` sticker already carries the same `@ScrollingPreview(END)` ×
  breakpoint capture.

## What belongs in an in-repo catalog

Two of the catalogs above — `design-catalog-m3` (`compose-m3`) and
`design-catalog-wear-m3` (`wear-m3`) — are **compose-ai-tools' own harness**, not
design-system references. The reference catalogs live in their own repos:
[`m3-catalog`](https://github.com/yschimke/m3-catalog) is the exhaustive Material 3
one, and `wear-m3-catalog` will be the Wear one. Both harness catalogs are
`listed: false` on preview.coo.ee for that reason (see
[`deploy/preview.coo.ee/catalogs.json`](../../deploy/preview.coo.ee/catalogs.json)) —
still reachable at `/compose-m3/` and `/wear-m3/` as a live smoke target, off the
front-page index.

So the inventory bar for these two is **exhaustive by feature, not by component**:

- Every capability the preview pipeline offers gets **one or two carriers** — slots,
  each `previewOverride*` knob *type*, `@FocusedPreview` (focus + press),
  `@InteractionPreview`, `@AnimatedPreview`, `@ScrollingPreview`, `@OverrideVariant`,
  `perBreakpoint` fan-out, the theme-catalog annotations, generic + named font
  resolution, the i18n and a11y `@Preview` axes, full-screen device capture.
- A component that only re-proves a capability another sticker already carries does
  **not** earn a slot. Five button emphasis levels, three plain cards and four
  boolean selection controls each collapse to one.
- New pipeline features should arrive with a carrier here. New *components* should
  not, unless they are the cheapest way to exercise something new.

That standing exception is **discharged.** `samples/design-catalog-remote-m3` used to
declare `compareWith: "wear-m3"` and author a `parallel` into ~19 ids on the in-repo
harness sheet, which pinned by-component redundancy there (`Button/Tonal`,
`IconButton`, `CompactButton`, `AppCard`, `TitleCard`, …) purely so a *published*
page would not silently degrade — a `parallel` naming no sibling still builds, it
just renders an unpaired row behind a `console.warn`. It points at the Wear
**reference** catalog now, and since the move below the two are siblings in one
checkout:

```jsonc
"compareWith": {
  "system": "wear-m3-catalog",
  "spec": "../catalog.spec.json",
  "designTitle": "M3 Wear OS kit"
}
```

Nothing on the `wear-m3` sheet is load-bearing for another catalog's page any more,
so it is free to be scoped by the feature rule above like `compose-m3` — a separate
change, and one that should confirm against a published `matches.html` first.
See [`renders/remote-m3-wear-catalog-repoint/`](../../renders/remote-m3-wear-catalog-repoint/).

### Why the Remote catalog left this repo

The reference-catalog rule says a design system's sheet belongs in its own repo.
`remote-m3` was the standing exception, and it was never a preference — it was a
dependency fact with a **stated trigger**. Both halves of that trigger fired, so the
catalog moved to [yschimke/wear-m3-catalog](https://github.com/yschimke/wear-m3-catalog)
as `:remote-catalog` (#4588). This section is the record of what was true when it left.

**The dependency half.** The sheet depended on four project modules. Three were already
published (`:preview-annotations`, `:data-remotecompose-connector`,
`:wear-preview-runtime`). The fourth, `:third-party-rc-embedded-player`, publishes under
this repo's own group for parity testing and `api`-exposes `androidx.compose.remote:*`,
so a consumer inherits whatever Remote Compose line this build resolves — which was the
disqualifying part while that line was an androidx.dev build id that ages out after a few
weeks. It is not any more: all three remote groups (`compose-remote`,
`wear-compose-remote`, `glance-wear`) resolve from Google Maven on released alpha
coordinates, including `androidx.compose.remote.foundation:foundation`, the
`remote-material3` dependency that used to exist only on androidx-main. The snapshot
repository is still declared in `settings.gradle.kts`, but only under
`-Pcomposeai.remoteCompose=snapshot`; nothing resolves from it by default.

**The pipeline half.** `compareWith` used to be a bare slug and could only ever name a
sibling *module of this project*: the driver read the sibling's spec from
`samples/design-catalog-<slug>/catalog.spec.json` in the same checkout and baked its
thumbnails out of *this* repository's `design-artifacts/<slug>` branch. Both assumptions
are wrong for a sibling in another repo, and they failed differently — the spec read
*threw*, so the catch skipped the compare page wholesale behind a one-line warning, while
the URLs would have baked under the wrong owner and 404'd only after a publish. The
object form fixed both, taking either a `repo` (bake from that repository's delivery
branch) or a `spec` (an in-checkout sibling that doesn't follow the
`../design-catalog-<slug>/` convention). A bare string still means what it always did,
and the sibling's title falls back to its published `catalog.json` when there is no spec
to read locally, so a cross-repo pairing degrades to a titled page rather than to no page.

**Why `wear-m3-catalog` and not a third repo.** The comparison wants three columns — the
kit, the Wear Compose rendition, the Remote one — and two of them already lived there.
Co-locating collapses `compareWith` to a relative spec path, so a kit re-point is one PR
instead of two repos in lockstep. A third repo would have re-created that repo's Figma,
parity and delivery workflows in order to preserve exactly the cross-repo seam the move
removes.

**What did not move, and what it costs us.** The player, the vendored embedded player,
`rc-compare`, the CMP/Wasm lane and the connector all stay here; only the sticker sheet
and its publish lane left. Two consequences are worth keeping in view:

- The **CMP/Wasm parity corpus** (`ci.yml`'s `rc-cmp-wasm-parity`, the PR-blocking player
  gate) is the published `design-artifacts/remote-m3` bundle, so it is now fetched from
  wear-m3-catalog. A catalog edit over there re-renders the corpus without this repo's CI
  seeing the diff — a sudden shift in those numbers is worth checking against that repo's
  history before blaming the player.
- The receiving repo depends on the **vendored** embedded player rather than upstream's
  published `remote-player-compose`, because `RemoteComposeIrReplay`'s gate resolves the
  entry-point *method* and the signature it compiled against names
  `ee.schimke.composeai.rcembedded.player.RcImageLoader`. Substituting upstream's artifact
  makes the gate return false and the lane fall back to the View player, silently. Teaching
  the connector a second signature is this repo's change to make, and it is what would let
  a consumer take the player from Google Maven like any other dependency.

### The design column, and why a comparison wants three

Two implementation columns tell a reader that two components differ. They cannot say
*which one is wrong* — that needs the thing both are reproducing. So when either delivery
branch publishes a `references/index.json` (`compose-preview-references/v1`, see
[`design-references.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/design-references.mjs)), the
compare page grows a leading **design** column: the kit artwork itself, joined onto
`componentId` through `source.attributes.componentId`, baked to a raw URL the same way
the sibling renders are.

Only `tier: "primary"` records are eligible. A component's secondaries document one cell
of its variant matrix — a disabled state, a size — and one of those standing in for the
default in a single-thumbnail column would look entirely correct while being the wrong
picture. Sibling references are preferred over local ones, because in the pairing this
exists for the kit mapping lives on the catalog that reproduces a published kit; a port
that has mapped the kit itself still contributes where the origin has not. Rows where
neither side is mapped read "no kit reference" — an inert cell, never a spinner and never
a borrowed picture.

One staleness to know about: `emit-design-references.mjs` runs *after* the generator, so
both `references/index.json` documents are read from their branches rather than from this
run's output. A brand-new reference is therefore one publish behind — the same lag the
sibling manifest already carries, and for the same reason. The baked URLs point at each
branch's tip, so the pixels stay current either way.

The header deliberately reads "A ↔ B, both against the kit" rather than a
kit → origin → port chain. Which implementation is the origin is not something this page
can know — a `parallel` is a correspondence, not a derivation — and the columns run
this-system-first regardless, so a chain in the header would contradict the table under it.

## Authoring & validating the spec

`catalog.spec.json` is hand-authored, and each component's `preview` must equal
an **exact `@Preview` function name** in the module — a mistyped or renamed name
renders nothing and only surfaces as a late "missing" entry at the end of the
(long) render. Two build-free helpers in the export driver (`@design-parity/export-driver`) close that
gap by scanning the module's Kotlin source directly (no Gradle build, no render).
`<version>` is the export driver your render runs, so a local check applies the same rules. For this
repository's own catalogs that is the version [`.github/design-artifacts-driver/package.json`](../../.github/design-artifacts-driver/package.json)
names on `main`. A repository calling the reusable workflow runs the one that file names at the release
[`.github/design-artifacts-driver-pin.txt`](../../.github/design-artifacts-driver-pin.txt) pins; a release from before that file
existed runs its own `scripts/design-artifacts/` copy instead.

- **Scaffold a starting spec** from the `@Preview` functions a module declares —
  one flat `Components` group, every discovered preview a component to caption and
  regroup:

  ```sh
  npx -p @design-parity/export-driver@<version> design-artifacts init-catalog-spec \
    --module :app --system meshcore-mobile --title "MeshCore Mobile" \
    --out catalog.spec.json
  ```

- **Validate an existing spec** — resolves every `preview` (component and variant)
  against the discovered functions, suggests a fix for near-miss typos, flags
  structural problems (duplicate `componentId`, folded previews, malformed
  variants), and lists `@Preview`s not yet in the catalog. Exits non-zero on
  errors, so it runs as a pre-flight in `design-artifacts.yml` before the render:

  ```sh
  npx -p @design-parity/export-driver@<version> design-artifacts validate-catalog-spec --spec catalog.spec.json
  ```

  The module is taken from the spec's `module` field; override with `--module-dir`
  / `--src`, and pass `--preview-annotation <Name>` for a multipreview annotation
  imported from another module. Discovery recognises `@Preview` and any
  `annotation class` meta-annotated with it (`@CatalogModes`, `@CatalogTemplate`,
  …). The authoritative check remains the render + completeness gate; this is the
  fast local/CI pre-flight.

  It also rejects a `preview` that resolves to a **PNG-less** function — one whose
  only capture is an animated GIF or a scroll data product (`@AnimatedPreview`, a
  multi-step `@FocusedPreview(gif = true)`, or `@ScrollingPreview` with only
  `ScrollMode.LONG` / `ScrollMode.GIF`). Those render fine, but the export
  represents every catalog
  entry as a static sticker: `candidatePreviewBundle()` drops anything without
  `previews/<id>.png` from the candidate join, and the completeness gate then
  reports the component missing. Catalogue a static `@Preview` sibling instead and
  let the GIF travel in the bundle as its own artifact. `init-catalog-spec` skips
  these functions when scaffolding, and the validator's discovery line names them
  so you know why they're absent. When there is no static sibling to point at, the
  entry can instead declare `"capture": "none"` — see below.

- **Preflight against a preview-id manifest** — the manifest-side half of the same
  idea, and the one that needs no source access at all. It reads a list of preview
  **ids** (a module's `build/compose-previews/previews.json`, `compose-preview list
  --json`, or a copy kept from the last good run) and reports, without rendering:

  ```sh
  npx -p @design-parity/export-driver@<version> design-artifacts spec-preflight \
    --spec catalog.spec.json --previews previews.json \
    --exclude-preview-id 'activity__*,Home_ja'
  ```

  - a spec `preview` (component or variant) that no manifest id's function answers to;
  - each exclusion pattern with its match count, flagging any at **0** — the
    underscores-vs-spaces mistake, where `@Preview(name = "Font scale 1.5x")` mints an
    id carrying spaces and an underscored pattern silently excludes nothing;
  - a claimed function whose *every* id is excluded, which can only publish as a
    missing sticker;
  - ids that survive exclusion and would **collide on output axes** — the three-arm
    locale fan-out whose catalog declares no locale axis, where excluding one arm
    leaves the other two fighting over one sticker path. `foldVariants` throws on this
    at the very end of a render; here it is a report, and it names every colliding pair
    rather than the first;
  - as information, the surviving ids no spec component claims.

  Exits non-zero on findings (`--warn-only` to report without failing, `--json` for the
  machine-readable form). The manifest for a given import changes rarely while the spec
  and its exclusions change constantly, so checking the fast-moving half against a
  cached snapshot of the slow-moving one is where the time is: each of these otherwise
  costs a full 20–40 minute render to discover. `design-artifacts-reusable.yml` runs it
  before the render wherever discovery has already produced a manifest, as an advisory
  step — the output-axis report models what the join *would* produce from manifest
  params, so an axis it cannot see (one derived from pixels, or from an annotation the
  manifest does not carry) must not be able to fail a spec that renders fine. The
  render's own guards remain the gate.

The spec shape is described by
[`scripts/design-artifacts/catalog.spec.schema.json`](../../scripts/design-artifacts/catalog.spec.schema.json)
(referenced via `$schema` in each sample spec for editor validation).

### Seed-kit handles: `reference` (one variant) and `referenceSet` (the family)

`reference` names the **single** kit node this sticker corresponds to — the frame a
[design-parity](https://github.com/yschimke/design-parity) run diffs the render
against. It has to be one variant: point it at a Figma component *set* and the
comparison is against a grid of every variant at once, which says nothing.

`referenceSet` names the **family** that variant belongs to (the component set), and
exists for the opposite direction — matching a whole *screen* back to code. An
instance placed on a screen reports its own variant and its set, and a screen almost
never uses the exact variant a catalog chose to picture, so matching on `reference`
alone misses. Measured on the Material 3 kit: per-variant handles alone linked 3 of 11
instances on a real screen; the misses were a list item and a carousel whose screens
used *sibling* variants of components the catalog already maps.

```kotlin
@CatalogComponent(
  id = "Lists/ListItem",
  reference = "figma:AbCdEf/51964:64241",     // the one variant this sticker renders
  referenceSet = "figma:AbCdEf/51964:63037",  // the family every sibling variant shares
)
```

Two fields rather than one because the two readers want incompatible things: a parity
diff needs the narrowest renderable node, screen matching needs the widest. Both travel
onto `previews.json` as `catalog.reference` / `catalog.referenceSet` and out to the
exported inventory, and both have a same-named spec field that overrides the annotation.
`referenceSet` is optional — omit it and everything behaves exactly as before.

These handles are what [`@yschimke/compose-design-map`](../../design-map) projects into a
`design-map.json` — so the correspondence file design-parity reads is *derived from the
annotations* rather than hand-maintained beside them. Variant renders come out as unresolved
declarations in a sidecar, because translating a knob (`size=l`) to a kit node (`Size=Large`)
needs that kit's published vocabulary, which lives on the design-parity side. See
[`design-map/README.md`](../../design-map/README.md).

It ships as an npm package (`npx --yes @yschimke/compose-design-map`) rather than a script
in this repo, because the consumer is a catalog repo whose `design-map.json` is committed
and CI-checked: with no version to pin, a change here turns that repo red for a change
nobody there made.

#### Two catalogs in one repo: `design-map-command`

The path is fixed at `<repoRoot>/design-map.json` — design-parity's action reads exactly
that, and `design-artifacts-reusable.yml` follows it. One catalog per repo is fine. Two are
not: `wear-m3-catalog` publishes `wear-m3-catalog` from `:catalog` and `remote-m3` from
`:remote-catalog` out of one checkout, so whichever system does not own the committed map is
scored against the other one's. It publishes as `coverage.percent: 0` with every gap a
`dangling-mapping` naming a preview from the other module — which reads like a catalog that
maps nothing rather than one compared against the wrong file.

The escape the fixed path leaves is that each system is a separate job with its own
workspace, so it can regenerate the map before anything reads it. Pass the command that does:

```yaml
  wear:
    uses: yschimke/compose-ai-tools/.github/workflows/design-artifacts-reusable.yml@main
    with:
      system: wear-m3-catalog
      spec: catalog.spec.json
      module: ':catalog'
      design-map-command: >
        ./gradlew :catalog:composePreviewDiscover &&
        scripts/design-map.sh

  remote:
    uses: yschimke/compose-ai-tools/.github/workflows/design-artifacts-reusable.yml@main
    with:
      system: remote-m3
      spec: remote-catalog/catalog.spec.json
      module: ':remote-catalog'
      design-map-command: >
        ./gradlew :remote-catalog:composePreviewDiscover &&
        scripts/design-map.sh remote-catalog
```

Same input name and meaning as design-parity's reusable workflow, which has taken it since
that repo grew its second sheet — so the hourly parity comparison was already correct while
the published artifacts were not. It runs at the repo root, before the design-reference and
parity-emitter steps, and fails the run if it leaves no map there. Omit it and the committed
map is used unchanged, which is what every single-catalog repo wants.

### Breakpoints and multipreviews: `select`, not a split `@Preview`

A multipreview annotation (`@WearPreviewDevices`, a local `@CatalogWearBreakpoints`)
renders one function at several device sizes. The candidate join keys on **function
name**, so all of those renders fold into one spec entry carrying one image per size,
tagged from the spec's `breakpoints`:

```jsonc
"breakpoints": [
  { "size": "smallRound", "device": "id:wearos_small_round", "widthDp": 192 },
  { "size": "largeRound", "device": "id:wearos_large_round", "widthDp": 227 }
]
```

Declare each breakpoint by `device` (the `@Preview(device = …)` id, matched first) as
well as by `widthDp` (the fallback, and what the live-preview bridge scores a
candidate annotation against). The device is the expansion's own identity; a width is
a fingerprint two devices can share, and a device no breakpoint names keeps the
generic Material width class — which makes two distinct renders indistinguishable on
one axis. The export warns when it sees one. A Wear catalog that declares no
`breakpoints` inherits the standard round table (`smallRound` / `largeRound` /
`xlRound` / `smallSquare`, by device id and width).

A folded component is **one card** wherever it is browsed. The published `catalog.json`
carries one image per size, each tagged with the `size` it rendered at, and the serve
host folds the non-primary ones onto that component's single card — the same treatment a
non-default `state` or props variant gets — with every other breakpoint one hop away in
the viewer's component subtree. The card is drawn at the component's **first declared**
breakpoint, which is also the size a design catalog's references are mapped against.
*Wherever* is literal: the landing grid, the viewer's **Components** drawer, and the
front door's component palette all fold the same three axes, so a component is named once
in each of them rather than once per screen size in one list and once overall in another.

That fold is what the `size` tag buys, and it is worth stating because its absence was
visible: before the host read the tag, wear-m3-catalog's five kit sizes published five
identically-named cards for every full-screen component — 14 components as 70 rows
([wear-m3-catalog#41](https://github.com/yschimke/wear-m3-catalog/issues/41)). A catalog
published before the export recorded `size` still shows a card per render, because
folding on the id alone would leave those renders with no switcher to be reached from;
re-exporting it is what collapses them.

Folding every size onto one entry is right when the entry means "this component, at
every breakpoint we document". When a catalog wants a **card per breakpoint** — its
own id and caption, listed side by side in the grid — use `select` rather than splitting
the `@Preview` function in the module:

```jsonc
{ "componentId": "Home/SmallRound", "preview": "HomeListViewPreview",
  "select": { "size": "smallRound" }, "caption": "Home — small round." },
{ "componentId": "Home/LargeRound", "preview": "HomeListViewPreview",
  "select": { "size": "largeRound" }, "caption": "Home — large round." }
```

Two entries may share one `preview` as long as each selects a different value; the
validator's "these fold into one sticker" warning stands down for that case, and
fires as before when one of the references selects nothing (it would fold in the
renders its sibling selected). A variant may `select` too, and a selection counts as
its distinguishing axis. A selection that matches no render is reported as a missing
render naming what the function *did* produce, so a typo — or an undeclared
breakpoint — reads as itself rather than as a broken `preview`.

Splitting the Kotlin instead costs more than the boilerplate: two `@Preview`
functions delegating to a shared private composable replace *one* multipreview, so
the annotation's other axes go with it (`@WearPreviewFontScales`, whose non-default
scales the export promotes to a `props.fontScale` switcher, is the usual casualty).

#### The annotation form: `@CatalogComponent(perBreakpoint = true)`

An annotation-led inventory says the same thing next to the `@Preview`, so a catalog
that keeps its inventory in code doesn't have to reintroduce `groups` to get a card
per breakpoint:

```kotlin
@CatalogComponent(id = "EdgeButton", perBreakpoint = true)
@CatalogWearBreakpoints @Composable fun EdgeButtonSticker() = FullScreenWear { … }
```

That yields `EdgeButton/smallRound`, `EdgeButton/largeRound`, … — one per breakpoint
**the function actually rendered at**, each carrying the `select` the export already
understands, so one annotation produces exactly what the hand-written spec entries
would.

It's a flag, not a list of breakpoint names, because the multipreview annotation on the
line below already decides which devices this function renders at. Naming them again in
`@CatalogComponent` would be a second source of truth that can drift from the first —
`sizes = ["smallRound", "largeRound"]` above a `@CatalogWearBreakpoints` that renders
three. So the names come from the renders instead: each `@Preview`'s `device` / width,
resolved through the same matcher that tags the baked stickers. Nothing to keep in sync,
nothing to misspell, and adding a device to the multipreview adds its card for free.

The rules:

- **Flag unset** (the default) is the pre-existing behaviour: every render folds onto
  one component. Every existing annotation catalog stays on this path.
- **One breakpoint rendered** → one card keeping the plain `id`; suffixing there would
  move a published sticker's URL to say what the id already says.
- **Several** → `<id>/<size>` each, in the order `breakpoints` declares (not bundle
  order), so the cards read small→large.
- **None resolved** — an undeclared device, or a catalog with no `breakpoints` table —
  keeps the component whole and the export warns, naming it. The undeclared-device
  warning above usually names the culprit on the same run.
- `@CatalogVariant(of = …)` still names the parent as the annotation spells it, so a
  variant on a fanned-out component attaches to its first breakpoint; name a suffixed id
  explicitly to target one.
- A spec entry still overrides the annotation, `select` included — which is also how you
  document a *subset* of the breakpoints a function renders.

Because the ids depend on what rendered, the build-free pre-flight can't predict them:
it resolves a `display.hero` of `<id>/<breakpoint>` on its parent id, and the exact
check runs at export time against the merged inventory, where every id is known.

Adopting `perBreakpoint` on an already-published catalog **moves those components'
sticker URLs**, since the id is part of the path. It's opt-in for that reason: the
preview server already disambiguates a *colliding* card label on its own
(`Edgebutton · Small Round`), so the fan-out is for when you want authored ids and
captions per breakpoint, not merely readable labels.

#### Naming what a folded breakpoint means to the kit (`breakpointKit`)

`perBreakpoint` splits the fan-out into a card per size. The default folds it: every
render sits on one component, and each non-base size is published as a cell seeded
with the width it was drawn at — `breakpoint=225`.

That seed is a fact about the Compose render, not a value any kit vocabulary contains,
so the cell resolves against nothing. For most kits that is the right answer: they draw
every screen cell at one size and have no size axis at all, and reporting those captures
as renders with no kit counterpart is honest. Where a kit *does* publish screen size as a
variant property, the component says which one:

```kotlin
@CatalogComponent(id = "Picker", breakpointKit = ["225=Larger Screen (BP)=Yes"])
```

The 225dp cell then carries `kitAxis`/`kitValue` alongside its width and pairs with the
kit node the picture was always there for. It sits on the component rather than in a
projector flag because it is a property of one component's kit set, not of the catalog —
and on the *component* rather than the cell because a breakpoint capture is the one kind
of cell that cannot carry `@OverrideVariant(kitAxis = …)`: it is not an annotation at
all, just the same composable drawn wider by a multipreview.

One declaration serves every size, so an entry naming a width this capture is not is the
ordinary case and is silent. A **malformed** entry falls back to the bare seed — the same
bytes as declaring nothing — and is reported as `diagnostics.invalidBreakpointKit`, since
otherwise a typo has no symptom beyond a kit cell that never pairs. The base breakpoint
still carries the component's matrix, and an `@OverrideVariant` cell of a non-base
breakpoint stays skipped: the product of two axes would multiply the sheet by every size.

Details of the projection, including how the seeds reach a resolver:
[`design-map/README.md`](../../design-map/README.md).

### The render timeout scales with the sheet, not the job

`bundle pack`'s own `--timeout` is separate from the job's `timeout-minutes`, and it is the one a
growing catalog hits first: a sheet can sit comfortably inside a 90-minute job and still be killed
by the inner render timeout, which surfaces as a bare `Build timed out after 600s` long before the
publish step it never reached. The reusable workflow exposes it as `render-timeout` (seconds,
default 600) for exactly that reason.

It scales with the number of previews, so a catalog that fans one component out over a variant
matrix outgrows the default well before it outgrows the job — `m3-catalog` crossed it going from 193
previews to 287, which is one component family gaining its size and shape axes. Raise the input
rather than thinning coverage; the other levers are the render priority below (which trades baked
pixels for a live path) and `render-shards` (which divides the work across jobs).

### Sharding the render across parallel jobs (`render-shards`)

Raising `render-timeout` buys one more step and then stops. The render cost is close to linear, and
the coefficients were re-measured on CI after [#3548](https://github.com/yschimke/compose-ai-tools/pull/3548)
made captures draw on a warm renderer instead of forking a JVM per preview (issue #3559). Both rows
below are the same `m3-catalog` render step on `ubuntu-latest`, decomposed from the task timings the
step prints:

| | fixed (configure + compile + discover + pack) | `composePreviewRender` | semantics capture | full sheet |
| --- | --- | --- | --- | --- |
| before #3548 (1095 previews) | 104 s | 2.38 s/preview | 0.17 s/preview | 2893 s |
| after #3548 (1147 previews) | 100 s | 0.202 s/preview | 0.185 s/preview | 543 s |

```
render_seconds ≈ 100 + 0.39s × previews      (was ≈ 104 + 2.55s × previews)
```

Two things to read off that. The **fixed term did not move, and was never 3.7 min** — the older
figure in this document conflated the whole render step with its prologue. And the surviving
marginal cost is now roughly half semantics capture, which is daemon-driven and was never part of
what #3548 addressed; there is no second 6x waiting in the render.

`render-shards: N` splits the primary render across N jobs:

```
        ┌── shard 1: bundle pack, partition 1 ──┐
 matrix ┼── shard 2: bundle pack, partition 2 ──┼── merge ── generate ── publish
        └── shard N: …                          ┘
```

**Only the marginal 0.39 s divides**, and a shard's own fixed cost is ~150 s — job prefix ~25 s, its
own `compose-preview list --json` discovery ~87 s (measured), the render step's Gradle prologue
~20 s, upload and font-cache tail ~15 s — plus a ~85 s merge/generate/publish job. So
`T ≈ 150 + 0.39 × previews/N + 85`, in minutes:

| Previews | N=1 | N=2 | N=4 | N=6 | N=8 |
| --- | --- | --- | --- | --- | --- |
| 1147 (m3-catalog today) | **9.1** | 7.6 | 5.8 | 5.2 | 4.9 |
| 2500 | 17.9 | 12.1 | 8.0 | 6.6 | 6.0 |
| 5000 | 34.2 | 20.2 | 12.0 | 9.3 | 8.0 |

**At today's size the answer is 1.** Sharding 1147 previews four ways buys ~3 min of wall clock for
three extra runners and ~8 extra runner-minutes, while the serial render sits at under a quarter of
its `render-timeout` — that is not a trade worth making, and it is the *opposite* of what the
superseded model said (it recommended 4–6). Cheaper marginal work against an unchanged fixed cost
moves the optimum down, not up. Sharding starts paying again around 3000 previews and becomes
necessary near 6000, where a serial render meets a 2400 s `render-timeout`; the machinery stays
wired and tested for that, because the pressure returns with the sheet.

One caveat on the table: the ~85 s merge tail was measured on a run whose shards uploaded only a
fraction of their renders (the pre-anchoring bug in
[#3570](https://github.com/yschimke/compose-ai-tools/pull/3570)), so downloading and merging N full
shard bundles will cost somewhat more. It makes sharding look slightly better than it is, which does
not change the conclusion at 1147 previews.

**How a shard renders only its share.** `bundle pack --exclude-preview-id` leaves the excluded
previews *listed in the bundle*, just without a baked PNG — the same mechanism render-priority
deferral relies on. So each shard emits a structurally identical bundle (same `previews.json`, same
manifest, same re-render classpath) differing only in which `previews/<id>.*` slots are filled.

**How they come back together.** `compose-preview bundle merge <base> <shard>… -o <out>` unions the
per-preview artifacts: the raster, its `.semantics.json` / `.layout.json` / `.fonts.json` /
`.figma.svg` / `.catalog.json` sidecars, the nested `figma-raster/` crops, `ir/<id>.rc` and
`extensions/<id>.json`. Everything else — manifests, cover, `classes/app.jar`, `libs/`, `android/` —
is inherited from the base shard, which is why **`publish-live-bundle` needs no designated shard**:
every shard packs the same module at the same commit, so the classpath is identical in all of them.

`bundle repack` is the wrong tool here and it is worth saying why, because it looks right: repack
swaps re-renders into slots the target *already has*, and only handles `previews/<id>.png` +
`previews/<id>.figma.svg`. Against a shard base every other shard's previews would report "no
matching baked slot" and be skipped, and any that did land would arrive without their semantics
sidecar — which the completeness gate fails.

**Partitioning.** Each shard derives its own partition from its own `compose-preview list --json`,
so there is no serial discover-then-fan-out prefix (that prefix would cost the same full compile
each shard pays anyway). It is deterministic — sort the discovered ids, then round-robin — and
[`shard-preview-ids.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/shard-preview-ids.mjs) owns the three
decisions:

- **by preview id, never by function name** — one function expands to a 30-cell matrix while its
  neighbour expands to two, and the slowest shard sets the wall clock;
- **round-robin over the sorted list, not contiguous blocks** — ids sort by group, so blocks would
  cluster the template-heavy groups into one shard;
- **whatever the render will not produce is removed before partitioning, then re-applied in every
  shard** — the ids `modePriority` defers, and the ids the pre-flight's positive function-name filter
  drops (an entry-level `priority: "deferred"`). Both are exclusions, so the naive union would let
  them compete with the partition for slots; worse, a shard whose whole share happened to be
  filtered-out ids would report work to do and then exclude every id the name filter kept, and
  `composePreviewRender` refuses a selection that renders nothing. The levers compose — reach for
  deferral first, since it makes the work smaller, and let sharding divide what remains.

Because the shards each plan independently, the merge step cross-checks their uploaded plans
(`shard-preview-ids.mjs --verify`) before unioning: same discovered **set** (compared by digest, not
by count — two runners that saw `["a"]` and `["b"]` are disjoint with a union of the right size),
pairwise disjoint, and a complete cover. A disagreement would otherwise surface as a
completeness-gate failure naming a component, with nothing pointing at the shards.

**Then the merged bundle is checked back against those plans**
([`verify-shard-renders.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/verify-shard-renders.mjs)), because the
plan and the outcome are different questions and only the first one used to be asked. A plan check
confirms the shards *intended* a disjoint cover; it passes whether or not a single preview came
back. m3-catalog run 31217598543 lived precisely in that gap — it partitioned 1095 previews
correctly, printed `6 shard(s) cover 1095 preview(s) exactly once`, and merged 267 of them, because
each shard's exclusion list was unanchored and so also deleted the `_VARIANT_` fan-out of every id it
excluded. **The run was green**, and the loss reached the operator as a downstream warning about
previews with no static PNG — which reads like a list of token sheets, not three quarters of a
render. Anchoring the exclusions fixed the cause; this closes the silence, which is what made it
expensive.

The comparison is "did this preview come back with **any** `previews/<id>.*` artifact", not "did it
come back with a PNG": a PNG check would flag every animated `ScrollMode.GIF` capture, every
`@ColorCatalog` / `@ThemeCatalog` sheet and every `"capture": "none"` entry as a loss. An excluded
preview is skipped in the render *and* the semantics pass, so it comes back with nothing at all —
that asymmetry is what makes the signal precise. Extra ids are not reported: exclusion leaves
previews listed in the bundle, and a shard rendering more than its share costs time, not stickers.
The failure names the shard and its missing ids, so a recurrence points at its own cause.

A render **failure** counts as captured, deliberately. A preview that blew up leaves
`previews/<id>.error.json` and no PNG, and an excluded preview never reaches the renderer, so an
error sidecar can never mask an exclusion loss — only cause a misleading report of one. Render
failures have their own reporting (`render-failures.mjs`, and the completeness gate).

**It disarms itself rather than cry wolf.** "Any artifact" leans on the semantics pass to give a
raster-less preview *something*, and `packSemanticsBlob` is best-effort — a missing
`daemon-launch.json`, a session that will not open, or an empty capture each warn and leave the pack
exiting 0 with no `.semantics.json` anywhere. In that state a legitimately raster-less preview is
indistinguishable from one an exclusion ate, so the check reports the shortfall as a workflow warning
and passes instead of failing the run on a signal it cannot read. A gate that fails for the wrong
reason spends exactly the trust this one exists to rebuild.

The capture is best-effort **per preview** too, and that partial case is handled by declaration
rather than by threshold. Only one class of preview has no render-side artifact to fall back on: a
spec's `"capture": "none"` entries. A `ScrollMode.GIF` capture still leaves its `.gif` and a token
sheet its `.catalog.json` — both written by the render itself, so neither depends on the semantics
pass succeeding. The merge step therefore passes the catalog spec, and the declared no-sticker
previews (`noStickerPreviewNames`) are exempt; the completeness gate exempts the same entries from
its missing-render check, so the two agree about what the declaration buys. Without a readable spec
the check keeps its old, slightly noisier reading rather than failing.

**The CLI has to be new enough.** The merge runs last, after every shard has spent its twenty
minutes, so a CLI predating `bundle merge` would fail the run having burned the whole fan-out — and
that is the *default* configuration's failure mode, since `cli-source: released` +
`cli-version: catalog` pins the CLI to the applied plugin version. So the matrix job probes
`compose-preview bundle help` for the subcommand before anything expensive starts, and fails with
the pin to raise. (The probe is skipped for `cli-source: build`, where the CLI is built from the same
`driver-ref` checkout the merge step builds from.)

Two things it does not shard: the **extra module** (`extra-module`) renders in the generate job as
before — it is a supplement, small by construction — and a `@PreviewParameter` provider's **rows**,
which travel whole with their parent id. The latter is the most likely source of a straggler shard;
bin-packing from recorded per-preview times is worth building only once one shows up.

The cost is the shard bundles moving through the artifact store — a bundle carrying `classes/` +
`libs/` is hundreds of MB, uploaded once and downloaded once per shard. They upload with
`compression-level: 0` (a bundle is already a zip) and `retention-days: 1`.

### A bilingual catalog: the `locales` axis

A project whose previews fan out by **locale** could not be turned into a catalog
at all. `@LocalePreviews` on one function mints `LanguageToggleButtonPreview_en`
and `…_ja`; the spec names the base function, both renders match it, and the
catalog's axes — `variant` / `state` / `theme` / `size` / `props` — had no place
for "this is the Japanese one". The two arms folded onto the same output key and
the build was refused with `duplicate output axes`. Nothing was misconfigured: the
import, the multipreview, the render and the error were all correct, and the model
simply had no room for locale (issue #5059).

Declare the locales the sheet covers and the arms become distinct renders:

```jsonc
"locales": ["en", "ja"]
```

An id whose trailing segment names a declared locale is tagged with a `locale`
**props** axis, so it gets its own sticker (`…__locale-ja.png`), its own manifest
entry, and sits beside its sibling the way a `fontScale` variant does. Matching is
the same as `modes`: case-insensitive, longest-first, and only at a segment
boundary, so `ja` inside `Ninja` is not a locale. An id naming no declared locale
stays untagged and remains the component's primary sticker — the same rule that
keeps an untagged render out of the theme fan-out.

**Why `props.locale` rather than a top-level `locale` field beside `theme` and
`size`.** Locale is already spelled that way here: a spec hand-writes
`{ "state": "rtl", "props": { "locale": "ar-XB" } }`, `bridge-live-preview-ids`
scores `props.locale` when matching a sticker to a live preview, and
`catalogImagePath` gives props their own path segment. Adding a second spelling
would leave two representations of one thing. It would also not survive the trip:
`buildCatalog` lives in the pinned `@design-parity/catalog-export` package and
builds each component from an allow-list of fields it has been taught — which is
exactly how the motion axis went missing once — so a field invented here would be
dropped on the way out.

Locale is **not** wired into `modePriority`: deferring a whole language to the
live server is a separate decision from deferring a palette, and nobody has asked
for it. Declaring `locales` costs nothing for a single-locale catalog, which is
every catalog that does not write the field.

### Render priority: deferring the long tail to the live server

A catalog that publishes with a live path — `publish-live-bundle: true` (the bundle
carries the classpath to re-render any preview on the serve host) or a buildable
`source` (`live-rerender-source`) — doesn't have to bake *every* sticker in CI. A
spec can mark coverage **deferred**: recorded in `catalog.json` as live-only, not
rasterised, and not counted as a missing render or missing-semantics failure.

```jsonc
{
  "componentId": "Buttons/Row button",
  "preview": "RowButtonLightPreview",          // priority: required (default)
  "variants": [
    { "preview": "RowButtonDisabledPreview", "state": "disabled", "priority": "deferred" }
  ]
}
```

and per axis, which is the bigger lever for a catalog whose previews fan out over
several themes:

```jsonc
"modes": ["light", "dark"],
"modePriority": { "light": "required", "*": "deferred" }
```

- `required` (the default, and what every spec that says nothing gets) — rendered,
  joined, and subject to the strict completeness gate exactly as before.
- `deferred` — recorded in `catalog.json` under a top-level `deferred[]` array with
  its `@Preview` name and the daemon `previewIds` its function produces, so a
  `serve --catalogs --allow-render-trusted` host can produce it on request.

Each `deferred[]` record is **addressable**, which is what makes the on-demand path
real rather than declarative:

- `path` — the `images/…` path the sticker *would* have been written to, derived by
  [`catalog-image-path.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/catalog-image-path.mjs).
  The serve routes are `previewIdFor(image.path)`, so recording the path (rather than
  having the server re-derive the exporter's naming) keeps one id namespace and means
  flipping an entry between `required` and `deferred` never moves its URL. The export
  re-derives every *baked* image's path on each run and compares: if the naming ever
  drifts, it says so and publishes the records without a `path` (the server then
  skips them) rather than pointing them at routes no sticker will occupy.
- `previewId` — the one daemon preview that renders it. An entry- or variant-level
  deferral names no axes (nothing rendered, so nothing recorded that its function
  produces a light *and* a dark sticker), so the export expands one spec record into
  one record per `@Preview` annotation, recovering each one's theme/size.

`ServeCatalogStore` reads them back: each record joins the catalog-id → daemon-id
alias and is registered as a **live-only preview** — a card in its proper tab, group
and state switcher, whose every render (not just an override-bearing one) routes to
the daemon, since there is no baked PNG to replay. Live-only previews are registered
**only** where a live lane stood up. A session serving baked PNGs only — no
`liveBundle`, an unverified catalog, `--allow-render-trusted` off — omits them and
records a `deferred-not-served` degradation saying how many are hidden, rather than
listing cards whose every request 404s.

Why not just `--allow-incomplete`: that flag is all-or-nothing, so turning it on to
tolerate a known-absent sticker also lets a genuinely broken *required* render
publish unnoticed. Priority keeps the gate strict over the core inventory while
letting a catalog explicitly opt the long tail out.

What each form actually saves:

- **Per axis** (`modePriority`) — **usable now, and now a build-time win too.** Thins
  what is *published*: the deferred palettes are not written to `images/`, not exported
  as `figma/*.svg`, and not carried into the Figma import. Every component stays in
  `catalog.json`'s `components[]` with its untagged primary sticker, so the served
  catalog browses as before with one fewer baked palette. They are also **not rendered
  and not semantics-captured**: the fan-out lives *inside* one `@Preview` function (a
  multipreview member, or one of several `@Preview` annotations), so naming functions
  can't express it and the skip is per preview **id** — `composePreviewRender
  --exclude-preview-id` / `-PcomposePreview.idExclude`, plus `bundle pack
  --exclude-preview-id`, which forwards the patterns to the render *and* skips the same
  ids in the CLI-driven daemon semantics pass. Ids only exist after discovery, so both
  design-artifacts workflows run `compose-preview list --json` first and derive them with
  [`deferred-preview-ids.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/deferred-preview-ids.mjs);
  that extra Gradle invocation is gated on the spec actually deferring a mode, and its
  compile is shared with the render that follows. Measured against a nine-theme catalog
  this is the bigger lever: deferring every palette beyond the primary drops ~59% of
  renders, versus ~37% for deferring all variants.
- **Per entry** (`priority` on a component or variant) — **usable now**, since
  [#2965](https://github.com/yschimke/compose-ai-tools/issues/2965) gave the deferred
  records a live lane. A wholly-deferred entry has no `images[]` record at all, so it
  reaches a viewer only through that lane: the export writes it to `catalog.json`'s
  top-level `deferred[]` (with the `path` it *would* have baked, so the route id is the
  same either way), and `ServeCatalogStore` decodes those records — aliasing each to its
  daemon `previewId` and registering it with no baked PNG. A session with **no** live
  lane hides them and says why (`deferred-not-served`) rather than showing broken cards.

  It is also the form that saves whole renders, not just published bytes: the pre-flight
  emits the `--preview` patterns for the still-required functions (`--render-filter-out
  <file>`), and both design-artifacts workflows feed them to the render as
  `ORG_GRADLE_PROJECT_composePreview.filter`. A function is only droppable when
  **nothing required points at it** — two entries can name the same `@Preview`. One
  reader — `entryPriority` in
  [`catalog-priority.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/catalog-priority.mjs) — drives
  every consumer (the join, the variant split, the render filter), so the render set and
  the published set can't disagree about which entries are baked.

  **Deferring a component defers its `variants` with it** (`variantPriority`), whatever
  they say — each gets its own `deferred[]` record so it stays live-routable. A variant's
  sticker is normally *folded onto* its component's images, so once the component is
  deferred there is no `components[]` entry left to fold onto: a variant left at the
  `required` default would be rendered and then neither baked nor recorded anywhere. The
  useful direction — a required component with one deferred variant — works as written.

Caveats worth knowing before reaching for it:

- **A live path is required.** Deferring with neither `--publish-live-bundle` nor
  `--source-module` is refused by the driver (and by the pre-flight, when the
  workflow tells it which applies) — otherwise it isn't a cheaper build, it is
  coverage silently missing from the published sheet.
- **Static consumers see less.** `images/`, `figma/*.svg` and the Figma import carry
  only required entries. That's why the default stays `required` and deferral is
  always explicit. A *baked-only* serve session is a static consumer too: it hides
  the deferred previews (and says so — see `deferred-not-served` above), so the
  deferred sheet is only whole on a host with a live lane.
- **The primary sticker is never deferrable by mode.** Only a render that *names* a
  theme is eligible, so every published component keeps baked pixels. A component
  whose every render is mode-deferred is treated as a misconfiguration and fails the
  gate rather than publishing with no pixels. The render-side filter mirrors that: a
  function whose *every* discovered id resolves to a deferred mode keeps all of them
  (and says so in the log), so a bad `modePriority` surfaces as a gate failure rather
  than as a component silently rendered away.
- **A `@PreviewParameter` mode axis is skipped by label, not by id.** When the palettes come
  from a provider rather than a multipreview, discovery emits ONE entry for the parameterized
  function — it reads bytecode and can't instantiate the provider — and the rows only exist
  once the renderer enumerates them. So there is no id to exclude, and the derivation emits
  the deferred **mode names** instead (`--rows-out` → `bundle pack --exclude-preview-row` →
  `-PcomposePreview.rowExclude`), which the renderer matches case-insensitively against the
  label it puts in `<stem>_<label>.png`. The choice is made **per function**: a deferred mode
  becomes a label when some spec-referenced *parameterized* function has no id carrying it, so
  a catalog whose modes are all visible as ids gets no labels at all, while a mixed one still
  gets the label its provider-backed component needs. Because labels are then matched
  module-wide inside the render, an unrelated parameterized preview whose row is labelled like
  a deferred mode loses that row — the completeness gate then fails the publish for that
  component, which is the loud outcome, and the renderer never empties a preview's rows.
- **Both backends now honour every axis.** An Android/Robolectric catalog
  (`design-catalog-wear-m3`, and the `pocket-casts` catalogs whose
  nine palettes come from a provider) renders through a `RobolectricRenderTask` that reads the
  same `composePreview.*` properties and forwards them into the render JVM as
  `composeai.preview.*`, where the shared `PreviewFilter` applies them — the entry filter and
  the id filters per #2977, and the row labels alongside them, since that renderer expands its
  own `@PreviewParameter` rows. So the measured axis saving lands on the backend it was measured
  on.
- **A skipped render is still declared.** Deferred previews stay listed in the bundle's
  `previews.json` — the bundle task carries every selected preview and simply omits the
  PNG for one that didn't render — which is what keeps them addressable on the serve
  host's live lane. `catalog.json`'s `deferred[]` records the mode-deferred coverage from
  that listing, so the declaration doesn't disappear along with the pixels.

## Components with no static sticker (`capture: "none"`)

Not every PNG-less preview announces itself in the source. A composable hosted in
an `AndroidView` (say an HTML-rendering `TextView`) and a horologist
`ScalingLazyColumn` screen are both written as a plain `@Preview` and still land
without a `previews/<id>.png` — so the candidate join drops them and the
completeness gate reports them as **missing renders**, refusing to publish the
whole system. Deleting the entry publishes, but the sticker sheet then silently
under-represents the design system.

Declare the situation instead:

```json
{
  "name": "Screens",
  "section": "Animations",
  "components": [
    {
      "componentId": "Screens/Watch list",
      "preview": "WatchListPreview",
      "capture": "none",
      "caption": "Scrolling watch list (no static frame — ScalingLazyColumn)"
    }
  ]
}
```

`"capture": "none"` (component or variant; absent ⇒ `"static"`) keeps the entry in
the inventory, excludes it from the candidate join like any other PNG-less
preview, and stops it counting as a missing render — the export names it on every
run instead:

```text
[pocketcasts-wear] declared no sticker (capture: "none"), none exported for: Screens/Watch list
```

The value names what the gate checks — this entry exports no sticker — not why.
Only some of these previews are animated (a `ScalingLazyColumn` screen and an
`AndroidView` host are perfectly still), and `"animated"` is deliberately left
unused so a future mode that really does export a GIF can claim it. A mistyped
`capture` is a validation error rather than a silent fall-through to `"static"`,
which would sink the publish on the very entry it was meant to exempt.

Unlike `--allow-incomplete`, this is per-component: every other entry keeps the
strict gate. Use it only where the render genuinely produces no PNG — a spec entry
that *should* have rendered and didn't is exactly what the gate exists to catch.

This is a different axis from **render priority** above, and they answer different
questions. `priority: "deferred"` says *don't bake this one in CI — the live server
can render it on demand*, and needs a live path to be legal. `capture: "none"` says
*nothing can render this to a PNG at all*, live path or not. A deferred entry is
still coverage the sheet can produce; a `"none"` entry is a recorded gap.
Both differ again from `completeness.exemptSemantics` below, which excuses an entry
that *did* produce its sticker and only lacks a semantics tree.

## Renders with no semantics (`completeness.exemptSemantics`)

The completeness gate has two halves: a spec entry that produced no PNG is a
**missing render**, and a rendered entry whose capture carries no semantics tree is
a **semantics-less render**. Either one refuses the publish, because both usually
mean the render broke — no pixels, or pixels with no tokens/contrast/greenlines
behind them.

Repository-wide mode (`modules: all`) turns the second half into a standing false
failure. Discovery sweeps every preview-enabled module's previews into the catalog
as fallback inventory, and that inventory includes the app's **synthetic Activity
renders** — `app/MainActivity`, `wear/WearMainActivity`, … — which legitimately
capture nothing: the app cold-starts under the renderer with no data and no
network, so the frame is near-empty and the semantics pass has nothing to walk.

```text
[meshcore-mobile] no semantics for: app/MainActivity, app/getting-started, wear/WearMainActivity, wear/LicenseActivity
[meshcore-mobile] incomplete render — refusing to publish. Re-run the render, or pass --allow-incomplete to override.
```

Neither older escape hatch reaches it. There is no `components[]` line to withhold
— discovery invented the entry, so nothing in the spec names it — and
`--allow-incomplete` is all-or-nothing, so switching it on to tolerate an Activity
frame also lets a genuinely broken *declared* component publish unnoticed. Declare
the situation instead, on the cover sheet:

```jsonc
{
  "system": "meshcore-mobile",
  "title": "MeshCore",
  "completeness": {
    "$comment": "Synthetic Activity renders: the app cold-starts with no data, so the frame is near-empty.",
    "exemptSemantics": ["*Activity", "app/getting-started"]
  }
}
```

- Matched against the **whole componentId**, exactly as the `no semantics for: …`
  line prints it — so a failing run's output can be pasted straight in, and
  `wear/WearMainActivity` and `mobile/MainActivity` are both addressable.
- `*` is the only metacharacter and stands for **any run of characters, `/`
  included** — so `*Activity` reaches a nested module's
  `feature/home/LicenseActivity` without a second wildcard vocabulary to learn.
  Patterns are anchored at both ends: a bare `Activity` matches only an id named
  exactly that, because on an exclusion axis over-matching silently excuses work
  nobody exempted.
- An exempt entry **stays in `catalog.json` with its pixels** — the sticker is fine
  and worth serving; it is only the semantics half of the gate it is excused from —
  and is counted separately, the way `deferred` records are:

  ```text
  [meshcore-mobile] 4 render(s) exempt from the semantics gate (completeness.exemptSemantics): app/MainActivity, app/getting-started, wear/WearMainActivity, wear/LicenseActivity — kept in catalog.json, not counted against the completeness gate
  ```

- A pattern that matches **nothing** is named on every run, so an exemption left
  behind by a renamed or deleted preview shows up rather than standing by to excuse
  a render it was never written for:

  ```text
  [meshcore-mobile] completeness.exemptSemantics pattern(s) matched no semantics-less render: app/getting-started — every render they name either captured semantics or is no longer in the catalog, so the exemption can be dropped
  ```

Deliberately narrow on two axes. **Semantics only**: a missing render still fails,
since no pixels at all is the failure the gate exists to catch (an entry that
genuinely cannot rasterise declares `capture: "none"` above). And **opt-in per
catalog**: exempting all discovery-supplied fallback inventory by default would be
defensible — a fallback component was never promised by the catalog author — but it
widens the blind spot for every repository-wide catalog at once, silently. A list in
the spec says which ids, where a reviewer sees them.

## Theme specimens (`section: "Themes"` / `@FixedTheme`)

A card whose **subject is a theme** — a colour-role sheet, a typography scale, a
`MeshCore · Light · Orbitron / Space Grotesk / JetBrains Mono` swatch — must not
be re-rendered when a visitor picks a different theme on the browse surface.
Doing so destroys the very thing it documents: the card still says "Light" and
still names Orbitron while drawing dark in the default sans, pixels contradicting
their own label.

`serve` recognises two signals, either of which is enough:

- **`section: "Themes"`** in `catalog.spec.json` — the author's statement of what
  the tab *is*. It exempts every card in that tab at once, which is the right
  granularity for a design system whose Themes tab is nothing but specimens.
  Deliberately keyed on the section rather than a `theme-…` id prefix: the prefix
  is an authoring convention, the section is a declaration.
- **`@FixedTheme`** on the `@Preview` function
  (`ee.schimke.composeai:preview-annotations`) — the per-preview override for a
  specimen with no such tab to speak for it: an ungrouped bundle, a `Foundation`
  section that mixes swatches with components, a plain `compose-preview serve` of
  one module. Discovery matches it by FQN and writes `"fixedTheme": true` into
  `previews.json`; the design-artifacts export lifts it onto the catalog image, so
  the browse surface honours it before any daemon is opened.

Sheets that discovery *synthesises* from `@ThemeCatalog` / `@WearThemeCatalog`
(`themecatalog__<name>`) are theme-fixed by construction — the annotation already
says the sheet's subject is one named theme, so no consumer-side `@FixedTheme` is
needed.

Neither signal disables the theme control: the rest of the catalog still
re-renders, and a specimen simply keeps its baked pixels — the same treatment a
card with no live daemon twin already gets. A catalog made up *only* of specimens
offers no theme chips at all, since there would be nothing for them to redraw.


1. Author a `@Composable` wrapped in the module's sticker theme, annotated with
   `@CatalogModes` (and extra `@Preview`s for states / breakpoints). Full-screen
   templates use the full-screen frame + multipreview instead — `FullScreenM3` +
   `@CatalogTemplate` (M3) or `WearScaffoldTemplate` + `@CatalogWearBreakpoints`
   (Wear).
2. Add it to `catalog.spec.json` under its group with a caption and, if known,
   the seed-kit frame reference.
3. Validate the spec (`npx -p @design-parity/export-driver@<version> design-artifacts validate-catalog-spec
   --spec <spec>`) to confirm the `preview` name resolves before rendering.
4. The next render + export picks it up automatically — no harness change.
