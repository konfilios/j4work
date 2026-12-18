# 16 Trade-offs

Up: [How it works](README.md). Previous: [15 Memory model](15-memory-model.md). Next: [18 Tuning](18-tuning.md).

The classes of `j4work-collections` state, in a Trade-offs block of their Javadoc, what they cost and what they buy on
the same seven axes: read path, write path, memory, ordering, iteration consistency, `size()` and resize behaviour. A
class leaves out an axis that does not apply to it, or marks it "n/a". This chapter collects those blocks into one
reading. For each axis it says what the structure as a whole offers, which classes pay for it and where the price is,
and it links the chapter that shows the mechanism. It is a synthesis and a map: the evidence for each statement is the
chapter it links and the block of the class it names. The numbers are generated from the layouts of the classes, and the
benchmark numbers that bear on these trade-offs are not copied here, only linked.

## What it is

The trade-off of the whole map is one sentence: a reader never blocks and a writer sometimes does. Everything else on
the seven axes is what it costs to keep that sentence true.

**The reader path.** A lookup reads the volatile field `table` once, reads the slot of its bucket with acquire ordering
through `nodeAt`, and follows `next` and `value`, which are volatile, and `key` and `hash`, which are final. It takes no
lock, retries nothing and waits for nothing, whatever the writers are doing. That is the Read path axis. The other six
axes describe what it costs the rest of the structure to keep this path lock-free: writers that serialise on a bucket, a
node per element, an order that nobody promises, an iterator that is only weakly consistent, a count that is an
estimate, and a resize that has to leave readers a way through.

A thing worth knowing before the axes: the blocks are written per class, and a class that is a view of another says "as
for" the other. A block that leaves out an axis, or marks it "n/a", states that the class does not take part in that
axis, which is why a class with no state, such as `KeyedNodes` or `SetNodes`, says it once in a line instead of in seven
bullets. The convention is rule 17 of the [readability rules](../contributing/readability-rules.md), and design
principle 2 of the [mission](../design/mission-and-principles.md) is why it exists: alternatives are compared under
identical headings.

## The seven axes

Under each axis the classes are grouped as the code is: the core (`ConcurrentHashTable` and the other classes of the
package `chm`), the bins (`chm.internal.bin` and the helpers next to it), the layers (the map and the set, the map's
bulk tasks among them). The bulk task classes state the same seven bullets with the same text, so they are covered by
`BulkTask` and by the family table of chapter 13, and are not named one by one.

### Read path

Chapters 07 and 11. The core's read path is lock-free: one acquire read of the table and one of the bucket, then a walk
of the chain or a tree search. It never blocks and never retries (`ConcurrentHashTable`).

**Core.** `HashNode` makes it work: `hash` is final, so a reader that has the node sees it without a fence, and `next`
is volatile, so a reader sees the latest chain without a lock. `KeyedNode` adds `key`, final for the same reason, and
`ElementNode` adds nothing to the path: a type test against it is a subtype check against an abstract class, which the
traversal never makes because it only reaches elements through chains. A `Traverser` does one acquire read per bucket
and one volatile read per link, and walks a tree bin as a list through `first`, so a traversal never waits for a tree
writer. The count and the resize are not on the path at all: `SizeControl` is never read by a lookup, and
`CounterCells`, `CounterCell`, `CounterCellValueHolder`, `CounterCellLeadingPadding`, `CounterProbe`, `ContendedAdd` and
`AddStep` are read only by `size()`, whose sum visits the base and every counter cell and so is linear in the number of
counter cells.

**Bins.** `TableAccess` is the slot read: `nodeAt` is an acquire load, which its block says is a plain load on x86 and a
load-acquire on ARM. `TreeNode` and `TreeBin` make the path longer for a crowded bucket: a tree search is logarithmic,
but, as the block of `TreeNode` says, each step costs about twice a list step, and a lookup that meets a tree bin enters
it as a reader with one compare-and-set and leaves it with one atomic add. While a writer holds or awaits the lock, the
reader scans the list form instead, which is slower but maximises aggregate throughput. `KeyOrdering` is reached only
when two keys share a hash, that is under heavy collisions; `NodeHash` spreads the hash once and masks it, a few
instructions the JIT inlines. A lookup that lands on a `ForwardingNode` pays one extra hop to the next table and never
blocks; one that lands on a `ReservationNode` gets null from its `find` at once. `MapNodes` is one cast against a final
class, which the JIT folds into one class-word comparison, and `KeyedNodes` is one cast against an abstract class per
element visited: the helper classes that exist only to cross the boundary between the core and a layer take part in no
other axis.

