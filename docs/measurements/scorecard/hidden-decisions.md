# Hidden decisions

The numbers on this page are rendered from the space run `space-c9db66c731cd` (deep sizes measured with JOL 0.17 on JDK
21.0.13.1) and from the narrowing audit `narrowing-009414d77a52`.

Up: [scorecard](README.md).

A hidden decision is a trade-off buried in an implementation that the caller never sees, and that a small patch or a
recomposition would shift. The format is always the same: **decision, what it costs and buys, what shifts**. Each
item is then marked:

- **measured**: the quantitative core of the claim has a number on this page, taken from the committed run file
  `data/scorecard/space-c9db66c731cd.json` (the space scorecard pages for [maps](space/maps/README.md),
  [sets](space/sets/README.md) and [lists](space/lists/README.md) are rendered from the same file), or is proven by a
  test;
- **not measured**: no number; the last column says what it would take.

This page is generated: the text below is the template of the generator `HiddenDecisionsMarkdown`, and every number is
filled in from the run file. Bytes are *structure bytes* (the container without its key and value objects) with object
keys under the default 12-byte header unless the cell says otherwise; "compact" is the measured
compact-header model, JDK 25 with `-XX:+UseCompactObjectHeaders`. The size classes are ONE (1 entry), TINY (4),
SMALL (16), MEDIUM (256), LARGE (65,536).

## ConcurrentHashMap (JDK 21)

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 1 | Default initial table of 16 slots on first insert | A map holding one entry carries 16 slots of table. `new ConcurrentHashMap<>(1)` already gives a 2-slot table, so the decision is the default, not the mechanism. | A size-class-aware default, or a builder that takes the expected class, shifts EMPTY, ONE and TINY footprint at no code cost. In j4work the default is the policy field `initialTableLength` of the table policy (`TablePolicy.SMALL` sets 2): a table for the expected class is a constructor argument, not a patch. | measured | JDK `ConcurrentHashMap`: ONE 176 B with the default, 120 B with `(1)` (-56 B); TINY 272 B against 240 B (-32 B); SMALL 720 B against 720 B (the table has grown to the same length). j4work map: ONE 176 B against 120 B and 120 B with `TablePolicy.SMALL`. Table slots at ONE: 16 against 2. |
| 2 | Load factor fixed at 0.75 (the constructor argument only affects initial sizing) | 1.33 to 2.67 slots per entry across the doubling cycle. | A tunable factor is a one-line change for chained tables; for open addressing it becomes the main space and time knob. | measured | Table slots per entry in the JDK map: TINY 4.00, SMALL 2.00, MEDIUM 2.00, LARGE 2.00 (65,536 entries sit just above the resize threshold of a 65,536-slot table, so the table is twice that). |
| 3 | A node is hash, key, value and next | One object and one trace edge per entry. | The flat (open-addressed) family removes the node; a map-free set removes the value. | measured | Instance sizes: JDK `ConcurrentHashMap.Node` 32 B (24 B with compact headers); j4work `MapNode` 32 B; j4work `SetNode` 24 B (24 B compact). Fitted marginal cost per entry: JDK map 40 B, j4work set 32 B, fastutil open-addressing map 16 B. |
| 4 | Three cached view fields plus counter machinery in the map object | An empty, never-used map is already a 64-byte object. | A composition without cached views and without striping shrinks EMPTY; the map-free set shows 48 bytes. | measured | EMPTY bytes: JDK map 64 B, j4work map 64 B, j4work `ObjectConcurrentHashSet` 48 B, JDK `newKeySet()` 104 B. With compact headers: 64 B, 56 B, 48 B, 96 B. |
| 5 | Treeify threshold 8, minimum treeify capacity 64 | Defence against hostile hash codes, paid with tree-bin code and tree nodes that are larger than list nodes. | With node types instead of sign-bit tags, a composition without tree bins is a deletion, not a patch: a documented "trusted keys" variant. | measured (instance sizes only; the degradation cost is time, not measured) | Instance sizes: JDK `ConcurrentHashMap.TreeNode` 48 B against the list node 32 B; j4work `MapTreeNode` 48 B, `SetTreeNode` 48 B against 24 B. Adversarial time needs the quiet host (B16). |
| 6 | Null keys and values forbidden | `get() == null` unambiguously means absent, which is what makes `compute` and `putIfAbsent` atomic and cheap. | Keep. `HashMap`'s null tolerance is the opposite trade and needs `containsKey`. | measured (by test) | Proven per row in the [fact matrix](scorecard-facts.md): `ConcurrentHashMap` rejects null keys and values, `HashMap` accepts both. |
| 7 | Counter stripes allocated on contention only | Small maps never pay; `sum` is linear in the number of stripes. | An exact-versus-approximate size policy per composition. | not measured | Needs a contended population run; stripe allocation is non-deterministic, so it needs a stress harness, not a JOL snapshot. The stripe cell itself is 152 B (144 B with compact headers) in the JDK map and 152 B in the j4work map (padded against false sharing). |
| 8 | Resize in strides of 16 bins per helper thread | A tail-latency and throughput knob. | Incremental-on-access resize is a different protocol, not a patch. | not measured | Needs the quiet host and a latency histogram (B15). |
| 9 | Iteration order is hash order and changes on resize | Free. One extra pair of references per entry buys insertion order (as a linked hash map does). | A composition, not a patch. | measured | Cost of insertion order, `LinkedHashMap` against `HashMap`: EMPTY +16 B, ONE +24 B, TINY +48 B, SMALL +144 B; fitted marginal cost 48 B against 40 B per entry. That is the two links of `LinkedHashMap.Entry` (40 B against 32 B). |
| 10 | `putAll`, `clear` and `equals` are not atomic | Documented; no coordination cost. | A snapshot-capable member of the family changes this; this class cannot. | not measured | A stress test that observes a half-applied `putAll`; the documentation sentence is cited in the [fact matrix](scorecard-facts.md). |
| 11 | Legacy: ignored `concurrencyLevel`, segment-emulating serialised form | Dead parameters and compatibility code. | Already dropped in the rewrite's design. | not measured | A serialised-size comparison; no effect on the in-memory footprint. |
| 12 | Lazy table allocation; `clear()` keeps the table | EMPTY is cheap; a cleared container stays as large as the table was. | A shrink-on-clear policy is a small patch with a measurable trade. | measured | Structure bytes after `clear()` from MEDIUM (256 entries) and from LARGE (65,536 entries), against EMPTY: see the table below; every hash table keeps its table. |

