# Maps: tail latency, int keys, long values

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-long-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 73 µs | 73 µs | 73 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 430 ns | 2.8 µs | 12 µs | 12 µs | 12 µs | 7 | 0 |
| j4work | `IntLongConcurrentHashMap` | 190 ns | 27 µs | 87 µs | 87 µs | 87 µs | 191 | 0 |
| j4work | `IntLongConcurrentSkipListMap` | 310 ns | 4.2 µs | 13 µs | 13 µs | 13 µs | 0 | 0 |
| fastutil | `Int2LongOpenHashMap` | 100 ns | 7.3 µs | 16 µs | 16 µs | 16 µs | 192 | 0 |
| Eclipse | `IntLongHashMap` | 100 ns | 5.2 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-long-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 54 ns | 100 ns | 180 ns | 34 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 550 ns | 1.3 µs | 1.7 µs | 6.7 µs | 25 µs | 46733 | 0 |
| j4work | `IntLongConcurrentHashMap` | 58 ns | 140 ns | 260 ns | 44 µs | 3.5 ms | 49151 | 0 |
| j4work | `IntLongConcurrentSkipListMap` | 380 ns | 860 ns | 1.1 µs | 3.7 µs | 9.9 µs | 12229 | 0 |
| fastutil | `Int2LongOpenHashMap` | 47 ns | 96 ns | 140 ns | 55 µs | 690 µs | 49152 | 0 |
| Eclipse | `IntLongHashMap` | 36 ns | 87 ns | 150 ns | 11 µs | 580 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-long-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 75 ns | 280 ns | 380 ns | 3.6 µs | 68 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.8 µs | 4.5 µs | 9.1 µs | 12 µs | 98 µs | 312051 | 0 |
| j4work | `IntLongConcurrentHashMap` | 81 ns | 250 ns | 340 ns | 3.2 µs | 76 ms | 786431 | 0 |
| j4work | `IntLongConcurrentSkipListMap` | 1.3 µs | 4.2 µs | 6.8 µs | 11 µs | 99 µs | 572722 | 0 |
| fastutil | `Int2LongOpenHashMap` | 64 ns | 220 ns | 300 ns | 600 ns | 9.9 ms | 786432 | 0 |
| Eclipse | `IntLongHashMap` | 53 ns | 200 ns | 270 ns | 1.4 µs | 8.5 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 310 ns | 400 ns | 11 µs |
| JDK | `ConcurrentHashMap` | HUGE | 480 ns | 730 ns | 4.1 µs | 49 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 620 ns | 1.2 µs | 1.5 µs | 65 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.1 µs | 9.6 µs | 56 µs |
| j4work | `IntLongConcurrentHashMap` | LARGE | 66 ns | 89 ns | 170 ns | 7.3 µs |
| j4work | `IntLongConcurrentHashMap` | HUGE | 230 ns | 420 ns | 530 ns | 28 µs |
| j4work | `IntLongConcurrentSkipListMap` | LARGE | 410 ns | 840 ns | 1.1 µs | 41 µs |
| j4work | `IntLongConcurrentSkipListMap` | HUGE | 1.8 µs | 5.0 µs | 8.0 µs | 58 µs |
| fastutil | `Int2LongOpenHashMap` | LARGE | 45 ns | 92 ns | 150 ns | 7.7 µs |
| fastutil | `Int2LongOpenHashMap` | HUGE | 140 ns | 340 ns | 410 ns | 12 µs |
| Eclipse | `IntLongHashMap` | LARGE | 43 ns | 58 ns | 120 ns | 7.9 µs |
| Eclipse | `IntLongHashMap` | HUGE | 140 ns | 340 ns | 410 ns | 22 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 100 ns | 220 ns | 330 ns | 7.6 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 490 ns | 600 ns | 25 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 280 ns | 510 ns | 630 ns | 24 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 890 ns | 1.1 µs | 47 µs |
| j4work | `IntLongConcurrentHashMap` | LARGE | 92 ns | 170 ns | 250 ns | 9.0 µs |
| j4work | `IntLongConcurrentHashMap` | HUGE | 190 ns | 390 ns | 470 ns | 11 µs |
| j4work | `IntLongConcurrentSkipListMap` | LARGE | 290 ns | 430 ns | 550 ns | 32 µs |
| j4work | `IntLongConcurrentSkipListMap` | HUGE | 410 ns | 640 ns | 760 ns | 51 µs |
| fastutil | `Int2LongOpenHashMap` | LARGE | 77 ns | 160 ns | 240 ns | 17 µs |
| fastutil | `Int2LongOpenHashMap` | HUGE | 170 ns | 370 ns | 460 ns | 23 µs |
| Eclipse | `IntLongHashMap` | LARGE | 85 ns | 200 ns | 490 ns | 590 µs |
| Eclipse | `IntLongHashMap` | HUGE | 140 ns | 320 ns | 400 ns | 7.3 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

