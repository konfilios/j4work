# Results: set with the lookup loop shapes, 2026-11-07

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-07 (run started 01:51 UTC) on a quiet 8-core x86 host, 3 rounds, 1 and 4 threads. It re-runs the
[first set page](results-2026-11-07-set.md) with both loop shapes; that page stays as written.
[Run 2](#run-2-2026-11-07-key-comparison-restored) follows below.

`ConcurrentHashSet` is below the JDK's `newKeySet()` on every gated cell: 0.905 and 0.952 on dependent hits, 0.960 and
0.813 on dependent misses, 0.73 to 1.00 on the other operations. The tight contains shapes, reported and not gated, are
0.778 and 0.799 on hits and 0.904 and 0.927 on misses. The set's advantage is not an artefact of one loop shape.

## Setup

- Host: the same class of quiet 8-core x86 host as the [map loop-shape run](results-2026-11-07-chm-loop-shapes.md).
  Suite `set`, 3 rounds, 1 and 4 threads, interleaved paired, one fork per arm per cell, 1M elements.
- Load average before: 1.27 2.53 2.30. After: 3.72 2.90 2.53. Per round load1: round 1 1.27 to 3.91; round 2 3.91 to
  3.79; round 3 3.79 to 3.72. The run started about two minutes after the map pass on the same host, whose own
  four-thread load was still decaying: the start is below the 3.0 validity bar of [the method](../method.md) but above the
  1.0 we aim for, and a set of ratios this far from the gate (nothing above 0.99) does not depend on the difference.
- Arms: `jdk` = the JDK's `newKeySet()`; `keyset` = j4work's own key-set view of its map; `set` = `ConcurrentHashSet`
  (core-based, no backing map).
- The `...Dependent` operations compute the next element from the previous answer. A set returns only a boolean, so the
  dependence is a control dependence on the answer, which the CPU can speculate through (the miss loop runs at about 46
  ns, no slower than the independent miss loop). The shape still replaces the independent random index; see
  [benchmark method](../method.md#loop-shape-and-memory-level-parallelism).
- Gate: `set/jdk` at most 1.00 on the dependent contains shapes, at most 1.05 on the others. The tight contains shapes
  are reported as MLP-sensitivity.
- Raw output (`set-paired.txt`, `set-paired-raw.json`, `console.txt`, `header.txt`) of this run was lost to a clean
  build, which wipes the build directory the runner then wrote to; only the tables generated from it remain. The runner
  writes to `j4work-collections-benchmarks/results/remote/<host>/<timestamp>/<pass>/`, which a clean build does not touch. Run 2's
  raw output is kept there.

## Table 1: gated cells

Median [min, max] of the per-round ratios. A ratio below 1 means the numerator is faster.

![set / jdk by operation, 1 thread: 5 bars, from 0.818× (addExisting) to 0.986× (removePresent)](figures/results-2026-11-07-set-loop-shapes-t0-set-jdk-1t.svg)

![set / keyset by operation, 1 thread: 5 bars, from 0.859× (containsMissDependent) to 1.01× (removePresent)](figures/results-2026-11-07-set-loop-shapes-t0-set-keyset-1t.svg)

![keyset / jdk by operation, 1 thread: 5 bars, from 0.854× (addExisting) to 1.12× (containsMissDependent)](figures/results-2026-11-07-set-loop-shapes-t0-keyset-jdk-1t.svg)

![set / jdk by operation, 4 threads: 5 bars, from 0.732× (addExisting) to 1.00× (addNew)](figures/results-2026-11-07-set-loop-shapes-t0-set-jdk-4t.svg)

![set / keyset by operation, 4 threads: 5 bars, from 0.717× (containsMissDependent) to 0.961× (addExisting)](figures/results-2026-11-07-set-loop-shapes-t0-set-keyset-4t.svg)

![keyset / jdk by operation, 4 threads: 5 bars, from 0.762× (addExisting) to 1.13× (containsMissDependent)](figures/results-2026-11-07-set-loop-shapes-t0-keyset-jdk-4t.svg)

| operation | threads | set/jdk | set/keyset | keyset/jdk | gate on set/jdk |
|---|--:|--:|--:|--:|---|
| containsHitDependent | 1 | 0.905 [0.896, 0.923] | 0.892 [0.882, 0.907] | 1.018 [1.004, 1.026] | ok (<= 1.0) |
| containsHitDependent | 4 | 0.952 [0.892, 0.987] | 0.889 [0.868, 0.938] | 1.052 [1.003, 1.097] | ok (<= 1.0) |
| containsMissDependent | 1 | 0.960 [0.944, 0.982] | 0.859 [0.843, 0.867] | 1.120 [1.107, 1.144] | ok (<= 1.0) |
| containsMissDependent | 4 | 0.813 [0.801, 0.931] | 0.717 [0.710, 0.753] | 1.129 [1.080, 1.298] | ok (<= 1.0) |
| addExisting | 1 | 0.818 [0.816, 0.821] | 0.961 [0.948, 0.978] | 0.854 [0.834, 0.863] | ok (<= 1.05) |
| addExisting | 4 | 0.732 [0.732, 0.732] | 0.961 [0.955, 0.972] | 0.762 [0.753, 0.767] | ok (<= 1.05) |
| addNew | 1 | 0.982 [0.977, 1.005] | 0.977 [0.965, 1.005] | 1.000 [0.999, 1.018] | ok (<= 1.05) |
| addNew | 4 | 1.003 [0.957, 1.007] | 0.953 [0.938, 0.994] | 1.021 [1.013, 1.053] | ok (<= 1.05) |
| removePresent | 1 | 0.986 [0.977, 0.988] | 1.009 [0.970, 1.012] | 0.979 [0.974, 1.008] | ok (<= 1.05) |
| removePresent | 4 | 0.987 [0.984, 0.988] | 0.926 [0.920, 0.932] | 1.066 [1.060, 1.070] | ok (<= 1.05) |

## Table 2: tight contains shapes (MLP-sensitivity, not gated)

![set / jdk by operation, 1 thread: 2 bars, from 0.778× (containsHit) to 0.904× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-set-jdk-1t.svg)

![set / keyset by operation, 1 thread: 2 bars, from 0.752× (containsHit) to 0.869× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-set-keyset-1t.svg)

![keyset / jdk by operation, 1 thread: 2 bars, from 1.02× (containsHit) to 1.04× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-keyset-jdk-1t.svg)

![set / jdk by operation, 4 threads: 2 bars, from 0.799× (containsHit) to 0.927× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-set-jdk-4t.svg)

![set / keyset by operation, 4 threads: 2 bars, from 0.794× (containsHit) to 0.893× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-set-keyset-4t.svg)

![keyset / jdk by operation, 4 threads: 2 bars, from 1.01× (containsHit) to 1.04× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t1-keyset-jdk-4t.svg)

| operation | threads | set/jdk | set/keyset | keyset/jdk | MLP-sensitivity |
|---|--:|--:|--:|--:|---|
| containsHit | 1 | 0.778 [0.769, 0.828] | 0.752 [0.749, 0.765] | 1.022 [1.017, 1.105] | not gated |
| containsHit | 4 | 0.799 [0.783, 0.803] | 0.794 [0.787, 0.802] | 1.011 [0.976, 1.015] | not gated |
| containsMiss | 1 | 0.904 [0.898, 0.914] | 0.869 [0.867, 0.872] | 1.042 [1.030, 1.052] | not gated |
| containsMiss | 4 | 0.927 [0.921, 0.932] | 0.893 [0.881, 0.908] | 1.044 [1.021, 1.046] | not gated |

## Table 3: median time per operation, nanoseconds

![Nanoseconds per operation by arm, 1 thread: 4 operations with one bar per arm, from 46.0 ns (set) to 148 ns (keyset)](figures/results-2026-11-07-set-loop-shapes-t2-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 4 operations with one bar per arm, from 52.4 ns (set) to 160 ns (keyset)](figures/results-2026-11-07-set-loop-shapes-t2-ns-4t.svg)

| operation | threads | jdk | keyset | set |
|---|--:|--:|--:|--:|
| containsHit | 1 | 142.3 | 147.5 | 110.7 |
| containsHit | 4 | 159.1 | 159.6 | 127.1 |
| containsMiss | 1 | 69.7 | 72.2 | 62.6 |
| containsMiss | 4 | 74.1 | 76.8 | 68.5 |
| containsHitDependent | 1 | 83.4 | 84.8 | 75.6 |
| containsHitDependent | 4 | 106.0 | 113.3 | 101.3 |
| containsMissDependent | 1 | 47.1 | 53.2 | 46.0 |
| containsMissDependent | 4 | 63.1 | 73.1 | 52.4 |

## Reading it

1. **The expectation is met on every cell.** The largest expected ratio is `addNew` at four threads, 1.003 against 1.05; both
   dependent contains shapes are at or below 0.96 against the stricter 1.00 (the largest, `containsHitDependent` at four
   threads, has a maximum of 0.987).
2. **The set's advantage is a latency advantage, not only a throughput one.** On the dependent hit shape the set is
   0.905 and 0.952 of the JDK's key set (75.6 ns against 83.4 ns at one thread); on the tight hit shape 0.778 and 0.799.
   A 24-byte node instead of 32 and no value read shorten both.
3. **`keyset/jdk` is above 1 on the dependent shapes** (1.018 and 1.052 on hits, 1.120 and 1.129 on misses): j4work's
   own key-set view is slower than the JDK's on a dependent miss, and the `set` is faster than both. Nothing is gated on
   `keyset/jdk`; the view's overhead is a consequence of going through the map layer and is the reason to prefer
   `ConcurrentHashSet` where a set is wanted.
4. **`addExisting` shows the largest gain,** 0.818 and 0.732 (the first set run: 0.699 and 0.648). `removePresent` is at
   parity (0.986 and 0.987). `addNew` is at parity (0.982 and 1.003).
5. **Why the set does not show the map's tight-loop gap:** the set has no tight-loop reference arm of its own (its arms
   are the JDK and the key-set view), so a tight-shape ratio against the JDK does not isolate an instruction-count
   effect of the shared core. Instructions per operation for the set were not measured.

## What this means for the code

- The set on the shared core is faster than the JDK's key set on every cell and in both loop shapes. The
  [shared core by inheritance](../../design/shared-core-by-inheritance.md) pays on the set side.
- The tight-loop residual of the map ([residual cost](../../design/shared-core-by-inheritance.md#residual-cost)) does
  not appear in the set results.
- The `Objects.equals` form of the key comparison (see the [map page](results-2026-11-07-chm-loop-shapes.md#reading-it),
  item 4) is in the set's lookup path too, and the set passes with it.

## Run 2, 2026-11-07: key comparison restored

Run 2 was measured on 2026-11-07 (run started 02:57 UTC); run 1 above is unchanged. **Run 2 differs from run 1
only in the form of `HashNode.hasKey`**, which `SetNode` shares with `MapNode`: it is again the hand-written
`lookupKey == key || lookupKey.equals(key)` instead of `Objects.equals(lookupKey, key)` (see
the [residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core).
The set benchmark itself is unchanged (the new mixed shape belongs to the map suite).

Every gated cell passes except one: `containsMissDependent` at four threads, **set/jdk 1.030 [0.967, 1.038] against a
gate of 1.00**. Run 1 had 0.813 for the same cell.

### Setup

- Load average before: 0.76 2.27 2.32 (the harness waited for the host's load1 to fall below 1.0 after the map pass).
  After: 4.05 3.01 2.59. Per round load1: round 1 0.76 to 3.78; round 2 3.78 to 4.15; round 3 4.15 to 4.05.
- Suite `set`, 3 rounds, 1 and 4 threads, interleaved paired, one fork per arm per cell, 1M elements. Arms and gates as
  in run 1.

### Table 4: gated cells, run 2

![set / jdk by operation, 1 thread: 5 bars, from 0.721× (addExisting) to 0.991× (addNew)](figures/results-2026-11-07-set-loop-shapes-t3-set-jdk-1t.svg)

![set / keyset by operation, 1 thread: 5 bars, from 0.833× (addExisting) to 0.994× (removePresent)](figures/results-2026-11-07-set-loop-shapes-t3-set-keyset-1t.svg)

![keyset / jdk by operation, 1 thread: 5 bars, from 0.864× (addExisting) to 1.12× (containsMissDependent)](figures/results-2026-11-07-set-loop-shapes-t3-keyset-jdk-1t.svg)

![set / jdk by operation, 4 threads: 5 bars, from 0.647× (addExisting) to 1.03× (containsMissDependent)](figures/results-2026-11-07-set-loop-shapes-t3-set-jdk-4t.svg)

![set / keyset by operation, 4 threads: 5 bars, from 0.855× (containsMissDependent) to 0.947× (containsHitDependent)](figures/results-2026-11-07-set-loop-shapes-t3-set-keyset-4t.svg)

![keyset / jdk by operation, 4 threads: 5 bars, from 0.743× (addExisting) to 1.13× (containsMissDependent)](figures/results-2026-11-07-set-loop-shapes-t3-keyset-jdk-4t.svg)

| operation | threads | set/jdk | set/keyset | keyset/jdk | gate on set/jdk |
|---|--:|--:|--:|--:|---|
| containsHitDependent | 1 | 0.915 [0.898, 0.930] | 0.910 [0.886, 0.913] | 1.013 [1.003, 1.022] | ok (<= 1.0) |
| containsHitDependent | 4 | 0.961 [0.852, 0.969] | 0.947 [0.842, 0.980] | 1.011 [0.981, 1.023] | ok (<= 1.0) |
| containsMissDependent | 1 | 0.957 [0.934, 0.985] | 0.856 [0.854, 0.861] | 1.118 [1.093, 1.145] | ok (<= 1.0) |
| containsMissDependent | 4 | 1.030 [0.967, 1.038] | 0.855 [0.849, 0.917] | 1.131 [1.122, 1.224] | **OVER** (> 1.0) |
| addExisting | 1 | 0.721 [0.689, 0.723] | 0.833 [0.830, 0.836] | 0.864 [0.831, 0.865] | ok (<= 1.05) |
| addExisting | 4 | 0.647 [0.639, 0.649] | 0.868 [0.865, 0.870] | 0.743 [0.737, 0.751] | ok (<= 1.05) |
| addNew | 1 | 0.991 [0.985, 0.992] | 0.991 [0.973, 0.998] | 1.001 [0.987, 1.019] | ok (<= 1.05) |
| addNew | 4 | 0.973 [0.971, 0.973] | 0.934 [0.928, 0.941] | 1.040 [1.034, 1.048] | ok (<= 1.05) |
| removePresent | 1 | 0.976 [0.954, 0.978] | 0.994 [0.985, 1.019] | 0.968 [0.959, 0.982] | ok (<= 1.05) |
| removePresent | 4 | 0.979 [0.979, 0.981] | 0.923 [0.920, 0.927] | 1.060 [1.058, 1.064] | ok (<= 1.05) |

### Table 5: tight contains shapes, run 2 (MLP-sensitivity, not gated)

![set / jdk by operation, 1 thread: 2 bars, from 0.781× (containsHit) to 0.922× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t4-set-jdk-1t.svg)

![set / keyset by operation, 1 thread: 2 bars, from 0.887× (containsMiss) to 0.967× (containsHit)](figures/results-2026-11-07-set-loop-shapes-t4-set-keyset-1t.svg)

![keyset / jdk by operation, 1 thread: 2 bars, from 0.819× (containsHit) to 1.05× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t4-keyset-jdk-1t.svg)

![set / jdk by operation, 4 threads: 2 bars, from 0.801× (containsHit) to 0.925× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t4-set-jdk-4t.svg)

![set / keyset by operation, 4 threads: 2 bars, from 0.887× (containsMiss) to 0.960× (containsHit)](figures/results-2026-11-07-set-loop-shapes-t4-set-keyset-4t.svg)

![keyset / jdk by operation, 4 threads: 2 bars, from 0.832× (containsHit) to 1.04× (containsMiss)](figures/results-2026-11-07-set-loop-shapes-t4-keyset-jdk-4t.svg)

| operation | threads | set/jdk | set/keyset | keyset/jdk | MLP-sensitivity |
|---|--:|--:|--:|--:|---|
| containsHit | 1 | 0.781 [0.777, 0.862] | 0.967 [0.953, 0.988] | 0.819 [0.787, 0.891] | not gated |
| containsHit | 4 | 0.801 [0.798, 0.802] | 0.960 [0.960, 0.963] | 0.832 [0.831, 0.835] | not gated |
| containsMiss | 1 | 0.922 [0.919, 0.930] | 0.887 [0.863, 0.888] | 1.048 [1.039, 1.065] | not gated |
| containsMiss | 4 | 0.925 [0.922, 0.933] | 0.887 [0.885, 0.893] | 1.039 [1.036, 1.054] | not gated |

### Table 6: median time per operation, nanoseconds, run 2

![Nanoseconds per operation by arm, 1 thread: 4 operations with one bar per arm, from 45.2 ns (set) to 143 ns (jdk)](figures/results-2026-11-07-set-loop-shapes-t5-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 4 operations with one bar per arm, from 57.8 ns (jdk) to 159 ns (jdk)](figures/results-2026-11-07-set-loop-shapes-t5-ns-4t.svg)

| operation | threads | jdk | keyset | set |
|---|--:|--:|--:|--:|
| containsHit | 1 | 142.8 | 116.7 | 112.8 |
| containsHit | 4 | 158.9 | 132.4 | 127.4 |
| containsMiss | 1 | 69.2 | 72.0 | 63.8 |
| containsMiss | 4 | 73.9 | 77.0 | 68.4 |
| containsHitDependent | 1 | 83.3 | 85.1 | 75.4 |
| containsHitDependent | 4 | 111.0 | 110.8 | 104.9 |
| containsMissDependent | 1 | 47.3 | 52.9 | 45.2 |
| containsMissDependent | 4 | 57.8 | 67.0 | 58.5 |

### Reading run 2

1. **One gated cell is over:** `containsMissDependent`, four threads, set/jdk 1.030 [0.967, 1.038] against 1.00. Per
   round the ratio was 1.038, 1.030, 0.967. The set's own time is steady across the rounds (56.8, 59.5, 58.5 ns) and the
   JDK key set's drifts by 10 per cent (54.7, 57.8, 60.5 ns). In run 1 the same cell was 52.4 ns for the set and 63.1 ns
   for the JDK. It is a four-thread latency cell around 55 to 60 ns where a few nanoseconds decide the sign. At one
   thread the same operation is 0.957 [0.934, 0.985]. The gate was not adjusted.
2. **The rest of the set passes.** Dependent hits 0.915 and 0.961; dependent miss at one thread 0.957; `addExisting`
   0.721 and 0.647; `addNew` 0.991 and 0.973; `removePresent` 0.976 and 0.979. The tight contains shapes are 0.781 and
   0.801 on hits, 0.922 and 0.925 on misses.
3. **The hand-written comparison did not change the set's picture.** The tight rows are within 0.02 of run 1 (hits 0.778
   and 0.799 then; misses 0.904 and 0.927 then).
4. **`keyset/jdk`** (j4work's own key-set view against the JDK's) is 1.013 and 1.011 on dependent hits and 1.118 and
   1.131 on dependent misses, as in run 1; it is not gated.

## Run 3, 2026-11-07: noise floor of the four-thread `containsMissDependent` cell

Run 3 was measured on 2026-11-07; the decision rule below was committed before the run.

Why: in run 2 the cell `containsMissDependent` at four threads was set/jdk 1.030 [0.967, 1.038] against a gate of 1.00,
while the JDK arm alone drifted by 10 per cent between rounds (54.7 to 60.5 ns). The gate margin is zero, the noise is
several per cent, and three rounds cannot decide. Run 3 measures the cell with 9 rounds and measures the noise floor on
the same cell with an **A/A control**: the JDK arm against a second fork of itself (`jdk/jdk`), and the set against a
second fork of itself (`set/set`), interleaved exactly like a real pair.

**Decision rule (fixed before the run, not adjusted afterwards).** For the cell `containsMissDependent`, four threads,
`set/jdk`, gate 1.00, 9 rounds:

1. The cell **passes** if its 9-round median is within the gate (at most 1.00).
2. If the median is over the gate by less than the half-spread of the A/A control `jdk/jdk` (maximum minus minimum of
   its 9 per-round ratios, divided by two), the cell is recorded as **"within the noise floor, passes, gate margin below
   the measurement floor at 4 threads"**.
3. If the median is over the gate by more than that half-spread, the result is reported as a **failure**, with the gate
   unchanged.

Setup: suite `set`, operation `containsMissDependent` only, 4 threads, 9 rounds, arms `set`, `jdk`, `keyset` plus the
twins `jdk#2` and `set#2`; the load of the host is checked below 1.0 before the start.

### Result of run 3

Run started 03:35 UTC. Suite `set`, operation `containsMissDependent` only, 4 threads, 9 rounds, arms `set`, `jdk`,
`keyset` and the A/A twins `jdk#2`, `set#2`, one fork per arm per round, interleaved in a rotating order.

- Load average before: 0.80 2.14 1.92 (the harness waited for load1 to fall below 1.0 after the map pass). After: 4.00
  3.48 2.62.
- Per round load1: round 1: 0.80 to 2.34; round 2: 2.34 to 3.15; round 3: 3.15 to 3.68; round 4: 3.68 to 3.74; round 5:
  3.74 to 3.88; round 6: 3.88 to 3.94; round 7: 3.94 to 4.00; round 8: 4.00 to 4.00; round 9: 4.00 to 4.00.

Per-round ratios (a ratio below 1 means the numerator is faster):

![Result of run 3: ratio per round, 9 groups with one bar per pair, from 0.865× (set/jdk (real pair)) to 1.13× (set/set (A/A))](figures/results-2026-11-07-set-loop-shapes-t6-rounds.svg)

| round | set/jdk (real pair) | jdk/jdk (A/A) | set/set (A/A) |
|--:|--:|--:|--:|
| 1 | 0.872 | 1.112 | 1.013 |
| 2 | 0.950 | 0.957 | 0.976 |
| 3 | 1.049 | 1.043 | 1.134 |
| 4 | 0.900 | 1.022 | 0.961 |
| 5 | 0.957 | 0.976 | 1.015 |
| 6 | 0.982 | 0.950 | 0.947 |
| 7 | 0.993 | 0.919 | 0.970 |
| 8 | 0.865 | 1.000 | 0.909 |
| 9 | 1.038 | 0.920 | 1.037 |

Summary:

![Result of run 3: median ratio by pair: 4 bars, from 0.957× (set/jdk (real pair, gate 1.00)) to 1.22× (keyset/jdk (reported))](figures/results-2026-11-07-set-loop-shapes-t7-pairs.svg)

| pair | median | min | max | half-spread (max - min) / 2 |
|---|--:|--:|--:|--:|
| set/jdk (real pair, gate 1.00) | 0.957 | 0.865 | 1.049 | 0.092 |
| jdk/jdk (A/A control) | 0.976 | 0.919 | 1.112 | 0.097 |
| set/set (A/A control) | 0.976 | 0.909 | 1.134 | 0.112 |
| keyset/jdk (reported) | 1.220 | 1.069 | 1.343 | 0.137 |

Median time per operation, nanoseconds:

![Result of run 3: median ns per operation by arm: 5 bars, from 53.8 ns (set) to 70.9 ns (keyset)](figures/results-2026-11-07-set-loop-shapes-t8-arms.svg)

| arm | implementation | median ns/op |
|---|---|--:|
| set | j4work | 53.8 |
| set#2 | j4work | 55.4 |
| jdk | JDK | 56.3 |
| jdk#2 | JDK | 58.5 |
| keyset | j4work | 70.9 |

**Verdict (rule 1 of the decision rule above): the cell passes.** The 9-round median of `set/jdk` is 0.957, within the
gate of 1.00. The per-round values span 0.865 to 1.049, which is as wide as the A/A control: the JDK key set against a
second fork of itself spans 0.919 to 1.112 (half-spread 0.097) and the set against itself 0.909 to 1.134. Two of the
nine rounds of the real pair are above 1.00 (round 3: 1.049, round 9: 1.038) and the noise floor of a single round is
about plus or minus 0.10, so run 2's 1.030 over three rounds was an ordinary draw from that distribution. Rules 2 and 3
were not needed. The gate is unchanged.
