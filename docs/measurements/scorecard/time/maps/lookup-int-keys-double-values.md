# Maps: lookups, int keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values.

How does the time of each operation scale with the number of entries, for int keys, double values? One chart per
operation, one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places
the [presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/lookup-int-keys-double-values-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 14 ns | 14 ns | 14 ns | 16 ns | 110 ns | 480 ns |
| j4work | `IntDoubleConcurrentHashMap` | 9.9 ns | 9.9 ns | 9.9 ns | 9.9 ns | 45 ns | 220 ns |
| fastutil | `Int2DoubleOpenHashMap` | 8.6 ns | 8.9 ns | 9.2 ns | 9.3 ns | 35 ns | 150 ns |
| Eclipse | `IntDoubleHashMap` | 7.6 ns | 8.9 ns | 7.3 ns | 7.4 ns | 29 ns | 130 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/lookup-int-keys-double-values-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 6.7 ns | 6.7 ns | 6.7 ns | 6.7 ns | 15 ns | 69 ns |
| j4work | `IntDoubleConcurrentHashMap` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.5 ns | 23 ns |
| fastutil | `Int2DoubleOpenHashMap` | 4.5 ns | 4.3 ns | 6.0 ns | 6.2 ns | 25 ns | 44 ns |
| Eclipse | `IntDoubleHashMap` | 3.7 ns | 3.7 ns | 3.7 ns | 3.7 ns | 5.7 ns | 23 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, double values.](figures/lookup-int-keys-double-values-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 7.4 ns | 7.4 ns | 7.6 ns | 7.6 ns | 36 ns | 120 ns |
| j4work | `IntDoubleConcurrentHashMap` | 4.8 ns | 4.8 ns | 4.8 ns | 4.8 ns | 12 ns | 66 ns |
| fastutil | `Int2DoubleOpenHashMap` | 3.9 ns | 4.3 ns | 5.6 ns | 5.7 ns | 14 ns | 33 ns |
| Eclipse | `IntDoubleHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 4.8 ns | 6.3 ns | 27 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

