# Results: does the Eclipse Collections adapter cost time, and what do the adapters allocate? 2026-12-05

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-05 on a quiet host: the time of the first adapter, the int-to-int map through Eclipse's interface,
against the map it is built on (3 rounds of every operation, 9 rounds of three of them, and 9 rounds of one operation
with a mechanism arm), and the allocation per operation of the twelve adapters. The result is that the adapter is
within 1.05 of `IntIntConcurrentHashMap` on 16 of the 18 compared cells, that `getMiss` is over the limit at both thread
counts by
the cost of calling through Eclipse's interface type, and that every adapter method allocates what the method of the
base
class that it calls allocates.

**The question.** Two questions. First, does `EclipseIntIntConcurrentHashMap`, called through Eclipse's own vocabulary
(`MutableIntIntMap`), cost more than 1.05 times the time of `IntIntConcurrentHashMap`, the map it is built on, on the
same operation, at one and at four threads? Second, what does an operation of each adapter family allocate, compared
with the method of the base class that the adapter method calls?

**The answer.** (1) `adapter/j4work`, the adapter divided by `IntIntConcurrentHashMap`, is within 1.05 on 16 of the 18
gated cells: nine
operations at two thread counts. `addAndGet`, `compute` and `getMiss` are judged on the nine-round run, the other six on
the three-round run. (2) `getMiss` is over the limit at both thread counts: 1.074 at one thread and 1.053 at four in
the nine-round run, and 1.075 and 1.056 in the mechanism run. The cells are recorded as over the limit, with the cost
below, and are not counted as a pass; the limit stays 1.05. (3) Every adapter method allocates what the method of the
base
class that it calls allocates. Writes on a present key of the primitive maps and sets allocate nothing measurable. A
removal followed by a put allocates 32 B in the primitive maps and 24 B in the int set, which is the new node. The
overwriting `put` of the generic map (24 B) and `putIfAbsent` on a present key (1.46 B) show through the object-object
adapter and the generic set unchanged, as on the [page of the generic map
writes](results-2026-11-23-generic-write-allocation.md).
No limit was set on allocation, and nothing on it is judged.

**What is measured and what is inferred.** Measured is the time per operation of each arm, as the median of the
per-round ratios with the minimum and the maximum, and the allocation per operation, `gc.alloc.rate.norm` of JMH's `gc`
profiler. The cost of `getMiss` is measured with a third arm: `adapterDirect` calls the same class through its own type
and is at parity with `IntIntConcurrentHashMap` (1.008 at one thread and 1.001 at four), while `adapter/adapterDirect`
is 1.067 and 1.054.
The cost is therefore the call through the Eclipse interface type in the benchmark arm; the lookup itself is one
inherited method that the adapter shares with `IntIntConcurrentHashMap`.

## Setup

- **Benchmarks.** The paired suite `eclipse-adapter` of the public module `verification/j4work-collections-benchmarks`
  has three arms: `j4work` is `IntIntConcurrentHashMap`, `adapter` is `EclipseIntIntConcurrentHashMap` behind
  `MutableIntIntMap`, and `eclipseSynchronized` is Eclipse's own `IntIntHashMap`, synchronized. The arm `adapterDirect`,
  used in one run, is the adapter held by its concrete class. The loops are those of the benchmark of the primitive
  maps. Threads are 1 and 4, with one fork per arm and round, interleaved. A ratio `a/b` is the time per operation of
  `a` over that of `b`, so a ratio above 1 means `a` is slower. The control `j4work/j4work` is `IntIntConcurrentHashMap`
  against a second fork of itself, so its range is the noise of the cell. The allocation comes from the benchmark
  classes `EclipseMapAdapterAllocationBenchmark` and `EclipseSetAdapterAllocationBenchmark`, one thread, `-prof gc`.
- **Limit.** The expectation is that `adapter/j4work` is at most 1.05 on every operation, judged on the median of the
  rounds. It is reported, not a build gate. `adapter/eclipseSynchronized` is information only.
