# Maps: lookups, object keys

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-6be8a3200da6`, read with the space run `space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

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
| JDK | `HashMap` | 8.7 ns | 11 ns | not-run | 17 ns | 25 ns | 47 ns |
| JDK | `TreeMap` | 17 ns | 35 ns | 59 ns | 120 ns | 320 ns | 720 ns |
| JDK | `ConcurrentHashMap` | 10 ns | 13 ns | 15 ns | 20 ns | 30 ns | 55 ns |
| JDK | `ConcurrentSkipListMap` | 11 ns | 22 ns | 38 ns | 79 ns | 200 ns | 460 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 22 ns | 27 ns | 32 ns | 43 ns | 64 ns | 120 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 21 ns | 26 ns | 31 ns | 41 ns | 61 ns | 110 ns |
| j4work | `ViewlessConcurrentHashMap` | 21 ns | 26 ns | 31 ns | 41 ns | 61 ns | 110 ns |
| fastutil | `Object2ObjectOpenHashMap` | 23 ns | 28 ns | 34 ns | 45 ns | 67 ns | 120 ns |
| Eclipse | `UnifiedMap` | 21 ns | 26 ns | 31 ns | 42 ns | 62 ns | 110 ns |
| JCTools | `NonBlockingHashMap` | 13 ns | 16 ns | 19 ns | 25 ns | 37 ns | 68 ns |
| Scala | `TrieMap` | 14 ns | 18 ns | 21 ns | 28 ns | 41 ns | 77 ns |

### getMiss (B2)

![Scaling chart of getMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/lookup-object-keys-get-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 6.8 ns | 8.4 ns | 10 ns | 13 ns | 20 ns | 37 ns |
| JDK | `TreeMap` | 13 ns | 28 ns | 47 ns | 98 ns | 250 ns | 570 ns |
| JDK | `ConcurrentHashMap` | 8.0 ns | 9.9 ns | 12 ns | 16 ns | 23 ns | 43 ns |
| JDK | `ConcurrentSkipListMap` | 8.3 ns | 18 ns | 29 ns | 62 ns | 160 ns | 360 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 17 ns | 21 ns | 25 ns | 34 ns | 50 ns | 92 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 16 ns | 20 ns | 24 ns | 32 ns | 48 ns | 88 ns |
| j4work | `ViewlessConcurrentHashMap` | 16 ns | 20 ns | 24 ns | 32 ns | 48 ns | 89 ns |
| fastutil | `Object2ObjectOpenHashMap` | 18 ns | 22 ns | 27 ns | 35 ns | 52 ns | 97 ns |
| Eclipse | `UnifiedMap` | failed | 21 ns | 25 ns | 33 ns | 49 ns | 90 ns |
| JCTools | `NonBlockingHashMap` | 9.9 ns | 12 ns | 15 ns | 19 ns | 29 ns | 53 ns |
| Scala | `TrieMap` | 11 ns | 14 ns | 16 ns | 22 ns | 33 ns | 60 ns |

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per map structure, object keys.](figures/lookup-object-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 8.7 ns | 11 ns | 13 ns | 17 ns | 25 ns | 47 ns |
| JDK | `TreeMap` | 17 ns | 35 ns | 59 ns | 120 ns | 320 ns | 720 ns |
| JDK | `ConcurrentHashMap` | 10 ns | 13 ns | 15 ns | 20 ns | 30 ns | 55 ns |
| JDK | `ConcurrentSkipListMap` | 11 ns | 22 ns | 38 ns | 79 ns | 200 ns | 460 ns |
| j4work | `ObjectObjectConcurrentHashMap` | 22 ns | 27 ns | 32 ns | 43 ns | 64 ns | 120 ns |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 21 ns | 26 ns | 31 ns | 41 ns | 61 ns | 110 ns |
| j4work | `ViewlessConcurrentHashMap` | 21 ns | 26 ns | 31 ns | 41 ns | 61 ns | 110 ns |
| fastutil | `Object2ObjectOpenHashMap` | 23 ns | 28 ns | 34 ns | 45 ns | 67 ns | 120 ns |
| Eclipse | `UnifiedMap` | 21 ns | 26 ns | 31 ns | 42 ns | 62 ns | 110 ns |
| JCTools | `NonBlockingHashMap` | 13 ns | 16 ns | 19 ns | 25 ns | 37 ns | 68 ns |
| Scala | `TrieMap` | 14 ns | 18 ns | 21 ns | 28 ns | 41 ns | 77 ns |

## Cells without a number

- `JDK HashMap` at SMALL, getHit: not-run (the segment ended without a line for the cell)
- `Eclipse UnifiedMap` at ONE, getMiss: failed (java.lang.IllegalStateException: invented failure)

