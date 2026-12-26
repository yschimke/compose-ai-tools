#!/usr/bin/env python3
"""Tests for maven-upload-report.py."""
import importlib.util
import json
import pathlib
import tempfile
import unittest
import zipfile

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-upload-report.py", here.parent / "maven-upload-report.py") if p.is_file())
spec = importlib.util.spec_from_file_location("maven_upload_report", script)
report = importlib.util.module_from_spec(spec)
spec.loader.exec_module(report)


class MeasureTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = pathlib.Path(directory.name)

    def bundle(self, path, files):
        (self.root / path).parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(self.root / path, "w", zipfile.ZIP_DEFLATED) as z:
            for name, size in files.items():
                z.writestr(name, "x" * size)

    def test_every_build_and_file_is_counted_at_its_full_size(self):
        self.bundle("build/publish/g-1.2.0-1.zip", {"g/h/lib/1.2.0/lib-1.2.0.jar": 5000, "g/h/lib/1.2.0/lib-1.2.0.jar.md5": 32})
        self.bundle("plugin/build/publish/g-1.2.0-2.zip", {"g/h/plugin/1.2.0/plugin-1.2.0.pom": 100})
        self.bundle("build/distributions/app.zip", {"a/b/c/d": 9})
        got = report.measure(self.root, "v1.2.0", "success")
        self.assertEqual(got["coordinates"], {"lib:1.2.0": {"files": 2, "bytes": 5032}, "plugin:1.2.0": {"files": 1, "bytes": 100}})
        self.assertEqual((got["files"], got["bytes"]), (3, 5132))

    def test_no_bundle_is_nothing_uploaded(self):
        text = report.body(report.measure(self.root, "v1.2.0", "success"))
        self.assertIn("Nothing was uploaded for v1.2.0.\n", text)


def made(outcome="success", coordinates=("lib:1.2.0",)):
    each = {"files": 20, "bytes": 1_500_000}
    return {"tag": "v1.2.0", "outcome": outcome, "files": 20 * len(coordinates), "bytes": 1_500_000 * len(coordinates),
            "coordinates": {c: each for c in coordinates}}


class BodyTest(unittest.TestCase):
    def test_a_successful_upload(self):
        self.assertIn("v1.2.0 uploaded **40 files, 3.0 MB**, as 2 coordinates.", report.body(made(coordinates=("a:1", "b:1"))))

    def test_a_failed_one_does_not_claim_an_upload(self):
        text = report.body(made("failure"))
        self.assertIn("didn't succeed (failure)", text)
        self.assertNotIn("uploaded **", text)

    def test_a_failure_before_the_upload(self):
        self.assertIn("The publishing step didn't succeed (skipped).", report.body(made("skipped", ())))


class CommentTest(unittest.TestCase):
    def comment(self, made, pulls, comments=()):
        self.posted = []

        def gh(*args, input=None):
            if "POST" in args:
                self.posted.append((args[2], json.loads(input)["body"]))
                return ""
            return json.dumps(pulls if args[0].endswith("/pulls") else [{"body": c} for c in comments])

        return report.comment(made, "o/r", gh)

    release = [{"number": 6, "head": {"ref": "agent/x"}}, {"number": 7, "head": {"ref": "release-please--branches--main"}}]

    def test_it_goes_on_the_release_pr(self):
        self.comment(made(), self.release, ["<!-- maven-upload-report -->\nan earlier attempt"])
        self.assertEqual([url for url, _ in self.posted], ["repos/o/r/issues/7/comments"])
        self.assertTrue(self.posted[0][1].startswith(report.MARKER))

    def test_a_rerun_that_uploaded_nothing_says_nothing_more(self):
        self.comment(made(coordinates=()), self.release, ["<!-- maven-upload-report -->\nuploaded"])
        self.assertEqual(self.posted, [])
        self.comment(made(coordinates=()), self.release, ["hello"])
        self.assertEqual(len(self.posted), 1)

    def test_a_tag_with_no_release_pr(self):
        self.comment(made(), [])
        self.assertEqual(self.posted, [])


if __name__ == "__main__":
    unittest.main()
