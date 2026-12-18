# Results: the stored-instance removal without the update record, 2026-12-06

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-06 on a quiet host: 9 rounds of the removal at 1 and 4 threads with a control, and the allocation
per operation at both thread counts. The result is that the removal that hands back the stored instance costs the same
as the boolean removal at both thread counts, 1.008 of it, and allocates the same 24 B per operation.

**The question.** The [stored-instance results of 2026-12-05](results-2026-12-05-stored-instance.md) found one cell over
the limit: `removeElementAndGet` at 4 threads cost 1.056 of the boolean `remove` and allocated 48 B per operation
where the boolean removal allocated 24 B. That page inferred from the size that the extra object was the update record
which the locked section handed back. The removal was then changed so that the locked section hands back the removed
instance itself and creates no record. Does the removal now cost and allocate what the boolean removal does?

**The answer.** (1) At 4 threads the removal is 1.008 of the boolean removal (0.985 to 1.022 over nine rounds), where
the boolean arm measured against itself gives 0.998 (0.985 to 1.020). At 1 thread it is 1.008 (0.986 to 1.022), control
0.995. Both cells are within the limit of 1.05 and inside the range of the control. (2) Both arms allocate 24.0 B per
operation at 1 thread and at 4 threads. (3) The inference of the earlier page is confirmed by the change: with the
record gone from the removal, the extra 24 B are gone.

**What it supersedes.** This page supersedes the cell `removePresent` at 4 threads of table 1 and table 3 of the
[results of 2026-12-05](results-2026-12-05-stored-instance.md), and the rows of `removePresent` of its table 4. The other
cells of that page were not measured again; the operations they measure were not changed.

**What is measured and what is inferred.** Measured is the time per operation of each arm, as the median of the
per-round ratios, and the allocation per operation, `gc.alloc.rate.norm` of JMH's `gc` profiler, with the number of
collections and the time they took. Why the record survived only at 4 threads in the earlier build was not measured and
is still not known; the removal no longer depends on it.

## Setup

- **Benchmark.** `StoredInstanceBenchmark.removePresent` of the public module
  `verification/j4work-collections-benchmarks`: a present element is removed and added back, over a set of 1,000,000
  elements, each thread on elements of its own. The arms, the ratios and the limit are those of the
  [results of 2026-12-05](results-2026-12-05-stored-instance.md): `set` answers through the boolean operations, `stored`
  through the operations that hand back the stored instance, `jdk` is a `ConcurrentHashMap` used as a pool, and
  `stored/set` is expected to be at most 1.05, judged on the median of the rounds.
- **Runs.** All on 2026-12-06, each valid because its first load1 is below 3.0.
  - `20261206T114250Z`, 9 rounds, 1 and 4 threads, with the control `set/set`. Load average before 0.98 2.38 2.36,
    after 2.87 2.60 2.49. Raw files:
    [header](../../../data/experiments/raw/stored-instance-removal-9-rounds-header.txt),
    [table](../../../data/experiments/raw/stored-instance-removal-9-rounds-paired.txt),
    [rounds](../../../data/experiments/raw/stored-instance-removal-9-rounds-paired-raw.json).
  - Two runs of the `gc` profiler, both arms, 1 fork of 5 warm-up and 10 measured iterations of one second:
    `20261206T115752Z` at 1 thread (load average before 0.85 2.03 2.29, after 0.89 1.90 2.24,
    [header](../../../data/experiments/raw/stored-instance-removal-gc-1-threads-header.txt)) and `20261206T115842Z` at
    4 threads (before 0.82 1.85 2.22, after 2.14 2.06 2.28,
    [header](../../../data/experiments/raw/stored-instance-removal-gc-4-threads-header.txt)).
- **Data.** Table 1 is the printed output of the suite, kept with its rounds. The figures of table 2 are the summary
  lines of JMH's `gc` profiler of each run id, `gc.alloc.rate.norm`, `gc.count` and `gc.time`; they are recorded in the
  [transcription](../../../data/experiments/results-2026-12-06-stored-instance-removal.json) and the full console output
  is not committed.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes. Table 1 comes from
  `bin/benchmarks-stored-instance-paired.sh 9 1,4 - removePresent aa`. The allocation of a cell comes from
  `java -jar j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar StoredInstanceBenchmark.removePresent
  -p impl=stored -t 4 -prof gc -f 1 -wi 5 -i 10 -w 1s -r 1s`, run once with `-p impl=set` and once with `-t 1`. The
  ratios and the bytes per operation, not the absolute times, are what should come out again.

## Nine rounds of the removal

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower. The control is the `set` arm
against a second fork of itself.

### Table 1: removePresent, nine rounds, with the control set/set

![stored / set by operation, 1 thread: 1 bars, from 1.01× (removePresent) to 1.01× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-stored-set-1t.svg)

![stored / jdk by operation, 1 thread: 1 bars, from 0.993× (removePresent) to 0.993× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-stored-jdk-1t.svg)

![set / set by operation, 1 thread: 1 bars, from 0.995× (removePresent) to 0.995× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-set-set-1t.svg)

![stored / set by operation, 4 threads: 1 bars, from 1.01× (removePresent) to 1.01× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-stored-set-4t.svg)

![stored / jdk by operation, 4 threads: 1 bars, from 1.00× (removePresent) to 1.00× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-stored-jdk-4t.svg)

![set / set by operation, 4 threads: 1 bars, from 0.998× (removePresent) to 0.998× (removePresent)](figures/results-2026-12-06-stored-instance-removal-t0-set-set-4t.svg)

| operation | threads | stored/set | stored/jdk | set/set | gate on stored/set |
|---|--:|--:|--:|--:|---|
| removePresent | 1 | 1.008 [0.986, 1.022] | 0.993 [0.974, 1.000] | 0.995 [0.976, 1.022] | ok (<= 1.05) |
| removePresent | 4 | 1.008 [0.985, 1.022] | 1.001 [0.985, 1.006] | 0.998 [0.985, 1.020] | ok (<= 1.05) |

## Allocation per operation

For each cell the table gives the allocation per operation (`gc.alloc.rate.norm`), the number of collections
(`gc.count`) and the time of the collections (`gc.time`) of ten measured iterations of one second, one fork, as JMH's
`gc` profiler prints them. The 24 B that both arms allocate are the node of the element that is added back.

### Table 2: removePresent, by thread count and arm

![Table 2: removePresent, by thread count and arm: bytes allocated per operation by arm, 1 thread: 2 bars, from 24.0 B (removePresent, set) to 24.0 B (removePresent, set)](figures/results-2026-12-06-stored-instance-removal-t1-allocation-1t.svg)

![Table 2: removePresent, by thread count and arm: bytes allocated per operation by arm, 4 threads: 2 bars, from 24.0 B (removePresent, set) to 24.0 B (removePresent, set)](figures/results-2026-12-06-stored-instance-removal-t1-allocation-4t.svg)

| operation | threads | arm | bytes per operation | collections | collection time (ms) |
|---|--:|---|--:|--:|--:|
| removePresent | 1 | set | 24.003 | 7 | 78 |
| removePresent | 1 | stored | 24.003 | 7 | 78 |
| removePresent | 4 | set | 24.001 | 7 | 105 |
| removePresent | 4 | stored | 24.001 | 6 | 93 |
