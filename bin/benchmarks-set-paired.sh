#!/usr/bin/env bash
# Usage: bin/benchmarks-set-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-set-paired.sh 3 1,4
# Interleaved paired comparison of the concurrent set arms (set = ObjectConcurrentHashSet, jdk = the JDK's newKeySet(),
# keyset = j4work's newKeySet()): see j4work-collections-benchmarks SetPairedRun. Gate on set/jdk: contains <= 1.00, others <= 1.05.
# Arguments (optional): rounds, thread counts, arms, benchmark methods. BENCHMARKS_NO_BUILD=1 reuses the last build.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool set "$@"
