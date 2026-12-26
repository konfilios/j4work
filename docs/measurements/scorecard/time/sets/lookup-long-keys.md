# Sets: lookups, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for long keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/lookup-long-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.7 ns | 7.7 ns | 7.7 ns | 7.8 ns | 35 ns | 130 ns |
| JDK | `TreeSet` | 4.4 ns | 7.5 ns | 12 ns | 20 ns | 340 ns | 890 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 7.8 ns | 7.8 ns | 7.8 ns | 8.0 ns | 34 ns | 130 ns |
| JDK | `ConcurrentSkipListSet` | 6.5 ns | 9.0 ns | 20 ns | 53 ns | 550 ns | 1.7 µs |
| j4work | `ObjectConcurrentHashSet` | 4.7 ns | 4.7 ns | 4.7 ns | 4.9 ns | 22 ns | 98 ns |
| j4work | `LongConcurrentHashSet` | 4.9 ns | 4.9 ns | 4.9 ns | 4.9 ns | 16 ns | 77 ns |
| j4work | `LongConcurrentSkipListSet` | 5.7 ns | 11 ns | 15 ns | 36 ns | 400 ns | 1.9 µs |
| fastutil | `ObjectOpenHashSet` | 4.5 ns | 6.2 ns | 6.7 ns | 6.8 ns | 25 ns | 84 ns |
| fastutil | `LongOpenHashSet` | 3.8 ns | 3.8 ns | 5.3 ns | 6.1 ns | 15 ns | 46 ns |
| Eclipse | `UnifiedSet` | 6.1 ns | 6.1 ns | 6.1 ns | 6.2 ns | 32 ns | 65 ns |
| Eclipse | `LongHashSet` | 5.8 ns | 5.8 ns | 6.4 ns | 7.0 ns | 17 ns | 67 ns |
| JCTools | `NonBlockingHashSet` | 9.1 ns | 9.1 ns | 9.1 ns | 9.1 ns | 50 ns | 100 ns |

### containsMiss (B2)

![Scaling chart of containsMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/lookup-long-keys-contains-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.4 ns | 7.4 ns | 7.4 ns | 7.4 ns | 17 ns | 85 ns |
| JDK | `TreeSet` | 5.3 ns | 8.3 ns | 12 ns | 17 ns | 48 ns | 180 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 7.4 ns | 7.4 ns | 7.4 ns | 7.4 ns | 18 ns | 86 ns |
| JDK | `ConcurrentSkipListSet` | 7.0 ns | 9.5 ns | 20 ns | 29 ns | 80 ns | 250 ns |
| j4work | `ObjectConcurrentHashSet` | 3.5 ns | 3.5 ns | 3.5 ns | 3.5 ns | 10 ns | 54 ns |
| j4work | `LongConcurrentHashSet` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.6 ns | 35 ns |
| j4work | `LongConcurrentSkipListSet` | 5.8 ns | 6.8 ns | 19 ns | 24 ns | 56 ns | 88 ns |
| fastutil | `ObjectOpenHashSet` | 5.8 ns | 5.7 ns | 8.0 ns | 9.4 ns | 49 ns | 100 ns |
| fastutil | `LongOpenHashSet` | 3.7 ns | 3.7 ns | 6.1 ns | 6.8 ns | 27 ns | 71 ns |
| Eclipse | `UnifiedSet` | 5.3 ns | 5.3 ns | 5.3 ns | 5.3 ns | 27 ns | 60 ns |
| Eclipse | `LongHashSet` | 5.7 ns | 5.7 ns | 8.2 ns | 8.0 ns | 30 ns | 80 ns |
| JCTools | `NonBlockingHashSet` | 8.2 ns | 8.2 ns | 8.2 ns | 12 ns | 61 ns | 85 ns |

