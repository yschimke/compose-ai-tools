#!/usr/bin/env python3
"""Tests for compare-previews.py.

Pure stdlib (unittest) — no third-party deps so the test runs anywhere
the action runs. Run directly:

    python3 -m unittest .github/actions/lib/test_compare_previews.py

The script under test has a hyphen in its filename, so we load it via
importlib rather than a normal import.
"""

from __future__ import annotations

import importlib.util
import json
import os
import shutil
import tempfile
import unittest
from pathlib import Path

_HERE = Path(__file__).resolve().parent
_SPEC = importlib.util.spec_from_file_location("compare_previews", _HERE / "compare-previews.py")
cp = importlib.util.module_from_spec(_SPEC)
assert _SPEC.loader is not None
_SPEC.loader.exec_module(cp)


def _png_with(content: bytes) -> bytes:
    """Smallest legal-ish PNG — content embedded in IDAT to vary sha256 cheaply."""
    # We don't care about validity; load_cli_output never decodes the bytes.
    return content


def _entry(*, id: str, module: str = "app", function: str = "Fn",
           source: str | None = "f.kt", png: str | None = None,
           sha: str | None = None, captures: list | None = None,
           kind: str | None = None) -> dict:
    return {
        "id": id,
        "module": module,
        "functionName": function,
        "className": "K",
        "sourceFile": source,
        "pngPath": png,
        "sha256": sha,
        # `params.kind` mirrors the CLI envelope; omit it for the common
        # COMPOSE case so existing fixtures stay terse.
        **({"params": {"kind": kind}} if kind is not None else {}),
        # CLI always emits `captures[]`; omitting it exercises the legacy
        # (pre-fan-out) fallback path in load_cli_output. Callers that want
        # a multi-capture entry pass an explicit list.
        **({"captures": captures} if captures is not None else {}),
    }


def _capture(*, png: str | None = None, sha: str | None = None,
             advanceTimeMillis: int | None = None,
             scroll: dict | None = None,
             optional: bool = False,
             parameterLabel: str | None = None) -> dict:
    """Build a CaptureResult-shaped dict for use in `_entry(captures=[…])`."""
    return {
        "pngPath": png,
        "sha256": sha,
        "advanceTimeMillis": advanceTimeMillis,
        "scroll": scroll,
        "optional": optional,
        "parameterLabel": parameterLabel,
    }


class LoadCliOutputTest(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _write(self, name: str, payload) -> Path:
        p = self.tmp / name
        p.write_text(json.dumps(payload))
        return p

    def test_envelope_shape_parses(self):
        path = self._write("e.json", {
            "schema": "compose-preview-show/v1",
            "previews": [_entry(id="X", module="app", png="/p.png", sha="abc")],
            "counts": {"total": 1, "changed": 0, "unchanged": 1, "missing": 0},
        })
        out = cp.load_cli_output(path)
        self.assertEqual(set(out), {"app/X"})
        self.assertEqual(out["app/X"]["sha256"], "abc")
        self.assertEqual(out["app/X"]["pngPath"], "/p.png")

    def test_legacy_bare_list_still_parses(self):
        # Pre-0.4.x CLI tarballs emit a bare array — back-compat path.
        path = self._write("legacy.json", [_entry(id="X", module="app", sha="abc")])
        out = cp.load_cli_output(path)
        self.assertEqual(out["app/X"]["sha256"], "abc")

    def test_kind_defaults_to_compose_and_round_trips(self):
        path = self._write("kinds.json", {
            "schema": "compose-preview-show/v2",
            "previews": [
                _entry(id="Plain", module="app", png="/p.png", sha="abc"),
                _entry(id="Spatial", module="app", captures=[], kind="XR_SUBSPACE"),
            ],
        })
        out = cp.load_cli_output(path)
        self.assertEqual(out["app/Plain"]["kind"], "COMPOSE")
        self.assertEqual(out["app/Spatial"]["kind"], "XR_SUBSPACE")

    def test_envelope_with_no_previews_is_empty_dict(self):
        path = self._write("empty.json", {"schema": "compose-preview-show/v1", "previews": []})
        self.assertEqual(cp.load_cli_output(path), {})

    def test_unexpected_shape_raises_systemexit(self):
        # A bare string at top level isn't a list and isn't an envelope —
        # surface a clear error rather than blowing up inside the loop.
        path = self._write("garbage.json", "not a manifest")
        with self.assertRaises(SystemExit) as ctx:
            cp.load_cli_output(path)
        self.assertIn("Unexpected CLI JSON shape", str(ctx.exception))

    def test_empty_file_raises_actionable_systemexit(self):
        # Issue #292: when the upstream `compose-preview show --json` step
        # produces no output (lost stdout buffer), the action used to die
        # with a json.JSONDecodeError stack trace pointing at line 1 col 1.
        # Replace that with a one-liner pointing the user at the right step.
        path = self.tmp / "empty.json"
        path.write_text("")
        with self.assertRaises(SystemExit) as ctx:
            cp.load_cli_output(path)
        msg = str(ctx.exception)
        self.assertIn("empty", msg)
        self.assertIn("compose-preview show --json", msg)

    def test_malformed_json_raises_actionable_systemexit(self):
        # Non-empty but unparseable input (e.g. CLI banner bleeding into
        # stdout, partial write) — same friendly error shape as the empty
        # case rather than a raw JSONDecodeError.
        path = self.tmp / "bad.json"
        path.write_text("not json {{{")
        with self.assertRaises(SystemExit) as ctx:
            cp.load_cli_output(path)
        self.assertIn("not valid JSON", str(ctx.exception))

    def test_malformed_json_message_includes_diagnostic_breadcrumbs(self):
        # The CI failure that motivated this — `_previews.json is not valid
        # JSON (Expecting value at line 1 col 1)` — used to give us nothing
        # to act on without re-running. Make sure the message now carries
        # size / hex / repr so the user can root-cause from the log alone.
        path = self.tmp / "bad.json"
        # Leading ESC (0x1b) — not whitespace per .strip(), not valid JSON,
        # exactly the "Expecting value at line 1 col 1" pattern.
        path.write_bytes(b"\x1b]9;4;1;0\x1b\\{}\n")
        with self.assertRaises(SystemExit) as ctx:
            cp.load_cli_output(path)
        msg = str(ctx.exception)
        self.assertIn("not valid JSON", msg)
        self.assertIn("File size:", msg)
        self.assertIn("hex):", msg)
        self.assertIn("repr):", msg)
        self.assertIn("preview-cli-output", msg)

    def test_utf8_bom_is_stripped_transparently(self):
        # JVM PrintStream on some locales has been observed to emit a UTF-8
        # BOM (0xef 0xbb 0xbf) before otherwise-valid JSON, which Python's
        # json parser doesn't treat as whitespace. Recover transparently
        # rather than failing the workflow on an entirely-correct payload.
        path = self.tmp / "bom.json"
        body = json.dumps({"schema": "compose-preview-show/v1", "previews": []})
        path.write_bytes(b"\xef\xbb\xbf" + body.encode("utf-8"))
        # Should not raise — empty previews list parses cleanly.
        out = cp.load_cli_output(path)
        self.assertEqual(out, {})

    def test_null_pngPath_and_sha_normalize_to_empty_string(self):
        # The downstream baselines/copy-changed logic uses truthiness on
        # these fields — null must become "" so `if not info["sha256"]`
        # works.
        path = self._write("nulls.json", {
            "previews": [_entry(id="X", png=None, sha=None)],
        })
        out = cp.load_cli_output(path)
        self.assertEqual(out["app/X"]["sha256"], "")
        self.assertEqual(out["app/X"]["pngPath"], "")


class OptionalCaptureFailureTest(unittest.TestCase):
    """`optional` captures (desktop `@ColorCatalog` sheets, #2135) must not
    read as render failures — the flag is the CLI-envelope mirror of the
    manifest `Capture.optional` the render gate already honours (#2159)."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _load(self, entries) -> dict:
        p = self.tmp / "cli.json"
        p.write_text(json.dumps({"schema": "compose-preview-show/v2", "previews": entries}))
        return cp.load_cli_output(p)

    def test_optional_flag_round_trips_through_load(self):
        rows = self._load([
            _entry(id="Sheet", captures=[_capture(optional=True)]),
        ])
        self.assertTrue(rows["app/Sheet"]["optional"])

    def test_optional_missing_capture_is_not_a_failure(self):
        rows = self._load([
            _entry(id="Sheet", captures=[_capture(optional=True)]),
            _entry(id="Ok", captures=[_capture(png="/r/ok.png", sha="abc")]),
        ])
        self.assertEqual(cp._collect_failures(rows), [])

    def test_required_missing_capture_still_fails(self):
        rows = self._load([
            _entry(id="Broken", captures=[_capture()]),
        ])
        self.assertEqual([key for key, _ in cp._collect_failures(rows)], ["app/Broken"])


class VariantLabelTest(unittest.TestCase):
    def test_extracts_suffix_after_last_underscore(self):
        self.assertEqual(cp._variant_label("Foo_German"), "German")

    def test_no_underscore_returns_empty(self):
        # No underscore means there's no variant suffix to extract.
        self.assertEqual(cp._variant_label("FooPreview"), "")

    def test_only_last_underscore_matters(self):
        self.assertEqual(cp._variant_label("a_b_c_d"), "d")


class CopyChangedTest(unittest.TestCase):
    """End-to-end test of the call site that actually broke in CI."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

        # Fixture PNGs mirror the filenames the renderer would actually
        # write — `compare-previews.py` copies under those names so two
        # captures of a multi-mode preview don't collide on disk.
        self.red = self.tmp / "Red.png"
        self.red.write_bytes(_png_with(b"red bytes"))
        self.blue = self.tmp / "Blue.png"
        self.blue.write_bytes(_png_with(b"blue bytes"))

        cli_payload = {
            "schema": "compose-preview-show/v1",
            "previews": [
                _entry(id="Red", function="RedFn", png=str(self.red), sha="new-red-sha"),
                _entry(id="Blue", function="BlueFn", png=str(self.blue), sha="blue-sha"),
                _entry(id="Missing", function="MissingFn", png="", sha=""),
            ],
        }
        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps(cli_payload))

        self.baselines = self.tmp / "baselines.json"
        self.baselines.write_text(json.dumps({
            "app/Red": {"sha256": "old-red-sha", "functionName": "RedFn"},
            "app/Blue": {"sha256": "blue-sha", "functionName": "BlueFn"},
        }))

        self.out_dir = self.tmp / "out"

    def test_copies_only_changed_and_new(self):
        # ``argparse.Namespace``-shaped kwargs object — cmd_copy_changed
        # only reads attribute access, so a SimpleNamespace works.
        from types import SimpleNamespace
        rc = cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(self.cli_path),
            baselines=str(self.baselines),
            output_dir=str(self.out_dir),
        ))
        self.assertEqual(rc, 0)

        copied = sorted(p.name for p in (self.out_dir / "renders" / "app").iterdir())
        # Red copied (sha changed); Blue skipped (sha matches);
        # Missing skipped (no PNG path).
        self.assertEqual(copied, ["Red.png"])

    def test_treats_missing_baselines_file_as_all_new(self):
        from types import SimpleNamespace
        rc = cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(self.cli_path),
            baselines=str(self.tmp / "no-such-file.json"),
            output_dir=str(self.out_dir),
        ))
        self.assertEqual(rc, 0)
        copied = sorted(p.name for p in (self.out_dir / "renders" / "app").iterdir())
        # Both rendered previews are "new" against a non-existent baseline.
        self.assertEqual(copied, ["Blue.png", "Red.png"])


class PerceptualFilterEndToEndTest(unittest.TestCase):
    """End-to-end: ``cmd_copy_changed`` and ``cmd_compare`` must consult the
    perceptual filter when ``--baseline-renders`` is supplied."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

        # Three previews: byte-equal, sha-different-but-perceptually-clean
        # (the issue #190 noise), and sha-different-with-real-change.
        self.equal_png = self.tmp / "Equal.png"
        self.equal_png.write_bytes(b"equal")
        self.noise_png = self.tmp / "Noise_noise.png"
        self.noise_png.write_bytes(b"noise-current")
        self.real_png = self.tmp / "Real.png"
        self.real_png.write_bytes(b"real-current")

        baseline_root = self.tmp / "_baselines" / "renders" / "app"
        baseline_root.mkdir(parents=True)
        (baseline_root / "Equal.png").write_bytes(b"equal")
        (baseline_root / "Noise_noise.png").write_bytes(b"noise-baseline")
        (baseline_root / "Real.png").write_bytes(b"real-baseline")
        self.baseline_renders = baseline_root.parent

        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps({
            "schema": "compose-preview-show/v1",
            "previews": [
                _entry(id="Equal", function="EqualFn", png=str(self.equal_png), sha="equal"),
                _entry(id="Noise_noise", function="NoiseFn", png=str(self.noise_png), sha="new-noise-sha"),
                _entry(id="Real", function="RealFn", png=str(self.real_png), sha="new-real-sha"),
            ],
        }))
        self.baselines = self.tmp / "baselines.json"
        self.baselines.write_text(json.dumps({
            "app/Equal": {"sha256": "equal", "functionName": "EqualFn", "renderBasename": "Equal.png"},
            "app/Noise_noise": {"sha256": "old-noise-sha", "functionName": "NoiseFn", "renderBasename": "Noise_noise.png"},
            "app/Real": {"sha256": "old-real-sha", "functionName": "RealFn", "renderBasename": "Real.png"},
        }))

        # Same filename-based stub as PerceptualFilterTest: the convention
        # "noise" in the basename → unchanged, anything else → changed.
        self._real = cp._perceptually_changed
        cp._perceptually_changed = lambda prior, current, **_: "noise" not in current.name
        self.addCleanup(setattr, cp, "_perceptually_changed", self._real)

    def test_copy_changed_filters_perceptual_noise(self):
        from types import SimpleNamespace
        out_dir = self.tmp / "out"
        rc = cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(self.cli_path),
            baselines=str(self.baselines),
            output_dir=str(out_dir),
            baseline_renders=str(self.baseline_renders),
        ))
        self.assertEqual(rc, 0)
        copied = sorted(p.name for p in (out_dir / "renders" / "app").iterdir())
        # Equal: byte-identical → skipped.
        # Noise_noise: sha-different but perceptually clean → skipped.
        # Real: sha-different and perceptually different → copied.
        self.assertEqual(copied, ["Real.png"])

    def test_compare_filters_perceptual_noise_from_changed_section(self):
        from types import SimpleNamespace
        import io
        import contextlib
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(self.cli_path),
                baselines=str(self.baselines),
                repo="owner/repo",
                base_ref="bef0",
                head_ref="aft0",
                baseline_renders=str(self.baseline_renders),
            ))
        out = buf.getvalue()
        # Split at the Unchanged collapsible so each section's contents can
        # be asserted independently — noise rolls into Unchanged, not Changed.
        changed_part, _, unchanged_part = out.partition("<details><summary>Unchanged")
        self.assertIn("`RealFn`", changed_part)
        self.assertNotIn("`NoiseFn`", changed_part)
        self.assertIn("`NoiseFn`", unchanged_part)
        self.assertIn("`EqualFn`", unchanged_part)


class PerceptualFilterRealLibTest(unittest.TestCase):
    """Smoke-test the actual pixelmatch path against ``ActivityListLongPreview``
    flake PNGs from issue #190. Skipped when the lib isn't installed
    locally (the GitHub action installs it explicitly)."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")
        cls.fixtures = Path(__file__).resolve().parent / "fixtures" / "issue-190"
        if not cls.fixtures.exists():
            raise unittest.SkipTest("issue-190 fixture PNGs not present")

    def test_today_flake_collapses_to_unchanged(self):
        # Both PNGs are real ActivityListLongPreview captures from today's
        # PRs (#244 and #249), confirmed sha256-different but with only
        # 4 differing AA-corner pixels at ΔE ≤ 7.
        a = self.fixtures / "ActivityListLongPreview_A.png"
        b = self.fixtures / "ActivityListLongPreview_B.png"
        self.assertFalse(cp._perceptually_changed(a, b))

    def test_size_mismatch_reads_as_changed(self):
        from PIL import Image
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp)
        small = tmp / "small.png"
        big = tmp / "big.png"
        with Image.new("RGB", (10, 10), (0, 0, 0)) as s:
            s.save(small)
        with Image.new("RGB", (20, 20), (0, 0, 0)) as b:
            b.save(big)
        self.assertTrue(cp._perceptually_changed(small, big))


class AnimatedGifPerceptualFilterTest(unittest.TestCase):
    """`_perceptually_changed` must inspect *every* frame of an animated GIF,
    not just frame 0. The transparent-background Lottie spin GIF is identical
    for its first ~35 frames and only jitters in the tail, so a frame-0-only
    compare would both (a) mask real animation edits and (b) mis-handle the
    spin churn. Frames are synthesized here so the test needs no binary
    fixture."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _gif(self, name: str, frames):
        from PIL import Image
        path = self.tmp / name
        imgs = [Image.new("RGB", (40, 40), c) for c in frames]
        imgs[0].save(path, save_all=True, append_images=imgs[1:], duration=40, loop=0)
        return path

    def test_identical_animation_reads_unchanged(self):
        seq = [(255, 255, 255), (0, 0, 255), (0, 128, 255), (255, 255, 255)]
        a = self._gif("a.gif", seq)
        b = self._gif("b.gif", list(seq))
        self.assertFalse(cp._perceptually_changed(a, b))

    def test_change_only_in_tail_frame_is_detected(self):
        # Frame 0 identical; a later frame differs wholesale — a frame-0-only
        # compare would wrongly call this unchanged.
        base = [(255, 255, 255), (0, 0, 255), (0, 128, 255), (255, 255, 255)]
        changed = list(base)
        changed[2] = (255, 0, 0)  # whole tail frame flips colour
        a = self._gif("a.gif", base)
        b = self._gif("b.gif", changed)
        self.assertTrue(cp._perceptually_changed(a, b))

    def test_different_frame_count_reads_changed(self):
        # Distinct colours per frame so PIL doesn't coalesce duplicates on save.
        a = self._gif("a.gif", [(0, 0, 0), (0, 0, 255)])
        b = self._gif("b.gif", [(0, 0, 0), (0, 0, 255), (255, 0, 0)])
        self.assertTrue(cp._perceptually_changed(a, b))


class HighContrastPassTest(unittest.TestCase):
    """The second, contrast-based pass.

    Both PNGs are real `FilledIconAction` captures from wear-m3-catalog, before
    and after its icon buttons were corrected from a 24dp glyph to the 26dp one
    the M3 Wear kit draws. The pair differs by exactly **16** pixelmatch-counted
    pixels — one short of the flat 16 floor's `> limit`, so the diff bot filed a
    real defect in five components under "Unchanged".

    Counting cannot fix that: the noise fixtures this file also carries are
    *larger* than this signal (the adaptive-icon jitter is 62 px, in clusters of
    28 against this one's clusters of 4), so no count budget and no cluster size
    orders them correctly. Contrast does — the noise is a boundary shimmer, the
    signal is a glyph edge against its container."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")
        cls.fixtures = Path(__file__).resolve().parent / "fixtures" / "icon-size-2dp"
        cls.a = cls.fixtures / "FilledIconAction_icon24.png"
        cls.b = cls.fixtures / "FilledIconAction_icon26.png"
        if not cls.a.exists() or not cls.b.exists():
            raise unittest.SkipTest("icon-size-2dp fixture PNGs not present")

    def test_small_high_contrast_change_is_flagged(self):
        self.assertTrue(cp._perceptually_changed(self.a, self.b))

    def test_sits_exactly_on_the_count_floor(self):
        # Pins WHY the old rule missed it: at the permissive threshold the pair
        # is exactly the tolerance, and the test is `>`. If a future change to
        # the floor moves this, the fixture stops documenting what it is for.
        from pixelmatch.contrib.PIL import pixelmatch
        from PIL import Image

        with Image.open(self.a) as a, Image.open(self.b) as b:
            self.assertEqual(
                pixelmatch(a, b, threshold=0.1, includeAA=False),
                cp._PERCEPTUAL_PIXEL_TOLERANCE,
            )

    def test_high_contrast_pass_does_not_resurrect_the_known_flakes(self):
        # The whole risk of a second pass is that it re-flags what the first
        # deliberately absorbs. Both real noise fixtures must stay collapsed.
        from pixelmatch.contrib.PIL import pixelmatch
        from PIL import Image

        here = Path(__file__).resolve().parent / "fixtures"
        pairs = [
            (here / "issue-190/ActivityListLongPreview_A.png",
             here / "issue-190/ActivityListLongPreview_B.png"),
            (here / "adaptive-icon-flake/ic_launcher_LEGACY_A.png",
             here / "adaptive-icon-flake/ic_launcher_LEGACY_B.png"),
        ]
        for a, b in pairs:
            if not a.exists() or not b.exists():
                continue
            with self.subTest(pair=a.parent.name):
                with Image.open(a) as ia, Image.open(b) as ib:
                    self.assertLessEqual(
                        pixelmatch(
                            ia, ib, threshold=cp._HIGH_CONTRAST_THRESHOLD, includeAA=False
                        ),
                        cp._HIGH_CONTRAST_PIXEL_TOLERANCE,
                    )


