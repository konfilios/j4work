#!/usr/bin/env bash
# Usage: bin/readme.sh
#
# Renders README.md from its template tools/j4work-collections-reports/src/main/resources/readme/README.md.template
# and the recorded data files, and the bar charts of its "At a glance" section, from the data and nothing else:
#   1. README.md                          (every figure of the text is read from the data: no number is typed in the template)
#   2. docs/readme/figures/readme-*.svg   (one chart per question, j4work highlighted, drawn by the chart code of the reports)
# It measures nothing: the data files are data/scorecard/space-*.json and time-*.json, which are recorded data and are
# never changed here.
# The render is deterministic, so a second run leaves a clean `git status`, and ReadmePageTest fails when a committed file
# is not what this script writes.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# the renderer reads the data files and measures nothing: it runs from the class path of the reports module
./mvnw -q -B -pl :j4work-collections-reports -am package -DskipTests dependency:build-classpath \
  -Dmdep.outputFile="$(pwd)/tools/j4work-collections-reports/target/classpath.txt"
RENDER_CP="tools/j4work-collections-reports/target/classes:$(cat tools/j4work-collections-reports/target/classpath.txt)"
"$JAVA_HOME/bin/java" -cp "$RENDER_CP" org.j4work.collections.reports.cli.readme.ReadmeTool render "$(pwd)"