- **Not run.** The operations `replace`, `replaceIfEqual` and `merge` for the arms `adapter` and `eclipseSynchronized`,
  because Eclipse's interface has no such operation; the runs print them as "not run".
- **Runs.** All on 2026-12-05 on a quiet host, each valid because its first load1 is below 3.0. The libraries and the
  benchmark classes are the same in all runs; the mechanism run adds the arm `adapterDirect` and its runner suites.
  - `20261205T165825Z`, `eclipse-adapter`, all operations, 3 rounds. Load average before 0.71 1.63 2.21, after 3.85
    3.14 2.66. Used for: six of the nine operations; `addAndGet`, `compute` and `getMiss` as a first look.
  - `20261205T181905Z`, `eclipse-adapter`, `addAndGet`, `compute`, `getMiss`, control, 9 rounds. Load average before
    0.65 0.99 1.19, after 3.43 2.72 2.39. Used for: judges those three operations.
  - `20261205T212750Z`, `eclipse-adapter`, `getMiss` with the arm `adapterDirect`, control, 9 rounds. Load average
    before 0.79 1.22 1.20, after 3.11 2.51 1.90. Used for: the mechanism of `getMiss`.
  - `20261205T174507Z`, `alloc`, six benchmark classes, 2 forks. Load average before 0.82 2.17 2.35, after 1.21 1.13
    1.24. Used for: allocation per operation.
- **Data.** The tables of the paired runs are the printed output of the suite, kept with their rounds:
  [header](../../../data/experiments/raw/eclipse-adapter-20261205T165825Z-header.txt),
  [table](../../../data/experiments/raw/eclipse-adapter-20261205T165825Z-eclipse-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/eclipse-adapter-20261205T165825Z-eclipse-adapter-paired-raw.json) of the first
  run;
  [header](../../../data/experiments/raw/eclipse-adapter-20261205T181905Z-header.txt),
  [table](../../../data/experiments/raw/eclipse-adapter-20261205T181905Z-eclipse-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/eclipse-adapter-20261205T181905Z-eclipse-adapter-paired-raw.json) of the
  second;
  [header](../../../data/experiments/raw/eclipse-adapter-20261205T212750Z-header.txt),
  [table](../../../data/experiments/raw/eclipse-adapter-20261205T212750Z-eclipse-adapter-paired.txt) and
  [rounds](../../../data/experiments/raw/eclipse-adapter-20261205T212750Z-eclipse-adapter-paired-raw.json) of the third.
  The allocation run
  holds [96 benchmarks](../../../data/experiments/raw/adapter-allocation-20261205T174507Z-alloc.json) with its
  [header](../../../data/experiments/raw/adapter-allocation-20261205T174507Z-header.txt); the figures of tables 6 to 10
  are its
  `gc.alloc.rate.norm`, to three decimals. All cells are in the digits of the recorded files and in the
  [transcription](../../../data/experiments/results-2026-12-05-eclipse-adapters.json); the console output is not
  committed. A byte count of 0.000
  or 0.001 is nothing measurable, the profiler's counting noise being in the third decimal. Each adapter table has two
  arms per operation: `adapter` is the figure of the adapter method, and
  `base` is the figure, from the same file, of the method of the class of this library that the adapter method calls;
  the last column names the row of the recorded file. An operation with no benchmark of the base method has only its
  `adapter` row. Every record of the file states one thread, which is the thread count of the tables. The pairing was
  read from the bodies
  of the adapter classes. Some of these methods were measured by benchmark classes that are not part of the published
  benchmark module, so a reader can repeat the adapter column and the columns of `GenericMapAllocationBenchmark`,
  `IntObjectMapAllocationBenchmark` and `GenericSetAllocationBenchmark`, and reads the other figures from the recorded
  file `adapter-allocation-20261205T174507Z-alloc.json`.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes. The paired tables come from
  `bin/benchmarks-eclipse-adapter-paired.sh 3 1,4` and, for the nine rounds with the control, from the same script with
  the benchmark methods named in its fourth argument (its header lists the arguments). The allocation comes from `java
  -jar j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  EclipseMapAdapterAllocationBenchmark EclipseSetAdapterAllocationBenchmark GenericMapAllocationBenchmark
  IntObjectMapAllocationBenchmark GenericSetAllocationBenchmark -prof gc -f 2 -wi 5 -i 5 -w 1 -r 1 -t 1`. The ratios and
  the bytes per operation, not the absolute times, are what should come out again.

