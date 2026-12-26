#!/usr/bin/env python3
"""Estimates how many files, and how many bytes, a release uploads to Maven Central.

    maven-upload-size.py ARTIFACT_ID...
    maven-upload-size.py --update GROUP_PATH MAVEN_REPO ARTIFACT_ID...

The first prints JSON: `files`, `bytes`, `modules` (artifact id -> its own `files` and `bytes`) and
`unknown` (the artifact ids with no recorded size). It reads `.github/maven-upload-sizes.json` and
nothing else: no request to Maven Central, or to anything.

That file records, for each module, how many files the build makes and their bytes. The rest needs no
record: every file is uploaded with a signature and two checksums, whose sizes never change. File
counts almost never change either, and a module's bytes drift slowly (about 7% over five releases,
17% over twenty), so an old record still gives a fair "about".

The second brings the records up to date from a local Maven repository, also without the network:

    ./gradlew publishToMavenLocal -Dmaven.repo.local=/tmp/m2
    python3 .github/scripts/maven-upload-size.py --update ee/schimke/composeai /tmp/m2 some-module

A multiplatform module is several coordinates (`x`, `x-jvm`, `x-iosarm64`, ...), which `x`'s own
Gradle metadata names; they are recorded together, under `x`.
"""
import json
import pathlib
import sys

SIZES = pathlib.Path(__file__).resolve().parent.parent / "maven-upload-sizes.json"
# Uploaded beside each built file: its .asc signature, and an .md5 and .sha1 of it.
ATTACHED_FILES = 3
ATTACHED_BYTES = 195 + 32 + 40
BUILT = (".jar", ".aar", ".klib", ".pom", ".module", ".json", ".zip", ".toml")


def estimate(artifacts, sizes):
    artifacts = sorted(set(artifacts))
    modules = {
        a: {"files": files * (1 + ATTACHED_FILES), "bytes": size + files * ATTACHED_BYTES}
        for a, (files, size) in ((a, sizes[a]) for a in artifacts if a in sizes)
    }
    return {
        "files": sum(m["files"] for m in modules.values()),
        "bytes": sum(m["bytes"] for m in modules.values()),
        "modules": modules,
        "unknown": [a for a in artifacts if a not in sizes],
    }


def measure(group, artifact):
    """`[files, bytes]` of the version of `artifact` built last under `group`, with its targets."""
    versions = [d for d in (group / artifact).glob("*") if d.is_dir()]
    if not versions:
        raise ValueError(f"no build of {artifact} under {group}")
    version = max(versions, key=lambda d: d.stat().st_mtime).name

    def built(a):
        files = [f for f in (group / a / version).glob("*") if f.name.endswith(BUILT)]
        if not files:
            raise ValueError(f"no build of {a} {version} under {group}, which {artifact} needs")
        return files

    files = built(artifact)
    for metadata in [f for f in files if f.name.endswith(".module")]:
        variants = json.loads(metadata.read_text()).get("variants", [])
        for target in sorted({v["available-at"]["module"] for v in variants if "available-at" in v}):
            files += built(target)
    return [len(files), sum(f.stat().st_size for f in files)]


def write(path, sizes):
    rows = ",\n".join(f"  {json.dumps(a)}: {json.dumps(sizes[a])}" for a in sorted(sizes))
    path.write_text("{\n" + rows + "\n}\n")


def main(args):
    if not args or (args[0] == "--update" and len(args) < 4):
        sys.exit(__doc__)
    sizes = json.loads(SIZES.read_text())
    if args[0] != "--update":
        print(json.dumps(estimate(args, sizes)))
        return
    group = pathlib.Path(args[2]) / args[1]
    write(SIZES, sizes | {a: measure(group, a) for a in args[3:]})


if __name__ == "__main__":
    try:
        main(sys.argv[1:])
    except (OSError, ValueError, KeyError) as e:
        sys.exit(f"could not size the upload: {e}")
