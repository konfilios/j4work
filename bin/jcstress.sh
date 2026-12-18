#!/usr/bin/env bash
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."

# shellcheck source=lib/project-version.sh
source "$(dirname "${BASH_SOURCE[0]}")/lib/project-version.sh"
version="$(project_version "$(pwd)")"

./mvnw -q -B -pl :j4work-collections-concurrency-tests -am package -DskipTests
# jcstress writes its binary result file (jcstress-results-<time>.bin.gz) into the working directory and has no
# option to place it, so it runs from the module's target directory: every file of a run lands below target/.
# jcstress exits non-zero when any test observes a FORBIDDEN outcome; report the results path either way.
output="$(pwd)/collections/verification/j4work-collections-concurrency-tests/target"
status=0
(
  cd "$output"
  "$JAVA_HOME/bin/java" -jar j4work-collections-concurrency-tests-"$version"-jcstress.jar \
    -r jcstress-results -m quick
) || status=$?
echo "jcstress results: $output/jcstress-results, binary result file beside it (jcstress exit status $status)"
exit "$status"
