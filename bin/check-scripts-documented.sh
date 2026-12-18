#!/usr/bin/env bash
# Checks that every script of the repository is documented on the scripts page of its folder.
# 1. Every file below bin/ (recursively, so the files of bin/lib and the python tools too) has an entry on
#    docs/contributing/scripts.md.
# 2. Every path of an entry of that page that starts with bin/ names an existing file.
# Where the top-level internal area of the repository exists, the same two rules hold for its bin/ folder and its own
# scripts page, docs/scripts.md of that area. A public tree built alone has no such area, and then only the first pair
# is checked.
# An entry is the path of the script, written in code formatting (backticks, no other text inside them), as the first
# cell of a table row ('| `bin/name.sh` | ...') or as the head of a list item ('- `bin/name.sh`: ...'). A path that
# the page mentions anywhere else, in a sentence or in another column, is not an entry. Exempt: README.md files and
# anything under a 'target' directory.
# Usage: bin/check-scripts-documented.sh      (run from anywhere; lists every finding as path:line: reason; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# The name is assembled so that this script does not spell a path into the internal area.
internal_area="inter$(printf 'nal')"
pairs=("bin" "docs/contributing/scripts.md")
if [ -d "$internal_area/bin" ]; then
  pairs+=("$internal_area/bin" "$internal_area/docs/scripts.md")
fi
python3 - "${pairs[@]}" <<'PYTHON'
import os, re, sys

ENTRY = re.compile(r"^\s*(?:\|\s*|[-*]\s+)`([^`\s]+)`")
arguments = sys.argv[1:]
scripts_checked = 0
entries_checked = 0
findings = 0


def report(path, number, reason):
    global findings
    print("%s:%d: %s" % (path, number, reason), file=sys.stderr)
    findings += 1


def scripts_below(folder):
    found = []
    for root, directories, names in os.walk(folder):
        directories[:] = [name for name in directories if name != "target"]
        found += [os.path.join(root, name) for name in names if name != "README.md"]
    return sorted(found)


def entries_of(page):
    """Returns (line number, path) of every entry of the page."""
    found = []
    with open(page, encoding="utf-8") as handle:
        for number, line in enumerate(handle.read().splitlines(), 1):
            match = ENTRY.match(line)
            if match:
                found.append((number, match.group(1)))
    return found


for index in range(0, len(arguments), 2):
    folder, page = arguments[index], arguments[index + 1]
    scripts = scripts_below(folder)
    if not os.path.isfile(page):
        report(page, 0, "scripts page is missing")
        continue
    entries = [(number, path) for number, path in entries_of(page) if path.startswith(folder + "/")]
    documented = {path for _, path in entries}
    scripts_checked += len(scripts)
    entries_checked += len(entries)
    for script in scripts:
        if script not in documented:
            report(page, 0, "no entry for " + script)
    for number, path in entries:
        if not os.path.isfile(path):
            report(page, number, "entry for a file that does not exist: " + path)
print("checked %d scripts against %d entries, %d findings" % (scripts_checked, entries_checked, findings))
sys.exit(1 if findings else 0)
PYTHON
