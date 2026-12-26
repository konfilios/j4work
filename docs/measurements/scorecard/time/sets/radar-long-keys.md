# Sets: radar charts, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

Where does each structure win? One radar chart per size class for hash sets with long keys. Every axis is one measured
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

![Radar chart of hash sets with long keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 7.8 ns | 22 ns | 64.4 B | 33.3× | gap: not thread-safe | fail-fast | 11 µs |
| JDK ConcurrentHashMap.newKeySet() | 8.0 ns | 55 ns | 64.5 B | 20.8× | 3.97× | weakly consistent | 84 µs |
| j4work LongConcurrentHashSet | 4.9 ns | 50 ns | 40.3 B | 44.0× | 3.99× | weakly consistent | 100 µs |
| fastutil LongOpenHashSet | 6.1 ns | 16 ns | 16.3 B | 12.7× | gap: not thread-safe | gap: no documented iteration fact | 15 µs |
| Eclipse LongHashSet | 7.0 ns | 15 ns | 16.2 B | 22.6× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |
| JCTools NonBlockingHashSet | 9.1 ns | 48 ns | 51.1 B | 1.00× | 3.96× | gap: no documented iteration fact | 38 µs |

### LARGE

![Radar chart of hash sets with long keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 35 ns | 45 ns | 64 B | 8.19K× | gap: not thread-safe | fail-fast | 660 µs |
| JDK ConcurrentHashMap.newKeySet() | 34 ns | 66 ns | 64 B | 5.04K× | 3.70× | weakly consistent | 2.9 ms |
| j4work LongConcurrentHashSet | 16 ns | 58 ns | 40 B | 10.9K× | 4.06× | weakly consistent | 3.3 ms |
| fastutil LongOpenHashSet | 15 ns | 50 ns | 16 B | 3.20K× | gap: not thread-safe | gap: no documented iteration fact | 650 µs |
| Eclipse LongHashSet | 17 ns | 50 ns | 16 B | 5.70K× | gap: not thread-safe | gap: no documented iteration fact | 630 µs |
| JCTools NonBlockingHashSet | 50 ns | 150 ns | 48 B | 1.00× | 4.03× | gap: no documented iteration fact | 200 µs |

### HUGE

![Radar chart of hash sets with long keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 130 ns | 170 ns | 64 B | 131K× | gap: not thread-safe | fail-fast | 27 ms |
| JDK ConcurrentHashMap.newKeySet() | 130 ns | 240 ns | 64 B | 80.7K× | 4.38× | weakly consistent | 68 ms |
| j4work LongConcurrentHashSet | 77 ns | 160 ns | 40 B | 175K× | 4.95× | weakly consistent | 72 ms |
| fastutil LongOpenHashSet | 46 ns | 120 ns | 16 B | 51.2K× | gap: not thread-safe | gap: no documented iteration fact | 8.5 ms |
| Eclipse LongHashSet | 67 ns | 140 ns | 16 B | 91.2K× | gap: not thread-safe | gap: no documented iteration fact | 10 ms |
| JCTools NonBlockingHashSet | 100 ns | 300 ns | 48 B | 1.00× | 4.72× | gap: no documented iteration fact | 1.6 ms |

