#!/usr/bin/env bash
# Shared shell code of the scripts that name a build artifact; source it, do not run it.
#
# The project version is written once, in the root pom.xml, and a script that needs a jar name reads it from there
# instead of spelling it.
#
#   project_version <repository root>
#       Prints the <version> of the project itself (the first <version> outside the <parent> element) in the root
#       pom.xml of the working tree at that path. Returns 1 with a message on standard error when the pom is missing or
#       holds no project version. Needs neither Maven nor Java.

project_version() {
  local root="$1" version
  [ -f "$root/pom.xml" ] || { echo "project_version: no pom.xml in $root" >&2; return 1; }
  version="$(awk '
    /<parent>/ { in_parent = 1 }
    /<\/parent>/ { in_parent = 0; next }
    !in_parent && /<version>/ { sub(/.*<version>/, ""); sub(/<\/version>.*/, ""); print; exit }' "$root/pom.xml")"
  [ -n "$version" ] || { echo "project_version: no project version in $root/pom.xml" >&2; return 1; }
  printf '%s\n' "$version"
}
