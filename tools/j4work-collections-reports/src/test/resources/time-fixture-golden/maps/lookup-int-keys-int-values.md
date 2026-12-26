# Maps: lookups, int keys, int values

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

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
| JDK | `ConcurrentHashMap` | 10 ns | 13 ns | 15 ns | 20 ns | 30 ns | 55 ns |
| JDK | `ConcurrentSkipListMap` | 11 ns | 22 ns | 38 ns | 79 ns | 200 ns | 460 ns |
| j4work | `IntIntConcurrentHashMap` | 11 ns | 13 ns | 16 ns | 21 ns | 31 ns | 57 ns |
| j4work | `IntIntConcurrentSkipListMap` | 8.5 ns | 18 ns | 30 ns | 63 ns | 160 ns | 370 ns |
| fastutil | `Int2IntOpenHashMap` | 21 ns | 25 ns | 30 ns | 40 ns | 60 ns | 110 ns |
| Eclipse | `IntIntHashMap` | 19 ns | 24 ns | 28 ns | 37 ns | 56 ns | 100 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/lookup-int-keys-int-values-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 8.0 ns | 9.9 ns | 12 ns | 16 ns | 23 ns | 43 ns |
| JDK | `ConcurrentSkipListMap` | 8.3 ns | 18 ns | 29 ns | 62 ns | 160 ns | 360 ns |
| j4work | `IntIntConcurrentHashMap` | 8.3 ns | 10 ns | 12 ns | 16 ns | 24 ns | 45 ns |
| j4work | `IntIntConcurrentSkipListMap` | 6.6 ns | 14 ns | 24 ns | 49 ns | 130 ns | 290 ns |
| fastutil | `Int2IntOpenHashMap` | 16 ns | 20 ns | 24 ns | 32 ns | 47 ns | 87 ns |
| Eclipse | `IntIntHashMap` | 15 ns | 19 ns | 22 ns | 29 ns | 44 ns | 81 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/lookup-int-keys-int-values-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 10 ns | 13 ns | 15 ns | 20 ns | 30 ns | 55 ns |
| JDK | `ConcurrentSkipListMap` | 11 ns | 22 ns | 38 ns | 79 ns | 200 ns | 460 ns |
| j4work | `IntIntConcurrentHashMap` | 11 ns | 13 ns | 16 ns | 21 ns | 31 ns | 57 ns |
| j4work | `IntIntConcurrentSkipListMap` | 8.5 ns | 18 ns | 30 ns | 63 ns | 160 ns | 370 ns |
| fastutil | `Int2IntOpenHashMap` | 21 ns | 25 ns | 30 ns | 40 ns | 60 ns | 110 ns |
| Eclipse | `IntIntHashMap` | 19 ns | 24 ns | 28 ns | 37 ns | 56 ns | 100 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

