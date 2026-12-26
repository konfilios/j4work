# Maps: tail latency, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 110 ns | 5.0 µs | 11 µs | 11 µs | 11 µs | 192 | 0 |
| JDK | `TreeMap` | 310 ns | 1.7 µs | 7.9 µs | 7.9 µs | 7.9 µs | 2 | 0 |
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 78 µs | 78 µs | 78 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 770 ns | 7.9 µs | 13 µs | 13 µs | 13 µs | 0 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 900 ns | 42 µs | 150 µs | 150 µs | 150 µs | 191 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 1.5 µs | 35 µs | 100 µs | 100 µs | 100 µs | 191 | 0 |
| j4work | `LongObjectConcurrentHashMap` | 1.2 µs | 37 µs | 110 µs | 110 µs | 110 µs | 191 | 0 |
| j4work | `LongObjectConcurrentSkipListMap` | 400 ns | 5.9 µs | 18 µs | 18 µs | 18 µs | 0 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 120 ns | 8.5 µs | 23 µs | 23 µs | 23 µs | 192 | 0 |
| fastutil | `Long2ObjectOpenHashMap` | 110 ns | 8.2 µs | 18 µs | 18 µs | 18 µs | 192 | 0 |
| Eclipse | `UnifiedMap` | 95 ns | 8.9 µs | 21 µs | 21 µs | 21 µs | 192 | 0 |
| Eclipse | `LongObjectHashMap` | 100 ns | 6.4 µs | 18 µs | 18 µs | 18 µs | 128 | 0 |
| JCTools | `NonBlockingHashMap` | 200 ns | 5.8 µs | 37 µs | 37 µs | 37 µs | 107 | 0 |
| JCTools | `NonBlockingHashMapLong` | 180 ns | 13 µs | 26 µs | 26 µs | 26 µs | 107 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 42 ns | 110 ns | 320 ns | 14 µs | 700 µs | 49152 | 0 |
| JDK | `TreeMap` | 320 ns | 620 ns | 820 ns | 4.8 µs | 11 µs | 22672 | 0 |
| JDK | `ConcurrentHashMap` | 54 ns | 110 ns | 170 ns | 110 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 530 ns | 1.2 µs | 1.5 µs | 5.1 µs | 11 µs | 43489 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 59 ns | 170 ns | 310 ns | 43 µs | 3.1 ms | 49151 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 58 ns | 210 ns | 390 ns | 43 µs | 3.1 ms | 49151 | 0 |
| j4work | `LongObjectConcurrentHashMap` | 66 ns | 110 ns | 170 ns | 42 µs | 3.4 ms | 49151 | 0 |
| j4work | `LongObjectConcurrentSkipListMap` | 370 ns | 860 ns | 1.1 µs | 4.0 µs | 25 µs | 9202 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 57 ns | 130 ns | 200 ns | 77 µs | 1.3 ms | 49152 | 0 |
| fastutil | `Long2ObjectOpenHashMap` | 51 ns | 150 ns | 290 ns | 21 µs | 820 µs | 49152 | 0 |
| Eclipse | `UnifiedMap` | 54 ns | 110 ns | 230 ns | 23 µs | 1.8 ms | 49152 | 0 |
| Eclipse | `LongObjectHashMap` | 44 ns | 97 ns | 350 ns | 12 µs | 720 µs | 32768 | 0 |
| JCTools | `NonBlockingHashMap` | 97 ns | 160 ns | 460 ns | 58 µs | 200 µs | 16783 | 0 |
| JCTools | `NonBlockingHashMapLong` | 79 ns | 180 ns | 43 µs | 57 µs | 210 µs | 38997 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 61 ns | 290 ns | 400 ns | 4.2 µs | 32 ms | 786432 | 0 |
| JDK | `TreeMap` | 1.1 µs | 2.0 µs | 5.2 µs | 7.3 µs | 87 µs | 687890 | 0 |
| JDK | `ConcurrentHashMap` | 80 ns | 340 ns | 460 ns | 4.3 µs | 68 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.6 µs | 8.9 µs | 12 µs | 93 µs | 434228 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 84 ns | 320 ns | 430 ns | 4.0 µs | 72 ms | 786431 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 83 ns | 320 ns | 430 ns | 4.1 µs | 71 ms | 786431 | 0 |
| j4work | `LongObjectConcurrentHashMap` | 86 ns | 270 ns | 350 ns | 3.4 µs | 78 ms | 786431 | 0 |
| j4work | `LongObjectConcurrentSkipListMap` | 1.2 µs | 4.1 µs | 6.7 µs | 9.8 µs | 98 µs | 682412 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 160 ns | 460 ns | 700 ns | 5.1 µs | 93 ms | 786432 | 0 |
| fastutil | `Long2ObjectOpenHashMap` | 110 ns | 280 ns | 380 ns | 4.5 µs | 13 ms | 786432 | 0 |
| Eclipse | `UnifiedMap` | 74 ns | 280 ns | 390 ns | 3.6 µs | 64 ms | 786432 | 0 |
| Eclipse | `LongObjectHashMap` | 76 ns | 260 ns | 300 ns | 3.6 µs | 11 ms | 524288 | 0 |
| JCTools | `NonBlockingHashMap` | 170 ns | 310 ns | 390 ns | 85 µs | 1.6 ms | 262195 | 0 |
| JCTools | `NonBlockingHashMapLong` | 170 ns | 310 ns | 120 µs | 180 µs | 12 ms | 530063 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 100 ns | 300 ns | 380 ns | 8.1 µs |
| JDK | `HashMap` | HUGE | 480 ns | 730 ns | 4.0 µs | 43 µs |
| JDK | `TreeMap` | LARGE | 340 ns | 620 ns | 770 ns | 39 µs |
| JDK | `TreeMap` | HUGE | 1.4 µs | 2.2 µs | 5.5 µs | 50 µs |
| JDK | `ConcurrentHashMap` | LARGE | 97 ns | 270 ns | 370 ns | 26 µs |
| JDK | `ConcurrentHashMap` | HUGE | 470 ns | 720 ns | 890 ns | 31 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 550 ns | 1.0 µs | 1.3 µs | 25 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.5 µs | 5.1 µs | 9.8 µs | 63 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 160 ns | 380 ns | 460 ns | 28 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 500 ns | 740 ns | 3.4 µs | 31 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 110 ns | 310 ns | 400 ns | 23 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 470 ns | 720 ns | 940 ns | 27 µs |
| j4work | `LongObjectConcurrentHashMap` | LARGE | 90 ns | 250 ns | 350 ns | 8.9 µs |
| j4work | `LongObjectConcurrentHashMap` | HUGE | 440 ns | 630 ns | 780 ns | 29 µs |
| j4work | `LongObjectConcurrentSkipListMap` | LARGE | 450 ns | 940 ns | 1.3 µs | 25 µs |
| j4work | `LongObjectConcurrentSkipListMap` | HUGE | 1.9 µs | 5.0 µs | 7.5 µs | 43 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 86 ns | 220 ns | 320 ns | 7.7 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 280 ns | 770 ns | 1.1 µs | 27 µs |
| fastutil | `Long2ObjectOpenHashMap` | LARGE | 70 ns | 170 ns | 280 ns | 6.9 µs |
| fastutil | `Long2ObjectOpenHashMap` | HUGE | 250 ns | 470 ns | 580 ns | 29 µs |
| Eclipse | `UnifiedMap` | LARGE | 97 ns | 230 ns | 340 ns | 9.2 µs |
| Eclipse | `UnifiedMap` | HUGE | 270 ns | 490 ns | 610 ns | 32 µs |
| Eclipse | `LongObjectHashMap` | LARGE | 67 ns | 160 ns | 280 ns | 7.8 µs |
| Eclipse | `LongObjectHashMap` | HUGE | 310 ns | 490 ns | 600 ns | 18 µs |
| JCTools | `NonBlockingHashMap` | LARGE | 96 ns | 240 ns | 330 ns | 11 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 250 ns | 480 ns | 620 ns | 14 µs |
| JCTools | `NonBlockingHashMapLong` | LARGE | 80 ns | 160 ns | 250 ns | 8.1 µs |
| JCTools | `NonBlockingHashMapLong` | HUGE | 350 ns | 530 ns | 640 ns | 40 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 69 ns | 160 ns | 290 ns | 10 µs |
| JDK | `HashMap` | HUGE | 250 ns | 480 ns | 590 ns | 42 µs |
| JDK | `TreeMap` | LARGE | 110 ns | 190 ns | 310 ns | 8.2 µs |
| JDK | `TreeMap` | HUGE | 230 ns | 440 ns | 520 ns | 38 µs |
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 200 ns | 330 ns | 19 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 500 ns | 610 ns | 29 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 280 ns | 510 ns | 630 ns | 26 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 880 ns | 1.0 µs | 27 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 110 ns | 210 ns | 330 ns | 14 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 300 ns | 520 ns | 620 ns | 12 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 120 ns | 210 ns | 350 ns | 32 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 300 ns | 520 ns | 620 ns | 29 µs |
| j4work | `LongObjectConcurrentHashMap` | LARGE | 96 ns | 180 ns | 270 ns | 27 µs |
| j4work | `LongObjectConcurrentHashMap` | HUGE | 220 ns | 420 ns | 490 ns | 37 µs |
| j4work | `LongObjectConcurrentSkipListMap` | LARGE | 270 ns | 400 ns | 510 ns | 65 µs |
| j4work | `LongObjectConcurrentSkipListMap` | HUGE | 390 ns | 580 ns | 710 ns | 32 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 150 ns | 380 ns | 560 ns | 27 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 410 ns | 800 ns | 1.1 µs | 34 µs |
| fastutil | `Long2ObjectOpenHashMap` | LARGE | 94 ns | 190 ns | 250 ns | 8.2 µs |
| fastutil | `Long2ObjectOpenHashMap` | HUGE | 220 ns | 430 ns | 520 ns | 31 µs |
| Eclipse | `UnifiedMap` | LARGE | 120 ns | 310 ns | 410 ns | 28 µs |
| Eclipse | `UnifiedMap` | HUGE | 270 ns | 510 ns | 660 ns | 360 µs |
| Eclipse | `LongObjectHashMap` | LARGE | 130 ns | 250 ns | 460 ns | 1.1 ms |
| Eclipse | `LongObjectHashMap` | HUGE | 230 ns | 380 ns | 460 ns | 15 ms |
| JCTools | `NonBlockingHashMap` | LARGE | 200 ns | 360 ns | 460 ns | 610 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 460 ns | 700 ns | 130 µs | 54 ms |
| JCTools | `NonBlockingHashMapLong` | LARGE | 190 ns | 360 ns | 470 ns | 410 µs |
| JCTools | `NonBlockingHashMapLong` | HUGE | 400 ns | 600 ns | 510 µs | 25 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 46 ns after it. Nothing is subtracted from the numbers above.