class ResourceSizeAwareToleranceTest(unittest.TestCase):
    """The size-aware slack the resource path opts into. Both PNGs are real
    ``mipmap/ic_launcher`` LEGACY adaptive-icon captures of the *same*
    (unchanged) drawable rendered on two CI runs: sha256-different, visually
    identical, ~62 pixelmatch-counted pixels of tile-chip boundary jitter that
    the Robolectric rasterizer emits run-to-run. Strict composable tolerance
    (16) reads that as changed; the resource path's size-relative slack does
    not — see homeassistant-remotecompose flaky-render investigation."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")
        cls.fixtures = Path(__file__).resolve().parent / "fixtures" / "adaptive-icon-flake"
        cls.a = cls.fixtures / "ic_launcher_LEGACY_A.png"
        cls.b = cls.fixtures / "ic_launcher_LEGACY_B.png"
        if not cls.a.exists() or not cls.b.exists():
            raise unittest.SkipTest("adaptive-icon-flake fixture PNGs not present")

    def test_strict_path_flags_rasterizer_jitter(self):
        # Composable default: the 62-px jitter exceeds the flat 16 floor.
        self.assertTrue(cp._perceptually_changed(self.a, self.b))

    def test_resource_size_aware_path_absorbs_rasterizer_jitter(self):
        # Resource opt-in: ≤0.5% of the 144×144 icon (~104 px) is slack.
        self.assertFalse(cp._perceptually_changed(self.a, self.b, size_aware=True))

    def test_size_aware_cap_bounds_large_resources(self):
        # The fraction is capped so a big drawable can't hide a real change:
        # the limit never exceeds the absolute cap regardless of area.
        self.assertLessEqual(
            min(round(4_000_000 * cp._RESOURCE_PIXEL_FRACTION), cp._RESOURCE_PIXEL_CAP),
            cp._RESOURCE_PIXEL_CAP,
        )


class PerceptualLibrariesTest(unittest.TestCase):
    """The image classes in this file skip themselves when pixelmatch/Pillow are
    missing, which is right locally and was silently wrong in CI.

    On a bare `ubuntu-latest` runner neither is installed, so the `actions-tests`
    job ran this suite with five classes skipped and reported OK — the tests that
    decide what the diff bot reports had never executed there. A skip is invisible
    in a green check, so nothing said so.

    `ci.yml` now installs them. This is the guard that keeps it installed: the
    skip stays a local convenience, and its cost in CI is a failure rather than a
    quieter pass."""

    def test_the_image_libraries_are_installed_in_ci(self):
        if not os.environ.get("GITHUB_ACTIONS"):
            self.skipTest("local run — the image classes may skip themselves")
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError as exc:  # pragma: no cover - the failure is the point
            self.fail(
                "pixelmatch/Pillow missing in CI, so every image comparison in "
                f"this file silently skips: {exc}. Restore the "
                "'Install perceptual-diff libraries' step in ci.yml."
            )


class TransparentLightContentTest(unittest.TestCase):
    """Light content on transparency, which pixelmatch cannot see on its own.

    Both pairs are real `remote-m3` captures from wear-m3-catalog, before and
    after yschimke/wear-m3-catalog#92 — a star → plus glyph swap on the
    standalone `RemoteIcon`, and a 72dp → full-bleed circular progress rail.
    Both are unmistakable changes; both counted **zero** differing pixels, at
    either threshold, and went out under "Unchanged".

    The cause is not the budgets: it is that pixelmatch blends a
    semi-transparent pixel with white before taking its colour delta, and these
    stickers rasterise light content onto transparency. A `(255,255,255,255)`
    glyph pixel and a `(0,0,0,0)` one both blend to white and cancel exactly.
    See `_COMPARE_BACKDROPS`."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")
        cls.fixtures = (
            Path(__file__).resolve().parent / "fixtures" / "transparent-light-content"
        )
        cls.pairs = [
            ("IconRemote_star.png", "IconRemote_add.png"),
            (
                "DisabledCircularProgressRemote_inset.png",
                "DisabledCircularProgressRemote_fullbleed.png",
            ),
        ]
        for a, b in cls.pairs:
            if not (cls.fixtures / a).exists() or not (cls.fixtures / b).exists():
                raise unittest.SkipTest("transparent-light-content fixture PNGs not present")

    def test_light_on_transparency_changes_are_flagged(self):
        for a, b in self.pairs:
            with self.subTest(pair=a):
                self.assertTrue(
                    cp._perceptually_changed(self.fixtures / a, self.fixtures / b)
                )

    def test_they_are_invisible_to_pixelmatch_without_a_backdrop(self):
        # Pins WHY they were missed. Not a near-miss on a budget — pixelmatch
        # counts nothing at all, so no tolerance could have caught these.
        from pixelmatch.contrib.PIL import pixelmatch
        from PIL import Image

        for a, b in self.pairs:
            with self.subTest(pair=a):
                with Image.open(self.fixtures / a) as ia, Image.open(self.fixtures / b) as ib:
                    for threshold in (0.1, cp._HIGH_CONTRAST_THRESHOLD):
                        self.assertEqual(
                            pixelmatch(ia, ib, threshold=threshold, includeAA=False), 0
                        )

    def test_a_dark_backdrop_is_what_reveals_them(self):
        # And the light one does not, which is why the pair of backdrops is not
        # one backdrop. A single well-chosen backdrop only moves the blind spot.
        from pixelmatch.contrib.PIL import pixelmatch
        from PIL import Image

        for a, b in self.pairs:
            with self.subTest(pair=a):
                with Image.open(self.fixtures / a) as ia, Image.open(self.fixtures / b) as ib:
                    black, white = cp._COMPARE_BACKDROPS
                    self.assertGreater(
                        pixelmatch(
                            cp._flatten(ia, black), cp._flatten(ib, black), includeAA=False
                        ),
                        cp._PERCEPTUAL_PIXEL_TOLERANCE,
                    )
                    self.assertEqual(
                        pixelmatch(
                            cp._flatten(ia, white), cp._flatten(ib, white), includeAA=False
                        ),
                        0,
                    )

    def test_backdrops_do_not_resurrect_the_known_flakes(self):
        # The risk of compositing is the same as the risk of the high-contrast
        # pass: re-flagging what the budgets deliberately absorb. Both real
        # noise fixtures must stay collapsed through the new path, at the
        # tolerance each of them is scored under.
        here = Path(__file__).resolve().parent / "fixtures"
        self.assertFalse(
            cp._perceptually_changed(
                here / "issue-190/ActivityListLongPreview_A.png",
                here / "issue-190/ActivityListLongPreview_B.png",
            )
        )
        self.assertFalse(
            cp._perceptually_changed(
                here / "adaptive-icon-flake/ic_launcher_LEGACY_A.png",
                here / "adaptive-icon-flake/ic_launcher_LEGACY_B.png",
                size_aware=True,
            )
        )

    def test_an_opaque_pair_still_takes_the_single_comparison(self):
        # `issue-190` is the one fully opaque fixture here, so it is what pins
        # that the compositing path is entered only when there is transparency
        # to account for.
        from PIL import Image

        here = Path(__file__).resolve().parent / "fixtures" / "issue-190"
        with Image.open(here / "ActivityListLongPreview_A.png") as opaque:
            self.assertFalse(cp._has_transparency(opaque))
        with Image.open(self.fixtures / "IconRemote_star.png") as transparent:
            self.assertTrue(cp._has_transparency(transparent))

    def test_gif_frames_opt_out_of_the_backdrops(self):
        # `backdrops=False` is not decoration: a 1-bit-alpha GIF frame turns
        # every AA-edge flip into a maximum-contrast difference on an opaque
        # backdrop, which is what the per-frame budget is tuned to absorb. Pin
        # the opt-out with the pair that is invisible without it — same images,
        # opposite answers, so the flag cannot be dropped silently.
        from PIL import Image

        with Image.open(self.fixtures / "IconRemote_star.png") as a, Image.open(
            self.fixtures / "IconRemote_add.png"
        ) as b:
            a = a.convert("RGBA")
            b = b.convert("RGBA")
            limit = cp._PERCEPTUAL_PIXEL_TOLERANCE
            self.assertTrue(cp._over_budget(a, b, limit))
            self.assertFalse(cp._over_budget(a, b, limit, backdrops=False))


class AnimatedBackdropOptOutTest(unittest.TestCase):
    """Which animated format opts out of the backdrops, and which must not.

    GIF does, because its 1-bit alpha thresholds an anti-aliased edge into a
    handful of flipping pixels per run and every one of those is a
    maximum-contrast difference once composited. APNG does **not**, and keying
    the opt-out on frame count rather than on format would have handed it the
    GIF's exemption: `PreviewDiscovery` reaches for APNG precisely because it
    carries full alpha where GIF's would churn, and `@InteractionPreview` writes
    `.apng` by default — so an interaction capture is exactly the
    light-on-transparency content the backdrops exist for.

    Both fixtures are written here rather than committed: the point is the
    container, and two frames of a white square on transparency say it exactly.
    White on transparency is what cancels against pixelmatch's white blend, so
    the pair is invisible without a backdrop in either format."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _frames(self, offset: int):
        """Two frames of a white square on transparency, shifted by ``offset``."""
        from PIL import Image, ImageDraw

        out = []
        for i in range(2):
            frame = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
            x = 8 + offset + i * 4
            ImageDraw.Draw(frame).rectangle([x, 8, x + 24, 32], fill=(255, 255, 255, 255))
            out.append(frame)
        return out

    def _write(self, name: str, offset: int, **kwargs) -> Path:
        frames = self._frames(offset)
        path = self.tmp / name
        frames[0].save(path, save_all=True, append_images=frames[1:], **kwargs)
        return path

    def test_apng_frames_take_the_backdrops(self):
        a = self._write("a.apng", 0)
        b = self._write("b.apng", 6)
        from PIL import Image

        with Image.open(a) as ia:
            self.assertEqual(ia.format, "PNG")
            self.assertGreater(ia.n_frames, 1)
        self.assertTrue(cp._perceptually_changed(a, b))

    def test_gif_frames_still_opt_out(self):
        # The same moved square, in the container whose 1-bit alpha the per-frame
        # budget is tuned around. Unchanged behaviour, asserted so that keying
        # the opt-out on the format cannot quietly become keying it on nothing.
        a = self._write("a.gif", 0, disposal=2, transparency=0)
        b = self._write("b.gif", 6, disposal=2, transparency=0)
        from PIL import Image

        with Image.open(a) as ia:
            self.assertEqual(ia.format, "GIF")
        self.assertFalse(cp._perceptually_changed(a, b))


class GenerateTest(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

        self.png = self.tmp / "A.png"
        self.png.write_bytes(b"png-bytes")

        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps({
            "previews": [
                _entry(id="A", module="m", function="Fn", png=str(self.png), sha="sha-a"),
                # Entry with no PNG should be skipped from baselines.json.
                _entry(id="B", module="m", function="FnB", png="", sha=""),
            ],
        }))
        self.out = self.tmp / "out"

    def test_writes_baselines_and_readme_and_copies_pngs(self):
        from types import SimpleNamespace
        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
            prior_baselines=None,
            prior_renders=None,
        ))
        self.assertEqual(rc, 0)

        baselines = json.loads((self.out / "baselines.json").read_text())
        # Only the entry with a sha lands in baselines (the failure for B has
        # no prior to carry over, so it stays out of baselines.json).
        self.assertEqual(set(baselines), {"m/A"})
        self.assertEqual(baselines["m/A"]["sha256"], "sha-a")

        readme = (self.out / "README.md").read_text()
        # README references the rendered PNG via the raw GitHub URL.
        self.assertIn("raw.githubusercontent.com/owner/repo/compose-preview/main", readme)
        self.assertIn("`Fn`", readme)
        # Failure for `B` shows up under "Render Failures" with no prior baseline.
        self.assertIn("## Render Failures", readme)
        self.assertIn("`FnB`", readme)
        self.assertIn("m/B", readme)

        # PNG copied under renders/<module>/<id>.png.
        self.assertTrue((self.out / "renders" / "m" / "A.png").exists())

    def test_title_intro_and_notes_file_customise_readme(self):
        # The integration matrix overrides the README heading / blurb and
        # splices a per-project notes file (workarounds applied / known
        # issues) in under the intro. Defaults stay backward-compatible
        # (other tests omit these attrs entirely).
        from types import SimpleNamespace

        notes = self.tmp / "notes.md"
        notes.write_text(
            "## CI notes\n\n- Consumer patch applied: `xr-alpha14.patch`.\n"
        )
        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/integration/jetstream-xr",
            prior_baselines=None,
            prior_renders=None,
            title="AdaptiveJetStream — Compose previews",
            intro="Auto-rendered from `android/adaptive-apps-samples@main`.",
            notes_file=str(notes),
        ))
        self.assertEqual(rc, 0)

        readme = (self.out / "README.md").read_text()
        self.assertIn("# AdaptiveJetStream — Compose previews", readme)
        self.assertIn("Auto-rendered from `android/adaptive-apps-samples@main`.", readme)
        self.assertIn("## CI notes", readme)
        self.assertIn("Consumer patch applied: `xr-alpha14.patch`.", readme)
        # Notes land above the module gallery, not after it.
        self.assertLess(readme.index("## CI notes"), readme.index("## m"))
        # Raw URLs still point at the per-project integration branch.
        self.assertIn(
            "raw.githubusercontent.com/owner/repo/compose-preview/integration/jetstream-xr",
            readme,
        )

    def test_failed_render_carries_prior_baseline_forward(self):
        # When a single preview fails on this run and `--prior-baselines`
        # plus `--prior-renders` point at the existing baseline branch,
        # the prior sha + PNG carry over so a flaky single-preview render
        # doesn't drop the entry from compose-preview/main.
        from types import SimpleNamespace

        prior_dir = self.tmp / "prior"
        prior_dir.mkdir()
        prior_renders = prior_dir / "renders" / "m"
        prior_renders.mkdir(parents=True)
        prior_png = prior_renders / "B.png"
        prior_png.write_bytes(b"old-png-bytes")
        prior_baselines_path = prior_dir / "baselines.json"
        prior_baselines_path.write_text(json.dumps({
            "m/B": {
                "sha256": "old-sha-b",
                "functionName": "FnB",
                "sourceFile": "src/B.kt",
                "renderBasename": "B.png",
                "captureLabel": "",
            },
        }))

        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
            prior_baselines=str(prior_baselines_path),
            prior_renders=str(prior_dir / "renders"),
        ))
        self.assertEqual(rc, 0)

        baselines = json.loads((self.out / "baselines.json").read_text())
        # B carries forward from the prior baseline; A is fresh.
        self.assertEqual(set(baselines), {"m/A", "m/B"})
        self.assertEqual(baselines["m/B"]["sha256"], "old-sha-b")
        # Prior PNG is replayed into the new renders/ tree so the README
        # inline image still resolves on the baseline branch.
        carried = self.out / "renders" / "m" / "B.png"
        self.assertTrue(carried.exists())
        self.assertEqual(carried.read_bytes(), b"old-png-bytes")
        # README still calls out the failure but labels it as "retained".
        readme = (self.out / "README.md").read_text()
        self.assertIn("## Render Failures", readme)
        self.assertIn("retained", readme)

    def test_perceptually_unchanged_render_retains_prior_bytes(self):
        # A sha-different but perceptually-identical render (renderer noise,
        # e.g. the transparent Lottie spin GIF) must keep the PRIOR baseline's
        # sha + bytes so the baseline branch's tree doesn't churn. Stub the
        # pixelmatch gate to stay stdlib-only (the real lib is exercised
        # elsewhere); "noise" in the current PNG name => perceptually clean.
        from types import SimpleNamespace

        real = cp._perceptually_changed
        cp._perceptually_changed = lambda prior, current, **_: "noise" not in current.name
        self.addCleanup(setattr, cp, "_perceptually_changed", real)

        noisy_png = self.tmp / "A.noise.png"
        noisy_png.write_bytes(b"fresh-but-perceptually-identical")
        cli = self.tmp / "cli2.json"
        cli.write_text(json.dumps({
            "previews": [
                _entry(id="A", module="m", function="Fn", png=str(noisy_png), sha="sha-new"),
            ],
        }))

        prior_dir = self.tmp / "prior"
        (prior_dir / "renders" / "m").mkdir(parents=True)
        prior_png = prior_dir / "renders" / "m" / "A.noise.png"
        prior_png.write_bytes(b"old-baseline-bytes")
        prior_baselines = prior_dir / "baselines.json"
        prior_baselines.write_text(json.dumps({
            "m/A": {
                "sha256": "sha-old",
                "functionName": "Fn",
                "sourceFile": "f.kt",
                "renderBasename": "A.noise.png",
                "captureLabel": "",
            },
        }))

        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(cli),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
            prior_baselines=str(prior_baselines),
            prior_renders=str(prior_dir / "renders"),
        ))
        self.assertEqual(rc, 0)

        baselines = json.loads((self.out / "baselines.json").read_text())
        # Prior sha retained despite the fresh render having sha-new.
        self.assertEqual(baselines["m/A"]["sha256"], "sha-old")
        # Prior bytes replayed into the new tree, so push-branch sees no diff.
        copied = self.out / "renders" / "m" / "A.noise.png"
        self.assertEqual(copied.read_bytes(), b"old-baseline-bytes")

    def test_perceptually_changed_render_uses_fresh_bytes(self):
        # The complement: a genuinely-changed render keeps its fresh sha +
        # bytes even when a prior baseline exists.
        from types import SimpleNamespace

        real = cp._perceptually_changed
        cp._perceptually_changed = lambda prior, current, **_: "noise" not in current.name
        self.addCleanup(setattr, cp, "_perceptually_changed", real)

        fresh_png = self.tmp / "A.png"
        fresh_png.write_bytes(b"genuinely-different")
        cli = self.tmp / "cli3.json"
        cli.write_text(json.dumps({
            "previews": [
                _entry(id="A", module="m", function="Fn", png=str(fresh_png), sha="sha-new"),
            ],
        }))

        prior_dir = self.tmp / "prior"
        (prior_dir / "renders" / "m").mkdir(parents=True)
        (prior_dir / "renders" / "m" / "A.png").write_bytes(b"old-baseline-bytes")
        prior_baselines = prior_dir / "baselines.json"
        prior_baselines.write_text(json.dumps({
            "m/A": {
                "sha256": "sha-old",
                "functionName": "Fn",
                "sourceFile": "f.kt",
                "renderBasename": "A.png",
                "captureLabel": "",
            },
        }))

        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(cli),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
            prior_baselines=str(prior_baselines),
            prior_renders=str(prior_dir / "renders"),
        ))
        self.assertEqual(rc, 0)

        baselines = json.loads((self.out / "baselines.json").read_text())
        self.assertEqual(baselines["m/A"]["sha256"], "sha-new")
        copied = self.out / "renders" / "m" / "A.png"
        self.assertEqual(copied.read_bytes(), b"genuinely-different")


class PerceptualFilterTest(unittest.TestCase):
    """sha-different but pixelmatch-clean PNGs must read as ``unchanged``.

    The filter is opt-in via ``--baseline-renders`` and falls back to
    strict-bytes when the directory isn't passed. Tests stub
    ``_perceptually_changed`` so unittest stays stdlib-only — the real
    pixelmatch path is exercised by the CI action that installs the lib.
    """

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        self.calls: list[tuple[Path, Path]] = []
        self._real_perceptually_changed = cp._perceptually_changed

        def stub(prior: Path, current: Path, **_) -> bool:
            self.calls.append((prior, current))
            # File-name convention used by tests below: PNGs whose name
            # contains "noise" model the today's-flake case (sha-different
            # but visually identical), everything else is a real change.
            return "noise" not in current.name

        cp._perceptually_changed = stub
        self.addCleanup(setattr, cp, "_perceptually_changed", self._real_perceptually_changed)

    def _setup_pair(self, *, baseline_basename: str, current_basename: str) -> tuple[Path, Path, Path]:
        """Build a baseline-renders dir + a current PNG path for one preview."""
        baseline_root = self.tmp / "_baselines" / "renders" / "m"
        baseline_root.mkdir(parents=True)
        (baseline_root / baseline_basename).write_bytes(b"baseline-bytes")
        current_png = self.tmp / current_basename
        current_png.write_bytes(b"current-bytes")
        return baseline_root.parent, current_png, baseline_root / baseline_basename

    def test_is_changed_fast_path_when_shas_match(self):
        # Doesn't even consult the perceptual filter when the bytes agree.
        info = {"sha256": "s", "module": "m", "pngPath": "/x.png"}
        bl = {"sha256": "s", "renderBasename": "x.png"}
        self.assertFalse(cp._is_changed(info, bl, self.tmp))
        self.assertEqual(self.calls, [])

    def test_is_changed_falls_back_to_strict_when_baseline_renders_missing(self):
        # No baseline-renders dir → preserve current strict-bytes behaviour.
        info = {"sha256": "new", "module": "m", "pngPath": "/x.png"}
        bl = {"sha256": "old", "renderBasename": "x.png"}
        self.assertTrue(cp._is_changed(info, bl, None))
        self.assertEqual(self.calls, [])

    def test_is_changed_defers_to_perceptual_filter_on_sha_mismatch(self):
        # Filename ends with "noise.png" → stub returns False (not changed).
        baseline_dir, current_png, prior_png = self._setup_pair(
            baseline_basename="A_noise.png", current_basename="A_noise.png")
        info = {"sha256": "new", "module": "m", "pngPath": str(current_png)}
        bl = {"sha256": "old", "renderBasename": "A_noise.png"}
        self.assertFalse(cp._is_changed(info, bl, baseline_dir))
        # The filter was consulted and pointed at the right files.
        self.assertEqual(self.calls, [(prior_png, current_png)])

    def test_is_changed_surfaces_real_change_through_perceptual_filter(self):
        baseline_dir, current_png, _ = self._setup_pair(
            baseline_basename="A.png", current_basename="A.png")
        info = {"sha256": "new", "module": "m", "pngPath": str(current_png)}
        bl = {"sha256": "old", "renderBasename": "A.png"}
        self.assertTrue(cp._is_changed(info, bl, baseline_dir))

    def test_is_changed_when_baseline_basename_unknown_falls_back_to_changed(self):
        # Old-format baselines.json without renderBasename: don't drop the
        # change, surface it. Strictly more permissive than ignoring it.
        info = {"sha256": "new", "module": "m", "pngPath": "/x.png"}
        bl = {"sha256": "old"}  # no renderBasename
        self.assertTrue(cp._is_changed(info, bl, self.tmp / "_baselines/renders"))


class CompareMarkdownTest(unittest.TestCase):
    """The compare command writes Markdown to stdout — capture it and assert."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, *, rerun_checkbox=False) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                rerun_checkbox=rerun_checkbox,
            ))
        return buf.getvalue()

    def test_no_changes_message(self):
        out = self._run(
            {"previews": [_entry(id="X", sha="s1", png="/p.png")]},
            {"app/X": {"sha256": "s1", "functionName": "Fn"}},
        )
        self.assertIn("No visual changes detected.", out)
        self.assertIn("1 preview(s) unchanged", out)

    def test_optional_rerun_checkbox_is_near_comment_heading(self):
        out = self._run(
            {"previews": [_entry(id="X", sha="s1", png="/p.png")]},
            {"app/X": {"sha256": "s1", "functionName": "Fn"}},
            rerun_checkbox=True,
        )
        self.assertIn(
            "<!-- preview-diff -->\n## Preview Changes\n\n"
            "- [ ] Re-run preview diff\n",
            out,
        )

    def test_rerun_checkbox_is_absent_by_default(self):
        out = self._run(
            {"previews": [_entry(id="X", sha="s1", png="/p.png")]},
            {"app/X": {"sha256": "s1", "functionName": "Fn"}},
        )
        self.assertNotIn("Re-run preview diff", out)

    def test_marks_added_changed_and_removed(self):
        out = self._run(
            {
                "previews": [
                    _entry(id="Changed", function="Same", sha="new", png="/c.png"),
                    _entry(id="New", function="Brand", sha="new2", png="/n.png"),
                ],
            },
            {
                "app/Changed": {"sha256": "old", "functionName": "Same"},
                "app/Gone": {"sha256": "any", "functionName": "Removed"},
            },
        )
        # All three sections appear in the comment body.
        self.assertIn("### Changed", out)
        self.assertIn("### New", out)
        self.assertIn("### Removed", out)
        # Marker comment so subsequent runs can edit-in-place.
        self.assertIn("<!-- preview-diff -->", out)

    def test_a_large_unchanged_set_is_a_count_not_a_list(self):
        # ~800 unchanged names were most of a 25 KB comment on every PR.
        n = cp.UNCHANGED_LIST_MAX_FUNCTIONS + 1
        previews = [_entry(id="Changed", function="F", sha="new", png="/c.png")]
        baselines = {"app/Changed": {"sha256": "old", "functionName": "F"}}
        for i in range(n):
            previews.append(_entry(id=f"U{i}", function=f"Fn{i}", sha=f"s{i}", png=f"/u{i}.png"))
            baselines[f"app/U{i}"] = {"sha256": f"s{i}", "functionName": f"Fn{i}"}
        out = self._run({"previews": previews}, baselines)
        self.assertIn(f"_Unchanged ({n} function(s), {n} variant(s))._", out)
        self.assertNotIn("`Fn0`", out)

    def test_a_small_unchanged_set_is_still_listed(self):
        out = self._run(
            {"previews": [
                _entry(id="Changed", function="F", sha="new", png="/c.png"),
                _entry(id="U", function="Kept", sha="s", png="/u.png"),
            ]},
            {"app/Changed": {"sha256": "old", "functionName": "F"},
             "app/U": {"sha256": "s", "functionName": "Kept"}},
        )
        self.assertIn("<details><summary>Unchanged (1 function(s), 1 variant(s))</summary>", out)
        self.assertIn("- `Kept`", out)

    def test_urls_pin_to_sha_refs_not_branch_names(self):
        # The whole point of using refs over branch names: the comment
        # survives compose-preview/main and compose-preview/pr advancing
        # after merge. Assert the SHAs we pass in actually land in the
        # generated img src URLs.
        out = self._run(
            {"previews": [_entry(id="Changed", function="F", sha="new", png="/c.png")]},
            {"app/Changed": {"sha256": "old", "functionName": "F"}},
        )
        self.assertIn("raw.githubusercontent.com/owner/repo/deadbeef/", out)
        self.assertIn("raw.githubusercontent.com/owner/repo/cafef00d/", out)

    def test_lists_render_failures_separately_from_diff(self):
        # Previews whose render produced no PNG land in their own section
        # with a [!WARNING] callout up top so reviewers see the partial-run
        # state on the PR even when the diff itself is clean.
        out = self._run(
            {
                "previews": [
                    _entry(id="Ok", function="Same", sha="s", png="/ok.png"),
                    _entry(id="Broken", function="Crashy", sha="", png="",
                           source="src/Crashy.kt"),
                ],
            },
            {"app/Ok": {"sha256": "s", "functionName": "Same"}},
        )
        self.assertIn("[!WARNING]", out)
        self.assertIn("1 preview(s) failed to render", out)
        self.assertIn("### Render Failures", out)
        self.assertIn("`Crashy`", out)
        self.assertIn("src/Crashy.kt", out)
        self.assertIn("app/Broken", out)

    def test_emits_failure_section_even_when_diff_is_otherwise_empty(self):
        # A run with no successful renders but discovery still saw the
        # preview must NOT short-circuit on the "no visual changes" path —
        # the comment needs to surface the failure.
        out = self._run(
            {"previews": [_entry(id="Broken", function="Crashy", sha="", png="")]},
            {},
        )
        self.assertNotIn("No visual changes detected.", out)
        self.assertIn("### Render Failures", out)
        self.assertIn("Crashy", out)

    def test_xr_subspace_preview_without_png_is_not_a_render_failure(self):
        # An `@XrSubspacePreview` (kind=XR_SUBSPACE) emits scene.json + per-panel
        # textures, never a preview-named PNG, so its empty sha must NOT be
        # reported as a render failure (regression: it was flagged on every PR).
        out = self._run(
            {
                "previews": [
                    _entry(id="Ok", function="Same", sha="s", png="/ok.png"),
                    _entry(id="Spatial", function="NowPlayingSpatialPreview",
                           sha="", png="", captures=[], kind="XR_SUBSPACE"),
                ],
            },
            {"app/Ok": {"sha256": "s", "functionName": "Same"}},
        )
        self.assertNotIn("[!WARNING]", out)
        self.assertNotIn("Render Failures", out)
        self.assertNotIn("failed to render", out)
        self.assertNotIn("NowPlayingSpatialPreview", out)


