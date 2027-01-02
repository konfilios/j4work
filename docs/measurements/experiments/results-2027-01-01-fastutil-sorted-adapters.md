# Results: what the sorted fastutil adapters cost, 2027-01-01

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2027-01-01 on a quiet host: 9 interleaved rounds of three lookups and writes and two range walks of a sorted
fastutil adapter, of the skip list it is built on and of fastutil's own tree classes behind their synchronized wrappers,
at 1 and 4 threads, with a control; then two profiles of the range walks. The result is that the adapter is within its
limit on eight of the ten cells against the skip list, that the walk of a range of the map is over it at both thread
counts, and that fastutil's tree is faster for a collection that one thread uses, except on the walk of a set.

**The question.** Two questions. What does the fastutil sorted adapter add over the skip list it is built on? The limit
for adapter/skip list is 1.05 at one thread and at four, judged on the median; it is reported and is not a build gate.
And how does the adapter compare with fastutil's own tree classes behind their synchronized wrappers?

**The answer.** (1) `fastutilSortedAdapter/j4work` is within the limit on eight of ten cells. `mapRangeWalk` is over it
at both thread counts: 1.39 [1.29, 1.44] at one thread and 1.26 [1.23, 1.28] at four. The two cells are recorded as over
the limit and are not counted as a pass; the limit stays 1.05. The cost is about 3 ns for each entry stepped over at one
thread and about 2 ns at four: the medians of the walks of 1,000 entries are 10.5 µs against 7.6 µs at one thread and
10.4 µs against 8.2 µs at four. `setRangeWalk` is within the limit. (2) Against the synchronized tree at four threads,
lookups and remove-then-put take 0.11 to 0.24 of its time. (3) At one thread the tree is faster on those, where the
adapter takes 1.31 to 1.79 times as long, and on the map walk (1.17); the adapter is faster on the set walk (0.66). For
a collection that one thread uses, fastutil's own tree is the better choice.

**The mechanism of the map walk.** The two profiles show what the compiler did with each walk. In the map walk the
method that makes the walk object is not inlined into the loop's method, because it is called once per walk ("low call
site frequency" in the extract). The object comes back from a call, so the compiler cannot take it apart into registers,
and each step writes its state to memory. In the set walk the making of the iterator is inlined. The set's cursor is
also made by a call that is not inlined; it is the iterator around it that the compiler takes apart. The allocation
agrees: a walk of the map allocates 320 B and a walk of the set 88 B, which is the view (40 B) and the cursor (48 B) and
not the iterator.

**What is measured and what is inferred.** Measured are the ratios, the inlining decisions and the bytes per walk.
Inferred, and not read from the machine code, are that the state of the map walk is written to memory at each step and
that these writes are the whole of the difference.

**What the ratio of a range walk means.** In the two range walks the ratio of the adapter to `j4work` is everything the
adapter adds over the walk it is built on, the view included: the fastutil arms make their view inside the measured call
and step through its iterator, and `j4work` steps through the cursor with the same bounds and makes no view. A user of
the library's own classes walks a range with `forEach` of the range view, which is not what is compared here.

**The range walks of the synchronized tree at four threads** are not stated as ratios. Each walk holds the wrapper's
lock for about 9 µs and takes it again at once, and the measured time per walk ran from 28 ms to 237 ms over the rounds.
That spread says how unevenly the lock was handed out and not what a walk costs; that threads starve is an inference
from it. The printed output of the suite shows 0.000 in those two cells.

**What is not answered.** Only the long-to-long map and the long set were measured; the other sorted classes were not.
No thread writes to a collection during the walks. Iteration backwards was not measured.

## Setup

- **Benchmark.** `FastutilSortedAdapterBenchmark` of the public module `verification/j4work-collections-benchmarks`. A
  map and a set hold 100,000 long keys each, the multiples of a fixed odd step. The operations are `mapGetHit`,
  `mapGetMiss`, `mapRemoveThenPut`, `mapRangeWalk` and `setRangeWalk`. Each thread looks up, removes and puts keys of
  its own, so that a removal is never met by another thread and the size stays the same. A range holds 1,000 consecutive
  keys; the map walk adds up keys and values, the set walk the elements. The benchmark asks for a garbage collection
  after it has filled the collections, so that every arm walks nodes that lie in memory the same way.
- **Arms and ratios.** `fastutilSortedAdapter` is `FastutilLong2LongConcurrentSkipListMap` and
  `FastutilLongConcurrentSkipListSet`, held by fastutil's `Long2LongSortedMap` and `LongSortedSet`; `j4work` is the
  library's own skip list map and set; `fastutilSynchronized` is fastutil's `Long2LongRBTreeMap` and `LongRBTreeSet`
  behind its synchronized wrappers. The control is `j4work#2`, a second fork of `j4work`, reported as `j4work/j4work`. A
  ratio above 1 means the numerator arm is slower (average time per operation).
- **Protocol.** 9 rounds interleaved, 1 and 4 threads, JMH warm-up of 3 iterations of 1 s and 5 measured iterations of
  1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Run.** `20270101T104107Z` on a quiet host, 9 rounds, with the control. Load average before 0.16 0.81 1.96, after
  3.27 2.64 2.43. The first load1 of the run, 0.16, is below the bound of 3.0 of the [method](../method.md), so the run
  is valid. The later rounds start at a load1 of 3.26 to 3.55, which is the run itself; every round is reported. Raw
  files: [header](../../../data/experiments/raw/fastutil-sorted-adapter-9-rounds-header.txt),
  [table](../../../data/experiments/raw/fastutil-sorted-adapter-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/fastutil-sorted-adapter-9-rounds-paired-raw.json).
