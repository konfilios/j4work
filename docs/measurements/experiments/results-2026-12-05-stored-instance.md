# Results: do the stored-instance operations of the generic set cost more? 2026-12-05

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-05 on a quiet host: 3 rounds of every operation and 9 rounds of the removal, at 1 and 4 threads,
and the allocation per operation of five cells. The result is that the stored-instance operations cost the same as the
boolean operations beside them on 11 of the 12 compared cells, and that the removal at 4 threads costs 1.056 of the
boolean removal and allocates 24 B more per operation there.

**The question.** `ObjectConcurrentHashSet` has three protected operations, reached through a subclass, that hand back
the instance the set stores: `findElement`, `addElementOrGet` and `removeElementAndGet`. They let a caller keep one
canonical instance per value. Do they cost more than the boolean operations beside them, `contains`, `add` and
`remove`?

**The answer.** (1) Eleven of the twelve compared cells are within 1.05 of the boolean operation. The twelve are six
operations (`addNew`, `addPresent`, `findHit`, `findMiss`, `findMissDependent`, `removePresent`) at 1 and 4 threads. (2)
The twelfth, the removal at 4 threads, is over the limit: 1.056 (1.045 to 1.064 over nine rounds), where the boolean arm
measured against itself gives 1.002 (0.992 to 1.020). At 1 thread the removal is 1.005. The three-round run printed
1.054 for the same cell, and the nine-round run is the one that judges it. (3) `findHitDependent`, 1.80 at 1 thread and
1.83 at 4, is not a like-for-like cell and is not compared against 1.05. (4) The arm `stored/jdk`, the same pool built
on `java.util.concurrent.ConcurrentHashMap`, is reported as the suite prints it.

**What is measured and what is inferred.** Measured is the time per operation of each arm, as the median of the
per-round ratios, and the allocation per operation, `gc.alloc.rate.norm` of JMH's `gc` profiler, with the number of
collections and the time they took. At 4 threads the removal that returns the instance allocates 48.0 B per operation
against 24.0 B for the boolean removal, and 12 collections of 204 ms in total against 7 of 106 ms over the ten measured
seconds. At 1 thread both arms allocate 24.0 B. Adding a new element allocates 24.0 B in both arms at both thread
counts, and adding a present element allocates nothing measurable in either arm at 4 threads. That the extra 24 B are
the update record that the locked section hands back is an inference from their size, not the result of an allocation
profile. Why the extra object survives only at 4 threads is not known.

**What the dependent find measures.** In `findHitDependent` the instance found computes the next index. That is a
data dependence between lookups that a boolean result cannot give: the lookups of the boolean arm overlap in the
processor and those of the stored arm cannot. The ratio of 1.80 and 1.83 is the cost of that dependence, not of the
operation, and the suite reports it as MLP-sensitivity, not gated.

## Setup

- **Benchmark.** `StoredInstanceBenchmark` of the public module `verification/j4work-collections-benchmarks`, over a
  set of 1,000,000 pre-populated elements (the integers 0 to 999,999, boxed once), pre-sized for twice that
  population; the absent elements are the million above. The shapes are those of the boolean set benchmark.
- **Arms.** The parameter `impl` has three values. `set` answers through the boolean operations of the generic set,
  `stored` through the three protected operations, and `jdk` is a `ConcurrentHashMap` used as a pool of instances. A
  ratio `a/b` is the time per operation of `a` over that of `b`, so a ratio above 1 means `a` is slower. The control
  `set/set` is the `set` arm against a second fork of itself.
- **Operations.** `findHit` and `findMiss` look up a present and an absent element. `findHitDependent` and
  `findMissDependent` chain the lookups: the next index depends on the instance found for a hit, and on whether one was
  found for a miss. `addPresent` asks for a present element and changes nothing. `addNew` adds an absent element and
  removes it again, and `removePresent` removes a present element and adds it back, so both leave the size unchanged.
- **Limit.** The expectation is that `stored/set` is at most 1.05 on every operation but `findHitDependent`, judged on
  the median of the rounds. It is reported, not a build gate.
