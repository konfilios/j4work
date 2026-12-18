# Results: where the cost of a sequential stream goes, 2026-12-10

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-10 on a quiet host with 8 logical processors: two runs of 9 interleaved rounds each, on one
benchmark thread, with a control. They sum the elements of an `IntConcurrentHashSet`, the values of an
`IntDoubleConcurrentHashMap` and the elements of the JDK's `ConcurrentHashMap.newKeySet()`, at 10,000 and at 1,000,000
entries, by the primitive iterator, by `forEach`, by the collection's spliterator, by `stream().forEach` and by the
stream. At 10,000 entries the spliterator of the set, traversed directly, takes 1.06 times the time of the iterator,
beside 1.04 for `forEach`, and 1.19 when a stream hands the spliterator out. The JDK's own set shows the same step, 0.83
directly and 1.01 through a stream.

**The question.** The [earlier run](results-2026-12-10-primitive-stream.md) measured the sum over a sequential stream at
1.26 to 1.43 times the loop over the primitive iterator and did not say where the time goes. Where does it go? The
result is reported and no limit is set for it.

**The answer.** (1) At 10,000 entries, in the second run, `forEach` takes 1.04 times the time of the iterator and the
spliterator taken from the set directly takes 1.06, so the traversal by the spliterator itself costs about what
`forEach` costs. The spliterator that a stream with no operation hands out takes 1.19, and `stream().forEach` takes
1.19. (2) In the first run the set shows `forEach` 1.03, the spliterator from a stream 1.18, `stream().forEach` 1.17 and
the stream sum 1.23: the pipeline of `forEach` adds nothing measurable over the spliterator that the stream made, and
the stage that widens to `long` and sums adds about 0.05. (3) For the values of the map the first run shows `forEach`
1.03, the spliterator from a stream 1.18, `stream().forEach` 1.18 and the stream sum 1.39, so the sum of doubles adds
about 0.21. The JDK's `DoubleStream.sum` uses compensated summation, which the iterator loop of the benchmark does not
do; that is what the two arms compute, and the run does not show that it is the cause. (4) The JDK's own set shows
`forEach` 0.83, its spliterator taken directly 0.83, `stream().forEach` 1.01 and the stream sum 1.07: the same step
between a directly traversed spliterator and a stream. (5) At 1,000,000 entries the control, the iterator against a
second fork of itself, ranges between rounds from 0.85 to 1.18 in the set of the first run, from 0.88 to 1.15 in the
values of the map and from 0.87 to 1.16 in the second run, so differences of the size found at 10,000 entries lie inside
the spread of the control there. The tables are shown, and the page draws no conclusion from those cells. The control
of the JDK's set at 1,000,000 entries ranges from 0.97 to 1.03.

**What is not answered.** The runs do not say why a spliterator that a stream has handed out is traversed more slowly
than the same spliterator taken directly. They do not measure the key and the value spliterators of the map taken
directly, and they do not measure a parallel stream, which the earlier page does.

## Setup

- **Benchmark.** `PrimitiveStreamBenchmark` of the public module `verification/j4work-collections-benchmarks`. An
  `IntConcurrentHashSet`, an `IntDoubleConcurrentHashMap` and the JDK's `ConcurrentHashMap.newKeySet()` of `Integer`,
  each of 10,000 or of 1,000,000 entries, filled at set-up and not modified during the run, with the same keys as the
  earlier run. The operations are `setSum` (the sum of the elements of the set), `mapValueSum` (the sum of the values of
  the map, a `double`) and `jdkSetSum` (the sum of the elements of the JDK's set, under the same arms in the JDK's
  forms). Each benchmark method branches on the arm and nothing stands between the method and the call.
- **Arms and ratios.** `iterator` is the primitive iterator in a `while (hasNext)` loop adding into a local variable;
  for `jdkSetSum` it is the JDK's iterator. `forEach` is the `forEach` of the collection. `spliterator` is the
  collection's spliterator obtained from a stream with no operation (`stream().spliterator()`) and traversed by
  `forEachRemaining`. `directSpliterator`, in the second run and for the set only, is the same kind of spliterator taken
  from the set directly, with no stream object. `streamForEach` is `stream().forEach`. `forEach`, `spliterator`,
  `directSpliterator` and `streamForEach` use the same consumer, which adds into a field of the benchmark state. For
  `jdkSetSum` the `spliterator` arm takes the spliterator from the set directly. `stream` is the stream sum, widened to
  `long` for the set. The control is the `iterator` arm against a second fork of itself. Every ratio is the time of the
  arm over the time of the iterator on the same contents, so a value below 1 is faster than the iterator, and a ratio
  above 1 means the numerator arm is slower (average time per operation). No gate applies: the page reports.
