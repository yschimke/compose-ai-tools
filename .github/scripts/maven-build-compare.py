#!/usr/bin/env python3
"""Compares freshly built Maven artifacts with what Maven Central serves, as a check on the plan.

    maven-build-compare.py --manifest publishing-manifest.json --built <maven repo> --plan <file> --sha <sha>

`maven-publish-plan.sh` decides what a release uploads by reading build files and diffs. This asks
the other question: built now, at the version Central has it at, is a module any different from what
Central serves? Builds here are reproducible, so an unchanged module is identical byte for byte.
It prints a Markdown report. It is a trial and only reports: nothing reads its answer.

`--built` is a local Maven repository holding every module at its version in the manifest (that is
what `PLUGIN_VERSION` with an empty `composeai.publishSet` builds); `--plan` is the plan's output.

Files are compared by the SHA-1 Central publishes beside each one. A POM or Gradle metadata file that
differs is read, and compared without the versions of this family's own libraries, which the plan
treats as floors ("SIBLING COORDINATES" there), and without the Gradle version that wrote it.
"""
import argparse
import hashlib
import json
import pathlib
import re
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor

GROUP = "ee.schimke.composeai"
# Google's mirror of Central, and only that: Central itself answers CI runners with 429 under load.
# It is about a day behind, so a module published since then can't be compared yet.
MIRROR = "https://storage.googleapis.com/maven-central/maven2"
SHIPPED = (".jar", ".aar", ".klib", ".pom", ".module")


def fetch(path):
    """The bytes the mirror serves at `path`, or None when it has no such file."""
    try:
        with urllib.request.urlopen(f"{MIRROR}/{path}", timeout=60) as r:
            return r.read()
    except urllib.error.HTTPError as e:
        if e.code != 404:
            raise
    return None


def comparable(name, data):
    """What a POM or Gradle metadata file says, without sibling versions and the Gradle version."""
    text = data.decode()
    if name.endswith(".pom"):
        return re.sub(
            rf"(<groupId>{re.escape(GROUP)}(?:\.[\w.]+)?</groupId>\s*<artifactId>[^<]*</artifactId>\s*)<version>[^<]*</version>",
            r"\1", text)
    module = json.loads(text)
    module.pop("createdBy", None)
    for variant in module.get("variants", []):
        for d in variant.get("dependencies", []) + variant.get("dependencyConstraints", []):
            if d.get("group") == GROUP:
                d.pop("version", None)
    return module


def differences(artifact, version, built, fetch=fetch):
    """The files of `artifact` that differ from the ones Central serves at `version`.

    A multiplatform module's own files don't change with its binaries: those are coordinates of their
    own (`x-jvm`, `x-wasm-js`), which its Gradle metadata names. They are compared too, as `x`'s.
    None when the mirror doesn't have that version yet.
    """
    out = coordinate_differences(artifact, version, built, fetch)
    metadata = pathlib.Path(built, *GROUP.split("."), artifact, version, f"{artifact}-{version}.module")
    if out is None or not metadata.is_file():
        return out
    variants = json.loads(metadata.read_text()).get("variants", [])
    for target in sorted({v["available-at"]["module"] for v in variants if "available-at" in v}):
        # The module itself is on the mirror, so a target that isn't is a new one.
        found = coordinate_differences(target, version, built, fetch)
        out += [f"{target}: {f}" for f in (["not on Maven Central"] if found is None else found)]
    return out


def coordinate_differences(artifact, version, built, fetch):
    """`differences`, for one coordinate."""
    directory = pathlib.Path(built, *GROUP.split("."), artifact, version)
    files = sorted(p for p in directory.glob("*") if p.name.endswith(SHIPPED))
    if not files:
        raise ValueError(f"nothing was built for {artifact} {version}")
    if fetch(f"{GROUP.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.pom.sha1") is None:
        return None
    out = []
    for p in files:
        path = f"{GROUP.replace('.', '/')}/{artifact}/{version}/{p.name}"
        data = p.read_bytes()
        published = fetch(f"{path}.sha1")
        if published is not None and published.split()[0].decode() == hashlib.sha1(data).hexdigest():
            continue
        if published is not None and p.name.endswith((".pom", ".module")):
            theirs = fetch(path)
            if theirs is not None and comparable(p.name, data) == comparable(p.name, theirs):
                continue
        out.append(p.name.removeprefix(f"{artifact}-{version}").lstrip("-."))
    return out


def report(changed, unpublished, planned, total, sha, waiting=()):
    """The Markdown report. `changed` maps an artifact id to its differing files; `waiting` can't be compared yet."""
    needed = set(changed) | set(unpublished)
    missed, extra = sorted(needed - planned), sorted(planned - needed - set(waiting))
    lines = ["### Built files compared with Maven Central (trial)", ""]
    if missed:
        lines += ["> [!WARNING]",
                  f"> The publish plan leaves out {', '.join(f'`{a}`' for a in missed)}, which "
                  f"{'differs' if len(missed) == 1 else 'differ'} from Maven Central. Look at this before merging.", ""]
    else:
        lines += ["The publish plan leaves out nothing that changed.", ""]
    lines += [f"**{len(needed)} of {total} modules** differ from what Maven Central serves; the plan publishes {len(planned)}.", ""]
    lines += [f"- `{a}`: " + ("no version found on Maven Central" if a in unpublished else ", ".join(f"`{f}`" for f in changed[a])) for a in sorted(needed)]
    if extra:
        lines += ["", "Published without a difference, because of the plan's rules: " + ", ".join(f"`{a}`" for a in extra) + "."]
    if waiting:
        lines += ["", "Not compared, because they were published in the last day or so: " + ", ".join(f"`{a}`" for a in sorted(waiting)) + "."]
    lines += ["", f"_Built from `{sha}` by `.github/scripts/maven-build-compare.py`. This only reports; "
                  "`maven-publish-plan.sh` decides what a release uploads. Versions of this family's own libraries are ignored._"]
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    for name in ("manifest", "built", "plan", "sha"):
        parser.add_argument(f"--{name}", required=True)
    args = parser.parse_args()
    recorded = json.loads(pathlib.Path(args.manifest).read_text())["modules"]
    planned = set(pathlib.Path(args.plan).read_text().split())
    with ThreadPoolExecutor(8) as pool:
        found = pool.map(lambda e: (e[0], differences(e[0], e[1], args.built)), sorted(recorded.items()))
        found = dict(found)
    changed = {a: d for a, d in found.items() if d}
    waiting = {a for a, d in found.items() if d is None}
    unpublished = planned - set(recorded)
    print(report(changed, unpublished, planned, len(set(recorded) | planned), args.sha, waiting))


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, KeyError) as e:
        sys.exit(f"could not compare with Maven Central: {e}")
