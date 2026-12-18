# 01 Table and bins

Up: [How it works](README.md). Previous: [00 Legend](00-legend.md). Next: [02 Node family](02-node-family.md).

The table is the array of buckets that holds every element of a `ViewlessConcurrentHashMap` or
`ObjectConcurrentHashSet`. It is allocated on the first insertion, its length is always a power of two, and a key goes
to the slot given by its spread hash and the length. What hangs from a slot is a bin, and a bin has one of four shapes:
empty, a chain of nodes, a tree bin, or a control node that says the bucket is moving or being computed. A reader finds
an element with one volatile read of the table, one acquire read of a slot and a walk of the bin, and never takes a
lock. A writer locks the first node of the bin it changes, or fills an empty slot with a compare-and-set.

## What it is

The table belongs to the shared core, `ConcurrentHashTable`. The map and the set are layers on top of it: they decide
what a node carries, the core decides where the node goes and how the bin is protected.

**The reader path.** A reader finds an element by reading the field `table` first. It is volatile, and the reader reads it
exactly once and keeps the array in a local variable. It then computes the slot of the key and reads that slot with
acquire ordering through `TableAccess.nodeAt`, and walks the bin that it finds there: `next` and `value` of the nodes
are volatile, and `hash` is final. It takes no lock. The code is `ViewlessConcurrentHashMap.get` (chapter 07).

![Flowchart, left to right. Nodes: layer: ObjectObjectConcurrentHashMap and ObjectConcurrentHashSet (layers); core: ConcurrentHashTable (core); table: table: HashNode() (volatile field); empty: empty slot: null; list: list bin: chain of nodes; tree: tree bin: TreeBin; control: control node: forwarding or reservation. Edges: layer to core; core to table; table to empty; table to list; table to tree; table to control.](figures/01-table-overview.svg)

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `table` | `HashNode[]` | volatile | the core only: `initTable`, the end of a resize (`commitTransfer`), `publishDetachedTable` | on first insertion, when a resize ends, after a deserialization |
| a slot, `table[i]` | `HashNode` | element of an array, accessed through `TableAccess` | `compareAndSetNodeAt` (empty slot), `setNodeAt` (under the bin lock) | every insertion into an empty slot, every change of the first node of a bin |
| `hash` of a node | `int` | final | the node constructor | once |
| `next` of a node | `ElementNode` | volatile | the thread that holds the bin lock | when a node is appended or unlinked |

The constants that shape the table, quoted from the code:

| Constant | Where | Value |
|----------|-------|------:|
| `MAXIMUM_CAPACITY` | `ConcurrentHashTable` | 1,073,741,824 |
| `DEFAULT_GROWTH_LOAD_FACTOR` | `TablePolicy` | 0.75 |
| `DEFAULT_TREEIFY_THRESHOLD` | `TablePolicy` | 8 |
| `DEFAULT_UNTREEIFY_THRESHOLD` | `TablePolicy` | 6 |
| `DEFAULT_MIN_TREEIFY_CAPACITY` | `TablePolicy` | 64 |
| `HASH_BITS` | `NodeHash` | 2,147,483,647 |
| `FORWARDING_HASH` | `NodeHash` | -1 |
| `TREE_BIN_HASH` | `NodeHash` | -2 |
| `RESERVATION_HASH` | `NodeHash` | -3 |

## The slot of a key

A key's `hashCode()` is spread and masked to the table length. `NodeHash.spreadHash` XORs the high half of the code into
the low half and clears the sign bit, so the result is in the range 0 to `HASH_BITS`. `NodeHash.tableIndex` then keeps
the low bits: `(length - 1) & hash`, which works because the length is a power of two. Both are a few instructions that
the JIT inlines. The sign bit is cleared because a negative hash is reserved for control nodes.