## Three rounds, all operations

Run `20261205T165825Z`. The gate column is the verdict the run prints. `addAndGet` and `compute` at one thread print
over 1.05 here and within 1.05 in the nine-round run; `getMiss` is over here and in the nine-round run. The cells of
`addAndGet`, `compute` and `getMiss` are judged on the nine-round run below, the other six operations on this run.

### Table 1: adapter/j4work, three rounds, every operation

![adapter / j4work by operation, 1 thread: 9 bars, from 0.993× (removeThenPut) to 1.13× (compute)](figures/results-2026-12-05-eclipse-adapters-t0-adapter-j4work-1t.svg)

![adapter / j4work by operation, 4 threads: 9 bars, from 0.962× (compute) to 1.06× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t0-adapter-j4work-4t.svg)

| operation | threads | adapter/j4work | gate on adapter/j4work |
|---|--:|--:|---|
| addAndGet | 1 | 1.060 [0.987, 1.070] | OVER (> 1.05) |
| addAndGet | 4 | 0.999 [0.978, 1.013] | ok (<= 1.05) |
| compute | 1 | 1.128 [1.038, 1.138] | OVER (> 1.05) |
| compute | 4 | 0.962 [0.953, 1.017] | ok (<= 1.05) |
| getHitDependent | 1 | 1.043 [1.013, 1.044] | ok (<= 1.05) |
| getHitDependent | 4 | 0.994 [0.909, 1.022] | ok (<= 1.05) |
| getHit | 1 | 1.027 [1.022, 1.037] | ok (<= 1.05) |
| getHit | 4 | 1.006 [0.998, 1.017] | ok (<= 1.05) |
| getMissDependent | 1 | 1.025 [1.019, 1.038] | ok (<= 1.05) |
| getMissDependent | 4 | 1.039 [1.023, 1.078] | ok (<= 1.05) |
| getMiss | 1 | 1.077 [1.052, 1.094] | OVER (> 1.05) |
| getMiss | 4 | 1.056 [1.043, 1.068] | OVER (> 1.05) |
| putNew:rebuild=true | 1 | 1.012 [0.815, 1.063] | ok (<= 1.05) |
| putNew:rebuild=true | 4 | 1.036 [0.996, 1.166] | ok (<= 1.05) |
| putOverwrite | 1 | 0.994 [0.971, 1.030] | ok (<= 1.05) |
| putOverwrite | 4 | 1.012 [1.002, 1.017] | ok (<= 1.05) |
| removeThenPut | 1 | 0.993 [0.991, 1.007] | ok (<= 1.05) |
| removeThenPut | 4 | 0.996 [0.975, 1.139] | ok (<= 1.05) |

### Table 2: adapter/eclipseSynchronized, three rounds, for information

The same run, for information.

![adapter / eclipseSynchronized by operation, 1 thread: 9 bars, from 0.728× (getMissDependent) to 3.03× (putNew:rebuild=true)](figures/results-2026-12-05-eclipse-adapters-t1-adapter-eclipsesynchronized-1t.svg)

![adapter / eclipseSynchronized by operation, 4 threads: 9 bars, from 0.0830× (getMissDependent) to 0.424× (getHitDependent)](figures/results-2026-12-05-eclipse-adapters-t1-adapter-eclipsesynchronized-4t.svg)

