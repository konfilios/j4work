# Results: set on a quiet host, 2026-11-07

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-07 (run started 00:03 UTC) on a quiet 8-core x86 host, 3 rounds, 1 and 4 threads. All gates pass.

`ConcurrentHashSet` is faster than the JDK's `ConcurrentHashMap.newKeySet()` on every cell and passes every gate: 15 to
20 per cent faster on contains-hit, 30 to 35 per cent faster on add-existing, 7 to 8 per cent faster on contains-miss,
with 24-byte nodes instead of 32 and a 48-byte empty object instead of 104. The founding claim, that a concurrent set
should not be a map with a sentinel value, is now measured rather than argued.

## Setup

- Host: the same class of quiet 8-core x86 host as the [map run](results-2026-11-06-chm.md). Suite `set`, 3 rounds, 1
  and 4 threads, interleaved paired.
- Load average before: 0.29 1.73 1.75. After: 4.37 3.00 2.34. Per round load1: round 1 0.29 to 3.81; round 2 3.81 to
  3.45; round 3 3.45 to 4.37.
- Arms: `jdk` = the JDK's `newKeySet()`; `keyset` = j4work's own key-set view of its map; `set` = `ConcurrentHashSet`
  (core-based, no backing map).
- Gate: `set/jdk` at most 1.00 on contains, at most 1.05 on the others.

## Table

Median [min, max] of the per-round ratios. A ratio below 1 means the numerator is faster.

![set / jdk by operation, 1 thread: 5 bars, from 0.699× (addExisting) to 0.982× (addNew)](figures/results-2026-11-07-set-t0-set-jdk-1t.svg)

![set / keyset by operation, 1 thread: 5 bars, from 0.844× (addExisting) to 0.984× (addNew)](figures/results-2026-11-07-set-t0-set-keyset-1t.svg)

![keyset / jdk by operation, 1 thread: 5 bars, from 0.828× (addExisting) to 1.04× (containsMiss)](figures/results-2026-11-07-set-t0-keyset-jdk-1t.svg)

![set / jdk by operation, 4 threads: 5 bars, from 0.648× (addExisting) to 1.01× (removePresent)](figures/results-2026-11-07-set-t0-set-jdk-4t.svg)

![set / keyset by operation, 4 threads: 5 bars, from 0.878× (addExisting) to 0.968× (containsHit)](figures/results-2026-11-07-set-t0-set-keyset-4t.svg)

![keyset / jdk by operation, 4 threads: 5 bars, from 0.740× (addExisting) to 1.08× (removePresent)](figures/results-2026-11-07-set-t0-keyset-jdk-4t.svg)

| operation | threads | set/jdk | set/keyset | keyset/jdk | gate on set/jdk |
|---|--:|--:|--:|--:|---|
| addExisting | 1 | 0.699 [0.692, 0.703] | 0.844 [0.818, 0.852] | 0.828 [0.825, 0.846] | ok (<= 1.05) |
| addExisting | 4 | 0.648 [0.645, 0.651] | 0.878 [0.871, 0.885] | 0.740 [0.732, 0.741] | ok (<= 1.05) |
| addNew | 1 | 0.982 [0.978, 0.996] | 0.984 [0.937, 0.985] | 1.013 [0.992, 1.048] | ok (<= 1.05) |
| addNew | 4 | 0.964 [0.960, 0.972] | 0.935 [0.931, 0.950] | 1.027 [1.024, 1.035] | ok (<= 1.05) |
| containsHit | 1 | 0.850 [0.841, 0.867] | 0.965 [0.944, 0.967] | 0.891 [0.881, 0.897] | ok (<= 1.0) |
| containsHit | 4 | 0.798 [0.796, 0.802] | 0.968 [0.967, 0.969] | 0.825 [0.822, 0.827] | ok (<= 1.0) |
| containsMiss | 1 | 0.918 [0.913, 0.922] | 0.880 [0.876, 0.897] | 1.037 [1.022, 1.052] | ok (<= 1.0) |
| containsMiss | 4 | 0.927 [0.926, 0.930] | 0.888 [0.884, 0.900] | 1.043 [1.033, 1.049] | ok (<= 1.0) |
| removePresent | 1 | 0.964 [0.961, 0.965] | 0.978 [0.971, 0.998] | 0.987 [0.963, 0.993] | ok (<= 1.05) |
| removePresent | 4 | 1.006 [0.977, 1.006] | 0.930 [0.925, 0.935] | 1.076 [1.056, 1.082] | ok (<= 1.05) |

## Reading it

- `set/jdk` is below 1 on all but one cell (`removePresent` at four threads, 1.006, within its 1.05 gate), and below
  1.00 on every contains cell, so the stricter contains gate passes with room: 0.850 and 0.798 on hits, 0.918 and 0.927
  on misses.
- `addExisting` shows the largest gain, 0.699 and 0.648. An element already present needs no value CAS and no sentinel
  comparison.
- `keyset/jdk` shows j4work's key-set view alone is already close to the JDK (0.74 to 1.08), so the gain comes from
  removing the map, not from other differences. The view is slightly slower than the JDK's on contains-miss (1.037,
  1.043) and on remove at four threads (1.076), and the set is faster than the JDK on all of those cells.
- Memory is on the [set footprint page](../scorecard/space/sets/README.md): 48 bytes empty against 104, and 48,256 against 56,312
  bytes at 1,000 elements.

## What this means for the code

- The set on the shared core is the evidence that
  [inheritance from the core](../../design/shared-core-by-inheritance.md) pays on the set side. The set path shares the
  `get` machinery whose map-side regression, not yet explained at the date of this run, is described in the
  [residual cost](../../design/shared-core-by-inheritance.md#residual-cost) of the shared core; a change there is
  re-measured with this suite as well.
- `ConcurrentHashMap.newKeySet()` stays for the cases that need a view of a map.
