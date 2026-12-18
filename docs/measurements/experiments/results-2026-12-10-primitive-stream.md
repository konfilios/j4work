# Results: what a stream costs against the iterator, 2026-12-10

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-10 on a quiet host: 9 interleaved rounds of the sum of a set of `int` and of the keys and the values
of an int-to-double map, at 10,000 and at 1,000,000 entries, by the primitive iterator, by `forEach`, by the stream and
by the parallel stream, on one benchmark thread, with a control. The result is that the sequential stream takes 1.26 to
1.43 times the time of the iterator loop, that `forEach` takes 1.03 to 1.04 at 10,000 entries and 1.25 to 1.30 at
1,000,000, and that the parallel stream takes 0.25 to 0.27 of the iterator's time at 10,000 entries and 0.17 to 0.19 at
1,000,000.

**The question.** What does a sum over a stream cost against the loop over the primitive iterator and against
`forEach`, on `IntConcurrentHashSet` and on `IntDoubleConcurrentHashMap`, at 10,000 and at 1,000,000 entries, with the
collection not modified during the run? The result is reported and no limit is set for it.

**The answer.** (1) The sequential stream against the iterator, as the median over nine rounds: 1.26 for the set at
10,000 entries and 1.31 at 1,000,000, 1.26 and 1.31 for the keys of the map, and 1.32 and 1.43 for its values. The
control, the iterator against a second fork of itself, has its median between 0.99 and 1.01 in every cell, so these
differences lie far outside the noise of the run. (2) `forEach` against the iterator: 1.03 to 1.04 at 10,000 entries and
1.25 to 1.30 at 1,000,000. The `forEach` arm adds into a field of the benchmark state, because an action that sums has
to write somewhere, while the iterator loop adds into a local variable. (3) The parallel stream against the iterator:
0.25 to 0.27 at 10,000 entries and 0.17 to 0.19 at 1,000,000, on the cores of this host through the common pool of the
JDK. The host has 8 logical processors, so the figure is a fact about this host and its core count, not about the
stream.

**What is not answered.** The run does not say why the sequential stream is slower than the iterator loop: the
spliterator, the stream pipeline and the compensated summation of doubles that the JDK uses for the sum of the values
are all candidates, and the run does not separate them. It does not measure a boxed stream, and it does not measure a
collection that is modified during the traversal.

## Setup

- **Benchmark.** `PrimitiveStreamBenchmark` of the public module `verification/j4work-collections-benchmarks`. An
  `IntConcurrentHashSet` and an `IntDoubleConcurrentHashMap` of 10,000 or of 1,000,000 entries, filled at set-up and not
  modified during the run; the keys are multiples of a fixed odd step, and the value of the entry of index `i` is `i`.
  The operations are `setSum` (the sum of the elements of the set), `mapKeySum` (the sum of the keys of the map) and
  `mapValueSum` (the sum of its values, a `double`). Each benchmark method branches on the arm and nothing stands
  between the method and the call.
- **Arms and ratios.** `iterator` is the primitive iterator in a `while (hasNext)` loop adding into a local variable;
  `forEach` is the `forEach` of the class adding into a field of the benchmark state; `stream` is the enhanced primitive
  stream, widened to `long` for the keys and the elements; `parallelStream` is the same stream made parallel. The
  control is the `iterator` arm against a second fork of itself. Every ratio is the time of the arm over the time of
  the iterator on the same contents, so a value below 1 is faster than the iterator, and a ratio above 1 means the
  numerator arm is slower (average time per operation). No gate applies: the page reports.
- **Protocol.** 9 rounds interleaved, 1 benchmark thread, JMH warm-up of 3 iterations of 1 s and 5 measured iterations
  of 1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Run.** `20261210T115746Z` on a quiet host with 8 logical processors, 9 rounds, with the control. Load average before
  0.35 0.72 1.78, after 2.78 2.57 2.38. The first round started at a one-minute load of 0.35, the others between 2.02
  and 2.94, each below the bound of 3.0 of the [method](../method.md), so every cell is assessed. The parallel arm
  occupies the cores of the host, which is what the load of the later rounds shows; every round is reported. Raw files:
  [header](../../../data/experiments/raw/primitive-stream-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-stream-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-stream-9-rounds-paired-raw.json).
