# Building and verifying

Up: [contributing](README.md).

This page says what a machine needs in order to build the repository and what the build runs, for anyone who is about
to build it or to change it. The scripts around the build are listed on [scripts](scripts.md), and the modules it
builds on [modules](modules.md).

## Requirements

The build needs a JDK 21: the Maven enforcer rejects an older one. The scripts of `bin/` use the JDK in `JAVA_HOME`
when it is set and `/usr/lib/jvm/java-21-openjdk-amd64` otherwise, and all of them run from the repository root. The
library modules compile for Java 17, so that they run on Java 17 or newer. To prove that, the tests of
`j4work-function` and `j4work-collections` run a second time on a Java 17
runtime, which the build takes from the environment variable `JAVA17_HOME`. A missing `JAVA17_HOME` makes that second
run fail; it never turns into a skipped run.

## The Maven wrapper

The build runs through the Maven wrapper, `./mvnw`, never through a Maven installed on the machine. The wrapper pins the
Maven version and the checksum of its distribution in `.mvn/wrapper/maven-wrapper.properties`, and the first run
downloads that Maven into `~/.m2/wrapper/dists`. The pinned checksum is that of the zip distribution. The wrapper falls
back to the tar.gz distribution when `unzip` is not installed, so a machine needs `unzip`, or the checksum does not
match. `bin/check-maven-wrapper.sh` fails when a script calls a bare `mvn` or when the wrapper is damaged.

## What the build runs

`./mvnw verify`, or `bin/build.sh`, which runs it and prints the directories of the surefire reports, builds every
module and runs, among others:

- the JSR166 tests, run against all four classes of the map: the JDK's own (`jdk`), the verbatim extraction
  (`extracted`), the rewrite (`j4work`) and its viewless sibling (`viewless`), as described on
  [reference oracle and local modifications](../design/reference-oracle-and-local-modifications.md);
- the Lincheck model checking and stress tests of `j4work-collections-concurrency-tests`;
- the test that no class of `j4work-collections` has a nested class (`NoNestedClassesTest`);
- Checkstyle in fail mode over the whole package tree of `j4work-collections`, with no suppression;
- the strict compile of `j4work-collections`, with `-Xlint:all -Werror` and Error Prone, as described on
  [lint policy](lint-policy.md);
- the checks of the documentation, `bin/check-docs-links.sh`, `bin/check-docs-lines.sh`, `bin/check-docs-forms.sh`
  and `bin/check-docs-reachable.sh`, which fail on a broken relative link, on a prose line over 120 columns, on a
  banned form such as a status line or an open-work marker, and on a page that cannot be reached from the root
  `README.md` or lacks its `Up:` line;
- the shell test of the superseded-run helper, `bin/check-supersede.sh`.

The gates and what each of them proves are on [gates](gates.md). The jcstress tests do not run in `verify`; they have
their own script. The tests of the interactive table player run on node and are not part of the Maven build either,
see [scripts](scripts.md).

## The build on GitHub

GitHub builds the repository for every push to `main` or to a `release-*` branch and for every pull request, as the
[build workflow](../../.github/workflows/build.yml) says. It runs `./mvnw verify` on Java 21, and the tests of
`j4work-function` and `j4work-collections` run a second time on Java 17. When the build fails or is
cancelled, the test reports are kept with the run for 14 days.

## The generated pages of the manual

The chapter pages `NN-*.md` of [the manual](../how-it-works/README.md), its state figures, its protocol figures and the
data of its interactive player are generated from the real classes of `j4work-collections` by a generator that is
not part of this repository, in the way the generated classes are. The generator's own tests hold every generated file
byte-equal to a fresh rendering, hold every chapter to the common shape (the sections "What it is", "Fields",
"Invariants", "Figures", "Life", "What this means for the code" and "Check yourself", and no status line) and check that
every node class has an entry in the legend. The index page of the manual is written by hand. The generator reads the
classes by reflection and adds nothing to the public API of `j4work-collections`.
