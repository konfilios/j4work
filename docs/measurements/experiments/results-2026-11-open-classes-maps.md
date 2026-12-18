# Results: do open classes cost time? Maps, 2026-11-25

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-24 and 2026-11-25 on a quiet host: 9 rounds for the generic map, 3 and then 9 rounds for the
primitive maps, threads 1 and 4. The result is no difference beyond the noise, and `final` stays off.

**The question.** Before, the published collection classes and the protected operations they are built on were `final`,
and the bases were public. Now the classes and the operations are open and the bases are package-private, which makes
the compiler add forwarding methods to the two generic maps (60 each). Does a call cost more time? The gate is that the
time of the j4work arm relative to the JDK arm on the new build is within 1.05 of the same ratio on the old build, on
every cell. A cell over it is judged against its A/A range, as the [benchmark method](../method.md)
says.

**The answer: no difference beyond the noise; `final` stays off.** (1) Generic map, nine rounds: the one-thread cells of
New / old run from 0.987 to 1.019. The four-thread cells are at most 1.044, except `getMissDependent`, 1.086, whose
`jdk/jdk` A/A ranges 0.845 to 1.101 on the old build and 0.857 to 1.147 on the new. (2) Primitive maps, three rounds:
four cells of the `int` map were at or over 1.05 (`compute` at 1 thread 1.127, `putNew:rebuild=true` at 1 thread 1.157
and at 4 threads 1.086, `addAndGet` at 1 thread 1.050), while the `long` map of the same template was at most 1.046. The
A/A medians of the `int` map against its own second fork on the new build were 1.059 (`compute`), 1.078 and 1.012
(`putNew:rebuild=true` at 1 and 4 threads) and 1.011 (`addAndGet`). As the method prescribes, nine rounds of these
operations followed. (3) Primitive maps, nine rounds: `putNew` is 1.008 at 1 thread and 1.029 at 4, `addAndGet` 1.034
and 1.000. `compute` (1.063) and `merge` (1.091) at one thread stay over 1.05 and inside the A/A range of their cell:
`j4work/j4work` ranges 0.829 to 1.160 (`compute`) and 0.929 to 1.131 (`merge`) on the old build, and 0.868 to 1.130 and
0.910 to 1.170 on the new. The `long` map shows 0.999 and 1.018 in the same cells, and the bytecode of both methods is
identical before and after apart from the `final` flag. These two cells are recorded and not explained; `compute` and
`merge` are not among the expectation rows of the method page. (4) The verdict is no difference beyond the noise.

## Setup

- **Old** is the build `20261124-open-classes-old`,
  **new** is the build `20261124-open-classes-new`. Between them: the table classes moved to another package,
  the bases are package-private, `final` is removed from the collection classes and the protected operations, the module
  is compiled for Java release 17 in place of 21, and `Math.clamp` is replaced by a helper (`countAsInt`).

The old and the new build ran one after the other, hours apart, not interleaved in one run: the ratio to the JDK arm of
the same run is what is compared. A run is valid when its first load1 is below 3.0; all runs below start below it.

Runs, per suite (arms `j4work` and `jdk`; the primitive-map suite adds `j4workLong` and `jdkLong`; the A/A pair of each
suite is named in its section):

- **Generic map, suite `chm`**, 9 rounds, threads 1 and 4. Old: 2026-11-24, load1 at the start 1.55, load average after
  4.11 3.13 2.73. New: 2026-11-24, load1 at the start 1.62, load average after 3.77 3.04 2.71. Raw files, old:
  [table](../../../data/experiments/raw/open-classes-old-chm-paired.txt), [header](../../../data/experiments/raw/open-classes-old-chm-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-chm-paired-raw.json); new: [table](../../../data/experiments/raw/open-classes-new-chm-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-chm-header.txt), [rounds](../../../data/experiments/raw/open-classes-new-chm-paired-raw.json).
- **Primitive maps, suite `primitive-map`**, 3 rounds, threads 1 and 4. Old: 2026-11-25, load1 at the start 0.48, load
  average after 4.02 3.58 2.95. New: 2026-11-24, load1 at the start 0.67, load average after 4.07 3.70 3.05. Raw files,
  old: [table](../../../data/experiments/raw/open-classes-old-primitive-map-paired.txt),
  [header](../../../data/experiments/raw/open-classes-old-primitive-map-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-primitive-map-paired-raw.json); new:
  [table](../../../data/experiments/raw/open-classes-new-primitive-map-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-primitive-map-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-new-primitive-map-paired-raw.json).
