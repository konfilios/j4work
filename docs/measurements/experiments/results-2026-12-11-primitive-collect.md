# Results: what collecting into a concurrent map costs, 2026-12-11

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-11 on a quiet host with 8 logical processors: 9 interleaved rounds, on one benchmark thread, with a
control, of collecting 10,000 and 1,000,000 distinct int keys into a concurrent map of each key to the same key as a
`long`. Against the JDK's `Collectors.toConcurrentMap` on a parallel stream of boxed integers, the collector of the
primitive collections on an unboxed parallel stream takes 1.14 (rounds 1.09 to 1.17) at 10,000 keys and 0.88 (rounds
0.85 to 0.90) at 1,000,000, and the same collector on the boxed stream takes 1.11 and 0.88. A loop of `put` on one
thread takes 0.84 and 0.95.

**The question.** What does it cost to collect a parallel stream into an `IntLongConcurrentHashMap`, against the JDK's
`Collectors.toConcurrentMap` on the same keys, at 10,000 and at 1,000,000 keys? The result is reported and no limit is
set for it.

**The answer.** (1) At 10,000 keys both collectors of the primitive collections take about 1.1 times the time of the
JDK: 1.11 (1.06 to 1.13) for the collector on the boxed stream and 1.14 (1.09 to 1.17) for the collector on the unboxed
stream. At 1,000,000 keys both take about 0.88 (0.84 to 0.90 and 0.85 to 0.90). (2) The control, the JDK's collector
against a second fork of itself, has its median at 0.99 and 1.01, and its rounds range from 0.95 to 1.04, so a
difference of 0.10 or more is above the noise of the run. (3) The loop of `put` takes 0.84 and 0.95 of the JDK's time,
on one thread. It pre-sizes its map and runs on one thread, while the collectors start with an empty map and use the
common pool of the host, so it is not a comparison of like with like; it shows what the single-threaded work of filling
a map costs. (4) Before the collectors were concurrent the same call took far more, see the second section.

**What is not answered.** The runs do not say why the collectors are slower at 10,000 keys and faster at 1,000,000, and
they do not measure other key counts, other value types or a collector that merges duplicate keys.

## Setup

- **Benchmark.** `PrimitiveCollectBenchmark` of the public module `verification/j4work-collections-benchmarks`. It
  collects `size` distinct int keys, the multiples of 7,919, into a concurrent map of key to the same key as a `long`,
  in four ways, and each method returns its map. `jdkToConcurrentMap` is the JDK's `Collectors.toConcurrentMap` on a
  parallel stream of boxed integers; `objectCollector` is the collector of the primitive collections on the same boxed
  parallel stream; `primitiveCollector` is the same collector on a parallel enhanced int stream of an `int[]`; `putLoop`
  is a loop of `put` on one thread into a map that is pre-sized. The three collector arms run their parallel stream on
  the common fork-join pool of the host themselves, so the suite runs one benchmark thread. The source arrays are filled
  at set-up and not modified during the run.
- **Arms and ratios.** Every ratio is the time of the arm over the time of `jdkToConcurrentMap` collecting the same
  keys, so a value below 1 is faster than the JDK and a ratio above 1 means the numerator arm is slower (average time
  per operation). The control is `jdkToConcurrentMap` against a second fork of itself. No gate applies: the page
  reports.
- **Protocol.** 9 rounds interleaved, 1 benchmark thread, JMH warm-up of 3 iterations of 1 s and 5 measured iterations
  of 1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Runs.** The tables 1 and 2 are the run `20261211T075311Z`, with the collectors concurrent; the tables 3 and 4 are
  the run `20261211T063401Z`, before they were. Both ran on the same kind of quiet host with 8 logical processors. Load
  average of the run `20261211T075311Z` before 0.38 1.46 2.55, after 6.36 6.06 4.75; of the run `20261211T063401Z`
  before 0.45 3.37 4.31, after 6.98 6.06 5.36. The load during the rounds, 4.55 to 7.52 in the one-minute figure after
  the first round of the first run, is the benchmark's own parallel streams, which occupy the 8 cores while an arm runs,
  not another program; the bound of 3.0 of the [method](../method.md) is about other programs, and the control in the
  same rounds is the check that the host did not distort the comparison. Raw files of the run after the change:
  [header](../../../data/experiments/raw/primitive-collect-after-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-collect-after-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-collect-after-9-rounds-paired-raw.json). Raw files of the run before
  the change: [header](../../../data/experiments/raw/primitive-collect-before-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-collect-before-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-collect-before-9-rounds-paired-raw.json).
- **A disturbed run.** The run `20261211T061344Z` was made on the code of the run before the change and ran while
  another program was using the host: its control ranges between rounds up to 1.59 at 1,000,000 keys and up to 2.04 at
  10,000 keys, and its medians agree with those of the run before the change. It is recorded like the others and
  superseded by that run: [header](../../../data/experiments/raw/primitive-collect-disturbed-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-collect-disturbed-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-collect-disturbed-9-rounds-paired-raw.json).
