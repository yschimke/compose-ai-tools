# The public preview server

`compose-preview serve` can run as a **public** preview server (the deployment behind
`preview.coo.ee`) with two things to show:

1. **Uploaded bundles** — anyone can `POST /bundles/<name>` a portable bundle (or point at one with
   `?url=`) and get a shareable `?session=<name>` link. The server shows the bundle's **data tiers**
   (baked PNGs, Remote Compose / Protolayout / Lottie IR) for any uploader, and reports a **trust
   verdict** so you can tell a bundle from a producer you trust from an anonymous one.
2. **Shared documents** — with `--accept-docs`, anyone can drop a **generated document** (a Remote
   Compose `.rc`, a Lottie JSON) at `/docs` and get back an **expiring permalink** that plays it in
   the browser. See [Sharing a document](#sharing-a-document---accept-docs).
3. **Uploaded preview images** — with `--accept-images`, an agent that has rendered a
   before/after pair can `POST /images` and get back an embeddable `/i/<id>.png` for its pull-request
   body. Uploading requires a GitHub account with access to the operator's repository — this lane is
   never anonymous, on a public host either. See
   [Uploading a preview image](#uploading-a-preview-image---accept-images).
4. **The design systems we publish** — `--catalogs remote-m3,m3-catalog,…` fetches each
   published `design-artifacts/<system>` catalog and serves it read-only at its canonical path
   `/<system>/` (the legacy `?session=<system>` form still works). Browsing that branch and opening a
   live, customisable render are then two ends of one workflow (the branch's README + `catalog.json`
   carry `livePreview` deep links back here).

   When a server publishes catalogs, its **front door (`/`) is an index of those design systems** —
   one card per listed system carrying a meaningful hero preview, the system's title + library, its
   trust badge, and a link to `/<system>/`. (A plain `serve` with no `--catalogs` still shows the
   served module's own preview grid at `/`.) This replaces showing an arbitrary default module at the
   root — the point of the public server is the catalogs, so the landing leads with them.

   The server keeps privacy-minimal **engagement counts** for catalog/app landing visits and each
   preview viewer. Small view totals appear in the front-door card footer, catalog summary, preview
   cards, and viewer; `/api/previews` exposes the same aggregate `views` fields. No IP address,
   cookie, user agent, or referrer is retained. `--engagement-file <path>` makes the JSON counters
   survive restarts; the prebuilt image defaults this to `/config/engagement.json` on its existing
   `preview_config` volume (`SERVE_ENGAGEMENT_FILE=none` opts out of persistence).

   Two per-system display choices are **systematised** in one place (`ServeWeb.SystemDisplay`), so
   the front door and each catalog grid agree:
   - **Hero** — the card fronts the *most representative* preview: a real `Screens`-section preview
     (an app's actual screen, primary view preferred) when the catalog has one, else a canonical
     component. So Confetti leads with a conference screen while a component library like `compose-m3`
     leads with a button.
   - **Stage** — a **dark-first** system (Wear OS is black-watch-face-first — `wear-m3`,
     `confetti-wear`, …) backs its hero on a dark stage instead of the default white, so a
     light-on-transparent Wear sticker isn't washed out. `SystemDisplay.isDarkFirst` decides, from an
     explicit list plus a Wear/watch id heuristic; extend the list to pin any other dark-first system.

   ![Front-door index — Wear systems (wear-m3, confetti-wear) on dark stages, phone/desktop on white](images/serve-home-index-stage-after.png)

   The front door's imagery is **prebaked**, not rendered per visit. Each card's hero is cropped to
   its component box, downscaled to the card's size (at 2× for retina), and content-hashed **once**
   per catalog — when the catalog host is first seen, not on the request path — then held in memory
   and served from `/hero/<system>/<hash>.png`. That lane deliberately does none of what `/render`
   does: no session lease, no render-slot permit, no disk read, and no chance of waking a suspended
   daemon, so a dozen cards can never queue behind a catalog render. Because the file name *is* the
   content hash, the response is `Cache-Control: public, max-age=31536000, immutable` — a repeat
   visitor paints the whole index from cache with no image requests at all, and a republished catalog
   simply gets new URLs (nothing to invalidate). Serving `/` therefore costs the server the HTML and
   essentially nothing else. A catalog whose hero PNG can't be decoded falls back to the live
   `/render` lane for that one card.

   The front door looks the same; it just stops shipping full-resolution renders to do it. Against
   the live `preview.coo.ee` catalog set, the index's imagery went from **775 kB over 11 render
   requests** to **146 kB of prebaked, permanently cacheable PNGs** — the heaviest card (a JetNews
   phone screenshot) from 267 kB to 29 kB.

   | Before — full renders over `/render`, lazy | After — prebaked heroes over `/hero`, eager |
   | --- | --- |
   | ![Front door served from the /render lane](images/serve-home-index-prebaked-before.png) | ![Front door served from prebaked heroes](images/serve-home-index-prebaked-after.png) |

   A catalog entry may name a **per-system source repo** as `<system>@<owner>/<repo>`, so one server
   can serve systems published to *different* repos — e.g. `compose-m3,wear-m3` from this repo
   alongside `meshcore-mobile@yschimke/meshcore-mobile` from the app's own repo (both listed on the
   front page). `--catalogs-unlisted` serves a system exactly like `--catalogs` but keeps it **off the
   front door** — an unlisted catalog (e.g. `cadence`) is **not** listed on the `/` index and is kept
   off the in-catalog "Design systems" nav row. It's reachable only at `/<system>/` (and `?session=`),
   shareable by direct link, so you can publish a catalog without advertising it on the public landing.
   Every catalog's branch (whatever repo) must be in the `--trust-store` to badge `Trusted(Branch)`;
   otherwise it serves `Unverified` (the data tiers serve either way).

## Top-level sites: one catalog on a hostname of its own

A published catalog can additionally be served on **its own hostname**, where it presents as the
only thing on the server. `m3.preview.coo.ee` serves what `preview.coo.ee/m3-catalog/` serves, and
`wear.preview.coo.ee` serves what `preview.coo.ee/wear-m3-catalog/` serves — the deployment's two
reference design systems, one hostname each:

```
--sites m3.preview.coo.ee=m3-catalog,wear.preview.coo.ee=wear-m3-catalog
```

or, durably, beside the catalog set in `catalogs.json` — the form the deployment uses, and the one
that reaches a running box (`POST /admin/sites` applies each entry on every publish; see
[The admin API](#the-admin-api)):

```json
{
  "catalogs": [
    { "system": "m3-catalog", "repo": "yschimke/m3-catalog" },
    { "system": "wear-m3-catalog", "repo": "yschimke/wear-m3-catalog" }
  ],
  "sites": [
    { "host": "m3.preview.coo.ee", "system": "m3-catalog" },
    { "host": "wear.preview.coo.ee", "system": "wear-m3-catalog" }
  ]
}
```

On that hostname:

- **`/` is the catalog's landing.** Not the front-door index of every system this box publishes —
  a site opening on a list of its neighbours would defeat the point.
- **Links stay inside the domain.** Same-session URLs are built with an empty base path and no
  `?session=`, so a card is `/p/button-filled`, not `/m3-catalog/p/button-filled` and not a link
  back to `preview.coo.ee`. The "← All design systems" back button is gone; there is nowhere on
  this hostname for it to go.
- **`/status` reports on this app only** — its catalog row, its daemons, its startup failures. A
  monitor pointed at the site alerts on the site, and a visitor learns nothing about what else the
  box runs. `/sitemap.xml` is scoped the same way, with the catalog rooted at `/`.
- **The canonical path redirects.** `m3.preview.coo.ee/m3-catalog/p/<id>` → `308` to
  `/p/<id>`, so the two spellings don't compete as duplicate URLs in a crawler's index. `308` and
  not `301` because that prefix also carries POST routes (`/refresh`, `/api/presence`, the
  theme-lease pair) and most clients re-issue a `301` as a GET.
- **A neighbour is not reachable.** `m3.preview.coo.ee/wear-m3/` is a `404`, not a second door onto
  another catalog through the wrong domain — and the host **outranks `?session=`**, so the older
  query spelling can't reach past it either.

**Adding one is a config change, not a box visit.** The hostname goes in the `sites` list above and
reaches the running server through the same additive reconcile the catalogs use; the reverse proxy
derives its own site-address line from that same list, so there is no second place to spell the name
and no `.env` edit. What stays outside the file is DNS (the name must resolve to the box) and a
proxy restart (Caddy reads its config at start, so a site is served by the app immediately and
reachable over TLS after the next `docker compose up -d`). The full runbook is in
[`deploy/image/README.md`](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/README.md#serving-a-catalog-on-its-own-hostname).

**Sign-in works on a site host, given a cookie domain.** `--github-auth-cookie-domain preview.coo.ee`
writes both auth cookies for the parent domain, so **one sign-in covers the parent host and every
site under it** — sign in on `preview.coo.ee` and you are already signed in on `m3.preview.coo.ee`,
and vice versa. It is what makes the round trip close at all when the box pins an OAuth callback
origin (`--github-auth-callback-base-url`, which this deployment sets): the `cp_gh_state` cookie
written on the site host is sent to the pinned origin too, so the CSRF check runs exactly where it
always did, and the session cookie minted there is already valid back on the site. The state carries
the originating host purely so the callback knows where to send the visitor back to — a redirect
target, never a credential, and one checked against the configured site list before it is used.

Without a cookie domain the cookies stay host-only, the sign-in started on a site host cannot come
back to it, and the affordance is **withheld** there rather than advertising a button that 401s — so
live and playground stay snapshot-only. The same applies to a site on a domain the cookie domain
doesn't cover. A box with no pinned callback derives it from the request and never needed any of
this.

**…and the control that starts it is on the site's own header**, because a site host's `/` is a
catalog landing, not the front-door index — there is no page above it to carry a sign-in. Until
this it didn't render one, so the only affordances on a hostname like `wear.preview.coo.ee` were a
press-and-hold on a grid card (which follows the login) and the chip on a preview page: an outside
contributor filing [wear-m3-catalog#68](https://github.com/yschimke/wear-m3-catalog/issues/68) had
to be told to go and sign in on a *different hostname* first. It sits in the same header slot as the
front door's, and it appears on exactly the same terms as everything else on this page — offered
when a sign-in can round-trip and Dev mode is on, withheld when it can't or in Catalog mode, which
drops the live lane (hover-live included) and so has nothing behind a login. A catalog with **no**
gated lane at all — a static bundle, or one whose live breaker has opened, with no playground
compiling against it — withholds it for the same reason: a login that unlocks nothing is worse than
no control. Where the playground is the *only* gated lane, the control says so and names
`--github-auth-repo`, because there repository access genuinely is the bar; the front door and
`/status` keep the Live wording, since they stand above any one catalog and cannot answer for its
lanes:

| Sign-in withheld — no cookie domain, or Catalog mode | Offered — the site can round-trip a login |
| --- | --- |
| ![A top-level site's header with no GitHub control](images/serve-site-header-no-signin.png) | ![The same header carrying "Sign in with GitHub"](images/serve-site-header-signin.png) |

Choose the domain deliberately: every host under it is inside the session's reach, so name the
narrowest one that covers your sites. A public suffix (`co.uk`) or a domain that doesn't cover the
callback host is refused at startup rather than producing cookies the browser silently drops.

The same catalog, served both ways. The visible difference is the header: the canonical path keeps
the "← All design systems" button back to the front door, and the site has no front door to return
to. Both name the catalog in the bar (see below). The rest of the difference is in the hrefs —
`/p/<id>` rather than `/meshcore-mobile/p/<id>`.

| On the canonical path (`preview.coo.ee/meshcore-mobile/`) | As a top-level site (`meshcore.example/`) |
| --- | --- |
| ![Catalog landing served under its canonical path, with the back button to the front door](images/serve-site-canonical-path.png) | ![The same catalog as a top-level site — no back button, links rooted](images/serve-site-top-level.png) |

Both are committed fixtures (`serve-landing-path`, `serve-landing-site`), so the CI visual-diff bot
renders and diffs the site presentation on every subsequent PR.

What it deliberately is **not** is a second server. There is no extra session, daemon, catalog
fetch, hero bake or render behind a site: it is a lookup on the request's `Host` that changes which
session the already-existing root-mounted routes resolve to, and what the pages say about
themselves. Serving a catalog on ten hostnames costs what serving it on one does. A site can only
name a catalog the server already serves — one that names anything else is dropped at startup with a
warning rather than 404ing a whole hostname silently.

Two prerequisites live outside the app's own config. DNS for the name has to point at the box, and
the reverse proxy has to match it and hold a certificate for it: on the `deploy/vps` profile that is
`SITE_DOMAINS`, which lands on the Caddyfile's site-address line beside `{$DOMAIN}` (Caddy preserves
`Host` and sets `X-Forwarded-Host`, both of which the site lookup reads). Keep `SITE_DOMAINS` and
the app's `sites` in step — a name in one and not the other is either a site nothing routes to or a
hostname the app doesn't recognise. Sites are read at startup, so a `catalogs.json` edit needs a
restart; the additive `/admin/catalogs` reconcile doesn't carry them.

## The header bar names the catalog you are in

The site header carries the catalog's name beside the product mark — `◇ compose-preview │
meshcore-mobile` — on every page that belongs to a catalog: its landing, its viewers, the compare
and parity views, its design pages. Pages that belong to no catalog (the front door, a shared
document) keep the bare brand.

It used to say only "compose-preview" everywhere, so the one fact a visitor most needs — *which
design system am I looking at* — lived solely in the page's own `<h1>` and scrolled away with it.
The bar is pinned, so the name stays legible while you are deep in a grid or a viewer, and it tells
two tabs open on two catalogs apart, which the mark alone never could. It is drawn in the catalog's
own primary colour, so a themed system's bar picks up the palette its page already wears.

On a **top-level site** the name is doing double duty: the hostname publishes one design system, so
the bar is that system's masthead rather than a breadcrumb.

## The whole site wears one skin

A [top-level site](#top-level-sites-one-catalog-on-a-hostname-of-its-own) publishes one design
system, so every page on that hostname is that system's page — including the ones that belong to no
catalog on the main host. `/status` and the 404 therefore carry the site catalog's **palette** and
its **theme storage key**, which means:

- the whole hostname is one skin, rather than a themed catalog with unthemed chrome beside it;
- the light/dark choice a visitor makes on the grid follows them to `/status` and back, because
  every page on the host remembers it under the same `cp-theme:<system>` key rather than each
  page keeping its own.

Both are read without resuming a suspended daemon — a 404 must not wake a render process to find
out what colour to be.

## Catalog pages navigate as a tree

A catalog whose components declare a **`section`** (set per group in the catalog spec — `Themes`,
`Components`, `Screens`, `Animations`, …) is served with a **navigation tree** beside its grid: one
row per section, each opening onto that section's named `group`s, which are also the sub-headings
the grid draws over each cluster of cards. Sections, their groups, and the cards within follow the
catalog's **authored order**, so the tree reads Themes → Components → Screens rather than
alphabetically (the served preview list is otherwise id-sorted). Empty sections are omitted and the
set is open-ended — tag a group with any section name to grow a new branch.

A tree rather than a row of tabs, because the structure is two deep: tabs publish only the top level,
so a section's groups exist solely as headings and the only way to learn what a section *contains* is
to open it and scroll. The tree publishes both levels at once, and a group row is a destination — it
selects the section and scrolls to that group's cards.

The tree leads with an **All** row, and that is what a catalog opens on. A sectioned catalog used
to land on its first section with the rest of itself hidden — nine previews in the header, two on
the screen — so the default view of a catalog was a fraction of it, and the filter beside it only
reached the whole thing once you had typed into it. Under All every panel shows, the whole
inventory is one scroll, and the filter spans every section because nothing is narrowing it.
Picking a section still narrows to it, and All is a row you come back to; a catalog with a single
section gets no row, because that section already is the whole catalog. It travels like any other
selection — `?tab=all`, remembered per catalog, restored when you come back from a preview.

A section is expanded exactly when it is selected, which is the same statement the grid beside it
makes. Two states span the catalog instead, and both open every branch: **All**, because the tree
standing beside a grid showing everything has to be the outline of everything; and a live
**search**, where every branch that still holds a match opens and a group row disappears with the
cluster the filter emptied, so a row never survives the destination it points at. Whenever several
sections are on screen at once the grid's per-section headings come back — with one section
showing, the selected row names it and the heading is redundant; with the panels stacked, the
heading is the only thing saying where one section ends and the next begins.

Jumping to a group from All stays in All: the row you clicked says where to scroll, not which
slice of the catalog to throw away.

Below a group the tree keeps going: one row per **component**, and under a component the
**variants** the grid folds out from under it. A component row scrolls to that component's card; a
variant row is the one row that leaves the page, because those renders have no card of their own —
it opens the viewer on that variant.

Which variants get a row is the primary/secondary split. **Primary** is `state` (disabled, pressed,
checked) and `props` (with icon, RTL, large font) — axes where the variant is a different thing to
look at. **Secondary** is theme, breakpoint, fontScale and locale — a different rendering of the
same thing — and those stay out of the tree, theme because the card already swaps it in place, the
rest because they would multiply every component by a matrix nobody navigates by.

Depth is paid for by the same rule at every level: a group is open exactly when it is the current
one, and so is a component. Otherwise a catalog of eighty components would put all of them, and
their variants, in the sidebar at once — the wall the grid already is.

A catalog that declares **no section at all** — the shape most published design systems are in,
where the inventory comes from `@CatalogComponent(group = …)` and nothing names a section — gets an
**outline** tree whose top level is those groups, rather than falling back to a flat grid that leaves
whatever structure the catalog does have invisible. There are no panels to switch there, so every row
is purely a jump.

The tree carries the keyboard pattern its role names — Down/Up walk the visible rows, Right opens a
collapsed row or steps into an open one, Left closes it or climbs to the parent — and marks the
group you are actually scrolled to. It is progressive enhancement throughout: with scripting off
nothing collapses at all, every section shows under its own heading, and every row is a working
in-page anchor.

A component opened onto its variants, and the outline tree a section-less catalog now gets:

![A component row opened onto its primary-axis variants](images/serve-catalog-tree-variants.png)

![The outline tree over a section-less catalog](images/serve-catalog-tree-outline.png)

The landing state — All selected, every section open beside a grid that shows the lot:

![Catalog navigation tree — meshcore-mobile (light)](images/serve-catalog-tree-light.png)

![Catalog navigation tree — meshcore-mobile (dark)](images/serve-catalog-tree-dark.png)

Narrowing to one section, and the search that spans them all:

![The Components branch open, its Device group marked](images/serve-catalog-tree-section-open.png)

![A search for "device", every matching branch open](images/serve-catalog-tree-filtered.png)

## The switchers: how a folded render stays reachable

The grid shows **one card per component**. A component's non-default states (`disabled`, `pressed`,
an `@OverrideVariant` size/shape cell) and its props-axis variants (RTL, a pseudo-locale, a large
font, `content=icon+label`) are folded into that card, and the viewer's two `<nav>` rows — **State**
and **Variant** — are what keep them reachable. Both are plain links to a sibling `/p/<id>`, so they
work with scripting off.

Each row stays within the visitor's current **theme lane**, and a lane resolves before it is
compared: a render's declared `theme`, else the `__light` / `__dark` token in its id, else the
system's primary lane (dark for a dark-first Wear catalog, light otherwise). That last fallback is
load-bearing, because **a catalog does not necessarily tag both modes.** An `@OverrideVariant`
matrix publishes its dark cells as `…__xs__dark` — the synthetic capture inherits the base
`@Preview`'s `uiMode` param — but its light cells as a bare `…__xs`, while the component's default
render still carries the full `…__default__light`. Comparing the raw nullable `theme` put those two
in different lanes, so the light viewer offered **no State row at all** — and the light lane is the
one the grid links to, which left m3-catalog's entire size × shape matrix (446 renders across the
catalog) reachable only by hand-typing an id.

| Before — no State row on the light lane | After — the folded cells are reachable |
| --- | --- |
| ![Button Filled viewer, light: only a Variant row](images/serve-state-switcher-untagged-before.png) | ![Button Filled viewer, light: a State row listing the size and shape cells](images/serve-state-switcher-untagged-after.png) |

The dark lane is unchanged, and an untagged render now links back to the primary-lane default as
well as forward to its siblings — the relation is symmetric because both sides resolve to a lane
string rather than one of them being `null`.

## The second tier: a cell that is compared but not listed

The tree has always had two tiers. `state` and `props` are **primary** — a different thing to look
at — and go in it; theme, breakpoint, font scale and locale are **secondary** — a different
rendering of one thing — and stay out, because listing them multiplies every row by a matrix nobody
navigates by.

`@OverrideVariant(secondary = true)` lets a state cell say the same about itself:

```kotlin
@OverrideVariant(
  name = "segments-13-small-stroke-overflow",
  ints = ["segmentCount=13"],
  strings = ["stroke=small"],
  floats = ["progress=1.4"],
  kitProps = ["Segments=13", "Stroke Width=Small", "Progress=Overflow"],
  secondary = true,
)
```

Only the **listing** changes. The cell renders, it bakes, it keeps its own `/p/<id>`, and it pairs
with its design-kit node exactly as before — so a link from an imported kit page, a design-map
pairing or a search result lands on it, and the page it lands on is a whole page: the viewer's
subtree always carries the render on screen as a row, with the primary cells under it as the way
back.

It exists for the catalog that draws a kit set exhaustively. `wear-m3-catalog`'s segmented progress
indicator is 90 cells — 14 segment counts by two stroke widths by four progress values by disabled —
every one of them a kit node worth comparing and none of them something a reader browses to by name
([wear-m3-catalog#101](https://github.com/yschimke/wear-m3-catalog/issues/101)). Without the flag a
catalog buys a readable menu by not drawing the cells, which trades away the comparison to shorten
a list.

The flag travels annotation → discovery (`previews.json`) → the publisher's per-preview
declarations → `previews/variants.json` → `ServePreview.secondary`, and `primaryVariantRows` is the
one place that reads it. Nothing about rendering, addressing or parity consults it.

## Value sets: a knob that says what it may be

A `previewOverride*` knob publishes its current value, and until it also publishes its **value set**
that is all a visitor gets. A size axis rendered as a text field reading `s`: correct, and useless
for finding out that `xs` / `m` / `l` / `xl` are the alternatives — you had to read the source, or
guess the spelling and watch the render refuse to move.

[`previewOverrideChoice`](https://github.com/yschimke/compose-preview-daemon/blob/main/data/preview-overrides/runtime/src/main/kotlin/ee/schimke/composeai/overrides/PreviewOverrideHost.kt)
declares the set alongside the value. Each entry may carry a label, so the picker can read
"Extra small" while the wire value stays the `xs` the composable reads — seeding and
`@OverrideVariant` are untouched:

```kotlin
val size = previewOverrideChoice(
  "size",
  default = "s",
  options = listOf(PreviewOverrideOption("xs", "Extra small"), PreviewOverrideOption("s", "Small")),
)
```

| Before — the value, not the alternatives | After — the set is the control |
| --- | --- |
| ![A density knob as a text field reading cosy](images/serve-knob-value-set-before.png) | ![The same knob as a picker reading Cosy](images/serve-knob-value-set-after.png) |

The set travels in the declaration (`options`, plus `optionsExhaustive` for whether it is the
complete list), so it reaches the viewer through the same `previews/<id>.overrides.json` sidecar the
rest of the knob does — no new lane, and an older reader that doesn't know the fields renders the
input it always did.

**Two forms, one helper.** An *exhaustive* set becomes a `<select>`: nothing outside it is
expressible, and every value is on screen without interacting. A *non-exhaustive* one stays a
free-text `<input list>` over a `<datalist>` — the options are worth offering but must not be the
only thing accepted. The **locale field is the standing instance of the second form**: its presets
(pseudolocales first, then RTL languages, then common tags) render through the same helper, while
any valid BCP-47 tag stays typeable and the control keeps the id and raw-value contract the viewer
script already drives it by.

A value the control is *currently* showing but the author never declared — a hand-written
`knob.size=xxl`, a link from before a value was renamed — is added to the picker rather than
dropped, so the control cannot quietly disagree with the pixels beside it. That holds for a value
baked into the sidecar and for one that only ever existed in the page URL, which is where a stale
link actually arrives.

> **Consumer docs live elsewhere.** The above is the contributor view — how the server renders a
> declared value set. `previewOverrideChoice` is part of the *published* authoring surface, so the
> guidance for someone applying the plugin to their own project belongs in the
> [`compose-preview` skill](https://github.com/yschimke/skills/tree/main/skills/compose-preview),
> not here. See [AGENT_GUIDE.md](AGENT_GUIDE.md) on the two doc trees.

## Historical permalinks: `?at=<sha>`

Every URL above names a *preview*, not a version of one. The catalogs are regenerated whenever their
source changes, so `…/m3-catalog/compare/navigationbar-short__ideal__default__light__compact` shows
whatever that comparison happens to be when the link is **opened** — which is the one thing a link
someone pasted into an issue, a review or a design doc was supposed to defend against (issue #3723).

Nothing new has to be published to fix it, because **the versions already exist**: the
`design-artifacts/<system>` branch is regenerated by appending a commit per publish rather than by
force-pushing an orphan ([Delivery-branch history](design/DESIGN_CATALOGS.md#delivery-branch-history)),
and `raw.githubusercontent.com` serves any commit, not just a branch name. A delivery-branch sha plus
the asset's path on that branch addresses the published bytes exactly. So a permalink is the page URL
plus **`?at=<sha>`**, and the asset lanes answer it out of the branch at that commit instead of out
of the catalog on disk.

| Live — the pixels move under the URL | Pinned to a publish — they cannot |
| --- | --- |
| ![The comparison page at the branch tip](images/serve-revision-unpinned.png) | ![The same page pinned to an older revision, with the pin banner and the revision list](images/serve-revision-pinned.png) |

**Where the shas come from is the branch itself.** Each catalog load reads its delivery branch's
commit feed (`github.com/<repo>/commits/<branch>.atom` — unauthenticated and unmetered, unlike
`api.github.com`, whose 60 calls an hour a box serving twenty catalogs would spend before lunch).
Its head is the revision being served; the rest become the **Revisions** control on every viewer and
comparison page, one row per publish, dated and labelled by the *source* commit the catalog was
regenerated from. Opening one pins the page. On an ordinary page view the control is a single folded
line:

The rows are preview-specific even though the commit feed is catalog-wide. Each generated delivery
branch carries a rolling `preview-index.json`; the server uses it to omit revisions that did not
publish the preview on the page. A valid index also distinguishes catalog generations from
metadata-only commits (such as parity-issue refreshes) made on the same delivery branch, so those
commits do not appear as duplicate image revisions. Branches produced before this index existed
fail open and retain their rows, while a direct link to a genuinely absent preview still returns a
contextual `404` with a route back to the current preview.

![The viewer's folded Revisions disclosure](images/serve-revision-viewer.png)

The rules the lane holds to, each of which exists because its opposite would make a permalink a lie:

- **A pinned request is never answered with current bytes.** A pin the branch can't satisfy — a
  preview that didn't exist then, a fetch that failed — is a `404`, not a fall-through. Silently
  serving today's render would look like success to whoever followed the link.
- **`at=` must be a sha, not a ref.** `?at=main` is a `400`. A branch name resolves perfectly well on
  the raw host, which is exactly the problem: it is the moving target a permalink replaces, and
  accepting one would also let a request choose which tree the server reads.
- **A comparison pins both panels.** The reference raster is republished with everything else, so
  pinning only the render would score one moment against another rather than two sides against each
  other.
- **A pinned page offers nothing that is made on demand.** The line is *published bytes* vs.
  *produced per request*, not static vs. interactive. Knobs, declared themes, the live stream, the
  in-browser Wasm tier, the SVG export, the Remote Compose players, the inspection layers, a
  full-page scroll capture and the downloadable bundle all run the catalog's **current** code, so a
  pin takes them off the page — an SVG looks as static as a PNG and is not. The baked render and a
  published **design reference** are files on the branch at that commit, so both stay and both take
  the pin; the spec lane is therefore still there, comparing that publish's render against that
  publish's spec.

  | Live — every lane on offer | Pinned — only what the branch published |
  | --- | --- |
  | ![The viewer with its renderer combo, SVG toggle and Remote Compose players](images/serve-revision-live-lanes.png) | ![The same viewer pinned: the produced-on-demand lanes are gone](images/serve-revision-pinned-lanes.png) |

  The lanes that have no historical answer refuse rather than fall through: `/render/<id>.svg?at=…`
  (and the `.slots` / `.a11y` / `.annotations` / `.rc` products) is a `404` naming the reason, so a
  hand-typed URL cannot get today's export under an old sha either. A product selected by **query**
  goes the same way with a `400` — `?at=<sha>&scroll=long`, `&rcPlayer=cmp-jvm`, or any override
  (`fontScale`, `device`, `knob.…`) asks for pixels rendered to order, and answering with the plain
  baked PNG would be a 200 that silently ignores half the URL. The comparison page's **annotation
  layers** are suppressed under a pin for the same reason: they are published per catalog load, not
  per revision, so drawing them would label today's bounds as that revision's spec.
- **A revision resolves its paths from its own manifests.** The `catalog.json` and
  `references/index.json` *at the pinned commit* decide where an asset lived, not the tip's map. The
  two lanes need it for opposite reasons: a render's id is derived from its path, so a rename
  retires the id a permalink names and today's map cannot resolve it under any path; a reference's
  id survives a path change, so today's map resolves it confidently to a path that commit never had.
  Both manifests are memoised per commit (one fetch even when a page's images race in together),
  and each lane resolves a duplicate id the way its own loader does — last-wins for renders,
  first-wins for references — so a pin can never disagree with what that commit served while it was
  current.

  A manifest that **was read** is authoritative about its own revision: an id it doesn't list was
  not published then, and the answer is a 404 rather than whatever happens to sit at today's path in
  that commit. The tip's map is the fallback only for a manifest that could not be read at all.

  That revision's catalog also answers for the **page**, not just the pixels. A permalink outlives
  the id it names: when a preview is renamed or reorganised away, every link made before that names
  an id the session's list — built from the tip — no longer contains, and `/p/<id>?at=<sha>` used to
  404 even though the pinned revision published it and the server could serve its render. Under a
  pin, a preview the revision's own catalog lists is paged from there, named by the component it
  belonged to. Unpinned it stays gone: a retired preview is not resurrected onto the live catalog.
- **A load reads one commit, not a branch.** The feed is resolved first and every asset of that load
  is fetched through the sha it returned, so a publish landing mid-load can't leave the pages
  advertising one revision while serving a mixture of two. It also means the live catalog and a pin
  to that same revision read identical URLs. A branch whose feed can't be read falls back to
  fetching by name, exactly as before permalinks existed.
- **The pinned lane is bounded, and says which kind of "no" it means.** It is the only lane whose
  target a *request* chooses (`?at=<any valid sha>` names a fetch), so branch reads run behind a
  small permit pool, a URL the branch already refused is remembered rather than re-asked, and a
  shed request answers `503` + `Retry-After` — never `404`, because "busy" and "that revision
  published no such asset" are different facts and a link checker must not confuse them. Being
  bounded is also what lets the lane answer **HEAD**: an unfurler probes an `og:image` before
  fetching it, so refusing dropped the preview card on precisely the historical links this feature
  exists to share.
- **The response is `immutable`** (on a public box — a token-gated one keeps `no-store` like every
  other private response), because `(commit, path)` is immutable by construction.

The catalog landing's provenance strip names the revision it is currently serving, so the version on
screen is citable without opening a preview first.

Revision rows are `rel="nofollow"`, and a pinned render URL is already closed to crawlers by the
`robots.txt` rule against query-bearing render URLs ([below](#robotstxt-and-sitemapxml)). Both say
the same thing: a dozen pinned near-duplicates of every preview page is not what anyone wants
indexed, while a link a person opens — or a chat client unfurls — is unaffected.

**What is not pinned:** the catalog *grid*. Its thumbnails are prebaked from the loaded catalog, and
a pin there would mean re-fetching a page's worth of historical images per visit; pinning is
per-preview and per-comparison, which is the granularity the links people share have anyway. A
revision list is also a tail, not an archive — about the last dozen publishes — but a pin **outside**
that window still resolves, because what decides it is whether the branch still answers, not whether
the sha is still on the page.

## One cache generation: `gen=<sha>`

A permalink is a **reader** asking for an older publish. The same branch history answers a second,
quieter question the server has to ask itself: *is the frame this page is drawing the frame this page
was assembled from?*

It was not always. A comparison page's HTML is served `public, max-age=60, stale-while-revalidate=300`
and the render it points at was served `public, max-age=300, stale-while-revalidate=3600` — two
independent lifetimes over content that is regenerated in place, so after a catalog refresh a browser
or a CDN could hold one generation's HTML beside another generation's pixels. That was tolerable while
the only thing riding on the pairing was the annotation redline: boxes one publish out of date are a
reading aid slightly out of date. It stopped being tolerable when the page started carrying a parity
**verdict** — "padding is 24 where the spec says 16" drawn over the wrong frame is a false claim with
a highlight pointing at it (issue #4695) — and, worse, a tag selection persists the index's bounds as
an acceptance baseline, so bounds measured on another frame survive into a record that later reports
an unchanged element as moved.

So every published frame URL a catalog page writes now names the publish that page was assembled from:
`…/render/<id>.png?gen=<sha>`, on the comparison page, the comparison wall, the viewer, the parity
dashboard's scored pairs, and the render URL the issue reporter embeds. The pairing is then decided
inside the asset lane rather than by a race between two `max-age`s:

- **The generation on disk** ⇒ the ordinary browse, and the URL is now content-addressed — a
  republish moves the page's generation and therefore the URL — so the response is `immutable` on the
  same terms as `/hero/` and `?thumb=` rather than merely short-lived.
- **Any other generation** ⇒ the page asking is a publish behind, and the frame it needs is that
  publish's. The delivery branch still has it, so this resolves through the pinned lane above — the
  same fetch, the same bounds, the same rules about what a sha may name. A generation the branch
  cannot answer is a `404`, never today's pixels.

`gen=` and `at=` are deliberately two parameters over one mechanism, because they claim different
things. `at=` is a request: a person asked for an older publish, the page announces the pin, and the
redline and the verdict are withheld because they describe today's render. `gen=` is a coherence note
the server made to itself, invisible to the reader, withholding nothing — and it is written only onto
**asset** URLs, never onto a `/p/` or `/compare/` link somebody might copy, where it would read as a
permalink that is not one. A pinned page writes the pin and no generation: the pin already fixes which
publish every frame comes from, and a second sha beside it is only something to disagree with.

Exactly one thing makes a stale generation **step aside**: a render made to order. An override, a
scroll capture, a player selection, an exploded projection — the visitor asked for pixels that reflect
no published bytes, the response is `no-store`, and there is nothing for a cache to pair wrongly.
Refusing there would cost the one interaction this coupling must not: turning a knob on a page a
refresh overtook.

Everything else either answers for the generation named or **refuses with a `409`**, and the second
half matters as much as the first. The products that *describe* a frame — the published tag index at
`/tags/<id>`, and the `.annotations`, `.a11y` and `.slots` passes the redline and the element picker
read — are measured against the catalog on disk, and the branch publishes no per-revision copy of
them. Answering a stale generation with today's bounds would hand a page from one publish a
measurement of another's, which is the record corruption the coupling exists to prevent, arriving
through the door "step aside" would leave open: a tag selection persists those bounds as an
acceptance baseline. So the picker fails closed and the page reloads. The catalog's staged
`/rc-compare/` player rasters follow the same rule for the same reason — their mismatch percentages
are baked into the cached wall.

Two smaller places the parameter has to be honoured rather than merely accepted. The prebaked
`?thumb=<hash>` fast path is downscaled from the catalog on disk, so it is *this* generation's by
definition and sits ahead of the routing that would fetch another's; a stale `gen=` leaves the lane
rather than being answered `200` and `immutable` from a generation the URL says it is not. And the
render lane's reading of "made to order" is deliberately narrower than the pin's in one place: `mode=`
presents the SVG export and does nothing whatever on the raster lane, while it is ordinary page state
that a shared viewer link carries and the frame URL inherits — reading it as produced-on-demand there
would opt the commonest shared link straight back out of the coupling.

A `gen=` that is not a sha is a `400`, for the same reason `?at=main` is.

Sessions with no delivery branch — an uploaded bundle, a local project, a daemon-backed module —
write no generation. They have no published-per-generation bytes to reconcile and no branch to read an
older generation from, so their frames stay exactly where they were.

## Filtering by what a preview *calls* — `uses:` (Dev mode)

The landing page's filter box matches a card's label and its id. Those are names the catalog chose,
which makes them the right thing to search when you know what you are looking for and the wrong
thing entirely when you don't: `Button/Filled` is findable by name, and the six other components
that happen to put a `Button` inside a larger composition are not — which is exactly the set someone
changing `Button`'s API needs to see.

Typing **`uses:Button`** into the same box narrows the grid to the previews whose declaration
actually calls something matching `Button`:

```
uses:Button              every preview that calls a Button-ish composable
uses:Button tonal        …and whose name or id also contains "tonal"
uses:SwipeToReveal       one component's real usage across the catalog
```

Matching is a **case-insensitive substring** of the callee as written, so `uses:button` reaches
`Button`, `FilledTonalButton` and `ButtonGroup` alike. The rest of the query keeps its ordinary
meaning and both apply, so the operator narrows rather than replaces. It rides the existing `?q=`
param like any other filter text, which makes a `uses:` search as bookmarkable and shareable as the
rest of the page's state.

**It is a Dev-mode affordance.** Catalog mode is the streamlined component browser, and "which
previews call `ButtonGroup`" is a question about this repository's source rather than about the
design system on the page — so the operator is not wired there at all: no `data-uses-id` on a card,
no branch of it in the page script, and
[`/{system}/api/uses`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeHttpServer.kt)
answers 404 rather than a result. The [Catalog / Dev switch](#except-catalog--dev-which-is-a-mode-you-are-in)
gates both halves.

It is deliberately not a control. A second input, or a chip beside the search box, would put that
question into the furniture of every catalog page and for every visitor, and would sit there empty
almost always. An operator costs nothing until it is typed — and it is not hidden either: a readout
appears under the search box the moment it is active, naming the filter back to you
(`4 of 137 call Button`).

| Resting | `uses:Button` |
| --- | --- |
| ![The landing filter box before anything is typed](design/evidence/serve-uses-filter/resting.png) | ![Six previews narrowed to the two that call a Button](design/evidence/serve-uses-filter/uses-filter.png) |

The two cards left standing are *Card* and *Profile screen*. Neither name contains "button", so the
label-and-id filter could not have found either — and among the four it hid is `ButtonPreview`,
which that filter would have matched. That inversion is the whole feature.

### Where the answer comes from

The server parses the catalog's own source. Each preview's `repo` / `ref` / `sourceFile` /
`bodyLine` already ride in the catalog metadata — it is what the viewer's Source panel and the
playground handoff seed from — and
[`PreviewUsageIndex`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/PreviewUsageIndex.kt)
reuses both that lookup and the `:usage-source-psi` parser behind them. One fetch per distinct
**file** (a catalog's previews come a section at a time, so a couple of hundred previews is a few
dozen files), one parse each, and the same declaration-bounds rule the Source panel slices with
splits a file's calls among the previews declared in it. The result is cached per catalog with a
short TTL and rebuilt when the catalog's preview list changes.

Three limits are worth stating plainly, because each is a case where the honest answer is narrower
than it looks:

- **No resolution.** A parse reports the callee as written, so this is "names called in this
  declaration", not "Compose symbols this preview binds to". Two different `Button`s from two
  packages are one entry, and a local helper is indexed alongside library API. Resolving properly
  needs a classpath and a frontend per catalog — the expensive half of a compiler, for a filter box.
- **No expansion through delegation.** The index covers a preview's own top-level declaration. A
  catalog whose previews are one-line delegations to a shared component set — the `Sticker("<slug>")`
  shape [`compose-usage.json`](../compose-usage.json) describes for the m3 sticker sheet — therefore
  indexes as calling `Sticker`, which is true and not useful.
- **Unavailable is not empty.** A catalog with no source metadata (an uploaded bundle), a host with
  no source fetcher, or a deployment without the parser sidecar staged cannot be indexed at all. The
  endpoint answers `available: false` and the count line says **call index unavailable** rather than
  reporting a zero nobody computed. A token whose lookup is still in flight says *that* too
  (**looking for calls to …**), and a catalog large enough to hit the file cap is marked **partial
  index**.

## Every selection is in the URL

What a visitor picks is reflected into the page URL, so the page on screen is the page its URL
describes — bookmarkable, shareable, and reachable with **Back**. Picking Components and then a
theme on `https://preview.coo.ee/meshcore-mobile/` lands on
`…/meshcore-mobile/?tab=components&theme=theme:app.ui.DynamicDarkTheme`, and opening that link
later reopens exactly there.

Nothing reloads. Every write is a `history.pushState` / `replaceState` from
[`assets/url-state.js`](../cli/serve/src/main/resources/ee/schimke/composeai/cli/serve/assets/url-state.js),
and Back/Forward re-points the grid (or the viewer's controls) in place — no second fetch of a page
the browser already has, and no re-render the visitor didn't ask for. Params the server owns
(`token`, `session`, …) are never touched, and a control back at its default **clears** its param
rather than pinning a redundant value, so an untouched page keeps the clean URL it was opened with.

That rule has a second half, because clearing a param on the way out does nothing for the links
already in circulation: **where a default value is present anyway, it is recognised as the
default.** A `uiMode=light` on a `…__light` preview names the theme the page would have shown
regardless, so it is displayed and not treated as a pinned override — the theme select shows Light
with `data-theme-active="0"`, the param clears on the next sync, and the features gated on *not*
having pinned a theme stay available. The Figma comparison is the one that made this visible
(#4218): the light/dark toggle writes `uiMode` on the way through, so clicking dark and back to
light left `?uiMode=light` behind, and a visitor who had made no net choice lost the match score on
pixels that were exactly the ones it was measured against. Which theme counts as the default is the
server's answer, published on the select as `data-default-theme`; a preview the catalog names no
theme for claims none, so every `uiMode` there stays a real override.

| Surface | Carried in the URL |
| --- | --- |
| Catalog landing | `tab` (section), `theme` (a baked chip or `theme:<providerFqn>`), `q` (filter), `bg` |
| Viewer | every override the render URL takes — `device`, `localeTag`, `orientation`, `background`, `fontScale`, `uiMode` / `themeProvider`, size bounds, `focus`, `gestures`, `scroll`, `mode`, `knob.<key>`, `rc.<name>` |
| Format comparison | `format`, `theme`, `q` |

Opening a bookmarked catalog URL — the tab it names is the selected one, and the theme it names is
applied (here an app-declared theme, re-rendered on arrival because the link asked for it):

| `…/meshcore-mobile/` | `…/meshcore-mobile/?tab=screens` |
| --- | --- |
| ![Catalog landing on its first tab](images/serve-url-state-tab-default.png) | ![Same catalog opened on the Screens tab from the URL](images/serve-url-state-tab-bookmarked.png) |

| `…/compose-m3/` | `…/compose-m3/?theme=theme:com.example.HighContrastThemeCatalog` |
| --- | --- |
| ![Catalog landing on its baked Light chip](images/serve-url-state-theme-default.png) | ![Same catalog opened under the declared High Contrast theme from the URL](images/serve-url-state-theme-bookmarked.png) |

A **discrete** choice (a tab, a theme, a lane) pushes its own history entry; **continuous** input (a
filter, a slider) replaces the current one, so typing six characters costs one entry, not six.

The URL outranks the remembered (`localStorage`) choice wherever the two disagree — it is on the
address bar only because someone picked it here or was handed the link. That is also the one place a
declared theme is replayed on load: a *stored* app-declared theme deliberately isn't (it would put
the whole grid through the daemon on an ordinary page view), but a link that names one is a request
for exactly that.

### …except Catalog / Dev, which is a mode you are in

The header's **Catalog / Dev** switch is the one selection that is deliberately *not* carried by the
URL. It doesn't describe the page — it decides which interface the whole server is shown in, and it
is the visitor's, not the link's. So it lives in a **cookie** (`cp_chrome=catalog|dev`, host-wide,
`SameSite=Lax`, a year), which the browser sends with every request and the server reads before it
renders anything.

It used to be `localStorage`, and that had a cost the choice didn't earn: because the server picks
the markup, a client-side value could only reach it through the address bar. Every page therefore
rewrote every same-origin link on it to append `?chrome=`, and a bare URL had to be bounced through a
`location.replace` before it could paint — so a parameter nobody typed ended up in every URL a
visitor copied, shared or bookmarked. The cookie needs neither.

`?chrome=catalog|dev` still works, as a **permalink**: it pins the presentation for that one request
— outranking the cookie — for a link written to show a specific interface. It does not write the
cookie, so following someone else's link doesn't change the mode you are in afterwards; clicking the
switch, conversely, drops any `?chrome=` from the current URL so the choice you just made is the one
that applies. Pages whose body depends on the cookie say so with `Vary: Cookie`, so a shared cache
can't hand one visitor's Catalog-mode HTML to a Dev-mode visitor.

**What Catalog mode drops is the operational surface, not the Remote Compose facet.** The live
stream, the full-page scroll capture, the accessibility overlay and the design annotations all go.
**The catalog report stays** — see [Reporting what you can actually see](#reporting-what-you-can-actually-see).
**Every player stays** — the browser pair (`camaelon-js`, `cmp-wasm`) and the server-side ones
(`androidx-view`, `androidx-embedded`, `cmp-android`, `cmp-jvm`) alike — and the page opens on the
AndroidX embedded player exactly as Dev does. See [Remote Compose player ids](#remote-compose-player-ids).

That is a deliberate line, and it is not the cheap one. Which player drew a document is the
*subject* of a Remote Compose catalog rather than an operational detail, so the reader of one is
precisely who wants to switch between them, and a catalog whose landing lane disagreed with Dev's
would be publishing a different default rendering of the same document. What makes it affordable is
the published-raster lane [below](#a-player-selection-is-published-not-rendered): the default browse
is answered from the parity run's staging, so the commonest page view costs a map lookup and a file
read. It is **not** free in every case — a preview the run staged nothing for, or a knob or theme
selected on top of the player, still reaches the daemon.

**The facet comes off in pieces rather than all at once**, because with no canvas, no chips and no
switcher, no control on the page owns the `rcPlayer` parameter — `url-state.js` then clears it from
the address bar and a shared `?rcPlayer=camaelon-js` link quietly becomes an ordinary baked snapshot. One
consequence worth knowing: a Remote Compose preview in Catalog mode opens on the browser player
rather than the baked PNG, the same shape Dev mode has.

In `--public` mode the landing page opens with a short **"about" intro** explaining what the host is
and its safety model, with a link to the machine-readable [`/version`](#endpoints):

![Public landing "about" intro (light)](images/serve-about-public-light.png)

![Public landing "about" intro (dark)](images/serve-about-public-dark.png)

## Pasting a link into Slack or Google Chat

Every browser-facing page carries an Open Graph / Twitter card block — title, description, canonical
`og:url`, and the image the page is *about* (a drawn card on the front door and on each catalog
landing, the exact render on a viewer). Utility and error pages advertise no image and get an honest
text-only card.

Five things beyond the meta tags decide whether the card actually appears — and whether what appears
is worth looking at:

- **HEAD answers GET, everywhere.** An unfurler probes a URL and its `og:image` with `HEAD` before
  committing to a download. Every route here is registered with Ktor's `get`, so before
  [`AutoHeadResponse`](https://ktor.io/docs/server-autoheadresponse.html) was installed a probe got
  `405` on the constant paths and `404` on everything under `/{system}` — the whole site read as
  dead to anything that checks before fetching. Link checkers and `curl -I` were being told the same
  thing.
- **The image declares its size.** `og:image:width` / `og:image:height` come from the render's PNG
  header (`ServeHost.bakedRenderSize` — 8 bytes of the IHDR, no decode, no fetch), so a fetcher can
  lay the card out without downloading the image to measure it. That measurement is the step Slack
  and Google skip — dropping the image — when it is slow. The size also picks the card honestly: a
  300×210 component render asks for `summary`, not the `summary_large_image` it could never fill.
- **…and its shape, not just its size.** A large card is laid out at roughly 1.91:1 and the image is
  *cropped* to fill it, so a picture far from that aspect is mostly thrown away. `ServeWeb` claims a
  large card only inside 1.25–2.4 (the band where the crop still leaves about two thirds of the
  image); a portrait phone render and a square watch face both fall outside it and get `summary`,
  which shows the whole picture beside the text instead of a slice through its middle.
- **The front door and each catalog advertise a *drawn* card** (`ServeSocialCard`, served immutable
  off `/social/<hash>.png`), not one of their own renders. No render is the right shape: the front
  door used to point at whichever hero sat in its first card — `compose-m3`'s 1078×2399 phone
  screenshot — so a shared link unfurled as a horizontal band through the empty half of an app
  scaffold, carrying no product name and nothing about the other twenty catalogs. The card is
  1200×630 with the mark, the page's heading, a count, and the catalogs' own hero thumbnails set
  into it. It is composed from the thumbnails `/hero/` already baked, so it costs no render, and it
  is memoised by its inputs and content-addressed like they are — which matters more here, because
  unfurlers cache by URL and several never revalidate.
- **The site has an icon.** `/favicon.svg`, `/favicon.ico` and `/apple-touch-icon.png`
  (`ServeSiteIcon`, drawn from the same mark and palette) plus the `<link rel="icon">` tags that
  name them. Every surface that shows a card puts the site's icon beside it, resolved from those
  tags or by probing `/favicon.ico` — which answered `404` with an HTML body before these existed,
  so an unfurled link showed a generic globe. Three forms because no single one is accepted
  everywhere: SVG for browser tabs, a PNG for the chat clients that read `apple-touch-icon`, and a
  real ICO for the fetchers that only ever guess the well-known path.
- **An anonymous page is storable.** On a server with `--github-auth-*`, every page used to be
  `private, no-store` because it renders the visitor's sign-in chip. An *anonymous* request gets the
  signed-out rendering everyone else gets, so it is now `public, max-age=0, s-maxage=300,
  must-revalidate` with `Vary: Cookie`. The browser still revalidates every visit (so the sign-in
  chip can never be replayed stale — that is why there is no `stale-while-revalidate`), while shared
  and preview caches may keep it. A signed-in request, and any token-gated host, stays `no-store`.

### `/robots.txt` and `/sitemap.xml`

Both are served for real rather than falling through to the styled HTML 404, and are generated by
[`ServeSiteIndex`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeSiteIndex.kt).

`robots.txt` splits on **cheap published bytes vs. work**. Catalog landings, preview viewers and
their baked PNGs stay open — they are a map lookup, and they are what a shared link points at.
Closed: the playground (it compiles Kotlin), `/bundle.zip` and the wasm tier (megabytes per fetch),
`/history/render` (reads the git object store), the compare/parity/reference lanes (they decode and
diff), the machine lanes, and — the rule that actually protects the render daemons — **a render URL
carrying a query string**, since `/…/render/<id>.png` is a baked file but the same path with
`?theme=` is a live re-render, and the grid links the override forms. Scoped to the render lane on
purpose: a blanket "no query strings" would also have closed `…/compose-m3/?tab=components&theme=…`,
which is exactly the link someone pastes into a chat after picking a theme, and Googlebot obeys this
group.

HEAD is refused (`405` + `Allow: GET`) on the same work lanes. `AutoHeadResponse` answers a HEAD by
running the whole GET handler and discarding the body, so `HEAD /bundle.zip` would otherwise render
every preview and pack a zip only to throw it away — an anonymous `curl -I` could burn a catalog's
render capacity while downloading nothing. Pages and baked PNGs, the things an unfurler probes, keep
answering.

Link unfurlers get their own group with only the private lanes closed and no `Crawl-delay`: their
robots parsers are the simple prefix kind, so the general group's wildcard rules would be misread,
and a delayed unfurl is a missing unfurl. `Googlebot` is deliberately **not** in that group —
robots groups are winner-takes-all, so naming it there would exempt Google's whole crawl fleet from
every rule above. It doesn't need the exemption: nothing in the general group blocks a page or its
`og:image`.

`sitemap.xml` lists the pages worth landing on — the front door, each listed catalog's landing, and
one URL per preview viewer — each stamped with `<lastmod>` from the catalog's own `generatedAt`
provenance rather than the server's refresh clock. That distinction is the point: the refresh poller
touches every catalog on a timer whether or not the bytes changed, so a refresh-timestamped sitemap
would claim everything changed every hour and teach crawlers to ignore the field. It is built from
the remembered catalog metadata (`peekHost`, never a lease), so a suspended catalog still appears and
a sitemap fetch never wakes a daemon.

A token-gated host disallows everything and serves no sitemap — its URLs need a token the crawler
doesn't have, so every crawl would be a 404 and every indexed URL a dead one.

## Catalog theme selector

The catalog header carries a single **Theme** control listing every theme the catalog configures —
not just Light/Dark (issue #2881):

- the **baked** light/dark pair, when components were captured in both. Picking one swaps each card
  to that render in place (instant — the pixels are already published);
- every app-declared **`@ThemeCatalog` / `@WearThemeCatalog` theme** the session carries
  (`ServeHost.declaredThemes`, read from the live bundle's `previews.json`). Picking one re-points
  each card's thumbnail at `/render/<id>.png?themeProvider=<providerFqn>`, so the whole grid redraws
  under that theme through the carried daemon — the grid-wide counterpart of the viewer's unified
  Theme select.

Declared themes are offered only when the session can actually render them (a trusted catalog served
live, or a daemon-backed module); a static bundle keeps the baked light/dark chips alone, and an
individual card with no daemon twin keeps its baked pixels. A catalog with independent per-preview
daemons uses a conservative **two-worker queue**, while a monolithic daemon stays serial. The small
cap avoids a grid-sized JVM/request burst. Each worker starts its next card only when the previous
image settles; shed requests get bounded exponential-backoff retries. Their URLs are emitted by the
server into the page script (never read back out of a `data-` attribute), so nothing the page assigns
to an `<img src>` originates as DOM text. A theme-neutral module whose session
declares themes gets a leading **Default** chip to return to. The choice persists per catalog
(`cp-theme:<system>` in `localStorage`, shared with that catalog's viewer Theme select).

Completed catalog-grid theme renders are cached on the catalog host, above the LRU pool of
preview-scoped daemons. Re-selecting a theme therefore reuses its PNGs even if those daemons were
evicted. Mixed theme-plus-knob renders remain in the daemon's bounded override cache rather than
growing this catalog-lifetime cache. Dynamic theme URLs remain `no-store`, preventing a browser or
shared proxy from replaying old-catalog pixels after refresh.

### The cache can outlive the process (`--theme-cache-dir`)

In memory alone that cache is dropped by two separate events — a server restart, and a catalog
reload, since every load builds a fresh session state. On `preview.coo.ee` those fired **7–10 times
a day** (on 2026-08-17: three delivery-branch regenerations and four releases) against an
`m3-catalog` needing roughly **28 hours** of background rendering to warm its 10,120 targets. It had
never once had a window long enough to finish, which reads on `/status` as a `cached` count that
keeps returning to zero.

Pointing `--theme-cache-dir` at a durable directory adds a disk tier under the memory one. Memory
stays a 128 MB window onto it — a fully warmed catalog is several times that — so lookups fall
through to disk and promote, and `cached` counts both tiers.

Reuse is decided by a **fingerprint of what produced the pixels**, not by the cache key alone: the
content hash of the classpath the daemon renders with, the daemon variant, the render config, the
id-to-daemon routing, and the **render environment** — the JVM, the rasteriser shared objects and
the installed system fonts, none of which the classpath can reach. Deliberately *not* the tool
version: it moved on every release while holding still on the base-image bump it was supposed to
cover, so the environment it stood proxy for is keyed on directly instead. Each
`(system, fingerprint)` pair is its own directory, so a new catalog revision or a new base image
simply writes a new generation and reads none of the old one — invalidation is structural rather
than something a reader must remember to check. Generations nothing can read any
more are swept once the catalog pass finishes; a live set that exceeds `--theme-cache-max-bytes` is
reported rather than evicted, because deleting what is currently being warmed would just make the
optimizer render it again.

Because a fingerprint can only cover the inputs it was told about, the first optimizer pass
re-renders a small sample and compares it to what was adopted from disk. A mismatch discards the
whole generation — an input the fingerprint missed makes every entry under that name suspect. A
daemon that cannot answer yet verifies nothing rather than discarding anything.

The tier is **off by default and opt-in**, and unset does not mean off — `--theme-cache-dir none`
does. On the prebuilt image an unset value would derive a directory beside `catalogs.json`, which is
the durable `preview_config` volume, so the cache would quietly grow on the volume holding the
operator's catalog set and trust store. There is also deliberately **no temp-directory fallback**: a
cache thrown away with the container costs disk and render time to buy nothing, so where there is no
durable location the server runs memory-only and says so.

`preview.coo.ee` runs the **prebuilt image** profile, [`deploy/image`](https://github.com/yschimke/compose-preview-server/tree/main/deploy/image) — not the
from-source `deploy/vps` one. Its compose file mounts a dedicated `preview_theme_cache` volume at
`/theme-cache`, kept separate from `preview_config` for the reason above, so enabling the cache is a
one-line `.env` change:

```
SERVE_THEME_CACHE_DIR=/theme-cache
```

A named volume is what survives the container recreation the rolling update performs — replicas
overlap during that rollout and share the volume, which is why the sweeper spares generations young
enough to belong to the outgoing replica.

#### Telling a working cache from write amplification

A disk cache that is earning its keep and one that is doing I/O for nothing fill the volume at the
same rate. `/status.json` publishes the counters that separate them, in two places.

Store-wide, as `themeCache`: `generations`, `bytes`, `writes`, `hits`, `misses`, and
`generationsBySystem`. That last one is the churn detector — a catalog the box has only ever served
one way should have **one** generation on disk, and a count that climbs with every restart means
some input the fingerprint reads is unstable, so each process writes a fresh generation that nobody
will ever adopt.

Per catalog, on the `renderCache` row:

| field | what a bad value means |
| --- | --- |
| `hitRate`, `memoryHits`, `diskHits`, `misses` | hits over reads. A `hitRate` near zero with writes climbing is a cache nothing reads. |
| `withheld` | reads refused because the generation was adopted but not yet verified. Excluded from `misses` and from `hitRate`, so a cold start's low numbers are explainable rather than alarming. |
| `persisted.fingerprint` | the generation directory this catalog reads and writes. If it differs across two restarts that changed nothing, the **key** moved. |
| `persisted.adopted` | renders already on disk when this process opened the generation — the only evidence anything survived the restart. `0` after a restart that should have found a warm generation is the failure. |
| `persisted.writes` | renders written this process. Climbing while `adopted` stays `0` on every restart *is* the write-amplification case, stated in two numbers. |
| `persistenceOff` | this catalog has no disk tier and why (`launch descriptor unreadable`, `fingerprint unavailable …`). Absent when the server simply was not given a cache directory. |

The cache can also be filled **ahead of the first visitor** — an idle pass that walks each catalog's
`previews × declaredThemes` set and renders the missing entries — but that pass is **off by
default**. It is hundreds of daemon renders per catalog for pixels nobody has asked for, and on the
public box it is what turned a quiet server into a permanently busy one. The reactive half is where
the value was and is unchanged: a theme a visitor actually selects is cached on completion, so
re-selecting it is instant. Turn the eager pass on with
`-Dcomposeai.serve.themeOptimization=true`; when it runs, `/status` reports it per catalog
(`themeOptimization`: `waiting` / `running` / `paused` / `complete`, plus cached/remaining counts).

When enabled, it yields twice over — both learned from `preview.coo.ee`:

- **It never runs while catalogs are loading.** A box brings its catalogs up one at a time, and each
  load fetches a branch, resolves a live bundle's classpath and starts a render daemon. The idle
  clock counts *request* traffic, so a freshly-rolled server with no visitors yet looks perfectly
  idle — and the first catalog's optimizer would start hundreds of renders while the remaining
  catalogs were still loading, each loaded catalog adding another optimizer, until a slow enough
  daemon start is recorded as `livebundle-unavailable` and that catalog is degraded to baked PNGs for
  the life of the process. The whole startup pass (and any later refresh or admin registration)
  therefore reads as *busy*, so the optimizers stay parked until the catalogs are up.
- **Only one catalog optimizes at a time, server-wide.** Once loading ends every catalog's optimizer
  becomes runnable at the same instant; the background lane holds a single render permit, so they
  take turns instead of occupying every live seat, and a visitor's render is never queued behind
  more than one background one. The permit is taken per render, so a catalog that parks for traffic
  hands it straight to the next one.
- **Background slices leave a cold catalog primary cold.** Theme batches prefer the shared pool's
  disposable replicas, whose one-minute idle sweep closes their subprocesses and returns their memory
  between slices. The primary joins a batch only after foreground traffic has already warmed it, or
  when no background seat exists to open the first replica. A fair scheduler that eventually warms
  one non-reapable primary per catalog reached 17 resident daemons on the public box with no traffic,
  and that idle RAM kept the pressure gate closed against the optimizer that created it.
- **A catalog is resident for its lane, not for its backlog.** The pass worker does not end while a
  catalog has targets left — it loops through the quiet gate, takes a slice, re-queues — and the
  registry refuses to suspend a host whose `backgroundWorkActive` is set. Setting that flag for the
  worker's whole life therefore makes "this catalog is not fully optimized" mean "this catalog's
  daemon can never be released": measured, nine such residents at zero active streams,
  `MemAvailable` pinned at 14-21%, the pressure gate consequently holding, and the only progress left
  coming from the starvation cap's five-minute concessions — roughly a **ten-day** finish. The
  optimizer's own residency was what stopped the optimizer running. The flag covers only the slice a
  pass actually holds a lane for. A parked catalog is suspendable, loses its daemon on the ordinary
  idle sweep, and its progress is unaffected — the rendered PNGs live in
  `ServeSessionState.catalogThemeCache`, which is retained across suspend/resume precisely so they
  survive it.
- **Parked catalogs are resumed by the reaper, not by a visitor.** Re-entering a pass rides on
  `keepLiveWarm()`, which a presence heartbeat drives, so suspending an unfinished catalog on a box
  nobody is browsing would simply stop it. `ServeSessionRegistry.resumeIdleOptimizers()` runs after
  each suspend/reap sweep and brings back the longest-parked unfinished catalog — only while the
  server is quiet, and only as many as `ServeBackgroundWork.optimizerResumeSlots()` allows, since
  resuming costs a cold Android daemon (34-68s) and about a gigabyte for as long as the host stays
  up.
- **That budget is the free lanes plus one challenger, and the rotation depends on the plus one.**
  Bounding resumption at the *free* lanes alone starves every catalog that is not already resident:
  a pass returns its lane on a slice boundary and re-queues immediately, so every later sweep reads
  zero free lanes and the parked catalogs wait for an incumbent to **finish** — hours for a
  10,440-target catalog, possibly never. Admission's fairness orders catalogs *at the door* by who
  has gone longest without a lane, which only helps a catalog standing there, so one challenger is
  kept queued: it wins the next lane release ahead of the incumbent that just ran, and that incumbent
  is suspended in its turn. The rotation period becomes the idle window rather than a catalog's whole
  backlog, at the cost of one extra resident daemon. Candidates are ordered by **when they were
  suspended**, not by `lastAccess` — a catalog parked by the very sweep that then resumes has the
  oldest `lastAccess` of all, so ordering on that would resurrect whatever had just been parked.
  `themeOptimizer.hostSuspensions` / `hostResumes` on `/status.json` report the two sides:
  suspensions stuck at 0 with more unfinished catalogs than `lanes` means the residency rule is not
  firing, and resumes far outrunning `admissions` means catalogs are paying cold starts to queue
  rather than to render.
**When it isn't running, `/status` says which gate is holding it.** A pass must clear a quiet gate
before it starts: the whole server has to have been untouched for
`-Dcomposeai.serve.themeOptimizationIdleMillis` (60s by default). That gate reads
`ServeSessionRegistry.idleMillis()`, which answers *busy* — not a number — while a session holds an
open lease **and its holder is still doing something**.

That last qualifier is the fix for #4312. A viewer WebSocket holds a lease for the socket's whole
life, and reading any held lease as busy lets a single browser tab left open on a catalog pin it at
*busy* indefinitely whether or not anyone is looking — measured on the public box, eight consecutive
minutes with a lease held, one active stream and zero renders. Leases therefore come in two kinds:

- A **connection** lease (the viewer WebSocket) keeps its session resident unconditionally — the
  reaper must never close a live socket's host mid-connection — but stops suppressing the idle clock
  once its holder has been quiet for 30s (`ServeSessionRegistry.DEFAULT_LEASE_BUSY_MILLIS`,
  deliberately below the gate's own 60s window). Activity means the lease being taken, a client
  message arriving on its socket, or any request for that session. Interrupting a pass costs a
  returning visitor at most one render (`OPTIMIZER_YIELD_MILLIS`), which is why the trade is
  one-sided.
- A **request-scoped** lease (`withLeasedSession`, the default) counts as busy until it is released,
  however long that takes. A cold `/render` is 30-70s and a `/bundle.zip` can be longer, and keeping
  background work off exactly those is what the gate is for — ageing them out would report the box
  as quiet while it is still rendering for someone.

`--exit-when-idle` deliberately keeps the strict rule (`connectionIdleMillis()`): standing a
background pass down under an idle tab costs that tab one render, while shutting the process down
under it drops a live connection. A *leaked* lease therefore still holds the watchdog open and keeps
its session resident, even though it does not stand the optimizer down for the life of the process.
The per-catalog `themeOptimization` rows cannot show this: they say `paused` whether the box is being
politely quiet or the gate will never open again. Read `themeOptimizer` on `/status.json` instead:

- `serverIdleMillis` — the gate's input, or `null` for busy — against `idleThresholdMillis`, the
  quiet it must reach. The `/status` page prints the same comparison as **Theme optimiser gate**.
- `idleBlockedBy` — why it reads busy: `session-lease` (a lease is held *and active*;
  `daemons.busyLeasedSessions` names those holders, against `daemons.leasedSessions` for every
  session held resident — leases listed with none of them busy is an idle tab, not a stuck gate) or
  `catalog-load` (catalogs are still being fetched, which is the gate working as designed).
- Per catalog, `gateWaitMillis` accrues *while* a pass waits, not only once it is let through — so a
  gate that has never opened shows a climbing wait beside `turnsGranted: 0`, rather than the zeros
  that also describe a catalog with nothing left to do.

**Waiting at that gate costs nothing but a sleeping thread, and it cannot last forever.** Two rules
keep a shut gate from turning the feature off:

- **A pass waits for quiet *before* it takes an optimizer lane, never while holding one.** Waiting
  inside a lane converts "the box is busy" into "the first two catalogs own both lanes
  indefinitely" — which is precisely what happened: two passes held the two lanes for a whole
  uptime, blocked on quiet that a held lease meant could never arrive, while the other 16 catalogs
  were refused every 20s. A pass that yields mid-slice and cannot get its turn back within 30s
  (`OPTIMIZER_RESUME_WAIT_MILLIS`) also gives its lane back and re-parks at the gate, rather than
  idling on a lane through a busy stretch.
- **After ten minutes shut out, a catalog is granted one preview anyway**
  (`-Dcomposeai.serve.themeOptimizationGateCeilingMillis`, non-positive to disable). The grant is
  one preview wide and then the pass returns to the gate, so a genuinely busy box pays one preview
  per catalog per ceiling period instead of never filling the cache at all. Forced turns are
  counted separately as `turnsForced` (a subset of `turnsGranted`): a figure climbing there means
  the box never looks quiet and every bit of progress is the forced kind — a working cache and a
  broken idle clock. The ceiling does **not** override a pause, the pressure gate, or catalog
  loading; a daemon start starved during loading is recorded as `livebundle-unavailable` and
  degrades that catalog to baked PNGs for the whole process, which is much worse than a cold cache.
- **The host-pressure gate stops on one reading and resumes on another, and the gap between them is
  bounded.** Load, CPU and available memory each have a stop side (`0.85`, `0.85`, `0.15`) and a
  resume side (`0.60`, `0.70`, `0.25`); crossing a stop side halts admission at once, and only the
  signals that actually tripped have to return to their resume side, held for 30s, before it opens
  again. A reading can settle *between* the two — memory available 18% is neither at-or-below `0.15`
  nor at-or-above `0.25` — and hysteresis alone has no answer to that: nothing re-trips, so the
  reason degrades to a bare `host recovering`, and the quiet window never starts counting. Measured
  on the public box as a gate held for eight hours at 2% CPU with theme optimization stuck at 0.35%
  of its entries. So a hold during which **no** reading is over a stop threshold expires after
  `-Dcomposeai.serve.optimizerMaxRecoveryMillis` (10 minutes). Hysteresis is meant to delay
  resumption, not prevent it, and a bounded duty cycle — admit, maybe trip again, wait again — is
  the right failure mode for best-effort work where a permanent latch is not. A reading still on
  the wrong side of a *stop* threshold is untouched by the cap and holds the gate as long as it
  lasts — up to the starvation cap below.
- **A reading parked on a stop side is bounded too, by a duty cycle.** The dead-band cap above only
  covers a hold where nothing is over a stop threshold. The public box hit the other permanent
  latch: 17 resident render daemons on an 8 GB host keep `MemAvailable` at a steady 14-15%, so
  every sample re-trips the `0.15` memory stop, nothing ever "recovers", and theme optimization
  simply never runs — `/status.json` reporting `paused · memory available 15%` with `wear-m3` warmed
  to 5 of its 170 entries over a 15-hour uptime. A steady-state reading is the host's baseline
  rather than an emergency, so after `-Dcomposeai.serve.optimizerStarvationCapMillis` (30 minutes)
  the gate opens for `…optimizerDutyCycleMillis` (5 minutes), then holds again: hold, admit a
  slice, hold. The window matches the normal optimizer slice and comfortably outlives a cold
  Android daemon warm (34-68s); the former 60-second window was often spent entirely warming, so
  its first per-batch pressure check closed the pass before it wrote one cache entry. The exception
  is a genuine emergency — memory available under
  `…optimizerDutyCycleFloorMemoryAvailableFraction` (`0.05`) never duty-cycles, because slow
  progress is not worth an OOM-killed replica — and neither does a host whose memory reading is
  *missing* (`/proc/meminfo` unreadable while load and CPU still are), since an unverified floor is
  not a cleared one. A signal that was not already holding crossing its stop threshold closes an
  open window immediately (measured against the previous sample, so a signal that tripped earlier in
  the same hold and spiked again still counts), so the concession never covers pressure it did not
  answer for. Set either the cap or the window length to `0` to restore the permanent latch.
  `/status.json` publishes `themeOptimizer.pressure.heldMillis`, `…dutyCycleUntilEpochMillis` and a
  cumulative `…dutyCycles`, and the status page's gate row says `duty cycle` beside the reading that
  is still holding — a box running on the cap is making progress *despite* pressure, not because it
  cleared.
- **The thresholds themselves are tunable**, because what counts as constrained is a property of
  the host: `-Dcomposeai.serve.optimizerStopMemoryAvailableFraction`,
  `…optimizerResumeMemoryAvailableFraction`, and the matching `…StopLoadPerCpu` /
  `…ResumeLoadPerCpu` / `…StopCpuUtilization` / `…ResumeCpuUtilization`, plus
  `…optimizerResumeQuietMillis` and `…optimizerSampleIntervalMillis`. Ratios outside `0.0..1.0` and
  negative durations are ignored as typos. Worth setting when the box's *steady state* sits below a
  resume threshold — 17 resident render daemons hold enough memory to park the public box near 18%
  available, which puts the default `0.25` resume bar under the baseline and makes a permanent
  latch on the first transient dip the expected outcome rather than a surprise.

The grid is serial by default. Selecting an app-declared theme asks the server for a fixed,
60-second page lease; at most one page server-wide receives a burst, clamped to five workers and
the server's render-slot count. Other pages remain serial, queue completion/page exit releases the
lease early, and catalog replacement invalidates it because the grant is bound to that host
instance. This burst changes admission only: the app/catalog still owns its bounded LRU pool of
preview-scoped daemons.

The individual preview's **Appearance → Theme** select uses that same axis: **Day (Default)** and
**Night (Default)** map to the ordinary `uiMode` override, while each declared theme maps to
`themeProvider` and therefore supplies its own day/night palette. A declared choice is restored when
navigating from the catalog even when the destination id contains a baked `__light` / `__dark`
fallback token.

![Unified preview Theme selector](images/serve-viewer-unified-theme.png)

![Catalog theme selector (light)](images/serve-catalog-themes-light.png)

![Catalog theme selector (dark)](images/serve-catalog-themes-dark.png)

### A Light / Dark chip is a taster of the theme it selects

Each baked chip pins its **own** `color-scheme`, which re-resolves every `light-dark()` pair in the
token layer — including the served catalog's own palette — in that chip's mode. On `/wear-m3/` the
Dark chip is painted in wear-m3's near-black and cyan and the Light chip in its light projection,
whichever way round the page itself is, so the pair reads as two swatches of one system rather than
two labels. Two identical pills differing only in their word would cost a click and a wait to answer
"what does Dark actually look like here?"; this costs nothing — no extra data, no render, one
property per chip.

![Before and after: two identical pills, then each chip painted in the theme it selects, in both page modes](images/serve-theme-chip-taster.png)

Selection is marked with a **ring** rather than by swapping the fill — the fill *is* the swatch, so
replacing it would hide the theme at the moment you picked it.

Only the baked light/dark axis is tasted. **Default** and an app-declared `theme:<providerFqn>` chip
keep the plain outlined pill, because the page has no token set for either: a declared theme's
palette (and its typeface — a `@ThemeCatalog` is free to swap the type scale) isn't published yet.
[design-parity#307](https://github.com/yschimke/design-parity/pull/307) added the export side —
`themes/<theme>.dtcg.json` per declared theme, listed in `catalog.json` — so what remains is the
driver collecting each theme's resolved tokens and this server painting the remaining chips from
them. Inventing a swatch for a theme whose palette we don't have would be a guess at the one thing
the chip claims to show.

## Long-press a card for a live session, in place

The Theme control above re-renders the grid's *pixels*. Sometimes what you want is the component
itself — pressed, dragged, scrolled — and until now that meant opening the viewer and flipping its
**Live preview** toggle. **Holding a card** on the catalog grid does it where you are: the card's
preview starts streaming from the session's render daemon inside the card, and everything you do to
it goes to the real composition.

| Before — baked thumbnails only | Hover — the affordance | Held — a live session in the card |
| --- | --- | --- |
| ![A catalog grid of baked thumbnails](images/serve-catalog-live-before.png) | ![A catalog card showing the "hold for live" affordance](images/serve-catalog-live-hint.png) | ![The same card streaming from the daemon, outlined and badged "live"](images/serve-catalog-live-card.png) |

What the gesture does, and what it deliberately doesn't:

- **The card is the stage.** A `<canvas>` is mounted as an absolute overlay on the thumbnail's slot
  (the same trick the viewer uses), seeded with the thumbnail's own pixels so there is no blank
  flash while the socket comes up, and the daemon's frames paint over it. The card keeps its exact
  geometry either way — a live frame whose dimensions differ from the baked thumbnail scales into
  the same box rather than resizing the grid under you.
- **Input reaches the composition.** Pointer presses, drags (multi-touch included) and wheel/rotary
  scroll are forwarded as image-natural pixels over the same `/ws/<previewId>` lane the viewer's
  Live toggle opens — so it is one protocol, one seat budget, one set of close codes, not a second
  live implementation.
- **One card at a time.** A live seat *is* a render daemon and a catalog is commonly 80+ cards, so
  starting a session ends the previous one. `Escape`, a press anywhere off the card, or leaving the
  page ends it too.
- **It appears only where it would work.** A card takes the gesture when the session offers the
  stream lane **and** that preview has a daemon twin behind it — the same two conditions the
  viewer's Live toggle answers to. A baked-only catalog's cards are the plain links they always
  were, with no affordance and no script loaded at all. On a box that gates live lanes behind
  GitHub, the press answers with the sign-in rather than a socket that would close `1008`.
- **A tap is still a tap.** The press has to be held past ~half a second, without drifting, before
  it means "go live"; a tap opens the viewer, a drag scrolls, and a right-click is left alone.
  `L` on a focused card is the keyboard equivalent, since a long press is a pointer gesture.

Long-pressing under a selected app-declared theme keeps that theme: the socket carries the same
`themeProvider` the grid is showing, so the live session opens on the palette on screen rather than
snapping back to the catalog's baked one.

## The chrome is Material 3

The server exists to show Material design systems, so the page around them is one too. The web
chrome is built on **Material 3** (Material You) — the same design language `@material/web` ships —
expressed as a token layer at the top of
[`serve.css`](../cli/serve/src/main/resources/ee/schimke/composeai/cli/serve/assets/serve.css): the
`--md-sys-color-*` role set (the primary/secondary/tertiary/error families, the surface-container
ladder, the outline pair), the shape scale, the six elevation levels, the state-layer opacities, the
motion easings, and the type scale. The `--cp-*` properties the sheet was already written against
are now **aliases onto those roles** rather than a second palette, so there is exactly one place a
colour is decided.

Nothing is imported to do it. A published artifact is served under a strict CSP with no CDN and no
web-font fetch, so the M3 **baseline** scheme is inlined rather than pulled from a package, and
Roboto is asked for but never downloaded — the stack falls back to the platform UI face where it is
absent.

What changed on screen, component by component: cards became M3 *elevated cards* (tonal fill,
elevation 1 at rest, rising to elevation 3 with a `primary` state layer under the pointer — no
keyline); the section tabs became M3 *primary tabs* with a 3dp active indicator; every chip and
toggle took M3's selected language (a `secondary-container` tonal fill instead of a tinted border);
the filter field became an M3 *search bar*; panels (about, provenance, override groups, the export
card, the component drawer) became *filled cards* separated from the page by tone rather than by a
1px border; and focus is M3's own 3dp `secondary` indicator everywhere.

| Before — the built-in indigo shell | After — Material 3 |
| --- | --- |
| ![The front door before Material 3](images/serve-material3-home-before.png) | ![The front door in Material 3](images/serve-material3-home-after.png) |
| ![A catalog page before Material 3](images/serve-material3-catalog-before.png) | ![The same catalog page in Material 3](images/serve-material3-catalog-after.png) |
| ![The viewer before Material 3](images/serve-material3-viewer-before.png) | ![The viewer in Material 3](images/serve-material3-viewer-after.png) |
| ![A catalog page on a dark surface, before](images/serve-material3-catalog-dark-before.png) | ![The same page in Material 3's dark scheme](images/serve-material3-catalog-dark-after.png) |

The dark scheme is the M3 baseline's own dark half. Because the aliases are `var()` references, it
re-declares only the **roles** rather than a long list of per-rule dark overrides. What survives is
what a token layer genuinely cannot express: the **semantic** colour pairs (trust badges,
good/warn/bad scores, the code/design parity lanes, the live-lane green), which are literal by design
because they must mean the same thing in every design system — they keep M3's
*container / on-container* relationship but not its palette.

The next section is why the role family matters as much as the alias family.

## The page wears the catalog's own palette

The Theme selector above re-renders the *previews*. The **page around them** is themed from the same
place: every `design-artifacts/<system>` branch publishes a `tokens.dtcg.json` beside `catalog.json`
(the W3C DTCG projection of the resolved `MaterialTheme.colorScheme` the catalog was rendered with,
lifted from the render's `compose/theme` data product), and the server projects it onto the CSS
custom properties the site chrome is painted from. So `/wear-m3/` is framed in Wear M3's cyan on its
own near-black surface, `/jetnews/` in JetNews's crimson — instead of every design system arriving
inside the same fixed baseline shell.

The projection covers **both** families the token layer declares — the `--md-sys-color-*` M3 roles
*and* the `--cp-*` aliases — produced together from the same resolved values. Emitting only the
aliases would leave everything painted from a role (a tonal chip, a state layer, an error container)
stuck on the M3 baseline scheme while the rest of the page re-themed. `ServeThemeCss` derives the
roles from the values it has already contrast-checked rather than reading the token file twice, so
the two families can never disagree about the same colour; a test asserts both that every role the
sheet declares is themed and that the overlapping ones match exactly. The roles the chrome has no
alias for — the secondary/tertiary/error families and the container ladder — come from the catalog
when it publishes them **and** the mode being painted is the one it baked, and are derived
otherwise, so a light-first catalog never paints a light error container onto a dark page.

| Before — one fixed chrome for every system | After — `/jetnews/` in JetNews's own palette |
| --- | --- |
| ![The viewer in the built-in indigo chrome](images/serve-catalog-palette-before.png) | ![The same viewer painted from jetnews's tokens.dtcg.json](images/serve-catalog-palette-after.png) |

![The wear-m3 catalog on its own near-black surface, in its own cyan](images/serve-catalog-palette-wear.png)

It is a **sync**, not a second palette to maintain: re-publishing a catalog with a new brand colour
re-themes its pages on the next catalog refresh, with nothing to edit in the server. A catalog that
publishes no tokens (or an unfetchable / unparseable file) simply keeps the built-in chrome — every
failure mode is the same non-event.

Two details make it behave under a real visitor's settings:

- **A catalog bakes one mode; a visitor arrives with their own.** The emitted CSS declares both. The
  **matching** mode gets the full sync (surfaces, text and borders from the catalog's `surface` /
  `onSurface`, plus its `surfaceContainer*` ladder when it publishes one, and its accent family);
  the **opposite** mode keeps the built-in neutrals for that mode and takes only the accent family.
  A dark-mode visitor browsing a light-first catalog therefore gets a dark page in the catalog's
  brand colour, not a light page.

- **Nothing themed is allowed to become unreadable.** Every colour that ends up carrying text is
  pushed to a minimum contrast ratio against what it sits on, so a low-contrast brand colour is
  deepened (or lightened) until it reads rather than being taken literally. What is *not* themed is
  as deliberate: the trust badges and good/warn/bad scores stay literal because they mean the same
  thing in every system, and so do the sticker stages — a light-rendered sticker keeps its white
  backing and a dark-rendered one its dark backing, since those are pinned to the render's theme,
  not the page's.

## The page follows the theme you picked — Settings › Page theme

The palette above says *which colours*; this says *which mode*. Selecting **Dark** in the catalog's
Theme control (or opening a `?theme=dark` link someone shared) now paints the **page** dark too,
instead of handing a dark grid to a light shell — the one combination nobody picked.

| Before — **Dark** picked on a light machine | After — the page follows it |
| --- | --- |
| ![A dark grid framed by a light page: the chrome ignored the Dark chip and stayed on the OS preference](images/serve-page-theme-before.png) | ![The same landing with the chrome, the catalog palette and the badges all dark](images/serve-page-theme-followed.png) |

It is **optional, and it is a setting** rather than another control in the toolbar — a standing
preference, answered once, that applies to every catalog and every page. The header's **Settings**
menu holds it:

- **Match the preview theme** (default) — an explicit Light/Dark pick pins the page to that mode.
- **Follow my system** — the previous behaviour: the page stays on `prefers-color-scheme` whatever
  the previews are showing. Somebody who keeps their machine dark all day sets this once.

![The Settings menu with Page theme set to "Follow my system" — the grid on its dark renders, the page back on the OS preference](images/serve-page-theme-setting.png)

Only an **explicit** `light` / `dark` moves the chrome. `Default` and an app-declared
`theme:<providerFqn>` carry no light/dark axis — a declared theme is a palette, not a mode — so they
leave the page on the visitor's OS preference rather than guessing. The choice is not carried in the
URL either: a shared link describes the previews, not the reader's chrome preference. Resolution
order matches the theme itself — `?theme=` / `?uiMode=` on the URL first, then the catalog's
remembered choice — and it is applied by a pre-paint script in the page `<head>`, so a page opened
under `?theme=dark` never flashes light first.

Back and Forward carry it too: every pop path restores its theme by assigning the control's value,
which fires no `change` event, so each one hands the restored choice over explicitly — otherwise
Back from Dark to a Light entry re-rendered the preview light inside a page still pinned dark.

Mechanically the whole feature is one CSS property. `serve.css` and the emitted catalog palette both
write every mode-dependent value as a **`light-dark(<light>, <dark>)` pair** instead of a `:root`
block plus a `prefers-color-scheme` block, so pinning the mode is `color-scheme: dark` on `<html>`
(`.cp-scheme-dark`) and the chrome, the catalog's palette and the semantic badges all re-resolve
together. With neither class set the declared `light dark` pair defers to `prefers-color-scheme`
exactly as the media query did, which is what the setting turns back on — and what a no-JS client
gets.

That rewrite also fixed a latent bug it made visible: the light scheme's elevation shadows were
written as `rgba(var(--md-sys-elevation-shadow), 0.3)` over `--md-sys-elevation-shadow: 0 0 0`, which
is invalid legacy `rgba()` syntax, so **every M3 shadow in light mode computed to `none`**. Cards,
sheets and the viewer stage had been flat on a light page since the token layer landed; they are not
now.

![Light-mode cards before and after: flat, then carrying M3 elevation level 1](images/serve-elevation-shadow-fix.png)

## Reporting a bad render

Every viewer page carries a **report an issue** link beside its "source" link. It opens a
**prefilled GitHub new-issue form** against the repo that owns the preview, carrying the facts a
triager would otherwise have to ask for: the design system, the preview id, the source file, which
catalog build was on screen (`repo@branch` + the compose-ai-tools version that rendered it), a deep
link to the viewer, and the `/render` PNG **at the overrides in force when the link was clicked** —
the viewer keeps the prefill current as the knobs, theme and size change.

Mechanically it is a **GET form**, not an anchor: keeping the prefill current means writing page
state into it, and writing a page-derived string into an `href` is a navigation sink (a
`javascript:` URL there would execute). The form's action is a server-rendered literal the JS never
touches, the live render URL only ever lands in a hidden input's value, and the browser does the
query encoding on submit — so there is no sink to guard.

| Before | After |
| --- | --- |
| ![Viewer title with only a source link](images/serve-viewer-report-issue-before.png) | ![Viewer title with source and "report an issue"](images/serve-viewer-report-issue-after.png) |

![The same row on a dark catalog](images/serve-viewer-report-issue-after-dark.png)

**Which repo it files against** is the catalog's **source** repo (the Kotlin the preview is declared
in — `catalog.json`'s `source.repo`), falling back to the delivery repo and finally to
`yschimke/compose-ai-tools`, whose renderer produced the pixels either way. A source repo that is a
fork is still the right target: that fork is where the preview code that misrendered lives.

**The render is embedded, and a paste is still offered.** The body carries the render as a markdown
image (`![…](…/render/<id>.png?…)`), so GitHub shows the pixels inline and a triager sees the
problem without clicking anything. That embed is a **live** render, though: it re-renders against
whatever the catalog is when someone reads the issue, so it can drift away from what the reporter
saw. The template says so, and still asks for a paste — **Copy PNG** (on the *Export* line)
puts real `image/png` bytes on the clipboard rather than a base64 `data:` URI, so one Ctrl-V/Cmd-V
uploads the exact pixels to GitHub's own CDN, where they stay put. Browsers without `ClipboardItem`
fall back to the data URI.

**The embed appears only when GitHub can actually load the URL**, which takes two things.
*Reachable*: an inline image is fetched by GitHub's camo proxy, not by the reader's browser, so it
must be reachable from the public internet over HTTPS — a `compose-preview serve` on
`http://127.0.0.1:8080`, a box on a private LAN, or plain HTTP is not. *Answerable*: the render lane
must serve the URL **without a session token**, because the token is stripped from everything that
reaches an issue body. A token-gated (`--public` off) server 404s that tokenless request however
public its hostname is, so its reports keep the `[PNG at these settings](…)` link form too. Both
conditions are evaluated against the server's own external URL and mode, so the viewer's live
re-substitution can never turn a working image into a broken one.

**The server never files the issue itself**, and asks for no extra OAuth scope to offer this. The
auth cookie holds only a login and a repo-access verdict — [the OAuth token is discarded after the
check](#github-auth-for-live-lanes) — so filing server-side "as the visitor" would mean holding user
tokens on a public box. Their browser is already signed in to GitHub, so the prefilled link files
under their own identity with nothing to custody. When the box *does* know the visitor's login it
names it in the link's tooltip ("File an issue on `owner/repo` as @login"); signed out, the flow
still works, because GitHub prompts for sign-in on the issue form.

A token-gated (`--public` off) server strips its **session token** from both URLs in the body — that
token is the capability to drive the server, and an issue is public.

## Reporting a bug in the server itself

The report above is about a **preview** and goes to the project whose Kotlin declares it. A bug in
the *server* — a knob that does nothing, a render that 500s, a page that draws wrong, a catalog that
will not load — has no such owner, and filing it against a catalog's tracker sends it to people who
cannot fix it. So the footer of **every** browser-facing page (the front door, `/status`, a 404, a
catalog landing, a viewer) carries a second affordance, **report a bug**, sitting beside the build
number it is a bug in. It always files against `yschimke/compose-ai-tools`.

| Before | After |
| --- | --- |
| ![Footer with source and /version only](design/evidence/serve-report-bug/serve-footer-before.light.png) | ![The same footer with "report a bug" added](design/evidence/serve-report-bug/serve-footer-after.light.png) |

It opens **`/report-bug`**, a page rather than a straight jump to GitHub — because a server report
carries things nobody is looking at. The per-preview report can be one click: its whole body is
already on screen (a preview id, the overrides in the URL bar, a render). A server report carries
the JVM the HTTP server runs on, which catalogs failed to load, and what the render lanes have been
doing, none of which appears on any page. Posting that to a public tracker, in the reporter's name,
without them having read it, is not something a footer button should do. So the page's job is to
**show the report before it is filed** — the same facts, grouped, with the exact markdown underneath
— and the button then files what is on screen.

![The bug-report page](design/evidence/serve-report-bug/serve-report-bug.light.png)

**What it carries.** *Server*: the running build, whether the box is public or token-gated, uptime,
and the JVM + OS **the HTTP server itself runs on** — labelled `Server JVM` / `Server OS`, and
deliberately not called "the render JVM": a project whose `daemon-launch.json` names a `javaLauncher`
renders on that child JDK instead, so claiming this row described the renderer would file a failure
under the wrong runtime. *Page*: the path the visitor came from, and — when
that path names one — the design system, the preview, the catalog's `repo@branch` and the
compose-ai-tools version that produced it, its trust verdict, its render lane, and any degradation
in force. *Catalogs not loaded* and *Recent failures*: the same load errors and daemon/render
failures `/status` reports, merged newest-first and capped at eight so the body stays readable.
*Browser*: user agent, viewport, device pixel ratio, and **two** colour schemes — the one the
reported page was painted in and the visitor's OS preference — filled in by their own browser. Those
are the facts the server cannot observe, and the ones a "draws wrong" report turns on. The two
schemes are reported separately because they disagree exactly when it matters: a catalog that pinned
dark chrome on a light OS is otherwise labelled `light`, hiding the condition needed to reproduce
the bug. The page's scheme is captured **on that page** (the footer form carries it), since
`/report-bug` has a scheme of its own and cannot recover it afterwards.

The render the report carries is the one the visitor was actually looking at: the override query on
the page they came from (`?uiMode=dark`, a device, a font scale — the viewer rewrites it live as the
knobs move) is normalised and re-applied to the `/render` URL, so the embedded PNG is the render that
prompted the report rather than the component's default.

**The screenshot is two-sided, and the embedded render is labelled as what it is.** When the
reporter came from a viewer the page shows that preview's render and the body carries it (embedded
when the host is publicly reachable, linked otherwise — the same two conditions as above). That
covers "the render is wrong". It does not cover "the page is wrong", which is most server bugs, so
the body's **Screenshot** section is a paste slot, first, and the render sits under it as **Base
render** — never as "the screenshot". A report from the focused comparison carries **both**
panels that page drew, under *Reference and render*. See [Reporting what you can actually
see](#reporting-what-you-can-actually-see) for why that distinction is load-bearing.

**Gating and safety.** `/report-bug` is gated exactly like `/status` (open in `--public`, else
token-required), because it reports the same catalog-load and daemon-failure detail. The page the
visitor came from is sent by the footer form as a `from` field and accepted only as a **same-origin
absolute path** — no scheme, no protocol-relative `//`, no fragment, no control characters, length
capped — and the preview it names is resolved by **matching an existing preview id** rather than
being trusted as one. Anything that fails costs the report a row and nothing else. The session token
is moved out of `from` into its own field by the page script and stripped again server-side: it
reaches this server, never the issue body.

**Which session the reported page belonged to** is resolved three ways, most specific first: a
top-level site publishes one system and *is* the answer; a `/{system}/…` path names it; and a
root-form viewer (`/p/Red` — the ordinary shape on a plain `compose-preview serve`) names none, so
its `?session=` is used, else the default session. A catalog whose daemon has since gone idle is
still reported from the registry's last-known snapshot rather than being treated as absent — its
provenance, trust and preview list are facts a suspension cannot change, and its render lane is
reported honestly as `suspended (idle)` instead of being mislabelled as baked.

### Opening the Figma node a preview is specified by

When the served catalog publishes a **Figma-backed design reference** for a preview, the viewer adds
a third link to that row: **figma spec**, opening the file focused on that exact node.

| Before | After |
| --- | --- |
| ![Source and report an issue](images/serve-viewer-figma-spec-before.png) | ![…plus a figma spec link](images/serve-viewer-figma-spec-after.png) |

![The same row on a dark catalog](images/serve-viewer-figma-spec-after-dark.png)

Nothing new is published to make this work. A producer that keeps a `design-map.json` already emits
its Figma entries into `references/index.json` as `source.provider = "figma"` plus a
`figma:<fileKey>/<nodeId>` handle, and the server already keeps those fields — this only turns the
handle into a URL (Figma's URL form spells a node id `73-6` where the map and the API use `73:6`).

**It appears only when the catalog names a spec.** A preview whose reference is an HTML export or a
plain PNG — and every catalog that publishes no references at all — gets no link rather than a guess
or a dead one. Today that means a handful of meshcore-mobile screens; `compose-m3` and `wear-m3`
publish no Figma references, so their viewers are unchanged.

**The server still never talks to Figma.** `source.uri` remains informational: the browser
navigates, nothing is fetched, and no Figma credential exists anywhere in `serve`. Because a catalog
is third-party data, the handle is parsed strictly and the URL assembled from a literal origin plus
a validated file key and node id, so a catalog declaring `javascript:…` resolves to no link at all
rather than an attacker-chosen href on the viewer page.

**Posting a comment from here would be a different feature**, and a much larger one. Figma has no
prefilled-comment URL — the equivalent of GitHub's `issues/new?body=` — so it would mean calling
`POST /v1/files/:key/comments` with a real Figma credential: either a server-held token (every
comment authored by one bot account, and a public box holding write access to your design file) or a
per-visitor Figma OAuth flow (a second token to custody, which is exactly what the GitHub path
avoids). Figma comments also carry no image attachments, so the "paste the render" trick above has
no equivalent there.

### Putting the spec on the stage beside the players

The link above sends you to Figma. The **Spec lane** keeps you here: when the catalog publishes a
design reference for a preview, the viewer's renderer row grows a chip named after the design tool
("Figma"), beside the renderer combo rather than inside it — the combo chooses *which player draws
the code*, and this chip offers *what the design says*, which is a different question and gets its
own top-level control. It is a toggle like the Live chip: pressed while the spec is on the stage,
one click back to the render.

| Before | After |
| --- | --- |
| ![The renderer row with no spec lane](images/serve-viewer-spec-lane-before.png) | ![…plus a SPEC group with a Figma chip](images/serve-viewer-spec-lane-chip.png) |

Pressing the chip swaps the imported reference onto the stage in place of the render, flips the
corner badge to `◇ Figma`, and labels the lane "imported design spec — not a render" — the render is
one press away again, which is what makes flipping between the two a comparison rather than a
navigation. `view diff →` beside the chip steps into the focused
[Reference / Diff / Actual](#design-references-and-ui-mocks) page for that exact mapping.

![The imported spec on the stage](images/serve-viewer-spec-lane-open.png)

![The same lane on a dark catalog](images/serve-viewer-spec-lane-open-dark.png)

The lane is bookmarkable (`?mode=spec`) and Back/Forward-able like every other lane, and while it
owns the stage the override controls are disabled: no device size, locale or theme re-points a
fixed imported raster, so they would be dead knobs rather than useful ones.

**Still nothing is fetched from Figma.** The raster is the catalog's own canonical, inert PNG,
served by this box from `/reference/<id>.png` — the same bytes the comparison page scores against.
The lane is therefore provider-neutral: a reference imported from a committed PNG bundle, an HTML
export or Stitch gets the same chip (labelled `Spec` rather than `Figma`), and a catalog that
publishes no references gets no lane at all.

### Diffing the spec without leaving the viewer

Flipping between the render and the spec is a weak instrument. It answers *are these different?*
only by asking the eye to hold one frame while looking at the other — which finds a wholesale colour
change and misses the 4dp of padding that is usually the actual bug. The focused
[Reference / Diff / Actual](#design-references-and-ui-mocks) page has the real instruments, but
reaching it means leaving the viewer, and with it the overrides, knobs and theme that produced the
render worth comparing.

So the instruments come to the lane. While the Spec lane is up, a segmented group beside the
renderer picker offers four ways to look at the same pair, one click apart, with the match score
beside it:

| View | What it shows |
| --- | --- |
| **Spec** | The imported reference alone — the lane's original behaviour, one click away. |
| **Diff** | The magenta delta map: where, exactly, the two disagree. |
| **Triptych** | Spec, diff and render side by side — the shape the focused comparison page is built around, and **the view the lane opens on**. |
| **Slider** | One frame, wiped between spec and render, with a draggable seam — the alignment instrument. |

![Triptych: spec, diff and render side by side](images/serve-viewer-spec-triptych.png)

![The magenta delta map alone](images/serve-viewer-spec-diff.png)

![The wipe, seam at 50%](images/serve-viewer-spec-slider.png)

![The same triptych on a dark catalog](images/serve-viewer-spec-triptych-dark.png)

Every surface comes from **one normalisation pass**: each side is cropped to its content box and
redrawn into one shared pixel space before anything is compared, the same treatment the focused
page's score uses. A reference exported at a different scale — or with different padding — than the
render therefore lines up here instead of reading as a total mismatch, and the diff, the three
panels and the wipe are all in the same coordinates.

The comparison runs against **the bytes already on the stage**, not a fresh render: the viewer hands
the spec lane the blob it fetched for the current controls, so entering the lane costs no second
render (an override-bearing render is `no-store`, so re-fetching would re-render and could race the
daemon's shared override state) and the score describes exactly the frame the visitor was looking
at.

Entering the lane is someone asking how the render and the reference compare, so the lane opens on
the **triptych** rather than on the reference alone — the question is answered on arrival instead of
a click later. The chosen view rides the URL as `?specView=spec|diff|slider` alongside `?mode=spec`,
so `…/p/<id>?mode=spec&specView=slider` is shareable and Back returns to the view you came from. The
triptych is the value the URL leaves unsaid, so a link that names no view opens on it; a link to the
plain reference carries `?specView=spec`.
`spec diff →` beside the group still steps out to the focused page when the annotation layers or the
opacity overlay are what you want.

## Reporting what you can actually see

Two reports, two trackers, and until recently the only place that said so was the report page —
which you reach *after* choosing. That is [#4261](https://github.com/yschimke/compose-ai-tools/issues/4261)'s
neighbourhood, and both halves of it are the same mistake: a report that shows a picture of
something other than what the reporter was looking at, filed in a tracker that may not own it.

**A floating launcher, on every page.** Bottom-right of every browser-facing surface is a small
**Report a problem** button. Its panel names both destinations in the reporter's own terms:

- *Something is wrong with this **preview*** — wrong colours, a state that is missing, a spec that
  does not match. It goes to the **catalog's** repository, and the panel names it. Offered only on
  pages that carry the per-preview affordance; pressing it opens that form in place and focuses its
  Summary field rather than starting a second report.
- *Something is wrong with the **preview server*** — the page, a control, a render that failed. It
  goes to `yschimke/compose-ai-tools`, and opens `/report-bug`.

**The comparison wall files against the catalog too, page-scoped**
([#4289](https://github.com/yschimke/compose-ai-tools/issues/4289)). `/<system>/compare` carried no
per-preview affordance, so the launcher's catalog half had nothing to point at — and, because
`.cp-fab-choice`'s `display: grid` out-specified the UA's `[hidden]` rule, the entry was drawn
anyway: an offer that named no repository and did nothing when pressed, on a page whose whole
subject is a catalog's fidelity. The rule is now `[hidden]`-aware, so a page with no catalog report
shows the server half alone, and the wall has a report of its own. It names the **page** rather than
a preview — the wall shows every comparable component and singles out none — so the body carries the
page URL with the lane its `?format=` selects, the catalog build and the tool version, under a
*Which page* table with no `| Preview |` row and no parity-locator fence. One row's own defect keeps
the better route it already had: its reference opens the focused Reference / Diff / Actual page,
whose report names that exact preview and reference. Before/after in
[`docs/design/evidence/compare-wall-catalog-report`](design/evidence/compare-wall-catalog-report/README.md).

**And so does every other catalog surface** ([#4704](https://github.com/yschimke/compose-ai-tools/issues/4704)).
The wall's page-scoped report was the wall's alone, so the same hole stayed open on the surfaces a
design reviewer actually spends their time on: the catalog **landing** grid, the **pages** index, a
**design page**, and the **motion** browser. A report filed from a Figma sheet whose components draw
the wrong thing went to the preview server, which does not own any of it. All four now carry the
same page-scoped report — the page URL, the catalog build, the tool version, no `| Preview |` row —
under the identity line, and the launcher's catalog half is offered on them by name. Before/after in
[`docs/design/evidence/catalog-report-every-surface`](design/evidence/catalog-report-every-surface/README.md).

The **Catalog mode** viewer and landing keep the catalog report too. That mode drops the developer
affordances around it (the source link, the playground, the revision menu) and it carries neither
the site footer nor the floating launcher — so with the report stripped as well, a visitor in the
streamlined component browser had **nowhere at all** to say that a component draws the wrong thing.
That is backwards: Catalog mode is the presentation a design reviewer is handed, and a reviewer is
exactly who the catalog tracker is for. The report is the one affordance that stays; its row
neighbours are still Dev-only, and it is the inline "report a catalog issue" disclosure rather than
the launcher, which stays out of that mode with the rest of the site chrome.

The footer entry stays where it was, renamed **report a server bug**, and the per-preview link is
now **report a catalog issue**: both used to be called "report an issue" / "report a bug", a click
apart, with nothing on either saying which tracker it meant. The launcher floats because the
surfaces where something looks wrong are tall — a viewer stage, a grid of two hundred cards, a
design page — and the footer is several screens from the thing being complained about, which is the
one moment the page is still in the state that produced the bug.

**Why the embedded render was never the screenshot.** `/render/<id>.png` is the only picture of a
preview this server can produce. Everything else the viewer shows is composed **in the browser** out
of several artefacts — the spec lane's triptych, diff and wipe, the exploded stack, the Remote
Compose canvas, the inspection overlays, a lane that failed with an error where the render should
be — and none of those has a URL to embed. So a report filed from the triptych arrived showing an
ordinary single render: a picture that contradicted its own complaint. Two changes:

- The body now leads with an empty **Screenshot** slot and puts the PNG below it under **Base
  render**, with the view named — *Base render — you were on the design spec (triptych)*.
- A **View** row joins the Page table, read out of the reporter's own address bar (`?mode=`,
  `?specView=`, `?exploded=`) rather than from what the server rendered, because the viewer rewrites
  those as the visitor moves between lanes. Only values this server's own viewer writes are
  accepted; anything else is dropped rather than echoed into a public issue.

**…but one of those views is two images the server *does* serve**
([#4765](https://github.com/yschimke/compose-ai-tools/issues/4765)). The focused
Reference / Diff / Actual page draws a design reference, a browser-composed diff, and a render — and
two of those three are ordinary URLs on this box (`/reference/<id>.png`, `/render/<id>.png`). A
report filed from it nevertheless carried the render alone, so an issue whose whole complaint was
"these two disagree" opened showing one of them: `yschimke/wear-m3-catalog#144`, a picture that
answered a question nobody had asked. Both reports now carry the **pair** from the pages that have
one — a two-cell markdown table in the issue body, which GitHub lays side by side, and the same two
panels in the report page's own preview:

| Filed from a viewer | Filed from the comparison |
| --- | --- |
| ![Base render alone](design/evidence/report-comparison-pair/before-base-render.png) | ![The reference and the render, side by side](design/evidence/report-comparison-pair/after-pair.png) |

The **diff** panel is the one that still cannot come along: the browser composes it out of those two
images, so it has no URL, and the prose under the pair says so rather than repeating the general
"anything the browser composes" caveat — knowing *which* panel is missing is what tells a reporter
whether a capture is still worth taking.

Which reference goes in is settled by the reporter's own URL, never picked by the server. The
comparison names its pair in the path and query (`?reference=`, else the preview's first), and a
`?reference=` naming one the preview does not have is that page's own 404 — so the report shows no
pair rather than one the page never drew. The viewer's spec lane is offered the same treatment,
because its default source *is* that first reference, but only where the catalog declares no second
source to switch to: the picker's choice lives in the DOM rather than the address bar, and a server
that guessed it would be making exactly the claim the **View** row exists to avoid. Every other page
keeps the base render alone. Captures and the reasoning:
[`docs/design/evidence/report-comparison-pair`](design/evidence/report-comparison-pair/README.md).

**And a capture tool, because the pixels have to come from the browser.** GitHub's new-issue form
takes a prefilled body and nothing else — there is no way to prefill an attachment — so the only
route from a screenshot to an issue is the reporter's clipboard. The launcher panel offers three
modes:

| Mode | For |
| --- | --- |
| **Whole view** | "the page is wrong" — the whole viewport, chrome, controls and error text included |
| **Region** | a corner of a wide comparison, where a full-viewport shot buries the defect |
| **Element** | point at one node — a render, a spec panel, a diagnostics table, one cell of one |

Each capture is copied to the clipboard, listed with a thumbnail, and **carried across the
navigation** to `/report-bug` in `sessionStorage`, where it is listed again with Copy / Save /
Remove. A picked **table** additionally yields the same table as markdown ("Copy as text"), because
a triager who wants to read a number back, grep it or quote a row cannot do any of that with a
screenshot — and `/status`, the parity dashboard and the report page itself are mostly tables.

Mechanically it is `getDisplayMedia`, one frame, track stopped immediately — not a DOM-to-image
serialisation. Serialising the DOM reproduces the *markup*: it needs every stylesheet inlined and
every image re-fetched, it drops canvas contents and anything drawn by a shader, and what comes out
is a reconstruction that can differ from the screen in exactly the ways a visual bug report is
about. The frame is grabbed **before** the selection overlay exists, so no capture ever contains the
tool that took it, and the launcher panel closes itself for the shutter. A crop is only offered when
the browser reports it shared *this tab*; a shared window or monitor puts the page at an offset
nothing can recover, so that case captures the whole shared surface and says so rather than cropping
the wrong pixels.

`sessionStorage`, not `localStorage`: a capture is scratch state belonging to one reporting gesture
in one tab, and it is a picture of whatever was on screen — which on a preview server can be an
unreleased design. Three captures and ~3.5 MB, oldest evicted first. The capture bundle
(`report-capture.js`) is fetched when the panel is first opened, so a visitor who never files
anything never downloads a selection overlay or a canvas cropper.

Where `getDisplayMedia` is missing or refused, the capture block simply never appears and the report
page keeps asking for an ordinary pasted screenshot, exactly as it did before.

## Design references and UI mocks

A bundle or published catalog can map independently-authored UI mocks to exact preview ids. The
landing links to **compare to Figma** — the comparison page deep-linked to its `reference` format
(`/<system>/compare?format=reference`), named after the tool the references came from; that page's
**Figma ↔ PNG** lane scores the canonical mock against Compose — the spec on the left, the render
on the right, the same order the focused comparison uses — and that focused comparison shows
**Reference / Diff / Actual** plus an opacity overlay and source provenance.

References use a provider-neutral `compose-preview-references/v1` manifest at
`references/index.json`. Published catalogs fetch this manifest from their delivery branch;
inline `catalog.json` references remain supported for older producers:

```json
{
  "schema": "compose-preview-references/v1",
  "references": [{
    "id": "login-figma",
    "previewId": "com.example.LoginPreview",
    "label": "Login / signed out",
    "raster": {
      "path": "references/login-figma.png",
      "width": 390,
      "height": 844,
      "sha256": "<lowercase sha256>"
    },
    "source": {
      "provider": "figma",
      "uri": "https://www.figma.com/file/…",
      "revision": "42",
      "attributes": { "nodeId": "10:2" }
    },
    "artifact": { "kind": "html", "path": "mocks/login.html" }
  }]
}
```

Every producer—PNG, SVG, HTML, Figma, or another design tool—must normalize its output to the
declared PNG before publication. `serve` reads only that inert raster. It never executes the
artifact or follows `source.uri`; catalog import fetches the raster from the already-trusted catalog
branch and rewrites it to a server-owned path. IDs and paths are contained, duplicate mappings are
discarded, and an optional SHA-256 is verified before the reference is advertised. A reference names
one preview id — the mapping is never inferred.

**A rescaled reference records what was done to it.** The publish step normalises every reference
onto the sticker's canvas: a Figma node is exported at the renderer's density and centred, a raster
within rounding distance is resampled, and genuinely different proportions are fitted and
letterboxed. Reference-side *geometry* — an adapter's annotation boxes, a parity finding's anchor —
is measured in the space the design tool captured, which is the space **before** that normalisation,
so where the raster moved the two describe different pictures and a redline sits off the element it
names. So a reference whose pixels this export moved carries a `raster.transform`
(`{ "scaleX", "scaleY", "offsetX", "offsetY" }`) mapping a captured pixel onto the published one,
and the steps that write the annotation and findings manifests carry their boxes through it. A
reference published exactly as it arrived carries no `transform` at all: absent *is* the identity,
and its manifests are byte-for-byte what they were before the field existed. `serve` ignores the
field — by the time it reads a manifest, everything is already in one space.

**The two sides are scored on their content box, not their canvas.** A reference and a preview are
framed differently by construction: the preview carries whatever its `@Preview` scaffold added
(`showBackground`'s opaque sheet, a `padding()` inset, a fixed-height container the content does not
fill), while the reference is usually cropped to the artboard. Comparing canvases measured the
scaffold rather than the component — a padded preview scored like unrelated art, and a size mismatch
reported nothing at all. So each side is cropped to the region it actually draws in and both are
normalized into one box before scoring, and the match score is reported beside a **proportion
difference** rather than blended with it: a reference stretched into the render's canvas is a real
finding, not noise to smooth away. Near-empty captures are the exception and fall back to
whole-canvas scoring, because a content box of a few percent is located by whichever stray mark
happens to be present rather than by the component.

**And the score is a fraction of the drawn content, not of the canvas.** Averaging each pixel's cost
over the whole frame made the number describe how much empty room a component was rendered into: the
same missing mark scored 85.7% on a 9×7 frame and 99.3% on 41×31, and two watch screens that agreed
on nothing but their black background published a 93% match (issue #4290). The cost is now divided by
the pixels that carry content — where either frame has detail, plus wherever the two disagree — so a
component that has lost half its marks reads as having lost half its marks at any canvas size. A
pixel more than half the luminance range out of place is charged in full rather than in proportion to
its own tone, so a control that lost its fill costs what an absent control costs. Because the numbers
moved, so did the spec lane's verdict bands (now `match` ≥ 95, `close` ≥ 85); the compare wall's
90/75 grades were left alone, since they were already reading a spread the old score never produced.

Measure a whole lane with [`scripts/compare-audit.mjs`](../scripts/compare-audit.mjs): `mirror`
pulls a catalog's compare page and its artifacts onto disk, `run` replays them in Chromium and
reports per-catalog mean / p10 / min / count-below-threshold. `run --patch <format-compare.js>`
scores the same bytes with a local copy of the scorer, which is how a scoring change is A/B'd
against real artifacts before it ships.

### Where a published catalog's references come from

For a **published catalog**, the manifest is generated — you don't hand-write it. The
`Publish design references` step of
[`design-artifacts-reusable.yml`](../.github/workflows/design-artifacts-reusable.yml) runs
[`emit-design-references.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/emit-design-references.mjs) over the
calling repo's [`design-map.json`](https://github.com/yschimke/design-parity) — design-parity's
correspondence file, which most adopters already keep — and writes `references/` into the bundle
just before it is published to `design-artifacts/<system>`.

The join is by **`@Preview` function name**: a design-map entry's code handle
(`ui/ChatBodyPreviews.kt#ContactChatDarkPreview`) names the same function that `catalog.spec.json`
names for a component or one of its variants, which pins the exact sticker — and therefore the exact
serve preview id (`chat-contact__ideal__default__dark__compact`). Keying off the function rather than
the compose-preview discovery id is deliberate: the discovery id carries the `@Preview` `name=` and
gets filename-sanitized on its way into a bundle, while the function name is the stable identity both
files already agree on. A design-map entry that maps to no published sticker is a warning, not an
error — a repo may map more components for its own parity run than it publishes.

#### Primary and secondary references

design-parity lets one code component bind an **array** of refs — the untagged default plus one per
authored `state` / `size` / `theme`. Those bindings are not peers, and the manifest says which is
which via `tier`:

- The **primary** is the untagged binding: the component's default render, the picture a reader
  forms of the component, and the one a divergence is least excusable in. Exactly one is required
  — an ambiguous or all-tagged array is refused rather than guessed at — and it is what `--strict`
  gates on.
- A **secondary** is a tagged binding (`{"size": "l"}`), carrying its `slot` so a report can name
  the cell. It documents one square of the variant matrix. Worth *checking* and worth *reporting*,
  but a size cell that drifts is not the component being wrong — so **everything a secondary has to
  say is a coverage note**, never a warning: whether it maps to no sticker, cannot be paired to a
  `previewId`, or fails to rasterize (a Figma node the run's token can't reach). One unrenderable
  size cell must not cost the catalog every reference it did resolve.

`tier` is load-bearing beyond the export, too: the parity feed derives its `UNRENDERED_REFERENCE`
gap from the reference manifest, and every record of one entry — the default and each of its cells
— carries the same code handle. Only a **primary** answers "does this component have its
reference?", or a surviving `size=l` cell would report the component as covered while its default
render had no spec at all.

A binding that is dropped is always *named*. The two arrays are authored independently, so drift is
reported from both sides — a tagged `ref` with no `previewId` in the same slot, and a tagged
`previewId` no `ref` claims. Skipping one silently would let the run report complete secondary
coverage while omitting cells the author wrote down, which is the failure the per-lane tally exists
to prevent.

A secondary joins on its own `previewId`, not on the function name the primary uses — an
`@OverrideVariant` cell shares its base's `@Preview` function, so the function index cannot tell
`xs` from the default render and would bind every cell to the same sticker.

Before this split the driver published the primary and dropped the rest, so m3-catalog's variant
renders had nothing to diff against even though `design-map.json` had bound every one of them to
its kit node: **78 references for 78 components, and none for the 345 variant bindings beside
them**. The Figma rasterizer batches 50 node ids per request, so publishing those costs single-digit
extra REST calls rather than one per reference.

The export reports the two lanes separately:

```
design-references: published 423/423 reference(s) to references/ — 78/78 primary,
  345/345 secondary (0 warning(s), 0 coverage note(s))
```

Pixels come from, in precedence order: a pre-rendered PNG under `--reference-images` (for a repo
that already rasterizes references in an earlier job), a committed `.html` mock rasterized with
Playwright's Chromium against the fonts the workflow already staged, a committed `.png`, or a
`figma:<fileKey>/<nodeId>` node rendered over the Figma REST API when a `figma_token` secret is
supplied. Each raster is then resampled to the sticker's exact dimensions and hashed — "exact" is
load-bearing, because the comparison refuses a size-mismatched pair rather than scaling it, so an
unresampled reference publishes as a dead row. An entry that can't be rasterized (a Figma reference
in a run with no token, say) is dropped with a warning and the rest of the manifest still publishes;
a catalog must never lose its render to a reference lane. Pass `--strict` to gate on that instead.

A repo with no `design-map.json` is a clean no-op, so the step runs unconditionally for every
catalog.

#### The ground a reference stands on

A `@Preview` that declares `showBackground` is drawn on an opaque ground — a full frame, or, on a
round Wear device, the watch face inscribed in it. A Figma node export carries only the node. Since
both sides are cropped to their content box before scoring, a node export of a clock strip on
transparency is enlarged to the size of a watch face and then compared with one, and the row reports
the missing ground rather than the component.

`reference-backdrop` (workflow input; `--reference-backdrop` on the driver) takes a hex colour and
publishes each reference on that ground. Empty is the default and changes nothing, which is right
wherever the kit's own cells already carry a background.

**It reaches an external caller only when the driver pin moves.** The emitter reads argv by name, so
a driver that predates a flag ignores it and the run goes green having done nothing — and an
external caller executes the release-pinned commit in
[`design-artifacts-driver-pin.txt`](../.github/design-artifacts-driver-pin.txt), not `main`.
wear-m3-catalog set the input the same day the flag merged, and its publish step ran the 1.21.0
driver: green run, unchanged references, no `backdrop …` line in the log. The step now checks the
emitter it is about to run and warns when the two disagree, rather than leaving the silence to be
read as success. compose-ai-tools' own catalogs run the driver from the commit under test, so a flag
merged to `main` applies to them at once.

The colour is **declared** and the shape is **recognised**. Only the catalog knows what its previews
asked for, and a colour read off the sticker would be read off the very image the reference is about
to be compared with — so the caller names it (`reference-backdrop: '#000000'` for a dark-first Wear
sheet). The shape comes from the sticker's alpha channel, and
[`reference-backdrop.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/reference-backdrop.mjs) recognises exactly
the two shapes `showBackground` produces — the whole frame, and the disc inscribed in a square frame
— rather than accepting whatever it finds. Anything else, including the Wear scroll capsule's
vertical stadium, is skipped and counted.

That test is the safety argument, not a detail. A *component* sticker (`showBackground = false`, the
transparent kind a designer drops onto their own canvas) has an alpha channel shaped like the
component and matches neither, so it is left exactly as it was. Across wear-m3-catalog's 380
published stickers the split is clean and unanimous: 215 device discs — every breakpoint of every
full-screen component — and 165 left alone, with no full-screen sticker missed and no component
sticker touched. The step says which way each went, because silence would read as "every reference
got one":

```
design-references: backdrop #000000 laid under 35 device-mask and 0 full-frame reference(s);
  151 sticker(s) declare no ground and were left transparent
```

The ground contributes **only the coverage the reference lacks**, not a source-over fill. The two
sides describe the same silhouette, so `over` would stack a coincident edge against itself — a
reference that already carries its own watch face has a rim alpha of 47 where the sticker's is 27,
and `over` promotes that to 69, a harder edge than either image has. Filling only what is missing
leaves those references where they were, which is what a catalog whose kit cells already draw the
ground should get. Where the ground does contribute, the colour mixes under the reference's own
pixel by coverage, so an antialiased glyph edge keeps its softness; and the corners outside a round
mask stay bare, because they are bare on the sticker too.

Scored with the same publish-time scorer, over wear-m3-catalog's 35 device-mask references:

| | before | after |
|---|---|---|
| 17 whose kit cell already draws the face | 82.31 – 98.50% | **unchanged, ±0.00** |
| 18 whose kit cell does not | 21.87 – 35.66%, every one `off` | 96.48 – 100%: 13 `match`, 4 `close`, 1 `off` |

The second row is the whole point: those are the components the kit draws as a cell on a specimen
board — `TimeText`, `ScrollIndicator`, `LevelIndicator`, both `PageIndicator`s,
`CircularProgressIndicator` — and their published verdict was measuring the absent watch face. The
one that stays `off` is `CircularProgressIndicator`'s default cell at 96.48%, which is now a
statement about the ring rather than about the ground it was missing.

![Reference backdrop, before and after, with the published match score under each pair](design/evidence/reference-backdrop/reference-backdrop-before-after.png)

The same step also writes the **reference side of the annotation layers** — the numbered spec boxes
the compare page draws over each column. Two things decide whether those numbers can be read against
the render's:

- **`density` on the design-map entry** — the reference board's scale, in source pixels per dp. A
  Figma file reports its own pixels and nothing in it says what they are pixels *of*, so only the
  map's author knows. Declared, the reference column is quoted in the same `dp`/`sp` the render
  resolved (`text 17.5sp` for a 3× board's 52.5px), with the factor and the source unit recorded in
  the annotation's `detail` so the original number stays recoverable. Undeclared, the column names
  the board's own unit (`text 52.5px`) rather than guessing — a wrong factor silently rescales every
  spec, which is worse than an honest `px`. Omit it unless you know it.
- **`≈` in a label** — the spacing was measured off the frame's child geometry, not declared. Only an
  auto-layout frame carries Figma's `padding` / `itemSpacing`, so a hand-placed mock would otherwise
  publish a type layer and no layout layer at all. The measurement fills that gap; the mark keeps it
  from reading as a number the design file actually asserts.

The lane only appears once a catalog actually publishes references — before the producer existed
every catalog served the format controls on the left:

![Compare-format controls without any design references](images/serve-references-lane-before.png)

![Compare-format controls once the catalog publishes design references](images/serve-references-lane-after.png)

and selecting it scores each mock against the sticker it is mapped to:

![The design-reference lane on the meshcore-mobile catalog](images/serve-references-compare.png)

Both shots predate two renames and the column swap, so read them for *where the
control lives*, not for what it says: the lane's button is now named after the
tool the references came from and in the order its columns stand (`Figma ↔ PNG`),
and the design spec is the left picture column. The current layout is captured in
[`renders/compare-wall-spec-left/`](../renders/compare-wall-spec-left/README.md)
and re-shot on every PR by the harness state
`serve-format-compare-reference-lane`; these two are kept as they are because
they are captures of a real `meshcore-mobile` catalog that this repo cannot
re-render on its own.

## Exploded 3D — the screen pulled apart by composable (`?exploded=1`)

The viewer's **3D** chip, beside **SVG**, answers a question a flat render can't: *what is this
screen made of?* It tilts the vector export back and pulls it apart into one floating sheet per
**drawing** level of composable nesting — the frame, then the root composable's own drawing, then
its children's, and so on — with a leader line naming the composables on each sheet.

![The exploded 3D view of a screen, one sheet per visible drawing level](../renders/exploded-view/inbox-screen.exploded.png)

It reuses the [`compose/figma-svg`](daemon/DATA-PRODUCTS.md) export and nothing else. That export
already emits **every composable as a `<g id="…">`, nested exactly as the composables nest**, so the
structure this needs is sitting in bytes the SVG lane already serves: the view is a pure SVG→SVG
rewrite ([`ExplodedSvg`](https://github.com/yschimke/compose-preview-contracts/blob/main/data/layoutinspector/core/src/main/kotlin/ee/schimke/composeai/data/layoutinspector/ExplodedSvg.kt)),
not a second capture, a new data product, or a daemon capability to negotiate. Each drawing element
is assigned to the plane matching its named-group depth; each plane is re-emitted as a structural
copy of the original tree with only that plane's elements kept, so the enclosing
`transform` / `clip-path` chain still places everything exactly where it was.

Structural depths that paint nothing are folded into the next visible sheet instead of becoming
full-screen empty plates. Their composable names remain in that sheet's breadcrumb (for example,
`Column › Card`), which keeps deep Compose trees understandable without turning the useful pixels
into a thin strip of whitespace. The output's `data-plane` values retain the original logical depth.
Opening the render URL directly also fits the full diagram to the browser viewport; its numeric
intrinsic dimensions remain intact for downloads and design-tool imports.

Two consequences worth stating plainly, because they are why this is a server-side SVG rewrite
rather than a WebGL scene in the page:

- **Any host that can answer `.svg` can answer this**, including a fully static catalog serving a
  baked `figma/<slug>.svg` off its delivery branch. There is no daemon anywhere in the path.
- **The result is still one static SVG.** It embeds in a PR body, opens in a browser, `curl`s from
  an agent, rasterizes in the visual-diff bot and pastes into Figma with its layers intact — none of
  which a canvas does. The viewer's **Copy link** / **Download** for SVG hand over the exploded view
  whenever the chip is pressed, because it is the same URL.

A plane is flat, so the camera reduces to one affine `matrix(…)` per sheet. Lean is measured from
face-on (`0` leaves a portrait preview reading as a portrait preview) and the separation is a
screen-space offset rather than a distance along the plane normal — a deliberate exaggeration,
since a physically-honest camera can only separate the sheets by first laying the screen flat, which
is the one thing this view must not do. The axes live in the overrides drawer:

![The Exploded 3D group in the overrides drawer](../renders/exploded-view/viewer-exploded-controls.png)

Every axis is in the URL, which is the point of projecting server-side: `?exploded=1` is a shareable
link, and `&explodeTilt=` / `&explodeSpin=` / `&explodeGap=` / `&explodeDepth=` carry a tuned angle
with it. Untouched axes are omitted, so the common link stays `?exploded=1`. `explodeDepth` caps the
sheet count — a real screen is fifteen levels deep, and composables nested past the cap fold into the
last sheet rather than building a tower nobody can read. Out-of-range or unparseable values fall back
to the default instead of 400ing: this is a view axis on an export URL, not a render override, so a
stale bookmark still produces a picture.

It composes with the other rewrites of the same bytes — `?mode=web` (external Google Fonts `@import`
instead of embedded faces) and `?scroll=long` (the full-page export of a scrolling preview) — because
all three are post-processing steps over one render.

### The parity verdict on a comparison

A comparison shows *that* two frames differ; with a producer's annotation redline it also shows what
each side is. Neither says what a parity run **concluded** — that a label will truncate once it is
localized, that padding is 24 where the spec asserts 12, that the two frames were not comparable in
the first place. That is a third artifact, `parity/findings.json`
(`compose-preview-parity-findings/v1`), and a catalog that publishes it grows a **Design parity**
panel under the panels:

```json
{
  "schema": "compose-preview-parity-findings/v1",
  "previews": {
    "button-filled__ideal__default__light": [{
      "referenceId": "design-button-filled-light",
      "status": "fail",
      "reportUrl": "https://github.com/…/report.html",
      "findings": [{
        "kind": "token",
        "severity": "error",
        "message": "spacing.padding: 24 vs spec 16 (Δ8)",
        "detail": { "token": "spacing.padding", "expected": "16", "actual": "24" },
        "anchors": [
          { "side": "actual", "bounds": { "x": 12, "y": 12, "width": 196, "height": 48 },
            "label": "Button" }
        ]
      }]
    }]
  }
}
```

`kind` is the diff engine's own vocabulary — `a11y`, `i18n`, `contrast`, `token`, `layout`,
`semantic`, `visual`, `pairing` — and the page groups it the way a parity run reports: accessibility
and i18n first, then tokens, then layout, then pairing, then the pixels. A set naming a
`referenceId` describes that comparison; one that names none describes the render whichever
reference it is read against, which is the right reading for a check about the code alone (a touch
target, a contrast ratio) and the only shape a producer with one reference per preview has to think
about.

The findings are **rendered by the server into the page**, not built in the browser: a sentence a
reader has to quote into a bug, search for, or read with script off is prose, and prose that only
appears after a bundle has downloaded is prose nobody can cite. What cannot be prose is *where* each
finding is, so `anchors` — regions in the same pixel space the annotation layers use, one per panel
— travel as a payload beside the rows. Hovering or focusing a finding lights its regions on both
panels; clicking pins it, so the highlight survives the reader's eye moving from the sentence up to
the frame, and two findings can be held up against each other. Nothing is lit at rest: a dozen
findings' regions drawn at once over one frame answer "where is this one" for none of them.

**Where the file comes from.** A design-parity run publishes its findings to its own
`design-parity/<system>` branch, keyed by the ids a *run* knows — the fully-qualified compose
preview id and the design-map code handle. The compare page routes on neither: it routes on the
catalog's sticker id, minted at publish. So `emit-parity-findings.mjs` does the join in the
publishing job, which is the only place holding both the run's output and the catalog it will be
shown against — the same reason `parity/activity.json` is a publish step rather than a server
feature. On the way through it fills in the two fields a run cannot know: the `referenceId`, from
the same `planDesignReferences` records that mint `references/index.json`, so one board's token
drift never prints under another board's panels; and the `reportUrl`, from the branch plus the
`reportPath` the run's `run.json` records. A catalog with no parity branch publishes nothing and
serves exactly as it did before the panel existed.

It also *corrects* one thing on the way through. A reference-side anchor is a box in the space the
design tool's adapter captured, and the reference step a few lines up in the same job may have
resampled, reduced or letterboxed that raster onto the sticker's canvas — so the anchor and the
picture it points into describe different pixel spaces. That is worst on exactly the `layout`
findings that anchor on **both** panels so an offset can be seen rather than read. The transform the
reference step recorded in `references/index.json` is read back here and applied to every
`side: "reference"` anchor. Candidate-side anchors are never touched: they were measured in the
render's own pixels, which is the frame the server serves.

A finding with no anchors keeps its sentence and is never offered as a control — no `tabindex`, no
pointer affordance — because a promise of a highlight that cannot come is worse than plain text.
Everything is fail-soft in the same way the reference and annotation manifests are: an unreadable
record costs the reader that row, never the comparison — and a run that publishes a schema the
publishing driver does not know drops the panel outright rather than relabelling its records as
v1, because the join rewrites what it republishes and an external caller runs a release-pinned
driver that can be older than the producer. And nothing is drawn on a **pinned**
revision, because a finding's anchors are bounds in today's render and its prose is a claim about
today's code.

## Remote Compose players (`/<system>/compare?format=rc`)

A catalog that ships Remote Compose documents gets a **Remote Compose players** lane on the same
compare page: one column per player — the baked PNG, the vendored TypeScript `RcdPlayer`, AndroidX's
vendored/local-patch Compose-embedded `RcPlayer`, the current embedded `RcPlayer` from the pinned
androidx.dev snapshot, the Compose Desktop / Skiko player, and the CMP/Wasm player — showing every
player's render of the same document, with nothing diffed until you pick a column as the reference.
Picking the **baked PNG** replays the offline run's exact `pixelmatch` diffs; picking a *player*
diffs in the browser, which is the only way to ask "how far is cmp-wasm from cmp-jvm?".

Nothing is rendered in the visitor's browser to build it. The columns are the renders the offline
`rc-compare` pipeline already published on the catalog's delivery branch alongside
`rc-compare-summary.json` — the same data `rc-compare.html` is built from — which the catalog store
stages on its background fetch lane, re-keyed from daemon preview ids onto the served catalog ids
and served back at `/<system>/rc-compare/<lane>/<slot>.png`. A catalog that publishes no summary
keeps the older in-browser lane (baked PNG ↔ the JS player, rendered live), and one that ships no
`ir/` documents at all shows no Remote Compose lane.

![Every Remote Compose player side by side](design/evidence/serve-rc-player-wall/serve-rc-players-default.png)

### Remote Compose player ids

Every `?rcPlayer=` id names the **implementation** that draws, and `cmp-` means the CMP player
(`rc-player-compose`) and nothing else. The legacy spellings are still accepted on input, because
they are in published links.

| id | implementation | drawn by | legacy spellings accepted |
| --- | --- | --- | --- |
| `androidx-view` | AndroidX `remote-player-view` `RemoteComposePlayer` | daemon, `remoteCompose.player = VIEW` | `java`, `view` |
| `androidx-embedded` | vendored AndroidX embedded player (`third-party-rc-embedded-player`) | daemon, `remoteCompose.player = EMBEDDED` | `embedded` |
| `cmp-android` | CMP player on Android | daemon, `remoteCompose.playerId = "cmp-android"` | — |
| `cmp-jvm` | CMP player on the desktop JVM (`:rc-render-jvm` subprocess) | serve | `rcplayer-jvm` |
| `swift-appkit` | native Swift player's AppKit renderer (rc-players' `rc-swift-render` subprocess) | serve, macOS on Apple silicon only | — |
| `rust-gpui` | Rust GPUI player (rc-players' `rc-gpui-render` subprocess) | serve, Linux (x86_64/arm64) and macOS (arm64) | — |
| `cmp-wasm` | CMP player, Wasm | browser | `rcplayer-wasm` |
| `camaelon-js` | vendored TypeScript player | browser | `js` |

`swift-appkit` is the one lane drawn by Apple's own text shaping and antialiasing. `serve` runs
`rc-swift-render` from `-Dcomposeai.rcswift.binary`, `$COMPOSEAI_RC_SWIFT_RENDER` or `PATH`;
failing those, it downloads the `rc-swift-render-macos-arm64.zip` asset from the rc-players release
matching its `rcplayers` version into `~/.cache/composeai/rc-swift-render/<version>/`, checking the
`.sha256` sidecar first. `-Dcomposeai.rcswift.download=off` turns the download off. The player is
offered only on macOS on Apple silicon; on any other host — a Linux deployment, or
`compose-preview browse` on Linux — the server does not list it at all. The renderer is PNG only.

`rust-gpui` runs `rc-gpui-render` from `-Dcomposeai.rcgpui.binary`, `$COMPOSEAI_RC_GPUI_RENDER` or
`PATH`; failing those, it downloads `rc-gpui-render-<os>-<arch>.zip` from the matching rc-players
release into `~/.cache/composeai/rc-gpui-render/<version>/` after verifying its `.sha256`.
`-Dcomposeai.rcgpui.download=off` disables the download. On headless Linux hosts with
`mesa-vulkan-drivers` installed and `VK_ICD_FILENAMES` unset, it automatically uses Mesa Lavapipe.
The renderer is PNG only.

`cmp-android` used to name the AndroidX embedded player. It now names the CMP player on Android
(compose-preview-daemon's replay-only `cmp-android` backend), and the bare `cmp` is retired. A
**recorded** capture player (`capturePlayer` in a `.remotecompose.json` sidecar or a published
catalog's `previewParams`) is the exception: older daemons wrote `cmp-android` for the embedded
player and `java` for the View player, so a reader of that field maps them to `androidx-embedded` /
`androidx-view` (`RcPlayerBackend.fromCapturePlayer`). That mapping never applies to a request.
The `rc-compare` column ids (`js`, `embedded`, `androidx-embedded` for the androidx.dev build,
`cmp-jvm`, `cmp-wasm`) are unchanged: they key assets in already-published catalogs.

## Design pages (`/<system>/pages`)

Everything above is per component. A catalog that publishes **design pages** also answers the
sheet-level question: *here is the kit's own Shape page — which of these 35 shapes do we implement,
and does our render sit exactly where the design drew it?*

The landing lists them **in its navigation tree**, at the foot: one always-open `Pages` branch with
a row per page, named. That is where this catalog's other places already are, and a name is what you
actually choose between — the header chip it replaces could only say how many there were. A catalog
too small to have a tree at all (no authored sections, too few previews to synthesize families from)
keeps that chip, or its pages would be published and unreachable. A catalog that publishes none is
unchanged either way, and the route 404s rather than serving an empty stage.

![The Pages branch at the foot of the navigation tree, beside the chip it replaces](design/evidence/serve-catalog-tree-pages/compare.png)

![A design page: the sheet with this catalog's renders in it, carrying no annotation at all](design/evidence/serve-design-page/serve-design-page.light.png)

Each page is a whole page of the design file **inlined as SVG**, opening on **this catalog's
renders** standing in the slots the design left for them — and carrying no marks at all. The sheet
is the content, so annotation is something the reader asks for rather than the page's opening
statement. An earlier cut opened with an outline over all thirty-eight nodes, a four-colour legend
above them and every node's code path listed below, and the sheet lost to its own annotation.

Pointing at a component is how the sheet is interrogated instead, and **pointing and going are
split**: the pointer *describes*, a click *goes*. The outline appears under the pointer — one node
at a time, whether or not the opt-in layer is on — together with a tooltip at the cursor naming the
component and the code behind it:

![A component under the pointer, outlined, on a sheet carrying no other marks](design/evidence/serve-design-page/serve-design-page-hover.light.png)

Keyboard focus draws the same mark and parks the same tooltip at the node, so tabbing the sheet
reads the same way as sweeping it. Clicking **goes** to that component — its preview, or the design
file for a node with no code behind it.

The tooltip follows the cursor because the answer has to be where the eye is. It began as a strip
under the sheet, which on a specimen sheet taller than the fold put the answer somewhere the reader
could not see while pointing at the question. Each overlay is a real `<a>`, which is what makes the
middle click, the modifier click and the status-bar preview work, and what keeps the sheet navigable
with no script at all.

![One component selected: a ring on the node, its code path under the sheet](design/evidence/serve-design-page/serve-design-page-selected.light.png)

The coverage read is still one checkbox away. *Outline every component* turns the whole layer on —
green Code Connect, blue `design-map.json`, amber name match, dashed red for a **gap** — and the
legend appears with it, since a legend over an unmarked sheet names four colours nothing is wearing.
*Only what we don't implement* mutes the rest and turns the marks on by itself, because a filter over
an unmarked sheet would show nothing:

![Only the unlinked outlines, with everything this catalog implements muted](design/evidence/serve-design-page/serve-design-page-unlinked-only.light.png)

### Zoom — the sheet is drawn at the design's size, not the page's

A specimen sheet is as big as the design file drew it. m3-catalog's Styles page is **6263 px across**
and lands in a content column a sixth of that, so every type specimen, swatch number and elevation
label on it is sub-pixel: the page could be looked at, not read. The stage therefore zooms, and
because the sheet is inlined SVG rather than a raster the zoom is a `transform` — the drawing stays
vector-sharp all the way in, and the overlays travel in the same layer, so a hit area cannot come
unstuck from the shape it marks.

Three gestures, named next to the controls because none of them is guessable:

- **Double-click drills in**, one addressable level per click — Figma's own gesture. Double-click a
  card and it fills the stage; double-click inside it and the slot under the pointer does.
- **⌘/Ctrl + wheel** zooms about the pointer. The modifier is the contract, not a flourish: a plain
  wheel must keep scrolling the *document*, since the sheet is one element on a taller page and a
  surface that swallowed the wheel would trap the reader inside it. It is also what a trackpad pinch
  already sends, so pinch-to-zoom works for free.
- **Drag pans**, once there is more sheet than window.
- **`+` / `-` / `0`** do the same three things from the keyboard. Every other gesture here needs a
  pointer and the corner control is hidden at 1:1, so without these a keyboard-only reader would have
  no way to enlarge a sheet whose text is sub-pixel. They are reachable because every component
  overlay on the sheet is a real anchor in the tab order, and they are inert while a control has
  focus.

![A section framed by a double-click, the rest of the sheet cropped away, with the corner readout](design/evidence/serve-design-page/serve-design-page-zoom-section.light.png)

**The nesting is the export's own tree, not a model of it.** A Figma export is a tree of
`<g data-node-id>` — a page holds cards, a card holds slots, a slot holds the component — so "one
level in" is the next element down the browser's hit-test chain under the pointer. What the page adds
is only a memory of how deep the reader has walked, so the *next* double-click resolves against the
level they are on. Depth cannot be inferred from the view instead, which was the first attempt: a
framed section fills the stage's height but a quarter of its width, or the reverse, so *does this box
already fill the view* has no answer that holds for both shapes — and getting it wrong means a
double-click that re-frames the level you are already on, which reads as a broken feature.

**A level that cannot be magnified is not a level.** A section as wide as the sheet frames at 1.0x,
so the drill keeps descending until it finds something it can actually enlarge, and a point with
nothing enlargeable under it steps *back out* one level — the gesture undoes itself, and Escape or
the corner **Reset** undoes all of it at once.

**A section far taller than the viewport is fitted to its width and anchored at the top**, not fitted
to both axes. The stage wears the sheet's own aspect ratio, and on a 3.4:1 specimen sheet the
sections are full-height cards: "fit this section" is limited by the height it already fills and
resolves to a scale of about 1, i.e. the reader double-clicks *Typography* and nothing happens. So a
tall section is filled to the width and panned down like a column of text, with the crop capped at 3x
the height that would fit so "zoom to this" can never leave a tenth of the thing on screen. A node
whose shape is within 1.5x of the stage's is still a plain centred fit that crops nothing.

![Zoomed about the pointer with ⌘/Ctrl + wheel, the overlay still a hairline over the shape](design/evidence/serve-design-page/serve-design-page-zoom-wheel.light.png)

Everything the reader sees *on top of* the sheet is counter-scaled as the drawing grows: an outline
drawn 2 px at 1x would be a 24 px slab at 12x, and a score badge would be a billboard. The tooltip
and the zoom bar sit outside the zooming layer entirely — a tooltip scaled 12x is unreadable, and a
control that panned away with the sheet could not be reached to undo the pan.

Clicking a component still **goes**, at any zoom, so the first click of a double-click over a slot
follows that anchor rather than drilling. Deferring the anchor behind a *was that a double-click?*
timer would put a couple of hundred milliseconds on every navigation on the page and reach the
destination by script rather than by the browser following a link — which is what makes the middle
click, the modifier click and the status-bar preview work. Drilling is a gesture of the **sheet**;
going is a gesture of a **slot**. A section's title, its ground and the space between its specimens
are all sheet, which is where a reader zooming into *Typography* clicks.

Tabbing the sheet while zoomed pans the focused node into view before parking its tooltip there;
without that, keyboard focus would light up an outline somewhere off-screen.

All of it is `<cp-page-zoom>`, a Vue light-DOM component in [`cli/serve-web`](../cli/serve-web/README.md)
rather than a block inside the page's legacy `design-page.js` — the first component of that migration
with no legacy file behind it. The framing arithmetic (what to fit, when to fill the width instead,
which level of the tree is "one level in") lives in a DOM-free module beside it, so the cases that
actually break it are unit tests instead of screenshots.

### A gap is a component, not everything unlinked

Red is reserved for something a catalog could actually implement and hasn't. Two kinds of unlinked
node are **not** gaps, and on a real specimen sheet they are most of them:

- **Private components** — Figma's leading-dot convention (`.Header`), the sheet's own furniture,
  never published to a design system's consumers.
- **Containers** — a `COMPONENT_SET`'s variants are the components; the set is the box they came in.
  Its variants are listed in their own right, so counting the set as well reports one missing
  component for a family that is completely implemented.

Both pass the importer's filter, because both genuinely *are* Figma components. Keying the coverage
filter on "unlinked" therefore made the kit's Shape page — all 35 shapes implemented — light up
`.Header`, `.Header` and `Shape Set` in dashed red, three marks no amount of code would ever clear,
while the count read `35 of 38`. It now reads `35 of 35`, those nodes take a neutral grey, and the
red is only ever the answer to *what is left to build*.

Both are read off the node, never inferred. Container-ness arrives as `container` on the wire,
stated by the import, because only the import has the real tree. An earlier cut worked it out from
the walk's depth ordering — a node immediately followed by a deeper one — and that is unsound in the
direction that matters: a manifest lists components and nothing else, so an unlisted frame between
two of them lets a shallower node be followed by a deeper one that is not inside it, and a genuinely
missing component would be swallowed as structure. A stale manifest over-counting a container is
visible and harmless; a gap that quietly disappears is neither.

Every node, linked or not, is still listed — behind a disclosure that says what it holds
(`35 of 38 components implemented`). It is an inventory to go and check rather than the first thing
to read, and it is also where the selection strip gets its text: the strip is that row, cloned, so
there is one description of a node instead of two that can disagree.

### The swap is the reason this is an SVG and not a screenshot

An `<img>` is a picture; an inlined SVG is a document. Because the export carries `data-node-id` on
every element, the page can find the design's own drawing of `Shape=Circle`, **hide it**, and put
this catalog's `Shape/Circle` render in the hole it leaves — same sheet, same layout, our pixels.
Nothing can reach inside an `<img>`, so a raster surface could only ever lay a translucent overlay
on top and hope the eye separates them.

That swap is a **flip**, not a composite. One control, two lanes — *Our renders* and *Design spec*
— drawing the same sheet in the same layout, so the eye compares two clean frames instead of one
muddy one:

![The same page flipped to the design's own drawing](design/evidence/serve-design-page/serve-design-page-design-lane.light.png)

The opacity slider and `difference` blend that used to stack the two drawings on top of each other
are gone with it. Stacking answered *how close are these two pictures* by making the reader squint;
a selection survives the flip instead, so a component can be held while both of its answers are
shown — and the third lane answers the same question with a number.

### `Diff %` — the drift, per node, on the sheet

The third lane scores each slot: how far our render is from **the design's own drawing of that same
node**, as one number per component.

![The diff lane: each slot carrying a percentage, banded by how far it has drifted](design/evidence/serve-design-page/serve-design-page-diff-lane.light.png)

The reference is this page's own SVG, cropped to the node — not the component's imported reference
raster. Both are defensible; only one is already on the page. Cropping the export needs no round
trip and no manifest field, it covers every node that has a render rather than only those with an
imported reference, and it answers the question the page actually poses: how far is our pixel from
the design's pixel *in this slot*, at this size, in the layout the designer drew. The scoring itself
is `ComposePreviewCompare` — the same normalise-then-count the viewer's spec lane and the format
wall use — so a number here means what a number there means.

The number is **drift** — `scoreImages` answers with a *match* percentage, where identical images
score 100, so the lane inverts it. Getting that backwards prints `100.0%` in red for a perfect match
and green for a total mismatch, which is a readout that lies rather than one that is merely wrong;
it shipped that way once, and `contract · the scorer answers match` now scores an image against
itself so the direction cannot silently flip again.

Three bands rather than a gradient, because the reader is triaging and *does this need looking at*
is a decision, not a measurement: green under 2%, amber under 10%, red beyond. A node with no render
gets no badge at all — printing `100%` for *absent* is the one wrong thing this readout could say.

Proportion difference is held out of the match number by the scorer, which normalises both content
boxes onto one size before comparing. It cannot hide here: a node whose render is the wrong shape
gets a `⇲` on its badge, the figure in its tooltip, and the worse of the two decides its band. It
does **not** become the headline number, which stays the pixel drift — folding them together made
every badge on the fixture read the same 52.4%, an aspect difference wearing the label of a pixel
difference.

The sheet is rasterised **once** and every node is a crop out of that raster, taken from the node's
measured rect so a `transform` on it or any ancestor is already applied. The first cut cloned and
serialised the whole export per node, which on this catalog's own Shape page is 858 KB × 35 nodes —
over 100 MB of transient markup before a single comparison settled. The crop is of the sheet, so
whatever the design drew behind a node is in its reference; on a definition sheet that is a
near-uniform ground against the scorer's own white, and both sides are composited onto white before
comparing.

**A number and not a diff map**, deliberately: thirty-eight magenta thumbnails at slot size is the
annotated sheet this surface was just rescued from. The map is one click away instead — in this lane
a click leaves for that component's full comparison (`?mode=spec&specView=diff`), where the diff,
the triptych and the wipe are at a size that can actually be read. The number on the sheet is the
invitation; the comparison is the destination.

The render half stays live, too. The server already renders every preview in the catalog on demand,
so standing in for a node is `<img src="/render/<previewId>.png">` and inherits everything that lane
does — the live daemon on a live catalog, the theme the visitor picked, a re-render after a refresh.

A node's own drawing is hidden **only once ours has arrived**, and comes back if it never does. A
preview that throws, a daemon that falls over, a 404: the slot falls back to the design's drawing
rather than becoming a hole. That matters more than it did while the swap was opt-in — the page
opens on this lane now, and there is no *untick to get the sheet back* control to recover with.

The renders still ride an inert `<template>`, adopted when the lane that draws them is entered.
That is now the lane the page opens on, so they are `loading="lazy"`: a sheet can hold dozens of
nodes and on a live catalog each one is a daemon render, so the box is asked only for the part of
the sheet actually on screen — and a reader who flips to the spec and never flips back still pays
for nothing.

### The slot is filled by the component, not by the canvas

The two halves of the flip are boxes of different kinds, and getting that wrong is what made the
lane control read as a zoom control. A design node's box is measured off the export, so it is the
tight bounds of the shape Figma drew. A render is a fixed canvas — the preview's own size — with
the component sitting inside it and transparent margin around. Dropping one into the other with
`object-fit: contain` fits **canvas to ink**: the margin is spent inside the design's slot, and our
component comes out smaller by however much of its canvas it doesn't fill, and by however far the
two boxes differ in aspect.

On the M3 kit's own Shape page that ran from 4% (a circle, which nearly fills its canvas) to 42%
(a semicircle, whose canvas is square and whose slot is 1.6:1). Every shape was geometrically
correct and every shape was drawn small, so flipping the lane scaled the whole sheet — the one
reading two clean frames in one layout exist to make impossible.

![The Shape page's renders before and after ink-fitting, against the design's own drawing](design/evidence/serve-design-page/ink-fit-shape-page.png)

It is not a shape-page quirk. A chip is a fixed canvas with a great deal of margin around it, so
the same sheet flipped a chip to 57% of the size the kit drew it:

![A filter chip and an input chip, before and after, against the kit's own drawing](design/evidence/serve-design-page/ink-fit-chips.png)

So the render's ink box is measured too, and **ink is fitted to ink**: `design-page.js` reads the
image's non-transparent bounds once it loads — the browser-side twin of `ServeThumbCrop`'s
`pngAlphaBounds`, down to the alpha threshold — and writes the four numbers that put those pixels
on the design's. Uniformly and centred, **never stretched**: the aspect our render actually has is
a finding about our code, and a fit that squashed it to the design's box would report every
component as the right shape. The M3 pentagon still lands 3% short vertically after the change,
because it *is* 3% flatter than the kit's.

Measured rather than declared, for the same reason the node boxes are. The server knows a
component's layout box and could send it, but that box is the layout's and not the drawing's — it
misses a shadow or a focus ring bleeding outside the component, which the design side's bounds,
being ink, include. Reading the pixels asks both sides the same question. An image that can't be
measured — a canvas read the browser refuses, an image that is transparent all the way through —
falls back to the plain `contain` this lane had before, so the degraded case is the old case.

The hit area had to stop being a `border` for any of it to land. A border is layout: it shrinks the
padding box, which is what the render's `inset: 0` resolves against, so the 2px transparent border
that keeps the outline layer from nudging anything was also drawing every render 4px narrower and
shorter than its node — a uniform ~4% on a sheet this size, worse the smaller the node. It is an
`outline` with `outline-offset: -2px` now: paint only, drawn exactly where the inner border drew
it, and out of the geometry entirely.

### There is no geometry in the manifest, and that is deliberate

The SVG knows where its own nodes are. `design-page.js` measures each `[data-node-id]` element and
places that node's hit area over it, re-measuring on resize; the manifest carries a node id, a name and a
code handle, and no rectangle at all. Recording one would be a second answer to the same question
and a worse one — a Figma export box is the *render* box, effect bleed included, so it and the drawn
shape disagree by a few pixels on anything with a shadow. A node the manifest names that the export
doesn't carry (a layer the design tool flattened) keeps its row in the list and gets no outline,
which is the honest state rather than a rectangle over nothing.

### Where a published catalog's pages come from

The **repo** imports them, the pipeline re-keys them, the server draws them.

A catalog repo commits `design-pages.json` (which pages, from which file) and runs its own importer
— m3-catalog's [`scripts/import-figma-pages.mjs`](https://github.com/yschimke/m3-catalog/blob/main/scripts/import-figma-pages.mjs)
is the reference implementation — which asks Figma for the page's node tree and for one SVG export
with `svg_include_node_id=true`, and commits the result under `design/pages/`. That runs on the
*design file's* cadence, manually, and is the only step that talks to Figma at all.

The publish job then runs [`emit-design-pages.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/emit-design-pages.mjs),
which re-keys each node onto the catalog's **serve** preview ids and writes `pages/index.json` plus
one SVG per page onto `design-artifacts/<system>`. It needs no credential, so a fork, a token-less
run and an offline republish all produce the same pages. The server stages those like any other
catalog asset and re-paths each export to a server-owned location.

That re-keying is the load-bearing step, and it is the same id problem
[`design-references.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/design-references.mjs) exists to solve: a node
carries the *repo's* discovery preview id, and a published catalog keys everything on the route-safe
serve id. Handing the manifest over unchanged would give the server ids that render nothing.

### Inlining third-party markup is a trust boundary, and it is enforced here

A catalog branch is third-party data, and this is the one place the server puts its markup into the
document tree. Every export is run through `SvgSanitizer` **at catalog load** — an allowlist of
elements and attributes, `on*` handlers dropped before the allowlist is even consulted, no
`<script>` / `<foreignObject>` / `<a>` / `<animate>`, URL-bearing attributes judged by *value* so
`url(#clip0)` survives and an `http:` beacon does not, DOCTYPEs refused so an export cannot read a
file off the host. A page whose export doesn't survive that is dropped, not served unsafely. The
`/pages/<id>.svg` asset route answers the **same sanitized markup**, because two different answers
for one URL is how a check gets bypassed.

The server still holds **no Figma credential and never talks to Figma** — the deep link on an
outline is reassembled from a validated file key and node id against a literal origin, exactly like
the per-preview spec link.

**Opt-in.** Nothing appears unless the catalog's repo commits an import; a repo that has never heard
of the feature publishes exactly what it did before.

## The design-parity view (`/<system>/parity`)

A catalog landing links this page as **design parity**, beside — not instead of — its comparison
actions: **compare to Figma** is the side-by-side table (`/<system>/compare?format=reference`), and
this page answers the question that table can't: *has this catalog's code drifted from the design
file it is specified by?* Its subheading links back out to that whole-catalog **Figma ↔ PNG** table
for every mapped component at once. The design tool the catalog is specified by — read from
`source.provider: figma` on its references, or from a Figma file named by its parity feed — names
the comparison action, falling back to **compare to design references** when no tool can be named.

![The design-parity view](images/serve-parity-light.png)

![The same page on a dark surface](images/serve-parity-dark.png)

Four bands, in the order a reader needs them:

1. **Where we stand** — how many components carry a design reference, how many Figma comments are
   open, and when each side last moved.
2. **Needs a look** — components that moved on **one side only** inside the window. This is why the
   two feeds share a page rather than sitting in two tools: a component with a commit and no design
   change (or a design comment and no commit) is exactly where the render and its reference are
   about to disagree, and every row links straight to that component's Reference / Diff / Actual
   comparison.
3. **Recent activity** — the merged reverse-chronological feed: commits, Figma file versions, and
   Figma comments, filterable by lane. A row that names previews this session serves links inward
   to them; a row's outbound link opens the commit on GitHub or the node in Figma.
4. **Mapping** — components with no design reference (derived live), then the gaps only the publish
   job can see.

### Half of it is derived live; the other half is published

**Coverage is computed on the box**, per request, from the previews and design references the
session is already serving. So the view works for *every* catalog that maps anything, with no
pipeline change and no new file — and a stale feed can never claim a component is mapped after the
catalog dropped it.

**The activity itself is a published snapshot**, read from `parity/activity.json` on the delivery
branch. That split is forced, not stylistic:

- The server has no checkout, so it cannot `git log`.
- **The server holds no Figma credential and never talks to Figma** — the same rule that keeps
  `source.uri` on a design reference informational (see [above](#opening-the-figma-node-a-preview-is-specified-by)).
  A dashboard that called `GET /v1/files/:key/comments` at request time would mean a write-capable
  design-file token on a public box, and page loads that fail when Figma rate-limits.

The publish job has both, and already holds `figma_token` to rasterize references. So it snapshots
the feed at publish time and the server only renders it — which also makes the page reproducible
(every visitor sees the same feed) and diffable (the delivery branch keeps its history). The page
says so: the **Feed details** disclosure names the repo, the file, and when the snapshot was taken,
because "nothing changed in Figma" and "we last looked a week ago" are different claims.

### The wire format

`parity/activity.json`, schema `compose-preview-activity/v1`. Every field is optional; a lane that
produced nothing is omitted rather than published empty.

```json
{
  "schema": "compose-preview-activity/v1",
  "generatedAt": "2026-08-06T09:12:00.000Z",
  "windowDays": 30,
  "code": {
    "repo": "yschimke/m3-catalog",
    "ref": "main",
    "events": [{
      "sha": "4e73ec2…",
      "subject": "fix(button): tighten the filled button's label padding",
      "at": "2026-08-05T10:00:00+00:00",
      "author": "yschimke",
      "previewIds": ["button-filled__ideal__default__light"],
      "components": ["Button/Filled"]
    }]
  },
  "figma": {
    "fileKey": "ocdacdEsnHipMJD3egzxKb",
    "fileName": "Material 3 Design Kit",
    "versions": [{ "id": "3928471", "at": "…", "label": "…", "description": "…", "author": "Dana" }],
    "comments": [{
      "id": "9182",
      "at": "2026-08-04T08:00:00Z",
      "message": "The switch track reads 2dp short against the M3 spec sheet.",
      "author": "Dana",
      "resolved": false,
      "nodeId": "51592:4768",
      "previewIds": ["switch-on__ideal__default__light"],
      "components": ["Switch/On"]
    }]
  },
  "gaps": [{
    "kind": "unmapped-design-node",
    "detail": "Published in the design file, but no design-map entry names it.",
    "ref": "figma:ocdacdEsnHipMJD3egzxKb/51827:5859",
    "component": "Bottom sheet / Modal"
  }]
}
```

**`previewIds` are route-safe serve ids, not discovery ids.** A design map names the raw discovery
id the daemon keys renders on (`sections.ButtonsKt.FilledButton_Light`), while the server keys a
preview by the id derived from its image path (`ServeCatalogStore.previewIdFor`). The emitter
translates through the published `catalog.json` — which carries both — before writing an event,
because the server filters every event's ids against the live catalog and simply drops the ones it
doesn't recognize. Publishing the discovery id would therefore be *silent*: the page still renders,
every row just loses its link to the comparison, and the feed degrades into the pair of unrelated
changelogs it exists not to be.

That translation is deliberately **incomplete rather than approximate**. A catalog image carries the
*sanitized* in-bundle id (`sanitizeBundleEntryId`), so an exact match is tried first and a sanitized
one second — but sanitizing is lossy, and `assignBundleEntryIds` in the plugin resolves collisions by
letting the first claimant keep the base form and suffixing the rest. Where two previews share a
sanitized key the raw→route direction genuinely isn't invertible from the catalog, so that key
resolves to *nothing*. Reproducing the plugin's suffix assignment in JavaScript would be a third
restatement of a Kotlin derivation with nothing checking it, and its failure mode is a link that
quietly points at the wrong component — worse than no link, because a reader who lands on the wrong
comparison has no way to tell.

`gaps[].kind` is one of `dangling-mapping` (the map names a preview the catalog no longer
publishes), `unrendered-reference` (a mapped node whose raster couldn't be published), or
`unmapped-design-node` (a component in the design file nothing maps to). An unknown kind is dropped
rather than rendered as a mystery row. Note what is *not* a gap kind: "this preview has no design
reference" — the server derives that itself, so a stale feed can't contradict the catalog in front
of the reader.

**A catalog is third-party data carrying free text other people wrote** (commit subjects, comment
bodies), so nothing in this file is trusted. Every string is HTML-escaped, an event with no
parseable timestamp is dropped (the feed is ordered by time), over-long text is truncated rather
than dropped, and the two outbound link shapes are **reassembled** from a validated repo/sha and a
validated file-key/node-id against literal origins — a catalog declaring `javascript:…` produces no
link at all rather than an attacker-chosen href.

### Where the feed comes from

The `Publish design-parity activity` step of
[`design-artifacts-reusable.yml`](../.github/workflows/design-artifacts-reusable.yml) runs
[`emit-parity-activity.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/emit-parity-activity.mjs), immediately
after the references step so the catalog is final. It reads:

- **code** — `git log --name-only` over the window, joined to previews through `design-map.json`'s
  `code` handles (a changed file path → the entries under it → their preview ids). `actions/checkout`
  clones at depth 1, so the step deepens the checkout to the window first; failing that, the code
  lane is warned about rather than published empty, because an empty lane reads as "nothing
  changed".
- **design** — `GET /v1/files/:key/versions` and `GET /v1/files/:key/comments`, both read-only, with
  the file key taken from the design map's own `figma:` refs (nothing extra to configure). A pinned
  comment's `client_meta.node_id` is joined back through the map to the previews it specifies —
  that join is what turns "a designer commented" into a link to a comparison. Replies are dropped
  (a thread's openers are the signal) and only a display name is published, never an email.
- **gaps** — computed against the published `catalog.json` and, with a token, the file's component
  list. `unrendered-reference` is *derived* rather than reported: the reference step's warnings are
  gone by the time this runs, so the emitter instead reads the `references/index.json` it just
  wrote — which records each reference's design-map `code` handle — and reports a mapped entry
  missing from it. Only with a token, since without one that step skips `figma:` entries by design
  and "missing" would mean "never tried".

The staging side matters as much as the producing side: a served catalog is a fresh tree assembled
from explicitly fetched parts, so `ServeCatalogStore` copies `parity/activity.json` into it
(validating first) exactly as it does the reference and annotation manifests. A file nobody stages
is invisible to the host however faithfully it was published — and the failure is silent, because
the page falls back to coverage-only rather than erroring.

Fail-soft throughout, like the reference step: no token ⇒ the code lane and the gaps still publish,
which is the normal state for a fork or a PR run. A repo with no history, no design map and no token
writes nothing at all, so the step runs unconditionally for every catalog. `--strict` gates on any
skipped lane.

The pure half lives in [`parity-activity.mjs`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/parity-activity.mjs) and
unit-tests without an `npm ci`; its output is committed as
[`fixtures/parity-activity.json`](https://github.com/yschimke/design-parity/blob/main/packages/export-driver/fixtures/parity-activity.json) and
loaded by the Kotlin reader's own test, so the two languages can't drift apart silently.

### `?format=json`

`GET /<system>/parity.json` (or `?format=json`) returns the same dashboard as data — schema
`compose-preview-serve/parity/v1`, with `coverage`, `drift`, `activity` and `gaps`. It is the
derived view rather than a passthrough of `activity.json`: coverage isn't in that file, and the
preview ids here have already been filtered to ones the session actually serves. A CI check can gate
on `coverage.percent` or on `drift` being empty without scraping HTML.

## The parity loop: report, accept, verify, close

The dashboard above says *how far apart* the two sides are. This section is about what a catalog
owner does with one difference — from the moment somebody sees it to the moment the issue closes and
the record that described it is deleted. The design record, with the reasoning behind every rule
here, is
[`docs/design/COMPONENT_PARITY_WORKFLOW.md`](design/COMPONENT_PARITY_WORKFLOW.md); this is the
shorter, operational half.

### 1. File it from the comparison

Open the focused **Reference / Diff / Actual** page for the preview
(`/<system>/compare/<previewId>?reference=<referenceId>`) and use **report a catalog issue**. The
prefilled body carries a fenced ```compose-parity-locator/v1``` block naming the repository, system,
component, preview id, reference id, variant and any active overrides.

**Several comparisons in one issue.** On the comparison wall's reference lane each row carries a
checkbox beside its name. Tick the rows and the wall's own report — "report a catalog issue", at the
top of the page — grows one locator block per ticked row, so the umbrella issue reaches the Bugs
column of every row it names instead of none of them. One block per **component**: the producer
refuses a body naming a component, a preview or a reference twice, and refuses the whole body, so
the wall disables a second variant of a component you have already picked rather than letting you
file an issue that would silently index nowhere. Ticking nothing files exactly the page-scoped
report the wall filed before.

**Leave the block alone.** It is the issue's machine-readable identity, and it is what the index
below joins on: an issue whose fence has been edited, reformatted or deleted is skipped when the
index is regenerated, so it silently stops appearing on the component's page. Everything a human
wants to say goes above or below it. A hand-written issue needs a block pasted in — the preview
server's URL is a reproduction link, not the identity, because hosts, tokens and branches change.

Filing a report **accepts nothing**. It records a difference; whether that difference is tolerated is
a separate, committed decision (step 3).

### 2. Label it for triage

Two small label vocabularies, both low-cardinality on purpose:

| Label | Means |
| --- | --- |
| `area:spec` | the design reference is wrong or out of date |
| `area:component` | the code doesn't match a correct spec |
| `area:preview` | the fixture is wrong — wrong state, theme, size, knob |
| `area:renderer` | the render pipeline drew it wrong |
| `area:comparison` | the comparison or its scoring is wrong |
| `parity:regression` | it used to match and no longer does |
| `parity:known-difference` | tolerated, with an acceptance (step 3) |
| `parity:verification-needed` | nobody has established yet whose it is, or a fix landed and the comparison has not confirmed it |
| `parity:upstream` | the framework or design system the catalog builds on, not the catalog |
| `parity:catalog` | the catalog's own code draws it wrongly |

The last three are also the report form's own question — **"Where does it belong?"**, beside the
Summary field. Whatever is chosen there rides to GitHub as the `labels` parameter, so the label is
applied as the issue is opened, and the body's `**Where it belongs:**` line says the same thing in
prose for a repository that has no such label to apply. It defaults to `parity:verification-needed`,
which is the honest answer when the reporter cannot tell — the point of asking on the comparison is
that the person looking at both pictures is best placed to say, not that they must guess.

Labels are **enrichment, not identity** — they are read when present and ignored when absent. There
is deliberately **no label per component**: that is what the locator is for, and a few hundred
component labels would make the tracker unusable while answering a question the locator already
answers exactly.

Issues reach the component pages through `parity/issues.json` on the delivery branch, regenerated by
a small workflow in the catalog repo on every issue event. It commits one path and needs no
re-render, so a relabelled issue reaches a serving host within one refresh tick. Set-up is in
[Publishing the issue index](#publishing-the-issue-index) below.

### 3. Accept one difference — narrowly, and against an issue

Some differences are deliberate and are going to stay for a while. An **acceptance** records exactly
that difference so it stops reading as an untriaged regression, without turning into an ignore
rectangle. It lives in the **source** repo, beside `design-map.json`:

```
.design-parity/
  known-differences.json            # compose-preview-known-differences/v1
  known-differences/
    m3-iconbutton-tonal-glyph/
      mask.png                      # binary mask, canonical plane
      accepted-candidate.png        # the accepted crop, same plane
```

Each record carries a stable `id` (which is also its directory name), a **mandatory `issue` URL**,
the locator scope it applies to (`system` / `component` / `previewId` / `referenceId` / `variant`),
the `plane` the mask was authored against, three hashes (`referenceSha256`, `maskSha256`,
`acceptedCandidateSha256`), a `candidateTolerance`, and optionally an `element` selector with its
authoring-time bounds and its own `tolerance`.

Things that refuse a record outright, so they are worth getting right first time:

- **`mask.png` must be 8-bit greyscale, colour type 0, no `tRNS`, samples strictly `0` or `255`.**
  The encoding is checked in the PNG header, not inferred from the samples, because a browser decode
  normalises everything to RGBA and would not see the difference. An indexed or RGBA mask is
  `mask-encoding-invalid` even when its samples look binary.
- **All three hashes must match the committed bytes.** An edited mask with an unchanged record would
  silently widen what is suppressed, so a mismatch is a refusal, not a degrade-to-normal.
- **`0 ≤ candidateTolerance ≤ 8`** (8-bit channel distance; `2` is a sensible value) and
  **`0.0 ≤ element.tolerance ≤ 0.25`** (`0.1` is sensible). Out of range is
  `tolerance-out-of-range`.

**A tolerance that needs to be large is evidence the acceptance is wrong.** Both numbers exist for
resample and round-trip slack; widened far enough, either one turns the acceptance into exactly the
blanket ignore the model exists to prevent — a large `candidateTolerance` lets any future candidate
match the accepted crop, and a large `element.tolerance` lets the element drift away from the region
the mask covers. If the difference cannot be captured within those bounds, the honest move is a
smaller mask, a different element, or no acceptance.

What an acceptance does **not** do is hide the raw finding. Reports carry `raw`, `unaccepted` and
`accepted` as three independent numbers, and the comparison page shows all three: `raw` is the pair
as though nothing had been accepted and is never suppressed. Pixels outside the mask are compared
normally; pixels inside are compared against the recorded accepted crop, so a *new* difference in
the accepted region still shows up.

There is currently **no UI for authoring a mask** — a human writes the record and produces the two
PNGs. That is tolerable while acceptances are rare and deliberate, which is what they should be.

### 4. Read the statuses, and act on them

Every acceptance gets a verdict per comparison, shown in the band under the focused comparison, and a
catalog-wide roster on the dashboard's **Known differences** panel. The two answer different
questions and neither replaces the other: the band judges *this pair's pixels*; the panel walks the
whole document with no comparison at all, which is the only way to see an acceptance that no
comparison scopes in any more.

| Status | Means | Do |
| --- | --- | --- |
| `valid` | still matches what was recorded | nothing |
| `resolved` | the difference is gone | delete the record — step 5 |
| `invalidated` | the reference, plane, candidate or element changed under it | re-check by hand: either the fix landed or a *new* difference arrived |
| `refused` | the record or an artifact is broken | fix the record; it is suppressing nothing meanwhile |

`refused` carries the reason as a token — `artifact-unreadable`, `mask-encoding-invalid`,
`tolerance-out-of-range`, and so on. One of them is worth naming here because it is what the
dashboard panel exists for: **`orphaned-target`**, an acceptance naming a preview, reference,
component or variant this catalog no longer has. It is scoped into no comparison by definition, so
it appears only in that panel — the record outlived its subject, and it should be deleted or
re-scoped.

Alongside those, the dashboard joins each acceptance to its tracking issue's state and lists the ones
whose issue is **closed while the record is still committed** — the leftover half of a loop that only
half-finished. That join is **positive evidence only**: an acceptance whose issue the index does not
mention stays *unknown* and is never reported as stale, because the index is fail-soft, capped, and
can lag behind a regeneration.

### 5. Close the loop in one change

When a difference is really gone, two things have to happen: the record and its directory are
deleted, and the issue is closed. They happen in **one pull request**, with a closing keyword in the
description, so the merge does both atomically. Deleting first would leave the issue as the only
record of a difference nobody can describe any more; closing first leaves any sibling acceptance
briefly stale against a closed issue.

One restriction on the automated half: "every acceptance linked to this issue" is not answerable from
a run that reads a single `known-differences.json`. Where ownership cannot be established, the run
deletes its own resolved records and **omits** the closing keyword, leaving the close to whoever can
see the other referencing documents. Deleting locally is always safe; closing is the half that needs
knowledge one run does not have.

### Publishing the issue index

The index workflow lives in the **catalog** repo and calls
[`parity-issues-reusable.yml`](../.github/workflows/parity-issues-reusable.yml) in this one. Two
things about its credentials are worth stating plainly, because getting either wrong looks exactly
like "no issues changed":

- **The caller must grant `contents: write` and `issues: read`.** A called workflow cannot widen the
  permissions its caller hands it, so the job block in the catalog repo — not the reusable workflow —
  is where those live. `contents: write` commits the one path onto `design-artifacts/<system>`;
  `issues: read` is what the producer reads.
- **A source repo other than the one running the workflow needs a token that can read it.** The
  default `github.token` is scoped to the repository it runs in, so an extra entry in `repositories`
  is read with `ISSUES_TOKEN` when one is configured. Point it at a credential whose installation
  actually covers every repository listed — a 403 from one of them is indistinguishable from a repo
  with no parity issues, and the index publishes happily without those rows.

A weekly `schedule:` run backs the issue-event trigger up, so a missed webhook costs at most a week
of staleness rather than being permanent.

## Two axes: trust × format

These are orthogonal. **Trust** decides attribution; **format** decides what draws the pixels. Neither
ever lets untrusted code run *on the server*.

> **The one deliberate exception: the playground.** `--playground` /
> `--playground-bundle` / `--playground-android-bundle` exist to compile and run someone else's
> snippet, which inverts the constraint above. (`--playground` adds a runtime **catalog selector**
> over the systems this host already serves; it changes which classpath a snippet compiles against,
> never who may compile — the gate below is the same either way.) Under `--public` the lane is
> admitted on either of two independent bases:
>
> - **contained** — the operator configures a per-session sandbox (`--playground-sandbox strict`, or
>   a `custom:` jail that supplies its own resource caps) **and** the startup probe proves that jail
>   blocks egress, contains the filesystem, and isolates the process namespace. The snippet then
>   runs in its own jailed JVM — one per snippet, killed at a hard wall-clock TTL — not on the
>   server proper. This is the posture that lets *anyone* compile.
> - **repo-access-gated** — GitHub auth is configured, so all three playground surfaces admit only a
>   signed-in user with access to `--github-auth-repo`. The snippet is then a repo collaborator's,
>   not a stranger's: the same trust level as the token-gated posture, and not the untrusted code
>   the constraint above is about. A sandbox is still applied when configured, as defence in depth
>   rather than as the precondition.
>
> Anonymous **and** uncontained is refused, and the startup log says which posture admitted the
> lane, so "admitted because collaborators only" is never mistaken for "admitted because
> contained". Design + profiles: [`docs/design/PLAYGROUND.md` §6](design/PLAYGROUND.md).
> Everything else on this page keeps the original constraint unchanged.

### Trust

A bundle/catalog is `Trusted(by …)` or `Unverified`. Trust gates only **server-side re-render** of a
bundle's *executable* Compose; the data tiers serve regardless. Three bases (`--trust-store
trust/producers.json`):

| Basis | How | Strength |
|---|---|---|
| **Signature** | An Ed25519 `signatures.json` signed by a key in the store's `keys` (`bundle sign`). | Strongest — cryptographic, offline. |
| **Branch** | The server fetched the catalog from a branch in the store's `branches` (e.g. `design-artifacts/*`). | Origin/TLS trust. |
| **Provenance** | A CI OIDC identity in the store's `oidc`. | Advisory — annotates an already-signature-verified bundle; full Sigstore/Rekor is a follow-up. |

Empty store ⇒ trust nothing (fail-closed). See [`trust/producers.json`](../trust/producers.json) for
the starter, and `compose-preview bundle keygen | sign | verify` to mint a key, sign a bundle, and
check a verdict.

The landing + viewer pages **badge** the session's verdict — green ✓ for a trusted
signature/branch/provenance, amber ⚠ for `unverified` (a live daemon-backed module carries no
badge):

![Trusted session badge on the landing page](images/serve-trust-badge-trusted.png)

![Unverified session badge on the viewer page](images/serve-trust-badge-unverified.png)

### Why a session is snapshot-only — the degradation banner

When a session can only serve **baked PNG snapshots** — an interactive/live lane the viewer would
otherwise offer is unavailable — the landing + viewer show an amber **banner under the header** that
says *why*, instead of leaving a visitor to guess from a dead "Live preview" toggle. The reason is
computed once, at catalog-load time (the point the fallback is actually decided, where it was
previously only logged to the server's stderr), and carried on the host so the same string appears in
the viewer and in `/api/previews`. The current reasons (`ServeDegradation`):

- **`catalog-baked-only`** — the delivery branch publishes no `liveBundle` this server can run (an app
  catalog that hasn't opted into the live tier, `remote-m3`, …). This is the common case.
- **`livebundle-unavailable`** — a `liveBundle` was declared but couldn't be brought up (its bundle or
  an externalized font failed to fetch/verify, or server-side re-render isn't enabled here); the
  detail names the cause.
- **`unverified-no-rerender`** — a live-capable catalog verified as `unverified`, so re-render is
  refused fail-closed (the trust badge already shows the amber verdict; the banner states the
  consequence).

The banner complements the viewer's per-control `cp-note` (which explains what an individual override
needs); a fully-live session shows neither. The programmatic form rides `/api/previews` as a
`degradations` array (`[{ "code", "detail" }]`), empty for a live session, so a client (the Figma
plugin) reads the same reason without scraping HTML.

![The degradation banner on a baked-only catalog's viewer](images/serve-degrade-banner.png)

### Format (each its own renderer; none executes code on the server)

| Format | In-browser | Server render | Data-only / safe | Server render needs trust |
|---|---|---|---|---|
| **Compose Android** | — | Robolectric (daemon) | no (runs Kotlin) | **yes** |
| **Compose MP (CMP)** | **Kotlin/Wasm** (browser sandbox) | Skiko desktop (daemon) | no (runs Kotlin) | server: **yes**; Wasm: sandboxed |
| **Remote Compose** | RemoteDocument player | player | **yes** | no |
| **Protolayout / Lottie** | web player | renderer | **yes** | no |
| **Baked PNG** | `<img>` | — | **yes** | no |

So: **CMP renders in the browser** (Wasm sandbox), **Compose Android uses the server**, and a **baked
PNG** is the universal fallback when an image is needed. Remote Compose / Protolayout are *separate,
data-only* formats — the safest uploads.

The CMP-Wasm tier is built (`:samples:cmp-wasm-catalog`): a CMP catalog session's viewer has a single
**"Live preview"** toggle (static snapshot by default) that, when a Wasm app backs the session,
mounts the M3 components client-side in a sandboxed iframe — no server round-trip, so safe even for
an unverified session. (When the session also carries a live daemon, the toggle prefers that stream;
the corner badge's icon flips ▪→▶ to show which lane is live.) The app is sourced two ways:

- **From the trusted branch (default).** When the `design-artifacts/<system>` catalog declares a
  `webRender` (a `web/wasm/` app committed to the branch), `--catalogs` fetches it alongside
  `catalog.json` + `images/` and serves it at `/wasm/<system>/` — **trusted by the same branch
  origin**, no local build needed.
- **From a local build.** `--wasm-dir <system>=<dist>` points at a `wasmCatalogDist` output, which
  overrides the branch app for that system (handy when iterating locally).

The `/wasm/` assets are sent with `Cache-Control` + an `ETag`, so the heavy skiko + app wasm (≈ 8 MB
gzipped) is cached and revalidated cheaply (304) instead of re-downloaded each viewer load.

## Running one

```bash
compose-preview serve \
  --module :samples:design-catalog-m3 \   # a base module (used only for ?session=/legacy; `/` is the index)
  --public \                              # open every route (no token)
  --catalogs \                            # listed on the front-page index; app systems may come from their own repo
      remote-m3,meshcore-mobile@yschimke/meshcore-mobile,homeassistant-remotecompose@yschimke/homeassistant-remotecompose \
  --catalogs-unlisted cadence@yschimke/cadence,compose-m3,wear-m3 \  # served at /<system>/ but NOT on the front page
  --trust-store trust/producers.json \    # who we trust (must list every catalog's branch/repo)
  --host 0.0.0.0 --port 8080

# The listed systems open at https://preview.coo.ee/remote-m3/ (and /meshcore-mobile/, etc.);
# cadence, compose-m3 and wear-m3 are served unlisted (reachable at /<system>/, off the front page).
# compose-m3 and wear-m3 are compose-ai-tools' own harness catalogs — they exercise the preview
# pipeline's features rather than being design-system references (m3-catalog is that) — so they
# stay reachable as a live smoke target without presenting as design systems on the index.
```

- **`--public`** drops the token gate (the deployed server is meant to be open). It is **safe by
  construction**: rendering a bundle/catalog executes no code, re-rendering untrusted Compose is
  refused, uploads are size-capped, and the `?url=` fetch is SSRF-gated (`--accept-bundles-from`).

### Serving any fetched bundle — no module upfront (`--bundle`)

A catalog is the *packaged* form of "a trusted producer publishes a branch". When you just have a
**preview bundle** — the executable `.bundle` the export pipeline emits, sitting on a GitHub branch or
a local disk — you don't need a `catalog.json` wrapper (or a local module to build) to render it
live. `--bundle <url|path>` (repeatable, `--bundle <name>=<url|path>` to name the session) fetches
the bundle at startup and stands it up as its own `/<name>/` session:

```bash
# A pure preview server — no --module, no local checkout, no Gradle build.
compose-preview serve \
  --public \
  --allow-render-trusted \
  --trust-store trust/producers.json \
  --bundle https://raw.githubusercontent.com/yschimke/compose-ai-tools/design-artifacts/compose-m3/bundle/compose-m3-bundle.png
# Opens the fetched bundle live at http://localhost:8723/compose-m3-bundle/
```

Same **trust × format** rules as a catalog, and the same fail-closed gate — a fetched bundle earns
the **live** (server-side re-render) lane only when it verifies `Trusted` **and** the operator passed
`--allow-render-trusted`:

- **Trusted by branch origin.** A `raw.githubusercontent.com/<owner>/<repo>/<ref>/…` URL is attributed
  to `<owner>/<repo>@<ref>`; if that branch is in the `--trust-store`, the bundle is
  `Trusted(Branch)` with no signature needed (same origin trust the `--catalogs` fetch uses).
- **Trusted by signature.** Any bundle (including a local `--bundle /path/app.bundle`) carrying an
  Ed25519 `signatures.json` signed by a key in the store is `Trusted(Signature)`.
- **Otherwise `Unverified`** → served **read-only as its baked PNGs**; its executable Compose is never
  re-rendered on the server (no RCE lever). The data tiers serve either way.

Desktop-backend only for the live lane (it rides the same `liveBundle` daemon path `compose-m3` uses:
`ServeBundleDaemon.materialize` extracts the bundle, resolves its classpath, and launches the render
daemon straight from it — no build). An Android bundle falls back to baked PNGs, fail-closed. A URL is
fetched from the operator's own command line, so — unlike the client `?url=` upload path — it is **not**
SSRF-gated (`--accept-bundles-from` doesn't apply); the operator chose the address. `--bundle` also
works **alongside** a `--module` (both are served); run it with no `--module` outside a Gradle project
to get the pure module-less server above.

## Sharing a document (`--accept-docs`)

A bundle is a whole preview session. Often what you actually have is **one generated document** — a
Remote Compose `.rc` an agent just emitted, a Lottie an animator exported — and one thing you want to
do with it: **let someone else look at it.** `--accept-docs` is that lane:

```bash
compose-preview serve --public --accept-docs --doc-ttl 3600 --port 8080
```

- **`GET /docs`** — a drop zone. Drag a document in (or pick a file, or paste a link when the host
  allows URL fetches) and the page hands back the permalink, ready to copy.
- **`POST /docs?name=<label>`** — the same thing for a script or an agent; the document is the request
  body. Answers `201` with `{"id","name","format","formatId","bytes","url","expiresIn",
  "expiresAtEpochSeconds"}`, where `url` is `/d/<id>`.
- **`GET /d/<id>`** — the permalink: the document played back **client-side** by its format's vendored
  player, with what the server could read out of it (size, version, frame count/duration, layers) and
  how long the link has left. `GET /d/<id>/raw` is the document itself.

![The /docs drop zone](images/serve-docs-upload.png)

![A shared Lottie playing at its expiring permalink](images/serve-doc-lottie.png)

```bash
# Share a Lottie an agent just generated, then hand over the link.
curl -sS --data-binary @loading.json 'https://preview.coo.ee/docs?name=loading.json'
# {"schema":"compose-preview-serve/doc/v1","id":"0YFhq8Kb…","format":"Lottie","url":"/d/0YFhq8Kb…",
#  "expiresIn":"1h", …}
```

For a Remote Compose document the CLI does the `curl` for you, resolving the host the way
`share-preview` does (`--serve-url`, `$COMPOSE_PREVIEW_SERVE_URL`, or a confirmed
`composePreview.serveUrl`) and printing the absolute link:

```bash
compose-preview rc upload build/compose-previews/renders/Card.rc --serve-url https://preview.coo.ee
# https://preview.coo.ee/d/0YFhq8Kb…
```

**Known formats** ([`ServeDocFormats`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeDocFormats.kt)) —
adding one is a registry entry plus its player bundle, not a new route:

| Format | Sniffed by | Played by | Player bundle |
|---|---|---|---|
| **Remote Compose** (`.rc`) | the `Header` op's `0x048C` magic | `RC.RcdPlayer` on a `<canvas>` | the same vendored player the preview viewer's canvas lane uses |
| **Lottie** (`.json`) | a Bodymovin object (`layers` + `fr`/`ip`/`op`) | `lottie-web` (SVG renderer) | vendored MIT build, `cli/serve/src/main/resources/lottie-player/` |

Why this is safe to leave open on a public box, and where its limits are:

- **Data only, played in *your* browser.** The host stores bytes and serves them back; the player runs
  in the viewer's browser. Nothing about a document ever executes on the server — same tier as the
  Remote Compose / Lottie rows in the format table above.
- **Content-sniffed, not name-trusted.** An upload must *be* a known document. A zip, a script, an
  HTML page, or an `.rc`-named impostor is refused — so the lane can't be used as a general file drop
  or to serve attacker-chosen HTML from the host's origin. `?name=` is only ever a display label.
- **The link is the capability, and it expires.** The id is 128 bits of `SecureRandom`, the page is
  `Cache-Control: private, no-store`, and the document is dropped from memory once `--doc-ttl`
  (default 1 h) is up — after which both `/d/<id>` and `/d/<id>/raw` 404 without saying whether the id
  ever existed. Share the link with one person, and it goes away on its own.
- **Bounded.** Per-document (8 MB), count (64) and total-memory (64 MB) caps; an upload burst evicts
  the shares closest to expiry rather than growing the heap.
- **`?url=` is fail-closed.** A client-supplied URL is fetched only when its host is on
  `--accept-docs-from` (empty ⇒ uploads only) — the same SSRF gate `--accept-bundles-from` applies.

On the deployed image set `SERVE_ACCEPT_DOCS=1` (plus optional `SERVE_DOC_TTL`,
`SERVE_ACCEPT_DOCS_FROM`); it's off by default.

## Uploading a preview image (`--accept-images`)

An agent that just changed a composable has the pixels — a rendered PNG on local disk — and one
problem left: [this repo's PR rule](../AGENTS.md#pr-workflow) says the before/after must be **embedded and
viewable inline** in the pull-request body, and `![](file:///tmp/before.png)` is not a URL GitHub can
fetch. `compose-preview share-preview` solves that with a gist or a pushed capture branch, both of
which need credentials a hosted agent session often doesn't have (`gh`, or push rights on the repo).
`--accept-images` is the third mechanism, and needs neither:

```bash
compose-preview serve --public --accept-images --image-upload-repo yschimke/compose-ai-tools --port 8080
```

```bash
# On the agent's box: upload the render, get the line to paste.
curl -sS -H "Authorization: Bearer $(gh auth token)" \
  --data-binary @build/renders/android/ButtonPreview.png \
  'https://preview.coo.ee/images?name=after.png'
# {"schema":"compose-preview-serve/image/v1","id":"K3f…","format":"PNG","width":360,"height":128,
#  "path":"/i/K3f….png","url":"https://preview.coo.ee/i/K3f….png",
#  "markdown":"![after.png](https://preview.coo.ee/i/K3f….png)","uploadedBy":"yschimke",
#  "expiresIn":"7d", …}
```

- **`POST /images?name=<label>`** — the image is the request body. Answers `201` with the JSON above;
  `markdown` is the finished embed line, so a caller never has to assemble it. That removes the
  assembly mistakes, not the ``![alt](`url`)`` backtick form itself — those backticks are usually
  injected in transit rather than authored, and the [`PR Body Syntax`](../.github/workflows/pr-body-syntax.yml)
  workflow is what strips them from a PR description (see [AGENT_GUIDE.md](AGENT_GUIDE.md), which covers what
  that net does and does not reach). `?name=` is a display label and the alt text — never a path,
  never the format decision.
- **`GET /i/<id>.png`** — the image itself, with `X-Content-Type-Options: nosniff` and a
  `Cache-Control` that expires with the link.

**From the CLI, not curl.** `share-preview` grew a third mechanism for exactly this, and it is what
an agent should actually reach for — it uploads every image, rewrites the report's relative links,
and hands back the finished markdown to paste:

```bash
# $GITHUB_TOKEN (or $GH_TOKEN, or `gh auth login`) supplies the credential; there is deliberately
# no --github-token flag, since an argument is visible in `ps` and in CI logs.
compose-preview share-preview report.md before.png after.png \
  --mechanism serve --serve-url https://preview.coo.ee
```

**A project can name its own preview server**, and then this is simply what `share-preview` does —
no flag, no environment variable, for everyone working in the repo:

```properties
# gradle.properties
composePreview.serveUrl=https://preview.coo.ee
```

Precedence is the version pin's: `--serve-url` → `$COMPOSE_PREVIEW_SERVE_URL` →
`gradle.properties`. `compose-preview doctor` reports which one is in effect
(`project.preview-server`), because a setting that changes where your renders go without appearing
on the command line should be answerable by `doctor` rather than by reading source.

**A checkout supplies the value, never the trust.** `gradle.properties` is a file *any pull request
can edit*, and checking a branch out to look at it is how you review one — so a project-named host
that took effect on its own would mean that opening somebody's PR and running the ordinary
`share-preview` hands them your GitHub token. HTTPS proves nothing here: an attacker's host has a
certificate too. So a host named by the project is used only once something **outside** the checkout
confirms it:

```bash
# Narrow: that host, only while the checkout's origin is that repository.
export COMPOSE_PREVIEW_SERVE_HOSTS=yschimke/compose-ai-tools=preview.coo.ee
# Broad: that host, for every repository on this machine. Right for a CI image that only ever
# builds its own repos; too wide for a laptop that clones strangers' code.
export COMPOSE_PREVIEW_SERVE_HOSTS=preview.coo.ee
```

or `$COMPOSE_PREVIEW_SERVE_URL` naming it, or your **user-level** `~/.gradle/gradle.properties`
(which no checkout can write), or `--serve-url` typed for the run. Unconfirmed, `share-preview` falls
back to gist/branch and says why; `doctor` reports it as a warning. Confirmation matches on the host
exactly, so `preview.coo.ee.evil.example` is not `preview.coo.ee`.

The scoped form closes a smaller gap than the gate itself: a bare host is a standing grant, so a
branch of *any* repo could name a host you confirmed for a different one and cause an upload you
didn't ask for. It cannot hand anyone your credential — the destination is still a host you trust —
which is why the bare form stays supported rather than being removed.

Only the **URL** is project configuration: no credential is ever read from a committed file — the
GitHub token comes from the environment or a protected file, per run.

### This repository

`compose-ai-tools` names `preview.coo.ee` in its own `gradle.properties`, so `share-preview` uploads
there once the host is confirmed. Confirm it where the confirmation belongs — **outside the
checkout**, which for each context means:

| Context | Where the confirmation goes |
| --- | --- |
| A developer's machine | shell profile, or `~/.gradle/gradle.properties` |
| GitHub Actions | a repository or organisation **variable**, referenced from the workflow |
| A cloud agent sandbox | the environment's own variables, set when the environment is created |

Deliberately *not* a file in this repo — an exported variable in a checked-in script would be the
checkout confirming itself, which is the thing the gate exists to prevent. Until one of the above is
set, nothing changes: `share-preview` keeps making gists or capture-branch pushes, and says why once.

Naming a host is therefore a deliberate act with a consequence worth stating: for everyone who has
confirmed that host, it makes uploading the default path, and an uploaded image is readable by anyone
holding its link. The client refuses to
send the credential over plaintext to anything but a loopback host, refuses a URL with credentials
in it, and never follows a redirect while carrying it.

**Or an agent grant, with no GitHub credential at all.** A hosted agent session often cannot satisfy
the rule below — Claude Code on the web, for instance, injects its GitHub credential only for
`api.github.com`, so what reaches this host is a placeholder the host then asks GitHub about and is
told nothing useful. The [agent access grant](design/AGENT_ACCESS_GRANTS.md) flow is the way through:
an operator who runs the lane may let a grant carry the `images` capability, and a human ticks it
per request.

```bash
# The operator, once, at startup. The --github-auth-* block is not decoration: a --public box with
# no sign-in has no way to tell an operator from a visitor, so --agent-grants is refused there —
# somebody has to be able to approve. --image-upload-repo is omitted deliberately, so the image
# lane gates on --github-auth-repo; naming a DIFFERENT repository is refused with this capability,
# because a signed-in approver's access is only ever verified against the sign-in one.
compose-preview serve --public --accept-images \
    --github-auth-client-id "$ID" --github-auth-client-secret "$SECRET" \
    --github-auth-cookie-secret "$COOKIE" --github-auth-repo yschimke/compose-ai-tools \
    --agent-grants --agent-grant-capabilities images

# The agent, per task — prints a link and a code for a human to approve:
compose-preview auth request --server https://preview.coo.ee --capability images \
    --label "before/after for #4446"
compose-preview share-preview report.md before.png after.png --mechanism serve
```

`share-preview` picks the stored grant up on its own (its host token resolves `--serve-token` →
`$COMPOSE_PREVIEW_SERVE_TOKEN` → the grant store — the `serve`-prefixed names, since this command
also carries a *GitHub* credential and the two must not be confusable), so nothing else about the
invocation changes. The
upload is attributed to the grant and its approver — `uploadedBy` reads
`agent grant 682daf65 (approved by @yschimke)` — and the capability is off unless the operator asked
for it *and* a human ticked it, so nothing here widens what an existing box already does.

**Who may upload with a GitHub credential.** Not "anyone", on any host, ever — including a `--public`
one:

- The caller sends `Authorization: Bearer <github-token>`, and the server asks **GitHub** who that is
  and whether they have access to `--image-upload-repo` (falling back to `--github-auth-repo`). The
  bar is the same one the playground applies ([`GitHubOAuthVerifier`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeGithubAuth.kt)):
  write access on a public repo, any real grant on a private one. No access, no upload — `403`.
- It is a **bearer token, not the OAuth cookie**, because the whole audience is headless: a CI job or
  a cloud coding session holding a token, not a browser that can round-trip a redirect. That also
  means the lane needs no OAuth app — a box with no `--github-auth-*` config at all can run it,
  given a repository to check against. Without a repository it **refuses to start**, loudly: a gate
  with nothing to check is not a gate.
- **Both kinds of token a headless caller actually has** are accepted. A *user* token (`gh auth
  token`, a PAT) is verified as that user. A *GitHub App installation* token — what
  `${{ github.token }}` is inside every Actions job — has no user behind it, so `GET /user` refuses
  it; it is verified instead on the installation's own **write** permission on the gating repo and
  attributed to `[app-installation]`. Two narrowings there: write is required whether the repo is
  public or private (a fork's read-only workflow token must not be able to post), and an
  installation token is refused outright when `--github-auth-users` narrows sign-in, since that list
  names people.
- The token is used for two GitHub reads and dropped. It is never stored, logged, or echoed back; the
  verification cache is keyed by its SHA-256, and the host installs no request logging that could
  capture an `Authorization` header.
- **What the uploader is trusting.** Verification means the host *holds* that credential for the
  length of a request. Point this at a host you trust with a repo-scoped credential, and prefer a
  short-lived one: in CI, `${{ github.token }}` expires with the job where a personal access token
  does not.
- Two budgets, both from `--image-rate-limit` (default 60/minute, `0` disables). The first is
  charged **before** verification and keyed by client address — verifying costs a synchronous call
  to GitHub, so a spray of unique invalid tokens must not buy one outbound request per guess. The
  second is charged per verified account, which is what bounds a real caller across addresses.

**Who may read: anyone with the link, deliberately.** This is the one asymmetry in the lane and it is
load-bearing. GitHub renders an embedded image by fetching it through its own proxy, **anonymously**
— so an authenticated read would mean the PR body never paints, and the feature would not exist. The
document lane's trick of appending the host token to the permalink is worse than useless here: the
destination is a *pull request*, so that would publish the server's browse token to everyone who can
read it. Instead the 128-bit `SecureRandom` id is the whole grant, exactly as it is for `/d/<id>` —
nothing is listed, nothing is browseable, and there is no index of what the box holds.

On `/status` the lane shows as one row in the Configuration block — `Accept images · on (7d links)`,
beside the document lane's — and `/status.json` carries `acceptImages`, `imageTtlSeconds`,
`imageUploadRepository`, and what the store is holding. Both states are captured in
[docs/design/evidence/serve-image-lane](design/evidence/serve-image-lane/README.md).

**What an uploader is publishing.** The link is unguessable, but it is not access-controlled: anyone
holding it can fetch the image, and an image embedded in a PR body is handed to GitHub's proxy and to
every reader of that PR. That is the intended trade — it is what makes the lane work at all — but it
means an upload is a **publication decision**, not a share with the repo's collaborators. Don't put
anything through it you wouldn't attach to a public pull request: a render of an unreleased screen, a
screenshot with real user data or a token visible in it, stay off a public host.

**Lifetime and bounds.** Links live 7 days by default (`--image-ttl`), in memory, dropped on expiry
and on restart; 256 images / 128 MB max, oldest evicted first. GitHub's camo proxy caches an embedded
image, so a body usually keeps painting after the source expires — but **that is a cache, not a
guarantee**. Evidence that has to survive indefinitely belongs on a capture branch
(`compose-preview share-preview`, SHA-pinned by design); this lane is for the box where that is not
available.

**Raster only** ([`ServeImageFormats`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeImageFormats.kt)) —
content-sniffed, so an upload must *be* one of these and a mislabelled file is refused on shape:

| Format | Sniffed by | Served as |
|---|---|---|
| **PNG** (`.png`) | the 8-byte signature + `IHDR` | `image/png`, or `image/apng` when an `acTL` chunk precedes `IDAT` |
| **GIF** (`.gif`) | `GIF87a` / `GIF89a` | `image/gif` |
| **WebP** (`.webp`) | `RIFF`…`WEBP` | `image/webp` |
| **JPEG** (`.jpg`) | `FF D8 FF` | `image/jpeg` |

SVG is deliberately absent: it is an image to a human and a scriptable document to a browser, so
serving one would hand an uploader active content on this origin.

On the deployed image, naming the gating repository is what turns the lane on:
`SERVE_IMAGE_UPLOAD_REPO=<owner>/<repo>` (optional `SERVE_IMAGE_TTL` / `SERVE_IMAGE_RATE_LIMIT`).
`SERVE_ACCEPT_IMAGES` is derived from it — that variable exists for nothing but this lane, so a box
where it is set and `POST /images` still 404s is nobody's intent — and an explicit `0` (shut with
the repository named) or `1` (insist without one, and get the server's own refusal) still wins. The
derivation does not key on `SERVE_GITHUB_AUTH_*`, whose repo the image defaults to
`yschimke/compose-ai-tools`: that would gate an adopter's upload lane on someone else's
collaborators. See [deploy/image/README.md](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/README.md#image-lane-on-previewcooee).

## Granting an agent temporary access (`--agent-grants`)

An agent you have asked to fix something needs to *look* at this server, and it can satisfy neither
gate: a private box wants `--token`, a public one wants a GitHub cookie from an interactive OAuth
redirect. The usual workaround — paste the operator token into the agent's context — hands over the
whole server, permanently, in a string that then lives in a transcript.

`--agent-grants` replaces that with a link you approve:

```bash
compose-preview serve --public --agent-grants \
  --github-auth-client-id … --github-auth-client-secret … \
  --github-auth-cookie-secret … --github-auth-repo yschimke/compose-ai-tools
```

The agent asks, and prints what it got:

```bash
compose-preview auth request --server https://preview.coo.ee --scope live --ttl 2h \
    --label "fix wear-m3-catalog#68"
```

```
Ask a human with access to https://preview.coo.ee to open this and approve:

  https://preview.coo.ee/agent-access/9c2Qk1pTf0Xb7hLm4nRzQA
  verification code: KX7M-9QD4

  They will be asked to grant: live · 2h · "fix wear-m3-catalog#68"
  The code above must match what they see on that page.

Waiting for approval (this request expires in 10m)…
```

You open the link, sign in if you aren't, and get a consent page: the verification code in large
type, what the agent said it was for, where it asked from, a checkbox per scope with plain-language
descriptions, and a lifetime you choose. Approve, and the agent's poll returns a bearer token it
uses exactly where the operator token would go — `?token=`, `X-Compose-Preview-Token`, or
`Authorization: Bearer`. Nothing else on the server changes shape.

![The approval page — the verification code as the loudest element, the agent's stated purpose and origin, a checkbox per scope with plain-language descriptions, a lifetime selector, and Approve/Deny](images/serve-agent-access.png)

The scope the approver may not pass on is *named* rather than quietly omitted ("Not offered:
playground — you do not hold it yourself on this server"), so a request that came back smaller than
it was asked for is explainable rather than mysterious. The page wears the server's own chrome in
both schemes:

![The same page in dark mode](images/serve-agent-access-dark.png)

Approving lands here, and this is the only place the grant's lifetime and fingerprint are stated
together — the token itself is never on screen:

![Access granted — the lifetime, the scopes, the grant fingerprint, and a link to the status page](images/serve-agent-access-granted.png)

**The link is not the credential.** It carries only a request id; the token is delivered to whoever
proves possession of a device secret the agent never printed. So forwarding the link, pasting it in
Slack, or having it logged by a proxy leaks nothing usable — the worst an interceptor can do is
approve a request whose token still goes to the agent that asked. That is also why approval is a
POST from the page and never a GET: an unfurler fetching the URL to build a preview card must not be
able to grant access by looking at it.

**The code is the anti-phishing control.** Someone who can get a message in front of you could send
*their* approval link dressed as the agent's; they cannot make your agent's terminal print their
code. Check that the two match — that is the whole job the code has.

**Scopes are cumulative, and capped twice.**

| Scope | What the agent may do |
|---|---|
| `preview` | Browse the catalogs, fetch rendered previews, read `/status` |
| `live` | Open live sessions — starts a render daemon on the box |
| `playground` | Compile and run Kotlin here |

`--agent-grant-scopes` is the operator's ceiling and defaults to `preview,live`; `playground` runs
caller-supplied code, so opting into it is a typed decision. The second cap is the approver's own
rights: on a GitHub-gated box, granting `playground` requires access to `--github-auth-repo`
yourself, so nobody can delegate a capability they don't hold.

A route that *commissions* a render wants `live` even where it looks like a read:
`/render/<id>.png` with an override query (or a `.svg` / `.slots` / `.a11y` suffix) and
`/bundle.zip` all put the daemon to work. A bare replay of baked bytes stays `preview`.

**The ingest lanes are outside all of this.** `POST /bundles/{name}` and `POST /docs` — the opt-in
routes where a *client* contributes content to your box — accept the operator token and nothing
else. A grant labelled "browse this server's catalogs" must not also be able to publish a document
or replace a named runtime bundle, and no wording on the consent page would have made that
agreeable.

**Everything expires, and you can end it sooner.** A request dies in 10 minutes; a grant lives for
what you chose, up to `--agent-grant-max-ttl` (default 8h, hard ceiling 24h). `/status` lists live
grants by fingerprint with a Revoke button beside each, plus any requests still waiting for you —
which is also the pleasant way to approve on a token-gated box, where the agent's printed link has no
`?token=` but your `/status` tab does. The store is in memory, so a redeploy ends every grant.

**Nothing ever prints a token.** `/status`, `/status.json`, the server log and every error message
carry a 12-character SHA-256 fingerprint instead. The audit line names the approver, the label, the
scopes, the lifetime and that fingerprint, on mint and on revoke.

The other `auth` verbs:

```bash
compose-preview auth status                      # grants, each checked against its server
compose-preview auth token                       # just the bearer, for scripting
compose-preview auth revoke                      # end it now, server-side and locally
compose-preview auth request --no-wait           # print the link and exit; status collects it later
```

`--no-wait` remembers the request, so once the human approves, the next `auth status` (or
`auth token`) picks the token up — the agent never has to hold a process open or ask twice.
`auth status` also *verifies*: it asks each server whether the grant it has on file is still live,
so one you revoked from `/status` is reported as gone rather than confidently listed until its local
expiry. A server it can't reach reads `unverified` rather than being thrown away.

`--json` emits JSON Lines, one compact document per line — a waiting `auth request --json` gives you
the request (with the device secret, if you'd rather drive the poll yourself) and then the grant.

Once a grant is stored, `share-preview --mechanism serve` against the same host picks it up without
`--serve-token`. A `--public` server with no GitHub auth cannot enable this at all: everyone there is
anonymous, so nobody could be said to have approved anything, and the flag is refused at startup
rather than becoming a button the internet can press.

On a **private** box that also runs GitHub auth, approving needs both: the server's `--token` *and*
a signed-in account. A session alone is not enough — otherwise any account your (by default empty)
`--github-auth-users` allowlist accepts could open a request and approve it themselves, minting a
grant into a server whose browse token they never had. In practice this is the `/status` route: the
page you already have open carries the token, and each waiting request has a **Review →** link.

On the deployed image the lane **enables itself where it can work**: leave `SERVE_AGENT_GRANTS`
unset and it comes on whenever this box has an approver — which, matching the server's own rule, is
either of:

- **`SERVE_GITHUB_AUTH_CLIENT_ID` / `_CLIENT_SECRET` / `_COOKIE_SECRET` all set**, or
- **a token-gated box** — `SERVE_PUBLIC` not `1`, with `SERVE_TOKEN` set.

Only a `--public` box with no GitHub auth has neither, and there the server refuses the lane
outright rather than letting anonymous visitors mint credentials. Neither flat default was right —
a hardcoded `1` would fail startup on exactly that configuration, and a hardcoded `0` shipped the
feature switched off on the box it was built for.

**What *approving* then requires is a separate question, and the two conditions stack rather than
substituting for each other.** Reaching the approval page needs, in order:

| Box | To approve you need |
|---|---|
| public + GitHub auth | a signed-in GitHub account |
| private, no GitHub auth | the browse token (`SERVE_TOKEN`) |
| **private + GitHub auth** | **both — the browse token *and* a signed-in account** |

The last row is the one to be deliberate about. The server's own front door comes first and a GitHub
session is not a substitute for it: without that rule, any account the (by default empty)
`--github-auth-users` allowlist accepts could open a request and approve it into a server whose
browse token they never had. In practice the token arrives for free — `/status` is where the waiting
requests are listed, and the page you already have open carries it in its links.

Set it explicitly to override in either direction: `SERVE_AGENT_GRANTS=0` opts out on a box that
*does* have GitHub auth, and `=1` insists on a box that doesn't — which reaches the server's own
refusal, deliberately, rather than being quietly downgraded to off. Optional knobs:
`SERVE_AGENT_GRANT_SCOPES`, `SERVE_AGENT_GRANT_MAX_TTL`, `SERVE_AGENT_GRANT_MAX_ACTIVE`,
`SERVE_AGENT_GRANT_RATE_LIMIT` — each rejects a malformed value at startup rather than silently
falling back to its default. The derivation is pinned by
[`deploy/image/test-agent-grants-default.sh`](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/test-agent-grants-default.sh). The
design, and why each control is where it is, is in
[docs/design/AGENT_ACCESS_GRANTS.md](design/AGENT_ACCESS_GRANTS.md).

## Deploying `preview.coo.ee`

Both container profiles take this config from env (the entrypoint maps `SERVE_PUBLIC`,
`SERVE_CATALOGS_FILE`, `SERVE_ADMIN_TOKEN`, `SERVE_GITHUB_AUTH_*`, `SERVE_TRUST_STORE`,
`SERVE_WASM_DIR`, `SERVE_ACCEPT_BUNDLES`, `SERVE_ACCEPT_DOCS` / `SERVE_DOC_TTL` /
`SERVE_ACCEPT_DOCS_FROM` → flags) and put **Caddy** in front for TLS. They default to the **open
public profile** (`SERVE_PUBLIC=1`); set `SERVE_PUBLIC=0` + `SERVE_TOKEN` for a token-gated box.

### GitHub auth for live lanes

A public catalog can stay browseable while code-running surfaces require a GitHub session. Configure
a GitHub OAuth app with callback `/auth/github/callback`, then set the OAuth secrets:

```bash
SERVE_GITHUB_AUTH_CLIENT_ID=...
SERVE_GITHUB_AUTH_CLIENT_SECRET=...
SERVE_GITHUB_AUTH_COOKIE_SECRET=... # at least 32 chars
```

With those set, live preview WebSockets require a signed-in GitHub user. `/playground`,
`POST /api/<version>/compiler/run`, and `/pg/<token>` require a signed-in GitHub user that also has
access to `SERVE_GITHUB_AUTH_REPO` / `--github-auth-repo`, where what counts as access depends on
that repository's visibility:

- **Public repo** — `admin`, `maintain`, or `write`. Read is deliberately not enough, because GitHub
  reports `read` for *any* authenticated user on a public repository; a read-level gate there would
  admit every GitHub account to a surface that compiles and runs submitted Kotlin.
- **Private repo** — any permission other than `none`. On a private repo a `read` grant is a real
  decision somebody made, so read-only collaborators keep playground access.

If the repository's visibility can't be determined, the stricter (public) rule applies. The browser
cookie stores only a signed, expiring login plus the repo access verdict, and is marked `secure` whenever
the request arrives over HTTPS (which is why a reverse-proxied box should set
`SERVE_GITHUB_AUTH_CALLBACK_BASE_URL`). The OAuth token is not stored.

**The requested OAuth scope follows the gating repo's visibility**, so a visitor is asked to consent
to as little as the check actually needs:

| `SERVE_GITHUB_AUTH_REPO` | scope requested |
| --- | --- |
| public | `read:user` |
| private, or visibility unreadable | `read:user repo` |

`repo` is GitHub's *full control of private repositories* — read and write, across every private
repo the visitor can reach. On a public gating repo it buys nothing: the access check reads
`GET /repos/{owner}/{repo}`, which is available there to a token with no repository scope at all. A
private gating repo genuinely needs `repo`, because classic OAuth apps have no read-only repository
scope. Visibility is probed once, anonymously, at first sign-in; if that probe can't answer, the
wider scope is requested, since over-requesting inconveniences a visitor while under-requesting
would fail their sign-in. Set `SERVE_GITHUB_AUTH_SCOPE` / `--github-auth-scope` to override.
Reverse-proxied deployments should also set
`SERVE_GITHUB_AUTH_CALLBACK_BASE_URL=https://preview.example.com` so the OAuth callback URL is stable.
When `DOMAIN` is set, the prebuilt image derives
`SERVE_GITHUB_AUTH_CALLBACK_BASE_URL=https://$DOMAIN`. Empty `SERVE_GITHUB_AUTH_USERS` allows any
signed-in GitHub user to use live previews; playground still requires access to
`SERVE_GITHUB_AUTH_REPO`. Set `SERVE_GITHUB_AUTH_USERS=alice,bob` to narrow sign-in to named logins
for both surfaces. The allowlist only ever **restricts** — naming a login does not grant it
playground access, which always comes from the repo check above.

**The viewer's "Live preview — sign in" chip names no repository, deliberately.** The gating repo is
the *playground's* bar; putting it in the Live chip's tooltip told a visitor they needed access to a
repo they had never heard of, which is the opposite of the rule and reads as "not for you"
([wear-m3-catalog#68](https://github.com/yschimke/wear-m3-catalog/issues/68), where an outside
contributor read a signed-out Live lane as a broken preview). The playground's own refusal still
names the repo, because there the access genuinely is the bar.

### A refresh never serves one host against another generation's files

A load stages its catalog into `<root>/<system>/.staging` and, when the tree is usable, moves it to
`<root>/<system>/g<n>` — a directory **no registered host is reading**. The session built from it is
registered at the end of the load; only then does `g<n>` become the live generation, and the previous
one keeps serving, from its own untouched files, until that moment.

That is a property the older shape could not have. It renamed the staged tree over one shared
`<root>/<system>`, and the registration of the host built for it came *later* — after the Wasm app,
the baked vectors, the live bundles, all of which are network work measured in seconds. Everything
read lazily from the bundle directory was exposed in that gap: `knownDifferenceArtifact`, design
reference rasters, preview PNGs. Hash-guarded content degraded to a refusal that self-healed on the
next tick, which is late rather than wrong; un-hashed content — a preview PNG, a raster — was served
as the new generation's pixels beside the old generation's metadata, with nothing to notice
([#4522](https://github.com/yschimke/compose-ai-tools/issues/4522)).

Generations are retired by the sweep at the **start** of the next load rather than at the swap, so a
request already reading the outgoing host has a full refresh interval to finish. Nothing there is
load-bearing for correctness: a directory a sweep misses costs disk, and the following sweep takes
it. On a fresh process nothing is live, so every generation left on disk by the previous one is stale
by definition and swept on the first load.

### Fetched catalog bytes outlive the container (`--catalog-cache-dir`)

`serve --catalogs` fetches each system's delivery branch into a directory the server creates with
`createTempDirectory`, so everything a catalog pulled is discarded when the container is recreated —
which on this image is what every rolled release performs. It is not only restarts: a catalog load
publishes into a fresh per-system generation directory and the sweep at the *next* load retires the
one before it, so **each reload throws an earlier generation away too**, including bytes the new
revision never changed.

For most of what a catalog fetches that costs little, because the baked PNGs are already lazy — a
grid fills them through the ordinary request path. The exception is the executable tier: each live
catalog's `liveBundle` runs to ~100 MB, its per-preview split bundles are fetched and repacked one
per edited preview, and the externalised font/resource pool is fetched beside them. On a box
publishing a couple of dozen catalogs that is the same download on every roll and every
regeneration.

`--catalog-cache-dir <dir>` puts those bytes in a content-addressed pool that outlives both events:

```
SERVE_CATALOG_CACHE_DIR=/catalog-cache   # the prebuilt image's default; `none` for a temp dir
```

**Unlike `--theme-cache-dir`, unset is not off.** A temp-directory pool is what this server has
always had, so falling back to one costs nothing that was not already being paid; what a durable
directory buys is that the bytes survive the container, and what `none` buys is the ability to say
they should not. The image mounts a dedicated `preview_catalog_cache` volume for it, kept away from
`preview_config` for the same reason the theme cache is.

#### What makes reuse safe here

A load does not read a branch. It resolves the delivery commit from the branch's Atom feed first and
pins every subsequent URL to it (`raw.githubusercontent.com/<repo>/<commit>/…`), so those reads are
**immutable by construction** — a cached answer can only ever be *the* answer. That is a stronger
position than the theme cache, which caches derived pixels and therefore needs a fingerprint of
everything that produced them plus a sample verification for whatever the fingerprint missed. Here
there is nothing to approximate, so there is no fingerprint, no TTL and nothing to revalidate.

Two rules carry it:

- **Only commit-pinned reads are pooled.** A load whose revision feed could not be read falls back
  to addressing the branch ref, which is a moving target; those reads stage exactly as they did
  before the pool existed and populate nothing.
- **Every blob is self-verifying.** A blob's file name *is* the sha256 of its bytes, so a read
  hashes and compares before returning, and a truncated or corrupted entry is re-produced rather
  than handed to a classloader. The externalised resources were already checked this way against
  the digest their manifest declares; the pool extends the same rule to everything it holds.

The pool is swept after the startup pass, after each later catalog publication, and on a periodic
daemon tick — oldest-touched first, down to `--catalog-cache-max-bytes` (8 GB by default), sparing
anything written in the last hour so the two replicas that overlap during a rolling update cannot
reclaim each other's bytes. The tick is what keeps the ceiling true once **request-path** reads
populate the pool: publication-time sweeps covered every writer only while every writer sat on the
load path, and a lazily-fetched preview or an `?at=<sha>` history read admits a blob with no
publication anywhere near it. Enforcement is a directory census, so it stays off the request path.
Sweeping on every publication and not only at boot is what stops a box that regenerates several
times a day accumulating each superseded revision's bundles for the life of the process; a rate
limit keeps a burst of publications to one census. Eviction is always safe: the worst a reclaimed
blob costs is the fetch that produces it again.

#### The small assets ride the same pool

The same rule extends past the executable tier to everything else a load reads by URL: the
`catalog.json` itself, the preview and reference indexes, the lazily-fetched baked PNGs, motion
captures, figma vectors and design pages — and, for free, the `?at=<sha>` permalink lane, which is
the same shape of read against an older commit.

Admission is decided by the URL rather than by a flag carried from the load, because these reads do
not all come from the current load's base: a pinned request addresses a commit the load never
resolved, and it is exactly as immutable. `ServeCatalogRevision.isCommitPinned` is what decides, so
the rule lives beside the regex a visitor-supplied `?at=` pin is validated against rather than in a
second spelling that could drift.

Only a successful read is stored. A `404` is a statement about one revision that callers already
cache in their own terms, and a throttle or a timeout is a statement about *now* — caching either
would turn a bad minute into a permanent answer.

`/status.json`'s `branchFetch` row gains a **`cached`** counter beside `attempted`, deliberately
outside it: the other fields describe what is happening between this server and GitHub, and folding
hits into them would make a warming cache look like a quietening branch. `cached` climbing while
`attempted` flattens across restarts is what working looks like.

#### Clearing it, and forcing a re-read

Two operator affordances, deliberately separate because they answer different questions:

```
DELETE /admin/catalog-cache          # discard every cached byte
POST   /<system>/refresh?force=1     # re-read this catalog even if its branch has not moved
```

**Both need the admin token**, including `?force=1` on a box that is otherwise open for browsing. An
ordinary refresh is safe to hand to any visitor because it short-circuits on an unchanged head — a
repeated call costs one `git ls-remote` — but forcing removes that short-circuit, so an anonymous
caller could drive a full re-stage (and, with a cold pool, a bundle re-download) in a loop. A server
with no `--admin-token` configured therefore has neither affordance at all, rather than having them
open to everyone.

`DELETE /admin/catalog-cache` is **whole-pool, not per catalog**, and that is not a shortcut. Blobs
are named by their own digest and shared between systems on purpose — a font fetched for one catalog
is the same file the next one reads — so no blob has an owning catalog to delete it by. Partitioning
by system to make a narrower button possible would give up the deduplication, which is worth more
than the button. Everything dropped is re-fetchable, so the cost of using it unnecessarily is
bandwidth. It responds with the pool's state afterwards, in the same shape `/status.json` reports.

`?force=1` exists because the ordinary refresh short-circuits on an unchanged branch head — the
thing that makes polling cheap, and right almost always, but it leaves no way to say *read it again
anyway*. Together the two are the full "prove it from the branch" sequence: clear the pool, then
force a refresh. The manual route is available even with `--catalog-refresh-interval 0`: that flag
turns the background *poller* off, which is a statement about cadence rather than about whether an
operator may ask.

#### Reading whether it is working

`/status.json` gains a whole-box **`catalogCache`** row: `blobs`, `bytes` against `maxBytes`, `hits`,
`misses`, `writes`, `evicted`, `corrupt`.

`hits` is the **aggregate** across all three lanes the pool serves — small assets, the executable
bundles, and the content-addressed resource pool — while `branchFetch.cached` counts only the
small-asset subset. So `hits` is normally the larger, and the gap between them is the executable
tier; they are not two views of one number, and reading them as one would make a healthy warm start
look inconsistent. What says the feature is working is either of them climbing while
`branchFetch.attempted` flattens across a restart.

Read **`persistenceConfigured`** and **`adopted`** first, and read them for what they are.
Everything else on this row looks the same whether the cache works or not: a temp-dir pool fills,
serves within-process hits and reports climbing writes, right up until the container is recreated
and none of it is there.

`persistenceConfigured: false` means the bytes are certainly being paid for and thrown away — set
`SERVE_CATALOG_CACHE_DIR` to a mounted volume. `true` means only that a directory was configured; it
is **not** proof the storage persists, because a configured path inside an image with no volume
mounted there is just as ephemeral and nothing in the server can tell those apart.

`adopted` is the evidence: blobs already on disk when the process opened the pool. Non-zero after a
restart is the cache actually having survived one, and `0` after a roll that should have found a warm
volume is the failure — invisible in every other field.

That distinction is not hypothetical. The image's compose file defaults `SERVE_CATALOG_CACHE_DIR` to
the `/catalog-cache` volume, but an already-deployed box keeps its own copy of that file: the
auto-update path rolls the **image**, never the compose. A server can therefore take every release
of this feature and still be running the cache in `/tmp`.

`corrupt` above zero says a volume is losing bytes, since every blob is named by its own digest and
re-verified on read.

**`mismatched` should be zero forever.** Content-addressing makes corruption impossible to serve —
a blob is verified against its own name on every read — but it cannot see a wrong *mapping*: a key
filed against the wrong content sha passes every check, because the blob under that sha hashes to it
perfectly well. After each pinned load the server re-reads a three-asset sample from the branch and
compares it against what the pool would serve; `audited` counts those checks and `mismatched` counts
disagreements. A non-zero `mismatched` means something the design treats as impossible has happened,
so it is worth an alert rather than a dashboard. The audit is a report, never a gate: it runs behind
the request path, and its only effect on a mismatch is to drop the entry so the next read
re-fetches. `blobs`/`bytes` against `maxBytes` says whether the sweeper is keeping up —
both are published by the last sweep rather than censused per request, so they lag a write by at
most one sweep interval; `/status.json` is polled, and an occupancy walk there would grow with
exactly the thing the cache exists to grow.

What this does **not** yet do is let a restart serve a catalog before it has talked to the branch.
The manifests are read from the pool now rather than the network, but the per-system directory is
still re-assembled on the boot path and the branch head is still resolved before anything serves.
That is the next step, and whether it is worth the complexity is a question for what these two
measure; see [the plan](design/CATALOG_CONTENT_CACHE.md).

### The catalog set is config, not image content

**Which catalogs a box publishes lives in a `catalogs.json` outside the image**, on the mounted
`/config` volume (`SERVE_CATALOGS_FILE`, default `/config/catalogs.json`). Adding a catalog is an
operator edit — or one `POST /admin/catalogs` — never an image rebuild or a CLI release:

```json
{
  "groups": [
    { "id": "design-systems", "heading": "Design Systems", "noun": "design system(s)" },
    { "id": "android-samples", "heading": "android/compose-samples", "noun": "sample(s)" }
  ],
  "catalogs": [
    { "system": "compose-m3", "repo": "yschimke/compose-ai-tools", "group": "design-systems" },
    { "system": "jetnews", "repo": "yschimke/compose-samples", "group": "android-samples",
      "attributionRepos": ["android/compose-samples"] },
    { "system": "cadence", "repo": "yschimke/cadence", "listed": false }
  ]
}
```

Each entry names the catalog's delivery repo, whether it's on the front-page index (`listed: false`
serves it at `/<system>/` but keeps it off the front door — that's how `cadence` is published), and
the **front-page section** it appears under. Nothing in the server knows any particular catalog's id:
grouping is entirely this config, and a catalog that declares no group is sectioned by its source
repo's owner (`joreilly org`), with unattributed catalogs in `Other`.

#### Which catalogs come back first

`"loadPriority": 20` on an entry moves it up the **startup fetch queue** — highest first, ties in
list order, default `0`. The initial load is one sequential pass, and a big catalog takes minutes to
fetch, verify and register, so on a rollout the queue's tail is unavailable for a while. Order used
to be positional only, which meant a catalog published through the admin API loaded *last* (a
runtime registration is appended), and on `preview.coo.ee` that was `m3-catalog` and
`wear-m3-catalog` — the two reference design systems the box most exists to serve (#4231). They now
lead the queue:

```json
{ "system": "m3-catalog", "repo": "yschimke/m3-catalog", "group": "design-systems",
  "loadPriority": 20 }
```

It changes **fetch order only** — not what is served, and not where a card renders: the list order
above is still the front page's, and the landing session `/` resolves to is still the first *listed*
entry in it. Loading stays best-effort per catalog too, so a prioritised catalog that can't be
fetched just fails earlier. `GET /admin/catalogs` reports each entry's `loadPriority` alongside its
load state, and re-POSTing an already-published entry with a changed priority converges it (see
below), so the deployment reconcile can change the order of a live box without a retire.

A `group` is a **claim checked against provenance**. The section applies only when the fetched bytes
really came from the entry's `repo` (or one of its `attributionRepos` — which is how Android's
samples, fetched from preview branches in the `yschimke/compose-samples` fork, are still credited to
`android/compose-samples`). So serving a third-party catalog under the id `compose-m3` can't make it
read as an official design system.

#### Which sections come first

`"priority": 100` on a **group** moves its section up the front page — highest first, ties in
first-appearance order, default `0`:

```json
{ "id": "design-systems", "heading": "Design Systems", "noun": "design system(s)",
  "priority": 100 }
```

Section order used to be positional only: sections came out in the order the catalog list first
reached them, so lifting a section meant reordering the catalogs under it — and a catalog published
through the admin API is *appended*, which dragged its whole section to the bottom however the file
read. On `preview.coo.ee` that put the reference design systems below the sample apps (#4601). The
two orders are now separate: the catalog list still orders the cards **inside** a section, the
group's `priority` orders the **sections**.

| Before — first-appearance order | After — `"priority": 100` |
|---|---|
| ![The front page opening on android/compose-samples](images/serve-home-section-order-before.png) | ![The front page opening on Design Systems](images/serve-home-section-order-after.png) |

Only declared groups carry one. A card that falls back to its source repo's owner heading sits at
the default `0`, and `Other` — the unattributed bucket — stays pinned last whatever any priority
says. `GET /admin/groups` reports each section's `priority`, and re-POSTing a group with a changed
one converges it in place (see below), so a live box can be reordered without a restart.

### Image seed vs deployment config

Two different things, kept in two different places on purpose:

| | Lives in | Is |
|---|---|---|
| **Image seed** | [`deploy/image/catalogs.json`](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/catalogs.json) + [`deploy/image/trust/producers.json`](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/trust/producers.json) | Baked into the image; copied to `/config/…` on **first boot only**. What an operator adopting the prebuilt image starts with. |
| **Deployment config** | `deploy/<deployment>/catalogs.json` + `producers.json` (e.g. [`deploy/preview.coo.ee/`](../deploy/preview.coo.ee)) | One box's published set. Applied over the admin API when config changes on `main`, with image publishes as a fallback; never baked. |

The seed carries **`compose-m3` only**, plus the single producer that publishes it — enough that a
bare `docker compose up -d` shows something real, and nothing that presumes a relationship with any
other project. It used to carry preview.coo.ee's full 17-catalog set and nine trusted producers,
which meant every adopter's front page opened on someone else's apps and inherited trust in repos
they had nothing to do with. On a box running the default `SERVE_ALLOW_RENDER_TRUSTED=1` that second
part isn't cosmetic — trust is eligibility for server-side execution.

So: publishing a catalog on **your** server is editing your own `/config/catalogs.json`, POSTing to
`/admin/catalogs`, or bind-mounting your own file — never waiting on this repo. Running the same
CI-side reconcile for your own box is `DEPLOY_CONFIG_DIR` + `DEPLOY_BASE_URL` pointing at yours.

After first boot the operator's `/config` copy always wins and an image pull never touches it.

`SERVE_CATALOGS` / `SERVE_CATALOGS_UNLISTED` still work as **additions** (`<system>@<owner>/<repo>`,
comma-separated) for a box that wants one extra catalog without editing config; a system named in
both keeps its config entry. Re-running [`deploy/image/setup.sh`](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/setup.sh) removes
the known legacy `SERVE_CATALOGS` override containing only `jetnews`, `jetchat`, and `jetlagged`, so
older `preview.coo.ee` deployments fall back to the config file cleanly.

### The admin API

Setting `SERVE_ADMIN_TOKEN` enables the admin surfaces on a **running** server: the catalog set, its
front-page groups, the top-level sites, and the producer-trust store. The first two are needed
together for either to be useful — publishing a catalog whose producer isn't trusted just serves it
as `unverified`.

#### Catalogs

Three routes for publishing catalogs:

| Route | Does |
|---|---|
| `GET /admin/catalogs` | the configured catalogs + each one's load state (`loaded` / `failed` / `pending` / `stale`) |
| `POST /admin/catalogs` | publish one catalog — the body is a `catalogs.json` entry |
| `DELETE /admin/catalogs/<system>` | retire a catalog: its session (and any live daemon) is dropped |

```
curl -H "X-Compose-Preview-Admin-Token: $SERVE_ADMIN_TOKEN" \
     -d '{"system":"cadence","repo":"yschimke/cadence","listed":false}' \
     https://preview.coo.ee/admin/catalogs
```

Each mutation is applied live **and** written back to `catalogs.json`, so it survives a restart; the
response carries a `warning` when the config file couldn't be written (the catalog is still serving,
it just won't come back). A registration fetches the branch **before** it's persisted, so a typo'd
repo fails with `502` rather than leaving an unservable entry for every future boot to retry;
malformed entries are `400` and re-publishing a served catalog is `409`.

#### Front-page groups

| Route | Does |
|---|---|
| `GET /admin/groups` | the sections a catalog entry may claim |
| `POST /admin/groups` | define a section, or restyle one that exists — `{"id","heading","noun","priority"}` |
| `DELETE /admin/groups/<id>` | delete it; its catalogs fall back to their owner heading |

Re-posting a group that already exists with a changed `heading`, `noun` or `priority` updates it in
place; an identical one is `409`. Defining a section also **re-resolves the claims of catalogs
already registered**. That matters
because a catalog's placement is resolved once, at registration, into a snapshot — so without this,
defining a section after its catalogs were published would collect nothing, and the cards would sit
under the owner fallback until a restart.

For the same reason `POST /admin/catalogs` on an id that's already published **converges its
listing** rather than refusing: re-posting an entry whose `group`, `listed` or `loadPriority` has
changed updates it in place, with no re-fetch and no dropped load state. (A changed `loadPriority`
does nothing to the running catalog — it is written back so the *next* boot fetches in the declared
order, which is the only way an additive reconcile can reorder a live box.) Re-posting an *unchanged* entry is still `409`,
so a duplicate stays visible, and a changed `repo` is still refused — that decides what bytes get
served, so re-pointing a catalog is a retire plus a publish.

Groups were the first part of the catalog config to get a runtime path for this reason: a section
could only be added by editing the box's `catalogs.json` and restarting, and a catalog claiming an
undefined one was rejected outright — which meant a committed config genuinely could not converge.

#### Top-level sites

| Route | Does |
|---|---|
| `GET /admin/sites` | the hostnames this server serves a single catalog on |
| `POST /admin/sites` | publish one — `{"host","system"}`, naming a catalog this server already serves |
| `DELETE /admin/sites/<host>` | retire the hostname; the catalog itself is untouched |

```
curl -H "X-Compose-Preview-Admin-Token: $SERVE_ADMIN_TOKEN" \
     -d '{"host":"wear.preview.coo.ee","system":"wear-m3-catalog"}' \
     https://preview.coo.ee/admin/sites
```

Applied live — the hostname is served from the next request, on a box that started with no sites at
all — and written back to `catalogs.json` so it survives a restart. A host that isn't a hostname, or
one naming a system this server doesn't serve, is `400`; re-posting an identical entry is `409`, and
re-posting a host whose `system` changed **re-points it in place** (unlike a catalog's `repo`, a
site's target decides nothing about what bytes exist — only which of the already-served catalogs the
name resolves to).

Sites were the *last* part of the deployment config with no runtime path, and the gap was wider than
the groups one: `catalogs.json` is seeded onto its volume on first boot and never overwritten, so a
hostname committed on `main` reached a running box through nothing at all. Standing one up meant
editing `SERVE_SITES` in the box's untracked `.env` and recreating the container — an edit no review
saw and no file recorded.

**Two things this route still does not do**, because they are outside the app: DNS for the name has
to point at the box, and the reverse proxy has to match the name and hold a certificate for it. On
this deployment the proxy reads the same `catalogs.json` (see
[Serving a catalog on its own hostname](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/README.md#serving-a-catalog-on-its-own-hostname)),
so that half needs no second list — but it is read when Caddy starts, so a site published at runtime
is served by the app immediately and reachable at the edge after the next `docker compose up -d`.

#### Trusted producers

The trust store is config too, on the same volume (`/config/producers.json`). Without this, runtime
catalog registration was only half a feature: you could publish a catalog in one HTTP call, but
trusting its producer meant a code change, a release, an image publish and a roll — so the new
catalog badged `unverified` until the image caught up.

| Route | Does |
|---|---|
| `GET /admin/trust` | the trusted branches, pinned key ids, and CI identities |
| `POST /admin/trust` | trust one producer — `{"kind":"branch"\|"key"\|"oidc", …}` |
| `DELETE /admin/trust?kind=…` | stop trusting one — selectors ride the query string |

```
# trust a repo's delivery branches, then publish a catalog from one
curl -H "X-Compose-Preview-Admin-Token: $SERVE_ADMIN_TOKEN" \
     -d '{"kind":"branch","repo":"yschimke/horologist","branch":"design-artifacts/*"}' \
     https://preview.coo.ee/admin/trust

curl -H "X-Compose-Preview-Admin-Token: $SERVE_ADMIN_TOKEN" \
     -d '{"system":"horologist","repo":"yschimke/horologist","listed":true}' \
     https://preview.coo.ee/admin/catalogs

# ...and to retire the producer again (the slash in owner/repo is why this is a query param)
curl -X DELETE -H "X-Compose-Preview-Admin-Token: $SERVE_ADMIN_TOKEN" \
     'https://preview.coo.ee/admin/trust?kind=branch&repo=yschimke%2Fhorologist&branch=design-artifacts%2F*'
```

Changes take effect on the **next** verification — the next catalog fetch or branch refresh — with
no restart, and are written back to `producers.json` the same way catalog changes are written back to
`catalogs.json` (same `warning` field when the write fails). `GET` lists pinned keys by id and name
only; key material is never echoed back. Re-adding a producer is `409`, a malformed entry is `400`,
and a repo pattern that matches every repository is refused outright.

Editing `producers.json` directly works the same way: the file is re-read on each verification, so a
hand-edit needs no admin call and no restart. A malformed or truncated edit is ignored with a log
line and the last good allowlist stays in force — failing closed there would un-trust every catalog
on the box over a half-saved write. Conversely an admin mutation **refuses** to run against a file
that exists but won't parse (`400`), rather than overwriting it with cached state plus the edit.

**Revoking trust revokes it now.** A successful removal retires every catalog whose branch the
reduced store no longer trusts: the session is unregistered (which tears down any live daemon started
under the old verdict) and its branch head forgotten, so the next refresh pass re-fetches and
re-verifies it instead of short-circuiting on an unchanged SHA. Without that, a revoked producer
would keep serving as `Trusted` until its branch happened to move.

> **The admin token can grant code execution.** On a box with `SERVE_ALLOW_RENDER_TRUSTED` on (the
> default), trust is not only a badge — it gates server-side re-render, so trusting a branch makes
> that producer's Compose eligible to be built and executed on your box. Treat `SERVE_ADMIN_TOKEN`
> like a deploy key, not a read token, and keep `SERVE_ALLOW_RENDER_TRUSTED=0` on any box where you
> don't want that.

The admin token is **separate from the browse token** on purpose — a `--public` box hands the browse
URL to every visitor — and neither surface is registered at all when it's unset, so a server that
never opted in has no admin surface to find. A bad token gets the same `404` the browse gate uses.

#### Where the trust store lives

The prebuilt `deploy/image` bakes a seed branch-trust store at `/trust/producers.json` trusting
`design-artifacts/*` on **`yschimke/compose-ai-tools` and nothing else** — the one producer needed by
`compose-m3`, the only catalog in the matching seed. Adopting the image deliberately does not hand you
trust in anyone else's repos. On first boot the entrypoint copies it to `/config/producers.json` on
the `preview_config` volume and points `SERVE_TRUST_STORE` there; it is never overwritten again, so an
operator edit — or a `POST /admin/trust` — survives every subsequent image roll.

Set `SERVE_TRUST_STORE` to your own path to pin different producers, or `none` to run trustless.
(Empty falls back to the default — use `none` to opt out — which also means a bare image pull
self-heals a box without editing its compose.) If `/config` isn't writable the entrypoint falls back
to serving the baked store read-only, and admin trust writes report themselves unpersisted.

Seeding applies **only** to the default path. If you name your own `SERVE_TRUST_STORE` and the file
isn't there — a typo, an unmounted secret, a broken deploy — the entrypoint does *not* substitute the
image's allowlist; with server-side re-render on, that would execute producers you never configured.
An explicit override has to exist, and a missing one keeps the old hard failure.

The catalog set works identically — see "Image seed vs deployment config" above. The `deploy/vps`
from-source path mounts [`deploy/preview.coo.ee/`](../deploy/preview.coo.ee)'s pair read-only rather
than the image seed, because that box runs *that deployment's* set; an adopter mounts their own.

| | [`deploy/vps`](../deploy/vps) (from source) | [`deploy/image`](https://github.com/yschimke/compose-preview-server/tree/main/deploy/image) (prebuilt) |
|---|---|---|
| CLI | compiled from this checkout (~8 min build) | the **released** tarball (`docker pull`, no build) + Watchtower auto-update |
| Has the latest serve features? | **immediately** (built from `main`) | only once they're in a **published CLI release** (bump `CP_VERSION`) |
| In-browser Wasm tier | local build, `SERVE_WASM_DIR=compose-m3=samples/cmp-wasm-catalog/build/wasmDist` | branch-fetch: `--catalogs` pulls each system's `web/wasm/` from the trusted branch (needs the branch to carry it) |
| Picks up a regenerated `design-artifacts/<system>` branch | via the same auto-refresh (rebuild + re-run) | **auto**: the server re-checks each catalog branch head every `SERVE_CATALOG_REFRESH`s (default 600) and re-fetches on change — **no restart**. Watchtower only rolls the *image*; this keeps the *catalog content* current. Set `SERVE_CATALOG_REFRESH=0` to disable. |

`preview.coo.ee` **runs the prebuilt [`deploy/image`](https://github.com/yschimke/compose-preview-server/tree/main/deploy/image)** — a `docker pull` of the
released `compose-preview-host` image on an **8 GB host**, no build. The **whole deploy chain is
automatic**, and it is driven from
[yschimke/compose-preview-server](https://github.com/yschimke/compose-preview-server) now, not from
this repository: cutting a **server** release there starts the host image build immediately from
that tag (its `preview-host-image.yml`, tagging that version **and** `:latest`), and the box's zero-downtime
**`rollout`** service rolls the
`preview` container onto the new image (`caddy` is rolled separately by **Watchtower**) — no manual
step.

The roll happens two ways, whichever fires first: the publish workflow's **final step POSTs a
token-gated `/__hooks/rollout` webhook** so the box rolls the *instant* the image lands, and the
`rollout` service **also polls** GHCR every `ROLLOUT_INTERVAL`s (default 1200) as a fallback so a
missed webhook still self-heals. The webhook is fired from the **image-publish step, not a `release:
published` event** — on purpose: at image-publish time the GHCR image is fully self-contained (baked
CLI + plugin jars + warm caches + Android daemon), so the box needs **only GHCR** to roll and no
Maven-Central propagation can race it (the image workflow builds and seeds its local `m2` directly
from the release tag). A release-event webhook would fire *before* the image is
built and roll onto the *old* image. It's gated by a `DEPLOY_HOOK_TOKEN` (fail-closed if unset) and
can only trigger a rollout *check* of the already-configured tag — see
[`deploy/image` README → Instant roll on publish](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/README.md#instant-roll-on-publish-webhook--skips-the-poll-wait).

> **Where to look when diagnosing a rollout.** The image build is a job of
> compose-preview-server's own release run, so it does not appear in this repository's Actions at
> all — a release here rebuilds nothing. To confirm which build is deployed, check that
> repository's release run, the GHCR `:latest` digest, or [`GET /version`](#endpoints).

The two delivery paths move on **different clocks**: a **daemon/CLI change** reaches the box when it
rolls onto a new release image (now near-instant via the publish webhook, else within one `rollout`
poll), while a **`design-artifacts` regen** reaches it a different way — the server **auto-refreshes
the catalog branches** in between image rolls (re-checks each
`design-artifacts/<system>` head every `SERVE_CATALOG_REFRESH`s, default 600, and re-fetches on
change, no restart). So a catalog repack needs no image roll, but a change to how the daemon *renders*
(or *loads resources*) does. This is the canonical public deployment. The image bakes the
Android/Robolectric daemon + a minimal Android SDK, so it serves the Android **Wear** catalog
(`wear-m3`) live server-side (see the live-lane note below).

The from-source [`deploy/vps`](../deploy/vps) path (`cd deploy/vps && DOMAIN=preview.coo.ee
./setup.sh`) is the **alternative** for when you need a serve feature *before* it ships in a CLI
release: it builds the current `main`, including the Wasm app, and comes up public. But a from-source
box is **desktop-only** (no Android SDK), so it falls back to baked PNGs for the Android catalogs —
use the prebuilt image for live Wear.
- **Re-render of trusted Compose** stays off unless the operator opts in; a public box should leave
  `--revisions` *off* (that path runs arbitrary Gradle = RCE).

## Trusted server-side re-render (`--allow-render-trusted`)

By default a catalog serves **baked PNGs** — the viewer's device/orientation/etc. controls can't
re-render a static image (they're disabled, with the in-browser Wasm tier carrying theme/font-scale/
locale for CMP). For **full-fidelity** server-side overrides, a **`Trusted`** catalog can be served
by a live, daemon-backed session (`--allow-render-trusted`), so every control re-renders for real.
There are two ways to stand that daemon up, both fail-closed on the `Trusted` verdict (an
`Unverified`/spoofed catalog never reaches either — no RCE lever):

1. **From a carried executable bundle (`liveBundle`) — no build (preferred, and now the default).**
   The design-artifacts pipeline publishes the executable preview bundle (minimized module classes +
   `previews.json` + classpath manifest) onto the branch under `bundle/` and records a `liveBundle`
   in `catalog.json`. `serve` fetches that bundle like it fetches the Wasm app, resolves its
   classpath from the local Maven/Gradle caches (or Central + Google Maven), and launches the render
   daemon **straight from it** — no repo checkout, no Gradle build, no per-request compile. This is
   what the public server uses for `compose-m3`. A module that pulls deps from a repo **beyond
   Central + Google** (e.g. `meshcore-mobile`'s `jitpack.io` deps like `usb-serial-for-android`)
   needs those repos supplied via `--extra-maven-repos <url>[,<url>…]` (env `SERVE_EXTRA_MAVEN_REPOS`;
   the prebuilt image defaults it to the repos its baked catalogs need — `https://jitpack.io`
   (meshcore-mobile), the Apollo snapshots repo (Confetti) and `https://a8c-libs.s3.amazonaws.com/android`
   (Pocket Casts' `com.automattic:eventhorizon`); `none` to disable) — otherwise the
   resolver skips those coordinates and the daemon can't build its classpath, so the catalog falls
   back to baked PNGs (`livebundle-unavailable`), or — when the missing class is only linked at
   render time rather than at daemon bootstrap — every render fails with `NoClassDefFoundError`
   while the daemon itself stays up. Only list repos you trust; the server fetches
   artifacts from them when resolving a trusted catalog's live bundle.
   **Since schema v9 a bundle carries its own repository list** (`BundleManifest.repositories` —
   the extra repos its producing build declared), consulted after `--extra-maven-repos`, so a
   catalog whose deps live elsewhere no longer needs the box reconfigured to match it. That is what
   `remote-m3` needed: its whole Remote Compose runtime resolves from a pinned androidx.dev
   **snapshot** build, and a `-SNAPSHOT` coordinate was doubly unreachable — not declared anywhere
   the box knew about, and constructed as `<artifact>-<version>-SNAPSHOT.<ext>`, which no real
   snapshot repo serves (they publish the timestamped `<artifact>-<version>-<yyyyMMdd.HHmmss>-<n>`
   name via the version directory's `maven-metadata.xml`). Both are fixed; issues #4259 / #4265.
   When coordinates still don't resolve, the count and the list are logged at materialization and
   appended to the render circuit breaker's reason, so the `409` a dead lane answers with names the
   unresolved artifacts instead of only the class the JVM couldn't find. Both backends are supported
   ([`ServeBundleDaemon.materialize`](../cli/serve/src/main/kotlin/ee/schimke/composeai/cli/serve/ServeBundleDaemon.kt)):
   a **desktop** bundle spawns the Skiko desktop daemon, and an **android** bundle spawns the
   Robolectric daemon **on a box that carries the Android sidecar + SDK** — the prebuilt `deploy/image`
   does, which is what lets `wear-m3` render live server-side (the viewer additionally needs the
   catalog's `previewId` sticker mapping — see the live-lane note below). A bundle whose backend is
   neither, or an `android` bundle on a box that lacks the Android runtime (e.g. the desktop-only
   from-source `deploy/vps`), falls through to (2) or baked PNGs.

2. **From source (`source: { repo, ref, module }`) — Gradle build fallback.** For a catalog that
   declares a buildable `source` but no `liveBundle`. This runs the source's Gradle (code execution),
   so it's gated additionally by the `--revisions-allow` ref allowlist and a `source.repo` ==
   server-repo check, and the box must have a checkout to worktree from — on the prebuilt image, set
   `SERVE_CATALOG_SOURCE_REPO` so the entrypoint clones one and passes `--catalog-source-root`, which
   pays a **one-time cold Gradle build at startup**. Not needed for the published catalogs; the
   bundle path (1) covers them with no build.

Because path (1) is cheap and safe, both public profiles turn it **on by default**: `deploy/vps`
(from source) and the prebuilt `deploy/image` (`preview.coo.ee`) both default
`SERVE_ALLOW_RENDER_TRUSTED=1` and auto-size the live-seat budget from the box's memory — a bare
image pull "just works" with live CMP, no clone and no build. Set `SERVE_ALLOW_RENDER_TRUSTED=0` to
opt out (the Wasm tier still carries CMP). The other published catalogs (`wear-m3`, `remote-m3`) are
**Android** — no desktop-runnable bundle — so their live lane runs a heavier Robolectric daemon
(2 live-seat permits) instead of the desktop one. The prebuilt `deploy/image` (**what `preview.coo.ee`
runs**) bakes that Robolectric Android daemon + a minimal Android SDK, so `wear-m3` and `remote-m3`
— which publish Android `liveBundle`s — can be rendered live and per-variant there. `remote-m3` is
fully IR-backed: its bundle carries `ir/*.rc` documents instead of preview classes, and the daemon
replays those documents directly. A box **without** the Android runtime — the desktop-only
from-source `deploy/vps` — instead falls back to baked PNGs for these catalogs, fail-closed: no
error, just no daemon tier; browser-side JS and installed CMP JVM Remote Compose players remain
available from the carried documents.

> **The live lane also needs a `previewId` sticker→daemon mapping — and, for Android, the app's
> resource table.** The viewer only exposes live/override controls for a preview whose baked sticker
> is mapped to its daemon twin — the `previewId` field the exporter records on each `catalog.json`
> image, from which `ServeCatalogStore` builds the daemon `alias` (`canRenderOverridesFor`). For an
> **Android** catalog there is a second requirement: the packed bundle must **carry the app's compiled
> resource table** (`resources.arsc` / `apk-for-local-test.ap_` under `android/`) *and* the daemon
> must load it onto the render classpath, or a classic `stringResource(R.string.…)` render throws
> `Resources$NotFoundException` and the whole preview fails.
>
> Both requirements have **landed for `wear-m3`**: `previewId` for un-themed state-variant catalogs
> (#2492), and the Android app-resource carriage + daemon-load (#2498) — with a missing-resource
> **placeholder fallback** (#2499, renders an obvious `⟦res 0x7f…⟧` / magenta marker rather than
> crashing) as a safety net — shipped in **0.16.50**. So `wear-m3` renders live and per-variant once
> the box has **rolled the 0.16.50 image** (Watchtower) **and** re-fetched the `design-artifacts/wear-m3`
> bundle regenerated to carry the `android/` resources (catalog auto-refresh). `compose-m3` carried
> `previewId` already. `remote-m3` also carries the mapping, but its daemon ids resolve through the
> bundle's IR replay manifest rather than `classes/app.jar`.

> **Font parity with the baked PNG.** A live daemon must resolve fonts the same way the render that
> baked the PNG did, or the same preview shows two typefaces depending on which lane you're viewing.
> Two things make that hold, both needed: the daemon seeds the Pixel system-font aliases
> (`PixelSystemFontAliases`, so `Font(DeviceFontFamilyName("roboto-flex"))` — Wear Material3's type
> scale — resolves to Roboto Flex rather than silently falling back to Roboto), and the host has
> those faces available. The prebuilt `deploy/image` bakes them into the image so neither depends on
> runtime egress to `fonts.googleapis.com` (see [deploy/image/README.md](https://github.com/yschimke/compose-preview-server/blob/main/deploy/image/README.md)
> § *Fonts*). On a host that has neither the baked cache nor egress, the daemon logs the unseeded
> slugs once per process and renders those families in Roboto — non-fatal, but visibly different from
> the PNG.

### When an override can't be applied, the render is refused — not quietly baked

Every fallback above (`livebundle-unavailable`, an untrusted catalog, a missing Android runtime, an
unmapped sticker, no free live seat, a daemon that is simply down) leaves `serve` holding baked
pixels for a request that asked for something else. Those pixels are **byte-identical to the
un-overridden snapshot**, so a `200 image/png` there is a wrong answer delivered confidently: a diff
bot, a parity check, or an agent iterating on a theme reads "no visual difference" and concludes the
override had no effect on the UI, when in fact it was never rendered ([#3449]).

So the render refuses instead, and every override kind agrees — `fontScale`, `uiMode`,
`themeProvider`, `device`, `knob.<key>`, `rc.<name>` — as does every lane that can answer with
published bytes: the raster `GET /render/{id}.png`, the vector `GET /render/{id}.svg` (a
`figma/<slug>.svg` off the delivery branch was exported at the preview's discovery-time axes, so it
drops an override exactly as thoroughly), and the Storybook isolation pages `GET /iframe.html?id=…`
(a story's args ride the same params, and PNG-diffing visual tools are precisely the caller this is
for):

| state | response |
|---|---|
| no override, or one the baked variant already satisfies (`uiMode=light` on a `…__light` id, `background=default`) | `200`, `X-Compose-Preview-Generation: baked` |
| the override was applied | `200`, `X-Compose-Preview-Generation: daemon` (or `daemon-cache` / `catalog-cache`) |
| a **bare** `?rcPlayer=<wire>` on a catalog whose parity run staged that player | `200`, `X-Compose-Preview-Generation: rc-published` — published bytes, no renderer |
| the preview **has** a live lane, but it can't serve right now (daemon down/cold, no free seat) | `503` + `Retry-After: 2` |
| the preview has **no** live lane at all (static or untrusted catalog, unmapped variant) | `409` — retrying can't help |
| the request names an axis **no replay can ever honour** (`localeTag`, `themeProvider`, `knob.<key>`, a string `rc.<name>` on an IR-backed preview) | `409` — retrying can't help |
| `&fallback=baked` on the request | `200` + `X-Compose-Preview-Render: baked-fallback` |

### A player selection is published, not rendered

Opening a Remote Compose preview means drawing its document with *some* player, and the viewer opens
on one by default — so "which player drew this" is the single commonest thing a `/render` request on
such a catalog says. It used to be answered by the daemon every time: `?rcPlayer=androidx-embedded`
(then spelled `cmp-android`) measured about **0.75s** warm on the public box, and on a cold one it fell back to baked pixels and
then refused.

Nothing had to be rendered for it, because the offline `rc-compare` parity pipeline already draws
every `ir/<id>.rc` document with every player and publishes the results on the delivery branch. A
**bare** player selection is now answered from that staging — a manifest lookup and a file read, with
no daemon, no render slot and no admission — which is what an override-free browse has always cost.

Two things make it safe to state that narrowly:

- **The baked PNG is not a substitute.** It is *a* player's capture — whichever one the preview
  baked through, today the embedded `RcPlayer` — not whichever player the request names. Serving it
  for a lane it did not draw would be the #3449 failure again: the wrong player's pixels under a
  confident `200`. That is also why `?rcPlayer=androidx-view` no longer resolves to published bytes
  at all
  ([`RcPlayerBackend.ANDROIDX_VIEW.rcCompareLane`](../render-host/src/main/kotlin/ee/schimke/composeai/cli/serve/RcPlayerBackend.kt)
  is null): the column it used to claim is an embedded capture now, so the View lane goes to the
  daemon, which can still draw it.
- **Bare means bare.** Strip the player from the request and whatever remains must be something the
  baked snapshot would itself satisfy. A font scale, a device, a knob or a theme asks for pixels the
  parity run never drew, so it routes to the renderer exactly as before. A player the run staged
  nothing for falls through the same way rather than 404ing.
- **The published bytes are the player's render, not the compare page's presentation.** `rc-compare`
  flattens both sides of a diff onto a mid-grey so light-on-transparent can't score as a false
  match, and it used to flatten the image it *wrote* — which reached a served catalog as an opaque
  grey card behind every component ([#4442](https://github.com/yschimke/compose-ai-tools/issues/4442),
  evidence in [rc-published-lane-alpha](design/evidence/rc-published-lane-alpha/README.md)). The
  driver now diffs a flattened copy and publishes the capture, alpha intact, so these bytes are a
  sticker on transparency exactly like the baked PNG next to them.
- **It is consulted before the baked snapshot, not after.** `bakedRender` answers from the preview's
  published PNG without reading the overrides at all, so ordering the staging second would make the
  whole lane unreachable on any host that has baked pixels — which is every real bundle and catalog
  host. `cmp-jvm` is caught earlier still, ahead of the subprocess short-circuit, which returns
  before the override parse.

It is its own generation (`rc-published`) rather than `baked` because the two make opposite claims:
`baked` means "no renderer ran and your overrides are NOT reflected", which is what turns an
override-bearing request into a refusal, while these bytes *are* the requested player's output.

**A `503` here is acted on, not just printed.** The viewer used to say "retry shortly" and then do
nothing, so a deep link — or the viewer's own default player lane — sat on the error until the
visitor touched a control or reloaded. It now retries on the server's own `Retry-After`, backing off
over at most four attempts before it stops and says so. Bounded on purpose: a page that retried
forever would hammer a box that is already struggling, and a lane still down after that is better
reported than silently re-asked. Any control change starts a fresh render and resets the count, and
a queued retry that has been overtaken is dropped rather than painting over the newer request.

**Which of the two `409`s applies is a property of the axis, not of the preview.** A Remote Compose
preview is redrawn by replaying its captured document, and for a while that fact alone decided the
refusal: *every* transient baked fallback on such a preview answered `409` + "the override can never
apply". That is false about a daemon that is merely cold — the identical URL is a `200` once it is
warm — and the viewer treats `409` as final, so a cold start disabled the lane until a reload.
`rcPlayer` is the sharpest case, since choosing which player replays the document is precisely what
the replay path reads. The narrow set in `CatalogLiveRouting.irReplayDroppedOverrideNames` is the
authority on what a replay genuinely cannot answer; everything else on a replayed preview takes the
`503` above, exactly as it would on one that recomposes. Where a request mixes the two, one terminal
axis makes the whole response terminal — it can never be satisfied in full, so `Retry-After` would
invite a loop — and the message names the hopeless axis rather than everything dropped.

All four override-carrying responses carry **`X-Compose-Preview-Dropped-Overrides`** — a
comma-separated list of exactly the params the returned bytes do not reflect (`fontScale,uiMode`,
`knob.label`, …), so even a `curl -I` can tell. An unrecognised param is not an override and is
still ignored silently (a cache-buster must not 409 a page).

`&fallback=baked` is the opt-in for callers that would rather show the published snapshot than
nothing — but it is marked unmissably in the headers, because the bytes themselves carry no signal.
A malformed override value is still a `400` at parse time, as before; this is about *valid* ones.

Not affected: `?scroll=long` (the full-page raster/vector export is daemon-only, so it 404s rather
than falling back), and the `.rc` document lane (the browser player applies `rc.<name>` seeds
client-side, so nothing is dropped server-side).

[#3449]: https://github.com/yschimke/compose-ai-tools/issues/3449

### Bounding the live tier — `--live-seats` / `SERVE_LIVE_SEATS`

Each live (daemon-backed) stream holds a JVM Compose render session, so on a constrained box a burst
of viewers could exhaust memory. `--live-seats <n>` (env `SERVE_LIVE_SEATS`) is a **permit budget**,
not a flat count: each live session charges permits by backend weight — a desktop CMP daemon costs
**1**, a heavier Robolectric **Android** daemon costs **2** — so one heavy `wear-m3` catalog can't
hog a single seat and starve the cheap `compose-m3` CMP lanes. A session that can't get its permits
is refused with WebSocket close `1013` (*Try Again Later*) instead of spawning a daemon that risks
the OOM killer; `0` is unbounded, and snapshot + Wasm sessions never consume a permit.

**Auto-sizing.** When `SERVE_LIVE_SEATS` is unset, the prebuilt image derives the budget from
**both** memory and CPU and takes the smaller: memory affords `(effective MB − 1024) / 1200` permits
(~1 GB reserved for the host + OS, ~1.2 GB per permit), CPU affords **2 per core** (one Android
daemon per core, since Android costs two permits and is the heaviest backend), and the result is
clamped to **[2, 32]**. A 4 GB box gets **2** (two concurrent CMP sessions, or one Android); an 8 GB
/ 4-core box gets **5**, memory governing; a 48 GB / 8-core box gets **16**, the cores governing.

Memory alone was the wrong input, and so is `nproc` alone. A permit buys a render daemon and a
render is CPU-bound, so a RAM-rich, core-poor box derived a budget it could not work — and the old
`[2, 8]` clamp meant a large box stopped scaling entirely. The CPU figure is the **cgroup quota**
where one is set, not the visible core count: `nproc` reports the processors visible to the process,
so a container constrained with `docker --cpus 2` whose cpuset was not also narrowed reports the
host's cores. The entrypoint reads `cpu.max` (cgroup v2) or `cpu.cfs_quota_us`/`cpu.cfs_period_us`
(v1) and takes the tighter of quota and `nproc`; an absent, unlimited or unparseable quota leaves
the visible count as the answer. The startup line says which applied — `8 cpus quota-limited from
16` when the quota bound it.

The `preview` container is **unbounded by default** (`mem_limit: ${PREVIEW_MEM_LIMIT:-0}`), so it
uses the box's full RAM and the entrypoint falls back to physical RAM when there's no cgroup cap —
redeploy onto a larger dedicated box and it scales automatically. Admission control (the live-seat budget + the per-render concurrency limiter)
is the memory guard, rather than a hard cgroup kill. On a **shared** host, set `PREVIEW_MEM_LIMIT` in
`.env` (e.g. `PREVIEW_MEM_LIMIT=4g`) to cap the container — which also lowers the derived seat budget
to match. Set `SERVE_LIVE_SEATS` explicitly to override the budget directly, or `0` for unbounded.

## Endpoints

`GET /` — with `--catalogs`, the **systems index** (a "Design systems" section listing the listed
catalogs, one card each; the `--catalogs-unlisted` app catalogs are served at `/<system>/` but not
indexed here); otherwise the served module's preview grid · `GET /p/{id}?session=<s>` viewer ·
`GET /render/{id}.png` PNG ·
`GET /api/previews` JSON (now includes `trust`) · `POST /bundles/{name}` upload (returns `trust`) ·
`GET /docs` document drop zone · `POST /docs` document ingest (returns an expiring `/d/<id>`) ·
`GET /d/{id}` document permalink · `GET /d/{id}/raw` document bytes ·
`GET /doc-player/{format}/bundle.js` the format's browser player (ungated static asset) ·
`POST /agent-access/request` open an access request (ungated, rate-limited — an agent with no
credential is the caller) · `GET /agent-access/{id}` the human approval page (operator identity
required) · `POST /agent-access/{id}` approve/deny · `POST /agent-access/poll` collect the minted
bearer, against the device secret · `GET /agent-access/whoami` describe the presented grant ·
`POST /agent-access/revoke` hand it back ·
`GET /wasm/{system}/…` in-browser CMP app (ungated static assets) · `GET /status` server status
(HTML, or JSON with `?format=json`) · `GET /status.json` server status JSON · `GET /healthz`
liveness · `GET /readyz` readiness (green only once a preview actually renders — the docker-rollout
gate) · `GET /version`. In `--public` mode all are open **and links carry no `?token`** (the token
gates nothing); otherwise the token gates everything but `/healthz`, `/readyz`, `/version`, and
`/wasm/` (static, no
session data) and is threaded through every generated link. `/status` is gated like the API routes
(open in `--public`, else token-required) — its running-daemon + config detail is more sensitive
than the bare `/version`/`/healthz`, so a private box keeps it behind the token.

`GET /status` is the operator/observer view of a running host: the catalogs it publishes (with their
trust verdict, preview count, and whether each is served live or as baked PNGs), the render daemons
up **right now** (backend, active streams, how long each has been up), the effective configuration
(access mode, trusted re-render, live-seat budget, catalog-refresh interval, …), and a bounded log of
**recent daemon startup failures** (the render/live daemon a session tried to open but couldn't — the
reason that was previously only logged to stderr). The status snapshot never wakes an idle daemon: a
catalog's liveness is read from the resident-session snapshot, not by resuming it, so a monitor can
poll it freely.

On a [top-level site](#top-level-sites-one-catalog-on-a-hostname-of-its-own) the same page reports on
**that app only** — its catalog row, its daemons, the startup failures naming it. It is one filter
over the snapshot the main host already builds, not a second collection pass, so a per-site monitor
costs the box nothing extra.

![The /status page — catalogs and their trust/liveness, the render daemons running now, the effective config, and recent daemon startup failures](images/serve-status.png)

`GET /status.json` (equivalently `GET /status?format=json`) is the machine-readable
form — a stable schema built for a monitor or a **Home Assistant** REST sensor:

```json
{ "schema": "compose-preview-serve/status/v1", "version": "0.16.5", "public": true,
  "status": "ok", "uptimeSeconds": 3600,
  "catalogs": { "total": 5, "listed": 4, "unlisted": 1, "trusted": 4, "degraded": 1 },
  "daemons": { "known": 6, "running": 1, "activeStreams": 0,
    "liveSeatsTotal": 5, "liveSeatsAvailable": 5, "liveSeatsUnbounded": false },
  "config": { "host": "0.0.0.0", "port": 8080, "allowRenderTrusted": true, "trustStore": true,
    "acceptBundles": false, "catalogRefreshSeconds": 600, "maxConcurrentRenders": 4, "liveSeats": 5 },
  "catalogList": [ { "id": "compose-m3", "listed": true, "trust": "branch:…", "previews": 42,
    "live": true, "running": false, "metaStale": false, "path": "/compose-m3/" } ],
  "runningServers": [ { "id": "wear-m3", "label": "wear-m3", "backend": "android", "seatWeight": 2,
    "activeStreams": 0, "uptimeSeconds": 120, "liveFrames": { "openSockets": 0, "frames": 1042,
      "achievedFps": 4.0, "…": "see below" },
    "renderStats": { "renders": 12, "ok": 11, "failed": 1, "timedOut": 1, "busy": 0,
      "cacheHits": 34, "coldRenders": 1, "firstRenderMs": 31000,
      "minMs": 1400, "maxMs": 31000, "avgMs": 4100, "lastMs": 1900,
      "p50Ms": 1900, "p95Ms": 6200, "windowSize": 11 } } ],
  "recentDaemonFailures": [],
  "renderStats": { "renders": 12, "ok": 11, "failed": 1, "…": "server-wide roll-up" },
  "liveFrames": { "openSockets": 2, "frames": 1042, "heartbeats": 388, "achievedFps": 4.0,
    "…": "live-stream frame counters, see below" } }
```

A catalog row carries `metaStale: true` when its `trust` / `title` / `previews` / provenance are the
**last-known snapshot** taken while the catalog was resident rather than a live read — its daemon is
idle, and `/status` never resumes one just to answer a poll. Those facts come from the delivery
branch, not the daemon, so a suspension doesn't invalidate them and the catalog still counts toward
`catalogs.trusted`; the HTML page marks such a row "last known" under its trust badge. A **null**
`trust` means genuinely unknown (a non-catalog session, or one never yet resident) — it never means
untrusted, which the verdict string `unverified` is what says.

Each running daemon carries `renderStats` — serve-side render-latency counters (cold vs warm
counts, the first-render latency, recent p50/p95 over the last 128 renders, cache hits, busy
backoffs, timeouts) — and the top-level `renderStats` is the roll-up across daemons
(`firstRenderMs` there is the *worst* first render, the cold-start headline the
background-sandbox-boot work drives down). Both are additive on `status/v1` and null/absent until
something has rendered.

### Live-lane frame counters

`renderStats` measures `/render` round-trips and **cannot see a live stream at all**: a streamed
frame never goes through that path — it is pushed by the daemon as a `streamFrame` notification and
fanned out to the sockets watching that preview. So a box could report three active streams and
nothing about what any of them was achieving. `liveFrames` is that missing half, recorded where the
frames actually reach a browser, per catalog on `runningServers[]` and as a box-wide roll-up at the
top level:

```json
"liveFrames": { "openSockets": 2, "socketsOpened": 37, "frames": 1042, "heartbeats": 388,
  "payloadBytes": 9264188, "avgPayloadBytes": 8891, "maxPayloadBytes": 20114,
  "minIntervalMs": 16, "p50IntervalMs": 250, "p95IntervalMs": 2000, "maxIntervalMs": 2000,
  "achievedFps": 4.0, "intervalWindow": 256, "lastFrameAtEpochMillis": 1754582400000,
  "streams": [ { "system": "m3-catalog", "previewId": "button-filled", "frames": 61,
    "heartbeats": 12, "payloadBytes": 405000, "openSeconds": 44, "lastIntervalMs": 16 } ] }
```

`achievedFps` is derived from `p50IntervalMs` — the cadence a viewer actually got, not the one the
frame loop asks for: render time, the per-stream fps gate, a backgrounded tab's visibility throttle
and the idle backoff all sit between the two. Read it against the other two numbers rather than
alone:

- **Heartbeats climbing while `frames` flattens** is the idle backoff working — the preview is at
  rest, the daemon is deduping, and the wire is carrying almost nothing.
- **A low `achievedFps` with few heartbeats** is the render loop itself being the constraint.
- **`minIntervalMs` near 16 with a `maxIntervalMs` in the seconds** is the expected shape of an
  interactive session: a burst after every input, a long tail while nothing moves.

`payloadBytes` counts the base64 text as sent, which is what the socket carries (~4/3 of the PNG's
size on disk). Percentiles come from a bounded ring of the last 256 inter-frame gaps per catalog, so
a long-lived server reports recent cadence rather than an all-time blur; `streams` describes only
the sockets open right now, while the counters above it survive the sockets that produced them.
Additive on `status/v1`, null until a live socket has opened, and scoped like everything else on a
[top-level site](#top-level-sites-one-catalog-on-a-hostname-of-its-own) — a per-site monitor is told
about its own live lane and never a neighbour's.

### Render circuit breaker

`renderStats` also carries `shortCircuited` and — only while a lane is broken — a `breaker` object:

```json
"renderStats": { "renders": 196, "ok": 196, "failed": 21, "shortCircuited": 3773,
  "breaker": { "open": true, "fatal": true,
    "reason": "render lane disabled after a non-recoverable UnsatisfiedLinkError — retrying cannot help. …",
    "openedAtEpochMillis": 1754582400000, "failureRate": 1.0, "sampleCount": 50,
    "shortCircuitedRenders": 3773 } }
```

A daemon that fails a render **fatally** — an `UnsatisfiedLinkError`, `NoClassDefFoundError`,
`NoSuchMethodError` or any other linkage/classpath fault — cannot succeed on retry, ever, for any
input, so the host stops asking after the first occurrence (`fatal: true`, no cooldown; it takes a
republished bundle or a restart to clear). Any *other* sustained run of failures — 90% of the last
50 renders — trips the same breaker without being classified (`fatal: false`); that one probes with
a single render a minute and closes itself as soon as one succeeds.

While the breaker is open the host:

- answers `/render` with the **underlying failure reason** as a terminal `409`, not
  `503 render busy; retry shortly` (the daemon isn't busy, and retrying will never help). A fatal
  `org.jetbrains.ski…` link error additionally carries the **Skiko skew read off the daemon's own
  launch descriptor** — `Skiko bindings 0.148.2 will link against libskiko 0.144.6 …` — so the
  refusal names the cause and not only the symbol that went missing. The startup log has carried
  that line since [the split-Skiko repair](#trusted-server-side-re-render---allow-render-trusted),
  but nobody outside the box reads the log: #4220 was reported from this response body, which said
  only which symbol was absent. A coherent classpath adds nothing, so a link error with some other
  cause reads exactly as it did before;
- reports `live: false` for the catalog and publishes a `render-lane-broken` `degradation`, instead
  of advertising a healthy live lane at a 95% failure rate;
- **pauses background theme optimization** for that catalog — it is the largest consumer of the
  render gate and pure waste while every render fails. A presence heartbeat re-enters the pass, so
  it resumes by itself if the breaker closes.

`shortCircuited` counts the renders refused this way. It is deliberately *not* folded into `failed`
— the daemon was never asked, so counting it there would inflate the failure rate that tripped the
breaker and hide how much work the breaker is saving.

A Home Assistant REST sensor reads the top-level `status` (`ok`/`degraded`) as its state and lifts
the grouped counts + arrays as attributes, e.g.:

```yaml
sensor:
  - platform: rest
    name: Preview server
    resource: https://preview.coo.ee/status.json
    value_template: "{{ value_json.status }}"
    json_attributes: [version, uptimeSeconds, catalogs, daemons, recentDaemonFailures]
```

Every session-selecting route also has a **path form** where the leading `/{system}` segment picks
the session instead of `?session=`: `GET /{system}/` index · `GET /{system}/p/{id}` viewer ·
`GET /{system}/render/{id}.png` PNG · `GET /{system}/api/previews` JSON · `GET /{system}/bundle.zip`
· `WS /{system}/ws/{id}` stream. This is the canonical public URL for a published catalog
(`/compose-m3/`, `/meshcore-mobile/`, …); the `?session=` form stays for back-compat. The constant
routes (`/healthz`, `/readyz`, `/version`, `/status`, `/status.json`, `/bundle.zip`, `/wasm/…`) outrank the
`/{system}` catch-all, so an unknown single segment just 404s like a bad session.

`GET /version` is the host's machine-readable identity — ungated so a deployer, Watchtower check, or
the design-artifacts gallery can confirm which build is live without a token:

```json
{ "schema": "compose-preview-serve/version/v1", "version": "0.16.5",
  "serveSchema": "compose-preview-serve/v1", "public": true }
```

### Storybook-compatible surface

The serve host also speaks the two tiny contracts the downstream Storybook ecosystem is built on, so
PNG-diff visual tools (BackstopJS, storycap/reg-suit, jest-image-snapshot, the `@storybook/test-runner`
in remote-URL mode) can crawl a compose-preview `serve` with **no compose-specific code**:

- `GET /index.json` — the [Storybook stories index](https://storybook.js.org/docs/api/main-config/main-config-indexers):
  `{ "v": 5, "entries": { "<storyId>": { "id", "title", "name", "importPath", "type": "story", "tags" } } }`.
  Each `@Preview` is one `'story'` entry; the `storyId` is minted CSF-style (`sanitize(title)--sanitize(name)`)
  and `importPath` carries the native preview id (`virtual:compose-preview/<fqn>`).
- `GET /iframe.html?id=<storyId>` — renders that one story in isolation as a chrome-free HTML page
  embedding the freshly-rendered PNG (a `data:` URI on a white ground), which is exactly what a
  screenshot tool captures. Accepts the same override query params as `/render` (e.g. `&uiMode=dark`),
  and also accepts a raw native preview id as `id=` for hand-authored deep links.
  - `&format=svg` serves the figma-svg export as an **inert `<img src="data:image/svg+xml">`**
    instead of the raster PNG. That's a still-**vector**, resolution-independent render, so the
    **DOM-capture** visual tools (Percy, Chromatic, Applitools) — which serialize the page and
    re-render it in their own cloud browsers — get faithful vector output, not a fixed-resolution
    bitmap. It's an `<img>` (not inline `<svg>`) on purpose: a serve host can return an *unverified*
    catalog's repo-controlled SVG, and SVG referenced through `<img>` is processed in the browser's
    restricted, non-scripting mode — so untrusted bytes can't execute, here or in the downstream
    tool's browser. SVG is produced by a daemon-backed session only, so a static bundle 404s this
    lane (like `/render.svg`).

Both come in the `?session=` and path (`/{system}/index.json`, `/{system}/iframe.html`) forms like the
rest, and follow the same token gate: open in `--public` mode, otherwise `?token=` is required (pass it
through your visual tool's URL, or run the server `--public` on a trusted network). Which tools fit:
**pixel-diff** tools (BackstopJS, storycap/reg-suit, jest-image-snapshot) consume the default PNG page;
**DOM-capture** tools (Percy, Chromatic, Applitools) consume `&format=svg` — a Compose render has no
HTML DOM of its own, but the vector export gives those tools a browser-native DOM to re-render.