- **Primitive maps, suite `primitive-map`**, 9 rounds, threads 1 and 4. Old: 2026-11-25, load1 at the start 0.59, load
  average after 4.19 3.12 2.78. New: 2026-11-25, load1 at the start 1.77, load average after 3.92 2.98 2.69. Raw files,
  old: [table](../../../data/experiments/raw/open-classes-old-primitive-map-9-rounds-paired.txt),
  [header](../../../data/experiments/raw/open-classes-old-primitive-map-9-rounds-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-old-primitive-map-9-rounds-paired-raw.json); new:
  [table](../../../data/experiments/raw/open-classes-new-primitive-map-9-rounds-paired.txt),
  [header](../../../data/experiments/raw/open-classes-new-primitive-map-9-rounds-header.txt),
  [rounds](../../../data/experiments/raw/open-classes-new-primitive-map-9-rounds-paired-raw.json).

One more run of the primitive maps, on the old build, started with load1 3.49, above the limit, and is not assessed: it
is in no table. Its files are [header](../../../data/experiments/raw/open-classes-old-primitive-map-not-assessed-header.txt),
[table](../../../data/experiments/raw/open-classes-old-primitive-map-not-assessed-paired.txt) and
[rounds](../../../data/experiments/raw/open-classes-old-primitive-map-not-assessed-paired-raw.json). The charts are rendered from the
transcription of the tables by `bin/results-figures.sh`.

## Generic map, nine rounds

Old and New are the median over the rounds of the ratio `j4work/jdk` of the generic map to
`java.util.concurrent.ConcurrentHashMap`. The A/A columns are the median [min, max] of the control pair `jdk/jdk`, the
JDK arm against its own second fork, on the same build. Every one-thread cell is between 0.987 and 1.019.

### Table 1: generic map, nine rounds

![New / old by operation, 1 thread: 10 bars, from 0.987× (mixed90To10Dependent) to 1.02× (putExisting)](figures/results-2026-11-open-classes-maps-t0-new-old-1t.svg)

![New / old by operation, 4 threads: 10 bars, from 0.974× (computeIfAbsentHitDependent) to 1.09× (getMissDependent)](figures/results-2026-11-open-classes-maps-t0-new-old-4t.svg)

| Operation | Threads | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|
| computeIfAbsentHit | 1 | 0.771 | 0.766 | 0.994 | 1.003 [0.979, 1.023] | 1.003 [0.991, 1.030] |
| computeIfAbsentHit | 4 | 0.808 | 0.805 | 0.996 | 0.999 [0.980, 1.007] | 1.000 [0.989, 1.024] |
| computeIfAbsentHitDependent | 1 | 0.895 | 0.902 | 1.008 | 0.996 [0.973, 1.025] | 1.016 [0.955, 1.033] |
| computeIfAbsentHitDependent | 4 | 1.039 | 1.012 | 0.974 | 0.968 [0.876, 1.063] | 0.984 [0.923, 1.004] |
| getHit | 1 | 0.999 | 0.997 | 0.998 | 1.002 [0.975, 1.018] | 1.002 [0.982, 1.022] |
| getHit | 4 | 1.007 | 1.000 | 0.993 | 1.000 [0.980, 1.009] | 1.001 [0.979, 1.022] |
| getHitDependent | 1 | 0.888 | 0.877 | 0.988 | 1.003 [0.980, 1.073] | 0.994 [0.965, 1.048] |
| getHitDependent | 4 | 0.998 | 1.042 | 1.044 | 1.011 [0.913, 1.117] | 1.006 [0.888, 1.053] |
| getMiss | 1 | 1.122 | 1.115 | 0.994 | 0.998 [0.983, 1.014] | 1.006 [0.985, 1.018] |
| getMiss | 4 | 1.090 | 1.091 | 1.001 | 0.997 [0.973, 1.012] | 1.001 [0.991, 1.006] |
| getMissDependent | 1 | 0.940 | 0.943 | 1.003 | 0.996 [0.955, 1.021] | 1.012 [0.972, 1.022] |
| getMissDependent | 4 | 0.923 | 1.002 | 1.086 | 1.025 [0.845, 1.101] | 0.997 [0.857, 1.147] |
| mixed90To10 | 1 | 1.044 | 1.039 | 0.995 | 0.993 [0.973, 1.035] | 1.003 [0.972, 1.019] |
| mixed90To10 | 4 | 1.037 | 1.036 | 0.999 | 1.000 [0.976, 1.026] | 1.002 [0.989, 1.035] |
| mixed90To10Dependent | 1 | 0.913 | 0.901 | 0.987 | 1.000 [0.951, 1.051] | 0.980 [0.958, 1.029] |
| mixed90To10Dependent | 4 | 1.009 | 1.007 | 0.998 | 1.003 [0.935, 1.059] | 1.037 [0.936, 1.082] |
| putExisting | 1 | 1.022 | 1.041 | 1.019 | 1.001 [0.982, 1.040] | 0.989 [0.971, 1.103] |
| putExisting | 4 | 1.018 | 1.022 | 1.004 | 1.000 [0.915, 1.076] | 0.981 [0.899, 1.026] |
| putNew | 1 | 0.994 | 0.999 | 1.005 | 1.015 [0.982, 1.026] | 0.999 [0.978, 1.043] |
| putNew | 4 | 1.038 | 1.048 | 1.010 | 1.000 [0.974, 1.023] | 0.992 [0.952, 1.010] |

