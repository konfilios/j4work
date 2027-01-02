#!/usr/bin/env bash
# Usage: bin/benchmarks-fastutil-sorted-adapter-paired.sh [rounds] [threads,..] [arms,..] [methods,..]    e.g. bin/benchmarks-fastutil-sorted-adapter-paired.sh 3 1,4
# Interleaved paired comparison of the cost of the fastutil sorted adapters: the arms j4work (the long-to-long skip list
# map and the long skip list set), fastutilSortedAdapter (FastutilLong2LongConcurrentSkipListMap and
# FastutilLongConcurrentSkipListSet, the same structures behind fastutil's sorted interfaces) and fastutilSynchronized
# (fastutil's own Long2LongRBTreeMap and LongRBTreeSet behind its synchronize wrappers), in the loops of
# FastutilSortedAdapterBenchmark: see j4work-collections-benchmarks FastutilSortedAdapterPairedRun. Expectation
# (reported, not a build gate): fastutilSortedAdapter/j4work at most 1.05 on every operation, at one thread and at four.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool fastutil-sorted-adapter "$@"