class ScopedCompareTest(unittest.TestCase):
    """`--scope-modules` marks the render as partial: baseline entries for
    out-of-scope modules were never rendered this run, so they must never be
    reported as removed."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, scope: str | None) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                scope_modules=scope,
            ))
        return buf.getvalue()

    # The baseline fixtures below deliberately omit the `module` field: real
    # composable baselines written before it was persisted only encode the
    # module in the key (`<module>/<id>`), so scope filtering must work from
    # the key alone (Codex review on PR #2195).

    def test_out_of_scope_baselines_are_not_removed(self):
        # Render scoped to `app`; the `wear` baselines were never rendered.
        out = self._run(
            {"previews": [_entry(id="X", module="app", sha="s1", png="/p.png")]},
            {
                "app/X": {"sha256": "s1", "functionName": "Fn"},
                "wear/Y": {"sha256": "s2", "functionName": "WearFn"},
            },
            scope="app",
        )
        self.assertNotIn("### Removed", out)
        self.assertIn("No visual changes detected.", out)
        self.assertIn("Change-scoped run", out)

    def test_unscoped_run_still_reports_removed(self):
        out = self._run(
            {"previews": [_entry(id="X", module="app", sha="s1", png="/p.png")]},
            {
                "app/X": {"sha256": "s1", "functionName": "Fn"},
                "wear/Y": {"sha256": "s2", "functionName": "WearFn"},
            },
            scope=None,
        )
        self.assertIn("### Removed", out)
        self.assertIn("WearFn", out)

    def test_in_scope_removal_still_detected_without_module_field(self):
        # A preview deleted inside a scoped module must still show as removed,
        # even though pre-field baselines carry no `module` value — the module
        # is parsed from the key.
        out = self._run(
            {"previews": [_entry(id="X", module="app", sha="s1", png="/p.png")]},
            {
                "app/X": {"sha256": "s1", "functionName": "Fn"},
                "app/Gone": {"sha256": "s3", "functionName": "GoneFn"},
                "wear/Y": {"sha256": "s2", "functionName": "WearFn"},
            },
            scope="app",
        )
        self.assertIn("### Removed", out)
        self.assertIn("GoneFn", out)
        self.assertNotIn("WearFn", out)
        self.assertIn("Change-scoped run", out)

    def test_in_scope_removal_detected_with_module_field(self):
        # Baselines written after `module` was persisted use the field directly.
        out = self._run(
            {"previews": [_entry(id="X", module="app", sha="s1", png="/p.png")]},
            {
                "app/X": {"sha256": "s1", "functionName": "Fn", "module": "app"},
                "app/Gone": {"sha256": "s3", "functionName": "GoneFn", "module": "app"},
                "wear/Y": {"sha256": "s2", "functionName": "WearFn", "module": "wear"},
            },
            scope="app",
        )
        self.assertIn("### Removed", out)
        self.assertIn("GoneFn", out)
        self.assertNotIn("WearFn", out)

    def test_scope_accepts_colon_prefixed_csv(self):
        out = self._run(
            {"previews": [_entry(id="X", module="samples:app", sha="s1", png="/p.png")]},
            {
                "samples:app/X": {"sha256": "s1", "functionName": "Fn"},
                "samples:wear/Y": {"sha256": "s2", "functionName": "WearFn"},
            },
            scope=":samples:app, :samples:phone",
        )
        self.assertNotIn("### Removed", out)
        self.assertIn("No visual changes detected.", out)

    def test_changes_inside_scope_carry_scope_note(self):
        out = self._run(
            {"previews": [_entry(id="X", module="app", sha="new", png="/p.png")]},
            {
                "app/X": {"sha256": "old", "functionName": "Fn"},
                "wear/Y": {"sha256": "s2", "functionName": "WearFn"},
            },
            scope="app",
        )
        self.assertIn("### Changed", out)
        self.assertNotIn("### Removed", out)
        self.assertIn("Change-scoped run", out)

    def test_generate_persists_module_in_baselines(self):
        # New baselines carry `module` explicitly so future readers don't
        # need the key parse (old baselines still go through it).
        import io
        import contextlib
        from types import SimpleNamespace

        cli_path = self.tmp / "cli.json"
        png = self.tmp / "p.png"
        png.write_bytes(b"png")
        cli_path.write_text(json.dumps(
            {"previews": [_entry(id="X", module="app", sha="s1", png=str(png))]}
        ))
        out_dir = self.tmp / "out"
        with contextlib.redirect_stdout(io.StringIO()):
            cp.cmd_generate(SimpleNamespace(
                cli_json=str(cli_path),
                output_dir=str(out_dir),
                repo="owner/repo",
                branch="compose-preview/main",
            ))
        baselines = json.loads((out_dir / "baselines.json").read_text())
        self.assertEqual(baselines["app/X"]["module"], "app")


class PartialRenderGuardTest(unittest.TestCase):
    """A render that produces far fewer entries than the baseline is far more
    likely truncated than a PR that deleted that many previews. The comparator
    must suppress the Removed section and warn loudly instead of reporting
    e.g. `Removed (315 variants)` on a PR that deleted nothing (issue #2949)."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, scope: str | None = None) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                scope_modules=scope,
            ))
        return buf.getvalue()

    @staticmethod
    def _baselines(n: int) -> dict:
        return {f"app/P{i}": {"sha256": "s", "functionName": f"Fn{i}", "module": "app"}
                for i in range(n)}

    def test_truncated_render_warns_instead_of_removing(self):
        # Baseline has 12 in-scope previews; this run produced only 2 — the
        # other 10 are missing because the render was truncated, not deleted.
        out = self._run(
            {"previews": [
                _entry(id="P0", module="app", function="Fn0", sha="s", png="/p0.png"),
                _entry(id="P1", module="app", function="Fn1", sha="s", png="/p1.png"),
            ]},
            self._baselines(12),
        )
        # No confirmed "### Removed" heading...
        self.assertNotIn("### Removed", out)
        self.assertIn("[!CAUTION]", out)
        self.assertIn("10 are missing", out)
        # ...but the missing entries are still surfaced, relabelled unverified,
        # so a genuine large deletion is never permanently hidden.
        self.assertIn("unverified", out)
        self.assertIn("Missing this run", out)
        self.assertIn("`Fn5`", out)
        # Never collapses to the no-op sentinel — the warning must post.
        self.assertNotIn("No visual changes detected.", out)

    def test_genuine_single_deletion_still_reports_removed(self):
        # Baseline of 12; 11 rendered, 1 genuinely deleted — well under the
        # partial-render threshold, so the Removed section stands.
        current = [
            _entry(id=f"P{i}", module="app", function=f"Fn{i}", sha="s", png=f"/p{i}.png")
            for i in range(11)
        ]
        out = self._run({"previews": current}, self._baselines(12))
        self.assertIn("### Removed (1 variant(s))", out)
        self.assertIn("~`Fn11`~", out)
        self.assertNotIn("[!CAUTION]", out)

    def test_small_baseline_does_not_trip_the_guard(self):
        # A tiny module deleting its only two previews is a legitimate 100%
        # removal that must still surface as Removed, not a false partial-render
        # warning — the guard has an absolute floor below which it never fires.
        out = self._run(
            {"previews": [_entry(id="P0", module="app", function="Fn0", sha="s", png="/p0.png")]},
            {f"app/P{i}": {"sha256": "s", "functionName": f"Fn{i}", "module": "app"}
             for i in range(3)},
        )
        self.assertIn("### Removed", out)
        self.assertNotIn("[!CAUTION]", out)


