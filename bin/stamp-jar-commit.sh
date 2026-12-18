#!/usr/bin/env bash
# Usage: bin/stamp-jar-commit.sh <jar> [<pathspec>...]
#
# Writes the manifest entry J4work-Commit into the jar: the 12-character sha of HEAD, with the suffix -dirty when the
# working tree differs from it in the code a benchmark measures: the main sources of j4work-collections-benchmarks, j4work-collections
# and j4work-collections-measurement-format (the packages that decide a time are inside
# j4work-collections-benchmarks; the format module holds the segment plan and the row metadata, which decide which cells are
# measured) and the poms, plus the pathspecs given after the jar (a build that adds modules to the jar names their main
# sources there). The build runs it after the shade step, so the
# label describes the jar and nothing else; bin/jar-commit.sh reads it back, and the raw files of a benchmark run are
# labelled with it.
set -euo pipefail
JAR="${1:?usage: stamp-jar-commit.sh <jar> [<pathspec>...]}"
shift
EXTRA=("$@")
[ -f "$JAR" ] || { echo "no jar $JAR" >&2; exit 1; }
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# A git work tree gives the label as always: the sha of HEAD, with -dirty when the code a benchmark measures differs from
# it; a work tree without a commit has no sha and the jar is labelled unversioned-dirty, which the scorecard guard
# refuses like any dirty label. A tree that is NOT a git work tree (an exported source archive, which is what a remote
# build of the benchmarks jar builds from) has no sha of its own: only there the environment variable
# J4WORK_BUILD_COMMIT (the sha of the commit that was exported, at least 12 hex digits) names it, and the label is its
# first 12 digits. In a work tree the variable is ignored, so a local build can never be relabelled; without a work tree
# and without the variable the label is unversioned-dirty.
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  if ! COMMIT="$(git rev-parse --short=12 HEAD 2>/dev/null)"; then
    COMMIT="unversioned-dirty"
  elif [ -n "$(git status --porcelain -- collections/verification/j4work-collections-benchmarks/src/main collections/core/j4work-collections/src/main \
      tools/j4work-collections-measurement-format/src/main pom.xml \
      'function/*/pom.xml' 'collections/*/*/pom.xml' 'tools/*/pom.xml' "${EXTRA[@]+"${EXTRA[@]}"}")" ]; then
    COMMIT="$COMMIT-dirty"
  fi
elif [ -n "${J4WORK_BUILD_COMMIT:-}" ]; then
  [[ "$J4WORK_BUILD_COMMIT" =~ ^[0-9a-f]{12,40}$ ]] \
    || { echo "J4WORK_BUILD_COMMIT '$J4WORK_BUILD_COMMIT' is not 12 to 40 lowercase hex digits" >&2; exit 1; }
  COMMIT="${J4WORK_BUILD_COMMIT:0:12}"
else
  COMMIT="unversioned-dirty"
fi
ENTRY="$(mktemp)"
trap 'rm -f "$ENTRY"' EXIT
printf 'J4work-Commit: %s\n' "$COMMIT" > "$ENTRY"
"${JAVA_HOME:+$JAVA_HOME/bin/}jar" --update --file "$JAR" --manifest "$ENTRY"
echo "stamped $JAR with J4work-Commit: $COMMIT"
