# Results: do open classes cost time? Sets, 2026-11-25

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-24 and 2026-11-25 on a quiet host: 3 rounds for the generic set, 3 and then 9 rounds for the
primitive sets, threads 1 and 4. The result is no difference beyond the noise, and `final` stays off.

**The question.** Before, the published collection classes and the protected operations they are built on were `final`,
and the bases were public. Now the classes and the operations are open and the bases are package-private. Does a call
cost more time? The gate is that the time of the j4work arm relative to the JDK arm on the new build is within 1.05 of
the same ratio on the old build, on every cell. A cell over it is judged against its A/A range, as the [benchmark
method](../method.md) says.

**The answer: no difference beyond the noise; `final` stays off.** (1) Generic set, three rounds: `set/jdk` runs from
0.918 to 1.012 and `keyset/jdk` from 0.810 to 1.018, and no cell is over 1.05. (2) Primitive sets, three rounds: two
cells were over 1.05, the `int` set's `containsMissDependent` at 1 thread (1.092) and the `long` set's `addExisting` at
4 threads (1.534). As the method prescribes, nine rounds of these operations followed. (3) Primitive sets, nine rounds:
every cell is from 0.947 to 1.042. For the `long` set's `addExisting` at 4 threads the nine-round median [min, max] of
`j4workLong/jdkLong` is 0.519 [0.350, 0.562] on the old build and 0.518 [0.354, 0.561] on the new. In both builds the
per-round ratio takes values near both ends of that range, so a three-round median lands on either end: 3 of 9 rounds
are from 0.350 to 0.353 on the old build and 2 of 9 are 0.354 on the new, and the others are from 0.478 to 0.564. (4)
The verdict is no difference beyond the noise.

## Setup

- **Old** is the build `20261124-open-classes-old`,
  **new** is the build `20261124-open-classes-new`. Between them: the table classes moved to another package,
  the bases are package-private, `final` is removed from the collection classes and the protected operations, the module
  is compiled for Java release 17 in place of 21, and `Math.clamp` is replaced by a helper (`countAsInt`).

The old and the new build ran one after the other, hours apart, not interleaved in one run: the ratio to the JDK arm of
the same run is what is compared. A run is valid when its first load1 is below 3.0.

Runs, per suite (arms `set`, `keyset` and `jdk` in the generic suite, `j4work` and `jdk` in the primitive one with
`j4workLong` and `jdkLong` added; the A/A pair of each suite is named in its section):

- **Generic set, suite `set`**, 3 rounds, threads 1 and 4. Old: 2026-11-25, load1 at the start 1.45, load average after
  3.88 3.40 2.84. New: 2026-11-24, load1 at the start 0.75, load average after 4.38 3.89 3.15. Raw files, old:
  [table](../../../data/experiments/raw/open-classes-old-set-paired.txt), [header](../../../data/experiments/raw/open-classes-old-set-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-set-paired-raw.json); new: [table](../../../data/experiments/raw/open-classes-new-set-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-set-header.txt), [rounds](../../../data/experiments/raw/open-classes-new-set-paired-raw.json).
- **Primitive sets, suite `primitive-set`**, 3 rounds, threads 1 and 4. Old: 2026-11-24, load1 at the start 2.84, load
  average after 3.79 3.12 2.83. New: 2026-11-25, load1 at the start 0.45, load average after 4.16 3.30 2.82. Raw files,
  old: [table](../../../data/experiments/raw/open-classes-old-primitive-set-paired.txt),
  [header](../../../data/experiments/raw/open-classes-old-primitive-set-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-primitive-set-paired-raw.json); new:
  [table](../../../data/experiments/raw/open-classes-new-primitive-set-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-primitive-set-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-new-primitive-set-paired-raw.json).
