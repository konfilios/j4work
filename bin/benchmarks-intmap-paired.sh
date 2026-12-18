#!/usr/bin/env bash
# Usage: bin/benchmarks-intmap-paired.sh [rounds] [threads,..] [arms,..] [methods,..] [aa]
#   e.g. bin/benchmarks-intmap-paired.sh 3 1,4
# Interleaved paired comparison of the int-keyed map arms (primitive, primitiveLong, jdk, jdkLong, fastutil, jctools): see
# j4work-collections-benchmarks IntMapPairedRun. fastutil is not concurrent and runs only at one thread. No gate; the ratios are the
# numbers the node-boundary decision needs. BENCHMARKS_NO_BUILD=1 reuses the last build.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
if [ -z "${BENCHMARKS_NO_BUILD:-}" ]; then
  ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests dependency:build-classpath \
    -Dmdep.outputFile="$(pwd)/collections/verification/j4work-collections-benchmarks/target/classpath.txt"
fi
"$JAVA_HOME/bin/java" -cp "collections/verification/j4work-collections-benchmarks/target/classes:$(cat collections/verification/j4work-collections-benchmarks/target/classpath.txt)" \
  org.j4work.collections.benchmarks.cli.paired.PairedTool intmap "$@"
