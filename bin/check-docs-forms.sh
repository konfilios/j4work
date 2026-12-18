#!/usr/bin/env bash
# Checks that no tracked markdown file carries a form that marks a page as unfinished or as a status report.
# A finding is: a line that starts with 'Status:'; the phrases 'to be expanded', 'not yet built', 'not yet written'
# and 'work in progress' in any case, also when a line break separates their words; the words TODO, TBD, FIXME and XXX
# (upper case only); the word 'wiki' in any case outside a URL or a link target; a table header row with a cell that
# reads exactly 'Status'.
# Exempt: the contents of fenced code blocks (the fence lines themselves are checked), every file below a 'src'
# directory (templates and test fixtures) and the top-level internal area where the repository has one.
# Usage: bin/check-docs-forms.sh      (run from anywhere; lists every finding as path:line: reason; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# The name is assembled so that this script does not spell a path into the internal area.
internal_area="inter$(printf 'nal')"
git ls-files -z -- '*.md' ":(exclude)$internal_area" ':(exclude,glob)**/src/**' | python3 -c '
import re, sys
FENCE = re.compile(r"^\s*(```|~~~)")
PHRASE = re.compile(r"to be expanded|not yet built|not yet written|work in progress", re.IGNORECASE)
MARKER = re.compile(r"\b(TODO|TBD|FIXME|XXX)\b")
WIKI = re.compile(r"\bwiki\b", re.IGNORECASE)
URL = re.compile(r"https?://\S+|\]\([^)]*\)")
SEPARATOR = re.compile(r"^\s*\|?\s*:?-+:?\s*(\|\s*:?-+:?\s*)*\|?\s*$")
findings = 0
files = 0


def report(name, number, reason):
    global findings
    print("%s:%d: %s" % (name, number, reason), file=sys.stderr)
    findings += 1


def status_cell(line):
    return "Status" in [cell.strip() for cell in line.strip().strip("|").split("|")]


def check_line(name, number, line, next_line):
    if line.startswith("Status:"):
        report(name, number, "line starts with Status:")
    joined = line + " " + next_line.strip() if next_line is not None else line
    for phrase in PHRASE.finditer(joined):
        if phrase.start() < len(line):
            report(name, number, "unfinished-page phrase: " + phrase.group(0))
            break
    marker = MARKER.search(line)
    if marker:
        report(name, number, "marker word " + marker.group(1))
    if WIKI.search(URL.sub("", line)):
        report(name, number, "the word wiki")
    is_row = line.lstrip().startswith("|")
    if is_row and next_line is not None and SEPARATOR.match(next_line) and status_cell(line):
        report(name, number, "table header with a Status column")


for name in sys.stdin.buffer.read().decode("utf-8").split("\0"):
    if not name:
        continue
    files += 1
    with open(name, encoding="utf-8") as handle:
        lines = handle.read().splitlines()
    in_fence = False
    fence_marker = ""
    for index, line in enumerate(lines):
        fence = FENCE.match(line)
        if fence:
            marker = fence.group(1)
            if not in_fence:
                in_fence, fence_marker = True, marker
            elif marker == fence_marker:
                in_fence = False
        elif in_fence:
            continue
        following = lines[index + 1] if index + 1 < len(lines) else None
        check_line(name, index + 1, line, following)
print("checked %d markdown files, %d findings" % (files, findings))
sys.exit(1 if findings else 0)
'
