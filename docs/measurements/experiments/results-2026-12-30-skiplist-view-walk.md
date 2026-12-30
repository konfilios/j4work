# Results: what a walk through a range view costs, 2026-12-30

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-30 on a quiet host: 9 interleaved rounds of a walk over 1,000 of the 100,000 elements of three
sorted collections at 1 and 4 threads, each walk made through the range operation with two bounds and through a range
view with the same bounds, with a control. The result is that the walk through the view is within its limit in every
cell, and that the run cannot separate what a call through the view costs from the noise.

**The question.** A part of a sorted collection can be walked with the range operation, `forEach(first, last, action)`,
or through a range view, `range(first, last)` followed by the view's `forEach`. Does the walk through the view cost more
than the range operation with the same bounds? The limit for view/operation is 1.02 at one thread and 1.05 at four,
judged on the median, on a quiet host, beside the control.

**The answer.** (1) At 1 thread the median of view/operation is 0.98 for the object-valued map, 1.00 for the primitive
map and 1.00 for the set, and the rounds of the three run from 0.97 to 1.04. (2) At 4 threads the medians are 0.97, 1.03
and 1.04, and the rounds are widely spread, those of the control as widely as those of the view. (3) Every cell is
within its limit. The view is the same walk, and a call through it costs nothing that this run can separate from the
noise. The range operation takes a median of 8.2 µs (object-valued map), 7.4 µs (primitive map) and 7.4 µs (set) at
1 thread, and 11 µs, 10 µs and 10 µs at 4 threads.

**What is not answered.** Only three of the ten kinds of view were measured, those of the long set, the long-to-long map
and the long-to-object map; the views of the other kinds were not measured. The only walk is `forEach` over a range of
1,000 of 100,000 elements, on a collection that no thread writes to. The making of the view is inside the measured call,
but it is a small part of a walk of 1,000 elements, so the run does not say what a view costs for a walk of a few
elements.

## Setup

- **Benchmark.** `SkipListViewWalkBenchmark` of the public module `verification/j4work-collections-benchmarks`. One
  long set, one long-to-long map and one long-to-object map of 100,000 keys each, the multiples of a fixed odd step; the
  object-valued map holds boxed values. A range holds 1,000 consecutive keys, and each thread walks a precomputed array
  of 1,024 range starts from a random place. One invocation walks one range and adds up what it sees, with the same
  action in both arms. Each benchmark method branches on a flag (`if (viaView)`) between `x.range(first, last)` followed
  by `forEach` on the view and `x.forEach(first, last, action)`, so the view is made inside the measured call. The
  operations are `setWalk`, `primitiveMapWalk` and `objectMapWalk`.
- **Memory layout.** The time of such a walk depends strongly on how the nodes lie in memory: a walk over nodes that a
  garbage collection has copied next to each other takes about a third of the time of a walk over nodes that still lie
  between the objects allocated with them. The benchmark therefore asks for a collection after it has filled the
  collections, so that both arms walk the same layout; otherwise the first collection could come in the warm-up of one
  arm and not of the other.
- **Arms and ratios.** `operation` and `view`, each in a fork of its own, and the control `operation#2`, a second fork of
  the operation arm. The ratios are view/operation and the control operation/operation. A ratio above 1 means the
  numerator arm is slower (average time per operation). view/operation has the limit given above; it is not a build
  gate.
- **Protocol.** 9 rounds interleaved, 1 and 4 threads, JMH warm-up of 3 iterations of 1 s and 5 measured iterations of
  1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Run.** `20261230T010613Z` on a quiet host, 9 rounds, with the control. Load average before 0.83 1.28 1.51, after
  3.46 3.07 2.58. The first load1 of the run, 0.83, is below the bound of 3.0 of the [method](../method.md), so the run
  is valid. The rounds after the first start at a load1 of 3.31 to 4.09, which is the four-thread passes of the run
  itself, as the method says to expect; every round is reported. Raw files:
  [header](../../../data/experiments/raw/skiplist-view-walk-9-rounds-header.txt),
  [table](../../../data/experiments/raw/skiplist-view-walk-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/skiplist-view-walk-9-rounds-paired-raw.json).
- **Data.** Table 1 is the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-30-skiplist-view-walk.json) holds the table as printed on
  this page. The times of the range operation are the median over the nine rounds of the score of the `operation` arm in
  the rounds file.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-<version>-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool skiplist-view-walk 9 1,4 - - aa`. The ratios, not the absolute
  times, are what should come out again.

## Nine rounds of the three walks

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower. The control is the `operation`
arm against a second fork of itself.

### Table 1: the walk through a range view, nine rounds, with the control operation/operation

![view / operation by operation, 1 thread: 3 bars, from 0.980× (objectMapWalk) to 1.00× (primitiveMapWalk)](figures/results-2026-12-30-skiplist-view-walk-t0-view-operation-1t.svg)

![operation / operation by operation, 1 thread: 3 bars, from 0.990× (setWalk) to 1.00× (objectMapWalk)](figures/results-2026-12-30-skiplist-view-walk-t0-operation-operation-1t.svg)

![view / operation by operation, 4 threads: 3 bars, from 0.970× (objectMapWalk) to 1.04× (setWalk)](figures/results-2026-12-30-skiplist-view-walk-t0-view-operation-4t.svg)

![operation / operation by operation, 4 threads: 3 bars, from 0.980× (setWalk) to 1.05× (objectMapWalk)](figures/results-2026-12-30-skiplist-view-walk-t0-operation-operation-4t.svg)

| operation | threads | view/operation | operation/operation |
|---|--:|--:|--:|
| objectMapWalk | 1 | 0.98 [0.97, 1.01] | 1.00 [0.98, 1.04] |
| primitiveMapWalk | 1 | 1.00 [0.98, 1.04] | 1.00 [0.97, 1.03] |
| setWalk | 1 | 1.00 [0.98, 1.02] | 0.99 [0.96, 1.02] |
| objectMapWalk | 4 | 0.97 [0.93, 1.05] | 1.05 [0.90, 1.06] |
| primitiveMapWalk | 4 | 1.03 [0.95, 1.07] | 0.99 [0.96, 1.08] |
| setWalk | 4 | 1.04 [0.87, 1.14] | 0.98 [0.93, 1.21] |
