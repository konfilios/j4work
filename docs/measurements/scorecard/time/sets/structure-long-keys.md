# Sets: size, emptiness and iteration, long keys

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

### size (B9)

![Scaling chart of size: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/structure-long-keys-size.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns | 7.7 ns |
| JDK | `TreeSet` | 8.1 ns | 8.3 ns | 8.3 ns | 8.9 ns | 8.3 ns | 8.1 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns | 8.0 ns |
| JDK | `ConcurrentSkipListSet` | 11 ns | 10 ns | 10 ns | 11 ns | 10 ns | 11 ns |
| j4work | `ObjectConcurrentHashSet` | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns | 7.0 ns |
| j4work | `LongConcurrentHashSet` | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns |
| j4work | `LongConcurrentSkipListSet` | 9.7 ns | 9.6 ns | 9.6 ns | 9.7 ns | 11 ns | 11 ns |
| fastutil | `ObjectOpenHashSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| fastutil | `LongOpenHashSet` | 8.2 ns | 8.2 ns | 8.1 ns | 8.1 ns | 8.0 ns | 8.1 ns |
| Eclipse | `UnifiedSet` | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns | 6.4 ns |
| Eclipse | `LongHashSet` | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns | 8.4 ns |
| JCTools | `NonBlockingHashSet` | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns | 21 ns |

### isEmpty (B10)

![Scaling chart of isEmpty: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/structure-long-keys-is-empty.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns | 2.4 ns |
| JDK | `TreeSet` | 3.1 ns | 2.8 ns | 2.7 ns | 2.7 ns | 2.7 ns | 2.8 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.8 ns |
| JDK | `ConcurrentSkipListSet` | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns | 4.0 ns |
| j4work | `ObjectConcurrentHashSet` | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns | 2.6 ns |
| j4work | `LongConcurrentHashSet` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| j4work | `LongConcurrentSkipListSet` | 4.1 ns | 4.4 ns | 4.4 ns | 4.5 ns | 4.5 ns | 4.5 ns |
| fastutil | `ObjectOpenHashSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| fastutil | `LongOpenHashSet` | 2.8 ns | 2.7 ns | 2.8 ns | 2.7 ns | 2.8 ns | 2.7 ns |
| Eclipse | `UnifiedSet` | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns | 2.2 ns |
| Eclipse | `LongHashSet` | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns | 3.0 ns |
| JCTools | `NonBlockingHashSet` | 15 ns | 15 ns | 15 ns | 15 ns | 15 ns | 15 ns |

### iterateKeys (B12)

![Scaling chart of iterateKeys: time in nanoseconds against the number of entries on logarithmic axes, one line per set structure, long keys.](figures/structure-long-keys-iterate-keys.svg)

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 15 ns | 5.0 ns | 4.9 ns | 3.9 ns | 4.6 ns | 7.8 ns |
| JDK | `TreeSet` | 4.2 ns | 3.4 ns | 3.3 ns | 3.5 ns | 23 ns | 12 ns |
| JDK | `ConcurrentHashMap.newKeySet()` | 25 ns | 9.2 ns | 8.4 ns | 8.8 ns | 9.4 ns | 8.0 ns |
| JDK | `ConcurrentSkipListSet` | 4.9 ns | 2.4 ns | 2.0 ns | 1.9 ns | 12 ns | 4.7 ns |
| j4work | `ObjectConcurrentHashSet` | 24 ns | 10 ns | 9.6 ns | 9.6 ns | 10 ns | 8.5 ns |
| j4work | `LongConcurrentHashSet` | 16 ns | 7.0 ns | 7.2 ns | 6.6 ns | 11 ns | 35 ns |
| j4work | `LongConcurrentSkipListSet` | 2.9 ns | 2.6 ns | 2.0 ns | 1.9 ns | 11 ns | 98 ns |
| fastutil | `ObjectOpenHashSet` | 8.8 ns | 6.1 ns | 2.8 ns | 2.6 ns | 10 ns | 11 ns |
| fastutil | `LongOpenHashSet` | 15 ns | 8.1 ns | 4.5 ns | 7.4 ns | 11 ns | 12 ns |
| Eclipse | `UnifiedSet` | 30 ns | 6.1 ns | 4.5 ns | 4.5 ns | 6.2 ns | 22 ns |
| Eclipse | `LongHashSet` | 34 ns | 14 ns | 5.6 ns | 4.0 ns | 11 ns | 12 ns |
| JCTools | `NonBlockingHashSet` | 110 ns | 34 ns | 16 ns | 15 ns | 32 ns | 74 ns |

