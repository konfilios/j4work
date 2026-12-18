#!/usr/bin/env bash
# Usage: bin/scorecard-time.sh [--keep-merged <file name>]... [--evaluation <dir>] [--data <dir>] [--superseded-to <dir>]
#                              [--render-only] [--reviewed-record <file>] [--space <dir>] [--public-root <dir>]
#                              [--reactor-pom <file>] [--reports-module <dir>] [<raw directory>]
#   (default raw directory <data>/time-raw; default evaluation directory docs/measurements/scorecard; default data directory data/scorecard)
#
# Merges the raw segment files of a time scorecard run (one `timescorecard segment` run per segment, run from the benchmarks jar on a quiet machine) into the
# one canonical file and renders the pages from it:
#   1. <data>/time-<12 hex>.json              (the merge; a previous time-*.json of another name is moved to the
#                                              directory of --superseded-to, never deleted; the files named with
#                                              --keep-merged stay where they are)
#   2. <evaluation>/time/                     (a README, and per family a folder of pages and charts, rendered from that
#                                              file and from the committed space run; the previous folder is replaced)
# The options say where: --evaluation the folder that gets the pages, --data the folder that gets the merge and holds the
# raw directory, --space the folder that holds the committed space run (default <data>), --public-root the root of the
# public tree whose docs and data directories hold the pages and the space run the time pages link to (default:
# the repository root; the links are computed from each page to its target, the link to the space run from the
# directory of --space relative to the public root),
# --reactor-pom and --reports-module (a directory of the repository) the
# reactor and the module whose classes and class path run the tools (by default the reports module, which only reads
# the recorded files), so that rows contributed by a module that the reports module does not know are merged and
# rendered too.
# The public set of raw files names runs, never commits: the set is derived from the complete raw files, and the guard
# that refuses to merge segments measured by different code lives in the working repository, with the commits
# (the scripts scorecard-time.sh and derive-public-time.sh of its internal bin directory run it before this script). This script merges
# and renders only. --reviewed-record <file> is the record of the commit pairs whose difference a person reviewed, as the
# guard writes it; the pairs are recorded in the merged file. The options of the guard (--reviewed-diff, --check-only,
# --guard, --rename-row, --record-guard, --recorded-guard) are refused here (exit 2) with a message that names the
# internal scripts.
# Recorded data is never deleted. When the new merged file has a different name from a committed time-*.json (not one named
# with --keep-merged), that file is moved to the directory given with --superseded-to <directory> (created if needed; git mv
# when it is tracked; one line per file moved), as bin/scorecard-space.sh does. Without the option the script refuses after the
# merge, before it changes anything, names the option, and keeps the new merged file in a temporary directory it names. A
# merge with the name of the committed file moves nothing. --keep-merged <file name> (repeatable) is the bare name
# time-<12 hex>.json of a merged file in <data> that the merge leaves in place, neither moved nor deleted, for the merged
# file that a frozen results page links to; it must exist, or the script is refused (exit 2) before Maven runs.
# --render-only renders <evaluation>/time/ from the ONE time-*.json of <data> that is not named with --keep-merged (exit 2,
# naming the files, when there are none or several) and from the committed space run, and changes nothing under <data> or
# <space>: no merge, no raw files read. It takes --evaluation, --data, --space, --public-root, --reactor-pom,
# --reports-module and --keep-merged; it accepts and ignores the raw directory; it refuses (exit 2, before Maven)
# --reviewed-record and --superseded-to. A raw file that is incomplete, a cell that is in two files and a dataset
# marked invented are refused by the tools. Nothing is measured here: this needs no quiet host.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
RAW=""
EVALUATION=docs/measurements/scorecard
SPACE=""
DATA=data/scorecard
PUBLIC_ROOT=.
REACTOR_POM=pom.xml
REPORTS_MODULE=tools/j4work-collections-reports
KEEP_NAMES=()
SUPERSEDED_TO=""
REVIEWED_RECORD=""
RENDER_ONLY=0
CONFLICTS=()
while [ $# -gt 0 ]; do
  case "$1" in
    --reviewed-record) [ $# -ge 2 ] || { echo "--reviewed-record needs a file" >&2; exit 2; }; REVIEWED_RECORD="$2"; CONFLICTS+=(--reviewed-record); shift 2 ;;
    --keep-merged) [ $# -ge 2 ] || { echo "--keep-merged needs a file name" >&2; exit 2; }; KEEP_NAMES+=("$2"); shift 2 ;;
    --render-only) RENDER_ONLY=1; shift ;;
    --superseded-to) [ $# -ge 2 ] || { echo "--superseded-to needs a directory" >&2; exit 2; }; SUPERSEDED_TO="$2"; CONFLICTS+=(--superseded-to); shift 2 ;;
    --reviewed-diff|--check-only|--guard|--rename-row|--record-guard|--recorded-guard)
      echo "$1 belongs to the guard, which needs the commits of the raw files and so lives in the working repository: use scorecard-time.sh or derive-public-time.sh of the internal bin directory" >&2
      exit 2 ;;
    --evaluation) [ $# -ge 2 ] || { echo "--evaluation needs a directory" >&2; exit 2; }; EVALUATION="$2"; shift 2 ;;
    --space) [ $# -ge 2 ] || { echo "--space needs a directory" >&2; exit 2; }; SPACE="$2"; shift 2 ;;
    --data) [ $# -ge 2 ] || { echo "--data needs a directory" >&2; exit 2; }; DATA="$2"; shift 2 ;;
    --public-root) [ $# -ge 2 ] || { echo "--public-root needs a directory" >&2; exit 2; }; PUBLIC_ROOT="$2"; shift 2 ;;
    --reactor-pom) [ $# -ge 2 ] || { echo "--reactor-pom needs a file" >&2; exit 2; }; REACTOR_POM="$2"; shift 2 ;;
    --reports-module) [ $# -ge 2 ] || { echo "--reports-module needs a directory" >&2; exit 2; }; REPORTS_MODULE="$2"; shift 2 ;;
    *) RAW="$1"; shift ;;
  esac