| operation | threads | adapter/eclipseSynchronized |
|---|--:|--:|
| addAndGet | 1 | 2.704 [2.683, 2.753] |
| addAndGet | 4 | 0.327 [0.316, 0.348] |
| compute | 1 | 2.630 [2.323, 2.664] |
| compute | 4 | 0.335 [0.301, 0.371] |
| getHitDependent | 1 | 1.951 [1.928, 1.967] |
| getHitDependent | 4 | 0.424 [0.423, 0.444] |
| getHit | 1 | 1.203 [1.193, 1.224] |
| getHit | 4 | 0.138 [0.124, 0.141] |
| getMissDependent | 1 | 0.728 [0.719, 0.735] |
| getMissDependent | 4 | 0.083 [0.069, 0.093] |
| getMiss | 1 | 0.873 [0.864, 0.879] |
| getMiss | 4 | 0.099 [0.086, 0.120] |
| putNew:rebuild=true | 1 | 3.034 [2.724, 3.259] |
| putNew:rebuild=true | 4 | 0.285 [0.255, 0.320] |
| putOverwrite | 1 | 2.783 [2.727, 2.825] |
| putOverwrite | 4 | 0.392 [0.326, 0.396] |
| removeThenPut | 1 | 1.741 [1.708, 1.755] |
| removeThenPut | 4 | 0.246 [0.213, 0.273] |

## Nine rounds: addAndGet, compute, getMiss

Run `20261205T181905Z`, with the control `j4work/j4work`, a second fork of `IntIntConcurrentHashMap` against the first;
its range is the noise of the cell.

### Table 3: addAndGet, compute and getMiss, nine rounds, with the control j4work/j4work

![adapter / j4work by operation, 1 thread: 3 bars, from 1.03× (addAndGet) to 1.07× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t2-adapter-j4work-1t.svg)

![j4work / j4work by operation, 1 thread: 3 bars, from 0.990× (compute) to 1.01× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t2-j4work-j4work-1t.svg)

![adapter / j4work by operation, 4 threads: 3 bars, from 1.01× (addAndGet) to 1.05× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t2-adapter-j4work-4t.svg)

![j4work / j4work by operation, 4 threads: 3 bars, from 0.960× (compute) to 0.996× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t2-j4work-j4work-4t.svg)

| operation | threads | adapter/j4work | j4work/j4work | gate on adapter/j4work |
|---|--:|--:|--:|---|
| addAndGet | 1 | 1.029 [0.951, 1.072] | 0.992 [0.936, 1.058] | ok (<= 1.05) |
| addAndGet | 4 | 1.015 [1.005, 1.050] | 0.989 [0.960, 1.031] | ok (<= 1.05) |
| compute | 1 | 1.046 [0.876, 1.176] | 0.990 [0.894, 1.140] | ok (<= 1.05) |
| compute | 4 | 1.021 [0.975, 1.103] | 0.960 [0.878, 1.049] | ok (<= 1.05) |
| getMiss | 1 | 1.074 [1.054, 1.079] | 1.006 [0.993, 1.021] | OVER (> 1.05) |
| getMiss | 4 | 1.053 [1.051, 1.069] | 0.996 [0.993, 1.006] | OVER (> 1.05) |

### Table 4: adapter/eclipseSynchronized, nine rounds, for information

The same run, for information.

![adapter / eclipseSynchronized by operation, 1 thread: 3 bars, from 0.864× (getMiss) to 2.68× (addAndGet)](figures/results-2026-12-05-eclipse-adapters-t3-adapter-eclipsesynchronized-1t.svg)

![adapter / eclipseSynchronized by operation, 4 threads: 3 bars, from 0.115× (getMiss) to 0.359× (compute)](figures/results-2026-12-05-eclipse-adapters-t3-adapter-eclipsesynchronized-4t.svg)

