# Results: primitive maps

Measured on 2026-11-10 on a quiet host (load1 0.10 before and 3.94 after), 3 rounds, threads 1,4; run
`primitive-map-044b2c653364`.

Up: [experiments](README.md), [measurements](../README.md).

This page compares the primitive-valued maps of j4work with the boxed JDK maps, fastutil, Eclipse Collections and
JCTools; the sets are on the [primitive sets results](results-2026-11-primitive-sets.md) page, and maps and sets are
never compared on one page. It is generated from the raw paired data of the run,
[primitive-map-paired-raw.json](../../../data/experiments/raw/primitive-map-paired-raw.json), by `PairedResultsPage`;
the method (arms run interleaved in a rotating order, one ratio per round, the median of the 3 rounds) is in
[method](../method.md). Every cell is a median with the lowest and highest round in brackets, and a ratio below 1.00
means the numerator arm is faster. The pre-populated map holds one million entries with the keys `i * 7919` (the value
under a key is `i`); a miss is the key plus one. The JDK and JCTools arms box at each call, which is what their user
pays; the primitive maps take primitives. fastutil and Eclipse Collections are not concurrent, so their arms ran only at
one thread.

## Headline

On `getHit`, `getHitDependent`, `getMiss`, `getMissDependent` and `addAndGet`, at one thread and at four, the int map
takes 0.618× to 0.909× of the boxed JDK map's time and the long map takes 0.648× to 0.883× of the boxed JDK long map's;
on `putOverwrite` and `putNew` they take 0.656× to 0.837× and 0.620× to 0.835×. Against JCTools' concurrent
`NonBlockingHashMapLong` the long map takes 0.558× to 0.748× on `getHit`, `getMiss`, `getMissDependent` and `addAndGet`,
0.930× to 1.02× on `getHitDependent`, and 1.19× to 1.27× on `putOverwrite`, where the long map is the slower arm.
Against the two non-concurrent maps at one thread the int map takes 1.09× to 3.23× of fastutil's time and 1.08× to 3.41×
of Eclipse's. Which cells the run cannot tell from its own noise is in the last table.

## Setup

| arm | implementation | class | threads |
|---|---|---|---|
| `jdk` | JDK | `ConcurrentHashMap<Integer,Integer>` | any |
| `j4work` | j4work | `IntIntConcurrentHashMap` | any |
| `fastutil` | fastutil | `Int2IntOpenHashMap` | one thread only |
| `eclipse` | Eclipse | `IntIntHashMap` | one thread only |
| `jdkLong` | JDK | `ConcurrentHashMap<Long,Long>` | any |
| `j4workLong` | j4work | `LongLongConcurrentHashMap` | any |
| `jctoolsLong` | JCTools | `NonBlockingHashMapLong<Long>` | any |

## Pair j4work/jdk: the int map over the boxed JDK map

![j4work / jdk by operation, 1 thread: 7 bars, from 0.656× (addAndGet) to 0.909× (getHitDependent)](figures/results-2026-11-primitive-maps-t1-j4work-jdk-1t.svg)

![j4work / jdk by operation, 4 threads: 7 bars, from 0.618× (addAndGet) to 0.841× (getHitDependent)](figures/results-2026-11-primitive-maps-t1-j4work-jdk-4t.svg)

| operation | threads | j4work/jdk | expectation |
|---|---:|---:|---:|
| getHit | 1 | 0.691 [0.690, 0.714] | ok (<= 1.00) |
| getHit | 4 | 0.718 [0.704, 0.719] | ok (<= 1.00) |
| getHitDependent | 1 | 0.909 [0.896, 0.931] | ok (<= 1.00) |
| getHitDependent | 4 | 0.841 [0.803, 0.907] | ok (<= 1.00) |
| getMiss | 1 | 0.741 [0.711, 0.747] | ok (<= 1.00) |
| getMiss | 4 | 0.729 [0.727, 0.730] | ok (<= 1.00) |
| getMissDependent | 1 | 0.806 [0.793, 0.809] | ok (<= 1.00) |
| getMissDependent | 4 | 0.801 [0.792, 0.819] | ok (<= 1.00) |
| putOverwrite | 1 | 0.837 [0.833, 0.843] | - |
| putOverwrite | 4 | 0.805 [0.803, 0.806] | - |
| putNew | 1 | 0.699 [0.681, 0.712] | - |
| putNew | 4 | 0.656 [0.634, 0.719] | - |
| addAndGet | 1 | 0.656 [0.593, 0.732] | ok (<= 1.00) |
| addAndGet | 4 | 0.618 [0.610, 0.690] | ok (<= 1.00) |

