# Maps: size, emptiness and iteration, int keys, int values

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

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns |
| JDK | `ConcurrentSkipListMap` | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns |
| j4work | `IntIntConcurrentHashMap` | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns | 2.8 ns |
| j4work | `IntIntConcurrentSkipListMap` | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns |
| fastutil | `Int2IntOpenHashMap` | 3.1 ns | 3.1 ns | 3.1 ns | 3.1 ns | 3.1 ns | 3.1 ns |
| Eclipse | `IntIntHashMap` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| JDK | `ConcurrentSkipListMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| j4work | `IntIntConcurrentHashMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| j4work | `IntIntConcurrentSkipListMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| fastutil | `Int2IntOpenHashMap` | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns |
| Eclipse | `IntIntHashMap` | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 43 ns | 13 ns | 5.8 ns | 3.4 ns | 3.3 ns | 3.3 ns |
| JDK | `ConcurrentSkipListMap` | 43 ns | 16 ns | 11 ns | 13 ns | 22 ns | 27 ns |
| j4work | `IntIntConcurrentHashMap` | 43 ns | 13 ns | 5.9 ns | 3.6 ns | 3.4 ns | 3.4 ns |
| j4work | `IntIntConcurrentSkipListMap` | 43 ns | 15 ns | 9.0 ns | 10 ns | 18 ns | 22 ns |
| fastutil | `Int2IntOpenHashMap` | 47 ns | 17 ns | 9.1 ns | 6.8 ns | 6.6 ns | 6.6 ns |
| Eclipse | `IntIntHashMap` | 46 ns | 16 ns | 8.6 ns | 6.3 ns | 6.1 ns | 6.1 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

