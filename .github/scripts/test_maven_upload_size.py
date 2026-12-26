#!/usr/bin/env python3
"""Tests for maven-upload-size.py."""
import importlib.util
import json
import os
import pathlib
import tempfile
import unittest

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-upload-size.py", here.parent / "maven-upload-size.py") if p.is_file())
spec = importlib.util.spec_from_file_location("maven_upload_size", script)
size = importlib.util.module_from_spec(spec)
spec.loader.exec_module(size)


class EstimateTest(unittest.TestCase):
    def test_signatures_and_checksums_are_added(self):
        got = size.estimate(["lib", "core"], {"lib": [5, 1000], "core": [4, 10], "other": [9, 9]})
        self.assertEqual(got["modules"]["lib"], {"files": 20, "bytes": 1000 + 5 * 267})
        self.assertEqual((got["files"], got["bytes"], got["unknown"]), (36, 1010 + 9 * 267, []))

    def test_a_module_with_no_record_is_unknown(self):
        got = size.estimate(["lib", "fresh"], {"lib": [1, 1]})
        self.assertEqual((got["files"], got["unknown"]), (4, ["fresh"]))

    def test_the_recorded_sizes_are_readable(self):
        sizes = json.loads(size.SIZES.read_text())
        self.assertEqual(size.estimate(sizes, sizes)["unknown"], [])


class MeasureTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.group = pathlib.Path(tmp.name)

    def put(self, artifact, version, name, data, age=0):
        d = self.group / artifact / version
        d.mkdir(parents=True, exist_ok=True)
        (d / name).write_text(data)
        os.utime(d, (1000 - age, 1000 - age))

    def test_the_last_build_with_its_targets(self):
        at = {"available-at": {"module": "lib-jvm"}}
        metadata = json.dumps({"variants": [{"name": "metadata"}, at, at]})
        self.put("lib", "1.0", "lib-1.0.jar", "old build", age=10)
        self.put("lib", "1.1", "lib-1.1.module", metadata)
        self.put("lib", "1.1", "lib-1.1.jar", "12345")
        self.put("lib", "1.1", "lib-1.1.jar.asc", "signature")
        self.put("lib-jvm", "1.1", "lib-jvm-1.1.jar", "123")
        self.put("lib-desktop", "1.1", "lib-desktop-1.1.jar", "a module of its own")
        self.assertEqual(size.measure(self.group, "lib"), [3, len(metadata) + 8])

    def test_a_target_that_was_not_built_is_an_error(self):
        self.put("lib", "1.1", "lib-1.1.module", json.dumps({"variants": [{"available-at": {"module": "lib-ios"}}]}))
        with self.assertRaises(ValueError):
            size.measure(self.group, "lib")


if __name__ == "__main__":
    unittest.main()