**Layers.** The map adds one volatile read of the value (`MapNode`, `MapTreeNode`); the set has no value to load
(`ObjectConcurrentHashSet`, `SetNode`). `containsValue`, and so the `contains` of the values view, is a full traversal.

**Policies.** The read path reads nothing from the table policy: the stored hash of the key is the fixed
`NodeHash.spreadHash`, and the policy is consulted at the treeify decision, at growth and at resize. A hash spreading
held in the policy was tried and cost a dependent miss two loads before the hash existed, which showed as about 4% of
that miss ([results](../measurements/experiments/results-2026-11-table-policy.md)), so it was taken out again (chapter
18).

**Bulk.** `BulkTask` is lock-free over the table with a traverser of its own; it costs one extra reference per node step
compared with a traversal inlined into the task. The `KeySpliterator` and the iterators are the same read path as the
`Traverser`.

### Write path

Chapters 08, 09 and 10. A write is a compare-and-set into an empty bucket, otherwise a lock on the bucket's first node,
so writers to the same bucket serialise while writers to different buckets do not interact (`ConcurrentHashTable`,
`ViewlessConcurrentHashMap`, `ObjectConcurrentHashSet`). The price is paid by whoever shares a bucket with a slow
writer: a slow `equals` or a slow compute function holds the monitor of the bucket and stalls every other writer of it,
and `ListBin` says so.

**Core.** A `BinUpdate` carries three facts out of a synchronized block without writing to shared state. A generic
map or set allocates one small short-lived `BinUpdate` per locked write, and the library does not count on the JIT
removing it; an overwriting `put` of the generic map allocates 24 B per call, as the [allocation
results](../measurements/experiments/results-2026-11-23-generic-write-allocation.md) show. The primitive maps and sets
do not use one: the facts of a write are local variables of the operation method, which holds the lock and the walk of
the bucket, so a write allocates nothing but its node, whether or not anything is inlined. The counting path adds no hot
spot: each thread adds to a counter cell chosen by its `CounterProbe`, `ContendedAdd` spins only on compare-and-set
failures and on the counter cells lock, which is held for a few instructions, and growth of the counter cells is damped
by requiring two consecutive collisions. `CounterCells` skips the resize check on a contended add unless the bucket
already held two or more nodes, so that few puts pay for reading all the counter cells. The `ThreadLocal` lookup of the
probe is slower than a field read, and is paid only on the contended path. `ResizeTransfer` moves a bucket under its
lock, so a writer to that bucket waits for the move, and other writers that reach a moved bucket help the resize instead
of waiting for it; a writer cannot update a moved bucket, it helps and retries (`ForwardingNode`). `SizeControl` is one
volatile int that serves as initialisation lock, resize generation, helper counter and threshold, so a compare-and-set
on it is all the synchronisation the resize needs; the price is that its meaning must be decoded in one place.

**Bins.** `TreeBin` takes the root write lock only for the rebalancing step and waits for the readers to drain; at most
one writer can wait, so a single `waiter` field is enough. `RedBlackBalancing` is logarithmic, with at most two
rotations for an insertion and three for a deletion, and `TreeNodeChain` is used only while building new bins from nodes
that no other thread can see yet. `ReservationNode` is what lets a compute function run under the bucket lock without
allocating the real node first; the price is one short-lived object per computation into an empty bucket.

**Layers.** The map replaces a value in place with a volatile write under the bucket lock, and the set has nothing to
replace; the compute family runs the caller's function under the bucket lock (chapter 09), which is the stall of the
paragraph above. Removing through the views is a series of single-mapping removals, not an atomic operation.

**Bulk.** None: a bulk operation never changes the map, and only the caller's function may (`BulkTask`).

**Policies.** The write path meets the table policy where a bucket grows long: `finishInsertion` compares the length the
update visited with the treeify threshold of the policy, and `treeifyBin` compares the table length with its minimum
treeify capacity (`TablePolicy`). A lower treeify threshold gives a long bucket a tree sooner, which costs heavier nodes
and a more expensive write, and a table that never makes trees (`NEVER_TREEIFY`) keeps every write a walk of a chain,
which is cheap while chains are short and has no bound when they are not (chapter 18).

### Memory

