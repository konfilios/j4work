# Results: a primitive stream against the JDK's boxed stream, 2026-12-11

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-11 on a quiet host with 8 logical processors: 9 interleaved rounds, on one benchmark thread, with a
control, of a sequential sum over the elements of an `IntConcurrentHashSet`, through its enhanced unboxed stream,
against the same sum over the boxed stream of the JDK's `ConcurrentHashMap.newKeySet()`, at 10,000 and at 1,000,000
entries. The result is that the measurement shows no difference: the ratio is 1.02 (rounds 0.99 to 1.10) at 10,000
entries and 0.99 (rounds 0.98 to 1.19) at 1,000,000, and the controls are 0.99 and 1.00.

**The question.** Does a sequential sum over the unboxed stream of the primitive int set cost more or less than the same
sum over the boxed stream of the JDK's key set? The result is reported and no limit is set for it.

**The answer.** (1) At 10,000 entries the primitive stream takes 1.02 times the time of the JDK's boxed stream, with
rounds from 0.99 to 1.10, and the control, the JDK's stream against a second fork of itself, has its median at 0.99 and
its rounds from 0.97 to 1.02. (2) At 1,000,000 entries the ratio is 0.99, with rounds from 0.98 to 1.19, and the control
has its median at 1.00 and its rounds from 0.98 to 1.02. (3) The medians lie inside the rounds of the controls, so the
measurement shows no difference in either size. The highest round of each size, 1.10 and 1.19, is one round that the
other eight do not repeat; the page draws no conclusion from it. (4) The last round ended at a one-minute load of 3.02,
just above the bound of 3.0 of the [method](../method.md); the medians do not depend on that round.

**What is not answered.** The run measures one pass of a sum and no other pipeline stage, one thread, and a set that is
not modified during the run. It says nothing about the parallel stream or about the other collections.

## Setup

- **Benchmark.** `PrimitiveStreamSumBenchmark` of the public module `verification/j4work-collections-benchmarks`. It
  adds up, on one thread, the elements of a set of `size` distinct ints through its sequential stream, with the keys the
  multiples of 7,919. `jdkBoxed` is the key set of the JDK's `ConcurrentHashMap` of boxed integers, unboxed in a
  `mapToLong` stage; `primitive` is the enhanced int stream of the `IntConcurrentHashSet`, widened to `long`. The sets
  are filled at set-up and not modified during the run, and the method returns the sum.
- **Arms and ratios.** Every ratio is the time of `primitive` over the time of `jdkBoxed` on the same keys, so a value
  below 1 is faster than the JDK and a ratio above 1 means the primitive stream is slower (average time per operation).
  The control is `jdkBoxed` against a second fork of itself. No gate applies: the page reports.
- **Protocol.** 9 rounds interleaved, 1 benchmark thread, JMH warm-up of 3 iterations of 1 s and 5 measured iterations
  of 1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Run.** `20261211T053823Z`. Load average before 0.42 1.27 2.68, after 3.02 1.55 2.18; the rounds started at a
  one-minute load between 0.62 and 1.05, and the last round ended at 3.02. Raw files:
  [header](../../../data/experiments/raw/primitive-stream-vs-jdk-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-stream-vs-jdk-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-stream-vs-jdk-9-rounds-paired-raw.json).
- **Data.** Tables 1 and 2 are the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-11-primitive-stream-vs-jdk.json) holds the tables as printed
  on this page.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run `java
  -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-stream-vs-jdk 9 1 - - aa`. The ratios, not the
  absolute times, are what should come out again.

## Nine rounds of the sum

Median, lowest and highest of the nine per-round ratios of the primitive stream to the JDK's boxed stream. The last row
of each table is the control. There is one chart per size.

### Table 1: a sequential sum over 10,000 entries, nine rounds

![Table 1: a sequential sum over 10,000 entries, nine rounds: median ratio by pair: 2 bars, from 0.990× (jdkBoxed/jdkBoxed) to 1.02× (primitive/jdkBoxed)](figures/results-2026-12-11-primitive-stream-vs-jdk-t0-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| primitive/jdkBoxed | 1.02 | 0.99 | 1.10 |
| jdkBoxed/jdkBoxed | 0.99 | 0.97 | 1.02 |

### Table 2: a sequential sum over 1,000,000 entries, nine rounds

![Table 2: a sequential sum over 1,000,000 entries, nine rounds: median ratio by pair: 2 bars, from 0.990× (primitive/jdkBoxed) to 1.00× (jdkBoxed/jdkBoxed)](figures/results-2026-12-11-primitive-stream-vs-jdk-t1-pairs.svg)

| ratio | median | min | max |
|---|--:|--:|--:|
| primitive/jdkBoxed | 0.99 | 0.98 | 1.19 |
| jdkBoxed/jdkBoxed | 1.00 | 0.98 | 1.02 |

## Reading

The measurement shows no difference between the unboxed stream of the primitive set and the boxed stream of the JDK's
set for a sequential sum: 1.02 at 10,000 entries and 0.99 at 1,000,000, against controls of 0.99 and 1.00 whose rounds
span the same range.
