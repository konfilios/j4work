# Results: primitive sets

Measured on 2026-11-10 on a quiet host (load1 3.07 before and 4.27 after), 3 rounds, threads 1,4; run
`primitive-set-963251bed452`.

The load before this run is the residual load of the map suite, which ran just before it on the same host in the same
session.

Up: [experiments](README.md), [measurements](../README.md).

This page compares the primitive sets of j4work with the boxed JDK key sets, fastutil, Eclipse Collections and JCTools;
the maps are on the [primitive maps results](results-2026-11-primitive-maps.md) page, and maps and sets are never
compared on one page. It is generated from the raw paired data of the run,
[primitive-set-paired-raw.json](../../../data/experiments/raw/primitive-set-paired-raw.json), by `PairedResultsPage`;
the method (arms run interleaved in a rotating order, one ratio per round, the median of the 3 rounds) is in
[method](../method.md). Every cell is a median with the lowest and highest round in brackets, and a ratio below 1.00
means the numerator arm is faster. The pre-populated set holds the elements 0 to 999,999; an absent element is 1,000,000
or above. `addNew` adds an absent element and removes it again, and `removePresent` removes a present element and adds
it back, so both cost one add plus one remove. The JDK arms box at each call, which is what their user pays; the
primitive sets take primitives. fastutil and Eclipse Collections are not concurrent, so their arms ran only at one
thread. JCTools' `NonBlockingSetInt` is a bitmap over a dense range of 0 to n-1, so its cells compare a hash set with a
bit set.

## Headline

On every contains cell, at one thread and at four, the int set takes 0.321× to 0.723× of the boxed JDK key set's time
and the long set takes 0.312× to 0.712× of the JDK long key set's; on `addExisting` they take 0.342× to 0.561× and
0.326× to 0.481×, on `addNew` 0.792× to 0.962× and 0.792× to 0.924×, and on `removePresent` 0.795× to 0.898× and 0.788×
to 0.831×. Against JCTools' `NonBlockingSetInt` the int set takes 6.43× to 9.00× on `containsHit`,
`containsHitDependent` and `addExisting`, which compare a hash set with a bit set and where the int set is the slower
arm, and 1.07× to 1.29× on the two miss cells. Against the two non-concurrent sets at one thread the int set takes
0.254× to 3.62× of fastutil's time and 0.207× to 2.71× of Eclipse's. Which cells the run cannot tell from its own noise
is in the last table.

## Setup

| arm | implementation | class | threads |
|---|---|---|---|
| `jdk` | JDK | `ConcurrentHashMap.newKeySet()<Integer>` | any |
| `j4work` | j4work | `IntConcurrentHashSet` | any |
| `fastutil` | fastutil | `IntOpenHashSet` | one thread only |
| `eclipse` | Eclipse | `IntHashSet` | one thread only |
| `jctools` | JCTools | `NonBlockingSetInt` | any |
| `jdkLong` | JDK | `ConcurrentHashMap.newKeySet()<Long>` | any |
| `j4workLong` | j4work | `LongConcurrentHashSet` | any |

## Pair j4work/jdk: the int set over the boxed JDK key set

![j4work / jdk by operation, 1 thread: 7 bars, from 0.342× (addExisting) to 0.795× (removePresent)](figures/results-2026-11-primitive-sets-t1-j4work-jdk-1t.svg)

![j4work / jdk by operation, 4 threads: 7 bars, from 0.321× (containsMissDependent) to 0.962× (addNew)](figures/results-2026-11-primitive-sets-t1-j4work-jdk-4t.svg)

| operation | threads | j4work/jdk | expectation |
|---|---:|---:|---:|
| containsHit | 1 | 0.651 [0.633, 0.654] | ok (<= 1.00) |
| containsHit | 4 | 0.639 [0.635, 0.640] | ok (<= 1.00) |
| containsHitDependent | 1 | 0.723 [0.722, 0.724] | ok (<= 1.00) |
| containsHitDependent | 4 | 0.584 [0.569, 0.591] | ok (<= 1.00) |
| containsMiss | 1 | 0.610 [0.607, 0.612] | ok (<= 1.00) |
| containsMiss | 4 | 0.509 [0.504, 0.528] | ok (<= 1.00) |
| containsMissDependent | 1 | 0.626 [0.566, 0.631] | ok (<= 1.00) |
| containsMissDependent | 4 | 0.321 [0.303, 0.410] | ok (<= 1.00) |
| addExisting | 1 | 0.342 [0.332, 0.342] | - |
| addExisting | 4 | 0.561 [0.560, 0.584] | - |
| addNew | 1 | 0.792 [0.789, 0.800] | - |
| addNew | 4 | 0.962 [0.928, 1.047] | - |
| removePresent | 1 | 0.795 [0.767, 0.804] | - |
| removePresent | 4 | 0.898 [0.869, 0.900] | - |

