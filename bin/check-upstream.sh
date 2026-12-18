#!/usr/bin/env bash
# Checks that the copies under upstream/ are pristine: every row of the table of UPSTREAM.md names a file that exists
# with exactly the sha256 of the row, and no file is under upstream/ without a row. Lists each finding; exits 1 if any.
# One script serves every module that keeps pristine copies below an upstream/ directory and a UPSTREAM.md beside it.
# Usage: bin/check-upstream.sh <module directory>      (run from anywhere; needs no build)
set -euo pipefail
if [ "$#" -ne 1 ] || [ ! -f "$1/UPSTREAM.md" ] || [ ! -d "$1/upstream" ]; then
  echo "usage: check-upstream.sh <module directory holding UPSTREAM.md and upstream/>" >&2
  exit 2
fi
cd "$1"
status=0
rows=0
listed=$(mktemp)
trap 'rm -f "$listed"' EXIT
while IFS='|' read -r _ local_cell _ hash_cell _; do
  file=$(printf '%s' "$local_cell" | tr -d '` ')
  expected=$(printf '%s' "$hash_cell" | tr -d '` ')
  rows=$((rows + 1))
  printf '%s\n' "$file" >> "$listed"
  if [ ! -f "$file" ]; then
    echo "MISSING: $file has a row in UPSTREAM.md but does not exist" >&2
    status=1
    continue
  fi
  actual=$(sha256sum "$file" | cut -d' ' -f1)
  if [ "$actual" != "$expected" ]; then
    echo "CHANGED: $file has sha256 $actual, the row says $expected" >&2
    status=1
  fi
done < <(grep -E '^\| `upstream/' UPSTREAM.md)
while IFS= read -r file; do
  if ! grep -qxF "$file" "$listed"; then
    echo "UNLISTED: $file is under upstream/ without a row in UPSTREAM.md" >&2
    status=1
  fi
done < <(find upstream -type f | sort)
echo "checked $rows copies against UPSTREAM.md"
exit $status
