#!/usr/bin/env python3
# Dumps what a class file says about annotations and signatures, one stable text file per tree, so that two builds
# can be compared with diff: member headers, descriptor and Signature lines, and every Runtime(In)Visible[Type]Annotations
# block (members and Code), constant-pool indices removed.
# usage: JAVA_HOME=... bin/javap-annotations.py collections/core/j4work-collections/target/classes out.txt
import re, subprocess, sys, os
root, out = sys.argv[1], sys.argv[2]
javap = os.environ["JAVA_HOME"] + "/bin/javap"
files = []
for d, _, fs in os.walk(root):
    for f in fs:
        if f.endswith(".class"):
            files.append(os.path.relpath(os.path.join(d, f), root))
files.sort()
hdr = re.compile(r"^(\s*)(Runtime(In)?[Vv]isible(Type)?Annotations):")
member = re.compile(r"^  [^\s].*[;{)]\s*$")
with open(out, "w") as o:
    for f in files:
        o.write("### " + f + "\n")
        text = subprocess.run([javap, "-v", "-p", os.path.join(root, f)], capture_output=True, text=True, check=True).stdout
        lines = text.split("\n")
        i = 0
        while i < len(lines):
            ln = lines[i]
            m = hdr.match(ln)
            if m:
                ind = len(m.group(1))
                o.write(re.sub(r"#\d+ *", "", ln) + "\n")
                i += 1
                while i < len(lines) and (lines[i].strip() == "" or len(lines[i]) - len(lines[i].lstrip()) > ind):
                    if lines[i].strip() != "":
                        o.write(re.sub(r"#\d+ *", "", lines[i]) + "\n")
                    i += 1
                continue
            if member.match(ln) and not ln.startswith("  static {}") or re.match(r"^    (descriptor|Signature):", ln) or re.match(r"^  Signature:", ln):
                o.write(re.sub(r"#\d+ *", "", ln) + "\n")
            i += 1
