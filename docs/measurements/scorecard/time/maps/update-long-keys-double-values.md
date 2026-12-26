# Maps: updates, long keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for long keys, double values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, double values.](figures/update-long-keys-double-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 51 ns | 52 ns | 54 ns | 54 ns | 69 ns | 270 ns |
| JDK | `ConcurrentSkipListMap` | 73 ns | 84 ns | 110 ns | 130 ns | 260 ns | 560 ns |
| j4work | `LongDoubleConcurrentHashMap` | 51 ns | 51 ns | 53 ns | 51 ns | 62 ns | 180 ns |
| j4work | `LongDoubleConcurrentSkipListMap` | 97 ns | 98 ns | 130 ns | 140 ns | 250 ns | 420 ns |
| fastutil | `Long2DoubleOpenHashMap` | 11 ns | 12 ns | 17 ns | 20 ns | 69 ns | 150 ns |
| Eclipse | `LongDoubleHashMap` | 19 ns | 17 ns | 22 ns | 21 ns | 70 ns | 260 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, double values.](figures/update-long-keys-double-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 140 ns | 500 ns |
| JDK | `ConcurrentSkipListMap` | 17 ns | 18 ns | 24 ns | 52 ns | 640 ns | 2.7 µs |
| j4work | `LongDoubleConcurrentHashMap` | 24 ns | 24 ns | 24 ns | 24 ns | 95 ns | 310 ns |
| j4work | `LongDoubleConcurrentSkipListMap` | 24 ns | 26 ns | 28 ns | 46 ns | 470 ns | 910 ns |
| fastutil | `Long2DoubleOpenHashMap` | 10 ns | 10 ns | 11 ns | 11 ns | 45 ns | 180 ns |
| Eclipse | `LongDoubleHashMap` | 6.2 ns | 6.1 ns | 5.6 ns | 6.5 ns | 17 ns | 99 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, double values.](figures/update-long-keys-double-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 45 ns | 28 ns | 50 ns | 72 ns | 110 ns | 200 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 62 ns | 520 ns | 2.0 µs |
| j4work | `LongDoubleConcurrentHashMap` | 54 ns | 32 ns | 56 ns | 74 ns | 120 ns | 210 ns |
| j4work | `LongDoubleConcurrentSkipListMap` | 83 ns | 55 ns | 42 ns | 53 ns | 370 ns | 1.4 µs |
| fastutil | `Long2DoubleOpenHashMap` | 65 ns | 17 ns | 6.1 ns | 19 ns | 56 ns | 77 ns |
| Eclipse | `LongDoubleHashMap` | 32 ns | 8.9 ns | 12 ns | 13 ns | 30 ns | 50 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, double values.](figures/update-long-keys-double-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 31 ns | 16 ns | 16 ns | 20 ns | 130 ns | 490 ns |
| JDK | `ConcurrentSkipListMap` | 17 ns | 11 ns | 23 ns | 54 ns | 610 ns | 2.6 µs |
| j4work | `LongDoubleConcurrentHashMap` | 24 ns | 12 ns | 12 ns | 12 ns | 56 ns | 300 ns |
| j4work | `LongDoubleConcurrentSkipListMap` | 24 ns | 17 ns | 20 ns | 42 ns | 430 ns | 910 ns |
| fastutil | `Long2DoubleOpenHashMap` | 10 ns | 10 ns | 11 ns | 11 ns | 47 ns | 200 ns |
| Eclipse | `LongDoubleHashMap` | 5.3 ns | 6.8 ns | 7.1 ns | 7.1 ns | 32 ns | 170 ns |