- **Protocol.** 9 rounds interleaved, 1 benchmark thread, JMH warm-up of 3 iterations of 1 s and 5 measured iterations
  of 1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Runs.** Run A is `20261210T145654Z`, with the operations `setSum`, `mapValueSum` and `jdkSetSum` and the arms
  `iterator`, `forEach`, `spliterator`, `streamForEach` and `stream`. Load average before 0.35 1.35 1.77, after 1.04
  1.05 1.09; the first round started at a one-minute load of 0.35, the others between 1.02 and 1.39. Run B is
  `20261210T160821Z`, with the operation `setSum` and the arms `iterator`, `forEach`, `directSpliterator`,
  `spliterator` and `streamForEach`. Load average before 0.41 1.14 1.35, after 1.06 1.13 1.24; the rounds started at a
  one-minute load between 0.45 and 1.74. Both runs are below the bound of 3.0 of the [method](../method.md), so every
  cell is assessed. Raw files of Run A:
  [header](../../../data/experiments/raw/primitive-stream-cost-a-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-stream-cost-a-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-stream-cost-a-9-rounds-paired-raw.json). Raw files of Run B:
  [header](../../../data/experiments/raw/primitive-stream-cost-b-9-rounds-header.txt),
  [table](../../../data/experiments/raw/primitive-stream-cost-b-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/primitive-stream-cost-b-9-rounds-paired-raw.json).
