#!/usr/bin/env bash
# Usage: bin/benchmarks-stored-instance-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-stored-instance-paired.sh 3 1,4
# Interleaved paired comparison of the stored-instance operations of the generic set (stored = findElement,
# addElementOrGet and removeElementAndGet of ObjectConcurrentHashSet, set = the same set through its boolean operations,
# jdk = a ConcurrentHashMap used as a pool): see j4work-collections-benchmarks StoredInstancePairedRun. Expectation
# (reported, not a build gate): stored/set at most 1.05 on every operation, at one thread and at four.
# Arguments (optional): rounds, thread counts, arms, benchmark methods. BENCHMARKS_NO_BUILD=1 reuses the last build.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool stored-instance "$@"
