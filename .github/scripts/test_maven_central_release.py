#!/usr/bin/env python3
"""Tests for how maven-publish-plan.sh finds a module's published version when Maven Central refuses."""
import functools
import io
import pathlib
import re
import sys
import threading
import time
import types
import unittest
import urllib.error
import urllib.request
from contextlib import redirect_stderr
from xml.etree import ElementTree

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-publish-plan.sh", here.parent / "maven-publish-plan.sh") if p.is_file())
# The plan is one program inside the shell script; this is the part of it under test.
source = re.search(r"^def ask\(.*?(?=^if manifest_path:)", script.read_text(), re.S | re.M).group(0)

DAY = 86400


class CentralReleaseTest(unittest.TestCase):
    def find(self, central, mirror, tags=(("v1.10.0", DAY, "a"), ("v1.9.0", 9 * DAY, "b")), boms={}, from_bom=False):
        """`central` is its answers in turn, the last repeating; an int is an HTTP status.

        Tags are (name, age, commit). `boms` is the version each release's BOM names for the module;
        None for a BOM that doesn't name it. One that isn't there is a 404 from both repositories.
        """
        self.asked, self.waited = [], []
        answers = {"central": list(central), "mirror": [mirror]}

        def urlopen(url, timeout):
            name = url.split("/")[0]
            if url.endswith(".pom"):
                answer = boms.get(url.split("/")[-2], 404)
                if isinstance(answer, int):
                    raise urllib.error.HTTPError(url, answer, "refused", {}, None)
                pin = f"<dependency><groupId>g</groupId><artifactId>lib</artifactId><version>{answer}</version></dependency>"
                return io.BytesIO(f"<project><dependencyManagement><dependencies>{pin if answer else ''}</dependencies></dependencyManagement></project>".encode())
            self.asked.append(name)
            answer = answers[name].pop(0) if len(answers[name]) > 1 else answers[name][0]
            if isinstance(answer, int):
                raise urllib.error.HTTPError(url, answer, "refused", {}, None)
            return io.BytesIO(answer.encode() if "<" in answer else f"<release>{answer}</release>".encode())

        def git(command, *args):
            if command == "rev-parse":
                return "headcommit\n"
            return "".join(f"{int(time.time() - age)} {commit}  {name}\n" for name, age, commit in tags)

        scope = {
            "CENTRAL": "central", "MIRROR": "mirror", "GROUP_PATH": "g", "head": "HEAD", "git": git, "re": re, "sys": sys,
            "BOM": "the-bom", "from_bom": from_bom, "functools": functools, "threading": threading, "ElementTree": ElementTree,
            "urllib": types.SimpleNamespace(request=types.SimpleNamespace(urlopen=urlopen), error=urllib.error),
            "time": types.SimpleNamespace(time=time.time, sleep=self.waited.append),
        }
        exec(source, scope)
        self.log = io.StringIO()
        with redirect_stderr(self.log):
            return scope["central_release"]("lib")

    def test_central_answers(self):
        self.assertEqual(self.find(["1.2.0"], "1.1.0"), "1.2.0")
        self.assertEqual(self.asked, ["central"])

    def test_the_mirrors_answer_is_taken_when_the_last_release_confirms_it(self):
        for status in (429, 404, 503):
            with self.subTest(status):
                self.assertEqual(self.find([status], "1.9.0", boms={"1.10.0": "1.9.0"}), "1.9.0")
                self.assertEqual(self.waited, [])

    def test_the_mirrors_answer_is_not_taken_when_the_last_release_names_another(self):
        self.assertIsNone(self.find([429], "1.9.0", boms={"1.10.0": "1.10.0"}))
        self.assertIn("names 1.10.0); publishing", self.log.getvalue())
        self.assertEqual(self.waited, [5, 15, 30])

    def test_the_mirrors_answer_is_not_taken_without_a_bom_to_confirm_it(self):
        for name, boms in (
            ("refused", {"1.10.0": 429, "1.9.0": "1.9.0"}),
            ("does not name it", {"1.10.0": None}),
            ("too new for the mirror to have", {"1.9.0": "1.9.0"}),
        ):
            with self.subTest(name):
                self.assertIsNone(self.find([429], "1.9.0", boms=boms))

    def test_a_release_that_uploaded_nothing_has_no_bom(self):
        tags = [("v1.10.0", 3 * DAY, "a"), ("v1.9.0", 9 * DAY, "b")]
        self.assertEqual(self.find([429], "1.9.0", tags, {"1.9.0": "1.9.0"}), "1.9.0")

    def test_tags_are_ordered_as_versions(self):
        tags = [("v1.9.0", 9 * DAY, "b"), ("v1.10.0", 8 * DAY, "a"), ("v1.11.0-rc1", DAY, "c")]
        self.assertEqual(self.find([429], "1.10.0", tags, {"1.10.0": "1.10.0", "1.9.0": "1.9.0"}), "1.10.0")

    def test_a_new_module_publishes_at_once(self):
        self.assertIsNone(self.find([404], 404, boms={"1.10.0": None}))
        self.assertEqual(self.waited, [])

    def test_a_module_the_last_release_names_is_not_new(self):
        self.assertEqual(self.find([404, "1.9.0"], 404, boms={"1.10.0": "1.9.0"}), "1.9.0")
        self.assertEqual(self.waited, [5])

    def test_central_is_asked_again_when_the_mirror_fails_too(self):
        self.assertEqual(self.find([404, "1.10.0"], 503), "1.10.0")
        self.assertEqual(self.waited, [5])

    def test_an_unclear_answer_publishes(self):
        self.assertIsNone(self.find([429], "<html>busy</html>", boms={"1.10.0": "1.9.0"}))

    def test_a_release_asks_central_again_then_takes_a_confirmed_answer(self):
        tags = [("v1.10.0", 60, "headcommit"), ("v1.9.0", 9 * DAY, "b")]
        self.assertEqual(self.find([429], "1.9.0", tags, {"1.9.0": "1.9.0"}), "1.9.0")
        self.assertEqual(self.waited, [5, 15, 30])

    def test_a_retried_release_sees_what_it_already_uploaded(self):
        tags = [("v1.10.0", 5 * DAY, "headcommit"), ("v1.9.0", 9 * DAY, "b")]
        self.assertEqual(self.find([429, "1.10.0"], "1.9.0", tags, {"1.9.0": "1.9.0"}), "1.10.0")
        self.assertEqual(self.find([429], "1.10.0", tags, {"1.9.0": "1.9.0"}), "1.10.0")


if __name__ == "__main__":
    unittest.main()