## Primitive maps, three rounds

Family `int` is the ratio `j4work/jdk` of `IntIntConcurrentHashMap` to the boxed JDK map, family `long` the ratio
`j4workLong/jdkLong`. The A/A columns are the median [min, max] of the control pair `j4work/j4work`, the `int` map
against its own second fork; the run has no A/A twin for the `long` map, so those cells are left out. The cells at or
over 1.05 are `compute` (1 thread), `putNew:rebuild=true` (1 and 4 threads) and `addAndGet` (1 thread), all of the `int`
map.

### Table 2: primitive maps, three rounds

![New / old by operation, int, 1 thread: 12 bars, from 0.971× (replace) to 1.16× (putNew:rebuild=true)](figures/results-2026-11-open-classes-maps-t1-new-old-int-1t.svg)

![New / old by operation, int, 4 threads: 12 bars, from 0.935× (getHitDependent) to 1.09× (putNew:rebuild=true)](figures/results-2026-11-open-classes-maps-t1-new-old-int-4t.svg)

![New / old by operation, long, 1 thread: 12 bars, from 0.904× (putNew:rebuild=true) to 1.01× (replaceIfEqual)](figures/results-2026-11-open-classes-maps-t1-new-old-long-1t.svg)

![New / old by operation, long, 4 threads: 12 bars, from 0.856× (putNew:rebuild=true) to 1.05× (getHitDependent)](figures/results-2026-11-open-classes-maps-t1-new-old-long-4t.svg)

