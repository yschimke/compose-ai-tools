#!/usr/bin/env python3
"""Generate preview baselines or compare renders against them.

Works with ``compose-preview show --json`` output, so it's portable to any
project that uses the ee.schimke.composeai.preview Gradle plugin + CLI.

Modes
-----
generate
    Read CLI JSON output, hash rendered PNGs, and emit ``baselines.json``
    plus a browsable ``README.md`` with inline images.

compare
    Read CLI JSON output and a previously-generated ``baselines.json``,
    then emit a Markdown PR comment body to stdout.

copy-changed
    Copy only new/changed PNGs to an output directory (for the PR renders
    branch).
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import shutil
from pathlib import Path


# Preview kinds that, by design, never produce a render PNG — their render task
# emits a different data product (e.g. an `@XrSubspacePreview` emits `scene.json`
# plus per-panel textures, not a single preview-named PNG). Such a preview has an
# empty `sha256` for the same reason a crashed render does, so it must be excluded
# from "render failed" detection or every run flags it as a false failure.
NON_PNG_PREVIEW_KINDS = frozenset({"XR_SUBSPACE"})


# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------

def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def _load_baselines(path: Path) -> dict:
    """Read a baselines JSON file, treating missing / empty / malformed input as `{}`.

    The fetch step in `preview-comment/action.yml` runs
    `git show "$REF:baselines.json" > path 2>/dev/null || true`. Bash's `>`
    truncates `path` to zero bytes BEFORE the command runs — so when the
    target file doesn't exist on the base branch (the typical case for the
    first run after a new baseline file is added, e.g. `resource-baselines.json`
    landing on `compose-preview/main`), the action ends up with an
    existing-but-empty file. `json.loads("")` then raises `JSONDecodeError`,
    breaking the diff-on-PR comment for everyone — including the composable
    side, which has historically dodged this only because the composable
    `baselines.json` has been on `compose-preview/main` for so long that
    nobody re-runs the bootstrap path.

    Treat any of (missing path, empty file, unparseable JSON, non-dict
    payload) as "no baselines to compare against" — strictly more permissive
    than the previous behaviour, never less.
    """
    if not path.exists():
        return {}
    try:
        text = path.read_text()
    except OSError:
        return {}
    if not text.strip():
        return {}
    try:
        parsed = json.loads(text)
    except json.JSONDecodeError:
        return {}
    return parsed if isinstance(parsed, dict) else {}


# Pixel count above pixelmatch's per-pixel threshold that we still treat as
# perceptually unchanged. The Compose stitched-LONG renderer (issue #190) can
# emit a handful of sub-pixel-AA-different rounded-corner pixels between runs
# even when the source composable hasn't changed; pixelmatch's AA detection
# catches most but not all of those, so we leave a small slack.
_PERCEPTUAL_PIXEL_TOLERANCE = 16

# Resource renders (Robolectric-rasterized Android drawables) carry more
# run-to-run rasterizer jitter than the byte-stable Compose/Skiko preview
# renderer: an adaptive-icon's tile-chip boundaries, for instance, drift ~0.3%
# of pixels between CI runners while staying visually identical, and those
# high-contrast colour boundaries aren't classified as AA by pixelmatch, so the
# flat 16px floor above trips a false "changed". Give the resource path an
# extra size-relative slack (echoing the daemon PixelDiff ≤0.5% aggregate
# budget) on top of the floor, capped in absolute terms so a large drawable
# still can't hide a real change. Only the resource path opts in; composable
# diffs keep the strict floor.
_RESOURCE_PIXEL_FRACTION = 0.005
_RESOURCE_PIXEL_CAP = 256

# A second, *high-contrast* pass, because the budgets above are a count and the
# thing they are absorbing is a colour delta.
#
# Every flake this file guards against is low-contrast — issue #190's AA corners
# are "ΔE ≤ 7", and the adaptive-icon tile-chip jitter is a boundary shimmer. A
# real geometry change is not: a glyph edge moving against its container is the
# highest-contrast pair in the render. Raising pixelmatch's per-pixel threshold
# separates them outright. Measured on the four real fixture pairs in
# `fixtures/`:
#
#                                  t=0.1   t=0.25
#   icon 24→26dp (real, wear-m3)     16       16
#   icon 24→32dp (real, wear-m3)     64       64
#   adaptive-icon jitter (noise)     62        0
#   issue-190 AA corners (noise)      0        0
#
# So the count budget stays exactly as it was — it is what catches a *subtle,
# widespread* change, a container tint or a disabled-alpha shift, where no single
# pixel clears the higher bar — and this adds the case it structurally cannot
# see: a *small, high-contrast* one. wear-m3-catalog's icon buttons drew a 24dp
# glyph where the kit draws 26dp, in five components at every size, and the diff
# bot reported "unchanged" because 16 is not greater than 16.
_HIGH_CONTRAST_THRESHOLD = 0.25
_HIGH_CONTRAST_PIXEL_TOLERANCE = 4

# The backdrops a *transparent still* is composited onto before it is compared,
# and why there are two of them.
#
# pixelmatch blends a semi-transparent pixel with WHITE before taking its colour
# delta (`blend(c, a) = 255 + (c - 255) * a`, upstream `color_delta`). That is
# right for a screenshot and wrong for a sticker: these renders rasterise onto
# transparency, so a *white* pixel and a *transparent* one both blend to
# (255,255,255) and cancel exactly. A catalog tagged `display.surface: "dark"`
# draws light content on nothing, which is precisely the pixels that vanish —
# and they vanish silently, reported as "Unchanged".
#
# Measured on the fixture pairs in `fixtures/transparent-light-content/`, real
# wear-m3-catalog `remote-m3` captures across a star → plus glyph swap and a
# 72dp → full-bleed progress rail:
#
#                                     as-is   on black   on white
#   IconRemote (pure white glyph)         0       7044          0
#   DisabledCircularProgressRemote        0      26002          0
#
# Zero, at either threshold — not a near-miss on a budget, so no tolerance could
# have caught them. Composite BOTH images onto an opaque backdrop first, and use
# two backdrops rather than one: black alone fixes today's light-on-transparency
# catalogs and leaves the mirror bug for a dark-on-transparency one, while the
# pair (black, white) is lossless — over-white is `C·a + 255(1-a)` and over-black
# is `C·a`, which together determine both C and a, so no change in colour OR in
# alpha can hide from it. Mid-grey, which `rc-compare-pixels.mjs` uses on the
# parity lane, is a better single backdrop than white and still a single
# backdrop: mid-grey content cancels against it.
#
# An opaque pair skips this and compares exactly as it always did, so the cost is
# paid only where it buys something. So does a **GIF**, deliberately: its frames
# are 1-bit alpha, the per-frame budget below is tuned around an AA edge that
# thresholds into a handful of flipping pixels per run, and on an opaque backdrop
# every one of those flips becomes a maximum-contrast difference. That path has
# no demonstrated miss to weigh against the flake risk — the two motion captures
# in the change these fixtures come from were both reported correctly.
#
# GIF, not "animated". APNG is the other multi-frame format here and it is the
# opposite case: `PreviewDiscovery` reaches for it precisely BECAUSE it carries
# full alpha where "GIF's 1-bit alpha thresholds the anti-aliased edge into a
# churn-prone hard boundary", and `@InteractionPreview` writes `.apng` by
# default. So an APNG has no 1-bit churn to absorb and is exactly the
# light-on-transparency content this backdrop pass exists for. Keying the opt-out
# on frame count rather than on format would have carried the GIF's exemption
# over to it and left the bug in place for every interaction capture.
_COMPARE_BACKDROPS = ((0, 0, 0, 255), (255, 255, 255, 255))


def _perceptually_changed(
    prior_png: Path, current_png: Path, *, size_aware: bool = False
) -> bool:
    """Return True if the two PNGs differ by more than rounding noise.

    Uses the pixelmatch algorithm (Mapbox; widely used by Playwright,
    Storybook, jest-image-snapshot, Percy) with anti-aliasing detection on,
    so AA pixels around rounded corners and text glyphs don't count as
    real differences. This is what collapses today's
    ``ActivityListLongPreview`` flake (4 stray AA-corner pixels, ΔE ≤ 7)
    while still surfacing genuine changes (the doubled-label artifact at
    1–3 px offset shows ~1k differing pixels).

    Falls back to ``True`` (i.e. defer to the existing sha-mismatch
    behaviour) when the library isn't importable, the prior PNG can't be
    located on disk, or the images can't be decoded — strictly more
    permissive than current behaviour, never less.
    """
    try:
        from pixelmatch.contrib.PIL import pixelmatch
        from PIL import Image, ImageSequence
    except ImportError:
        return True
    if not prior_png.exists() or not current_png.exists():
        return True
    try:
        with Image.open(prior_png) as prior, Image.open(current_png) as current:
            if prior.size != current.size:
                return True
            limit = _PERCEPTUAL_PIXEL_TOLERANCE
            if size_aware:
                total = prior.width * prior.height
                limit = max(
                    limit, min(round(total * _RESOURCE_PIXEL_FRACTION), _RESOURCE_PIXEL_CAP)
                )
            prior_frames = getattr(prior, "n_frames", 1)
            current_frames = getattr(current, "n_frames", 1)
            if prior_frames != current_frames:
                # A different frame count is a real animation change (frames
                # added / removed), never rounding noise.
                return True
            if prior_frames <= 1:
                return _over_budget(prior, current, limit)
            # Animated: `Image.open` only exposes the first frame, so a
            # frame-0-identical / tail-frame-jittering capture (the transparent
            # Lottie spin case, whose anti-aliased edge the 1-bit GIF alpha
            # thresholds into a handful of flipping pixels per run) would
            # otherwise always read as unchanged — masking real animation
            # edits too. Compare every frame with the same per-frame budget a
            # still render gets; changed if any single frame exceeds it.
            #
            # Read the format BEFORE iterating: a frame yielded by
            # `ImageSequence.Iterator` carries no `.format`. Only GIF opts out
            # of the backdrops — see `_COMPARE_BACKDROPS` for why APNG must not.
            gif = "GIF" in (prior.format, current.format)
            for pf, cf in zip(
                ImageSequence.Iterator(prior), ImageSequence.Iterator(current)
            ):
                if _over_budget(
                    pf.convert("RGBA"), cf.convert("RGBA"), limit, backdrops=not gif
                ):
                    return True
            return False
    except Exception:
        return True


def _has_transparency(image) -> bool:
    """Whether any pixel of ``image`` is less than fully opaque."""
    rgba = image if image.mode == "RGBA" else image.convert("RGBA")
    return rgba.getchannel("A").getextrema()[0] < 255


def _flatten(image, backdrop):
    """``image`` composited onto an opaque ``backdrop``, as RGBA."""
    from PIL import Image

    rgba = image if image.mode == "RGBA" else image.convert("RGBA")
    return Image.alpha_composite(Image.new("RGBA", rgba.size, backdrop), rgba)


def _over_budget(prior, current, limit: int, *, backdrops: bool = True) -> bool:
    """Whether one image pair differs by more than rounding noise.

    A transparent pair is compared once per backdrop in ``_COMPARE_BACKDROPS``
    and is changed if it is over budget on either — see that constant for why
    pixelmatch cannot be handed these images directly, and why a GIF's frames
    pass ``backdrops=False`` to opt out where an APNG's do not. An opaque pair
    takes the single comparison it always took either way.
    """
    if backdrops and (_has_transparency(prior) or _has_transparency(current)):
        return any(
            _over_budget_flat(_flatten(prior, bg), _flatten(current, bg), limit)
            for bg in _COMPARE_BACKDROPS
        )
    return _over_budget_flat(prior, current, limit)


def _over_budget_flat(prior, current, limit: int) -> bool:
    """``_over_budget`` for one pair, with no backdrop compositing.

    Two passes, because "how many pixels" and "how different is a pixel" catch
    different things. The permissive pass (pixelmatch's default 0.1) with the
    caller's count budget catches a subtle change spread over many pixels; the
    high-contrast pass with a tiny budget catches a small change no count budget
    would notice. Noise clears neither — see the constants above.
    """
    from pixelmatch.contrib.PIL import pixelmatch

    if pixelmatch(prior, current, threshold=0.1, includeAA=False) > limit:
        return True
    return (
        pixelmatch(prior, current, threshold=_HIGH_CONTRAST_THRESHOLD, includeAA=False)
        > _HIGH_CONTRAST_PIXEL_TOLERANCE
    )


# ---------------------------------------------------------------------------
# Motion captures: container format, frame timing, display copies
#
# A motion capture has three properties a pixel compare cannot see, and the
# diff bot reported every one of them as "unchanged":
#
#   * its CONTAINER. A GIF and an APNG of the same capture compare as
#     perceptually identical — the GIF's palette is the only difference, and it
#     is below every budget above — so a `.gif` → `.apng` flip read as no
#     change on the PR, and on the baseline branch the stabiliser then replayed
#     the prior GIF's bytes under the new `.apng` name. The format never
#     actually migrated; the file merely changed its extension.
#   * its TIMING. Delays live in the GIF Graphic Control Extension
#     (centiseconds) or the APNG `fcTL` (`delay_num / delay_den` seconds), and
#     nothing read them, so a 33 → 16 ms change was invisible.
#   * how GitHub SERVES it. `raw.githubusercontent.com` picks a content type
#     from the extension alone: `.png` is `image/png`, `.gif` is `image/gif`,
#     and `.apng` is `application/octet-stream` with `nosniff`. The comment
#     embeds renders straight from that host (the rendered comment HTML keeps
#     the raw URL; GitHub does not camo-proxy its own user-content origin), so
#     the browser fetches it cross-origin, and a `nosniff` response that is not
#     an image type is one Fetch's opaque-response blocking may refuse. Whether a
#     given browser draws it anyway is not something to depend on — `image/png`
#     is unambiguous.
#
# So: a container change is always a change, never stabilised and always
# published as the NEW bytes; a timing change is a change; and every `.apng`
# published to a render branch gets a byte-identical `<name>.apng.png` beside
# it that the comment embeds. The `.apng` stays the canonical name — it is what
# `baselines.json`, history, bundles and the a11y report address, and none of
# them ever sees the display copy, which only exists on the delivery branches
# this script writes.
# ---------------------------------------------------------------------------

_PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"

# The suffix appended to an `.apng` render to get a name GitHub serves as
# `image/png`. Appended rather than substituted so the display copy can never
# collide with a real `<id>.png` still of the same preview (`@SettledPreview`
# writes exactly that), and so the canonical name is recoverable by stripping.
DISPLAY_COPY_SUFFIX = ".png"

# Per-frame and total slack for a timing comparison. APNG delays are rational
# (1/60 s is 16.67 ms) and two encoders can spell the same delay with different
# numerators, so exact equality would report renderer noise; a millisecond is
# below anything a viewer can perceive and above every rounding artefact.
_TIMING_TOLERANCE_MS = 1.0

_FORMAT_LABELS = {"gif": "GIF", "apng": "APNG", "png": "PNG", "webp": "WebP"}


def _ext_format(basename: str | None) -> str:
    """The container a render's file NAME claims: lowercase extension, no dot."""
    if not basename:
        return ""
    suffix = Path(basename).suffix.lower()
    return suffix[1:] if suffix else ""


def _png_chunks(data: bytes):
    """Yield ``(type, payload)`` for each chunk of a PNG byte string.

    Stops quietly at the first truncated chunk — the callers only ever want
    metadata, and a damaged file is reported through the pixel path instead.
    """
    pos = len(_PNG_SIGNATURE)
    end = len(data)
    while pos + 8 <= end:
        length = int.from_bytes(data[pos:pos + 4], "big")
        ctype = data[pos + 4:pos + 8]
        payload = data[pos + 8:pos + 8 + length]
        if len(payload) < length:
            return
        yield ctype, payload
        if ctype == b"IEND":
            return
        pos += 12 + length


def _sniff_format(path: Path) -> str | None:
    """The container a render's BYTES are: ``gif`` / ``apng`` / ``png``.

    ``None`` when the file is missing or is none of those. An APNG is a PNG
    with an ``acTL`` chunk before its first ``IDAT`` (the spec's own test), so
    a still PNG that happens to carry other ancillary chunks stays ``png``.
    """
    try:
        data = path.read_bytes()
    except OSError:
        return None
    if data[:6] in (b"GIF87a", b"GIF89a"):
        return "gif"
    if data.startswith(_PNG_SIGNATURE):
        for ctype, _payload in _png_chunks(data):
            if ctype == b"acTL":
                return "apng"
            if ctype == b"IDAT":
                break
        return "png"
    if data[:4] == b"RIFF" and data[8:12] == b"WEBP":
        return "webp"
    return None


def _gif_delays(data: bytes) -> list[float] | None:
    """Per-frame delays (ms) of a GIF, read from its Graphic Control Extensions.

    A GCE applies to the next image descriptor only; a frame with none has a
    zero delay. Returned raw — browsers clamp tiny delays at display time, but
    that is a property of the viewer, not of the file this compares.
    """
    if len(data) < 13:
        return None
    pos = 13
    if data[10] & 0x80:  # global colour table
        pos += 3 * (2 ** ((data[10] & 0x07) + 1))
    delays: list[float] = []
    pending = 0
    end = len(data)

    def skip_sub_blocks(p: int) -> int:
        while p < end:
            size = data[p]
            p += 1
            if size == 0:
                return p
            p += size
        return p

    while pos < end:
        marker = data[pos]
        if marker == 0x3B:  # trailer
            break
        if marker == 0x21 and pos + 1 < end:  # extension
            label = data[pos + 1]
            if label == 0xF9 and pos + 7 < end:
                pending = int.from_bytes(data[pos + 4:pos + 6], "little") * 10
            pos = skip_sub_blocks(pos + 2)
            continue
        if marker == 0x2C and pos + 10 <= end:  # image descriptor
            packed = data[pos + 9]
            pos += 10
            if packed & 0x80:  # local colour table
                pos += 3 * (2 ** ((packed & 0x07) + 1))
            pos += 1  # LZW minimum code size
            pos = skip_sub_blocks(pos)
            delays.append(float(pending))
            pending = 0
            continue
        return delays or None  # malformed: give up with what was read
    return delays


def _apng_delays(data: bytes) -> list[float]:
    """Per-frame delays (ms) of an APNG, one per ``fcTL``.

    A zero denominator means 1/100 s units, per the APNG spec.
    """
    delays: list[float] = []
    for ctype, payload in _png_chunks(data):
        if ctype == b"fcTL" and len(payload) >= 26:
            num = int.from_bytes(payload[20:22], "big")
            den = int.from_bytes(payload[22:24], "big") or 100
            delays.append(num * 1000.0 / den)
    return delays


def _frame_delays(path: Path) -> list[float] | None:
    """Per-frame delays (ms) of a motion render; ``[]`` for a still, ``None``
    when the file can't be read or isn't a format this understands."""
    fmt = _sniff_format(path)
    if fmt is None:
        return None
    if fmt == "png" or fmt == "webp":
        return []
    data = path.read_bytes()
    return _gif_delays(data) if fmt == "gif" else _apng_delays(data)


def _timing_summary(delays: list[float]) -> str:
    total = sum(delays)
    avg = total / len(delays) if delays else 0.0
    return f"{len(delays)} frame(s), avg {avg:.1f} ms, total {total:.0f} ms"


def _timing_change(prior: list[float] | None, current: list[float] | None) -> str | None:
    """A human summary of how two delay lists differ, or ``None`` if they match.

    Compares frame count, every frame's delay and the total, each within
    [_TIMING_TOLERANCE_MS]. The total is checked separately because a
    sub-tolerance per-frame drift accumulates: 0.33 ms on each of 120 frames is
    a 40 ms longer animation.
    """
    if prior is None or current is None:
        return None
    if not prior and not current:
        return None
    total_moved = abs(sum(prior) - sum(current)) > _TIMING_TOLERANCE_MS
    frame_moved = len(prior) != len(current) or any(
        abs(a - b) > _TIMING_TOLERANCE_MS for a, b in zip(prior, current)
    )
    if not (total_moved or frame_moved):
        return None

    def avg(d: list[float]) -> float:
        return sum(d) / len(d) if d else 0.0

    parts = []
    if len(prior) != len(current):
        parts.append(f"{len(prior)} → {len(current)} frames")
    parts.append(f"avg {avg(prior):.1f} → {avg(current):.1f} ms")
    parts.append(f"total {sum(prior):.0f} → {sum(current):.0f} ms")
    return "timing changed: " + ", ".join(parts)


def _format_label(fmt: str) -> str:
    return _FORMAT_LABELS.get(fmt, fmt.upper() or "?")


def _display_basename(basename: str) -> str:
    """The name the comment embeds for ``basename``: itself, or the
    ``image/png``-served display copy for an ``.apng``."""
    if _ext_format(basename) == "apng":
        return basename + DISPLAY_COPY_SUFFIX
    return basename


def _is_display_copy(basename: str) -> bool:
    return basename.lower().endswith(".apng" + DISPLAY_COPY_SUFFIX)


def _write_display_copy(dest: Path) -> None:
    """Publish the ``image/png``-served twin of an ``.apng`` written at ``dest``.

    Byte-identical: browsers decode APNG from an ``image/png`` response, and a
    viewer that doesn't still shows the default image, which is frame 0.
    """
    if _ext_format(dest.name) != "apng" or not dest.exists():
        return
    shutil.copy2(dest, dest.with_name(_display_basename(dest.name)))


def _change_detail(
    prior_png: Path | None,
    current_png: Path | None,
    prior_basename: str | None,
    current_basename: str | None,
    *,
    size_aware: bool = False,
) -> dict | None:
    """Why ``current`` differs from ``prior``, or ``None`` if it doesn't.

    Returns ``{"reasons": [...], "format": (old, new) | None, "pixels": bool |
    None, "timing": str | None}`` where ``reasons`` is drawn from ``format`` /
    ``timing`` / ``pixels``. The caller has already ruled out byte equality.

    A **format** change is decided first and is final: two containers are two
    files, whatever their pixels, so it is never noise. Pixels and timing are
    still measured for it — a mass `.gif` → `.apng` migration reads very
    differently when every row says "pixels identical" — but they can only add
    detail, never take the change away.
    """
    prior_ext = _ext_format(prior_basename or current_basename)
    current_ext = _ext_format(current_basename)
    prior_fmt = (_sniff_format(prior_png) if prior_png else None) or prior_ext
    current_fmt = (_sniff_format(current_png) if current_png else None) or current_ext
    format_changed = prior_ext != current_ext or prior_fmt != current_fmt

    both_on_disk = (
        prior_png is not None and current_png is not None
        and prior_png.exists() and current_png.exists()
    )
    timing = (
        _timing_change(_frame_delays(prior_png), _frame_delays(current_png))
        if both_on_disk
        else None
    )
    pixels = (
        _perceptually_changed(prior_png, current_png, size_aware=size_aware)
        if both_on_disk
        else None
    )

    reasons = []
    if format_changed:
        reasons.append("format")
    if timing:
        reasons.append("timing")
    if pixels or (pixels is None and not format_changed):
        # Unverifiable (no prior on disk) is a change, exactly as before.
        reasons.append("pixels")
    if not reasons:
        return None
    return {
        "reasons": reasons,
        "format": (prior_fmt, current_fmt) if format_changed else None,
        "pixels": pixels,
        "timing": timing,
    }


# ---------------------------------------------------------------------------
# GIFs whose sha256 is not a byte hash
#
# The CLI's per-capture `sha256` comes from `previewSha256` in
# compose-preview-daemon's `preview-data-api`. For a `.gif` it is NOT a hash of
# the file: it hashes only the FIRST and LAST frames' pixels, so a scripted
# scroll walk — which reads `liveRemaining` off a `LazyColumn` mid-walk and so
# materialises a slightly different frame sequence (count, delays, pixels) on
# every run — stops reading as changed on every PR (compose-ai-tools#209). The
# bookends are the hold-start dwell and the settled hold-end, both stable.
#
# Treating that hash as "the bytes match" hid everything between the bookends
# for EVERY GIF, not just scroll walks: daemon 3.13.0 (#5681) moved the frame
# delays of ten `@AnimatedPreview` GIFs (e.g. 2820 → 2950 ms total) and
# redrew 11–21 of their middle frames, and every one was listed Unchanged,
# because the format / timing / per-frame checks below were never reached.
#
# So a GIF whose bookend hash matches is still opened when its bytes differ:
#
#   * a SCROLL capture (`scroll` set on the capture — `@ScrollingPreview`'s
#     GIF product carries it) is compared on its container only. Its frame
#     count, delays and middle pixels are exactly what #209 found to vary run
#     to run, so comparing them would bring that flake straight back.
#   * any other GIF (`@AnimatedPreview`, `@InteractionPreview(format = GIF)`,
#     `@FocusedPreview(gif = true)`, …) drives a paused clock with a fixed
#     frame step and is measured in full — container, frame count and delays,
#     and every frame against the same per-frame pixelmatch budget that
#     already applies whenever the bookends differ. That budget is not new
#     exposure: it has been gating these GIFs' middle frames on every PR that
#     moved a bookend. And their bytes are stable run to run — on the
#     `compose-preview/main` baseline branch, where a matching-sha GIF is
#     re-published as fresh bytes on every push, none of the 19
#     `samples:android` GIFs changed bytes under an unchanged hash except in
#     the one push that changed the renderer, across the 115 baseline pushes
#     since 2026-08-23 (8 of which re-rendered `samples:android`).
#
# Byte-identical files short-circuit before any decode, so the common case
# costs one read of each file. A file missing from disk (no baseline renders
# directory, a staged artifact without it) falls back to trusting the hash —
# the behaviour before this existed — rather than reporting an unverifiable
# change on every GIF.
# ---------------------------------------------------------------------------


def _bookend_hashed(basename: str | None) -> bool:
    """Whether the CLI's ``sha256`` for this render is the bookend-frame hash."""
    return _ext_format(basename) == "gif"


def _is_scroll_capture(info: dict) -> bool:
    """Whether a row is a scroll-driven capture (see the block comment above).

    ``scrollCapture`` is set by [load_cli_output] from the capture's ``scroll``
    field. The `_SCROLL_<mode>` file-name suffix is the fallback for rows that
    predate it (legacy envelopes with no ``captures[]``).
    """
    if info.get("scrollCapture"):
        return True
    name = info.get("renderBasename") or info.get("destRelative") or ""
    return "_SCROLL_" in name


def _bookend_match_detail(
    prior_png: Path,
    current_png: Path,
    prior_basename: str | None,
    current_basename: str | None,
    *,
    scroll: bool,
    size_aware: bool = False,
) -> dict | None:
    """[_change_detail] for a GIF whose bookend-frame hash matched the baseline."""
    try:
        if prior_png.read_bytes() == current_png.read_bytes():
            return None
    except OSError:
        return None  # can't verify — trust the hash, as before
    if not scroll:
        return _change_detail(
            prior_png, current_png, prior_basename, current_basename, size_aware=size_aware
        )
    prior_fmt = _sniff_format(prior_png)
    current_fmt = _sniff_format(current_png)
    if prior_fmt is None or current_fmt is None or prior_fmt == current_fmt:
        return None
    return {
        "reasons": ["format"],
        "format": (prior_fmt, current_fmt),
        "pixels": None,
        "timing": None,
    }


def change_detail(
    cur_info: dict,
    bl_info: dict,
    baseline_renders: Path | None,
    *,
    size_aware: bool = False,
) -> dict | None:
    """Why ``cur_info`` differs from ``bl_info`` — see [_change_detail] — or ``None``.

    Fast path: hashes match → unchanged, unless the file NAME changed container
    (identical bytes published under a new extension are still a migration
    that has to be pushed), or the render is a GIF, whose hash covers only its
    first and last frames — see [_bookend_match_detail]. Otherwise, when a baseline-renders directory is
    available, the pair is measured by [_change_detail], so
    sha-different-but-perceptually-identical pairs (renderer noise, e.g. issue
    #190) don't trip the diff bot while format and timing changes always do.
    With no baseline renders to compare against, this falls back to strict
    sha-only behaviour.
    """
    bl_base = bl_info.get("renderBasename")
    cur_base = cur_info.get("renderBasename") or cur_info.get("destRelative") or bl_base
    prior_ext = _ext_format(bl_base or cur_base)
    cur_ext = _ext_format(cur_base)
    ext_changed = prior_ext != cur_ext
    png_path = cur_info.get("pngPath")
    if cur_info["sha256"] == bl_info["sha256"]:
        if ext_changed:
            return {
                "reasons": ["format"],
                "format": (prior_ext, cur_ext),
                "pixels": False,
                "timing": None,
            }
        if not _bookend_hashed(cur_base) or baseline_renders is None or not bl_base or not png_path:
            return None
        return _bookend_match_detail(
            baseline_renders / cur_info["module"] / bl_base,
            Path(png_path),
            bl_base,
            cur_base,
            scroll=_is_scroll_capture(cur_info),
            size_aware=size_aware,
        )
    if baseline_renders is None or not bl_base or not png_path:
        return {
            "reasons": ["format"] if ext_changed else ["pixels"],
            "format": (prior_ext, cur_ext) if ext_changed else None,
            "pixels": None,
            "timing": None,
        }
    prior = baseline_renders / cur_info["module"] / bl_base
    return _change_detail(prior, Path(png_path), bl_base, cur_base, size_aware=size_aware)


def _is_changed(
    cur_info: dict,
    bl_info: dict,
    baseline_renders: Path | None,
    *,
    size_aware: bool = False,
) -> bool:
    """Decide whether ``cur_info`` represents a real change vs ``bl_info``.

    The boolean view of [change_detail].
    """
    return change_detail(cur_info, bl_info, baseline_renders, size_aware=size_aware) is not None


def _collect_failures(rows: dict) -> list[tuple[str, dict]]:
    """Return CLI rows whose render produced no PNG.

    The CLI's `show` / `show-resources` envelopes carry every discovered
    preview — including those whose `composePreviewRender` task completed but
    the PNG never landed on disk (Robolectric sandbox crash, NO-SOURCE
    classpath gap, etc.). Those rows have an empty `sha256`. Surfacing them as
    "render failed in this run" lets the baseline and PR-comment flows push
    the successful subset while still warning reviewers about the partial
    state. Sorted by key so the markdown output is deterministic.

    Previews whose kind never emits a PNG (see [NON_PNG_PREVIEW_KINDS]) are
    excluded — their empty `sha256` is expected, not a render failure. So are
    `optional` captures (the CLI envelope's mirror of the manifest
    `Capture.optional` flag): best-effort artefacts like a `@ColorCatalog`
    sheet on the desktop backend, whose missing PNG is by design.
    """
    return [
        (key, info)
        for key, info in sorted(rows.items())
        if not info.get("sha256")
        and info.get("kind") not in NON_PNG_PREVIEW_KINDS
        and not info.get("optional")
    ]


def _capture_label(capture: dict) -> str:
    """Human-readable summary of a capture's non-null dimensions.

    Mirrors the TS `captureLabels.captureLabel` in the VS Code extension so
    the two surfaces agree on wording. Static captures (no dimensions)
    return ``""``; parameter fan-outs read ``"parameter 0"``; time fan-outs
    read ``"500ms"``; scroll captures read ``"scroll top"`` /
    ``"scroll end"`` / ``"scroll long"``; the
    cross-product reads ``"500ms \u00B7 scroll end"``.
    """
    parts: list[str] = []
    parameter = capture.get("parameterLabel")
    if parameter:
        parts.append(str(parameter))
    ms = capture.get("advanceTimeMillis")
    if ms is not None:
        parts.append(f"{ms}ms")
    scroll = capture.get("scroll")
    if isinstance(scroll, dict):
        mode = str(scroll.get("mode") or "").lower()
        if mode:
            parts.append(f"scroll {mode}")
    return " \u00B7 ".join(parts)


# The leaf an `@XrSubspacePreview`'s composite is always written as. Unlike
# every other capture, this name carries no preview identity: the XR renderer
# writes a directory per preview (`renders/<sanitizedId>/scene.json` plus a
# texture per panel) and the compositor bakes the still beside them under this
# fixed name, so the identity lives in the PARENT DIRECTORY. Emitted as a
# literal by `PreviewDiscovery.previewOutputPlan`.
XR_COMPOSITE_LEAF = "composite.png"


def _render_basename(png_path: str, preview_id: str) -> str:
    """File basename the diff bot should use when copying/linking a capture.

    Prefer the basename the renderer actually wrote (it encodes dimension
    suffixes like ``_SCROLL_end`` / ``_TIME_500ms`` so two captures of the
    same preview never collide). Fall back to ``<previewId>.png`` when the
    CLI didn't surface a real path — that matches the legacy behaviour for
    missing / unrendered rows.

    The "leaf is already unique" assumption holds for every capture but one:
    an XR composite is always literally ``composite.png`` (see
    [XR_COMPOSITE_LEAF]), so taking the leaf bare collapsed every
    ``@XrSubspacePreview`` in a module onto a single destination —
    ``renders/<module>/composite.png`` — and whichever rendered last won. The
    symptom was a preview diff flagging that file on PRs touching nothing near
    it, showing two unrelated previews as one another's before/after
    (compose-ai-tools#4853). For that leaf alone, fold in the parent directory
    (the sanitised preview id) to restore uniqueness.

    Deliberately keyed on the leaf rather than on "is this under a per-preview
    subdirectory": ``png_path`` is a real resolved filesystem path, so any rule
    inferred from the enclosing directory's name also fires on flat captures
    that happen not to sit in a directory called ``renders`` — which would
    re-key every committed baseline.
    """
    if png_path:
        path = Path(png_path)
        name = path.name
        if name == XR_COMPOSITE_LEAF and path.parent.name:
            return f"{path.parent.name}__{name}"
        if name:
            return name
    return f"{preview_id}.png"


def _diagnose_cli_json(path: Path, raw_bytes: bytes, summary: str) -> str:
    """Build the SystemExit message for unparseable ``compose-preview show --json``
    output — adds a hex preview, a repr of the head, and the file's tail when
    long enough, so the CI log carries enough breadcrumbs to root-cause without
    re-running the workflow. See preview-comment/action.yml for the
    artifact-upload step that hands the full file to the user as well.
    """
    size = len(raw_bytes)
    head = raw_bytes[:200]
    head_hex = head[:32].hex(" ")
    head_repr = head.decode("utf-8", errors="replace")
    lines = [
        f"{path} {summary}.",
        f"File size: {size} bytes.",
        f"First {min(32, size)} bytes (hex): {head_hex}",
        f"First {min(200, size)} chars (repr): {head_repr!r}",
    ]
    if size > 400:
        tail = raw_bytes[-200:]
        lines.append(f"Last 200 chars (repr): {tail.decode('utf-8', errors='replace')!r}")
    lines.append(
        "Check the upstream `compose-preview show --json` step's log for "
        "non-JSON output bleeding into stdout. The full file is uploaded as "
        "the `preview-cli-output` artifact for postmortem inspection."
    )
    return "\n".join(lines)


def load_cli_output(cli_json_path: Path) -> dict[str, dict]:
    """Parse ``compose-preview show --json`` output into a keyed dict.

    The CLI emits a versioned envelope ``{schema, previews, counts}`` (schema
    ``compose-preview-show/v1``).  Pre-envelope CLIs (≤0.4.0) emitted a bare
    JSON array of PreviewResult objects — accepted as a fallback so this
    action keeps working against older CLI tarballs in CI matrices.

    Previews with multiple captures (``@RoboComposePreviewOptions`` time
    fan-out, ``@ScrollingPreview(modes = […])`` scroll fan-out) expand into
    one row per capture. The first capture keeps the bare ``<module>/<id>``
    key so existing baselines continue matching single-capture previews;
    subsequent captures are keyed ``<module>/<id>#<n>`` — same convention as
    the CLI's own per-capture state file.

    Rows carry the render PNG basename (``_SCROLL_end.png`` etc.) and a
    ``captureLabel`` for downstream markdown / filename handling.
    """
    raw_bytes = cli_json_path.read_bytes()
    if not raw_bytes.strip():
        # `compose-preview show --json` always emits an envelope — even the
        # no-previews case prints `{"schema": …, "previews": []}`. An empty
        # file means the upstream "Render previews" step lost its stdout
        # (e.g. unflushed buffer before `System.exit`). Surface that directly
        # instead of letting json.loads die with `Expecting value: line 1
        # column 1` (issue #292).
        raise SystemExit(
            f"{cli_json_path} is empty — the upstream `compose-preview show "
            f"--json` step produced no output. Check that step's log."
        )
    # Strip a UTF-8 BOM if the JVM emitted one. Python's json parser doesn't
    # treat U+FEFF as whitespace and would die with "Expecting value: line 1
    # col 1" on otherwise-valid output. Logged to stderr so the workaround
    # stays visible in CI rather than silently masking a real CLI bug.
    text_bytes = raw_bytes
    if text_bytes.startswith(b"\xef\xbb\xbf"):
        print(
            f"warning: stripped UTF-8 BOM from {cli_json_path} "
            f"(upstream `compose-preview show --json` emitted one)",
            file=sys.stderr,
        )
        text_bytes = text_bytes[3:]
    try:
        text = text_bytes.decode("utf-8")
    except UnicodeDecodeError as e:
        raise SystemExit(
            _diagnose_cli_json(
                cli_json_path,
                raw_bytes,
                f"is not valid UTF-8 ({e.reason} at byte {e.start})",
            )
        ) from None
    try:
        raw = json.loads(text)
    except json.JSONDecodeError as e:
        raise SystemExit(
            _diagnose_cli_json(
                cli_json_path,
                raw_bytes,
                f"is not valid JSON ({e.msg} at line {e.lineno} col {e.colno})",
            )
        ) from None
    if isinstance(raw, dict) and "previews" in raw:
        entries = raw["previews"]
    elif isinstance(raw, list):
        entries = raw
    else:
        raise SystemExit(
            f"Unexpected CLI JSON shape in {cli_json_path}: "
            f"expected {{schema, previews, ...}} or a list, got {type(raw).__name__}"
        )

    result: dict[str, dict] = {}
    for entry in entries:
        module = entry["module"]
        preview_id = entry["id"]
        fn = entry["functionName"]
        source = entry.get("sourceFile", "")
        # Preview kind ("COMPOSE", "TILE", "XR_SUBSPACE", …) — drives whether a
        # missing PNG counts as a render failure (see NON_PNG_PREVIEW_KINDS).
        kind = (entry.get("params") or {}).get("kind") or "COMPOSE"

        # Legacy / unrendered shape: no per-capture list, fall back to the
        # top-level sha/png. Produces one row as before.
        captures = entry.get("captures") or []
        if not captures:
            result[f"{module}/{preview_id}"] = {
                "sha256": entry.get("sha256") or "",
                "functionName": fn,
                "sourceFile": source,
                "module": module,
                "previewId": preview_id,
                "kind": kind,
                "pngPath": entry.get("pngPath") or "",
                "captureIndex": 0,
                "captureLabel": "",
                "renderBasename": _render_basename(entry.get("pngPath") or "", preview_id),
            }
            continue

        for idx, capture in enumerate(captures):
            # Index 0 keeps the bare key so pre-fan-out baselines on `main`
            # keep matching single-capture previews. Additional captures
            # (#1, #2, …) appear as "new" entries on the first run after
            # a preview grows a fan-out, which is correct — those PNGs
            # didn't exist in the baseline.
            key = f"{module}/{preview_id}" if idx == 0 else f"{module}/{preview_id}#{idx}"
            png = capture.get("pngPath") or ""
            result[key] = {
                "sha256": capture.get("sha256") or "",
                "functionName": fn,
                "sourceFile": source,
                "module": module,
                "previewId": preview_id,
                "kind": kind,
                "pngPath": png,
                "captureIndex": idx,
                "captureLabel": _capture_label(capture),
                "renderBasename": _render_basename(png, preview_id),
                # Scroll-driven capture: its GIF's frame sequence varies run to
                # run, so a matching bookend hash is trusted (see
                # `_bookend_match_detail`).
                "scrollCapture": bool(capture.get("scroll")),
                # Best-effort capture — a missing PNG is expected, not a
                # render failure (see _collect_failures).
                "optional": bool(capture.get("optional")),
            }
    return result


# ---------------------------------------------------------------------------
# generate mode
# ---------------------------------------------------------------------------

def cmd_generate(args: argparse.Namespace) -> int:
    cli_json = Path(args.cli_json)
    out_dir = Path(args.output_dir)
    repo = args.repo
    branch = args.branch
    # README heading / blurb. Defaulted so the in-repo `compose-preview/main`
    # baseline (and its tests) keep the historical text; the integration
    # matrix overrides them to name the consumer repo on its own browsable
    # `compose-preview/integration/<slug>` branch.
    title = getattr(args, "title", None) or "Preview Baselines"
    intro = (
        getattr(args, "intro", None)
        or "Auto-generated from `main`. Browse inline or compare against PR branches."
    )
    # Optional markdown blob spliced in right under the intro — used by the
    # integration matrix to record the per-project workarounds / known
    # issues (CI patches applied, credentials stubbed out, non-blocking
    # status) next to that project's rendered gallery. Empty / missing =
    # omitted entirely (the in-repo `compose-preview/main` baseline doesn't
    # pass one).
    notes = ""
    notes_path = getattr(args, "notes_file", None)
    if notes_path:
        p = Path(notes_path)
        if p.exists():
            notes = p.read_text().strip()
    prior_baselines_path = (
        Path(args.prior_baselines) if getattr(args, "prior_baselines", None) else None
    )
    prior_renders = (
        Path(args.prior_renders) if getattr(args, "prior_renders", None) else None
    )
    ab_config = ABTestConfig.load(
        Path(args.ab_config) if getattr(args, "ab_config", None) else None
    )

    previews = load_cli_output(cli_json)
    if not previews:
        print("No previews in CLI output.", file=sys.stderr)
        return 1

    # When the CLI emitted a row with no `sha256`, the render task ran but no
    # PNG landed on disk — treat the prior baseline branch as the source of
    # truth for that preview so a flaky single-preview failure doesn't wipe
    # the entry out of `compose-preview/main`. Empty / missing prior is fine;
    # the row drops out of the baseline (same as today) and is listed as a
    # "no baseline retained" failure in the README.
    prior_baselines = (
        _load_baselines(prior_baselines_path) if prior_baselines_path else {}
    )
    failures = _collect_failures(previews)
    carried_over: dict[str, dict] = {}
    for key, _info in failures:
        prior = prior_baselines.get(key)
        if isinstance(prior, dict) and prior.get("sha256") and prior.get("renderBasename"):
            carried_over[key] = prior

    # Stabilise renderer noise on the baseline branch. A freshly-rendered
    # PNG/GIF whose bytes differ from the prior baseline but is perceptually
    # identical to it (sub-pixel AA jitter; or an animated GIF whose only
    # run-to-run movement is a handful of hard-edge pixels) is kept as the
    # PRIOR bytes + sha, so `push-branch.sh`'s tree comparison sees no change
    # and skips the commit. This is the same pixelmatch gate the PR-diff path
    # already applies via `_is_changed`; without it every push rewrote the
    # baseline for imperceptible noise — most visibly the transparent-
    # background Lottie spin GIF, whose anti-aliased edge the 1-bit GIF alpha
    # thresholds into dozens of flipping pixels per run. Opt-in on
    # `--prior-renders` being present (the baseline branch's render tree);
    # first-ever generation has nothing to compare against and copies fresh.
    stabilized: dict[str, dict] = {}
    if prior_renders is not None:
        for key, info in previews.items():
            if not info["sha256"] or not info["pngPath"]:
                continue
            prior = prior_baselines.get(key)
            if not isinstance(prior, dict) or not prior.get("sha256"):
                continue
            if prior["sha256"] == info["sha256"]:
                continue  # bytes already identical — nothing to stabilise
            prior_basename = prior.get("renderBasename") or info["renderBasename"]
            prior_png = prior_renders / info["module"] / prior_basename
            cur_png = Path(info["pngPath"])
            if not prior_png.exists() or not cur_png.exists():
                continue
            # The full classifier, not just the pixel compare: a GIF and an
            # APNG of the same capture are perceptually identical, and
            # replaying the prior bytes here is exactly how a `.gif` → `.apng`
            # migration used to publish the OLD GIF under the new `.apng` name.
            # A format or timing change is never noise, so it is never
            # stabilised — the new bytes ship under the new name.
            if _change_detail(
                prior_png, cur_png, prior_basename, info["renderBasename"]
            ) is None:
                stabilized[key] = {"sha256": prior["sha256"], "png": prior_png}

    # --- baselines.json ---
    # Persist the renderBasename alongside the sha so the compare run can
    # reconstruct raw-GitHub URLs for removed captures without needing the
    # CLI output for them.
    baselines = {
        key: {
            # Stabilised entries keep the prior baseline's sha so the
            # generated tree stays byte-identical to the baseline branch.
            "sha256": stabilized[key]["sha256"] if key in stabilized else info["sha256"],
            "functionName": info["functionName"],
            "sourceFile": info["sourceFile"],
            "renderBasename": info["renderBasename"],
            "captureLabel": info["captureLabel"],
            # Also encoded in the key (`<module>/<id>`); persisted explicitly
            # so scoped compares don't have to parse it back out. Entries
            # carried over from pre-field baselines may lack it — readers
            # must fall back to the key (see _baseline_module).
            "module": info["module"],
        }
        for key, info in previews.items()
        if info["sha256"]  # skip entries without a rendered PNG
    }
    # Carry forward the prior entry as-is for previews that failed in this
    # run. Same shape as `_load_baselines` returns, so downstream
    # compare-on-PR keeps matching them.
    for key, prior in carried_over.items():
        baselines.setdefault(key, prior)
    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / "baselines.json").write_text(
        json.dumps(baselines, indent=2, sort_keys=True) + "\n")

    # --- copy PNGs into renders/<module>/<renderBasename> ---
    # Using the renderer's on-disk basename (e.g. `Foo_SCROLL_end.png`)
    # rather than `<previewId>.png` so captures in a multi-mode /
    # time-fan-out preview don't collide on the baseline branch.
    renders_out = out_dir / "renders"
    if renders_out.exists():
        shutil.rmtree(renders_out)
    for key, info in previews.items():
        if not info["pngPath"]:
            continue
        dest = renders_out / info["module"] / info["renderBasename"]
        # Perceptually-unchanged renders replay the prior baseline's bytes so
        # the baseline branch doesn't churn on imperceptible noise (see the
        # `stabilized` computation above).
        src = stabilized[key]["png"] if key in stabilized else Path(info["pngPath"])
        if not src.exists():
            continue
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src, dest)
        # `renders/` was just rebuilt from scratch, so display copies are
        # regenerated with it and can never outlive their `.apng`.
        _write_display_copy(dest)
    # Carry forward the prior PNG for previews whose render failed but had a
    # prior baseline — keeps the README inline image resolving even though
    # this run didn't produce a fresh capture.
    if prior_renders is not None:
        for key, prior in carried_over.items():
            module = previews[key]["module"]
            basename = prior["renderBasename"]
            src = prior_renders / module / basename
            if not src.exists():
                continue
            dest = renders_out / module / basename
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dest)
            _write_display_copy(dest)

    # --- README.md (browsable gallery) ---
    lines = [
        f"# {title}",
        "",
        intro,
        "",
    ]
    if notes:
        lines.append(notes)
        lines.append("")
    if failures:
        retained = sum(1 for key, _ in failures if key in carried_over)
        dropped = len(failures) - retained
        warning_bits = []
        if retained:
            warning_bits.append(f"{retained} retained from the prior baseline")
        if dropped:
            warning_bits.append(f"{dropped} with no prior baseline to retain")
        warning = (
            f"> [!WARNING]"
            f"\n> {len(failures)} preview(s) failed to render in the latest update"
            f" ({'; '.join(warning_bits)}). See **Render Failures** below."
        )
        lines.append(warning)
        lines.append("")
        lines.append("## Render Failures")
        lines.append("")
        lines.append(
            "The render task completed but no PNG was produced for these previews. "
            "Entries with a prior baseline keep their previous image; the rest are "
            "absent from the gallery until a successful render lands."
        )
        lines.append("")
        lines.append("| Preview | Module | Function | Source | Baseline |")
        lines.append("|---------|--------|----------|--------|----------|")
        for key, info in failures:
            label_suffix = f" · {info['captureLabel']}" if info.get("captureLabel") else ""
            fn = f"{info.get('functionName', '?')}{label_suffix}"
            source = info.get("sourceFile") or "—"
            state = "retained" if key in carried_over else "none"
            lines.append(
                f"| `{key}` | {info.get('module', '?')} | `{fn}` | `{source}` | {state} |"
            )
        lines.append("")

    by_module: dict[str, list[tuple[str, dict]]] = {}
    for key, info in sorted(previews.items()):
        if not info["sha256"]:
            continue
        by_module.setdefault(info["module"], []).append((key, info))

    for module, entries in sorted(by_module.items()):
        lines.append(f"## {module}")
        lines.append("")

        # A/B groups render side-by-side at the top of the module section;
        # their member rows are then skipped from the standard per-preview
        # table below so they aren't listed twice.
        ab_groups, promoted = (
            _ab_groups_in_gallery(ab_config, module, entries)
            if ab_config
            else ([], set())
        )
        for g in ab_groups:
            if g["label"]:
                lines.append(f"### A/B: {g['label']} (`{g['fn']}`)")
            else:
                lines.append(f"### A/B: `{g['fn']}`")
            lines.append("")
            tokens = [token for token, _k, _i in g["rows"]]
            lines.append("| " + " | ".join(tokens) + " |")
            lines.append("|" + "---|" * len(tokens))
            cells = []
            for _token, _key, info in g["rows"]:
                img_path = f"renders/{info['module']}/{_display_basename(info['renderBasename'])}"
                raw_url = f"https://raw.githubusercontent.com/{repo}/{branch}/{img_path}"
                cells.append(f'<img src="{raw_url}" width="200" />')
            lines.append("| " + " | ".join(cells) + " |")
            lines.append("")

        standard = [(key, info) for key, info in entries if key not in promoted]
        if standard:
            lines.append("| Preview | Image |")
            lines.append("|---------|-------|")
            for _key, info in standard:
                label_suffix = f" · {info['captureLabel']}" if info["captureLabel"] else ""
                fn = f"{info['functionName']}{label_suffix}"
                img_path = f"renders/{info['module']}/{_display_basename(info['renderBasename'])}"
                raw_url = f"https://raw.githubusercontent.com/{repo}/{branch}/{img_path}"
                lines.append(
                    f"| `{fn}` | <img src=\"{raw_url}\" width=\"150\" /> |"
                )
            lines.append("")

    (out_dir / "README.md").write_text("\n".join(lines) + "\n")

    print(
        f"Generated baselines for {len(baselines)} preview(s) "
        f"({len(failures)} failure(s)) in {out_dir}",
        file=sys.stderr,
    )
    return 0