class MultiCaptureLoadTest(unittest.TestCase):
    """`@ScrollingPreview(modes = [TOP, END])` / time fan-out: one preview
    must surface as one row per capture so each PNG shows up in the diff."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _write(self, name: str, payload) -> Path:
        p = self.tmp / name
        p.write_text(json.dumps(payload))
        return p

    def test_multi_capture_preview_expands_to_one_row_per_capture(self):
        # TOP + END scroll fan-out — two captures under one preview id.
        path = self._write("e.json", {
            "previews": [_entry(
                id="Scroll", function="ScrollFn", png="/top.png", sha="top-sha",
                captures=[
                    _capture(png="/top.png", sha="top-sha",
                             scroll={"mode": "TOP"}),
                    _capture(png="/end.png", sha="end-sha",
                             scroll={"mode": "END"}),
                ],
            )],
        })
        out = cp.load_cli_output(path)

        # Two rows: first keeps the bare key for back-compat with existing
        # baselines; the second slots in as #1.
        self.assertEqual(set(out), {"app/Scroll", "app/Scroll#1"})

        first = out["app/Scroll"]
        self.assertEqual(first["sha256"], "top-sha")
        self.assertEqual(first["captureLabel"], "scroll top")
        self.assertEqual(first["renderBasename"], "top.png")

        second = out["app/Scroll#1"]
        self.assertEqual(second["sha256"], "end-sha")
        self.assertEqual(second["captureLabel"], "scroll end")
        self.assertEqual(second["renderBasename"], "end.png")

    def test_time_and_scroll_cross_product_carries_both_dimensions(self):
        # Combined time × scroll dimension: two captures, each with both
        # an advanceTimeMillis and a scroll. captureLabel joins them.
        path = self._write("cross.json", {
            "previews": [_entry(
                id="Cross", function="CrossFn", png="/a.png", sha="a",
                captures=[
                    _capture(png="/a.png", sha="a",
                             advanceTimeMillis=500, scroll={"mode": "END"}),
                ],
            )],
        })
        out = cp.load_cli_output(path)
        self.assertEqual(out["app/Cross"]["captureLabel"], "500ms \u00B7 scroll end")

    def test_legacy_entry_without_captures_still_loads_as_one_row(self):
        # Pre-fan-out CLI (no `captures[]` field) falls back to the
        # top-level sha/png so the action keeps working against older
        # CLI tarballs pinned in CI matrices.
        path = self._write("legacy.json", {
            "previews": [_entry(id="Flat", png="/f.png", sha="s")],
        })
        out = cp.load_cli_output(path)
        self.assertEqual(set(out), {"app/Flat"})
        self.assertEqual(out["app/Flat"]["captureLabel"], "")
        self.assertEqual(out["app/Flat"]["renderBasename"], "f.png")


class CaptureLabelTest(unittest.TestCase):
    """Helper that builds the per-capture dimension label."""

    def test_static_capture_has_empty_label(self):
        self.assertEqual(cp._capture_label({"advanceTimeMillis": None, "scroll": None}), "")

    def test_time_only(self):
        self.assertEqual(cp._capture_label({"advanceTimeMillis": 500, "scroll": None}), "500ms")

    def test_parameter_label_combines_with_other_dimensions(self):
        self.assertEqual(
            cp._capture_label({
                "parameterLabel": "parameter 2",
                "advanceTimeMillis": 500,
                "scroll": None,
            }),
            "parameter 2 \u00B7 500ms",
        )

    def test_scroll_only(self):
        self.assertEqual(
            cp._capture_label({"advanceTimeMillis": None, "scroll": {"mode": "LONG"}}),
            "scroll long",
        )

    def test_time_and_scroll_joined_with_middle_dot(self):
        self.assertEqual(
            cp._capture_label({"advanceTimeMillis": 200, "scroll": {"mode": "END"}}),
            "200ms \u00B7 scroll end",
        )


class MultiCaptureGenerateTest(unittest.TestCase):
    """`generate` mode must copy every capture (not just the first) onto
    the baseline branch so PR compares can pair them up by basename."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

        self.top_png = self.tmp / "S_SCROLL_top.png"
        self.top_png.write_bytes(b"top-bytes")
        self.end_png = self.tmp / "S_SCROLL_end.png"
        self.end_png.write_bytes(b"end-bytes")

        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps({
            "previews": [_entry(
                id="S", module="m", function="Fn",
                png=str(self.top_png), sha="top-sha",
                captures=[
                    _capture(png=str(self.top_png), sha="top-sha",
                             scroll={"mode": "TOP"}),
                    _capture(png=str(self.end_png), sha="end-sha",
                             scroll={"mode": "END"}),
                ],
            )],
        }))
        self.out = self.tmp / "out"

    def test_copies_each_capture_under_its_renderer_basename(self):
        from types import SimpleNamespace
        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
        ))
        self.assertEqual(rc, 0)

        # Both captures land on disk; neither collides on `<id>.png`.
        copied = sorted(p.name for p in (self.out / "renders" / "m").iterdir())
        self.assertEqual(copied, ["S_SCROLL_end.png", "S_SCROLL_top.png"])

        # Baselines keyed per-capture; both carry their renderBasename
        # so a later compare run can build raw-GitHub URLs correctly.
        baselines = json.loads((self.out / "baselines.json").read_text())
        self.assertEqual(set(baselines), {"m/S", "m/S#1"})
        self.assertEqual(baselines["m/S"]["renderBasename"], "S_SCROLL_top.png")
        self.assertEqual(baselines["m/S#1"]["renderBasename"], "S_SCROLL_end.png")

        # README rows include the capture label so the gallery distinguishes
        # the top frame from the end frame visually.
        readme = (self.out / "README.md").read_text()
        self.assertIn("Fn \u00B7 scroll top", readme)
        self.assertIn("Fn \u00B7 scroll end", readme)

    def test_parameter_fanout_rows_include_their_distinct_labels(self):
        from types import SimpleNamespace
        self.cli_path.write_text(json.dumps({
            "previews": [_entry(
                id="Widget", module="wear-widget", function="WidgetPreview",
                png=str(self.top_png), sha="zero-sha",
                captures=[
                    _capture(
                        png=str(self.top_png),
                        sha="zero-sha",
                        parameterLabel="parameter 0",
                    ),
                    _capture(
                        png=str(self.end_png),
                        sha="one-sha",
                        parameterLabel="parameter 1",
                    ),
                ],
            )],
        }))

        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
        ))
        self.assertEqual(rc, 0)

        readme = (self.out / "README.md").read_text()
        self.assertIn("WidgetPreview \u00B7 parameter 0", readme)
        self.assertIn("WidgetPreview \u00B7 parameter 1", readme)


class MultiCaptureCopyChangedTest(unittest.TestCase):
    """`copy-changed` mode must diff per-capture so a regression on only
    the END frame copies just the END PNG, not the (unchanged) TOP PNG."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

        self.top_png = self.tmp / "S_SCROLL_top.png"
        self.top_png.write_bytes(b"top-bytes")
        self.end_png = self.tmp / "S_SCROLL_end.png"
        self.end_png.write_bytes(b"end-bytes")

        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps({
            "previews": [_entry(
                id="S", module="m", function="Fn",
                png=str(self.top_png), sha="top-sha",
                captures=[
                    _capture(png=str(self.top_png), sha="top-sha",
                             scroll={"mode": "TOP"}),
                    _capture(png=str(self.end_png), sha="new-end-sha",
                             scroll={"mode": "END"}),
                ],
            )],
        }))
        self.baselines = self.tmp / "baselines.json"
        self.baselines.write_text(json.dumps({
            "m/S": {"sha256": "top-sha", "functionName": "Fn"},
            "m/S#1": {"sha256": "old-end-sha", "functionName": "Fn"},
        }))
        self.out_dir = self.tmp / "out"

    def test_only_the_changed_capture_gets_copied(self):
        from types import SimpleNamespace
        rc = cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(self.cli_path),
            baselines=str(self.baselines),
            output_dir=str(self.out_dir),
        ))
        self.assertEqual(rc, 0)

        copied = sorted(p.name for p in (self.out_dir / "renders" / "m").iterdir())
        self.assertEqual(copied, ["S_SCROLL_end.png"])


class MultiCaptureCompareTest(unittest.TestCase):
    """Compare markdown must link every capture of a multi-capture preview
    — the original regression that prompted this change."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
            ))
        return buf.getvalue()

    def test_new_multi_capture_preview_links_every_variant(self):
        # Preview didn't exist in the baseline — both captures should appear,
        # the hero inline and the others as linked variants.
        out = self._run(
            {"previews": [_entry(
                id="Scroll", function="ScrollFn",
                png="/t.png", sha="top-sha",
                captures=[
                    _capture(png="/S_SCROLL_top.png", sha="top-sha",
                             scroll={"mode": "TOP"}),
                    _capture(png="/S_SCROLL_end.png", sha="end-sha",
                             scroll={"mode": "END"}),
                ],
            )]},
            {},
        )
        self.assertIn("### New (2 variant(s) across 1 function(s))", out)
        # Hero image: first capture's basename.
        self.assertIn("S_SCROLL_top.png", out)
        # Second capture rendered as a variant link with its label.
        self.assertIn("[scroll end]", out)
        self.assertIn("S_SCROLL_end.png", out)


class ABTestConfigTest(unittest.TestCase):
    """`ABTestConfig.load` + matching are the gate for the side-by-side path."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _write(self, payload) -> Path:
        p = self.tmp / "abtest.json"
        p.write_text(json.dumps(payload))
        return p

    def test_missing_file_is_empty_config(self):
        cfg = cp.ABTestConfig.load(self.tmp / "nope.json")
        self.assertFalse(cfg)
        self.assertIsNone(cfg.match("app", "Fn"))

    def test_malformed_and_non_dict_degrade_to_empty(self):
        bad = self.tmp / "bad.json"
        bad.write_text("not json {{")
        self.assertFalse(cp.ABTestConfig.load(bad))
        arr = self.tmp / "arr.json"
        arr.write_text("[]")
        self.assertFalse(cp.ABTestConfig.load(arr))

    def test_groups_need_function_and_two_variants(self):
        cfg = cp.ABTestConfig.load(self._write({"groups": [
            {"function": "OnlyOne", "variants": ["A"]},          # too few
            {"variants": ["A", "B"]},                            # no function
            {"function": "Good", "variants": ["A", "B"]},        # kept
        ]}))
        self.assertIsNone(cfg.match("app", "OnlyOne"))
        self.assertIsNotNone(cfg.match("app", "Good"))

    def test_module_pin_scopes_the_match(self):
        cfg = cp.ABTestConfig.load(self._write({"groups": [
            {"function": "Fn", "module": "app", "variants": ["A", "B"]},
        ]}))
        self.assertIsNotNone(cfg.match("app", "Fn"))
        self.assertIsNone(cfg.match("lib", "Fn"))

    def test_unpinned_module_matches_any(self):
        cfg = cp.ABTestConfig.load(self._write({"groups": [
            {"function": "Fn", "variants": ["A", "B"]},
        ]}))
        self.assertIsNotNone(cfg.match("anything", "Fn"))

    def test_row_matches_variant_by_suffix_and_fallbacks(self):
        self.assertTrue(cp._row_matches_variant({"previewId": "K.Fn_Control"}, "Control"))
        self.assertTrue(cp._row_matches_variant({"previewId": "K.Fn_PARAM_0"}, "PARAM_0"))
        self.assertTrue(cp._row_matches_variant({"previewId": "K.Fn_Treatment"}, "K.Fn_Treatment"))
        self.assertFalse(cp._row_matches_variant({"previewId": "K.Fn_Control"}, "Treatment"))


class ABCompareTest(unittest.TestCase):
    """End-to-end: an A/B group renders a side-by-side table instead of the
    hero+links treatment, and only when at least one variant diffed."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, ab_config) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))
        ab_path = self.tmp / "abtest.json"
        ab_path.write_text(json.dumps(ab_config))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                ab_config=str(ab_path),
            ))
        return buf.getvalue()

    def _two_variant_payload(self, control_sha, treatment_sha):
        return {"previews": [
            _entry(id="K.ButtonPreview_Control", function="ButtonPreview",
                   png="/Control.png", sha=control_sha),
            _entry(id="K.ButtonPreview_Treatment", function="ButtonPreview",
                   png="/Treatment.png", sha=treatment_sha),
        ]}

    def test_changed_variant_promotes_group_to_side_by_side(self):
        out = self._run(
            self._two_variant_payload("ctrl-sha", "new-treat-sha"),
            {
                "app/K.ButtonPreview_Control": {"sha256": "ctrl-sha", "functionName": "ButtonPreview"},
                "app/K.ButtonPreview_Treatment": {"sha256": "old-treat-sha", "functionName": "ButtonPreview"},
            },
            {"groups": [{"function": "ButtonPreview",
                         "variants": ["Control", "Treatment"],
                         "label": "Button copy"}]},
        )
        # Side-by-side section header + both variant columns in one table row.
        self.assertIn("### A/B Comparisons (1 group(s))", out)
        self.assertIn("**Button copy** — `ButtonPreview` (app)", out)
        self.assertIn("| | Control | Treatment |", out)
        self.assertIn("| Before |", out)
        self.assertIn("| After |", out)
        # Both Before (base ref) and After (head ref) images resolve.
        self.assertIn("raw.githubusercontent.com/owner/repo/deadbeef/renders/app/Control.png", out)
        self.assertIn("raw.githubusercontent.com/owner/repo/cafef00d/renders/app/Treatment.png", out)
        # Only the diffed variant is flagged.
        self.assertIn("Changed: `Treatment`.", out)
        # The A/B rows are NOT also listed in the standard Changed section.
        self.assertNotIn("### Changed", out)
        # Regression: the unchanged companion (Control) is never staged to the
        # head renders branch by `copy-changed`, so its "After" cell must point
        # at the baseline ref, not the head ref (which would 404 / broken-image).
        self.assertNotIn(
            "raw.githubusercontent.com/owner/repo/cafef00d/renders/app/Control.png", out
        )

    def test_unchanged_group_is_not_promoted_and_stays_silent(self):
        # No variant changed → group drops out, comment is the empty-diff
        # sentinel so the action's no-op gate keeps it off the PR.
        out = self._run(
            self._two_variant_payload("ctrl-sha", "treat-sha"),
            {
                "app/K.ButtonPreview_Control": {"sha256": "ctrl-sha", "functionName": "ButtonPreview"},
                "app/K.ButtonPreview_Treatment": {"sha256": "treat-sha", "functionName": "ButtonPreview"},
            },
            {"groups": [{"function": "ButtonPreview", "variants": ["Control", "Treatment"]}]},
        )
        self.assertNotIn("A/B Comparisons", out)
        self.assertIn("No visual changes detected.", out)

    def test_new_ab_group_has_no_before_row(self):
        # Brand-new function (no baseline at all) → After-only table.
        out = self._run(
            self._two_variant_payload("ctrl-sha", "treat-sha"),
            {},
            {"groups": [{"function": "ButtonPreview", "variants": ["Control", "Treatment"]}]},
        )
        self.assertIn("### A/B Comparisons (1 group(s))", out)
        self.assertNotIn("| Before |", out)
        self.assertIn("| After |", out)
        self.assertIn("Changed: `Control`, `Treatment`.", out)

    def test_unchanged_companion_after_cell_uses_baseline_ref(self):
        # Control unchanged, Treatment changed. The "After" row must show both
        # columns: Treatment from the head ref (staged by copy-changed) and
        # Control from the baseline ref (unchanged renders are never pushed to
        # the head branch, so linking them there would be a broken image).
        out = self._run(
            self._two_variant_payload("ctrl-sha", "new-treat-sha"),
            {
                "app/K.ButtonPreview_Control": {"sha256": "ctrl-sha", "functionName": "ButtonPreview"},
                "app/K.ButtonPreview_Treatment": {"sha256": "old-treat-sha", "functionName": "ButtonPreview"},
            },
            {"groups": [{"function": "ButtonPreview", "variants": ["Control", "Treatment"]}]},
        )
        after_row = next(ln for ln in out.splitlines() if ln.startswith("| After |"))
        # Treatment changed → head ref; Control unchanged → baseline ref.
        self.assertIn(
            "raw.githubusercontent.com/owner/repo/cafef00d/renders/app/Treatment.png", after_row
        )
        self.assertIn(
            "raw.githubusercontent.com/owner/repo/deadbeef/renders/app/Control.png", after_row
        )
        self.assertNotIn(
            "raw.githubusercontent.com/owner/repo/cafef00d/renders/app/Control.png", after_row
        )

    def test_no_config_keeps_legacy_hero_plus_links(self):
        # Without an A/B config the same two variants collapse to the
        # historical hero + "Other variants" layout.
        from types import SimpleNamespace
        import io, contextlib
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(self._two_variant_payload("ctrl-sha", "new-treat-sha")))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps({
            "app/K.ButtonPreview_Control": {"sha256": "old1", "functionName": "ButtonPreview"},
            "app/K.ButtonPreview_Treatment": {"sha256": "old2", "functionName": "ButtonPreview"},
        }))
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path), baselines=str(bl_path),
                repo="owner/repo", base_ref="deadbeef", head_ref="cafef00d",
            ))
        out = buf.getvalue()
        self.assertNotIn("A/B Comparisons", out)
        self.assertIn("### Changed", out)


