# Maps: radar charts, long keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

Where does each structure win? One radar chart per size class for hash maps with long keys and int values. Every axis is
one measured cell (or a quoted fact) scaled against the **best structure on the chart**: the outer edge is the best, and
the **radius is logarithmic**, falling with how many times worse a structure is, to the centre at a hundred times worse,
the same on every axis (a value beyond that sits at the centre with a ring round its marker). An axis that was not
measured for a structure is a gap: its outline is open there and the legend says which axes. The ordering of the
iteration-consistency rings (snapshot, then weakly consistent, then fail-fast) is a judgement made for concurrent use,
not a measurement.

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

![Radar chart of hash maps with long keys and int values at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-int-values-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 13 ns | 53 ns | 80.3 B | 33.3× | 2.47× | weakly consistent | 75 µs |
| j4work LongIntConcurrentHashMap | 7.6 ns | 51 ns | 40.3 B | 44.0× | 1.88× | weakly consistent | 81 µs |
| fastutil Long2IntOpenHashMap | 8.1 ns | 20 ns | 24.4 B | 12.6× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |
| Eclipse LongIntHashMap | 4.6 ns | 21 ns | 24.3 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |

### LARGE

![Radar chart of hash maps with long keys and int values at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-int-values-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 99 ns | 70 ns | 80 B | 8.19K× | 4.52× | weakly consistent | 2.8 ms |
| j4work LongIntConcurrentHashMap | 48 ns | 60 ns | 40 B | 10.9K× | 4.29× | weakly consistent | 3.0 ms |
| fastutil Long2IntOpenHashMap | 37 ns | 65 ns | 24 B | 3.17K× | gap: not thread-safe | gap: no documented iteration fact | 800 µs |
| Eclipse LongIntHashMap | 26 ns | 68 ns | 24 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 660 µs |

### HUGE

![Radar chart of hash maps with long keys and int values at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-int-values-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 470 ns | 290 ns | 80 B | 131K× | 5.19× | weakly consistent | 67 ms |
| j4work LongIntConcurrentHashMap | 280 ns | 180 ns | 40 B | 175K× | 5.29× | weakly consistent | 73 ms |
| fastutil Long2IntOpenHashMap | 160 ns | 160 ns | 24 B | 50.7K× | gap: not thread-safe | gap: no documented iteration fact | 11 ms |
| Eclipse LongIntHashMap | 150 ns | 250 ns | 24 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 9.8 ms |

