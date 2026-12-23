#!/usr/bin/env bash
# Shared retry-on-race git push helper. Pushes the contents of the
# current working directory (cwd) as a new commit on $TARGET_BRANCH of
# the remote, appended on top of the existing tip (orphan commit if the
# branch doesn't exist yet).
#
# Inputs (env):
#   TARGET_BRANCH        — destination branch on the remote.
#   REPO                 — `org/name`.
#   GITHUB_TOKEN_INLINE  — token used in the URL.
#   MSG                  — commit message.
#   SKIP_IF_UNCHANGED    — "1" to skip push silently when the tree
#                          matches the parent. "record" instead pushes a
#                          commit with the parent's tree and MSG suffixed
#                          " (renders unchanged)": the compose baseline
#                          lane, whose commit subjects are the only record
#                          of which main commit a baseline covers
#                          (select-baseline.py). Skipping there left every
#                          later PR's diff flagged as N commits behind
#                          even though nothing in between changed a render.
#   SHA_OUTPUT_FILE      — path (absolute) to write the pushed commit
#                          SHA to. Empty = don't write.
#   MAX_ATTEMPTS         — push race retry budget. Default 5.
#   CARRY_FORWARD_PATHS  — whitespace-separated paths the fetched tip owns. On every retry their
#                          tip versions replace the working tree versions (render publisher mode).
#   DELTA_ON_TIP_PATHS   — whitespace-separated paths this invocation owns. On every retry start
#                          from the fetched tip and replace only these paths (index publisher mode).
#                          Never roots the branch: with no tip there is nothing to be a delta on,
#                          so an absent branch is a skip and an unfetchable one is a failure.
#   REMOTE_URL           — test seam; defaults to the authenticated GitHub repository URL.
#   REVISION_PREVIEW_INDEX — "1" to roll preview-index.json forward from catalog.json at the
#                            fetched parent. Intended for design-artifact catalog branches.
#
# Exits 0 on success / skip, non-zero on push failure.
set -euo pipefail

: "${TARGET_BRANCH:?TARGET_BRANCH required}"
: "${REPO:?REPO required}"
: "${GITHUB_TOKEN_INLINE:?GITHUB_TOKEN_INLINE required}"
: "${MSG:?MSG required}"
SKIP_IF_UNCHANGED="${SKIP_IF_UNCHANGED:-0}"
SHA_OUTPUT_FILE="${SHA_OUTPUT_FILE:-}"
MAX_ATTEMPTS="${MAX_ATTEMPTS:-5}"
CARRY_FORWARD_PATHS="${CARRY_FORWARD_PATHS:-}"
DELTA_ON_TIP_PATHS="${DELTA_ON_TIP_PATHS:-}"
REVISION_PREVIEW_INDEX="${REVISION_PREVIEW_INDEX:-0}"
HELPER_DIR=$(cd "$(dirname "$0")" && pwd)

if [ -n "$CARRY_FORWARD_PATHS" ] && [ -n "$DELTA_ON_TIP_PATHS" ]; then
  echo "CARRY_FORWARD_PATHS and DELTA_ON_TIP_PATHS are mutually exclusive." >&2
  exit 2
fi

validate_owned_paths() {
  for path in $1; do
    case "$path" in
      /*|../*|*/../*|*/..) echo "Unsafe owned path: $path" >&2; exit 2 ;;
    esac
  done
}
validate_owned_paths "$CARRY_FORWARD_PATHS"
validate_owned_paths "$DELTA_ON_TIP_PATHS"

# Every caller pushes a freshly staged directory, so any `.git` here was planted. `git init` keeps
# an existing one, and `git add -A` would then run its config (`core.fsmonitor`, filter drivers)
# with the token in the environment (GHSA-7q5h-8w5x-cw9x). The publish restore step refuses these
# too; this covers every other caller.
if [ -n "$(find . -name .git -print -quit)" ]; then
  echo "Refusing to push: the staged directory contains a .git path." >&2
  find . -name .git | head -5 >&2
  exit 1
fi

git init -q
git config user.name "github-actions[bot]"
git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
REMOTE_URL="${REMOTE_URL:-https://x-access-token:${GITHUB_TOKEN_INLINE}@github.com/${REPO}.git}"
git remote add origin "$REMOTE_URL"
trap 'git remote remove origin >/dev/null 2>&1 || true' EXIT