## Pair j4workLong/jdkLong: the long map over the boxed JDK map

![j4workLong / jdkLong by operation, 1 thread: 7 bars, from 0.620× (putNew) to 0.883× (getHitDependent)](figures/results-2026-11-primitive-maps-t2-j4worklong-jdklong-1t.svg)

![j4workLong / jdkLong by operation, 4 threads: 7 bars, from 0.648× (addAndGet) to 0.880× (getHitDependent)](figures/results-2026-11-primitive-maps-t2-j4worklong-jdklong-4t.svg)

| operation | threads | j4workLong/jdkLong | expectation |
|---|---:|---:|---:|
| getHit | 1 | 0.698 [0.681, 0.708] | ok (<= 1.00) |
| getHit | 4 | 0.683 [0.676, 0.684] | ok (<= 1.00) |
| getHitDependent | 1 | 0.883 [0.876, 0.910] | ok (<= 1.00) |
| getHitDependent | 4 | 0.880 [0.804, 0.916] | ok (<= 1.00) |
| getMiss | 1 | 0.726 [0.706, 0.738] | ok (<= 1.00) |
| getMiss | 4 | 0.724 [0.724, 0.725] | ok (<= 1.00) |
| getMissDependent | 1 | 0.795 [0.794, 0.813] | ok (<= 1.00) |
| getMissDependent | 4 | 0.720 [0.695, 0.752] | ok (<= 1.00) |
| putOverwrite | 1 | 0.835 [0.824, 0.841] | - |
| putOverwrite | 4 | 0.780 [0.780, 0.787] | - |
| putNew | 1 | 0.620 [0.612, 0.626] | - |
| putNew | 4 | 0.669 [0.636, 0.700] | - |
| addAndGet | 1 | 0.706 [0.700, 0.711] | ok (<= 1.00) |
| addAndGet | 4 | 0.648 [0.634, 0.660] | ok (<= 1.00) |

## Pair j4work/fastutil: the int map over fastutil's open-addressing map

![j4work / fastutil by operation, 1 thread: 7 bars, from 1.09× (getMiss) to 3.23× (putOverwrite)](figures/results-2026-11-primitive-maps-t3-j4work-fastutil-1t.svg)

| operation | threads | j4work/fastutil |
|---|---:|---:|
| getHit | 1 | 1.309 [1.302, 1.335] |
| getHitDependent | 1 | 1.741 [1.728, 1.747] |
| getMiss | 1 | 1.093 [1.067, 1.099] |
| getMissDependent | 1 | 1.142 [1.139, 1.166] |
| putOverwrite | 1 | 3.233 [3.134, 3.319] |
| putNew | 1 | 2.936 [2.877, 2.943] |
| addAndGet | 1 | 2.670 [2.400, 2.982] |

## Pair j4work/eclipse: the int map over Eclipse's open-addressing map

![j4work / eclipse by operation, 1 thread: 7 bars, from 1.08× (getMiss) to 3.41× (addAndGet)](figures/results-2026-11-primitive-maps-t4-j4work-eclipse-1t.svg)

| operation | threads | j4work/eclipse |
|---|---:|---:|
| getHit | 1 | 1.615 [1.593, 1.649] |
| getHitDependent | 1 | 1.883 [1.878, 1.891] |
| getMiss | 1 | 1.085 [1.082, 1.089] |
| getMissDependent | 1 | 1.086 [1.077, 1.097] |
| putOverwrite | 1 | 3.216 [3.086, 3.268] |
| putNew | 1 | 3.191 [3.146, 3.231] |
| addAndGet | 1 | 3.413 [3.107, 3.866] |

## Pair j4workLong/jctoolsLong: the long map over JCTools' concurrent map

![j4workLong / jctoolsLong by operation, 1 thread: 7 bars, from 0.612× (getMissDependent) to 1.27× (putOverwrite)](figures/results-2026-11-primitive-maps-t5-j4worklong-jctoolslong-1t.svg)

![j4workLong / jctoolsLong by operation, 4 threads: 7 bars, from 0.558× (getMissDependent) to 1.19× (putOverwrite)](figures/results-2026-11-primitive-maps-t5-j4worklong-jctoolslong-4t.svg)

