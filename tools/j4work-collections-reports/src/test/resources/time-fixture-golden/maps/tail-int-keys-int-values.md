# Maps: tail latency, int keys, int values

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How bad is the worst put while a container grows, and the slow tail of a lookup and of an insert and remove? JMH's
`SampleTime` mode times only a random subset of the invocations (a local run kept about 10^5 samples of some 10^7
invocations), so it cannot see an event that happens once in some 10^5 puts, such as a table resize. These cells come
from a recorder that times **every** operation of a run with `System.nanoTime()`, in a JVM of its own per cell, and
reports per run the percentiles, the slowest operation and its number: a resize is a maximum at a put number near three
quarters of a power of two. It is closed-loop (one operation at a time), so it reports the **service time** of one
operation, not the response time an open-loop client would see when a stall delays the requests queued behind it.
Collector pauses are part of a structure's tail and are counted, not removed. Every figure in the tables below is the
median over the recorded runs of that statistic of each run (the median of the runs' p50, of their p99, of their p99.9
and of their slowest operation), so the columns of a row are independent medians and none is read from one run.

### Growing to MEDIUM

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 29 ns | 87 ns | 220 ns | 650 ns | 610 ns | 195 | 0 |
| JDK | `ConcurrentSkipListMap` | 30 ns | 91 ns | 230 ns | 680 ns | 3.3 µs | 195 | 0 |
| j4work | `IntIntConcurrentHashMap` | 30 ns | 91 ns | 230 ns | 680 ns | 630 ns | 195 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 24 ns | 72 ns | 180 ns | 540 ns | 2.6 µs | 195 | 0 |
| fastutil | `Int2IntOpenHashMap` | 59 ns | 180 ns | 440 ns | 1.3 µs | 7.4 µs | 195 | 0 |
| Eclipse | `IntIntHashMap` | 55 ns | 160 ns | 410 ns | 1.2 µs | 6.9 µs | 195 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 29 ns | 87 ns | 220 ns | 650 ns | 160 µs | 49155 | 0 |
| JDK | `ConcurrentSkipListMap` | 30 ns | 91 ns | 230 ns | 680 ns | 3.3 µs | 49155 | 0 |
| j4work | `IntIntConcurrentHashMap` | 30 ns | 91 ns | 230 ns | 680 ns | 160 µs | 49155 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 24 ns | 72 ns | 180 ns | 540 ns | 2.6 µs | 49155 | 0 |
| fastutil | `Int2IntOpenHashMap` | 59 ns | 180 ns | 440 ns | 1.3 µs | 1.9 ms | 49155 | 0 |
| Eclipse | `IntIntHashMap` | 55 ns | 160 ns | 410 ns | 1.2 µs | 1.8 ms | 49155 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 29 ns | 87 ns | 220 ns | 650 ns | 2.5 ms | 786435 | 0 |
| JDK | `ConcurrentSkipListMap` | 30 ns | 91 ns | 230 ns | 680 ns | 3.3 µs | 786435 | 0 |
| j4work | `IntIntConcurrentHashMap` | 30 ns | 91 ns | 230 ns | 680 ns | 2.6 ms | 786435 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 24 ns | 72 ns | 180 ns | 540 ns | 2.6 µs | 786435 | 0 |
| fastutil | `Int2IntOpenHashMap` | 59 ns | 180 ns | 440 ns | 1.3 µs | 30 ms | 786435 | 0 |
| Eclipse | `IntIntHashMap` | 55 ns | 160 ns | 410 ns | 1.2 µs | 28 ms | 786435 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 29 ns | 87 ns | 110 ns | 160 µs |
| JDK | `ConcurrentHashMap` | HUGE | 29 ns | 87 ns | 110 ns | 2.5 ms |
| JDK | `ConcurrentSkipListMap` | LARGE | 30 ns | 91 ns | 120 ns | 3.3 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 30 ns | 91 ns | 120 ns | 3.3 µs |
| j4work | `IntIntConcurrentHashMap` | LARGE | 30 ns | 91 ns | 120 ns | 160 µs |
| j4work | `IntIntConcurrentHashMap` | HUGE | 30 ns | 91 ns | 120 ns | 2.6 ms |
| j4work | `IntIntConcurrentSkipListMap` | LARGE | 24 ns | 72 ns | 94 ns | 2.6 µs |
| j4work | `IntIntConcurrentSkipListMap` | HUGE | 24 ns | 72 ns | 94 ns | 2.6 µs |
| fastutil | `Int2IntOpenHashMap` | LARGE | 59 ns | 180 ns | 220 ns | 1.9 ms |
| fastutil | `Int2IntOpenHashMap` | HUGE | 59 ns | 180 ns | 220 ns | 30 ms |
| Eclipse | `IntIntHashMap` | LARGE | 55 ns | 160 ns | 210 ns | 1.8 ms |
| Eclipse | `IntIntHashMap` | HUGE | 55 ns | 160 ns | 210 ns | 28 ms |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 29 ns | 87 ns | 110 ns | 160 µs |
| JDK | `ConcurrentHashMap` | HUGE | 29 ns | 87 ns | 110 ns | 2.5 ms |
| JDK | `ConcurrentSkipListMap` | LARGE | 30 ns | 91 ns | 120 ns | 3.3 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 30 ns | 91 ns | 120 ns | 3.3 µs |
| j4work | `IntIntConcurrentHashMap` | LARGE | 30 ns | 91 ns | 120 ns | 160 µs |
| j4work | `IntIntConcurrentHashMap` | HUGE | 30 ns | 91 ns | 120 ns | 2.6 ms |
| j4work | `IntIntConcurrentSkipListMap` | LARGE | 24 ns | 72 ns | 94 ns | 2.6 µs |
| j4work | `IntIntConcurrentSkipListMap` | HUGE | 24 ns | 72 ns | 94 ns | 2.6 µs |
| fastutil | `Int2IntOpenHashMap` | LARGE | 59 ns | 180 ns | 220 ns | 1.9 ms |
| fastutil | `Int2IntOpenHashMap` | HUGE | 59 ns | 180 ns | 220 ns | 30 ms |
| Eclipse | `IntIntHashMap` | LARGE | 55 ns | 160 ns | 210 ns | 1.8 ms |
| Eclipse | `IntIntHashMap` | HUGE | 55 ns | 160 ns | 210 ns | 28 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 31 ns (99th percentile)
before the first cell of this page and 24 and 30 ns after it. Nothing is subtracted from the numbers above.

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

