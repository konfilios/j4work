# Maps: lookups, int keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How does the time of each operation scale with the number of entries, for int keys, int values? One chart per operation,
one line per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/lookup-int-keys-int-values-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 13 ns | 95 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 6.7 ns | 9.3 ns | 22 ns | 65 ns | 570 ns | 2.0 µs |
| j4work | `IntIntConcurrentHashMap` | 6.9 ns | 6.9 ns | 6.9 ns | 6.9 ns | 43 ns | 220 ns |
| j4work | `IntIntConcurrentSkipListMap` | 6.1 ns | 12 ns | 16 ns | 39 ns | 390 ns | 820 ns |
| fastutil | `Int2IntOpenHashMap` | 5.8 ns | 6.1 ns | 6.3 ns | 6.4 ns | 30 ns | 130 ns |
| Eclipse | `IntIntHashMap` | 4.8 ns | 4.8 ns | 4.8 ns | 4.7 ns | 19 ns | 91 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/lookup-int-keys-int-values-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 6.7 ns | 6.7 ns | 6.7 ns | 6.7 ns | 15 ns | 70 ns |
| JDK | `ConcurrentSkipListMap` | 6.1 ns | 9.1 ns | 18 ns | 28 ns | 100 ns | 230 ns |
| j4work | `IntIntConcurrentHashMap` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.3 ns | 23 ns |
| j4work | `IntIntConcurrentSkipListMap` | 6.1 ns | 6.7 ns | 22 ns | 26 ns | 61 ns | 81 ns |
| fastutil | `Int2IntOpenHashMap` | 4.5 ns | 4.3 ns | 6.0 ns | 6.2 ns | 25 ns | 44 ns |
| Eclipse | `IntIntHashMap` | 3.8 ns | 3.8 ns | 3.8 ns | 3.9 ns | 5.7 ns | 33 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/lookup-int-keys-int-values-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 7.4 ns | 7.4 ns | 7.4 ns | 7.6 ns | 36 ns | 130 ns |
| JDK | `ConcurrentSkipListMap` | 5.6 ns | 8.8 ns | 20 ns | 53 ns | 570 ns | 1.9 µs |
| j4work | `IntIntConcurrentHashMap` | 4.9 ns | 4.8 ns | 4.8 ns | 4.8 ns | 12 ns | 66 ns |
| j4work | `IntIntConcurrentSkipListMap` | 6.1 ns | 12 ns | 16 ns | 39 ns | 390 ns | 820 ns |
| fastutil | `Int2IntOpenHashMap` | 3.9 ns | 4.3 ns | 5.6 ns | 5.7 ns | 14 ns | 33 ns |
| Eclipse | `IntIntHashMap` | 3.6 ns | 3.6 ns | 3.6 ns | 4.2 ns | 6.2 ns | 38 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

