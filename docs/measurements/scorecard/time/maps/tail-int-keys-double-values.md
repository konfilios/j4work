# Maps: tail latency, int keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-double-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 77 µs | 77 µs | 77 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 480 ns | 3.7 µs | 14 µs | 14 µs | 14 µs | 215 | 0 |
| j4work | `IntDoubleConcurrentHashMap` | 190 ns | 27 µs | 83 µs | 83 µs | 83 µs | 191 | 0 |
| j4work | `IntDoubleConcurrentSkipListMap` | 560 ns | 9.8 µs | 16 µs | 16 µs | 16 µs | 127 | 0 |
| fastutil | `Int2DoubleOpenHashMap` | 100 ns | 7.4 µs | 16 µs | 16 µs | 16 µs | 192 | 0 |
| Eclipse | `IntDoubleHashMap` | 100 ns | 5.6 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-double-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 54 ns | 100 ns | 170 ns | 34 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 530 ns | 1.2 µs | 1.6 µs | 5.3 µs | 11 µs | 42662 | 0 |
| j4work | `IntDoubleConcurrentHashMap` | 58 ns | 120 ns | 200 ns | 43 µs | 3.0 ms | 49151 | 0 |
| j4work | `IntDoubleConcurrentSkipListMap` | 380 ns | 860 ns | 1.1 µs | 3.4 µs | 8.6 µs | 24621 | 0 |
| fastutil | `Int2DoubleOpenHashMap` | 48 ns | 96 ns | 140 ns | 12 µs | 680 µs | 49152 | 0 |
| Eclipse | `IntDoubleHashMap` | 46 ns | 94 ns | 270 ns | 10 µs | 580 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-double-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 75 ns | 300 ns | 410 ns | 3.6 µs | 68 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.6 µs | 9.2 µs | 12 µs | 100 µs | 519240 | 0 |
| j4work | `IntDoubleConcurrentHashMap` | 79 ns | 240 ns | 330 ns | 3.2 µs | 75 ms | 786431 | 0 |
| j4work | `IntDoubleConcurrentSkipListMap` | 1.3 µs | 4.3 µs | 7.0 µs | 10 µs | 92 µs | 530137 | 0 |
| fastutil | `Int2DoubleOpenHashMap` | 66 ns | 220 ns | 300 ns | 1.2 µs | 9.2 ms | 786432 | 0 |
| Eclipse | `IntDoubleHashMap` | 53 ns | 200 ns | 280 ns | 1.3 µs | 8.6 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 120 ns | 320 ns | 400 ns | 9.5 µs |
| JDK | `ConcurrentHashMap` | HUGE | 480 ns | 740 ns | 900 ns | 34 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 590 ns | 1.1 µs | 1.5 µs | 40 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.1 µs | 9.8 µs | 50 µs |
| j4work | `IntDoubleConcurrentHashMap` | LARGE | 68 ns | 130 ns | 170 ns | 13 µs |
| j4work | `IntDoubleConcurrentHashMap` | HUGE | 250 ns | 450 ns | 560 ns | 27 µs |
| j4work | `IntDoubleConcurrentSkipListMap` | LARGE | 400 ns | 810 ns | 1.1 µs | 34 µs |
| j4work | `IntDoubleConcurrentSkipListMap` | HUGE | 1.8 µs | 5.0 µs | 7.9 µs | 49 µs |
| fastutil | `Int2DoubleOpenHashMap` | LARGE | 48 ns | 99 ns | 160 ns | 5.7 µs |
| fastutil | `Int2DoubleOpenHashMap` | HUGE | 150 ns | 360 ns | 430 ns | 30 µs |
| Eclipse | `IntDoubleHashMap` | LARGE | 46 ns | 67 ns | 160 ns | 6.8 µs |
| Eclipse | `IntDoubleHashMap` | HUGE | 140 ns | 340 ns | 410 ns | 32 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 260 ns | 360 ns | 12 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 490 ns | 610 ns | 31 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 290 ns | 560 ns | 720 ns | 55 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 890 ns | 1.0 µs | 39 µs |
| j4work | `IntDoubleConcurrentHashMap` | LARGE | 92 ns | 170 ns | 240 ns | 28 µs |
| j4work | `IntDoubleConcurrentHashMap` | HUGE | 190 ns | 370 ns | 460 ns | 27 µs |
| j4work | `IntDoubleConcurrentSkipListMap` | LARGE | 290 ns | 440 ns | 550 ns | 44 µs |
| j4work | `IntDoubleConcurrentSkipListMap` | HUGE | 410 ns | 630 ns | 760 ns | 53 µs |
| fastutil | `Int2DoubleOpenHashMap` | LARGE | 77 ns | 160 ns | 240 ns | 28 µs |
| fastutil | `Int2DoubleOpenHashMap` | HUGE | 170 ns | 380 ns | 460 ns | 14 µs |
| Eclipse | `IntDoubleHashMap` | LARGE | 85 ns | 200 ns | 490 ns | 590 µs |
| Eclipse | `IntDoubleHashMap` | HUGE | 150 ns | 340 ns | 410 ns | 7.3 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 25 and 47 ns after it. Nothing is subtracted from the numbers above.

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

