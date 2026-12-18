#!/usr/bin/env bash
# Usage: bin/golden-pages.sh
#
# Rewrites the golden pages that ScorecardMarkdownTest and TimeScorecardMarkdownTest compare byte for byte, from their
# committed fixtures, with the two writers SpaceFixtureGolden and TimeFixtureGolden of the reports module:
#   1. tools/j4work-collections-reports/src/test/resources/scorecard/site
#   2. tools/j4work-collections-reports/src/test/resources/time-fixture-golden
# It measures nothing and reads no recorded data file of the repository. Run it after the fixture or a page template
# changed; `git status` then shows what the writers changed, and the two tests pass again.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
ROOT="$(pwd)"
MODULE="$ROOT/tools/j4work-collections-reports"
# the test classes of the module hold the writers, so they are compiled too
./mvnw -q -B -pl :j4work-collections-reports -am package -DskipTests dependency:build-classpath \
  -Dmdep.outputFile="$MODULE/target/classpath.txt"
cd "$MODULE"
for writer in scorecard.space.SpaceFixtureGolden scorecard.time.TimeFixtureGolden; do
  "$JAVA_HOME/bin/java" -Dj4work.repo.root="$ROOT" \
    -cp "target/test-classes:target/classes:$(cat target/classpath.txt)" \
    "org.j4work.collections.reports.$writer"
done
