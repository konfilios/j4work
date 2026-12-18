#!/usr/bin/env bash
# Usage: bin/scorecard-space.sh [--render-only | [--skip-huge] [--only <row-key-regex>] [--superseded-to <directory>]]
#
# Measures the heap footprint (JOL) of every scorecard row at every size class and shape (key kind, and for a map the
# kind of its values), under the default object headers and under compact object headers, both measured, and
# regenerates the folder docs/measurements/scorecard/space from the run file.
# A measurement is three passes: the first on the JVM of JAVA_HOME (default headers), the second on the JVM of
# JAVA_HOME_COMPACT without the flag, the third on that JVM started with -XX:+UseCompactObjectHeaders (a JDK 25 or
# later, which has the option); then the three pass files are merged. The second pass separates what the JDK release
# changed from what the compact headers change. Without JAVA_HOME_COMPACT the script refuses to measure and says so.
# --render-only needs neither.
#   1. collections/verification/j4work-collections-benchmarks/results/scorecard/<timestamp>/ (gitignored raw output of this run:
#      space-pass-current.json, space-pass-compact.json, standard-compact-jdk/space-pass-current.json and the merged
#      space-<id>.json)
#   2. data/scorecard/<run id>.json (the merged file, committed with the page)
#   3. docs/measurements/scorecard/space/ (a README and one folder per collection family,
#      maps/ sets/ lists/, each with a README and one page per question, rendered from that file, nothing typed; the
#      previous folder, pages and charts are replaced)
#   4. data/scorecard/<audit id>.json + docs/measurements/scorecard/narrowing-audit.md (field layouts and narrowing candidates)
#   5. docs/measurements/scorecard/hidden-decisions.md (page template, numbers filled in from those files)
#   6. docs/measurements/scorecard/scorecard-facts.md (rendered from the facts table FactsTest proves)
# Every pass is measured with --built-in-rows: rows that other modules on the class path contribute are left out, so
# the run file holds the rows of the built-in catalogue alone.
# JOL is deterministic: no quiet host is needed, and two runs give identical files. The run id is a hash of the
# measurements. --skip-huge leaves out the 1,048,576-entry class (the page says so); --only limits the rows (a partial
# run must not be published: it would overwrite the page with a subset).
# Recorded data is never deleted: when the new run file or the new audit file has a different name from the committed
# one, the committed file is moved to the directory given with --superseded-to (created if needed; git mv when it is
# tracked; one line per file moved). Without the option the script refuses after the measurement, before it changes
# anything, names the option, and keeps the new run in the results directory of step 1. A new file with the same name as
# the committed one moves nothing. --render-only moves nothing and takes no --superseded-to.
# --render-only skips the build of the benchmarks module and the measurement, and renders steps 3 to 6 from the run file
# and the audit file that are committed in data/scorecard; those files are recorded data and are left as
# they are. It takes no other option; an unknown option exits 2.
# No --add-opens is passed or needed: object fields are read through sun.misc.Unsafe (module jdk.unsupported).
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
usage() { sed -n '2p' "$0" | sed 's/^# //' >&2; exit 2; }
RENDER_ONLY=0
PARTIAL=0
SUPERSEDED_TO=""
ARGS=()
while [ $# -gt 0 ]; do
  case "$1" in
    --render-only) RENDER_ONLY=1; shift ;;
    --skip-huge) ARGS+=("$1"); shift ;;
    --only)
      [ $# -ge 2 ] || usage
      echo "--only produces a partial run; it is written to results/ only and the page is not regenerated" >&2
      PARTIAL=1
      ARGS+=("$1" "$2")
      shift 2 ;;
    --superseded-to)
      [ $# -ge 2 ] || usage
      SUPERSEDED_TO="$2"
      shift 2 ;;
    *) usage ;;
  esac
done
. bin/lib/supersede.sh
if [ "$RENDER_ONLY" = 1 ] && { [ "${#ARGS[@]}" -gt 0 ] || [ -n "$SUPERSEDED_TO" ]; }; then
  usage
fi
# the page generators read the recorded files and measure nothing: they run from the class path of the reports module
./mvnw -q -B -pl :j4work-collections-reports -am package -DskipTests dependency:build-classpath \
  -Dmdep.outputFile="$(pwd)/tools/j4work-collections-reports/target/classpath.txt"
RENDER_CP="tools/j4work-collections-reports/target/classes:$(cat tools/j4work-collections-reports/target/classpath.txt)"
if [ "$RENDER_ONLY" = 1 ]; then
  RUN_ID=$(basename "$(ls data/scorecard/space-*.json)" .json)
  AUDIT_ID=$(basename "$(ls data/scorecard/narrowing-*.json)" .json)
  echo "rendering from the committed $RUN_ID and $AUDIT_ID"