class ABGenerateGalleryTest(unittest.TestCase):
    """`generate` renders A/B groups side-by-side at the top of the module
    section and drops them from the standard per-preview table."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        self.control = self.tmp / "Control.png"
        self.control.write_bytes(b"control-bytes")
        self.treatment = self.tmp / "Treatment.png"
        self.treatment.write_bytes(b"treatment-bytes")
        self.plain = self.tmp / "Plain.png"
        self.plain.write_bytes(b"plain-bytes")

        self.cli_path = self.tmp / "cli.json"
        self.cli_path.write_text(json.dumps({"previews": [
            _entry(id="K.ButtonPreview_Control", module="app", function="ButtonPreview",
                   png=str(self.control), sha="c"),
            _entry(id="K.ButtonPreview_Treatment", module="app", function="ButtonPreview",
                   png=str(self.treatment), sha="t"),
            _entry(id="K.OtherPreview", module="app", function="OtherPreview",
                   png=str(self.plain), sha="p"),
        ]}))
        self.out = self.tmp / "out"
        self.ab_path = self.tmp / "abtest.json"
        self.ab_path.write_text(json.dumps({"groups": [
            {"function": "ButtonPreview", "variants": ["Control", "Treatment"]},
        ]}))

    def test_gallery_promotes_ab_group_and_keeps_others_in_table(self):
        from types import SimpleNamespace
        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli_path),
            output_dir=str(self.out),
            repo="owner/repo",
            branch="compose-preview/main",
            prior_baselines=None,
            prior_renders=None,
            ab_config=str(self.ab_path),
        ))
        self.assertEqual(rc, 0)
        readme = (self.out / "README.md").read_text()
        # A/B side-by-side block with both variants as columns.
        self.assertIn("### A/B: `ButtonPreview`", readme)
        self.assertIn("| Control | Treatment |", readme)
        # The non-A/B preview still appears in the standard table.
        self.assertIn("`OtherPreview`", readme)
        # `ButtonPreview` appears only in the A/B heading, never as a
        # standard per-preview table row (the variants were promoted).
        self.assertEqual(readme.count("`ButtonPreview`"), 1)
        self.assertNotIn("| `ButtonPreview` |", readme)


def _resource_envelope(*resources: dict) -> dict:
    """Wrap one or more `resources` entries in the
    `compose-preview-show-resources/v1` envelope shape the CLI emits."""
    return {
        "schema": "compose-preview-show-resources/v1",
        "resources": list(resources),
        "counts": None,
        "manifestReferences": [],
    }


def _resource_entry(*, id: str, module: str, type: str = "VECTOR",
                    captures: list) -> dict:
    """Build a `ResourcePreviewResult`-shaped dict for the envelope."""
    return {
        "id": id,
        "module": module,
        "type": type,
        "sourceFiles": {},
        "captures": captures,
    }


def _resource_capture(*, render_output: str, png_path: str | None,
                      sha256: str | None,
                      qualifiers: str | None = None,
                      shape: str | None = None,
                      shape_sheet: bool = False) -> dict:
    """Build a `ResourceCaptureResult`-shaped dict for the envelope."""
    return {
        "variant": {"qualifiers": qualifiers, "shape": shape, "shapeSheet": shape_sheet},
        "renderOutput": render_output,
        "pngPath": png_path,
        "sha256": sha256,
        "changed": None,
    }


class GenerateResourcesTests(unittest.TestCase):
    """`cmd_generate_resources` reads `compose-preview show-resources --json`
    output and stages the rendered PNGs / GIFs into
    `<output>/renders/<module>/resources/...`."""

    def setUp(self) -> None:
        self.tmp = tempfile.mkdtemp()
        self.tmp_path = Path(self.tmp)
        self.png_root = self.tmp_path / "renders"
        self.png_root.mkdir()
        self.output = self.tmp_path / "out"
        self.cli_json = self.tmp_path / "_resources.json"

    def tearDown(self) -> None:
        shutil.rmtree(self.tmp)

    def _stage_png(self, relative: str, content: bytes) -> Path:
        """Drop a fixture PNG on disk and return its absolute path — mirrors
        what the CLI emits as `pngPath` for a real render."""
        target = self.png_root / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
        return target

    def _write_envelope(self, *resources: dict) -> None:
        self.cli_json.write_text(json.dumps(_resource_envelope(*resources)))

    def _run(self) -> int:
        from types import SimpleNamespace
        return cp.cmd_generate_resources(SimpleNamespace(
            cli_json=str(self.cli_json),
            output_dir=str(self.output),
        ))

    def test_no_manifests_is_a_clean_noop(self) -> None:
        # Empty envelope (the CLI's "no Android modules" output).
        self._write_envelope()
        self.assertEqual(self._run(), 0)
        # Output dir shouldn't be created when there's nothing to do — keeps
        # the baselines tree byte-identical for projects that don't write XML
        # resources.
        self.assertFalse(self.output.exists())

    def test_translates_gradle_module_path_to_filesystem_layout(self) -> None:
        """The CLI emits `module: "samples:android"` (gradle path); the
        baselines tree wants `samples/android` so `renders/<module>/...`
        resolves to a real directory tree on the GitHub-served raw URLs."""
        png = self._stage_png("ic_logo_xhdpi.png", b"vector-bytes")
        self._write_envelope(_resource_entry(
            id="drawable/ic_logo", module="samples:android",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ic_logo_xhdpi.png",
                png_path=str(png), sha256="abc", qualifiers="xhdpi",
            )],
        ))
        self.assertEqual(self._run(), 0)
        baselines_file = self.output / "resource-baselines.json"
        self.assertTrue(baselines_file.exists())
        baselines = json.loads(baselines_file.read_text())
        first_key = next(iter(baselines))
        self.assertTrue(
            first_key.startswith("samples/android::"),
            f"expected 'samples/android::' prefix, got {first_key!r}",
        )

    def test_copies_pngs_and_writes_resource_baselines_json(self) -> None:
        png = self._stage_png("ic_logo_xhdpi.png", b"png-bytes")
        self._write_envelope(_resource_entry(
            id="drawable/ic_logo", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ic_logo_xhdpi.png",
                png_path=str(png), sha256="abc", qualifiers="xhdpi",
            )],
        ))

        self.assertEqual(self._run(), 0)

        # PNG copied to the canonical baselines layout — the leading
        # `renders/` of the manifest's `renderOutput` is absorbed into the
        # destination root so it doesn't double-up.
        dest = self.output / "renders" / "app" / "resources" / "drawable" / "ic_logo_xhdpi.png"
        self.assertTrue(dest.exists())
        self.assertEqual(dest.read_bytes(), b"png-bytes")

        baselines = json.loads((self.output / "resource-baselines.json").read_text())
        self.assertEqual(len(baselines), 1)
        key = next(iter(baselines))
        self.assertIn("app::drawable/ic_logo::renders/resources/drawable/ic_logo_xhdpi.png", key)
        entry = baselines[key]
        self.assertEqual(entry["resourceId"], "drawable/ic_logo")
        self.assertEqual(entry["resourceType"], "VECTOR")
        self.assertEqual(entry["qualifiers"], "xhdpi")
        self.assertIsNone(entry["shape"])
        self.assertEqual(entry["renderBasename"], "resources/drawable/ic_logo_xhdpi.png")

    def test_skips_captures_whose_pngs_arent_in_envelope(self) -> None:
        # CLI emits null pngPath/sha256 when discovery saw the resource but
        # the renderer didn't produce a PNG (capture too expensive, error,
        # etc.). The successful-renders side of the baseline is empty (we
        # have no PNG to record), but the failure is surfaced in the README
        # so reviewers can see which resources flaked. `resource-baselines.json`
        # is still written so the next run has a stable target to diff against.
        self._write_envelope(_resource_entry(
            id="drawable/ghost", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ghost_xhdpi.png",
                png_path=None, sha256=None, qualifiers="xhdpi",
            )],
        ))
        self.assertEqual(self._run(), 0)
        baselines_path = self.output / "resource-baselines.json"
        self.assertTrue(baselines_path.exists())
        self.assertEqual(json.loads(baselines_path.read_text()), {})
        readme = (self.output / "README.md").read_text()
        self.assertIn("Resource Render Failures", readme)
        self.assertIn("drawable/ghost", readme)

    def test_records_adaptive_icon_shape_per_capture(self) -> None:
        circle = self._stage_png("ic_launcher_xhdpi_SHAPE_circle.png", b"circle")
        legacy = self._stage_png("ic_launcher_xhdpi_LEGACY.png", b"legacy")
        self._write_envelope(_resource_entry(
            id="mipmap/ic_launcher", module="app", type="ADAPTIVE_ICON",
            captures=[
                _resource_capture(
                    render_output="renders/resources/mipmap/ic_launcher_xhdpi_SHAPE_circle.png",
                    png_path=str(circle), sha256="c1",
                    qualifiers="xhdpi", shape="CIRCLE",
                ),
                _resource_capture(
                    render_output="renders/resources/mipmap/ic_launcher_xhdpi_LEGACY.png",
                    png_path=str(legacy), sha256="l1",
                    qualifiers="xhdpi", shape="LEGACY",
                ),
            ],
        ))
        self.assertEqual(self._run(), 0)
        baselines = json.loads((self.output / "resource-baselines.json").read_text())
        shapes = sorted(entry["shape"] for entry in baselines.values())
        self.assertEqual(shapes, ["CIRCLE", "LEGACY"])

    def test_appends_resource_section_to_existing_readme(self) -> None:
        # Simulate `cmd_generate` having already written a composable README.
        self.output.mkdir()
        (self.output / "README.md").write_text("# Preview Baselines\n\n## sample-android\n\n…\n")
        png = self._stage_png("ic_logo_xhdpi.png", b"png")
        self._write_envelope(_resource_entry(
            id="drawable/ic_logo", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ic_logo_xhdpi.png",
                png_path=str(png), sha256="abc", qualifiers="xhdpi",
            )],
        ))
        self.assertEqual(self._run(), 0)
        readme = (self.output / "README.md").read_text()
        # Original composable section preserved.
        self.assertIn("## sample-android", readme)
        # Resource section appended.
        self.assertIn("## Android XML Resource Previews", readme)
        self.assertIn("`drawable/ic_logo`", readme)
        self.assertIn("VECTOR", readme)

    def test_missing_envelope_file_is_a_clean_noop(self) -> None:
        # The action's `> _resources.json 2>/dev/null || true` redirect
        # truncates to 0 bytes if the CLI fails. Treat as no entries.
        self.cli_json.write_text("")
        self.assertEqual(self._run(), 0)
        self.assertFalse(self.output.exists())


class CopyChangedResourcesTests(unittest.TestCase):
    """`cmd_copy_changed_resources` mirrors `cmd_copy_changed` for resource
    captures: reads `compose-preview show-resources --json`, compares each
    capture's sha256 against the prior baseline, and copies new/changed
    entries into `<output>/renders/<module>/...`."""

    def setUp(self) -> None:
        self.tmp = tempfile.mkdtemp()
        self.tmp_path = Path(self.tmp)
        self.png_root = self.tmp_path / "renders"
        self.png_root.mkdir()
        self.output = self.tmp_path / "out"
        self.baselines = self.tmp_path / "resource-baselines.json"
        self.cli_json = self.tmp_path / "_resources.json"

    def tearDown(self) -> None:
        shutil.rmtree(self.tmp)

    def _stage_png(self, relative: str, content: bytes) -> Path:
        target = self.png_root / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
        return target

    def _write_envelope(self, *resources: dict) -> None:
        self.cli_json.write_text(json.dumps(_resource_envelope(*resources)))

    def _run(self) -> int:
        from types import SimpleNamespace
        return cp.cmd_copy_changed_resources(SimpleNamespace(
            cli_json=str(self.cli_json),
            baselines=str(self.baselines),
            output_dir=str(self.output),
        ))

    def test_copies_only_new_or_changed_pngs(self) -> None:
        # Three captures: one matches baseline (skip), one differs (changed,
        # copy), one is absent from baseline (new, copy).
        same = self._stage_png("same_xhdpi.png", b"same")
        changed = self._stage_png("changed_xhdpi.png", b"NEW-CONTENT")
        new = self._stage_png("new_xhdpi.png", b"new")
        same_sha = cp.sha256(same)

        self._write_envelope(
            _resource_entry(id="drawable/same", module="app", captures=[_resource_capture(
                render_output="renders/resources/drawable/same_xhdpi.png",
                png_path=str(same), sha256=same_sha, qualifiers="xhdpi",
            )]),
            _resource_entry(id="drawable/changed", module="app", captures=[_resource_capture(
                render_output="renders/resources/drawable/changed_xhdpi.png",
                png_path=str(changed), sha256="NEW-SHA", qualifiers="xhdpi",
            )]),
            _resource_entry(id="drawable/new", module="app", captures=[_resource_capture(
                render_output="renders/resources/drawable/new_xhdpi.png",
                png_path=str(new), sha256="brand-new-sha", qualifiers="xhdpi",
            )]),
        )
        self.baselines.write_text(json.dumps({
            "app::drawable/same::renders/resources/drawable/same_xhdpi.png": {
                "sha256": same_sha,
                "renderBasename": "resources/drawable/same_xhdpi.png",
            },
            "app::drawable/changed::renders/resources/drawable/changed_xhdpi.png": {
                "sha256": "OLD-SHA",
                "renderBasename": "resources/drawable/changed_xhdpi.png",
            },
        }))

        self.assertEqual(self._run(), 0)
        # Only `changed` and `new` should be copied.
        copied = sorted(p.name for p in (self.output / "renders" / "app" / "resources" / "drawable").iterdir())
        self.assertEqual(copied, ["changed_xhdpi.png", "new_xhdpi.png"])

    def test_no_resources_is_a_clean_noop(self) -> None:
        self._write_envelope()
        self.assertEqual(self._run(), 0)
        self.assertFalse(self.output.exists())


class CompareResourcesTests(unittest.TestCase):
    """`cmd_compare_resources` emits a "Resource Changes" markdown section
    against `compose-preview show-resources --json` + `resource-baselines.json`.
    Empty stdout when no diff is detected."""

    def setUp(self) -> None:
        self.tmp = tempfile.mkdtemp()
        self.tmp_path = Path(self.tmp)
        self.png_root = self.tmp_path / "renders"
        self.png_root.mkdir()
        self.baselines = self.tmp_path / "resource-baselines.json"
        self.cli_json = self.tmp_path / "_resources.json"

    def tearDown(self) -> None:
        shutil.rmtree(self.tmp)

    def _stage_png(self, relative: str, content: bytes) -> Path:
        target = self.png_root / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)
        return target

    def _write_envelope(self, *resources: dict) -> None:
        self.cli_json.write_text(json.dumps(_resource_envelope(*resources)))

    def _run(self, base_ref: str = "deadbeef", head_ref: str = "cafef00d",
             scope: str | None = None) -> str:
        import io, contextlib
        from types import SimpleNamespace
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare_resources(SimpleNamespace(
                cli_json=str(self.cli_json),
                baselines=str(self.baselines),
                repo="owner/repo",
                base_ref=base_ref,
                head_ref=head_ref,
                scope_modules=scope,
            ))
        return buf.getvalue()

    def test_emits_resource_changes_section_for_changed_capture(self) -> None:
        png = self._stage_png("ic_logo_xhdpi.png", b"NEW")
        self._write_envelope(_resource_entry(
            id="drawable/ic_logo", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ic_logo_xhdpi.png",
                png_path=str(png), sha256="NEW-SHA", qualifiers="xhdpi",
            )],
        ))
        self.baselines.write_text(json.dumps({
            "app::drawable/ic_logo::renders/resources/drawable/ic_logo_xhdpi.png": {
                "sha256": "OLD-SHA",
                "renderBasename": "resources/drawable/ic_logo_xhdpi.png",
            },
        }))
        out = self._run()
        # First line is the dedicated marker so the action's post step can
        # find / patch a sibling sticky comment without colliding with the
        # composable `<!-- preview-diff -->` marker.
        self.assertTrue(out.startswith("<!-- preview-diff-resources -->"))
        self.assertIn("## Resource Changes", out)
        self.assertIn("### Changed (1 variant(s) across 1 resource(s))", out)
        self.assertIn("`drawable/ic_logo`", out)
        # Before/After URLs pinned to the supplied SHAs.
        self.assertIn("/deadbeef/renders/app/resources/drawable/ic_logo_xhdpi.png", out)
        self.assertIn("/cafef00d/renders/app/resources/drawable/ic_logo_xhdpi.png", out)

    def test_groups_adaptive_icon_shapes_under_one_resource_heading(self) -> None:
        # Four shape-mask captures of the same adaptive icon, all changed —
        # they should appear under a single `mipmap/ic_launcher` group, not
        # four separate ones (otherwise the comment drowns the diff).
        captures = []
        for shape in ("CIRCLE", "ROUNDED_SQUARE", "SQUARE", "LEGACY"):
            png = self._stage_png(f"ic_launcher_xhdpi_{shape}.png", shape.encode())
            captures.append(_resource_capture(
                render_output=f"renders/resources/mipmap/ic_launcher_xhdpi_{shape}.png",
                png_path=str(png), sha256=f"NEW-{shape}",
                qualifiers="xhdpi", shape=shape,
            ))
        self._write_envelope(_resource_entry(
            id="mipmap/ic_launcher", module="app", type="ADAPTIVE_ICON",
            captures=captures,
        ))
        self.baselines.write_text(json.dumps({
            f"app::mipmap/ic_launcher::renders/resources/mipmap/ic_launcher_xhdpi_{shape}.png": {
                "sha256": "OLD",
                "renderBasename": f"resources/mipmap/ic_launcher_xhdpi_{shape}.png",
            }
            for shape in ("CIRCLE", "ROUNDED_SQUARE", "SQUARE", "LEGACY")
        }))
        out = self._run()
        # 4 variants but 1 resource group.
        self.assertIn("### Changed (4 variant(s) across 1 resource(s))", out)
        # Other 3 shapes link out as variants under the hero.
        self.assertIn("Other variants:", out)

    def _stage_icon_with_shape_sheet(self) -> list[str]:
        names = ["ic_launcher_xhdpi_LEGACY.png", "ic_launcher_xhdpi_launcher-shapes.png"]
        self._write_envelope(_resource_entry(
            id="mipmap/ic_launcher", module="app", type="ADAPTIVE_ICON",
            captures=[
                _resource_capture(
                    render_output=f"renders/resources/mipmap/{name}",
                    png_path=str(self._stage_png(name, name.encode())), sha256=f"NEW-{name}",
                    qualifiers="xhdpi", shape_sheet=name.endswith("shapes.png"),
                ) for name in names
            ],
        ))
        return names

    def test_changed_shape_sheet_is_shown_wide(self) -> None:
        names = self._stage_icon_with_shape_sheet()
        self.baselines.write_text(json.dumps({
            f"app::mipmap/ic_launcher::renders/resources/mipmap/{name}": {
                "sha256": "OLD", "renderBasename": f"resources/mipmap/{name}",
            } for name in names
        }))
        out = self._run()
        sheet = "renders/app/resources/mipmap/ic_launcher_xhdpi_launcher-shapes.png"
        self.assertIn('LEGACY.png" width="200"', out)
        self.assertRegex(out, rf'<img src="[^"]*/cafef00d/{sheet}" width="800"')
        self.assertRegex(out, rf"\[before\]\([^)]*/deadbeef/{sheet}\)")
        self.assertNotIn("Other variants:", out)

    def test_new_shape_sheet_is_shown_wide(self) -> None:
        self._stage_icon_with_shape_sheet()
        self.baselines.write_text("{}")
        out = self._run()
        self.assertRegex(out, r'launcher-shapes.png" width="800"')
        self.assertNotIn("Variants:", out)

    def test_new_resource_shows_with_after_image(self) -> None:
        png = self._stage_png("new_icon_xhdpi.png", b"hi")
        self._write_envelope(_resource_entry(
            id="drawable/new_icon", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/new_icon_xhdpi.png",
                png_path=str(png), sha256="hello", qualifiers="xhdpi",
            )],
        ))
        self.baselines.write_text("{}")
        out = self._run()
        self.assertIn("### New (1 variant(s) across 1 resource(s))", out)
        self.assertIn("`drawable/new_icon`", out)

    def test_removed_resource_appears_as_strikethrough(self) -> None:
        # Empty CLI envelope — every baseline entry counts as removed.
        self._write_envelope()
        self.baselines.write_text(json.dumps({
            "app::drawable/gone::renders/resources/drawable/gone_xhdpi.png": {
                "sha256": "abc",
                "module": "app",
                "resourceId": "drawable/gone",
                "renderBasename": "resources/drawable/gone_xhdpi.png",
            },
        }))
        out = self._run()
        self.assertIn("### Removed", out)
        self.assertIn("~`drawable/gone`~", out)

    def test_empty_when_nothing_changed(self) -> None:
        # Resource exists, baseline matches → no diff section at all.
        png = self._stage_png("stable_xhdpi.png", b"stable")
        sha = cp.sha256(png)
        self._write_envelope(_resource_entry(
            id="drawable/stable", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/stable_xhdpi.png",
                png_path=str(png), sha256=sha, qualifiers="xhdpi",
            )],
        ))
        self.baselines.write_text(json.dumps({
            "app::drawable/stable::renders/resources/drawable/stable_xhdpi.png": {
                "sha256": sha,
                "renderBasename": "resources/drawable/stable_xhdpi.png",
            },
        }))
        out = self._run()
        self.assertEqual(out, "",
                         "Comment should append nothing when no diff was detected.")

    def test_out_of_scope_resource_baselines_are_not_removed(self) -> None:
        # Render scoped to `app`; the `wear` resource baseline was never
        # rendered this run, so it must not surface as removed. The resource
        # path had no scope guard at all before #2949 — every out-of-scope
        # resource baseline was reported removed on any change-scoped run.
        png = self._stage_png("ic_logo_xhdpi.png", b"NEW")
        self._write_envelope(_resource_entry(
            id="drawable/ic_logo", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/ic_logo_xhdpi.png",
                png_path=str(png), sha256="NEW-SHA", qualifiers="xhdpi",
            )],
        ))
        self.baselines.write_text(json.dumps({
            "app::drawable/ic_logo::renders/resources/drawable/ic_logo_xhdpi.png": {
                "sha256": "OLD-SHA",
                "module": "app",
                "renderBasename": "resources/drawable/ic_logo_xhdpi.png",
            },
            "wear::drawable/watch_face::renders/resources/drawable/watch_face_xhdpi.png": {
                "sha256": "WEAR-SHA",
                "module": "wear",
                "resourceId": "drawable/watch_face",
                "renderBasename": "resources/drawable/watch_face_xhdpi.png",
            },
        }))
        out = self._run(scope="app")
        self.assertIn("### Changed", out)
        self.assertNotIn("### Removed", out)
        self.assertNotIn("watch_face", out)

    def test_out_of_scope_module_parsed_from_key_when_field_absent(self) -> None:
        # Pre-`module`-field resource baselines encode the module only in the
        # `<module>::<id>::<basename>` key — scope filtering must work off it.
        self._write_envelope()  # nothing rendered this run
        self.baselines.write_text(json.dumps({
            "wear::drawable/watch_face::renders/resources/drawable/watch_face_xhdpi.png": {
                "sha256": "WEAR-SHA",
                "renderBasename": "resources/drawable/watch_face_xhdpi.png",
            },
        }))
        out = self._run(scope="app")
        # `wear` is out of scope and carries no `module` field — parsed from
        # the key, filtered out, and the run has nothing to say.
        self.assertEqual(out, "")

    def test_in_scope_resource_deletion_still_reported(self) -> None:
        # A resource genuinely deleted inside a scoped module must still show
        # as removed — scope filtering only spares out-of-scope baselines.
        self._write_envelope()  # the drawable was deleted, nothing rendered
        self.baselines.write_text(json.dumps({
            "app::drawable/gone::renders/resources/drawable/gone_xhdpi.png": {
                "sha256": "abc",
                "module": "app",
                "resourceId": "drawable/gone",
                "renderBasename": "resources/drawable/gone_xhdpi.png",
            },
        }))
        out = self._run(scope="app")
        self.assertIn("### Removed", out)
        self.assertIn("~`drawable/gone`~", out)

    def test_truncated_resource_render_warns_instead_of_removing(self) -> None:
        # Baseline has 12 in-scope resource captures; this run produced only
        # one — the other 11 are missing because the render was truncated, not
        # because 11 resources were deleted. Warn loudly, don't report Removed.
        png = self._stage_png("res0_xhdpi.png", b"NEW")
        self._write_envelope(_resource_entry(
            id="drawable/res0", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/res0_xhdpi.png",
                png_path=str(png), sha256="NEW-SHA", qualifiers="xhdpi",
            )],
        ))
        self.baselines.write_text(json.dumps({
            f"app::drawable/res{i}::renders/resources/drawable/res{i}_xhdpi.png": {
                "sha256": "OLD" if i == 0 else "s",
                "module": "app",
                "resourceId": f"drawable/res{i}",
                "renderBasename": f"resources/drawable/res{i}_xhdpi.png",
            }
            for i in range(12)
        }))
        out = self._run()
        self.assertNotIn("### Removed", out)
        self.assertIn("[!CAUTION]", out)
        self.assertIn("11 are missing", out)
        self.assertIn("resource capture(s)", out)
        # Missing captures stay visible, relabelled unverified.
        self.assertIn("unverified", out)
        self.assertIn("Missing this run", out)
        self.assertIn("drawable/res5", out)


class LoadBaselinesTest(unittest.TestCase):
    """Pins `_load_baselines`'s permissive shape against everything the
    `git show … > file 2>/dev/null || true` redirect in
    `preview-comment/action.yml` can produce."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def test_missing_file_is_empty_dict(self):
        self.assertEqual(cp._load_baselines(self.tmp / "nope.json"), {})

    def test_empty_file_is_empty_dict(self):
        # The original failure mode: bash `> file 2>/dev/null || true`
        # truncates `file` to 0 bytes before git show runs; the file is
        # then `exists() == True` but contents = "".
        p = self.tmp / "empty.json"
        p.write_text("")
        self.assertEqual(cp._load_baselines(p), {})

    def test_whitespace_only_file_is_empty_dict(self):
        # Defensive — strip-then-test rather than literal "" check, in case
        # a future redirect path leaves a stray newline.
        p = self.tmp / "ws.json"
        p.write_text("   \n\t  \n")
        self.assertEqual(cp._load_baselines(p), {})

    def test_malformed_json_is_empty_dict(self):
        p = self.tmp / "bad.json"
        p.write_text('{"oops')
        self.assertEqual(cp._load_baselines(p), {})

    def test_non_dict_payload_is_empty_dict(self):
        # baselines.json is supposed to be an object; treat anything else
        # as no baselines rather than letting downstream `key in baselines`
        # blow up on a list/string/null.
        for payload in ('[]', '"oops"', '42', 'null'):
            p = self.tmp / "shape.json"
            p.write_text(payload)
            self.assertEqual(cp._load_baselines(p), {}, f"{payload} should normalise to {{}}")

    def test_valid_dict_payload_returns_parsed(self):
        p = self.tmp / "ok.json"
        p.write_text(json.dumps({"app/Foo": {"sha256": "abc"}}))
        self.assertEqual(cp._load_baselines(p), {"app/Foo": {"sha256": "abc"}})


