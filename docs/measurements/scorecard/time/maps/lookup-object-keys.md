# Maps: lookups, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

How does the time of each operation scale with the number of entries, for object keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/lookup-object-keys-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 10 ns | 10 ns | 15 ns | 16 ns | 120 ns | 530 ns |
| JDK | `TreeMap` | 7.1 ns | 18 ns | 31 ns | 76 ns | 500 ns | 1.6 µs |
| JDK | `ConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 15 ns | 130 ns | 520 ns |
| JDK | `ConcurrentSkipListMap` | 10 ns | 23 ns | 56 ns | 200 ns | 1.2 µs | 3.6 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 10 ns | 10 ns | 11 ns | 14 ns | 140 ns | 520 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 10 ns | 10 ns | 11 ns | 16 ns | 140 ns | 510 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 9.2 ns | 9.2 ns | 12 ns | 11 ns | 80 ns | 390 ns |
| Eclipse | `UnifiedMap` | 10 ns | 10 ns | 12 ns | 12 ns | 81 ns | 440 ns |
| JCTools | `NonBlockingHashMap` | 11 ns | 11 ns | 13 ns | 13 ns | 83 ns | 380 ns |
| Scala | `TrieMap` | 15 ns | 16 ns | 17 ns | 30 ns | 340 ns | 680 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/lookup-object-keys-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 7.4 ns | 8.4 ns | 8.1 ns | 8.6 ns | 41 ns | 130 ns |
| JDK | `TreeMap` | 15 ns | 36 ns | 54 ns | 72 ns | 160 ns | 250 ns |
| JDK | `ConcurrentHashMap` | 7.1 ns | 7.1 ns | 8.1 ns | 8.5 ns | 40 ns | 120 ns |
| JDK | `ConcurrentSkipListMap` | 15 ns | 30 ns | 58 ns | 64 ns | 210 ns | 360 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 4.7 ns | 4.7 ns | 6.7 ns | 6.9 ns | 31 ns | 88 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.7 ns | 4.7 ns | 6.7 ns | 7.0 ns | 32 ns | 88 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 4.0 ns | 4.0 ns | 16 ns | 12 ns | 85 ns | 210 ns |
| Eclipse | `UnifiedMap` | 4.2 ns | 4.2 ns | 10 ns | 8.9 ns | 52 ns | 110 ns |
| JCTools | `NonBlockingHashMap` | 7.2 ns | 7.2 ns | 23 ns | 12 ns | 67 ns | 170 ns |
| Scala | `TrieMap` | 9.1 ns | 9.3 ns | 9.7 ns | 14 ns | 140 ns | 270 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/lookup-object-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 8.0 ns | 7.7 ns | 8.8 ns | 9.4 ns | 48 ns | 150 ns |
| JDK | `TreeMap` | 6.1 ns | 17 ns | 30 ns | 73 ns | 550 ns | 1.5 µs |
| JDK | `ConcurrentHashMap` | 7.5 ns | 7.7 ns | 7.9 ns | 9.1 ns | 53 ns | 150 ns |
| JDK | `ConcurrentSkipListMap` | 10 ns | 23 ns | 57 ns | 200 ns | 1.2 µs | 3.5 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 6.7 ns | 6.7 ns | 6.8 ns | 7.6 ns | 51 ns | 120 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 6.7 ns | 6.7 ns | 6.8 ns | 7.6 ns | 51 ns | 120 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 5.5 ns | 5.5 ns | 9.8 ns | 6.5 ns | 33 ns | 92 ns |
| Eclipse | `UnifiedMap` | 4.7 ns | 4.7 ns | 7.1 ns | 6.7 ns | 36 ns | 130 ns |
| JCTools | `NonBlockingHashMap` | 8.0 ns | 8.0 ns | 11 ns | 9.3 ns | 42 ns | 150 ns |
| Scala | `TrieMap` | 11 ns | 11 ns | 12 ns | 21 ns | 200 ns | 400 ns |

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