else
  if [ -z "${JAVA_HOME_COMPACT:-}" ] || [ ! -x "$JAVA_HOME_COMPACT/bin/java" ]; then
    echo "scorecard-space: a measurement needs JAVA_HOME_COMPACT, the home of a JDK 25 or later (it is started with" >&2
    echo "-XX:+UseCompactObjectHeaders for the compact passes); got '${JAVA_HOME_COMPACT:-}'. --render-only needs none." >&2
    exit 2
  fi
  # the module is last in its reactor, so its classpath is the one that remains in the file.
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
  MEASURE_CP="collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)"
  OUT="collections/verification/j4work-collections-benchmarks/results/scorecard/$(date -u +%Y%m%dT%H%M%SZ)"
  "$JAVA_HOME/bin/java" -Xmx12g -XX:+UseParallelGC -cp "$MEASURE_CP" \
    org.j4work.collections.benchmarks.cli.spacescorecard.SpaceScorecardTool measure "$OUT" --built-in-rows ${ARGS[@]+"${ARGS[@]}"}
  "$JAVA_HOME_COMPACT/bin/java" -Xmx12g -XX:+UseParallelGC -cp "$MEASURE_CP" \
    org.j4work.collections.benchmarks.cli.spacescorecard.SpaceScorecardTool measure "$OUT/standard-compact-jdk" --built-in-rows ${ARGS[@]+"${ARGS[@]}"}
  "$JAVA_HOME_COMPACT/bin/java" -Xmx12g -XX:+UseParallelGC -XX:+UseCompactObjectHeaders -cp "$MEASURE_CP" \
    org.j4work.collections.benchmarks.cli.spacescorecard.SpaceScorecardTool measure "$OUT" --built-in-rows ${ARGS[@]+"${ARGS[@]}"}
  MERGED=$("$JAVA_HOME/bin/java" -cp "$MEASURE_CP" org.j4work.collections.benchmarks.cli.spacescorecard.SpaceScorecardTool \
    merge "$OUT/space-pass-current.json" "$OUT/standard-compact-jdk/space-pass-current.json" \
    "$OUT/space-pass-compact.json" "$OUT" | tail -1)
  RUN_ID=$(echo "$MERGED" | awk '{print $2}')
  echo "run $RUN_ID in $OUT"
  if [ "$PARTIAL" = 1 ]; then
    exit 0
  fi
  mkdir -p data/scorecard
  # The narrowing audit is deterministic and independent of the scorecard run: one committed file at a time.
  AUDIT_TMP="$OUT/narrowing-audit.json"
  AUDIT_ID=$("$JAVA_HOME/bin/java" -cp "$MEASURE_CP" org.j4work.collections.benchmarks.cli.spacescorecard.SpaceScorecardTool narrowing-audit \
    "$AUDIT_TMP" | grep -v '^#\|^WARNING' | tail -1 | awk '{print $2}')
  # both files are checked before either is moved, so that a refusal changes nothing
  cp "$AUDIT_TMP" "$OUT/$AUDIT_ID.json"
  supersede_check "$SUPERSEDED_TO" data/scorecard space- "$OUT/$RUN_ID.json"
  supersede_check "$SUPERSEDED_TO" data/scorecard narrowing- "$OUT/$AUDIT_ID.json"
  supersede_install "$SUPERSEDED_TO" data/scorecard space- "$OUT/$RUN_ID.json"
  supersede_install "$SUPERSEDED_TO" data/scorecard narrowing- "$OUT/$AUDIT_ID.json"
fi
"$JAVA_HOME/bin/java" -cp "$RENDER_CP" org.j4work.collections.reports.cli.spacescorecard.SpaceScorecardTool pages \
  "data/scorecard/$RUN_ID.json" docs/measurements/scorecard "$RUN_ID.json"
echo "wrote docs/measurements/scorecard/space/ from data/scorecard/$RUN_ID.json"
"$JAVA_HOME/bin/java" -cp "$RENDER_CP" org.j4work.collections.reports.cli.spacescorecard.SpaceScorecardTool narrowing-audit-page \
  "data/scorecard/$AUDIT_ID.json" docs/measurements/scorecard/narrowing-audit.md "$AUDIT_ID.json"
echo "wrote docs/measurements/scorecard/narrowing-audit.md from data/scorecard/$AUDIT_ID.json"
"$JAVA_HOME/bin/java" -cp "$RENDER_CP" org.j4work.collections.reports.cli.spacescorecard.SpaceScorecardTool hidden-decisions-page \
  "data/scorecard/$RUN_ID.json" "data/scorecard/$AUDIT_ID.json" docs/measurements/scorecard/hidden-decisions.md
echo "wrote docs/measurements/scorecard/hidden-decisions.md (numbers filled in from the run file)"
"$JAVA_HOME/bin/java" -cp "$RENDER_CP" org.j4work.collections.reports.cli.spacescorecard.SpaceScorecardTool facts-page \
  docs/measurements/scorecard/scorecard-facts.md
echo "wrote docs/measurements/scorecard/scorecard-facts.md (rendered from the facts table that FactsTest proves)"
