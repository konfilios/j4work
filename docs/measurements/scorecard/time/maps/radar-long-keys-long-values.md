# Maps: radar charts, long keys, long values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: long values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

Where does each structure win? One radar chart per size class for hash maps with long keys and long values. Every axis
is one measured cell (or a quoted fact) scaled against the **best structure on the chart**: the outer edge is the best,
and the **radius is logarithmic**, falling with how many times worse a structure is, to the centre at a hundred times
worse, the same on every axis (a value beyond that sits at the centre with a ring round its marker). An axis that was
not measured for a structure is a gap: its outline is open there and the legend says which axes. The ordering of the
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

![Radar chart of hash maps with long keys and long values at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-long-values-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 16 ns | 54 ns | 88.3 B | 33.3× | 2.78× | weakly consistent | 75 µs |
| j4work LongLongConcurrentHashMap | 7.6 ns | 51 ns | 48.3 B | 44.0× | 2.05× | weakly consistent | 82 µs |
| fastutil Long2LongOpenHashMap | 8.0 ns | 20 ns | 32.5 B | 13.2× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |
| Eclipse LongLongHashMap | 4.7 ns | 23 ns | 32.2 B | 27.1× | gap: not thread-safe | gap: no documented iteration fact | 18 µs |

### LARGE

![Radar chart of hash maps with long keys and long values at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-long-values-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 140 ns | 68 ns | 88 B | 8.19K× | 3.94× | weakly consistent | 2.9 ms |
| j4work LongLongConcurrentHashMap | 53 ns | 63 ns | 48 B | 10.9K× | 4.59× | weakly consistent | 3.3 ms |
| fastutil Long2LongOpenHashMap | 41 ns | 68 ns | 32 B | 3.32K× | gap: not thread-safe | gap: no documented iteration fact | 900 µs |
| Eclipse LongLongHashMap | 24 ns | 91 ns | 32 B | 6.90K× | gap: not thread-safe | gap: no documented iteration fact | 670 µs |

### HUGE

![Radar chart of hash maps with long keys and long values at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-long-keys-long-values-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 480 ns | 270 ns | 88 B | 131K× | 4.49× | weakly consistent | 73 ms |
| j4work LongLongConcurrentHashMap | 290 ns | 190 ns | 48 B | 175K× | 5.51× | weakly consistent | 75 ms |
| fastutil Long2LongOpenHashMap | 180 ns | 160 ns | 32 B | 53.1K× | gap: not thread-safe | gap: no documented iteration fact | 12 ms |
| Eclipse LongLongHashMap | 160 ns | 270 ns | 32 B | 110K× | gap: not thread-safe | gap: no documented iteration fact | 9.8 ms |