- **Runs.** All on 2026-12-05, each valid because its first load1 is below 3.0.
  - `20261205T172543Z`, 3 rounds, 1 and 4 threads, all operations. Load average before 0.75 2.25 2.39, after
    3.85 2.99 2.62. The host's load rose to 3.8 during the first round and stayed there. Raw files:
    [header](../../../data/experiments/raw/stored-instance-header.txt),
    [table](../../../data/experiments/raw/stored-instance-paired.txt),
    [rounds](../../../data/experiments/raw/stored-instance-paired-raw.json).
  - `20261205T185115Z`, 9 rounds, 1 and 4 threads, `removePresent` with the control `set/set`. Load average before
    0.70 1.97 2.16, after 3.19 2.75 2.45. Raw files: [header](../../../data/experiments/raw/stored-instance-9-rounds-header.txt),
    [table](../../../data/experiments/raw/stored-instance-9-rounds-paired.txt),
    [rounds](../../../data/experiments/raw/stored-instance-9-rounds-paired-raw.json).
  - Five runs of the `gc` profiler, one thread count and one operation each, both arms `set` and `stored`, 1 fork of 5
    warm-up and 10 measured iterations of one second. Headers: `20261205T224814Z` (`removePresent`, 4 threads, load
    average before 0.88 1.44 1.16, after 2.18 1.71 1.26,
    [header](../../../data/experiments/raw/stored-instance-gc-removePresent-4-threads-header.txt)); `20261205T224942Z`
    (`removePresent`, 1 thread, 0.98 1.46 1.20, after 0.96 1.40 1.19,
    [header](../../../data/experiments/raw/stored-instance-gc-removePresent-1-threads-header.txt)); `20261205T225032Z`
    (`addNew`, 1 thread, 0.81 1.35 1.18, after 1.01 1.34 1.18,
    [header](../../../data/experiments/raw/stored-instance-gc-addNew-1-threads-header.txt)); `20261205T225120Z`
    (`addNew`, 4 threads, 0.78 1.28 1.16, after 2.27 1.60 1.27,
    [header](../../../data/experiments/raw/stored-instance-gc-addNew-4-threads-header.txt)); `20261205T225209Z`
    (`addPresent`, 4 threads, 1.92 1.54 1.26, after 2.69 1.78 1.35,
    [header](../../../data/experiments/raw/stored-instance-gc-addPresent-4-threads-header.txt)).
- **Data.** The tables of the paired runs are the printed output of the suite, kept with their rounds. The figures of
  table 4 are the summary lines of JMH's `gc` profiler of each run id, `gc.alloc.rate.norm`, `gc.count` and `gc.time`;
  they are recorded in the [transcription](../../../data/experiments/results-2026-12-05-stored-instance.json) and the
  full console output is not committed. The cells that show `≈ 10⁻³` are what the profiler prints for an allocation
  below a thousandth of a byte. Libraries and benchmark classes are the same in all runs.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes. The paired tables come from
  `bin/benchmarks-stored-instance-paired.sh 3 1,4` and, for the nine rounds of the removal with the control,
  `bin/benchmarks-stored-instance-paired.sh 9 1,4 - removePresent aa`. The allocation of a cell comes from
  `java -jar j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar StoredInstanceBenchmark.removePresent
  -p impl=stored -t 4 -prof gc -f 1 -wi 5 -i 10 -w 1s -r 1s`, run once with `-p impl=set`. The ratios and the bytes per
  operation, not the absolute times, are what should come out again.

## Three rounds, every operation

Median [min, max] of the per-round ratios. A ratio below 1 means the numerator is faster. The gate column is the
verdict of the three-round run; the verdict on the removal at 4 threads is given by the nine rounds below.

### Table 1: gated cells, three rounds

![stored / set by operation, 1 thread: 6 bars, from 0.991× (findMissDependent) to 1.01× (removePresent)](figures/results-2026-12-05-stored-instance-t0-stored-set-1t.svg)

![stored / jdk by operation, 1 thread: 6 bars, from 0.712× (addPresent) to 0.990× (addNew)](figures/results-2026-12-05-stored-instance-t0-stored-jdk-1t.svg)

![stored / set by operation, 4 threads: 6 bars, from 0.971× (findMissDependent) to 1.05× (removePresent)](figures/results-2026-12-05-stored-instance-t0-stored-set-4t.svg)

![stored / jdk by operation, 4 threads: 6 bars, from 0.735× (addPresent) to 1.06× (findMissDependent)](figures/results-2026-12-05-stored-instance-t0-stored-jdk-4t.svg)

| operation | threads | stored/set | stored/jdk | gate on stored/set |
|---|--:|--:|--:|---|
| addNew | 1 | 0.999 [0.987, 1.027] | 0.990 [0.988, 1.003] | ok (<= 1.05) |
| addNew | 4 | 1.015 [1.008, 1.017] | 0.979 [0.976, 0.988] | ok (<= 1.05) |
| addPresent | 1 | 0.994 [0.977, 1.008] | 0.712 [0.711, 0.723] | ok (<= 1.05) |
| addPresent | 4 | 0.997 [0.995, 0.999] | 0.735 [0.734, 0.746] | ok (<= 1.05) |
| findHit | 1 | 1.007 [0.998, 1.010] | 0.988 [0.980, 0.991] | ok (<= 1.05) |
| findHit | 4 | 1.001 [1.000, 1.006] | 0.992 [0.983, 0.996] | ok (<= 1.05) |
| findMissDependent | 1 | 0.991 [0.964, 1.037] | 0.988 [0.951, 1.003] | ok (<= 1.05) |
| findMissDependent | 4 | 0.971 [0.915, 1.037] | 1.056 [1.003, 1.146] | ok (<= 1.05) |
| findMiss | 1 | 0.998 [0.980, 1.019] | 0.911 [0.904, 0.922] | ok (<= 1.05) |
| findMiss | 4 | 1.006 [0.997, 1.012] | 0.928 [0.923, 0.929] | ok (<= 1.05) |
| removePresent | 1 | 1.010 [1.007, 1.024] | 0.987 [0.979, 0.989] | ok (<= 1.05) |
| removePresent | 4 | 1.054 [1.049, 1.068] | 1.041 [1.034, 1.043] | OVER (> 1.05) |