done
[ -n "$RAW" ] || RAW="$DATA/time-raw"
[ -n "$SPACE" ] || SPACE="$DATA"
if [ "$RENDER_ONLY" = 1 ] && [ "${#CONFLICTS[@]}" -gt 0 ]; then
  echo "--render-only cannot be combined with ${CONFLICTS[*]}: it renders the committed merged file and nothing else" >&2
  exit 2
fi
KEPT_NAME_SHAPE='^time-[0-9a-f]{12}\.json$'
for name in "${KEEP_NAMES[@]+"${KEEP_NAMES[@]}"}"; do
  [[ "$name" =~ $KEPT_NAME_SHAPE ]] || { echo "--keep-merged $name is not a file name of the form time-<12 hex>.json" >&2; exit 2; }
  [ -f "$DATA/$name" ] || { echo "--keep-merged $name does not exist in $DATA" >&2; exit 2; }
done
# the module is last in its reactor, so its class path is the one that remains in the file; it is selected by its
# artifactId, which is its directory name, so that the selector does not depend on where the directory is.
build_classpath() {
  ./mvnw -q -B -f "$REACTOR_POM" -pl ":$(basename "$REPORTS_MODULE")" -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/$REPORTS_MODULE/target/classpath.txt"
  CLASSPATH_ALL="$REPORTS_MODULE/target/classes:$(cat "$REPORTS_MODULE/target/classpath.txt")"
}
render_pages() { # <merged file name>
  local space_name
  space_name=$(basename "$(ls "$SPACE"/space-*.json | head -n 1)")
  "$JAVA_HOME/bin/java" -cp "$CLASSPATH_ALL" org.j4work.collections.reports.cli.timescorecard.TimeScorecardTool render \
    "$DATA/$1" "$SPACE/$space_name" "$EVALUATION" "$DATA" "$1" "$space_name" "$PUBLIC_ROOT" \
    "$(realpath -m --relative-to="$PUBLIC_ROOT" "$SPACE")"
  echo "wrote $EVALUATION/time/ from $DATA/$1 and $SPACE/$space_name"
}
if [ "$RENDER_ONLY" = 1 ]; then
  shopt -s nullglob
  MERGED=()
  for file in "$DATA"/time-*.json; do
    name=$(basename "$file")
    skip=0
    for kept in "${KEEP_NAMES[@]+"${KEEP_NAMES[@]}"}"; do [ "$name" = "$kept" ] && skip=1; done
    [ "$skip" = 1 ] || MERGED+=("$name")
  done
  [ "${#MERGED[@]}" -eq 1 ] || {
    echo "--render-only needs exactly one merged time-*.json in $DATA that is not named with --keep-merged; found ${#MERGED[@]}: ${MERGED[*]:-none}" >&2
    exit 2
  }
  build_classpath
  render_pages "${MERGED[0]}"
  exit 0
fi
[ -d "$RAW" ] || { echo "no raw directory $RAW" >&2; exit 2; }
shopt -s nullglob
FILES=("$RAW"/*.jsonl)
[ "${#FILES[@]}" -gt 0 ] || { echo "no raw segment files in $RAW" >&2; exit 2; }
# the pairs of commits that a person reviewed come from the record of the guard: "--reviewed-diff A..B=file,file" each
REVIEWED_ARGS=()
if [ -n "$REVIEWED_RECORD" ]; then
  mapfile -t REVIEWED_ARGS < <(python3 -I -c '
import json, sys
try:
    pairs = json.load(open(sys.argv[1])).get("reviewedDiffs", [])
except (OSError, ValueError, AttributeError) as error:
    sys.exit("--reviewed-record: cannot read " + sys.argv[1] + " as a guard record: " + str(error))
for diff in pairs:
    print("--reviewed-diff")
    print(diff["from"] + ".." + diff["to"] + "=" + ",".join(diff["files"]))
' "$REVIEWED_RECORD") || exit 2
fi
build_classpath
# the helper is sourced only here: a render on a host without the rest of the tree runs without bin/lib
. bin/lib/supersede.sh
# merge into a temporary directory: the tool writes the merged file and deletes nothing
MERGED_DIR=$(mktemp -d)
NAME=$("$JAVA_HOME/bin/java" -cp "$CLASSPATH_ALL" org.j4work.collections.reports.cli.timescorecard.TimeScorecardTool merge \
  "$RAW" "$MERGED_DIR" "${REVIEWED_ARGS[@]+"${REVIEWED_ARGS[@]}"}")
supersede_install "$SUPERSEDED_TO" "$DATA" time- "$MERGED_DIR/$NAME" "${KEEP_NAMES[@]+"${KEEP_NAMES[@]}"}"
rm -rf "$MERGED_DIR"
echo "merged into $DATA/$NAME"
render_pages "$NAME"
