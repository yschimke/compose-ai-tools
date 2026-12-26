#!/usr/bin/env bash
# Decide which modules a release actually has to publish.
#
# Every release publishes all 26 coordinates at the tag, whether or not a byte of them changed.
# This repository releases roughly 123 times in 30 days, which at 20 files per coordinate-publish
# is ~66,000 files a month against an org-wide Maven Central file-count limit — the largest single
# contributor across the four repositories that publish (yschimke/compose-ai-tools#4772).
#
# A module is published when:
#
#   1. a file under it changed since the tag IT last published at (not since the last release —
#      a module skipped for three releases is compared against its own baseline, so nothing is
#      ever missed by a gap), other than in a test source set (see TEST_SOURCE), or
#   2. a module it depends on is being published, or
#   3. a shared build input changed, which can move every artifact at once, or
#   4. the version catalog changed an entry its own build script uses (see SHARED below: a catalog
#      entry that a shared build file uses is rule 3 instead, and publishes everything).
#
# Rules 3 and 4 skip `build-logic/src/test/**` and whole-line comment/whitespace edits to shared
# Kotlin files (#5576), and two more things measured against v2.18.0..v2.29.0, where 12 of 24
# releases published every module:
#
#   - SIBLING COORDINATES ARE FLOORS, NOT INPUTS. A catalog entry naming another
#     `ee.schimke.composeai` coordinate (the contracts, daemon and rc-players BOMs and modules) is
#     ignored by rules 3 and 4. `ComposeAiBaseConventionsPlugin` puts the daemon and contracts BOMs
#     on every module, so before this a Renovate bump of either republished all of them -- 7 of
#     those 12 releases. A bump changes no byte this repository builds, only the version its POMs
#     name, and that version is a minimum: Gradle resolves the highest one in the graph and
#     consumers align the group through each repository's BOM. A module that needs the newer
#     sibling changes its own code in the same release and publishes by rule 1. The exception is a
#     sibling VERSION a build script reads as a value (`libs.versions.composeai.preview.daemon`),
#     which can be baked into an artifact: `gradle-plugin` embeds the daemon version it launches, so
#     a daemon bump still publishes those four coordinates.
#   - VERIFICATION-ONLY BUILD LOGIC IS NOT SHARED. The files in VERIFICATION_ONLY register checks
#     (`checkHttpServerFloor`, `checkLayerBoundary`) and reach no artifact.
#
# Release wiring lives in `root-tasks.gradle.kts`, outside the shared set: it decides which tasks
# run, not what they build. Tested by `test-maven-publish-plan.sh`.
#
# BUILD-ONLY CHANGES ARE NOT INPUTS. The Gradle wrapper and `build-logic/settings.gradle.kts` choose
# what runs the build, not what goes in an artifact. A new `include(":x")` in `settings.gradle.kts`, with
# its `projectDir`, publishes the module it names if that is new to Central, and no other; changing or
# removing one still publishes everything.
#
# TEST WIRING IN SHARED BUILD FILES IS NOT AN INPUT. What a build file has between
# `// test-only: begin` and `// test-only: end` chooses how tests run, so changing it publishes
# nothing, and neither does bumping a catalog entry a shared file names only there. Moving to JUnit 6
# changed no artifact, yet made compose-ai-tools 2.115.4 publish all 32 modules instead of 8. A region with no
# end, or one naming anything an artifact or a POM could carry (see SHIPPED), counts as usual.
# A module's own build script is compared the same way, so adding a test framework to it, or a
# dependency of its tests, does not publish the module (see TEST_ONLY_LINE).
#
# Rule 2 is what keeps the POMs honest, and it is deliberately coarser than it needs to be. A
# published POM names its project dependencies at *their* `project.version`, so a module may only
# be skipped while everything it depends on is also skipped; otherwise it would name a sibling
# version that was never uploaded — exactly the break this repository shipped in v2.2.1 and paid
# for in yschimke/wear-m3-catalog#350.
#
# ## The `gradle-plugin` included build
#
# Its four coordinates are handled as one unit: if anything under `gradle-plugin/` changed, all
# four publish. They are not `subprojects` of this build, so the settings walk below cannot see
# their inter-module dependencies. Publishing them together is cheap and avoids maintaining a
# second project graph parser.
#
# Every uncertainty resolves to "publish". Central refuses a second upload of a version, so an
# unnecessary publish costs quota while a wrongly-skipped one is unrepairable.
#
# Usage: maven-publish-plan.sh --head <ref> [--manifest <path>] [--from-bom]
#   --from-bom: read the published versions from the BOM, for an estimate. See `published_versions`.
# Output: one artifact id per line, on stdout. Diagnostics go to stderr.
set -euo pipefail

HEAD_REF=""
MANIFEST=""
WRITE_MANIFEST=""
FROM_BOM=""
while [ $# -gt 0 ]; do
  case "$1" in
    --head) HEAD_REF="$2"; shift 2 ;;
    --manifest) MANIFEST="$2"; shift 2 ;;
    --write-manifest) WRITE_MANIFEST="$2"; shift 2 ;;
    --from-bom) FROM_BOM=1; shift ;;
    *) echo "unknown argument: $1" >&2; exit 2 ;;
  esac
