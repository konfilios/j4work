# Sets: size, emptiness and iteration, object keys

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

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/structure-object-keys-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns |
| JDK | `TreeSet` | 8.3 ns | 8.2 ns | 8.3 ns | 9.3 ns | 8.0 ns | 9.2 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns |
| JDK | `ConcurrentSkipListSet` | 10 ns | 10 ns | 11 ns | 11 ns | 10 ns | 10 ns |
| j4work | `ObjectConcurrentHashSet` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns |
| fastutil | `ObjectOpenHashSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| Eclipse | `UnifiedSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| JCTools | `NonBlockingHashSet` | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/structure-object-keys-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns |
| JDK | `TreeSet` | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.7 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| JDK | `ConcurrentSkipListSet` | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns |
| j4work | `ObjectConcurrentHashSet` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| fastutil | `ObjectOpenHashSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| Eclipse | `UnifiedSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| JCTools | `NonBlockingHashSet` | 15 ns | 15 ns | 24 ns | 24 ns | 24 ns | 24 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, object keys.](figures/structure-object-keys-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 18 ns | 6.8 ns | 4.6 ns | 3.0 ns | 10 ns | 46 ns |
| JDK | `TreeSet` | 4.2 ns | 3.2 ns | 3.3 ns | 3.5 ns | 23 ns | 110 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 28 ns | 12 ns | 8.1 ns | 9.4 ns | 14 ns | 43 ns |
| JDK | `ConcurrentSkipListSet` | 4.9 ns | 2.4 ns | 2.0 ns | 1.9 ns | 12 ns | 100 ns |
| j4work | `ObjectConcurrentHashSet` | 37 ns | 15 ns | 9.6 ns | 10 ns | 15 ns | 45 ns |
| fastutil | `ObjectOpenHashSet` | 8.8 ns | 7.3 ns | 2.4 ns | 4.5 ns | 11 ns | 10 ns |
| Eclipse | `UnifiedSet` | 4.3 ns | 7.6 ns | 6.5 ns | 4.7 ns | 15 ns | 29 ns |
| JCTools | `NonBlockingHashSet` | 110 ns | 36 ns | 22 ns | 18 ns | 46 ns | 98 ns |

