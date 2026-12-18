# Sets: radar charts, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

Where does each structure win? One radar chart per size class for hash sets with int keys. Every axis is one measured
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

![Radar chart of hash sets with int keys at MEDIUM over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-medium.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 7.8 ns | 21 ns | 56.4 B | 33.3× | gap: not thread-safe | fail-fast | 11 µs |
| JDK ConcurrentHashMap.newKeySet() | 7.8 ns | 58 ns | 56.5 B | 20.8× | 4.03× | weakly consistent | 75 µs |
| j4work IntConcurrentHashSet | 4.9 ns | 50 ns | 32.3 B | 44.0× | 4.00× | weakly consistent | 110 µs |
| fastutil IntOpenHashSet | 5.8 ns | 16 ns | 8.3 B | 10.6× | gap: not thread-safe | gap: no documented iteration fact | 15 µs |
| Eclipse IntHashSet | 5.4 ns | 14 ns | 8.2 B | 17.5× | gap: not thread-safe | gap: no documented iteration fact | 28 µs |
| JCTools NonBlockingHashSet | 8.6 ns | 49 ns | 43.1 B | 1.00× | 3.95× | gap: no documented iteration fact | 36 µs |

### LARGE

![Radar chart of hash sets with int keys at LARGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-large.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 28 ns | 38 ns | 56 B | 8.19K× | gap: not thread-safe | fail-fast | 850 µs |
| JDK ConcurrentHashMap.newKeySet() | 30 ns | 64 ns | 56 B | 5.04K× | 3.58× | weakly consistent | 2.7 ms |
| j4work IntConcurrentHashSet | 14 ns | 58 ns | 32 B | 10.9K× | 2.96× | weakly consistent | 2.8 ms |
| fastutil IntOpenHashSet | 14 ns | 50 ns | 8 B | 2.62K× | gap: not thread-safe | gap: no documented iteration fact | 530 µs |
| Eclipse IntHashSet | 15 ns | 45 ns | 8 B | 4.37K× | gap: not thread-safe | gap: no documented iteration fact | 540 µs |
| JCTools NonBlockingHashSet | 43 ns | 130 ns | 40 B | 1.00× | 3.98× | gap: no documented iteration fact | 200 µs |

### HUGE

![Radar chart of hash sets with int keys at HUGE over seven dimensions; the radius is logarithmic and the best structure on each axis is on the outer edge.](figures/radar-int-keys-huge.svg)

| structure | lookup speed | update speed | bytes per entry | memory given back after removal | scaling 1 to 4 threads | iteration consistency | tail latency |
|---|--:|--:|--:|--:|--:|--:|--:|
| JDK HashSet | 130 ns | 170 ns | 56 B | 131K× | gap: not thread-safe | fail-fast | 31 ms |
| JDK ConcurrentHashMap.newKeySet() | 130 ns | 240 ns | 56 B | 80.7K× | 4.60× | weakly consistent | 73 ms |
| j4work IntConcurrentHashSet | 64 ns | 100 ns | 32 B | 175K× | 5.22× | weakly consistent | 76 ms |
| fastutil IntOpenHashSet | 33 ns | 82 ns | 8 B | 41.9K× | gap: not thread-safe | gap: no documented iteration fact | 6.9 ms |
| Eclipse IntHashSet | 38 ns | 100 ns | 8 B | 69.9K× | gap: not thread-safe | gap: no documented iteration fact | 8.9 ms |
| JCTools NonBlockingHashSet | 91 ns | 270 ns | 40 B | 1.00× | 4.51× | gap: no documented iteration fact | 1.6 ms |