# ---------------------------------------------------------------------------
# compare mode
# ---------------------------------------------------------------------------

def _variant_label(preview_id: str) -> str:
    """Extract the variant label from a preview ID (suffix after the last ``_``)."""
    # e.g. "com.example.PreviewsKt.ConfigProbePreview_German" -> "German"
    parts = preview_id.rsplit("_", 1)
    return parts[1] if len(parts) == 2 else ""


def _entry_label(info: dict) -> str:
    """Display label for one row inside a function group.

    Combines the variant suffix from the preview id (Light/Dark, device
    name, etc.) with the capture label (``scroll end``, ``500ms``, …).
    Either half may be empty; the label is used in link text / table
    headings, so empty strings are filtered out.
    """
    variant = _variant_label(info["previewId"])
    capture = info.get("captureLabel") or ""
    parts = [p for p in (variant, capture) if p]
    return " · ".join(parts) or info["previewId"]


def _qualifier_label(info: dict) -> str:
    """[_entry_label] without its fallback: the variant / capture qualifiers
    only, ``""`` when there are none. For places that already name the
    function, where repeating the bare preview id would be noise."""
    variant = _variant_label(info["previewId"])
    capture = info.get("captureLabel") or ""
    return " · ".join(p for p in (variant, capture) if p)


def _render_url(repo: str, ref: str, module: str, basename: str) -> str:
    # ``ref`` is either a commit SHA (preferred: durable) or a branch name
    # (first-run fallback when no baseline/PR commit exists yet).
    return (
        f"https://raw.githubusercontent.com/{repo}/{ref}"
        f"/renders/{module}/{basename}"
    )


