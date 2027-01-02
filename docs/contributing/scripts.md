# Scripts and command-line tools

Up: [contributing](README.md).

This page lists every script under `bin/` with what it does, and the command-line tools behind them, for anyone who
builds, checks or measures the project. The scripts run from the repository root and use the JDK of `JAVA_HOME`, as
described on [building](building.md). A measurement is only evidence for a gate on a quiet host; how a run is made and
judged is on the [benchmark method](../measurements/method.md).

## Build and checks

| Script | What it does |
|--------|--------------|
| `bin/build.sh` | Runs `./mvnw verify` and prints the directories of the surefire reports. |
| `bin/jcstress.sh` | Builds the jcstress uber-jar and runs it in quick mode from the target directory of the concurrency-tests module, so that every file of a run lands there. It exits non-zero when a test observes a forbidden outcome. |
| `bin/checkstyle.sh` | Runs Checkstyle (`checkstyle/j4work-collections-checks.xml`) over the package tree `org.j4work.collections.chm` with no suppression, in report mode, and prints a table of violations per file and per rule. The fail-mode build checks the same sources with the same rules. |
| `bin/check-docs-links.sh` | Fails, listing each one, when a relative Markdown link in `docs/`, in `data/` or in a root-level Markdown file (`README.md`, `CONTRIBUTING.md`) does not resolve to an existing file. |
| `bin/check-docs-lines.sh` | Fails, listing each one, when a line of a tracked Markdown file is longer than 120 characters. Table rows, fenced code, headings and a line that is over-length only because of one unbreakable token are exempt, and so is a file below a directory named `upstream`, a pristine copy of someone else's text. |
| `bin/check-docs-forms.sh` | Fails, listing each one, when a tracked Markdown page has a status line, a phrase that marks the page as unfinished, an open-work marker word, a mention of a page site outside a link, or a table header with a status column; the header of the script lists the exact forms. Fenced code, templates and test fixtures are exempt. |
| `bin/check-docs-reachable.sh` | Fails, listing each one, when a tracked Markdown page cannot be reached from the root `README.md` by relative links, when an index page does not link every other page of its folder and the index of each subfolder, or when a page below `docs/` has no `Up:` line that links an index. |
| `bin/check-upstream.sh` | Fails, listing each one, when a copy below a module's `upstream/` directory differs from the sha256 recorded in the module's `UPSTREAM.md`, when a row names a missing file, or when a file has no row. Takes the module directory as its argument. |
| `bin/check-upstream-notice.sh` | Fails, listing each one, when a tracked `.java` or `.template` file whose origin marker names a class of `java.util.concurrent` lacks, after the Oracle block, one of the three lines of the upstream author notice. |
| `bin/check-supersede.sh` | Tests `bin/lib/supersede.sh`, the shell code that `bin/scorecard-space.sh` and `bin/scorecard-time.sh` share to keep a superseded run file, in a throwaway git repository: a previous file of a different name is moved to the directory named by `--superseded-to`, the helper refuses without it and changes nothing, a file of the same name is left alone, an untracked file is moved too, and a name on the keep list stays in place. It needs no JDK and prints one `ok` line per case. |
| `bin/check-scripts-documented.sh` | Fails, listing each one, when a file below `bin/` has no entry on this page, or when an entry names a file that does not exist. An entry is the path in code formatting as the first cell of a table row. |
| `bin/check-docs-scripts.sh` | Fails, listing each one, when a Markdown page names a script under a `bin/` folder that does not exist at the path given, resolved from the root, from the page's folder or from one of its parents. |
| `bin/lib/project-version.sh` | Sourced by `bin/jcstress.sh` and `bin/perfnorm-local.sh`, not run: `project_version` prints the version of the project in the root `pom.xml` of the working tree, so that no script spells a jar name with a version. It needs neither Maven nor Java. |
| `bin/lib/supersede.sh` | Sourced by `bin/scorecard-space.sh` and `bin/scorecard-time.sh`, not run: the shell function that moves a superseded recorded file to the directory named by `--superseded-to` and refuses without it. `bin/check-supersede.sh` tests it. |
| `bin/check-maven-wrapper.sh` | Fails when a tracked script or Dockerfile invokes a bare `mvn`, when `mvnw` is missing or not executable, or when the wrapper properties lack the distribution URL or its checksum. |
| `bin/check-interactive.sh` | Runs the tests of the interactive table player in `docs/how-it-works/interactive` with the test runner of node 20 or newer, which is all it needs. It is not part of `./mvnw verify`; run it after changing the player or its generated data. |
| `bin/javap-annotations.py` | Dumps what the class files of a tree say about annotations and signatures into one stable text file, so that two builds can be compared with `diff`. |