done
[ -n "$HEAD_REF" ] || { echo "--head is required" >&2; exit 2; }
[ -z "$MANIFEST" ] || [ -f "$MANIFEST" ] || { echo "no manifest at $MANIFEST" >&2; exit 2; }

python3 - "$HEAD_REF" "$MANIFEST" "$WRITE_MANIFEST" "$FROM_BOM" <<'PY'
import collections, functools, json, os, re, subprocess, sys, threading, time, urllib.error, urllib.request
from concurrent.futures import ThreadPoolExecutor
from xml.etree import ElementTree

GROUP_PATH = "ee/schimke/composeai"
CENTRAL = "https://repo1.maven.org/maven2"
# Asked when Central refuses. See `central_release`.
MIRROR = "https://storage.googleapis.com/maven-central/maven2"
# Lists the version every module is published at. See `last_release`.
BOM = "compose-ai-tools-bom"

head, manifest_path, write_manifest_path = sys.argv[1], sys.argv[2], sys.argv[3]
from_bom = bool(sys.argv[4])

def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True).stdout

settings = open("settings.gradle.kts", encoding="utf-8").read()
dirs = dict(re.findall(r'project\("(:[^"]+)"\)\.projectDir = file\("([^"]+)"\)', settings))
paths = re.findall(r'^include\("(:[^"]+)"\)', settings, re.M)

modules = {}   # artifactId -> directory
deps = {}      # artifactId -> [artifactId]
path_to_id = {}
for p in paths:
    d = dirs.get(p, p.lstrip(":").replace(":", "/"))
    try:
        text = open(d + "/build.gradle.kts", encoding="utf-8").read()
    except OSError:
        continue
    if 'composeai.maven-publishing")' not in text:
        continue
    aid = p.lstrip(":").replace(":", "-")
    modules[aid] = d
    path_to_id[p] = aid
    deps[aid] = [m.lstrip(":").replace(":", "-")
                 for m in re.findall(r'project\("(:[^"]+)"\)', text)]
deps = {a: [d for d in ds if d in modules] for a, ds in deps.items()}

# The four `gradle-plugin` coordinates, keyed to the one directory that decides them all. See the
# header: they are an included build, so their project graph is not visible here.
INCLUDED_BUILD_DIR = "gradle-plugin"
INCLUDED_BUILD_IDS = [
    "compose-preview-config",
    "compose-preview-plugin",
    "daemon-launch-builder",
    "preview-discovery",
]
for aid in INCLUDED_BUILD_IDS:
    modules.setdefault(aid, INCLUDED_BUILD_DIR)

# Source a module compiles from OUTSIDE its own directory: `kotlin.srcDir("../generator/…")` in
# `:screen-model`, `kotlin.srcDir(rootDir.resolve("../screen/generator/…"))` in the included build's
# `:preview-discovery`. Both compile `screen/generator`, which is no module's directory, so a change
# there moved neither coordinate: `screen-model` stayed at 2.33.0 on Central through every generator
# fix after it (#5732, #5735) while `preview-discovery` republished only because `gradle-plugin/`
# happened to change in the same releases. A module's roots are its directory plus these.
SRC_DIR = re.compile(r'srcDir\(\s*"([^"]+)"\s*\)')
ROOT_SRC_DIR = re.compile(r'srcDir\(\s*rootDir\.resolve\(\s*"([^"]+)"\s*\)\s*\)')

def source_roots(script, module_dir, build_root):
    try:
        text = open(script, encoding="utf-8").read()
    except OSError:
        return []
    found = [os.path.normpath(os.path.join(module_dir, r)) for r in SRC_DIR.findall(text)]
    found += [os.path.normpath(os.path.join(build_root, r)) for r in ROOT_SRC_DIR.findall(text)]
    return sorted({r for r in found if not r.startswith("..") and not r.startswith(module_dir + "/")})

roots = {aid: [d] for aid, d in modules.items()}
for aid, d in modules.items():
    if d != INCLUDED_BUILD_DIR:
        roots[aid] += source_roots(d + "/build.gradle.kts", d, ".")
for aid in INCLUDED_BUILD_IDS:
    roots[aid] += source_roots(
        f"{INCLUDED_BUILD_DIR}/{aid}/build.gradle.kts", f"{INCLUDED_BUILD_DIR}/{aid}", INCLUDED_BUILD_DIR
    )

def ask(base, aid):
    """What the repository at `base` says the newest version of `aid` is: `(version, problem)`.

    `<release>` rather than `<latest>`: `latest` can name a snapshot on repositories that carry
    them, and a baseline that is not a real release would diff against a tag that does not exist.
    """
    try:
        with urllib.request.urlopen(f"{base}/{GROUP_PATH}/{aid}/maven-metadata.xml", timeout=30) as response:
            m = re.search(r"<release>([^<]+)</release>", response.read().decode("utf-8", "replace"))
        return (m.group(1), None) if m else (None, "names no release")
    except urllib.error.HTTPError as e:
        return None, f"said {e.code}"
    except Exception as e:  # noqa: BLE001 - any failure resolves to "publish"
        return None, f"did not answer ({e})"

