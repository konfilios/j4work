# Results: map on a quiet host, 2026-11-06

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-06 (run started 23:39 UTC) on a quiet 8-core x86 host, 3 rounds, 1 and 4 threads. The set suite of
the following day is on [its own page](results-2026-11-07-set.md).

First paired parity run of the map on a quiet host. The readable rewrite costs nothing measurable against the verbatim
extraction (every cell 0.77 to 1.04, and `computeIfAbsentHit` is 20 to 23 per cent faster, explained in
[readability rules](../../contributing/readability-rules.md)). The extraction is within 0.97 to 1.04 of the JDK class. The
map on the shared core fails the gate on `getMiss` (1.175 at one thread, 1.119 at four against the pre-core rewrite) and
is marginally over at one thread on `getHit` and `computeIfAbsentHit` (1.024 and 1.025); writes are at parity. At this run the cause
of the `getMiss` gap was not known; it is explained in the
[residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core.

## Setup

- Host: a quiet 8-core x86 host (load average 0.43 before the run), running the benchmarks jar in a Java 21 JRE
  container; no Java installed on the host. See [method](../method.md).
- Suite `chm`, 3 rounds, 1 and 4 threads, interleaved paired, 1M-key map.
- Load average before: 0.43 0.23 0.17. After: 3.91 3.01 2.09 (the benchmark's own four threads).
- Per round load1: round 1 0.52 to 3.97; round 2 3.97 to 3.98; round 3 3.98 to 3.91.
- Arms: `jdk` = `java.util.concurrent.ConcurrentHashMap`; `extracted` = verbatim extraction; `pretask` = the readable
  rewrite before the shared core; `j4work` = the map on the shared core (`ConcurrentHashTable` plus map layer).
- Raw output kept with the run: `chm-paired.txt`, `chm-paired-raw.json`, `console.txt`, `header.txt`.

## Table

Each cell is median [min, max] of the per-round ratios. A ratio above 1 means the numerator arm is slower. The gate
column judges `j4work/pretask`: at most 1.02 at one thread, at most 1.05 at four.

![j4work / pretask by operation, 1 thread: 6 bars, from 0.973× (putExisting) to 1.18× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-pretask-1t.svg)

![pretask / extracted by operation, 1 thread: 6 bars, from 0.772× (computeIfAbsentHit) to 1.04× (putExisting)](figures/results-2026-11-06-chm-t0-pretask-extracted-1t.svg)

![j4work / extracted by operation, 1 thread: 6 bars, from 0.791× (computeIfAbsentHit) to 1.14× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-extracted-1t.svg)

![j4work / jdk by operation, 1 thread: 6 bars, from 0.786× (computeIfAbsentHit) to 1.13× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-jdk-1t.svg)

![extracted / jdk by operation, 1 thread: 6 bars, from 0.995× (getHit) to 1.02× (putNew)](figures/results-2026-11-06-chm-t0-extracted-jdk-1t.svg)

![j4work / pretask by operation, 4 threads: 6 bars, from 1.00× (putNew) to 1.12× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-pretask-4t.svg)

![pretask / extracted by operation, 4 threads: 6 bars, from 0.799× (computeIfAbsentHit) to 1.03× (mixed90To10)](figures/results-2026-11-06-chm-t0-pretask-extracted-4t.svg)

![j4work / extracted by operation, 4 threads: 6 bars, from 0.812× (computeIfAbsentHit) to 1.13× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-extracted-4t.svg)

![j4work / jdk by operation, 4 threads: 6 bars, from 0.809× (computeIfAbsentHit) to 1.08× (getMiss)](figures/results-2026-11-06-chm-t0-j4work-jdk-4t.svg)

![extracted / jdk by operation, 4 threads: 6 bars, from 0.971× (getMiss) to 1.04× (putNew)](figures/results-2026-11-06-chm-t0-extracted-jdk-4t.svg)

| operation | threads | j4work/pretask | pretask/extracted | j4work/extracted | j4work/jdk | extracted/jdk | gate on j4work/pretask |
|---|--:|--:|--:|--:|--:|--:|---|
| computeIfAbsentHit | 1 | 1.025 [1.003, 1.027] | 0.772 [0.767, 0.775] | 0.791 [0.769, 0.796] | 0.786 [0.777, 0.795] | 0.999 [0.994, 1.011] | OVER (> 1.02) |
| computeIfAbsentHit | 4 | 1.017 [1.012, 1.052] | 0.799 [0.772, 0.810] | 0.812 [0.808, 0.824] | 0.809 [0.807, 0.810] | 0.996 [0.983, 0.999] | ok (<= 1.05) |
| getHit | 1 | 1.024 [1.015, 1.025] | 1.016 [0.998, 1.027] | 1.040 [1.022, 1.042] | 1.024 [1.005, 1.036] | 0.995 [0.965, 1.001] | OVER (> 1.02) |
| getHit | 4 | 1.014 [1.009, 1.037] | 1.000 [0.981, 1.006] | 1.015 [1.014, 1.017] | 1.010 [1.009, 1.043] | 0.994 [0.993, 1.028] | ok (<= 1.05) |
| getMiss | 1 | 1.175 [1.151, 1.182] | 0.973 [0.966, 0.998] | 1.142 [1.120, 1.173] | 1.130 [1.106, 1.144] | 1.002 [0.943, 1.009] | OVER (> 1.02) |
| getMiss | 4 | 1.119 [1.112, 1.135] | 0.993 [0.952, 1.014] | 1.127 [1.058, 1.135] | 1.085 [1.080, 1.094] | 0.971 [0.951, 1.026] | OVER (> 1.05) |
| mixed90To10 | 1 | 1.018 [0.996, 1.048] | 1.036 [1.014, 1.039] | 1.033 [1.032, 1.090] | 1.041 [1.034, 1.046] | 1.002 [0.960, 1.008] | ok (<= 1.02) |
| mixed90To10 | 4 | 1.024 [1.022, 1.025] | 1.032 [1.024, 1.032] | 1.055 [1.049, 1.058] | 1.040 [1.037, 1.041] | 0.984 [0.983, 0.991] | ok (<= 1.05) |
| putExisting | 1 | 0.973 [0.872, 0.977] | 1.038 [1.015, 1.156] | 1.008 [0.988, 1.014] | 1.000 [1.000, 1.012] | 0.998 [0.992, 1.012] | ok (<= 1.02) |
| putExisting | 4 | 1.011 [1.003, 1.017] | 1.003 [1.001, 1.016] | 1.012 [1.006, 1.034] | 1.015 [1.009, 1.032] | 1.003 [0.998, 1.003] | ok (<= 1.05) |
| putNew | 1 | 0.996 [0.978, 0.999] | 0.980 [0.964, 0.994] | 0.972 [0.960, 0.979] | 1.000 [0.948, 1.002] | 1.021 [0.975, 1.043] | ok (<= 1.02) |
| putNew | 4 | 1.004 [1.003, 1.010] | 1.003 [1.001, 1.010] | 1.011 [1.006, 1.014] | 1.050 [1.023, 1.054] | 1.042 [1.009, 1.044] | ok (<= 1.05) |

## Reading it

1. **The readable rewrite costs nothing measurable.** `pretask/extracted` is 0.97 to 1.04 on every cell except
   `computeIfAbsentHit`. The per-write `BinUpdate` record, the one allocation the rewrite adds on locked writes, is
   scalar-replaced: `putNew` 0.980 at one thread, `putExisting` 1.038 at one thread (one noisy round, range 1.015 to
   1.156).
2. **`computeIfAbsentHit` is 20 to 23 per cent faster in the rewrite** (0.772 and 0.799). Explained: the upstream method
   exceeds the JIT's inlining budget. See [readability rules](../../contributing/readability-rules.md).
3. **The shared core fails the gate on `getMiss`:** 1.175 [1.151, 1.182] at one thread, 1.119 [1.112, 1.135] at four.
   `getHit` (1.024) and `computeIfAbsentHit` (1.025) are marginally over at one thread; every write cell is at or under
   1.011 except the gated cells above. At this run the cause of the `getMiss` gap was not known; it is explained in the
   [residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core.
4. **Extraction against the JDK class:** 0.97 to 1.04 per cell. The worst are `putNew` at four threads (1.042) and
   `mixed90To10` at four threads (1.032). The likely residual is the `CounterProbe` thread-local (upstream reads a field
   of `Thread` directly), which sits on the contended counter path; it is accepted.

## What this means for the code

- The readable form (rules 1 to 18 in [readability rules](../../contributing/readability-rules.md)) is not a performance risk by
  itself; keep splitting.
- At this run the core's `get` path was the open item. A change to the lookup path is measured against `pretask`,
  not only against the JDK.
- 8-thread cells and the absolute comparison with the JDK class were not run; they remain "not assessed".

## Correction, 2026-11-30

Point 1 of "Reading it" concluded from throughput alone that the per-write `BinUpdate` record is scalar-replaced. A later
allocation measurement, the [generic map writes, allocation](results-2026-11-23-generic-write-allocation.md) of
2026-11-23, shows 24 B per overwriting `put` of a present key and 37.7 B per `put` of a new key, so the allocation is not
removed on that path. The throughput figures of this page stand.
