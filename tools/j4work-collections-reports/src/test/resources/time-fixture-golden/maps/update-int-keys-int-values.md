# Maps: updates, int keys, int values

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for int keys, int values? One chart per operation,
one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 40 ns | 49 ns | 59 ns | 78 ns | 120 ns | 220 ns |
| JDK | `ConcurrentSkipListMap` | 42 ns | 88 ns | 150 ns | 310 ns | 800 ns | 1.8 µs |
| j4work | `IntIntConcurrentHashMap` | 42 ns | 52 ns | 62 ns | 81 ns | 120 ns | 220 ns |
| j4work | `IntIntConcurrentSkipListMap` | 33 ns | 70 ns | 120 ns | 250 ns | 640 ns | 1.4 µs |
| fastutil | `Int2IntOpenHashMap` | 81 ns | 100 ns | 120 ns | 160 ns | 240 ns | 440 ns |
| Eclipse | `IntIntHashMap` | 75 ns | 93 ns | 110 ns | 150 ns | 220 ns | 410 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 17 ns | 22 ns | 26 ns | 34 ns | 51 ns | 94 ns |
| JDK | `ConcurrentSkipListMap` | 18 ns | 38 ns | 64 ns | 130 ns | 350 ns | 780 ns |
| j4work | `IntIntConcurrentHashMap` | 18 ns | 22 ns | 27 ns | 36 ns | 53 ns | 98 ns |
| j4work | `IntIntConcurrentSkipListMap` | 14 ns | 31 ns | 51 ns | 110 ns | 280 ns | 630 ns |
| fastutil | `Int2IntOpenHashMap` | 35 ns | 44 ns | 52 ns | 69 ns | 100 ns | 190 ns |
| Eclipse | `IntIntHashMap` | 33 ns | 41 ns | 48 ns | 64 ns | 96 ns | 180 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 110 ns | 48 ns | 33 ns | 28 ns | 28 ns | 28 ns |
| JDK | `ConcurrentSkipListMap` | 110 ns | 69 ns | 74 ns | 110 ns | 190 ns | 230 ns |
| j4work | `IntIntConcurrentHashMap` | 110 ns | 49 ns | 34 ns | 29 ns | 29 ns | 29 ns |
| j4work | `IntIntConcurrentSkipListMap` | 100 ns | 59 ns | 60 ns | 87 ns | 150 ns | 180 ns |
| fastutil | `Int2IntOpenHashMap` | 140 ns | 76 ns | 61 ns | 56 ns | 56 ns | 56 ns |
| Eclipse | `IntIntHashMap` | 130 ns | 72 ns | 57 ns | 52 ns | 52 ns | 52 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 12 ns | 15 ns | 18 ns | 24 ns | 36 ns | 67 ns |
| JDK | `ConcurrentSkipListMap` | 13 ns | 27 ns | 46 ns | 96 ns | 250 ns | 550 ns |
| j4work | `IntIntConcurrentHashMap` | 13 ns | 16 ns | 19 ns | 25 ns | 38 ns | 69 ns |
| j4work | `IntIntConcurrentSkipListMap` | 10 ns | 22 ns | 36 ns | 76 ns | 200 ns | 440 ns |
| fastutil | `Int2IntOpenHashMap` | 25 ns | 31 ns | 37 ns | 49 ns | 73 ns | 130 ns |
| Eclipse | `IntIntHashMap` | 23 ns | 29 ns | 34 ns | 45 ns | 68 ns | 130 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