Chapters 02 and 03. The structure is a node per element plus the table; there are no entry objects beyond the nodes and
no wrapper per bucket. The table state is fields of the object itself, because the layers extend the core, so a layer
adds no object and no indirection: the core is 48 bytes under the current layout, a set is 48 bytes and a map
`ObjectObjectConcurrentHashMap`
([source](../../collections/reference/j4work-collections-chm-readable/src/main/java/org/j4work/collections/chm/readable/ObjectObjectConcurrentHashMap.java),
the readable equivalent of the JDK's map, in the repository's module `j4work-collections-chm-readable`, not in the
published jars) is 64, which is the core plus the three references to its views; the viewless sibling is the core and
nothing else, one word smaller per map.

![HashNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), free at 20 (4 bytes). HashNode under the compact-header layout (8-byte header) is 16 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes). KeyedNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). KeyedNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). MapNode under the current layout (12-byte header) is 32 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), value at 24 (4 bytes), free at 28 (4 bytes). MapNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), value at 20 (4 bytes). SetNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). SetNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). IntKeyedNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). IntKeyedNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). IntObjectNode under the current layout (12-byte header) is 32 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), value at 24 (4 bytes), free at 28 (4 bytes). IntObjectNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), value at 20 (4 bytes).](figures/layout-chain-nodes.svg)

**Core.** A `HashNode` is 24 bytes: the header, `hash` and `next`. A `KeyedNode` adds the key
reference and a layer adds its payload. The padded counter cells exist only under contention, and are never more than
the number of processors rounded up to a power of two (chapter 18): a `CounterCell` is 152 bytes under the current
layout, because `value` sits in a `CounterCellValueHolder` with `CounterCellLeadingPadding` before it and padding after
it, the price of not sharing a cache line. `CounterProbe` costs one small array per thread that ever adds contended,
`CpuCount` one static int and `SizeControl` four bytes per map. A `ResizeTransfer` needs the next table, and copies of
the nodes that cannot be shared: on average about a sixth of a bucket's nodes, because the run at the end of a chain
that all goes to the same half is reused. A `ForwardingNode` is one instance per resize, not one per bucket, and a
`TableStack` is allocated only when a traversal runs concurrently with a resize. A `BinUpdate` is one short-lived object
per update.

![CounterCell under the current layout (12-byte header) is 152 bytes: header at 0 (12 bytes), hole at 12 (4 bytes), padding at 16 (64 bytes), value at 80 (8 bytes), padding at 88 (64 bytes). CounterCell under the compact-header layout (8-byte header) is 144 bytes: header at 0 (8 bytes), padding at 8 (64 bytes), value at 72 (8 bytes), padding at 80 (64 bytes).](figures/layout-counter-cell.svg)

**Bins.** A `MapNode` is 32 bytes, 24 under compact headers, and that is the
size of the JDK's node. A `TreeNode` adds four references and a boolean to a chain node, so a `MapTreeNode` is 48 bytes,
and each tree bucket also holds a `TreeBin` of 40 bytes with the lock fields; only a bucket that outgrew a chain pays
this. A `ReservationNode` is transient and is garbage as soon as the bucket is set. `ListBin` allocates a node per
inserted mapping and nothing for a replaced value.

**Layers.** The set saves the value: a `SetNode` is 24 bytes against the 32
of a `MapNode`, and the set needs no map object and no key-set view per set (design: [shared
core](../design/shared-core-by-inheritance.md)). `ObjectObjectConcurrentHashMap` caches one view of each kind, a small
object each, created on first use; `ViewlessConcurrentHashMap` caches none and builds one per call.

**Bulk.** One task object per split, each keeping its partial result and a list of the right-hand tasks it forked; a
reduce does no boxing. `BulkTask` keeps one traverser per task.

**Policies.** A table holds one reference to its `TablePolicy`, a single object that every table built with the same
policy shares, so the policy costs a table one reference and the shared object once. The initial table length trades the
memory of a table that holds few mappings against the number of doublings on the way to many: a table of two slots
allocates a fraction of a table of sixteen and doubles three times to reach sixteen. The growth load factor trades
memory for chain length: a lower factor keeps the table emptier and the chains shorter, at the price of more table for
the same number of elements. A table that is written to a stream carries its policy with it, written as one
`TablePolicy` object of seven values (`TablePolicySerialForm`), so that a table read back is built with the policy it
was written with and not with the default.

### Ordering

