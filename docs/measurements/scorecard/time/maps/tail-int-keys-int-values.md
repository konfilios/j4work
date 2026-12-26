# Maps: tail latency, int keys, int values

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 76 µs | 76 µs | 76 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 420 ns | 4.4 µs | 11 µs | 11 µs | 11 µs | 25 | 0 |
| j4work | `IntIntConcurrentHashMap` | 190 ns | 27 µs | 82 µs | 82 µs | 82 µs | 191 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 390 ns | 5.5 µs | 15 µs | 15 µs | 15 µs | 0 | 0 |
| fastutil | `Int2IntOpenHashMap` | 100 ns | 7.4 µs | 16 µs | 16 µs | 16 µs | 192 | 0 |
| Eclipse | `IntIntHashMap` | 100 ns | 5.4 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 53 ns | 110 ns | 170 ns | 32 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 540 ns | 1.2 µs | 1.6 µs | 5.2 µs | 12 µs | 34931 | 0 |
| j4work | `IntIntConcurrentHashMap` | 58 ns | 97 ns | 150 ns | 43 µs | 3.3 ms | 49151 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 370 ns | 810 ns | 1.0 µs | 3.3 µs | 8.9 µs | 911 | 0 |
| fastutil | `Int2IntOpenHashMap` | 49 ns | 96 ns | 140 ns | 11 µs | 690 µs | 49152 | 0 |
| Eclipse | `IntIntHashMap` | 36 ns | 110 ns | 310 ns | 9.7 µs | 540 µs | 32768 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-int-values-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 75 ns | 310 ns | 430 ns | 4.1 µs | 66 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.5 µs | 9.1 µs | 12 µs | 110 µs | 430857 | 0 |
| j4work | `IntIntConcurrentHashMap` | 81 ns | 240 ns | 340 ns | 3.2 µs | 74 ms | 786431 | 0 |
| j4work | `IntIntConcurrentSkipListMap` | 1.2 µs | 3.9 µs | 6.6 µs | 9.8 µs | 99 µs | 478990 | 0 |
| fastutil | `Int2IntOpenHashMap` | 63 ns | 210 ns | 290 ns | 580 ns | 9.3 ms | 786432 | 0 |
| Eclipse | `IntIntHashMap` | 53 ns | 200 ns | 270 ns | 420 ns | 8.3 ms | 524288 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 300 ns | 390 ns | 12 µs |
| JDK | `ConcurrentHashMap` | HUGE | 470 ns | 720 ns | 880 ns | 35 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 590 ns | 1.1 µs | 1.5 µs | 40 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.4 µs | 5.0 µs | 9.6 µs | 54 µs |
| j4work | `IntIntConcurrentHashMap` | LARGE | 66 ns | 95 ns | 170 ns | 9.1 µs |
| j4work | `IntIntConcurrentHashMap` | HUGE | 230 ns | 430 ns | 530 ns | 9.2 µs |
| j4work | `IntIntConcurrentSkipListMap` | LARGE | 380 ns | 730 ns | 980 ns | 21 µs |
| j4work | `IntIntConcurrentSkipListMap` | HUGE | 1.8 µs | 4.8 µs | 7.8 µs | 73 µs |
| fastutil | `Int2IntOpenHashMap` | LARGE | 45 ns | 87 ns | 140 ns | 7.4 µs |
| fastutil | `Int2IntOpenHashMap` | HUGE | 140 ns | 330 ns | 410 ns | 22 µs |
| Eclipse | `IntIntHashMap` | LARGE | 38 ns | 55 ns | 120 ns | 6.4 µs |
| Eclipse | `IntIntHashMap` | HUGE | 120 ns | 290 ns | 370 ns | 11 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 250 ns | 360 ns | 9.4 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 500 ns | 610 ns | 45 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 290 ns | 520 ns | 650 ns | 26 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 600 ns | 900 ns | 1.1 µs | 34 µs |
| j4work | `IntIntConcurrentHashMap` | LARGE | 87 ns | 110 ns | 200 ns | 9.4 µs |
| j4work | `IntIntConcurrentHashMap` | HUGE | 180 ns | 370 ns | 460 ns | 31 µs |
| j4work | `IntIntConcurrentSkipListMap` | LARGE | 280 ns | 420 ns | 530 ns | 26 µs |
| j4work | `IntIntConcurrentSkipListMap` | HUGE | 390 ns | 610 ns | 740 ns | 44 µs |
| fastutil | `Int2IntOpenHashMap` | LARGE | 67 ns | 140 ns | 220 ns | 7.2 µs |
| fastutil | `Int2IntOpenHashMap` | HUGE | 170 ns | 370 ns | 460 ns | 40 µs |
| Eclipse | `IntIntHashMap` | LARGE | 85 ns | 230 ns | 670 ns | 520 µs |
| Eclipse | `IntIntHashMap` | HUGE | 140 ns | 320 ns | 400 ns | 6.5 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

