# Results: what a call through an interface costs, 2026-12-08

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-12-08 on a quiet host: 9 interleaved rounds of the smallest operations of the int-to-object map and
the int set at 1 and 4 threads, each called through the class and through the interface, with a control. The result is
that the call through the interface is measurably slower on the two lookups, by about 1.03 to 1.04 on `get` of the map
and 1.07 to 1.08 on `contains` of the set, which is a fraction of a nanosecond; for `put` the run cannot tell the
interface from the class.

**The question.** A variable can be declared as the class (`IntObjectConcurrentHashMap<V>`, `IntConcurrentHashSet`) or
as its interface (`ConcurrentIntObjectMap<V>`, `ConcurrentIntSet`). What does a call cost when it is declared as the
interface? The result is reported and no limit is set for it.

**The answer.** (1) For `get` of the map the median of interface/class is 1.03 at 1 thread (1.01 to 1.06 over nine
rounds) and 1.04 at 4 threads (1.01 to 1.05); the control class/class has its median at 1.00 and 1.01. For `contains`
of the set it is 1.08 at 1 thread (1.02 to 1.14) and 1.07 at 4 threads (1.00 to 1.10), control 0.99 and 1.01. In each of
these four cells every one of the nine rounds has interface/class at or above 1.00. (2) For `put` the difference is not
separable from the noise at 1 thread: the rounds of interface/class run from 0.87 to 1.17 and those of the control from
0.96 to 1.16. At 4 threads the median is 1.03 (1.00 to 1.08) with the control at 0.98 (0.95 to 1.04). (3) These are
the smallest operations on a collection that fits in the cache, chosen so that the call is as large a share of the
operation as it gets. The class arm takes a median of 6.9 ns (`get`), 27 ns (`put`) and 5.9 ns (`contains`) at 1 thread
and 7.8 ns, 120 ns and 6.7 ns at 4 threads, so 3 to 8 percent of a lookup is a fraction of a nanosecond.

**What is not answered.** The run does not say why the interface call is slower, because the compiled code was not
examined. It does not say what a call site costs that sees several implementations of the interface at run time: only
one implementation of each interface is loaded in this run.

## Setup

- **Benchmark.** `InterfaceCallBenchmark` of the public module `verification/j4work-collections-benchmarks`. One map
  and one set of 10,000 keys, a number small enough for both to stay in the cache, so that the call is as large a share
  of the operation as it gets; the keys are multiples of a fixed odd step and each thread walks a precomputed array of
  them. The map and the set are held both in a field of the class type and in a field of the interface type, the two
  referring to the same instance, and each benchmark method branches on a flag
  (`if (viaInterface)`) between `interfaceX.op(key)` and `classX.op(key)`, so that the only difference between the arms
  is the static type of the receiver. The operations are `mapGet` (`get` of a present key), `mapPut` (`put` of a
  present key, so the size does not change) and `setContains` (`contains` of a present element).
- **Arms and ratios.** `class` and `interface`, each in a fork of its own, and the control `class#2`, a second fork of
  the class arm. The ratios are interface/class and the control class/class. A ratio above 1 means the numerator arm is
  slower (average time per operation). No gate applies: the page reports.
- **Protocol.** 9 rounds interleaved, 1 and 4 threads, JMH warm-up of 3 iterations of 1 s and 5 measured iterations of
  1 s per fork, one fork per arm and round, as the [method](../method.md) describes.
- **Run.** `20261208T133701Z` on a quiet host, 9 rounds, with the control. Load average before 1.04 1.87 2.60, after
  3.36 2.72 2.58. The first load1 of the run, 0.96, is below the bound of 3.0 of the [method](../method.md), so the run
  is valid. The rounds after the first start at a load1 of 3.00 to 3.47, which is the four-thread passes of the run
  itself, as the method says to expect; every round is reported. Raw files:
  [header](../../../data/experiments/raw/interface-call-9-rounds-header.txt),
  [table](../../../data/experiments/raw/interface-call-9-rounds-paired.txt),
  [rounds](../../../data/experiments/raw/interface-call-9-rounds-paired-raw.json).
- **Data.** Table 1 is the printed output of the suite, kept with its rounds, rounded to two decimals; the
  [transcription](../../../data/experiments/results-2026-12-08-interface-call.json) holds the table as printed on this
  page. The times of the class arm are the median over the nine rounds of its score in the rounds file.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -Dj4work.benchmarks.out=<dir> -cp j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar
  org.j4work.collections.benchmarks.cli.paired.PairedTool interface-call 9 1,4 - - aa`. The ratios, not the absolute
  times, are what should come out again.

## Nine rounds of the three operations

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower. The control is the `class`
arm against a second fork of itself.

### Table 1: the call through the interface, nine rounds, with the control class/class

![interface / class by operation, 1 thread: 3 bars, from 1.01× (mapPut) to 1.08× (setContains)](figures/results-2026-12-08-interface-call-t0-interface-class-1t.svg)

![class / class by operation, 1 thread: 3 bars, from 0.990× (setContains) to 1.00× (mapGet)](figures/results-2026-12-08-interface-call-t0-class-class-1t.svg)

![interface / class by operation, 4 threads: 3 bars, from 1.03× (mapPut) to 1.07× (setContains)](figures/results-2026-12-08-interface-call-t0-interface-class-4t.svg)

![class / class by operation, 4 threads: 3 bars, from 0.980× (mapPut) to 1.01× (mapGet)](figures/results-2026-12-08-interface-call-t0-class-class-4t.svg)

| operation | threads | interface/class | class/class |
|---|--:|--:|--:|
| mapGet | 1 | 1.03 [1.01, 1.06] | 1.00 [0.97, 1.03] |
| mapPut | 1 | 1.01 [0.87, 1.17] | 1.00 [0.96, 1.16] |
| setContains | 1 | 1.08 [1.02, 1.14] | 0.99 [0.97, 1.03] |
| mapGet | 4 | 1.04 [1.01, 1.05] | 1.01 [0.98, 1.06] |
| mapPut | 4 | 1.03 [1.00, 1.08] | 0.98 [0.95, 1.04] |
| setContains | 4 | 1.07 [1.00, 1.10] | 1.01 [0.96, 1.03] |

## Reading

On the two lookups the median of interface/class is above 1.00 at both thread counts, the control has its median within
0.01 of 1.00, and every one of the nine rounds of the four cells has interface/class at or above 1.00. On `put` the
rounds are too scattered at 1 thread to separate the interface from the control, and at 4 threads the median of 1.03
stands against a control of 0.98 whose own rounds reach 1.04. The cost is a few percent of an operation of a few
nanoseconds, measured on the smallest operations on a collection that fits in the cache.
