# Maps: tail latency, object keys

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

![Bar chart of the slowest put while a map grows from empty to MEDIUM: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-medium.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 110 ns | 5.0 µs | 17 µs | 17 µs | 17 µs | 192 | 0 |
| JDK | `TreeMap` | 320 ns | 1.2 µs | 4.0 µs | 4.0 µs | 4.0 µs | 132 | 0 |
| JDK | `ConcurrentHashMap` | 140 ns | 22 µs | 71 µs | 71 µs | 71 µs | 191 | 0 |
| JDK | `ConcurrentSkipListMap` | 1.1 µs | 4.4 µs | 12 µs | 12 µs | 12 µs | 1 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 1.6 µs | 48 µs | 130 µs | 130 µs | 130 µs | 191 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 1.3 µs | 39 µs | 100 µs | 100 µs | 100 µs | 191 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 120 ns | 8.5 µs | 23 µs | 23 µs | 23 µs | 192 | 0 |
| Eclipse | `UnifiedMap` | 93 ns | 7.4 µs | 24 µs | 24 µs | 24 µs | 192 | 0 |
| JCTools | `NonBlockingHashMap` | 410 ns | 9.6 µs | 45 µs | 45 µs | 45 µs | 84 | 0 |
| Scala | `TrieMap` | 1.1 µs | 7.2 µs | 10 µs | 10 µs | 10 µs | 1 | 0 |

### Growing to LARGE

![Bar chart of the slowest put while a map grows from empty to LARGE: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-large.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 52 ns | 130 ns | 240 ns | 66 µs | 4.2 ms | 49152 | 0 |
| JDK | `TreeMap` | 480 ns | 830 ns | 1.0 µs | 4.9 µs | 9.9 µs | 35443 | 0 |
| JDK | `ConcurrentHashMap` | 69 ns | 150 ns | 240 ns | 32 µs | 2.5 ms | 49151 | 0 |
| JDK | `ConcurrentSkipListMap` | 900 ns | 2.1 µs | 3.0 µs | 6.0 µs | 23 µs | 46519 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 84 ns | 210 ns | 330 ns | 43 µs | 3.2 ms | 49151 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 75 ns | 160 ns | 260 ns | 41 µs | 2.9 ms | 49151 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 62 ns | 250 ns | 500 ns | 90 µs | 6.3 ms | 49152 | 0 |
| Eclipse | `UnifiedMap` | 59 ns | 170 ns | 300 ns | 56 µs | 3.0 ms | 49152 | 0 |
| JCTools | `NonBlockingHashMap` | 94 ns | 180 ns | 390 ns | 61 µs | 200 µs | 16493 | 0 |
| Scala | `TrieMap` | 200 ns | 410 ns | 540 ns | 6.1 µs | 18 µs | 40840 | 0 |

### Growing to HUGE

![Bar chart of the slowest put while a map grows from empty to HUGE: the median over the recorded runs of each run's maximum.](figures/tail-object-keys-growth-huge.svg)

| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |
|---|---|--:|--:|--:|--:|--:|--:|--:|
| JDK | `HashMap` | 94 ns | 380 ns | 520 ns | 4.6 µs | 45 ms | 786432 | 0 |
| JDK | `TreeMap` | 1.4 µs | 2.3 µs | 6.3 µs | 8.5 µs | 89 µs | 493329 | 0 |
| JDK | `ConcurrentHashMap` | 120 ns | 400 ns | 540 ns | 4.2 µs | 82 ms | 786431 | 0 |
| JDK | `ConcurrentSkipListMap` | 2.8 µs | 6.1 µs | 10 µs | 15 µs | 90 µs | 462381 | 0 |
| j4work | `ObjectObjectConcurrentHashMap` | 130 ns | 410 ns | 550 ns | 4.5 µs | 87 ms | 786431 | 0 |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 130 ns | 410 ns | 560 ns | 4.5 µs | 90 ms | 786431 | 0 |
| fastutil | `Object2ObjectOpenHashMap` | 270 ns | 740 ns | 1.2 µs | 5.9 µs | 67 ms | 786432 | 0 |
| Eclipse | `UnifiedMap` | 160 ns | 490 ns | 620 ns | 4.5 µs | 110 ms | 786432 | 0 |
| JCTools | `NonBlockingHashMap` | 190 ns | 360 ns | 520 ns | 380 µs | 1.6 ms | 262199 | 0 |
| Scala | `TrieMap` | 420 ns | 720 ns | 890 ns | 6.6 µs | 33 ms | 601209 | 1 |

### A lookup on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 140 ns | 320 ns | 410 ns | 12 µs |
| JDK | `HashMap` | HUGE | 500 ns | 840 ns | 4.1 µs | 32 µs |
| JDK | `TreeMap` | LARGE | 500 ns | 880 ns | 1.1 µs | 29 µs |
| JDK | `TreeMap` | HUGE | 1.6 µs | 2.4 µs | 6.6 µs | 33 µs |
| JDK | `ConcurrentHashMap` | LARGE | 160 ns | 330 ns | 420 ns | 12 µs |
| JDK | `ConcurrentHashMap` | HUGE | 520 ns | 860 ns | 4.3 µs | 30 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 1.0 µs | 1.8 µs | 4.6 µs | 30 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 3.5 µs | 6.6 µs | 10 µs | 66 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 160 ns | 330 ns | 420 ns | 12 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 510 ns | 840 ns | 4.1 µs | 35 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 160 ns | 360 ns | 460 ns | 32 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 520 ns | 840 ns | 1.2 µs | 30 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 93 ns | 300 ns | 410 ns | 12 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 400 ns | 660 ns | 4.1 µs | 41 µs |
| Eclipse | `UnifiedMap` | LARGE | 85 ns | 280 ns | 370 ns | 8.6 µs |
| Eclipse | `UnifiedMap` | HUGE | 420 ns | 730 ns | 890 ns | 24 µs |
| JCTools | `NonBlockingHashMap` | LARGE | 86 ns | 260 ns | 340 ns | 11 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 380 ns | 610 ns | 750 ns | 28 µs |
| Scala | `TrieMap` | LARGE | 340 ns | 590 ns | 2.1 µs | 46 µs |
| Scala | `TrieMap` | HUGE | 720 ns | 1.7 µs | 4.7 µs | 32 µs |

### An insert and remove pair on a full container

| implementation | class | size | p50 | p99 | p99.9 | slowest |
|---|---|---|--:|--:|--:|--:|
| JDK | `HashMap` | LARGE | 140 ns | 350 ns | 460 ns | 12 µs |
| JDK | `HashMap` | HUGE | 310 ns | 680 ns | 910 ns | 41 µs |
| JDK | `TreeMap` | LARGE | 240 ns | 410 ns | 500 ns | 26 µs |
| JDK | `TreeMap` | HUGE | 380 ns | 600 ns | 690 ns | 40 µs |
| JDK | `ConcurrentHashMap` | LARGE | 190 ns | 420 ns | 540 ns | 24 µs |
| JDK | `ConcurrentHashMap` | HUGE | 350 ns | 710 ns | 890 ns | 33 µs |
| JDK | `ConcurrentSkipListMap` | LARGE | 520 ns | 870 ns | 1.2 µs | 25 µs |
| JDK | `ConcurrentSkipListMap` | HUGE | 870 ns | 1.3 µs | 2.3 µs | 39 µs |
| j4work | `ObjectObjectConcurrentHashMap` | LARGE | 200 ns | 420 ns | 540 ns | 26 µs |
| j4work | `ObjectObjectConcurrentHashMap` | HUGE | 360 ns | 720 ns | 900 ns | 31 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | LARGE | 190 ns | 400 ns | 520 ns | 27 µs |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | HUGE | 350 ns | 710 ns | 890 ns | 48 µs |
| fastutil | `Object2ObjectOpenHashMap` | LARGE | 230 ns | 520 ns | 700 ns | 26 µs |
| fastutil | `Object2ObjectOpenHashMap` | HUGE | 420 ns | 800 ns | 1.1 µs | 31 µs |
| Eclipse | `UnifiedMap` | LARGE | 180 ns | 430 ns | 550 ns | 17 µs |
| Eclipse | `UnifiedMap` | HUGE | 360 ns | 730 ns | 900 ns | 220 µs |
| JCTools | `NonBlockingHashMap` | LARGE | 230 ns | 450 ns | 570 ns | 620 µs |
| JCTools | `NonBlockingHashMap` | HUGE | 450 ns | 720 ns | 150 µs | 31 ms |
| Scala | `TrieMap` | LARGE | 480 ns | 790 ns | 2.8 µs | 36 µs |
| Scala | `TrieMap` | HUGE | 800 ns | 2.1 µs | 5.5 µs | 92 µs |

### Writes while snapshots are taken

A structure with an O(1) snapshot hands one out by freezing what it holds, and the next write has to copy the path it
changes. So what does a write cost while a reader keeps taking snapshots? These cells time what their namesakes above
time, with a **snapshotter** thread beside the timed one: it takes a snapshot of the same container, drops it, parks for
1.0 ms and repeats. The four-writer scenario adds three untimed writers that churn the container on keys of their own.
All the threads are running before the first timed operation and are joined after the last. The score is the same
statistic as without snapshots (the slowest put while growing, the 99.9th percentile of an insert and remove pair), so
the tables above and these read side by side. Every figure is the median over the recorded runs of that statistic. The
loop is closed, as above. The snapshotter competes with the timed thread for a processor only when the host has fewer
free cores than threads.

#### Growing while snapshots are taken

| implementation | class | size | p50 | p99 | p99.9 | slowest | snapshots | snapshot p50 | snapshot p99 | snapshot p99.9 | slowest snapshot |
|---|---|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Scala | `TrieMap` | MEDIUM | 430 ns | 8.3 µs | 14 µs | 14 µs | 1 | 9.3 µs | 9.3 µs | 9.3 µs | 9.3 µs |
| Scala | `TrieMap` | LARGE | 310 ns | 2.2 µs | 4.9 µs | 18 µs | 38 | 1.4 µs | 9.9 µs | 9.9 µs | 9.9 µs |
| Scala | `TrieMap` | HUGE | 2.8 µs | 5.3 µs | 11 µs | 3.3 ms | 2.54K | 800 ns | 1.5 µs | 7.9 µs | 15 µs |

#### An insert and remove pair while snapshots are taken

| implementation | class | size | p50 | p99 | p99.9 | slowest | snapshots | snapshot p50 | snapshot p99 | snapshot p99.9 | slowest snapshot |
|---|---|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Scala | `TrieMap` | LARGE | 1.7 µs | 3.2 µs | 9.5 µs | 87 µs | 613 | 1.1 µs | 2.4 µs | 20 µs | 20 µs |
| Scala | `TrieMap` | HUGE | 3.5 µs | 5.2 µs | 12 µs | 89 µs | 1.27K | 820 ns | 1.8 µs | 11 µs | 15 µs |

#### The same with 3 more writers

| implementation | class | size | p50 | p99 | p99.9 | slowest | snapshots | snapshot p50 | snapshot p99 | snapshot p99.9 | slowest snapshot | writer operations |
|---|---|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Scala | `TrieMap` | LARGE | 690 ns | 2.8 µs | 13 µs | 89 µs | 408 | 910 ns | 1.9 µs | 11 µs | 11 µs | 1.20M |
| Scala | `TrieMap` | HUGE | 3.3 µs | 5.7 µs | 17 µs | 36 ms | 1.16K | 780 ns | 1.8 µs | 9.2 µs | 25 µs | 1.23M |

The recorder's own timer, two clock reads around an empty section, cost 24 ns (median) and 45 ns (99th percentile)
before the first cell of this page and 24 and 26 ns after it. Nothing is subtracted from the numbers above.