### What `clear()` leaves behind, item 12 for every JDK map

Structure bytes with object keys under the default header, exact. The origin is part of the name: what a table keeps
depends on how big it got (see [size classes](size-classes.md)).

| implementation | class | EMPTY | cleared from MEDIUM (256) | cleared from LARGE (65,536) |
|----------------|-------|------:|--------------------------:|----------------------------:|
| JDK | `HashMap` | 48 | 2,112 | 524,352 |
| JDK | `LinkedHashMap` | 64 | 2,128 | 524,368 |
| JDK | `TreeMap` | 48 | 48 | 48 |
| JDK | `ConcurrentHashMap` | 64 | 2,128 | 524,368 |
| JDK | `ConcurrentSkipListMap` | 48 | 128 | 128 |
| JDK | `Hashtable` | 112 | 1,600 | 393,280 |
| JDK | `Collections.synchronizedMap(HashMap)` | 80 | 2,144 | 524,384 |
| JDK | `IdentityHashMap` | 312 | 4,152 | 1,048,632 |
| JDK | `WeakHashMap` | 232 | 2,216 | 524,456 |

## HashMap and HashSet (JDK 21)

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 13 | `HashSet` is a `HashMap` plus a shared dummy value | Every element pays a node with a dead value field, and the set is two objects. | A map-free set saves 8 bytes per entry and one object (shown for the concurrent case). | measured | `HashSet` against `HashMap`: EMPTY 64 B against 48 B, TINY 288 B against 256 B; fitted marginal cost per entry: set 40 B, map 40 B, so the dead value field is paid by every element. The map-free j4work `ObjectConcurrentHashSet`: EMPTY 48 B, TINY 224 B, SMALL 576 B against `HashSet` 736 B; marginal cost 32 B per entry. |
| 14 | Same 16-slot default, same 0.75 factor, same treeify policy as the concurrent map | Items 1, 2 and 5 apply. | Same as 1, 2 and 5. | measured | `HashMap`: ONE 160 B with the default, 104 B with `(1)` (-56 B); TINY 256 B against 224 B. `HashSet`: ONE 192 B against 136 B. Table slots at ONE: 16 against 2 (a 1-slot table is doubled to 2 by the first insertion). |
| 15 | A tree node extends the linked-hash-map entry | A tree node is larger than 56 bytes even in a plain `HashMap`. | A composition without trees. | measured | Instance size of `HashMap.TreeNode`: 56 B (also 56 B with compact headers) against 32 B for a list node and 40 B for the entry it extends. |
| 16 | Linked-hash-map hooks are empty virtual methods in `HashMap` | Zero cost after JIT compilation but a readability cost. | The library makes ordering a composition. | not measured | Needs inlining evidence (a compiler log) or a JMH comparison on the quiet host. |
| 17 | A modification count for fail-fast iterators | 4 bytes per map and one write per mutation. | A knob for single-writer contexts. | measured (space: the field in the instance layout); the per-mutation write is not measured | `HashMap` instance: 48 B (40 B compact), of which the count is one 4-byte field; the write needs JMH. Whether dropping the count would shrink the instance is in the [narrowing audit](narrowing-audit.md). |

