# Sets: size, emptiness and iteration, int keys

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

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/structure-int-keys-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns |
| JDK | `TreeSet` | 8.0 ns | 8.9 ns | 8.2 ns | 8.6 ns | 8.2 ns | 8.7 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns |
| JDK | `ConcurrentSkipListSet` | 11 ns | 11 ns | 10 ns | 11 ns | 10 ns | 11 ns |
| j4work | `ObjectConcurrentHashSet` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns |
| j4work | `IntConcurrentHashSet` | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns |
| j4work | `IntConcurrentSkipListSet` | 9.6 ns | 9.6 ns | 9.6 ns | 9.6 ns | 11 ns | 11 ns |
| fastutil | `ObjectOpenHashSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| fastutil | `IntOpenHashSet` | 8.0 ns | 8.0 ns | 8.4 ns | 8.2 ns | 8.2 ns | 8.1 ns |
| Eclipse | `UnifiedSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| Eclipse | `IntHashSet` | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns |
| JCTools | `NonBlockingHashSet` | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/structure-int-keys-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns |
| JDK | `TreeSet` | 2.8 ns | 2.7 ns | 2.8 ns | 2.7 ns | 2.9 ns | 2.9 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| JDK | `ConcurrentSkipListSet` | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns |
| j4work | `ObjectConcurrentHashSet` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| j4work | `IntConcurrentHashSet` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| j4work | `IntConcurrentSkipListSet` | 4.1 ns | 4.4 ns | 4.4 ns | 4.5 ns | 4.5 ns | 4.5 ns |
| fastutil | `ObjectOpenHashSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| fastutil | `IntOpenHashSet` | 2.7 ns | 3.1 ns | 2.8 ns | 2.9 ns | 2.8 ns | 2.7 ns |
| Eclipse | `UnifiedSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| Eclipse | `IntHashSet` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| JCTools | `NonBlockingHashSet` | 15 ns | 15 ns | 15 ns | 15 ns | 24 ns | 15 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, int keys.](figures/structure-int-keys-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 15 ns | 5.0 ns | 4.9 ns | 3.9 ns | 5.0 ns | 8.0 ns |
| JDK | `TreeSet` | 4.2 ns | 3.2 ns | 3.3 ns | 3.5 ns | 23 ns | 12 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 25 ns | 9.1 ns | 8.2 ns | 8.9 ns | 9.6 ns | 8.0 ns |
| JDK | `ConcurrentSkipListSet` | 4.9 ns | 2.4 ns | 2.0 ns | 1.9 ns | 12 ns | 4.7 ns |
| j4work | `ObjectConcurrentHashSet` | 24 ns | 10 ns | 9.6 ns | 9.6 ns | 11 ns | 41 ns |
| j4work | `IntConcurrentHashSet` | 16 ns | 7.0 ns | 7.1 ns | 6.7 ns | 11 ns | 34 ns |
| j4work | `IntConcurrentSkipListSet` | 2.9 ns | 2.6 ns | 2.0 ns | 1.9 ns | 11 ns | 100 ns |
| fastutil | `ObjectOpenHashSet` | 8.8 ns | 6.3 ns | 2.8 ns | 2.7 ns | 11 ns | 11 ns |
| fastutil | `IntOpenHashSet` | 10 ns | 6.8 ns | 2.8 ns | 2.8 ns | 11 ns | 11 ns |
| Eclipse | `UnifiedSet` | 30 ns | 6.1 ns | 4.5 ns | 4.5 ns | 6.2 ns | 22 ns |
| Eclipse | `IntHashSet` | 27 ns | 11 ns | 5.9 ns | 3.9 ns | 11 ns | 11 ns |
| JCTools | `NonBlockingHashSet` | 110 ns | 34 ns | 16 ns | 16 ns | 34 ns | 71 ns |