## Rendering the documentation

| Script | What it does |
|--------|--------------|
| `bin/readme.sh` | Renders `README.md` from its template in the resources of the reports module and the recorded scorecard data, together with the charts of its "At a glance" section in `docs/readme/figures`. It measures nothing. |
| `bin/scorecard-space.sh` | Measures the JOL footprint of every row of the scorecard at every size class and shape (key kind and, for a map, value kind) in three passes, one on the JVM of `JAVA_HOME` with default object headers and two on the JVM of `JAVA_HOME_COMPACT` (a JDK 25 or later), the first without and the second with `-XX:+UseCompactObjectHeaders` (the pass without the flag separates what the JDK release changed from what the compact headers change), merges them, writes the run file under `data/scorecard/` and regenerates `docs/measurements/scorecard/space`; a measurement refuses to start without `JAVA_HOME_COMPACT`. `--render-only` needs neither JDK and renders from the recorded file, `--skip-huge` leaves out the 1,048,576-entry class, and `--only` restricts the rows. Every pass is measured with `--built-in-rows`: rows contributed by other modules on the class path are left out. `--superseded-to <directory>` says where the recorded run file and audit file go when a new run has a different name; they are moved, never deleted. |
| `bin/scorecard-time.sh` | Merges the raw segment files of a time scorecard run into the one recorded file and renders the pages of `docs/measurements/scorecard/time` from it. A previous merged file of another name is moved with `--superseded-to`, never deleted, and `--render-only` renders the pages from the committed merged file without merging. It takes the pairs of commits that a person reviewed from a record, `--reviewed-record <file>`; the guard on commits is not part of it. Its header lists the options. |
| `bin/golden-pages.sh` | Rewrites the golden pages of the space and time scorecard tests from their committed fixtures with the two writers `SpaceFixtureGolden` and `TimeFixtureGolden` of the reports module, which write under `src/test/resources` of that module. It measures nothing; run it after a fixture or a page template changed, and `git status` shows what changed. |
| `bin/cost-counts.sh` | Builds the library modules and the reference module, counts the classes, methods, constructors and code lines of each scope of the readable form of the map, and writes `data/cost/cost-counts.json` and the page `docs/design/readable-form-counts.md`; both are rewritten whole. |
| `bin/results-primitive.sh` | Converts the recorded raw paired data of the primitive suites into the two results pages, their transcriptions and their charts; a transcription that exists is recorded data and is kept as it is. |
| `bin/results-figures.sh` | Regenerates the charts of the experiment reports under `docs/measurements/experiments/figures` from the committed transcriptions. |

## Measuring

