# Maps: lookups, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for int keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/lookup-int-keys-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 9.9 ns | 9.9 ns | 10 ns | 11 ns | 83 ns | 440 ns |
| JDK | `TreeMap` | 5.0 ns | 7.6 ns | 14 ns | 18 ns | 320 ns | 980 ns |
| JDK | `ConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 11 ns | 79 ns | 460 ns |
| JDK | `ConcurrentSkipListMap` | 6.5 ns | 9.2 ns | 23 ns | 65 ns | 550 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 10 ns | 10 ns | 10 ns | 11 ns | 100 ns | 460 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 10 ns | 10 ns | 10 ns | 11 ns | 88 ns | 460 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 8.4 ns | 8.4 ns | 8.4 ns | 8.7 ns | 63 ns | 340 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 7.1 ns | 12 ns | 15 ns | 37 ns | 420 ns | 2.0 µs |
| fastutil | `Object2ObjectOpenHashMap` | 8.9 ns | 9.6 ns | 9.7 ns | 9.9 ns | 68 ns | 300 ns |
| fastutil | `Int2ObjectOpenHashMap` | 7.2 ns | 7.5 ns | 7.7 ns | 7.8 ns | 47 ns | 210 ns |
| Eclipse | `UnifiedMap` | 9.9 ns | 9.9 ns | 9.9 ns | 9.9 ns | 67 ns | 250 ns |
| Eclipse | `IntObjectHashMap` | 5.6 ns | 5.6 ns | 5.7 ns | 7.5 ns | 38 ns | 210 ns |
| JCTools | `NonBlockingHashMap` | 11 ns | 11 ns | 11 ns | 11 ns | 78 ns | 220 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/lookup-int-keys-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 7.1 ns | 7.1 ns | 7.1 ns | 7.1 ns | 15 ns | 78 ns |
| JDK | `TreeMap` | 4.4 ns | 7.4 ns | 12 ns | 16 ns | 40 ns | 170 ns |
| JDK | `ConcurrentHashMap` | 6.7 ns | 6.7 ns | 6.7 ns | 6.7 ns | 14 ns | 70 ns |
| JDK | `ConcurrentSkipListMap` | 6.1 ns | 9.1 ns | 18 ns | 26 ns | 85 ns | 240 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 3.4 ns | 3.4 ns | 3.4 ns | 3.4 ns | 9.7 ns | 50 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 3.4 ns | 3.4 ns | 3.4 ns | 3.4 ns | 9.6 ns | 50 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.5 ns | 23 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 6.1 ns | 6.8 ns | 20 ns | 24 ns | 55 ns | 78 ns |
| fastutil | `Object2ObjectOpenHashMap` | 5.7 ns | 5.9 ns | 7.1 ns | 8.0 ns | 44 ns | 100 ns |
| fastutil | `Int2ObjectOpenHashMap` | 4.7 ns | 4.4 ns | 6.1 ns | 6.8 ns | 25 ns | 45 ns |
| Eclipse | `UnifiedMap` | 5.3 ns | 5.3 ns | 5.3 ns | 5.6 ns | 26 ns | 58 ns |
| Eclipse | `IntObjectHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 5.4 ns | 8.0 ns | 28 ns |
| JCTools | `NonBlockingHashMap` | 7.7 ns | 7.7 ns | 7.6 ns | 9.0 ns | 59 ns | 83 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/lookup-int-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 7.3 ns | 7.3 ns | 7.3 ns | 7.3 ns | 31 ns | 130 ns |
| JDK | `TreeMap` | 4.0 ns | 6.8 ns | 14 ns | 17 ns | 310 ns | 830 ns |
| JDK | `ConcurrentHashMap` | 7.3 ns | 7.3 ns | 7.3 ns | 7.3 ns | 30 ns | 130 ns |
| JDK | `ConcurrentSkipListMap` | 5.6 ns | 8.7 ns | 21 ns | 50 ns | 550 ns | 1.6 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 5.6 ns | 5.6 ns | 5.6 ns | 5.7 ns | 26 ns | 100 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 5.6 ns | 5.6 ns | 5.6 ns | 5.7 ns | 29 ns | 100 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 4.8 ns | 4.8 ns | 4.8 ns | 4.8 ns | 12 ns | 64 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 5.9 ns | 11 ns | 15 ns | 36 ns | 390 ns | 1.8 µs |
| fastutil | `Object2ObjectOpenHashMap` | 4.3 ns | 6.1 ns | 6.5 ns | 6.0 ns | 24 ns | 81 ns |
| fastutil | `Int2ObjectOpenHashMap` | 3.9 ns | 4.3 ns | 5.6 ns | 5.8 ns | 14 ns | 33 ns |
| Eclipse | `UnifiedMap` | 5.7 ns | 5.7 ns | 5.7 ns | 5.7 ns | 38 ns | 58 ns |
| Eclipse | `IntObjectHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 4.8 ns | 6.3 ns | 28 ns |
| JCTools | `NonBlockingHashMap` | 8.3 ns | 8.3 ns | 8.3 ns | 8.3 ns | 44 ns | 87 ns |

## Cells without a number

- `j4work ViewlessConcurrentHashMap` at ONE, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, getHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, getMiss: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, containsHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, containsHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, containsHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, containsHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, containsHit: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, containsHit: not-run (the segment ended without a line for the cell)

