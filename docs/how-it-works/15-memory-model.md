# 15 Memory model

Up: [How it works](README.md). Previous: [14 Counting](14-counting.md). Next: [16 Trade-offs](16-trade-offs.md).

This chapter is a reference. It lists every place in the core and in the map and set layers where one thread's writes
are made visible to another thread's reads, says which field or lock carries each one, and says what a reader can
conclude from it. There are nine families of such places. Every one of them is a volatile field, a compare-and-set, a
release store paired with an acquire read, or a monitor, and no other mechanism is used: a field that is neither final
nor volatile is read by two threads only where one of these protects it. The chapter also says what is NOT guaranteed,
because those limits are what a user of the map has to know. The reference table of volatile fields is generated, so a
new one cannot be added to the code without appearing here.

## What it is

The map has no global lock and no snapshot. A reader finds an element by following references, and every reference it
follows was published by a writer with an edge that makes the thing it points to visible. The rest of the chapter is the
list of those edges.

**The reader path.** A reader reads the volatile field `table` once, into a local. It then reads the slot of its bucket
with acquire ordering through `nodeAt`, which is `VarHandle.getAcquire` on the array element. From the node it reads
`next` and `value`, which are volatile, and `key` and `hash`, which are final. Why is an acquire read of the slot enough
to see the node's `key`? The writer built the node, with its `key`, `hash`, `value` and `next`, before it published the
node into the slot by a compare-and-set or by `setNodeAt`, a release store. A release store and the acquire read that
sees it form a happens-before edge, so everything the writer did before the store, including filling in the node, is
visible to the reader that sees the node in the slot. The reader needs no lock and no volatile read of the slot.

![Flowchart, left to right. Nodes: build: writer: constructs the node, key, hash, value, next; publish: writer: CAS or setNodeAt, a release store, into table(i); read: reader: nodeAt, an acquire read of table(i); tablewrite: writer: volatile write of table, after the slots of the new table are filled; tableread: reader: volatile read of table, once; follow: reader: next and value, volatile reads; key and hash are final. Edges: build to publish; publish to read (release, then acquire) (release/acquire edge); tablewrite to tableread; tableread to read; read to follow.](figures/15-publication-edges.svg)

The diagram is where a reader's view comes from: the dashed edge is the release and acquire pair of the slot, the two
volatile steps are the publication of a whole table, and everything the reader does after the acquire read is volatile
reads of fields of nodes that were fully built before the edge.

### The nine edge families

