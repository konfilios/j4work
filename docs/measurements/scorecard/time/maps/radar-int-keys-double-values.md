# Maps: radar charts, int keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

Where does each structure win? One radar chart per size class for hash maps with int keys and double values. Every axis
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

![Radar chart of hash maps with int keys and double values at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-double-values-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 16 ns | 58 ns | 80.3 B | 33.3× | 2.53× | weakly consistent | 77 µs |
| j4work IntDoubleConcurrentHashMap | 9.9 ns | 51 ns | 40.3 B | 44.0× | 2.18× | weakly consistent | 83 µs |
| fastutil Int2DoubleOpenHashMap | 9.3 ns | 19 ns | 24.5 B | 12.4× | gap: not thread-safe | gap: no documented iteration fact | 16 µs |
| Eclipse IntDoubleHashMap | 7.4 ns | 24 ns | 24.3 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 17 µs |

### LARGE

![Radar chart of hash maps with int keys and double values at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-double-values-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 110 ns | 69 ns | 80 B | 8.19K× | 3.60× | weakly consistent | 2.9 ms |
| j4work IntDoubleConcurrentHashMap | 45 ns | 61 ns | 40 B | 10.9K× | 4.05× | weakly consistent | 3.0 ms |
| fastutil Int2DoubleOpenHashMap | 35 ns | 60 ns | 24 B | 3.12K× | gap: not thread-safe | gap: no documented iteration fact | 680 µs |
| Eclipse IntDoubleHashMap | 29 ns | 62 ns | 24 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 580 µs |

### HUGE

![Radar chart of hash maps with int keys and double values at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-double-values-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 480 ns | 260 ns | 80 B | 131K× | 5.36× | weakly consistent | 68 ms |
| j4work IntDoubleConcurrentHashMap | 220 ns | 150 ns | 40 B | 175K× | 4.57× | weakly consistent | 75 ms |
| fastutil Int2DoubleOpenHashMap | 150 ns | 130 ns | 24 B | 49.9K× | gap: not thread-safe | gap: no documented iteration fact | 9.2 ms |
| Eclipse IntDoubleHashMap | 130 ns | 210 ns | 24 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 8.6 ms |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

