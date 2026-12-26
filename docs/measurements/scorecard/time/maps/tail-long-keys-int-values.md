# Maps: tail latency, long keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-int-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 75 µs | 75 µs | 75 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 500 ns | 4.2 µs | 12 µs | 12 µs | 12 µs | 7 | 0 |
| j4work | `LongIntConcurrentHashMap` | 190 ns | 27 µs | 81 µs | 81 µs | 81 µs | 191 | 0 |
| j4work | `LongIntConcurrentSkipListMap` | 330 ns | 4.7 µs | 18 µs | 18 µs | 18 µs | 127 | 0 |
| fastutil | `Long2IntOpenHashMap` | 110 ns | 8.0 µs | 17 µs | 17 µs | 17 µs | 192 | 0 |
| Eclipse | `LongIntHashMap` | 100 ns | 5.8 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-int-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 54 ns | 110 ns | 190 ns | 32 µs | 2.8 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 540 ns | 1.3 µs | 1.6 µs | 5.1 µs | 11 µs | 21015 | 0 |
| j4work | `LongIntConcurrentHashMap` | 59 ns | 120 ns | 180 ns | 42 µs | 3.0 ms | 49151 | 0 |
| j4work | `LongIntConcurrentSkipListMap` | 380 ns | 870 ns | 1.2 µs | 3.6 µs | 15 µs | 30612 | 0 |
| fastutil | `Long2IntOpenHashMap` | 51 ns | 150 ns | 280 ns | 56 µs | 800 µs | 49152 | 0 |
| Eclipse | `LongIntHashMap` | 36 ns | 98 ns | 200 ns | 11 µs | 660 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-int-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 76 ns | 340 ns | 470 ns | 4.0 µs | 67 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.7 µs | 9.2 µs | 12 µs | 100 µs | 455868 | 0 |
| j4work | `LongIntConcurrentHashMap` | 80 ns | 240 ns | 340 ns | 3.3 µs | 73 ms | 786431 | 0 |
| j4work | `LongIntConcurrentSkipListMap` | 1.3 µs | 4.2 µs | 6.9 µs | 10 µs | 93 µs | 538478 | 0 |
| fastutil | `Long2IntOpenHashMap` | 83 ns | 270 ns | 360 ns | 3.9 µs | 11 ms | 786432 | 0 |
| Eclipse | `LongIntHashMap` | 64 ns | 240 ns | 290 ns | 3.4 µs | 9.8 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 310 ns | 400 ns | 24 µs |
| JDK | `ConcurrentHashMap` | HUGE | 470 ns | 720 ns | 930 ns | 30 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 610 ns | 1.2 µs | 1.5 µs | 29 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.0 µs | 9.7 µs | 50 µs |
| j4work | `LongIntConcurrentHashMap` | LARGE | 67 ns | 150 ns | 240 ns | 7.1 µs |
| j4work | `LongIntConcurrentHashMap` | HUGE | 280 ns | 490 ns | 590 ns | 43 µs |
| j4work | `LongIntConcurrentSkipListMap` | LARGE | 410 ns | 850 ns | 1.2 µs | 42 µs |
| j4work | `LongIntConcurrentSkipListMap` | HUGE | 1.9 µs | 5.1 µs | 8.1 µs | 47 µs |
| fastutil | `Long2IntOpenHashMap` | LARGE | 47 ns | 120 ns | 170 ns | 5.5 µs |
| fastutil | `Long2IntOpenHashMap` | HUGE | 160 ns | 370 ns | 440 ns | 27 µs |
| Eclipse | `LongIntHashMap` | LARGE | 43 ns | 69 ns | 140 ns | 5.0 µs |
| Eclipse | `LongIntHashMap` | HUGE | 230 ns | 380 ns | 450 ns | 32 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 220 ns | 350 ns | 11 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 490 ns | 600 ns | 26 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 280 ns | 520 ns | 650 ns | 25 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 600 ns | 880 ns | 1.1 µs | 40 µs |
| j4work | `LongIntConcurrentHashMap` | LARGE | 92 ns | 170 ns | 240 ns | 17 µs |
| j4work | `LongIntConcurrentHashMap` | HUGE | 210 ns | 410 ns | 480 ns | 26 µs |
| j4work | `LongIntConcurrentSkipListMap` | LARGE | 300 ns | 440 ns | 560 ns | 30 µs |
| j4work | `LongIntConcurrentSkipListMap` | HUGE | 420 ns | 650 ns | 770 ns | 22 µs |
| fastutil | `Long2IntOpenHashMap` | LARGE | 100 ns | 180 ns | 240 ns | 8.2 µs |
| fastutil | `Long2IntOpenHashMap` | HUGE | 220 ns | 420 ns | 520 ns | 27 µs |
| Eclipse | `LongIntHashMap` | LARGE | 97 ns | 230 ns | 430 ns | 700 µs |
| Eclipse | `LongIntHashMap` | HUGE | 230 ns | 380 ns | 450 ns | 9.6 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

