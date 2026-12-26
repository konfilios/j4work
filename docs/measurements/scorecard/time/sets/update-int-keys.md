# Sets: updates, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for int keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/update-int-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 21 ns | 21 ns | 21 ns | 21 ns | 38 ns | 170 ns |
| JDK | `TreeSet` | 16 ns | 23 ns | 30 ns | 47 ns | 82 ns | 220 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 56 ns | 57 ns | 56 ns | 58 ns | 64 ns | 240 ns |
| JDK | `ConcurrentSkipListSet` | 75 ns | 85 ns | 110 ns | 140 ns | 260 ns | 570 ns |
| j4work | `ObjectConcurrentHashSet` | 43 ns | 43 ns | 45 ns | 43 ns | 57 ns | 250 ns |
| j4work | `IntConcurrentHashSet` | 49 ns | 49 ns | 49 ns | 50 ns | 58 ns | 100 ns |
| j4work | `IntConcurrentSkipListSet` | 61 ns | 62 ns | 81 ns | 89 ns | 160 ns | 210 ns |
| fastutil | `ObjectOpenHashSet` | 12 ns | 15 ns | 23 ns | 22 ns | 97 ns | 240 ns |
| fastutil | `IntOpenHashSet` | 9.3 ns | 12 ns | 16 ns | 16 ns | 50 ns | 82 ns |
| Eclipse | `UnifiedSet` | 8.8 ns | 8.9 ns | 8.9 ns | 12 ns | 52 ns | 150 ns |
| Eclipse | `IntHashSet` | 16 ns | 16 ns | 14 ns | 14 ns | 45 ns | 100 ns |
| JCTools | `NonBlockingHashSet` | 43 ns | 44 ns | 44 ns | 49 ns | 130 ns | 270 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/update-int-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 28 ns | 17 ns | 18 ns | 21 ns | 45 ns | 130 ns |
| JDK | `TreeSet` | 12 ns | 12 ns | 23 ns | 31 ns | 270 ns | 900 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 49 ns | 29 ns | 51 ns | 73 ns | 110 ns | 210 ns |
| JDK | `ConcurrentSkipListSet` | 46 ns | 31 ns | 35 ns | 58 ns | 490 ns | 1.8 µs |
| j4work | `ObjectConcurrentHashSet` | 48 ns | 25 ns | 48 ns | 67 ns | 110 ns | 210 ns |
| j4work | `IntConcurrentHashSet` | 53 ns | 31 ns | 54 ns | 73 ns | 110 ns | 180 ns |
| j4work | `IntConcurrentSkipListSet` | 62 ns | 39 ns | 31 ns | 40 ns | 350 ns | 1.2 µs |
| fastutil | `ObjectOpenHashSet` | 21 ns | 10 ns | 6.5 ns | 22 ns | 46 ns | 150 ns |
| fastutil | `IntOpenHashSet` | 21 ns | 6.5 ns | 3.7 ns | 13 ns | 35 ns | 42 ns |
| Eclipse | `UnifiedSet` | 15 ns | 7.6 ns | 10 ns | 18 ns | 54 ns | 93 ns |
| Eclipse | `IntHashSet` | 14 ns | 5.5 ns | 12 ns | 15 ns | 34 ns | 43 ns |
| JCTools | `NonBlockingHashSet` | 160 ns | 68 ns | 46 ns | 73 ns | 110 ns | 250 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/update-int-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 13 ns | 9.1 ns | 8.4 ns | 7.9 ns | 30 ns | 130 ns |
| JDK | `TreeSet` | 5.7 ns | 8.2 ns | 12 ns | 19 ns | 320 ns | 850 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 12 ns | 8.9 ns | 8.4 ns | 8.5 ns | 31 ns | 130 ns |
| JDK | `ConcurrentSkipListSet` | 8.0 ns | 9.5 ns | 25 ns | 51 ns | 540 ns | 1.7 µs |
| j4work | `ObjectConcurrentHashSet` | 5.0 ns | 4.8 ns | 4.7 ns | 5.8 ns | 31 ns | 110 ns |
| j4work | `IntConcurrentHashSet` | 4.5 ns | 4.7 ns | 4.8 ns | 6.5 ns | 15 ns | 85 ns |
| j4work | `IntConcurrentSkipListSet` | 6.1 ns | 11 ns | 17 ns | 37 ns | 400 ns | 1.9 µs |
| fastutil | `ObjectOpenHashSet` | 4.4 ns | 6.2 ns | 5.7 ns | 6.8 ns | 29 ns | 120 ns |
| fastutil | `IntOpenHashSet` | 4.0 ns | 4.4 ns | 4.8 ns | 5.5 ns | 15 ns | 42 ns |
| Eclipse | `UnifiedSet` | 5.6 ns | 5.6 ns | 5.3 ns | 5.5 ns | 35 ns | 62 ns |
| Eclipse | `IntHashSet` | 4.2 ns | 4.8 ns | 6.5 ns | 6.0 ns | 16 ns | 44 ns |
| JCTools | `NonBlockingHashSet` | 10 ns | 8.4 ns | 7.9 ns | 8.1 ns | 43 ns | 93 ns |

