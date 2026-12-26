#!/usr/bin/env python3
"""Tests for how maven-publish-plan.sh reads the published versions from the BOM."""
import io
import pathlib
import re
import sys
import types
import unittest
from concurrent.futures import ThreadPoolExecutor
from contextlib import redirect_stderr
from xml.etree import ElementTree

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-publish-plan.sh", here.parent / "maven-publish-plan.sh") if p.is_file())
# The plan is one program inside the shell script; this is the part of it under test.
source = re.search(r"^def bom_versions\(.*?(?=^if manifest_path:)", script.read_text(), re.S | re.M).group(0)

POM = """<project xmlns="http://maven.apache.org/POM/4.0.0"><dependencyManagement><dependencies>
<dependency><groupId>g.h</groupId><artifactId>old</artifactId><version>1.2.0</version></dependency>
<dependency><groupId>g.h</groupId><artifactId>new</artifactId><version>1.4.0</version></dependency>
<dependency><groupId>g.h</groupId><artifactId>gone</artifactId><version>1.0.0</version></dependency>
<dependency><groupId>other</groupId><artifactId>added</artifactId><version>9.9.9</version></dependency>
</dependencies></dependencyManagement></project>"""


class BomVersionsTest(unittest.TestCase):
    def find(self, aids, central, poms, from_bom=True):
        """`central` is what is published by artifact; `poms` is what each repository answers for the BOM."""
        self.looked_up, self.fetched = [], []

        def central_release(aid):
            self.looked_up.append(aid)
            return central.get(aid)

        def urlopen(url, timeout):
            self.fetched.append(url)
            answer = poms[url.split("/")[0]]
            if answer is None:
                raise OSError("said 429")
            return io.BytesIO(answer.encode())

        scope = {
            "CENTRAL": "central", "MIRROR": "mirror", "GROUP_PATH": "g/h", "BOM": "the-bom", "from_bom": from_bom, "sys": sys,
            "ElementTree": ElementTree, "ThreadPoolExecutor": ThreadPoolExecutor, "central_release": central_release,
            "urllib": types.SimpleNamespace(request=types.SimpleNamespace(urlopen=urlopen)),
        }
        exec(source, scope)
        with redirect_stderr(io.StringIO()):
            return scope["published_versions"](set(aids))

    central = {"the-bom": "1.4.0", "old": "1.2.0", "new": "1.4.0"}

    def test_a_module_the_bom_names_needs_no_lookup(self):
        self.assertEqual(self.find(["old", "new"], self.central, {"central": POM}), {"old": "1.2.0", "new": "1.4.0"})
        self.assertEqual(self.looked_up, ["the-bom"])
        self.assertEqual(self.fetched, ["central/g/h/the-bom/1.4.0/the-bom-1.4.0.pom"])

    def test_a_release_looks_every_module_up(self):
        # "old" went up at 1.5.0 in a release that failed before its BOM did.
        central = {**self.central, "old": "1.5.0"}
        self.assertEqual(self.find(["old", "new"], central, {"central": POM}, from_bom=False), {"old": "1.5.0", "new": "1.4.0"})
        self.assertEqual((self.looked_up, self.fetched), (["new", "old"], []))

    def test_a_module_the_bom_does_not_name_is_looked_up(self):
        self.assertEqual(self.find(["old", "added"], self.central, {"central": POM}), {"old": "1.2.0"})
        self.assertEqual(self.looked_up, ["the-bom", "added"])

    def test_the_bom_comes_from_the_mirror_when_central_refuses(self):
        self.assertEqual(self.find(["old"], self.central, {"central": None, "mirror": POM}), {"old": "1.2.0"})
        self.assertEqual(self.looked_up, ["the-bom"])

    def test_every_module_is_looked_up_without_a_bom(self):
        for name, central, poms in (
            ("refused", self.central, {"central": None, "mirror": None}),
            ("not a POM", self.central, {"central": "<html>busy</html>", "mirror": "busy"}),
            ("never published", {**self.central, "the-bom": None}, {}),
        ):
            with self.subTest(name):
                self.assertEqual(self.find(["old", "new"], central, poms), {"old": "1.2.0", "new": "1.4.0"})
                self.assertEqual(self.looked_up, ["the-bom", "new", "old"])

    def test_the_boms_own_version_is_reported_when_asked_for(self):
        self.assertEqual(self.find(["old", "the-bom"], self.central, {"central": POM}), {"old": "1.2.0", "the-bom": "1.4.0"})
        self.assertEqual(self.looked_up, ["the-bom"])


if __name__ == "__main__":
    unittest.main()
