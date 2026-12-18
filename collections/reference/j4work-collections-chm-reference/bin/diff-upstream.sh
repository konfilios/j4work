#!/usr/bin/env bash
# Prints `diff -u` of the extracted ConcurrentHashMap against the pristine upstream copy, ignoring
# package and import lines. Every hunk must carry a J4WORK-LOCAL-MODIFICATION marker; exits non-zero otherwise.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

ours=src/main/java/org/j4work/collections/reference/chm/ConcurrentHashMap.java
upstream=upstream/ConcurrentHashMap.java
strip() { grep -vE '^(package|import) ' "$1"; }

diff=$(diff -u --label upstream/ConcurrentHashMap.java --label "$ours" <(strip "$upstream") <(strip "$ours") || true)
printf '%s\n' "$diff"

printf '%s\n' "$diff" | awk '
  function close_hunk() {
    if (inhunk) { hunks++; if (!marked) { unmarked++; print "UNMARKED HUNK at " header > "/dev/stderr" } }
  }
  /^@@/ { close_hunk(); inhunk = 1; marked = 0; header = $0; next }
  inhunk && /^\+/ && /J4WORK-LOCAL-MODIFICATION/ { marked = 1 }
  END {
    close_hunk()
    printf "hunks: %d, without a J4WORK-LOCAL-MODIFICATION marker: %d\n", hunks, unmarked
    exit (unmarked > 0)
  }'
