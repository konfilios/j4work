#!/usr/bin/env bash
# Usage: bin/benchmarks-eclipse-adapter-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-eclipse-adapter-paired.sh 3 1,4
# Interleaved paired comparison of the cost of the Eclipse adapter layer: the arms j4work (IntIntConcurrentHashMap),
# adapter (EclipseIntIntConcurrentHashMap, the same map behind Eclipse's MutableIntIntMap) and eclipseSynchronized
# (Eclipse's own IntIntHashMap, synchronized), in the loops of PrimitiveMapBenchmark: see j4work-collections-benchmarks
# EclipseAdapterPairedRun. Expectation (reported, not a build gate): adapter/j4work at most 1.05 on every operation, at
# one thread and at four. The arm adapterDirect (the adapter held by its concrete class) prints a row only when named.
# Arguments (optional): rounds, thread counts, arms, benchmark methods. BENCHMARKS_NO_BUILD=1 reuses the last build.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool eclipse-adapter "$@"