## Pair j4workLong/jdkLong: the long set over the boxed JDK key set

![j4workLong / jdkLong by operation, 1 thread: 7 bars, from 0.326× (addExisting) to 0.792× (addNew)](figures/results-2026-11-primitive-sets-t2-j4worklong-jdklong-1t.svg)

![j4workLong / jdkLong by operation, 4 threads: 7 bars, from 0.312× (containsMissDependent) to 0.924× (addNew)](figures/results-2026-11-primitive-sets-t2-j4worklong-jdklong-4t.svg)

| operation | threads | j4workLong/jdkLong |
|---|---:|---:|
| containsHit | 1 | 0.635 [0.629, 0.639] |
| containsHit | 4 | 0.610 [0.607, 0.615] |
| containsHitDependent | 1 | 0.712 [0.708, 0.723] |
| containsHitDependent | 4 | 0.544 [0.510, 0.566] |
| containsMiss | 1 | 0.570 [0.546, 0.614] |
| containsMiss | 4 | 0.464 [0.454, 0.465] |
| containsMissDependent | 1 | 0.544 [0.481, 0.556] |
| containsMissDependent | 4 | 0.312 [0.295, 0.400] |
| addExisting | 1 | 0.326 [0.323, 0.339] |
| addExisting | 4 | 0.481 [0.479, 0.481] |
| addNew | 1 | 0.792 [0.784, 0.826] |
| addNew | 4 | 0.924 [0.923, 1.025] |
| removePresent | 1 | 0.788 [0.777, 0.807] |
| removePresent | 4 | 0.831 [0.822, 0.843] |

## Pair j4work/jctools: the int set over JCTools' concurrent bit set

![j4work / jctools by operation, 1 thread: 7 bars, from 1.07× (containsMissDependent) to 8.46× (addExisting)](figures/results-2026-11-primitive-sets-t3-j4work-jctools-1t.svg)

![j4work / jctools by operation, 4 threads: 7 bars, from 0.473× (addNew) to 9.00× (addExisting)](figures/results-2026-11-primitive-sets-t3-j4work-jctools-4t.svg)

| operation | threads | j4work/jctools |
|---|---:|---:|
| containsHit | 1 | 6.473 [6.449, 6.481] |
| containsHit | 4 | 7.156 [7.147, 7.329] |
| containsHitDependent | 1 | 6.426 [6.352, 6.495] |
| containsHitDependent | 4 | 6.829 [6.744, 7.025] |
| containsMiss | 1 | 1.270 [1.247, 1.276] |
| containsMiss | 4 | 1.292 [1.264, 1.295] |
| containsMissDependent | 1 | 1.071 [1.029, 1.099] |
| containsMissDependent | 4 | 1.171 [1.145, 1.184] |
| addExisting | 1 | 8.459 [8.287, 8.512] |
| addExisting | 4 | 8.998 [8.952, 9.046] |
| addNew | 1 | 1.780 [1.774, 1.792] |
| addNew | 4 | 0.473 [0.450, 0.486] |
| removePresent | 1 | 5.170 [5.120, 5.197] |
| removePresent | 4 | 4.147 [1.286, 4.281] |

## Pair j4work/fastutil: the int set over fastutil's open-addressing set

![j4work / fastutil by operation, 1 thread: 7 bars, from 0.254× (containsMissDependent) to 3.62× (removePresent)](figures/results-2026-11-primitive-sets-t4-j4work-fastutil-1t.svg)

| operation | threads | j4work/fastutil |
|---|---:|---:|
| containsHit | 1 | 1.588 [1.583, 1.643] |
| containsHitDependent | 1 | 1.723 [1.714, 1.750] |
| containsMiss | 1 | 0.262 [0.261, 0.264] |
| containsMissDependent | 1 | 0.254 [0.243, 0.256] |
| addExisting | 1 | 2.060 [2.060, 2.080] |
| addNew | 1 | 1.263 [1.256, 1.270] |
| removePresent | 1 | 3.624 [3.609, 3.630] |

