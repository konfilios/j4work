# Maps: tail latency, long keys, long values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: long values, boxed by the generic rows. The generic alternative is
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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-long-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 75 µs | 75 µs | 75 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 490 ns | 4.8 µs | 15 µs | 15 µs | 15 µs | 0 | 0 |
| j4work | `LongLongConcurrentHashMap` | 190 ns | 37 µs | 82 µs | 82 µs | 82 µs | 191 | 0 |
| j4work | `LongLongConcurrentSkipListMap` | 450 ns | 7.1 µs | 25 µs | 25 µs | 25 µs | 0 | 0 |
| fastutil | `Long2LongOpenHashMap` | 110 ns | 7.6 µs | 17 µs | 17 µs | 17 µs | 192 | 0 |
| Eclipse | `LongLongHashMap` | 110 ns | 5.7 µs | 18 µs | 18 µs | 18 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-long-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 53 ns | 120 ns | 200 ns | 33 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 540 ns | 1.3 µs | 1.7 µs | 5.5 µs | 12 µs | 45777 | 0 |
| j4work | `LongLongConcurrentHashMap` | 59 ns | 120 ns | 200 ns | 41 µs | 3.3 ms | 49151 | 0 |
| j4work | `LongLongConcurrentSkipListMap` | 380 ns | 860 ns | 1.1 µs | 3.5 µs | 8.7 µs | 1964 | 0 |
| fastutil | `Long2LongOpenHashMap` | 52 ns | 150 ns | 270 ns | 60 µs | 900 µs | 49152 | 0 |
| Eclipse | `LongLongHashMap` | 36 ns | 120 ns | 220 ns | 12 µs | 670 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-long-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 75 ns | 250 ns | 340 ns | 3.5 µs | 73 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.7 µs | 9.3 µs | 12 µs | 92 µs | 443256 | 0 |
| j4work | `LongLongConcurrentHashMap` | 83 ns | 260 ns | 350 ns | 3.6 µs | 75 ms | 786431 | 0 |
| j4work | `LongLongConcurrentSkipListMap` | 1.3 µs | 4.3 µs | 7.1 µs | 11 µs | 100 µs | 527235 | 0 |
| fastutil | `Long2LongOpenHashMap` | 89 ns | 270 ns | 360 ns | 4.8 µs | 12 ms | 786432 | 0 |
| Eclipse | `LongLongHashMap` | 120 ns | 260 ns | 310 ns | 3.0 µs | 9.8 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 300 ns | 380 ns | 11 µs |
| JDK | `ConcurrentHashMap` | HUGE | 490 ns | 740 ns | 4.1 µs | 29 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 600 ns | 1.2 µs | 1.5 µs | 28 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.1 µs | 9.5 µs | 63 µs |
| j4work | `LongLongConcurrentHashMap` | LARGE | 67 ns | 160 ns | 280 ns | 6.6 µs |
| j4work | `LongLongConcurrentHashMap` | HUGE | 330 ns | 500 ns | 600 ns | 31 µs |
| j4work | `LongLongConcurrentSkipListMap` | LARGE | 410 ns | 820 ns | 1.1 µs | 28 µs |
| j4work | `LongLongConcurrentSkipListMap` | HUGE | 1.9 µs | 5.0 µs | 8.0 µs | 52 µs |
| fastutil | `Long2LongOpenHashMap` | LARGE | 54 ns | 120 ns | 180 ns | 7.3 µs |
| fastutil | `Long2LongOpenHashMap` | HUGE | 170 ns | 380 ns | 450 ns | 13 µs |
| Eclipse | `LongLongHashMap` | LARGE | 38 ns | 70 ns | 140 ns | 5.8 µs |
| Eclipse | `LongLongHashMap` | HUGE | 220 ns | 370 ns | 420 ns | 15 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 280 ns | 370 ns | 25 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 500 ns | 610 ns | 25 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 290 ns | 520 ns | 650 ns | 39 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 880 ns | 1.0 µs | 44 µs |
| j4work | `LongLongConcurrentHashMap` | LARGE | 94 ns | 170 ns | 270 ns | 8.5 µs |
| j4work | `LongLongConcurrentHashMap` | HUGE | 220 ns | 410 ns | 480 ns | 27 µs |
| j4work | `LongLongConcurrentSkipListMap` | LARGE | 290 ns | 430 ns | 540 ns | 35 µs |
| j4work | `LongLongConcurrentSkipListMap` | HUGE | 420 ns | 650 ns | 770 ns | 28 µs |
| fastutil | `Long2LongOpenHashMap` | LARGE | 110 ns | 190 ns | 240 ns | 9.2 µs |
| fastutil | `Long2LongOpenHashMap` | HUGE | 230 ns | 440 ns | 540 ns | 32 µs |
| Eclipse | `LongLongHashMap` | LARGE | 120 ns | 320 ns | 650 ns | 570 µs |
| Eclipse | `LongLongHashMap` | HUGE | 230 ns | 380 ns | 450 ns | 9.2 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 46 ns (99th percentile)
before the first cell of this page and 25 and 46 ns after it. Nothing is subtracted from the numbers above.

