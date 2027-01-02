# Benchmark method

Up: [measurements](README.md).

We judge performance with interleaved, paired JMH runs on a quiet host, and we report a gate as "not assessed" rather
than failed or passed when the host is not quiet. A shared workstation cannot resolve a 2 per cent gate; a quiet 8-core
x86 host can. This page explains why, defines the gates and describes how to run the suites.

## Why a shared host cannot assess a 2 % gate

Our gates are tight (at most 1.02 between two readable versions at one thread). To resolve a ratio of 1.02 the noise per
cell must be well below 0.02.

On a shared 12-core workstation under load 10 to 30, the same two bytecode-identical arms scattered widely in the same
run:

- Absolute comparison with the JDK class (the first parity attempt): the verbatim extraction, which cannot differ from
  the JDK class, scattered between 0.69 and 1.22 of it; the readable rewrite between 0.72 and 1.21.
- Interleaved paired comparison of the shared-core map against the pre-core rewrite (arms that are bytecode-identical on
  the `get` path apart from one `checkcast`): per-cell spread 0.3 to 1.0 in a single run, and cells that were over the
  gate in the first run did not reproduce in the second (for example `getHit` at one thread: median 1.135 in run 1,
  1.024 in run 2; `getMiss` at one thread: medians 1.076 and 1.120, with min-max ranges of 0.95 to 1.31 and 0.80 to
  1.37).

The same paired protocol on a quiet 8-core x86 host gave spreads of typically 1 to 3 per cent (a typical cell: median
1.014, min 1.009, max 1.037). That is the difference between "cannot tell" and "can judge a 2 % gate". So the quiet host
is not optional, and when no quiet host is available the answer is "not assessed".

## The protocol

