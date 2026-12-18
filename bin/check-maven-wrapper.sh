#!/usr/bin/env bash
# Checks that the build runs through the Maven wrapper and that the wrapper is intact.
# Usage: bin/check-maven-wrapper.sh      (run from anywhere; exits 1 after listing every finding)
# A finding is (a) a line of a tracked shell script or Dockerfile that is not a comment and invokes `mvn` as a command:
# the word mvn followed by white space (or ending the line), not preceded by a letter, digit, underscore, dot, hyphen or
# slash, so `./mvnw`, `$ROOT/mvnw` and `./mvn-x` are not findings and a command inside a quoted string is; (b) a missing
# or non-executable mvnw; (c) a .mvn/wrapper/maven-wrapper.properties without distributionUrl or distributionSha256Sum.
# Prints each finding as file:line: text, or a message for (b) and (c), and as its last line
# "check-maven-wrapper: <n> finding(s) in <m> files", where m is the number of files read.
set -uo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

BARE_MVN='(^|[^A-Za-z0-9_./-])mvn([[:space:]]|$)'
PROPERTIES=.mvn/wrapper/maven-wrapper.properties
findings=0
files=0

while IFS= read -r -d '' file; do
  [ -f "$file" ] || continue
  files=$((files + 1))
  while IFS= read -r hit; do
    echo "$file:$hit"
    findings=$((findings + 1))
  done < <(grep -nE "$BARE_MVN" "$file" | grep -vE '^[0-9]+:[[:space:]]*#')
done < <(git ls-files -z -- '*.sh' '*Dockerfile*')

if [ ! -x mvnw ]; then
  echo "mvnw is missing or not executable"
  findings=$((findings + 1))
fi
for key in distributionUrl distributionSha256Sum; do
  if ! grep -qE "^$key=.+" "$PROPERTIES" 2>/dev/null; then
    echo "$PROPERTIES has no $key"
    findings=$((findings + 1))
  fi
done

echo "check-maven-wrapper: $findings finding(s) in $files files"
[ "$findings" -eq 0 ]