The spreading is not a variation point of the `TablePolicy`: every layer computes the stored hash as
`NodeHash.spreadHash(hashCode)`, and a lookup reads nothing from the policy. A policy field for it cost the read path of
a dependent miss, which is measured in [the results of the table
policy](../measurements/experiments/results-2026-11-table-policy.md); a spreading that keeps the hash code is a point
for a trade-off subclass, see [variation points](../design/variation-points.md).

For an `Integer` key below 65,536 the spread hash equals the key, so the slot is the key modulo the table length. The
figures below use such keys, so a reader can check them by hand: in a table of 16 slots the keys 5, 21 and 37 all land
in slot 5.

## The four shapes of a bin

What `table[i]` holds decides what a bin is, and the first node's `hash` tells the shapes apart without a type test.

![Flowchart, top to bottom. Nodes: start: read table (volatile), then slot i (acquire); isnull: slot is null? (a question); empty: empty bin: nothing hashed here; hash: hash of the first node (a question); list: list bin: a chain linked by next; tree: tree bin: root, first, red-black tree; forwarding: forwarding node: bucket moved to the next table; reservation: reservation node: a compute is running here. Edges: start to isnull; isnull to empty (yes); isnull to hash (no); hash to list (0 or more); hash to tree (-2); hash to forwarding (-1); hash to reservation (-3).](figures/01-bin-kinds-by-hash.svg)

- **Empty.** The slot holds nothing. A reader reports "absent". A writer installs the first node with one
  compare-and-set, `TableAccess.compareAndSetNodeAt(table, index, null, node)`; if it loses, another thread filled the
  slot and the writer starts again.
- **List bin.** The first node has a non-negative hash. The nodes are linked through `next`. This is the common case.
- **Tree bin.** A chain that grew past `treeifyThreshold` is replaced by one `TreeBin`, whose hash is `TREE_BIN_HASH`.
  It holds `root` and `first`; the tree nodes stay linked through `next` as well, so a reader that cannot use the tree
  can still walk the list. Iterators do exactly that: they walk `first` and `next`, so they never see the tree being
  rebalanced. The tree itself is the subject of chapter 06.
- **Control node in the slot.** A `ForwardingNode` (hash `FORWARDING_HASH`) says the bucket has moved to the next table
  during a resize. A `ReservationNode` (hash `RESERVATION_HASH`) is a placeholder that a `computeIfAbsent` or `compute`
  puts in an empty slot while it runs the caller's function. Neither holds a key.

## Invariants

1. The length of a non-null `table` is a power of two, at most `MAXIMUM_CAPACITY`. `ConcurrentHashTable.tableSizeFor`
   rounds every requested capacity up to one, and `ResizeTransfer` doubles the length.
2. `table` is null until the first insertion. `ConcurrentHashTable.initTable` allocates it, and exactly one racing
   thread wins the compare-and-set on `sizeControl` that gives it the right to.
3. A slot is read with acquire ordering and written with a compare-and-set or a release store, only through
   `TableAccess.nodeAt`, `compareAndSetNodeAt` and `setNodeAt`. A node seen through a slot is therefore seen fully
   constructed.
4. A hash is non-negative for an element node and negative for a control node. `NodeHash.spreadHash` clears the sign bit
   and the control nodes' constructors pass the negative constants.
5. A bin is changed only while the monitor of its first node is held, and the holder re-checks that the first node is
   still the slot's content, because between reading the first node and locking it another thread may have removed or
   replaced it or moved the bucket, and a lock on a node that is no longer first protects nothing.
   `ViewlessConcurrentHashMap.putInBin` and `ConcurrentHashTable.clearBin` do this with
   `first.isSameNodeAs(nodeAt(currentTable, index))`.
6. A chain only ever has nodes appended; a reader that started walking never misses a node that was there when it
   started. `ListBin.unlink` removes a node from a chain, and a removed node keeps its own `next`, so a reader standing
   on it can carry on.
7. A bin becomes a tree only when the table has at least `minTreeifyCapacity` slots. `ConcurrentHashTable.treeifyBin`
   doubles a smaller table instead.

## Figures

