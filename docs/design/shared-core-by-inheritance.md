# Shared core by inheritance

Up: [design](README.md).

The table, bucket locking, cooperative resize, striped count and tree buckets live once, in an abstract class
`ConcurrentHashTable`. `ViewlessConcurrentHashMap<K, V>` is built on it and so is `ObjectConcurrentHashSet<E>`, each
through public abstract bases; so is the readable equivalent of the JDK's class, `ObjectObjectConcurrentHashMap<K, V>`
of the module `j4work-collections-chm-readable`. The set therefore
needs no map, no view object and no dummy value. We chose inheritance over composition because it keeps all the state in
one object.

## The question

A concurrent set in Java is a `ConcurrentHashMap` with a sentinel value: each element costs a 32-byte node with a dead
value field, plus a key-set view and a map object per set. To build a set that is its own hash table, the table
machinery has to be reusable by two structures that differ only in what a node holds.

Two shapes were possible:

- **Composition:** a core object holding the table state, referenced by the map and by the set.
- **Inheritance:** the core is the superclass; the map and the set add their node kind.

## Decision

Inheritance. The core is `ConcurrentHashTable` (abstract; in the unexported package
`chm.internal.table`). `ViewlessConcurrentHashMap<K, V>` extends the public
`AbstractJavaUtilConcurrentHashMap<K, V>`, which implements `ConcurrentMap<K, V>` and `Serializable` and extends the
public `AbstractConcurrentHashMap<K, V>`, which extends the package-private `GenericMapTable`, which extends
`ConcurrentHashTable`. `ObjectConcurrentHashSet<E>` extends the public `AbstractObjectConcurrentHashSet<E>`, which
extends the package-private `GenericSetTable`, which extends `ConcurrentHashTable`, and implements
`Set<E>` and `Serializable` itself.

The map side has two abstract classes between the core and the two maps. `AbstractConcurrentHashMap` is the base:
the table logic of the generic map as protected operations, with no interface and no field.
`AbstractJavaUtilConcurrentHashMap` is the `java.util` layer over it: the `Map` surface, the views, the bulk operations
and the serial form that both maps share. `ObjectObjectConcurrentHashMap`
(of the readable module; it caches its three views) and `ViewlessConcurrentHashMap` (which builds them per call) differ
only in those view fields, which is why the choice is a class and not a setting: the fields differ.

Why composition was rejected:

- It puts the table fields in a second object. That is one more object per container (a header plus a reference) and
  one more dependent load on every `get`, the hottest path.
- With inheritance the same seven state fields (`table`, `nextTable`, `sizeControl`, `transferIndex`, `baseCount`,
  `counterCellsLock`, `counterCells`) sit in the same object as in the JDK, so `FootprintParityTest` can assert that the
  map is byte for byte as large as the extraction (less the two `AbstractMap` fields, plus the one reference to the
  table policy that the core has since the policy was added, see [variation points](variation-points.md)). An empty
  set is the core object itself: 48 bytes.

The one visible cost: the map no longer extends `java.util.AbstractMap` (the core has to be the superclass, and Java has
single inheritance). `AbstractMap` contributes nothing to a concurrent map, since every method it offers is overridden.
`map instanceof AbstractMap` is false; in exchange an empty map is 8 bytes smaller than the JDK's (56 against 64),
because the two reference fields `AbstractMap` declares and the JDK class never uses are gone. This is the single
intentional supertype difference from the JDK.

## The node family