| # | Family | Field or monitor | Kind | Writer site | Reader site | What a reader may conclude | Chapter |
|--:|--------|------------------|------|-------------|-------------|----------------------------|---------|
| a1 | slot publication | `table[i]`, through `TableAccess` | CAS | `compareAndSetNodeAt`: the first node into an empty slot (`putVal`, `merge`, the reservation), and the forwarding node into an empty slot of the old table (`ResizeTransfer.step`) | `nodeAt` | the node, or the reservation, or the forwarding node, is fully built | 08, 09, 05 |
| a2 | slot publication | `table[i]`, through `TableAccess` | release store | `setNodeAt`, under the bucket lock: removal of the head, `clearBin`, `treeifyBin`, the `finally` of a reservation, and `ResizeTransfer.publishSplitBin` | `nodeAt` | the node in the slot, or the empty slot, is the state after the writer's work on that bucket | 10, 06, 09, 05 |
| a3 | slot publication | `ForwardingNode.nextTable`, final | final field, published by a1 or a2 | the constructor of `ForwardingNode` | `ForwardingNode.find`, `Traverser.advance`, `helpTransfer` | the next table array the forwarding node points to; its slots are read with `nodeAt` again | 05, 07, 11 |
| b1 | node links | `HashNode.next` | volatile write | append in a bin, unlinking, `copyWithNext` in a split | `get`, `find`, `Traverser.advance`, the bin walks | the next node, fully built, or the chain without a removed node | 07, 08, 10 |
| b2 | node links | `MapNode.value`, `MapTreeNode.value` | volatile write | `put` of an existing key, `replace`, the compute family, always under the bucket lock | `get`, `Traverser`, an entry iterator reading it in `next()` | the latest value written before the read | 07, 08, 09, 11 |
| c1 | table publication | `ConcurrentHashTable.table` | volatile write | `allocateInitialTable`, once; `commitTransfer`, once per resize | every operation, once per attempt | the whole table, including slots written before the write | 05, 01 |
| c2 | resize hand-over | `ConcurrentHashTable.nextTable` | volatile write | `ResizeTransfer.start` (the new array), `commitTransfer` (null) | `startOrJoinResize`, `joinTransferOf` | the array a resize is moving to, so that a thread can join it | 05 |
| c3 | resize hand-over | `ConcurrentHashTable.transferIndex` | volatile write, then CAS | `ResizeTransfer.start` (the old length), `claimStride` (CAS, counting down) | `claimStride`, `startOrJoinResize`, `joinTransferOf` | the strides not yet claimed; a won CAS gives the stride to one thread only | 05 |
| d1 | tree bin | `TreeBin.first` | volatile write | `putTreeVal`, the removal of a tree node, the constructor | `TreeBin.find`, `Traverser.firstNodeOfBin`, `clearBin` | the head of the list form, which is always consistent | 06, 07, 08, 11 |
| d2 | tree bin | `TreeBin.lockState` | CAS, `getAndAdd`, volatile store | `lockRoot`, `contendedLock`, `unlockRoot` (writer); `find` and `searchTreeAsReader` (reader count) | the same methods | a reader that registered after the writer's unlock sees the tree as the writer left it; a writer holds the lock only with no reader inside | 07, 08 |
| d3 | tree bin | `TreeBin.waiter` | volatile write, CAS, with `park` and `unpark` | `tryAcquireRootLock` | `wakeWaitingWriter` | which thread the last reader must wake | 07, 08 |
| e | size control | `ConcurrentHashTable.sizeControl` | CAS, volatile write | `initTable`, `startOrJoinResize`, `presizeStep`, `joinTransferOf`, `finishOrLeave` (CAS); `allocateInitialTable`, `commitTransfer` (write) | `initTable`, `resizeIfNeeded`, `helpTransfer` | the state of chapter 04: a thread that reads the steady value after a resize or an allocation sees the table written before it | 04, 05 |
| f1 | counting | `ConcurrentHashTable.baseCount` | CAS, volatile write | `CounterCells.compareAndSetBase`; `publishDetachedTable` | `CounterCells.sum`, `CounterCells.add` | part of the count; no statement about any mapping | 03, 14 |
| f2 | counting | `CounterCellValueHolder.value`, a counter cell's value | CAS | `CounterCell.compareAndSetValue` | `sum`, `addToCell` | part of the count; no statement about any mapping | 03, 14 |
| f3 | counting | `ConcurrentHashTable.counterCells` | volatile write | `createCells`, `expandCells`, under the lock | `add`, `sum` | the counter cell array; the store of a counter cell into a slot is a plain array store, so a reader may see the slot empty | 03 |
| f4 | counting | `ConcurrentHashTable.counterCellsLock` | CAS, volatile write | `tryLockCells` (0 to 1), `unlockCells` (back to 0) | `isCellsLockFree`, `tryLockCells` | the lock is free or held; it orders the writers that change the counter cell array | 03 |
| g | reservation | the monitor of the `ReservationNode` | monitor, with a1 and a2 | `reserveBinThenCompute`, around the CAS of the reservation and the release store of the result | any writer that finds the reservation first in the slot | the writer blocks until the result is in the slot, and then fails its re-check and retries | 09 |
| h | views and iterators | none of their own | none | none | none | nothing beyond the edges above; see below | 11, 12, 13 |
| i | bin locks | the monitor of the first node of a bucket | monitor | `putInBin`, `replaceInBin`, the compute and merge bins, `clearBin`, `transferBin`, `treeifyBin` | no reader takes it | writers of one bucket are ordered; after it is taken, `isSameNodeAs` shows whether the head is still the one that was read | 08, 09, 10, 06 |

Every writer of a bucket that holds a monitor holds that of the node that was first in the slot when it read it, and
checks after taking it that the node is still first, with `isSameNodeAs` (chapter 08). That re-check is what makes the
monitor sufficient: a bucket whose head was replaced, removed or forwarded while the writer waited is not the bucket the
writer locked, and the writer starts again from the table.

### One paragraph for each family

**(a) Slot publication.** A slot of `table` is the one place where a reader meets a node it has not seen before. A node
is created complete and then put into the slot by `compareAndSetNodeAt` when the slot is empty and the writer holds no
lock (row a1), or by `setNodeAt` when the writer holds the bucket lock (row a2). Both have release semantics, and the
reader's `nodeAt` has acquire semantics, so a reader that sees the node sees it complete. A forwarding node is published
the same way, and it carries a final field, `ForwardingNode.nextTable`, so a reader that reaches the forwarding node
also sees the array it points to (row a3). A reader does not get the next table from the volatile field `nextTable` of
the map: that field is for the threads that help the resize.

