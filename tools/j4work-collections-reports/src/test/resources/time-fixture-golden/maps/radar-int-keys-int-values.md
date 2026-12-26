# Maps: radar charts, int keys, int values

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

Where does each structure win? One radar chart per size class for hash maps with int keys and int values. Every axis is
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

![Radar chart of hash maps with int keys and int values at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-int-values-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 20 ns | 78 ns | 72.3 B | 33.3× | 2.41× | weakly consistent | 610 ns |
| j4work IntIntConcurrentHashMap | 21 ns | 81 ns | 40.3 B | 44.0× | 2.38× | weakly consistent | 630 ns |
| fastutil Int2IntOpenHashMap | 40 ns | 160 ns | 16.4 B | 11.4× | gap: not thread-safe | gap: no documented iteration fact | 7.4 µs |
| Eclipse IntIntHashMap | 37 ns | 150 ns | 16.2 B | 23.5× | gap: not thread-safe | gap: no documented iteration fact | 6.9 µs |

### LARGE

![Radar chart of hash maps with int keys and int values at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-int-values-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 30 ns | 120 ns | 72 B | 8.19K× | 2.41× | weakly consistent | 160 µs |
| j4work IntIntConcurrentHashMap | 31 ns | 120 ns | 40 B | 10.9K× | 2.38× | weakly consistent | 160 µs |
| fastutil Int2IntOpenHashMap | 60 ns | 240 ns | 16 B | 2.85K× | gap: not thread-safe | gap: no documented iteration fact | 1.9 ms |
| Eclipse IntIntHashMap | 56 ns | 220 ns | 16 B | 5.96K× | gap: not thread-safe | gap: no documented iteration fact | 1.8 ms |

### HUGE

![Radar chart of hash maps with int keys and int values at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-int-values-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK ConcurrentHashMap | 55 ns | 220 ns | 72 B | 131K× | 2.41× | weakly consistent | 2.5 ms |
| j4work IntIntConcurrentHashMap | 57 ns | 220 ns | 40 B | 175K× | 2.38× | weakly consistent | 2.6 ms |
| fastutil Int2IntOpenHashMap | 110 ns | 440 ns | 16 B | 45.6K× | gap: not thread-safe | gap: no documented iteration fact | 30 ms |
| Eclipse IntIntHashMap | 100 ns | 410 ns | 16 B | 95.3K× | gap: not thread-safe | gap: no documented iteration fact | 28 ms |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