- **Data.** Tables 1 to 4 are the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-11-primitive-collect.json) holds the tables as printed on
  this page.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run `java
  -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-collect 9 1 - - aa`. The ratios, not the absolute
  times, are what should come out again.

## Nine rounds of the collectors

Median, lowest and highest of the nine per-round ratios to the JDK's `Collectors.toConcurrentMap`. A ratio above 1 means
the arm is slower than the JDK, and a ratio below 1 means it is faster. The last row of each table is the control. There
is one chart per key count.

### Table 1: collecting 10,000 keys, nine rounds, collectors concurrent

![Table 1: collecting 10,000 keys, nine rounds, collectors concurrent: median ratio by pair: 4 bars, from 0.840× (putLoop/jdkToConcurrentMap) to 1.14× (primitiveCollector/jdkToConcurrentMap)](figures/results-2026-12-11-primitive-collect-t0-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| objectCollector/jdkToConcurrentMap | 1.11 | 1.06 | 1.13 |
| primitiveCollector/jdkToConcurrentMap | 1.14 | 1.09 | 1.17 |
| putLoop/jdkToConcurrentMap | 0.84 | 0.83 | 0.86 |
| jdkToConcurrentMap/jdkToConcurrentMap | 0.99 | 0.95 | 1.02 |

### Table 2: collecting 1,000,000 keys, nine rounds, collectors concurrent

![Table 2: collecting 1,000,000 keys, nine rounds, collectors concurrent: median ratio by pair: 4 bars, from 0.880× (objectCollector/jdkToConcurrentMap) to 1.01× (jdkToConcurrentMap/jdkToConcurrentMap)](figures/results-2026-12-11-primitive-collect-t1-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| objectCollector/jdkToConcurrentMap | 0.88 | 0.84 | 0.90 |
| primitiveCollector/jdkToConcurrentMap | 0.88 | 0.85 | 0.90 |
| putLoop/jdkToConcurrentMap | 0.95 | 0.94 | 1.01 |
| jdkToConcurrentMap/jdkToConcurrentMap | 1.01 | 0.98 | 1.04 |

## Before the collectors were concurrent

Until the run above, `collect(collector)` on an enhanced stream was the JDK's three-argument collect: each split of a
parallel stream got a map of its own, and the maps were merged entry by entry at the end. `primitiveCollector` took 6.26
times the time of the JDK at 10,000 keys and 2.82 at 1,000,000 in the run `20261211T063401Z`, and takes 1.14 (rounds
1.09 to 1.17) and 0.88 (rounds 0.85 to 0.90) in the run after the collectors became concurrent, which is the concurrent
map filled by every split. The collector on the boxed stream shows 1.12 and 0.84 in the earlier run and 1.11 and 0.88 in
the later one, so those two cells agree between the runs.

### Table 3: collecting 10,000 keys, nine rounds, before the collectors were concurrent

![Table 3: collecting 10,000 keys, nine rounds, before the collectors were concurrent: median ratio by pair: 4 bars, from 0.830× (putLoop/jdkToConcurrentMap) to 6.26× (primitiveCollector/jdkToConcurrentMap)](figures/results-2026-12-11-primitive-collect-t2-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| objectCollector/jdkToConcurrentMap | 1.12 | 1.09 | 1.14 |
| primitiveCollector/jdkToConcurrentMap | 6.26 | 6.02 | 6.40 |
| putLoop/jdkToConcurrentMap | 0.83 | 0.82 | 0.85 |
| jdkToConcurrentMap/jdkToConcurrentMap | 0.99 | 0.99 | 1.02 |

### Table 4: collecting 1,000,000 keys, nine rounds, before the collectors were concurrent

![Table 4: collecting 1,000,000 keys, nine rounds, before the collectors were concurrent: median ratio by pair: 4 bars, from 0.840× (objectCollector/jdkToConcurrentMap) to 2.82× (primitiveCollector/jdkToConcurrentMap)](figures/results-2026-12-11-primitive-collect-t3-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| objectCollector/jdkToConcurrentMap | 0.84 | 0.81 | 0.87 |
| primitiveCollector/jdkToConcurrentMap | 2.82 | 2.69 | 2.93 |
| putLoop/jdkToConcurrentMap | 0.96 | 0.92 | 1.02 |
| jdkToConcurrentMap/jdkToConcurrentMap | 1.00 | 0.96 | 1.09 |

## Reading

At 10,000 keys both collectors of the primitive collections take about 1.1 times the time of the JDK and at 1,000,000
keys about 0.88; the controls have their medians between 0.99 and 1.01. The loop of `put` is the fastest arm at 10,000
keys, 0.84, and at 1,000,000 keys it takes 0.95 while both collectors take 0.88. The page does not rank the collectors
against it, because it fills a pre-sized map on one thread. The runs do not separate the cost of the concurrent map
from the cost of the common pool.