- **Primitive sets, suite `primitive-set`**, 9 rounds, threads 1 and 4. Old: 2026-11-25, load1 at the start 1.08, load
  average after 3.76 2.88 2.67. New: 2026-11-25, load1 at the start 0.44, load average after 3.37 2.77 2.58. Raw files,
  old: [table](../../../data/experiments/raw/open-classes-old-primitive-set-9-rounds-paired.txt),
  [header](../../../data/experiments/raw/open-classes-old-primitive-set-9-rounds-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-primitive-set-9-rounds-paired-raw.json); new:
  [table](../../../data/experiments/raw/open-classes-new-primitive-set-9-rounds-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-primitive-set-9-rounds-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-new-primitive-set-9-rounds-paired-raw.json).

One more run of the generic set, on the old build, started with load1 3.48, above the limit, and is not assessed: it is
in no table. Its files are [header](../../../data/experiments/raw/open-classes-old-set-not-assessed-header.txt),
[table](../../../data/experiments/raw/open-classes-old-set-not-assessed-paired.txt) and
[rounds](../../../data/experiments/raw/open-classes-old-set-not-assessed-paired-raw.json). The charts are rendered from the transcription of
the tables by `bin/results-figures.sh`.

## Generic set, three rounds

The arm `jdk` is the JDK's `ConcurrentHashMap.newKeySet()`, the arm `keyset` is the key-set view of the j4work map, and
the arm `set` is `ConcurrentHashSet`. Family `set` is the ratio `set/jdk`, family `keyset` the ratio `keyset/jdk`; the
pair `set/keyset` is not a ratio to the JDK arm and has no row. The A/A columns are the median [min, max] of the control
pair `jdk/jdk`, the JDK arm against its own second fork, on the same build, and are the same in both families. At 4
threads `containsMissDependent` is lower against the JDK arm on the new build in both families (0.918 and 0.810); the
`jdk/jdk` A/A of that cell ranges 0.817 to 1.085 on the old build and 0.897 to 1.268 on the new.

### Table 1: generic set, three rounds

![New / old by operation, set, 1 thread: 7 bars, from 0.967× (addExisting) to 1.01× (addNew)](figures/results-2026-11-open-classes-sets-t0-new-old-set-1t.svg)

![New / old by operation, set, 4 threads: 7 bars, from 0.918× (containsMissDependent) to 1.01× (addExisting)](figures/results-2026-11-open-classes-sets-t0-new-old-set-4t.svg)

![New / old by operation, keyset, 1 thread: 7 bars, from 0.949× (containsMissDependent) to 1.02× (removePresent)](figures/results-2026-11-open-classes-sets-t0-new-old-keyset-1t.svg)

![New / old by operation, keyset, 4 threads: 7 bars, from 0.810× (containsMissDependent) to 1.01× (addExisting)](figures/results-2026-11-open-classes-sets-t0-new-old-keyset-4t.svg)

