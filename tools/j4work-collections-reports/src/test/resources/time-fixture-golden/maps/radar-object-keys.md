# Maps: radar charts, object keys

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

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
| JDK HashMap | 17 ns | 67 ns | 40.3 B | 44.0× | gap: not thread-safe | fail-fast | 3.1 µs |
| JDK ConcurrentHashMap | 20 ns | 78 ns | 40.3 B | 33.3× | 2.41× | weakly consistent | 610 ns |
| j4work ObjectObjectConcurrentHashMap | 43 ns | 170 ns | 40.3 B | 33.3× | 1.93× | weakly consistent | 1.3 µs |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 41 ns | 160 ns | 40.3 B | 33.3× | 1.96× | weakly consistent | 1.2 µs |
| fastutil Object2ObjectOpenHashMap | 45 ns | 180 ns | 16.4 B | 11.4× | gap: not thread-safe | gap: no documented iteration fact | 8.2 µs |
| Eclipse UnifiedMap | 42 ns | 160 ns | 17.9 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 7.6 µs |
| JCTools NonBlockingHashMap | 25 ns | 97 ns | 50.8 B | 1.00× | 2.29× | weakly consistent | 750 ns |
| Scala TrieMap | 28 ns | 110 ns | 48.9 B | 1.00× | 2.21× | snapshot | 5.1 µs |

### LARGE

![Radar chart of hash maps with object keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 25 ns | 99 ns | 40 B | 10.9K× | gap: not thread-safe | fail-fast | 790 µs |
| JDK ConcurrentHashMap | 30 ns | 120 ns | 40 B | 8.19K× | 2.41× | weakly consistent | 160 µs |
| j4work ObjectObjectConcurrentHashMap | 64 ns | 250 ns | 40 B | 8.19K× | 1.93× | weakly consistent | 330 µs |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 61 ns | 240 ns | 40 B | 8.19K× | 1.96× | weakly consistent | 320 µs |
| fastutil Object2ObjectOpenHashMap | 67 ns | 260 ns | 16 B | 2.85K× | gap: not thread-safe | gap: no documented iteration fact | 2.1 ms |
| Eclipse UnifiedMap | 62 ns | 240 ns | 21.1 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 1.9 ms |
| JCTools NonBlockingHashMap | 37 ns | 140 ns | 48 B | 1.00× | 2.29× | weakly consistent | 190 µs |
| Scala TrieMap | 41 ns | 160 ns | 56.2 B | 1.00× | 2.21× | snapshot | 1.3 ms |

### HUGE

![Radar chart of hash maps with object keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-object-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 47 ns | 180 ns | 40 B | 175K× | gap: not thread-safe | fail-fast | 13 ms |
| JDK ConcurrentHashMap | 55 ns | 220 ns | 40 B | 131K× | 2.41× | weakly consistent | 2.5 ms |
| j4work ObjectObjectConcurrentHashMap | 120 ns | 460 ns | 40 B | 131K× | 1.93× | weakly consistent | 5.3 ms |
| j4work ObjectObjectConcurrentHashMap(SMALL) | 110 ns | 440 ns | 40 B | 131K× | 1.96× | weakly consistent | 5.1 ms |
| fastutil Object2ObjectOpenHashMap | 120 ns | gap: out-of-memory | 16 B | 45.6K× | gap: not thread-safe | gap: no documented iteration fact | 34 ms |
| Eclipse UnifiedMap | 110 ns | 450 ns | 22.1 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 31 ms |
| JCTools NonBlockingHashMap | 68 ns | 270 ns | 24 B | 1.00× | 2.29× | weakly consistent | 3.1 ms |
| Scala TrieMap | 77 ns | 300 ns | 53.9 B | 1.00× | 2.21× | snapshot | 21 ms |