- **Data.** Tables 1 to 4 are the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-10-primitive-stream-cost.json) holds the tables as printed
  on this page.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool primitive-stream 9 1 <arms> <operations> aa`, with the arms
  and the operations of the run as comma-separated lists. The ratios, not the absolute times, are what should come out
  again.

## Nine rounds of the sums

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower, and a ratio below 1 means it
is faster than the primitive iterator. The control is the `iterator` arm against a second fork of itself. Run A is
tables 1 and 2, Run B is tables 3 and 4.

### Table 1: Run A, a sum over 10,000 entries, nine rounds, with the control iterator/iterator

![stream / iterator by operation: 3 bars, from 1.07× (jdkSetSum) to 1.39× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t0-stream-iterator.svg)

![forEach / iterator by operation: 3 bars, from 0.830× (jdkSetSum) to 1.03× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t0-foreach-iterator.svg)

![spliterator / iterator by operation: 3 bars, from 0.830× (jdkSetSum) to 1.18× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t0-spliterator-iterator.svg)

![streamForEach / iterator by operation: 3 bars, from 1.01× (jdkSetSum) to 1.18× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t0-streamforeach-iterator.svg)

![iterator / iterator by operation: 3 bars, from 1.00× (setSum) to 1.01× (jdkSetSum)](figures/results-2026-12-10-primitive-stream-cost-t0-iterator-iterator.svg)

| operation | stream/iterator | forEach/iterator | spliterator/iterator | streamForEach/iterator | iterator/iterator |
|---|--:|--:|--:|--:|--:|
| jdkSetSum | 1.07 [1.06, 1.09] | 0.83 [0.82, 0.85] | 0.83 [0.82, 0.84] | 1.01 [1.00, 1.03] | 1.01 [0.99, 1.02] |
| mapValueSum | 1.39 [1.36, 1.44] | 1.03 [1.02, 1.04] | 1.18 [1.17, 1.20] | 1.18 [1.17, 1.20] | 1.01 [0.99, 1.03] |
| setSum | 1.23 [1.21, 1.25] | 1.03 [1.02, 1.04] | 1.18 [1.18, 1.21] | 1.17 [1.16, 1.20] | 1.00 [0.99, 1.01] |

### Table 2: Run A, a sum over 1,000,000 entries, nine rounds, with the control iterator/iterator

![stream / iterator by operation: 3 bars, from 1.05× (jdkSetSum) to 1.35× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t1-stream-iterator.svg)

![forEach / iterator by operation: 3 bars, from 0.940× (jdkSetSum) to 1.20× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t1-foreach-iterator.svg)

![spliterator / iterator by operation: 3 bars, from 0.990× (jdkSetSum) to 1.31× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t1-spliterator-iterator.svg)

![streamForEach / iterator by operation: 3 bars, from 0.990× (jdkSetSum) to 1.27× (mapValueSum)](figures/results-2026-12-10-primitive-stream-cost-t1-streamforeach-iterator.svg)

![iterator / iterator by operation: 3 bars, from 1.00× (mapValueSum) to 1.01× (jdkSetSum)](figures/results-2026-12-10-primitive-stream-cost-t1-iterator-iterator.svg)

| operation | stream/iterator | forEach/iterator | spliterator/iterator | streamForEach/iterator | iterator/iterator |
|---|--:|--:|--:|--:|--:|
| jdkSetSum | 1.05 [1.04, 1.08] | 0.94 [0.91, 0.96] | 0.99 [0.97, 1.00] | 0.99 [0.97, 1.01] | 1.01 [0.97, 1.03] |
| mapValueSum | 1.35 [1.31, 1.57] | 1.20 [1.18, 1.35] | 1.31 [1.23, 1.46] | 1.27 [1.09, 1.45] | 1.00 [0.88, 1.15] |
| setSum | 1.15 [1.10, 1.39] | 1.18 [1.16, 1.40] | 1.26 [1.23, 1.48] | 1.25 [1.20, 1.46] | 1.01 [0.85, 1.18] |

### Table 3: Run B, a sum over 10,000 entries, nine rounds, with the control iterator/iterator

![forEach / iterator by operation: 1 bars, from 1.04× (setSum) to 1.04× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t2-foreach-iterator.svg)

![spliterator / iterator by operation: 1 bars, from 1.19× (setSum) to 1.19× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t2-spliterator-iterator.svg)

![directSpliterator / iterator by operation: 1 bars, from 1.06× (setSum) to 1.06× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t2-directspliterator-iterator.svg)

![streamForEach / iterator by operation: 1 bars, from 1.19× (setSum) to 1.19× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t2-streamforeach-iterator.svg)

![iterator / iterator by operation: 1 bars, from 1.01× (setSum) to 1.01× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t2-iterator-iterator.svg)

| operation | forEach/iterator | spliterator/iterator | directSpliterator/iterator | streamForEach/iterator | iterator/iterator |
|---|--:|--:|--:|--:|--:|
| setSum | 1.04 [1.01, 1.06] | 1.19 [1.15, 1.23] | 1.06 [1.02, 1.07] | 1.19 [1.15, 1.19] | 1.01 [0.99, 1.03] |

### Table 4: Run B, a sum over 1,000,000 entries, nine rounds, with the control iterator/iterator

![forEach / iterator by operation: 1 bars, from 1.30× (setSum) to 1.30× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t3-foreach-iterator.svg)

![spliterator / iterator by operation: 1 bars, from 1.38× (setSum) to 1.38× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t3-spliterator-iterator.svg)

![directSpliterator / iterator by operation: 1 bars, from 1.37× (setSum) to 1.37× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t3-directspliterator-iterator.svg)

![streamForEach / iterator by operation: 1 bars, from 1.32× (setSum) to 1.32× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t3-streamforeach-iterator.svg)

![iterator / iterator by operation: 1 bars, from 0.990× (setSum) to 0.990× (setSum)](figures/results-2026-12-10-primitive-stream-cost-t3-iterator-iterator.svg)

| operation | forEach/iterator | spliterator/iterator | directSpliterator/iterator | streamForEach/iterator | iterator/iterator |
|---|--:|--:|--:|--:|--:|
| setSum | 1.30 [1.12, 1.32] | 1.38 [1.18, 1.48] | 1.37 [1.18, 1.40] | 1.32 [1.19, 1.44] | 0.99 [0.87, 1.16] |

## Reading

At 10,000 entries the controls have their medians between 1.00 and 1.01. In Run B the set's spliterator taken directly
takes 1.06 times the time of the iterator and `forEach` takes 1.04; the spliterator that a stream handed out takes 1.19
and `stream().forEach` takes 1.19. In Run A the stream sum of the set takes 1.23, that of the values of the map 1.39 and
that of the JDK's set 1.07, and the JDK's set takes 0.83 for `forEach` and for the spliterator taken directly and 1.01
for `stream().forEach`. At 1,000,000 entries the control of the primitive collections ranges
between rounds from 0.85 to 1.18, and the cells there are shown without a conclusion.
