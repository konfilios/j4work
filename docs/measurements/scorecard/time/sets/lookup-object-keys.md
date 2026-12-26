# Sets: lookups, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for object keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/lookup-object-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 8.0 ns | 7.8 ns | 8.9 ns | 10 ns | 49 ns | 150 ns |
| JDK | `TreeSet` | 7.1 ns | 18 ns | 31 ns | 73 ns | 560 ns | 1.5 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | 8.0 ns | 8.0 ns | 9.1 ns | 9.6 ns | 55 ns | 150 ns |
| JDK | `ConcurrentSkipListSet` | 10 ns | 25 ns | 58 ns | 200 ns | 1.1 µs | 3.5 µs |
| j4work | `ObjectConcurrentHashSet` | 5.8 ns | 5.8 ns | 6.0 ns | 5.4 ns | 41 ns | 120 ns |
| fastutil | `ObjectOpenHashSet` | 5.5 ns | 5.5 ns | 9.8 ns | 6.5 ns | 30 ns | 93 ns |
| Eclipse | `UnifiedSet` | 4.3 ns | 4.3 ns | 7.3 ns | 6.8 ns | 34 ns | 140 ns |
| JCTools | `NonBlockingHashSet` | 8.5 ns | 8.5 ns | 11 ns | 12 ns | 42 ns | 120 ns |

### containsMiss (B2)

![Scaling chart of containsMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/lookup-object-keys-contains-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.7 ns | 7.7 ns | 8.7 ns | 8.6 ns | 42 ns | 130 ns |
| JDK | `TreeSet` | 14 ns | 37 ns | 53 ns | 62 ns | 160 ns | 250 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 7.5 ns | 7.5 ns | 8.7 ns | 9.0 ns | 43 ns | 130 ns |
| JDK | `ConcurrentSkipListSet` | 17 ns | 30 ns | 63 ns | 70 ns | 200 ns | 370 ns |
| j4work | `ObjectConcurrentHashSet` | 3.6 ns | 3.6 ns | 4.6 ns | 5.4 ns | 30 ns | 82 ns |
| fastutil | `ObjectOpenHashSet` | 3.7 ns | 3.7 ns | 16 ns | 12 ns | 82 ns | 210 ns |
| Eclipse | `UnifiedSet` | 3.9 ns | 3.9 ns | 9.3 ns | 8.1 ns | 46 ns | 110 ns |
| JCTools | `NonBlockingHashSet` | 7.6 ns | 7.6 ns | 23 ns | 13 ns | 66 ns | 170 ns |

