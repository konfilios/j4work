#!/usr/bin/env bash
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# the benchmarks module is last in the reactor, so its classpath is the one that remains in the file.
# BENCHMARKS_NO_BUILD=1 reuses the last build, so the build's own CPU use does not inflate the load average
# that the report prints (and the parity expectation depends on).
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" org.j4work.collections.benchmarks.cli.paired.PairedTool parity-chm "$@"