| Type | Role | Size (compressed oops) |
|------|------|-----------------------|
| `HashNode` | base of every node, key-free: final `hash`, volatile `next` (a chain links elements only), `find` | header 12 + hash 4 + next 4 = 20 (24 aligned) |
| `ElementNode` | a non-control node, key-free: adds the copy hook `copyWithNext`; the traverser yields it | 24 (no fields added) |
| `KeyedNode<K>` | an element with a key: adds the final non-null `key`, `hasKey`, `matches`, `nextKeyed` and the copy hook `copyAsTreeNode` | 24 |
| `MapNode<K, V>` | a mapping: adds a volatile `value` | 32 (the JDK's size) under the current header, 24 under compact headers |
| `SetNode<E>` | an element: nothing added | 24 under either header |
| `TreeNode<K>` | value-free tree node (red-black links); a keyed node | n/a |
| `MapTreeNode`, `SetTreeNode` | tree nodes of a map and of a set | n/a |
| `ForwardingNode`, `ReservationNode`, `TreeBin` | control nodes: extend `HashNode` directly, identified by a negative `hash`, have no key; shared | n/a |

```
HashNode
  ElementNode
    KeyedNode<K> ── MapNode, SetNode
       └─ TreeNode<K> ── MapTreeNode, SetTreeNode
    IntKeyedNode ── IntObjectNode (generated)
  ForwardingNode, ReservationNode, TreeBin   (control nodes)
```

The core carries no key type: `K` appears only on `KeyedNode`, `TreeNode`, the layers' nodes and the public layers. The
core never calls a method on a key; the control nodes and the traverser see an `ElementNode`, and a layer views a node
as its own class once, at the boundary between core and layer. On the read path the boundary costs one checkcast per
node visited, where the code before it paid one per hit: a miss in a bucket with a chain of n nodes executes n, a miss
in an empty bucket none. At the table's load factor chains are short, and every gated map and set cell stayed within its
gate. Removing the key type from the core cost one cell: `reduceKeys` at the sequential threshold, one thread, measured
1.070 against 1.029 on the tree before the change, because every traversal now casts the traverser's element node to the
keyed node once per element and key iteration does the least work per element.

The exact sizes, offsets and free bytes of every node under both header models are pinned by the
[node layout rule](../contributing/node-layout.md).

A node is either an element or a control node, and the type says which. The JDK's `Node` serves both and gives a control
node a null key, so every reader must know that a node it has reached is not a control node. Here a method that needs a
key takes a `KeyedNode`, the traverser yields `ElementNode`s (which a layer views as its keyed node), a chain links
`ElementNode`s, and a control node cannot be asked for a key or copied. A control node has no key field, but that does
not make it smaller than an element: under the current header a
`ReservationNode` and a `ForwardingNode` are 24 bytes like a `SetNode`, and under compact headers they are 16 and 24
bytes against the `SetNode`'s 24 (the pinned numbers per model are in [node layout](../contributing/node-layout.md)). See
[nullness contracts](nullness-contracts.md) for why the split was chosen over a nullable key.

The tree node is value-free and is specialised twice because of single inheritance: `TreeNode` extends the value-free
`KeyedNode`, so it cannot also extend `MapNode`. An early version of the map layer used `Map.Entry` as the only common
type that had `getValue()` for a node, which forced explicit type witnesses at call sites; the named helper
`MapNodes.valueOf(node)` replaced them (see rule 16 in [readability rules](../contributing/readability-rules.md)).

## The protected surface

Everything a layer needs from the core is `protected`; the constructors are `protected` for the same reason. In
reading order the hooks are: construct, table, insertion, counting, resize, traversal, and building a table
off-line (deserialization). Where a layer would have reached into a core field, the core owns a named method
instead (`startWithDefaultTableSize`, `detachedTableLengthFor`, `publishDetachedTable`). The views of the map are
not subclasses of the core and so cannot call a protected member; the map gives them package-private accessors.
The core is in a package the module does not export, so this surface is not published API: see
[published API and stability](../using/published-api-and-stability.md) and
[package layout](package-layout.md).

## The parity expectation this design lives under

Re-expressing the map on the core is allowed only if the map stays at most 1.05 of the JDK and at most 1.02 of the
pre-core readable rewrite (the `pretask` arm) on every cell. If it does not, the fallback is to generate the set from
the map source rather than inherit. On a quiet host the set passed every gate; the map passed every gate but one, and
that one is a loop-shape effect that we measured, explained and accepted, below. The gate is judged on the **dependent**
lookup shapes and on the write operations; the tight lookup shapes are reported as MLP-sensitivity
([benchmark method](../measurements/method.md#loop-shape-and-memory-level-parallelism)). The first run and its
numbers are on the [first chm results page](../measurements/experiments/results-2026-11-06-chm.md), the re-run with both shapes on the
[loop-shape results page](../measurements/experiments/results-2026-11-07-chm-loop-shapes.md).

Two four-thread latency cells were marginally over their gates in the second run on the quiet host (`getHitDependent`
1.052 against 1.05; set `containsMissDependent` 1.030 against 1.00). A third run with nine rounds and an A/A control
(each arm against a second fork of itself) settled both: medians 1.008 and 0.957, within the gates, with an A/A noise
floor of about plus or minus 0.09 per round, larger than the gate margin. The gates were not widened. See
[the noise floor](../measurements/method.md#noise-floor-aa-control) and the run 3 sections of the
[map](../measurements/experiments/results-2026-11-07-chm-loop-shapes.md#result-of-run-3) and
[set](../measurements/experiments/results-2026-11-07-set-loop-shapes.md#result-of-run-3) result pages.

## Residual cost

On the shared core, `getMiss` in the tight benchmark loop (independent random keys with a constant bound over a 1M-key
table) is 1.15 to 1.16 of the pre-core map at one thread (1.152 to 1.161 in three further runs, 1.175 in the first) and
about 1.12 at four. The cause is not the lookup. The inlined lookup is the same operation for operation; the compiled
loop of the core-based map carries about 7 more instructions per operation (70 against 77, an increase of about 10 per
cent, register-to-register moves chosen by the register allocator), and the cache, TLB and allocation behaviour per
operation are identical. A loop that overlaps many cache-missing lookups is limited by how many iterations fit in the
CPU's out-of-order window, so a longer iteration costs time there; a loop limited by anything else shows no gap. We
measured 0.98 to 1.02 with a non-constant random bound, a precomputed index array and a dependent chain, and at most
1.03 on cache-resident tables.

The experiments behind that diagnosis ran on a quiet 8-core x86 host at one thread, with one JMH fork per benchmark, arm
and round, three rounds and the arms alternating in a rotating order; `pretask` is the readable map before the shared
core was extracted (that arm lives in the internal area of the working repository) and `jdk` is
`java.util.concurrent.ConcurrentHashMap`. Ratios are `j4work / pretask`, the median of the per-round quotients.

| Experiment | What it varied | What it showed |
|---|---|---|
| Arm order | the order of the arms in each round, every arm in a fresh JVM | `j4work` was the slowest arm in every position: 1.175, 1.182 and 1.151 in three rounds; the control cell reproduced it in three passes (1.155, 1.152, 1.153) |
| Inlining | `-XX:+PrintInlining` of the compiled benchmark stub | `get` is inlined at the call site in both arms with the same callees: `Integer::hashCode`, `spreadHash`, `tableIndex`, `nodeAt` and the `VarHandle` acquire read |
| Table size | 1,000 to 1,000,000 keys | `getMiss` 1.006, 1.030, 0.999 and 1.007 at 1,000, 10,000, 100,000 and 1,000,000 keys (this benchmark class draws its random index differently, and its loop is 30 ns slower for every arm) |
| Allocation | `-prof gc` | 2.80 B/op (`j4work`), 2.81 (`jdk`) and 2.81 (`pretask`): equal within noise, and the harness's own cost |
| Object layout | JOL | the JDK class and the pre-core map are 64 bytes, the core-based map 56; the count and resize fields and `table` sit inside one 64-byte span in every arm; the node classes are 32 bytes in both |
| Collector and heap | no collection during setup, serial, parallel | 0.978 and 1.014, 1.004 and 1.008, 1.014 and 1.012 (two passes each), in the benchmark class that shows no gap |
| Loop shape | constant bound with helper methods, constant bound, bound read from a field, precomputed index array, index depending on the previous result | 1.152, 1.161, 1.018, 0.980 and 1.008: the gap exists only in the two constant-bound loops, which are also the loops in which `pretask` and the JDK are fast (63 ns against 93 ns for the field bound) |
| JVM flags | transparent huge pages, serial, parallel and two pre-touched heap settings on the original loop | 1.145, 1.174, 1.146, 1.107 and 1.083 against 1.153 without flags: not a page-table, TLB or heap-placement effect |
| Machine code and counters | C2 disassembly of the stub; `perfnorm` on a busy developer machine, two runs per arm, where event counts are reliable and cycle counts are not | the same operations; the core-based arm has three extra register moves before the loop body and three after it; instructions per operation 70.5 and 68.9 (`pretask`) against 76.6 and 76.7 (`j4work`), with the same L1 load misses (4.74, 4.69 against 4.73, 4.75), last-level-cache load misses (2.64, 2.67 against 2.68, 2.56) and data-TLB load misses (2.01, 2.00 against 2.01, 2.01) |

A second, separate finding shows how this kind of cost hides. For a time the key comparison in `KeyedNode.hasKey` was
written `Objects.equals(lookupKey, key)`, and the tight `computeIfAbsentHit` loop jumped to 1.27 of the pre-core map,
from 1.025. `Objects.equals` is one shared static method: the type profile at its internal `a.equals(b)` call site is
polluted by every caller in the JVM, so the compiler emits an unbound virtual call there instead of inlining
`Integer.equals` or `String.equals` (`-XX:+PrintInlining` shows `Objects::equals` inlined into `computeIfAbsent` with
the `equals` call inside it reported as `no static binding`). A hand-written comparison owns its call site, so its
profile is the one key class of the map. Instructions per `computeIfAbsentHit`: 90.5 for the pre-core map, 107.2 with
`Objects.equals`, 90.6 with `lookupKey == key || lookupKey.equals(key)` (the lookup key is non-null by contract, so
there is no null test). The counts for `getHit` (85.6), `getMiss` (76.3) and `mixed90To10` (148.3) do not depend on the
form of the comparison. `hasKey` is therefore the one exception to the `Objects.equals` rule ([readability rule
15](../contributing/readability-rules.md)); the other equality sites are not lookup hot paths.

The residual is accepted and documented, not chased. A source edit that restored the old instruction count would be a
perturbation of the compiler's register allocation, not a fix, and would move again with unrelated edits. No production
code compensates for it. The parity expectation is on the dependent loop shape; the tight shape stays in every results
table as an MLP-sensitivity column. The maintainers can overrule it; the evidence is the table above, and
`bin/perfnorm-local.sh` is the cheap way to screen any edit of `get`.

## What this means for the code

- State shared by every structure goes in `ConcurrentHashTable`; anything that touches a value goes in the map layer.
  Check `FootprintParityTest` and `SetFootprintTest` after any field change.
- A structure that extends the core inherits its fields: adding a field to the core costs every subclass.
- Do not introduce a second object per container to hold table state.
