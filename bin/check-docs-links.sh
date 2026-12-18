#!/usr/bin/env bash
# Checks that every relative markdown link in docs/, in data/ and in the root-level Markdown files (README.md,
# CONTRIBUTING.md) resolves to an existing file.
# Usage: bin/check-docs-links.sh      (run from anywhere; exits 1 after listing every broken link)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
status=0
checked=0
while IFS= read -r file; do
  dir=$(dirname "$file")
  # [text](target) with a target that is not an absolute URL, a mailto: or a bare #anchor
  while IFS= read -r target; do
    path="${target%%#*}"
    [ -z "$path" ] && continue
    checked=$((checked + 1))
    if [ ! -e "$dir/$path" ]; then
      echo "BROKEN: $file -> $target" >&2
      status=1
    fi
  done < <(grep -o '\]([^)]*)' "$file" | sed 's/^](//; s/)$//' | grep -v -E '^(https?:|mailto:|#)' || true)
done < <(find docs data -name '*.md' | sort; git ls-files '*.md' | grep -v /)
echo "checked $checked relative links"
exit $status
