# Maps: updates, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for object keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/update-object-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 19 ns | 21 ns | 25 ns | 27 ns | 81 ns | 290 ns |
| JDK | `TreeMap` | 32 ns | 51 ns | 89 ns | 120 ns | 240 ns | 370 ns |
| JDK | `ConcurrentHashMap` | 61 ns | 61 ns | 75 ns | 71 ns | 110 ns | 330 ns |
| JDK | `ConcurrentSkipListMap` | 85 ns | 120 ns | 190 ns | 250 ns | 500 ns | 790 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 59 ns | 59 ns | 74 ns | 74 ns | 120 ns | 320 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 59 ns | 60 ns | 73 ns | 73 ns | 110 ns | 330 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 16 ns | 17 ns | 45 ns | 34 ns | 200 ns | 410 ns |
| Eclipse | `UnifiedMap` | 13 ns | 13 ns | 30 ns | 32 ns | 150 ns | 270 ns |
| JCTools | `NonBlockingHashMap` | 43 ns | 43 ns | 43 ns | 49 ns | 210 ns | 370 ns |
| Scala | `TrieMap` | 110 ns | 120 ns | 180 ns | 190 ns | 500 ns | 800 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/update-object-keys-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 14 ns | 14 ns | 14 ns | 22 ns | 130 ns | 540 ns |
| JDK | `TreeMap` | 9.4 ns | 18 ns | 32 ns | 80 ns | 530 ns | 1.6 µs |
| JDK | `ConcurrentHashMap` | 31 ns | 31 ns | 30 ns | 32 ns | 140 ns | 530 ns |
| JDK | `ConcurrentSkipListMap` | 14 ns | 34 ns | 57 ns | 180 ns | 1.2 µs | 3.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 25 ns | 26 ns | 26 ns | 27 ns | 110 ns | 510 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 25 ns | 25 ns | 26 ns | 28 ns | 130 ns | 510 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 9.2 ns | 9.8 ns | 14 ns | 13 ns | 86 ns | 410 ns |
| Eclipse | `UnifiedMap` | 10 ns | 11 ns | 13 ns | 13 ns | 92 ns | 440 ns |
| JCTools | `NonBlockingHashMap` | 11 ns | 11 ns | 13 ns | 16 ns | 88 ns | 390 ns |
| Scala | `TrieMap` | 56 ns | 57 ns | 60 ns | 74 ns | 310 ns | 930 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/update-object-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 28 ns | 17 ns | 20 ns | 25 ns | 83 ns | 150 ns |
| JDK | `TreeMap` | 10 ns | 19 ns | 45 ns | 92 ns | 470 ns | 1.3 µs |
| JDK | `ConcurrentHashMap` | 52 ns | 28 ns | 56 ns | 83 ns | 130 ns | 240 ns |
| JDK | `ConcurrentSkipListMap` | 44 ns | 35 ns | 64 ns | 200 ns | 950 ns | 2.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 56 ns | 32 ns | 60 ns | 82 ns | 150 ns | 240 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 55 ns | 100 ns | 95 ns | 84 ns | 140 ns | 250 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 38 ns | 17 ns | 21 ns | 36 ns | 94 ns | 340 ns |
| Eclipse | `UnifiedMap` | 21 ns | 12 ns | 23 ns | 33 ns | 110 ns | 270 ns |
| JCTools | `NonBlockingHashMap` | 170 ns | 67 ns | 46 ns | 70 ns | 120 ns | 210 ns |
| Scala | `TrieMap` | 160 ns | 81 ns | 74 ns | 82 ns | 190 ns | 380 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/update-object-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 14 ns | 12 ns | 12 ns | 17 ns | 130 ns | 520 ns |
| JDK | `TreeMap` | 8.9 ns | 17 ns | 30 ns | 72 ns | 510 ns | 1.6 µs |
| JDK | `ConcurrentHashMap` | 32 ns | 15 ns | 13 ns | 16 ns | 140 ns | 520 ns |
| JDK | `ConcurrentSkipListMap` | 15 ns | 23 ns | 51 ns | 160 ns | 1.1 µs | 3.5 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 27 ns | 13 ns | 12 ns | 16 ns | 150 ns | 530 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 28 ns | 13 ns | 12 ns | 18 ns | 150 ns | 520 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| fastutil | `Object2ObjectOpenHashMap` | 10 ns | 10 ns | 13 ns | 13 ns | 84 ns | 410 ns |
| Eclipse | `UnifiedMap` | 11 ns | 11 ns | 13 ns | 13 ns | 85 ns | 430 ns |
| JCTools | `NonBlockingHashMap` | 12 ns | 12 ns | 14 ns | 15 ns | 85 ns | 400 ns |
| Scala | `TrieMap` | 56 ns | 24 ns | 20 ns | 31 ns | 210 ns | 740 ns |

## Cells without a number

- `j4work ViewlessConcurrentHashMap` at ONE, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, putNewChurn: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, putExisting: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, growFromEmpty: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at ONE, mixed90To10: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at TINY, mixed90To10: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at SMALL, mixed90To10: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at MEDIUM, mixed90To10: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at LARGE, mixed90To10: not-run (the segment ended without a line for the cell)
- `j4work ViewlessConcurrentHashMap` at HUGE, mixed90To10: not-run (the segment ended without a line for the cell)

