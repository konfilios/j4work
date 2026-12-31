# Gates

Up: [contributing](README.md).

A change to a j4work-collections structure is accepted only when every gate below is green, and each gate has been shown
able to fail. Nothing substitutes for another: a green TCK is not evidence of linearizability, and a green Lincheck says
nothing about the API surface. This page lists each gate, what it proves, what it cannot, and the negative control that
shows it can fail.

## Why "tests green" is not a statement

A gate is evidence only of what it actually executed. Two defects planted in the extracted
map show it: the table CAS downgraded to check-then-set (a real lost-update race), and a `putIfAbsent` that overwrites while
still returning the previous value. The ported JSR166 TCK stayed green in both cases: 616 tests with the downgraded
table CAS, 166 of 166 with the overwriting `putIfAbsent` (only when the stand-in also returned `null` did one test,
`testPutIfAbsent2`, fail). Lincheck failed both: with the downgraded CAS both of its strategies (model checking and
stress; 6 keys by 3 values, the operations `put`, `get`, `remove`, `containsKey` and `computeIfAbsent`, 3 threads by 3
actors) reported the invalid execution `computeIfAbsent(1, 3): 3 | computeIfAbsent(1, 2): 2`, two winners for one key.
So every refactor commit has to pass all of the gates, and an acceptance line that says only "tests green" is
incomplete.

## The gates