def _head_img_url(repo: str, ref: str, module: str, basename: str) -> str:
    """``<img src>`` for a render `copy-changed` staged on the PR branch.

    `copy-changed` writes the display copy beside every `.apng` it stages, so
    the head side can always embed it. Links keep [_render_url]'s canonical
    name.
    """
    return _render_url(repo, ref, module, _display_basename(basename))


def _base_img_url(
    repo: str, ref: str, module: str, basename: str, baseline_renders: Path | None
) -> str:
    """``<img src>`` for a render on the baseline branch.

    The display copy is only there once a baseline has been generated by a
    version of this script that writes it, so it is used only when the
    extracted baseline tree proves it exists; otherwise the canonical name,
    which is what the comment always embedded.
    """
    display = _display_basename(basename)
    if (
        display != basename
        and baseline_renders is not None
        and (baseline_renders / module / display).exists()
    ):
        return _render_url(repo, ref, module, display)
    return _render_url(repo, ref, module, basename)


# ---------------------------------------------------------------------------
# Figma reference column
#
# "Did these pixels move?" is what a preview diff answers. A design catalog
# exists to answer "do these pixels match the design?", and until now the
# comment left that to a reviewer with the kit open in another tab. The
# manifest read here is written by `lib/figma-reference`, which cuts the mapped
# node out of the repo's *committed* Figma page cache and pushes the PNG
# alongside the PR renders — so the column is commit-pinned like every other
# image in the comment, needs no Figma credential, and works on a fork.
#
# Every step degrades to nothing: no manifest, no entry for this preview, no
# column. A repo without a design map sees the two-column comment it always saw.
# ---------------------------------------------------------------------------

