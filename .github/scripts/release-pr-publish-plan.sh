#!/usr/bin/env bash
# Posts, on the open release PR, which Maven coordinates merging it will publish.
#
# The release PR says which commits a release carries; it said nothing about what the release will
# upload, which since the publish plan (`maven-publish-plan.sh`) is anywhere from nothing to all of
# them. This runs that same plan against the release PR's head, against the
# versions the newest published BOM names (the release job asks Maven Central for each), and keeps one comment on the PR up to date with the answer: how
# many modules publish, which, and why when it is all of them.
#
# One comment, found by its marker and edited in place, rather than a line in the PR body:
# release-please rewrites the body on every update and would erase it.
#
# It also says about how much that uploads (`maven-upload-size.py`), since Maven Central limits the
# files and bytes a month. The sizes come from `.github/maven-upload-sizes.json`, not the network.
#
# Informational only. A plan that cannot run (Central unreachable, a script error) is reported in
# the comment and never fails the job: the release itself recomputes the plan and is unaffected.
#
# Env:
#   GH_TOKEN, GITHUB_REPOSITORY  as in any workflow step
#   RP_PR                        release-please-action's `pr` output (JSON), if it touched the PR;
#                                otherwise the open release PR is looked up by its branch
#   PLAN_DIR                     if set, where to leave the plan (plan.out) and the versions it read
#                                from Central (manifest.json), so the next job needn't ask again
#   DRY_RUN=1                    print the comment instead of posting it; PR_HEAD=<ref> then names
#                                the commit to plan instead of looking one up
set -uo pipefail

MARKER='<!-- maven-publish-plan -->'
BOM=compose-ai-tools-bom
REPO="${GITHUB_REPOSITORY:-}"
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
work="$(mktemp -d)"
trap 'rm -rf "${work}"' EXIT

if [[ "${DRY_RUN:-}" == 1 ]]; then
  number="(dry run)"
  head="${PR_HEAD:-HEAD}"
else
  number="$(jq -r '.number // empty' <<< "${RP_PR:-}" 2>/dev/null)"
  if [[ -z "${number}" ]]; then
    # release-please only reports a PR it created or updated in this run.
    number="$(gh api "repos/${REPO}/pulls?state=open&per_page=100" --jq \
      '[.[] | select(.head.ref | startswith("release-please--branches--")) | select(.head.ref | endswith("--release-notes") | not)][0].number // empty')"
  fi
  if [[ -z "${number}" ]]; then
    echo "no open release PR; nothing to annotate"
    exit 0
  fi
  ref="$(gh api "repos/${REPO}/pulls/${number}" --jq '.head.ref')"
  git fetch --quiet --no-tags origin "${ref}" || { echo "::warning::could not fetch ${ref}"; exit 0; }
  # The commit itself, not `FETCH_HEAD`: the tag fetch below rewrites `FETCH_HEAD`, and would
  # leave this planning the default branch instead of the release PR.
  head="$(git rev-parse FETCH_HEAD)"
fi

# The plan diffs against release tags and reads the build from the working tree, so it runs in a
# worktree of the PR head with every tag present.
git fetch --quiet --tags origin 2>/dev/null || true

# What is planned is the PR merged into the checked-out main, as the release will be, not the PR's
# own branch. release-please leaves that branch alone when a push needs no release note, so it can
# lack build files that main has. A PR that doesn't merge cleanly is planned as it is.
sha="$(git rev-parse --short "${head}")"
if tree="$(git merge-tree --write-tree HEAD "${head}" 2>/dev/null)"; then
  head="$(git -c user.name=plan -c user.email=plan@localhost commit-tree "${tree}" -p HEAD -p "${head}" -m "release PR merged into main")"
  sha="${sha}\` merged into \`$(git rev-parse --short HEAD)"
fi
git worktree add --quiet --detach "${work}/tree" "${head}" || { echo "::warning::could not check out ${head}"; exit 0; }
(cd "${work}/tree" && "${here}/maven-publish-plan.sh" --head HEAD --from-bom --write-manifest "${work}/manifest.json" > "${work}/plan.out" 2> "${work}/plan.err")
status=$?
git worktree remove --force "${work}/tree" 2>/dev/null || true