| Script | What it does |
|--------|--------------|
| `bin/benchmarks.sh` | Runs the `ConcurrentHashMap` JMH parity benchmark over the `jdk`, `extracted` and `j4work` arms and prints the time ratios per operation. `BENCHMARKS_NO_BUILD=1` reuses the last build so that the build does not disturb the load average the report prints. |
| `bin/benchmarks-paired.sh` | The interleaved paired comparison of the map arms `j4work`, `jdk` and `extracted`, for a host that is never quiet. |
| `bin/benchmarks-set-paired.sh` | The same for the sets: `set` is `ObjectConcurrentHashSet`, `jdk` is the JDK's `newKeySet()` and `keyset` is the `newKeySet()` of j4work. |
| `bin/benchmarks-stored-instance-paired.sh` | The same for the stored-instance operations of the generic set: `stored` is `ObjectConcurrentHashSet` through `findElement`, `addElementOrGet` and `removeElementAndGet`, `set` is the same set through its boolean operations and `jdk` is a `ConcurrentHashMap` used as a pool. |
| `bin/benchmarks-eclipse-adapter-paired.sh` | The same for the cost of the Eclipse adapter layer: `j4work` is `IntIntConcurrentHashMap`, `adapter` is `EclipseIntIntConcurrentHashMap`, the same map behind Eclipse's `MutableIntIntMap`, and `eclipseSynchronized` is Eclipse's own `IntIntHashMap` made thread-safe by `asSynchronized()`. |
| `bin/benchmarks-fastutil-adapter-paired.sh` | The same for the cost of the fastutil adapter layer: `j4work` is `IntIntConcurrentHashMap`, `fastutilAdapter` is `FastutilInt2IntConcurrentHashMap`, the same map behind fastutil's `Int2IntMap`, and `fastutilSynchronized` is fastutil's own `Int2IntOpenHashMap` made thread-safe by `Int2IntMaps.synchronize`. |
| `bin/benchmarks-fastutil-sorted-adapter-paired.sh` | The same for the cost of the fastutil sorted adapters: `j4work` is the long-to-long skip list map and the long skip list set, `fastutilSortedAdapter` is `FastutilLong2LongConcurrentSkipListMap` and `FastutilLongConcurrentSkipListSet`, the same structures behind fastutil's sorted interfaces, and `fastutilSynchronized` is fastutil's own `Long2LongRBTreeMap` and `LongRBTreeSet` behind its `synchronize` wrappers. |
| `bin/benchmarks-bulk-paired.sh` | The same for the parallel bulk operations of the arms `j4work`, `extracted` and `jdk`. |
| `bin/benchmarks-intmap-paired.sh` | The same for the int-keyed maps against the JDK map, fastutil and JCTools; fastutil is not concurrent and runs at one thread only. It has no gate. |
| `bin/benchmarks-primitive-map-paired.sh` | The same for the primitive maps against the JDK map, fastutil, Eclipse Collections and JCTools. |
| `bin/benchmarks-primitive-set-paired.sh` | The same for the primitive sets. |
| `bin/perfnorm-local.sh` | Prints the instructions and the cache and TLB misses per operation of the `extracted` and `j4work` arms of `ChmBenchmark.getMiss` with JMH's `perfnorm` profiler. These counts do not depend on the load of the machine, so it screens an edit of `get` on a busy host. It needs Linux `perf`. |
| `bin/stamp-jar-commit.sh` | Writes the manifest entry `J4work-Commit` into a jar: the twelve-character sha of `HEAD`, with the suffix `-dirty` when the code a benchmark measures differs from it. The build runs it after the shade step. |
| `bin/jar-commit.sh` | Prints the commit label of a jar from its manifest, and exits 2 when the jar was built before the entry existed. |

The paired scripts take the rounds, the thread counts, the arms and the benchmark methods as optional arguments, in that
order, and the suites that allow it take `aa` last for an A/A control; each header gives its usage and its gate or
expectation. They interleave the arms in a rotating order and report the median, minimum and maximum of the per-round
ratios, as described in [the protocol](../measurements/method.md#the-protocol).

## The command-line tools

The programs behind the scripts are tools, in the sense of the [glossary](../glossary.md): one class `<Tool>Tool` per
tool and side, in the package `cli.<tool>` of the module that holds the side, selecting a subcommand by its first
argument. `j4work-collections-benchmarks` holds the measuring sides and `j4work-collections-reports` the reading sides.
A tool that has both sides runs them on separate class paths, which its script arranges.

| Tool | Subcommand | Side | Script |
|------|------------|------|--------|
| `paired` | `chm`, `set`, `stored-instance`, `interface-call`, `primitive-stream`, `primitive-collect`, `primitive-stream-vs-jdk`, `fastutil-adapter`, `fastutil-sorted-adapter`, `bulk`, `intmap`, `primitive-map`, `primitive-set`, `skiplist-view-walk` (the suites) | measuring | the `bin/benchmarks-*-paired.sh` scripts |
| `paired` | `parity-chm` | measuring | `bin/benchmarks.sh` |
| `paired` | `parity-intmap` | measuring | none: run from the benchmarks jar |
| `timescorecard` | `segment` | measuring | none: run from the benchmarks jar |
| `timescorecard` | `merge`, `render` | reading | `bin/scorecard-time.sh` |
| `timescorecard` | `restrict` | reading | none |
| `spacescorecard` | `measure`, `merge`, `narrowing-audit` | measuring | `bin/scorecard-space.sh` |
| `spacescorecard` | `pages`, `narrowing-audit-page`, `hidden-decisions-page`, `facts-page` | reading | `bin/scorecard-space.sh` |
| `cost` | none: the tool takes the repository root and the output file | reading | `bin/cost-counts.sh` |
| `results` | `page`, `figures` | reading | `bin/results-primitive.sh`, `bin/results-figures.sh` |
| `readme` | `render` | reading | `bin/readme.sh` |