| operation | threads | adapter/eclipseSynchronized |
|---|--:|--:|
| addAndGet | 1 | 2.676 [2.209, 2.765] |
| addAndGet | 4 | 0.332 [0.287, 0.398] |
| compute | 1 | 2.645 [2.394, 2.705] |
| compute | 4 | 0.359 [0.304, 0.389] |
| getMiss | 1 | 0.864 [0.848, 0.872] |
| getMiss | 4 | 0.115 [0.093, 0.120] |

## The mechanism of getMiss

Run `20261205T212750Z`, nine rounds, `getMiss` only. `adapterDirect/j4work` is the adapter class called through its own
type; `adapter/adapterDirect` is the cost of calling the same object through the Eclipse interface type. The gate is
printed for `adapter/j4work`, the only gated ratio of the table.

### Table 5: getMiss, nine rounds, the arm adapterDirect

![adapter / j4work by operation, 1 thread: 1 bars, from 1.07× (getMiss) to 1.07× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapter-j4work-1t.svg)

![adapterDirect / j4work by operation, 1 thread: 1 bars, from 1.01× (getMiss) to 1.01× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapterdirect-j4work-1t.svg)

![adapter / adapterDirect by operation, 1 thread: 1 bars, from 1.07× (getMiss) to 1.07× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapter-adapterdirect-1t.svg)

![j4work / j4work by operation, 1 thread: 1 bars, from 0.989× (getMiss) to 0.989× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-j4work-j4work-1t.svg)

![adapter / j4work by operation, 4 threads: 1 bars, from 1.06× (getMiss) to 1.06× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapter-j4work-4t.svg)

![adapterDirect / j4work by operation, 4 threads: 1 bars, from 1.00× (getMiss) to 1.00× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapterdirect-j4work-4t.svg)

![adapter / adapterDirect by operation, 4 threads: 1 bars, from 1.05× (getMiss) to 1.05× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-adapter-adapterdirect-4t.svg)

![j4work / j4work by operation, 4 threads: 1 bars, from 0.996× (getMiss) to 0.996× (getMiss)](figures/results-2026-12-05-eclipse-adapters-t4-j4work-j4work-4t.svg)

| operation | threads | adapter/j4work | adapterDirect/j4work | adapter/adapterDirect | j4work/j4work | gate on adapter/j4work |
|---|--:|--:|--:|--:|--:|---|
| getMiss | 1 | 1.075 [1.049, 1.095] | 1.008 [0.981, 1.024] | 1.067 [1.045, 1.081] | 0.989 [0.969, 1.028] | OVER (> 1.05) |
| getMiss | 4 | 1.056 [1.049, 1.067] | 1.001 [0.995, 1.020] | 1.054 [1.043, 1.057] | 0.996 [0.985, 1.010] | OVER (> 1.05) |

## Allocation per operation

Run `20261205T174507Z`, one thread, bytes per operation (`gc.alloc.rate.norm`). The recorded file holds the rows of two
more benchmark classes, which this page does not list.

### Table 6: `EclipseMapAdapterAllocationBenchmark`

The three Eclipse map adapters (int-int, int-object, object-object), operations on a present key. The arm `adapter` is
the adapter method and the arm `base` is the method of the class of this library that it calls, both from the same
recorded file, one thread.

![Table 6: EclipseMapAdapterAllocationBenchmark: bytes allocated per operation by arm, 1 thread: 30 bars, from 0 B (intIntAddToValue, adapter) to 34.9 B (objectObjectRemoveThenPut, adapter)](figures/results-2026-12-05-eclipse-adapters-t5-allocation-1t.svg)

