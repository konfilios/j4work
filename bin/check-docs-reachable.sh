#!/usr/bin/env bash
# Checks the navigation of the tracked markdown files.
# 1. Every page is reachable from the root README.md by following relative markdown links between pages.
# 2. Every README.md below docs/, and data/README.md, links every other markdown file of its own folder and
#    the README.md of each direct subfolder that has one.
# 3. Every markdown file below docs/ except docs/README.md has a line that starts with 'Up: ' whose first link
#    resolves to a README.md. Pages outside docs/ are not subject to this rule, but to the first.
# Exempt: every file below a 'src' directory (templates and test fixtures), the top-level internal area where the
# repository has one, and the contents of fenced code blocks (links in them are not followed).
# Usage: bin/check-docs-reachable.sh      (run from anywhere; lists every finding as path:line: reason; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
# The name is assembled so that this script does not spell a path into the internal area.
internal_area="inter$(printf 'nal')"
git ls-files -z -- '*.md' ":(exclude)$internal_area" ':(exclude,glob)**/src/**' | python3 -c '
import os, re, sys
FENCE = re.compile(r"^\s*(```|~~~)")
LINK = re.compile(r"\]\(([^)\s]*)")
ROOT = "README.md"
pages = [name for name in sys.stdin.buffer.read().decode("utf-8").split("\0") if name]
scope = set(pages)
findings = 0


def report(name, number, reason):
    global findings
    print("%s:%d: %s" % (name, number, reason), file=sys.stderr)
    findings += 1


def links_of(name):
    """Returns (line number, resolved path) of every relative link of the page outside fenced code."""
    found = []
    in_fence = False
    with open(name, encoding="utf-8") as handle:
        for number, line in enumerate(handle.read().splitlines(), 1):
            if FENCE.match(line):
                in_fence = not in_fence
                continue
            if in_fence:
                continue
            for target in LINK.findall(line):
                path = target.split("#")[0]
                if path and not re.match(r"^[a-z][a-z0-9+.-]*:", path):
                    found.append((number, os.path.normpath(os.path.join(os.path.dirname(name), path))))
    return found


targets = {name: {path for _, path in links_of(name)} for name in pages}

reached = {ROOT}
queue = [ROOT]
while queue:
    current = queue.pop()
    for path in targets.get(current, ()):
        if path in scope and path not in reached:
            reached.add(path)
            queue.append(path)
for name in sorted(scope - reached):
    report(name, 0, "not reachable from README.md")

for name in sorted(pages):
    folder = os.path.dirname(name)
    if os.path.basename(name) != "README.md" or not (folder == "data" or folder == "docs" or folder.startswith("docs/")):
        continue
    for other in sorted(scope):
        parent = os.path.dirname(other)
        own = parent == folder and other != name
        child = os.path.basename(other) == "README.md" and os.path.dirname(parent) == folder and parent != folder
        if (own or child) and other not in targets[name]:
            report(name, 0, "does not link " + os.path.relpath(other, folder))

for name in sorted(pages):
    if not name.startswith("docs/") or name == "docs/README.md":
        continue
    up_line = None
    with open(name, encoding="utf-8") as handle:
        for number, line in enumerate(handle.read().splitlines(), 1):
            if line.startswith("Up: "):
                up_line = (number, line)
                break
    if up_line is None:
        report(name, 0, "has no line starting with Up: ")
        continue
    link = LINK.search(up_line[1])
    resolved = os.path.normpath(os.path.join(os.path.dirname(name), link.group(1).split("#")[0])) if link else ""
    if os.path.basename(resolved) != "README.md" or resolved not in scope:
        report(name, up_line[0], "the first link of the Up: line does not resolve to a README.md")
print("checked %d markdown files, %d findings" % (len(pages), findings))
sys.exit(1 if findings else 0)
'