- **Profiles.** Runs `20270101T113308Z`, `mapRangeWalk`, and `20270101T113347Z`, `setRangeWalk`, each of the adapter arm
  at one thread. No time from them is stated. Extracts of the inlining decisions and the allocation lines:
  [map walk](../../../data/experiments/raw/fastutil-sorted-adapter-profile-mapRangeWalk-extract.txt),
  [set walk](../../../data/experiments/raw/fastutil-sorted-adapter-profile-setRangeWalk-extract.txt). The sizes of the
  view and of the cursor are the instance sizes of the space run
  [space-30f6471502b0](../../../data/scorecard/space-30f6471502b0.json).
- **Data.** The tables are the printed output of the suite, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2027-01-01-fastutil-sorted-adapters.json) holds them as printed on
  this page. The times of a walk are the median over the nine rounds of the score of the arm in the rounds file.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-<version>-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool fastutil-sorted-adapter 9 1,4 - - aa`. The ratios, not the
  absolute times, are what should come out again.

## Nine rounds of the five operations

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower. The control is the `j4work`
arm against a second fork of itself. Table 2 leaves out the two range walks at four threads, for the reason given above.

### Table 1: the sorted fastutil adapter against the skip list it is built on, nine rounds, with the control j4work/j4work

![fastutilSortedAdapter / j4work by operation, 1 thread: 5 bars, from 0.990× (mapRemoveThenPut) to 1.39× (mapRangeWalk)](figures/results-2027-01-01-fastutil-sorted-adapters-t0-fastutilsortedadapter-j4work-1t.svg)

![j4work / j4work by operation, 1 thread: 5 bars, from 0.990× (mapRemoveThenPut) to 1.01× (setRangeWalk)](figures/results-2027-01-01-fastutil-sorted-adapters-t0-j4work-j4work-1t.svg)

![fastutilSortedAdapter / j4work by operation, 4 threads: 5 bars, from 1.00× (mapGetHit) to 1.26× (mapRangeWalk)](figures/results-2027-01-01-fastutil-sorted-adapters-t0-fastutilsortedadapter-j4work-4t.svg)

![j4work / j4work by operation, 4 threads: 5 bars, from 1.00× (mapGetHit) to 1.01× (mapRangeWalk)](figures/results-2027-01-01-fastutil-sorted-adapters-t0-j4work-j4work-4t.svg)

| operation | threads | fastutilSortedAdapter/j4work | j4work/j4work |
|---|--:|--:|--:|
| mapGetHit | 1 | 1.02 [1.01, 1.05] | 1.00 [0.98, 1.03] |
| mapGetHit | 4 | 1.00 [0.99, 1.03] | 1.00 [0.98, 1.03] |
| mapGetMiss | 1 | 1.00 [0.96, 1.04] | 1.00 [0.97, 1.03] |
| mapGetMiss | 4 | 1.00 [0.98, 1.02] | 1.00 [0.98, 1.03] |
| mapRangeWalk | 1 | 1.39 [1.29, 1.44] | 1.00 [0.93, 1.09] |
| mapRangeWalk | 4 | 1.26 [1.23, 1.28] | 1.01 [0.97, 1.06] |
| mapRemoveThenPut | 1 | 0.99 [0.97, 1.01] | 0.99 [0.97, 1.01] |
| mapRemoveThenPut | 4 | 1.01 [0.98, 1.05] | 1.00 [0.97, 1.05] |
| setRangeWalk | 1 | 1.02 [0.91, 1.06] | 1.01 [0.90, 1.13] |
| setRangeWalk | 4 | 1.03 [0.97, 1.20] | 1.00 [0.88, 1.16] |

### Table 2: the sorted fastutil adapter against the synchronized tree of fastutil, nine rounds

![fastutilSortedAdapter / fastutilSynchronized by operation, 1 thread: 5 bars, from 0.660× (setRangeWalk) to 1.79× (mapRemoveThenPut)](figures/results-2027-01-01-fastutil-sorted-adapters-t1-fastutilsortedadapter-fastutilsynchronized-1t.svg)

![fastutilSortedAdapter / fastutilSynchronized by operation, 4 threads: 3 bars, from 0.110× (mapGetMiss) to 0.240× (mapRemoveThenPut)](figures/results-2027-01-01-fastutil-sorted-adapters-t1-fastutilsortedadapter-fastutilsynchronized-4t.svg)

| operation | threads | fastutilSortedAdapter/fastutilSynchronized |
|---|--:|--:|
| mapGetHit | 1 | 1.55 [1.51, 1.59] |
| mapGetHit | 4 | 0.19 [0.11, 0.26] |
| mapGetMiss | 1 | 1.31 [1.29, 1.38] |
| mapGetMiss | 4 | 0.11 [0.08, 0.19] |
| mapRangeWalk | 1 | 1.17 [1.12, 1.21] |
| mapRemoveThenPut | 1 | 1.79 [1.78, 1.83] |
| mapRemoveThenPut | 4 | 0.24 [0.10, 0.42] |
| setRangeWalk | 1 | 0.66 [0.65, 0.68] |
