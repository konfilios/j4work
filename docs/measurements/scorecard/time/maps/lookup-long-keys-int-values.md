# Maps: lookups, long keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How does the time of each operation scale with the number of entries, for long keys, int values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/lookup-long-keys-int-values-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 13 ns | 99 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 6.4 ns | 9.4 ns | 20 ns | 54 ns | 590 ns | 2.4 µs |
| j4work | `LongIntConcurrentHashMap` | 7.5 ns | 7.5 ns | 7.5 ns | 7.6 ns | 48 ns | 280 ns |
| j4work | `LongIntConcurrentSkipListMap` | 6.1 ns | 13 ns | 16 ns | 39 ns | 420 ns | 880 ns |
| fastutil | `Long2IntOpenHashMap` | 7.5 ns | 7.5 ns | 7.9 ns | 8.1 ns | 37 ns | 160 ns |
| Eclipse | `LongIntHashMap` | 5.2 ns | 5.5 ns | 5.9 ns | 4.6 ns | 26 ns | 150 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/lookup-long-keys-int-values-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 7.0 ns | 7.0 ns | 7.1 ns | 7.0 ns | 16 ns | 73 ns |
| JDK | `ConcurrentSkipListMap` | 6.4 ns | 8.6 ns | 18 ns | 28 ns | 92 ns | 240 ns |
| j4work | `LongIntConcurrentHashMap` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.6 ns | 34 ns |
| j4work | `LongIntConcurrentSkipListMap` | 6.1 ns | 6.8 ns | 22 ns | 26 ns | 61 ns | 99 ns |
| fastutil | `Long2IntOpenHashMap` | 3.7 ns | 3.7 ns | 5.9 ns | 6.6 ns | 27 ns | 69 ns |
| Eclipse | `LongIntHashMap` | 4.0 ns | 4.0 ns | 4.0 ns | 3.8 ns | 5.8 ns | 41 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys, int values.](figures/lookup-long-keys-int-values-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 7.4 ns | 7.4 ns | 7.4 ns | 7.7 ns | 37 ns | 130 ns |
| JDK | `ConcurrentSkipListMap` | 5.6 ns | 8.6 ns | 20 ns | 54 ns | 580 ns | 2.3 µs |
| j4work | `LongIntConcurrentHashMap` | 4.9 ns | 4.9 ns | 4.9 ns | 4.9 ns | 14 ns | 80 ns |
| j4work | `LongIntConcurrentSkipListMap` | 5.9 ns | 12 ns | 16 ns | 39 ns | 430 ns | 870 ns |
| fastutil | `Long2IntOpenHashMap` | 3.8 ns | 3.8 ns | 5.3 ns | 6.1 ns | 15 ns | 46 ns |
| Eclipse | `LongIntHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 4.1 ns | 6.0 ns | 45 ns |

