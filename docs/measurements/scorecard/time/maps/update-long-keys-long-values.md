# Maps: updates, long keys, long values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: long values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for long keys, long values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, long values.](figures/update-long-keys-long-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 53 ns | 53 ns | 53 ns | 54 ns | 68 ns | 270 ns |
| JDK | `ConcurrentSkipListMap` | 74 ns | 83 ns | 110 ns | 130 ns | 270 ns | 560 ns |
| j4work | `LongLongConcurrentHashMap` | 51 ns | 51 ns | 51 ns | 51 ns | 63 ns | 190 ns |
| j4work | `LongLongConcurrentSkipListMap` | 97 ns | 98 ns | 130 ns | 140 ns | 250 ns | 410 ns |
| fastutil | `Long2LongOpenHashMap` | 11 ns | 11 ns | 17 ns | 20 ns | 68 ns | 160 ns |
| Eclipse | `LongLongHashMap` | 17 ns | 22 ns | 27 ns | 23 ns | 91 ns | 270 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, long values.](figures/update-long-keys-long-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 110 ns | 490 ns |
| JDK | `ConcurrentSkipListMap` | 14 ns | 17 ns | 24 ns | 51 ns | 640 ns | 2.8 µs |
| j4work | `LongLongConcurrentHashMap` | 23 ns | 24 ns | 24 ns | 25 ns | 92 ns | 300 ns |
| j4work | `LongLongConcurrentSkipListMap` | 24 ns | 27 ns | 28 ns | 46 ns | 470 ns | 910 ns |
| fastutil | `Long2LongOpenHashMap` | 6.1 ns | 7.3 ns | 7.4 ns | 8.1 ns | 41 ns | 200 ns |
| Eclipse | `LongLongHashMap` | 5.2 ns | 5.2 ns | 5.2 ns | 6.2 ns | 15 ns | 87 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, long values.](figures/update-long-keys-long-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 45 ns | 28 ns | 48 ns | 72 ns | 110 ns | 190 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 62 ns | 510 ns | 2.0 µs |
| j4work | `LongLongConcurrentHashMap` | 53 ns | 32 ns | 56 ns | 78 ns | 120 ns | 210 ns |
| j4work | `LongLongConcurrentSkipListMap` | 82 ns | 55 ns | 42 ns | 52 ns | 360 ns | 1.4 µs |
| fastutil | `Long2LongOpenHashMap` | 65 ns | 17 ns | 6.1 ns | 19 ns | 56 ns | 76 ns |
| Eclipse | `LongLongHashMap` | 31 ns | 8.2 ns | 13 ns | 17 ns | 31 ns | 47 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, long values.](figures/update-long-keys-long-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 15 ns | 13 ns | 17 ns | 100 ns | 480 ns |
| JDK | `ConcurrentSkipListMap` | 14 ns | 11 ns | 22 ns | 52 ns | 600 ns | 2.6 µs |
| j4work | `LongLongConcurrentHashMap` | 30 ns | 11 ns | 8.9 ns | 9.1 ns | 57 ns | 300 ns |
| j4work | `LongLongConcurrentSkipListMap` | 24 ns | 16 ns | 19 ns | 41 ns | 420 ns | 890 ns |
| fastutil | `Long2LongOpenHashMap` | 6.8 ns | 8.5 ns | 8.8 ns | 9.1 ns | 44 ns | 180 ns |
| Eclipse | `LongLongHashMap` | 5.7 ns | 5.9 ns | 5.8 ns | 6.1 ns | 26 ns | 160 ns |