Chapter 15. The word is used in two senses in the blocks. In the core and the bins it is the memory ordering: an update
has a happens-before relation with any retrieval that reports the updated element, because the table and the node links
are published with release stores or compare-and-set and read with acquire or volatile reads (`ConcurrentHashTable`,
`TableAccess`, `HashNode`). In the bulk tasks it is the order of the visit: the order in which mappings are visited is
unspecified and differs between runs, so a reducer must be commutative and associative, and the order of keys in a tree
is the business of `KeyOrdering` and of nothing a caller sees.

### Iteration consistency

Chapters 11, 12 and 13. Traversals are weakly consistent: they reflect the table at some point at or after their
creation, never throw `ConcurrentModificationException` and visit each element at most once (`Traverser`,
`ConcurrentHashTable`, `BulkTask`). The price is that an iterator does not show a snapshot and is meant for one thread
at a time.

**Core and bins.** A traversal that holds a node sees the rest of its chain as of the moment each link is read
(`HashNode`), an unlinked node still points to its old successor so a traversal standing on it carries on (`ListBin`),
and a tree restructuring is invisible because iterators walk `next` and `first`, which the rebalancing never changes
(`TreeNode`, `TreeBin`, `RedBlackBalancing`). `TableStack` is what lets a traversal visit each mapping of a table that
is being resized once and skip none, and a traversal follows a `ForwardingNode` into the next table without revisiting
or skipping. `TableAccess` makes each bucket read once with acquire semantics.

**Layers.** The iterators of the map and of the set are one node ahead of the caller; a spliterator is reported as
`CONCURRENT` and its `estimateSize` is only the size when the root was created, halved at each split (`KeySpliterator`).
The collection helpers in `CollectionOps` iterate once without a snapshot, and the views' `clear`, `removeAll` and
`retainAll` are series of single removals, so a concurrent reader can see some removed and some not.

**Bulk.** Weakly consistent as the `Traverser` is, reflecting the map at some point at or after the operation started
(`BulkTask`).

### size()

Chapters 14 and 03. `size()` is an estimate under concurrency: the base counter plus the sum of the counter cells, read
without a snapshot, and it can be transiently negative when a removal is counted before its insertion (`CounterCells`,
`ConcurrentHashTable`). It cannot be exact while writers run, because the count is not written in the same step as a
node is linked. What to call instead depends on what is wanted: `mappingCount()` for a `long` on a map that may be
large, and for an exact count a moment at which no writer runs, because only then is the sum exact (chapter 14).

**Core.** A `BinUpdate` carries the `sizeDelta` to record after the lock is released, `ContendedAdd` adds the delta
exactly once or adds nothing in every pass, and the sum is what the map compares with the resize threshold.
`CounterProbe` only spreads threads over counter cells and does not change the count. A resize leaves the count
unchanged (`ResizeTransfer`), a `ReservationNode` is not counted, and `ListBin` reports the change as `sizeDelta` for
the caller to apply.

**Layers and bulk.** The views report the map's `size()`; `CollectionOps` never trusts it beyond sizing the first array;
a bulk operation derives its initial split depth from an estimate of the size (`BulkTask`).

### Resize behaviour

Chapters 04, 05, 06 and 18. A resize is cooperative and incremental: it never blocks readers, writers to buckets that
have not moved proceed, and writers to a moved bucket help finish the resize and retry (`ConcurrentHashTable`,
`ResizeTransfer`). A removal does not ask for a resize check, so with the default policy the table never shrinks; a
policy with shrink on clear returns it to its initial length at a `clear` (chapters 05 and 18). Where a bucket is
crowded in a small table, the table grows instead of treeifying, and only above the minimum capacity does a bucket
become a tree.

**Core and bins.** `ResizeTransfer` is the resize behaviour: doubling, in strides, with helpers. The first resizer
installs the stamp, each helper adds one and each thread that runs out of buckets subtracts one, and the last sweeps the
table once more and commits the new table and threshold (`SizeControl`). The `ForwardingNode` is the visible trace of a
resize and disappears when the old table is dropped, `NodeHash` is why it works (the table length is a power of two, so
doubling adds one more hash bit and a bucket splits on it), and `HashNode` makes it safe for readers: a transfer reuses
the tail of a chain whose bucket does not change and copies the rest, so the nodes a reader already holds stay valid. A
`TreeNode` is never relinked by a transfer, it is copied into new tree nodes and new tree bins, or plain lists when a
half is small enough (`TreeBin`, `MapTreeNode`). The one thing a resize cannot do is run beside a compute function of
the same thread: a `ReservationNode` found in the bucket makes it fail with "Recursive update". A `TableStack` keeps a
traversal's place across forwarding hops, and a `CounterCells` sum is what the map compares with the threshold.