class ResourcePerceptualFilterTest(unittest.TestCase):
    """Mirrors `PerceptualFilterTest` for the resource path: sha-different
    but pixelmatch-clean resource captures (typical of `AdaptiveIconDrawable`
    composite renders, where the AA mask + `PorterDuff.SRC_IN` step produces
    sub-pixel jitter between Robolectric runs) must read as ``unchanged`` in
    both `cmd_compare_resources` and `cmd_copy_changed_resources`.

    The strict-bytes fallback path (no `--baseline-renders`) is exercised by
    the existing `CompareResourcesTests` / `CopyChangedResourcesTests`."""

    def setUp(self) -> None:
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        # Filename convention: PNGs whose name contains "noise" model the
        # adaptive-icon AA flake (sha-different, pixelmatch-clean), anything
        # else is a genuine pixel diff.
        self._real = cp._perceptually_changed
        cp._perceptually_changed = lambda prior, current, **_: "noise" not in current.name
        self.addCleanup(setattr, cp, "_perceptually_changed", self._real)

        # Resource baseline tree mimics what the action's
        # `git archive compose-preview/resources/main renders | tar -x` produces.
        baseline_root = self.tmp / "_resource_baselines" / "renders" / "app" / "resources" / "mipmap"
        baseline_root.mkdir(parents=True)
        (baseline_root / "ic_launcher_xhdpi_SHAPE_circle_noise.png").write_bytes(b"baseline-noise")
        (baseline_root / "ic_launcher_xhdpi_SHAPE_square.png").write_bytes(b"baseline-real")
        self.baseline_renders = self.tmp / "_resource_baselines" / "renders"

        # Current renders the CLI just produced — same filenames, "new" bytes.
        self.noise_png = self.tmp / "ic_launcher_xhdpi_SHAPE_circle_noise.png"
        self.noise_png.write_bytes(b"current-noise")
        self.real_png = self.tmp / "ic_launcher_xhdpi_SHAPE_square.png"
        self.real_png.write_bytes(b"current-real")

        self.cli_json = self.tmp / "_resources.json"
        self.cli_json.write_text(json.dumps(_resource_envelope(_resource_entry(
            id="mipmap/ic_launcher", module="app", type="ADAPTIVE_ICON",
            captures=[
                _resource_capture(
                    render_output="renders/resources/mipmap/ic_launcher_xhdpi_SHAPE_circle_noise.png",
                    png_path=str(self.noise_png), sha256="new-noise",
                    qualifiers="xhdpi", shape="CIRCLE",
                ),
                _resource_capture(
                    render_output="renders/resources/mipmap/ic_launcher_xhdpi_SHAPE_square.png",
                    png_path=str(self.real_png), sha256="new-real",
                    qualifiers="xhdpi", shape="SQUARE",
                ),
            ],
        ))))
        self.baselines = self.tmp / "resource-baselines.json"
        self.baselines.write_text(json.dumps({
            "app::mipmap/ic_launcher::renders/resources/mipmap/ic_launcher_xhdpi_SHAPE_circle_noise.png": {
                "sha256": "old-noise",
                "renderBasename": "resources/mipmap/ic_launcher_xhdpi_SHAPE_circle_noise.png",
            },
            "app::mipmap/ic_launcher::renders/resources/mipmap/ic_launcher_xhdpi_SHAPE_square.png": {
                "sha256": "old-real",
                "renderBasename": "resources/mipmap/ic_launcher_xhdpi_SHAPE_square.png",
            },
        }))

    def test_compare_resources_filters_perceptual_noise(self) -> None:
        from types import SimpleNamespace
        import io
        import contextlib
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            rc = cp.cmd_compare_resources(SimpleNamespace(
                cli_json=str(self.cli_json),
                baselines=str(self.baselines),
                repo="owner/repo",
                base_ref="bef0",
                head_ref="aft0",
                baseline_renders=str(self.baseline_renders),
            ))
        self.assertEqual(rc, 0)
        out = buf.getvalue()
        # Real change still surfaces; the noise capture is filtered out so
        # the Changed section reports 1 variant, not 2.
        self.assertIn("### Changed (1 variant(s)", out)
        self.assertIn("`mipmap/ic_launcher`", out)
        # The noise capture was the CIRCLE shape — it must NOT appear as a
        # variant link in the comment body.
        self.assertNotIn("ic_launcher_xhdpi_SHAPE_circle_noise.png", out)

    def test_copy_changed_resources_filters_perceptual_noise(self) -> None:
        from types import SimpleNamespace
        out_dir = self.tmp / "out"
        rc = cp.cmd_copy_changed_resources(SimpleNamespace(
            cli_json=str(self.cli_json),
            baselines=str(self.baselines),
            output_dir=str(out_dir),
            baseline_renders=str(self.baseline_renders),
        ))
        self.assertEqual(rc, 0)
        # Only the real-diff PNG should be copied; the AA-noise capture is
        # filtered before it gets staged for the compose-preview/resources/pr push.
        copied = sorted(p.name for p in
                        (out_dir / "renders" / "app" / "resources" / "mipmap").iterdir())
        self.assertEqual(copied, ["ic_launcher_xhdpi_SHAPE_square.png"])

    def test_strict_bytes_fallback_when_baseline_renders_omitted(self) -> None:
        # No `baseline_renders` argument → falls back to strict-sha behaviour
        # (the first-ever-PR shape, when compose-preview/resources/main has
        # no renders/ tree to extract). Both captures are sha-different so
        # both should surface as Changed.
        from types import SimpleNamespace
        import io
        import contextlib
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare_resources(SimpleNamespace(
                cli_json=str(self.cli_json),
                baselines=str(self.baselines),
                repo="owner/repo",
                base_ref="bef0",
                head_ref="aft0",
                # No baseline_renders → getattr returns None → strict path.
            ))
        self.assertIn("### Changed (2 variant(s)", buf.getvalue())


class CompareResourcesAgainstEmptyBaselineTest(unittest.TestCase):
    """End-to-end regression for the failure mode that broke PR comments
    after #269 landed: `git show … > resource-baselines.json` truncated the
    file to zero bytes when `compose-preview/main` didn't yet have a
    `resource-baselines.json`, and `cmd_compare_resources` blew up with
    `JSONDecodeError`."""

    def test_empty_baselines_file_treats_every_resource_as_new(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, tmp)
        # Empty baseline file — the exact shape the action's truncating
        # redirect produces on first run.
        baselines = tmp / "resource-baselines.json"
        baselines.write_text("")

        png = tmp / "foo_xhdpi.png"
        png.write_bytes(b"contents")
        cli_json = tmp / "_resources.json"
        cli_json.write_text(json.dumps(_resource_envelope(_resource_entry(
            id="drawable/foo", module="app",
            captures=[_resource_capture(
                render_output="renders/resources/drawable/foo_xhdpi.png",
                png_path=str(png), sha256="contents-sha", qualifiers="xhdpi",
            )],
        ))))

        # Capture stdout; the run must succeed (no JSONDecodeError) AND emit
        # markdown listing the resource as new.
        import io, contextlib
        from types import SimpleNamespace
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            rc = cp.cmd_compare_resources(SimpleNamespace(
                cli_json=str(cli_json),
                baselines=str(baselines),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
            ))
        self.assertEqual(rc, 0)
        self.assertIn("## Resource Changes", buf.getvalue())
        self.assertIn("### New", buf.getvalue())
        self.assertIn("`drawable/foo`", buf.getvalue())


class StageHandoffTest(unittest.TestCase):
    """`stage-handoff` — the render→publish bridge for fork-safe runs.

    What matters here is that the publish job, restoring this output into a
    fresh workspace, can still resolve every PNG `compare` will actually open.
    """

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        self.renders = self.tmp / "build" / "renders"
        self.renders.mkdir(parents=True)

    def _render(self, name: str, content: bytes) -> str:
        p = self.renders / name
        p.write_bytes(content)
        return str(p)

    def _run(self, envelope, baselines=None):
        from types import SimpleNamespace
        cli_json = self.tmp / "_previews.json"
        cli_json.write_text(json.dumps(envelope))
        bl_path = None
        if baselines is not None:
            bl_path = self.tmp / "baselines.json"
            bl_path.write_text(json.dumps(baselines))
        out_dir = self.tmp / "_handoff" / "current"
        rewrite = self.tmp / "_handoff" / "_previews.json"
        rc = cp.cmd_stage_handoff(SimpleNamespace(
            cli_json=str(cli_json),
            baselines=str(bl_path) if bl_path else None,
            output_dir=str(out_dir),
            path_prefix="_handoff/current",
            rewrite_json=str(rewrite),
        ))
        self.assertEqual(rc, 0)
        return out_dir, json.loads(rewrite.read_text())

    def _envelope(self, previews):
        return {"schema": "compose-preview-show/v1", "previews": previews}

    def test_changed_render_is_staged_and_path_rebased(self):
        png = self._render("Fn.png", b"new-bytes")
        out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=png, sha="new")]),
            baselines={"app/Fn": {"sha256": "old", "renderBasename": "Fn.png"}},
        )
        self.assertTrue((out_dir / "app" / "Fn.png").exists(),
                        "A sha-differing row's bytes are read again by _is_changed.")
        self.assertEqual(rewritten["previews"][0]["pngPath"],
                         "_handoff/current/app/Fn.png")

    def test_unchanged_render_is_rebased_but_not_copied(self):
        png = self._render("Fn.png", b"same-bytes")
        out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=png, sha="same")]),
            baselines={"app/Fn": {"sha256": "same", "renderBasename": "Fn.png"}},
        )
        self.assertFalse((out_dir / "app" / "Fn.png").exists(),
                         "_is_changed fast-paths on a sha match without touching disk.")
        self.assertEqual(rewritten["previews"][0]["pngPath"],
                         "_handoff/current/app/Fn.png",
                         "Every row is rebased so path resolution stays uniform.")

    def test_no_baselines_stages_nothing(self):
        png = self._render("Fn.png", b"bytes")
        out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=png, sha="new")]))
        self.assertFalse(out_dir.exists(),
                         "With no baseline every row is new; compare never opens a "
                         "current PNG, and _pr_renders already carries the pixels.")
        self.assertEqual(rewritten["previews"][0]["pngPath"],
                         "_handoff/current/app/Fn.png")

    def test_new_preview_is_not_staged(self):
        png = self._render("Fn.png", b"bytes")
        out_dir, _rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=png, sha="new")]),
            baselines={"app/Other": {"sha256": "x", "renderBasename": "Other.png"}},
        )
        self.assertFalse((out_dir / "app" / "Fn.png").exists(),
                         "Every _is_changed call site guards on the key being in "
                         "baselines, so a new preview's bytes are never re-read.")

    def test_multi_capture_rows_are_keyed_like_load_cli_output(self):
        a = self._render("Fn.png", b"a")
        b = self._render("Fn_SCROLL_end.png", b"b")
        out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", captures=[
                _capture(png=a, sha="a-new"),
                _capture(png=b, sha="b-same"),
            ])]),
            baselines={
                "app/Fn": {"sha256": "a-old", "renderBasename": "Fn.png"},
                "app/Fn#1": {"sha256": "b-same", "renderBasename": "Fn_SCROLL_end.png"},
            },
        )
        self.assertTrue((out_dir / "app" / "Fn.png").exists())
        self.assertFalse((out_dir / "app" / "Fn_SCROLL_end.png").exists(),
                         "Capture #1 matched its baseline sha — the `#<n>` key has to "
                         "line up with load_cli_output or it would read as changed.")
        caps = rewritten["previews"][0]["captures"]
        self.assertEqual(caps[0]["pngPath"], "_handoff/current/app/Fn.png")
        self.assertEqual(caps[1]["pngPath"], "_handoff/current/app/Fn_SCROLL_end.png")

    def test_failed_render_without_png_is_left_alone(self):
        _out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=None, sha=None)]))
        self.assertIsNone(rewritten["previews"][0]["pngPath"],
                          "A row with no PNG is a render failure _collect_failures "
                          "still needs to see as empty.")

    def test_rebased_envelope_round_trips_through_load_cli_output(self):
        png = self._render("Fn.png", b"new-bytes")
        out_dir, rewritten = self._run(
            self._envelope([_entry(id="Fn", module="app", png=png, sha="new")]),
            baselines={"app/Fn": {"sha256": "old", "renderBasename": "Fn.png"}},
        )
        # The publish job restores the handoff under its own workspace root and
        # runs with that root as cwd, so the relative path has to resolve there.
        workspace = self.tmp / "publish-workspace"
        (workspace / "_handoff").mkdir(parents=True)
        shutil.copytree(out_dir, workspace / "_handoff" / "current")
        restored = workspace / "_previews.json"
        restored.write_text(json.dumps(rewritten))

        rows = cp.load_cli_output(restored)
        rel = rows["app/Fn"]["pngPath"]
        self.assertFalse(Path(rel).is_absolute())
        self.assertTrue((workspace / rel).exists(),
                        "compare() opens pngPath relative to cwd; the publish job "
                        "cds to the workspace root.")
        self.assertEqual(rows["app/Fn"]["renderBasename"], "Fn.png",
                         "renderBasename drives the image URL, so rebasing must not "
                         "change it.")