| operation | threads | j4workLong/jctoolsLong |
|---|---:|---:|
| getHit | 1 | 0.748 [0.720, 0.751] |
| getHit | 4 | 0.710 [0.709, 0.732] |
| getHitDependent | 1 | 0.930 [0.911, 0.957] |
| getHitDependent | 4 | 1.016 [0.899, 1.026] |
| getMiss | 1 | 0.651 [0.648, 0.655] |
| getMiss | 4 | 0.675 [0.675, 0.678] |
| getMissDependent | 1 | 0.612 [0.609, 0.613] |
| getMissDependent | 4 | 0.558 [0.533, 0.573] |
| putOverwrite | 1 | 1.274 [0.941, 1.293] |
| putOverwrite | 4 | 1.192 [1.192, 1.195] |
| putNew | 1 | 0.618 [0.610, 0.630] |
| putNew | 4 | 0.838 [0.802, 0.839] |
| addAndGet | 1 | 0.726 [0.705, 0.729] |
| addAndGet | 4 | 0.573 [0.545, 0.589] |

## Expectation

| pair | expected | result |
|---|---|---|
| j4work/jdk | at most 1.00 on every lookup cell and on addAndGet | pass: 10 of 10 cells |
| j4workLong/jdkLong | at most 1.00 on every lookup cell and on addAndGet | pass: 10 of 10 cells |

## Nanoseconds per operation (medians)

![Nanoseconds per operation by arm, 1 thread: 7 operations with one bar per arm, from 35.6 ns (fastutil) to 23.5 ms (jdkLong)](figures/results-2026-11-primitive-maps-t7-ns-1t.svg)

