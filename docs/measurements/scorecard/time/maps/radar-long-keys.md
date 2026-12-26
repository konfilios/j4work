# Maps: radar charts, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

Where does each structure win? One radar chart per size class for hash maps with long keys. Every axis is one measured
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

![Radar chart of hash maps with long keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 12 ns | 21 ns | 80.3 B | 44.0× | gap: not thread-safe | fail-fast | 11 µs |
| JDK ConcurrentHashMap | 13 ns | 55 ns | 80.3 B | 33.3× | 2.51× | weakly consistent | 78 µs |
| j4work ObjectObjectConcurrentHashMap | 12 ns | 60 ns | 80.3 B | 33.3× | 2.57× | weakly consistent | 150 µs |
| j4work LongObjectConcurrentHashMap | 9.3 ns | 57 ns | 56.3 B | 44.0× | 2.17× | weakly consistent | 110 µs |
| fastutil Long2ObjectOpenHashMap | 9.9 ns | 21 ns | 40.4 B | 12.6× | gap: not thread-safe | gap: no documented iteration fact | 18 µs |
| Eclipse LongObjectHashMap | 6.9 ns | 23 ns | 40.3 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 18 µs |
| JCTools NonBlockingHashMapLong | 8.9 ns | 42 ns | 31 B | 1.00× | 3.99× | weakly consistent | 26 µs |

### LARGE

![Radar chart of hash maps with long keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 82 ns | 42 ns | 80 B | 10.9K× | gap: not thread-safe | fail-fast | 700 µs |
| JDK ConcurrentHashMap | 83 ns | 70 ns | 80 B | 8.19K× | 3.43× | weakly consistent | 2.9 ms |
| j4work ObjectObjectConcurrentHashMap | 86 ns | 70 ns | 80 B | 8.19K× | 3.73× | weakly consistent | 3.1 ms |
| j4work LongObjectConcurrentHashMap | 67 ns | 65 ns | 56 B | 10.9K× | 3.84× | weakly consistent | 3.4 ms |
| fastutil Long2ObjectOpenHashMap | 55 ns | 71 ns | 40 B | 3.17K× | gap: not thread-safe | gap: no documented iteration fact | 820 µs |
| Eclipse LongObjectHashMap | 41 ns | 84 ns | 40 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 720 µs |
| JCTools NonBlockingHashMapLong | 57 ns | 110 ns | 40 B | 1.00× | 3.81× | weakly consistent | 210 µs |

### HUGE

![Radar chart of hash maps with long keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 460 ns | 170 ns | 80 B | 175K× | gap: not thread-safe | fail-fast | 32 ms |
| JDK ConcurrentHashMap | 450 ns | 270 ns | 80 B | 131K× | 5.24× | weakly consistent | 68 ms |
| j4work ObjectObjectConcurrentHashMap | 460 ns | 270 ns | 80 B | 131K× | 5.06× | weakly consistent | 72 ms |
| j4work LongObjectConcurrentHashMap | 400 ns | 200 ns | 56 B | 175K× | 5.34× | weakly consistent | 78 ms |
| fastutil Long2ObjectOpenHashMap | 230 ns | 170 ns | 40 B | 50.7K× | gap: not thread-safe | gap: no documented iteration fact | 13 ms |
| Eclipse LongObjectHashMap | 260 ns | 300 ns | 40 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 11 ms |
| JCTools NonBlockingHashMapLong | 280 ns | 250 ns | 40 B | 1.00× | 5.60× | weakly consistent | 12 ms |