## Boxed primitives (any JDK map)

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 18 | `Integer` and `Long` keys are boxed objects | 16 bytes per box plus the reference; far more per entry than a specialised structure. The box cache (-128 to 127) hides this in naive benchmarks; measurements must use keys outside it. | Specialised primitive structures. | measured | Keys are 1,000,000 and above, outside the cache. Int sets, total bytes including the boxes: `HashSet` of `Integer` 208 B at ONE, 992 B at SMALL, 56 B per entry at LARGE; fastutil `IntOpenHashSet` 200 B, 200 B, 8 B per entry. Long sets at LARGE: `HashSet` of `Long` 64 B against `LongOpenHashSet` 16 B per entry. Int-to-object maps at LARGE (values boxed in both): `HashMap` 72 B against `Int2ObjectOpenHashMap` 32 B per entry. The specialised sets are flat at ONE to SMALL because of their minimum capacity (item 21). |

## CopyOnWriteArraySet and CopyOnWriteArrayList

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 19 | One array copy per write (linear in the size) | Buys snapshot iteration and a small footprint: an object plus an array. | Bounding the copy by a fixed size and promoting beyond it (not built). | measured (footprint at TINY and SMALL); the write cost is not measured | `CopyOnWriteArraySet`: TINY 88 B, SMALL 136 B; against `HashSet` 288 B and 736 B. `CopyOnWriteArrayList`: 72 B and 120 B. Write cost needs JMH. |

## Against the copy-on-write floor

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 20 | Hash containers at TINY and SMALL are compared with the computed floor of one holder reference plus one exact array | A hash container pays a table, nodes and a wrapper object where the floor pays one array. | A small-container representation that beats the floor on bytes at ONE, TINY and SMALL; the principle is that a structure that does not beat the floor on the profile's weighted dimension is not justified for that class. | measured (floor COMPUTED) | Sets of object keys, structure bytes against the floor of 28 B, 36 B and 84 B at ONE, TINY and SMALL: `HashSet` 192 B, 288 B, 736 B (6.86×, 8.00×, 8.76× times the floor); j4work `ObjectConcurrentHashSet` 152 B, 224 B, 576 B (5.43×, 6.22×, 6.86× times). Maps against the map floor of 28 B, 52 B and 148 B: `HashMap` 160 B, 256 B, 704 B (5.71×, 4.92×, 4.76× times); `ConcurrentHashMap` 176 B, 272 B, 720 B (6.29×, 5.23×, 4.86× times). The weakly measured floor, `CopyOnWriteArraySet`, is 80 B, 88 B, 136 B. |

## Minimum capacity of the reference libraries

| # | Decision | Costs and buys | What shifts | Evidence | Numbers, or what it would take |
|--:|----------|----------------------|-------------|--------|--------------------------------|
| 21 | Open-addressing libraries allocate their default-sized arrays at construction or first write, whatever is stored | A structure holding one entry carries the whole default table; the "super-light" case is lost. | A size-class-aware constructor or a small representation below the table. | measured | fastutil `IntOpenHashSet`: EMPTY 200 B, ONE 200 B, SMALL 200 B (33 slots at ONE). Eclipse `IntHashSet`: ONE 120 B. fastutil `ObjectOpenHashSet`: EMPTY 200 B, ONE 200 B. JCTools `NonBlockingHashMap`: EMPTY 1.11 KB, ONE 1.11 KB. The array-backed fastutil `ObjectArraySet` (linear scan): EMPTY 40 B, ONE 48 B, TINY 56 B, SMALL 104 B. |

## Candidate variants from the narrowing audit

Each table row is a narrowing of the fields of an instantiated class that shrinks the instance under at least one header
model, taken from the [narrowing audit](narrowing-audit.md). The saving is computed with JOL on a described class; the
variant is not built, so it is not measured. The restriction is what the variant takes away.

