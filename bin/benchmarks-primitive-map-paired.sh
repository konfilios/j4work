#!/usr/bin/env bash
# Usage: bin/benchmarks-primitive-map-paired.sh [rounds] [threads,..] [arms,..] [methods,..] [aa]
#   e.g. bin/benchmarks-primitive-map-paired.sh 3 1,4
# Interleaved paired comparison of the primitive maps: jdk, j4work, fastutil, eclipse, jdkLong, j4workLong,
# jctoolsLong; see j4work-collections-benchmarks
# PrimitiveMapPairedRun. fastutil and eclipse are not concurrent and run only at one thread.
# Expectation (reported, not a build gate): j4work/jdk and j4workLong/jdkLong at most 1.00 on every lookup cell
# and on addAndGet; the other cells are informational. The cells are getHit, getHitDependent, getMiss, getMissDependent,
# putOverwrite, putNew, addAndGet and the steady-state cells on present keys removeThenPut, replace, replaceIfEqual,
# compute and merge; an arm whose library has no such operation (eclipse: replace, replaceIfEqual, merge; fastutil:
# compute; jctoolsLong: replaceIfEqual) does not run that cell and the run says so.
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
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-map "$@"
