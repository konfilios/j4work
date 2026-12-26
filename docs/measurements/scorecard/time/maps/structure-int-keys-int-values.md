# Maps: size, emptiness and iteration, int keys, int values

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

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 8.6 ns | 8.4 ns | 8.9 ns | 8.9 ns | 8.4 ns | 8.8 ns |
| JDK | `ConcurrentSkipListMap` | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns |
| j4work | `IntIntConcurrentHashMap` | 8.5 ns | 8.5 ns | 8.5 ns | 8.5 ns | 8.5 ns | 8.5 ns |
| j4work | `IntIntConcurrentSkipListMap` | 9.6 ns | 9.6 ns | 9.6 ns | 9.6 ns | 11 ns | 11 ns |
| fastutil | `Int2IntOpenHashMap` | 8.2 ns | 8.7 ns | 8.0 ns | 8.3 ns | 8.1 ns | 8.2 ns |
| Eclipse | `IntIntHashMap` | 8.5 ns | 8.5 ns | 8.7 ns | 8.7 ns | 8.5 ns | 9.4 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| JDK | `ConcurrentSkipListMap` | 3.7 ns | 3.5 ns | 3.6 ns | 3.6 ns | 3.5 ns | 3.7 ns |
| j4work | `IntIntConcurrentHashMap` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| j4work | `IntIntConcurrentSkipListMap` | 4.1 ns | 4.4 ns | 4.4 ns | 4.4 ns | 4.4 ns | 4.4 ns |
| fastutil | `Int2IntOpenHashMap` | 2.7 ns | 2.7 ns | 2.7 ns | 2.8 ns | 2.8 ns | 2.7 ns |
| Eclipse | `IntIntHashMap` | 3.0 ns | 2.8 ns | 2.7 ns | 2.7 ns | 2.8 ns | 2.7 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys, int values.](figures/structure-int-keys-int-values-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 26 ns | 9.1 ns | 8.1 ns | 8.8 ns | 9.6 ns | 19 ns |
| JDK | `ConcurrentSkipListMap` | 4.2 ns | 2.3 ns | 1.9 ns | 1.9 ns | 12 ns | 22 ns |
| j4work | `IntIntConcurrentHashMap` | 16 ns | 6.2 ns | 6.9 ns | 6.7 ns | 7.8 ns | 7.4 ns |
| j4work | `IntIntConcurrentSkipListMap` | 3.5 ns | 2.4 ns | 2.0 ns | 2.0 ns | 11 ns | 3.5 ns |
| fastutil | `Int2IntOpenHashMap` | 11 ns | 5.9 ns | 3.5 ns | 3.0 ns | 11 ns | 10 ns |
| Eclipse | `IntIntHashMap` | 12 ns | 9.1 ns | 8.4 ns | 7.6 ns | 8.5 ns | 10 ns |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

