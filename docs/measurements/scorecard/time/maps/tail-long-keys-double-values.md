# Maps: tail latency, long keys, double values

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-double-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 72 µs | 72 µs | 72 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 430 ns | 2.9 µs | 9.3 µs | 9.3 µs | 9.3 µs | 7 | 0 |
| j4work | `LongDoubleConcurrentHashMap` | 200 ns | 26 µs | 80 µs | 80 µs | 80 µs | 191 | 0 |
| j4work | `LongDoubleConcurrentSkipListMap` | 400 ns | 6.1 µs | 14 µs | 14 µs | 14 µs | 0 | 0 |
| fastutil | `Long2DoubleOpenHashMap` | 110 ns | 7.9 µs | 17 µs | 17 µs | 17 µs | 192 | 0 |
| Eclipse | `LongDoubleHashMap` | 110 ns | 7.1 µs | 18 µs | 18 µs | 18 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-double-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 54 ns | 110 ns | 170 ns | 33 µs | 2.8 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 540 ns | 1.3 µs | 1.7 µs | 5.7 µs | 12 µs | 44443 | 0 |
| j4work | `LongDoubleConcurrentHashMap` | 59 ns | 120 ns | 210 ns | 41 µs | 3.3 ms | 49151 | 0 |
| j4work | `LongDoubleConcurrentSkipListMap` | 370 ns | 850 ns | 1.1 µs | 3.6 µs | 9.3 µs | 20044 | 0 |
| fastutil | `Long2DoubleOpenHashMap` | 50 ns | 150 ns | 270 ns | 64 µs | 1.2 ms | 49152 | 0 |
| Eclipse | `LongDoubleHashMap` | 38 ns | 120 ns | 280 ns | 12 µs | 670 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-double-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 76 ns | 250 ns | 340 ns | 3.8 µs | 73 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.7 µs | 9.3 µs | 13 µs | 97 µs | 273219 | 0 |
| j4work | `LongDoubleConcurrentHashMap` | 81 ns | 260 ns | 340 ns | 3.5 µs | 74 ms | 786431 | 0 |
| j4work | `LongDoubleConcurrentSkipListMap` | 1.3 µs | 4.3 µs | 7.2 µs | 10 µs | 98 µs | 528246 | 0 |
| fastutil | `Long2DoubleOpenHashMap` | 90 ns | 270 ns | 370 ns | 4.6 µs | 11 ms | 786432 | 0 |
| Eclipse | `LongDoubleHashMap` | 120 ns | 270 ns | 330 ns | 6.6 µs | 9.4 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 160 ns | 330 ns | 420 ns | 27 µs |
| JDK | `ConcurrentHashMap` | HUGE | 490 ns | 740 ns | 4.2 µs | 35 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 610 ns | 1.2 µs | 1.5 µs | 41 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.2 µs | 9.9 µs | 70 µs |
| j4work | `LongDoubleConcurrentHashMap` | LARGE | 68 ns | 150 ns | 270 ns | 10 µs |
| j4work | `LongDoubleConcurrentHashMap` | HUGE | 330 ns | 500 ns | 600 ns | 27 µs |
| j4work | `LongDoubleConcurrentSkipListMap` | LARGE | 400 ns | 820 ns | 1.1 µs | 23 µs |
| j4work | `LongDoubleConcurrentSkipListMap` | HUGE | 1.9 µs | 5.1 µs | 8.1 µs | 57 µs |
| fastutil | `Long2DoubleOpenHashMap` | LARGE | 56 ns | 170 ns | 280 ns | 9.5 µs |
| fastutil | `Long2DoubleOpenHashMap` | HUGE | 180 ns | 400 ns | 490 ns | 23 µs |
| Eclipse | `LongDoubleHashMap` | LARGE | 45 ns | 150 ns | 260 ns | 9.6 µs |
| Eclipse | `LongDoubleHashMap` | HUGE | 230 ns | 410 ns | 500 ns | 31 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 280 ns | 360 ns | 39 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 500 ns | 610 ns | 22 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 280 ns | 510 ns | 630 ns | 29 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 890 ns | 1.1 µs | 36 µs |
| j4work | `LongDoubleConcurrentHashMap` | LARGE | 95 ns | 180 ns | 280 ns | 15 µs |
| j4work | `LongDoubleConcurrentHashMap` | HUGE | 220 ns | 410 ns | 480 ns | 27 µs |
| j4work | `LongDoubleConcurrentSkipListMap` | LARGE | 310 ns | 450 ns | 560 ns | 25 µs |
| j4work | `LongDoubleConcurrentSkipListMap` | HUGE | 430 ns | 660 ns | 790 ns | 44 µs |
| fastutil | `Long2DoubleOpenHashMap` | LARGE | 92 ns | 240 ns | 330 ns | 14 µs |
| fastutil | `Long2DoubleOpenHashMap` | HUGE | 240 ns | 460 ns | 580 ns | 26 µs |
| Eclipse | `LongDoubleHashMap` | LARGE | 100 ns | 240 ns | 430 ns | 700 µs |
| Eclipse | `LongDoubleHashMap` | HUGE | 230 ns | 380 ns | 440 ns | 8.6 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 46 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