- **Data.** Tables 1 and 2 are the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-10-primitive-stream.json) holds the tables as printed on
  this page.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-stream 9 1 - - aa`. The ratios, not the absolute
  times, are what should come out again.

## Nine rounds of the sums

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower, and a ratio below 1 means it
is faster than the primitive iterator. The control is the `iterator` arm against a second fork of itself. The charts of
the parallel arm show ratios of about 0.2, those of the other arms ratios of 1.0 to 1.4, so each ratio has a chart of
its own.

### Table 1: a sum over 10,000 entries, nine rounds, with the control iterator/iterator

![stream / iterator by operation: 3 bars, from 1.26× (mapKeySum) to 1.32× (mapValueSum)](figures/results-2026-12-10-primitive-stream-t0-stream-iterator.svg)

![forEach / iterator by operation: 3 bars, from 1.03× (mapValueSum) to 1.04× (mapKeySum)](figures/results-2026-12-10-primitive-stream-t0-foreach-iterator.svg)

![parallelStream / iterator by operation: 3 bars, from 0.250× (mapKeySum) to 0.270× (mapValueSum)](figures/results-2026-12-10-primitive-stream-t0-parallelstream-iterator.svg)

![iterator / iterator by operation: 3 bars, from 1.00× (mapValueSum) to 1.01× (mapKeySum)](figures/results-2026-12-10-primitive-stream-t0-iterator-iterator.svg)

| operation | stream/iterator | forEach/iterator | parallelStream/iterator | iterator/iterator |
|---|--:|--:|--:|--:|
| mapKeySum | 1.26 [1.24, 1.33] | 1.04 [1.02, 1.06] | 0.25 [0.25, 0.26] | 1.01 [0.99, 1.01] |
| mapValueSum | 1.32 [1.28, 1.39] | 1.03 [1.02, 1.05] | 0.27 [0.26, 0.28] | 1.00 [0.98, 1.01] |
| setSum | 1.26 [1.26, 1.36] | 1.04 [1.03, 1.08] | 0.25 [0.24, 0.27] | 1.00 [0.98, 1.02] |

### Table 2: a sum over 1,000,000 entries, nine rounds, with the control iterator/iterator

![stream / iterator by operation: 3 bars, from 1.31× (mapKeySum) to 1.43× (mapValueSum)](figures/results-2026-12-10-primitive-stream-t1-stream-iterator.svg)

![forEach / iterator by operation: 3 bars, from 1.25× (mapKeySum) to 1.30× (setSum)](figures/results-2026-12-10-primitive-stream-t1-foreach-iterator.svg)

![parallelStream / iterator by operation: 3 bars, from 0.170× (mapKeySum) to 0.190× (mapValueSum)](figures/results-2026-12-10-primitive-stream-t1-parallelstream-iterator.svg)

![iterator / iterator by operation: 3 bars, from 0.990× (mapValueSum) to 1.00× (mapKeySum)](figures/results-2026-12-10-primitive-stream-t1-iterator-iterator.svg)

| operation | stream/iterator | forEach/iterator | parallelStream/iterator | iterator/iterator |
|---|--:|--:|--:|--:|
| mapKeySum | 1.31 [1.23, 1.36] | 1.25 [1.10, 1.33] | 0.17 [0.16, 0.19] | 1.00 [0.99, 1.01] |
| mapValueSum | 1.43 [1.29, 1.47] | 1.25 [1.23, 1.27] | 0.19 [0.17, 0.21] | 0.99 [0.98, 1.03] |
| setSum | 1.31 [1.23, 1.32] | 1.30 [1.15, 1.30] | 0.18 [0.17, 0.20] | 1.00 [1.00, 1.00] |

## Reading

In every cell the sequential stream takes 1.26 to 1.43 times the time of the iterator loop, and the medians of the
control lie within 0.01 of 1.00, so the difference is not noise. At 10,000 entries `forEach` takes 1.03 to 1.04 times
the time of the iterator, and at 1,000,000 it takes 1.25 to 1.30 times; the `forEach` arm writes into a field where the
iterator loop writes into a local. The parallel stream is the only arm faster than the iterator, at 0.17 to 0.27 of its
time on the 8 logical processors of this host.
