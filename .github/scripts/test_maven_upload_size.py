#!/usr/bin/env python3
"""Tests for maven-upload-size.py, against a listing held in memory."""
import importlib.util
import json
import pathlib
import unittest

here = pathlib.Path(__file__).resolve().parent
script = next(p for p in (here / "maven-upload-size.py", here.parent / "maven-upload-size.py") if p.is_file())
spec = importlib.util.spec_from_file_location("maven_upload_size", script)
size = importlib.util.module_from_spec(spec)
spec.loader.exec_module(size)

FILES = {
    "maven2/g/lib/1.9.0/lib.jar": 5,
    "maven2/g/lib/1.10.0/lib.jar": 100,
    "maven2/g/lib/1.10.0/lib.jar.asc": 1,
    "maven2/g/lib/1.10.0/lib-1.10.0.module": 10,
    "maven2/g/lib/1.10.0/index.html": 1000,
    "maven2/g/lib/2.0.0-SNAPSHOT/lib.jar": 7,
    "maven2/g/lib-jvm/1.10.0/lib-jvm.jar": 20,
    "maven2/g/lib-desktop/1.10.0/lib-desktop.jar": 50,
    "maven2/g/lib-core/1.10.0/lib-core.jar": 3,
}


def listing(prefix, directories):
    below = {n: s for n, s in FILES.items() if n.startswith(prefix)}
    if directories:
        return sorted({n[len(prefix):].split("/")[0] for n in below})
    return list(below.items())


def download(path):
    assert path == "maven2/g/lib/1.10.0/lib-1.10.0.module", path
    target = {"name": "jvmApi", "available-at": {"group": "g", "module": "lib-jvm", "version": "1.10.0"}}
    return json.dumps({"variants": [{"name": "metadata"}, target, dict(target, name="jvmRuntime")]})


class MavenUploadSizeTest(unittest.TestCase):
    def test_newest_version_with_its_targets(self):
        # 1.10.0 over 1.9.0; its `jvm` target counts, and `lib-desktop`, a module of its own, doesn't.
        self.assertEqual(size.estimate("g", ["lib"], listing, download)["modules"], {"lib": {"files": 4, "bytes": 131}})

    def test_totals(self):
        got = size.estimate("g", ["lib", "lib-core"], listing, download)
        self.assertEqual((got["files"], got["bytes"], got["unknown"]), (5, 134, []))

    def test_a_new_module_is_unknown(self):
        got = size.estimate("g", ["lib-core", "fresh"], listing, download)
        self.assertEqual((got["files"], got["unknown"]), (1, ["fresh"]))

    def test_an_empty_listing_is_an_error(self):
        with self.assertRaises(ValueError):
            size.estimate("nowhere", ["lib"], listing, download)


if __name__ == "__main__":
    unittest.main()
