# Maps: updates, int keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for int keys, double values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/update-int-keys-double-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 57 ns | 57 ns | 57 ns | 58 ns | 69 ns | 260 ns |
| JDK | `ConcurrentSkipListMap` | 74 ns | 83 ns | 100 ns | 130 ns | 260 ns | 560 ns |
| j4work | `IntDoubleConcurrentHashMap` | 50 ns | 50 ns | 50 ns | 51 ns | 61 ns | 150 ns |
| j4work | `IntDoubleConcurrentSkipListMap` | 96 ns | 98 ns | 130 ns | 140 ns | 250 ns | 430 ns |
| fastutil | `Int2DoubleOpenHashMap` | 11 ns | 15 ns | 20 ns | 19 ns | 60 ns | 130 ns |
| Eclipse | `IntDoubleHashMap` | 12 ns | 25 ns | 22 ns | 24 ns | 62 ns | 210 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/update-int-keys-double-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 110 ns | 490 ns |
| JDK | `ConcurrentSkipListMap` | 14 ns | 17 ns | 24 ns | 52 ns | 640 ns | 2.5 µs |
| j4work | `IntDoubleConcurrentHashMap` | 23 ns | 24 ns | 23 ns | 24 ns | 80 ns | 230 ns |
| j4work | `IntDoubleConcurrentSkipListMap` | 24 ns | 26 ns | 30 ns | 46 ns | 460 ns | 890 ns |
| fastutil | `Int2DoubleOpenHashMap` | 8.6 ns | 8.8 ns | 9.2 ns | 9.1 ns | 35 ns | 150 ns |
| Eclipse | `IntDoubleHashMap` | 5.2 ns | 5.2 ns | 5.2 ns | 7.1 ns | 16 ns | 98 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/update-int-keys-double-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 48 ns | 28 ns | 51 ns | 73 ns | 110 ns | 190 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 58 ns | 510 ns | 1.9 µs |
| j4work | `IntDoubleConcurrentHashMap` | 53 ns | 32 ns | 55 ns | 77 ns | 120 ns | 200 ns |
| j4work | `IntDoubleConcurrentSkipListMap` | 83 ns | 55 ns | 42 ns | 53 ns | 370 ns | 1.4 µs |
| fastutil | `Int2DoubleOpenHashMap` | 50 ns | 13 ns | 5.4 ns | 16 ns | 48 ns | 58 ns |
| Eclipse | `IntDoubleHashMap` | 26 ns | 7.4 ns | 7.6 ns | 15 ns | 26 ns | 41 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/update-int-keys-double-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 31 ns | 16 ns | 15 ns | 17 ns | 120 ns | 480 ns |
| JDK | `ConcurrentSkipListMap` | 14 ns | 11 ns | 21 ns | 48 ns | 600 ns | 2.4 µs |
| j4work | `IntDoubleConcurrentHashMap` | 24 ns | 12 ns | 11 ns | 11 ns | 48 ns | 230 ns |
| j4work | `IntDoubleConcurrentSkipListMap` | 24 ns | 17 ns | 20 ns | 42 ns | 430 ns | 880 ns |
| fastutil | `Int2DoubleOpenHashMap` | 8.7 ns | 9.2 ns | 9.5 ns | 9.4 ns | 37 ns | 150 ns |
| Eclipse | `IntDoubleHashMap` | 5.3 ns | 6.8 ns | 7.2 ns | 7.0 ns | 27 ns | 130 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