### Table 2: findHitDependent, three rounds (MLP-sensitivity, not gated)

The like-for-like comparison does not exist for this operation, as explained above; the suite prints the ratios and
marks them as not gated.

![stored / set by operation, 1 thread: 1 bars, from 1.80× (findHitDependent) to 1.80× (findHitDependent)](figures/results-2026-12-05-stored-instance-t1-stored-set-1t.svg)

![stored / jdk by operation, 1 thread: 1 bars, from 0.892× (findHitDependent) to 0.892× (findHitDependent)](figures/results-2026-12-05-stored-instance-t1-stored-jdk-1t.svg)

![stored / set by operation, 4 threads: 1 bars, from 1.83× (findHitDependent) to 1.83× (findHitDependent)](figures/results-2026-12-05-stored-instance-t1-stored-set-4t.svg)

![stored / jdk by operation, 4 threads: 1 bars, from 1.06× (findHitDependent) to 1.06× (findHitDependent)](figures/results-2026-12-05-stored-instance-t1-stored-jdk-4t.svg)

| operation | threads | stored/set | stored/jdk | gate on stored/set |
|---|--:|--:|--:|---|
| findHitDependent | 1 | 1.800 [1.791, 1.846] | 0.892 [0.866, 0.892] | MLP-sensitivity (not gated) |
| findHitDependent | 4 | 1.833 [1.792, 1.931] | 1.056 [1.039, 1.131] | MLP-sensitivity (not gated) |

## Nine rounds of the removal

### Table 3: removePresent, nine rounds, with the control set/set

The control is the `set` arm against a second fork of itself. At 4 threads it ranges from 0.992 to 1.020, and the
ratio of the stored arm from 1.045 to 1.064: the median of 1.056 is above the limit and above anything the control
produces.

![stored / set by operation, 1 thread: 1 bars, from 1.00× (removePresent) to 1.00× (removePresent)](figures/results-2026-12-05-stored-instance-t2-stored-set-1t.svg)

![stored / jdk by operation, 1 thread: 1 bars, from 0.990× (removePresent) to 0.990× (removePresent)](figures/results-2026-12-05-stored-instance-t2-stored-jdk-1t.svg)

![set / set by operation, 1 thread: 1 bars, from 1.00× (removePresent) to 1.00× (removePresent)](figures/results-2026-12-05-stored-instance-t2-set-set-1t.svg)

![stored / set by operation, 4 threads: 1 bars, from 1.06× (removePresent) to 1.06× (removePresent)](figures/results-2026-12-05-stored-instance-t2-stored-set-4t.svg)

![stored / jdk by operation, 4 threads: 1 bars, from 1.05× (removePresent) to 1.05× (removePresent)](figures/results-2026-12-05-stored-instance-t2-stored-jdk-4t.svg)

![set / set by operation, 4 threads: 1 bars, from 1.00× (removePresent) to 1.00× (removePresent)](figures/results-2026-12-05-stored-instance-t2-set-set-4t.svg)

| operation | threads | stored/set | stored/jdk | set/set | gate on stored/set |
|---|--:|--:|--:|--:|---|
| removePresent | 1 | 1.005 [0.986, 1.021] | 0.990 [0.980, 1.006] | 1.001 [0.976, 1.026] | ok (<= 1.05) |
| removePresent | 4 | 1.056 [1.045, 1.064] | 1.050 [1.027, 1.062] | 1.002 [0.992, 1.020] | OVER (> 1.05) |

## Allocation per operation

### Table 4: bytes per operation and collections of the profiler runs

For each cell the table gives the allocation per operation (`gc.alloc.rate.norm`), the number of collections
(`gc.count`) and the time of the collections (`gc.time`) of ten measured iterations of one second, one fork, as JMH's
`gc` profiler prints them. `addPresent` at 1 thread was not profiled, and `addPresent` allocates too little at 4 threads
for the profiler to print a collection time.

| operation | threads | arm | bytes per operation | collections | collection time (ms) |
|---|--:|---|--:|--:|--:|
| removePresent | 4 | set | 24.001 | 7 | 106 |
| removePresent | 4 | stored | 47.970 | 12 | 204 |
| removePresent | 1 | set | 24.003 | 7 | 79 |
| removePresent | 1 | stored | 24.003 | 7 | 79 |
| addNew | 1 | set | 24.002 | 5 | 7 |
| addNew | 1 | stored | 24.002 | 5 | 7 |
| addNew | 4 | set | 24.001 | 19 | 19 |
| addNew | 4 | stored | 24.001 | 19 | 18 |
| addPresent | 4 | set | ≈ 10⁻³ | ≈ 0 | - |
| addPresent | 4 | stored | ≈ 10⁻³ | ≈ 0 | - |