| Operation | Threads | Family | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|---|
| addExisting | 1 | set | 0.769 | 0.744 | 0.967 | 0.997 [0.974, 1.005] | 0.998 [0.970, 1.006] |
| addExisting | 4 | set | 1.299 | 1.307 | 1.006 | 0.646 [0.640, 1.558] | 0.990 [0.990, 1.018] |
| addExisting | 1 | keyset | 0.785 | 0.771 | 0.982 | 0.997 [0.974, 1.005] | 0.998 [0.970, 1.006] |
| addExisting | 4 | keyset | 1.324 | 1.335 | 1.008 | 0.646 [0.640, 1.558] | 0.990 [0.990, 1.018] |
| addNew | 1 | set | 3.150 | 3.189 | 1.012 | 0.990 [0.960, 1.014] | 1.003 [1.001, 1.015] |
| addNew | 4 | set | 2.920 | 2.926 | 1.002 | 1.002 [0.986, 1.025] | 0.992 [0.961, 0.998] |
| addNew | 1 | keyset | 3.246 | 3.274 | 1.009 | 0.990 [0.960, 1.014] | 1.003 [1.001, 1.015] |
| addNew | 4 | keyset | 3.074 | 3.094 | 1.007 | 1.002 [0.986, 1.025] | 0.992 [0.961, 0.998] |
| containsHit | 1 | set | 1.440 | 1.447 | 1.005 | 0.997 [0.992, 1.015] | 0.998 [0.990, 1.010] |
| containsHit | 4 | set | 1.454 | 1.446 | 0.994 | 1.000 [0.974, 1.004] | 0.993 [0.992, 1.010] |
| containsHit | 1 | keyset | 1.490 | 1.484 | 0.996 | 0.997 [0.992, 1.015] | 0.998 [0.990, 1.010] |
| containsHit | 4 | keyset | 1.510 | 1.496 | 0.991 | 1.000 [0.974, 1.004] | 0.993 [0.992, 1.010] |
| containsHitDependent | 1 | set | 1.409 | 1.380 | 0.979 | 1.008 [0.998, 1.025] | 0.996 [0.982, 1.000] |
| containsHitDependent | 4 | set | 1.558 | 1.457 | 0.935 | 0.897 [0.839, 1.012] | 1.061 [0.906, 1.073] |
| containsHitDependent | 1 | keyset | 1.508 | 1.514 | 1.004 | 1.008 [0.998, 1.025] | 0.996 [0.982, 1.000] |
| containsHitDependent | 4 | keyset | 1.692 | 1.610 | 0.952 | 0.897 [0.839, 1.012] | 1.061 [0.906, 1.073] |
| containsMiss | 1 | set | 4.508 | 4.482 | 0.994 | 0.982 [0.960, 1.034] | 0.985 [0.968, 0.997] |
| containsMiss | 4 | set | 3.952 | 3.887 | 0.984 | 1.021 [1.018, 1.036] | 1.011 [1.007, 1.016] |
| containsMiss | 1 | keyset | 5.088 | 5.168 | 1.016 | 0.982 [0.960, 1.034] | 0.985 [0.968, 0.997] |
| containsMiss | 4 | keyset | 4.422 | 4.431 | 1.002 | 1.021 [1.018, 1.036] | 1.011 [1.007, 1.016] |
| containsMissDependent | 1 | set | 4.640 | 4.555 | 0.982 | 0.988 [0.940, 0.989] | 1.069 [1.021, 1.125] |
| containsMissDependent | 4 | set | 3.323 | 3.052 | 0.918 | 1.011 [0.817, 1.085] | 1.034 [0.897, 1.268] |
| containsMissDependent | 1 | keyset | 5.708 | 5.415 | 0.949 | 0.988 [0.940, 0.989] | 1.069 [1.021, 1.125] |
| containsMissDependent | 4 | keyset | 4.360 | 3.533 | 0.810 | 1.011 [0.817, 1.085] | 1.034 [0.897, 1.268] |
| removePresent | 1 | set | 1.810 | 1.816 | 1.003 | 0.989 [0.988, 1.009] | 1.011 [0.983, 1.022] |
| removePresent | 4 | set | 1.625 | 1.623 | 0.999 | 0.991 [0.982, 0.999] | 0.989 [0.989, 1.009] |
| removePresent | 1 | keyset | 1.792 | 1.824 | 1.018 | 0.989 [0.988, 1.009] | 1.011 [0.983, 1.022] |
| removePresent | 4 | keyset | 1.755 | 1.763 | 1.005 | 0.991 [0.982, 0.999] | 0.989 [0.989, 1.009] |

## Primitive sets, three rounds

Family `int` is the ratio `j4work/jdk` of `IntConcurrentHashSet` to the boxed JDK set, family `long` the ratio
`j4workLong/jdkLong`. The A/A columns are the median [min, max] of the control pair `j4work/j4work`, the `int` set
against its own second fork; the run has no A/A twin for the `long` set, so those cells are left out. The cells over
1.05 are `containsMissDependent` of the `int` set at 1 thread and `addExisting` of the `long` set at 4 threads.

### Table 2: primitive sets, three rounds

![New / old by operation, int, 1 thread: 7 bars, from 0.984× (removePresent) to 1.09× (containsMissDependent)](figures/results-2026-11-open-classes-sets-t1-new-old-int-1t.svg)