| Gate | What it proves | What it cannot prove | Negative control |
|------|----------------|----------------------|------------------|
| **JSR166 TCK** (ported, run on four arms: `jdk`, `extracted`, `viewless`, and `j4work` in the module `j4work-collections-chm-readable`; the set runs the collection tests too) | The class is a `Map` (or `Set`) with the JDK's API semantics: contract, views, iterators, bulk operations, null handling, serialisation round trips. Running the same source on the JDK class first proves the port itself. | Anything about linearizability under contention; a class can pass it with a lost-update race. | An overwriting `putIfAbsent` that returns `null` fails one test; one that returns the previous value does not (see above). |
| **Lincheck** (model checking and stress) | Linearizability of the operations in the model, including return values, against a sequential `HashMap`/`HashSet` specification. Model checking explores interleavings systematically. | The API surface (views, iterators, bulk operations, serialisation); races in code paths the model does not call; memory-model effects the JVM only exhibits on real hardware. | Downgrading the table CAS: both strategies fail with two winners for one key. Breaking one CAS in the set fails both strategies as well. |
| **jcstress** | Memory-model outcomes on specific CAS paths: for example two actors racing `putIfAbsent` or `add` on one key give exactly one winner. | Anything not written as a test; it is an outcome checker, not a proof. | The harness's own racy counter fixture shows forbidden outcomes. |
| **JMH parity** | Throughput of the rewrite against the JDK class and against the previous state, per operation and thread count, on a quiet host, for the generic, the primitive-map and the primitive-set suites (the last two report their expectation rows, not a gate). | Anything about correctness; and nothing at all on a loaded host. See [benchmark method](../measurements/method.md). | The same paired protocol on a shared loaded host gave per-cell spreads of 30 to 100 per cent, so it reports "not assessed" rather than a verdict. |
| **JOL footprint** (`FootprintParityTest`, `SetFootprintTest`, `CounterCellLayoutTest`) | Exact instance and total sizes: the map is byte for byte the extraction's size at 0, 1, 4, 16 and 1000 entries (less the 8 bytes of `AbstractMap` fields, plus the field that holds its table policy, rounded up to the object alignment; a policy object is one per policy and shared by every table built with it, so a custom policy costs its 40 bytes once per JVM, not per table, and is not counted); the space scorecard ([maps](../measurements/scorecard/space/maps/README.md), [sets](../measurements/scorecard/space/sets/README.md)) also hold the primitive maps and sets of j4work, fastutil, Eclipse Collections and JCTools at 0, 1, 4, 16, 1,000, 65,536 and 1,048,576 entries, where the cells up to 1,000 entries are re-measured by `FootprintPageTest` on every build and the two large counts are measured by `bin/scorecard-space.sh` only; a set node is 24 bytes and an empty set at most 64 (it is 48); the counter cell's `value` is outside the first and last 64 bytes. | Behaviour. | The layout test fails on an unpadded cell. |
| **Node layout** (`NodeLayoutTest`) | Each of the twenty-two node classes has the pinned size and field offsets and no internal hole outside the allow-list, under the current and the simulated compact header layout, each with compressed and with wide references. See [node layout](node-layout.md). | Behaviour; tail padding is reported, not forbidden. | Adding a field to a node fails the pinned size or offsets. It runs by the discovery pattern below, like every hand-written test. |
| **Test discovery** (surefire `includes` and `excludes` of `collections/core/j4work-collections/pom.xml`) | A hand-written test under `src/test/java` runs by pattern (`**/*Test.java`): adding a test class needs no pom edit. Only the generated TCK arms are handled by name: their four entry classes (`ConcurrentHashMapTest`, `ConcurrentHashMap8Test`, `ConcurrentHashMapViewsTest`, `ObjectConcurrentHashSetTest`) run, and their base classes (`MapTest`, `CollectionTest`, `Collection8Test`) are excluded. | A test that is not named `*Test`, and a new generated TCK base class (it would have to be added to the excludes). | A throwaway `ZzzProbeTest` with one failing assertion, added with no pom edit, failed the build; before the pattern, two new test classes had silently never run until the list was edited. |
| **Checkstyle**, fail mode, empty suppression list | The readability rules in [readability rules](readability-rules.md). | That the code is correct, or that a name is good. | Scratch files with a bare exception, an inline qualified name and a reassignable non-final local fail the build. |
| **javac `-Xlint:all -Werror` and Error Prone** | The compiler and Error Prone's default checks find nothing, apart from the six disabled checks in [lint policy](lint-policy.md). | Anything the checks do not model. | A deliberate dead-exception scratch class fails the build. |
| **NullAway** (Error Prone plugin, JSpecify mode, error level, part of every compile) | In code that is `@NullMarked`, no `@Nullable` value is dereferenced, returned or passed where non-null is required, and no non-null field is left unset. See [nullness contracts](../design/nullness-contracts.md). | Nullness of code outside the `@NullMarked` scope (the reference module, tests, generated sources); anything about concurrency. | A scratch method that dereferences a `@Nullable` parameter (and, in the map module, a `@Nullable` local) fails the build with `dereferenced expression 'value' is @Nullable`. Before the annotations existed the same check reported 224 sites on the un-annotated module. |
| **`NoNestedClassesTest`** | No member, local or anonymous class exists in the module. | Anything else about structure. | It failed with 53 offenders before the un-nesting was done. |
| **Differential tests against the oracle** (`TreeBinDifferentialTest`, the local modification and probe tests) | The rewritten tree bin behaves like the verbatim one on the same inputs. | Inputs the test does not generate. | Killed by an injected mutation. |
| **`bin/check-interactive.sh`** (`node --test` on `docs/how-it-works/interactive/test/`: `player.test.js` and `table.test.js`; needs node 20, not part of `./mvnw verify`) | In every step of every committed trace: no two boxes overlap, every box lies inside the drawing, every bin sits right of its slot, tree children are below their parents, the text of a box fits it, the SVG is well formed and paints only with colours of the legend, captions and badges are what the step's fields say, the pure parts of the typing section (the live trace, the state of the buttons, the step limit, the address aid, the caption of a lookup with no table) are what their tests say, and neither `player.js`, `table.js`, `player.css` nor `index.html` holds a colour literal or a dark-mode branch. | How the page looks in a real browser (fonts, scrolling, the keyboard): that is looked at by hand in a headless browser; and anything about the Java side. | The distance between tree nodes (`treePitch`) changed from 86 to 40: the overlap test failed (`06-chain-to-tree step 9: node-0-0 overlaps node-0-128`); restored, all 19 tests pass. |
| **`test/table.test.js`** (the replay gate, run by `bin/check-interactive.sh`) | The simulated map of the page, `table.js`, reproduces every recorded step of every trace of `traces.js`: each operation of a trace is applied to a new simulated map built for the trace's `capacityRequest`, and the whole step it produces (state with red and black kinds, hashes, chain order, tree shape, mappings, touched slots, resized, path, result, key, value) must deep-equal the recorded one; the key parser and the capacity parser accept and reject what they should; a duplicate put, a missing remove and every operation on a map with no table behave as the real map does. | Any operation or order of operations that no recorded trace exercises: only typing produces such sequences. Measured by mutation (next column), the eight traces do not constrain the colour swap of the successor in a tree-bin deletion, which the removals of the traces do not reach in a way that shows. | Before the tree code was written the replay of the three traces with a tree bin failed at the ninth put (`06-chain-to-tree step 9 (PUT 512)`: `kind: 'LIST_NODE'` where `'TREE_NODE_BLACK'` was recorded); making the removal rule ignore the left grandchild of the root failed the replays of two traces at the removal that turns the bin back into a chain (`09-tree-churn step 24 (REMOVE 384)`); a tree-bin insertion that puts the new node at the end of the list instead of the head, a treeify threshold of nine and a resize threshold of one half each failed several replays; three mutations that the first six traces did not catch now do: an untreeify threshold of five fails the replay of `10-tree-split-untreeify` at the put that doubles the table (a half of six nodes stays a tree bin), a minimum table length for a tree of 32 instead of 64 fails `11-presize-at-32` at the ninth put (a tree bin where the real map grows the table), and a left-hand red-black insertion that rotates the wrong way fails `10-tree-split-untreeify` at the ninth put (`PUT 448`), because that trace puts its keys in a fixed shuffled order so that the insertion takes the left-hand cases too. Swapping the colour of the successor in a tree-bin deletion is not caught by the traces: that is the remaining gap. A throwaway comparison of the port with the real map on random operation sequences found no difference, and it did fail for the deletion colour swap and for the wrong rotation, which is how that gap was found. |
| **Table policy tests** (`TablePolicyTest`, `GenericMapPolicyTest`, `PrimitivePolicyTest`) | Each rule of `TablePolicy` rejects a value that breaks it and names the variation point; the default growth threshold is the JDK's `n - n / 4` at every power-of-two table length; each variation point changes what the map, the set, one primitive map and one primitive set do at the line that obeys it (a tree or a chain at the thresholds, the table doubling at the policy's threshold, a resize with a stride of one, the slot a spreading puts a key in); a map with low thresholds behaves like a `HashMap` and keeps valid tree bins. | That a non-default policy is as fast as the default (a benchmark question), and linearizability (Lincheck, above). | The treeify-never test run against `TablePolicy.DEFAULT` fails with "a tree bin where trees must never occur". |
| **`bin/check-docs-forms.sh`** (in `./mvnw verify`, root module) | No tracked Markdown page, outside templates and test fixtures, has a status line, a phrase that marks a page as unfinished, an open-work marker word, a mention of a page site outside a link, or a table header with a status column; the exact forms are in the header of the script. A fenced code block is not read. | That a page is well written, or that it says nothing that is out of date: it finds forms, not meanings. | Five pages, each given one of the five forms, were listed with their line and reason, one finding each; a `Status:` line inside a fenced code block was not listed. |
| **`bin/check-docs-reachable.sh`** (in `./mvnw verify`, root module) | Every tracked Markdown page is reachable from the root `README.md` by relative links; every index page below `docs/`, and the one of `data/`, links each other page of its folder and the index of each subfolder; every page below `docs/` except the first index opens with an `Up:` line that links an index. | That a link says what its target is, or that an index lists the pages in a good order. | A page linked from nowhere, a page removed from its index table and a page whose `Up:` line was removed were each listed, one finding each. |
| **`bin/check-scripts-documented.sh`** (in `./mvnw verify`, root module) | Every file below `bin/` has an entry, its path in code formatting as the first cell of a row, on the scripts page, and every entry names an existing file; the same holds for the internal scripts where that area exists. | That an entry describes its script correctly. | A new empty script with no entry and an entry for a script that does not exist were each listed, one finding each. |
| **`bin/check-docs-scripts.sh`** (in `./mvnw verify`, root module) | Every script path ending in `bin/<name>.sh` or `.py` that a Markdown page names, in prose, in code formatting or in a code block, exists at that path from the repository root, from the page's folder or from one of its parents. | That the command on the page is right, or that the script does what the page says. | Two pages named a module's script by a path that did not exist from the root; each was listed with its line. |
| **`bin/check-upstream-notice.sh`** (in `./mvnw verify`, root module) | Every tracked `.java` or `.template` file whose origin marker names a class of `java.util.concurrent` still carries, after the Oracle block, the three lines of the upstream author notice. | That the rest of the header is right, or that a file without a marker is not derived. | A chm file with its authorship line removed was listed with its path and the missing line; the unchanged tree lists none. |
| **`bin/check-supersede.sh`** (in `./mvnw verify`, root module) | The helper that `bin/scorecard-space.sh` and `bin/scorecard-time.sh` use to keep a superseded run file moves a previous file of a different name to the directory given, refuses without a directory and changes nothing, leaves a file of the same name alone, also moves an untracked file, and leaves a name on its keep list in place. | That a measurement itself runs: no measuring path is executed by it. | With the refusal turned into a silent pass, the case that expects the refusal failed by name and the script exited 1. |
| **Javadoc** (profile `release`: `./mvnw -Prelease -Dgpg.skip=true -DskipTests package`) | The Javadoc jar of every published module builds, and a Javadoc error or warning (every doclint group but `missing`) fails the build. | A missing comment; whether a comment is true. An ordinary `./mvnw verify` does not run it. | A `{@link}` to a protected method of a package-private base class, in the first sentence of a comment that a published class inherits, fails the `javadoc` goal of its module. |
| **Enforcer** | The build fails below Java 21. | | Building with JDK 17 fails with a message. |
| **Tests on a Java 17 runtime** (`test-java-17` execution of surefire in the parent POM; `RuntimeVersionTest` of each module) | The tests of the modules that have tests (`j4work-function` and `-chm`) run a second time, forked on the JDK at `JAVA17_HOME`, with the same includes and arguments as the default run, and the build fails if that variable is unset. `RuntimeVersionTest` asserts that the running JVM is the feature release the execution was started for (21 in the default run, 17 in the second), so a run on the wrong JDK cannot pass. The test code compiles for release 17 and the reference module the hash map tests load is compiled for 17. | Behaviour on any Java release between 17 and 21, or after 21; the annotations module, which has no tests; the build, the tools and the measurements, which run on JDK 21. | The execution pointed at the JDK 21 of the build (run `20261125T090417Z`): the core module's `RuntimeVersionTest` failed in `test-java-17` with `expected: <17> but was: <21>`, while the default execution passed with 97 tests; restored, the execution runs on JDK 17. |

