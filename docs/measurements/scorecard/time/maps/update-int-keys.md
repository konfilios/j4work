# Maps: updates, int keys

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

### putNewChurn (B3, B5)

![Scaling chart of putNewChurn: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/update-int-keys-put-new-churn.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 20 ns | 20 ns | 20 ns | 21 ns | 42 ns | 170 ns |
| JDK | `TreeMap` | 16 ns | 20 ns | 28 ns | 42 ns | 84 ns | 220 ns |
| JDK | `ConcurrentHashMap` | 55 ns | 56 ns | 58 ns | 57 ns | 65 ns | 270 ns |
| JDK | `ConcurrentSkipListMap` | 73 ns | 82 ns | 110 ns | 130 ns | 270 ns | 580 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 59 ns | 58 ns | 59 ns | 59 ns | 69 ns | 250 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 59 ns | 59 ns | 59 ns | 60 ns | 68 ns | 250 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 60 ns | 60 ns | 58 ns | 60 ns | 64 ns | 130 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 91 ns | 93 ns | 130 ns | 140 ns | 230 ns | 340 ns |
| fastutil | `Object2ObjectOpenHashMap` | 16 ns | 19 ns | 27 ns | 27 ns | 120 ns | 360 ns |
| fastutil | `Int2ObjectOpenHashMap` | 14 ns | 16 ns | 21 ns | 21 ns | 59 ns | 130 ns |
| Eclipse | `UnifiedMap` | 13 ns | 13 ns | 13 ns | 19 ns | 86 ns | 180 ns |
| Eclipse | `IntObjectHashMap` | 13 ns | 15 ns | 25 ns | 25 ns | 66 ns | 230 ns |
| JCTools | `NonBlockingHashMap` | 43 ns | 43 ns | 43 ns | 48 ns | 150 ns | 300 ns |

### putExisting (B4)

![Scaling chart of putExisting: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/update-int-keys-put-existing.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 13 ns | 13 ns | 13 ns | 14 ns | 97 ns | 470 ns |
| JDK | `TreeMap` | 6.5 ns | 9.4 ns | 14 ns | 21 ns | 330 ns | 990 ns |
| JDK | `ConcurrentHashMap` | 30 ns | 30 ns | 30 ns | 30 ns | 100 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 12 ns | 16 ns | 23 ns | 50 ns | 620 ns | 1.9 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 25 ns | 26 ns | 25 ns | 26 ns | 100 ns | 480 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 25 ns | 25 ns | 25 ns | 26 ns | 94 ns | 480 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 24 ns | 24 ns | 24 ns | 25 ns | 100 ns | 370 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 12 ns | 18 ns | 20 ns | 41 ns | 420 ns | 2.0 µs |
| fastutil | `Object2ObjectOpenHashMap` | 7.6 ns | 9.8 ns | 11 ns | 11 ns | 73 ns | 310 ns |
| fastutil | `Int2ObjectOpenHashMap` | 7.1 ns | 8.3 ns | 9.0 ns | 8.9 ns | 53 ns | 210 ns |
| Eclipse | `UnifiedMap` | 9.5 ns | 11 ns | 11 ns | 12 ns | 76 ns | 260 ns |
| Eclipse | `IntObjectHashMap` | 7.8 ns | 8.3 ns | 8.3 ns | 9.4 ns | 37 ns | 220 ns |
| JCTools | `NonBlockingHashMap` | 11 ns | 11 ns | 11 ns | 11 ns | 85 ns | 240 ns |

### growFromEmpty (B3, B14)

![Scaling chart of growFromEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/update-int-keys-grow-from-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 27 ns | 16 ns | 18 ns | 22 ns | 45 ns | 140 ns |
| JDK | `TreeMap` | 11 ns | 10 ns | 23 ns | 31 ns | 270 ns | 890 ns |
| JDK | `ConcurrentHashMap` | 49 ns | 28 ns | 50 ns | 72 ns | 110 ns | 220 ns |
| JDK | `ConcurrentSkipListMap` | 46 ns | 31 ns | 35 ns | 59 ns | 520 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 57 ns | 32 ns | 53 ns | 78 ns | 120 ns | 210 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 55 ns | 99 ns | 93 ns | 78 ns | 120 ns | 210 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 62 ns | 40 ns | 59 ns | 84 ns | 120 ns | 200 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 86 ns | 56 ns | 44 ns | 51 ns | 360 ns | 1.2 µs |
| fastutil | `Object2ObjectOpenHashMap` | 38 ns | 17 ns | 14 ns | 31 ns | 75 ns | 280 ns |
| fastutil | `Int2ObjectOpenHashMap` | 37 ns | 13 ns | 11 ns | 24 ns | 52 ns | 85 ns |
| Eclipse | `UnifiedMap` | 22 ns | 12 ns | 18 ns | 30 ns | 80 ns | 190 ns |
| Eclipse | `IntObjectHashMap` | 21 ns | 11 ns | 13 ns | 17 ns | 31 ns | 51 ns |
| JCTools | `NonBlockingHashMap` | 160 ns | 67 ns | 45 ns | 72 ns | 120 ns | 260 ns |

### mixed90To10 (C9)

![Scaling chart of mixed90To10: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, int keys.](figures/update-int-keys-mixed90-to10.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 14 ns | 11 ns | 11 ns | 13 ns | 83 ns | 450 ns |
| JDK | `TreeMap` | 6.0 ns | 8.7 ns | 17 ns | 21 ns | 320 ns | 990 ns |
| JDK | `ConcurrentHashMap` | 31 ns | 15 ns | 12 ns | 13 ns | 80 ns | 470 ns |
| JDK | `ConcurrentSkipListMap` | 12 ns | 12 ns | 20 ns | 50 ns | 560 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 27 ns | 13 ns | 12 ns | 13 ns | 99 ns | 470 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 27 ns | 13 ns | 12 ns | 13 ns | 98 ns | 470 ns |
| j4work | `ViewlessConcurrentHashMap` | not-run | not-run | not-run | not-run | not-run | not-run |
| j4work | `IntObjectConcurrentHashMap` | 27 ns | 12 ns | 10 ns | 11 ns | 66 ns | 370 ns |
| j4work | `IntObjectConcurrentSkipListMap` | 12 ns | 13 ns | 18 ns | 38 ns | 420 ns | 2.0 µs |
| fastutil | `Object2ObjectOpenHashMap` | 9.7 ns | 11 ns | 11 ns | 11 ns | 73 ns | 310 ns |
| fastutil | `Int2ObjectOpenHashMap` | 7.1 ns | 8.8 ns | 8.9 ns | 9.0 ns | 51 ns | 210 ns |
| Eclipse | `UnifiedMap` | 11 ns | 11 ns | 11 ns | 11 ns | 70 ns | 250 ns |
| Eclipse | `IntObjectHashMap` | 6.6 ns | 6.7 ns | 6.9 ns | 7.6 ns | 38 ns | 210 ns |
| JCTools | `NonBlockingHashMap` | 12 ns | 12 ns | 12 ns | 12 ns | 82 ns | 230 ns |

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

