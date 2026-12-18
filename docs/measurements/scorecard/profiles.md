# Workload profiles

Up: [scorecard](README.md).

A workload profile is the sentence a developer says about their data, mapped to the dimensions that decide the answer.
Profiles are named here and in the reference tables. Each recommendation cites the scorecard
cells that justify it. Dimension ids are defined in [dimensions](dimensions.md); size classes in
[size classes](size-classes.md).

| Profile | The sentence | Dominant dimensions |
|---------|--------------|---------------------|
| **P1** Millions of tiny maps or sets, read-mostly | "I have millions of small maps, I write rarely, I accept a write penalty, I want a super-light byte size and a super-fast `contains()`." | A1 to A4 at EMPTY, ONE, TINY and SMALL times the container count; B1; C1 (often only concurrent readers); E3 |
| **P2** One hot shared map, many threads | "32 threads hammer one map, 90 per cent reads." | B1 to B4 scaling (C9), C2, C8, B15 |
| **P3** Ordered or range access | "I need floor and ceiling and ordered scans." | D1 to D3, B1, A2 |
| **P4** Snapshot or consistent iteration | "I iterate while others write and need a consistent view." | C3, B18, A6 |
| **P5** Primitive-keyed big map | "long to object, 50 million entries, no boxing." | F3, F4, A2, A7, B1 to B3 |
| **P6** Write-once, read-forever | "Build once, then only lookups." | A2, B1, D2; frozen and perfect-hash forms |
| **P7** Churn | "Constant put and remove of short-lived keys." | E1, E2, A6, B3, B5, C8 (shrink) |
| **P8** Low latency | "No pauses; the 99.9th percentile matters more than the mean." | B15, C8 (incremental resize), E4 |

## How a profile is used

1. The profile fixes the **size classes** and the **key kind** the reader must look at.
2. The dominant dimensions fix the **columns**. The others are read only as tie-breakers.
3. For P1 the answer is a product: bytes per container at the class times the number of containers, together with the
   minimum-capacity and shrink-policy columns (A9, A10), because a million containers each rounding up to a minimum
   table is where the heap goes.

## What this means for the code

- A profile with no measured cells says so; a recommendation for it is not made until its cells are measured.
