#!/usr/bin/env bash
# Tests bin/lib/supersede.sh, the helper of the superseded-run rule, in a throwaway git repository; no JVM is needed.
# Cases: a previous run file of a different name is moved with --superseded-to and the new one stays; without the
# directory the helper refuses and nothing changes; a same-named file is left alone; an untracked previous file is moved
# with mv; the target directory is created; a name on the keep list stays in place, another one is moved, and the
# kept name alone never makes the helper refuse.
# Usage: bin/check-supersede.sh      (run from anywhere; prints one ok line per case; exits 1 on a failed case)
# no -e: a failed condition is a verdict of its case, not the end of the script
set -uo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/supersede.sh
. "$HERE/lib/supersede.sh"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
failures=0
cases=0

# ok <name> <condition result: 0 holds>
verdict() {
  cases=$((cases + 1))
  if [ "$2" = 0 ]; then
    echo "ok: $1"
  else
    echo "check-supersede:0: case failed: $1" >&2
    failures=$((failures + 1))
  fi
}

# fresh <name>: a repository with the tracked file data/space-old.json and a new run file new/space-new.json
fresh() {
  CASE="$WORK/$1"
  mkdir -p "$CASE/data" "$CASE/new"
  git -C "$CASE" init -q
  git -C "$CASE" config user.email check@localhost
  git -C "$CASE" config user.name check
  echo old > "$CASE/data/space-old.json"
  echo new > "$CASE/new/space-new.json"
  git -C "$CASE" add data/space-old.json
  git -C "$CASE" commit -q -m old
}

fresh moved
supersede_install "$CASE/gone/deeper" "$CASE/data" space- "$CASE/new/space-new.json" > "$CASE/out.txt" || exit 1
[ -f "$CASE/gone/deeper/space-old.json" ] && [ ! -e "$CASE/data/space-old.json" ] && [ -f "$CASE/data/space-new.json" ]
verdict "a different-named previous file is moved, the new one stays, the target directory is created" $?
git -C "$CASE" status --porcelain | grep -q '^R  data/space-old.json -> gone/deeper/space-old.json'
verdict "a tracked previous file is moved with git mv" $?
[ "$(grep -c '^superseded: ' "$CASE/out.txt")" = 1 ]
verdict "one line is printed per file moved" $?

fresh refused
status=0
supersede_install "" "$CASE/data" space- "$CASE/new/space-new.json" 2> "$CASE/err.txt" || status=$?
[ "$status" = 1 ] && [ -f "$CASE/data/space-old.json" ] && [ ! -e "$CASE/data/space-new.json" ] \
  && [ -z "$(git -C "$CASE" status --porcelain -- data)" ] && grep -q -- '--superseded-to' "$CASE/err.txt"
verdict "without the directory the helper refuses, names the option and changes nothing" $?

fresh same
echo old > "$CASE/new/space-old.json"
supersede_install "" "$CASE/data" space- "$CASE/new/space-old.json" > "$CASE/out.txt" || exit 1
[ -f "$CASE/data/space-old.json" ] && [ ! -s "$CASE/out.txt" ] && [ -z "$(git -C "$CASE" status --porcelain -- data)" ]
verdict "a same-named file is left alone and nothing is asked" $?

fresh untracked
echo loose > "$CASE/data/space-loose.json"
git -C "$CASE" rm -q -f data/space-old.json
supersede_install "$CASE/gone" "$CASE/data" space- "$CASE/new/space-new.json" > "$CASE/out.txt" || exit 1
[ -f "$CASE/gone/space-loose.json" ] && [ ! -e "$CASE/data/space-loose.json" ] && [ -f "$CASE/data/space-new.json" ]
verdict "an untracked previous file is moved with mv" $?

fresh other
echo audit > "$CASE/data/narrowing-1.json"
supersede_install "$CASE/gone" "$CASE/data" space- "$CASE/new/space-new.json" > "$CASE/out.txt" || exit 1
[ -f "$CASE/data/narrowing-1.json" ]
verdict "a file of another family is not touched" $?

fresh kept
echo frozen > "$CASE/data/space-frozen.json"
git -C "$CASE" add data/space-frozen.json
git -C "$CASE" commit -q -m frozen
supersede_install "$CASE/gone" "$CASE/data" space- "$CASE/new/space-new.json" space-frozen.json > "$CASE/out.txt" || exit 1
[ "$(cat "$CASE/data/space-frozen.json")" = frozen ] && [ ! -e "$CASE/gone/space-frozen.json" ] \
  && [ -f "$CASE/gone/space-old.json" ] && [ ! -e "$CASE/data/space-old.json" ] && [ -f "$CASE/data/space-new.json" ] \
  && [ -z "$(git -C "$CASE" status --porcelain -- data/space-frozen.json)" ]
verdict "a name on the keep list stays in place and another previous file is moved" $?

fresh keptonly
git -C "$CASE" rm -q -f data/space-old.json
mkdir -p "$CASE/data"
echo frozen > "$CASE/data/space-frozen.json"
status=0
supersede_install "" "$CASE/data" space- "$CASE/new/space-new.json" space-frozen.json > "$CASE/out.txt" || status=$?
[ "$status" = 0 ] && [ -f "$CASE/data/space-frozen.json" ] && [ -f "$CASE/data/space-new.json" ]
verdict "a kept file alone does not need --superseded-to" $?

if [ "$failures" -gt 0 ]; then
  echo "check-supersede: $failures of $cases cases failed" >&2
  exit 1
fi
echo "check-supersede: $cases cases, 0 failures"
