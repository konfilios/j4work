# Maps: radar charts, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

Where does each structure win? One radar chart per size class for hash maps with int keys. Every axis is one measured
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

![Radar chart of hash maps with int keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 11 ns | 21 ns | 72.3 B | 44.0× | gap: not thread-safe | fail-fast | 12 µs |
| JDK ConcurrentHashMap | 11 ns | 57 ns | 72.3 B | 33.3× | 2.33× | weakly consistent | 77 µs |
| j4work ObjectObjectConcurrentHashMap | 11 ns | 59 ns | 72.3 B | 33.3× | 2.40× | weakly consistent | 100 µs |
| j4work IntObjectConcurrentHashMap | 8.7 ns | 60 ns | 56.3 B | 44.0× | 2.16× | weakly consistent | 130 µs |
| fastutil Int2ObjectOpenHashMap | 7.8 ns | 21 ns | 32.4 B | 11.4× | gap: not thread-safe | gap: no documented iteration fact | 18 µs |
| Eclipse IntObjectHashMap | 7.5 ns | 25 ns | 32.3 B | 20.8× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |
| JCTools NonBlockingHashMap | 11 ns | 48 ns | 58.8 B | 1.00× | 3.98× | weakly consistent | 31 µs |

### LARGE

![Radar chart of hash maps with int keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 83 ns | 42 ns | 72 B | 10.9K× | gap: not thread-safe | fail-fast | 860 µs |
| JDK ConcurrentHashMap | 79 ns | 65 ns | 72 B | 8.19K× | 3.39× | weakly consistent | 2.9 ms |
| j4work ObjectObjectConcurrentHashMap | 100 ns | 69 ns | 72 B | 8.19K× | 3.46× | weakly consistent | 3.2 ms |
| j4work IntObjectConcurrentHashMap | 63 ns | 64 ns | 56 B | 10.9K× | 3.35× | weakly consistent | 3.3 ms |
| fastutil Int2ObjectOpenHashMap | 47 ns | 59 ns | 32 B | 2.85K× | gap: not thread-safe | gap: no documented iteration fact | 4.0 ms |
| Eclipse IntObjectHashMap | 38 ns | 66 ns | 32 B | 5.24K× | gap: not thread-safe | gap: no documented iteration fact | 670 µs |
| JCTools NonBlockingHashMap | 78 ns | 150 ns | 56 B | 1.00× | 4.32× | weakly consistent | 200 µs |

### HUGE

![Radar chart of hash maps with int keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashMap | 440 ns | 170 ns | 72 B | 175K× | gap: not thread-safe | fail-fast | 31 ms |
| JDK ConcurrentHashMap | 460 ns | 270 ns | 72 B | 131K× | 5.35× | weakly consistent | 75 ms |
| j4work ObjectObjectConcurrentHashMap | 460 ns | 250 ns | 72 B | 131K× | 5.32× | weakly consistent | 77 ms |
| j4work IntObjectConcurrentHashMap | 340 ns | 130 ns | 56 B | 175K× | 5.03× | weakly consistent | 79 ms |
| fastutil Int2ObjectOpenHashMap | 210 ns | 130 ns | 32 B | 45.6K× | gap: not thread-safe | gap: no documented iteration fact | 14 ms |
| Eclipse IntObjectHashMap | 210 ns | 230 ns | 32 B | 83.9K× | gap: not thread-safe | gap: no documented iteration fact | 11 ms |
| JCTools NonBlockingHashMap | 220 ns | 300 ns | 56 B | 1.00× | 4.95× | weakly consistent | 1.6 ms |

