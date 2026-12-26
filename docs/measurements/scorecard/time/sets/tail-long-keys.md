# Sets: tail latency, long keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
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

![Bar chart of the slowest put while a set grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 110 ns | 5.0 µs | 11 µs | 11 µs | 11 µs | 192 | 0 |
| JDK | `TreeSet` | 320 ns | 1.8 µs | 8.0 µs | 8.0 µs | 8.0 µs | 52 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 130 ns | 23 µs | 84 µs | 84 µs | 84 µs | 191 | 0 |
| JDK | `ConcurrentSkipListSet` | 500 ns | 4.8 µs | 11 µs | 11 µs | 11 µs | 1 | 0 |
| j4work | `ObjectConcurrentHashSet` | 770 ns | 37 µs | 120 µs | 120 µs | 120 µs | 191 | 0 |
| j4work | `LongConcurrentHashSet` | 850 ns | 41 µs | 100 µs | 100 µs | 100 µs | 191 | 0 |
| j4work | `LongConcurrentSkipListSet` | 640 ns | 7.3 µs | 12 µs | 12 µs | 12 µs | 66 | 0 |
| fastutil | `ObjectOpenHashSet` | 100 ns | 8.1 µs | 20 µs | 20 µs | 20 µs | 192 | 0 |
| fastutil | `LongOpenHashSet` | 95 ns | 6.7 µs | 15 µs | 15 µs | 15 µs | 192 | 0 |
| Eclipse | `UnifiedSet` | 89 ns | 7.9 µs | 19 µs | 19 µs | 19 µs | 192 | 0 |
| Eclipse | `LongHashSet` | 100 ns | 5.6 µs | 17 µs | 17 µs | 17 µs | 128 | 0 |
| JCTools | `NonBlockingHashSet` | 190 ns | 5.6 µs | 38 µs | 38 µs | 38 µs | 107 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a set grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 40 ns | 96 ns | 290 ns | 14 µs | 660 µs | 49152 | 0 |
| JDK | `TreeSet` | 320 ns | 600 ns | 750 ns | 4.4 µs | 8.8 µs | 39166 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 56 ns | 110 ns | 180 ns | 110 µs | 2.9 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListSet` | 530 ns | 1.2 µs | 1.6 µs | 5.0 µs | 10 µs | 24159 | 0 |
| j4work | `ObjectConcurrentHashSet` | 51 ns | 180 ns | 360 ns | 42 µs | 2.7 ms | 49151 | 0 |
| j4work | `LongConcurrentHashSet` | 57 ns | 130 ns | 200 ns | 43 µs | 3.3 ms | 49151 | 0 |
| j4work | `LongConcurrentSkipListSet` | 360 ns | 830 ns | 1.1 µs | 3.4 µs | 10 µs | 1450 | 0 |
| fastutil | `ObjectOpenHashSet` | 55 ns | 130 ns | 230 ns | 11 µs | 850 µs | 49152 | 0 |
| fastutil | `LongOpenHashSet` | 47 ns | 150 ns | 270 ns | 58 µs | 650 µs | 49152 | 0 |
| Eclipse | `UnifiedSet` | 43 ns | 88 ns | 150 ns | 18 µs | 1.1 ms | 49152 | 0 |
| Eclipse | `LongHashSet` | 48 ns | 140 ns | 240 ns | 9.6 µs | 630 µs | 32768 | 0 |
| JCTools | `NonBlockingHashSet` | 100 ns | 170 ns | 700 ns | 62 µs | 200 µs | 16783 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a set grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-long-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 61 ns | 290 ns | 400 ns | 4.1 µs | 27 ms | 786432 | 0 |
| JDK | `TreeSet` | 1.1 µs | 2.0 µs | 5.0 µs | 7.4 µs | 90 µs | 847986 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 79 ns | 320 ns | 440 ns | 4.1 µs | 68 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListSet` | 1.9 µs | 4.7 µs | 9.3 µs | 13 µs | 100 µs | 421860 | 0 |
| j4work | `ObjectConcurrentHashSet` | 75 ns | 300 ns | 410 ns | 3.9 µs | 70 ms | 786431 | 0 |
| j4work | `LongConcurrentHashSet` | 81 ns | 240 ns | 340 ns | 3.3 µs | 72 ms | 786431 | 0 |
| j4work | `LongConcurrentSkipListSet` | 1.2 µs | 3.9 µs | 6.6 µs | 9.6 µs | 97 µs | 546834 | 0 |
| fastutil | `ObjectOpenHashSet` | 140 ns | 440 ns | 660 ns | 4.7 µs | 34 ms | 786432 | 0 |
| fastutil | `LongOpenHashSet` | 66 ns | 240 ns | 330 ns | 2.1 µs | 8.5 ms | 786432 | 0 |
| Eclipse | `UnifiedSet` | 60 ns | 240 ns | 330 ns | 1.4 µs | 39 ms | 786432 | 0 |
| Eclipse | `LongHashSet` | 69 ns | 270 ns | 390 ns | 2.8 µs | 10 ms | 524288 | 0 |
| JCTools | `NonBlockingHashSet` | 180 ns | 310 ns | 420 ns | 91 µs | 1.6 ms | 262195 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 92 ns | 270 ns | 370 ns | 24 µs |
| JDK | `HashSet` | HUGE | 360 ns | 600 ns | 730 ns | 29 µs |
| JDK | `TreeSet` | LARGE | 330 ns | 610 ns | 750 ns | 28 µs |
| JDK | `TreeSet` | HUGE | 1.3 µs | 2.0 µs | 5.0 µs | 34 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 96 ns | 260 ns | 350 ns | 41 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 360 ns | 590 ns | 770 ns | 24 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 570 ns | 1.1 µs | 1.4 µs | 36 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 2.4 µs | 4.9 µs | 9.9 µs | 50 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 93 ns | 260 ns | 340 ns | 8.7 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 350 ns | 580 ns | 720 ns | 29 µs |
| j4work | `LongConcurrentHashSet` | LARGE | 67 ns | 150 ns | 250 ns | 13 µs |
| j4work | `LongConcurrentHashSet` | HUGE | 280 ns | 490 ns | 590 ns | 34 µs |
| j4work | `LongConcurrentSkipListSet` | LARGE | 380 ns | 740 ns | 970 ns | 24 µs |
| j4work | `LongConcurrentSkipListSet` | HUGE | 1.8 µs | 4.8 µs | 7.6 µs | 47 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 67 ns | 200 ns | 290 ns | 6.7 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 250 ns | 760 ns | 1.1 µs | 38 µs |
| fastutil | `LongOpenHashSet` | LARGE | 41 ns | 120 ns | 170 ns | 5.2 µs |
| fastutil | `LongOpenHashSet` | HUGE | 150 ns | 350 ns | 420 ns | 35 µs |
| Eclipse | `UnifiedSet` | LARGE | 80 ns | 190 ns | 300 ns | 8.9 µs |
| Eclipse | `UnifiedSet` | HUGE | 240 ns | 440 ns | 550 ns | 22 µs |
| Eclipse | `LongHashSet` | LARGE | 47 ns | 120 ns | 170 ns | 6.9 µs |
| Eclipse | `LongHashSet` | HUGE | 150 ns | 370 ns | 500 ns | 26 µs |
| JCTools | `NonBlockingHashSet` | LARGE | 93 ns | 240 ns | 330 ns | 9.2 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 260 ns | 470 ns | 570 ns | 39 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 76 ns | 190 ns | 320 ns | 12 µs |
| JDK | `HashSet` | HUGE | 240 ns | 460 ns | 580 ns | 28 µs |
| JDK | `TreeSet` | LARGE | 110 ns | 200 ns | 330 ns | 24 µs |
| JDK | `TreeSet` | HUGE | 220 ns | 440 ns | 510 ns | 30 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 110 ns | 210 ns | 350 ns | 16 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 270 ns | 480 ns | 590 ns | 26 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 270 ns | 500 ns | 620 ns | 28 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 590 ns | 870 ns | 1.0 µs | 34 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 110 ns | 250 ns | 350 ns | 8.9 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 280 ns | 500 ns | 600 ns | 70 µs |
| j4work | `LongConcurrentHashSet` | LARGE | 88 ns | 170 ns | 270 ns | 8.9 µs |
| j4work | `LongConcurrentHashSet` | HUGE | 210 ns | 410 ns | 480 ns | 41 µs |
| j4work | `LongConcurrentSkipListSet` | LARGE | 180 ns | 300 ns | 380 ns | 42 µs |
| j4work | `LongConcurrentSkipListSet` | HUGE | 280 ns | 470 ns | 590 ns | 28 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 130 ns | 350 ns | 520 ns | 27 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 370 ns | 730 ns | 1.0 µs | 34 µs |
| fastutil | `LongOpenHashSet` | LARGE | 76 ns | 170 ns | 220 ns | 5.2 µs |
| fastutil | `LongOpenHashSet` | HUGE | 190 ns | 400 ns | 480 ns | 34 µs |
| Eclipse | `UnifiedSet` | LARGE | 92 ns | 270 ns | 370 ns | 29 µs |
| Eclipse | `UnifiedSet` | HUGE | 250 ns | 480 ns | 600 ns | 31 µs |
| Eclipse | `LongHashSet` | LARGE | 84 ns | 210 ns | 280 ns | 1.3 ms |
| Eclipse | `LongHashSet` | HUGE | 180 ns | 400 ns | 520 ns | 21 ms |
| JCTools | `NonBlockingHashSet` | LARGE | 190 ns | 370 ns | 490 ns | 610 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 330 ns | 570 ns | 110 µs | 42 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

