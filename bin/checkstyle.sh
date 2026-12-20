#!/usr/bin/env bash
# Runs Checkstyle over j4work-collections (package tree ...collections.chm.**) with NO
# suppressions, in report mode, then prints a per-file x per-rule violation count table. The fail-mode build
# checks the same sources with the same rules and no suppression, so the table lists the same set the build fails on.
# Exits non-zero only on a build error.
set -euo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
cd "$(dirname "${BASH_SOURCE[0]}")/.."

# the generated primitive layer is checked in under src/main/java, so it is part of the checked sources
./mvnw -q -B -pl :j4work-collections -Dj4work.checkstyle.suppressions="$(pwd)/checkstyle/suppressions-none.xml" checkstyle:check@j4work-collections-checks-report

table() {
  local report=$1
  awk '
    BEGIN {
      # rule name -> column code, in config order (zero-violation rules still get a column)
      n = split("MultipleVariableDeclarations:MVD InnerAssignment:INA NeedBraces:NBR MagicNumber:MGN " \
                "LocalVariableName:LVN LocalFinalVariableName:LFN ParameterName:PRN MemberName:MBN " \
                "CyclomaticComplexity:CYC NPathComplexity:NPA NestedIfDepth:NIF NestedForDepth:NFR " \
                "MethodLength:MTL BooleanExpressionComplexity:BEC FinalLocalVariable:FLV no-inline-fqn:FQN no-bit-shift:SHF no-bare-exception:NBE no-suppress-warnings:NSW no-open-for:NOF no-handrolled-equals:NHE annotation-before-modifiers:ABM line-length:LEN",
                pairs, " ")
      for (i = 1; i <= n; i++) {
        split(pairs[i], kv, ":")
        order[i] = kv[1]
        code[kv[1]] = kv[2]
      }
    }
    function rulename(source, message,    name) {
      if (match(message, /^\[[a-z-]+\]/)) return substr(message, RSTART + 1, RLENGTH - 2)
      name = source
      sub(/.*\./, "", name)
      sub(/Check$/, "", name)
      return name
    }
    function attr(line, key,    pattern) {
      pattern = key "=\"[^\"]*\""
      if (match(line, pattern)) return substr(line, RSTART + length(key) + 2, RLENGTH - length(key) - 3)
      return ""
    }
    /<file name=/ { file = attr($0, "name"); sub(/.*\//, "", file) }
    /<error / {
      rule = rulename(attr($0, "source"), attr($0, "message"))
      if (!(rule in code)) { print "unknown rule in report: " rule > "/dev/stderr"; exit 2 }
      count[file SUBSEP rule]++
      files[file] = 1
      total[rule]++
    }
    END {
      # sorted by hand: the sort functions of GNU awk are not in every awk (mawk, the awk of busybox)
      m = 0
      for (name in files) { m++; fileOrder[m] = name }
      for (a = 2; a <= m; a++) {
        held = fileOrder[a]
        for (b = a - 1; b >= 1 && fileOrder[b] > held; b--) { fileOrder[b + 1] = fileOrder[b] }
        fileOrder[b + 1] = held
      }
      if (m == 0) { print "(no violations)"; exit 0 }
      printf "%-34s", "file"
      for (i = 1; i <= n; i++) printf " %4s", code[order[i]]
      printf " %6s\n", "TOTAL"
      for (f = 1; f <= m; f++) {
        printf "%-34s", fileOrder[f]
        rowTotal = 0
        for (i = 1; i <= n; i++) {
          c = count[fileOrder[f] SUBSEP order[i]] + 0
          rowTotal += c
          printf " %4d", c
        }
        printf " %6d\n", rowTotal
      }
      printf "%-34s", "TOTAL"
      grand = 0
      for (i = 1; i <= n; i++) { printf " %4d", total[order[i]] + 0; grand += total[order[i]] }
      printf " %6d\n", grand
      print ""
      print "legend:"
      for (i = 1; i <= n; i++) printf "  %s = %s\n", code[order[i]], order[i]
    }' "$report"
}

for module in collections/core/j4work-collections; do
  report="$module/target/checkstyle-result.xml"
  echo
  echo "== $module ($report)"
  table "$report"
done