def release_tags():
    """The version tagged at head, if any, and every release before it, newest first, as `(version, date)`."""
    number = lambda v: [int(n) for n in v.split(".")]
    at_head = git("rev-parse", f"{head}^{{commit}}").strip()
    here, earlier = None, []
    for line in git("for-each-ref", "--format=%(creatordate:unix) %(objectname) %(*objectname) %(refname:strip=2)", "refs/tags/v*").splitlines():
        date, *commits, tag = line.split()
        if not re.fullmatch(r"v\d+(\.\d+)*", tag):
            continue
        if at_head in commits:
            here = max(here or tag[1:], tag[1:], key=number)
        else:
            earlier.append((tag[1:], int(date)))
    return here, sorted((t for t in earlier if not here or number(t[0]) < number(here)), key=lambda t: number(t[0]), reverse=True)

def read_bom(version):
    """What the BOM at `version` pins, as `{artifact: version}`, or None and why it can't be read."""
    for base in (CENTRAL, MIRROR):
        try:
            with urllib.request.urlopen(f"{base}/{GROUP_PATH}/{BOM}/{version}/{BOM}-{version}.pom", timeout=30) as response:
                managed = ElementTree.fromstring(response.read()).find("{*}dependencyManagement/{*}dependencies")
            group = GROUP_PATH.replace("/", ".")
            return {d.findtext("{*}artifactId"): d.findtext("{*}version") for d in managed
                    if d.findtext("{*}groupId") == group}, None
        except urllib.error.HTTPError as e:
            problem = f"said {e.code}"
        except Exception as e:  # noqa: BLE001 - every module is looked up instead
            problem = f"did not answer ({e})"
    return None, problem

last_release_lock = threading.Lock()

@functools.lru_cache(maxsize=None)
def last_release():
    """The version of every module as of the release before head, from that release's BOM, or {}.

    A release that uploaded nothing has no BOM, so the one before it is read. The mirror runs about a
    day behind, so a BOM it lacks may still exist when the tag is under two days old: for a release
    that ends the search, and for an estimate it doesn't.
    """
    for version, date in release_tags()[1][:20]:
        pinned, problem = read_bom(version)
        if pinned:
            return {**pinned, BOM: version}
        if problem != "said 404" or (not from_bom and date > time.time() - 2 * 86400):
            print(f"  {BOM} {version} could not be read ({problem})", file=sys.stderr)
            return {}
    return {}

def central_release(aid):
    """The newest version of `aid` on Central, or None, which publishes it.

    Central rate-limits an address, which hosted runners share, and one over its limit gets 429, or
    404 for files that exist. Reading that as "never published" would upload the module for nothing,
    so Google's mirror of Central is asked next. The mirror runs about a day behind, so its answer is
    taken only when the BOM of the release before this one names the same version. Otherwise Central is
    asked again, a little later, and a module still in doubt publishes. A release always asks again
    first, since an earlier attempt at it may have uploaded this module. One that neither has, and
    that BOM doesn't name, is new.
    """
    for wait in (5, 15, 30, None):
        version, problem = ask(CENTRAL, aid)
        if version:
            return version
        version, missing = ask(MIRROR, aid)
        with last_release_lock:
            pinned = last_release().get(aid)
        releasing = release_tags()[0]
        if version and (version == releasing or (version == pinned and (wait is None or not releasing))):
            print(f"  {aid}: Central {problem}; taking {version} from Google's mirror", file=sys.stderr)
            return version
        if not pinned and problem == missing == "said 404":
            return None
        if wait is None:
            print(f"  {aid}: could not find its version (Central {problem}; Google's mirror {missing or 'has ' + version}; "
                  f"the last release's BOM {'names ' + pinned if pinned else 'does not name it'}); publishing", file=sys.stderr)
            return None
        time.sleep(wait)

def published_versions(aids):
    """The newest version on Central of each of `aids`; one that isn't there is left out.

    With `--from-bom` the last release's BOM names them all, so one request replaces one for each
    module. Only modules it doesn't name, which are new, are looked up. A release must not use it: if
    an earlier attempt failed part-way, the BOM can miss a version that is on Central, which refuses it
    a second time, or name one that never got there.
    """
    found = {aid: v for aid, v in last_release().items() if aid in aids and v} if from_bom else {}
    ask_for = sorted(set(aids) - set(found))
    # Eight at a time: Central serves these as static files.
    with ThreadPoolExecutor(max_workers=8) as pool:
        found.update((aid, v) for aid, v in zip(ask_for, pool.map(central_release, ask_for)) if v)
    if from_bom:
        print(f"  {len(aids) - len(ask_for)} versions from {BOM}, {len(ask_for)} looked up", file=sys.stderr)
    return found


if manifest_path:
    recorded = json.load(open(manifest_path, encoding="utf-8"))["modules"]
    print(f"  baseline: {manifest_path} ({len(recorded)} entries)", file=sys.stderr)
