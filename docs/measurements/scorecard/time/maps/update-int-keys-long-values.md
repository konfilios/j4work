# Maps: updates, int keys, long values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: long values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for int keys, long values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, long values.](figures/update-int-keys-long-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 57 ns | 57 ns | 57 ns | 55 ns | 68 ns | 300 ns |
| JDK | `ConcurrentSkipListMap` | 74 ns | 83 ns | 110 ns | 130 ns | 260 ns | 540 ns |
| j4work | `IntLongConcurrentHashMap` | 51 ns | 51 ns | 51 ns | 51 ns | 62 ns | 160 ns |
| j4work | `IntLongConcurrentSkipListMap` | 96 ns | 100 ns | 130 ns | 140 ns | 250 ns | 400 ns |
| fastutil | `Int2LongOpenHashMap` | 12 ns | 15 ns | 19 ns | 19 ns | 58 ns | 120 ns |
| Eclipse | `IntLongHashMap` | 15 ns | 37 ns | 23 ns | 24 ns | 63 ns | 210 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, long values.](figures/update-int-keys-long-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 120 ns | 490 ns |
| JDK | `ConcurrentSkipListMap` | 13 ns | 17 ns | 24 ns | 51 ns | 640 ns | 2.5 µs |
| j4work | `IntLongConcurrentHashMap` | 24 ns | 24 ns | 24 ns | 26 ns | 79 ns | 230 ns |
| j4work | `IntLongConcurrentSkipListMap` | 24 ns | 27 ns | 28 ns | 46 ns | 460 ns | 890 ns |
| fastutil | `Int2LongOpenHashMap` | 5.2 ns | 6.5 ns | 6.9 ns | 6.8 ns | 33 ns | 150 ns |
| Eclipse | `IntLongHashMap` | 4.7 ns | 4.7 ns | 4.8 ns | 6.6 ns | 12 ns | 99 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, long values.](figures/update-int-keys-long-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 45 ns | 28 ns | 51 ns | 72 ns | 120 ns | 200 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 59 ns | 510 ns | 1.9 µs |
| j4work | `IntLongConcurrentHashMap` | 54 ns | 32 ns | 53 ns | 77 ns | 120 ns | 190 ns |
| j4work | `IntLongConcurrentSkipListMap` | 84 ns | 56 ns | 43 ns | 53 ns | 370 ns | 1.4 µs |
| fastutil | `Int2LongOpenHashMap` | 50 ns | 13 ns | 5.5 ns | 17 ns | 48 ns | 59 ns |
| Eclipse | `IntLongHashMap` | 26 ns | 7.7 ns | 10 ns | 17 ns | 27 ns | 40 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, long values.](figures/update-int-keys-long-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 15 ns | 13 ns | 15 ns | 110 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 13 ns | 11 ns | 21 ns | 49 ns | 590 ns | 2.4 µs |
| j4work | `IntLongConcurrentHashMap` | 27 ns | 11 ns | 8.5 ns | 8.5 ns | 46 ns | 220 ns |
| j4work | `IntLongConcurrentSkipListMap` | 24 ns | 17 ns | 19 ns | 41 ns | 420 ns | 880 ns |
| fastutil | `Int2LongOpenHashMap` | 5.1 ns | 7.1 ns | 7.2 ns | 7.3 ns | 35 ns | 150 ns |
| Eclipse | `IntLongHashMap` | 4.8 ns | 4.8 ns | 6.0 ns | 6.0 ns | 25 ns | 130 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

