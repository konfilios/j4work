#!/usr/bin/env bash
# Checks that every tracked source file derived from a class of java.util.concurrent still carries the upstream author
# notice. A derived file is a tracked '*.java' or '*.template' file with a line that starts with '// J4WORK:' and names
# 'java.util.concurrent.<Class>'. Such a file must contain, after the line 'DO NOT ALTER OR REMOVE COPYRIGHT NOTICES'
# of the Oracle block, the three lines that carry the notice: 'the following notice accompanied the original version
# of this', 'Written by Doug Lea with assistance from members of JCP JSR-166' and 'Expert Group and released to the
# public domain'. The script reads every tracked file of the repository where it runs, so in a tree without the
# internal area it sees only the files that exist there.
# Usage: bin/check-upstream-notice.sh      (run from anywhere; lists every finding as path: reason; exits 1 if any)
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
git ls-files -z -- '*.java' '*.template' | python3 -c '
import re, sys
MARKER = re.compile(r"^\s*// J4WORK:.*java\.util\.concurrent\.[A-Z]", re.MULTILINE)
ORACLE_BLOCK = "DO NOT ALTER OR REMOVE COPYRIGHT NOTICES"
NOTICE_LINES = [
    "the following notice accompanied the original version of this",
    "Written by Doug Lea with assistance from members of JCP JSR-166",
    "Expert Group and released to the public domain",
]
findings = 0
derived = 0
for name in sys.stdin.buffer.read().decode("utf-8").split("\0"):
    if not name:
        continue
    with open(name, encoding="utf-8") as handle:
        text = handle.read()
    if not MARKER.search(text):
        continue
    derived += 1
    oracle_end = text.find(ORACLE_BLOCK)
    if oracle_end < 0:
        print("%s: the Oracle block is missing" % name, file=sys.stderr)
        findings += 1
        continue
    after_oracle = text[oracle_end:]
    for line in NOTICE_LINES:
        if line not in after_oracle:
            print("%s: upstream notice line missing after the Oracle block: %s" % (name, line), file=sys.stderr)
            findings += 1
print("checked %d derived files, %d findings" % (derived, findings))
sys.exit(1 if findings else 0)
'
