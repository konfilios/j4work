# Maps: radar charts, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

Where does each structure win? One radar chart per size class for hash maps with object keys. Every axis is one measured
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

![Radar chart of hash maps with object keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 16 ns | 27 ns | 40.3 B | 44.0× | gap: not thread-safe | fail-fast | 17 µs |
| JDK ConcurrentHashMap | 15 ns | 71 ns | 40.3 B | 33.3× | 2.51× | weakly consistent | 71 µs |
| j4work ObjectObjectConcurrentHashMap | 14 ns | 74 ns | 40.3 B | 33.3× | 2.73× | weakly consistent | 130 µs |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 16 ns | 73 ns | 40.3 B | 33.3× | 2.89× | weakly consistent | 100 µs |
| fastutil Object2ObjectOpenHashMap | 11 ns | 34 ns | 16.4 B | 11.4× | gap: not thread-safe | gap: no documented iteration fact | 23 µs |
| Eclipse UnifiedMap | 12 ns | 32 ns | 17.9 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 24 µs |
| JCTools NonBlockingHashMap | 13 ns | 49 ns | 50.8 B | 1.00× | 4.13× | weakly consistent | 45 µs |
| Scala TrieMap | 30 ns | 190 ns | 48.9 B | 1.00× | 2.53× | snapshot | 10 µs |

### LARGE

![Radar chart of hash maps with object keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 120 ns | 81 ns | 40 B | 10.9K× | gap: not thread-safe | fail-fast | 4.2 ms |
| JDK ConcurrentHashMap | 130 ns | 110 ns | 40 B | 8.19K× | 4.52× | weakly consistent | 2.5 ms |
| j4work ObjectObjectConcurrentHashMap | 140 ns | 120 ns | 40 B | 8.19K× | 4.32× | weakly consistent | 3.2 ms |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 140 ns | 110 ns | 40 B | 8.19K× | 3.80× | weakly consistent | 2.9 ms |
| fastutil Object2ObjectOpenHashMap | 80 ns | 200 ns | 16 B | 2.85K× | gap: not thread-safe | gap: no documented iteration fact | 6.3 ms |
| Eclipse UnifiedMap | 81 ns | 150 ns | 21.1 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 3.0 ms |
| JCTools NonBlockingHashMap | 83 ns | 210 ns | 48 B | 1.00× | 3.12× | weakly consistent | 200 µs |
| Scala TrieMap | 340 ns | 500 ns | 56.2 B | 1.00× | 3.65× | snapshot | 18 µs |

### HUGE

![Radar chart of hash maps with object keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 530 ns | 290 ns | 40 B | 175K× | gap: not thread-safe | fail-fast | 45 ms |
| JDK ConcurrentHashMap | 520 ns | 330 ns | 40 B | 131K× | 4.97× | weakly consistent | 82 ms |
| j4work ObjectObjectConcurrentHashMap | 520 ns | 320 ns | 40 B | 131K× | 4.68× | weakly consistent | 87 ms |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 510 ns | 330 ns | 40 B | 131K× | 4.77× | weakly consistent | 90 ms |
| fastutil Object2ObjectOpenHashMap | 390 ns | 410 ns | 16 B | 45.6K× | gap: not thread-safe | gap: no documented iteration fact | 67 ms |
| Eclipse UnifiedMap | 440 ns | 270 ns | 22.1 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 110 ms |
| JCTools NonBlockingHashMap | 380 ns | 370 ns | 24 B | 1.00× | 4.43× | weakly consistent | 1.6 ms |
| Scala TrieMap | 680 ns | 800 ns | 53.9 B | 1.00× | 4.44× | snapshot | 33 ms |

