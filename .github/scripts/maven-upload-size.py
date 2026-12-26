#!/usr/bin/env python3
"""Estimates how many files, and how many bytes, a release uploads to Maven Central.

    maven-upload-size.py GROUP_PATH ARTIFACT_ID...

Prints JSON: `files`, `bytes`, `modules` (artifact id -> its own `files` and `bytes`) and `unknown`
(the artifact ids Central has no version of). Exits non-zero, printing nothing, when it can't tell.

The estimate is what the newest version of each module on Central holds, signatures and checksums
included: a module changes size slowly, and this needs no build. A multiplatform module is several
coordinates (`x`, `x-jvm`, `x-iosarm64`, ...), which `x`'s own Gradle metadata names.

Sizes come from Google's public mirror of Central, which lists a directory with exact sizes in one
request. It runs about a day behind, so a version released today is sized from the one before it.
"""
import json
import re
import sys
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor

LISTING = "https://storage.googleapis.com/storage/v1/b/maven-central/o"
FILE = "https://storage.googleapis.com/maven-central"


def listing(prefix, directories):
    """The directories under `prefix`, or every (path, size) below it."""
    out, page = [], None
    while True:
        query = {"prefix": prefix, "fields": "nextPageToken,prefixes,items(name,size)", "maxResults": "1000"}
        if directories:
            query["delimiter"] = "/"
        if page:
            query["pageToken"] = page
        with urllib.request.urlopen(f"{LISTING}?{urllib.parse.urlencode(query)}", timeout=30) as r:
            data = json.load(r)
        if directories:
            out += [p[len(prefix):].rstrip("/") for p in data.get("prefixes", [])]
        else:
            out += [(i["name"], int(i["size"])) for i in data.get("items", [])]
        page = data.get("nextPageToken")
        if not page:
            return out


def download(path):
    with urllib.request.urlopen(f"{FILE}/{urllib.parse.quote(path)}", timeout=30) as r:
        return r.read()


def newest(versions):
    """The highest release among `versions`, leaving out pre-releases, or None."""
    releases = [v for v in versions if re.fullmatch(r"\d+(\.\d+)*", v)]
    return max(releases, key=lambda v: [int(n) for n in v.split(".")], default=None)


def module_size(group, artifact, listing, download):
    """`{files, bytes}` of the newest version of `artifact` and its targets, or None if it has none."""
    version = newest(listing(f"{group}/{artifact}/", True))
    if version is None:
        return None

    def files(a):
        # The mirror's own directory page is not an uploaded file.
        return [(n, s) for n, s in listing(f"{group}/{a}/{version}/", False) if not n.endswith("/index.html")]

    uploaded = files(artifact)
    metadata = f"{group}/{artifact}/{version}/{artifact}-{version}.module"
    if any(name == metadata for name, _ in uploaded):
        variants = json.loads(download(metadata)).get("variants", [])
        for target in sorted({v["available-at"]["module"] for v in variants if "available-at" in v}):
            uploaded += files(target)
    return {"files": len(uploaded), "bytes": sum(size for _, size in uploaded)}


def estimate(group_path, artifacts, listing=listing, download=download):
    group = f"maven2/{group_path}"
    if not listing(f"{group}/", True):
        raise ValueError(f"nothing listed under {group}")
    artifacts = sorted(set(artifacts))
    with ThreadPoolExecutor(8) as pool:
        sizes = dict(zip(artifacts, pool.map(lambda a: module_size(group, a, listing, download), artifacts)))
    modules = {a: s for a, s in sizes.items() if s}
    return {
        "files": sum(s["files"] for s in modules.values()),
        "bytes": sum(s["bytes"] for s in modules.values()),
        "modules": modules,
        "unknown": [a for a in artifacts if not sizes[a]],
    }


if __name__ == "__main__":
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    try:
        print(json.dumps(estimate(sys.argv[1], sys.argv[2:])))
    except (OSError, ValueError, KeyError) as e:
        sys.exit(f"could not size the upload: {e}")