git add -A
TREE=$(git write-tree)

# Build the race winner's candidate tree without merging unrelated working-directory content.
# `git read-tree` resets only the index; the caller's files remain available for diagnostics.
tree_for_parent() {
  parent="$1"
  if [ -n "$DELTA_ON_TIP_PATHS" ] && [ -n "$parent" ]; then
    git read-tree "$parent"
    for path in $DELTA_ON_TIP_PATHS; do
      if git cat-file -e "${TREE}:${path}" 2>/dev/null; then
        git restore --source="$TREE" --staged -- "$path"
      else
        git rm -q --cached --ignore-unmatch -- "$path"
      fi
    done
    git write-tree
    return
  fi
  if [ -n "$CARRY_FORWARD_PATHS" ] && [ -n "$parent" ]; then
    git read-tree "$TREE"
    for path in $CARRY_FORWARD_PATHS; do
      if git cat-file -e "${parent}:${path}" 2>/dev/null; then
        git restore --source="$parent" --staged -- "$path"
      else
        git rm -q --cached --ignore-unmatch -- "$path"
      fi
    done
    git write-tree
    return
  fi
  echo "$TREE"
}

with_revision_preview_index() {
  candidate="$1"
  parent="$2"
  [ "$REVISION_PREVIEW_INDEX" = "1" ] || { echo "$candidate"; return; }

  # The export driver's directory: the installed `@design-parity/export-driver` the workflow
  # exports as `DRIVER_DIR` (`.github/scripts/install-export-driver.sh`). This checkout no longer
  # carries a copy, so without it there is nothing to run, and the index must not silently stop
  # rolling forward.
  driver="${DRIVER_DIR:-}"
  if [ -z "$driver" ] || [ ! -f "$driver/revision-preview-index.mjs" ]; then
    echo "::error::REVISION_PREVIEW_INDEX=1 needs DRIVER_DIR to name an installed export driver (got '${driver}')" >&2
    exit 1
  fi
  scratch=$(mktemp -d)
  git show "${candidate}:catalog.json" > "$scratch/catalog.json"
  if [ -n "$parent" ] && git show "${parent}:preview-index.json" > "$scratch/prior.json" 2>/dev/null; then
    node "$driver/revision-preview-index.mjs" \
      --catalog "$scratch/catalog.json" --prior "$scratch/prior.json" --parent "$parent" \
      --out "$scratch/preview-index.json"
  else
    node "$driver/revision-preview-index.mjs" \
      --catalog "$scratch/catalog.json" --parent "$parent" \
      --out "$scratch/preview-index.json"
  fi
  blob=$(git hash-object -w "$scratch/preview-index.json")
  git read-tree "$candidate"
  git update-index --add --cacheinfo "100644,$blob,preview-index.json"
  indexed=$(git write-tree)
  rm -rf "$scratch"
  echo "$indexed"
}

carry_parent_preview_index() {
  candidate="$1"
  parent="$2"
  git read-tree "$candidate"
  git restore --source="$parent" --staged -- preview-index.json
  git write-tree
}

