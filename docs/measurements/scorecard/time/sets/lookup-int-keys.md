# Sets: lookups, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How does the time of each operation scale with the number of entries, for int keys? One chart per operation, one line
per structure. **Both axes are logarithmic** (this page's scaling charts are one of the three places the
[presentation rules](../../../../contributing/measurement-presentation.md) allow a log axis), so a slope is a growth
rate: flat is constant time, a slope of one is linear. A gap in a line is a cell without a number, never interpolated.
Time is for one operation on a container of that many entries, one thread, with the dependent chain of the
[benchmark method](../../../method.md); building and walking cells are per entry (the whole build or walk divided by the
entries).

### containsHit (B1)

![Scaling chart of containsHit: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/lookup-int-keys-contains-hit.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.6 ns | 7.6 ns | 7.7 ns | 7.8 ns | 28 ns | 130 ns |
| JDK | `TreeSet` | 4.4 ns | 7.0 ns | 12 ns | 22 ns | 310 ns | 840 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 7.7 ns | 7.7 ns | 7.7 ns | 7.8 ns | 30 ns | 130 ns |
| JDK | `ConcurrentSkipListSet` | 6.4 ns | 9.1 ns | 21 ns | 53 ns | 540 ns | 1.6 µs |
| j4work | `ObjectConcurrentHashSet` | 4.5 ns | 4.5 ns | 4.5 ns | 4.5 ns | 23 ns | 95 ns |
| j4work | `IntConcurrentHashSet` | 4.8 ns | 4.8 ns | 4.8 ns | 4.9 ns | 14 ns | 64 ns |
| j4work | `IntConcurrentSkipListSet` | 5.7 ns | 11 ns | 15 ns | 35 ns | 390 ns | 1.9 µs |
| fastutil | `ObjectOpenHashSet` | 4.3 ns | 6.1 ns | 6.6 ns | 6.0 ns | 24 ns | 81 ns |
| fastutil | `IntOpenHashSet` | 3.9 ns | 4.3 ns | 5.6 ns | 5.8 ns | 14 ns | 33 ns |
| Eclipse | `UnifiedSet` | 5.4 ns | 5.4 ns | 5.4 ns | 5.4 ns | 29 ns | 60 ns |
| Eclipse | `IntHashSet` | 4.0 ns | 4.0 ns | 5.8 ns | 5.4 ns | 15 ns | 38 ns |
| JCTools | `NonBlockingHashSet` | 8.6 ns | 8.6 ns | 8.6 ns | 8.6 ns | 43 ns | 91 ns |

### containsMiss (B2)

![Scaling chart of containsMiss: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/lookup-int-keys-contains-miss.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.3 ns | 7.3 ns | 7.3 ns | 7.3 ns | 16 ns | 78 ns |
| JDK | `TreeSet` | 5.3 ns | 8.3 ns | 12 ns | 17 ns | 40 ns | 170 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 7.1 ns | 7.1 ns | 7.1 ns | 7.1 ns | 15 ns | 80 ns |
| JDK | `ConcurrentSkipListSet` | 6.9 ns | 10 ns | 19 ns | 29 ns | 87 ns | 220 ns |
| j4work | `ObjectConcurrentHashSet` | 3.4 ns | 3.4 ns | 3.4 ns | 3.4 ns | 10 ns | 48 ns |
| j4work | `IntConcurrentHashSet` | 3.3 ns | 3.3 ns | 3.3 ns | 3.3 ns | 5.5 ns | 23 ns |
| j4work | `IntConcurrentSkipListSet` | 5.9 ns | 6.7 ns | 19 ns | 24 ns | 56 ns | 74 ns |
| fastutil | `ObjectOpenHashSet` | 5.5 ns | 6.3 ns | 7.1 ns | 8.1 ns | 43 ns | 97 ns |
| fastutil | `IntOpenHashSet` | 4.7 ns | 4.3 ns | 6.5 ns | 6.6 ns | 27 ns | 44 ns |
| Eclipse | `UnifiedSet` | 5.1 ns | 5.1 ns | 5.1 ns | 5.4 ns | 24 ns | 54 ns |
| Eclipse | `IntHashSet` | 4.1 ns | 4.1 ns | 7.4 ns | 6.5 ns | 25 ns | 51 ns |
| JCTools | `NonBlockingHashSet` | 7.8 ns | 7.8 ns | 7.8 ns | 9.4 ns | 57 ns | 80 ns |