else:
    recorded = published_versions(set(modules))
    print(f"  baseline: Maven Central ({len(recorded)} of {len(modules)} coordinates)",
          file=sys.stderr)

if write_manifest_path:
    with open(write_manifest_path, "w", encoding="utf-8") as f:
        json.dump(
            {
                "_comment": "The version each coordinate is published at on Maven Central. "
                            "Resolved at release time by .github/scripts/maven-publish-plan.sh "
                            "and NOT committed - Central is the source of truth.",
                "modules": dict(sorted(recorded.items())),
            },
            f,
            indent=2,
        )
        f.write("\n")


# A shared build input can change any artifact, so it opens the gate for everything — with three
# narrowings, each of which falls back to "everything" whenever it is unsure (#5576):
#
#   a. test-only paths under build-logic/ never reach a published artifact;
#   b. an edit to a shared Kotlin file that only adds, removes or re-indents `//` comment lines and
#      blank lines leaves every artifact byte-identical;
#   c. a version-catalog change publishes the modules whose build scripts use a changed entry,
#      rather than all of them — POMs name catalog versions, so those consumers must still publish.
# Verification-only build logic: these files register checks and change no artifact.
VERIFICATION_ONLY = {
    "build-logic/src/main/kotlin/ee/schimke/composeai/buildlogic/CheckHttpServerFloor.kt",
    "build-logic/src/main/kotlin/ee/schimke/composeai/buildlogic/CheckLayerBoundary.kt",
}
# The group every sibling repository publishes under. See "SIBLING COORDINATES" in the header.
SIBLING_GROUP = "ee.schimke.composeai"

SHARED = re.compile(r"^(build-logic/|gradle/|gradlew|settings\.gradle\.kts$|build\.gradle\.kts$)")
# `gradle/test-support` holds sources that are compiled into test source sets only.
NOT_SHARED = re.compile(
    r"^(build-logic/src/(test|testFixtures|functionalTest|integrationTest)|gradle/test-support)/")
# What runs the build rather than what is built. See "BUILD-ONLY CHANGES" in the header.
BUILD_ONLY = re.compile(r"^(gradle/wrapper/|gradlew(\.bat)?$|build-logic/settings\.gradle\.kts$)")
# One entry in the list of modules.
MODULE_ENTRY = re.compile(
    r'^(?:include\("(:[^"]+)"\)|project\("(:[^"]+)"\)\.projectDir\s*=\s*file\("([^"]+)"\))$', re.M)
SHARED_KOTLIN = re.compile(r"^(build-logic/.*\.kts?|settings\.gradle\.kts|build\.gradle\.kts)$")
CATALOG = "gradle/libs.versions.toml"

def show(rev, path):
    """`path` at `rev`, or None when it does not exist there."""
    r = subprocess.run(["git", "show", f"{rev}:{path}"], capture_output=True, text=True)
    return r.stdout if r.returncode == 0 else None

def code_lines(text):
    """The lines of a Kotlin file with blank lines, `//` comment lines and indentation dropped."""
    return [s for s in (line.strip() for line in text.splitlines()) if s and not s.startswith("//")]

def comment_only(tag, path):
    """Did `path` change between `tag` and head in whole-line `//` comments and whitespace only?

    Deliberately narrow. A trailing `// comment` after code, a `/* block */` comment and anything
    else count as a real change. A raw string (`\"\"\"`) is the one place a line starting with `//`
    is not a comment, so a file containing one is never judged comment-only.
    """
    old, new = show(tag, path), show(head, path)
    if old is None or new is None or '"""' in old or '"""' in new:
        return False
    return code_lines(old) == code_lines(new)

def only_adds_modules(tag, path):
    """Did `path` change between `tag` and head only by listing more modules (and in comments)?

    Every entry the file had must still be there unchanged: a moved directory is a real change. So is
    any other line.
    """
    old, new = show(tag, path), show(head, path)
    if old is None or new is None or '"""' in old or '"""' in new:
        return False
    old, new = "\n".join(code_lines(old)), "\n".join(code_lines(new))
    had, has = set(MODULE_ENTRY.findall(old)), set(MODULE_ENTRY.findall(new))
    # A new line about a project already listed, such as a `projectDir` for one that used its default
    # directory, is not a new module.
    listed = lambda rows: {included or placed for included, placed, _ in rows}
    if not had <= has or listed(has - had) & listed(had):
        return False
    return code_lines(MODULE_ENTRY.sub("", old)) == code_lines(MODULE_ENTRY.sub("", new))

# Test wiring in shared build logic: which framework runs the tests and what is on their classpath.
# It is compared with the lines between these two markers left out, wherever a build file has them.
TEST_ONLY_BEGIN = "// test-only: begin"
TEST_ONLY_END = "// test-only: end"
# A region naming any of these can reach an artifact or a POM, whatever its markers say, so it counts.
SHIPPED = re.compile(
    r'"(api|implementation|compileOnly|compileOnlyApi|runtimeOnly)"'
    r"|\b(api|implementation|compileOnly|compileOnlyApi|runtimeOnly)\s*\("
    r"|[mM]ain(Api|Implementation|CompileOnly|RuntimeOnly)\b"
    r"|testFixtures|compilerOptions|KotlinCompil|JavaCompile|sourceSets|[pP]ublishing\b|[pP]ublication|\bJar\b")
