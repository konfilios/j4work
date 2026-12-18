#!/usr/bin/env bash
# Usage: bin/benchmarks-fastutil-adapter-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-fastutil-adapter-paired.sh 3 1,4
# Interleaved paired comparison of the cost of the fastutil adapter layer: the arms j4work (IntIntConcurrentHashMap),
# fastutilAdapter (FastutilInt2IntConcurrentHashMap, the same map behind fastutil's Int2IntMap) and fastutilSynchronized
# (fastutil's own Int2IntOpenHashMap behind Int2IntMaps.synchronize), in the loops of PrimitiveMapBenchmark: see
# j4work-collections-benchmarks FastutilAdapterPairedRun. Expectation (reported, not a build gate): fastutilAdapter/j4work
# at most 1.05 on every operation, at one thread and at four. The arm fastutilAdapterDirect (the adapter held by its
# concrete class) prints a row only when named.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool fastutil-adapter "$@"
