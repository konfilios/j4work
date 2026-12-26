# Maps: size, emptiness and iteration, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for long keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/structure-long-keys-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| JDK | `TreeMap` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| JDK | `ConcurrentHashMap` | 8.2 ns | 8.6 ns | 8.4 ns | 9.0 ns | 8.3 ns | 7.8 ns |
| JDK | `ConcurrentSkipListMap` | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns | 8.7 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 9.6 ns | 9.6 ns | 9.6 ns | 9.6 ns | 11 ns | 11 ns |
| fastutil | `Object2ObjectOpenHashMap` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| fastutil | `Long2ObjectOpenHashMap` | 8.7 ns | 8.0 ns | 8.5 ns | 8.2 ns | 8.5 ns | 8.4 ns |
| Eclipse | `UnifiedMap` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| Eclipse | `LongObjectHashMap` | 8.1 ns | 8.1 ns | 8.1 ns | 8.1 ns | 8.1 ns | 8.1 ns |
| JCTools | `NonBlockingHashMap` | 20 ns | 20 ns | 20 ns | 20 ns | 20 ns | 20 ns |
| JCTools | `NonBlockingHashMapLong` | 19 ns | 19 ns | 19 ns | 19 ns | 19 ns | 19 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/structure-long-keys-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| JDK | `TreeMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| JDK | `ConcurrentHashMap` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| JDK | `ConcurrentSkipListMap` | 3.5 ns | 3.5 ns | 3.6 ns | 3.6 ns | 3.7 ns | 3.5 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 4.2 ns | 4.2 ns | 4.2 ns | 4.1 ns | 4.1 ns | 4.1 ns |
| fastutil | `Object2ObjectOpenHashMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| fastutil | `Long2ObjectOpenHashMap` | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns |
| Eclipse | `UnifiedMap` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| Eclipse | `LongObjectHashMap` | 2.7 ns | 2.7 ns | 2.8 ns | 2.8 ns | 2.7 ns | 2.7 ns |
| JCTools | `NonBlockingHashMap` | 14 ns | 25 ns | 34 ns | 14 ns | 14 ns | 14 ns |
| JCTools | `NonBlockingHashMapLong` | 13 ns | 13 ns | 13 ns | 13 ns | 13 ns | 13 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/structure-long-keys-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 15 ns | 4.8 ns | 4.8 ns | 3.9 ns | 4.5 ns | 8.0 ns |
| JDK | `TreeMap` | 3.7 ns | 3.3 ns | 3.3 ns | 3.5 ns | 23 ns | 12 ns |
| JDK | `ConcurrentHashMap` | 26 ns | 9.3 ns | 8.0 ns | 8.9 ns | 9.7 ns | 8.0 ns |
| JDK | `ConcurrentSkipListMap` | 4.2 ns | 2.3 ns | 2.1 ns | 1.9 ns | 12 ns | 4.7 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 24 ns | 10 ns | 9.8 ns | 9.5 ns | 12 ns | 8.8 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 12 ns | 9.3 ns | 9.8 ns | 9.5 ns | 12 ns | 8.8 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 16 ns | 7.1 ns | 7.1 ns | 6.6 ns | 9.5 ns | 35 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 3.8 ns | 2.4 ns | 2.1 ns | 2.0 ns | 15 ns | 110 ns |
| fastutil | `Object2ObjectOpenHashMap` | 10 ns | 6.8 ns | 3.2 ns | 2.7 ns | 10 ns | 11 ns |
| fastutil | `Long2ObjectOpenHashMap` | 17 ns | 7.3 ns | 4.6 ns | 7.4 ns | 11 ns | 12 ns |
| Eclipse | `UnifiedMap` | 30 ns | 5.9 ns | 4.4 ns | 4.0 ns | 4.5 ns | 3.9 ns |
| Eclipse | `LongObjectHashMap` | 6.4 ns | 2.9 ns | 2.9 ns | 5.3 ns | 3.3 ns | 5.1 ns |
| JCTools | `NonBlockingHashMap` | 120 ns | 34 ns | 16 ns | 16 ns | 36 ns | 74 ns |
| JCTools | `NonBlockingHashMapLong` | 27 ns | 13 ns | 8.1 ns | 7.7 ns | 16 ns | 44 ns |

## Cells without a number

- `j4work ViewlessConcurrentHashMap` at ONE, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, size: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, isEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, iterateKeys: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, iterateKeys: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, iterateKeys: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, iterateKeys: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, iterateKeys: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, iterateKeys: not-run (the segment ended without a line for the cell)