The pages, figures and interactive files of [the manual](../how-it-works/README.md) are held byte-equal to a fresh
rendering by the tests of the manual generator, which are not part of the published tree.

## What is not checked in

The output of third-party annotation processors stays in `target/`: the JMH benchmark stubs of `j4work-collections-benchmarks` and the
jcstress harness classes of `j4work-collections-concurrency-tests`. The tool's processor produces them on every compile from our checked-in
classes, they have no template of ours, and their shape belongs to the tool version, so a committed copy would be a copy
of a tool's output that the next tool upgrade invalidates.

## Parameters we use

- Lincheck on the map: keys `1..6`, values `1..3`, operations `put`, `get`, `remove`, `containsKey`, `computeIfAbsent`,
  three threads with three actors each. Model checking 30 iterations of 1,000 invocations; stress 50 iterations of
  5,000. A heavier setting (100 by 10,000) was too slow on a loaded host.
- Lincheck on the map with a table policy: the same operations and budget on a map whose first table has two slots and
  whose policy holds the smallest value its rules allow for each of them (growth load factor 0.5, treeify threshold 2,
  untreeify threshold 1, minimum treeify capacity 8, transfer stride 1), so that resizes happen at the sizes Lincheck
  explores. With the keys 1 to 6 no two keys share a bucket once the table has 8 slots, so a tree bucket does not occur
  in it; the tree paths of a policy are covered by `GenericMapPolicyTest`.