# What a manifest field may contain before it is interpolated into the comment.
#
# The fork-safe split hands this file over from a job that ran the PR's own
# build (see "Everything below treats the handoff as hostile input" in
# `apply/action.yml`), and every value here lands inside an `<img src>` or a
# markdown link in a comment posted with a write-scoped token. A `"` or a `)`
# in a basename would close the attribute or the link and let the rest be
# authored by whoever opened the PR, so the shapes are checked rather than
# escaped — these are a Gradle module path and a preview-derived filename, both
# of which are narrow by construction.
_FIGMA_PATH_SEGMENT = re.compile(r"^[A-Za-z0-9._:-]+$")
_FIGMA_NODE_URL = re.compile(r"^https://www\.figma\.com/[A-Za-z0-9/_.:%=?&-]*$")


def _load_figma_refs(path: str | None) -> dict[str, dict]:
    """Read the Figma reference manifest; ``{}`` for absent / malformed.

    Entries that fail the shape check are dropped individually — one odd row
    costs its own column cell, not the whole comment.
    """
    if not path:
        return {}
    try:
        data = json.loads(Path(path).read_text())
    except (OSError, json.JSONDecodeError):
        return {}
    entries = data.get("entries")
    if not isinstance(entries, dict):
        return {}

    safe: dict[str, dict] = {}
    for preview_id, entry in entries.items():
        if not isinstance(entry, dict):
            continue
        module = entry.get("module") or ""
        basename = entry.get("basename") or ""
        if not (isinstance(module, str) and _FIGMA_PATH_SEGMENT.match(module)):
            continue
        if not (isinstance(basename, str) and _FIGMA_PATH_SEGMENT.match(basename)):
            continue
        url = entry.get("url") or ""
        if not (isinstance(url, str) and _FIGMA_NODE_URL.match(url)):
            url = ""
        safe[preview_id] = {"module": module, "basename": basename, "url": url}
    return safe


def _figma_url(repo: str, ref: str, entry: dict) -> str:
    return (
        f"https://raw.githubusercontent.com/{repo}/{ref}"
        f"/figma/{entry['module']}/{entry['basename']}"
    )


def _figma_cell(repo: str, ref: str, entry: dict | None) -> str | None:
    """The ``<img>`` for a preview's design reference, or None when unmapped."""
    if not entry or not entry.get("basename") or not entry.get("module"):
        return None
    img = f"<img src=\"{_figma_url(repo, ref, entry)}\" width=\"200\" />"
    link = entry.get("url")  # already shape-checked by _load_figma_refs
    return f"[{img}]({link})" if link else img


# ---------------------------------------------------------------------------
# A/B comparison config
#
# Lets a project nominate specific preview *variants* of a single function for
# a side-by-side horizontal comparison instead of the default
# hero-plus-"Other variants"-links treatment. The variants can come from two
# `@Preview` annotations (including ones contributed by a multi-preview
# meta-annotation) or from distinct values of a `@PreviewParameter` provider —
# in every case the discovery layer encodes the distinguishing token as the
# preview id's suffix, which is what we match on here.
# ---------------------------------------------------------------------------

def _row_matches_variant(info: dict, token: str) -> bool:
    """Whether a loaded CLI row belongs to the A/B variant named ``token``.

    The token is matched against the preview id's variant suffix (the part
    after the last underscore — e.g. ``Control`` in
    ``…ButtonPreviewKt.ButtonPreview_Control``), with two looser fallbacks so
    multi-segment suffixes (``…_PARAM_0``) and exact-id configs still resolve:
    a trailing ``_<token>`` match and a whole-id match.
    """
    pid = info.get("previewId", "")
    if _variant_label(pid) == token:
        return True
    if pid == token:
        return True
    return pid.endswith(f"_{token}")


class ABTestConfig:
    """A/B comparison groups loaded from a project's JSON config file.

    Default location ``.github/preview-abtest.json`` (overridable via the
    action's ``ab-config`` input). Schema::

        {
          "groups": [
            {
              "function": "ButtonPreview",
              "module": "app",                       # optional; any module if omitted
              "variants": ["Control", "Treatment"],  # >= 2 variant tokens
              "label": "Button copy"                 # optional heading
            }
          ]
        }

    A discovered preview row matches a group when its ``functionName`` equals
    ``function`` (and ``module`` matches, when the group pins one) and its
    variant suffix is one of ``variants``. Matched variants get promoted to a
    side-by-side horizontal layout in the PR comment and the baseline gallery
    instead of being stacked / collapsed into "Other variants" links.

    Missing / empty / malformed config is treated as "no A/B groups" — the
    feature is strictly additive, so a broken file degrades to the historical
    behaviour rather than failing the run.
    """

    def __init__(self, groups: list[dict]):
        self._groups = groups

    @classmethod
    def load(cls, path: Path | None) -> "ABTestConfig":
        if path is None or not path.exists():
            return cls([])
        try:
            text = path.read_text()
        except OSError:
            return cls([])
        if not text.strip():
            return cls([])
        try:
            raw = json.loads(text)
        except json.JSONDecodeError:
            return cls([])
        if not isinstance(raw, dict):
            return cls([])
        groups: list[dict] = []
        for g in raw.get("groups", []) or []:
            if not isinstance(g, dict):
                continue
            fn = g.get("function")
            variants = g.get("variants")
            # A group needs a target function and at least two variants to
            # compare; anything else is silently dropped.
            if not fn or not isinstance(variants, list) or len(variants) < 2:
                continue
            groups.append({
                "function": fn,
                "module": g.get("module"),
                "variants": [str(v) for v in variants],
                "label": g.get("label"),
            })
        return cls(groups)

    def __bool__(self) -> bool:
        return bool(self._groups)

    def match(self, module: str, function_name: str) -> dict | None:
        """First group matching ``function_name`` (and ``module`` if pinned)."""
        for g in self._groups:
            if g["function"] != function_name:
                continue
            if g["module"] is not None and g["module"] != module:
                continue
            return g
        return None


def _ab_resolve_rows(
    group: dict, module: str, fn: str, rows: dict
) -> list[tuple[str, str, dict]]:
    """Resolve a group's variant tokens to concrete rendered rows, in config order.

    ``rows`` is a ``key -> info`` map (the loaded CLI output or a baseline set).
    Only rows in ``module`` / ``fn`` that produced a PNG are considered. Returns
    ``[(token, key, info), …]`` for the tokens that resolved — order follows
    the config so the side-by-side columns read A, B, C as authored.
    """
    candidates = [
        (key, info)
        for key, info in sorted(rows.items())
        if info.get("module") == module
        and info.get("functionName") == fn
        and info.get("sha256")
    ]
    resolved: list[tuple[str, str, dict]] = []
    for token in group["variants"]:
        for key, info in candidates:
            if _row_matches_variant(info, token):
                resolved.append((token, key, info))
                break
    return resolved


def _ab_groups_in_gallery(
    ab_config: "ABTestConfig", module: str, entries: list[tuple[str, dict]]
) -> tuple[list[dict], set[str]]:
    """Find A/B groups among a module's gallery entries.

    ``entries`` is the ``[(key, info), …]`` list the generate gallery builds
    per module. Returns ``(groups, promoted_keys)`` where each group is
    ``{label, fn, rows:[(token, key, info), …]}`` and ``promoted_keys`` are the
    row keys that should be skipped from the standard per-preview table.
    """
    rows_map = {key: info for key, info in entries}
    groups: list[dict] = []
    promoted: set[str] = set()
    seen: set[str] = set()
    for _key, info in entries:
        fn = info["functionName"]
        if fn in seen:
            continue
        group = ab_config.match(module, fn)
        if group is None:
            continue
        resolved = _ab_resolve_rows(group, module, fn, rows_map)
        if len(resolved) < 2:
            continue
        seen.add(fn)
        for _token, rkey, _rinfo in resolved:
            promoted.add(rkey)
        groups.append({"label": group.get("label"), "fn": fn, "rows": resolved})
    return groups, promoted


def _emit_ab_comparisons(
    lines: list[str],
    ab_groups: list[dict],
    repo: str,
    base_ref: str,
    head_ref: str,
    baseline_renders: Path | None = None,
) -> None:
    """Append the side-by-side A/B section to ``lines`` (in place).

    One table per group: variant tokens are the columns, and the rows are the
    baseline (``Before``) and PR (``After``) renders so the variants sit next
    to each other horizontally for direct comparison. The ``Before`` row is
    omitted entirely when no variant has a baseline (a brand-new A/B group).
    """
    lines.append(f"### A/B Comparisons ({len(ab_groups)} group(s))")
    lines.append("")
    for g in ab_groups:
        rows = g["rows"]
        if g["label"]:
            lines.append(f"**{g['label']}** — `{g['fn']}` ({g['module']})")
        else:
            lines.append(f"**`{g['fn']}`** ({g['module']})")
        lines.append("")
        tokens = [token for token, _k, _i, _c, _b in rows]
        lines.append("| | " + " | ".join(tokens) + " |")
        lines.append("|" + "---|" * (len(tokens) + 1))
        if any(bl is not None for _t, _k, _i, _c, bl in rows):
            before_cells = []
            for token, _key, info, _changed, bl in rows:
                if bl is None:
                    before_cells.append("_new_")
                    continue
                basename = bl.get("renderBasename") or info["renderBasename"]
                url = _base_img_url(repo, base_ref, g["module"], basename, baseline_renders)
                before_cells.append(f'<img src="{url}" width="200" />')
            lines.append("| Before | " + " | ".join(before_cells) + " |")
        after_cells = []
        for _token, _key, info, changed, bl in rows:
            if changed or bl is None:
                # Changed / new variants are staged to the head renders branch
                # by `copy-changed`, so the PR ref has their PNG.
                url = _head_img_url(repo, head_ref, g["module"], info["renderBasename"])
            else:
                # Unchanged companion: `copy-changed` only stages new/changed
                # PNGs, so this render was never pushed to the head ref. Its
                # "After" pixels are byte-identical to the baseline, so point at
                # the baseline ref to avoid a broken-image cell.
                basename = bl.get("renderBasename") or info["renderBasename"]
                url = _base_img_url(repo, base_ref, g["module"], basename, baseline_renders)
            after_cells.append(f'<img src="{url}" width="200" />')
        lines.append("| After | " + " | ".join(after_cells) + " |")
        lines.append("")
        diffed = [
            token for token, _k, _i, changed, bl in rows if changed or bl is None
        ]
        if diffed:
            lines.append("Changed: " + ", ".join(f"`{t}`" for t in diffed) + ".")
            lines.append("")