**(b) Node links.** `HashNode.next` and the `value` of a map node are volatile. A writer that appends a node links a
fully built node with a volatile store of `next`, and a writer that unlinks a node stores the `next` of the node before
it; a reader that follows `next` therefore sees either the old or the new chain, each complete. A removed node keeps its
`next` (chapter 10), so a reader standing on it carries on. The `value` is a volatile read at the moment the reader
looks at it, and a later read can see a newer one.

**(c) Table publication and the resize hand-over.** A table array is allocated and filled, and only then written to
`table` (rows c1): `allocateInitialTable` for the first one, `commitTransfer` for the one a resize built. Because the
write of `table` is volatile, a reader that reads the new `table` sees every slot written to that array before. During a
resize the new array is already published in `nextTable` and in the forwarding nodes, so that other threads can join
(row c2); `transferIndex` hands out the strides of the old table to the joining threads, and its compare-and-set gives
each stride to exactly one of them (row c3). The initializing compare-and-set on `sizeControl` is the allocation lock of
family (e).

**(d) The tree bin.** A tree bin has three fields that carry edges. `first` is volatile and heads the list form of the
bin, which a reader can always walk (row d1). `lockState` is the word of the reader-writer lock of the tree (row d2): a
reader registers by a compare-and-set that adds `READER`, searches the tree, and deregisters by `getAndAdd`; a writer
takes `WRITER` by compare-and-set only when no reader is inside, and releases it by a volatile store. The tree itself,
`TreeBin.root` and the plain fields of its `TreeNode`s, is read by a thread only between that registration and that
release, and written only under the bin monitor and the write state, so a reader that registered after the writer's
store of the unlocked state sees the tree as the writer left it. While a writer holds or awaits the lock,
`TreeBinLockState.excludesReaders` is true and a reader scans the list form through `first` and `next` instead. The
`waiter` field (row d3) says which thread the last reader must unpark.

**(e) Size control.** `sizeControl` is changed by compare-and-set to take the allocation lock (-1), to become the first
resizer, and to join and leave a resize, and by a volatile write at the end of an allocation and of a resize (chapter
04). A thread that reads the steady value, a threshold, after an allocation or a resize sees the table that was written
before that value: the write of `table` precedes the write of `sizeControl` in both `allocateInitialTable` and
`commitTransfer`.

**(f) Counting.** `baseCount`, the value of each counter cell, the counter cell array and the lock of the counter cell
array are volatile, and they are changed by compare-and-set or under the lock (chapter 03). These edges order the
counter with itself. They carry NO visibility guarantee for the mappings: the count is not written in the same step as a
node is linked, and no read of the count orders anything after it with respect to a node. `size()` is an estimate for
this reason (chapter 14). The one racy publication is the store of a new counter cell into a slot of the array, which is
a plain array store under `counterCellsLock`: a thread that reads the array and sees the slot empty simply takes the
slow path, and a sum that misses the new counter cell is a stale estimate.

**(g) Reservation.** A compute into an empty slot creates a `ReservationNode`, locks its monitor, and only then installs
it with a compare-and-set, so any writer that reaches the slot blocks on that monitor. The `finally` block replaces the
reservation by the real node, or by null, with `setNodeAt`. A reader never sees a reservation as a mapping: its `find`
returns null, and the traverser skips it.

**(h) Views and iterators.** They have no edges of their own: an iterator reads exactly as `get` does, with the edges of
families (a), (b) and (d1) and no others. The fields of a `Traverser` (`table`, `nextNode`, `index`, `baseIndex`,
`baseLimit`, `savedStates`) and of a bulk task (`walker`, `batch`) are plain, because they belong to one thread. A
spliterator that is split, and a bulk task that is forked, is handed to another thread by the stream framework or by
`CountedCompleter.fork`, and that hand-over supplies the edge; the map does not. For a reduce, the completion of the
tasks of `CountedCompleter` is the edge that makes a child's result visible to the task that merges it (chapter 13).

**(i) Bin locks.** A writer changes a bucket while holding the monitor of its first node. The monitor orders the writers
of that one bucket, so two writers never rewire a chain at the same time, and it is held across the whole change,
including the call of a user function in the compute family. Readers do not take it. A write inside the monitor is made
visible to readers by the edges of families (a) and (b), not by the monitor: the monitor is only for writers.

## What is not guaranteed

