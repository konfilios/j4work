# Variation points: what a table can be built to do differently

Up: [design](README.md).

The shared core ([04](shared-core-by-inheritance.md)) was written to do what the JDK's `ConcurrentHashMap` does, and
every number in it was a constant. The mission ([01](mission-and-principles.md)) asks for more than one point on the
space of trade-offs: a table of many small maps, a map that never shrinks or one that does, a map that does not count, a
map of keys that are trusted. Each of those is a different answer to a question the core had already answered once, in
a constant or in a class. This page lists the questions, thirteen of them, says which class owns each and what each
trades, and says how an answer is exposed: in a policy field, or, where the state differs, in a different class. It
holds no measurement. A point that is not exposed keeps the JDK's answer.

## The rule for the mechanism

An answer is exposed in one of two ways, and which one is decided by the path it sits on.

- **A hot path reads a final field.** A lookup, an insertion and a count update run on every operation. A setting that
  they obey is a `final` field of an immutable object, read at the line that obeys it, so that the cost of a variation
  point is one field load and one comparison and nothing the JIT cannot see through. No hot path calls a method that a
  subclass could override: a virtual call on the read path is exactly what the shared core is built to avoid. If a
  measurement shows that the field load is too much, the value is copied into a field of the table, and that is decided
  after the measurement, never before.
- **A cold path may call a protected hook.** Allocation, the start of a resize, a clear, a shrink: they run once per
  doubling or once per call of a rare operation, and a hook there costs nothing that matters. A layer or a subclass
  overrides it.
- **An answer that changes the shape of the state** (no counters at all, no null check, a different node) is not a
  setting of either kind: it is a different class, a subclass of the core or a variant of a template, because the
  fields themselves differ.

The settings that are read on a hot path or a growth path live in one immutable object, the **table policy**
(`TablePolicy`, [glossary](../glossary.md)); a table keeps one reference to it, `policy`, and never copies a value out
of it.

## The inventory

| # | Variation point | Owner | What it trades | Exposed | Mechanism |
|--:|-----------------|-------|----------------|-------------|-----------|
| 1 | Capacity and growth: the smallest table (2 or 16), the load factor at which the table doubles, eager or lazy allocation | `SizeControl`, `ConcurrentHashTable` | memory of a small or empty table against the number of resizes and the length of the chains | the growth load factor and the smallest table are policy fields (`initialTableLength`, with the preset `TablePolicy.SMALL`); eager allocation DROPPED (it pays the memory of an EMPTY table to save one compare-and-set; ruled 2026-11-11) | growth and the first allocation: a field read where a threshold is stored or the table is allocated (cold) |
| 2 | Shrink policy: never, on `clear`, on remove | `ResizeTransfer` run in reverse, `clearTable` | memory kept after the elements are gone against the cost of a removal and of a resize that undoes a growth | on `clear`: built, `TablePolicy.shrinkOnClear` ([design 14](shrink-on-clear.md)); on remove: not exposed | the clear is cold, so a policy field read once at the start of `clearTable`; the check after a removal would be hot: a final field |
| 3 | Bin strategy: a tree at the eighth node, never, or tunable | `ListBin`, `TreeBin`, `treeifyBin` | the bound on a lookup in a crowded bucket against the weight of a tree node and of a write to a tree | one policy field: the treeify threshold (with `NEVER_TREEIFY`); the untreeify threshold (6) and the minimum treeify capacity (64) are values of the algorithm that follow it, not settings | a final field read in `finishInsertion` and `treeifyBin` |
| 4 | Size counting: striped counter cells, a single compare-and-set, or none | `CounterCells`, `ContendedAdd` | the price of an update and the exactness of `size()` against memory and contention | not exposed | the state differs, so a subclass |
| 5 | Compute semantics: under the bucket lock, or outside it and then a compare-and-set | `ReservationNode` | the stall of other writers and the once-only guarantee of the function against throughput under contention | not exposed | a different protocol over the bucket: a subclass |
| 6 | Resize protocol: cooperative strides, a single thread, tunable strides, incremental on access | `ResizeTransfer`, `helpTransfer` | the latency of a resize and the contention between its threads against the complexity of the protocol | not exposed: the fewest buckets a thread claims (16) is a value of the algorithm that the policy carries, not a setting, and a single thread and the incremental protocol are not built | stride: a final field read when a resizing thread is created (cold); the protocol: a subclass |
| 7 | Iteration semantics: weakly consistent, snapshot, fail-fast | `Traverser` | what an iterator promises against what it costs to keep the promise | not exposed | a different traverser: a subclass |
| 8 | Null values: forbidden, or a sentinel | `MapNode`, `get` | the freedom of the caller against the check on every update and a sentinel in every node | not exposed | a different node and a different layer: a template variant of the map layer |
| 9 | Hash spreading: mix the high bits, keep the hash code, or a stronger mixer | `NodeHash` | the cost of the mix on every operation against the protection against hash codes that vary only in their high bits | not exposed. A policy field with two values was built and removed: a lookup read the policy and then the spreading before the hash existed, and a dependent miss paid about 4% for it, see [the results](../measurements/experiments/results-2026-11-table-policy.md) | the spreading is on the read path before the hash exists: a different class, not a field read |
| 10 | Key equality: `equals`, or the identity of the key | `KeyedNode.hasKey` | the semantics of a key against the cost of a call to `equals` and the trust in the key | not exposed | the comparison is on the read path: a different node class, not a field read |
| 11 | Cached view objects: three references, or none | the map layer | memory of a map against the cost of building a view at each call | built: `ViewlessConcurrentHashMap`, a sibling of the readable `ObjectObjectConcurrentHashMap` (module `j4work-collections-chm-readable`) on the `java.util` layer `AbstractJavaUtilConcurrentHashMap`; the rule, re-stated on structure bytes, is met (see [the measurement](../measurements/scorecard/space/maps/small-policy.md)) | the fields differ: a sibling class on the shared map layer |
| 12 | Bulk and parallel operations: present, or absent | the map layer, `BulkTask` | the size of the class and of the jar against the operations | not exposed | a variant of the layer |
| 13 | Read/write-ratio bundles: a named choice of the points above | all of the above | the best answer for a stated workload against a choice for the caller to make | not exposed | named combinations of subclasses and a policy |

