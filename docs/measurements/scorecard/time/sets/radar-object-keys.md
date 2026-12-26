# Sets: radar charts, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

Where does each structure win? One radar chart per size class for hash sets with object keys. Every axis is one measured
cell (or a quoted fact) scaled against the **best structure on the chart**: the outer edge is the best, and the **radius
is logarithmic**, falling with how many times worse a structure is, to the centre at a hundred times worse, the same on
every axis (a value beyond that sits at the centre with a ring round its marker). An axis that was not measured for a
structure is a gap: its outline is open there and the legend says which axes. The ordering of the iteration-consistency
rings (snapshot, then weakly consistent, then fail-fast) is a judgement made for concurrent use, not a measurement.

| axis | what it reads |
|---|---|
| lookup speed | the time of a lookup of a present key, one thread: getHit for maps, containsHit for sets, nanoseconds per operation |
| update speed | the time of an insert of an absent key followed by its removal, one thread (putNewChurn), nanoseconds per pair |
| bytes per entry | structure bytes (object keys) or total bytes (int and long keys) of the container at the size class, divided by its entries, default header model |
| memory given back after removal | structure bytes after clear() from the size class, as a multiple of the same structure's bytes when empty (1 is everything given back) |
| scaling 1 to 4 threads | four times the one-thread time of the mixed operation (nine lookups to one write) divided by its four-thread time: 4 is perfect, below 1 is slower in total |
| iteration consistency | what an iterator promises when its container is modified: snapshot, weakly consistent or fail-fast (a tested or quoted fact, three rings) |
| tail latency | the slowest put while the container grows from empty to the size class, the median over the recorded runs of each run's maximum, nanoseconds |

### MEDIUM

![Radar chart of hash sets with object keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 10 ns | 28 ns | 40.4 B | 33.3× | gap: not thread-safe | fail-fast | 16 µs |
| JDK ConcurrentHashMap.newKeySet() | 9.6 ns | 70 ns | 40.5 B | 20.8× | 3.71× | weakly consistent | 72 µs |
| j4work ObjectConcurrentHashSet | 5.4 ns | 64 ns | 32.3 B | 44.0× | 3.29× | weakly consistent | 110 µs |
| fastutil ObjectOpenHashSet | 6.5 ns | 28 ns | 8.3 B | 10.6× | gap: not thread-safe | gap: no documented iteration fact | 19 µs |
| Eclipse UnifiedSet | 6.8 ns | 27 ns | 9.8 B | 18.7× | gap: not thread-safe | gap: no documented iteration fact | 21 µs |
| JCTools NonBlockingHashSet | 12 ns | 50 ns | 51.1 B | 1.00× | 3.97× | gap: no documented iteration fact | 29 µs |

### LARGE

![Radar chart of hash sets with object keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 49 ns | 86 ns | 40 B | 8.19K× | gap: not thread-safe | fail-fast | 1.2 ms |
| JDK ConcurrentHashMap.newKeySet() | 55 ns | 110 ns | 40 B | 5.04K× | 4.04× | weakly consistent | 2.6 ms |
| j4work ObjectConcurrentHashSet | 41 ns | 100 ns | 32 B | 10.9K× | 4.76× | weakly consistent | 2.8 ms |
| fastutil ObjectOpenHashSet | 30 ns | 160 ns | 8 B | 2.62K× | gap: not thread-safe | gap: no documented iteration fact | 960 µs |
| Eclipse UnifiedSet | 34 ns | 110 ns | 12.8 B | 4.68K× | gap: not thread-safe | gap: no documented iteration fact | 1.6 ms |
| JCTools NonBlockingHashSet | 42 ns | 200 ns | 48 B | 1.00× | 3.40× | gap: no documented iteration fact | 200 µs |

### HUGE

![Radar chart of hash sets with object keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 150 ns | 290 ns | 40 B | 131K× | gap: not thread-safe | fail-fast | 43 ms |
| JDK ConcurrentHashMap.newKeySet() | 150 ns | 340 ns | 40 B | 80.7K× | 4.35× | weakly consistent | 75 ms |
| j4work ObjectConcurrentHashSet | 120 ns | 310 ns | 32 B | 175K× | 4.37× | weakly consistent | 89 ms |
| fastutil ObjectOpenHashSet | 93 ns | 360 ns | 8 B | 41.9K× | gap: not thread-safe | gap: no documented iteration fact | 35 ms |
| Eclipse UnifiedSet | 140 ns | 250 ns | 13.7 B | 74.9K× | gap: not thread-safe | gap: no documented iteration fact | 85 ms |
| JCTools NonBlockingHashSet | 120 ns | 490 ns | 24 B | 1.00× | 4.69× | gap: no documented iteration fact | 1.7 ms |