| # | Variant | Costs and buys | What shifts (the restriction) | Evidence | What it would take |
|--:|---------|----------------------|-------------------------------|--------|--------------------|
| 22 | `CompactObjectObjectConcurrentHashMap` limited to 2^31 - 1 entries (j4work class `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap`) | Instance 64 to 56 bytes with the default header (8 saved), 56 to 56 with compact headers (0 saved). | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. | not measured (the saving is computed) | narrow ConcurrentHashTable.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 23 | `CompactObjectObjectConcurrentHashMap` limited to a 32,768-slot table (j4work class `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap`) | Instance 64 to 56 bytes with the default header (8 saved), 56 to 48 with compact headers (8 saved). | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. | not measured (the saving is computed) | narrow ConcurrentHashTable.sizeControl to short; narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 24 | `CompactObjectObjectConcurrentHashMap` with a single count and a resize-state object (j4work class `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap`) | Instance 64 to 56 bytes with the default header (8 saved), 56 to 48 with compact headers (8 saved). | No striped counting and the next table kept in a resize-state object: the hot path keeps a single count, resizes pay one more indirection. | not measured (the saving is computed) | drop ConcurrentHashTable.counterCells; drop ConcurrentHashTable.nextTable, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 25 | `CompactObjectConcurrentHashSet` limited to 2^31 - 1 entries (j4work class `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet`) | Instance 48 to 48 bytes with the default header (0 saved), 48 to 40 with compact headers (8 saved). | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. | not measured (the saving is computed) | narrow ConcurrentHashTable.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 26 | `CompactObjectConcurrentHashSet` limited to a 32,768-slot table (j4work class `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet`) | Instance 48 to 40 bytes with the default header (8 saved), 48 to 40 with compact headers (8 saved). | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. | not measured (the saving is computed) | narrow ConcurrentHashTable.sizeControl to short; narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 27 | `CompactObjectConcurrentHashSet` with a single count and a resize-state object (j4work class `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet`) | Instance 48 to 40 bytes with the default header (8 saved), 48 to 40 with compact headers (8 saved). | No striped counting and the next table kept in a resize-state object: the hot path keeps a single count, resizes pay one more indirection. | not measured (the saving is computed) | drop ConcurrentHashTable.counterCells; drop ConcurrentHashTable.nextTable, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 28 | `CompactTraverser` limited to a 32,768-slot table (j4work class `org.j4work.collections.chm.Traverser`) | Instance 48 to 40 bytes with the default header (8 saved), 40 to 32 with compact headers (8 saved). | All four traversal counters become shorts: a 32,767-slot table at most. | not measured (the saving is computed) | narrow Traverser.index to short; narrow Traverser.baseIndex to short; narrow Traverser.baseLimit to short; narrow Traverser.baseSize to short, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 29 | `CompactHashMap` limited to 24,576 entries (JDK class `java.util.HashMap`) | Instance 48 to 40 bytes with the default header (8 saved), 40 to 40 with compact headers (0 saved). | Both counters become shorts: at most 24,576 entries (the threshold of a 32,768-slot table). | not measured (the saving is computed) | narrow HashMap.size to short; narrow HashMap.threshold to short, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 30 | `CompactConcurrentHashMap` limited to 2^31 - 1 entries (JDK class `java.util.concurrent.ConcurrentHashMap`) | Instance 64 to 64 bytes with the default header (0 saved), 64 to 56 with compact headers (8 saved). | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. | not measured (the saving is computed) | narrow ConcurrentHashMap.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 31 | `CompactConcurrentHashMap` limited to a 32,768-slot table (JDK class `java.util.concurrent.ConcurrentHashMap`) | Instance 64 to 56 bytes with the default header (8 saved), 64 to 56 with compact headers (8 saved). | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. | not measured (the saving is computed) | narrow ConcurrentHashMap.sizeCtl to short; narrow ConcurrentHashMap.transferIndex to short; narrow ConcurrentHashMap.baseCount to int, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |
| 32 | `CompactTraverser` limited to a 32,768-slot table (JDK class `java.util.concurrent.ConcurrentHashMap$Traverser`) | Instance 48 to 40 bytes with the default header (8 saved), 40 to 32 with compact headers (8 saved). | All four traversal counters become shorts: a 32,767-slot table at most. | not measured (the saving is computed) | narrow ConcurrentHashMap.Traverser.index to short; narrow ConcurrentHashMap.Traverser.baseIndex to short; narrow ConcurrentHashMap.Traverser.baseLimit to short; narrow ConcurrentHashMap.Traverser.baseSize to short, in [the narrowing audit](narrowing-audit.md). Building the variant and measuring it with the scorecard is what it would take. |

## What this means for the code

- Every item marked measured is a knob whose price is known; a variant that moves it is judged against the number on
  this page, which is regenerated with the scorecard.
- Every item marked not measured says what the measurement needs; none is dropped.
