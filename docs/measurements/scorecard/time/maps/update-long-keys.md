# Maps: updates, long keys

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

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/update-long-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 21 ns | 21 ns | 21 ns | 21 ns | 42 ns | 170 ns |
| JDK | `TreeMap` | 17 ns | 20 ns | 28 ns | 44 ns | 86 ns | 230 ns |
| JDK | `ConcurrentHashMap` | 54 ns | 53 ns | 55 ns | 55 ns | 70 ns | 270 ns |
| JDK | `ConcurrentSkipListMap` | 74 ns | 82 ns | 100 ns | 130 ns | 270 ns | 590 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 59 ns | 60 ns | 59 ns | 60 ns | 70 ns | 270 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 60 ns | 60 ns | 60 ns | 60 ns | 70 ns | 260 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 57 ns | 57 ns | 58 ns | 57 ns | 65 ns | 200 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 94 ns | 92 ns | 120 ns | 140 ns | 240 ns | 370 ns |
| fastutil | `Object2ObjectOpenHashMap` | 17 ns | 20 ns | 29 ns | 29 ns | 130 ns | 370 ns |
| fastutil | `Long2ObjectOpenHashMap` | 14 ns | 14 ns | 18 ns | 21 ns | 71 ns | 170 ns |
| Eclipse | `UnifiedMap` | 14 ns | 14 ns | 13 ns | 20 ns | 99 ns | 190 ns |
| Eclipse | `LongObjectHashMap` | 15 ns | 19 ns | 23 ns | 23 ns | 84 ns | 300 ns |
| JCTools | `NonBlockingHashMap` | 43 ns | 43 ns | 49 ns | 48 ns | 150 ns | 320 ns |
| JCTools | `NonBlockingHashMapLong` | 42 ns | 40 ns | 41 ns | 42 ns | 110 ns | 250 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/update-long-keys-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 14 ns | 12 ns | 14 ns | 15 ns | 110 ns | 480 ns |
| JDK | `TreeMap` | 6.4 ns | 9.7 ns | 14 ns | 21 ns | 360 ns | 1.0 µs |
| JDK | `ConcurrentHashMap` | 31 ns | 31 ns | 31 ns | 30 ns | 100 ns | 480 ns |
| JDK | `ConcurrentSkipListMap` | 12 ns | 17 ns | 23 ns | 51 ns | 600 ns | 1.9 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 25 ns | 26 ns | 25 ns | 26 ns | 120 ns | 490 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 27 ns | 25 ns | 25 ns | 26 ns | 95 ns | 470 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 25 ns | 24 ns | 24 ns | 26 ns | 110 ns | 410 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 12 ns | 18 ns | 20 ns | 43 ns | 470 ns | 2.1 µs |
| fastutil | `Object2ObjectOpenHashMap` | 9.2 ns | 11 ns | 15 ns | 12 ns | 76 ns | 310 ns |
| fastutil | `Long2ObjectOpenHashMap` | 8.6 ns | 9.8 ns | 10 ns | 10 ns | 60 ns | 280 ns |
| Eclipse | `UnifiedMap` | 9.7 ns | 11 ns | 11 ns | 13 ns | 80 ns | 250 ns |
| Eclipse | `LongObjectHashMap` | 6.4 ns | 6.5 ns | 6.5 ns | 8.2 ns | 45 ns | 260 ns |
| JCTools | `NonBlockingHashMap` | 12 ns | 12 ns | 12 ns | 12 ns | 86 ns | 260 ns |
| JCTools | `NonBlockingHashMapLong` | 9.3 ns | 9.2 ns | 9.3 ns | 9.7 ns | 72 ns | 270 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/update-long-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 27 ns | 17 ns | 18 ns | 22 ns | 50 ns | 120 ns |
| JDK | `TreeMap` | 11 ns | 10 ns | 22 ns | 29 ns | 280 ns | 940 ns |
| JDK | `ConcurrentHashMap` | 49 ns | 28 ns | 49 ns | 72 ns | 110 ns | 210 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 60 ns | 550 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 55 ns | 34 ns | 53 ns | 78 ns | 120 ns | 220 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 54 ns | 99 ns | 94 ns | 80 ns | 120 ns | 210 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 61 ns | 40 ns | 59 ns | 84 ns | 120 ns | 200 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 81 ns | 55 ns | 44 ns | 51 ns | 370 ns | 1.3 µs |
| fastutil | `Object2ObjectOpenHashMap` | 38 ns | 17 ns | 15 ns | 32 ns | 75 ns | 440 ns |
| fastutil | `Long2ObjectOpenHashMap` | 49 ns | 15 ns | 8.7 ns | 28 ns | 60 ns | 100 ns |
| Eclipse | `UnifiedMap` | 21 ns | 13 ns | 18 ns | 31 ns | 85 ns | 180 ns |
| Eclipse | `LongObjectHashMap` | 26 ns | 10 ns | 13 ns | 16 ns | 34 ns | 63 ns |
| JCTools | `NonBlockingHashMap` | 170 ns | 67 ns | 46 ns | 73 ns | 130 ns | 260 ns |
| JCTools | `NonBlockingHashMapLong` | 130 ns | 58 ns | 40 ns | 79 ns | 140 ns | 330 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/update-long-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 14 ns | 12 ns | 12 ns | 14 ns | 87 ns | 450 ns |
| JDK | `TreeMap` | 5.6 ns | 8.2 ns | 13 ns | 20 ns | 340 ns | 1.0 µs |
| JDK | `ConcurrentHashMap` | 33 ns | 15 ns | 13 ns | 15 ns | 88 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 12 ns | 11 ns | 21 ns | 50 ns | 580 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 28 ns | 13 ns | 12 ns | 14 ns | 110 ns | 460 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 28 ns | 13 ns | 12 ns | 14 ns | 110 ns | 470 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `LongObjectConcurrentHashMap` | 27 ns | 12 ns | 11 ns | 11 ns | 73 ns | 400 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 12 ns | 13 ns | 18 ns | 39 ns | 470 ns | 2.1 µs |
| fastutil | `Object2ObjectOpenHashMap` | 11 ns | 11 ns | 12 ns | 12 ns | 76 ns | 310 ns |
| fastutil | `Long2ObjectOpenHashMap` | 8.5 ns | 10 ns | 10 ns | 11 ns | 59 ns | 250 ns |
| Eclipse | `UnifiedMap` | 10 ns | 12 ns | 12 ns | 12 ns | 75 ns | 250 ns |
| Eclipse | `LongObjectHashMap` | 8.1 ns | 6.7 ns | 6.7 ns | 7.5 ns | 43 ns | 270 ns |
| JCTools | `NonBlockingHashMap` | 13 ns | 13 ns | 13 ns | 13 ns | 86 ns | 260 ns |
| JCTools | `NonBlockingHashMapLong` | 9.9 ns | 10 ns | 9.9 ns | 9.9 ns | 62 ns | 280 ns |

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

