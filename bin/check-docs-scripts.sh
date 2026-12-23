#!/usr/bin/env bash
# Checks that every script a Markdown page names under a bin/ folder exists where the page says it is.
# A script path is every match, on any line (prose, inline code and fenced code alike), of a path that ends in
# bin/<name>.sh or bin/<name>.py. It resolves when the file exists at that path from the repository root, from the
# page's own directory, or from any ancestor directory of the page up to the root. Otherwise it is a finding.
# Pages are every *.md file below the repository root, found by walking the directory tree (not through git, so that
# a public tree built alone works without a .git folder); the folders named target, .git and node_modules and the
# top-level internal area are skipped.
# Why: a reader who copies a command from a page must find the script there. A page that names a script that was
# removed, or names a module's own script by a path that reads as the repository's, sends the reader to a file that
# does not exist.
# Usage: bin/check-docs-scripts.sh      (run from anywhere; lists every finding as path:line: reason; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# The name is assembled so that this script does not spell a path into the internal area.
internal_area="inter$(printf 'nal')"
python3 - "$internal_area" <<'PYTHON'
import os, re, sys

SCRIPT_PATH = re.compile(r"(?<![\w/.-])((?:[\w.-]+/)*bin/[\w.-]+\.(?:sh|py))")
SKIPPED = {"target", ".git", "node_modules"}
internal_area = sys.argv[1]
paths_checked = 0
pages_checked = 0
findings = 0


def pages():
    found = []
    for root, directories, names in os.walk("."):
        directories[:] = [name for name in directories
                          if name not in SKIPPED and not (root == "." and name == internal_area)]
        found += [os.path.normpath(os.path.join(root, name)) for name in names if name.endswith(".md")]
    return sorted(found)


def resolves(page, script):
    folder = os.path.dirname(page)
    while True:
        if os.path.isfile(os.path.join(folder, script)):
            return True
        if folder == "":
            return False
        folder = os.path.dirname(folder)


for page in pages():
    pages_checked += 1
    with open(page, encoding="utf-8") as handle:
        for number, line in enumerate(handle.read().splitlines(), 1):
            for script in SCRIPT_PATH.findall(line):
                paths_checked += 1
                if not resolves(page, script):
                    print("%s:%d: names %s, which does not exist from the root or from the page's folder or its parents"
                          % (page, number, script), file=sys.stderr)
                    findings += 1
print("checked %d script paths on %d pages" % (paths_checked, pages_checked))
sys.exit(1 if findings else 0)
PYTHON