mapfile -t modules < <(grep -v '^\s*$' "${work}/plan.out")
count="${#modules[@]}"
if [[ "${status}" -ne 0 ]]; then
  summary="The publish plan could not run on \`${sha}\` (exit ${status}); the release will compute it again."
elif grep -q 'publishing every module' "${work}/plan.err"; then
  summary="**All ${count} modules** publish, plus the BOM: a shared build input changed."
elif total="$(grep -oE '[0-9]+ of [0-9]+ modules publish' "${work}/plan.err" | grep -oE 'of [0-9]+' | grep -oE '[0-9]+')"; [[ -n "${total}" ]]; then
  if [[ "${count}" -eq 0 ]]; then
    summary="**Nothing** publishes to Maven Central: no module changed since the version it is published at."
  else
    summary="**${count} of ${total} modules** publish, plus the BOM."
  fi
else
  summary="**${count} modules** publish, plus the BOM."
fi

if [[ "${status}" -eq 0 && -n "${PLAN_DIR:-}" ]]; then
  mkdir -p "${PLAN_DIR}"
  cp "${work}/manifest.json" "${work}/plan.out" "${PLAN_DIR}/"
fi

# Why, in the plan's own words: the lines that decide the set, not its whole log.
reasons="$(grep -E 'shared build input|publishing every module|catalog entries changed|uses a changed catalog entry|never published|could not|not a shared input|changed only in comments' \
  "${work}/plan.err" | sed -E 's/^[[:space:]]+//' | sort -u | head -20)"

# How much that uploads. Left out, with a note, when it can't be told.
size=""
echo '{}' > "${work}/size.json"
if [[ "${status}" -eq 0 && "${count}" -gt 0 ]]; then
  if python3 "${here}/maven-upload-size.py" "${modules[@]}" "${BOM}" > "${work}/size.new" 2> "${work}/size.err"; then
    mv "${work}/size.new" "${work}/size.json"
    size="$(jq -r 'def mb: . / 1e5 | round / 10 | if . < 0.1 then "under 0.1 MB" else "\(.) MB" end;
      "Upload: about **\(.files) files, \(.bytes | mb)**, going by the sizes in `.github/maven-upload-sizes.json`."
      + if .unknown == [] then "" else " Not counted, because they have no size there: \(.unknown | map("`\(.)`") | join(", "))." end' \
      "${work}/size.json")"
  else
    cat "${work}/size.err" >&2
    size="The size of the upload could not be worked out."
  fi
fi

{
  echo "${MARKER}"
  echo "### Maven Central"
  echo
  echo "${summary}"
  echo
  if [[ -n "${size}" ]]; then
    echo "${size}"
    echo
  fi
  if [[ "${count}" -gt 0 ]]; then
    echo "<details><summary>Modules (${count})</summary>"
    echo
    jq -r --args '.modules as $size | $ARGS.positional[] | "- `\(.)`" + ($size[.] // null | if . then ": \(.files) files, \(.bytes / 1000 | ceil) kB" else "" end)' \
      "${modules[@]}" < "${work}/size.json"
    echo
    echo "</details>"
    echo
  fi
  if [[ -n "${reasons}" ]]; then
    echo "<details><summary>Why</summary>"
    echo
    echo '```'
    echo "${reasons}"
    echo '```'
    echo
    echo "</details>"
    echo
  fi
  echo "_From \`.github/scripts/maven-publish-plan.sh\` on \`${sha}\`, against the versions in the newest BOM on Maven Central. The release recomputes it; this comment updates whenever the release PR does._"
} > "${work}/body.md"

if [[ "${DRY_RUN:-}" == 1 ]]; then
  cat "${work}/body.md"
  exit 0
fi

existing="$(gh api "repos/${REPO}/issues/${number}/comments?per_page=100" \
  --jq "[.[] | select(.body | startswith(\"${MARKER}\"))][0].id // empty" 2>/dev/null)"
if [[ -n "${existing}" ]]; then
  jq -n --rawfile body "${work}/body.md" '{body: $body}' |
    gh api --method PATCH "repos/${REPO}/issues/comments/${existing}" --input - > /dev/null &&
    echo "updated the publish-plan comment on #${number}"
else
  jq -n --rawfile body "${work}/body.md" '{body: $body}' |
    gh api --method POST "repos/${REPO}/issues/${number}/comments" --input - > /dev/null &&
    echo "posted the publish-plan comment on #${number}"
fi
exit 0