class StageHandoffResourcesTest(unittest.TestCase):
    """`stage-handoff-resources` — the resource half of the same bridge."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        self.renders = self.tmp / "build" / "res"
        self.renders.mkdir(parents=True)

    def _run(self, envelope, baselines=None):
        from types import SimpleNamespace
        cli_json = self.tmp / "_resources.json"
        cli_json.write_text(json.dumps(envelope))
        bl_path = None
        if baselines is not None:
            bl_path = self.tmp / "resource-baselines.json"
            bl_path.write_text(json.dumps(baselines))
        out_dir = self.tmp / "_handoff" / "current-resources"
        rewrite = self.tmp / "_handoff" / "_resources.json"
        rc = cp.cmd_stage_handoff_resources(SimpleNamespace(
            cli_json=str(cli_json),
            baselines=str(bl_path) if bl_path else None,
            output_dir=str(out_dir),
            path_prefix="_handoff/current-resources",
            rewrite_json=str(rewrite),
        ))
        self.assertEqual(rc, 0)
        return out_dir, json.loads(rewrite.read_text())

    def _envelope(self, png, sha):
        return {"resources": [{
            "module": ":samples:android", "id": "drawable/foo", "type": "drawable",
            "captures": [{"renderOutput": "renders/resources/drawable/foo.png",
                          "pngPath": png, "sha256": sha, "variant": {}}],
        }]}

    def test_changed_resource_is_staged_and_rebased(self):
        png = self.renders / "foo.png"
        png.write_bytes(b"new")
        out_dir, rewritten = self._run(
            self._envelope(str(png), "new"),
            baselines={"samples/android::drawable/foo::renders/resources/drawable/foo.png":
                       {"sha256": "old"}},
        )
        self.assertTrue((out_dir / "samples/android" / "resources/drawable/foo.png").exists(),
                        "compare-resources runs the same _is_changed perceptual filter, "
                        "so a sha-differing resource's bytes are read on the publish side.")
        self.assertEqual(rewritten["resources"][0]["captures"][0]["pngPath"],
                         "_handoff/current-resources/samples/android/resources/drawable/foo.png")

    def test_unchanged_resource_is_not_staged(self):
        png = self.renders / "foo.png"
        png.write_bytes(b"same")
        out_dir, _ = self._run(
            self._envelope(str(png), "same"),
            baselines={"samples/android::drawable/foo::renders/resources/drawable/foo.png":
                       {"sha256": "same"}},
        )
        self.assertFalse((out_dir / "samples/android" / "resources/drawable/foo.png").exists())

    def test_rebased_resource_envelope_round_trips(self):
        png = self.renders / "foo.png"
        png.write_bytes(b"new")
        out_dir, rewritten = self._run(
            self._envelope(str(png), "new"),
            baselines={"samples/android::drawable/foo::renders/resources/drawable/foo.png":
                       {"sha256": "old"}},
        )
        workspace = self.tmp / "publish-workspace"
        (workspace / "_handoff").mkdir(parents=True)
        shutil.copytree(out_dir, workspace / "_handoff" / "current-resources")
        restored = workspace / "_resources.json"
        restored.write_text(json.dumps(rewritten))

        rows = cp.load_resource_results(restored)
        key = "samples/android::drawable/foo::renders/resources/drawable/foo.png"
        self.assertIn(key, rows, "The staged key must match load_resource_results' "
                                 "gradle-path translation or the row reads as new.")
        rel = rows[key]["pngPath"]
        self.assertFalse(rel.is_absolute())
        self.assertTrue((workspace / rel).exists())


class FigmaReferenceColumnTest(unittest.TestCase):
    """The design a preview is meant to match, beside Before/After.

    The manifest is written by `lib/figma-reference` out of the repo's own
    committed Figma page cache, and — on the fork-safe split — travels through
    a handoff produced by a job that ran the PR's build. So these tests pin
    both halves: that a mapped preview gains the column, and that a manifest
    which tries to author markdown with it is refused.
    """

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, manifest) -> str:
        import contextlib
        import io
        from types import SimpleNamespace

        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))
        refs_path = self.tmp / "figma.json"
        if manifest is not None:
            refs_path.write_text(json.dumps(manifest))

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                figma_refs=str(refs_path),
            ))
        return buf.getvalue()

    def _manifest(self, **entry):
        return {"entries": {"Changed": {
            "module": "app",
            "basename": "Changed.png",
            "url": "https://www.figma.com/design/F1/?node-id=1-2",
            **entry,
        }}}

    def _changed(self):
        return (
            {"previews": [_entry(id="Changed", function="Fn", sha="new", png="/c.png")]},
            {"app/Changed": {"sha256": "old", "functionName": "Fn"}},
        )

    def test_changed_row_leads_with_the_design_it_must_match(self):
        current, baselines = self._changed()
        out = self._run(current, baselines, self._manifest())
        self.assertIn("| Figma | Before | After |", out)
        # Pinned to the PR render commit, like every other image in the comment.
        self.assertIn(
            "raw.githubusercontent.com/owner/repo/cafef00d/figma/app/Changed.png", out
        )
        # And clickable through to the node itself.
        self.assertIn("https://www.figma.com/design/F1/?node-id=1-2", out)
        self.assertIn("Figma column:", out)

    def test_new_preview_shows_the_reference_beside_it(self):
        out = self._run(
            {"previews": [_entry(id="Changed", function="Fn", sha="new", png="/c.png")]},
            {},
            self._manifest(),
        )
        self.assertIn("| Figma | New |", out)
        self.assertIn("figma/app/Changed.png", out)

    def test_unmapped_preview_keeps_the_two_column_comment(self):
        current, baselines = self._changed()
        out = self._run(current, baselines, {"entries": {"Other": {
            "module": "app", "basename": "Other.png", "url": "",
        }}})
        self.assertIn("| Before | After |", out)
        self.assertNotIn("| Figma |", out)
        # No column landed, so the explanatory footnote stays out too.
        self.assertNotIn("Figma column:", out)

    def test_absent_manifest_is_the_historical_comment(self):
        current, baselines = self._changed()
        out = self._run(current, baselines, None)
        self.assertIn("| Before | After |", out)
        self.assertNotIn("Figma", out)

    def test_manifest_cannot_author_markdown_through_the_column(self):
        # The handoff is hostile input on the fork-safe path: a basename that
        # closes the `src` attribute, or a `url` pointing anywhere but Figma,
        # would otherwise let a PR write arbitrary HTML into a comment this
        # action posts with a write-scoped token.
        current, baselines = self._changed()
        out = self._run(current, baselines, self._manifest(
            basename='x.png" onerror="alert(1)',
        ))
        self.assertNotIn("onerror", out)
        self.assertNotIn("| Figma |", out)

        out = self._run(current, baselines, self._manifest(
            url="javascript:alert(1)",
        ))
        self.assertIn("| Figma | Before | After |", out)
        self.assertNotIn("javascript:", out)

    def test_malformed_manifest_degrades_to_no_column(self):
        self.assertEqual(cp._load_figma_refs(None), {})
        self.assertEqual(cp._load_figma_refs(str(self.tmp / "missing.json")), {})
        broken = self.tmp / "broken.json"
        broken.write_text("{not json")
        self.assertEqual(cp._load_figma_refs(str(broken)), {})
        shapeless = self.tmp / "shapeless.json"
        shapeless.write_text(json.dumps({"entries": ["nope"]}))
        self.assertEqual(cp._load_figma_refs(str(shapeless)), {})


class ChangedIdsHandoffTest(unittest.TestCase):
    """`copy-changed --changed-ids` names the previews the comment will show.

    That list is what the Figma stager illustrates: rendering the whole
    catalog's references costs a page rasterisation per node for images no
    reviewer will ever scroll to.
    """

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def test_lists_changed_previews_once_each(self):
        from types import SimpleNamespace

        png = self.tmp / "Red.png"
        png.write_bytes(_png_with(b"red"))
        cli = self.tmp / "cli.json"
        cli.write_text(json.dumps({"previews": [
            # Two captures of one preview: one design node, so one entry.
            _entry(id="Red", function="RedFn", sha="new", png=str(png), captures=[
                {"sha256": "new", "pngPath": str(png)},
                {"sha256": "new2", "pngPath": str(png), "label": "scroll end"},
            ]),
            _entry(id="Same", function="SameFn", sha="s", png=str(png)),
        ]}))
        baselines = self.tmp / "baselines.json"
        baselines.write_text(json.dumps({
            "app/Red": {"sha256": "old", "functionName": "RedFn"},
            "app/Same": {"sha256": "s", "functionName": "SameFn"},
        }))
        ids = self.tmp / "changed.json"

        cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(cli),
            baselines=str(baselines),
            output_dir=str(self.tmp / "out"),
            changed_ids=str(ids),
        ))

        self.assertEqual(
            json.loads(ids.read_text()),
            # The second capture has no baseline of its own, so it is new: the whole render changed.
            [{"previewId": "Red", "module": "app", "new": False, "diff": 1.0}],
        )

    def test_records_how_much_of_each_render_changed(self):
        """`diff` ranks the changes for a capped design-guidelines check: the share of pixels that
        differ from the baseline render, 1.0 for a new preview."""
        from types import SimpleNamespace
        try:
            from PIL import Image
        except ImportError:
            self.skipTest("Pillow not installed")

        renders = self.tmp / "baseline-renders" / "app"
        renders.mkdir(parents=True)
        Image.new("RGBA", (10, 10), (0, 0, 0, 255)).save(renders / "Half.png")
        current = Image.new("RGBA", (10, 10), (0, 0, 0, 255))
        for x in range(5):
            for y in range(10):
                current.putpixel((x, y), (255, 0, 0, 255))
        half = self.tmp / "Half.png"
        current.save(half)
        fresh = self.tmp / "Fresh.png"
        current.save(fresh)
        cli = self.tmp / "cli.json"
        cli.write_text(json.dumps({"previews": [
            _entry(id="Half", function="HalfFn", sha="h2", png=str(half)),
            _entry(id="Fresh", function="FreshFn", sha="f", png=str(fresh)),
        ]}))
        baselines = self.tmp / "baselines.json"
        baselines.write_text(json.dumps({
            "app/Half": {"sha256": "h1", "functionName": "HalfFn", "renderBasename": "Half.png"},
        }))
        ids = self.tmp / "changed.json"

        cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(cli),
            baselines=str(baselines),
            baseline_renders=str(self.tmp / "baseline-renders"),
            output_dir=str(self.tmp / "out"),
            changed_ids=str(ids),
        ))

        by_id = {e["previewId"]: e for e in json.loads(ids.read_text())}
        self.assertEqual(by_id["Half"]["diff"], 0.5)
        self.assertFalse(by_id["Half"]["new"])
        self.assertEqual(by_id["Fresh"]["diff"], 1.0)
        self.assertTrue(by_id["Fresh"]["new"])


class BaselineSkewNoteTest(unittest.TestCase):
    """The comment has to declare a baseline that trails the PR's base.

    Without it a reader can't tell this PR's diff from the diff of whatever
    merged while its baseline was still rendering — the two are identical in
    the comment (wear-m3-catalog#24 reported 16 new / 9 changed / 4 removed
    for a one-file change).
    """

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _run(self, current_payload, baselines_payload, skew) -> str:
        cli_path = self.tmp / "cli.json"
        cli_path.write_text(json.dumps(current_payload))
        bl_path = self.tmp / "baselines.json"
        bl_path.write_text(json.dumps(baselines_payload))
        skew_path = None
        if skew is not None:
            skew_path = self.tmp / "skew.json"
            skew_path.write_text(skew if isinstance(skew, str) else json.dumps(skew))

        import io
        import contextlib
        from types import SimpleNamespace

        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli_path),
                baselines=str(bl_path),
                repo="owner/repo",
                base_ref="deadbeef",
                head_ref="cafef00d",
                baseline_skew=str(skew_path) if skew_path else None,
            ))
        return buf.getvalue()

    _CHANGED = ({"previews": [_entry(id="X", sha="new", png="/p.png")]},
                {"app/X": {"sha256": "old", "functionName": "Fn"}})

    def test_drift_is_declared_with_both_commits(self):
        out = self._run(*self._CHANGED,
                        skew={"selected": "b" * 40, "source": "abc12345",
                              "target": "def67890", "drift": 3})
        self.assertIn("[!NOTE]", out)
        self.assertIn("3 commit(s) behind", out)
        self.assertIn("`abc12345`", out)
        self.assertIn("`def67890`", out)

    def test_no_note_when_baseline_is_the_prs_own_base(self):
        out = self._run(*self._CHANGED,
                        skew={"selected": "b" * 40, "source": "abc12345",
                              "target": "abc12345", "drift": 0})
        self.assertNotIn("[!NOTE]", out)

    def test_no_note_without_a_skew_file(self):
        # Every caller that predates baseline selection, plus every run where
        # the selector couldn't establish an answer.
        out = self._run(*self._CHANGED, skew=None)
        self.assertNotIn("[!NOTE]", out)

    def test_unwritable_or_malformed_skew_is_not_fatal(self):
        # The selector writes this file last; a truncated or half-written one
        # must degrade to "no skew known", never break the comment.
        out = self._run(*self._CHANGED, skew="{not json")
        self.assertNotIn("[!NOTE]", out)
        self.assertIn("### Changed", out)

    def test_note_precedes_the_sections_it_qualifies(self):
        out = self._run(*self._CHANGED,
                        skew={"selected": "b" * 40, "source": "abc12345",
                              "target": "def67890", "drift": 1})
        self.assertLess(out.index("[!NOTE]"), out.index("### Changed"))

    def test_silent_on_a_clean_diff(self):
        # Nothing was attributed to this PR, so there is nothing to qualify.
        out = self._run(
            {"previews": [_entry(id="X", sha="s1", png="/p.png")]},
            {"app/X": {"sha256": "s1", "functionName": "Fn"}},
            skew={"selected": "b" * 40, "source": "abc12345",
                  "target": "def67890", "drift": 4},
        )
        self.assertIn("No visual changes detected.", out)
        self.assertNotIn("[!NOTE]", out)


class RenderBasenameTest(unittest.TestCase):
    """`_render_basename` must keep two captures from colliding on one destination.

    Renders are copied to `renders/<module>/<renderBasename>`, so the basename
    is the whole of a capture's identity within a module.
    """

    _XR = ("/w/samples/xr-spatial/build/compose-previews/renders/"
           "com.example.XrKt.{}/composite.png")

    def test_flat_capture_keeps_its_exact_basename(self):
        # Every non-XR preview. The leaf already carries the preview id and any
        # dimension suffix, and changing it here would re-key every committed
        # baseline.
        for path, want in [
            ("/w/app/build/compose-previews/renders/pkg.Kt.ButtonPreview.png",
             "pkg.Kt.ButtonPreview.png"),
            ("/w/m/build/compose-previews/renders/pkg.Kt.Scroll_SCROLL_end.png",
             "pkg.Kt.Scroll_SCROLL_end.png"),
            # Not under a directory called `renders` at all — the rule must key
            # on the leaf, not on the enclosing directory's name.
            ("/tmp/whatever/Red.png", "Red.png"),
        ]:
            self.assertEqual(cp._render_basename(path, "x"), want)

    def test_two_xr_previews_do_not_collide(self):
        # The XR compositor bakes every preview's still as the literal
        # `composite.png`, so the leaf alone is the same string for all of
        # them. Taking it bare made them overwrite each other in
        # `renders/<module>/`, and the diff bot reported one preview as
        # another's "before" (#4853).
        a = cp._render_basename(self._XR.format("RotateToLookAtUserPreview"), "x")
        b = cp._render_basename(self._XR.format("SpatialPanelGridPreview"), "y")
        self.assertNotEqual(a, b)
        self.assertIn("RotateToLookAtUserPreview", a)
        self.assertIn("SpatialPanelGridPreview", b)
        # Still flat, so it addresses one file under `renders/<module>/`.
        self.assertNotIn("/", a)

    def test_xr_basename_is_stable_across_calls(self):
        # A baseline is only comparable if one capture maps to one name on
        # every run.
        path = self._XR.format("RotateToLookAtUserPreview")
        self.assertEqual(cp._render_basename(path, "x"), cp._render_basename(path, "x"))

    def test_falls_back_to_preview_id_without_a_path(self):
        self.assertEqual(cp._render_basename("", "pkg.Kt.Preview"), "pkg.Kt.Preview.png")


# ---------------------------------------------------------------------------
# Motion captures: container format, frame timing, APNG display copies
# ---------------------------------------------------------------------------

def _png_chunk(ctype: bytes, data: bytes) -> bytes:
    import struct
    import zlib
    return (
        struct.pack(">I", len(data)) + ctype + data
        + struct.pack(">I", zlib.crc32(ctype + data) & 0xFFFFFFFF)
    )


def _write_apng(path: Path, width: int, height: int, frames: list[dict]) -> Path:
    """Write an RGBA APNG by hand, one dict per frame.

    Each frame is ``{w, h, x, y, px, delay=(num, den), dispose, blend}`` where
    ``px(x, y) -> (r, g, b, a)`` is in the FRAME's own coordinates. Written
    directly rather than through Pillow because Pillow only ever writes
    full-canvas frames, and the shape under test is the delta-cropped one the
    daemon's encoder emits (compose-preview-daemon#207): frames after the first
    cover only the region that changed, placed by the `fcTL` x/y offset.
    """
    import struct
    import zlib

    out = [
        b"\x89PNG\r\n\x1a\n",
        _png_chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)),
        _png_chunk(b"acTL", struct.pack(">II", len(frames), 0)),
    ]
    seq = 0
    for i, f in enumerate(frames):
        num, den = f.get("delay", (1, 30))
        out.append(_png_chunk(b"fcTL", struct.pack(
            ">IIIIIHHBB", seq, f["w"], f["h"], f.get("x", 0), f.get("y", 0),
            num, den, f.get("dispose", 0), f.get("blend", 0),
        )))
        seq += 1
        rows = b"".join(
            b"\0" + b"".join(bytes(f["px"](x, y)) for x in range(f["w"]))
            for y in range(f["h"])
        )
        data = zlib.compress(rows)
        if i == 0:
            out.append(_png_chunk(b"IDAT", data))
        else:
            out.append(_png_chunk(b"fdAT", struct.pack(">I", seq) + data))
            seq += 1
    out.append(_png_chunk(b"IEND", b""))
    path.write_bytes(b"".join(out))
    return path


_RED = (255, 0, 0, 255)
_BLUE = (0, 0, 255, 255)
_CLEAR = (0, 0, 0, 0)
_W = _H = 16
_FRAMES = 4


def _marker_px(i: int, *, colour=_BLUE):
    """Full-canvas frame ``i``: red, with a 4x4 marker in column-block ``i``."""
    return lambda x, y: colour if (x // 4 == i and y < 4) else _RED


def _full_frames(delay=(1, 30), *, changed_frame: int | None = None) -> list[dict]:
    return [
        dict(
            w=_W, h=_H, delay=delay,
            px=_marker_px(i, colour=(0, 255, 0, 255) if i == changed_frame else _BLUE),
        )
        for i in range(_FRAMES)
    ]


def _cropped_frames(delay=(1, 30), *, blend_over: bool = False,
                    changed_frame: int | None = None) -> list[dict]:
    """The same animation as [_full_frames], delta-encoded.

    Frame ``i > 0`` is an 8x4 rectangle at x = 4(i-1): it repaints the previous
    marker red and draws the new one. With ``blend_over`` the rectangle is
    alpha-blended onto the canvas and leaves untouched pixels transparent — the
    form a delta encoder uses for opaque content.
    """
    frames = [dict(w=_W, h=_H, delay=delay, px=_marker_px(0))]
    for i in range(1, _FRAMES):
        ox = 4 * (i - 1)
        marker = (0, 255, 0, 255) if i == changed_frame else _BLUE

        def px(x, y, i=i, ox=ox, marker=marker):
            block = (x + ox) // 4
            if block == i:
                return marker
            if block == i - 1:
                return _RED
            return _CLEAR if blend_over else _RED

        frames.append(dict(w=8, h=4, x=ox, y=0, delay=delay, px=px,
                           blend=1 if blend_over else 0))
    return frames


def _write_gif(path: Path, durations_ms, *, changed_frame: int | None = None) -> Path:
    """The [_full_frames] animation as a GIF. Two exact colours, so the palette
    is lossless and the pixels match the APNG's exactly."""
    from PIL import Image

    imgs = []
    for i in range(_FRAMES):
        im = Image.new("RGB", (_W, _H), _RED[:3])
        colour = (0, 255, 0) if i == changed_frame else _BLUE[:3]
        for y in range(4):
            for x in range(4 * i, 4 * i + 4):
                im.putpixel((x, y), colour)
        imgs.append(im)
    imgs[0].save(path, save_all=True, append_images=imgs[1:],
                 duration=list(durations_ms), loop=0, disposal=1)
    return path


class MotionMetadataTest(unittest.TestCase):
    """Container sniffing and delay parsing — pure stdlib, never skipped."""

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def test_sniffs_apng_png_and_gif_from_bytes(self):
        apng = _write_apng(self.tmp / "a.apng", _W, _H, _full_frames())
        self.assertEqual(cp._sniff_format(apng), "apng")
        # The same bytes behind any name are still an APNG.
        misnamed = self.tmp / "a.gif"
        misnamed.write_bytes(apng.read_bytes())
        self.assertEqual(cp._sniff_format(misnamed), "apng")
        still = self.tmp / "s.png"
        still.write_bytes(
            b"\x89PNG\r\n\x1a\n"
            + _png_chunk(b"IHDR", bytes(13)) + _png_chunk(b"IDAT", b"")
            + _png_chunk(b"IEND", b"")
        )
        self.assertEqual(cp._sniff_format(still), "png")
        gif = self.tmp / "g.gif"
        gif.write_bytes(b"GIF89a" + bytes(20))
        self.assertEqual(cp._sniff_format(gif), "gif")
        self.assertIsNone(cp._sniff_format(self.tmp / "missing.apng"))

    def test_apng_delays_come_from_fctl(self):
        frames = _cropped_frames(delay=(1, 60))
        frames[2]["delay"] = (50, 1000)
        frames[3]["delay"] = (7, 0)  # zero denominator means 1/100 s
        apng = _write_apng(self.tmp / "a.apng", _W, _H, frames)
        delays = cp._frame_delays(apng)
        self.assertEqual(len(delays), 4)
        self.assertAlmostEqual(delays[0], 1000 / 60)
        self.assertAlmostEqual(delays[2], 50.0)
        self.assertAlmostEqual(delays[3], 70.0)

    def test_timing_change_tolerates_rational_rounding_but_not_drift(self):
        same = [1000 / 60] * 10
        self.assertIsNone(cp._timing_change(same, [16.67] * 10))
        # 0.33 ms per frame is under the per-frame bar but adds up.
        drift = cp._timing_change([1000 / 60] * 120, [17.0] * 120)
        self.assertIsNotNone(drift)
        self.assertIn("total 2000 → 2040 ms", drift)
        self.assertIn("2 → 3 frames", cp._timing_change([10, 10], [10, 10, 10]))
        # A still against a still has no timing at all.
        self.assertIsNone(cp._timing_change([], []))

    def test_display_basename_only_touches_apng(self):
        self.assertEqual(cp._display_basename("X.apng"), "X.apng.png")
        self.assertEqual(cp._display_basename("X.APNG"), "X.APNG.png")
        self.assertEqual(cp._display_basename("X.gif"), "X.gif")
        self.assertEqual(cp._display_basename("X.png"), "X.png")
        self.assertTrue(cp._is_display_copy("X.apng.png"))
        self.assertFalse(cp._is_display_copy("X.png"))

    def test_same_bytes_under_a_new_extension_is_a_format_change(self):
        # No files needed: identical bytes whose NAME changed container still
        # have to be published under the new name.
        detail = cp.change_detail(
            {"sha256": "s", "module": "m", "renderBasename": "X.apng", "pngPath": ""},
            {"sha256": "s", "renderBasename": "X.gif"},
            None,
        )
        self.assertEqual(detail["reasons"], ["format"])
        self.assertEqual(detail["format"], ("gif", "apng"))
        self.assertIsNone(cp.change_detail(
            {"sha256": "s", "module": "m", "renderBasename": "X.apng", "pngPath": ""},
            {"sha256": "s", "renderBasename": "X.apng"},
            None,
        ))


