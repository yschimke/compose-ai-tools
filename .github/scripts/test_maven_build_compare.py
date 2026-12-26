#!/usr/bin/env python3
"""Tests for maven-build-compare.py, against a Maven Central held in memory."""
import hashlib
import importlib.util
import json
import pathlib
import tempfile
import unittest

spec = importlib.util.spec_from_file_location(
    "maven_build_compare", pathlib.Path(__file__).with_name("maven-build-compare.py"))
compare = importlib.util.module_from_spec(spec)
spec.loader.exec_module(compare)

G = "ee.schimke.composeai"


def pom(sibling="1.0.0", okio="3.0.0"):
    def dependency(group, artifact, version):
        return (f"<dependency>\n<groupId>{group}</groupId>\n<artifactId>{artifact}</artifactId>\n"
                f"<version>{version}</version>\n</dependency>")
    return (dependency(G, "daemon-bom", sibling) + dependency("com.squareup.okio", "okio", okio)).encode()


def module(sibling="1.0.0", okio="3.0.0", gradle="9.0", sha="a"):
    return json.dumps({
        "createdBy": {"gradle": {"version": gradle}},
        "variants": [{"name": "api", "files": [{"sha1": sha}], "dependencies": [
            {"group": G, "module": "daemon-bom", "version": {"requires": sibling}},
            {"group": "com.squareup.okio", "module": "okio", "version": {"requires": okio}}]}],
    }).encode()


class MavenBuildCompareTest(unittest.TestCase):
    def differences(self, built, central):
        """Each maps a file suffix to its bytes."""
        # Every published module has a POM, which is how its version is known to be there.
        served = {"ee/schimke/composeai/lib/1.0.0/lib-1.0.0.pom.sha1": b"0"} if central else {}
        for suffix, data in central.items():
            path = f"ee/schimke/composeai/lib/1.0.0/lib-1.0.0{suffix}"
            served[path], served[f"{path}.sha1"] = data, hashlib.sha1(data).hexdigest().encode()
        with tempfile.TemporaryDirectory() as repo:
            directory = pathlib.Path(repo, "ee/schimke/composeai/lib/1.0.0")
            directory.mkdir(parents=True)
            for suffix, data in built.items():
                (directory / f"lib-1.0.0{suffix}").write_bytes(data)
            return compare.differences("lib", "1.0.0", repo, served.get)

    def test_identical_files(self):
        files = {".jar": b"x", ".pom": pom(), ".module": module()}
        self.assertEqual(self.differences(files, files), [])

    def test_a_changed_jar(self):
        self.assertEqual(self.differences({".jar": b"y", "-sources.jar": b"s"}, {".jar": b"x", "-sources.jar": b"s"}), ["jar"])

    def test_a_file_central_does_not_have(self):
        self.assertEqual(self.differences({".jar": b"x", "-sources.jar": b"s"}, {".jar": b"x"}), ["sources.jar"])

    def test_sibling_and_gradle_versions_are_ignored(self):
        self.assertEqual(self.differences(
            {".pom": pom(sibling="2.0.0"), ".module": module(sibling="2.0.0", gradle="9.1")},
            {".pom": pom(), ".module": module()}), [])

    def test_another_dependency_is_a_difference(self):
        self.assertEqual(self.differences(
            {".pom": pom(okio="3.1.0"), ".module": module(okio="3.1.0")},
            {".pom": pom(), ".module": module()}), ["module", "pom"])

    def test_metadata_naming_other_files_is_a_difference(self):
        self.assertEqual(self.differences({".module": module(sha="b")}, {".module": module()}), ["module"])

    def test_a_version_the_mirror_does_not_have_yet(self):
        self.assertIsNone(self.differences({".jar": b"x"}, {}))

    def test_a_changed_target_of_a_multiplatform_module(self):
        metadata = json.dumps({"variants": [{"available-at": {"module": f"lib-{t}"}} for t in ("jvm", "jvm", "js", "new")]}).encode()
        built = {("lib", ".module"): metadata, ("lib-jvm", ".jar"): b"new", ("lib-js", ".klib"): b"same", ("lib-new", ".klib"): b"x"}
        served = {}
        for (a, suffix), data in {**built, ("lib-jvm", ".jar"): b"old"}.items():
            if a != "lib-new":
                path = f"ee/schimke/composeai/{a}/1.0.0/{a}-1.0.0"
                served[f"{path}.pom.sha1"], served[f"{path}{suffix}.sha1"] = b"0", hashlib.sha1(data).hexdigest().encode()
        with tempfile.TemporaryDirectory() as repo:
            for (a, suffix), data in built.items():
                directory = pathlib.Path(repo, "ee/schimke/composeai", a, "1.0.0")
                directory.mkdir(parents=True)
                (directory / f"{a}-1.0.0{suffix}").write_bytes(data)
            self.assertEqual(compare.differences("lib", "1.0.0", repo, served.get), ["lib-jvm: jar", "lib-new: not on Maven Central"])

    def test_nothing_built_is_an_error(self):
        with self.assertRaises(ValueError):
            self.differences({}, {".jar": b"x"})

    def test_report_warns_about_a_missed_module(self):
        text = compare.report({"a": ["jar"], "b": ["pom"]}, set(), {"a", "c"}, 5, "abc")
        self.assertIn("leaves out `b`, which differs from Maven Central", text)
        self.assertIn("**2 of 5 modules** differ", text)
        self.assertIn("because of the plan's rules: `c`.", text)

    def test_report_of_a_plan_that_covers_everything(self):
        text = compare.report({"a": ["jar"]}, {"new"}, {"a", "new"}, 5, "abc")
        self.assertIn("leaves out nothing that changed", text)
        self.assertIn("- `new`: no version found on Maven Central", text)

    def test_report_of_a_module_that_cannot_be_compared_yet(self):
        text = compare.report({}, set(), {"fresh"}, 5, "abc", {"fresh"})
        self.assertIn("published in the last day or so: `fresh`.", text)
        self.assertNotIn("plan's rules", text)


if __name__ == "__main__":
    unittest.main()