# Above this many rows the "Format changed" table is collapsed: a default flip
# moves every motion capture in the repo, and the summary line above the table
# already says what a reviewer needs to know about the bulk of them.
_FORMAT_TABLE_COLLAPSE_ROWS = 10


def _emit_format_changes(
    lines: list[str],
    rows: list[tuple[str, dict, dict, dict]],
    repo: str,
    base_ref: str,
    head_ref: str,
    baseline_renders: Path | None,
) -> None:
    """Append the "Format changed" section to ``lines`` (in place).

    One table row per capture whose container changed. A row whose pixels are
    identical links its two files rather than embedding them — the pictures
    are the same picture, which is the point — and a row whose pixels also
    changed embeds both, so a real regression riding along with a migration is
    still seen. Links always go to the canonical file.
    """
    fns = {(cur["module"], cur["functionName"]) for _k, cur, _b, _d in rows}
    lines.append(
        f"### Format changed ({len(rows)} variant(s) across {len(fns)} function(s))"
    )
    lines.append("")
    transitions: dict[str, int] = {}
    for _k, _c, _b, d in rows:
        old, new = d["format"]
        label = f"{_format_label(old)} → {_format_label(new)}"
        transitions[label] = transitions.get(label, 0) + 1
    identical = sum(1 for _k, _c, _b, d in rows if d["pixels"] is False)
    retimed = sum(1 for _k, _c, _b, d in rows if d["timing"])
    summary = ", ".join(f"{t}: {n}" for t, n in sorted(transitions.items()))
    lines.append(
        f"{summary}. Pixels identical in {identical} of {len(rows)}; "
        f"timing differs in {retimed}. The new files replace the old ones on the "
        f"baseline branch when this merges."
    )
    lines.append("")
    collapse = len(rows) > _FORMAT_TABLE_COLLAPSE_ROWS
    if collapse:
        lines.append(f"<details><summary>All {len(rows)} format changes</summary>")
        lines.append("")
    lines.append("| Preview | Format | Pixels | Timing | Before | After |")
    lines.append("|---------|--------|--------|--------|--------|-------|")
    for _key, cur, bl, d in sorted(
        rows, key=lambda r: (r[1]["module"], r[1]["functionName"], r[0])
    ):
        module = cur["module"]
        old, new = d["format"]
        bl_base = bl.get("renderBasename") or cur["renderBasename"]
        cur_base = cur["renderBasename"]
        if d["pixels"] is False:
            pixels = "identical"
            before = f"[{_format_label(old)}]({_render_url(repo, base_ref, module, bl_base)})"
            after = f"[{_format_label(new)}]({_render_url(repo, head_ref, module, cur_base)})"
        else:
            pixels = "**changed**" if d["pixels"] else "not compared"
            b_src = _base_img_url(repo, base_ref, module, bl_base, baseline_renders)
            a_src = _head_img_url(repo, head_ref, module, cur_base)
            before = f'<img src="{b_src}" width="120" />'
            after = f'<img src="{a_src}" width="120" />'
        timing = (d["timing"] or "—").replace("timing changed: ", "")
        qualifier = _qualifier_label(cur)
        name = f"`{cur['functionName']}`" + (f" · {qualifier}" if qualifier else "")
        lines.append(
            f"| {name} ({module}) "
            f"| {_format_label(old)} → {_format_label(new)} | {pixels} | {timing} "
            f"| {before} | {after} |"
        )
    lines.append("")
    if collapse:
        lines.append("</details>")
        lines.append("")


def _parse_scope_modules(args: argparse.Namespace) -> set[str] | None:
    """Parse `--scope-modules` into a set of Gradle module paths, or None.

    None means "full run" — every baseline entry participates in removed
    detection. A set means the render was scoped to those modules only
    (change-scoped PR run), so baseline entries for other modules must be
    treated as unchanged rather than removed: their previews were simply
    never rendered this run. Module paths are normalised without the
    leading `:` to match the `module` field the CLI envelope carries.
    """
    raw = getattr(args, "scope_modules", None)
    if not raw:
        return None
    modules = {m.strip().lstrip(":") for m in raw.split(",") if m.strip()}
    return modules or None


def _baseline_module(key: str, bl_info: dict) -> str:
    """Module of a baseline entry.

    Baselines written before `module` was persisted (and the composable
    baselines generally — see cmd_generate) only encode the module in the
    key, `<module>/<previewId>[#idx]`. Module gradle paths use `:` and never
    contain `/`, so the first segment is always the module.
    """
    mod = bl_info.get("module")
    if mod:
        return mod
    return key.split("/", 1)[0]


# Above this many unchanged functions the comment states a count instead of listing names.
UNCHANGED_LIST_MAX_FUNCTIONS = 30


def _scope_note(scope_modules: set[str]) -> str:
    mods = ", ".join(f"`{m}`" for m in sorted(scope_modules))
    return (
        f"_Change-scoped run: only {len(scope_modules)} module(s) rendered "
        f"({mods}); other modules were unaffected by this PR's changes and "
        f"kept their baselines._"
    )


def _resource_baseline_module(key: str, bl_info: dict) -> str:
    """Module of a resource baseline entry — the resource-path analogue of
    [_baseline_module].

    Resource baseline keys are `<module>::<resourceId>::<renderBasename>`
    (see cmd_generate_resources), so the module is the first `::`-delimited
    segment when the `module` field is absent. Leading `:` is stripped to
    match the normalised scope set from [_parse_scope_modules].
    """
    mod = bl_info.get("module")
    if not mod:
        mod = key.split("::", 1)[0]
    return mod.lstrip(":")


# A run that produces far fewer entries than the baseline is much more likely
# a truncated / partial render (a cancelled or partially-uploaded job, a
# manifest written before the render finished) than a PR that deliberately
# deleted that many previews. Above this fraction of the in-scope baseline we
# refuse to report the missing entries as "Removed" — which is
# indistinguishable, in the comment, from a mass deletion — and surface a loud
# incompleteness warning instead (issue #2949, observed on #2945 as
# "Removed (315 variants)" on a PR that deleted nothing).
PARTIAL_RENDER_REMOVAL_FRACTION = 0.5
# ...but never trip on small baselines, where deleting the one or two entries a
# module owns is a legitimate, unremarkable change that happens to be a large
# fraction of a tiny set.
PARTIAL_RENDER_MIN_BASELINE = 8


def _load_baseline_skew(path: Path | None) -> dict:
    """Read the skew descriptor `select-baseline.py` wrote, tolerating absence.

    Every failure mode of the selector leaves this file unwritten, and callers
    that predate it never pass one at all — both mean "no skew information",
    not an error. Same permissive contract as `_load_baselines`.
    """
    if path is None or not path.exists():
        return {}
    try:
        parsed = json.loads(path.read_text())
    except (OSError, json.JSONDecodeError):
        return {}
    return parsed if isinstance(parsed, dict) else {}


def _baseline_skew_note(skew: dict) -> str | None:
    """The NOTE block for a baseline that trails the commit this PR renders on.

    A baseline lands minutes after the merge that produced it, so a PR that
    renders inside that window is compared against a main state older than its
    own. Whatever those commits changed is then attributed to this PR —
    silently, and indistinguishably from its real diff. Git alone can't say
    whether the gap is harmless (baseline pushes skipped as unchanged) or not
    (baselines still rendering), so state the gap and let the reader discount
    the diff accordingly rather than guessing on their behalf.
    """
    drift = skew.get("drift")
    if not isinstance(drift, int) or drift <= 0:
        return None
    source = str(skew.get("source") or "")[:8]
    target = str(skew.get("target") or "")[:8]
    return (
        "> [!NOTE]\n"
        f"> Compared against the baseline rendered from `{source}`, which is **{drift} "
        f"commit(s) behind** this PR's base (`{target}`) — the newest baseline published "
        f"when this ran. Any preview those commits changed is attributed to this PR "
        f"below. Re-run this check once the baseline for `{target}` has published to see "
        f"only this PR's own changes."
    )


def _suspected_partial_render(removed_count: int, in_scope_total: int) -> bool:
    """True when the removal set is large enough, relative to the in-scope
    baseline, to look like a truncated render rather than real deletions."""
    if in_scope_total < PARTIAL_RENDER_MIN_BASELINE:
        return False
    return removed_count >= PARTIAL_RENDER_REMOVAL_FRACTION * in_scope_total


def _partial_render_warning(
    removed_count: int, in_scope_total: int, kind: str = "preview"
) -> str:
    """The CAUTION block that reframes the Removed section when a run looks
    truncated. Frames the shortfall as a completeness question, not confirmed
    deletions — but the missing entries are still listed (unverified) below it,
    so a genuine large deletion is never permanently hidden."""
    rendered = in_scope_total - removed_count
    return (
        "> [!CAUTION]\n"
        f"> Expected {in_scope_total} in-scope {kind}(s) from the baseline but "
        f"this run produced only {rendered}; {removed_count} are missing. A render "
        f"that emits far fewer entries than the baseline is more likely truncated "
        f"or incomplete than a PR that deliberately deleted {removed_count} "
        f"{kind}(s), so the missing entries are listed below as **unverified** "
        f"rather than reported as confirmed deletions. If this run was truncated, "
        f"re-run the preview render and they'll return; if the render was complete, "
        f"they are genuine deletions."
    )