**Layers and bulk.** Iteration continues across a resize without repeats or gaps; a spliterator splits the buckets of
the initial table (`KeySpliterator`), and the traversal of each task follows forwarding nodes as the `Traverser` does.

**Policies.** The resize meets the table policy in three places: the threshold at which it starts is the table length
times the growth load factor, the share of buckets a thread claims at a time is at least a fixed stride, and a split
tree bin becomes a chain when a half holds at most the untreeify threshold nodes (`TablePolicy`, `ResizeTransfer`). A
lower growth load factor starts a resize earlier and so makes resizes more frequent and each one cheaper to wait for
(chapter 18). The stride and the untreeify threshold are values of the algorithm, not settings.

## The trade-offs the layers add

The core's seven axes are inherited. A layer adds its own.

**The map.** It adds views and entry objects: the key set, the values and the entry set are small objects created on
first use and cached (in the viewless sibling, built at every call: one word less per map, paid with one short-lived
allocation per view call, and views that are not identical across calls), and an iterator over entries returns a small
snapshot entry per element, whose `setValue` writes through to the map as a plain `put` and can therefore re-create a
mapping that another thread removed. The compute family runs the caller's function under the bucket lock, so a slow
function stalls the bucket (`ViewlessConcurrentHashMap`). `containsValue` and the values view's `contains` are a full
traversal.

**The set.** It has no values, so a `SetNode` is smaller by the difference between the two sizes above, an `add` of an
element that is the first node of its bucket is reported without taking the lock, and there is no map object and no
key-set view. The price is that a set is a separate class to maintain (`ObjectConcurrentHashSet`).

**Bulk.** A task per range, run in the common pool: a call can use all the processors, and a program that starves the
pool slows it. The task classes are many because the operations multiply forms, views and result types (chapter 13), and
a collapse to six task classes plus `BulkTask` was tried and backed out: against the gate `j4work/extracted` of at most
1.05, 17 of 30 gated cells were over in the nine-round run, up to 1.232 (`forEachMapping`, parallelism threshold
`Long.MAX_VALUE`, one thread), so the 31 classes stay.

**The primitive maps and sets.** The generated maps (`int` and `long` keys by object, `int`, `long` and `double` values)
and the generated sets (`int` and `long` elements) have no boxing of the key, and none of a primitive value, and no
`java.util.Map` or `java.util.Set` interface, so there is no silent autobox; they do not treeify, so a chain can grow
under a hostile key set for `long` keys. Chapter [19](19-primitive-maps-and-sets.md) describes the layer, and the
results pages for [maps](../measurements/experiments/results-2026-11-primitive-maps.md) and
[sets](../measurements/experiments/results-2026-11-primitive-sets.md) compare it with the boxed JDK collections,
fastutil, Eclipse Collections and JCTools, with no ratio repeated here.

## What was traded for readability

The code is written to be read first, and the cost of that is measured, not assumed. The measured costs are on the
benchmark pages and are not repeated here: the one cost that the design accepted is described in the residual cost of
the [shared core](../design/shared-core-by-inheritance.md), which reads: a loop that overlaps many cache-missing lookups
is limited by how many iterations fit in the processor's out-of-order window, so a longer iteration costs time there.
The boundary between the core and a layer is one cast per layer (`KeyedNodes`, `MapNodes`), whose measured cost stayed
within the gates on every map and set cell (the one cell it moved, `reduceKeys`, is described in the [shared
core](../design/shared-core-by-inheritance.md)), and the parity of the readable map with the verbatim extraction is on
the [map results page](../measurements/experiments/results-2026-11-06-chm.md), with the loop-shape analysis on the
[loop-shape page](../measurements/experiments/results-2026-11-07-chm-loop-shapes.md). The memory cost, which is none for
the map and a saving for the set, is on the space scorecard pages for
[maps](../measurements/scorecard/space/maps/README.md) and [sets](../measurements/scorecard/space/sets/README.md).

## Fields

This chapter has no generated table, because what it holds is a reading of prose in the code. The table below is the
summary: for each axis, what is cheap, what is paid and where to read the mechanism.