# build-logic's own dependencies are the build's class path, not a module's. A test framework's
# Gradle plugin may be marked there; anything else still counts.
BUILD_LOGIC_SCRIPT = "build-logic/build.gradle.kts"
TEST_FRAMEWORK_PLUGIN = re.compile(r'\bimplementation\s*\(\s*"(de\.infix\.testBalloon|org\.junit[\w.]*):')
# Lines that are test wiring without a marker, and the imports it needs. The TestBalloon plugin
# applies its compiler plugin to test source sets only and brings no dependency of its own; the
# `…-conventions` are this family's test-framework plugins.
TEST_ONLY_LINE = re.compile(
    r"^((project\.)?tasks\.withType<Test>\(\)\.configureEach \{ useJUnit(Platform)?\(\) \}"
    r"|useJUnit(Platform)?\(\)"
    r"|alias\(libs\.plugins\.testballoon\)( apply false)?"
    r'|id\("composeai\.(junit|testballoon)-conventions"\)'
    r"|(test(?!Fixtures)|[a-z]\w*Test)\w*(Implementation|CompileOnly|RuntimeOnly)\((?:[^()]|\([^()]*\))*\)"
    r"|import org\.gradle\.(api\.tasks\.testing\.Test|api\.artifacts\.VersionCatalogsExtension|kotlin\.dsl\.\w+))$")

def multiline_raw_string(text):
    """Does `text` hold a raw string spanning lines, where a line starting `//` is not a comment?"""
    return any(line.count('"""') % 2 for line in text.splitlines())

def segments(text, path):
    """The code lines of `text` that can reach an artifact, with each test-only region as one tuple.

    No comments and no TEST_ONLY_LINE. When any region is in doubt, none is one: its lines count.
    `plugins { x }` reads as if it were on three lines, so adding a marked plugin to it is no change.
    """
    text = re.sub(r"(?m)^plugins \{ (\S.*) \}$", r"plugins {\n\1\n}", text)

    def code(lines):
        return [l for l in code_lines("\n".join(lines)) if not TEST_ONLY_LINE.match(l)]

    plain = code(text.splitlines())
    if multiline_raw_string(text):
        return plain
    out, outside, region = [], [], None
    for line in text.splitlines():
        line = line.strip()
        if line == TEST_ONLY_BEGIN:
            if region is not None:
                return plain
            out += code(outside)
            outside, region = [], []
        elif line == TEST_ONLY_END:
            if region is None:
                return plain
            joined = "\n".join(code_lines("\n".join(region)))
            shipped = TEST_FRAMEWORK_PLUGIN.sub("", joined) if path == BUILD_LOGIC_SCRIPT else joined
            if SHIPPED.search(shipped) or any(joined.count(a) != joined.count(b) for a, b in ("{}", "()")):
                return plain
            if code(region):
                out.append(tuple(code(region)))
            region = None
        else:
            (outside if region is None else region).append(line)
    return plain if region is not None else out + code(outside)

def shipped_code(text, path):
    """`text` without its test wiring, or unchanged when a line of it may not be what it looks like."""
    if multiline_raw_string(text):
        return text
    return "\n".join(s for s in segments(text, path) if isinstance(s, str))

def same_but_regions(old, new):
    """Are two `segments` lists the same once their regions are left out?

    A region at one side also covers the same lines unmarked at the other, but only in the same
    place, so marking wiring that was already there is no change. The same lines anywhere else
    may be a shipped use of them, and count.
    """
    i = j = 0
    while i < len(old) or j < len(new):
        a, b = old[i] if i < len(old) else None, new[j] if j < len(new) else None
        if isinstance(a, tuple) and isinstance(b, tuple):
            i, j = i + 1, j + 1
        elif isinstance(b, tuple):
            i, j = i + (len(b) if tuple(old[i:i + len(b)]) == b else 0), j + 1
        elif isinstance(a, tuple):
            i, j = i + 1, j + (len(a) if tuple(new[j:j + len(a)]) == a else 0)
        elif a == b:
            i, j = i + 1, j + 1
        else:
            return False
    return True

def test_wiring_only(tag, path):
    """Did `path` change between `tag` and head only in test wiring (and comments)?

    A file that does not exist at one revision is compared as an empty one.
    """
    old, new = show(tag, path) or "", show(head, path) or ""
    if multiline_raw_string(old) or multiline_raw_string(new):
        return False
    return same_but_regions(segments(old, path), segments(new, path))

def module_script(path):
    """Is `path` a module's own build script, and not a template it packages?"""
    return os.path.basename(path) == "build.gradle.kts" and "/src/" not in path

