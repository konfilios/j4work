#!/usr/bin/env bash
# Usage: bin/jar-commit.sh <jar>
#
# Prints the commit label the jar was built from: the J4work-Commit entry of its manifest, or the Javakit-Commit entry of
# a jar built before the rename (12-character sha, with the suffix -dirty when the tree it was built from differed in
# the code a benchmark measures; see bin/stamp-jar-commit.sh).
# Exits 2 with a message when the entry is missing, which means the jar was built before the entry existed: build it again.
set -euo pipefail
JAR="${1:?usage: jar-commit.sh <jar>}"
[ -f "$JAR" ] || { echo "no jar $JAR" >&2; exit 1; }
# The manifest is read with the JDK's own jar tool, the one that wrote it, so the script needs nothing but a JDK.
JAR="$(cd "$(dirname "$JAR")" && pwd)/$(basename "$JAR")"
UNPACKED="$(mktemp -d)"
trap 'rm -rf "$UNPACKED"' EXIT
(cd "$UNPACKED" && "${JAVA_HOME:+$JAVA_HOME/bin/}jar" --extract --file "$JAR" META-INF/MANIFEST.MF)
# The entry is J4work-Commit since the rename of the project; jars built before it carry the same value as Javakit-Commit
# (never rename that name: it is the manifest of already built jars), so the new name is read first and the old second.
LABEL="$(tr -d '\r' < "$UNPACKED/META-INF/MANIFEST.MF" | sed -n 's/^J4work-Commit: *//p' | head -n 1)"
if [ -z "$LABEL" ]; then
  LABEL="$(tr -d '\r' < "$UNPACKED/META-INF/MANIFEST.MF" | sed -n 's/^Javakit-Commit: *//p' | head -n 1)"
fi
if [ -z "$LABEL" ]; then
  echo "$JAR has no J4work-Commit entry in its manifest: it was built before the entry existed; build it again with" \
    "./mvnw -pl :j4work-collections-benchmarks -am package, so that the raw files name the commit of the jar and not of the repository" >&2
  exit 2
fi
printf '%s\n' "$LABEL"