| operation | threads | arm | bytes per operation | row in the recorded file |
|---|--:|---|--:|---|
| intIntAddToValue | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intIntAddToValue |
| intIntAddToValue | 1 | base | 0.001 | BindingAllocationBenchmark.ownAddAndGet |
| intIntGet | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intIntGet |
| intIntGetIfAbsentPutPresent | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intIntGetIfAbsentPutPresent |
| intIntGetIfAbsentPutPresent | 1 | base | 0.000 | BindingAllocationBenchmark.ownPutIfAbsent |
| intIntPutOverwrite | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intIntPutOverwrite |
| intIntPutOverwrite | 1 | base | 0.001 | BindingAllocationBenchmark.ownPut |
| intIntRemoveThenPut | 1 | adapter | 32.001 | EclipseMapAdapterAllocationBenchmark.intIntRemoveThenPut |
| intIntRemoveThenPut | 1 | base | 32.001 | BindingAllocationBenchmark.ownRemoveThenPut |
| intIntUpdateValue | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intIntUpdateValue |
| intIntUpdateValue | 1 | base | 0.000 | BindingAllocationBenchmark.ownUpdateValue |
| intObjectGet | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intObjectGet |
| intObjectGet | 1 | base | 0.000 | IntObjectMapAllocationBenchmark.get |
| intObjectGetIfAbsentPutPresent | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intObjectGetIfAbsentPutPresent |
| intObjectGetIfAbsentPutPresent | 1 | base | 0.001 | IntObjectMapAllocationBenchmark.putIfAbsentPresent |
| intObjectPutOverwrite | 1 | adapter | 0.001 | EclipseMapAdapterAllocationBenchmark.intObjectPutOverwrite |
| intObjectPutOverwrite | 1 | base | 0.001 | IntObjectMapAllocationBenchmark.putOverwrite |
| intObjectRemoveThenPut | 1 | adapter | 32.001 | EclipseMapAdapterAllocationBenchmark.intObjectRemoveThenPut |
| intObjectRemoveThenPut | 1 | base | 32.001 | IntObjectMapAllocationBenchmark.removeThenPut |
| intObjectUpdateValue | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.intObjectUpdateValue |
| intObjectUpdateValue | 1 | base | 0.001 | IntObjectMapAllocationBenchmark.compute |
| objectObjectGet | 1 | adapter | 0.000 | EclipseMapAdapterAllocationBenchmark.objectObjectGet |
| objectObjectGetIfAbsentPutPresent | 1 | adapter | 1.457 | EclipseMapAdapterAllocationBenchmark.objectObjectGetIfAbsentPutPresent |
| objectObjectGetIfAbsentPutPresent | 1 | base | 1.457 | GenericMapAllocationBenchmark.putIfAbsent |
| objectObjectPutOverwrite | 1 | adapter | 24.001 | EclipseMapAdapterAllocationBenchmark.objectObjectPutOverwrite |
| objectObjectPutOverwrite | 1 | base | 24.001 | GenericMapAllocationBenchmark.put |
| objectObjectRemoveThenPut | 1 | adapter | 34.887 | EclipseMapAdapterAllocationBenchmark.objectObjectRemoveThenPut |
| objectObjectRemoveThenPut | 1 | base | 34.886 | GenericMapAllocationBenchmark.removeThenPut |
| objectObjectUpdateValue | 1 | adapter | 0.001 | EclipseMapAdapterAllocationBenchmark.objectObjectUpdateValue |
| objectObjectUpdateValue | 1 | base | 0.001 | GenericMapAllocationBenchmark.compute |

### Table 7: `EclipseSetAdapterAllocationBenchmark`

The two Eclipse set adapters (int, object; the object set also through the operations of a `Pool`). The arm `adapter` is
the adapter method and the arm `base` is the method of the class of this library that it calls, both from the same
recorded file, one thread.

![Table 7: EclipseSetAdapterAllocationBenchmark: bytes allocated per operation by arm, 1 thread: 17 bars, from 0 B (intAddPresent, adapter) to 26.9 B (objectRemoveFromPoolThenPut, adapter)](figures/results-2026-12-05-eclipse-adapters-t6-allocation-1t.svg)

