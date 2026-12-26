# Maps: lookups, long keys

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

### getHit (B1)

![Scaling chart of getHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/lookup-long-keys-get-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 11 ns | 11 ns | 11 ns | 12 ns | 82 ns | 460 ns |
| JDK | `TreeMap` | 5.0 ns | 7.6 ns | 10 ns | 18 ns | 310 ns | 1.0 µs |
| JDK | `ConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 13 ns | 83 ns | 450 ns |
| JDK | `ConcurrentSkipListMap` | 6.4 ns | 9.4 ns | 20 ns | 54 ns | 550 ns | 1.8 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 12 ns | 86 ns | 460 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 11 ns | 11 ns | 11 ns | 12 ns | 99 ns | 450 ns |
| j4work | `ViewlessConcurrentHashMap` | 11 ns | 11 ns | 11 ns | 12 ns | 93 ns | 450 ns |
| j4work | `LongObjectConcurrentHashMap` | 9.1 ns | 9.1 ns | 9.1 ns | 9.3 ns | 67 ns | 400 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 7.1 ns | 12 ns | 15 ns | 36 ns | 470 ns | 2.1 µs |
| fastutil | `Object2ObjectOpenHashMap` | 9.9 ns | 10 ns | 11 ns | 11 ns | 71 ns | 300 ns |
| fastutil | `Long2ObjectOpenHashMap` | 8.9 ns | 9.4 ns | 9.3 ns | 9.9 ns | 55 ns | 230 ns |
| Eclipse | `UnifiedMap` | 11 ns | 11 ns | 11 ns | 11 ns | 68 ns | 240 ns |
| Eclipse | `LongObjectHashMap` | 5.6 ns | 5.6 ns | 5.6 ns | 6.9 ns | 41 ns | 260 ns |
| JCTools | `NonBlockingHashMap` | 12 ns | 12 ns | 12 ns | 12 ns | 74 ns | 260 ns |
| JCTools | `NonBlockingHashMapLong` | 8.9 ns | 8.9 ns | 8.9 ns | 8.9 ns | 57 ns | 280 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/lookup-long-keys-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 17 ns | 85 ns |
| JDK | `TreeMap` | 4.7 ns | 7.8 ns | 11 ns | 16 ns | 47 ns | 170 ns |
| JDK | `ConcurrentHashMap` | 7.1 ns | 7.1 ns | 7.1 ns | 7.0 ns | 16 ns | 74 ns |
| JDK | `ConcurrentSkipListMap` | 6.4 ns | 8.6 ns | 18 ns | 29 ns | 91 ns | 250 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 3.5 ns | 10 ns | 56 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 3.5 ns | 3.5 ns | 3.5 ns | 3.5 ns | 10 ns | 55 ns |
| j4work | `ViewlessConcurrentHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 3.5 ns | 10 ns | 56 ns |
| j4work | `LongObjectConcurrentHashMap` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.6 ns | 34 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 6.1 ns | 6.8 ns | 20 ns | 24 ns | 55 ns | 90 ns |
| fastutil | `Object2ObjectOpenHashMap` | 6.0 ns | 5.4 ns | 8.2 ns | 9.3 ns | 51 ns | 110 ns |
| fastutil | `Long2ObjectOpenHashMap` | 3.9 ns | 3.9 ns | 6.1 ns | 6.8 ns | 27 ns | 72 ns |
| Eclipse | `UnifiedMap` | 5.6 ns | 5.6 ns | 5.6 ns | 5.5 ns | 28 ns | 65 ns |
| Eclipse | `LongObjectHashMap` | 4.1 ns | 4.1 ns | 4.1 ns | 5.5 ns | 6.8 ns | 51 ns |
| JCTools | `NonBlockingHashMap` | 8.0 ns | 8.0 ns | 8.0 ns | 11 ns | 61 ns | 83 ns |
| JCTools | `NonBlockingHashMapLong` | 5.5 ns | 5.5 ns | 21 ns | 36 ns | 28 ns | 52 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, long keys.](figures/lookup-long-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 7.4 ns | 7.4 ns | 7.4 ns | 7.4 ns | 28 ns | 120 ns |
| JDK | `TreeMap` | 4.0 ns | 7.0 ns | 13 ns | 22 ns | 310 ns | 890 ns |
| JDK | `ConcurrentHashMap` | 7.6 ns | 7.4 ns | 7.4 ns | 7.6 ns | 29 ns | 130 ns |
| JDK | `ConcurrentSkipListMap` | 5.6 ns | 8.9 ns | 21 ns | 54 ns | 530 ns | 1.7 µs |
| j4work | `ObjectObjectConcurrentHashMap` | 6.0 ns | 6.0 ns | 6.0 ns | 6.0 ns | 25 ns | 100 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 6.0 ns | 6.0 ns | 6.0 ns | 6.1 ns | 25 ns | 100 ns |
| j4work | `ViewlessConcurrentHashMap` | 6.0 ns | 6.0 ns | 6.1 ns | 6.0 ns | 24 ns | 100 ns |
| j4work | `LongObjectConcurrentHashMap` | 4.9 ns | 4.9 ns | 4.9 ns | 4.9 ns | 13 ns | 77 ns |
| j4work | `LongObjectConcurrentSkipListMap` | 5.9 ns | 11 ns | 14 ns | 36 ns | 430 ns | 1.9 µs |
| fastutil | `Object2ObjectOpenHashMap` | 4.5 ns | 6.2 ns | 6.7 ns | 6.8 ns | 24 ns | 85 ns |
| fastutil | `Long2ObjectOpenHashMap` | 3.8 ns | 3.8 ns | 5.3 ns | 6.1 ns | 15 ns | 46 ns |
| Eclipse | `UnifiedMap` | 6.3 ns | 6.3 ns | 6.3 ns | 6.3 ns | 38 ns | 72 ns |
| Eclipse | `LongObjectHashMap` | 3.5 ns | 3.5 ns | 3.5 ns | 4.1 ns | 5.9 ns | 45 ns |
| JCTools | `NonBlockingHashMap` | 8.6 ns | 8.6 ns | 8.6 ns | 8.6 ns | 45 ns | 99 ns |
| JCTools | `NonBlockingHashMapLong` | 6.4 ns | 6.4 ns | 6.4 ns | 6.3 ns | 28 ns | 86 ns |

