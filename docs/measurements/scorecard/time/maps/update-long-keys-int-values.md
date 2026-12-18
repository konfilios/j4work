# Maps: updates, long keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values.

The put of an Eclipse Collections map with primitive values returns no previous value, so its overwrite is timed without
one.

How does the time of each operation scale with the number of entries, for long keys, int values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/update-long-keys-int-values-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 50 ns | 55 ns | 53 ns | 53 ns | 70 ns | 290 ns |
| j4work | `LongIntConcurrentHashMap` | 51 ns | 53 ns | 51 ns | 51 ns | 60 ns | 180 ns |
| fastutil | `Long2IntOpenHashMap` | 11 ns | 12 ns | 17 ns | 20 ns | 65 ns | 160 ns |
| Eclipse | `LongIntHashMap` | 21 ns | 18 ns | 22 ns | 21 ns | 68 ns | 250 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/update-long-keys-int-values-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 110 ns | 490 ns |
| j4work | `LongIntConcurrentHashMap` | 24 ns | 24 ns | 24 ns | 24 ns | 71 ns | 280 ns |
| fastutil | `Long2IntOpenHashMap` | 5.4 ns | 7.5 ns | 7.9 ns | 8.1 ns | 34 ns | 160 ns |
| Eclipse | `LongIntHashMap` | 4.6 ns | 4.6 ns | 4.6 ns | 7.1 ns | 14 ns | 95 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/update-long-keys-int-values-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 45 ns | 28 ns | 49 ns | 72 ns | 110 ns | 200 ns |
| j4work | `LongIntConcurrentHashMap` | 53 ns | 32 ns | 54 ns | 70 ns | 120 ns | 200 ns |
| fastutil | `Long2IntOpenHashMap` | 49 ns | 13 ns | 5.9 ns | 17 ns | 52 ns | 72 ns |
| Eclipse | `LongIntHashMap` | 27 ns | 7.7 ns | 11 ns | 15 ns | 29 ns | 48 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/update-long-keys-int-values-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 30 ns | 15 ns | 13 ns | 15 ns | 110 ns | 470 ns |
| j4work | `LongIntConcurrentHashMap` | 24 ns | 14 ns | 10 ns | 9.1 ns | 53 ns | 280 ns |
| fastutil | `Long2IntOpenHashMap` | 5.9 ns | 8.2 ns | 8.8 ns | 9.0 ns | 39 ns | 170 ns |
| Eclipse | `LongIntHashMap` | 5.0 ns | 5.0 ns | 6.0 ns | 6.0 ns | 26 ns | 150 ns |