# Retry loop handles the push race when two PRs finish concurrently
# against the same shared branch. Per-PR concurrency in the workflow
# serialises a single PR's pushes, but different PRs push to the same
# shared branch and second-to-push hits "non-fast-forward". Re-fetch
# tip, re-parent, re-push.
attempt=1
while :; do
  PARENT=""
  if git fetch --depth=1 --quiet origin "$TARGET_BRANCH" 2>/dev/null; then
    PARENT=$(git rev-parse FETCH_HEAD)
    PARENT_TREE=$(git rev-parse "${PARENT}^{tree}")
  elif [ -n "$DELTA_ON_TIP_PATHS" ]; then
    # A delta publisher rooting the branch would leave a tip carrying only its own paths, with the
    # render publisher's bundle gone and its source marker still claiming it was published
    # (yschimke/m3-catalog#495). Only the render lane roots a delivery branch.
    ls_status=0
    git ls-remote --exit-code --heads origin "$TARGET_BRANCH" >/dev/null 2>&1 || ls_status=$?
    if [ "$ls_status" = "2" ]; then
      echo "${TARGET_BRANCH} does not exist; a delta publish never roots it. Skipping."
      if [ -n "$SHA_OUTPUT_FILE" ]; then
        : > "$SHA_OUTPUT_FILE"
      fi
      exit 0
    fi
    echo "Could not fetch ${TARGET_BRANCH} to apply the delta on; refusing to root it." >&2
    exit 1
  fi
  CANDIDATE_TREE=$(tree_for_parent "$PARENT")
  PREVIEW_INDEX_CARRIED=0
  if [ "$REVISION_PREVIEW_INDEX" = "1" ] && [ -n "$PARENT" ] && \
      git cat-file -e "${PARENT}:preview-index.json" 2>/dev/null; then
    # Compare with the parent's unchanged index first. Otherwise an identical catalog would appear
    # changed merely because the generated staging directory does not itself carry the rolling
    # index, manufacturing an empty publish on every run.
    CANDIDATE_TREE=$(carry_parent_preview_index "$CANDIDATE_TREE" "$PARENT")
    PREVIEW_INDEX_CARRIED=1
  else
    # First indexed publish: adding the index is itself a real branch change.
    CANDIDATE_TREE=$(with_revision_preview_index "$CANDIDATE_TREE" "$PARENT")
  fi
  if [ -n "$PARENT" ]; then
    if [ "$SKIP_IF_UNCHANGED" = "1" ] && [ "$CANDIDATE_TREE" = "$PARENT_TREE" ]; then
      echo "Tree unchanged vs ${TARGET_BRANCH}; skipping push."
      if [ -n "$SHA_OUTPUT_FILE" ]; then
        : > "$SHA_OUTPUT_FILE"
      fi
      exit 0
    fi
    if [ "$SKIP_IF_UNCHANGED" = "record" ] && [ "$CANDIDATE_TREE" = "$PARENT_TREE" ]; then
      echo "Tree unchanged vs ${TARGET_BRANCH}; recording the covered commit without new renders."
      COMMIT=$(git commit-tree "$PARENT_TREE" -p "$PARENT" -m "$MSG (renders unchanged)")
      if git push --quiet origin "${COMMIT}:refs/heads/${TARGET_BRANCH}" 2>&1; then
        # Empty output, as for a skip: nothing new was rendered, so callers that
        # refresh history.json after a real publish have nothing to do.
        if [ -n "$SHA_OUTPUT_FILE" ]; then
          : > "$SHA_OUTPUT_FILE"
        fi
        exit 0
      fi
      if [ "$attempt" -ge "$MAX_ATTEMPTS" ]; then
        echo "Push to ${TARGET_BRANCH} failed after ${attempt} attempts." >&2
        exit 1
      fi
      delay=$((attempt * 2 + RANDOM % 3))
      echo "Push to ${TARGET_BRANCH} lost the race; retry ${attempt}/${MAX_ATTEMPTS} in ${delay}s…" >&2
      attempt=$((attempt + 1))
      sleep "$delay"
      continue
    fi
  fi

  if [ "$PREVIEW_INDEX_CARRIED" = "1" ]; then
    CANDIDATE_TREE=$(with_revision_preview_index "$CANDIDATE_TREE" "$PARENT")
  fi

  if [ -n "$PARENT" ]; then
    COMMIT=$(git commit-tree "$CANDIDATE_TREE" -p "$PARENT" -m "$MSG")
  else
    # First push ever for this branch — orphan commit.
    COMMIT=$(git commit-tree "$CANDIDATE_TREE" -m "$MSG")
  fi

  if git push --quiet origin "${COMMIT}:refs/heads/${TARGET_BRANCH}" 2>&1; then
    if [ -n "$SHA_OUTPUT_FILE" ]; then
      echo "$COMMIT" > "$SHA_OUTPUT_FILE"
    fi
    exit 0
  fi

  if [ "$attempt" -ge "$MAX_ATTEMPTS" ]; then
    echo "Push to ${TARGET_BRANCH} failed after ${attempt} attempts." >&2
    exit 1
  fi
  delay=$((attempt * 2 + RANDOM % 3))
  echo "Push to ${TARGET_BRANCH} lost the race; retry ${attempt}/${MAX_ATTEMPTS} in ${delay}s…" >&2
  attempt=$((attempt + 1))
  sleep "$delay"
done