| Axis | What is cheap | What is paid | Chapter |
|------|---------------|--------------|---------|
| Read path | a lookup: one volatile read, one acquire read, volatile reads of the links; no lock, no retry | a
longer path in a crowded bucket (a tree step costs about two list steps, says `TreeNode`) and one hop through a
forwarding node | 07, 11 |
| Write path | an insert into an empty bucket: one compare-and-set; writers to different buckets do not interact |
writers to one bucket serialise; a slow `equals` or compute function stalls them; a writer to a moved bucket helps the
resize | 08, 09, 10 |
| Memory | no object beyond the nodes and the table; the map costs no more than the JDK's; the set has no value | a
node per element; padded counter cells under contention; a tree bucket costs more than a chain | 02, 03 |
| Ordering | every update is visible to a retrieval that reports it, with no lock on the read side | nothing is
ordered between two keys, and a bulk visit order is unspecified | 15 |
| Iteration consistency | iterators never throw and never block; no snapshot is taken | an iterator is not a snapshot
and is for one thread; a bulk operation sees the map at some point | 11, 12, 13 |
| `size()` | an add is a compare-and-set with no shared hot spot | the count is an estimate, never a point in time |
14, 03 |
| Resize behaviour | a resize never blocks a reader and is shared among the threads that meet it | with the default
policy a table never shrinks (shrink on clear gives it back at a clear, and a refill then pays every doubling again); a
resize copies some nodes; a compute in the bucket of a resize fails | 04, 05, 06, 18 |

## Invariants

1. A class of the core, the bins or a layer that has a Trade-offs block states its costs on these axes, leaving out
   or marking "n/a" an axis that does not apply, and this chapter names every such class of the core and the bins; a
   class with no state may say so in one sentence (`KeyedNodes`, `SetNodes`).
2. A class that changes its answer on an axis changes its Javadoc: no axis is traded silently. The test of this chapter
   reads the labels from the sources and fails when the chapter's axes are not exactly the labels found there.
3. A reader never blocks: no operation of the read path takes a lock (`nodeAt`, `Traverser.advance`, `TreeBin.find`).
4. A writer blocks only on the monitor of its own bucket, on the root write lock of a tree bin in that bucket, or on a
   resize it helps.
5. Every class of `chm` and `chm.internal.*` that has a block is named in this chapter; the bulk tasks are covered by
   `BulkTask`.

## Figures

Two generated figures are reused: the byte layout of the chain nodes (chapter 02) above, under the Memory axis, and the
layout of a counter cell (chapter 03). The one hand-drawn figure is the path an operation takes, and which price it
pays:

![Flowchart, top to bottom. Nodes: op: an operation on one bucket; read: a lookup, a contains or an iterator step? (a question); lockfree: lock-free: an acquire read of the slot, volatile reads of next and value; empty: an insert into an empty slot? (a question); cas: one compare-and-set into the slot; lock: the monitor of the first node of the bucket; tree: is the bucket a tree? (a question); chain: the bucket monitor only; root: the bucket monitor, and the root write lock of the tree bin while it rebalances. Edges: op to read; read to lockfree (yes); read to empty (no); empty to cas (yes); empty to lock (no); lock to tree; tree to chain (no); tree to root (yes).](figures/16-locking-by-operation.svg)

## Life

This chapter has no lifecycle. It is a reference: the trade-offs are properties of the classes, not of the life of a
map.

## Where the reference does it differently

The reference, the JDK's `ConcurrentHashMap`, states its trade-offs in one design essay at the top of a single class,
which the repository keeps in the reference module. The Trade-offs block as a convention is ours: the same seven
headings in every class, so that parts can be compared under identical headings, which rule 17 of the [readability
rules](../contributing/readability-rules.md) states.

## What this means for the code

- A new axis in any Javadoc block, or a block in a new class of the core or the bins, fails a test of the manual
  generator until the chapter covers it: the axes must equal the labels, and the class must be named.
- A change that makes a class answer differently on an axis, for example a lock on the read path, is a change to the
  block of that class, to this chapter and to the chapter it links, in one commit.
- Do not add a numeric trade-off to a block that this chapter then copies: link the benchmark page that holds it.

## Check yourself

1. Which operation can block a reader? Which can block a writer, and on what?
2. What does a slow `equals` cost, and to whom?
3. Why is `size()` an estimate, and what do you call instead?
4. What memory does a tree bin cost over a chain?
5. What does a resize cost a reader?
6. Which guarantee has an iterator, and which has it not?
7. What does the set save per element over the map?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [15 Memory model](15-memory-model.md). Next: [18 Tuning](18-tuning.md).
