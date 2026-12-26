# Sets: tail latency, int keys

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

![Bar chart of the slowest put while a set grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 110 ns | 5.0 µs | 11 µs | 11 µs | 11 µs | 192 | 0 |
| JDK | `TreeSet` | 320 ns | 1.8 µs | 8.1 µs | 8.1 µs | 8.1 µs | 2 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 130 ns | 22 µs | 75 µs | 75 µs | 75 µs | 191 | 0 |
| JDK | `ConcurrentSkipListSet` | 480 ns | 5.3 µs | 12 µs | 12 µs | 12 µs | 7 | 0 |
| j4work | `ObjectConcurrentHashSet` | 800 ns | 74 µs | 230 µs | 230 µs | 230 µs | 191 | 0 |
| j4work | `IntConcurrentHashSet` | 590 ns | 37 µs | 110 µs | 110 µs | 110 µs | 191 | 0 |
| j4work | `IntConcurrentSkipListSet` | 310 ns | 6.9 µs | 32 µs | 32 µs | 32 µs | 127 | 0 |
| fastutil | `ObjectOpenHashSet` | 100 ns | 7.8 µs | 19 µs | 19 µs | 19 µs | 192 | 0 |
| fastutil | `IntOpenHashSet` | 91 ns | 6.5 µs | 15 µs | 15 µs | 15 µs | 192 | 0 |
| Eclipse | `UnifiedSet` | 88 ns | 8.0 µs | 19 µs | 19 µs | 19 µs | 192 | 0 |
| Eclipse | `IntHashSet` | 180 ns | 10 µs | 28 µs | 28 µs | 28 µs | 128 | 0 |
| JCTools | `NonBlockingHashSet` | 190 ns | 5.5 µs | 36 µs | 36 µs | 36 µs | 107 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a set grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 37 ns | 95 ns | 290 ns | 14 µs | 850 µs | 49152 | 0 |
| JDK | `TreeSet` | 320 ns | 590 ns | 780 ns | 4.6 µs | 11 µs | 8648 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 54 ns | 110 ns | 180 ns | 140 µs | 2.7 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListSet` | 510 ns | 1.2 µs | 1.5 µs | 4.5 µs | 9.0 µs | 34419 | 0 |
| j4work | `ObjectConcurrentHashSet` | 50 ns | 140 ns | 340 ns | 44 µs | 2.7 ms | 49151 | 0 |
| j4work | `IntConcurrentHashSet` | 58 ns | 130 ns | 210 ns | 42 µs | 2.8 ms | 49151 | 0 |
| j4work | `IntConcurrentSkipListSet` | 360 ns | 820 ns | 1.1 µs | 3.0 µs | 7.9 µs | 18489 | 0 |
| fastutil | `ObjectOpenHashSet` | 50 ns | 110 ns | 170 ns | 10 µs | 740 µs | 49152 | 0 |
| fastutil | `IntOpenHashSet` | 46 ns | 91 ns | 130 ns | 48 µs | 530 µs | 49152 | 0 |
| Eclipse | `UnifiedSet` | 41 ns | 86 ns | 140 ns | 37 µs | 980 µs | 49152 | 0 |
| Eclipse | `IntHashSet` | 41 ns | 100 ns | 170 ns | 9.4 µs | 540 µs | 32768 | 0 |
| JCTools | `NonBlockingHashSet` | 96 ns | 160 ns | 430 ns | 58 µs | 200 µs | 16783 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a set grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-int-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashSet` | 64 ns | 300 ns | 420 ns | 4.3 µs | 31 ms | 786432 | 0 |
| JDK | `TreeSet` | 1.1 µs | 1.9 µs | 5.1 µs | 7.3 µs | 160 µs | 522091 | 0 |
| JDK | `ConcurrentHashMap.newKeySet()` | 93 ns | 330 ns | 430 ns | 4.3 µs | 73 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListSet` | 1.9 µs | 4.6 µs | 9.0 µs | 12 µs | 110 µs | 386078 | 0 |
| j4work | `ObjectConcurrentHashSet` | 76 ns | 310 ns | 430 ns | 4.0 µs | 76 ms | 786431 | 0 |
| j4work | `IntConcurrentHashSet` | 79 ns | 240 ns | 330 ns | 3.1 µs | 76 ms | 786431 | 0 |
| j4work | `IntConcurrentSkipListSet` | 1.2 µs | 4.0 µs | 6.6 µs | 9.5 µs | 99 µs | 433834 | 0 |
| fastutil | `ObjectOpenHashSet` | 140 ns | 440 ns | 4.1 µs | 7.3 µs | 31 ms | 786432 | 0 |
| fastutil | `IntOpenHashSet` | 53 ns | 160 ns | 270 ns | 360 ns | 6.9 ms | 786432 | 0 |
| Eclipse | `UnifiedSet` | 60 ns | 230 ns | 320 ns | 970 ns | 81 ms | 786432 | 0 |
| Eclipse | `IntHashSet` | 55 ns | 190 ns | 290 ns | 550 ns | 8.9 ms | 524288 | 0 |
| JCTools | `NonBlockingHashSet` | 180 ns | 310 ns | 430 ns | 81 µs | 1.6 ms | 262195 | 0 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 94 ns | 300 ns | 410 ns | 18 µs |
| JDK | `HashSet` | HUGE | 350 ns | 580 ns | 700 ns | 13 µs |
| JDK | `TreeSet` | LARGE | 320 ns | 510 ns | 640 ns | 25 µs |
| JDK | `TreeSet` | HUGE | 1.3 µs | 2.0 µs | 6.1 µs | 39 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 91 ns | 180 ns | 300 ns | 10 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 350 ns | 580 ns | 720 ns | 32 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 540 ns | 1.0 µs | 1.3 µs | 39 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 2.4 µs | 5.0 µs | 9.4 µs | 60 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 87 ns | 230 ns | 320 ns | 11 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 360 ns | 600 ns | 5.2 µs | 26 µs |
| j4work | `IntConcurrentHashSet` | LARGE | 59 ns | 140 ns | 230 ns | 11 µs |
| j4work | `IntConcurrentHashSet` | HUGE | 230 ns | 450 ns | 3.9 µs | 29 µs |
| j4work | `IntConcurrentSkipListSet` | LARGE | 380 ns | 730 ns | 980 ns | 22 µs |
| j4work | `IntConcurrentSkipListSet` | HUGE | 1.8 µs | 4.8 µs | 7.8 µs | 56 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 66 ns | 190 ns | 280 ns | 8.7 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 250 ns | 770 ns | 3.8 µs | 30 µs |
| fastutil | `IntOpenHashSet` | LARGE | 39 ns | 91 ns | 160 ns | 8.2 µs |
| fastutil | `IntOpenHashSet` | HUGE | 110 ns | 280 ns | 370 ns | 11 µs |
| Eclipse | `UnifiedSet` | LARGE | 78 ns | 180 ns | 290 ns | 9.2 µs |
| Eclipse | `UnifiedSet` | HUGE | 240 ns | 440 ns | 550 ns | 23 µs |
| Eclipse | `IntHashSet` | LARGE | 46 ns | 110 ns | 170 ns | 8.7 µs |
| Eclipse | `IntHashSet` | HUGE | 120 ns | 290 ns | 390 ns | 14 µs |
| JCTools | `NonBlockingHashSet` | LARGE | 140 ns | 350 ns | 460 ns | 24 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 250 ns | 470 ns | 3.9 µs | 19 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashSet` | LARGE | 73 ns | 180 ns | 300 ns | 8.4 µs |
| JDK | `HashSet` | HUGE | 240 ns | 450 ns | 570 ns | 27 µs |
| JDK | `TreeSet` | LARGE | 110 ns | 220 ns | 340 ns | 22 µs |
| JDK | `TreeSet` | HUGE | 210 ns | 430 ns | 520 ns | 23 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | LARGE | 110 ns | 220 ns | 340 ns | 12 µs |
| JDK | `ConcurrentHashMap.newKeySet()` | HUGE | 280 ns | 490 ns | 600 ns | 27 µs |
| JDK | `ConcurrentSkipListSet` | LARGE | 290 ns | 530 ns | 670 ns | 34 µs |
| JDK | `ConcurrentSkipListSet` | HUGE | 610 ns | 890 ns | 1.0 µs | 30 µs |
| j4work | `ObjectConcurrentHashSet` | LARGE | 110 ns | 260 ns | 350 ns | 8.6 µs |
| j4work | `ObjectConcurrentHashSet` | HUGE | 280 ns | 510 ns | 4.4 µs | 50 µs |
| j4work | `IntConcurrentHashSet` | LARGE | 87 ns | 170 ns | 250 ns | 11 µs |
| j4work | `IntConcurrentHashSet` | HUGE | 170 ns | 350 ns | 450 ns | 31 µs |
| j4work | `IntConcurrentSkipListSet` | LARGE | 180 ns | 300 ns | 370 ns | 30 µs |
| j4work | `IntConcurrentSkipListSet` | HUGE | 220 ns | 450 ns | 570 ns | 42 µs |
| fastutil | `ObjectOpenHashSet` | LARGE | 130 ns | 360 ns | 540 ns | 19 µs |
| fastutil | `ObjectOpenHashSet` | HUGE | 370 ns | 730 ns | 1.0 µs | 36 µs |
| fastutil | `IntOpenHashSet` | LARGE | 71 ns | 150 ns | 240 ns | 7.5 µs |
| fastutil | `IntOpenHashSet` | HUGE | 120 ns | 310 ns | 410 ns | 29 µs |
| Eclipse | `UnifiedSet` | LARGE | 95 ns | 270 ns | 370 ns | 11 µs |
| Eclipse | `UnifiedSet` | HUGE | 240 ns | 470 ns | 590 ns | 38 µs |
| Eclipse | `IntHashSet` | LARGE | 69 ns | 170 ns | 230 ns | 1.2 ms |
| Eclipse | `IntHashSet` | HUGE | 140 ns | 320 ns | 420 ns | 17 ms |
| JCTools | `NonBlockingHashSet` | LARGE | 210 ns | 420 ns | 530 ns | 620 µs |
| JCTools | `NonBlockingHashSet` | HUGE | 340 ns | 570 ns | 110 µs | 49 ms |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 25 and 46 ns after it. Nothing is subtracted from the numbers above.