- A value read by `get` can be stale by the time it is used. The read is of the latest write visible to that read, and
  there is no lock that keeps it so.
- `size()` is not a point in time. It reads the base and the counter cells one after another while writers continue, and it has
  no ordering with the mappings it counts (family f).
- An iterator may show a key but not a value written after it read the node, and a value read from it is the value at
  the moment `next()` was called, not at the moment the node was found.
- A `ReservationNode` is never visible to a reader as a mapping. A lookup of the key whose function is running sees
  nothing until the function returns.
- A `ForwardingNode` is never a mapping either: a reader that meets it goes to the next table (the dispatch of chapter
  07), and reads the same bucket there.
- Nothing orders two reads of different keys: a map offers no snapshot, and no read of one bucket tells a reader
  anything about another.

## Fields

The volatile fields of the core and of the map and set layers, generated from the classes:

| Class | Field | Type |
|-------|-------|------|
| `ConcurrentHashTable` | `baseCount` | `long` |
| `ConcurrentHashTable` | `counterCells` | `CounterCell[]` |
| `ConcurrentHashTable` | `counterCellsLock` | `int` |
| `ConcurrentHashTable` | `nextTable` | `HashNode[]` |
| `ConcurrentHashTable` | `sizeControl` | `int` |
| `ConcurrentHashTable` | `table` | `HashNode[]` |
| `ConcurrentHashTable` | `transferIndex` | `int` |
| `CounterCellValueHolder` | `value` | `long` |
| `HashNode` | `next` | `ElementNode` |
| `MapNode` | `value` | `Object` |
| `MapTreeNode` | `value` | `Object` |
| `TreeBin` | `first` | `TreeNode` |
| `TreeBin` | `lockState` | `int` |
| `TreeBin` | `waiter` | `Thread` |

The generator covers the packages `chm`, `chm.generic.map`, `chm.generic.set` and the packages below `chm.internal`, and
every class registered in `ChmClasses` in them. The int-keyed layer and the primitive layer are separate layers, outside
this chapter, so they are left out of the table, and a test of the manual generator leaves them out too. What each field
is for, who writes it and who reads it:

| Field | Writers | Readers | Edge family |
|-------|---------|---------|-------------|
| `ConcurrentHashTable.table` | `allocateInitialTable`, `commitTransfer` | every operation, once per attempt; `tableToWalk` | c1 |
| `ConcurrentHashTable.nextTable` | `ResizeTransfer.start`, `commitTransfer` | `startOrJoinResize`, `joinTransferOf` | c2 |
| `ConcurrentHashTable.sizeControl` | the allocation, the resize protocol, `commitTransfer` | `initTable`, `resizeIfNeeded`, `helpTransfer` | e |
| `ConcurrentHashTable.transferIndex` | `ResizeTransfer.start`, `claimStride` | `claimStride`, `startOrJoinResize`, `joinTransferOf` | c3 |
| `ConcurrentHashTable.baseCount` | `compareAndSetBase`, `publishDetachedTable` | `CounterCells.add`, `CounterCells.sum` | f1 |
| `ConcurrentHashTable.counterCellsLock` | `tryLockCells`, `unlockCells` | `isCellsLockFree` | f4 |
| `ConcurrentHashTable.counterCells` | `createCells`, `expandCells` | `CounterCells.add`, `CounterCells.sum` | f3 |
| `CounterCellValueHolder.value` | `CounterCell.compareAndSetValue` | `CounterCells.sum`, `CounterCells.addToCell` | f2 |
| `HashNode.next` | the bin code of the layers, `ListBin.unlink`, the split | `get`, `find`, `Traverser.advance` | b1 |
| `MapNode.value`, `MapTreeNode.value` | the put, replace and compute code of the map layer | `get`, `Traverser`, iterators | b2 |
| `TreeBin.first` | `putTreeVal`, the removal of a tree node, the constructor | `TreeBin.find`, `Traverser.firstNodeOfBin`, `clearBin` | d1 |
| `TreeBin.lockState` | `lockRoot`, `unlockRoot`, `find`, `searchTreeAsReader` | the same | d2 |
| `TreeBin.waiter` | `tryAcquireRootLock` | `wakeWaitingWriter`, `tryAcquireRootLock` | d3 |

