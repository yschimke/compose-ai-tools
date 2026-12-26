#!/usr/bin/env python3
"""Reports what a release uploaded to Maven Central, as a comment on the release PR it came from.

    maven-upload-report.py measure TAG OUTCOME > report.json
    maven-upload-report.py comment TAG report.json

`measure` runs in the job that publishes, after the upload. The publishing plugin sends Central one
zip for each build, and leaves it in `build/publish/`, so this counts the files that were sent and
makes no request. OUTCOME is how the publishing step ended (`success`, `failure`, ...). It also
prints the report to the job's summary.

`comment` needs `gh` with leave to write to pull requests, so it runs in a job of its own, which has
none of the publishing secrets. Each upload gets a new comment, and a re-run that uploaded nothing
gets none: the earlier comment still holds.

Informational only: neither may fail a release, so the workflow runs both with `continue-on-error`.
"""
import collections
import json
import os
import pathlib
import subprocess
import sys
import zipfile

MARKER = "<!-- maven-upload-report -->"


def bundles(root):
    """The zips this checkout's builds made for Central, those of included builds too."""
    return sorted(p for p in root.glob("**/build/publish/*.zip") if "node_modules" not in p.parts)


def measure(root, tag, outcome):
    found = collections.defaultdict(lambda: [0, 0])
    for bundle in bundles(root):
        with zipfile.ZipFile(bundle) as z:
            for entry in z.infolist():
                if not entry.is_dir():
                    # <group>/<artifact>/<version>/<file>
                    artifact, version = entry.filename.split("/")[-3:-1]
                    found[f"{artifact}:{version}"][0] += 1
                    found[f"{artifact}:{version}"][1] += entry.file_size
    return {
        "tag": tag,
        "outcome": outcome,
        "files": sum(files for files, _ in found.values()),
        "bytes": sum(size for _, size in found.values()),
        "coordinates": {c: {"files": files, "bytes": size} for c, (files, size) in sorted(found.items())},
    }


def megabytes(size):
    return f"{size / 1e6:.1f} MB" if size >= 1e5 else "under 0.1 MB"


def body(report):
    count, tag = len(report["coordinates"]), report["tag"]
    size = f"**{report['files']:,} files, {megabytes(report['bytes'])}**"
    if not count:
        text = f"Nothing was uploaded for {tag}."
        if report["outcome"] != "success":
            text += f" The publishing step didn't succeed ({report['outcome']})."
    elif report["outcome"] == "success":
        text = f"{tag} uploaded {size}, as {count} coordinate{'s' if count > 1 else ''}."
    else:
        text = (f"The upload of {tag} didn't succeed ({report['outcome']}). It was sending {size}, and Maven Central may "
                "have some, all or none of them: its Portal lists the deployment.")
    lines = [MARKER, "### Uploaded to Maven Central", "", text, ""]
    if count:
        lines += [f"<details><summary>Coordinates ({count})</summary>", ""]
        lines += [f"- `{c}`: {m['files']} files, {(m['bytes'] + 999) // 1000:,} kB" for c, m in report["coordinates"].items()]
        lines += ["", "</details>", ""]
    lines.append("_Counted from the bundle the release sent, signatures and checksums included._")
    return "\n".join(lines) + "\n"


def gh(*args, **kwargs):
    return subprocess.run(["gh", "api", *args], check=True, capture_output=True, text=True, **kwargs).stdout


def comment(report, repo, gh=gh):
    pulls = json.loads(gh(f"repos/{repo}/commits/{report['tag']}/pulls"))
    number = next((p["number"] for p in pulls if p["head"]["ref"].startswith("release-please--branches--")), None)
    if number is None:
        return f"{report['tag']} did not come from a release PR; nothing to comment on"
    if not report["coordinates"]:
        comments = json.loads(gh(f"repos/{repo}/issues/{number}/comments?per_page=100"))
        if any(c["body"].startswith(MARKER) for c in comments):
            return f"nothing uploaded this time; #{number} already says what was"
    gh("--method", "POST", f"repos/{repo}/issues/{number}/comments", "--input", "-", input=json.dumps({"body": body(report)}))
    return f"commented on #{number}"


def main(args):
    if len(args) != 3 or args[0] not in ("measure", "comment"):
        sys.exit(__doc__)
    if args[0] == "comment":
        print(comment(json.loads(pathlib.Path(args[2]).read_text()), os.environ["GITHUB_REPOSITORY"]))
        return
    report = measure(pathlib.Path("."), args[1], args[2])
    print(json.dumps(report))
    if summary := os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(summary, "a", encoding="utf-8") as f:
            f.write(body(report))


if __name__ == "__main__":
    main(sys.argv[1:])
