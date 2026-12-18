#!/usr/bin/env bash
# Checks that every line of every tracked markdown file is at most 120 characters (Unicode code points).
# Exempt: table rows (optional spaces then '|'), the contents of fenced code blocks (the fence lines themselves count),
# heading lines ('#'), and a line whose only over-length cause is ONE unbreakable token (an inline code span, a
# Markdown link [text](target), an autolink <...> or a bare URL): the line is exempt when removing that one token
# leaves at most 120 characters. Two tokens that each fit on their own are not exempt. HTML comments are not exempt.
# Also left out: a file below a directory named exactly 'upstream' (at any depth, also at the top level). Such a file is
# a pristine copy of someone else's text, kept byte for byte, so it is excluded by path and not reformatted; a directory
# or file that merely contains the word (upstreams/, upstream-notes.md) is checked. The count line counts the files
# checked, which do not include the left-out copies.
# Example, exempt: a 100-character sentence followed by one 40-character `code span`.
# Example, not exempt: the same sentence followed by two 20-character code spans that together overflow.
# Usage: bin/check-docs-lines.sh      (run from anywhere; lists every violation as path:line: N chars; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
git ls-files -z -- '*.md' | python3 -c '
import re, sys
LIMIT = 120
TOKEN = re.compile(r"`[^`]+`|\[[^\]]*\]\([^)]*\)|<[^>\s]+>|\(https?://[^)]*\)|https?://\S+")
FENCE = re.compile(r"^\s*(```|~~~)")
violations = 0
files = 0
for name in sys.stdin.buffer.read().decode("utf-8").split("\0"):
    if not name:
        continue
    if name.startswith("upstream/") or "/upstream/" in name:
        continue
    files += 1
    in_fence = False
    fence_marker = ""
    with open(name, encoding="utf-8") as handle:
        for number, raw in enumerate(handle, 1):
            line = raw.rstrip("\r\n")
            fence = FENCE.match(line)
            if fence:
                marker = fence.group(1)
                if not in_fence:
                    in_fence, fence_marker = True, marker
                elif marker == fence_marker:
                    in_fence = False
            elif in_fence:
                continue
            if len(line) <= LIMIT:
                continue
            if line.startswith("#") or line.lstrip().startswith("|"):
                continue
            if any(len(line) - len(m.group(0)) <= LIMIT for m in TOKEN.finditer(line)):
                continue
            print("%s:%d: %d chars" % (name, number, len(line)), file=sys.stderr)
            violations += 1
print("checked %d markdown files, %d over-length lines" % (files, violations))
sys.exit(1 if violations else 0)
'