def load_catalog(rev):
    raw = show(rev, CATALOG)
    if raw is None:
        return None
    try:
        import tomllib
        data = tomllib.loads(raw)
    except Exception:  # noqa: BLE001 - no tomllib, or a catalog it cannot read: publish everything
        return None
    if set(data) - {"versions", "libraries", "plugins", "bundles"}:
        return None
    if not all(isinstance(v, dict) for v in data.values()):
        return None
    return data

def version_ref(entry):
    if isinstance(entry, dict) and isinstance(entry.get("version"), dict):
        return entry["version"].get("ref")
    return None

def catalog_changes(tag):
    """Every catalog entry that moved between `tag` and head, or None when that is not certain.

    Returned as accessor paths below `libs.`: `foo-bar`, `plugins.foo`, `bundles.foo`,
    `versions.foo`. A changed version ref moves every library and plugin that uses it; a changed
    library moves every bundle that contains it.
    """
    old, new = load_catalog(tag), load_catalog(head)
    if old is None or new is None:
        return None
    ov, nv = old.get("versions", {}), new.get("versions", {})
    refs = {k for k in set(ov) | set(nv) if ov.get(k) != nv.get(k)}
    changed = {f"versions.{k}" for k in refs}
    moved_libs = set()
    for section, prefix in (("libraries", ""), ("plugins", "plugins.")):
        o, n = old.get(section, {}), new.get(section, {})
        for k in set(o) | set(n):
            if o.get(k) != n.get(k) or version_ref(o.get(k)) in refs or version_ref(n.get(k)) in refs:
                changed.add(prefix + k)
                if section == "libraries":
                    moved_libs.add(k)
    o, n = old.get("bundles", {}), new.get("bundles", {})
    for k in set(o) | set(n):
        if o.get(k) != n.get(k) or set(o.get(k) or ()) & moved_libs or set(n.get(k) or ()) & moved_libs:
            changed.add(f"bundles.{k}")
    return changed - sibling_entries(old, new)


def sibling_entries(old, new):
    """Catalog entries that only ever name a sibling coordinate. See "SIBLING COORDINATES".

    A library or plugin is a sibling when its coordinate is in SIBLING_GROUP at both revisions; a
    version is one when every library and plugin that refers to it, at both revisions, is, AND no
    build script reads it as a value (`libs.versions.foo`, `findVersion("foo")`). A version read as
    a value can be baked into an artifact -- compose-ai-tools' Gradle plugin embeds the daemon
    version it launches -- so it stays an input. A version also used by anything else stays an
    input, and so does a bundle.
    """
    def coordinate(section, entry):
        if isinstance(entry, str):
            return entry
        if not isinstance(entry, dict):
            return ""
        if section == "plugins":
            return entry.get("id", "")
        return entry.get("module") or f"{entry.get('group', '')}:{entry.get('name', '')}"

    def is_sibling(section, entry):
        c = coordinate(section, entry)
        return c.startswith(SIBLING_GROUP + ":") or (section == "plugins" and c.startswith(SIBLING_GROUP + "."))

    out = set()
    refs = collections.defaultdict(list)
    for cat in (old, new):
        for section, prefix in (("libraries", ""), ("plugins", "plugins.")):
            for k, e in cat.get(section, {}).items():
                sib = is_sibling(section, e)
                r = version_ref(e)
                if r:
                    refs[r].append(sib)
                if sib:
                    out.add(prefix + k)
    for section, prefix in (("libraries", ""), ("plugins", "plugins.")):
        for k in set(old.get(section, {})) | set(new.get(section, {})):
            if prefix + k in out and not all(
                is_sibling(section, cat.get(section, {}).get(k)) for cat in (old, new) if k in cat.get(section, {})
            ):
                out.discard(prefix + k)
    out |= {f"versions.{r}" for r, sibs in refs.items() if sibs and all(sibs) and not read_as_value(r)}
    return out


def read_as_value(version):
    """Does any build script read catalog version `version` itself, rather than through a library?"""
    dotted = re.sub(r"[-_.]", ".", version)
    accessor = re.compile(r"\blibs\.versions\." + re.escape(dotted) + r"(?![A-Za-z0-9_])", re.I)
    by_name = re.compile(r'findVersion\(\s*"' + r"[-_.]".join(map(re.escape, re.split(r"[-_.]", version))) + '"', re.I)
    for root, dirnames, names in os.walk("."):
        dirnames[:] = [d for d in dirnames if d not in ("build", ".gradle", ".git", "node_modules")]
        for n in names:
            if n.endswith(".gradle.kts") or (n.endswith(".kt") and "build-logic" in root):
                text = normalise_script(read(os.path.join(root, n)))
                if accessor.search(text) or by_name.search(text):
                    return True
    return False

def reference_patterns(entries):
    """Regexes that find a use of any of `entries` in a build script.

    Both the generated accessor (`libs.foo.bar`, with `-` and `_` mapped to `.` as Gradle does) and
    the alias as a string (`findLibrary("foo-bar")`, `findVersion("foo")`). Case-insensitive, and a
    longer alias sharing a prefix also matches: both only ever over-publish.
    """
    pats = []
    for e in sorted(entries):
        dotted = re.sub(r"[-_.]", ".", e)
        pats.append(re.compile(r"\blibs\." + re.escape(dotted) + r"(?![A-Za-z0-9_])", re.I))
        name = e.split(".", 1)[1] if e.split(".", 1)[0] in ("versions", "plugins", "bundles") else e
        pats.append(re.compile('"' + r"[-_.]".join(map(re.escape, re.split(r"[-_.]", name))) + '"', re.I))
    return pats

