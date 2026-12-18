#!/usr/bin/env bash
# Usage: bin/results-figures.sh
#
# Regenerates, from the committed transcriptions data/experiments/<page-stem>.json, the charts of the experiment
# reports under docs/measurements/experiments/figures/ and the image references directly above the tables of those
# pages.
# ResultsPageTest proves that the transcriptions equal
# the page tables and that the committed charts equal their regeneration.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# the reports module is last in its reactor, so its classpath is the one that remains in the file.
./mvnw -q -B -pl :j4work-collections-reports -am package -DskipTests dependency:build-classpath \
  -Dmdep.outputFile="$(pwd)/tools/j4work-collections-reports/target/classpath.txt"
"$JAVA_HOME/bin/java" -cp "tools/j4work-collections-reports/target/classes:$(cat tools/j4work-collections-reports/target/classpath.txt)" \
  org.j4work.collections.reports.cli.results.ResultsTool figures docs/measurements/experiments data/experiments