class MotionFormatAndTimingTest(unittest.TestCase):
    """What the diff bot reports for a pair of motion captures.

    The five cases the APNG migration needs to be readable: a container change
    with identical pixels, a delta-cropped APNG against its full-frame twin, a
    timing-only change, a real pixel change in one frame, and identical files.
    """

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)

    def _detail(self, prior: Path, current: Path):
        return cp._change_detail(prior, current, prior.name, current.name)

    def test_same_pixels_gif_vs_apng_is_a_format_change(self):
        gif = _write_gif(self.tmp / "X.gif", [40] * _FRAMES)
        apng = _write_apng(self.tmp / "X.apng", _W, _H, _full_frames(delay=(40, 1000)))
        # The pixel compare alone calls them identical — which is the bug.
        self.assertFalse(cp._perceptually_changed(gif, apng))
        detail = self._detail(gif, apng)
        self.assertIsNotNone(detail)
        self.assertIn("format", detail["reasons"])
        self.assertEqual(detail["format"], ("gif", "apng"))
        self.assertIs(detail["pixels"], False)
        self.assertIsNone(detail["timing"])

    def test_apng_bytes_misnamed_gif_still_count_as_a_format_change(self):
        # The T1 desktop bug wrote APNG bytes into `<id>.gif`; fixing it keeps
        # the name and changes the container.
        gif = _write_gif(self.tmp / "p.gif", [40] * _FRAMES)
        misnamed = self.tmp / "X.gif"
        _write_apng(misnamed, _W, _H, _full_frames(delay=(40, 1000)))
        detail = cp._change_detail(gif, misnamed, "X.gif", "X.gif")
        self.assertEqual(detail["format"], ("gif", "apng"))

    def test_cropped_region_apng_matches_its_full_frame_twin(self):
        full = _write_apng(self.tmp / "full.apng", _W, _H, _full_frames())
        for blend_over in (False, True):
            with self.subTest(blend_over=blend_over):
                cropped = _write_apng(
                    self.tmp / f"crop{int(blend_over)}.apng", _W, _H,
                    _cropped_frames(blend_over=blend_over),
                )
                self.assertNotEqual(full.read_bytes(), cropped.read_bytes())
                self.assertIsNone(self._detail(full, cropped))

    def test_delay_only_change_is_a_timing_change(self):
        a = _write_apng(self.tmp / "a.apng", _W, _H, _cropped_frames(delay=(1, 30)))
        b = _write_apng(self.tmp / "b.apng", _W, _H, _cropped_frames(delay=(1, 32)))
        detail = self._detail(a, b)
        self.assertIsNotNone(detail)
        self.assertEqual(detail["reasons"], ["timing"])
        self.assertIn("avg 33.3 → 31.2 ms", detail["timing"])

    def test_gif_delay_only_change_is_a_timing_change(self):
        a = _write_gif(self.tmp / "a.gif", [40] * _FRAMES)
        b = _write_gif(self.tmp / "b.gif", [40, 40, 80, 40])
        detail = self._detail(a, b)
        self.assertEqual(detail["reasons"], ["timing"])
        self.assertEqual(cp._frame_delays(b), [40.0, 40.0, 80.0, 40.0])

    def test_pixel_change_in_one_frame_is_a_pixel_change(self):
        for writer in (_full_frames, _cropped_frames):
            with self.subTest(writer=writer.__name__):
                a = _write_apng(self.tmp / "a.apng", _W, _H, writer())
                b = _write_apng(self.tmp / "b.apng", _W, _H, writer(changed_frame=2))
                detail = self._detail(a, b)
                self.assertEqual(detail["reasons"], ["pixels"])
        a = _write_gif(self.tmp / "a.gif", [40] * _FRAMES)
        b = _write_gif(self.tmp / "b.gif", [40] * _FRAMES, changed_frame=3)
        self.assertEqual(self._detail(a, b)["reasons"], ["pixels"])

    def test_identical_is_unchanged(self):
        a = _write_apng(self.tmp / "a.apng", _W, _H, _cropped_frames())
        b = self.tmp / "b.apng"
        b.write_bytes(a.read_bytes())
        self.assertIsNone(self._detail(a, b))
        g1 = _write_gif(self.tmp / "a.gif", [40] * _FRAMES)
        g2 = _write_gif(self.tmp / "b.gif", [40] * _FRAMES)
        self.assertIsNone(self._detail(g1, g2))


class MotionMigrationPipelineTest(unittest.TestCase):
    """generate / copy-changed / compare for a `.gif` → `.apng` migration."""

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        # The baseline branch: Spin as a GIF, Tick as an APNG.
        self.prior = self.tmp / "prior"
        (self.prior / "renders" / "m").mkdir(parents=True)
        gif = _write_gif(self.prior / "renders" / "m" / "Spin.gif", [40] * _FRAMES)
        tick = _write_apng(self.prior / "renders" / "m" / "Tick.apng", _W, _H,
                           _full_frames(delay=(1, 30)))
        self.prior_baselines = {
            "m/Spin": {"sha256": cp.sha256(gif), "functionName": "SpinPreview",
                       "renderBasename": "Spin.gif", "module": "m"},
            "m/Tick": {"sha256": cp.sha256(tick), "functionName": "TickPreview",
                       "renderBasename": "Tick.apng", "module": "m"},
        }
        (self.prior / "baselines.json").write_text(json.dumps(self.prior_baselines))
        # This run: Spin migrated to APNG with identical pixels; Tick re-timed.
        self.cur = self.tmp / "cur"
        self.cur.mkdir()
        spin = _write_apng(self.cur / "Spin.apng", _W, _H, _cropped_frames(delay=(40, 1000)))
        tick2 = _write_apng(self.cur / "Tick.apng", _W, _H, _cropped_frames(delay=(1, 60)))
        self.cli = self.tmp / "cli.json"
        self.cli.write_text(json.dumps({"previews": [
            _entry(id="Spin", module="m", function="SpinPreview",
                   png=str(spin), sha=cp.sha256(spin)),
            _entry(id="Tick", module="m", function="TickPreview",
                   png=str(tick2), sha=cp.sha256(tick2)),
        ]}))
        self.spin = spin
        self.tick = tick2

    def test_generate_publishes_the_new_bytes_under_the_new_name(self):
        from types import SimpleNamespace
        out = self.tmp / "out"
        rc = cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli), output_dir=str(out), repo="o/r",
            branch="compose-preview/main",
            prior_baselines=str(self.prior / "baselines.json"),
            prior_renders=str(self.prior / "renders"),
        ))
        self.assertEqual(rc, 0)
        renders = out / "renders" / "m"
        # The stabiliser used to replay the prior GIF bytes here.
        self.assertEqual((renders / "Spin.apng").read_bytes(), self.spin.read_bytes())
        self.assertFalse((renders / "Spin.gif").exists())
        self.assertEqual((renders / "Tick.apng").read_bytes(), self.tick.read_bytes())
        baselines = json.loads((out / "baselines.json").read_text())
        self.assertEqual(baselines["m/Spin"]["sha256"], cp.sha256(self.spin))
        self.assertEqual(baselines["m/Spin"]["renderBasename"], "Spin.apng")
        self.assertEqual(baselines["m/Tick"]["sha256"], cp.sha256(self.tick))
        # Display copies beside every `.apng`, byte-identical, and never a
        # baselines.json entry of their own (history / bundles key off that).
        for name in ("Spin", "Tick"):
            self.assertEqual(
                (renders / f"{name}.apng.png").read_bytes(),
                (renders / f"{name}.apng").read_bytes(),
            )
        self.assertFalse(any(
            cp._is_display_copy(v["renderBasename"]) for v in baselines.values()
        ))
        readme = (out / "README.md").read_text()
        self.assertIn("renders/m/Spin.apng.png", readme)

    def test_generate_still_stabilises_a_same_format_reencode(self):
        # A delta-cropped re-encode of the same APNG, same timing: noise.
        from types import SimpleNamespace
        same = _write_apng(self.cur / "Tick.apng", _W, _H, _cropped_frames(delay=(1, 30)))
        self.cli.write_text(json.dumps({"previews": [
            _entry(id="Tick", module="m", function="TickPreview",
                   png=str(same), sha=cp.sha256(same)),
        ]}))
        out = self.tmp / "out"
        cp.cmd_generate(SimpleNamespace(
            cli_json=str(self.cli), output_dir=str(out), repo="o/r",
            branch="compose-preview/main",
            prior_baselines=str(self.prior / "baselines.json"),
            prior_renders=str(self.prior / "renders"),
        ))
        self.assertEqual(
            (out / "renders" / "m" / "Tick.apng").read_bytes(),
            (self.prior / "renders" / "m" / "Tick.apng").read_bytes(),
        )
        self.assertTrue((out / "renders" / "m" / "Tick.apng.png").exists())

    def test_copy_changed_stages_new_bytes_and_display_copy(self):
        from types import SimpleNamespace
        out = self.tmp / "pr"
        cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(self.cli), baselines=str(self.prior / "baselines.json"),
            output_dir=str(out), baseline_renders=str(self.prior / "renders"),
        ))
        renders = out / "renders" / "m"
        self.assertEqual(
            sorted(p.name for p in renders.iterdir()),
            ["Spin.apng", "Spin.apng.png", "Tick.apng", "Tick.apng.png"],
        )

    def _compare(self, baseline_renders: Path) -> str:
        import contextlib
        import io
        from types import SimpleNamespace
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(self.cli), baselines=str(self.prior / "baselines.json"),
                repo="o/r", base_ref="base0", head_ref="head1",
                baseline_renders=str(baseline_renders),
            ))
        return buf.getvalue()

    def test_compare_groups_format_changes_and_reports_timing(self):
        out = self._compare(self.prior / "renders")
        self.assertNotIn("No visual changes", out)
        fmt = out.split("### Format changed", 1)[1]
        self.assertIn("(1 variant(s) across 1 function(s))", fmt)
        self.assertIn("GIF → APNG: 1. Pixels identical in 1 of 1", fmt)
        # Identical pixels: links to the canonical files, no images.
        self.assertIn("[GIF](https://raw.githubusercontent.com/o/r/base0/renders/m/Spin.gif)", fmt)
        self.assertIn("[APNG](https://raw.githubusercontent.com/o/r/head1/renders/m/Spin.apng)", fmt)
        # The timing-only change is a regular change with its timing spelled out.
        changed = out.split("### Changed", 1)[1].split("### Format changed", 1)[0]
        self.assertIn("TickPreview", changed)
        self.assertNotIn("SpinPreview", changed)
        self.assertIn("timing changed: avg 33.3 → 16.7 ms", changed)
        # After embeds the `image/png`-served display copy; Before falls back
        # to the canonical name while the baseline branch has no display copy.
        self.assertIn('src="https://raw.githubusercontent.com/o/r/head1/renders/m/Tick.apng.png"', changed)
        self.assertIn('src="https://raw.githubusercontent.com/o/r/base0/renders/m/Tick.apng"', changed)

    def test_compare_embeds_baseline_display_copy_once_published(self):
        renders = self.prior / "renders" / "m"
        shutil.copy2(renders / "Tick.apng", renders / "Tick.apng.png")
        out = self._compare(self.prior / "renders")
        self.assertIn('src="https://raw.githubusercontent.com/o/r/base0/renders/m/Tick.apng.png"', out)

    def test_format_change_with_pixel_change_embeds_both(self):
        changed = _write_apng(self.cur / "Spin.apng", _W, _H,
                              _cropped_frames(delay=(40, 1000), changed_frame=1))
        self.cli.write_text(json.dumps({"previews": [
            _entry(id="Spin", module="m", function="SpinPreview",
                   png=str(changed), sha=cp.sha256(changed)),
            _entry(id="Tick", module="m", function="TickPreview",
                   png=str(self.tick), sha=cp.sha256(self.tick)),
        ]}))
        fmt = self._compare(self.prior / "renders").split("### Format changed", 1)[1]
        self.assertIn("**changed**", fmt)
        self.assertIn('<img src="https://raw.githubusercontent.com/o/r/base0/renders/m/Spin.gif"', fmt)
        self.assertIn('<img src="https://raw.githubusercontent.com/o/r/head1/renders/m/Spin.apng.png"', fmt)


class BookendHashGifTest(unittest.TestCase):
    """A GIF whose CLI ``sha256`` (first + last frame only) matches the baseline.

    compose-ai-tools#5681: ten `@AnimatedPreview` GIFs had new frame delays and
    redrawn middle frames under an unchanged bookend hash, and the hash match
    listed every one as Unchanged before the motion checks ever ran.
    """

    @classmethod
    def setUpClass(cls):
        try:
            from pixelmatch.contrib.PIL import pixelmatch  # noqa: F401
            from PIL import Image  # noqa: F401
        except ImportError:
            raise unittest.SkipTest("pixelmatch/Pillow not installed")

    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp)
        self.prior = self.tmp / "prior"
        (self.prior / "m").mkdir(parents=True)
        self.cur = self.tmp / "cur"
        self.cur.mkdir()
        _write_gif(self.prior / "m" / "X.gif", [40] * _FRAMES)

    def _detail(self, current: Path, *, scroll: bool = False, name: str = "X.gif"):
        # Same sha on both sides: the bookend frames match, by construction.
        return cp.change_detail(
            {"sha256": "bookends", "module": "m", "renderBasename": name,
             "pngPath": str(current), "scrollCapture": scroll},
            {"sha256": "bookends", "renderBasename": "X.gif"},
            self.prior,
        )

    def test_delay_change_under_a_matching_hash_is_a_timing_change(self):
        cur = _write_gif(self.cur / "X.gif", [40, 40, 80, 40])
        detail = self._detail(cur)
        self.assertIsNotNone(detail)
        self.assertEqual(detail["reasons"], ["timing"])
        self.assertIn("timing changed: avg 40.0 → 50.0 ms, total 160 → 200 ms",
                      detail["timing"])

    def test_frame_count_change_under_a_matching_hash_is_a_timing_change(self):
        from PIL import Image, ImageSequence
        cur = self.cur / "X.gif"
        with Image.open(self.prior / "m" / "X.gif") as im:
            frames = [f.convert("RGB") for f in ImageSequence.Iterator(im)]
        # One more middle frame (distinct, or Pillow would merge it into its
        # neighbour); the first and last frames are untouched.
        extra = frames[1].copy()
        extra.putpixel((0, 0), (0, 255, 0))
        frames = frames[:2] + [extra] + frames[2:]
        frames[0].save(cur, save_all=True, append_images=frames[1:],
                       duration=[40] * len(frames), loop=0, disposal=1)
        detail = self._detail(cur)
        self.assertIn("timing", detail["reasons"])
        self.assertIn("4 → 5 frames", detail["timing"])

    def test_identical_frames_and_delays_are_unchanged(self):
        cur = _write_gif(self.cur / "X.gif", [40] * _FRAMES)
        self.assertEqual(cur.read_bytes(), (self.prior / "m" / "X.gif").read_bytes())
        self.assertIsNone(self._detail(cur))

    def test_reencoded_same_pixels_and_delays_are_unchanged(self):
        # Different bytes (a comment extension), same frames and timing.
        data = (self.prior / "m" / "X.gif").read_bytes()
        cur = self.cur / "X.gif"
        cur.write_bytes(data[:-1] + b"\x21\xfe\x03abc\x00" + data[-1:])
        self.assertNotEqual(cur.read_bytes(), data)
        self.assertEqual(cp._frame_delays(cur), [40.0] * _FRAMES)
        self.assertIsNone(self._detail(cur))

    def test_container_change_under_a_matching_hash_is_a_format_change(self):
        # APNG bytes behind the same `.gif` name — the hash can't see it.
        cur = _write_apng(self.cur / "X.gif", _W, _H, _full_frames(delay=(40, 1000)))
        for scroll in (False, True):
            with self.subTest(scroll=scroll):
                detail = self._detail(cur, scroll=scroll)
                self.assertIsNotNone(detail)
                self.assertIn("format", detail["reasons"])
                self.assertEqual(detail["format"], ("gif", "apng"))

    def test_middle_frame_change_on_an_animated_gif_is_a_pixel_change(self):
        cur = _write_gif(self.cur / "X.gif", [40] * _FRAMES, changed_frame=1)
        self.assertEqual(self._detail(cur)["reasons"], ["pixels"])

    def test_scroll_gif_middle_frames_and_timing_stay_hidden(self):
        # #209: a scroll walk's frame sequence varies run to run, so its
        # matching bookend hash is still trusted for everything but the
        # container — pixels, delays and frame count included.
        cur = _write_gif(self.cur / "X.gif", [40, 40, 80, 40], changed_frame=2)
        self.assertIsNone(self._detail(cur, scroll=True))
        # Rows predating `scrollCapture` fall back to the `_SCROLL_` suffix.
        (self.prior / "m" / "X_SCROLL_gif.gif").write_bytes(
            (self.prior / "m" / "X.gif").read_bytes())
        self.assertIsNone(cp.change_detail(
            {"sha256": "b", "module": "m", "renderBasename": "X_SCROLL_gif.gif",
             "pngPath": str(cur)},
            {"sha256": "b", "renderBasename": "X_SCROLL_gif.gif"},
            self.prior,
        ))

    def test_unverifiable_falls_back_to_trusting_the_hash(self):
        cur = _write_gif(self.cur / "X.gif", [40, 40, 80, 40])
        # No baseline renders directory, or no prior file on disk.
        self.assertIsNone(cp.change_detail(
            {"sha256": "b", "module": "m", "renderBasename": "X.gif", "pngPath": str(cur)},
            {"sha256": "b", "renderBasename": "X.gif"},
            None,
        ))
        (self.prior / "m" / "X.gif").unlink()
        self.assertIsNone(self._detail(cur))

    def test_still_png_under_a_matching_hash_is_never_opened(self):
        self.assertIsNone(cp.change_detail(
            {"sha256": "s", "module": "m", "renderBasename": "X.png",
             "pngPath": str(self.cur / "absent.png")},
            {"sha256": "s", "renderBasename": "X.png"},
            self.prior,
        ))

    def test_load_cli_output_marks_scroll_captures(self):
        cli = self.tmp / "cli.json"
        cli.write_text(json.dumps({"previews": [_entry(
            id="S", module="m", captures=[
                _capture(png="/r/S.gif", sha="a", scroll={"mode": "GIF"}),
                _capture(png="/r/S_TIME_1ms.gif", sha="b", advanceTimeMillis=1),
            ])]}))
        out = cp.load_cli_output(cli)
        self.assertTrue(out["m/S"]["scrollCapture"])
        self.assertFalse(out["m/S#1"]["scrollCapture"])

    def _pipeline(self):
        """A baseline with an animated and a scroll GIF; this run re-times both
        under unchanged bookend hashes."""
        (self.prior / "m" / "Scroll.gif").write_bytes(
            (self.prior / "m" / "X.gif").read_bytes())
        baselines = self.tmp / "baselines.json"
        baselines.write_text(json.dumps({
            "m/X": {"sha256": "bx", "functionName": "FadeInBoxPreview",
                    "renderBasename": "X.gif", "module": "m"},
            "m/Scroll": {"sha256": "bs", "functionName": "ListScrollPreview",
                         "renderBasename": "Scroll.gif", "module": "m"},
        }))
        anim = _write_gif(self.cur / "X.gif", [40, 40, 80, 40])
        scroll = _write_gif(self.cur / "Scroll.gif", [40, 40, 80, 40], changed_frame=2)
        cli = self.tmp / "cli.json"
        cli.write_text(json.dumps({"previews": [
            _entry(id="X", module="m", function="FadeInBoxPreview",
                   captures=[_capture(png=str(anim), sha="bx")]),
            _entry(id="Scroll", module="m", function="ListScrollPreview",
                   captures=[_capture(png=str(scroll), sha="bs",
                                      scroll={"mode": "GIF"})]),
        ]}))
        return cli, baselines

    def test_compare_lists_the_retimed_gif_as_changed(self):
        import contextlib
        import io
        from types import SimpleNamespace
        cli, baselines = self._pipeline()
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            cp.cmd_compare(SimpleNamespace(
                cli_json=str(cli), baselines=str(baselines),
                repo="o/r", base_ref="base0", head_ref="head1",
                baseline_renders=str(self.prior),
            ))
        out = buf.getvalue()
        changed = out.split("### Changed", 1)[1]
        self.assertIn("FadeInBoxPreview", changed.split("Unchanged", 1)[0])
        self.assertIn("timing changed: avg 40.0 → 50.0 ms, total 160 → 200 ms", changed)
        self.assertNotIn("ListScrollPreview", changed.split("Unchanged", 1)[0])

    def test_copy_changed_publishes_the_retimed_gif_only(self):
        from types import SimpleNamespace
        cli, baselines = self._pipeline()
        out = self.tmp / "pr"
        cp.cmd_copy_changed(SimpleNamespace(
            cli_json=str(cli), baselines=str(baselines),
            output_dir=str(out), baseline_renders=str(self.prior),
        ))
        self.assertEqual(sorted(p.name for p in (out / "renders" / "m").iterdir()),
                         ["X.gif"])

    def test_stage_handoff_stages_matching_hash_gifs(self):
        # The publish job's `compare` opens them now, so their bytes travel.
        from types import SimpleNamespace
        cli, baselines = self._pipeline()
        out_dir = self.tmp / "_handoff" / "current"
        cp.cmd_stage_handoff(SimpleNamespace(
            cli_json=str(cli), baselines=str(baselines), output_dir=str(out_dir),
            path_prefix="_handoff/current",
            rewrite_json=str(self.tmp / "_handoff" / "_previews.json"),
        ))
        self.assertEqual(sorted(p.name for p in (out_dir / "m").iterdir()),
                         ["Scroll.gif", "X.gif"])


if __name__ == "__main__":
    unittest.main()