![New / old by operation, int, 4 threads: 7 bars, from 0.905× (containsHitDependent) to 1.01× (containsMissDependent)](figures/results-2026-11-open-classes-sets-t1-new-old-int-4t.svg)

![New / old by operation, long, 1 thread: 7 bars, from 0.980× (addNew) to 1.04× (containsMissDependent)](figures/results-2026-11-open-classes-sets-t1-new-old-long-1t.svg)

![New / old by operation, long, 4 threads: 7 bars, from 0.930× (addNew) to 1.53× (addExisting)](figures/results-2026-11-open-classes-sets-t1-new-old-long-4t.svg)

| Operation | Threads | Family | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|---|
| addExisting | 1 | int | 0.336 | 0.335 | 0.997 | 1.021 [0.974, 1.025] | 1.002 [1.002, 1.008] |
| addExisting | 4 | int | 0.563 | 0.568 | 1.009 | 0.998 [0.997, 0.998] | 0.996 [0.994, 1.001] |
| addExisting | 1 | long | 0.331 | 0.326 | 0.985 | - | - |
| addExisting | 4 | long | 0.352 | 0.540 | 1.534 | - | - |
| addNew | 1 | int | 0.792 | 0.796 | 1.005 | 1.015 [0.992, 1.067] | 0.993 [0.993, 1.001] |
| addNew | 4 | int | 0.941 | 0.940 | 0.999 | 1.022 [1.002, 1.166] | 0.979 [0.969, 1.024] |
| addNew | 1 | long | 0.800 | 0.784 | 0.980 | - | - |
| addNew | 4 | long | 1.003 | 0.933 | 0.930 | - | - |
| containsHit | 1 | int | 0.647 | 0.656 | 1.014 | 0.996 [0.966, 1.001] | 0.993 [0.988, 1.021] |
| containsHit | 4 | int | 0.638 | 0.642 | 1.006 | 1.001 [0.994, 1.002] | 1.004 [0.997, 1.005] |
| containsHit | 1 | long | 0.629 | 0.635 | 1.010 | - | - |
| containsHit | 4 | long | 0.609 | 0.609 | 1.000 | - | - |
| containsHitDependent | 1 | int | 0.724 | 0.721 | 0.996 | 0.982 [0.981, 0.983] | 1.021 [0.979, 1.021] |
| containsHitDependent | 4 | int | 0.640 | 0.579 | 0.905 | 0.945 [0.772, 1.043] | 0.992 [0.989, 1.026] |
| containsHitDependent | 1 | long | 0.706 | 0.711 | 1.007 | - | - |
| containsHitDependent | 4 | long | 0.518 | 0.530 | 1.023 | - | - |
| containsMiss | 1 | int | 0.634 | 0.632 | 0.997 | 1.007 [0.896, 1.016] | 0.999 [0.969, 1.028] |
| containsMiss | 4 | int | 0.506 | 0.499 | 0.986 | 0.967 [0.963, 0.991] | 0.944 [0.924, 0.997] |
| containsMiss | 1 | long | 0.596 | 0.604 | 1.013 | - | - |
| containsMiss | 4 | long | 0.477 | 0.467 | 0.979 | - | - |
| containsMissDependent | 1 | int | 0.588 | 0.642 | 1.092 | 0.990 [0.968, 1.009] | 0.994 [0.972, 0.995] |
| containsMissDependent | 4 | int | 0.381 | 0.385 | 1.010 | 1.001 [0.938, 1.020] | 0.953 [0.946, 0.983] |
| containsMissDependent | 1 | long | 0.527 | 0.548 | 1.040 | - | - |
| containsMissDependent | 4 | long | 0.302 | 0.315 | 1.043 | - | - |
| removePresent | 1 | int | 0.815 | 0.802 | 0.984 | 1.000 [0.990, 1.002] | 0.990 [0.981, 0.996] |
| removePresent | 4 | int | 0.821 | 0.813 | 0.990 | 1.002 [0.996, 1.087] | 1.003 [0.970, 1.031] |
| removePresent | 1 | long | 0.768 | 0.793 | 1.033 | - | - |
| removePresent | 4 | long | 0.748 | 0.749 | 1.001 | - | - |