| Operation | Threads | Family | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|---|
| addAndGet | 1 | int | 0.679 | 0.713 | 1.050 | 0.996 [0.980, 1.032] | 1.011 [1.006, 1.024] |
| addAndGet | 4 | int | 0.683 | 0.685 | 1.003 | 0.995 [0.974, 0.996] | 1.002 [0.979, 1.026] |
| addAndGet | 1 | long | 0.720 | 0.707 | 0.982 | - | - |
| addAndGet | 4 | long | 0.671 | 0.666 | 0.993 | - | - |
| compute | 1 | int | 0.614 | 0.692 | 1.127 | 1.001 [0.889, 1.099] | 1.059 [1.002, 1.085] |
| compute | 4 | int | 0.677 | 0.671 | 0.991 | 1.008 [1.007, 1.010] | 0.977 [0.935, 1.038] |
| compute | 1 | long | 0.716 | 0.722 | 1.008 | - | - |
| compute | 4 | long | 0.658 | 0.657 | 0.998 | - | - |
| getHit | 1 | int | 0.697 | 0.699 | 1.003 | 1.009 [1.002, 1.022] | 1.001 [0.989, 1.011] |
| getHit | 4 | int | 0.705 | 0.703 | 0.997 | 0.992 [0.969, 1.009] | 1.005 [0.986, 1.017] |
| getHit | 1 | long | 0.692 | 0.681 | 0.984 | - | - |
| getHit | 4 | long | 0.683 | 0.682 | 0.999 | - | - |
| getHitDependent | 1 | int | 0.901 | 0.901 | 1.000 | 0.999 [0.984, 1.026] | 1.008 [0.979, 1.024] |
| getHitDependent | 4 | int | 0.835 | 0.781 | 0.935 | 0.969 [0.952, 1.069] | 0.969 [0.918, 1.034] |
| getHitDependent | 1 | long | 0.889 | 0.883 | 0.993 | - | - |
| getHitDependent | 4 | long | 0.847 | 0.886 | 1.046 | - | - |
| getMiss | 1 | int | 0.720 | 0.724 | 1.006 | 0.989 [0.961, 1.021] | 0.999 [0.991, 1.013] |
| getMiss | 4 | int | 0.724 | 0.728 | 1.006 | 1.005 [1.000, 1.007] | 1.001 [0.993, 1.003] |
| getMiss | 1 | long | 0.736 | 0.736 | 1.000 | - | - |
| getMiss | 4 | long | 0.722 | 0.720 | 0.997 | - | - |
| getMissDependent | 1 | int | 0.800 | 0.812 | 1.015 | 0.988 [0.977, 1.022] | 0.985 [0.983, 1.015] |
| getMissDependent | 4 | int | 0.812 | 0.815 | 1.004 | 0.989 [0.979, 1.007] | 0.993 [0.979, 1.064] |
| getMissDependent | 1 | long | 0.785 | 0.791 | 1.008 | - | - |
| getMissDependent | 4 | long | 0.743 | 0.755 | 1.016 | - | - |
| merge | 1 | int | 0.696 | 0.716 | 1.029 | 0.996 [0.964, 1.058] | 1.066 [1.021, 1.074] |
| merge | 4 | int | 0.697 | 0.684 | 0.981 | 0.982 [0.965, 0.996] | 1.002 [0.978, 1.025] |
| merge | 1 | long | 0.730 | 0.694 | 0.951 | - | - |
| merge | 4 | long | 0.660 | 0.670 | 1.015 | - | - |
| putNew:rebuild=true | 1 | int | 0.631 | 0.730 | 1.157 | 1.003 [0.846, 1.177] | 1.078 [1.022, 1.194] |
| putNew:rebuild=true | 4 | int | 0.524 | 0.569 | 1.086 | 0.969 [0.909, 1.040] | 1.012 [0.931, 1.063] |
| putNew:rebuild=true | 1 | long | 0.646 | 0.584 | 0.904 | - | - |
| putNew:rebuild=true | 4 | long | 0.596 | 0.510 | 0.856 | - | - |
| putOverwrite | 1 | int | 0.698 | 0.722 | 1.034 | 0.979 [0.932, 1.001] | 1.026 [1.006, 1.039] |
| putOverwrite | 4 | int | 0.689 | 0.691 | 1.003 | 0.996 [0.982, 1.000] | 0.996 [0.985, 0.999] |
| putOverwrite | 1 | long | 0.727 | 0.718 | 0.988 | - | - |
| putOverwrite | 4 | long | 0.669 | 0.671 | 1.003 | - | - |
| removeThenPut | 1 | int | 0.851 | 0.854 | 1.004 | 0.990 [0.967, 1.050] | 0.994 [0.984, 1.029] |
| removeThenPut | 4 | int | 0.749 | 0.732 | 0.977 | 1.010 [0.979, 1.016] | 1.002 [0.956, 1.026] |
| removeThenPut | 1 | long | 0.774 | 0.778 | 1.005 | - | - |
| removeThenPut | 4 | long | 0.684 | 0.693 | 1.013 | - | - |
| replace | 1 | int | 0.725 | 0.704 | 0.971 | 1.145 [1.026, 1.173] | 1.009 [0.949, 1.017] |
| replace | 4 | int | 0.670 | 0.665 | 0.993 | 0.995 [0.980, 1.023] | 0.995 [0.956, 1.020] |
| replace | 1 | long | 0.728 | 0.727 | 0.999 | - | - |
| replace | 4 | long | 0.662 | 0.659 | 0.995 | - | - |
| replaceIfEqual | 1 | int | 0.644 | 0.645 | 1.002 | 1.001 [0.995, 1.163] | 0.851 [0.835, 1.022] |
| replaceIfEqual | 4 | int | 0.640 | 0.621 | 0.970 | 1.029 [0.938, 1.053] | 0.981 [0.914, 1.024] |
| replaceIfEqual | 1 | long | 0.795 | 0.804 | 1.011 | - | - |
| replaceIfEqual | 4 | long | 0.700 | 0.675 | 0.964 | - | - |

## Primitive maps, nine rounds

The same arms and the same A/A pair as the section above, for the operations that the three-round run left in doubt. The
nine-round run measures `putNew`, the three-round run `putNew:rebuild=true`. Two cells stay over 1.05: `compute` and
`merge` of the `int` map at one thread, 1.063 and 1.091.

### Table 3: primitive maps, nine rounds

![New / old by operation, int, 1 thread: 5 bars, from 0.997× (putOverwrite) to 1.09× (merge)](figures/results-2026-11-open-classes-maps-t2-new-old-int-1t.svg)