def cmd_compare(args: argparse.Namespace) -> int:
    cli_json = Path(args.cli_json)
    baselines_path = Path(args.baselines)
    repo = args.repo
    base_ref = args.base_ref
    head_ref = args.head_ref
    baseline_renders = (
        Path(args.baseline_renders) if getattr(args, "baseline_renders", None) else None
    )
    scope_modules = _parse_scope_modules(args)
    figma_refs = _load_figma_refs(getattr(args, "figma_refs", None))
    baseline_skew = _load_baseline_skew(
        Path(args.baseline_skew) if getattr(args, "baseline_skew", None) else None
    )

    current = load_cli_output(cli_json)
    baselines = _load_baselines(baselines_path)
    ab_config = ABTestConfig.load(
        Path(args.ab_config) if getattr(args, "ab_config", None) else None
    )

    # --- A/B comparison groups ---
    # Resolve these up front so their rows can be excluded from the standard
    # new/changed/unchanged buckets (otherwise an A/B variant would be listed
    # twice). A group is only *promoted* to the side-by-side section when at
    # least one of its variants actually changed or is new — an all-unchanged
    # group stays out of the comment so we don't post on no-op PRs (the
    # empty-diff sentinel below still fires).
    ab_groups: list[dict] = []
    ab_keys: set[str] = set()
    if ab_config:
        seen_fns: set[tuple[str, str]] = set()
        for key, info in sorted(current.items()):
            if not info["sha256"]:
                continue
            gk = (info["module"], info["functionName"])
            if gk in seen_fns:
                continue
            group = ab_config.match(info["module"], info["functionName"])
            if group is None:
                continue
            rows = _ab_resolve_rows(group, gk[0], gk[1], current)
            if len(rows) < 2:
                # Need at least two variants present in this run to compare.
                continue
            seen_fns.add(gk)
            resolved = []
            has_change = False
            for token, rkey, rinfo in rows:
                bl = baselines.get(rkey)
                changed = bl is not None and _is_changed(rinfo, bl, baseline_renders)
                if changed or bl is None:
                    has_change = True
                resolved.append((token, rkey, rinfo, changed, bl))
            if not has_change:
                continue
            for token, rkey, rinfo, changed, bl in resolved:
                ab_keys.add(rkey)
            ab_groups.append({
                "label": group.get("label"),
                "module": gk[0],
                "fn": gk[1],
                "rows": resolved,
            })

    new: list[tuple[str, dict]] = []
    changed: list[tuple[str, dict, dict]] = []
    # A container change (`.gif` → `.apng`, …) gets its own section: a format
    # flip moves every motion capture at once, and forty before/after tables
    # of identical pixels would bury the one real regression among them.
    format_changed: list[tuple[str, dict, dict, dict]] = []
    details: dict[str, dict] = {}
    removed: list[tuple[str, dict]] = []
    unchanged: list[tuple[str, dict]] = []

    for key, info in sorted(current.items()):
        if not info["sha256"]:
            continue
        if key in ab_keys:
            continue
        if key not in baselines:
            new.append((key, info))
            continue
        detail = change_detail(info, baselines[key], baseline_renders)
        if detail is None:
            unchanged.append((key, info))
        elif "format" in detail["reasons"]:
            format_changed.append((key, info, baselines[key], detail))
        else:
            details[key] = detail
            changed.append((key, info, baselines[key]))

    in_scope_baseline = 0
    for key, bl_info in sorted(baselines.items()):
        if key in ab_keys:
            continue
        # Change-scoped runs render a subset of modules; a baseline entry
        # for an out-of-scope module is absent from `current` because it was
        # never rendered, not because the preview went away — never report
        # it as removed.
        if scope_modules is not None and _baseline_module(key, bl_info) not in scope_modules:
            continue
        in_scope_baseline += 1
        if key not in current:
            removed.append((key, bl_info))

    # A removal set that's a large fraction of the in-scope baseline is far
    # more likely a truncated render than a real deletion — reporting it as a
    # confirmed "Removed" section would be indistinguishable from a PR that
    # deleted that many previews. When it trips, we don't drop the entries
    # (that would permanently hide a genuine large deletion, which can't be
    # told apart from a truncated render without an explicit completeness
    # signal — issue #2949's item 3); instead we relabel them as *unverified*
    # missing and lead with a loud incompleteness warning.
    partial_render = _suspected_partial_render(len(removed), in_scope_baseline)

    failures = _collect_failures(current)

    # --- generate markdown ---
    marker = "<!-- preview-diff -->"
    lines = [marker, "## Preview Changes", ""]
    if getattr(args, "rerun_checkbox", False):
        lines.extend(["- [ ] Re-run preview diff", ""])

    if not new and not changed and not removed and not failures and not ab_groups \
            and not format_changed and not partial_render:
        lines.append("No visual changes detected.")
        lines.append("")
        if unchanged:
            lines.append(f"_{len(unchanged)} preview(s) unchanged._")
        if scope_modules is not None:
            lines.append("")
            lines.append(_scope_note(scope_modules))
        print("\n".join(lines))
        return 0

    if scope_modules is not None:
        lines.append(_scope_note(scope_modules))
        lines.append("")

    skew_note = _baseline_skew_note(baseline_skew)
    if skew_note:
        lines.append(skew_note)
        lines.append("")

    if partial_render:
        lines.append(_partial_render_warning(len(removed), in_scope_baseline))
        lines.append("")

    if ab_groups:
        _emit_ab_comparisons(lines, ab_groups, repo, base_ref, head_ref, baseline_renders)

    if failures:
        lines.append(
            f"> [!WARNING]"
            f"\n> {len(failures)} preview(s) failed to render in this PR's render run. "
            f"The diff below covers only the previews that produced a PNG."
        )
        lines.append("")

    if changed:
        # Group changed variants by (module, functionName) — a function
        # fans out into (preview variants × captures), so one group can
        # contain many rows even for a single source function.
        groups: dict[tuple[str, str], list[tuple[str, dict, dict]]] = {}
        for key, cur, bl in changed:
            gk = (cur["module"], cur["functionName"])
            groups.setdefault(gk, []).append((key, cur, bl))

        lines.append(f"### Changed ({len(changed)} variant(s) across {len(groups)} function(s))")
        lines.append("")

        for (module, fn), entries in sorted(groups.items()):
            hero_key, hero_cur, hero_bl = entries[0]
            # Before is the BASELINE's file: same name today, but a rename
            # (or a container change) would otherwise point at a file the
            # baseline branch never had.
            before = _base_img_url(
                repo, base_ref, module,
                hero_bl.get("renderBasename") or hero_cur["renderBasename"],
                baseline_renders,
            )
            after = _head_img_url(repo, head_ref, module, hero_cur["renderBasename"])

            lines.append(f"**`{fn}`** ({module})")
            lines.append("")
            # The design reference goes FIRST, when there is one: the catalog's
            # job is to reproduce it, so it reads left-to-right as "what it
            # should look like → what it looked like → what it looks like now".
            figma = _figma_cell(repo, head_ref, figma_refs.get(hero_cur["previewId"]))
            if figma:
                lines.append("| Figma | Before | After |")
                lines.append("|-------|--------|-------|")
                lines.append(
                    f"| {figma} "
                    f"| <img src=\"{before}\" width=\"200\" /> "
                    f"| <img src=\"{after}\" width=\"200\" /> |"
                )
            else:
                lines.append("| Before | After |")
                lines.append("|--------|-------|")
                lines.append(
                    f"| <img src=\"{before}\" width=\"200\" /> "
                    f"| <img src=\"{after}\" width=\"200\" /> |"
                )

            # Link remaining variants
            if len(entries) > 1:
                variant_links = []
                for _okey, ocur, _obl in entries[1:]:
                    label = _entry_label(ocur)
                    link = _render_url(repo, head_ref, module, ocur["renderBasename"])
                    variant_links.append(f"[{label}]({link})")
                lines.append("")
                lines.append(f"Other variants: {', '.join(variant_links)}")
            # Timing is invisible in a still thumbnail, and a timing-only
            # change has nothing else to show — so say it in words.
            timing_notes = [
                (ecur, details[ekey]["timing"])
                for ekey, ecur, _ebl in entries
                if details.get(ekey, {}).get("timing")
            ]
            if timing_notes:
                lines.append("")
                for ecur, note in timing_notes:
                    qualifier = _qualifier_label(ecur)
                    lines.append(f"- {qualifier}: {note}" if qualifier else f"- {note}")
            lines.append("")

    if format_changed:
        _emit_format_changes(
            lines, format_changed, repo, base_ref, head_ref, baseline_renders
        )

    if new:
        # Group new previews similarly.
        groups_new: dict[tuple[str, str], list[tuple[str, dict]]] = {}
        for key, info in new:
            gk = (info["module"], info["functionName"])
            groups_new.setdefault(gk, []).append((key, info))

        lines.append(f"### New ({len(new)} variant(s) across {len(groups_new)} function(s))")
        lines.append("")

        for (module, fn), entries in sorted(groups_new.items()):
            hero_key, hero_info = entries[0]
            after = _head_img_url(repo, head_ref, module, hero_info["renderBasename"])

            figma = _figma_cell(repo, head_ref, figma_refs.get(hero_info["previewId"]))
            if figma:
                lines.append(f"**`{fn}`** ({module})")
                lines.append("")
                lines.append("| Figma | New |")
                lines.append("|-------|-----|")
                lines.append(f"| {figma} | <img src=\"{after}\" width=\"200\" /> |")
                lines.append("")
            else:
                lines.append(
                    f"**`{fn}`** ({module}) "
                    f"<img src=\"{after}\" width=\"200\" />"
                )

            if len(entries) > 1:
                variant_links = []
                for _okey, oinfo in entries[1:]:
                    label = _entry_label(oinfo)
                    link = _render_url(repo, head_ref, module, oinfo["renderBasename"])
                    variant_links.append(f"[{label}]({link})")
                lines.append(f"Variants: {', '.join(variant_links)}")
            lines.append("")

    if removed:
        fn_set = {bl_info.get("functionName", "?") for _, bl_info in removed}
        if partial_render:
            # Relabelled by the caution above — visible, but not asserted as
            # deletions, so a reviewer can still see exactly what went missing.
            lines.append(
                f"<details><summary>Missing this run ({len(removed)} variant(s), "
                f"{len(fn_set)} function(s)) — unverified, see caution above</summary>"
            )
            lines.append("")
            for fn in sorted(fn_set):
                lines.append(f"- `{fn}`")
            lines.append("")
            lines.append("</details>")
        else:
            lines.append(f"### Removed ({len(removed)} variant(s))")
            lines.append("")
            for fn in sorted(fn_set):
                lines.append(f"- ~`{fn}`~")
            lines.append("")

    if failures:
        # Group by (module, functionName) so multi-capture failures land
        # under one heading — mirrors how Changed/New collapse fan-outs.
        fail_groups: dict[tuple[str, str], list[tuple[str, dict]]] = {}
        for key, info in failures:
            gk = (info.get("module", "?"), info.get("functionName", "?"))
            fail_groups.setdefault(gk, []).append((key, info))
        lines.append(
            f"### Render Failures ({len(failures)} variant(s) across {len(fail_groups)} function(s))"
        )
        lines.append("")
        lines.append(
            "The render task completed but produced no PNG for these previews. "
            "Common causes: Robolectric sandbox crash, `composePreviewRender` "
            "NO-SOURCE, or a runtime exception inside the composable. Check the "
            "`composePreviewRender-reports` artifact attached to this run."
        )
        lines.append("")
        for (module, fn), entries in sorted(fail_groups.items()):
            sources = sorted({info.get("sourceFile") or "" for _, info in entries})
            sources = [s for s in sources if s]
            source_hint = f" — `{sources[0]}`" if sources else ""
            lines.append(f"- **`{fn}`** ({module}){source_hint}")
            for key, info in entries:
                label = info.get("captureLabel") or _entry_label(info)
                lines.append(f"  - `{key}` · {label}")
        lines.append("")

    if unchanged:
        fn_set = {info["functionName"] for _, info in unchanged}
        summary = f"Unchanged ({len(fn_set)} function(s), {len(unchanged)} variant(s))"
        if len(fn_set) <= UNCHANGED_LIST_MAX_FUNCTIONS:
            lines.append(f"<details><summary>{summary}</summary>")
            lines.append("")
            for fn in sorted(fn_set):
                lines.append(f"- `{fn}`")
            lines.append("")
            lines.append("</details>")
        else:
            # A big catalog's full list is most of the comment (~25 KB for ~800 previews on every
            # PR) and nobody reads it; the count says the same thing.
            lines.append(f"_{summary}._")

    # Only when a cell actually landed: a manifest can cover previews none of
    # which changed in this PR, and a footnote about a column nobody can see is
    # noise on every comment the repo posts.
    if figma_refs and any("/figma/" in line for line in lines):
        lines.append("")
        lines.append(
            "_Figma column: the mapped node from this repo's committed design cache "
            "(`design-map.json` + the imported pages), as of this PR's merge base — "
            "not a live read of the design file. Click it to open the node._"
        )

    print("\n".join(lines))
    return 0


def _diff_fraction(prior_png: Path | None, current_png: Path) -> float | None:
    """The fraction (0..1) of ``current_png``'s pixels that differ from ``prior_png``'s, or None
    when it cannot be measured (no prior on disk, no Pillow, an undecodable file).

    A size change counts as wholly changed. A cheap exact count rather than pixelmatch: it only
    ranks the changes [cmd_copy_changed] already decided are real, so anti-aliasing noise does not
    matter here. Animated renders are measured on their first frame.
    """
    if prior_png is None or not prior_png.is_file() or not current_png.is_file():
        return None
    try:
        from PIL import Image, ImageChops
    except ImportError:
        return None
    try:
        with Image.open(prior_png) as prior, Image.open(current_png) as current:
            if prior.size != current.size:
                return 1.0
            total = current.width * current.height
            if total == 0:
                return None
            delta = ImageChops.difference(prior.convert("RGBA"), current.convert("RGBA"))
            # Any channel differing marks the pixel: the max over the bands, then non-zero.
            bands = delta.split()
            mask = bands[0]
            for band in bands[1:]:
                mask = ImageChops.lighter(mask, band)
            changed = total - mask.histogram()[0]
            return round(changed / total, 6)
    except Exception:
        return None


def _max_diff(a: float | None, b: float | None) -> float | None:
    if a is None:
        return b
    if b is None:
        return a
    return max(a, b)


# ---------------------------------------------------------------------------
# copy-changed mode
# ---------------------------------------------------------------------------

def cmd_copy_changed(args: argparse.Namespace) -> int:
    """Copy new/changed PNGs to an output directory for the PR renders branch."""
    cli_json = Path(args.cli_json)
    baselines_path = Path(args.baselines)
    out_dir = Path(args.output_dir)
    baseline_renders = (
        Path(args.baseline_renders) if getattr(args, "baseline_renders", None) else None
    )

    current = load_cli_output(cli_json)
    baselines = _load_baselines(baselines_path)

    copied = 0
    changed_ids: list[dict] = []
    seen_ids: set[tuple[str, str]] = set()
    for key, info in current.items():
        if not info["sha256"]:
            continue
        if not info["pngPath"]:
            continue
        png = Path(info["pngPath"])
        if not png.exists():
            continue
        is_new = key not in baselines
        is_changed = not is_new and _is_changed(info, baselines[key], baseline_renders)
        if is_new or is_changed:
            # Use the renderer's on-disk basename so multi-capture previews
            # don't collide — matches the generate path.
            dest = out_dir / "renders" / info["module"] / info["renderBasename"]
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(png, dest)
            # The comment embeds the `image/png`-served twin of an `.apng`.
            _write_display_copy(dest)
            copied += 1
            # Deduped on (module, previewId): a preview's captures fan out into
            # several rows, and they all picture the same design node. `diff` is
            # how much of the render changed (the largest over its captures), so
            # a capped design-guidelines check can ask about the biggest changes
            # first; a new preview counts as wholly changed.
            ident = (info["module"], info["previewId"])
            prior = (
                baseline_renders / info["module"] / baselines[key]["renderBasename"]
                if baseline_renders is not None
                and not is_new
                and baselines[key].get("renderBasename")
                else None
            )
            diff = 1.0 if is_new else _diff_fraction(prior, png)
            if ident not in seen_ids:
                seen_ids.add(ident)
                changed_ids.append(
                    {
                        "previewId": info["previewId"],
                        "module": info["module"],
                        "new": is_new,
                        "diff": diff,
                    }
                )
            else:
                for entry in changed_ids:
                    if (entry["module"], entry["previewId"]) == ident:
                        entry["diff"] = _max_diff(entry.get("diff"), diff)

    if getattr(args, "changed_ids", None):
        Path(args.changed_ids).write_text(json.dumps(changed_ids, indent=2) + "\n")

    print(f"Copied {copied} changed/new preview(s) to {out_dir}", file=sys.stderr)
    return 0


# ---------------------------------------------------------------------------
# generate-resources mode
#
# Sibling of `generate`. Reads `compose-preview show-resources --json` output
# and copies each rendered PNG / GIF into
# `<output_dir>/renders/<module>/resources/<...>` so they land in
# `compose-preview/resources/main` alongside the existing composable baselines.
# Writes `resource-baselines.json` and appends a section to the README.
#
# Mirrors the composable side's `cmd_generate` shape — a single CLI envelope
# is the source of truth, no second filesystem walk. Modules without
# `resources.json` are absent from the envelope (the CLI filters them out
# via `isAndroidModule`), so workspaces that never opted into the resource
# pipeline produce an empty `resources` list and short-circuit cleanly.
# ---------------------------------------------------------------------------

def _resource_render_dest(render_output: str) -> str:
    """`renders/resources/drawable/foo.png` → `resources/drawable/foo.png`.

    The leading `renders/` segment is stripped so the destination tree is
    `<output>/renders/<module>/resources/...`, consistent with how the
    composable path lays out `<output>/renders/<module>/<basename>`.
    """
    if render_output.startswith("renders/"):
        return render_output[len("renders/"):]
    return render_output


def load_resource_results(cli_json_path: Path) -> dict[str, dict]:
    """Parse `compose-preview show-resources --json` output into a flat key→entry map.

    Key shape: `<module>::<resourceId>::<renderOutput>` — same convention the
    earlier filesystem-walk variant used, so existing
    `resource-baselines.json` files on `compose-preview/resources/main` keep
    matching. Module identifiers in the envelope are gradle paths
    (`samples:android`); we translate `:` → `/` so the rendered tree under
    `renders/<module>/...` keeps its filesystem-friendly layout.

    Treats missing / empty / malformed input as no entries (same shape as
    `_load_baselines`). The `compose-preview show-resources` step always
    writes the envelope, so an empty file means the CLI failed before
    serialising — downstream steps then short-circuit gracefully rather than
    crash.
    """
    if not cli_json_path.exists():
        return {}
    try:
        text = cli_json_path.read_text()
    except OSError:
        return {}
    if not text.strip():
        return {}
    try:
        raw = json.loads(text)
    except json.JSONDecodeError:
        return {}
    if not isinstance(raw, dict):
        return {}

    out: dict[str, dict] = {}
    for resource in raw.get("resources", []) or []:
        gradle_path = resource.get("module") or ""
        # `:samples:android` → `samples:android` (CLI strips leading `:` already,
        # belt-and-braces) → `samples/android`, matching how composables layer
        # their renders under `renders/<module>/...`.
        module = gradle_path.lstrip(":").replace(":", "/")
        resource_id = resource.get("id")
        resource_type = resource.get("type", "")
        if not resource_id:
            continue
        for capture in resource.get("captures", []) or []:
            render_output = capture.get("renderOutput") or ""
            if not render_output:
                continue
            png_path = capture.get("pngPath")
            sha = capture.get("sha256")
            variant = capture.get("variant") or {}
            key = f"{module}::{resource_id}::{render_output}"
            out[key] = {
                "module": module,
                "resourceId": resource_id,
                "resourceType": resource_type,
                "renderOutput": render_output,
                "destRelative": _resource_render_dest(render_output),
                "pngPath": Path(png_path) if png_path else None,
                "sha256": sha,
                "qualifiers": variant.get("qualifiers"),
                "shape": variant.get("shape"),
                "shapeSheet": variant.get("shapeSheet") is True,
            }
    return out