![Nanoseconds per operation by arm, 4 threads: 7 operations with one bar per arm, from 44.0 ns (j4work#2) to 29.3 ms (jdkLong)](figures/results-2026-11-primitive-maps-t7-ns-4t.svg)

| operation | threads | jdk | j4work | fastutil | eclipse | jdkLong | j4workLong | jctoolsLong | j4work#2 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| getHit | 1 | 126.9 [125.2, 128.0] | 88.3 [87.8, 89.4] | 67.0 [66.9, 67.8] | 54.3 [54.2, 55.4] | 135.3 [132.6, 135.8] | 93.8 [92.4, 94.4] | 125.7 [125.4, 128.4] | 87.4 [87.3, 88.1] |
| getHit | 4 | 142.6 [142.5, 143.1] | 102.3 [100.3, 102.8] | - | - | 158.3 [157.9, 159.0] | 107.9 [107.5, 108.0] | 151.5 [147.5, 152.2] | 101.1 [100.6, 102.0] |
| getHitDependent | 1 | 302.8 [298.1, 304.9] | 275.1 [273.3, 277.6] | 158.1 [158.0, 159.0] | 146.5 [144.5, 147.5] | 321.3 [312.9, 321.8] | 284.2 [281.6, 284.8] | 305.7 [297.5, 309.2] | 269.9 [267.3, 272.1] |
| getHitDependent | 4 | 329.9 [325.7, 353.4] | 283.7 [274.0, 299.1] | - | - | 359.0 [347.0, 360.8] | 317.6 [288.7, 317.8] | 312.6 [309.8, 321.0] | 301.7 [278.8, 309.2] |
| getMiss | 1 | 75.0 [74.7, 76.4] | 55.6 [54.3, 55.8] | 50.9 [50.8, 50.9] | 51.3 [50.1, 51.4] | 79.0 [77.6, 79.8] | 57.3 [56.4, 57.4] | 87.7 [86.6, 88.4] | 55.1 [54.6, 55.2] |
| getMiss | 4 | 81.3 [81.1, 82.2] | 59.4 [59.2, 59.8] | - | - | 85.9 [85.8, 85.9] | 62.2 [62.1, 62.2] | 92.1 [91.7, 92.1] | 59.7 [59.5, 60.0] |
| getMissDependent | 1 | 50.3 [50.3, 51.5] | 40.7 [40.5, 40.9] | 35.6 [35.0, 35.6] | 37.5 [37.3, 37.6] | 52.7 [51.6, 52.7] | 41.9 [41.8, 41.9] | 68.4 [68.4, 68.8] | 41.2 [40.6, 41.4] |
| getMissDependent | 4 | 55.8 [54.8, 55.8] | 44.7 [44.2, 44.8] | - | - | 62.9 [60.5, 63.7] | 45.3 [44.3, 45.5] | 81.2 [79.4, 83.1] | 44.0 [43.5, 46.0] |
| putOverwrite | 1 | 292.4 [287.4, 294.1] | 245.0 [240.5, 246.6] | 76.3 [73.8, 76.7] | 76.7 [75.0, 77.9] | 304.5 [303.3, 304.7] | 254.4 [251.1, 255.2] | 199.7 [197.3, 266.8] | 246.4 [242.0, 247.4] |
| putOverwrite | 4 | 316.7 [316.5, 317.5] | 255.0 [254.4, 256.0] | - | - | 344.0 [342.6, 345.5] | 269.4 [268.4, 269.8] | 225.7 [225.2, 226.0] | 255.8 [253.2, 256.6] |
| putNew | 1 | 19957711.8 [19484869.9, 20103408.0] | 13874343.5 [13686769.7, 13948292.9] | 4738959.3 [4725909.4, 4757721.9] | 4348051.2 [4317601.5, 4350527.4] | 23466639.1 [22973130.8, 23561013.3] | 14416498.4 [14248057.7, 14700689.8] | 23057503.8 [22877280.8, 24084758.2] | 13637295.9 [13578329.1, 13917524.3] |
| putNew | 4 | 27970388.0 [26371970.5, 28180079.2] | 18493326.7 [17743442.1, 18966914.6] | - | - | 29255651.5 [28592388.0, 29586817.7] | 19581712.5 [18822479.4, 20017744.2] | 23465020.9 [23377688.3, 23852321.2] | 18979861.2 [18300069.6, 23576047.2] |
| addAndGet | 1 | 279.4 [278.4, 281.1] | 182.8 [166.6, 204.6] | 68.6 [68.5, 69.4] | 53.6 [52.9, 53.6] | 301.7 [297.1, 305.1] | 212.9 [207.8, 216.8] | 294.6 [293.4, 297.5] | 193.3 [173.4, 205.2] |
| addAndGet | 4 | 300.8 [300.3, 301.3] | 185.6 [183.5, 207.8] | - | - | 334.2 [333.0, 336.4] | 218.1 [211.0, 220.6] | 385.1 [370.3, 386.9] | 191.9 [186.3, 201.9] |

## Noise reference: j4work over j4work (A/A)

![j4work / j4work by operation, 1 thread: 7 bars, from 0.891× (addAndGet) to 1.02× (getHitDependent)](figures/results-2026-11-primitive-maps-t8-j4work-j4work-1t.svg)

![j4work / j4work by operation, 4 threads: 7 bars, from 0.917× (getHitDependent) to 1.02× (getHit)](figures/results-2026-11-primitive-maps-t8-j4work-j4work-4t.svg)

| operation | 1 thread | 4 threads |
|---|---:|---:|
| getHit | 1.011 [0.996, 1.023] | 1.017 [0.983, 1.017] |
| getHitDependent | 1.020 [1.012, 1.029] | 0.917 [0.908, 1.073] |
| getMiss | 1.013 [0.983, 1.019] | 0.998 [0.986, 1.000] |
| getMissDependent | 0.983 [0.983, 1.007] | 1.005 [0.975, 1.027] |
| putOverwrite | 1.001 [0.972, 1.012] | 1.001 [0.992, 1.007] |
| putNew | 1.004 [1.002, 1.022] | 0.935 [0.804, 1.011] |
| addAndGet | 0.891 [0.862, 1.180] | 0.985 [0.967, 1.029] |

## Cells not distinguishable from noise

The A/A twin runs the same arm against its own second fork, so its largest deviation from 1.0 over the rounds is the
noise floor of that cell. A cell is not distinguishable from noise when its median ratio is within that floor of 1.0;
the floor is printed after each cell.

| pair | cells within the noise floor of 1.0 |
|---|---|
| j4work/jdk | none |
| j4workLong/jdkLong | none |
| j4work/fastutil | none |
| j4work/eclipse | none |
| j4workLong/jctoolsLong | getHitDependent at 4 threads (1.02×, floor 0.0915); putNew at 4 threads (0.838×, floor 0.196) |

## Where the numbers come from

- The raw data: [primitive-map-paired-raw.json](../../../data/experiments/raw/primitive-map-paired-raw.json), one object per run of one arm
  in one round, and [primitive-map-header.txt](../../../data/experiments/raw/primitive-map-header.txt), the host and the load before and
  after.
- The converter is `PairedResultsPage` in `j4work-collections-reports`; `bin/results-primitive.sh` runs it and then draws the charts.
- `PairedResultsPageTest` proves the page and its transcription equal the conversion of those raw files, and
  `ResultsTranscriptionTest` proves the transcription equals the tables of the page.