## Primitive sets, nine rounds

The same arms and the same A/A pair as the section above, for the operations that the three-round run left in doubt. No
cell is over 1.05. The per-round ratio of `j4workLong/jdkLong` for `addExisting` at 4 threads, in rounds 1 to 9, is
0.351, 0.562, 0.562, 0.562, 0.519, 0.482, 0.353, 0.557, 0.350 on the old build and 0.354, 0.561, 0.518, 0.540, 0.354,
0.478, 0.484, 0.561, 0.557 on the new ([old rounds](../../../data/experiments/raw/open-classes-old-primitive-set-9-rounds-paired-raw.json),
[new rounds](../../../data/experiments/raw/open-classes-new-primitive-set-9-rounds-paired-raw.json)).

### Table 3: primitive sets, nine rounds

![New / old by operation, int, 1 thread: 3 bars, from 0.947× (containsMissDependent) to 1.00× (addExisting)](figures/results-2026-11-open-classes-sets-t2-new-old-int-1t.svg)

![New / old by operation, int, 4 threads: 3 bars, from 0.996× (addExisting) to 1.04× (containsMissDependent)](figures/results-2026-11-open-classes-sets-t2-new-old-int-4t.svg)

![New / old by operation, long, 1 thread: 3 bars, from 0.993× (containsHitDependent) to 1.01× (containsMissDependent)](figures/results-2026-11-open-classes-sets-t2-new-old-long-1t.svg)

![New / old by operation, long, 4 threads: 3 bars, from 0.947× (containsHitDependent) to 0.998× (addExisting)](figures/results-2026-11-open-classes-sets-t2-new-old-long-4t.svg)

| Operation | Threads | Family | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|---|
| addExisting | 1 | int | 0.334 | 0.335 | 1.003 | 1.000 [0.978, 1.014] | 0.998 [0.973, 1.011] |
| addExisting | 4 | int | 0.570 | 0.568 | 0.996 | 1.002 [0.995, 1.008] | 1.002 [0.986, 1.008] |
| addExisting | 1 | long | 0.327 | 0.328 | 1.003 | - | - |
| addExisting | 4 | long | 0.519 | 0.518 | 0.998 | - | - |
| containsHitDependent | 1 | int | 0.726 | 0.718 | 0.989 | 1.004 [0.985, 1.010] | 1.004 [0.974, 1.014] |
| containsHitDependent | 4 | int | 0.584 | 0.585 | 1.002 | 1.014 [0.934, 1.193] | 1.017 [0.940, 1.139] |
| containsHitDependent | 1 | long | 0.708 | 0.703 | 0.993 | - | - |
| containsHitDependent | 4 | long | 0.567 | 0.537 | 0.947 | - | - |
| containsMissDependent | 1 | int | 0.622 | 0.589 | 0.947 | 0.996 [0.942, 1.164] | 0.996 [0.892, 1.203] |
| containsMissDependent | 4 | int | 0.382 | 0.398 | 1.042 | 1.003 [0.886, 1.042] | 1.011 [0.958, 1.057] |
| containsMissDependent | 1 | long | 0.534 | 0.539 | 1.009 | - | - |
| containsMissDependent | 4 | long | 0.346 | 0.341 | 0.986 | - | - |

## What was decided

`final` stays off the published collection classes and the protected operations. What keeps it is listed, with its
reason, by `PublishedFinalsTest`: `TablePolicy`, `ConcurrentHashMapKeySetView` and
`ConcurrentHashTable.startWithDefaultTableSize()`. The maps, and the comparison of the compiled methods, are on [the
maps page](results-2026-11-open-classes-maps.md); maps and sets are never compared on one page.