![A table of 16 slots holding 9 mappings. Slot 0 holds one node: key 0 (hash 0, value v0). Slot 2 holds one node: key 2 (hash 2, value v2). Slot 5 holds a chain of 3 nodes in next order: key 5 (hash 5, value v5), then key 21 (hash 21, value v21), then key 37 (hash 37, value v37). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 9 holds one node: key 9 (hash 9, value v9). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Empty slots: 1, 3 to 4, 6, 8, 10 to 11, 13, 15.](figures/table-sparse.svg)

The sparse table. Sixteen slots, nine mappings. Six slots hold one node, slot 5 holds a chain of three in `next` order,
and nine slots are drawn dashed because nothing hashed there. Look at slot 5: the keys 5, 21 and 37 differ, but `(16 -
1) & key` is 5 for all three, and the nodes are in the order they were inserted.

![A table of 64 slots holding 8 mappings. Slot 0 holds a chain of 8 nodes in next order: key 0 (hash 0, value v0), then key 64 (hash 64, value v64), then key 128 (hash 128, value v128), then key 192 (hash 192, value v192), then key 256 (hash 256, value v256), then key 320 (hash 320, value v320), then key 384 (hash 384, value v384), then key 448 (hash 448, value v448). Empty slots: 1 to 63.](figures/table-collision-chain.svg)

Eight keys that are multiples of 64 in a table of 64 slots. Every one of them lands in slot 0, which is still a chain,
because eight is not yet enough to treeify. The other 63 slots are empty and drawn as one bar.

![A table of 64 slots holding 9 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Empty slots: 1 to 63.](figures/table-tree-bin.svg)

The same table with a ninth colliding key: the ninth is the one that turns the chain into a tree. Slot 0 now holds a
tree-bin head. Look at the two arrows leaving it: `root` points into the red-black tree, and `first` points to the list
form, where the same nine nodes are still linked by `next` in insertion order. The tree is ordered by hash, so with
these keys the in-order walk and the list agree.

Step through this in the [interactive player](interactive/index.html).

## Life

A table is allocated once, replaced by a table twice as long when the count passes the threshold of chapter 04, and
never shrinks with the default policy (a policy with shrink on clear replaces it by a table of its initial length at a
`clear`, chapter [05](05-lazy-allocation-and-resize.md)). Slots change as keys are added and removed. A bin changes
shape: an empty slot gets a node, a chain grows, a chain becomes a tree and a tree can become a chain again, and while a
resize runs the slot of a bucket that has moved holds a forwarding node. The allocation and the resize are chapter
[05](05-lazy-allocation-and-resize.md), the tree conversions chapter [06](06-treeify-and-untreeify.md).

## What this means for the code

- Read `table` into a local exactly once per attempt, as `ViewlessConcurrentHashMap.get` does, and work on the
  local; the field can be replaced by a resize at any moment.
- Test the shape of a bin by the hash of its first node, and treat a negative hash as "not an element".
- Never write a slot except through `TableAccess`, and never change a bin without the monitor of its first node and the
  re-check that it is still first.
- A figure here that stops matching the code is a failing test, not a stale picture: the figures are regenerated by
  the manual generator and compared byte for byte.

## Check yourself

1. Can `table` be null, what must be true of its length when it is not, and who may write the field?
2. In a table of 16 slots, which slot do the keys 5, 21 and 37 go to, and how is that slot computed from the hash?
3. A reader has the table and reads slot `i`. Which shapes of bin can it find, and how does it tell them apart?
4. How does a writer put the first node into an empty slot without taking a lock?
5. A writer has locked the first node of a bin. Why must it check again that this node is still the first one?
6. After how many colliding keys does a chain become a tree in the figures, and what happens instead when the table has
   fewer than `minTreeifyCapacity` slots?
7. In a tree bin, which two fields of the head lead to the nodes, and can an iterator still walk the nodes by `next`?

Up: [How it works](README.md). Previous: [00 Legend](00-legend.md). Next: [02 Node family](02-node-family.md).
