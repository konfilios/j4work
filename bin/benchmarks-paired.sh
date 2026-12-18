#!/usr/bin/env bash
# Usage: bin/benchmarks-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-paired.sh 3 1,4
# Interleaved paired comparison of the ConcurrentHashMap arms (j4work, jdk, extracted) for a host that is
# never quiet: see j4work-collections-benchmarks ChmPairedRun.
# Arguments (optional): rounds, thread counts, arms, benchmark methods, e.g. `bin/benchmarks-paired.sh 3 1,4`.
# BENCHMARKS_NO_BUILD=1 reuses the last build, so the build's own CPU use does not disturb the run.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool chm "$@"
