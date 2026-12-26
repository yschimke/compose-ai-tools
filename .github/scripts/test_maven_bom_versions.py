#!/usr/bin/env python3
"""Tests for how maven-publish-plan.sh reads the published versions from the last release's BOM."""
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
from concurrent.futures import ThreadPoolExecutor
from contextlib import redirect_stderr
from xml.etree import ElementTree

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-publish-plan.sh", here.parent / "maven-publish-plan.sh") if p.is_file())
# The plan is one program inside the shell script; this is the part of it under test.
source = re.search(r"^def release_tags\(.*?(?=^if manifest_path:)", script.read_text(), re.S | re.M).group(0)

POM = """<project xmlns="http://maven.apache.org/POM/4.0.0"><dependencyManagement><dependencies>
<dependency><groupId>g.h</groupId><artifactId>old</artifactId><version>1.2.0</version></dependency>
<dependency><groupId>g.h</groupId><artifactId>new</artifactId><version>1.4.0</version></dependency>
<dependency><groupId>g.h</groupId><artifactId>gone</artifactId><version>1.0.0</version></dependency>
<dependency><groupId>other</groupId><artifactId>added</artifactId><version>9.9.9</version></dependency>
</dependencies></dependencyManagement></project>"""


class BomVersionsTest(unittest.TestCase):
    def find(self, aids, answers, central={}, from_bom=True):
        """`answers` is what each repository says for a BOM, by "repository/version"; a missing one is a 404."""
        self.looked_up, self.fetched = [], []

        def central_release(aid):
            self.looked_up.append(aid)
            return central.get(aid)

        def urlopen(url, timeout):
            self.fetched.append(url)
            answer = answers.get(f"{url.split('/')[0]}/{url.split('/')[-2]}", 404)
            if isinstance(answer, int):
                raise urllib.error.HTTPError(url, answer, "refused", {}, None)
            return io.BytesIO(answer.encode())

        def git(command, *args):
            return "headcommit\n" if command == "rev-parse" else f"{int(time.time())} b  v1.5.0\n{int(time.time())} a  v1.4.0\n"

        scope = {
            "CENTRAL": "central", "MIRROR": "mirror", "GROUP_PATH": "g/h", "BOM": "the-bom", "from_bom": from_bom, "sys": sys,
            "ElementTree": ElementTree, "ThreadPoolExecutor": ThreadPoolExecutor, "functools": functools, "threading": threading,
            "git": git, "head": "HEAD", "re": re, "time": time,
            "urllib": types.SimpleNamespace(request=types.SimpleNamespace(urlopen=urlopen), error=urllib.error),
        }
        exec(source, scope)
        scope["central_release"] = central_release
        with redirect_stderr(io.StringIO()):
            return scope["published_versions"](set(aids))

    def test_a_module_the_bom_names_needs_no_lookup(self):
        self.assertEqual(self.find(["old", "new"], {"central/1.5.0": POM}), {"old": "1.2.0", "new": "1.4.0"})
        self.assertEqual(self.looked_up, [])
        self.assertEqual(self.fetched, ["central/g/h/the-bom/1.5.0/the-bom-1.5.0.pom"])

    def test_a_release_looks_every_module_up(self):
        # "old" went up at 1.5.0 in a release that failed before its BOM did.
        central = {"old": "1.5.0", "new": "1.4.0"}
        self.assertEqual(self.find(["old", "new"], {"central/1.4.0": POM}, central, from_bom=False), central)
        self.assertEqual((self.looked_up, self.fetched), (["new", "old"], []))

    def test_a_module_the_bom_does_not_name_is_looked_up(self):
        self.assertEqual(self.find(["old", "added"], {"central/1.5.0": POM}), {"old": "1.2.0"})
        self.assertEqual(self.looked_up, ["added"])

    def test_the_bom_comes_from_the_mirror_when_central_refuses(self):
        self.assertEqual(self.find(["old"], {"central/1.5.0": 429, "mirror/1.5.0": POM}), {"old": "1.2.0"})
        self.assertEqual(self.looked_up, [])

    def test_a_release_without_a_bom_is_passed_over(self):
        self.assertEqual(self.find(["old", "the-bom"], {"central/1.4.0": POM}), {"old": "1.2.0", "the-bom": "1.4.0"})

    def test_every_module_is_looked_up_without_a_bom(self):
        central = {"old": "1.2.0", "new": "1.4.0"}
        for name, answers in (
            ("refused", {"central/1.5.0": 429, "mirror/1.5.0": 429, "central/1.4.0": POM}),
            ("not a POM", {"central/1.5.0": "<html>busy</html>", "mirror/1.5.0": "busy"}),
            ("never published", {}),
        ):
            with self.subTest(name):
                self.assertEqual(self.find(["old", "new"], answers, central), central)
                self.assertEqual(self.looked_up, ["new", "old"])


if __name__ == "__main__":
    unittest.main()