| operation | threads | arm | bytes per operation | row in the recorded file |
|---|--:|---|--:|---|
| intAddPresent | 1 | adapter | 0.000 | EclipseSetAdapterAllocationBenchmark.intAddPresent |
| intAddPresent | 1 | base | 0.000 | BindingAllocationBenchmark.ownSetAddPresent |
| intContains | 1 | adapter | 0.000 | EclipseSetAdapterAllocationBenchmark.intContains |
| intRemoveThenAdd | 1 | adapter | 24.001 | EclipseSetAdapterAllocationBenchmark.intRemoveThenAdd |
| intRemoveThenAdd | 1 | base | 24.001 | BindingAllocationBenchmark.ownSetRemoveThenAdd |
| objectAddPresent | 1 | adapter | 1.457 | EclipseSetAdapterAllocationBenchmark.objectAddPresent |
| objectAddPresent | 1 | base | 1.457 | GenericSetAllocationBenchmark.addPresent |
| objectContains | 1 | adapter | 0.000 | EclipseSetAdapterAllocationBenchmark.objectContains |
| objectContains | 1 | base | 0.000 | GenericSetAllocationBenchmark.containsPresent |
| objectGet | 1 | adapter | 0.000 | EclipseSetAdapterAllocationBenchmark.objectGet |
| objectGet | 1 | base | 0.000 | GenericSetAllocationBenchmark.findPresent |
| objectPutPresent | 1 | adapter | 1.457 | EclipseSetAdapterAllocationBenchmark.objectPutPresent |
| objectPutPresent | 1 | base | 1.457 | GenericSetAllocationBenchmark.addOrGetPresent |
| objectRemoveFromPoolThenPut | 1 | adapter | 26.886 | EclipseSetAdapterAllocationBenchmark.objectRemoveFromPoolThenPut |
| objectRemoveFromPoolThenPut | 1 | base | 26.885 | GenericSetAllocationBenchmark.removeAndGetThenAdd |
| objectRemoveThenAdd | 1 | adapter | 26.885 | EclipseSetAdapterAllocationBenchmark.objectRemoveThenAdd |
| objectRemoveThenAdd | 1 | base | 26.886 | GenericSetAllocationBenchmark.removeThenAdd |

## Full listing of the recorded allocation file

Tables 8 to 10 are the full listing of the recorded file, class by class, for reference.

### Table 8: `GenericMapAllocationBenchmark`

The generic map of this library through `ConcurrentMap`.

| benchmark | bytes per operation |
|---|--:|
| `compute` | 0.001 |
| `computeIfAbsent` | 1.457 |
| `computeIfPresent` | 0.001 |
| `merge` | 0.001 |
| `put` | 24.001 |
| `putIfAbsent` | 1.457 |
| `putNew` | 37.656 |
| `removeIfEqualThenPut` | 34.886 |
| `removeThenPut` | 34.886 |
| `replace` | 0.001 |
| `replaceIfEqual` | 0.001 |
| `replaceIfEqualMismatch` | 0.001 |

### Table 9: `IntObjectMapAllocationBenchmark`

The int-object map of this library.

| benchmark | bytes per operation |
|---|--:|
| `compute` | 0.001 |
| `computeIfAbsent` | 0.000 |
| `computeIfPresent` | 0.001 |
| `get` | 0.000 |
| `merge` | 0.001 |
| `putIfAbsentPresent` | 0.001 |
| `putOverwrite` | 0.001 |
| `removeThenPut` | 32.001 |
| `replace` | 0.001 |

### Table 10: `GenericSetAllocationBenchmark`

The generic set of this library.

| benchmark | bytes per operation |
|---|--:|
| `addOrGetPresent` | 1.457 |
| `addPresent` | 1.457 |
| `containsPresent` | 0.000 |
| `findPresent` | 0.000 |
| `removeAndGetThenAdd` | 26.885 |
| `removeThenAdd` | 26.886 |