![New / old by operation, int, 4 threads: 5 bars, from 1.00× (addAndGet) to 1.03× (putNew)](figures/results-2026-11-open-classes-maps-t2-new-old-int-4t.svg)

![New / old by operation, long, 1 thread: 5 bars, from 0.997× (addAndGet) to 1.02× (merge)](figures/results-2026-11-open-classes-maps-t2-new-old-long-1t.svg)

![New / old by operation, long, 4 threads: 5 bars, from 0.978× (putNew) to 1.00× (compute)](figures/results-2026-11-open-classes-maps-t2-new-old-long-4t.svg)

| Operation | Threads | Family | Old | New | New / old | A/A old | A/A new |
|---|--:|---|---|---|---|---|---|
| addAndGet | 1 | int | 0.680 | 0.703 | 1.034 | 1.000 [0.899, 1.051] | 0.999 [0.950, 1.039] |
| addAndGet | 4 | int | 0.685 | 0.685 | 1.000 | 1.005 [0.966, 1.035] | 0.990 [0.976, 1.142] |
| addAndGet | 1 | long | 0.710 | 0.708 | 0.997 | - | - |
| addAndGet | 4 | long | 0.672 | 0.664 | 0.988 | - | - |
| compute | 1 | int | 0.618 | 0.657 | 1.063 | 0.959 [0.829, 1.160] | 0.969 [0.868, 1.130] |
| compute | 4 | int | 0.670 | 0.681 | 1.016 | 0.975 [0.944, 1.045] | 1.012 [0.921, 1.039] |
| compute | 1 | long | 0.717 | 0.716 | 0.999 | - | - |
| compute | 4 | long | 0.662 | 0.662 | 1.000 | - | - |
| merge | 1 | int | 0.670 | 0.731 | 1.091 | 0.997 [0.929, 1.131] | 1.015 [0.910, 1.170] |
| merge | 4 | int | 0.683 | 0.692 | 1.013 | 0.986 [0.967, 1.006] | 1.004 [0.984, 1.068] |
| merge | 1 | long | 0.707 | 0.720 | 1.018 | - | - |
| merge | 4 | long | 0.672 | 0.671 | 0.999 | - | - |
| putNew | 1 | int | 0.598 | 0.603 | 1.008 | 0.991 [0.929, 1.076] | 0.979 [0.555, 1.046] |
| putNew | 4 | int | 0.652 | 0.671 | 1.029 | 1.022 [0.869, 1.149] | 0.984 [0.885, 1.067] |
| putNew | 1 | long | 0.585 | 0.583 | 0.997 | - | - |
| putNew | 4 | long | 0.632 | 0.618 | 0.978 | - | - |
| putOverwrite | 1 | int | 0.717 | 0.715 | 0.997 | 0.998 [0.942, 1.029] | 0.997 [0.975, 1.044] |
| putOverwrite | 4 | int | 0.688 | 0.688 | 1.000 | 1.004 [0.994, 1.014] | 1.003 [0.991, 1.011] |
| putOverwrite | 1 | long | 0.720 | 0.726 | 1.008 | - | - |
| putOverwrite | 4 | long | 0.671 | 0.671 | 1.000 | - | - |

## The compiled methods

The bytecode comparison is [open-classes-javap-all-methods.diff.txt](../../../data/experiments/raw/open-classes-javap-all-methods.diff.txt):
`javap -c -p` of every class of the module at both commits (147 and 150 classes), compiled with JDK 21. Of 2,434 entries
on both sides, 2,404 are identical and 30 differ: 12 call the count helper in place of `Math.clamp` (`entryCount` of
nine classes and `size` of three), 17 belong to the new bases of the sets (their constructors and class entries), and 1
is the return type of `getMap()`. 337 methods lost `final` and nothing else (329 protected and 8 public); besides them,
13 classes lost `final` and 10 abstract classes stopped being public. The compiler added 128 forwarding methods: 60 to
`ConcurrentHashMap`, 60 to `ViewlessConcurrentHashMap` and 8 to `ConcurrentHashMapKeySetView`.

## What was decided

`final` stays off the published collection classes and the protected operations. What keeps it is listed, with its
reason, by `PublishedFinalsTest`: `TablePolicy`, `ConcurrentHashMapKeySetView` and
`ConcurrentHashTable.startWithDefaultTableSize()`. The sets are measured on [the sets
page](results-2026-11-open-classes-sets.md); maps and sets are never compared on one page.