The classes that own a `VarHandle` are the ones whose compare-and-set, acquire and release calls the families above are
made of: `TableAccess` (the array element handle: `getAcquire` in `nodeAt`, `compareAndSet` in `compareAndSetNodeAt`,
`setRelease` in `setNodeAt`), `ConcurrentHashTable` (compare-and-set of `sizeControl` and `transferIndex`),
`CounterCells` (`baseCount` and `counterCellsLock`), `CounterCell` (the counter cell value) and `TreeBin` (`lockState`
and `waiter`). A call of `getAcquire`, `setRelease`, `compareAndSet`, `getAndAdd` or `weakCompareAndSet` in any other
class would be a site missing from the table of families; the test lists these five owners and fails if the chapter does
not name each.

The fields that are final and are read by many threads without any edge of their own are `HashNode.hash`,
`KeyedNode.key` and `ForwardingNode.nextTable`: the Java memory model gives a final field the value its constructor
wrote to any thread that sees the object, as long as the constructor did not let the object escape.

## Invariants

1. Every write of a slot of `table[i]` is a compare-and-set or a release store (`compareAndSetNodeAt`, `setNodeAt`), and
   every read of a slot by a reader is an acquire read (`nodeAt`).
2. A node is built completely before the compare-and-set or the store that publishes it (`putInBin`, `publishSplitBin`).
3. A table array is written to `table` only after its slots are filled (`allocateInitialTable`, `commitTransfer`).
4. A new table's halves are stored before the forwarding node that redirects readers to them (`publishSplitBin`).
5. No field of the core that is neither final nor volatile is read by two threads, except three: the plain fields of a
   tree bin and its nodes, which are read only inside the reader-writer protocol of `lockState`; the slots of the
   counter cell array, which may be read while empty (family f); and the three view fields of the map, which are created
   lazily and may be created twice by racing threads, each creating an equivalent view (`keySet`, `values`, `entrySet`).
6. Writers of one bucket are ordered by the monitor of its first node, and no reader takes it (`isSameNodeAs` re-check).
7. The counting fields order the count with itself and give no statement about any mapping.

## Figures

The one figure of this chapter is the flowchart above. Everything else in it is a table: the volatile fields are
generated from the classes by reflection, and the families are written by hand against the code and checked by a test of
the manual generator.

## Life

This chapter has no lifecycle. It is a reference: the edges exist from the moment a map is constructed, and none of them
changes over the life of the map.

## Where the reference does it differently

The decisions are the JDK's. The JDK reaches the slot and the counter cells through `Unsafe`, with
`getReferenceAcquire`, `compareAndSetReference` and `putReferenceRelease`; here the same operations are `VarHandle`
calls in `TableAccess`, and the counter cells and the sizing field are reached through `VarHandle`s held by
`CounterCells` and `ConcurrentHashTable`. The bit constants of the tree-bin lock word are named in `TreeBinLockState`
with a method for each question that upstream answers with a mask in the middle of an expression. The counter's
operations are static methods of `CounterCells` on the fields of the map. A volatile field is read once into a local
that carries the comment `// volatile: read exactly once`, the convention of the readability rules: "the readable form
keeps one explicit local with a `// volatile: read exactly once` comment, and never re-reads the field".

## What this means for the code

- A new volatile field of the core or of the map and set layers fails a test of the manual generator until this chapter
  says, as `Class.field`, what it is for. Add it to the table of writers and readers, and to the family it belongs to.
- A new owner of a `VarHandle` fails the same test until this chapter names it. The list the test keeps comes from a
  search of the sources when the chapter was written; a `VarHandle` that moves to another class must change the list.
- Do not read a slot with a plain load, and do not write a slot with a plain store: the acquire and release pair is the
  only reason a reader sees a complete node.
- Do not share an iterator between threads. Its position is held in plain fields because one thread owns it, and nothing
  orders two threads' use of it.
- Do not use the count to decide anything about a mapping. It has edges with itself, none with the mappings.
- A write to a node's `next` or `value` outside the bucket lock is a bug: readers rely on the writers of a bucket being
  ordered by its monitor.

## Check yourself

1. Why does an acquire read of a slot suffice to see a node's `key`?
2. Which write publishes a new table, and who reads it?
3. What happens-before edge does an iterator get, and from which fields?
4. Are the reads of `size()` ordered with the mappings they count? Why or why not?
5. Which operations take a monitor, and on which object?
6. What does it mean for sharing an iterator between threads that the fields of a `Traverser` are plain?
7. Which field would you read first to find an element, and with which memory ordering?
8. What does a reader see when it meets a `ReservationNode`, and what when it meets a `ForwardingNode`?

Up: [How it works](README.md). Previous: [14 Counting](14-counting.md). Next: [16 Trade-offs](16-trade-offs.md).