- Lincheck on the set: `add`, `remove`, `contains` over six elements. `size()` is excluded from the linearizable
  operations (under concurrency it is an estimate) and checked for exactness once the threads have stopped.
- jcstress: `putIfAbsent` race on the map and `add` race on the set, each exactly one winner; 28 of 28 passed in the
  recorded runs. Across the module 165 jcstress tests passed.
- Lincheck on the stored-instance operations of the set base (`findElement`, `addElementOrGet`,
  `removeElementAndGet`): the three of them and the plain `add` and `remove` over six keys and three tags, against a
  `HashMap` from key to the stored tag. The elements are equal by key and carry a tag that `equals` ignores, so the
  result of an operation says which instance the set stored.
- jcstress on the same three operations: two `addElementOrGet` of equal elements with different tags give both actors
  the same tag; two `removeElementAndGet` of a present element give exactly one the stored tag and the other null;
  `addElementOrGet` against `removeElementAndGet` allows exactly the two orders; `findElement` during
  `addElementOrGet` of an absent element sees null or the added tag, and never goes back to null.
- Lincheck on the primitive skip list sets and maps (`int` and `long` sets, `int` to `double`, `long` to `long` and
  `long` to object maps): keys `1..6`, values `1..3`, three threads with three actors each, the point, conditional,
  compute, merge and navigation operations against a `TreeSet` or `TreeMap`. Model checking 30 iterations of 1,000
  invocations; stress 50 iterations of 5,000.