## The policy fields

A `TablePolicy` holds the settings that are constants in the JDK: the points 1 (the initial table length and the
growth load factor), 2 (shrink on clear) and 3 (the treeify threshold, with `NEVER_TREEIFY`): four settings. It also
carries three values of the algorithm that are not settings, the untreeify threshold, the minimum treeify capacity and
the transfer stride (6, 64 and 16 in the default policy); `withTreeifyThreshold` derives the first two from the
threshold it is given. The hash spreading (point 9) is not a field, because the quiet-host gate measured it:
the read path of a dependent miss was over the gate with it (getMissDependent 1.042 at one thread and 1.061 at four
against 0.955 and 0.887 for the base, [results](../measurements/experiments/results-2026-11-table-policy.md)). The read path reads
nothing from the policy; the policy is consulted at the treeify decision, at growth and at resize, and the spread of
a key is the fixed `NodeHash.spreadHash`. By the rule for the mechanism a different spreading is a different class and
not a field read. `TablePolicy.DEFAULT` holds the JDK's values, so a table built without a policy behaves as before, and
every constructor of the core, the map, the set and the generated primitive collections accepts a policy. The tree
thresholds are inert in the primitive collections, which never make a tree.

The measured price of the step is one reference field in the core: the empty map goes from 56 to 64 bytes, which is
the size of the JDK's (the field took the 4 bytes that stopping at 60 would have left, and alignment rounded the
instance up to 8). The core, the set and the primitive collections absorbed the field in alignment under the current
object header and stay at 48 bytes; under compact object headers they go from 40 to 48. A policy object is one per
policy, shared by every table built with it, so a custom policy costs its 40 bytes once per JVM (also 40 under compact
headers) and not per table; the space scorecard counts the table and not the policy ([space scorecard:
maps](../measurements/scorecard/space/maps/README.md)). How each field is validated, what it trades and what to
expect is in chapter [18](../how-it-works/18-tuning.md); what the
read costs, in chapter [16](../how-it-works/16-trade-offs.md). The measurement that decides whether the reads cost anything on
the hot path is a separate page of results, written from the quiet-host runs, [results of the table
policy](../measurements/experiments/results-2026-11-table-policy.md).

The sixth field is `initialTableLength`: the length of the first table
of a table constructed without a capacity (point 1), 16 by default and 2 in the preset `TablePolicy.SMALL`. It is read
once per table, where the table is allocated, so it costs the read path nothing; a capacity that a constructor was given
still wins over it, so the JDK's constructors behave as before. It took the policy object from 32 to 40 bytes under the
default header (36, rounded up to the alignment of 8) and left it at 32 under compact headers. Eager allocation, the
other half of the point's question, was dropped: allocating the table in the constructor spends the memory of an empty
table on every map, including the ones that stay empty, to save one compare-and-set at the first insertion.

## Evidence

- [Manual 18, tuning](../how-it-works/18-tuning.md): the fields as the user sees them.
- [Manual 16, trade-offs](../how-it-works/16-trade-offs.md): the policy against the seven axes.
- [Gates](../contributing/gates.md): what a change to the policy has to pass.
