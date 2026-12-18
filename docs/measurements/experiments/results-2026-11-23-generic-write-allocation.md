# Results: does a write of the generic map allocate? 2026-11-23

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-23 on a quiet host: one thread, two forks of five one-second iterations, the allocation per
operation of twelve writes of `ObjectObjectConcurrentHashMap` through the `ConcurrentMap` interface. The result is that
an overwriting `put` allocates 24 bytes per call, and that most other writes on a present key allocate nothing
measurable.

**The question.** Does a write of the generic map allocate, and which writes do? The [first map
results](results-2026-11-06-chm.md) judged the per-write `BinUpdate` record from throughput alone. This page measures
the allocation directly.

**The answer.** (1) An overwriting `put` of a present key allocates 24.0 B per call, and a `put` of a new key
(`putNew`, which also removes it again) 37.7 B, the new node included. (2) `putIfAbsent` and `computeIfAbsent` on a
present key allocate about 1.46 B. (3) `compute`, `computeIfPresent`, `merge`, `replace`, `replaceIfEqual` and
`replaceIfEqualMismatch` allocate 0.001 B, which is nothing measurable. (4) The two pairs that remove and insert,
`removeThenPut` and `removeIfEqualThenPut`, allocate 34.9 B each.

**What is measured and what is inferred.** Measured is the allocation rate per operation, `gc.alloc.rate.norm` of JMH's
`gc` profiler. That the 24 B of the overwriting `put` are the `BinUpdate` record is an inference from its size, one
reference and two `int` fields under compressed references, and not the result of an allocation profile. The JDK's map
was not measured by this benchmark, and this page makes no comparison with it.

**What it supersedes.** Point 1 of "Reading it" on the [first map results](results-2026-11-06-chm.md) says that the
`BinUpdate` record is scalar-replaced. That conclusion came from throughput alone and does not hold: an overwriting `put`
allocates 24 B per call. The throughput figures of that page stand.

## Setup

- **Benchmark.** `GenericMapAllocationBenchmark` of the public module `verification/j4work-collections-benchmarks`.
  The map holds 65,536 boxed keys, each operation takes a random one of them, and every write writes the key back, so
  the contents do not change during the run. The functions passed to the compute family are constants that capture
  nothing, so that lambda allocation is not measured.
- **Run.** `20261123-generic-write-allocation`, 2026-11-23, one thread, `-prof gc`, 2 forks of 5 warm-up and 5
  measured iterations of one second, JMH 1.37 on OpenJDK 21.0.13.1. The load average before the run was 0.82 2.17 2.56
  and after it 1.36 1.58 2.10; a run is valid when its first load1 is below 3.0.
- **Data.** [rounds and profiler output](../../../data/experiments/raw/generic-write-allocation-raw.json),
  [header](../../../data/experiments/raw/generic-write-allocation-header.txt). The run measured one build of
  the library; the allocation of an older build was not compared here.
- **To repeat it.** Build the benchmarks jar as the [method](../method.md) describes and run
  `java -jar j4work-collections-benchmarks-0.1.0-SNAPSHOT-benchmarks.jar GenericMapAllocationBenchmark -prof gc`. The
  bytes per operation, not the times, are what should come out again.

## Allocation per operation

Bytes per operation are `gc.alloc.rate.norm`, to three decimals; the cells that show 0.001 are between 0.0005 and
0.0006.

![Bytes allocated per operation, generic map writes, 1 thread: 12 bars, from < 0.01 B (compute) to 37.7 B (putNew)](figures/results-2026-11-23-generic-write-allocation-t0-allocation.svg)

| Operation | What it does | Bytes per operation |
|---|---|--:|
| put | overwrites a present key | 24.001 |
| putNew | puts an absent key and removes it | 37.654 |
| putIfAbsent | on a present key, changes nothing | 1.456 |
| computeIfAbsent | on a present key | 1.457 |
| compute | on a present key | 0.001 |
| computeIfPresent | on a present key | 0.001 |
| merge | on a present key | 0.001 |
| replace | on a present key | 0.001 |
| replaceIfEqual | with the matching value | 0.001 |
| replaceIfEqualMismatch | with a different expected value | 0.001 |
| removeThenPut | removes a present key, puts it back | 34.885 |
| removeIfEqualThenPut | removes a present key with its value, puts it back | 34.887 |
