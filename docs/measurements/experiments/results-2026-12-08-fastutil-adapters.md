# Results: does the fastutil adapter cost time, and what do the adapters allocate? 2026-12-08

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-08 on a quiet host: the time of the first fastutil adapter, the int-to-int map through fastutil's
interface `Int2IntMap`, against the map it is built on (3 rounds of every operation, 9 rounds of five of them, and 9
rounds of two of them with a mechanism arm built from an experiment commit), and the allocation per operation of the
twelve adapters. The result is that the adapter is within 1.05 of `IntIntConcurrentHashMap` on 17 of the 22 compared
cells, that `getMiss` is over the limit at both thread counts by the cost of calling through the interface, that
`getMissDependent` at both thread counts and `removeThenPut` at one thread are over the limit for a reason that the
measurement does not establish, and that every adapter method allocates what the method of the class beneath it
allocates.

**The question.** Two questions. First, does `FastutilInt2IntConcurrentHashMap`, called through fastutil's own
vocabulary (`Int2IntMap`), cost more than 1.05 times the time of `IntIntConcurrentHashMap`, the map it is built on, on
the same operation, at one and at four threads? Second, what does an operation of each adapter family allocate?

**The answer.** (1) `fastutilAdapter/j4work`, the adapter divided by `IntIntConcurrentHashMap`, is within 1.05 on 17 of
the 22 judged cells: eleven operations at two thread counts (`compute` is not run for the fastutil arms, because
fastutil has no primitive form of it). The five cells over the limit are `getMiss` at one thread (1.083 [1.061, 1.092])
and at four (1.061 [1.051, 1.072]), `getMissDependent` at one thread (1.056 [1.043, 1.089]) and at four (1.052 [1.009,
1.095]), and `removeThenPut` at one thread (1.091 [1.062, 1.101]). `replace` and `replaceIfEqual`, which print over the
limit at one thread and at four in the three-round run, are within 1.05 in the nine-round run. The cells are recorded as
over the limit and are not counted as a pass; the limit stays 1.05. (2) The cost of `getMiss` is the call through the
interface `Int2IntMap`: the arm `fastutilAdapterDirect`, the same class held by its own type, is at 0.997 [0.979, 1.017]
and 0.995 [0.982, 0.998] of `IntIntConcurrentHashMap`, while `fastutilAdapter/fastutilAdapterDirect` is 1.084 and 1.070.
The same effect is measured on the [Eclipse adapter](results-2026-12-05-eclipse-adapters.md#the-mechanism-of-getmiss)
and on [the interface call](results-2026-12-08-interface-call.md). (3) `removeThenPut` at one thread and
`getMissDependent` are not the interface call: the direct arm shows 1.082 [1.051, 1.180] on `removeThenPut` at one
thread and 1.045 [1.019, 1.069] on `getMissDependent` at one thread. The mechanism is not established. One candidate was
measured and ruled out: in a run built from an experiment commit in which the field of the adapter that holds the
default return value was not volatile, the direct arm stayed at 1.076 [1.052, 1.101] on `removeThenPut` and at 1.054
[1.022, 1.067] on `getMissDependent` at one thread. The Eclipse adapter measured 0.993 on `removeThenPut` at one thread
(see [its page](results-2026-12-05-eclipse-adapters.md)). (4) Against fastutil's own map behind its synchronized wrapper
(`Int2IntMaps.synchronize` over `Int2IntOpenHashMap`), the adapter takes 0.083 to 0.370 of the wrapper's time at four
threads on every judged cell. At one thread the wrapper is the faster one on the seven write operations (the adapter
takes 1.3 to 2.2 times as long) and on `getHitDependent` (1.741), the two are equal on `getHit` (0.996), and the wrapper
is the slower one on the two miss lookups (0.879 and 0.797). For a map that one thread uses at a time, fastutil's own
map is the better choice; the adapter is for a map that several threads share. (5) The adapter methods allocate nothing
measurable on `get`, `contains`, `addTo`, `merge`, `putIfAbsent` of a present key and the overwriting `put` of the
int-int map. A removal followed by a put allocates 32 B on the primitive-keyed maps and 24 B on the int set, which is
the new node; `computeIfPresent` of the int-object map allocates 16 B, the overwriting `put` of the object-object map 24
B, and the three operations on a present key of the object-keyed classes that look the key up by its object
(`putIfAbsent` of the map, `add` and `addOrGet` of the set) about 1.46 B. No limit was set on allocation, and nothing on
it is judged.

**What is measured and what is inferred.** Measured is the time per operation of each arm, as the median of the
per-round ratios with the minimum and the maximum, and the allocation per operation, `gc.alloc.rate.norm` of JMH's `gc`
profiler. The cost of `getMiss` is measured with a third arm: `fastutilAdapterDirect` calls the same class through its
own type and is at parity with `IntIntConcurrentHashMap`, so the cost is the call through the interface type in the
benchmark arm. For `removeThenPut` and `getMissDependent` the same arm is not at parity, so the interface call does not
account for them; the run with the default return value field not volatile removes one candidate and leaves the cells
where they were. What the cause is, the measurements do not say.

## Setup

- **Benchmarks.** The paired suite `fastutil-adapter` of the public module `verification/j4work-collections-benchmarks`
  has three arms: `j4work` is `IntIntConcurrentHashMap`, `fastutilAdapter` is `FastutilInt2IntConcurrentHashMap` behind
  `Int2IntMap`, and `fastutilSynchronized` is fastutil's own `Int2IntOpenHashMap` behind `Int2IntMaps.synchronize`. The
  arm `fastutilAdapterDirect`, used in two runs, is the adapter held by its concrete class. The loops are those of the
  benchmark of the primitive maps. The increment of the counter operation is `mergeInt(key, 1, sum)` through the
  interface for `fastutilAdapter` and `fastutilSynchronized`, and `addTo` for `fastutilAdapterDirect`. Threads are 1 and
  4, with one fork per arm and round, interleaved. A ratio `a/b` is the time per operation of `a` over that of `b`, so a
  ratio above 1 means `a` is slower. The control `j4work/j4work` is `IntIntConcurrentHashMap` against a second fork of
  itself, so its range is the noise of the cell. The allocation comes from the benchmark classes
  `FastutilMapAdapterAllocationBenchmark` and `FastutilSetAdapterAllocationBenchmark`, one thread, `-prof gc`.
- **Limit.** The expectation is that `fastutilAdapter/j4work` is at most 1.05 on every operation, judged on the median
  of the rounds. It is reported, not a build gate. `fastutilAdapter/fastutilSynchronized` is information only.
- **Judged cells.** The five operations of the nine-round run (`getMiss`, `getMissDependent`, `removeThenPut`,
  `replace`, `replaceIfEqual`) are judged on that run, every other operation on the three-round run.
- **Not run.** The operation `compute` for `fastutilAdapter` and `fastutilSynchronized`, because fastutil has no
  primitive form of it; the run prints it as "not run" and its control row is not listed in the tables.
- **Runs.** All on 2026-12-08 on the same quiet host, each valid because its first load1 is below 3.0, except the
  allocation run. The libraries and the benchmark classes are the same in all runs but one: the run of the experiment
  commit differs in one line of the adapter, below.
  - `20261208T213519Z`, `fastutil-adapter`, all operations, 3 rounds. Load average before 1.44 1.92 2.03, after 3.98
    3.32 2.76. Used for: the six operations that the nine-round run does not repeat.
  - `20261208T222728Z`, `fastutil-adapter`, `getMiss`, `getMissDependent`, `removeThenPut`, `replace`, `replaceIfEqual`,
    with the arm `fastutilAdapterDirect` and the control, 9 rounds. Load average before 0.92 1.36 1.96, after 3.86 2.99
    2.68. Used for: judges those five operations and measures the mechanism.
  - `20261208T233210Z`, `fastutil-adapter`, `removeThenPut` and `getMissDependent`, arms `j4work` and
    `fastutilAdapterDirect` with the control, 9 rounds, built from the experiment commit. That commit is a working
    commit that is not part of the published history; it differs from the commit of the other runs only in that the
    field of `FastutilInt2IntConcurrentHashMap` that holds the default return value is not `volatile`. Load average
    before 1.52 2.37 2.49, after 3.14 2.80 2.70. Used for: the candidate that was ruled out.
  - `20261208T221823Z`, `alloc`, the two classes named above. Load average before 3.41 3.23 2.74, after 1.31 1.46 2.01.
    This run started right after the three-round run, above the load of 3.0 that a run needs to be valid for time. It
    reports bytes per operation, a count that does not depend on the load; no time from it is stated. Used for:
    allocation per operation.
- **Data.** The tables of the paired runs are the printed output of the suite, kept with their rounds:
  [header](../../../data/experiments/raw/fastutil-adapter-20261208T213519Z-header.txt),
  [table](../../../data/experiments/raw/fastutil-adapter-20261208T213519Z-fastutil-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/fastutil-adapter-20261208T213519Z-fastutil-adapter-paired-raw.json) of the
  three-round run; [header](../../../data/experiments/raw/fastutil-adapter-20261208T222728Z-header.txt),
  [table](../../../data/experiments/raw/fastutil-adapter-20261208T222728Z-fastutil-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/fastutil-adapter-20261208T222728Z-fastutil-adapter-paired-raw.json) of the
  nine-round run; [header](../../../data/experiments/raw/fastutil-adapter-20261208T233210Z-header.txt),
  [table](../../../data/experiments/raw/fastutil-adapter-20261208T233210Z-fastutil-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/fastutil-adapter-20261208T233210Z-fastutil-adapter-paired-raw.json) of the run
  of the experiment commit. The allocation run holds [25
  benchmarks](../../../data/experiments/raw/fastutil-adapter-allocation-20261208T221823Z-alloc.json) with its
  [header](../../../data/experiments/raw/fastutil-adapter-allocation-20261208T221823Z-header.txt); the figures of tables
  6 and 7 are its `gc.alloc.rate.norm`, to three decimals. All cells are in the digits of the recorded files and in the
  [transcription](../../../data/experiments/results-2026-12-08-fastutil-adapters.json); the console output is not
  committed. A byte count of 0.000 or 0.001 is nothing measurable, the profiler's counting noise being in the third
  decimal. Every record of the allocation file states one thread, which is the thread count of the tables.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes. The paired tables come from
  `bin/benchmarks-fastutil-adapter-paired.sh 3 1,4` and, for the nine rounds with the control, from the same script with
  the arms and the benchmark methods named in its third and fourth arguments (its header lists the arguments). The
  allocation comes from `java -jar j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  FastutilMapAdapterAllocationBenchmark FastutilSetAdapterAllocationBenchmark -prof gc -f 2 -wi 5 -i 5 -w 1 -r 1 -t 1`.
  The ratios and the bytes per operation, not the absolute times, are what should come out again.

## Three rounds, all operations

Run `20261208T213519Z`. The gate column is the verdict the run prints. `replace` at one thread and `replaceIfEqual` at
four threads print over 1.05 here and within 1.05 in the nine-round run; the cells of the five operations of the
nine-round run are judged there, the other six operations here.

### Table 1: fastutilAdapter/j4work, three rounds, every operation

![fastutilAdapter / j4work by operation, 1 thread: 11 bars, from 0.875× (replaceIfEqual) to 1.07× (getMissDependent)](figures/results-2026-12-08-fastutil-adapters-t0-fastutiladapter-j4work-1t.svg)

![j4work / j4work by operation, 1 thread: 11 bars, from 0.983× (merge) to 1.05× (addAndGet)](figures/results-2026-12-08-fastutil-adapters-t0-j4work-j4work-1t.svg)

![fastutilAdapter / j4work by operation, 4 threads: 11 bars, from 0.904× (putNew:rebuild=true) to 1.07× (getMiss)](figures/results-2026-12-08-fastutil-adapters-t0-fastutiladapter-j4work-4t.svg)

![j4work / j4work by operation, 4 threads: 11 bars, from 0.984× (removeThenPut) to 1.05× (getHitDependent)](figures/results-2026-12-08-fastutil-adapters-t0-j4work-j4work-4t.svg)

| operation | threads | fastutilAdapter/j4work | j4work/j4work | gate on fastutilAdapter/j4work |
|---|--:|--:|--:|---|
| addAndGet | 1 | 0.986 [0.927, 1.002] | 1.047 [1.018, 1.057] | ok (<= 1.05) |
| addAndGet | 4 | 0.976 [0.958, 0.990] | 1.002 [0.979, 1.019] | ok (<= 1.05) |
| getHitDependent | 1 | 1.007 [0.990, 1.029] | 1.016 [1.004, 1.025] | ok (<= 1.05) |
| getHitDependent | 4 | 0.921 [0.877, 0.958] | 1.046 [0.986, 1.092] | ok (<= 1.05) |
| getHit | 1 | 1.022 [0.993, 1.028] | 0.998 [0.981, 1.012] | ok (<= 1.05) |
| getHit | 4 | 1.007 [1.003, 1.011] | 1.000 [0.992, 1.024] | ok (<= 1.05) |
| getMissDependent | 1 | 1.071 [1.056, 1.073] | 1.014 [0.993, 1.018] | OVER (> 1.05) |
| getMissDependent | 4 | 1.019 [0.974, 1.055] | 1.024 [1.015, 1.080] | ok (<= 1.05) |
| getMiss | 1 | 1.067 [1.059, 1.081] | 1.002 [0.998, 1.003] | OVER (> 1.05) |
| getMiss | 4 | 1.066 [1.061, 1.070] | 1.003 [0.996, 1.004] | OVER (> 1.05) |
| merge | 1 | 0.966 [0.946, 1.115] | 0.983 [0.940, 1.057] | ok (<= 1.05) |
| merge | 4 | 0.956 [0.868, 0.985] | 0.994 [0.948, 1.147] | ok (<= 1.05) |
| putNew:rebuild=true | 1 | 1.027 [0.697, 1.119] | 1.036 [1.000, 1.411] | ok (<= 1.05) |
| putNew:rebuild=true | 4 | 0.904 [0.878, 1.063] | 1.018 [0.988, 1.051] | ok (<= 1.05) |
| putOverwrite | 1 | 1.031 [0.991, 1.048] | 1.018 [0.985, 1.027] | ok (<= 1.05) |
| putOverwrite | 4 | 0.997 [0.989, 1.004] | 1.005 [0.998, 1.009] | ok (<= 1.05) |
| removeThenPut | 1 | 1.070 [1.064, 1.250] | 1.001 [0.964, 1.022] | OVER (> 1.05) |
| removeThenPut | 4 | 1.033 [0.996, 1.066] | 0.984 [0.954, 1.003] | ok (<= 1.05) |
| replaceIfEqual | 1 | 0.875 [0.839, 1.002] | 0.996 [0.725, 1.086] | ok (<= 1.05) |
| replaceIfEqual | 4 | 1.053 [0.984, 1.058] | 0.994 [0.933, 1.057] | OVER (> 1.05) |
| replace | 1 | 1.060 [1.031, 1.238] | 1.027 [0.828, 1.063] | OVER (> 1.05) |
| replace | 4 | 1.023 [1.020, 1.040] | 1.029 [0.997, 1.054] | ok (<= 1.05) |

### Table 2: fastutilAdapter/fastutilSynchronized, three rounds, for information

The same run, for information. A ratio below 1 means that the adapter is the faster arm.

![fastutilAdapter / fastutilSynchronized by operation, 1 thread: 11 bars, from 0.789× (getMissDependent) to 2.29× (replace)](figures/results-2026-12-08-fastutil-adapters-t1-fastutiladapter-fastutilsynchronized-1t.svg)

![fastutilAdapter / fastutilSynchronized by operation, 4 threads: 11 bars, from 0.0840× (getMissDependent) to 0.370× (getHitDependent)](figures/results-2026-12-08-fastutil-adapters-t1-fastutiladapter-fastutilsynchronized-4t.svg)

| operation | threads | fastutilAdapter/fastutilSynchronized |
|---|--:|--:|
| addAndGet | 1 | 1.339 [1.271, 1.355] |
| addAndGet | 4 | 0.124 [0.105, 0.125] |
| getHitDependent | 1 | 1.741 [1.704, 1.742] |
| getHitDependent | 4 | 0.370 [0.331, 0.407] |
| getHit | 1 | 0.996 [0.978, 1.008] |
| getHit | 4 | 0.174 [0.122, 0.175] |
| getMissDependent | 1 | 0.789 [0.785, 0.810] |
| getMissDependent | 4 | 0.084 [0.078, 0.094] |
| getMiss | 1 | 0.875 [0.869, 0.886] |
| getMiss | 4 | 0.116 [0.111, 0.123] |
| merge | 1 | 1.362 [1.302, 1.396] |
| merge | 4 | 0.115 [0.113, 0.131] |
| putNew:rebuild=true | 1 | 1.969 [1.766, 2.423] |
| putNew:rebuild=true | 4 | 0.268 [0.268, 0.286] |
| putOverwrite | 1 | 2.123 [2.066, 2.301] |
| putOverwrite | 4 | 0.362 [0.236, 0.375] |
| removeThenPut | 1 | 1.635 [1.600, 1.893] |
| removeThenPut | 4 | 0.233 [0.226, 0.238] |
| replaceIfEqual | 1 | 2.083 [1.887, 2.157] |
| replaceIfEqual | 4 | 0.323 [0.305, 0.326] |
| replace | 1 | 2.293 [2.289, 2.310] |
| replace | 4 | 0.365 [0.365, 0.368] |

## Nine rounds: five operations and the mechanism

Run `20261208T222728Z`, with the control `j4work/j4work`, a second fork of `IntIntConcurrentHashMap` against the first;
its range is the noise of the cell. `fastutilAdapterDirect/j4work` is the adapter class called through its own type;
`fastutilAdapter/fastutilAdapterDirect` is the cost of calling the same object through the interface type `Int2IntMap`.
The gate is printed for `fastutilAdapter/j4work`, the only gated ratio of the table.

### Table 3: five operations, nine rounds, with the arm fastutilAdapterDirect and the control j4work/j4work

![fastutilAdapter / j4work by operation, 1 thread: 5 bars, from 1.00× (replace) to 1.09× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapter-j4work-1t.svg)

![fastutilAdapterDirect / j4work by operation, 1 thread: 5 bars, from 0.997× (getMiss) to 1.08× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapterdirect-j4work-1t.svg)

![fastutilAdapter / fastutilAdapterDirect by operation, 1 thread: 5 bars, from 0.945× (replaceIfEqual) to 1.08× (getMiss)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapter-fastutiladapterdirect-1t.svg)

![j4work / j4work by operation, 1 thread: 5 bars, from 0.974× (replaceIfEqual) to 1.01× (replace)](figures/results-2026-12-08-fastutil-adapters-t2-j4work-j4work-1t.svg)

![fastutilAdapter / j4work by operation, 4 threads: 5 bars, from 1.02× (replaceIfEqual) to 1.06× (getMiss)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapter-j4work-4t.svg)

![fastutilAdapterDirect / j4work by operation, 4 threads: 5 bars, from 0.995× (getMiss) to 1.05× (getMissDependent)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapterdirect-j4work-4t.svg)

![fastutilAdapter / fastutilAdapterDirect by operation, 4 threads: 5 bars, from 1.00× (removeThenPut) to 1.07× (getMiss)](figures/results-2026-12-08-fastutil-adapters-t2-fastutiladapter-fastutiladapterdirect-4t.svg)

![j4work / j4work by operation, 4 threads: 5 bars, from 0.984× (getMissDependent) to 1.01× (replace)](figures/results-2026-12-08-fastutil-adapters-t2-j4work-j4work-4t.svg)

| operation | threads | fastutilAdapter/j4work | fastutilAdapterDirect/j4work | fastutilAdapter/fastutilAdapterDirect | j4work/j4work | gate on fastutilAdapter/j4work |
|---|--:|--:|--:|--:|--:|---|
| getMissDependent | 1 | 1.056 [1.043, 1.089] | 1.045 [1.019, 1.069] | 1.023 [1.003, 1.026] | 1.004 [0.997, 1.025] | OVER (> 1.05) |
| getMissDependent | 4 | 1.052 [1.009, 1.095] | 1.050 [0.986, 1.110] | 1.007 [0.950, 1.040] | 0.984 [0.968, 1.033] | OVER (> 1.05) |
| getMiss | 1 | 1.083 [1.061, 1.092] | 0.997 [0.979, 1.017] | 1.084 [1.071, 1.107] | 1.001 [0.982, 1.018] | OVER (> 1.05) |
| getMiss | 4 | 1.061 [1.051, 1.072] | 0.995 [0.982, 0.998] | 1.070 [1.064, 1.075] | 1.003 [0.989, 1.008] | OVER (> 1.05) |
| removeThenPut | 1 | 1.091 [1.062, 1.101] | 1.082 [1.051, 1.180] | 1.004 [0.927, 1.039] | 0.998 [0.906, 1.025] | OVER (> 1.05) |
| removeThenPut | 4 | 1.026 [0.956, 1.069] | 1.026 [0.946, 1.060] | 1.001 [0.959, 1.047] | 0.993 [0.976, 1.058] | ok (<= 1.05) |
| replaceIfEqual | 1 | 1.013 [0.854, 1.063] | 1.080 [0.899, 1.212] | 0.945 [0.860, 1.110] | 0.974 [0.807, 1.258] | ok (<= 1.05) |
| replaceIfEqual | 4 | 1.022 [0.922, 1.187] | 1.021 [0.905, 1.135] | 1.015 [0.908, 1.126] | 0.991 [0.890, 1.080] | ok (<= 1.05) |
| replace | 1 | 1.004 [0.962, 1.079] | 1.037 [0.955, 1.089] | 0.974 [0.946, 1.077] | 1.014 [0.943, 1.044] | ok (<= 1.05) |
| replace | 4 | 1.030 [1.015, 1.084] | 1.013 [0.998, 1.065] | 1.017 [0.987, 1.045] | 1.008 [0.950, 1.040] | ok (<= 1.05) |

### Table 4: fastutilAdapter/fastutilSynchronized, nine rounds, for information

The same run, for information.

![fastutilAdapter / fastutilSynchronized by operation, 1 thread: 5 bars, from 0.797× (getMissDependent) to 2.20× (replaceIfEqual)](figures/results-2026-12-08-fastutil-adapters-t3-fastutiladapter-fastutilsynchronized-1t.svg)

![fastutilAdapter / fastutilSynchronized by operation, 4 threads: 5 bars, from 0.0830× (getMissDependent) to 0.363× (replace)](figures/results-2026-12-08-fastutil-adapters-t3-fastutiladapter-fastutilsynchronized-4t.svg)

| operation | threads | fastutilAdapter/fastutilSynchronized |
|---|--:|--:|
| getMissDependent | 1 | 0.797 [0.787, 0.808] |
| getMissDependent | 4 | 0.083 [0.075, 0.095] |
| getMiss | 1 | 0.879 [0.860, 0.891] |
| getMiss | 4 | 0.117 [0.110, 0.126] |
| removeThenPut | 1 | 1.658 [1.583, 1.697] |
| removeThenPut | 4 | 0.221 [0.200, 0.233] |
| replaceIfEqual | 1 | 2.204 [2.076, 2.511] |
| replaceIfEqual | 4 | 0.314 [0.287, 0.361] |
| replace | 1 | 2.176 [1.646, 2.301] |
| replace | 4 | 0.363 [0.259, 0.381] |

## The run of the experiment commit

Run `20261208T233210Z`, nine rounds, `getMissDependent` and `removeThenPut`, built from the experiment commit, in which
the field of the adapter that holds the default return value is not `volatile`. The direct arm is compared with
`IntIntConcurrentHashMap`, with the control. There is no gate in this table: the run was made to see whether the cells
of the direct arm move, and they stay where they were in the nine-round run (Table 3).

### Table 5: the experiment run, the default return value not volatile, nine rounds

![fastutilAdapterDirect / j4work by operation, 1 thread: 2 bars, from 1.05× (getMissDependent) to 1.08× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t4-fastutiladapterdirect-j4work-1t.svg)

![j4work / j4work by operation, 1 thread: 2 bars, from 0.981× (removeThenPut) to 1.00× (getMissDependent)](figures/results-2026-12-08-fastutil-adapters-t4-j4work-j4work-1t.svg)

![fastutilAdapterDirect / j4work by operation, 4 threads: 2 bars, from 1.03× (removeThenPut) to 1.04× (getMissDependent)](figures/results-2026-12-08-fastutil-adapters-t4-fastutiladapterdirect-j4work-4t.svg)

![j4work / j4work by operation, 4 threads: 2 bars, from 0.985× (removeThenPut) to 0.991× (getMissDependent)](figures/results-2026-12-08-fastutil-adapters-t4-j4work-j4work-4t.svg)

| operation | threads | fastutilAdapterDirect/j4work | j4work/j4work |
|---|--:|--:|--:|
| getMissDependent | 1 | 1.054 [1.022, 1.067] | 1.000 [0.981, 1.021] |
| getMissDependent | 4 | 1.038 [1.018, 1.052] | 0.991 [0.978, 1.035] |
| removeThenPut | 1 | 1.076 [1.052, 1.101] | 0.981 [0.973, 1.030] |
| removeThenPut | 4 | 1.034 [0.995, 1.085] | 0.985 [0.943, 1.029] |

## Allocation per operation

Run `20261208T221823Z`, one thread, bytes per operation (`gc.alloc.rate.norm`). It started above the load of 3.0 and
reports a count that does not depend on the load. The arm `adapter` is the adapter method; the benchmark classes name
the method that each row calls. The causes of the figures are the ones that the [Eclipse adapter
page](results-2026-12-05-eclipse-adapters.md) established for the same numbers: the 32 B and 24 B of a removal followed
by a put are the new node, and the 24 B of the overwriting `put` and the 1.46 B of `putIfAbsent` on a present key of the
generic classes are those of the [generic map](results-2026-11-23-generic-write-allocation.md). The other non-zero
figures, the 16 B of `computeIfPresent` of the int-object map and the 34.885 B and 26.885 B of the removals of the
object-keyed classes, are stated here without a cause.

### Table 6: `FastutilMapAdapterAllocationBenchmark`

The three fastutil map adapters (int-int, int-object, object-object), operations on a present key.

![Table 6: FastutilMapAdapterAllocationBenchmark: bytes allocated per operation by arm, 1 thread: 16 bars, from 0 B (intIntAddTo, adapter) to 34.9 B (objectObjectRemoveThenPut, adapter)](figures/results-2026-12-08-fastutil-adapters-t5-allocation-1t.svg)

| operation | threads | arm | bytes per operation | row in the recorded file |
|---|--:|---|--:|---|
| intIntAddTo | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intIntAddTo |
| intIntGet | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intIntGet |
| intIntMergeCurrent | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intIntMergeCurrent |
| intIntPutIfAbsentPresent | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intIntPutIfAbsentPresent |
| intIntPutOverwrite | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intIntPutOverwrite |
| intIntRemoveThenPut | 1 | adapter | 32.001 | FastutilMapAdapterAllocationBenchmark.intIntRemoveThenPut |
| intObjectComputeIfPresentCurrent | 1 | adapter | 16.000 | FastutilMapAdapterAllocationBenchmark.intObjectComputeIfPresentCurrent |
| intObjectGet | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intObjectGet |
| intObjectPutIfAbsentPresent | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.intObjectPutIfAbsentPresent |
| intObjectPutOverwrite | 1 | adapter | 0.001 | FastutilMapAdapterAllocationBenchmark.intObjectPutOverwrite |
| intObjectRemoveThenPut | 1 | adapter | 32.001 | FastutilMapAdapterAllocationBenchmark.intObjectRemoveThenPut |
| objectObjectComputeIfPresentCurrent | 1 | adapter | 0.001 | FastutilMapAdapterAllocationBenchmark.objectObjectComputeIfPresentCurrent |
| objectObjectGet | 1 | adapter | 0.000 | FastutilMapAdapterAllocationBenchmark.objectObjectGet |
| objectObjectPutIfAbsentPresent | 1 | adapter | 1.457 | FastutilMapAdapterAllocationBenchmark.objectObjectPutIfAbsentPresent |
| objectObjectPutOverwrite | 1 | adapter | 24.001 | FastutilMapAdapterAllocationBenchmark.objectObjectPutOverwrite |
| objectObjectRemoveThenPut | 1 | adapter | 34.885 | FastutilMapAdapterAllocationBenchmark.objectObjectRemoveThenPut |

### Table 7: `FastutilSetAdapterAllocationBenchmark`

The two fastutil set adapters (int, object), operations on a present key.

![Table 7: FastutilSetAdapterAllocationBenchmark: bytes allocated per operation by arm, 1 thread: 9 bars, from 0 B (intAddPresent, adapter) to 26.9 B (objectRemoveThenAdd, adapter)](figures/results-2026-12-08-fastutil-adapters-t6-allocation-1t.svg)

| operation | threads | arm | bytes per operation | row in the recorded file |
|---|--:|---|--:|---|
| intAddPresent | 1 | adapter | 0.000 | FastutilSetAdapterAllocationBenchmark.intAddPresent |
| intContains | 1 | adapter | 0.000 | FastutilSetAdapterAllocationBenchmark.intContains |
| intRemoveThenAdd | 1 | adapter | 24.001 | FastutilSetAdapterAllocationBenchmark.intRemoveThenAdd |
| objectAddOrGetPresent | 1 | adapter | 1.457 | FastutilSetAdapterAllocationBenchmark.objectAddOrGetPresent |
| objectAddPresent | 1 | adapter | 1.457 | FastutilSetAdapterAllocationBenchmark.objectAddPresent |
| objectContains | 1 | adapter | 0.000 | FastutilSetAdapterAllocationBenchmark.objectContains |
| objectGet | 1 | adapter | 0.000 | FastutilSetAdapterAllocationBenchmark.objectGet |
| objectRemoveThenAdd | 1 | adapter | 26.885 | FastutilSetAdapterAllocationBenchmark.objectRemoveThenAdd |
| objectRemoveThenAddOrGet | 1 | adapter | 26.885 | FastutilSetAdapterAllocationBenchmark.objectRemoveThenAddOrGet |

## The put that returns the previous value, 2026-12-09

This section adds to point (3) of the answer above. Two runs on 2026-12-09 on the same quiet host, made to look for the
cause of the 1.09 of `removeThenPut` at one thread. Nothing above this section is changed.

**What the code does.** In the suite, the arm `j4work` calls `IntIntConcurrentHashMap.put`, which returns nothing.
fastutil's `Int2IntMap.put` returns the previous value, so the `put` of the adapter goes through the sibling method of
the shared base class that returns it: `putEntryValue` where the class uses `putEntry`.
`IntIntConcurrentHashMap.putOrDefault` goes through the same sibling.

**The stack profiler.** Run `20261209T063102Z`, suite `profile`, JMH's stack profiler,
`PrimitiveMapBenchmark.removeThenPut`, one thread, arms `j4work` and `fastutilAdapterDirect`. Load average before 1.27
1.00 0.42, after 1.20 1.01 0.45. The average time is 216.423 ± 4.368 ns/op for `j4work` and 237.795 ± 6.008 ns/op for
`fastutilAdapterDirect`. In both arms the frames have the same shape, and the put accounts for about 9% of the runnable
samples: 8.9% in `putEntry` for `j4work`, 9.2% in `putEntryValue` for the adapter. The stack profiler samples at
safepoints, so it does not locate the difference. There is no table and no chart from this run; its
[header](../../../data/experiments/raw/fastutil-adapter-profile-20261209T063102Z-header.txt) is recorded, and the
console output of the two arms is not committed.

**The run with the same put in both arms.** Run `20261209T063555Z`, suite `fastutil-adapter`, nine rounds,
`removeThenPut`, arms `j4work` and `fastutilAdapterDirect` with the control, built from a second experiment commit. That
commit is a working commit that is not part of the published history; it differs from the commit of the runs of
2026-12-08 only in one line of the benchmark arm `j4work`, which puts with `putOrDefault(key, value, absent)` instead of
`put(key, value)`, and in nothing of the library. Both arms then put through the method that returns the previous value.
Load average before 1.29 1.50 0.81, after 4.18 2.93 1.74; the load of the first round is below 3.0. The data are the
[header](../../../data/experiments/raw/fastutil-adapter-20261209T063555Z-header.txt),
[table](../../../data/experiments/raw/fastutil-adapter-20261209T063555Z-fastutil-adapter-paired.txt) and
[rounds](../../../data/experiments/raw/fastutil-adapter-20261209T063555Z-fastutil-adapter-paired-raw.json) of the run;
the console output is not committed.

### Table 8: the experiment run, both arms put through the method that returns the previous value, nine rounds

![fastutilAdapterDirect / j4work by operation, 1 thread: 1 bars, from 1.01× (removeThenPut) to 1.01× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t7-fastutiladapterdirect-j4work-1t.svg)

![j4work / j4work by operation, 1 thread: 1 bars, from 0.999× (removeThenPut) to 0.999× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t7-j4work-j4work-1t.svg)

![fastutilAdapterDirect / j4work by operation, 4 threads: 1 bars, from 0.980× (removeThenPut) to 0.980× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t7-fastutiladapterdirect-j4work-4t.svg)

![j4work / j4work by operation, 4 threads: 1 bars, from 0.995× (removeThenPut) to 0.995× (removeThenPut)](figures/results-2026-12-08-fastutil-adapters-t7-j4work-j4work-4t.svg)

| operation | threads | fastutilAdapterDirect/j4work | j4work/j4work |
|---|--:|--:|--:|
| removeThenPut | 1 | 1.008 [0.968, 1.101] | 0.999 [0.916, 1.195] |
| removeThenPut | 4 | 0.980 [0.931, 1.020] | 0.995 [0.966, 1.042] |

**What follows.** When both arms put through the method that returns the previous value, the adapter is level with the
class on `removeThenPut`: 1.008 [0.968, 1.101] at one thread and 0.980 [0.931, 1.020] at four, against 1.082 [1.051,
1.180] at one thread in the nine-round run `20261208T222728Z`, where the arm `j4work` used the put that returns nothing.
The control stays at 0.999 and 0.995. The 1.09 of `removeThenPut` at one thread is therefore the cost of the put that
returns the previous value against the put that returns nothing, a difference inside the library's own base class, and
not a cost of the adapter. The Eclipse adapter's `put` returns nothing, as `MutableIntIntMap.put` does, which is
consistent with its 0.993 on the same operation.

**What is not established.** Why the put that returns the previous value is slower by that much is not established by
these runs. The two methods differ in one local variable and one parameter. `getMissDependent` (1.056 at one thread and
1.052 at four) is not addressed by these runs and stays as recorded.

## The put of the fill and the put that is measured, 2026-12-13

This section adds to the section of 2026-12-09 and corrects its conclusion. Nothing above this section is changed.

**What the benchmark does.** `PrimitiveMapBenchmark` fills the map, before anything is measured, through the function
that the arm gives for a put. The arm `j4work` fills with `putOrDefault`, which goes through `putEntryValue` of the
shared base class, and its `removeThenPut` puts with `put`, which goes through `putEntry`. The arms `jdk`, `fastutil`
and `eclipse` and the three arms of the fastutil adapter fill and measure through one and the same put. In
`removeThenPut` the key is absent when the put runs, so neither method reads a previous value there; `putEntry` is 218
bytes of bytecode and `putEntryValue` is 230.

**What the compiler does.** Two runs on 2026-12-13, suite `profile`, `PrimitiveMapBenchmark.removeThenPut`, one
thread, with the JVM options `-XX:+UnlockDiagnosticVMOptions -XX:+PrintCompilation -XX:+PrintInlining`, which make the
compiler print each of its inlining decisions. Run `20261213T093632Z` has the arms `j4work` and
`fastutilAdapterDirect`. Run `20261213T094306Z` has three further arms from a working commit that is not part of the
published history: they are the arm `j4work` with the put of the fill and the put of `removeThenPut` chosen
independently, and they are named after the two choices. A decision of the compiler does not depend on the load of the
host; the times of these two runs are not used.

A put that the fill ran is compiled during the fill as a method of its own. When the measured loop is compiled
afterwards, the compiler does not inline that put into it and gives the reason `already compiled into a big method`.
The loop then calls the copy that was compiled during the fill, and in that copy `recordAppend`, which counts the new
node, is left out of line with the reason `low call site frequency`. A put that the fill never ran is inlined into the
measured loop with the reason `inline (hot)`, and `recordAppend` is inlined with it.

### Table 9: the compiler's decisions about the measured put, by arm

The counts are lines of the recorded extracts. The fourth column counts the lines with the reason `already compiled
into a big method` that name the put of `removeThenPut` or the base method under it; the fifth counts the lines
`recordAppend` with the reason `inline (hot)`.

| arm | put of the fill | put of removeThenPut | already compiled into a big method | recordAppend inline (hot) |
|---|---|---|--:|--:|
| j4work | putOrDefault | put | 0 | 4 |
| fastutilAdapterDirect | put of the adapter | put of the adapter | 9 | 0 |
| fillValueMeasureValue | putOrDefault | putOrDefault | 9 | 0 |
| fillVoidMeasureVoid | put | put | 9 | 0 |
| fillVoidMeasureValue | put | putOrDefault | 0 | 5 |

The data are the headers of the two runs
([first](../../../data/experiments/raw/put-inlining-20261213T093632Z-header.txt),
[second](../../../data/experiments/raw/put-inlining-20261213T094306Z-header.txt)) and one extract per arm:
[j4work](../../../data/experiments/raw/put-inlining-20261213T093632Z-j4work-extract.txt),
[fastutilAdapterDirect](../../../data/experiments/raw/put-inlining-20261213T093632Z-fastutilAdapterDirect-extract.txt),
[fillValueMeasureValue](../../../data/experiments/raw/put-inlining-20261213T094306Z-fillValueMeasureValue-extract.txt),
[fillVoidMeasureVoid](../../../data/experiments/raw/put-inlining-20261213T094306Z-fillVoidMeasureVoid-extract.txt),
[fillVoidMeasureValue](../../../data/experiments/raw/put-inlining-20261213T094306Z-fillVoidMeasureValue-extract.txt).
An extract holds the lines of the console that report a decision about `put`, `putOrDefault`, `putEntry`,
`putEntryValue` or `recordAppend` of the map classes, each with its line number in the console; the consoles
themselves are not committed.

**The timed run.** Run `20261213T094835Z`, suite `fastutil-adapter`, nine rounds, `removeThenPut`, the arm `j4work`
with its control and the three further arms. The load average was 4.84 at its start and reached 8.18, so under the
load rule of the [method](../method.md) the run is not assessed, and no number on this page is taken from it. Its
[header](../../../data/experiments/raw/fastutil-adapter-20261213T094835Z-header.txt),
[table](../../../data/experiments/raw/fastutil-adapter-20261213T094835Z-fastutil-adapter-paired.txt) and
[rounds](../../../data/experiments/raw/fastutil-adapter-20261213T094835Z-fastutil-adapter-paired-raw.json) are
recorded.

**What follows.** The 1.08 of `removeThenPut` at one thread is not the cost of returning the previous value. It is the
difference between a put that the measured loop calls out of line, in the form the compiler gave it during the fill,
and a put that is compiled into the measured loop afresh. The arm `fillVoidMeasureValue` measures the put that returns
the previous value after a fill that did not use it, and the compiler treats it as it treats the `put` of the arm
`j4work`. This agrees with the run of 2026-12-09: there the arm `j4work` measured `putOrDefault`, the put of its own
fill, and was level with the adapter.

It also means that the arm `j4work` is the only arm whose `removeThenPut` measures a put that its fill did not use. On
that operation its recorded figures carry this advantage over every other arm, the adapters and the other libraries
alike; against the adapter it is the 1.082 [1.051, 1.180] of the nine-round run `20261208T222728Z` at one thread.

**What is not established.** How large the difference is for the three further arms is not measured, because the timed
run is not assessed. `getMissDependent` is not addressed by these runs and stays as recorded.