- Lincheck on fixed scenarios of the primitive skip lists: a removal against a second removal and against a
  reinsertion of the same element, judged by linearizability, and the polls (`pollFirst`, `pollLast`) against an
  insertion at their end, judged against the results the promise of a poll allows, which is weaker than
  linearizability. Each scenario runs model checking with 1,000 invocations and stress with 10,000.
- TCK per arm: three groups of 62, 88 and 16 tests; the set runs the collection tests (16) with one by-name exclusion
  shared with the key-set view.
- `./mvnw verify` ends with 0 failures and Checkstyle reports 0 violations.

## Negative-control discipline

1. A gate is accepted only after it has been run against a deliberately broken target and failed, with the failure
   excerpt recorded.
2. Every new concurrent structure gets its Lincheck test written before the refactor touches it, and a negative control
   (break one CAS) is demonstrated once per structure.
3. A surprising green result on a changed hot path is itself a reason to look: the cheapest check that the gate can see
   the change is to break the change.
4. A "not assessed" verdict is a valid result and is never converted into a pass or a relaxed gate.

## What this means for the code

- Acceptance of any change to a concurrent path lists all of: TCK, Lincheck, jcstress, footprint, parity (or "not
  assessed" with the host load), Checkstyle, lint.
- A new structure brings its own Lincheck model, jcstress test, footprint test and negative control in the same commit.
- Add a row here when a gate is added, with its negative control.