def cmd_generate_resources(args: argparse.Namespace) -> int:
    cli_json = Path(args.cli_json)
    out_dir = Path(args.output_dir)
    prior_baselines_path = (
        Path(args.prior_baselines) if getattr(args, "prior_baselines", None) else None
    )
    prior_renders = (
        Path(args.prior_renders) if getattr(args, "prior_renders", None) else None
    )

    entries = load_resource_results(cli_json)
    if not entries:
        # Not an error — modules without resources.json are common.
        print("No Android resource manifests found; skipping resource baselines.",
              file=sys.stderr)
        return 0

    # Carry-over flow mirrors `cmd_generate` for composables: when a resource
    # render flakes (empty sha), keep the prior baseline entry + PNG so the
    # branch keeps a usable gallery row instead of dropping the resource
    # entirely.
    prior_baselines = (
        _load_baselines(prior_baselines_path) if prior_baselines_path else {}
    )
    failures = _collect_failures(entries)
    carried_over: dict[str, dict] = {}
    for key, _info in failures:
        prior = prior_baselines.get(key)
        if isinstance(prior, dict) and prior.get("sha256") and prior.get("renderBasename"):
            carried_over[key] = prior

    out_dir.mkdir(parents=True, exist_ok=True)
    resource_baselines: dict[str, dict] = {}
    by_module: dict[str, list[tuple[str, dict]]] = {}
    for key, info in entries.items():
        if not info["sha256"]:
            continue
        dest = out_dir / "renders" / info["module"] / info["destRelative"]
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(info["pngPath"], dest)
        resource_baselines[key] = {
            "sha256": info["sha256"],
            "module": info["module"],
            "resourceId": info["resourceId"],
            "resourceType": info["resourceType"],
            "renderBasename": info["destRelative"],
            "qualifiers": info["qualifiers"],
            "shape": info["shape"],
        }
        by_module.setdefault(info["module"], []).append((key, info))

    # Carry forward the prior entry + PNG for resources that failed to render
    # in this run. Same shape as `_load_baselines` returns for resources.
    for key, prior in carried_over.items():
        resource_baselines.setdefault(key, prior)
        if prior_renders is not None:
            module = entries[key]["module"]
            basename = prior["renderBasename"]
            src = prior_renders / module / basename
            if src.exists():
                dest = out_dir / "renders" / module / basename
                dest.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dest)

    if not resource_baselines and not failures:
        print("Resource manifests existed but no rendered PNGs were on disk; "
              "skipping resource baselines.",
              file=sys.stderr)
        return 0

    (out_dir / "resource-baselines.json").write_text(
        json.dumps(resource_baselines, indent=2, sort_keys=True) + "\n")

    # Append the resource gallery to the README. The composable `cmd_generate`
    # has already written the file; we add a sibling section. When run on its
    # own (no prior README), seed the file so the section header has a parent.
    readme = out_dir / "README.md"
    existing = readme.read_text() if readme.exists() else "# Preview Baselines\n"
    body_lines: list[str] = []
    if not existing.rstrip().endswith(""):
        body_lines.append("")
    body_lines += [
        "",
        "## Android XML Resource Previews",
        "",
        "Rendered from `:<module>:composePreviewRenderAndroidResources`. One row per "
        "(resource × qualifier × shape) capture. See "
        "[`references/resource-previews.md`](https://github.com/yschimke/skills/blob/main/skills/compose-preview/references/resource-previews.md) "
        "for the rendering catalogue.",
        "",
    ]
    if failures:
        retained = sum(1 for key, _ in failures if key in carried_over)
        dropped = len(failures) - retained
        warning_bits = []
        if retained:
            warning_bits.append(f"{retained} retained from the prior baseline")
        if dropped:
            warning_bits.append(f"{dropped} with no prior baseline to retain")
        body_lines.append(
            f"> [!WARNING]"
            f"\n> {len(failures)} resource capture(s) failed to render in the latest update"
            f" ({'; '.join(warning_bits)}). See **Resource Render Failures** below."
        )
        body_lines.append("")
        body_lines.append("### Resource Render Failures")
        body_lines.append("")
        body_lines.append(
            "The render task completed but no PNG was produced for these resource "
            "captures. Entries with a prior baseline keep their previous image; the "
            "rest are absent from the gallery until a successful render lands."
        )
        body_lines.append("")
        body_lines.append("| Resource | Module | Type | Qualifiers | Shape | Baseline |")
        body_lines.append("|---|---|---|---|---|---|")
        for key, info in failures:
            qualifiers = info.get("qualifiers") or "—"
            shape = info.get("shape") or "—"
            state = "retained" if key in carried_over else "none"
            body_lines.append(
                f"| `{info.get('resourceId', '?')}` | {info.get('module', '?')} | "
                f"{info.get('resourceType', '')} | `{qualifiers}` | {shape} | {state} |"
            )
        body_lines.append("")
    for module in sorted(by_module):
        module_entries = sorted(by_module[module], key=lambda kv: kv[0])
        body_lines.append(f"### {module}")
        body_lines.append("")
        body_lines.append("| Resource | Type | Qualifiers | Shape | Image |")
        body_lines.append("|---|---|---|---|---|")
        for _, info in module_entries:
            qualifiers = info["qualifiers"] or "—"
            shape = info["shape"] or "—"
            img_path = f"renders/{info['module']}/{info['destRelative']}"
            body_lines.append(
                f"| `{info['resourceId']}` | {info['resourceType']} | "
                f"`{qualifiers}` | {shape} | <img src=\"{img_path}\" height=\"96\" /> |"
            )
        body_lines.append("")
    readme.write_text(existing.rstrip() + "\n" + "\n".join(body_lines).lstrip("\n") + "\n")
    return 0


# ---------------------------------------------------------------------------
# copy-changed-resources mode
# ---------------------------------------------------------------------------

def cmd_copy_changed_resources(args: argparse.Namespace) -> int:
    """Sibling of [cmd_copy_changed]. Reads
    `compose-preview show-resources --json` output, compares the rendered
    PNGs / GIFs against `resource-baselines.json`, and copies new or changed
    ones into `<output>/renders/<module>/resources/<...>`.

    Output layout matches [cmd_generate_resources] so the push to
    `compose-preview/resources/pr` lands these PNGs at paths the comment
    markdown can `_resource_url` to. Empty CLI envelope (no Android modules)
    is a silent no-op — same behaviour as `cmd_generate_resources`.

    When ``--baseline-renders`` points at the extracted
    `compose-preview/resources/main/renders/` tree, sha-mismatched pairs run
    through the same pixelmatch-based perceptual filter as the composable
    side (issue #190 / PR #270). Adaptive icons are particularly susceptible
    to sub-pixel jitter from the AA mask + ``PorterDuff.SRC_IN`` composite,
    so skipping the filter for resources made every adaptive-icon capture a
    likely false positive. Falls back to strict-bytes when the flag isn't
    passed (e.g. first-ever PR before `compose-preview/resources/main` exists).
    """
    cli_json = Path(args.cli_json)
    baselines_path = Path(args.baselines)
    out_dir = Path(args.output_dir)
    baseline_renders = (
        Path(args.baseline_renders) if getattr(args, "baseline_renders", None) else None
    )

    entries = load_resource_results(cli_json)
    if not entries:
        return 0
    baselines = _load_baselines(baselines_path)

    copied = 0
    for key, info in entries.items():
        if not info["sha256"]:
            continue
        is_new = key not in baselines
        is_changed = not is_new and _is_changed(
            info, baselines[key], baseline_renders, size_aware=True
        )
        if not (is_new or is_changed):
            continue
        dest = out_dir / "renders" / info["module"] / info["destRelative"]
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(info["pngPath"], dest)
        copied += 1

    print(f"Copied {copied} changed/new resource preview(s) to {out_dir}", file=sys.stderr)
    return 0


# ---------------------------------------------------------------------------
# compare-resources mode
# ---------------------------------------------------------------------------

def _resource_url(repo: str, ref: str, module: str, basename: str) -> str:
    """Same shape as [_render_url] but the resource basenames carry their own
    `resources/<type>/...` prefix, so the URL encodes
    `renders/<module>/resources/...`."""
    return (
        f"https://raw.githubusercontent.com/{repo}/{ref}"
        f"/renders/{module}/{basename}"
    )


def _resource_label(info: dict) -> str:
    """Human-readable label for one resource capture: `xhdpi`, `night-xhdpi`,
    `xhdpi · CIRCLE`, or `default` when no qualifiers / shape are set. Mirrors
    [_entry_label]'s role for composables."""
    parts: list[str] = []
    qualifiers = info.get("qualifiers")
    shape = info.get("shape")
    if qualifiers:
        parts.append(qualifiers)
    if shape:
        parts.append(shape)
    if info.get("shapeSheet"):
        parts.append("launcher shapes")
    return " · ".join(parts) if parts else "default"


def _split_shape_sheets(entries: list[tuple]) -> tuple[list[tuple], list[tuple]]:
    """Split one resource's `(key, info, …)` entries into launcher shape sheets
    and the rest. A sheet is six icons across, unreadable at the 200px the other
    captures get, and it is the one that shows artwork being cut off, so the
    comment gives it a wide image instead of a link."""
    sheets = [e for e in entries if e[1].get("shapeSheet")]
    return sheets, [e for e in entries if not e[1].get("shapeSheet")]


def cmd_compare_resources(args: argparse.Namespace) -> int:
    """Sibling of [cmd_compare] that emits a "Resource changes" markdown
    section against `resource-baselines.json`. No leading marker — the
    composable comment owns the marker, and this output is concatenated by
    `preview-comment/action.yml` after [cmd_compare]'s body. Emits an empty
    string when no resource manifests exist or no diff is detected, so the
    action can append unconditionally without polluting the comment.

    Uses the same `_is_changed` perceptual filter as the composable side
    when `--baseline-renders` is provided — adaptive icons composite
    foreground+background through an AA mask with `PorterDuff.SRC_IN`,
    which produces sha-different-but-perceptually-identical PNGs across
    Robolectric runs, so a strict-bytes compare flagged every adaptive icon
    on every PR (issue #190 redux for resources).
    """
    cli_json = Path(args.cli_json)
    baselines_path = Path(args.baselines)
    repo = args.repo
    base_ref = args.base_ref
    head_ref = args.head_ref
    baseline_renders = (
        Path(args.baseline_renders) if getattr(args, "baseline_renders", None) else None
    )
    scope_modules = _parse_scope_modules(args)

    current = load_resource_results(cli_json)
    baselines = _load_baselines(baselines_path)

    new: list[tuple[str, dict]] = []
    changed: list[tuple[str, dict, dict]] = []
    removed: list[tuple[str, dict]] = []
    unchanged: list[tuple[str, dict]] = []

    for key, info in sorted(current.items()):
        if not info["sha256"]:
            continue
        if key not in baselines:
            new.append((key, info))
        elif _is_changed(info, baselines[key], baseline_renders, size_aware=True):
            changed.append((key, info, baselines[key]))
        else:
            unchanged.append((key, info))
    in_scope_baseline = 0
    for key, bl_info in sorted(baselines.items()):
        # Change-scoped runs render a subset of modules; a baseline entry for
        # an out-of-scope module is absent from `current` because it was never
        # rendered, not because the resource went away. This guard was missing
        # entirely on the resource path — every out-of-scope resource baseline
        # was reported as removed on any change-scoped run (issue #2949).
        if scope_modules is not None and _resource_baseline_module(key, bl_info) not in scope_modules:
            continue
        in_scope_baseline += 1
        if key not in current:
            removed.append((key, bl_info))

    # Same partial-render guard as the composable path: a removal set that's a
    # large fraction of the in-scope baseline is far more likely a truncated
    # render than a real deletion. The missing entries are relabelled unverified
    # (not dropped) and led with a loud warning, never reported as confirmed.
    partial_render = _suspected_partial_render(len(removed), in_scope_baseline)

    failures = _collect_failures(current)

    marker = "<!-- preview-diff-resources -->"
    if not (new or changed or removed or failures or partial_render):
        # Empty stdout when nothing diffed and nothing failed — the action
        # treats no output as "skip the resource comment entirely" rather
        # than posting a "no changes" sticky comment that would clutter PRs
        # that don't touch resources.
        return 0

    lines: list[str] = [marker, "## Resource Changes", ""]

    if partial_render:
        lines.append(
            _partial_render_warning(len(removed), in_scope_baseline, kind="resource capture")
        )
        lines.append("")

    if failures:
        lines.append(
            f"> [!WARNING]"
            f"\n> {len(failures)} resource capture(s) failed to render in this PR's run. "
            f"The diff below covers only the captures that produced a PNG."
        )
        lines.append("")

    if changed:
        # Group by (module, resourceId) so all captures of the same resource
        # land under one heading — adaptive icons fan out to 4 shape masks
        # per icon and the per-capture rows would otherwise drown the diff.
        groups: dict[tuple[str, str], list[tuple[str, dict, dict]]] = {}
        for key, cur, bl in changed:
            groups.setdefault((cur["module"], cur["resourceId"]), []).append((key, cur, bl))
        lines.append(
            f"### Changed ({len(changed)} variant(s) across {len(groups)} resource(s))"
        )
        lines.append("")
        for (module, resource_id), entries in sorted(groups.items()):
            sheets, entries = _split_shape_sheets(entries)
            resource_type = (sheets + entries)[0][1]["resourceType"]
            lines.append(f"**`{resource_id}`** ({module}, {resource_type})")
            lines.append("")
            if entries:
                hero_cur = entries[0][1]
                before = _resource_url(repo, base_ref, module, hero_cur["destRelative"])
                after = _resource_url(repo, head_ref, module, hero_cur["destRelative"])
                lines.append("| Before | After |")
                lines.append("|--------|-------|")
                lines.append(
                    f"| <img src=\"{before}\" width=\"200\" /> "
                    f"| <img src=\"{after}\" width=\"200\" /> |"
                )
            if len(entries) > 1:
                variant_links = []
                for _okey, ocur, _obl in entries[1:]:
                    label = _resource_label(ocur)
                    link = _resource_url(repo, head_ref, module, ocur["destRelative"])
                    variant_links.append(f"[{label}]({link})")
                lines.append("")
                lines.append(f"Other variants: {', '.join(variant_links)}")
            for _skey, scur, _sbl in sheets:
                before = _resource_url(repo, base_ref, module, scur["destRelative"])
                after = _resource_url(repo, head_ref, module, scur["destRelative"])
                lines.append("")
                lines.append(
                    f"{_resource_label(scur)} (red is cut off), [before]({before}) and after:"
                )
                lines.append("")
                lines.append(f"<img src=\"{after}\" width=\"800\" />")
            lines.append("")

    if new:
        groups_new: dict[tuple[str, str], list[tuple[str, dict]]] = {}
        for key, info in new:
            groups_new.setdefault((info["module"], info["resourceId"]), []).append((key, info))
        lines.append(
            f"### New ({len(new)} variant(s) across {len(groups_new)} resource(s))"
        )
        lines.append("")
        for (module, resource_id), entries in sorted(groups_new.items()):
            sheets, entries = _split_shape_sheets(entries)
            heading = f"**`{resource_id}`** ({module}, {(sheets + entries)[0][1]['resourceType']})"
            if entries:
                after = _resource_url(repo, head_ref, module, entries[0][1]["destRelative"])
                heading += f" <img src=\"{after}\" width=\"200\" />"
            lines.append(heading)
            if len(entries) > 1:
                variant_links = []
                for _okey, oinfo in entries[1:]:
                    label = _resource_label(oinfo)
                    link = _resource_url(repo, head_ref, module, oinfo["destRelative"])
                    variant_links.append(f"[{label}]({link})")
                lines.append(f"Variants: {', '.join(variant_links)}")
            for _skey, sinfo in sheets:
                after = _resource_url(repo, head_ref, module, sinfo["destRelative"])
                lines.append("")
                lines.append(f"{_resource_label(sinfo)} (red is cut off):")
                lines.append("")
                lines.append(f"<img src=\"{after}\" width=\"800\" />")
            lines.append("")

    if removed:
        # Group by (module, resourceId) — a resource being deleted typically
        # removes all its captures at once, surfacing them as N rows would be
        # noise.
        rm_resources = sorted({(bl_info.get("module", "?"), bl_info.get("resourceId", "?"))
                               for _, bl_info in removed})
        if partial_render:
            # Relabelled by the caution above — visible, but not asserted as
            # deletions, so a reviewer can still see exactly what went missing.
            lines.append(
                f"<details><summary>Missing this run ({len(removed)} variant(s) "
                f"across {len(rm_resources)} resource(s)) — unverified, see caution "
                f"above</summary>"
            )
            lines.append("")
            for module, resource_id in rm_resources:
                lines.append(f"- `{resource_id}` ({module})")
            lines.append("")
            lines.append("</details>")
        else:
            lines.append(f"### Removed ({len(removed)} variant(s) across {len(rm_resources)} resource(s))")
            lines.append("")
            for module, resource_id in rm_resources:
                lines.append(f"- ~`{resource_id}`~ ({module})")
            lines.append("")

    if failures:
        # Group by (module, resourceId) so multi-capture failures collapse
        # under one heading — same shape as Changed/New above.
        fail_groups: dict[tuple[str, str], list[tuple[str, dict]]] = {}
        for key, info in failures:
            gk = (info.get("module", "?"), info.get("resourceId", "?"))
            fail_groups.setdefault(gk, []).append((key, info))
        lines.append(
            f"### Render Failures ({len(failures)} variant(s) across {len(fail_groups)} resource(s))"
        )
        lines.append("")
        lines.append(
            "The render task completed but produced no PNG for these resource "
            "captures. Check the `composePreviewRenderAndroidResources-reports` "
            "artifact attached to this run."
        )
        lines.append("")
        for (module, resource_id), entries in sorted(fail_groups.items()):
            kind = entries[0][1].get("resourceType", "")
            lines.append(f"- **`{resource_id}`** ({module}, {kind})")
            for _key, info in entries:
                label = _resource_label(info)
                lines.append(f"  - {label}")
        lines.append("")

    print("\n".join(lines))
    return 0


