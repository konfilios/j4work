#!/usr/bin/env bash
# Usage: bin/perfnorm-local.sh [--benchmark ChmBenchmark.getMiss] [--arms extracted,j4work] [--runs 2] [--build]
#
# The host-load-independent screen for an edit of a hot path: hardware events PER OPERATION from JMH's perfnorm profiler.
# Instructions per operation, cache misses and TLB misses do not depend on how busy the machine is (cycles and ns do),
# so this works on a shared workstation where the paired suites cannot be assessed. Screen an edit of get() here first; a change
# that does not move instructions/op will not move the tight-loop ratio, and the quiet-host run judges the rest.
#
# Needs Linux perf and kernel.perf_event_paranoid <= 1 (check: cat /proc/sys/kernel/perf_event_paranoid). Run on the
# machine that built the jar; nothing is shipped anywhere. Prints one table row per (arm, run).
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# shellcheck source=lib/project-version.sh
source "$REPO/bin/lib/project-version.sh"
JAR="$REPO/collections/verification/j4work-collections-benchmarks/target/j4work-collections-benchmarks-$(project_version "$REPO")-benchmarks.jar"
BENCHMARK=ChmBenchmark.getMiss
ARMS=extracted,j4work
RUNS=2
BUILD=0
while [ $# -gt 0 ]; do
  case "$1" in
    --benchmark) BENCHMARK="$2"; shift 2 ;;
    --arms) ARMS="$2"; shift 2 ;;
    --runs) RUNS="$2"; shift 2 ;;
    --build) BUILD=1; shift ;;
    *) sed -n '2,3p' "$0" | sed 's/^# //'; exit 2 ;;
  esac
done
command -v perf >/dev/null || { echo "perf is not installed" >&2; exit 1; }
if [ "$(cat /proc/sys/kernel/perf_event_paranoid)" -gt 1 ]; then
  echo "kernel.perf_event_paranoid is above 1: user-space counters are not readable" >&2
  exit 1
fi
if [ "$BUILD" = 1 ] || [ ! -f "$JAR" ]; then
  (cd "$REPO" && ./mvnw -q -B -pl :j4work-collections-benchmarks -am package -DskipTests)
fi
printf '%-10s %-5s %12s %10s %10s %10s %10s\n' arm run instr/op L1miss/op LLCmiss/op dTLBmiss/op ns/op
for arm in ${ARMS//,/ }; do
  for run in $(seq 1 "$RUNS"); do
    out="$("$JAVA_HOME/bin/java" -cp "$JAR" org.openjdk.jmh.Main "$BENCHMARK" -p impl="$arm" -wi 3 -i 5 -w 1 -r 1 -f 1 \
      -prof "perfnorm:event=instructions,L1-dcache-load-misses,LLC-load-misses,dTLB-load-misses" 2>&1)"
    pick() { printf '%s\n' "$out" | awk -v key="$1" '$1 ~ key {print $(NF-1); exit}'; }
    printf '%-10s %-5s %12s %10s %10s %10s %10s\n' "$arm" "$run" "$(pick ':instructions$')" \
      "$(pick ':L1-dcache-load-misses$')" "$(pick ':LLC-load-misses$')" "$(pick ':dTLB-load-misses$')" \
      "$(printf '%s\n' "$out" | awk -v b="$BENCHMARK" '$1 == b {print $(NF-3); exit}')"
  done
done
