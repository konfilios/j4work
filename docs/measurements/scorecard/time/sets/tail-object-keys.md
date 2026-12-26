# Sets: tail latency, object keys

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

![Bar chart of the slowest put while a set grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 120 ns | 5.0 µs | 16 µs | 16 µs | 16 µs | 192 | 0 |
| JDK | `TreeSet` | 460 ns | 2.5 µs | 5.7 µs | 5.7 µs | 5.7 µs | 8 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 140 ns | 23 µs | 72 µs | 72 µs | 72 µs | 191 | 0 |
| JDK | `ConcurrentSkipListSet` | 620 ns | 6.0 µs | 13 µs | 13 µs | 13 µs | 7 | 0 |
| j4work | `ObjectConcurrentHashSet` | 1.3 µs | 36 µs | 110 µs | 110 µs | 110 µs | 191 | 0 |
| fastutil | `ObjectOpenHashSet` | 100 ns | 8.3 µs | 19 µs | 19 µs | 19 µs | 192 | 0 |
| Eclipse | `UnifiedSet` | 87 ns | 7.8 µs | 21 µs | 21 µs | 21 µs | 192 | 0 |
| JCTools | `NonBlockingHashSet` | 190 ns | 1.9 µs | 29 µs | 29 µs | 29 µs | 84 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a set grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 53 ns | 130 ns | 240 ns | 15 µs | 1.2 ms | 49152 | 0 |
| JDK | `TreeSet` | 470 ns | 800 ns | 970 ns | 5.0 µs | 9.3 µs | 31751 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 69 ns | 150 ns | 220 ns | 32 µs | 2.6 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListSet` | 890 ns | 2.1 µs | 2.9 µs | 6.1 µs | 25 µs | 33974 | 0 |
| j4work | `ObjectConcurrentHashSet` | 68 ns | 130 ns | 200 ns | 41 µs | 2.8 ms | 49151 | 0 |
| fastutil | `ObjectOpenHashSet` | 58 ns | 240 ns | 480 ns | 74 µs | 960 µs | 49152 | 0 |
| Eclipse | `UnifiedSet` | 51 ns | 140 ns | 280 ns | 21 µs | 1.6 ms | 49152 | 0 |
| JCTools | `NonBlockingHashSet` | 93 ns | 170 ns | 370 ns | 61 µs | 200 µs | 16493 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a set grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 88 ns | 380 ns | 520 ns | 4.5 µs | 43 ms | 786432 | 0 |
| JDK | `TreeSet` | 1.4 µs | 2.3 µs | 6.0 µs | 8.1 µs | 93 µs | 477558 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 120 ns | 410 ns | 540 ns | 4.4 µs | 75 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListSet` | 2.8 µs | 6.2 µs | 9.8 µs | 14 µs | 94 µs | 277527 | 0 |
| j4work | `ObjectConcurrentHashSet` | 110 ns | 400 ns | 530 ns | 4.4 µs | 89 ms | 786431 | 0 |
| fastutil | `ObjectOpenHashSet` | 240 ns | 650 ns | 1.1 µs | 5.4 µs | 35 ms | 786432 | 0 |
| Eclipse | `UnifiedSet` | 130 ns | 430 ns | 560 ns | 4.4 µs | 85 ms | 786432 | 0 |
| JCTools | `NonBlockingHashSet` | 190 ns | 360 ns | 510 ns | 230 µs | 1.7 ms | 262199 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 130 ns | 310 ns | 410 ns | 20 µs |
| JDK | `HashSet` | HUGE | 390 ns | 720 ns | 1.0 µs | 29 µs |
| JDK | `TreeSet` | LARGE | 500 ns | 880 ns | 1.1 µs | 30 µs |
| JDK | `TreeSet` | HUGE | 1.5 µs | 2.3 µs | 6.5 µs | 31 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 150 ns | 310 ns | 400 ns | 11 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 380 ns | 720 ns | 3.5 µs | 31 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 970 ns | 1.9 µs | 4.5 µs | 30 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 3.3 µs | 6.4 µs | 10 µs | 60 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 110 ns | 300 ns | 380 ns | 12 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 420 ns | 720 ns | 1.0 µs | 28 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 67 ns | 250 ns | 340 ns | 9.0 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 260 ns | 560 ns | 730 ns | 38 µs |
| Eclipse | `UnifiedSet` | LARGE | 85 ns | 260 ns | 350 ns | 23 µs |
| Eclipse | `UnifiedSet` | HUGE | 320 ns | 670 ns | 820 ns | 30 µs |
| JCTools | `NonBlockingHashSet` | LARGE | 84 ns | 270 ns | 330 ns | 7.6 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 270 ns | 530 ns | 650 ns | 34 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 140 ns | 330 ns | 440 ns | 25 µs |
| JDK | `HashSet` | HUGE | 310 ns | 670 ns | 870 ns | 42 µs |
| JDK | `TreeSet` | LARGE | 260 ns | 430 ns | 530 ns | 30 µs |
| JDK | `TreeSet` | HUGE | 360 ns | 580 ns | 680 ns | 40 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 190 ns | 410 ns | 530 ns | 27 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 350 ns | 710 ns | 890 ns | 35 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 530 ns | 860 ns | 1.2 µs | 44 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 820 ns | 1.3 µs | 2.1 µs | 37 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 180 ns | 380 ns | 490 ns | 30 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 360 ns | 710 ns | 880 ns | 27 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 210 ns | 460 ns | 620 ns | 28 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 400 ns | 790 ns | 1.1 µs | 39 µs |
| Eclipse | `UnifiedSet` | LARGE | 160 ns | 410 ns | 520 ns | 11 µs |
| Eclipse | `UnifiedSet` | HUGE | 330 ns | 700 ns | 890 ns | 320 µs |
| JCTools | `NonBlockingHashSet` | LARGE | 230 ns | 450 ns | 570 ns | 610 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 350 ns | 590 ns | 120 µs | 30 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 47 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