1. **Interleaved pairs.** The arms of one cell run back to back, in a rotating order, in each round. System noise that
   drifts slowly (thermal state, a neighbour's job) hits all arms of a round about equally.
2. **Several rounds.** At least three, at one and at four threads; nine, with an A/A control, for a four-thread cell
   whose gate margin is below the noise (see [Noise floor](#noise-floor-aa-control)).
3. **Median ratio, with min and max.** Per cell, the ratio of the two arms is computed per round, and the gate is judged
   on the median over the rounds. Min and max are reported so a reader can see the spread.
4. **Benchmark shape.** A 1M-key pre-populated map. Operations: `getHit`, `getMiss`, `computeIfAbsentHit` (each in two
   loop shapes, see [Loop shape and memory-level parallelism](#loop-shape-and-memory-level-parallelism)), `mixed90To10`
   (90 per cent reads, 10 per cent writes; two loop shapes too), `putExisting`, `putNew` (one insert of an absent key
   plus one remove). Set operations: `containsHit` and `containsMiss` (each in two loop shapes), `addNew`,
   `addExisting`, `removePresent`.
5. **Load header.** Every run records `/proc/loadavg` before and after and the load per round, in `header.txt`. Read the
   header first: a result of a paired run is only evidence for a gate if the 1-minute load average at the start is
   below 3.0. The benchmark's own threads raise load during a four-thread pass (to about 4); that is expected and does
   not invalidate the run. This is the rule of the paired runs; the time scorecard has its own, stricter one, in
   [The load rule of the time scorecard](#the-load-rule-of-the-time-scorecard).

The ratio convention: a ratio above 1 means the numerator arm is slower (average time per operation).

## The arms

| Arm | Implementation | What it is |
|-----|----------------|------------|
| `jdk` | JDK | the JDK's `java.util.concurrent.ConcurrentHashMap` (or `newKeySet()` for sets) |
| `extracted` | extracted | the verbatim extraction (the [reference oracle](../design/reference-oracle-and-local-modifications.md)) |
| `j4work` | j4work | the current map on the shared core |
| `set` | j4work | `ObjectConcurrentHashSet` (set suite) |
| `keyset` | j4work | j4work's own `newKeySet()` view (set suite) |

The `pretask` arm, the readable rewrite as it stood before the shared core was introduced, lives in the internal area of
the working repository; the recorded reports compare against it, and the gates against it below are judged there. It is
not built from this tree.

## Gates

| Comparison | Gate | Why |
|------------|------|-----|
| `j4work` / `pretask`, one thread | median at most 1.02 | the readable rewrite and the core must not cost anything measurable; judged on the **dependent** lookup shapes (including `mixed90To10Dependent`) and on the write operations |
| `j4work` / `pretask`, four threads | median at most 1.05 | contended cells are noisier; same operations |
| `j4work` / `pretask`, **tight** lookup shapes | reported, not gated | they measure memory-level parallelism, see below |
| original rewrite and extraction vs the JDK class | at most 1.05 per cell | the first parity expectation; see below |
| `set` / `jdk` contains (hit and miss), dependent shapes | at most 1.00 | a set with smaller nodes must not be slower to read |
| `set` / `jdk` add, remove | at most 1.05 | |
| bulk operations, `j4work` / `extracted` | at most 1.05 | set for the bulk-task collapse, which was attempted and backed out |

Validity rule of the paired gates (the time scorecard has its own, see
[The load rule of the time scorecard](#the-load-rule-of-the-time-scorecard)): a gate is assessed only at load1 below
3.0. Otherwise the result is reported "not assessed", never failed
and never relaxed. Eight-thread cells and the absolute comparison with the JDK class stay "not assessed" until measured
on a quiet host. (The first quiet-host run covered one and four threads.)

### Accepted exceptions

A gate is never widened. A cell that fails after the nine-round protocol is either reverted or recorded here, per cell,
with its measured cost and the mechanism, so a later change that removes the mechanism re-gates the cell at the
unchanged threshold.

| Cell | Measured | Mechanism | Decided |
|------|----------|-----------|---------|
| bulk `reduceKeys`, `threshold=max`, one thread, `j4work` / `extracted` | 1.070 (range 1.058 to 1.107) against 1.029 on the base tree, nine rounds with A/A control | the key-free core: every traversal casts the traverser's element node to the keyed node once per element, and key iteration does the least work per element, so the cast is visible there alone | kept, see [shared core by inheritance](../design/shared-core-by-inheritance.md) |

## The load rule of the time scorecard

The [time scorecard](scorecard/time/README.md) runs one segment per raw file and marks each segment assessed or not
assessed from three one-minute load readings that the runner records: the load before the first cell (`loadBefore`),
the highest load read after any cell (`maxLoad1`) and the load after the last cell (`loadAfter`). A segment is assessed
when the load before it is at most 1.0 and its highest load and its load after are at most its own threads plus 1.5.
The bounds are inclusive, and a reading that is missing makes the segment not assessed. A segment that is not assessed
keeps its numbers on the pages, as a smoke test and never as evidence. The paired gates above keep their own rule of
load1 below 3.0; the two are not the same rule and do not replace each other.

- **The own threads count in the load.** The benchmark's threads are runnable threads, so a segment of four threads
  raises the load by about four, and a fixed ceiling would fail every four-thread segment for the benchmark's own
  work. The own threads of a segment file are the most that run at once for any cell that file answers for: the
  cell's threads and, for a tail scenario, its untimed writers and its snapshotter, which run beside the timed thread.
  A plain one-thread segment has one, a plain four-thread segment four, and a file of the churn scenario under
  snapshots with three writers has five (one timed thread, three writers, one snapshotter). The 1.5 above that is what
  another program on the host may add.
- **The load before cannot count the own threads**, because nothing of the segment runs yet. At most 1.0 means the
  host was idle. A load before above 1.0 can be a foreign program, or it can be the previous segment's own threads
  still decaying out of the one-minute average, and the recorded readings cannot tell the two apart. The rule does not
  try: such a segment is not assessed either, and a later run of it can be.
- **The settle wait.** To make the load before meet the rule, `TimeSegmentRun` waits before it reads it: it polls the
  one-minute load every 5 seconds until it is at most 1.0, for at most `--settle-seconds` (default 600; 0 is no wait),
  and starts anyway when the bound expires, saying so in its log. A host with no `/proc/loadavg` is not waited for. The
  seconds it waited are in the raw header as `settleSeconds`; a raw file of an older run has none, which is not an
  error.

## The quiet-host runner

The benchmarks are shipped as one self-contained JMH jar that contains the arms' classes (`extracted` and the current
`j4work`), JMH, JOL and the paired runners. The `jdk` arm is the runtime the jar runs on. The quiet host
needs only a container runtime and the ability to pull a Java 21 runtime image; no Java is installed on it. The jar is
copied to the host, run in a Java 21 JRE container with the same paired protocol, and the results are fetched back into
`collections/verification/j4work-collections-benchmarks/results/remote/<host>/<timestamp>/<pass>/` (a directory a clean build does not touch):

- `header.txt`: host, suite, `/proc/loadavg` before and after, load per round;
- `console.txt`: the run's output;
- `<suite>-paired.txt`: medians, minima and maxima of the per-round ratios with the gate verdicts;
- `<suite>-paired-raw.json`: every score.

Suites are `chm`, `set`, `bulk`, `primitive-map` and `primitive-set`. The scripts and their options are
described on [scripts](../contributing/scripts.md).

## Running a suite by hand

The jar is built by `./mvnw -pl :j4work-collections-benchmarks -am package` and is
`collections/verification/j4work-collections-benchmarks/target/j4work-collections-benchmarks-<version>-benchmarks.jar`, where
`<version>` is the version of the root `pom.xml`; its main class is JMH's, so `java -jar <jar> -l` lists the JMH
benchmarks. The jar is all a quiet machine needs besides a Java 21 runtime. A paired suite runs from it, with the
results written to a directory of your choice:

    java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-<version>-benchmarks.jar \
        org.j4work.collections.benchmarks.cli.paired.PairedTool chm <rounds> <threads>      # for example: 3 1,4

The paired suites are the subcommands `chm`, `set`, `stored-instance`, `interface-call`, `primitive-stream`,
`primitive-collect`, `primitive-stream-vs-jdk`, `fastutil-adapter`, `fastutil-sorted-adapter`, `bulk`, `intmap`,
`primitive-map`, `primitive-set` and `skiplist-view-walk` of `PairedTool`, and they follow the same interleaved protocol
as the scripts. The optional arguments after the threads are the arms, the operations and `aa` for an A/A control, and a
`-` keeps the default of that position. Each run writes `<suite>-paired.txt`, with the medians, minima and maxima of the
per-round ratios and the gate verdicts, and `<suite>-paired-raw.json`, with every score, into the directory. Record
`/proc/loadavg` before and after the run next to them: a result is evidence for a gate only if the load is below the
bound of [the protocol](#the-protocol).

## The primitive suites

`primitive-map` and `primitive-set` (`bin/benchmarks-primitive-map-paired.sh`, `bin/benchmarks-primitive-set-paired.sh`;
classes `PrimitiveMapPairedRun` and `PrimitiveSetPairedRun`) compare j4work-collections' primitive maps and sets with
the JDK's boxed collections and with fastutil, Eclipse Collections and JCTools, with the same interleaved protocol. They
are kept apart, one results page each, because maps and sets are never compared on one page.

- **Map arms**: `jdk` (`ConcurrentHashMap<Integer,Integer>`), `j4work` (`IntIntConcurrentHashMap`), `fastutil`
  (`Int2IntOpenHashMap`), `eclipse` (`IntIntHashMap`), `jdkLong` (`ConcurrentHashMap<Long,Long>`), `j4workLong`
  (`LongLongConcurrentHashMap`) and `jctoolsLong` (`NonBlockingHashMapLong<Long>`, boxed values). The map holds one
  million entries, keys `i * 7919`, the value under a key is `i`; operations `getHit`, `getMiss`, `getHitDependent`,
  `getMissDependent`, `putOverwrite`, `putNew` (a fresh key per call, the map rebuilt before each iteration) and
  `addAndGet` (the counter).
- **Set arms**: `jdk` (`ConcurrentHashMap.newKeySet()` of `Integer`), `j4work` (`IntConcurrentHashSet`), `fastutil`
  (`IntOpenHashSet`), `eclipse` (`IntHashSet`), `jctools` (`NonBlockingSetInt`, a dense bit set), `jdkLong` and
  `j4workLong`. The set holds the elements 0 to 999,999; operations `containsHit`, `containsMiss`, the two dependent
  shapes, `addExisting`, `addNew` and `removePresent`.
- Every arm is driven with primitives; the JDK and JCTools arms box at each call, which is what their user pays.
  `fastutil` and `eclipse` are not concurrent and run at one thread only.
- **Expectation rows** (reported on the results page with a computed pass or fail, never a build gate):
  `j4work/jdk` and `j4workLong/jdkLong` at most 1.00 on every lookup cell and on `addAndGet` (maps), and
  `j4work/jdk` at most 1.00 on the contains cells (sets). Every other cell and pair is informational.
- The results pages are generated from the committed raw files, see
  [measurement presentation](../contributing/measurement-presentation.md): `bin/results-primitive.sh` runs `PairedResultsPage`
  over `data/experiments/raw/primitive-{map,set}-paired-raw.json` and the `header.txt` of the run.

## Loop shape and memory-level parallelism

A micro-benchmark measures a lookup inside a loop, and the loop decides what is measured. The shared core shows it:
the map on it is 15 to 17 per cent slower than the pre-core map on `getMiss` at one thread, with an
identical lookup, identical inlining, identical cache and TLB misses and about 7 more instructions per operation in the
compiled loop (70 against 77, register moves chosen by the compiler). The experiments are tabulated in
the [residual cost](../design/shared-core-by-inheritance.md#residual-cost) of the shared core.

Two loop shapes therefore measure two different things:

| Shape | The loop | What it measures |
|-------|----------|------------------|
| **tight** (`getHit`, `getMiss`, `computeIfAbsentHit`, `mixed90To10`, set `containsHit`, `containsMiss`) | the key is a random index with a constant bound, independent of the previous lookup | how many lookups the CPU can keep in flight. Consecutive lookups overlap their cache misses (memory-level parallelism, MLP); the time per lookup is set by how many iterations fit in the out-of-order window, so a few extra instructions per lookup change it even though the lookup itself is not slower. |
| **dependent** (the `...Dependent` operations) | the next key is computed from the result of the previous lookup | the latency of one lookup. For hits and for the mixed read-write operation the dependence is a data dependence (the value found or replaced, which equals the key, is unboxed to compute the next key). For misses and for sets the result is a null or a boolean, so the dependence is only on the outcome: a control dependence the CPU may speculate through. The shape still replaces the independent random index, and in measurements it behaves like a loop with a different bottleneck (about 46 ns against 63 ns for the tight miss loop), but it is not a proof that no lookups overlap. |

Why the gate judges the dependent shape: an application rarely issues thousands of independent lookups back to back with
nothing in between; a lookup that is on the critical path pays its latency, and the dependent shape measures that. The
tight shape is reported in a separate column labelled "MLP-sensitivity (not gated)" because it is the shape in which the
code under test and the compiler's register allocation are entangled: it moves with unrelated edits, in either
direction, and a source change that happens to restore the old instruction count would be luck, not a fix. The tight
numbers stay in every table so a reader sees the cost in the shape where it exists.

How to screen a change cheaply and without a quiet host: **instructions per operation** from JMH's `perfnorm` profiler
do not depend on the load of the machine (cycles and nanoseconds do). `bin/perfnorm-local.sh` prints instructions, L1,
last-level-cache and data-TLB misses per operation for the `extracted` and `j4work` arms of `ChmBenchmark.getMiss`.
Measured on 2026-11-07: about 70 instructions per operation for `pretask` and about 77 for `j4work`, with the same cache
and TLB misses (4.7, 2.6 and 2.0 per operation). An edit to `get` that does not move the instruction count will not move
the tight ratio; one that does is then judged on the quiet host. The count also catches a cost that no loop shape would
show: replacing the hand-written key comparison by `Objects.equals` left the dependent cells unchanged and added 17
instructions to a tight `computeIfAbsentHit` (type-profile pollution, see the [glossary](../glossary.md)). The tool
needs Linux `perf` and `kernel.perf_event_paranoid` at most 1.

## Results

- [Map, loop shapes, 2026-11-07](experiments/results-2026-11-07-chm-loop-shapes.md) (supersedes the gate
  columns of the first run)
- [Set, loop shapes, 2026-11-07](experiments/results-2026-11-07-set-loop-shapes.md)
- [Map, 2026-11-06](experiments/results-2026-11-06-chm.md)
- [Set, 2026-11-07](experiments/results-2026-11-07-set.md)
- [Primitive maps, 2026-11](experiments/results-2026-11-primitive-maps.md) and
  [primitive sets, 2026-11](experiments/results-2026-11-primitive-sets.md), generated from the committed raw
  data
- [Open classes, maps, 2026-11-25](experiments/results-2026-11-open-classes-maps.md) and
  [open classes, sets, 2026-11-25](experiments/results-2026-11-open-classes-sets.md): old build against new
- [Generic map writes, allocation, 2026-11-23](experiments/results-2026-11-23-generic-write-allocation.md): bytes per
  operation of the writes of the generic map
- [Stored-instance operations, 2026-12-05](experiments/results-2026-12-05-stored-instance.md): the three operations
  of the generic set that hand back the stored instance against the boolean operations, time and allocation
- [Stored-instance removal, 2026-12-06](experiments/results-2026-12-06-stored-instance-removal.md): the removal
  that hands back the stored instance, measured again without its update record, time and allocation
- [What a call through an interface costs, 2026-12-08](experiments/results-2026-12-08-interface-call.md): the map and
  the set called through the interface and through the class, time
- [What a stream costs against the iterator, 2026-12-10](experiments/results-2026-12-10-primitive-stream.md): the sum
  of a set and of a map by iterator, `forEach`, stream and parallel stream, time
- [Where the cost of a sequential stream goes, 2026-12-10](experiments/results-2026-12-10-primitive-stream-cost.md): the
  sum of a set, of map values and of the JDK's set by iterator, `forEach`, spliterator and stream, time
- [What collecting into a concurrent map costs, 2026-12-11](experiments/results-2026-12-11-primitive-collect.md): the
  collectors of an int-to-long map against the JDK's `toConcurrentMap` and a loop of `put`, time
- [A primitive stream against the JDK's boxed stream, 2026-12-11](experiments/results-2026-12-11-primitive-stream-vs-jdk.md):
  a sequential sum over the unboxed stream of an int set against the boxed stream of the JDK's set, time
- [Eclipse Collections adapters, 2026-12-05](experiments/results-2026-12-05-eclipse-adapters.md): the int-to-int
  adapter against the map it is built on, and the allocation per operation of the twelve adapters
- [fastutil adapters, 2026-12-08](experiments/results-2026-12-08-fastutil-adapters.md): the int-to-int fastutil
  adapter against the map it is built on and against fastutil's synchronized map, and the allocation per operation of
  the twelve adapters
- [Sorted fastutil adapters, 2027-01-01](experiments/results-2027-01-01-fastutil-sorted-adapters.md): the long-to-long
  sorted map and the long sorted set against the skip list they are built on and against fastutil's synchronized tree,
  time
- [Space scorecard: maps](scorecard/space/maps/README.md) and [sets](scorecard/space/sets/README.md)

Result pages are append-only and dated. A new run is a new page; an old page is never rewritten, only linked from a
newer one that supersedes it.

## Noise floor: A/A control

A gate is only meaningful if its margin is larger than the noise of the cell it judges. We measure that noise with an
**A/A control**: the incumbent arm against a second fork of the same jar, interleaved exactly like a real pair
(the paired suite of the maps with `getHitDependent`, four threads, nine rounds, the arms `pretask,j4work,jdk` and
`aa`; the twins are reported as `pretask/pretask` and `jdk/jdk`, for sets `jdk/jdk` and `set/set`). The pretask arm of
that run is kept in the internal area of the working repository; the public suite of the maps runs the same control
with the arms `j4work,jdk,extracted` and `aa`, reported as `extracted/extracted` and `jdk/jdk`. The spread of
the A/A ratios over the rounds is the noise floor of that cell under this method; the rule behind it is that a parity
threshold on a non-deterministic producer is only meaningful once the incumbent has been measured against itself.

Numbers, four threads, 9 rounds, median [min, max] of the per-round ratio of two forks of the same arm
([run 3 of the map](experiments/results-2026-11-07-chm-loop-shapes.md#result-of-run-3) and
[of the set](experiments/results-2026-11-07-set-loop-shapes.md#result-of-run-3)):

| cell | A/A pair | median [min, max] | half-spread (max - min) / 2 | gate margin |
|---|---|--:|--:|--:|
| `getHitDependent` | `pretask/pretask` | 1.039 [0.956, 1.132] | 0.088 | 0.05 |
| `getHitDependent` | `jdk/jdk` | 1.011 [0.846, 1.155] | 0.155 | n/a |
| `containsMissDependent` | `jdk/jdk` | 0.976 [0.919, 1.112] | 0.097 | 0.00 |
| `containsMissDependent` | `set/set` | 0.976 [0.909, 1.134] | 0.113 | n/a |

Reading it: at four threads a single round of a latency-bound cell is uncertain by about plus or minus 0.09 to 0.15,
which is larger than the gate margins of 0.05 (`getHitDependent`) and 0.00 (`containsMissDependent`). Three rounds
cannot decide such a cell: in run 2 the same two cells gave 1.052 and 1.030, in run 3 (9 rounds) 1.008 and 0.957, both
within their gates. At one thread the cells are tighter (typical spreads of 1 to 3 per cent in the earlier runs; the A/A
control has not been run there).

The rule we apply to a four-thread latency cell, written before the run in the results pages: it passes if its 9-round
median is within the gate; if the median is over the gate by less than the A/A half-spread it is recorded as "within the
noise floor, passes, gate margin below the measurement floor at 4 threads"; if it is over by more, it fails and the gate
stays. Gates are not widened to fit the noise.

## One fork per arm

Each cell of the paired runner is its own JMH run with one fork and one arm, so every arm of every round runs in a fresh
JVM and no call site is shared between arms. The code, the inlining output and the per-round data confirm it: the
slow arm of the first quiet-host run was slow whether it ran first, second, third or last. See
the first row of the table in the
[residual cost](../design/shared-core-by-inheritance.md#residual-cost) of the shared core.

## What this means for the code

- Do not quote a parity number from a loaded host as evidence. Quote it as a smoke test, with the load.
- A performance claim on a result page names the run directory, the host class, the load header and the rounds.
- A change that touches a hot path is measured with the paired protocol on the quiet host before merge, or the PR says
  "not assessed".
- A loop is part of the measurement: when a ratio is odd, change the loop shape and count instructions per operation
  before suspecting the code.
- A result page presents its numbers as charts first and a reference table below, in decimal multiples, as
  [measurement presentation](../contributing/measurement-presentation.md) states.