def normalise_script(text):
    # ktfmt may break an accessor chain across lines; `libs\n  .foo` is `libs.foo`.
    return re.sub(r"\s*\.\s*", ".", text)

def references(text, pats):
    text = normalise_script(text)
    return next((p.pattern for p in pats if p.search(text)), None)

def read(path):
    try:
        return open(path, encoding="utf-8", errors="replace").read()
    except OSError:
        return ""

def shared_catalog_use(pats):
    """The shared build file that uses a changed catalog entry, if any. That entry can reach every
    module (a convention plugin's dependency, a plugin on the root classpath), so it publishes all."""
    files = ["settings.gradle.kts", "build.gradle.kts"]
    for root, dirnames, names in os.walk("build-logic"):
        dirnames[:] = [d for d in dirnames if d not in ("build", ".gradle")]
        files += [os.path.join(root, n) for n in names if n.endswith((".kt", ".kts"))]
    for f in files:
        if NOT_SHARED.match(f):
            continue
        text = read(f)
        if f == "settings.gradle.kts":
            # `version("compose-remote", "1.0.0-SNAPSHOT")` in a catalog builder OVERRIDES that
            # entry (snapshot mode only); it is a write, not a use of the catalog's value.
            text = re.sub(r'\bversion\(\s*"[^"]*"\s*,', "version(", text)
        hit = references(shipped_code(text, f), pats)
        if hit:
            return f"{f} ({hit})"
    return None

script_cache = {}
def module_scripts(directory):
    if directory not in script_cache:
        texts = []
        for root, dirnames, names in os.walk(directory):
            dirnames[:] = [d for d in dirnames if d not in ("build", ".gradle", "node_modules")]
            for n in names:
                if n.endswith(".gradle.kts"):
                    path = os.path.join(root, n)
                    texts.append(shipped_code(read(path), path))
        script_cache[directory] = "\n".join(texts)
    return script_cache[directory]

def uses_catalog_change(directory, pats):
    text = module_scripts(directory)
    # A script that reads a TOML file itself (a path in a string literal) is outside what the
    # accessor scan can see. A mention in a comment is not a read, and would dirty every catalog
    # change for no reason.
    return re.search(r'\.toml"', text) is not None or references(text, pats) is not None

def shared_verdict(tag, files):
    """(publish everything?, catalog patterns to test each module against)."""
    pats = None
    for f in files:
        if not SHARED.match(f):
            continue
        if NOT_SHARED.match(f):
            print(f"  {tag}: {f} is test-only; not a shared input", file=sys.stderr)
            continue
        if BUILD_ONLY.match(f):
            print(f"  {tag}: {f} is build-only; not a shared input", file=sys.stderr)
            continue
        if f in VERIFICATION_ONLY:
            print(f"  {tag}: {f} is verification-only; not a shared input", file=sys.stderr)
            continue
        if f == CATALOG:
            changes = catalog_changes(tag)
            if changes is None:
                print(f"  {tag}: could not diff {CATALOG}; publishing every module", file=sys.stderr)
                return True, None
            print(f"  {tag}: catalog entries changed: {', '.join(sorted(changes)) or '<none>'}",
                  file=sys.stderr)
            pats = reference_patterns(changes)
            hit = shared_catalog_use(pats) if pats else None
            if hit:
                print(f"  {tag}: a changed catalog entry is used by {hit}; publishing every module",
                      file=sys.stderr)
                return True, None
            continue
        if SHARED_KOTLIN.match(f) and comment_only(tag, f):
            print(f"  {tag}: {f} changed only in comments or whitespace", file=sys.stderr)
            continue
        if SHARED_KOTLIN.match(f) and test_wiring_only(tag, f):
            print(f"  {tag}: {f} changed only in test wiring; not a shared input", file=sys.stderr)
            continue
        if f == "settings.gradle.kts" and only_adds_modules(tag, f):
            print(f"  {tag}: {f} only lists more modules; not a shared input", file=sys.stderr)
            continue
        print(f"  {tag}: shared build input {f} changed", file=sys.stderr)
        return True, None
    return False, pats

# Test source sets, which `check` compiles and no artifact carries: `src/test`, `src/functionalTest`,
# the KMP `src/<target>Test` sets and the `screenshotTest*` ones. In 12 of the 88 v2.0.0..v2.59.0
# release windows the only `gradle-plugin/` change was a test, and all four plugin coordinates
# republished for it. `src/testFixtures` is NOT one:
# `java-test-fixtures` publishes it as a variant (`:render-host` applies it). `--no-renames` keeps a
# main source moved into a test directory visible as a deletion from main.
TEST_SOURCE = re.compile(r"(^|/)src/(?!testFixtures/)(test[A-Za-z0-9]*|[a-z][A-Za-z0-9]*Test[A-Za-z0-9]*)/")

