# Maps: updates, int keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values.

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
| JDK | `ConcurrentHashMap` | 57 ns | 58 ns | 57 ns | 57 ns | 68 ns | 270 ns |
| j4work | `IntIntConcurrentHashMap` | 50 ns | 50 ns | 50 ns | 51 ns | 69 ns | 120 ns |
| fastutil | `Int2IntOpenHashMap` | 11 ns | 15 ns | 19 ns | 19 ns | 64 ns | 120 ns |
| Eclipse | `IntIntHashMap` | 12 ns | 15 ns | 22 ns | 22 ns | 64 ns | 210 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 29 ns | 29 ns | 30 ns | 120 ns | 470 ns |
| j4work | `IntIntConcurrentHashMap` | 23 ns | 23 ns | 24 ns | 24 ns | 83 ns | 220 ns |
| fastutil | `Int2IntOpenHashMap` | 5.1 ns | 6.0 ns | 6.3 ns | 7.7 ns | 28 ns | 140 ns |
| Eclipse | `IntIntHashMap` | 4.4 ns | 4.4 ns | 4.4 ns | 6.8 ns | 14 ns | 58 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 45 ns | 28 ns | 49 ns | 71 ns | 110 ns | 200 ns |
| j4work | `IntIntConcurrentHashMap` | 53 ns | 32 ns | 54 ns | 80 ns | 120 ns | 200 ns |
| fastutil | `Int2IntOpenHashMap` | 37 ns | 10 ns | 4.8 ns | 17 ns | 46 ns | 56 ns |
| Eclipse | `IntIntHashMap` | 20 ns | 6.4 ns | 9.3 ns | 14 ns | 24 ns | 35 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/update-int-keys-int-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 15 ns | 12 ns | 15 ns | 100 ns | 470 ns |
| j4work | `IntIntConcurrentHashMap` | 24 ns | 10 ns | 8.6 ns | 8.7 ns | 47 ns | 230 ns |
| fastutil | `Int2IntOpenHashMap` | 5.0 ns | 7.1 ns | 7.3 ns | 7.4 ns | 32 ns | 140 ns |
| Eclipse | `IntIntHashMap` | 4.7 ns | 5.3 ns | 5.6 ns | 6.0 ns | 21 ns | 99 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