## Pair j4work/eclipse: the int set over Eclipse's open-addressing set

![j4work / eclipse by operation, 1 thread: 7 bars, from 0.207× (containsMissDependent) to 2.71× (removePresent)](figures/results-2026-11-primitive-sets-t5-j4work-eclipse-1t.svg)

| operation | threads | j4work/eclipse |
|---|---:|---:|
| containsHit | 1 | 1.296 [1.293, 1.300] |
| containsHitDependent | 1 | 1.445 [1.402, 1.457] |
| containsMiss | 1 | 0.212 [0.212, 0.213] |
| containsMissDependent | 1 | 0.207 [0.200, 0.214] |
| addExisting | 1 | 1.659 [1.619, 1.668] |
| addNew | 1 | 0.772 [0.771, 0.803] |
| removePresent | 1 | 2.714 [2.629, 2.755] |

## Expectation

| pair | expected | result |
|---|---|---|
| j4work/jdk | at most 1.00 on the contains cells | pass: 8 of 8 cells |

## Nanoseconds per operation (medians)

![Nanoseconds per operation by arm, 1 thread: 7 operations with one bar per arm, from 5.70 ns (jctools) to 243 ns (jdkLong)](figures/results-2026-11-primitive-sets-t7-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 7 operations with one bar per arm, from 5.70 ns (jctools) to 285 ns (jdkLong)](figures/results-2026-11-primitive-sets-t7-ns-4t.svg)

| operation | threads | jdk | j4work | fastutil | eclipse | jctools | jdkLong | j4workLong | j4work#2 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| containsHit | 1 | 77.6 [77.5, 79.2] | 50.4 [50.2, 50.8] | 31.6 [30.9, 31.9] | 38.8 [38.8, 39.2] | 7.8 [7.8, 7.8] | 82.1 [81.2, 83.2] | 51.9 [51.6, 52.8] | 50.4 [50.3, 51.5] |
| containsHit | 4 | 88.5 [88.4, 89.7] | 56.6 [56.5, 57.0] | - | - | 7.9 [7.8, 7.9] | 96.2 [95.9, 96.2] | 58.6 [58.4, 59.0] | 56.6 [56.5, 56.7] |
| containsHitDependent | 1 | 54.8 [53.9, 55.0] | 39.6 [38.9, 39.8] | 22.7 [22.6, 23.1] | 27.4 [27.3, 27.8] | 6.1 [6.1, 6.2] | 56.8 [56.5, 56.9] | 40.3 [40.2, 41.1] | 39.0 [39.0, 39.7] |
| containsHitDependent | 4 | 70.0 [69.8, 75.3] | 41.4 [40.8, 42.8] | - | - | 6.1 [6.0, 6.1] | 82.9 [77.4, 87.8] | 44.8 [43.8, 45.1] | 42.4 [42.0, 42.5] |
| containsMiss | 1 | 14.4 [14.3, 14.5] | 8.8 [8.8, 8.8] | 33.5 [33.2, 33.6] | 41.3 [41.3, 41.4] | 6.9 [6.9, 7.0] | 16.4 [16.3, 17.0] | 9.3 [9.3, 10.1] | 9.2 [8.9, 9.3] |
| containsMiss | 4 | 17.4 [17.0, 17.7] | 9.0 [8.8, 9.0] | - | - | 6.9 [6.9, 6.9] | 20.4 [20.3, 21.1] | 9.4 [9.3, 9.8] | 9.0 [8.7, 9.3] |
| containsMissDependent | 1 | 9.9 [9.8, 10.3] | 6.1 [5.8, 6.2] | 24.1 [24.1, 24.4] | 29.2 [29.2, 29.5] | 5.7 [5.7, 5.7] | 11.4 [11.2, 12.4] | 6.2 [6.0, 6.2] | 6.0 [6.0, 6.0] |
| containsMissDependent | 4 | 20.8 [15.9, 22.3] | 6.7 [6.5, 6.7] | - | - | 5.7 [5.7, 5.7] | 21.2 [17.9, 22.6] | 6.7 [6.6, 7.1] | 6.4 [6.3, 6.5] |
| addExisting | 1 | 191.7 [191.1, 192.8] | 65.4 [64.0, 65.5] | 31.5 [31.1, 31.7] | 39.4 [39.3, 39.6] | 7.7 [7.7, 7.7] | 199.4 [195.6, 200.1] | 65.0 [64.7, 66.3] | 64.1 [63.9, 65.4] |
| addExisting | 4 | 123.7 [119.2, 123.9] | 69.4 [69.4, 69.6] | - | - | 7.7 [7.7, 7.7] | 148.1 [147.8, 148.6] | 71.1 [71.1, 71.2] | 69.5 [69.3, 69.6] |
| addNew | 1 | 79.7 [78.6, 80.4] | 63.1 [62.9, 63.5] | 50.0 [50.0, 50.1] | 81.4 [79.1, 81.9] | 35.4 [35.3, 35.6] | 84.0 [82.1, 84.6] | 66.5 [66.3, 67.8] | 63.1 [62.5, 63.3] |
| addNew | 4 | 91.3 [88.6, 91.6] | 87.8 [85.0, 92.8] | - | - | 188.8 [185.8, 191.0] | 94.2 [94.2, 95.4] | 88.0 [87.1, 96.6] | 85.4 [85.1, 86.9] |
| removePresent | 1 | 237.1 [236.1, 247.1] | 189.5 [187.8, 190.7] | 52.5 [51.8, 52.5] | 69.2 [68.8, 72.5] | 36.7 [36.7, 36.7] | 243.0 [241.9, 244.8] | 191.5 [190.1, 195.2] | 191.9 [188.8, 193.6] |
| removePresent | 4 | 269.0 [268.7, 272.6] | 241.6 [237.0, 241.7] | - | - | 57.2 [56.5, 187.8] | 285.3 [283.7, 290.0] | 238.5 [235.9, 240.5] | 244.3 [238.3, 244.6] |

