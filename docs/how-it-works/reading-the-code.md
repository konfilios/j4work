# Reading the code of the hash map

Up: [how it works](README.md).

This page gives the order in which to open the classes of `j4work-collections` in order to understand the map, one
line for each step. It is for a reader who is about to read the source; the chapters of [the manual](README.md) explain
each part in prose and figures, and the page links the chapter that goes with a step. In the list, `table` stands for
the unexported package `chm.internal.table` that holds the shared core, `bin` for `chm.internal.bin`, `map` for
`chm.generic.map` and `set` for `chm.generic.set`; the packages are explained on
[package layout](../design/package-layout.md).

## From a node to the whole table

1. `NodeHash` [bin] says what the hash of a node means (a negative hash marks a control node) and how a hash becomes a
   bucket index. See [table and bins](01-table-and-bins.md).
2. `HashNode`, `ElementNode` and `KeyedNode` [table] and `MapNode` [map] are one element and one mapping. An element has a
   final hash and key and a volatile next link; a control node is a `HashNode` with no key, an `ElementNode` is the
   non-control part of the family, and a mapping adds a volatile value. See [the node family](02-node-family.md).
3. `TableAccess` [bin] holds the three ways the table array is touched: an acquire read, a release write and a
   compare-and-set.
4. `ObjectObjectConcurrentHashMap` [map] on `ConcurrentHashTable` [table] shows `get`, which takes no lock, and `put`,
   which sets an empty bucket with a compare-and-set and otherwise locks the first node of the bucket and checks it
   again. See [get](07-get.md) and [put](08-put.md).
5. `MapListBin` [map] is what an update of a plain chain does under the bucket lock, and `BinUpdate` [table] is how it
   reports back.
6. `ForwardingNode` and `ReservationNode` [bin] are the two markers a bucket can hold instead of a chain. See
   [compute and reservation](09-compute-and-reservation.md).

## Size, resize and trees

7. `SizeControl` [table] is the one volatile int that serves as initialization lock, resize generation and threshold.
   See [size control](04-size-control.md).
8. `ResizeTransfer` [table] shows how threads share the doubling of the table, bucket by bucket. See
   [lazy allocation and resize](05-lazy-allocation-and-resize.md).
9. `CounterCells`, `ContendedAdd`, `CounterCell` and `CounterProbe` [table] make up the striped element count and answer
   what `size()` is. See [counter cells](03-counter-cells.md).
10. `KeyOrdering`, `TreeBin` and `RedBlackBalancing` [bin], `TreeNode` [table], and `MapTreeNode` and `MapTreeBinOps`
    [map] cover the buckets that became trees and their read-write lock. See
    [treeify and untreeify](06-treeify-and-untreeify.md).

## Traversal, views and bulk operations

11. `Traverser` and `TableStack` [table] give the weakly consistent traversal across a resize. `KeyIterator`,
    `ValueIterator`, `EntryIterator`, the spliterators and `MapEntry` [map] are thin wrappers over it. See
    [traverser and weak consistency](11-traverser-and-weak-consistency.md).
12. `CollectionView` and the key, values and entry set views [map] present the map as collections. See
    [views and spliterators](12-views-and-spliterators.md).
13. `BulkTask` and its 31 task classes [map] are the parallel `forEach`, `search` and `reduce` families. See
    [bulk operations](13-bulk-operations.md).

## The set

14. `ObjectConcurrentHashSet` [set] with `SetNode`, `SetTreeNode`, `SetListBin`, `SetTreeBinOps` and `SetIterator` [set]
    is the same core with nothing in a node but the element. `CollectionOps`, in `j4work-collections` under
    `chm.internal.collection`, holds the collection methods that the set and the views of the map share.
