#!/usr/bin/env bash
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
./mvnw -q -B verify
for m in function/j4work-function collections/core/j4work-collections collections/verification/j4work-collections-concurrency-tests; do echo "surefire reports: $(pwd)/$m/target/surefire-reports"; done