def changed_since(version, directories):
    """Did anything published from `directories` move between the tag for `version` and head?"""
    tag = f"v{version}"
    if subprocess.run(["git", "rev-parse", "--verify", "-q", tag + "^{commit}"],
                      capture_output=True).returncode != 0:
        print(f"  {directories[0]}: no tag {tag}; publishing", file=sys.stderr)
        return True
    out = git("diff", "--no-renames", "--name-only", f"{tag}..{head}", "--", *directories)
    changed = [f for f in out.split("\n") if f]
    shipped = [f for f in changed if not TEST_SOURCE.search(f)]
    shipped = [f for f in shipped if not (module_script(f) and test_wiring_only(tag, f))]
    if changed and not shipped:
        print(f"  {directories[0]}: only tests and their wiring changed since {tag}", file=sys.stderr)
    return bool(shipped)

shared_changed = False
catalog_pats = {}  # baseline version -> patterns for the catalog entries changed since it
for version in sorted(set(recorded.values())):
    tag = f"v{version}"
    if subprocess.run(["git", "rev-parse", "--verify", "-q", tag + "^{commit}"],
                      capture_output=True).returncode != 0:
        shared_changed = True
        break
    files = [f for f in git("diff", "--no-renames", "--name-only", f"{tag}..{head}").split("\n") if f]
    shared_changed, pats = shared_verdict(tag, files)
    if shared_changed:
        break
    if pats:
        catalog_pats[version] = pats

if shared_changed:
    print("  a shared build input changed; publishing every module", file=sys.stderr)
    for aid in sorted(modules):
        print(aid)
    sys.exit(0)

dirty = set()
for aid, directory in modules.items():
    if aid not in recorded:
        print(f"  {aid}: never published; publishing", file=sys.stderr)
        dirty.add(aid)
    elif changed_since(recorded[aid], roots[aid]):
        dirty.add(aid)
    elif recorded[aid] in catalog_pats and uses_catalog_change(directory, catalog_pats[recorded[aid]]):
        print(f"  {aid}: uses a changed catalog entry; publishing", file=sys.stderr)
        dirty.add(aid)

# The sibling coordinates whose published version the plugin bakes in as a value
# (`siblingPublishedVersion("rc-render-jvm")` in `gradle-plugin/build.gradle.kts`): the version it
# resolves the DWF renderer at. Rule 2 cannot see this, as it is no project dependency, so a
# renderer fix shipped in `rc-render-jvm` 2.97.0 while the plugin stayed on 2.95.1 and every build
# using it kept rendering watch faces with `rc-render-jvm` 2.95.1.
BAKED_SIBLING = re.compile(r'siblingPublishedVersion\(\s*"([^"]+)"\s*\)')
try:
    baked_text = open(os.path.join(INCLUDED_BUILD_DIR, "build.gradle.kts"), encoding="utf-8").read()
    BAKED_IDS = {a for a in BAKED_SIBLING.findall(baked_text) if a != "artifactId"}
except OSError:
    BAKED_IDS = set()

# Rule 2: anything depending on a dirty module is dirty too, transitively.
rev = collections.defaultdict(set)
for aid, ds in deps.items():
    for d in ds:
        rev[d].add(aid)

def propagate():
    stack = list(dirty)
    while stack:
        m = stack.pop()
        for r in rev.get(m, ()):
            if r not in dirty:
                dirty.add(r)
                stack.append(r)

propagate()
# The plugin bakes in its siblings' versions as published when it is, so a sibling published AFTER
# the plugin left it naming an older one, whether or not the sibling changes again in this window.
# A sibling published before it (renderer 2.97.0, plugin 2.98.0) is what it baked: not stale.
PLUGIN_ID = "compose-preview-plugin"

def version_key(v):
    return [int(p) if p.isdigit() else -1 for p in re.split(r"[.-]", v)]

baked_stale = sorted(a for a in BAKED_IDS
                     if a in recorded and PLUGIN_ID in recorded
                     and version_key(recorded[a]) > version_key(recorded[PLUGIN_ID]))
baked_dirty = sorted((dirty & BAKED_IDS) | set(baked_stale))
if baked_dirty and not dirty.issuperset(INCLUDED_BUILD_IDS):
    print(f"  compose-preview-plugin bakes in {', '.join(baked_dirty)}; publishing it",
          file=sys.stderr)
    dirty.update(INCLUDED_BUILD_IDS)

# The included build's root publish task publishes all four of its coordinates at the tag version
# (`root-tasks.gradle.kts` adds it when any one is in the set), so the plan must name all four or
# none: a `srcDir` change that dirties only `preview-discovery` still republishes the other three,
# and a plan omitting them leaves `release.yml` and the BOM on their old versions.
if dirty.intersection(INCLUDED_BUILD_IDS):
    dirty.update(INCLUDED_BUILD_IDS)
propagate()

print(f"  {len(dirty)} of {len(modules)} modules publish", file=sys.stderr)
for aid in sorted(dirty):
    print(aid)
PY
