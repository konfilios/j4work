#!/usr/bin/env bash
# Usage: bin/cost-counts.sh
#
# Counts what the readable form of the map costs, in classes, methods and code lines, per scope (the JDK class of the
# reference module, the packages of the chm module, the modules of the adapters), and writes
# data/cost/cost-counts.json and the page docs/design/readable-form-counts.md:
#   1. builds the modules whose compiled classes are counted (the chm, chm-eclipse, chm-fastutil, primitive and function
#      modules and the reference module), without their tests;
#   2. runs the counting tool on the compiled classes (target/classes of each module) and on their sources.
# The rules of the count are in the Javadoc of CostCountTool and of SourceLineCounter. CostCountsTest proves that the
# committed file equals a fresh count.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."
./mvnw -q -B -pl :j4work-collections-reports,:j4work-collections,:j4work-collections-eclipse,:j4work-collections-fastutil,:j4work-collections-chm-reference -am package -DskipTests
"$JAVA_HOME/bin/java" -cp tools/j4work-collections-reports/target/classes \
  org.j4work.collections.reports.cli.cost.CostCountTool "$(pwd)" data/cost/cost-counts.json docs/design/readable-form-counts.md