## Noise reference: j4work over j4work (A/A)

![j4work / j4work by operation, 1 thread: 7 bars, from 0.952× (containsMiss) to 1.02× (containsMissDependent)](figures/results-2026-11-primitive-sets-t8-j4work-j4work-1t.svg)

![j4work / j4work by operation, 4 threads: 7 bars, from 0.985× (containsHitDependent) to 1.03× (containsMissDependent)](figures/results-2026-11-primitive-sets-t8-j4work-j4work-4t.svg)

| operation | 1 thread | 4 threads |
|---|---:|---:|
| containsHit | 1.000 [0.973, 1.010] | 1.002 [0.997, 1.006] |
| containsHitDependent | 1.000 [0.997, 1.021] | 0.985 [0.960, 1.011] |
| containsMiss | 0.952 [0.942, 0.987] | 0.999 [0.939, 1.030] |
| containsMissDependent | 1.023 [0.981, 1.041] | 1.028 [1.008, 1.068] |
| addExisting | 1.003 [1.002, 1.020] | 1.000 [0.997, 1.002] |
| addNew | 1.001 [0.993, 1.016] | 1.010 [0.996, 1.090] |
| removePresent | 0.985 [0.979, 1.004] | 0.989 [0.969, 1.013] |

## Cells not distinguishable from noise

The A/A twin runs the same arm against its own second fork, so its largest deviation from 1.0 over the rounds is the
noise floor of that cell. A cell is not distinguishable from noise when its median ratio is within that floor of 1.0;
the floor is printed after each cell.

| pair | cells within the noise floor of 1.0 |
|---|---|
| j4work/jdk | addNew at 4 threads (0.962×, floor 0.0897) |
| j4workLong/jdkLong | addNew at 4 threads (0.924×, floor 0.0897) |
| j4work/jctools | none |
| j4work/fastutil | none |
| j4work/eclipse | none |

## Where the numbers come from

- The raw data: [primitive-set-paired-raw.json](../../../data/experiments/raw/primitive-set-paired-raw.json), one object per run of one arm
  in one round, and [primitive-set-header.txt](../../../data/experiments/raw/primitive-set-header.txt), the host and the load before and
  after.
- The converter is `PairedResultsPage` in `j4work-collections-reports`; `bin/results-primitive.sh` runs it and then draws the charts.
- `PairedResultsPageTest` proves the page and its transcription equal the conversion of those raw files, and
  `ResultsTranscriptionTest` proves the transcription equals the tables of the page.
