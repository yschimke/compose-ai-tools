#!/usr/bin/env python3
"""Tests for how maven-publish-plan.sh finds a module's published version when Maven Central refuses."""
import io
import pathlib
import re
import sys
import time
import types
import unittest
import urllib.error
import urllib.request
from contextlib import redirect_stderr

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-publish-plan.sh", here.parent / "maven-publish-plan.sh") if p.is_file())
# The plan is one program inside the shell script; this is the part of it under test.
source = re.search(r"^def ask\(.*?(?=^if manifest_path:)", script.read_text(), re.S | re.M).group(0)

DAY = 86400


class CentralReleaseTest(unittest.TestCase):
    def find(self, central, mirror, tags=()):
        """`central` is its answers in turn, the last repeating; an int is an HTTP status. Tags are (name, age, commit)."""
        self.asked, self.waited = [], []
        answers = {"central": list(central), "mirror": [mirror]}

        def urlopen(url, timeout):
            name = url.split("/")[0]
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

    def test_a_refusal_takes_the_mirrors_answer(self):
        for status in (429, 404, 503):
            with self.subTest(status):
                self.assertEqual(self.find([status], "1.2.0", [("v1.2.0", DAY, "a"), ("v1.1.0", 9 * DAY, "b")]), "1.2.0")
                self.assertEqual(self.waited, [])

    def test_a_new_module_publishes_at_once(self):
        self.assertIsNone(self.find([404], 404))
        self.assertEqual(self.waited, [])

    def test_central_is_asked_again_when_the_mirror_fails_too(self):
        self.assertEqual(self.find([404, "1.10.0"], 503), "1.10.0")
        self.assertEqual(self.waited, [5])

    def test_a_refusal_for_a_module_the_mirror_lacks_publishes(self):
        self.assertIsNone(self.find([429], 404))
        self.assertIn("publishing", self.log.getvalue())

    def test_an_unclear_answer_publishes(self):
        self.assertIsNone(self.find([429], "<html>busy</html>"))

    def test_a_release_the_mirror_may_not_have_yet_publishes(self):
        self.assertIsNone(self.find([429], "1.9.0", [("v1.10.0", DAY, "a")]))
        self.assertIn("may be older than v1.10.0", self.log.getvalue())

    def test_central_is_asked_again_before_giving_up(self):
        self.assertEqual(self.find([429, 429, "1.10.0"], "1.9.0", [("v1.10.0", DAY, "a")]), "1.10.0")
        self.assertEqual(self.waited, [5, 15])

    def test_a_release_asks_central_again_then_takes_the_mirrors_answer(self):
        self.assertEqual(self.find([429], "1.9.0", [("v1.10.0", 60, "headcommit")]), "1.9.0")
        self.assertEqual(self.waited, [5, 15, 30])

    def test_a_retried_release_sees_what_it_already_uploaded(self):
        self.assertEqual(self.find([429, "1.10.0"], "1.9.0", [("v1.10.0", 5 * DAY, "headcommit")]), "1.10.0")

    def test_an_older_release_is_on_the_mirror(self):
        # 1.10.0 left this module out: it is still at 1.9.0.
        self.assertEqual(self.find([429], "1.9.0", [("v1.10.0", 3 * DAY, "a")]), "1.9.0")


if __name__ == "__main__":
    unittest.main()
