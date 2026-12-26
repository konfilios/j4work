# Sets: updates, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for long keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/update-long-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 22 ns | 21 ns | 21 ns | 22 ns | 45 ns | 170 ns |
| JDK | `TreeSet` | 16 ns | 23 ns | 31 ns | 45 ns | 85 ns | 230 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 55 ns | 53 ns | 55 ns | 55 ns | 66 ns | 240 ns |
| JDK | `ConcurrentSkipListSet` | 74 ns | 84 ns | 110 ns | 130 ns | 260 ns | 580 ns |
| j4work | `ObjectConcurrentHashSet` | 46 ns | 46 ns | 44 ns | 44 ns | 61 ns | 240 ns |
| j4work | `LongConcurrentHashSet` | 49 ns | 49 ns | 50 ns | 50 ns | 58 ns | 160 ns |
| j4work | `LongConcurrentSkipListSet` | 61 ns | 62 ns | 82 ns | 89 ns | 150 ns | 260 ns |
| fastutil | `ObjectOpenHashSet` | 12 ns | 15 ns | 24 ns | 24 ns | 110 ns | 250 ns |
| fastutil | `LongOpenHashSet` | 8.5 ns | 9.1 ns | 14 ns | 16 ns | 50 ns | 120 ns |
| Eclipse | `UnifiedSet` | 9.5 ns | 9.7 ns | 9.5 ns | 12 ns | 63 ns | 170 ns |
| Eclipse | `LongHashSet` | 16 ns | 17 ns | 15 ns | 15 ns | 50 ns | 140 ns |
| JCTools | `NonBlockingHashSet` | 44 ns | 44 ns | 43 ns | 48 ns | 150 ns | 300 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/update-long-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 28 ns | 18 ns | 18 ns | 22 ns | 48 ns | 120 ns |
| JDK | `TreeSet` | 12 ns | 12 ns | 23 ns | 31 ns | 280 ns | 960 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 49 ns | 28 ns | 50 ns | 72 ns | 110 ns | 200 ns |
| JDK | `ConcurrentSkipListSet` | 47 ns | 31 ns | 35 ns | 59 ns | 500 ns | 1.9 µs |
| j4work | `ObjectConcurrentHashSet` | 48 ns | 25 ns | 48 ns | 70 ns | 110 ns | 200 ns |
| j4work | `LongConcurrentHashSet` | 53 ns | 32 ns | 55 ns | 77 ns | 120 ns | 190 ns |
| j4work | `LongConcurrentSkipListSet` | 62 ns | 40 ns | 31 ns | 39 ns | 360 ns | 1.2 µs |
| fastutil | `ObjectOpenHashSet` | 23 ns | 12 ns | 9.8 ns | 19 ns | 49 ns | 190 ns |
| fastutil | `LongOpenHashSet` | 33 ns | 8.3 ns | 3.9 ns | 15 ns | 45 ns | 59 ns |
| Eclipse | `UnifiedSet` | 14 ns | 8.5 ns | 11 ns | 19 ns | 57 ns | 120 ns |
| Eclipse | `LongHashSet` | 20 ns | 6.6 ns | 14 ns | 16 ns | 38 ns | 54 ns |
| JCTools | `NonBlockingHashSet` | 160 ns | 68 ns | 46 ns | 73 ns | 120 ns | 260 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/update-long-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 14 ns | 9.3 ns | 8.2 ns | 8.2 ns | 31 ns | 130 ns |
| JDK | `TreeSet` | 5.6 ns | 8.4 ns | 13 ns | 19 ns | 320 ns | 880 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 13 ns | 9.2 ns | 8.4 ns | 8.6 ns | 35 ns | 130 ns |
| JDK | `ConcurrentSkipListSet` | 8.2 ns | 9.5 ns | 22 ns | 52 ns | 570 ns | 1.7 µs |
| j4work | `ObjectConcurrentHashSet` | 5.4 ns | 5.2 ns | 5.0 ns | 6.0 ns | 29 ns | 130 ns |
| j4work | `LongConcurrentHashSet` | 4.6 ns | 5.0 ns | 4.9 ns | 6.4 ns | 21 ns | 86 ns |
| j4work | `LongConcurrentSkipListSet` | 6.2 ns | 11 ns | 17 ns | 38 ns | 400 ns | 1.9 µs |
| fastutil | `ObjectOpenHashSet` | 4.4 ns | 5.8 ns | 6.3 ns | 7.2 ns | 29 ns | 120 ns |
| fastutil | `LongOpenHashSet` | 4.0 ns | 4.8 ns | 5.2 ns | 6.3 ns | 16 ns | 59 ns |
| Eclipse | `UnifiedSet` | 5.9 ns | 6.2 ns | 6.1 ns | 5.7 ns | 37 ns | 67 ns |
| Eclipse | `LongHashSet` | 6.0 ns | 5.9 ns | 6.7 ns | 7.8 ns | 19 ns | 69 ns |
| JCTools | `NonBlockingHashSet` | 10 ns | 8.5 ns | 8.1 ns | 8.6 ns | 50 ns | 110 ns |