# ---------------------------------------------------------------------------
# stage-handoff mode
# ---------------------------------------------------------------------------

def _rewritten_png_path(prefix: str, module: str, basename: str) -> str:
    """Workspace-relative path a staged current render lands at.

    Deliberately relative: the publish job restores the handoff into its own
    `$GITHUB_WORKSPACE` — a different runner with a different absolute root —
    and every action step runs with the workspace as cwd, so a relative path
    is the only form that survives the trip. Module stays verbatim: a gradle
    path like `samples:android` is one directory segment here, matching how
    `generate` and `copy-changed` already lay out `renders/<module>/`.
    """
    return f"{prefix}/{module}/{basename}"


def cmd_stage_handoff(args: argparse.Namespace) -> int:
    """Stage the current renders a later publish job needs, and rebase the envelope.

    The fork-safe split renders in an unprivileged job and pushes / comments
    from a trusted one, so everything the publish half reads off disk has to
    travel between them as an artifact. `_pr_renders` and `_baselines` are
    already self-contained copies; `_previews.json` is not — it carries
    *absolute* `pngPath` values (see `docs/daemon/PROTOCOL.md`) pointing into
    the render job's Gradle build directories, which do not exist on the
    publish runner.

    So: copy the current PNGs the publish half still reads, and rewrite every
    `pngPath` to its workspace-relative staged location.

    Only rows that have a baseline entry with a *different* sha — or any GIF
    with a baseline entry, whose sha covers only its bookend frames (see
    `_bookend_match_detail`) — are copied, because those are the only ones
    whose bytes get read again. `compare`
    reaches for a current PNG solely through `_is_changed`, and every call site
    guards on the key being present in the baselines, so a **new** preview is
    never opened — its pixels already travel in `_pr_renders`, and staging them
    a second time would double the artifact on the very run (no baseline branch
    yet) where every preview is new. An **unchanged** non-GIF row is never
    opened either, since `_is_changed` fast-paths on a sha match before
    touching disk.

    Both still get their path rewritten: one uniform resolution rule beats a
    mix of staged-relative and stale-absolute paths, and the rewritten path
    simply points at a file nothing opens.
    """
    cli_json = Path(args.cli_json)
    out_dir = Path(args.output_dir)
    prefix = args.path_prefix.rstrip("/")
    rewrite_json = Path(args.rewrite_json)

    baselines: dict[str, dict] = {}
    if getattr(args, "baselines", None):
        baselines = _load_baselines(Path(args.baselines))

    raw_bytes = cli_json.read_bytes()
    if raw_bytes.startswith(b"\xef\xbb\xbf"):
        raw_bytes = raw_bytes[3:]
    raw = json.loads(raw_bytes.decode("utf-8"))
    entries = raw["previews"] if isinstance(raw, dict) and "previews" in raw else raw

    staged = 0
    rewritten = 0

    def handle(row: dict, key: str, module: str, preview_id: str) -> None:
        nonlocal staged, rewritten
        png_path = row.get("pngPath") or ""
        if not png_path:
            return
        basename = _render_basename(png_path, preview_id)
        sha = row.get("sha256") or ""
        bl = baselines.get(key)
        # A GIF's sha256 covers only its bookend frames, so `compare` opens a
        # matching-hash GIF too (`_bookend_match_detail`) and needs its bytes.
        if sha and bl is not None and (bl.get("sha256") != sha or _bookend_hashed(basename)):
            src = Path(png_path)
            if src.exists():
                dest = out_dir / module / basename
                dest.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dest)
                staged += 1
        row["pngPath"] = _rewritten_png_path(prefix, module, basename)
        rewritten += 1

    for entry in entries:
        module = entry["module"]
        preview_id = entry["id"]
        captures = entry.get("captures") or []
        if not captures:
            handle(entry, f"{module}/{preview_id}", module, preview_id)
            continue
        for idx, capture in enumerate(captures):
            key = f"{module}/{preview_id}" if idx == 0 else f"{module}/{preview_id}#{idx}"
            handle(capture, key, module, preview_id)

    rewrite_json.parent.mkdir(parents=True, exist_ok=True)
    rewrite_json.write_text(json.dumps(raw))
    print(
        f"Staged {staged} current render(s) and rebased {rewritten} pngPath(s) "
        f"onto {prefix}/",
        file=sys.stderr,
    )
    return 0


def cmd_stage_handoff_resources(args: argparse.Namespace) -> int:
    """`stage-handoff` for the Android-resource envelope.

    Resource captures carry absolute `pngPath` values just like composables,
    and `compare-resources` runs them through the same `_is_changed`
    perceptual filter (with `size_aware=True`), so they need the same
    treatment or a fork PR's resource diff is decided against paths that don't
    exist on the publish runner — which fails closed, reporting renderer noise
    as a real change.

    Layout mirrors `copy-changed-resources`: `<module>/<destRelative>`, where
    `destRelative` has already had its leading `renders/` stripped and the
    module's gradle path has been translated to a filesystem one.
    """
    cli_json = Path(args.cli_json)
    out_dir = Path(args.output_dir)
    prefix = args.path_prefix.rstrip("/")
    rewrite_json = Path(args.rewrite_json)

    baselines: dict[str, dict] = {}
    if getattr(args, "baselines", None):
        baselines = _load_baselines(Path(args.baselines))

    raw_bytes = cli_json.read_bytes()
    if raw_bytes.startswith(b"\xef\xbb\xbf"):
        raw_bytes = raw_bytes[3:]
    raw = json.loads(raw_bytes.decode("utf-8"))

    staged = 0
    rewritten = 0
    for resource in raw.get("resources", []) or []:
        module = (resource.get("module") or "").lstrip(":").replace(":", "/")
        resource_id = resource.get("id")
        if not resource_id:
            continue
        for capture in resource.get("captures", []) or []:
            render_output = capture.get("renderOutput") or ""
            png_path = capture.get("pngPath")
            if not render_output or not png_path:
                continue
            dest_rel = _resource_render_dest(render_output)
            key = f"{module}::{resource_id}::{render_output}"
            sha = capture.get("sha256") or ""
            bl = baselines.get(key)
            if sha and bl is not None and bl.get("sha256") != sha:
                src = Path(png_path)
                if src.exists():
                    dest = out_dir / module / dest_rel
                    dest.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(src, dest)
                    staged += 1
            capture["pngPath"] = f"{prefix}/{module}/{dest_rel}"
            rewritten += 1

    rewrite_json.parent.mkdir(parents=True, exist_ok=True)
    rewrite_json.write_text(json.dumps(raw))
    print(
        f"Staged {staged} current resource render(s) and rebased {rewritten} "
        f"pngPath(s) onto {prefix}/",
        file=sys.stderr,
    )
    return 0


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def main() -> int:
    ap = argparse.ArgumentParser(
        description=__doc__,
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    sub = ap.add_subparsers(dest="command", required=True)

    gen = sub.add_parser("generate", help="Generate baselines from CLI output")
    gen.add_argument("cli_json", help="Path to compose-preview show --json output")
    gen.add_argument("--output-dir", required=True)
    gen.add_argument("--repo", required=True, help="owner/repo")
    gen.add_argument("--branch", default="compose-preview/main")
    # README customisation for non-`main` baseline branches (the integration
    # matrix names each consumer repo). Omitted = historical defaults.
    gen.add_argument("--title", help="README H1 (default: 'Preview Baselines').")
    gen.add_argument("--intro",
                     help="README intro paragraph (default: the compose-preview/main blurb).")
    gen.add_argument("--notes-file",
                     help="Path to a markdown file spliced into the README under the "
                          "intro (per-project workarounds / known issues). Omitted = none.")
    # Optional. When the render task produced no PNG for some previews,
    # pull their prior entry from this `baselines.json` instead of dropping
    # them — keeps `compose-preview/main` complete across flaky single-preview
    # render failures. The matching `renders/` tree is the
    # `--prior-renders` arg below.
    gen.add_argument("--prior-baselines",
                     help="Path to the existing baselines.json on the baseline branch.")
    gen.add_argument("--prior-renders",
                     help="Directory containing the existing renders/<module>/<basename> "
                          "PNG tree on the baseline branch.")
    # Same A/B config as `compare` — nominated variant groups render
    # side-by-side at the top of their module section in the gallery README.
    gen.add_argument("--ab-config",
                     help="Path to the A/B comparison config JSON "
                          "(default off; the apply action passes "
                          ".github/preview-abtest.json when present).")

    cmp = sub.add_parser("compare", help="Compare CLI output against baselines")
    cmp.add_argument("cli_json", help="Path to compose-preview show --json output")
    cmp.add_argument("--baselines", required=True, help="Path to baselines.json")
    cmp.add_argument("--repo", required=True)
    # SHA-pin both sides so the PR comment's images keep resolving after
    # `compose-preview/main` advances and after the PR merges. Branch names
    # are accepted as a first-run fallback when no commit exists yet.
    cmp.add_argument("--base-ref", default="compose-preview/main",
                     help="compose-preview/main commit SHA (or branch name) for Before URLs")
    cmp.add_argument("--head-ref", required=True,
                     help="compose-preview/pr commit SHA (or branch name) for After URLs")
    # Optional. When supplied, sha-mismatched pairs run through pixelmatch
    # before being flagged as Changed so renderer-side AA noise (issue #190)
    # doesn't appear in the comment. Falls back to strict-bytes when omitted.
    cmp.add_argument("--baseline-renders",
                     help="Directory containing baseline PNGs (renders/<module>/<basename>)")
    # Optional. Path to the A/B comparison config (default
    # `.github/preview-abtest.json`, wired by the apply action). Nominated
    # variant groups render side-by-side instead of hero+links. Missing /
    # malformed → no A/B groups (feature is purely additive).
    cmp.add_argument("--ab-config",
                     help="Path to the A/B comparison config JSON "
                          "(default off; the apply action passes "
                          ".github/preview-abtest.json when present).")
    cmp.add_argument("--baseline-skew",
                     help="JSON from select-baseline.py describing how far the "
                          "chosen baseline trails this PR's base. Absent = no "
                          "skew reported.")
    cmp.add_argument("--scope-modules",
                     help="Comma-separated Gradle module paths the render was "
                          "scoped to (change-scoped PR runs). Baseline entries "
                          "for modules outside this set are treated as "
                          "unchanged instead of removed — they were never "
                          "rendered this run. Omit for full runs.")
    cmp.add_argument("--rerun-checkbox", action="store_true",
                     help="Add the task-list control consumed by a repository's "
                          "issue_comment rerun workflow.")
    # Optional. Manifest written by `lib/figma-reference` — the design node each
    # changed preview is *meant* to look like, rasterised out of the repo's
    # committed Figma page cache and pushed alongside the PR renders. Present =
    # the changed/new tables gain a Figma column; absent = the historical
    # two-column layout, which is what every repo without a design map gets.
    cmp.add_argument("--figma-refs",
                     help="Path to the Figma reference manifest "
                          "({entries: {previewId: {module, basename, ref, url}}}).")

    cp = sub.add_parser("copy-changed", help="Copy new/changed PNGs to output dir")
    cp.add_argument("cli_json", help="Path to compose-preview show --json output")
    cp.add_argument("--baselines", required=True)
    cp.add_argument("--output-dir", required=True)
    cp.add_argument("--baseline-renders",
                    help="Directory containing baseline PNGs (renders/<module>/<basename>)")
    cp.add_argument("--changed-ids",
                    help="Write the copied previews as [{previewId, module}] JSON here. "
                         "The Figma reference stager illustrates exactly this set — the "
                         "handful the comment will show, not the catalog.")

    sh = sub.add_parser(
        "stage-handoff",
        help="Stage current renders + rebase pngPath for a fork-safe publish job",
    )
    sh.add_argument("cli_json", help="Path to compose-preview show --json output")
    sh.add_argument("--baselines",
                    help="baselines.json for the current baseline branch. Omit when no "
                         "baseline exists — every row then reads as new and no current "
                         "render needs staging.")
    sh.add_argument("--output-dir", required=True,
                    help="Directory to copy current PNGs into (<dir>/<module>/<basename>)")
    sh.add_argument("--path-prefix", required=True,
                    help="Workspace-relative prefix written into the rewritten envelope's "
                         "pngPath values. Must be where --output-dir lands after the "
                         "publish job restores the handoff.")
    sh.add_argument("--rewrite-json", required=True,
                    help="Path to write the rebased envelope to")

    shr = sub.add_parser(
        "stage-handoff-resources",
        help="stage-handoff for the `show-resources` envelope",
    )
    shr.add_argument("cli_json", help="Path to compose-preview show-resources --json output")
    shr.add_argument("--baselines", help="resource-baselines.json for the baseline branch")
    shr.add_argument("--output-dir", required=True)
    shr.add_argument("--path-prefix", required=True)
    shr.add_argument("--rewrite-json", required=True)

    gen_res = sub.add_parser(
        "generate-resources",
        help="Stage the rendered PNGs / GIFs from `compose-preview show-resources --json` "
             "into the baselines tree. No-ops on empty envelopes (workspaces with no "
             "Android resource modules).",
    )
    gen_res.add_argument("cli_json",
                         help="Path to compose-preview show-resources --json output")
    gen_res.add_argument("--output-dir", required=True)
    # Same carry-over inputs as `generate` — when a resource render flakes,
    # the prior baseline entry + PNG come from these paths so the branch
    # keeps its gallery row instead of dropping the resource entirely.
    gen_res.add_argument("--prior-baselines",
                         help="Path to the existing resource-baselines.json on the "
                              "resource baseline branch.")
    gen_res.add_argument("--prior-renders",
                         help="Directory containing the existing "
                              "renders/<module>/resources/... PNG tree on the "
                              "resource baseline branch.")

    cp_res = sub.add_parser(
        "copy-changed-resources",
        help="Sibling of `copy-changed` for resource captures.",
    )
    cp_res.add_argument("cli_json",
                        help="Path to compose-preview show-resources --json output")
    cp_res.add_argument("--baselines", required=True,
                        help="Path to resource-baselines.json (fetched from compose-preview/resources/main)")
    cp_res.add_argument("--output-dir", required=True)
    # Same perceptual-filter knob as `copy-changed` — when provided,
    # sha-mismatched pairs run through pixelmatch before being copied as
    # changed. Filters AA jitter that adaptive-icon mask compositing
    # produces between Robolectric runs (issue #190).
    cp_res.add_argument("--baseline-renders",
                        help="Directory containing baseline resource PNGs "
                             "(renders/<module>/resources/...)")

    cmp_res = sub.add_parser(
        "compare-resources",
        help="Sibling of `compare` for resource captures. Emits the markdown section "
             "to append after the composable diff. Empty stdout when nothing changed.",
    )
    cmp_res.add_argument("cli_json",
                         help="Path to compose-preview show-resources --json output")
    cmp_res.add_argument("--baselines", required=True,
                         help="Path to resource-baselines.json (fetched from compose-preview/resources/main)")
    cmp_res.add_argument("--repo", required=True)
    cmp_res.add_argument("--base-ref", default="compose-preview/resources/main")
    cmp_res.add_argument("--head-ref", required=True)
    cmp_res.add_argument("--baseline-renders",
                         help="Directory containing baseline resource PNGs "
                              "(renders/<module>/resources/...)")
    cmp_res.add_argument("--scope-modules",
                         help="Comma-separated Gradle module paths the render was "
                              "scoped to (change-scoped PR runs). Resource baseline "
                              "entries for modules outside this set are treated as "
                              "unchanged instead of removed — they were never "
                              "rendered this run. Omit for full runs.")

    args = ap.parse_args()
    handlers = {
        "generate": cmd_generate,
        "compare": cmd_compare,
        "copy-changed": cmd_copy_changed,
        "stage-handoff": cmd_stage_handoff,
        "stage-handoff-resources": cmd_stage_handoff_resources,
        "generate-resources": cmd_generate_resources,
        "copy-changed-resources": cmd_copy_changed_resources,
        "compare-resources": cmd_compare_resources,
    }
    return handlers[args.command](args)


if __name__ == "__main__":
    sys.exit(main())
