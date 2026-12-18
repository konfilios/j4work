#!/usr/bin/env bash
# Usage: bin/benchmarks-primitive-set-paired.sh [rounds] [threads,..] [arms,..] [methods,..] [aa]
#   e.g. bin/benchmarks-primitive-set-paired.sh 3 1,4
# Interleaved paired comparison of the primitive sets: jdk, j4work, fastutil, eclipse, jctools, jdkLong,
# j4workLong; see j4work-collections-benchmarks
# PrimitiveSetPairedRun. fastutil and eclipse are not concurrent and run only at one thread.
# Expectation (reported, not a build gate): j4work/jdk at most 1.00 on the contains cells; the other cells are
# informational.
# Arguments (optional): rounds, thread counts, arms, benchmark methods, aa (an A/A control). BENCHMARKS_NO_BUILD=1 reuses
# the last build.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-set "$@"
