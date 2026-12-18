#!/usr/bin/env bash
# Usage: bin/results-primitive.sh
#
# Converts the committed raw paired data of the primitive suites
# (data/experiments/raw/primitive-{map,set}-paired-raw.json and the header of each run) into the two results
# pages and their transcriptions, then draws the charts:
#   1. docs/measurements/experiments/results-2026-11-primitive-maps.md and results-2026-11-primitive-sets.md
#   2. data/experiments/results-2026-11-primitive-{maps,sets}.json   (the transcription, schema
#      j4work-collections-results-transcription-1; written only when it is absent: an existing one is recorded data,
#      is left byte for byte, and one line says so)
#   3. docs/measurements/experiments/figures/results-2026-11-primitive-*-t*.svg        (via ResultsFigures, as for every results page)
# The pages are rendered from the raw files and the templates in tools/j4work-collections-reports/src/main/resources/results; nothing on
# them is typed. PairedResultsPageTest proves that the committed pages equal this conversion.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
./mvnw -q -B -pl :j4work-collections-reports -am package -DskipTests dependency:build-classpath \
  -Dmdep.outputFile="$(pwd)/tools/j4work-collections-reports/target/classpath.txt"
CLASSPATH_ALL="tools/j4work-collections-reports/target/classes:$(cat tools/j4work-collections-reports/target/classpath.txt)"
for suite in maps sets; do
  "$JAVA_HOME/bin/java" -cp "$CLASSPATH_ALL" org.j4work.collections.reports.cli.results.ResultsTool page \
    "$suite" docs/measurements/experiments data/experiments
done
"$JAVA_HOME/bin/java" -cp "$CLASSPATH_ALL" org.j4work.collections.reports.cli.results.ResultsTool figures docs/measurements/experiments data/experiments
