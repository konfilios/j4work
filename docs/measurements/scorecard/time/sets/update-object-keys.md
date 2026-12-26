# Sets: updates, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for object keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/update-object-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 22 ns | 22 ns | 26 ns | 28 ns | 86 ns | 290 ns |
| JDK | `TreeSet` | 34 ns | 51 ns | 88 ns | 120 ns | 230 ns | 380 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 61 ns | 61 ns | 74 ns | 70 ns | 110 ns | 340 ns |
| JDK | `ConcurrentSkipListSet` | 87 ns | 120 ns | 190 ns | 240 ns | 540 ns | 820 ns |
| j4work | `ObjectConcurrentHashSet` | 43 ns | 44 ns | 64 ns | 64 ns | 100 ns | 310 ns |
| fastutil | `ObjectOpenHashSet` | 10 ns | 12 ns | 35 ns | 28 ns | 160 ns | 360 ns |
| Eclipse | `UnifiedSet` | 9.3 ns | 9.3 ns | 21 ns | 27 ns | 110 ns | 250 ns |
| JCTools | `NonBlockingHashSet` | 43 ns | 48 ns | 49 ns | 50 ns | 200 ns | 490 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/update-object-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 29 ns | 18 ns | 20 ns | 25 ns | 88 ns | 150 ns |
| JDK | `TreeSet` | 11 ns | 19 ns | 46 ns | 91 ns | 480 ns | 1.3 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | 49 ns | 29 ns | 56 ns | 83 ns | 130 ns | 240 ns |
| JDK | `ConcurrentSkipListSet` | 45 ns | 36 ns | 65 ns | 190 ns | 940 ns | 2.9 µs |
| j4work | `ObjectConcurrentHashSet` | 46 ns | 25 ns | 52 ns | 73 ns | 130 ns | 230 ns |
| fastutil | `ObjectOpenHashSet` | 23 ns | 10 ns | 14 ns | 23 ns | 69 ns | 220 ns |
| Eclipse | `UnifiedSet` | 15 ns | 7.2 ns | 15 ns | 23 ns | 70 ns | 190 ns |
| JCTools | `NonBlockingHashSet` | 150 ns | 67 ns | 48 ns | 70 ns | 120 ns | 200 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/update-object-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 13 ns | 9.5 ns | 10 ns | 9.5 ns | 52 ns | 160 ns |
| JDK | `TreeSet` | 8.4 ns | 17 ns | 30 ns | 79 ns | 560 ns | 1.5 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | 13 ns | 9.0 ns | 9.4 ns | 10 ns | 56 ns | 150 ns |
| JDK | `ConcurrentSkipListSet` | 11 ns | 24 ns | 52 ns | 170 ns | 1.0 µs | 3.4 µs |
| j4work | `ObjectConcurrentHashSet` | 5.5 ns | 4.9 ns | 5.2 ns | 6.4 ns | 47 ns | 130 ns |
| fastutil | `ObjectOpenHashSet` | 5.0 ns | 6.2 ns | 10 ns | 7.6 ns | 37 ns | 110 ns |
| Eclipse | `UnifiedSet` | 4.6 ns | 4.6 ns | 7.1 ns | 6.7 ns | 38 ns | 140 ns |
| JCTools | `NonBlockingHashSet` | 10 ns | 8.7 ns | 11 ns | 10 ns | 41 ns | 130 ns |

