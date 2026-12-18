# Results: map with the lookup loop shapes, 2026-11-07

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-07 (run started 01:20 UTC) on a quiet 8-core x86 host, 3 rounds, 1 and 4 threads. It supersedes the
gate columns of the [first run](results-2026-11-06-chm.md); that page stays as written.
[Run 2](#run-2-2026-11-07-key-comparison-restored-and-a-dependent-mixed-shape), below, restores the hand-written key
comparison and adds a dependent mixed shape.

Every lookup was measured in two loop shapes (see
[benchmark method](../method.md#loop-shape-and-memory-level-parallelism)): the **dependent** shape,
in which the next key is computed from the previous result, is gated; the **tight** shape, independent random keys with
a constant bound, is reported as MLP-sensitivity and not gated. On the dependent shapes the map on the shared core is at
or below the pre-core map on every cell (0.93 to 1.01). Of the write and mixed cells, all but one pass: `mixed90To10` at
one thread is 1.026 against a gate of 1.02. The tight shape shows the known gap: `getMiss` 1.150 and 1.130, `getHit`
1.015 and 1.007, `computeIfAbsentHit` 1.274 and 1.217.

Two things changed in the code since the first run, and the tight `computeIfAbsentHit` figure moved with the second: the
polish sweep (arithmetic instead of shifts, why-comments, named helpers) and the rewrite of key and value equality as
`Objects.equals(lookup, stored)`. Instructions per operation, measured locally with `bin/perfnorm-local.sh` (they do not
depend on host load), explain the tight cells; see [Reading it](#reading-it).

## Setup

- Host: the same class of quiet 8-core x86 host as in the first run, running the benchmarks jar in a Java 21 JRE
  container. Suite `chm`, 3 rounds, 1 and 4 threads, interleaved paired, one fork per arm per cell, 1M-key map.
- Load average before: 0.19 0.30 0.64. After: 3.81 3.20 2.48 (the benchmark's own four threads).
- Per round load1: round 1 0.19 to 3.83; round 2 3.83 to 3.82; round 3 3.82 to 3.81. The later rounds start at the
  previous round's four-thread load, as in the first run; the start of the run is what must be below 3.0.
- Arms: `jdk`, `extracted` (verbatim extraction), `pretask` (the readable map as it was before the shared core was
  extracted), `j4work` (the
  map on the shared core, at the tip of the branch that added the loop shapes).
- The `...Dependent` operations: for hits (`getHitDependent`, `computeIfAbsentHitDependent`) the value found, which
  equals the key, is unboxed to compute the next key, a data dependence; for misses (`getMissDependent`) the result is
  always null and the next key depends on it only through the null test, a control dependence the CPU can speculate
  through.
- Raw output (`chm-paired.txt`, `chm-paired-raw.json`, `console.txt`, `header.txt`) of this run was lost to a clean
  build, which wipes the build directory the runner then wrote to; only the tables generated from it remain. The runner
  writes to `j4work-collections-benchmarks/results/remote/<host>/<timestamp>/<pass>/`, which a clean build does not
  touch. Run 2's raw output is kept there.

## Table 1: gated cells

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower.

![j4work / pretask by operation, 1 thread: 6 bars, from 0.941× (getMissDependent) to 1.03× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t0-j4work-pretask-1t.svg)

![pretask / extracted by operation, 1 thread: 6 bars, from 0.981× (getMissDependent) to 1.02× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t0-pretask-extracted-1t.svg)

![j4work / jdk by operation, 1 thread: 6 bars, from 0.934× (getMissDependent) to 1.03× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t0-j4work-jdk-1t.svg)

![j4work / pretask by operation, 4 threads: 6 bars, from 0.932× (getMissDependent) to 1.02× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t0-j4work-pretask-4t.svg)

![pretask / extracted by operation, 4 threads: 6 bars, from 0.998× (getHitDependent) to 1.03× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t0-pretask-extracted-4t.svg)

![j4work / jdk by operation, 4 threads: 6 bars, from 0.970× (getMissDependent) to 1.07× (computeIfAbsentHitDependent)](figures/results-2026-11-07-chm-loop-shapes-t0-j4work-jdk-4t.svg)

| operation | threads | j4work/pretask | pretask/extracted | j4work/jdk | gate on j4work/pretask |
|---|--:|--:|--:|--:|---|
| getHitDependent | 1 | 0.977 [0.973, 1.008] | 1.023 [1.011, 1.023] | 0.993 [0.990, 1.001] | ok (<= 1.02) |
| getHitDependent | 4 | 0.955 [0.948, 1.077] | 0.998 [0.969, 1.035] | 1.000 [0.905, 1.058] | ok (<= 1.05) |
| getMissDependent | 1 | 0.941 [0.939, 0.986] | 0.981 [0.978, 1.009] | 0.934 [0.917, 0.989] | ok (<= 1.02) |
| getMissDependent | 4 | 0.932 [0.925, 0.974] | 1.001 [0.978, 1.087] | 0.970 [0.934, 0.986] | ok (<= 1.05) |
| computeIfAbsentHitDependent | 1 | 0.979 [0.977, 0.994] | 0.991 [0.969, 1.020] | 0.989 [0.969, 1.007] | ok (<= 1.02) |
| computeIfAbsentHitDependent | 4 | 1.012 [0.969, 1.033] | 1.009 [0.965, 1.016] | 1.073 [1.023, 1.084] | ok (<= 1.05) |
| putExisting | 1 | 0.988 [0.981, 1.032] | 1.005 [0.978, 1.042] | 1.014 [1.005, 1.039] | ok (<= 1.02) |
| putExisting | 4 | 1.019 [1.006, 1.031] | 1.030 [1.006, 1.054] | 1.032 [1.010, 1.038] | ok (<= 1.05) |
| putNew | 1 | 0.985 [0.979, 0.994] | 0.985 [0.981, 1.006] | 0.992 [0.970, 0.995] | ok (<= 1.02) |
| putNew | 4 | 1.015 [0.964, 1.016] | 1.000 [0.994, 1.063] | 1.042 [1.036, 1.052] | ok (<= 1.05) |
| mixed90To10 | 1 | 1.026 [1.018, 1.027] | 1.025 [1.007, 1.045] | 1.026 [1.025, 1.058] | **OVER** (> 1.02) |
| mixed90To10 | 4 | 1.025 [1.023, 1.026] | 1.034 [1.029, 1.037] | 1.043 [1.019, 1.047] | ok (<= 1.05) |

## Table 2: tight lookup shapes (MLP-sensitivity, not gated)

![j4work / pretask by operation, 1 thread: 3 bars, from 1.01× (getHit) to 1.27× (computeIfAbsentHit)](figures/results-2026-11-07-chm-loop-shapes-t1-j4work-pretask-1t.svg)

![pretask / extracted by operation, 1 thread: 3 bars, from 0.773× (computeIfAbsentHit) to 1.01× (getHit)](figures/results-2026-11-07-chm-loop-shapes-t1-pretask-extracted-1t.svg)

![j4work / jdk by operation, 1 thread: 3 bars, from 0.965× (computeIfAbsentHit) to 1.11× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t1-j4work-jdk-1t.svg)

![j4work / pretask by operation, 4 threads: 3 bars, from 1.01× (getHit) to 1.22× (computeIfAbsentHit)](figures/results-2026-11-07-chm-loop-shapes-t1-j4work-pretask-4t.svg)

![pretask / extracted by operation, 4 threads: 3 bars, from 0.806× (computeIfAbsentHit) to 1.01× (getHit)](figures/results-2026-11-07-chm-loop-shapes-t1-pretask-extracted-4t.svg)

![j4work / jdk by operation, 4 threads: 3 bars, from 0.977× (computeIfAbsentHit) to 1.09× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t1-j4work-jdk-4t.svg)

| operation | threads | j4work/pretask | pretask/extracted | j4work/jdk | MLP-sensitivity |
|---|--:|--:|--:|--:|---|
| getHit | 1 | 1.015 [1.011, 1.016] | 1.006 [1.006, 1.010] | 0.989 [0.988, 1.012] | not gated |
| getHit | 4 | 1.007 [1.003, 1.011] | 1.013 [0.998, 1.016] | 1.006 [1.001, 1.010] | not gated |
| getMiss | 1 | 1.150 [1.131, 1.156] | 1.006 [1.003, 1.010] | 1.114 [1.113, 1.125] | not gated |
| getMiss | 4 | 1.130 [1.123, 1.134] | 0.998 [0.987, 1.001] | 1.088 [1.077, 1.097] | not gated |
| computeIfAbsentHit | 1 | 1.274 [1.233, 1.284] | 0.773 [0.761, 0.774] | 0.965 [0.949, 0.987] | not gated |
| computeIfAbsentHit | 4 | 1.217 [1.217, 1.222] | 0.806 [0.800, 0.806] | 0.977 [0.969, 0.978] | not gated |

## Table 3: median time per operation, nanoseconds

![Nanoseconds per operation by arm, 1 thread: 6 operations with one bar per arm, from 44.4 ns (j4work) to 368 ns (pretask)](figures/results-2026-11-07-chm-loop-shapes-t2-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 6 operations with one bar per arm, from 53.4 ns (j4work) to 418 ns (j4work)](figures/results-2026-11-07-chm-loop-shapes-t2-ns-4t.svg)

| operation | threads | pretask | j4work | jdk | extracted |
|---|--:|--:|--:|--:|--:|
| getHit | 1 | 112.4 | 114.2 | 115.1 | 111.7 |
| getHit | 4 | 129.5 | 130.1 | 129.3 | 127.9 |
| getMiss | 1 | 63.8 | 73.4 | 65.5 | 63.5 |
| getMiss | 4 | 68.3 | 76.9 | 70.7 | 68.2 |
| computeIfAbsentHit | 1 | 114.2 | 145.5 | 150.8 | 150.1 |
| computeIfAbsentHit | 4 | 130.3 | 158.9 | 162.8 | 162.1 |
| getHitDependent | 1 | 367.8 | 359.4 | 361.8 | 359.4 |
| getHitDependent | 4 | 393.4 | 405.9 | 405.8 | 397.4 |
| getMissDependent | 1 | 46.5 | 44.4 | 47.5 | 47.1 |
| getMissDependent | 4 | 57.2 | 53.4 | 56.2 | 56.0 |
| computeIfAbsentHitDependent | 1 | 358.9 | 353.2 | 357.1 | 362.2 |
| computeIfAbsentHitDependent | 4 | 409.7 | 418.0 | 395.1 | 415.2 |

## Reading it

1. **The gate passes on the dependent shapes**, at one and at four threads: `getHitDependent` 0.977 and 0.955,
   `getMissDependent` 0.941 and 0.932, `computeIfAbsentHitDependent` 0.979 and 1.012. In Table 3 the four arms are
   within a few per cent of each other (hits about 360 ns, which is the latency of a lookup that misses the caches
   several times; misses about 45 ns).
2. **Writes pass.** `putExisting` 0.988 and 1.019, `putNew` 0.985 and 1.015. `mixed90To10` passes at four threads
   (1.025) and is over at one thread: **1.026 [1.018, 1.027] against 1.02**. It is 90 per cent tight random hits, so it
   belongs to the same family as the tight column: instructions per operation are 143.1 for `pretask` and 148.3 for
   `j4work` (+3.6 per cent), and the ratio is 1.026. In the first run the same cell was 1.018. We report it as over the
   gate. At this run it was not decided whether a mixed cell should keep a gate that depends on loop shape; run 2 below
   moves the plain mixed cell to the ungated rows and gates a dependent mixed shape instead.
3. **The tight shape shows the gap as a function of instructions per operation.** Local `perfnorm` counts (retired
   instructions per operation, `pretask` against `j4work`): `getHit` 82.7 against 85.8 (+3.7 per cent, ratio 1.015);
   `getMiss` 69.3 against 75.9 (+9.6 per cent, ratio 1.150); `computeIfAbsentHit` 90.3 against 106.6 (+18 per cent,
   ratio 1.274). Cache and TLB misses per operation are the same in both arms in every row. The ordering of the ratios
   follows the ordering of the instruction deltas. See
   the [residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core.
4. **`computeIfAbsentHit` tight moved since the first run** (1.025 then, 1.274 now), and the cause is in the code, not
   in the loop: with the old hand-written key comparison in `HashNode.hasKey` the same loop costs 90.4 instructions per
   operation (equal to `pretask`), with `Objects.equals(lookupKey, key)` it costs 107.2. The `getHit`, `getMiss` and
   `mixed90To10` counts do not change between the two forms. A third form, `lookupKey == key || lookupKey.equals(key)`,
   costs 91.5. `-XX:+PrintInlining` of the current form shows `Objects::equals` inlined into `computeIfAbsent` but the
   `equals` call inside it as `Object::equals ... no static binding`, a virtual call that the compiler did not speculate
   on. Our reading: `Objects.equals` is one shared method whose `equals` call site has seen every receiver class in the
   JVM, so its type profile cannot be used, while a call site inside `hasKey` has a profile of its own (we did not
   capture the inlining tree of the old form to compare). On the dependent shape the same change is invisible (0.979),
   because the lookup latency dominates. Whether to keep `Objects.equals` there is a decision for the maintainers; the
   numbers above are what it costs in a tight loop.
5. **Against the JDK class**, `j4work/jdk` is 0.93 to 1.07 on the gated cells and 1.114 (`getMiss`, one thread) on the
   tight miss loop; `computeIfAbsentHit` tight is 0.965 and 0.977, where the first run had 0.786 (the `pretask` arm is
   the fast one now: 114 ns against 145 ns for `j4work`, 151 ns for the JDK).
6. **Extraction against the JDK class** is within 0.96 to 1.05 on every cell where it was computed, as before.

## What this means for the code

- The shared-core map meets its parity expectation on the shapes that measure a lookup's latency. The residual in the
  tight loop is documented and accepted ([residual cost](../../design/shared-core-by-inheritance.md#residual-cost)).
- The `Objects.equals` form of the key comparison costs 17 instructions per operation in a tight `computeIfAbsent` loop
  and nothing elsewhere that we measured. At this run the decision on it was open; run 2 below restores the
  hand-written comparison.
- Screen any edit of a lookup path with `bin/perfnorm-local.sh` before a quiet-host run; a delta in instructions per
  operation predicts the tight ratio.
- Eight-thread cells and the absolute comparison with the JDK class were not assessed at this run.

## Run 2, 2026-11-07: key comparison restored and a dependent mixed shape

Run 2 was measured on 2026-11-07 (run started 02:21 UTC); run 1 above is unchanged. **Run 2 differs from run 1
only in two things:** `HashNode.hasKey` is again the hand-written `lookupKey == key || lookupKey.equals(key)` instead of
`Objects.equals(lookupKey, key)` (the cause found in run 1, see
the [residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core),
and the benchmark gained `mixed90To10Dependent`, with the plain `mixed90To10` moved to the MLP-sensitivity rows (not
gated). Same host class, same protocol, same arms.

On the dependent shapes and the writes every gated cell passes except one: `getHitDependent` at four threads, **1.052
[1.000, 1.067] against a gate of 1.05**. The tight `computeIfAbsentHit` is back at parity (0.996 and 0.992, run 1: 1.274
and 1.217), which confirms the cause. The new `mixed90To10Dependent` passes (1.016 and 1.022).

### Setup

- Load average before: 0.09 0.33 1.19. After: 3.90 3.23 2.60. Per round load1: round 1 0.09 to 4.12; round 2 4.12 to
  3.74; round 3 3.74 to 3.90 (the benchmark's own four threads).
- Suite `chm`, 3 rounds, 1 and 4 threads, interleaved paired, one fork per arm per cell, 1M-key map.
- Instructions per operation, local `perfnorm` (`pretask` against `j4work`): `computeIfAbsentHit` 91.3 against 90.6
  (run 1 code: 90.5 against 107.2), `getHit` 82.6 against 85.6, `getMiss` 69.3 against 76.3, `mixed90To10` 144.3 against
  148.3.

### Table 4: gated cells, run 2

![j4work / pretask by operation, 1 thread: 6 bars, from 0.937× (getMissDependent) to 1.02× (mixed90To10Dependent)](figures/results-2026-11-07-chm-loop-shapes-t3-j4work-pretask-1t.svg)

![pretask / extracted by operation, 1 thread: 6 bars, from 0.989× (putNew) to 1.03× (mixed90To10Dependent)](figures/results-2026-11-07-chm-loop-shapes-t3-pretask-extracted-1t.svg)

![j4work / jdk by operation, 1 thread: 6 bars, from 0.944× (getMissDependent) to 1.07× (mixed90To10Dependent)](figures/results-2026-11-07-chm-loop-shapes-t3-j4work-jdk-1t.svg)

![j4work / pretask by operation, 4 threads: 6 bars, from 0.915× (getMissDependent) to 1.05× (getHitDependent)](figures/results-2026-11-07-chm-loop-shapes-t3-j4work-pretask-4t.svg)

![pretask / extracted by operation, 4 threads: 6 bars, from 0.954× (getHitDependent) to 1.05× (getMissDependent)](figures/results-2026-11-07-chm-loop-shapes-t3-pretask-extracted-4t.svg)

![j4work / jdk by operation, 4 threads: 6 bars, from 0.909× (getMissDependent) to 1.05× (mixed90To10Dependent)](figures/results-2026-11-07-chm-loop-shapes-t3-j4work-jdk-4t.svg)

| operation | threads | j4work/pretask | pretask/extracted | j4work/jdk | gate on j4work/pretask |
|---|--:|--:|--:|--:|---|
| getHitDependent | 1 | 1.015 [0.987, 1.024] | 1.018 [0.974, 1.036] | 0.998 [0.965, 1.022] | ok (<= 1.02) |
| getHitDependent | 4 | 1.052 [1.000, 1.067] | 0.954 [0.901, 0.966] | 1.012 [1.012, 1.065] | **OVER** (> 1.05) |
| getMissDependent | 1 | 0.937 [0.917, 0.949] | 1.003 [0.983, 1.012] | 0.944 [0.932, 0.972] | ok (<= 1.02) |
| getMissDependent | 4 | 0.915 [0.855, 1.053] | 1.050 [0.928, 1.141] | 0.909 [0.904, 1.041] | ok (<= 1.05) |
| computeIfAbsentHitDependent | 1 | 0.980 [0.962, 1.008] | 1.002 [0.980, 1.004] | 0.991 [0.982, 1.002] | ok (<= 1.02) |
| computeIfAbsentHitDependent | 4 | 1.035 [1.008, 1.090] | 0.986 [0.978, 1.017] | 1.006 [0.963, 1.066] | ok (<= 1.05) |
| mixed90To10Dependent | 1 | 1.016 [0.955, 1.028] | 1.032 [1.023, 1.085] | 1.074 [1.022, 1.076] | ok (<= 1.02) |
| mixed90To10Dependent | 4 | 1.022 [0.943, 1.058] | 0.975 [0.964, 1.090] | 1.047 [0.950, 1.059] | ok (<= 1.05) |
| putExisting | 1 | 0.998 [0.986, 1.017] | 1.015 [1.000, 1.033] | 1.003 [0.874, 1.010] | ok (<= 1.02) |
| putExisting | 4 | 1.022 [1.011, 1.023] | 1.013 [0.999, 1.018] | 1.034 [0.936, 1.060] | ok (<= 1.05) |
| putNew | 1 | 1.003 [1.000, 1.017] | 0.989 [0.970, 0.992] | 1.007 [1.004, 1.009] | ok (<= 1.02) |
| putNew | 4 | 1.012 [1.003, 1.018] | 1.001 [0.999, 1.016] | 1.045 [1.043, 1.051] | ok (<= 1.05) |

### Table 5: tight shapes, run 2 (MLP-sensitivity, not gated)

![j4work / pretask by operation, 1 thread: 4 bars, from 0.996× (computeIfAbsentHit) to 1.16× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t4-j4work-pretask-1t.svg)

![pretask / extracted by operation, 1 thread: 4 bars, from 0.794× (computeIfAbsentHit) to 1.03× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t4-pretask-extracted-1t.svg)

![j4work / jdk by operation, 1 thread: 4 bars, from 0.767× (computeIfAbsentHit) to 1.12× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t4-j4work-jdk-1t.svg)

![j4work / pretask by operation, 4 threads: 4 bars, from 0.992× (computeIfAbsentHit) to 1.13× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t4-j4work-pretask-4t.svg)

![pretask / extracted by operation, 4 threads: 4 bars, from 0.808× (computeIfAbsentHit) to 1.03× (mixed90To10)](figures/results-2026-11-07-chm-loop-shapes-t4-pretask-extracted-4t.svg)

![j4work / jdk by operation, 4 threads: 4 bars, from 0.789× (computeIfAbsentHit) to 1.08× (getMiss)](figures/results-2026-11-07-chm-loop-shapes-t4-j4work-jdk-4t.svg)

| operation | threads | j4work/pretask | pretask/extracted | j4work/jdk | MLP-sensitivity |
|---|--:|--:|--:|--:|---|
| getHit | 1 | 1.005 [0.994, 1.034] | 0.993 [0.989, 1.025] | 1.005 [0.996, 1.036] | not gated |
| getHit | 4 | 1.011 [1.010, 1.014] | 1.005 [1.005, 1.044] | 1.012 [1.009, 1.012] | not gated |
| getMiss | 1 | 1.161 [1.147, 1.179] | 0.987 [0.984, 0.997] | 1.117 [1.117, 1.142] | not gated |
| getMiss | 4 | 1.131 [1.125, 1.136] | 1.001 [0.987, 1.003] | 1.081 [1.079, 1.092] | not gated |
| computeIfAbsentHit | 1 | 0.996 [0.991, 1.005] | 0.794 [0.774, 0.794] | 0.767 [0.767, 0.778] | not gated |
| computeIfAbsentHit | 4 | 0.992 [0.978, 1.007] | 0.808 [0.802, 0.809] | 0.789 [0.781, 0.807] | not gated |
| mixed90To10 | 1 | 1.019 [1.007, 1.037] | 1.028 [1.018, 1.057] | 1.037 [1.026, 1.061] | not gated |
| mixed90To10 | 4 | 1.021 [1.018, 1.021] | 1.031 [1.024, 1.033] | 1.038 [1.032, 1.044] | not gated |

### Table 6: median time per operation, nanoseconds, run 2

![Nanoseconds per operation by arm, 1 thread: 8 operations with one bar per arm, from 43.7 ns (j4work) to 382 ns (j4work)](figures/results-2026-11-07-chm-loop-shapes-t5-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 8 operations with one bar per arm, from 54.2 ns (j4work) to 420 ns (j4work)](figures/results-2026-11-07-chm-loop-shapes-t5-ns-4t.svg)

| operation | threads | pretask | j4work | jdk | extracted |
|---|--:|--:|--:|--:|--:|
| getHit | 1 | 112.9 | 113.5 | 112.9 | 113.5 |
| getHit | 4 | 128.4 | 129.8 | 128.6 | 127.7 |
| getMiss | 1 | 62.3 | 71.8 | 64.2 | 62.7 |
| getMiss | 4 | 68.1 | 76.9 | 71.1 | 68.2 |
| computeIfAbsentHit | 1 | 116.5 | 116.1 | 151.5 | 146.8 |
| computeIfAbsentHit | 4 | 130.6 | 129.6 | 163.4 | 161.7 |
| mixed90To10 | 1 | 166.8 | 170.0 | 164.1 | 161.3 |
| mixed90To10 | 4 | 178.6 | 182.3 | 175.7 | 173.7 |
| getHitDependent | 1 | 361.3 | 366.6 | 367.3 | 354.8 |
| getHitDependent | 4 | 395.4 | 412.9 | 396.2 | 411.2 |
| getMissDependent | 1 | 47.6 | 43.7 | 46.6 | 47.2 |
| getMissDependent | 4 | 58.4 | 54.2 | 59.1 | 55.6 |
| computeIfAbsentHitDependent | 1 | 360.2 | 352.0 | 357.7 | 363.7 |
| computeIfAbsentHitDependent | 4 | 405.5 | 419.6 | 410.0 | 414.8 |
| mixed90To10Dependent | 1 | 375.4 | 381.5 | 357.5 | 363.7 |
| mixed90To10Dependent | 4 | 412.2 | 414.8 | 416.7 | 405.0 |

### Reading run 2

1. **The `Objects.equals` finding is confirmed.** Tight `computeIfAbsentHit` went from 114 ns (`pretask`) against 145.5
   ns (`j4work`) in run 1 to 116.5 against 116.1 ns, and the ratio from 1.274 to 0.996. The other tight rows did not
   move with it: `getMiss` 1.161 and 1.131 (run 1: 1.150, 1.130), `getHit` 1.005 and 1.011 (run 1: 1.015, 1.007). The
   residual of the tight miss loop is the accepted one
   ([residual cost](../../design/shared-core-by-inheritance.md#residual-cost)).
2. **`mixed90To10`.** The tight mix is 1.019 and 1.021 (run 1: 1.026, 1.025), reported. The dependent mix, where the
   value of each lookup or write drives the next key, is 1.016 [0.955, 1.028] and 1.022 [0.943, 1.058]: it passes its
   gates (1.02 and 1.05) but with a wide spread, since 10 per cent of its operations are locked writes.
3. **The one gated cell over: `getHitDependent`, four threads, 1.052 [1.000, 1.067], gate 1.05.** Per round the ratio
   was 1.000, 1.052, 1.067 (run 1, same cell: 0.948, 0.955, 1.077). The absolute medians are 395.4 ns (`pretask`) and
   412.9 ns (`j4work`) in run 2 and 393.4 and 405.9 in run 1; at one thread the same operation is 1.015 [0.987, 1.024].
   This is a four-thread, latency-bound cell with a spread of 0.07 between rounds; whether it is noise or a small real
   cost of the core on a contended hit cannot be settled with three rounds. The gate was not adjusted. The hit path is
   unchanged between run 1 and run 2 except for `hasKey`, and the tight `getHit` (which shares the path) is 1.005 and
   1.011.
4. **Everything else gated passes**, including the writes (`putExisting` 0.998 and 1.022, `putNew` 1.003 and 1.012) and
   the other dependent lookups (`getMissDependent` 0.937 and 0.915, `computeIfAbsentHitDependent` 0.980 and 1.035).

## Run 3, 2026-11-07: noise floor of the four-thread `getHitDependent` cell

Run 3 was measured on 2026-11-07; the decision rule below was committed before the run.

Why: in run 2 the cell `getHitDependent` at four threads was 1.052 [1.000, 1.067] against a gate of 1.05, with per-round
ratios that span 0.1 over the two runs. A gate whose noise floor exceeds its margin cannot be judged with three rounds.
Run 3 measures the cell with 9 rounds and measures the noise floor of the method on the same cell with an **A/A
control**: the `pretask` arm against a second fork of the same `pretask` jar (`pretask/pretask`), interleaved exactly
like a real pair, and the same for the JDK arm (`jdk/jdk`). A parity threshold on a non-deterministic producer is
meaningful only once the incumbent has been measured against itself.

**Decision rule (fixed before the run, not adjusted afterwards).** For the cell `getHitDependent`, four threads,
`j4work/pretask`, gate 1.05, 9 rounds:

1. The cell **passes** if its 9-round median is within the gate (at most 1.05).
2. If the median is over the gate by less than the half-spread of the A/A control `pretask/pretask` (maximum minus
   minimum of its 9 per-round ratios, divided by two), the cell is recorded as **"within the noise floor, passes, gate
   margin below the measurement floor at 4 threads"**.
3. If the median is over the gate by more than that half-spread, the result is reported as a **failure**, with the gate
   unchanged.

Setup: suite `chm`, operation `getHitDependent` only, 4 threads, 9 rounds, arms `pretask`, `j4work`, `jdk` plus the
twins `pretask#2` and `jdk#2`; the load of the host is checked below 1.0 before the start.

### Result of run 3

Run started 03:27 UTC. Suite `chm`, operation `getHitDependent` only, 4 threads, 9 rounds, arms `pretask`, `j4work`,
`jdk` and the A/A twins `pretask#2`, `jdk#2`, one fork per arm per round, interleaved in a rotating order.

- Load average before: 0.17 0.29 1.16. After: 4.19 3.01 2.14.
- Per round load1: round 1: 0.17 to 2.13; round 2: 2.13 to 3.04; round 3: 3.04 to 3.51; round 4: 3.51 to 3.62; round 5:
  3.62 to 3.81; round 6: 3.81 to 4.32; round 7: 4.32 to 3.85; round 8: 3.85 to 3.93; round 9: 3.93 to 4.19.

Per-round ratios (a ratio above 1 means the numerator is slower):

![Result of run 3: ratio per round, 9 groups with one bar per pair, from 0.846× (jdk/jdk (A/A)) to 1.17× (j4work/pretask (real pair))](figures/results-2026-11-07-chm-loop-shapes-t6-rounds.svg)

| round | j4work/pretask (real pair) | pretask/pretask (A/A) | jdk/jdk (A/A) |
|--:|--:|--:|--:|
| 1 | 1.073 | 1.065 | 0.935 |
| 2 | 1.001 | 1.114 | 0.992 |
| 3 | 1.046 | 1.004 | 0.982 |
| 4 | 0.985 | 1.039 | 1.155 |
| 5 | 1.166 | 0.956 | 0.846 |
| 6 | 0.911 | 1.132 | 1.046 |
| 7 | 0.969 | 1.074 | 1.011 |
| 8 | 1.083 | 0.968 | 1.019 |
| 9 | 1.008 | 1.018 | 1.052 |

Summary:

![Result of run 3: median ratio by pair: 4 bars, from 1.01× (j4work/pretask (real pair, gate 1.05)) to 1.04× (pretask/pretask (A/A control))](figures/results-2026-11-07-chm-loop-shapes-t7-pairs.svg)

| pair | median | min | max | half-spread (max - min) / 2 |
|---|--:|--:|--:|--:|
| j4work/pretask (real pair, gate 1.05) | 1.008 | 0.911 | 1.166 | 0.127 |
| pretask/pretask (A/A control) | 1.039 | 0.956 | 1.132 | 0.088 |
| jdk/jdk (A/A control) | 1.011 | 0.846 | 1.155 | 0.155 |
| j4work/jdk (reported) | 1.026 | 0.954 | 1.242 | 0.144 |

Median time per operation, nanoseconds:

![Result of run 3: median ns per operation by arm: 5 bars, from 400 ns (pretask#2) to 427 ns (j4work)](figures/results-2026-11-07-chm-loop-shapes-t8-arms.svg)

| arm | implementation | median ns/op |
|---|---|--:|
| pretask | j4work | 415.6 |
| pretask#2 | j4work | 399.8 |
| j4work | j4work | 426.6 |
| jdk | JDK | 411.0 |
| jdk#2 | JDK | 402.3 |

**Verdict (rule 1 of the decision rule above): the cell passes.** The 9-round median of `j4work/pretask` is 1.008,
within the gate of 1.05. The A/A control shows why three rounds could not decide: `pretask` against a second fork of
itself has a median of 1.039 and a per-round range from 0.956 to 1.132 (half-spread 0.088), and `jdk/jdk` ranges from
0.846 to 1.155. The noise floor of this cell under this method is about plus or minus 0.09 per round, nearly twice the
gate margin of 0.05 when the true ratio is 1.00; only the median over many rounds can be compared with it. Rules 2 and 3
were not needed. The gate is unchanged.
