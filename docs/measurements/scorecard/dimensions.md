# Dimensions

Up: [scorecard](README.md).

Every property we judge a collection by, with a one-line definition, a unit, and how it is measured or sourced. The
groups are lettered; a dimension is cited as its letter and number (A9, C3). Space (A) and garbage-collection impact (E)
are ordered first, see [weighting](README.md#weighting).

Source codes used below: **JOL** = deep size of the object graph, from the generator; **JMH** = timed benchmark on the
quiet host; **test** = a unit test proves it per implementation; **spec** = a fact taken from the class documentation,
quoted; **hand** = stated by hand next to the row, with a comment, not measured; **review** = judged by reading.

## A. Space

Measured with JOL per [size class](size-classes.md), separately for object keys and for int and long keys (the
specialised primitive structures against the generic structures that box their keys), under the default 12-byte
header on JDK 21 and under compact object headers measured on JDK 25.

| Id | Dimension | Definition | Unit | Source |
|----|-----------|------------|------|--------|
| A1 | Total bytes per class | Deep size: container object, arrays, nodes, cached views, boxes. Reported with and without the key and value objects ("total" and "structure"). | bytes | JOL |
| A2 | Fixed overhead and marginal cost | Intercept and slope of a line fitted over the measured fill levels. | bytes, bytes per entry | JOL, least squares |
| A3 | Slot waste ratio | Allocated slots divided by entries (load factor, power-of-two rounding, minimum capacity). | ratio | JOL plus a field read |
| A4 | Objects per entry | Each object is a header and a garbage-collector trace edge. | objects per entry | JOL |
| A5 | Pointer hops per lookup | Objects touched from the container to the key on a hit; an estimate of expected cache misses. | objects touched | hand |
| A6 | Retention after removal | Tombstones, tables that never shrink, nodes not released. Read as the bytes after `clear()` from MEDIUM, from LARGE and from HUGE against EMPTY; the rows named (shrink-on-clear) on the cleared pages are built with the policy that shrinks on clear, and sit beside their plain twins. | bytes | JOL |
| A7 | Boxing cost for primitives | The `Integer` and `Long` objects. Keys must be outside the box cache (here: values of 1,000,000 and above), or the cost is hidden in naive measurements. | bytes per entry | JOL |
| A8 | Off-table state | Counter stripes, cached view objects, lock objects, comparators. | bytes | JOL |
| A9 | Minimum allowed size, minimum capacity | The smallest table or node block the implementation will allocate (for example 16 slots by default in `ConcurrentHashMap`, none for `Map.of`, 4 to 16 in many open-addressing libraries). Reported as bytes at ONE, and whether the minimum is a constructor parameter, a constant, or structural. It is the dimension that decides the many-small-structures case. | bytes at ONE; parameter, constant or structural | JOL plus hand |
| A10 | Shrink policy | Never shrinks; shrinks on `clear()`; shrinks on removal below a threshold; compresses structurally (a trie). Also what the no-shrink choice buys (a simpler copy protocol in non-blocking tables; no bucket un-splitting in split-ordered tables). A family should contain shrinking members that pay for the shrinking elsewhere, and say where. The j4work rows named (shrink-on-clear) are the shrinking members on `clear()` ([design 14](../../design/shrink-on-clear.md)); what the shrinking costs on a refill is the `ClearRefillBenchmark` of `j4work-collections-benchmarks`, not a page. | category | JOL (bytes after `clear()` against EMPTY) plus spec |

## B. Time per operation

Single-threaded at every size class, with the dependent-chain loop shape as the gated figure and the tight loop as the
memory-level-parallelism sensitivity, see [benchmark method](../method.md). Concurrent structures add scaling
at 1, 2, 4, 8 and 16 threads. Source for all of B: JMH on the quiet host. The harness ran on the quiet host on
2026-11-18 and 19; the figures are on the [time pages](time/README.md).

| Id | Dimension | Definition | Unit |
|----|-----------|------------|------|
| B1 | Contains, get hit | Lookup of a present key. | ns per operation |
| B2 | Get miss | Lookup of an absent key. | ns per operation |
| B3 | Put new | Insert of an absent key, including amortised resize. | ns per operation |
| B4 | Put existing | Replace of a present key. | ns per operation |
| B5 | Remove existing | Removal of a present key. | ns per operation |
| B6 | Remove missing | Removal of an absent key. | ns per operation |
| B7 | Atomic read-modify-write | `putIfAbsent`, `compute`, `merge`. | ns per operation |
| B8 | Compare-and-set form | `replace(key, old, new)`. | ns per operation |
| B9 | `size()` | Element count. | ns per operation |
| B10 | `isEmpty()` | Emptiness test. | ns per operation |
| B11 | `clear()` | Removal of everything. | ns per operation |
| B12 | Iteration | Set-up cost, per-element cost, and per-element allocation (entry objects). | ns, ns per element, bytes per element |
| B13 | Keys, entries, values iteration | The three views compared. | ns per element |
| B14 | First insertion | Cost of lazy allocation on the first write. | ns |
| B15 | Resize worst-case pause | Tail latency (99th and 99.9th percentile) and who pays it; for a row with a snapshot also while a reader takes snapshots. | ns |
| B16 | Collision degradation | Adversarial keys with equal hash codes; whether the structure treeifies. | ns per operation |
| B17 | Bulk | `putAll`, `forEach`, parallel bulk operations. | ns per element |
| B18 | Copy, clone, snapshot | Cost of a consistent copy. | ns per element |
| B19 | Dependence on key cost | Calls of `equals` and `hashCode` per operation (identity keys against `String` keys). | calls per operation |

For each operation we also state the **complexity class** (expected and worst case) and the **progress guarantee**:
wait-free, lock-free, obstruction-free, blocking (with the lock scope: global, segment, bin or entry), or not
thread-safe. Source: spec and review.

## C. Concurrency semantics

| Id | Dimension | Definition | Source |
|----|-----------|------------|--------|
| C1 | Thread-safety level | None; externally synchronised; safe for concurrent readers only; concurrent readers and writers. | spec |
| C2 | Linearizability | Per operation and per compound operation (`putIfAbsent`, `compute`, `merge`, `replace`), including the correctness of the **return value**: a structure whose return value is wrong under contention has a defect even if its state is right. | model checking (Lincheck), spec |
| C3 | Iteration semantics | Fail-fast; weakly consistent; snapshot; undefined. May an element be visited twice or missed; what happens on concurrent modification. | spec, test |
| C4 | `size()` and `isEmpty()` accuracy | Exact; estimate; stale. Cost under contention (striped counters). | spec, test (best effort) |
| C5 | Visibility | Whether a completed write happens-before a later read (the publication guarantee). | spec |
| C6 | Null keys and values | Permitted or not, and the ambiguity it creates for `get`. | spec, test |
| C7 | Blocking relations | Can a reader block on a writer, a writer on a reader, a writer on a writer in another bin. | spec, review |
| C8 | Resize protocol | Stop-the-world; cooperative; incremental on access; chained sub-maps. Shrink policy. | spec, review |
| C9 | Scaling curves | Read-only, 90/10, 50/50 and write-only at 1 to 16 threads; false-sharing exposure. | JMH |
| C10 | Bulk-operation atomicity | `putAll`, `clear`, `equals`, `toArray`. | spec |

## D. Ordering

| Id | Dimension | Definition | Source |
|----|-----------|------------|--------|
| D1 | Iteration order | Unordered (hash); insertion; access; sorted (natural or comparator); index. | spec, test |
| D2 | Order stability | Same across runs? After a resize? After a removal and an add? | test |
| D3 | Range operations | First and last; floor and ceiling; sub-map, head-map and tail-map; descending iteration. | spec |
| D4 | Cost of the order | Extra references per entry, for example the two links of a linked hash map. | JOL (against the unordered sibling) |

## E. Garbage-collection impact

Ordered second in the scorecard, after space. The scorecard defines these dimensions and does not measure them.

| Id | Dimension | Definition | Unit |
|----|-----------|------------|------|
| E1 | Allocation per operation | In steady state: a put allocates a node; a get allocates nothing; an iterator may allocate an entry per step. | bytes per operation |
| E2 | Garbage per operation | Replaced nodes, copied arrays, boxes. | bytes per operation |
| E3 | Long-lived edges per entry | Old-generation trace and card-marking cost. | edges per entry |
| E4 | Humongous allocations | Arrays above half a G1 region for large tables. | yes or no, size |
| E5 | Promotion behaviour | Nodes allocated young and promoted mean compaction work. | review |
| E6 | Off-heap, cleaners, finalisation | None expected; recorded if present. | review |

## F. Key and value kinds

The matrix every structure is placed in.

| Id | Kind |
|----|------|
| F1 | Object key to object value |
| F2 | Object key, no value (a set) |
| F3 | Primitive key to object value |
| F4 | Primitive key to primitive value |
| F5 | Primitive key, no value (a set) |
| F6 | Object key to primitive value |

For primitives we also record boxed-generic against specialised, and which primitive (`int`, `long`, `double`).

The word **kind** is used twice here and means two things. The *key kind* (and value kind) is a property of the
measurement: object keys, `int` keys, `long` keys, enum keys. The *kind of an implementation* is a property of the
collection: a **generic** collection is type-parameterised and stores references, so an `int` key reaches it boxed; a
**primitive** collection is specialised for a key type and, for a map, a value type, and never boxes. One measurement
page is one key kind and compares implementations of both kinds on it, so a row reads "generic, boxed" or "primitive".
The two kinds are also the second package segment of a collection
([package layout](../../design/package-layout.md)). The word "general" is not used for the generic kind.

## G. API and ergonomics

| Id | Dimension | Definition | Source |
|----|-----------|------------|--------|
| G1 | Interfaces | `Map`, `ConcurrentMap`, `NavigableMap`, `Set`, `SortedSet` and so on. | spec |
| G2 | Live views | `keySet`, `values`, `entrySet` and their cost. | spec, JOL |
| G3 | Streams and spliterator | Characteristics reported. | spec |
| G4 | Serialisation | Serialisable or not, and the form. | spec |
| G5 | Container `equals`, `hashCode`, `clone` | Defined or not. | spec |
| G6 | Nullness contract | The JSpecify annotations on the API. | review |
| G7 | Racy-API avoidance | What the API refuses to offer (`contains` before `get`, exposing an iterator). | review |
| G8 | Readability of the implementation | Classes, lines, cyclomatic complexity, documentation of invariants (the j4work mission). | review, Checkstyle |

## H. Engineering evidence

| Id | Dimension | Definition |
|----|-----------|------------|
| H1 | Proof set | Compatibility kit or Guava testlib; Lincheck models covering every operation including return values; jcstress; JOL layout tests; JMH parity. |
| H2 | Known-bug history | Defects found in the structure over time. |
| H3 | Maintenance status | For third-party references. |

## What this means for the code

- A new row on the scorecard states, for every dimension it supports, whether the cell is measured, tested or cited. An
  empty cell is stated as not applicable or not yet measured, never left blank.
- A9 and A10 are reported for every row, because they decide the small-container profiles and because the JDK's own
  answers (a 16-slot default; tables that never shrink) are the most common hidden cost.
