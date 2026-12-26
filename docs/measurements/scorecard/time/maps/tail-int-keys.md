# Maps: tail latency, int keys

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 110 ns | 5.1 µs | 12 µs | 12 µs | 12 µs | 192 | 0 |
| JDK | `TreeMap` | 270 ns | 1.5 µs | 3.9 µs | 3.9 µs | 3.9 µs | 2 | 0 |
| JDK | `ConcurrentHashMap` | 120 ns | 22 µs | 77 µs | 77 µs | 77 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 770 ns | 5.2 µs | 11 µs | 11 µs | 11 µs | 1 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 1.4 µs | 39 µs | 100 µs | 100 µs | 100 µs | 191 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 1.4 µs | 35 µs | 100 µs | 100 µs | 100 µs | 191 | 0 |
| j4work | `IntObjectConcurrentHashMap` | 910 ns | 36 µs | 130 µs | 130 µs | 130 µs | 191 | 0 |
| j4work | `IntObjectConcurrentSkipListMap` | 390 ns | 5.1 µs | 16 µs | 16 µs | 16 µs | 0 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 130 ns | 9.1 µs | 23 µs | 23 µs | 23 µs | 192 | 0 |
| fastutil | `Int2ObjectOpenHashMap` | 110 ns | 7.7 µs | 18 µs | 18 µs | 18 µs | 192 | 0 |
| Eclipse | `UnifiedMap` | 94 ns | 8.7 µs | 22 µs | 22 µs | 22 µs | 192 | 0 |
| Eclipse | `IntObjectHashMap` | 100 ns | 6.2 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |
| JCTools | `NonBlockingHashMap` | 180 ns | 2.3 µs | 31 µs | 31 µs | 31 µs | 107 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 46 ns | 100 ns | 300 ns | 14 µs | 860 µs | 49152 | 0 |
| JDK | `TreeMap` | 320 ns | 610 ns | 810 ns | 4.9 µs | 17 µs | 47654 | 0 |
| JDK | `ConcurrentHashMap` | 53 ns | 110 ns | 170 ns | 35 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 530 ns | 1.2 µs | 1.5 µs | 4.6 µs | 9.3 µs | 31404 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 59 ns | 180 ns | 380 ns | 43 µs | 3.2 ms | 49151 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 58 ns | 210 ns | 540 ns | 43 µs | 3.3 ms | 49151 | 0 |
| j4work | `IntObjectConcurrentHashMap` | 64 ns | 180 ns | 360 ns | 42 µs | 3.3 ms | 49151 | 0 |
| j4work | `IntObjectConcurrentSkipListMap` | 370 ns | 830 ns | 1.1 µs | 3.6 µs | 13 µs | 14901 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 55 ns | 130 ns | 220 ns | 80 µs | 5.5 ms | 49152 | 0 |
| fastutil | `Int2ObjectOpenHashMap` | 51 ns | 93 ns | 140 ns | 62 µs | 4.0 ms | 49152 | 0 |
| Eclipse | `UnifiedMap` | 52 ns | 110 ns | 200 ns | 23 µs | 1.8 ms | 49152 | 0 |
| Eclipse | `IntObjectHashMap` | 44 ns | 94 ns | 250 ns | 11 µs | 670 µs | 32768 | 0 |
| JCTools | `NonBlockingHashMap` | 96 ns | 160 ns | 590 ns | 54 µs | 200 µs | 16783 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 68 ns | 300 ns | 410 ns | 4.1 µs | 31 ms | 786432 | 0 |
| JDK | `TreeMap` | 1.1 µs | 1.9 µs | 4.8 µs | 7.3 µs | 92 µs | 527553 | 0 |
| JDK | `ConcurrentHashMap` | 79 ns | 310 ns | 420 ns | 4.1 µs | 75 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.9 µs | 4.6 µs | 9.7 µs | 15 µs | 93 µs | 490591 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 82 ns | 310 ns | 420 ns | 4.1 µs | 77 ms | 786431 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 83 ns | 310 ns | 420 ns | 4.1 µs | 78 ms | 786431 | 0 |
| j4work | `IntObjectConcurrentHashMap` | 88 ns | 250 ns | 350 ns | 3.3 µs | 79 ms | 786431 | 0 |
| j4work | `IntObjectConcurrentSkipListMap` | 1.1 µs | 3.9 µs | 6.3 µs | 9.3 µs | 98 µs | 543956 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 150 ns | 450 ns | 670 ns | 5.3 µs | 89 ms | 786432 | 0 |
| fastutil | `Int2ObjectOpenHashMap` | 75 ns | 240 ns | 310 ns | 3.3 µs | 14 ms | 786432 | 0 |
| Eclipse | `UnifiedMap` | 74 ns | 280 ns | 380 ns | 3.2 µs | 87 ms | 786432 | 0 |
| Eclipse | `IntObjectHashMap` | 60 ns | 210 ns | 290 ns | 1.9 µs | 11 ms | 524288 | 0 |
| JCTools | `NonBlockingHashMap` | 170 ns | 310 ns | 390 ns | 81 µs | 1.6 ms | 262195 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 92 ns | 260 ns | 350 ns | 23 µs |
| JDK | `HashMap` | HUGE | 470 ns | 720 ns | 950 ns | 31 µs |
| JDK | `TreeMap` | LARGE | 330 ns | 570 ns | 710 ns | 25 µs |
| JDK | `TreeMap` | HUGE | 1.4 µs | 2.1 µs | 5.5 µs | 57 µs |
| JDK | `ConcurrentHashMap` | LARGE | 98 ns | 250 ns | 330 ns | 24 µs |
| JDK | `ConcurrentHashMap` | HUGE | 480 ns | 730 ns | 4.2 µs | 34 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 550 ns | 1.0 µs | 1.3 µs | 28 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 2.4 µs | 4.9 µs | 9.5 µs | 51 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 99 ns | 280 ns | 380 ns | 14 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 470 ns | 720 ns | 3.6 µs | 34 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 95 ns | 290 ns | 380 ns | 16 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 480 ns | 730 ns | 5.0 µs | 40 µs |
| j4work | `IntObjectConcurrentHashMap` | LARGE | 85 ns | 220 ns | 310 ns | 8.5 µs |
| j4work | `IntObjectConcurrentHashMap` | HUGE | 360 ns | 590 ns | 720 ns | 28 µs |
| j4work | `IntObjectConcurrentSkipListMap` | LARGE | 410 ns | 820 ns | 1.1 µs | 19 µs |
| j4work | `IntObjectConcurrentSkipListMap` | HUGE | 1.8 µs | 4.8 µs | 7.3 µs | 46 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 78 ns | 200 ns | 300 ns | 7.5 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 330 ns | 800 ns | 1.3 µs | 35 µs |
| fastutil | `Int2ObjectOpenHashMap` | LARGE | 68 ns | 180 ns | 300 ns | 8.8 µs |
| fastutil | `Int2ObjectOpenHashMap` | HUGE | 230 ns | 430 ns | 540 ns | 29 µs |
| Eclipse | `UnifiedMap` | LARGE | 90 ns | 190 ns | 290 ns | 8.1 µs |
| Eclipse | `UnifiedMap` | HUGE | 260 ns | 470 ns | 590 ns | 39 µs |
| Eclipse | `IntObjectHashMap` | LARGE | 52 ns | 150 ns | 270 ns | 9.5 µs |
| Eclipse | `IntObjectHashMap` | HUGE | 230 ns | 440 ns | 550 ns | 42 µs |
| JCTools | `NonBlockingHashMap` | LARGE | 87 ns | 210 ns | 320 ns | 22 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 250 ns | 480 ns | 590 ns | 26 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 73 ns | 220 ns | 320 ns | 22 µs |
| JDK | `HashMap` | HUGE | 250 ns | 480 ns | 590 ns | 24 µs |
| JDK | `TreeMap` | LARGE | 110 ns | 200 ns | 330 ns | 19 µs |
| JDK | `TreeMap` | HUGE | 230 ns | 440 ns | 520 ns | 17 µs |
| JDK | `ConcurrentHashMap` | LARGE | 110 ns | 210 ns | 350 ns | 41 µs |
| JDK | `ConcurrentHashMap` | HUGE | 280 ns | 510 ns | 630 ns | 21 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 270 ns | 490 ns | 630 ns | 26 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 610 ns | 890 ns | 1.1 µs | 41 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 120 ns | 230 ns | 360 ns | 35 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 290 ns | 500 ns | 610 ns | 27 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 110 ns | 220 ns | 340 ns | 9.7 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 290 ns | 510 ns | 620 ns | 39 µs |
| j4work | `IntObjectConcurrentHashMap` | LARGE | 94 ns | 110 ns | 220 ns | 8.8 µs |
| j4work | `IntObjectConcurrentHashMap` | HUGE | 190 ns | 380 ns | 470 ns | 31 µs |
| j4work | `IntObjectConcurrentSkipListMap` | LARGE | 270 ns | 400 ns | 510 ns | 21 µs |
| j4work | `IntObjectConcurrentSkipListMap` | HUGE | 310 ns | 560 ns | 680 ns | 40 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 150 ns | 370 ns | 550 ns | 41 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 400 ns | 780 ns | 1.1 µs | 26 µs |
| fastutil | `Int2ObjectOpenHashMap` | LARGE | 78 ns | 160 ns | 240 ns | 23 µs |
| fastutil | `Int2ObjectOpenHashMap` | HUGE | 180 ns | 390 ns | 480 ns | 27 µs |
| Eclipse | `UnifiedMap` | LARGE | 120 ns | 290 ns | 380 ns | 26 µs |
| Eclipse | `UnifiedMap` | HUGE | 270 ns | 510 ns | 650 ns | 41 µs |
| Eclipse | `IntObjectHashMap` | LARGE | 79 ns | 200 ns | 490 ns | 990 µs |
| Eclipse | `IntObjectHashMap` | HUGE | 140 ns | 310 ns | 400 ns | 14 ms |
| JCTools | `NonBlockingHashMap` | LARGE | 200 ns | 360 ns | 470 ns | 600 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 440 ns | 680 ns | 130 µs | 61 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

