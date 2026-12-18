# Narrowing audit

Layouts measured with JOL 0.17 on JDK 21.0.13.0.3, changes computed from them; run `narrowing-009414d77a52`.

Up: [scorecard](README.md).

For each object class a container allocates: its field table under both header models, its instance size and padding,
and for every field (or small group of fields) a candidate change: drop it or narrow it, the bytes that change saves,
whether the instance **actually shrinks** (an instance is a multiple of 8 bytes, so freeing 4 bytes inside padding saves
nothing), and the restriction the change imposes. Nothing here changes a class: the audit is read-only and the changes
are candidates for variants, not decisions.

- **Measured**: the field tables, instance sizes and padding are JOL's layout of the real classes (the default model on
  this page is the running JDK 21 and its compact figures are JOL's simulation; the space scorecard pages for
  [maps](space/maps/README.md), [sets](space/sets/README.md) and [lists](space/lists/README.md) show compact headers
  measured on JDK 25).
- **Computed**: every size after a change is JOL's HotSpot layouter applied to a description of the class with the field
  removed or retyped; the class is never compiled. The generator first lays out an unchanged description of every class
  and refuses to continue unless it equals the real class under both models.
- **Saved** is the instance size before minus after. **Crosses** is yes when it is above zero. A row in **bold** is a
  change whose gain **flips** between the two header models: it shrinks the instance under one and not under the other.
- The restriction text is the cost of the change in words; it is not measured.

Source: [narrowing-009414d77a52.json](../../../data/scorecard/narrowing-009414d77a52.json).

## Instance sizes

| implementation | class | Default header (B) | Padding (B) | Compact headers (B) | Padding (B) | Changes that cross a boundary (default / compact) |
|----------------|-------|-------------------:|------------:|--------------------:|------------:|----------------------------------------:|
| j4work | `org.j4work.collections.chm.ConcurrentHashTable` (abstract) | 48 | 0 | 48 | 4 | 2 / 6 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | 64 | 4 | 56 | 0 | 10 / 3 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | 48 | 0 | 48 | 4 | 2 / 6 |
| j4work | `org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView` | 24 | 4 | 16 | 0 | 1 / 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapNode` | 32 | 4 | 24 | 0 | 3 / 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | 48 | 3 | 48 | 7 | 0 / 6 |
| j4work | `org.j4work.collections.chm.generic.set.SetNode` | 24 | 0 | 24 | 4 | 0 / 2 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | 48 | 7 | 40 | 3 | 5 / 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | 40 | 4 | 32 | 0 | 5 / 0 |
| j4work | `org.j4work.collections.chm.internal.bin.ForwardingNode` | 24 | 0 | 24 | 4 | 0 / 2 |
| j4work | `org.j4work.collections.chm.internal.bin.ReservationNode` | 24 | 4 | 16 | 0 | 2 / 0 |
| j4work | `org.j4work.collections.chm.CounterCell` | 152 | 4 | 144 | 0 | 2 / 2 |
| j4work | `org.j4work.collections.chm.Traverser` | 48 | 4 | 40 | 0 | 3 / 1 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | 64 | 0 | 64 | 4 | 3 / 12 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$Node` | 32 | 4 | 24 | 0 | 3 / 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | 48 | 3 | 48 | 7 | 0 / 6 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | 48 | 4 | 40 | 0 | 6 / 0 |
| JDK | `java.util.HashMap` | 48 | 4 | 40 | 0 | 7 / 1 |
| JDK | `java.util.HashMap$Node` | 32 | 4 | 24 | 0 | 3 / 0 |
| JDK | `java.util.HashMap$TreeNode` | 56 | 3 | 56 | 7 | 1 / 9 |
| JDK | `java.util.LinkedHashMap$Entry` | 40 | 4 | 32 | 0 | 6 / 1 |
| JDK | `java.util.HashSet` | 16 | 0 | 16 | 4 | 0 / 0 |
| JDK | `java.util.TreeMap` | 48 | 0 | 48 | 4 | 1 / 8 |
| JDK | `java.util.TreeMap$Entry` | 40 | 7 | 32 | 3 | 3 / 0 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | 48 | 0 | 48 | 4 | 1 / 9 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Node` | 24 | 0 | 24 | 4 | 0 / 1 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Index` | 24 | 0 | 24 | 4 | 0 / 1 |
| JDK | `java.util.concurrent.CopyOnWriteArrayList` | 24 | 4 | 16 | 0 | 1 / 0 |
| JDK | `java.util.concurrent.CopyOnWriteArraySet` | 16 | 0 | 16 | 4 | 0 / 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | 64 | 0 | 64 | 4 | 3 / 12 |
| JDK | `java.util.concurrent.ConcurrentHashMap$KeySetView` | 24 | 4 | 16 | 0 | 1 / 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ForwardingNode` | 32 | 0 | 32 | 4 | 0 / 3 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ReservationNode` | 32 | 4 | 24 | 0 | 3 / 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$Traverser` | 48 | 4 | 40 | 0 | 3 / 1 |

## Changes whose gain flips between the header models

Only changes the structure can survive are listed. Each row shrinks the instance under exactly one model. These are the
changes whose value depends on whether the JVM runs with compact object headers.

| implementation | class | Change | Saved, default (B) | Saved, compact (B) |
|----------------|-------|--------|-------------------:|-------------------:|
| j4work | `org.j4work.collections.chm.ConcurrentHashTable` | narrow ConcurrentHashTable.baseCount to int | 0 | 8 |
| j4work | `org.j4work.collections.chm.ConcurrentHashTable` | drop ConcurrentHashTable.counterCellsLock | 0 | 8 |
| j4work | `org.j4work.collections.chm.ConcurrentHashTable` | drop ConcurrentHashTable.nextTable | 0 | 8 |
| j4work | `org.j4work.collections.chm.ConcurrentHashTable` | drop ConcurrentHashTable.counterCells | 0 | 8 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashMap.keySet | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashMap.values | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashMap.entrySet | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | narrow ConcurrentHashTable.baseCount to int | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashTable.counterCellsLock | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashTable.nextTable | 8 | 0 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | drop ConcurrentHashTable.counterCells | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | narrow ConcurrentHashTable.baseCount to int | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | drop ConcurrentHashTable.counterCellsLock | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | drop ConcurrentHashTable.nextTable | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | drop ConcurrentHashTable.counterCells | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView` | drop ConcurrentHashMapKeySetView.value | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapNode` | drop HashNode.hash | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapNode` | drop HashNode.next | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapNode` | drop MapNode.value | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop HashNode.hash | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop HashNode.next | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop MapTreeNode.value | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop TreeNode.red | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop TreeNode.parent | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | drop TreeNode.prev | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.SetNode` | drop HashNode.hash | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.SetNode` | drop HashNode.next | 0 | 8 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | drop HashNode.hash | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | drop HashNode.next | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | drop TreeNode.red | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | drop TreeNode.parent | 8 | 0 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | drop TreeNode.prev | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | drop HashNode.hash | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | drop HashNode.next | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | drop TreeBin.lockState | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | drop TreeBin.first | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | drop TreeBin.waiter | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.ForwardingNode` | drop HashNode.hash | 0 | 8 |
| j4work | `org.j4work.collections.chm.internal.bin.ForwardingNode` | drop HashNode.next | 0 | 8 |
| j4work | `org.j4work.collections.chm.internal.bin.ReservationNode` | drop HashNode.hash | 8 | 0 |
| j4work | `org.j4work.collections.chm.internal.bin.ReservationNode` | drop HashNode.next | 8 | 0 |
| j4work | `org.j4work.collections.chm.Traverser` | drop Traverser.savedStates | 8 | 0 |
| j4work | `org.j4work.collections.chm.Traverser` | drop Traverser.spareStates | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop AbstractMap.keySet | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop AbstractMap.values | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | narrow ConcurrentHashMap.baseCount to int | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.cellsBusy | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.nextTable | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.counterCells | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.keySet | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.values | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | drop ConcurrentHashMap.entrySet | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$Node` | drop ConcurrentHashMap.Node.hash | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$Node` | drop ConcurrentHashMap.Node.val | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$Node` | drop ConcurrentHashMap.Node.next | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.Node.hash | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.Node.val | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.Node.next | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.TreeNode.red | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.TreeNode.parent | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | drop ConcurrentHashMap.TreeNode.prev | 0 | 8 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.Node.hash | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.Node.val | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.Node.next | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.TreeBin.lockState | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.TreeBin.first | 8 | 0 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | drop ConcurrentHashMap.TreeBin.waiter | 8 | 0 |
| JDK | `java.util.HashMap` | drop AbstractMap.keySet | 8 | 0 |
| JDK | `java.util.HashMap` | drop AbstractMap.values | 8 | 0 |
| JDK | `java.util.HashMap` | drop HashMap.modCount | 8 | 0 |
| JDK | `java.util.HashMap` | drop HashMap.loadFactor | 8 | 0 |
| JDK | `java.util.HashMap` | drop HashMap.entrySet | 8 | 0 |
| JDK | `java.util.HashMap` | narrow HashMap.size to short; narrow HashMap.threshold to short | 8 | 0 |
| JDK | `java.util.HashMap$Node` | drop HashMap.Node.hash | 8 | 0 |
| JDK | `java.util.HashMap$Node` | drop HashMap.Node.value | 8 | 0 |
| JDK | `java.util.HashMap$Node` | drop HashMap.Node.next | 8 | 0 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.Node.hash | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.Node.value | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.Node.next | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop LinkedHashMap.Entry.before | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop LinkedHashMap.Entry.after | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.TreeNode.red | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.TreeNode.parent | 0 | 8 |
| JDK | `java.util.HashMap$TreeNode` | drop HashMap.TreeNode.prev | 0 | 8 |
| JDK | `java.util.LinkedHashMap$Entry` | drop HashMap.Node.hash | 8 | 0 |
| JDK | `java.util.LinkedHashMap$Entry` | drop HashMap.Node.value | 8 | 0 |
| JDK | `java.util.LinkedHashMap$Entry` | drop HashMap.Node.next | 8 | 0 |
| JDK | `java.util.LinkedHashMap$Entry` | drop LinkedHashMap.Entry.before | 8 | 0 |
| JDK | `java.util.LinkedHashMap$Entry` | drop LinkedHashMap.Entry.after | 8 | 0 |
| JDK | `java.util.TreeMap` | drop AbstractMap.keySet | 0 | 8 |
| JDK | `java.util.TreeMap` | drop AbstractMap.values | 0 | 8 |
| JDK | `java.util.TreeMap` | drop TreeMap.modCount | 0 | 8 |
| JDK | `java.util.TreeMap` | drop TreeMap.comparator | 0 | 8 |
| JDK | `java.util.TreeMap` | drop TreeMap.entrySet | 0 | 8 |
| JDK | `java.util.TreeMap` | drop TreeMap.navigableKeySet | 0 | 8 |
| JDK | `java.util.TreeMap` | drop TreeMap.descendingMap | 0 | 8 |
| JDK | `java.util.TreeMap$Entry` | drop TreeMap.Entry.color | 8 | 0 |
| JDK | `java.util.TreeMap$Entry` | drop TreeMap.Entry.value | 8 | 0 |
| JDK | `java.util.TreeMap$Entry` | drop TreeMap.Entry.parent | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop AbstractMap.keySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop AbstractMap.values | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.comparator | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.adder | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.keySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.values | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.entrySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | drop ConcurrentSkipListMap.descendingMap | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Node` | drop ConcurrentSkipListMap.Node.val | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Index` | drop ConcurrentSkipListMap.Index.down | 0 | 8 |
| JDK | `java.util.concurrent.CopyOnWriteArrayList` | drop CopyOnWriteArrayList.lock | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop AbstractMap.keySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop AbstractMap.values | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | narrow ConcurrentHashMap.baseCount to int | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.cellsBusy | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.nextTable | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.counterCells | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.keySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.values | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | drop ConcurrentHashMap.entrySet | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap$KeySetView` | drop ConcurrentHashMap.KeySetView.value | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ForwardingNode` | drop ConcurrentHashMap.Node.hash | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ForwardingNode` | drop ConcurrentHashMap.Node.val | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ForwardingNode` | drop ConcurrentHashMap.Node.next | 0 | 8 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ReservationNode` | drop ConcurrentHashMap.Node.hash | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ReservationNode` | drop ConcurrentHashMap.Node.val | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ReservationNode` | drop ConcurrentHashMap.Node.next | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$Traverser` | drop ConcurrentHashMap.Traverser.stack | 8 | 0 |
| JDK | `java.util.concurrent.ConcurrentHashMap$Traverser` | drop ConcurrentHashMap.Traverser.spare | 8 | 0 |

## `org.j4work.collections.chm.ConcurrentHashTable`

Instance size 48 bytes with the default header (0 bytes of padding), 48 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashTable.sizeControl` | `int` | 4 | 12 | 16 |
| `ConcurrentHashTable.baseCount` | `long` | 8 | 16 | 8 |
| `ConcurrentHashTable.transferIndex` | `int` | 4 | 24 | 20 |
| `ConcurrentHashTable.counterCellsLock` | `int` | 4 | 28 | 24 |
| `ConcurrentHashTable.table` | `HashNode[]` | 4 | 32 | 28 |
| `ConcurrentHashTable.nextTable` | `HashNode[]` | 4 | 36 | 32 |
| `ConcurrentHashTable.counterCells` | `CounterCell[]` | 4 | 40 | 36 |
| `ConcurrentHashTable.policy` | `TablePolicy` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| narrow ConcurrentHashTable.sizeControl to short | 0 | 48 | 0 | 48 | no / no | A short control word limits the table to 32,767 slots and cannot hold the resize stamp and the resizer count together. |
| **narrow ConcurrentHashTable.baseCount to int** | 0 | 48 | 8 | 40 | no / yes **flips** | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. |
| narrow ConcurrentHashTable.transferIndex to short | 0 | 48 | 0 | 48 | no / no | A short index limits the table to 32,767 slots. |
| **drop ConcurrentHashTable.counterCellsLock** | 0 | 48 | 8 | 40 | no / yes **flips** | The flag is claimed with a compare-and-set on an int; narrowing it changes the lock protocol, which is a concurrency change and not a layout change. |
| drop ConcurrentHashTable.table | - | - | - | - | - | Not droppable in a hash table. |
| **drop ConcurrentHashTable.nextTable** | 0 | 48 | 8 | 40 | no / yes **flips** | The next table lives in a resize-state object allocated only while a resize runs: one more indirection during a resize and a publication protocol for the object. |
| **drop ConcurrentHashTable.counterCells** | 0 | 48 | 8 | 40 | no / yes **flips** | No striped counting: one contended count under write contention, or a lazily allocated statistics object behind one more reference. |
| drop ConcurrentHashTable.policy | - | - | - | - | - | Not droppable as a reference: it holds the variation points the table obeys (growth load factor, tree thresholds, transfer stride); a table without it has the JDK values written into its code, which is a different class (the small-and-many stream), or copies the values it reads into narrower fields of its own, which the design keeps out of the core until a measurement asks for it. |
| narrow ConcurrentHashTable.sizeControl to short; narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int | 8 | 40 | 8 | 40 | yes / yes | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. |
| drop ConcurrentHashTable.counterCells; drop ConcurrentHashTable.nextTable | 8 | 40 | 8 | 40 | yes / yes | No striped counting and the next table kept in a resize-state object: the hot path keeps a single count, resizes pay one more indirection. |

## `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap`

Instance size 64 bytes with the default header (4 bytes of padding), 56 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashTable.sizeControl` | `int` | 4 | 12 | 16 |
| `ConcurrentHashTable.baseCount` | `long` | 8 | 16 | 8 |
| `ConcurrentHashTable.transferIndex` | `int` | 4 | 24 | 20 |
| `ConcurrentHashTable.counterCellsLock` | `int` | 4 | 28 | 24 |
| `ConcurrentHashTable.table` | `HashNode[]` | 4 | 32 | 28 |
| `ConcurrentHashTable.nextTable` | `HashNode[]` | 4 | 36 | 32 |
| `ConcurrentHashTable.counterCells` | `CounterCell[]` | 4 | 40 | 36 |
| `ConcurrentHashTable.policy` | `TablePolicy` | 4 | 44 | 40 |
| `ConcurrentHashMap.keySet` | `ConcurrentHashMapKeySetView` | 4 | 48 | 44 |
| `ConcurrentHashMap.values` | `ValuesView` | 4 | 52 | 48 |
| `ConcurrentHashMap.entrySet` | `EntrySetView` | 4 | 56 | 52 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.keySet** | 8 | 56 | 0 | 56 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.values** | 8 | 56 | 0 | 56 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.entrySet** | 8 | 56 | 0 | 56 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop ConcurrentHashMap.keySet; drop ConcurrentHashMap.values; drop ConcurrentHashMap.entrySet | 16 | 48 | 8 | 48 | yes / yes | No cached views: an allocation per keySet(), values() and entrySet() call. |
| narrow ConcurrentHashTable.sizeControl to short | 0 | 64 | 0 | 56 | no / no | A short control word limits the table to 32,767 slots and cannot hold the resize stamp and the resizer count together. |
| **narrow ConcurrentHashTable.baseCount to int** | 8 | 56 | 0 | 56 | yes / no **flips** | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. |
| narrow ConcurrentHashTable.transferIndex to short | 0 | 64 | 0 | 56 | no / no | A short index limits the table to 32,767 slots. |
| **drop ConcurrentHashTable.counterCellsLock** | 8 | 56 | 0 | 56 | yes / no **flips** | The flag is claimed with a compare-and-set on an int; narrowing it changes the lock protocol, which is a concurrency change and not a layout change. |
| drop ConcurrentHashTable.table | - | - | - | - | - | Not droppable in a hash table. |
| **drop ConcurrentHashTable.nextTable** | 8 | 56 | 0 | 56 | yes / no **flips** | The next table lives in a resize-state object allocated only while a resize runs: one more indirection during a resize and a publication protocol for the object. |
| **drop ConcurrentHashTable.counterCells** | 8 | 56 | 0 | 56 | yes / no **flips** | No striped counting: one contended count under write contention, or a lazily allocated statistics object behind one more reference. |
| drop ConcurrentHashTable.policy | - | - | - | - | - | Not droppable as a reference: it holds the variation points the table obeys (growth load factor, tree thresholds, transfer stride); a table without it has the JDK values written into its code, which is a different class (the small-and-many stream), or copies the values it reads into narrower fields of its own, which the design keeps out of the core until a measurement asks for it. |
| narrow ConcurrentHashTable.sizeControl to short; narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int | 8 | 56 | 8 | 48 | yes / yes | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. |
| drop ConcurrentHashTable.counterCells; drop ConcurrentHashTable.nextTable | 8 | 56 | 8 | 48 | yes / yes | No striped counting and the next table kept in a resize-state object: the hot path keeps a single count, resizes pay one more indirection. |

## `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet`

Instance size 48 bytes with the default header (0 bytes of padding), 48 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashTable.sizeControl` | `int` | 4 | 12 | 16 |
| `ConcurrentHashTable.baseCount` | `long` | 8 | 16 | 8 |
| `ConcurrentHashTable.transferIndex` | `int` | 4 | 24 | 20 |
| `ConcurrentHashTable.counterCellsLock` | `int` | 4 | 28 | 24 |
| `ConcurrentHashTable.table` | `HashNode[]` | 4 | 32 | 28 |
| `ConcurrentHashTable.nextTable` | `HashNode[]` | 4 | 36 | 32 |
| `ConcurrentHashTable.counterCells` | `CounterCell[]` | 4 | 40 | 36 |
| `ConcurrentHashTable.policy` | `TablePolicy` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| narrow ConcurrentHashTable.sizeControl to short | 0 | 48 | 0 | 48 | no / no | A short control word limits the table to 32,767 slots and cannot hold the resize stamp and the resizer count together. |
| **narrow ConcurrentHashTable.baseCount to int** | 0 | 48 | 8 | 40 | no / yes **flips** | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. |
| narrow ConcurrentHashTable.transferIndex to short | 0 | 48 | 0 | 48 | no / no | A short index limits the table to 32,767 slots. |
| **drop ConcurrentHashTable.counterCellsLock** | 0 | 48 | 8 | 40 | no / yes **flips** | The flag is claimed with a compare-and-set on an int; narrowing it changes the lock protocol, which is a concurrency change and not a layout change. |
| drop ConcurrentHashTable.table | - | - | - | - | - | Not droppable in a hash table. |
| **drop ConcurrentHashTable.nextTable** | 0 | 48 | 8 | 40 | no / yes **flips** | The next table lives in a resize-state object allocated only while a resize runs: one more indirection during a resize and a publication protocol for the object. |
| **drop ConcurrentHashTable.counterCells** | 0 | 48 | 8 | 40 | no / yes **flips** | No striped counting: one contended count under write contention, or a lazily allocated statistics object behind one more reference. |
| drop ConcurrentHashTable.policy | - | - | - | - | - | Not droppable as a reference: it holds the variation points the table obeys (growth load factor, tree thresholds, transfer stride); a table without it has the JDK values written into its code, which is a different class (the small-and-many stream), or copies the values it reads into narrower fields of its own, which the design keeps out of the core until a measurement asks for it. |
| narrow ConcurrentHashTable.sizeControl to short; narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int | 8 | 40 | 8 | 40 | yes / yes | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. |
| drop ConcurrentHashTable.counterCells; drop ConcurrentHashTable.nextTable | 8 | 40 | 8 | 40 | yes / yes | No striped counting and the next table kept in a resize-state object: the hot path keeps a single count, resizes pay one more indirection. |

## `org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView`

Instance size 24 bytes with the default header (4 bytes of padding), 16 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `CollectionView.map` | `AbstractConcurrentHashMap` | 4 | 12 | 8 |
| `ConcurrentHashMapKeySetView.value` | `Object` | 4 | 16 | 12 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop CollectionView.map | - | - | - | - | - | Not droppable: the view reads through to its map. |
| **drop ConcurrentHashMapKeySetView.value** | 8 | 16 | 0 | 16 | yes / no **flips** | The key set becomes read-only: add() needs the mapped value that this field holds. |

## `org.j4work.collections.chm.generic.map.MapNode`

Instance size 32 bytes with the default header (4 bytes of padding), 24 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `KeyedNode.key` | `Object` | 4 | 20 | 16 |
| `MapNode.value` | `Object` | 4 | 24 | 20 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 8 | 24 | 0 | 24 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 8 | 24 | 0 | 24 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop KeyedNode.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop MapNode.value** | 8 | 24 | 0 | 24 | yes / no **flips** | The node becomes a set node (24 bytes under the default header): usable by a set, not by a map. |

## `org.j4work.collections.chm.generic.map.MapTreeNode`

Instance size 48 bytes with the default header (3 bytes of padding), 48 bytes with compact headers (7 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `KeyedNode.key` | `Object` | 4 | 20 | 16 |
| `TreeNode.red` | `boolean` | 1 | 24 | 20 |
| `TreeNode.parent` | `TreeNode` | 4 | 28 | 24 |
| `TreeNode.left` | `TreeNode` | 4 | 32 | 28 |
| `TreeNode.right` | `TreeNode` | 4 | 36 | 32 |
| `TreeNode.prev` | `TreeNode` | 4 | 40 | 36 |
| `MapTreeNode.value` | `Object` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 0 | 48 | 8 | 40 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 0 | 48 | 8 | 40 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop KeyedNode.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop MapTreeNode.value** | 0 | 48 | 8 | 40 | no / yes **flips** | The tree node becomes a set tree node: usable by a set, not by a map. |
| **drop TreeNode.red** | 0 | 48 | 8 | 40 | no / yes **flips** | Another balancing scheme is needed (for example a treap or an AA tree), or the colour is encoded elsewhere; a bit cannot be stolen from a Java reference. |
| **drop TreeNode.parent** | 0 | 48 | 8 | 40 | no / yes **flips** | No parent link: rebalancing and iteration need an explicit stack or recursion. |
| drop TreeNode.left | - | - | - | - | - | Not droppable in a binary tree. |
| drop TreeNode.right | - | - | - | - | - | Not droppable in a binary tree. |
| **drop TreeNode.prev** | 0 | 48 | 8 | 40 | no / yes **flips** | No predecessor link: unlinking a node from the bin's list needs a walk from the first node. |

## `org.j4work.collections.chm.generic.set.SetNode`

Instance size 24 bytes with the default header (0 bytes of padding), 24 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `KeyedNode.key` | `Object` | 4 | 20 | 16 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 0 | 24 | 8 | 16 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 0 | 24 | 8 | 16 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop KeyedNode.key | - | - | - | - | - | Not droppable: the key is the element. |

## `org.j4work.collections.chm.generic.set.SetTreeNode`

Instance size 48 bytes with the default header (7 bytes of padding), 40 bytes with compact headers (3 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `KeyedNode.key` | `Object` | 4 | 20 | 16 |
| `TreeNode.red` | `boolean` | 1 | 24 | 20 |
| `TreeNode.parent` | `TreeNode` | 4 | 28 | 24 |
| `TreeNode.left` | `TreeNode` | 4 | 32 | 28 |
| `TreeNode.right` | `TreeNode` | 4 | 36 | 32 |
| `TreeNode.prev` | `TreeNode` | 4 | 40 | 36 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 8 | 40 | 0 | 40 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 8 | 40 | 0 | 40 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop KeyedNode.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop TreeNode.red** | 8 | 40 | 0 | 40 | yes / no **flips** | Another balancing scheme is needed (for example a treap or an AA tree), or the colour is encoded elsewhere; a bit cannot be stolen from a Java reference. |
| **drop TreeNode.parent** | 8 | 40 | 0 | 40 | yes / no **flips** | No parent link: rebalancing and iteration need an explicit stack or recursion. |
| drop TreeNode.left | - | - | - | - | - | Not droppable in a binary tree. |
| drop TreeNode.right | - | - | - | - | - | Not droppable in a binary tree. |
| **drop TreeNode.prev** | 8 | 40 | 0 | 40 | yes / no **flips** | No predecessor link: unlinking a node from the bin's list needs a walk from the first node. |

## `org.j4work.collections.chm.internal.bin.TreeBin`

Instance size 40 bytes with the default header (4 bytes of padding), 32 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `TreeBin.lockState` | `int` | 4 | 20 | 16 |
| `TreeBin.root` | `TreeNode` | 4 | 24 | 20 |
| `TreeBin.first` | `TreeNode` | 4 | 28 | 24 |
| `TreeBin.waiter` | `Thread` | 4 | 32 | 28 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 8 | 32 | 0 | 32 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 8 | 32 | 0 | 32 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| **drop TreeBin.lockState** | 8 | 32 | 0 | 32 | yes / no **flips** | Tree bins need another reader-writer protocol; the packed lock word is what lets readers run beside a restructuring writer. |
| drop TreeBin.root | - | - | - | - | - | Not droppable: the root of the tree. |
| **drop TreeBin.first** | 8 | 32 | 0 | 32 | yes / no **flips** | Readers cannot fall back to the list while a writer restructures the tree. |
| **drop TreeBin.waiter** | 8 | 32 | 0 | 32 | yes / no **flips** | A writer waiting for readers cannot park; it has to spin. |

## `org.j4work.collections.chm.internal.bin.ForwardingNode`

Instance size 24 bytes with the default header (0 bytes of padding), 24 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |
| `ForwardingNode.nextTable` | `HashNode[]` | 4 | 20 | 16 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 0 | 24 | 8 | 16 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 0 | 24 | 8 | 16 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop ForwardingNode.nextTable | - | - | - | - | - | Not droppable: it tells a reader where the moved bin lives. |

## `org.j4work.collections.chm.internal.bin.ReservationNode`

Instance size 24 bytes with the default header (4 bytes of padding), 16 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashNode.hash` | `int` | 4 | 12 | 8 |
| `HashNode.next` | `ElementNode` | 4 | 16 | 12 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashNode.hash** | 8 | 16 | 0 | 16 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| **drop HashNode.next** | 8 | 16 | 0 | 16 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |

## `org.j4work.collections.chm.CounterCell`

Instance size 152 bytes with the default header (4 bytes of padding), 144 bytes with compact headers (0 bytes of
padding). Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `CounterCellLeadingPadding.before0` | `long` | 8 | 16 | 8 |
| `CounterCellLeadingPadding.before1` | `long` | 8 | 24 | 16 |
| `CounterCellLeadingPadding.before2` | `long` | 8 | 32 | 24 |
| `CounterCellLeadingPadding.before3` | `long` | 8 | 40 | 32 |
| `CounterCellLeadingPadding.before4` | `long` | 8 | 48 | 40 |
| `CounterCellLeadingPadding.before5` | `long` | 8 | 56 | 48 |
| `CounterCellLeadingPadding.before6` | `long` | 8 | 64 | 56 |
| `CounterCellLeadingPadding.before7` | `long` | 8 | 72 | 64 |
| `CounterCellValueHolder.value` | `long` | 8 | 80 | 72 |
| `CounterCell.after0` | `long` | 8 | 88 | 80 |
| `CounterCell.after1` | `long` | 8 | 96 | 88 |
| `CounterCell.after2` | `long` | 8 | 104 | 96 |
| `CounterCell.after3` | `long` | 8 | 112 | 104 |
| `CounterCell.after4` | `long` | 8 | 120 | 112 |
| `CounterCell.after5` | `long` | 8 | 128 | 120 |
| `CounterCell.after6` | `long` | 8 | 136 | 128 |
| `CounterCell.after7` | `long` | 8 | 144 | 136 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop CounterCellLeadingPadding.before0; drop CounterCellLeadingPadding.before1; drop CounterCellLeadingPadding.before2; drop CounterCellLeadingPadding.before3; drop CounterCellLeadingPadding.before4; drop CounterCellLeadingPadding.before5; drop CounterCellLeadingPadding.before6; drop CounterCellLeadingPadding.before7 | 64 | 88 | 64 | 80 | yes / yes | Neighbouring cells can share a cache line with the one before them: false sharing slows contended counting. The padding is a cost paid only under contention, because cells are allocated only then. |
| drop CounterCellValueHolder.value | - | - | - | - | - | Not droppable: the count. |
| drop CounterCell.after0; drop CounterCell.after1; drop CounterCell.after2; drop CounterCell.after3; drop CounterCell.after4; drop CounterCell.after5; drop CounterCell.after6; drop CounterCell.after7 | 64 | 88 | 64 | 80 | yes / yes | Neighbouring cells can share a cache line with the one after them: false sharing slows contended counting. |

## `org.j4work.collections.chm.Traverser`

Instance size 48 bytes with the default header (4 bytes of padding), 40 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `Traverser.index` | `int` | 4 | 12 | 8 |
| `Traverser.baseIndex` | `int` | 4 | 16 | 12 |
| `Traverser.baseLimit` | `int` | 4 | 20 | 16 |
| `Traverser.baseSize` | `int` | 4 | 24 | 20 |
| `Traverser.table` | `HashNode[]` | 4 | 28 | 24 |
| `Traverser.nextNode` | `ElementNode` | 4 | 32 | 28 |
| `Traverser.savedStates` | `TableStack` | 4 | 36 | 32 |
| `Traverser.spareStates` | `TableStack` | 4 | 40 | 36 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| narrow Traverser.index to short | 0 | 48 | 0 | 40 | no / no | A short index limits traversal to a 32,767-slot table. |
| narrow Traverser.baseIndex to short | 0 | 48 | 0 | 40 | no / no | A short index limits traversal to a 32,767-slot table. |
| narrow Traverser.baseLimit to short | 0 | 48 | 0 | 40 | no / no | A short limit limits traversal to a 32,767-slot table. |
| narrow Traverser.baseSize to short | 0 | 48 | 0 | 40 | no / no | A short size limits traversal to a 32,767-slot table. |
| drop Traverser.table | - | - | - | - | - | Not droppable: the table being walked. |
| drop Traverser.nextNode | - | - | - | - | - | Not droppable: the next node to return. |
| **drop Traverser.savedStates** | 8 | 40 | 0 | 40 | yes / no **flips** | A traversal through forwarding nodes (during a resize) cannot save its place; it would restart. |
| **drop Traverser.spareStates** | 8 | 40 | 0 | 40 | yes / no **flips** | Saved-state records are allocated on each forwarding step instead of recycled. |
| narrow Traverser.index to short; narrow Traverser.baseIndex to short; narrow Traverser.baseLimit to short; narrow Traverser.baseSize to short | 8 | 40 | 8 | 32 | yes / yes | All four traversal counters become shorts: a 32,767-slot table at most. |

## `org.j4work.collections.reference.chm.ConcurrentHashMap`

Instance size 64 bytes with the default header (0 bytes of padding), 64 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `AbstractMap.keySet` | `Set` | 4 | 12 | 8 |
| `AbstractMap.values` | `Collection` | 4 | 16 | 12 |
| `ConcurrentHashMap.sizeCtl` | `int` | 4 | 20 | 24 |
| `ConcurrentHashMap.baseCount` | `long` | 8 | 24 | 16 |
| `ConcurrentHashMap.transferIndex` | `int` | 4 | 32 | 28 |
| `ConcurrentHashMap.cellsBusy` | `int` | 4 | 36 | 32 |
| `ConcurrentHashMap.table` | `Node[]` | 4 | 40 | 36 |
| `ConcurrentHashMap.nextTable` | `Node[]` | 4 | 44 | 40 |
| `ConcurrentHashMap.counterCells` | `CounterCell[]` | 4 | 48 | 44 |
| `ConcurrentHashMap.keySet` | `KeySetView` | 4 | 52 | 48 |
| `ConcurrentHashMap.values` | `ValuesView` | 4 | 56 | 52 |
| `ConcurrentHashMap.entrySet` | `EntrySetView` | 4 | 60 | 56 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop AbstractMap.keySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop AbstractMap.values** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop AbstractMap.keySet; drop AbstractMap.values | 8 | 56 | 8 | 56 | yes / yes | Stop extending AbstractMap, or give up its cached key-set and values views: the class provides its own toString, equals, hashCode and clone (the j4work map already does), or allocates the two views per call. |
| narrow ConcurrentHashMap.sizeCtl to short | 0 | 64 | 0 | 64 | no / no | A short control word limits the table to 32,767 slots and cannot hold the resize stamp and the resizer count together. |
| **narrow ConcurrentHashMap.baseCount to int** | 0 | 64 | 8 | 56 | no / yes **flips** | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. |
| narrow ConcurrentHashMap.transferIndex to short | 0 | 64 | 0 | 64 | no / no | A short index limits the table to 32,767 slots. |
| **drop ConcurrentHashMap.cellsBusy** | 0 | 64 | 8 | 56 | no / yes **flips** | The flag is claimed with a compare-and-set on an int; narrowing it changes the lock protocol, which is a concurrency change and not a layout change. |
| drop ConcurrentHashMap.table | - | - | - | - | - | Not droppable in a hash table. |
| **drop ConcurrentHashMap.nextTable** | 0 | 64 | 8 | 56 | no / yes **flips** | The next table lives in a resize-state object allocated only while a resize runs: one more indirection during a resize and a publication protocol for the object. |
| **drop ConcurrentHashMap.counterCells** | 0 | 64 | 8 | 56 | no / yes **flips** | No striped counting: one contended count under write contention, or a lazily allocated statistics object behind one more reference. |
| **drop ConcurrentHashMap.keySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.values** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.entrySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop ConcurrentHashMap.keySet; drop ConcurrentHashMap.values; drop ConcurrentHashMap.entrySet | 8 | 56 | 16 | 48 | yes / yes | No cached views: an allocation per keySet(), values() and entrySet() call. |
| narrow ConcurrentHashMap.sizeCtl to short; narrow ConcurrentHashMap.transferIndex to short; narrow ConcurrentHashMap.baseCount to int | 8 | 56 | 8 | 56 | yes / yes | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. |

## `org.j4work.collections.reference.chm.ConcurrentHashMap$Node`

Instance size 32 bytes with the default header (4 bytes of padding), 24 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `ConcurrentHashMap.Node.val` | `Object` | 4 | 20 | 16 |
| `ConcurrentHashMap.Node.next` | `Node` | 4 | 24 | 20 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.Node.hash** | 8 | 24 | 0 | 24 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop ConcurrentHashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentHashMap.Node.val** | 8 | 24 | 0 | 24 | yes / no **flips** | The node becomes a set node: usable by a set, not by a map. |
| **drop ConcurrentHashMap.Node.next** | 8 | 24 | 0 | 24 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |

## `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode`

Instance size 48 bytes with the default header (3 bytes of padding), 48 bytes with compact headers (7 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `ConcurrentHashMap.Node.val` | `Object` | 4 | 20 | 16 |
| `ConcurrentHashMap.Node.next` | `Node` | 4 | 24 | 20 |
| `ConcurrentHashMap.TreeNode.red` | `boolean` | 1 | 28 | 24 |
| `ConcurrentHashMap.TreeNode.parent` | `TreeNode` | 4 | 32 | 28 |
| `ConcurrentHashMap.TreeNode.left` | `TreeNode` | 4 | 36 | 32 |
| `ConcurrentHashMap.TreeNode.right` | `TreeNode` | 4 | 40 | 36 |
| `ConcurrentHashMap.TreeNode.prev` | `TreeNode` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.Node.hash** | 0 | 48 | 8 | 40 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop ConcurrentHashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentHashMap.Node.val** | 0 | 48 | 8 | 40 | no / yes **flips** | The node becomes a set node: usable by a set, not by a map. |
| **drop ConcurrentHashMap.Node.next** | 0 | 48 | 8 | 40 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| **drop ConcurrentHashMap.TreeNode.red** | 0 | 48 | 8 | 40 | no / yes **flips** | Another balancing scheme is needed (for example a treap or an AA tree), or the colour is encoded elsewhere; a bit cannot be stolen from a Java reference. |
| **drop ConcurrentHashMap.TreeNode.parent** | 0 | 48 | 8 | 40 | no / yes **flips** | No parent link: rebalancing and iteration need an explicit stack or recursion. |
| drop ConcurrentHashMap.TreeNode.left | - | - | - | - | - | Not droppable in a binary tree. |
| drop ConcurrentHashMap.TreeNode.right | - | - | - | - | - | Not droppable in a binary tree. |
| **drop ConcurrentHashMap.TreeNode.prev** | 0 | 48 | 8 | 40 | no / yes **flips** | No predecessor link: unlinking a node from the bin's list needs a walk from the first node. |

## `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin`

Instance size 48 bytes with the default header (4 bytes of padding), 40 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `ConcurrentHashMap.Node.val` | `Object` | 4 | 20 | 16 |
| `ConcurrentHashMap.Node.next` | `Node` | 4 | 24 | 20 |
| `ConcurrentHashMap.TreeBin.lockState` | `int` | 4 | 28 | 24 |
| `ConcurrentHashMap.TreeBin.root` | `TreeNode` | 4 | 32 | 28 |
| `ConcurrentHashMap.TreeBin.first` | `TreeNode` | 4 | 36 | 32 |
| `ConcurrentHashMap.TreeBin.waiter` | `Thread` | 4 | 40 | 36 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.Node.hash** | 8 | 40 | 0 | 40 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop ConcurrentHashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentHashMap.Node.val** | 8 | 40 | 0 | 40 | yes / no **flips** | The node becomes a set node: usable by a set, not by a map. |
| **drop ConcurrentHashMap.Node.next** | 8 | 40 | 0 | 40 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| **drop ConcurrentHashMap.TreeBin.lockState** | 8 | 40 | 0 | 40 | yes / no **flips** | Tree bins need another reader-writer protocol; the packed lock word is what lets readers run beside a restructuring writer. |
| drop ConcurrentHashMap.TreeBin.root | - | - | - | - | - | Not droppable: the root of the tree. |
| **drop ConcurrentHashMap.TreeBin.first** | 8 | 40 | 0 | 40 | yes / no **flips** | Readers cannot fall back to the list while a writer restructures the tree. |
| **drop ConcurrentHashMap.TreeBin.waiter** | 8 | 40 | 0 | 40 | yes / no **flips** | A writer waiting for readers cannot park; it has to spin. |

## `java.util.HashMap`

Instance size 48 bytes with the default header (4 bytes of padding), 40 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `AbstractMap.keySet` | `Set` | 4 | 12 | 8 |
| `AbstractMap.values` | `Collection` | 4 | 16 | 12 |
| `HashMap.size` | `int` | 4 | 20 | 16 |
| `HashMap.modCount` | `int` | 4 | 24 | 20 |
| `HashMap.threshold` | `int` | 4 | 28 | 24 |
| `HashMap.loadFactor` | `float` | 4 | 32 | 28 |
| `HashMap.table` | `Node[]` | 4 | 36 | 32 |
| `HashMap.entrySet` | `Set` | 4 | 40 | 36 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop AbstractMap.keySet** | 8 | 40 | 0 | 40 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop AbstractMap.values** | 8 | 40 | 0 | 40 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop AbstractMap.keySet; drop AbstractMap.values | 8 | 40 | 8 | 32 | yes / yes | Stop extending AbstractMap, or give up its cached key-set and values views: the class provides its own toString, equals, hashCode and clone (the j4work map already does), or allocates the two views per call. |
| narrow HashMap.size to short | 0 | 48 | 0 | 40 | no / no | A short count limits the map to 32,767 entries; size() and the resize arithmetic work on a narrower type. |
| **drop HashMap.modCount** | 8 | 40 | 0 | 40 | yes / no **flips** | No fail-fast iteration: structural modification during iteration is no longer detected, so iterators can misbehave silently instead of throwing ConcurrentModificationException. |
| narrow HashMap.threshold to short | 0 | 48 | 0 | 40 | no / no | A short threshold caps the table at 32,768 slots (24,576 entries at load factor 0.75). |
| **drop HashMap.loadFactor** | 8 | 40 | 0 | 40 | yes / no **flips** | The load factor is fixed at 0.75: the constructor argument is ignored or must be rejected. |
| drop HashMap.table | - | - | - | - | - | Not droppable in a hash table; a variant without a table (a single inline entry, or a scanned array) is a different representation, the small-container stream. |
| **drop HashMap.entrySet** | 8 | 40 | 0 | 40 | yes / no **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **narrow HashMap.size to short; narrow HashMap.threshold to short** | 8 | 40 | 0 | 40 | yes / no **flips** | Both counters become shorts: at most 24,576 entries (the threshold of a 32,768-slot table). |

## `java.util.HashMap$Node`

Instance size 32 bytes with the default header (4 bytes of padding), 24 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `HashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `HashMap.Node.value` | `Object` | 4 | 20 | 16 |
| `HashMap.Node.next` | `Node` | 4 | 24 | 20 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashMap.Node.hash** | 8 | 24 | 0 | 24 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop HashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop HashMap.Node.value** | 8 | 24 | 0 | 24 | yes / no **flips** | The node becomes a set node: usable by a set, not by a map (HashSet shares one dummy value instead). |
| **drop HashMap.Node.next** | 8 | 24 | 0 | 24 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |

## `java.util.HashMap$TreeNode`

Instance size 56 bytes with the default header (3 bytes of padding), 56 bytes with compact headers (7 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `HashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `HashMap.Node.value` | `Object` | 4 | 20 | 16 |
| `HashMap.Node.next` | `Node` | 4 | 24 | 20 |
| `LinkedHashMap.Entry.before` | `Entry` | 4 | 28 | 24 |
| `LinkedHashMap.Entry.after` | `Entry` | 4 | 32 | 28 |
| `HashMap.TreeNode.red` | `boolean` | 1 | 36 | 32 |
| `HashMap.TreeNode.parent` | `TreeNode` | 4 | 40 | 36 |
| `HashMap.TreeNode.left` | `TreeNode` | 4 | 44 | 40 |
| `HashMap.TreeNode.right` | `TreeNode` | 4 | 48 | 44 |
| `HashMap.TreeNode.prev` | `TreeNode` | 4 | 52 | 48 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashMap.Node.hash** | 0 | 56 | 8 | 48 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop HashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop HashMap.Node.value** | 0 | 56 | 8 | 48 | no / yes **flips** | The node becomes a set node: usable by a set, not by a map (HashSet shares one dummy value instead). |
| **drop HashMap.Node.next** | 0 | 56 | 8 | 48 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| **drop LinkedHashMap.Entry.before** | 0 | 56 | 8 | 48 | no / yes **flips** | A singly linked order: removal from the order list has to walk from the head. |
| **drop LinkedHashMap.Entry.after** | 0 | 56 | 8 | 48 | no / yes **flips** | The order list can be walked only backwards; iteration from the eldest entry needs another way to find it. |
| drop LinkedHashMap.Entry.before; drop LinkedHashMap.Entry.after | 8 | 48 | 8 | 48 | yes / yes | No insertion order: the entry becomes a plain HashMap node (the cost of order, 8 bytes, is what this removes). |
| **drop HashMap.TreeNode.red** | 0 | 56 | 8 | 48 | no / yes **flips** | Another balancing scheme is needed (for example a treap or an AA tree), or the colour is encoded elsewhere; a bit cannot be stolen from a Java reference. |
| **drop HashMap.TreeNode.parent** | 0 | 56 | 8 | 48 | no / yes **flips** | No parent link: rebalancing and iteration need an explicit stack or recursion. |
| drop HashMap.TreeNode.left | - | - | - | - | - | Not droppable in a binary tree. |
| drop HashMap.TreeNode.right | - | - | - | - | - | Not droppable in a binary tree. |
| **drop HashMap.TreeNode.prev** | 0 | 56 | 8 | 48 | no / yes **flips** | No predecessor link: unlinking a node from the bin's list needs a walk from the first node. |

## `java.util.LinkedHashMap$Entry`

Instance size 40 bytes with the default header (4 bytes of padding), 32 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `HashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `HashMap.Node.value` | `Object` | 4 | 20 | 16 |
| `HashMap.Node.next` | `Node` | 4 | 24 | 20 |
| `LinkedHashMap.Entry.before` | `Entry` | 4 | 28 | 24 |
| `LinkedHashMap.Entry.after` | `Entry` | 4 | 32 | 28 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop HashMap.Node.hash** | 8 | 32 | 0 | 32 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop HashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop HashMap.Node.value** | 8 | 32 | 0 | 32 | yes / no **flips** | The node becomes a set node: usable by a set, not by a map (HashSet shares one dummy value instead). |
| **drop HashMap.Node.next** | 8 | 32 | 0 | 32 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| **drop LinkedHashMap.Entry.before** | 8 | 32 | 0 | 32 | yes / no **flips** | A singly linked order: removal from the order list has to walk from the head. |
| **drop LinkedHashMap.Entry.after** | 8 | 32 | 0 | 32 | yes / no **flips** | The order list can be walked only backwards; iteration from the eldest entry needs another way to find it. |
| drop LinkedHashMap.Entry.before; drop LinkedHashMap.Entry.after | 8 | 32 | 8 | 24 | yes / yes | No insertion order: the entry becomes a plain HashMap node (the cost of order, 8 bytes, is what this removes). |

## `java.util.HashSet`

Instance size 16 bytes with the default header (0 bytes of padding), 16 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `HashSet.map` | `HashMap` | 4 | 12 | 8 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop HashSet.map | - | - | - | - | - | Not droppable: the set is its map; a map-free set is a different class (the j4work set). |

## `java.util.TreeMap`

Instance size 48 bytes with the default header (0 bytes of padding), 48 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `AbstractMap.keySet` | `Set` | 4 | 12 | 8 |
| `AbstractMap.values` | `Collection` | 4 | 16 | 12 |
| `TreeMap.size` | `int` | 4 | 20 | 16 |
| `TreeMap.modCount` | `int` | 4 | 24 | 20 |
| `TreeMap.comparator` | `Comparator` | 4 | 28 | 24 |
| `TreeMap.root` | `Entry` | 4 | 32 | 28 |
| `TreeMap.entrySet` | `EntrySet` | 4 | 36 | 32 |
| `TreeMap.navigableKeySet` | `KeySet` | 4 | 40 | 36 |
| `TreeMap.descendingMap` | `NavigableMap` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop AbstractMap.keySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop AbstractMap.values** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop AbstractMap.keySet; drop AbstractMap.values | 8 | 40 | 8 | 40 | yes / yes | Stop extending AbstractMap, or give up its cached key-set and values views: the class provides its own toString, equals, hashCode and clone (the j4work map already does), or allocates the two views per call. |
| narrow TreeMap.size to short | 0 | 48 | 0 | 48 | no / no | A short count limits the map to 32,767 entries. |
| **drop TreeMap.modCount** | 0 | 48 | 8 | 40 | no / yes **flips** | No fail-fast iteration. |
| **drop TreeMap.comparator** | 0 | 48 | 8 | 40 | no / yes **flips** | Natural ordering only: no comparator-ordered maps. |
| drop TreeMap.root | - | - | - | - | - | Not droppable. |
| **drop TreeMap.entrySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop TreeMap.navigableKeySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop TreeMap.descendingMap** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |

## `java.util.TreeMap$Entry`

Instance size 40 bytes with the default header (7 bytes of padding), 32 bytes with compact headers (3 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `TreeMap.Entry.color` | `boolean` | 1 | 12 | 8 |
| `TreeMap.Entry.key` | `Object` | 4 | 16 | 12 |
| `TreeMap.Entry.value` | `Object` | 4 | 20 | 16 |
| `TreeMap.Entry.left` | `Entry` | 4 | 24 | 20 |
| `TreeMap.Entry.right` | `Entry` | 4 | 28 | 24 |
| `TreeMap.Entry.parent` | `Entry` | 4 | 32 | 28 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop TreeMap.Entry.color** | 8 | 32 | 0 | 32 | yes / no **flips** | Another balancing scheme is needed (for example a treap or an AA tree), or the colour is encoded elsewhere; a bit cannot be stolen from a Java reference. |
| drop TreeMap.Entry.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop TreeMap.Entry.value** | 8 | 32 | 0 | 32 | yes / no **flips** | The entry becomes a set entry: usable by a set, not by a map. |
| drop TreeMap.Entry.left | - | - | - | - | - | Not droppable in a binary tree. |
| drop TreeMap.Entry.right | - | - | - | - | - | Not droppable in a binary tree. |
| **drop TreeMap.Entry.parent** | 8 | 32 | 0 | 32 | yes / no **flips** | No parent link: successor search and rebalancing need an explicit stack, allocated per iterator. |

## `java.util.concurrent.ConcurrentSkipListMap`

Instance size 48 bytes with the default header (0 bytes of padding), 48 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `AbstractMap.keySet` | `Set` | 4 | 12 | 8 |
| `AbstractMap.values` | `Collection` | 4 | 16 | 12 |
| `ConcurrentSkipListMap.comparator` | `Comparator` | 4 | 20 | 16 |
| `ConcurrentSkipListMap.head` | `Index` | 4 | 24 | 20 |
| `ConcurrentSkipListMap.adder` | `LongAdder` | 4 | 28 | 24 |
| `ConcurrentSkipListMap.keySet` | `KeySet` | 4 | 32 | 28 |
| `ConcurrentSkipListMap.values` | `Values` | 4 | 36 | 32 |
| `ConcurrentSkipListMap.entrySet` | `EntrySet` | 4 | 40 | 36 |
| `ConcurrentSkipListMap.descendingMap` | `SubMap` | 4 | 44 | 40 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop AbstractMap.keySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop AbstractMap.values** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop AbstractMap.keySet; drop AbstractMap.values | 8 | 40 | 8 | 40 | yes / yes | Stop extending AbstractMap, or give up its cached key-set and values views: the class provides its own toString, equals, hashCode and clone (the j4work map already does), or allocates the two views per call. |
| **drop ConcurrentSkipListMap.comparator** | 0 | 48 | 8 | 40 | no / yes **flips** | Natural ordering only. |
| drop ConcurrentSkipListMap.head | - | - | - | - | - | Not droppable: the entry point of the index. |
| **drop ConcurrentSkipListMap.adder** | 0 | 48 | 8 | 40 | no / yes **flips** | size() can no longer be answered from a counter; it has to count the nodes (linear time). |
| **drop ConcurrentSkipListMap.keySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentSkipListMap.values** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentSkipListMap.entrySet** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentSkipListMap.descendingMap** | 0 | 48 | 8 | 40 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |

## `java.util.concurrent.ConcurrentSkipListMap$Node`

Instance size 24 bytes with the default header (0 bytes of padding), 24 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentSkipListMap.Node.key` | `Object` | 4 | 12 | 8 |
| `ConcurrentSkipListMap.Node.val` | `Object` | 4 | 16 | 12 |
| `ConcurrentSkipListMap.Node.next` | `Node` | 4 | 20 | 16 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop ConcurrentSkipListMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentSkipListMap.Node.val** | 0 | 24 | 8 | 16 | no / yes **flips** | The node becomes a set node: usable by a set, not by a map. |
| drop ConcurrentSkipListMap.Node.next | - | - | - | - | - | Not droppable: the base level is a linked list. |

## `java.util.concurrent.ConcurrentSkipListMap$Index`

Instance size 24 bytes with the default header (0 bytes of padding), 24 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentSkipListMap.Index.node` | `Node` | 4 | 12 | 8 |
| `ConcurrentSkipListMap.Index.down` | `Index` | 4 | 16 | 12 |
| `ConcurrentSkipListMap.Index.right` | `Index` | 4 | 20 | 16 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop ConcurrentSkipListMap.Index.node | - | - | - | - | - | Not droppable: an index node points at its base node. |
| **drop ConcurrentSkipListMap.Index.down** | 0 | 24 | 8 | 16 | no / yes **flips** | A single index level: the skip list degenerates towards a linked list with one express lane. |
| drop ConcurrentSkipListMap.Index.right | - | - | - | - | - | Not droppable: the index level is a linked list. |

## `java.util.concurrent.CopyOnWriteArrayList`

Instance size 24 bytes with the default header (4 bytes of padding), 16 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `CopyOnWriteArrayList.lock` | `Object` | 4 | 12 | 8 |
| `CopyOnWriteArrayList.array` | `Object[]` | 4 | 16 | 12 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop CopyOnWriteArrayList.lock** | 8 | 16 | 0 | 16 | yes / no **flips** | Writers synchronize on the list itself, exposing the lock to callers (the lock object is also a separate 16-byte allocation that this audit does not count). |
| drop CopyOnWriteArrayList.array | - | - | - | - | - | Not droppable: the array is the list. |

## `java.util.concurrent.CopyOnWriteArraySet`

Instance size 16 bytes with the default header (0 bytes of padding), 16 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `CopyOnWriteArraySet.al` | `CopyOnWriteArrayList` | 4 | 12 | 8 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop CopyOnWriteArraySet.al | - | - | - | - | - | Not droppable: the set is its list. |

## `java.util.concurrent.ConcurrentHashMap`

Instance size 64 bytes with the default header (0 bytes of padding), 64 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `AbstractMap.keySet` | `Set` | 4 | 12 | 8 |
| `AbstractMap.values` | `Collection` | 4 | 16 | 12 |
| `ConcurrentHashMap.sizeCtl` | `int` | 4 | 20 | 24 |
| `ConcurrentHashMap.baseCount` | `long` | 8 | 24 | 16 |
| `ConcurrentHashMap.transferIndex` | `int` | 4 | 32 | 28 |
| `ConcurrentHashMap.cellsBusy` | `int` | 4 | 36 | 32 |
| `ConcurrentHashMap.table` | `Node[]` | 4 | 40 | 36 |
| `ConcurrentHashMap.nextTable` | `Node[]` | 4 | 44 | 40 |
| `ConcurrentHashMap.counterCells` | `CounterCell[]` | 4 | 48 | 44 |
| `ConcurrentHashMap.keySet` | `KeySetView` | 4 | 52 | 48 |
| `ConcurrentHashMap.values` | `ValuesView` | 4 | 56 | 52 |
| `ConcurrentHashMap.entrySet` | `EntrySetView` | 4 | 60 | 56 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop AbstractMap.keySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop AbstractMap.values** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop AbstractMap.keySet; drop AbstractMap.values | 8 | 56 | 8 | 56 | yes / yes | Stop extending AbstractMap, or give up its cached key-set and values views: the class provides its own toString, equals, hashCode and clone (the j4work map already does), or allocates the two views per call. |
| narrow ConcurrentHashMap.sizeCtl to short | 0 | 64 | 0 | 64 | no / no | A short control word limits the table to 32,767 slots and cannot hold the resize stamp and the resizer count together. |
| **narrow ConcurrentHashMap.baseCount to int** | 0 | 64 | 8 | 56 | no / yes **flips** | An int count limits the element count to 2^31 - 1, which size() already does; a long mappingCount() would no longer be meaningful beyond it. |
| narrow ConcurrentHashMap.transferIndex to short | 0 | 64 | 0 | 64 | no / no | A short index limits the table to 32,767 slots. |
| **drop ConcurrentHashMap.cellsBusy** | 0 | 64 | 8 | 56 | no / yes **flips** | The flag is claimed with a compare-and-set on an int; narrowing it changes the lock protocol, which is a concurrency change and not a layout change. |
| drop ConcurrentHashMap.table | - | - | - | - | - | Not droppable in a hash table. |
| **drop ConcurrentHashMap.nextTable** | 0 | 64 | 8 | 56 | no / yes **flips** | The next table lives in a resize-state object allocated only while a resize runs: one more indirection during a resize and a publication protocol for the object. |
| **drop ConcurrentHashMap.counterCells** | 0 | 64 | 8 | 56 | no / yes **flips** | No striped counting: one contended count under write contention, or a lazily allocated statistics object behind one more reference. |
| **drop ConcurrentHashMap.keySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.values** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| **drop ConcurrentHashMap.entrySet** | 0 | 64 | 8 | 56 | no / yes **flips** | A new view object is allocated on every call of the view method (an allocation per call, and successive calls no longer return the same object); the view is a stateless wrapper, so nothing else changes. |
| drop ConcurrentHashMap.keySet; drop ConcurrentHashMap.values; drop ConcurrentHashMap.entrySet | 8 | 56 | 16 | 48 | yes / yes | No cached views: an allocation per keySet(), values() and entrySet() call. |
| narrow ConcurrentHashMap.sizeCtl to short; narrow ConcurrentHashMap.transferIndex to short; narrow ConcurrentHashMap.baseCount to int | 8 | 56 | 8 | 56 | yes / yes | At most 2^31 - 1 entries and a 32,768-slot table, with a resize protocol that does not rely on the packed stamp. |

## `java.util.concurrent.ConcurrentHashMap$KeySetView`

Instance size 24 bytes with the default header (4 bytes of padding), 16 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.CollectionView.map` | `ConcurrentHashMap` | 4 | 12 | 8 |
| `ConcurrentHashMap.KeySetView.value` | `Object` | 4 | 16 | 12 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| drop ConcurrentHashMap.CollectionView.map | - | - | - | - | - | Not droppable: the view reads through to its map. |
| **drop ConcurrentHashMap.KeySetView.value** | 8 | 16 | 0 | 16 | yes / no **flips** | The key set becomes read-only: add() needs the mapped value that this field holds. |

## `java.util.concurrent.ConcurrentHashMap$ForwardingNode`

Instance size 32 bytes with the default header (0 bytes of padding), 32 bytes with compact headers (4 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `ConcurrentHashMap.Node.val` | `Object` | 4 | 20 | 16 |
| `ConcurrentHashMap.Node.next` | `Node` | 4 | 24 | 20 |
| `ConcurrentHashMap.ForwardingNode.nextTable` | `Node[]` | 4 | 28 | 24 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.Node.hash** | 0 | 32 | 8 | 24 | no / yes **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop ConcurrentHashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentHashMap.Node.val** | 0 | 32 | 8 | 24 | no / yes **flips** | The node becomes a set node: usable by a set, not by a map. |
| **drop ConcurrentHashMap.Node.next** | 0 | 32 | 8 | 24 | no / yes **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |
| drop ConcurrentHashMap.ForwardingNode.nextTable | - | - | - | - | - | Not droppable: it tells a reader where the moved bin lives. |

## `java.util.concurrent.ConcurrentHashMap$ReservationNode`

Instance size 32 bytes with the default header (4 bytes of padding), 24 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Node.hash` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Node.key` | `Object` | 4 | 16 | 12 |
| `ConcurrentHashMap.Node.val` | `Object` | 4 | 20 | 16 |
| `ConcurrentHashMap.Node.next` | `Node` | 4 | 24 | 20 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| **drop ConcurrentHashMap.Node.hash** | 8 | 24 | 0 | 24 | yes / no **flips** | Resize recomputes the hash code of every key; chain walks call equals without the cheap hash pre-check; tree bins are impossible (they order by hash). |
| drop ConcurrentHashMap.Node.key | - | - | - | - | - | Not droppable: the key is the element. |
| **drop ConcurrentHashMap.Node.val** | 8 | 24 | 0 | 24 | yes / no **flips** | The node becomes a set node: usable by a set, not by a map. |
| **drop ConcurrentHashMap.Node.next** | 8 | 24 | 0 | 24 | yes / no **flips** | No chaining: collisions need open addressing or another bucket structure (a different structure, not a patch). |

## `java.util.concurrent.ConcurrentHashMap$Traverser`

Instance size 48 bytes with the default header (4 bytes of padding), 40 bytes with compact headers (0 bytes of padding).
Header: 12 bytes default, 8 compact.

| Field | Type | Size (B) | Offset, default | Offset, compact |
|-------|------|---------:|----------------:|----------------:|
| `ConcurrentHashMap.Traverser.index` | `int` | 4 | 12 | 8 |
| `ConcurrentHashMap.Traverser.baseIndex` | `int` | 4 | 16 | 12 |
| `ConcurrentHashMap.Traverser.baseLimit` | `int` | 4 | 20 | 16 |
| `ConcurrentHashMap.Traverser.baseSize` | `int` | 4 | 24 | 20 |
| `ConcurrentHashMap.Traverser.tab` | `Node[]` | 4 | 28 | 24 |
| `ConcurrentHashMap.Traverser.next` | `Node` | 4 | 32 | 28 |
| `ConcurrentHashMap.Traverser.stack` | `TableStack` | 4 | 36 | 32 |
| `ConcurrentHashMap.Traverser.spare` | `TableStack` | 4 | 40 | 36 |

Changes (sizes after the change are computed; a - means the structure cannot do without the field, so no size is given):

| Change | Saved, default (B) | After, default (B) | Saved, compact (B) | After, compact (B) | Crosses a boundary (default / compact) | Restriction |
|--------|-------------------:|-------------------:|-------------------:|------------------:|---------------------------------------|-------------|
| narrow ConcurrentHashMap.Traverser.index to short | 0 | 48 | 0 | 40 | no / no | A short index limits traversal to a 32,767-slot table. |
| narrow ConcurrentHashMap.Traverser.baseIndex to short | 0 | 48 | 0 | 40 | no / no | A short index limits traversal to a 32,767-slot table. |
| narrow ConcurrentHashMap.Traverser.baseLimit to short | 0 | 48 | 0 | 40 | no / no | A short limit limits traversal to a 32,767-slot table. |
| narrow ConcurrentHashMap.Traverser.baseSize to short | 0 | 48 | 0 | 40 | no / no | A short size limits traversal to a 32,767-slot table. |
| drop ConcurrentHashMap.Traverser.tab | - | - | - | - | - | Not droppable: the table being walked. |
| drop ConcurrentHashMap.Traverser.next | - | - | - | - | - | Not droppable: the next node to return. |
| **drop ConcurrentHashMap.Traverser.stack** | 8 | 40 | 0 | 40 | yes / no **flips** | A traversal through forwarding nodes (during a resize) cannot save its place; it would restart. |
| **drop ConcurrentHashMap.Traverser.spare** | 8 | 40 | 0 | 40 | yes / no **flips** | Saved-state records are allocated on each forwarding step instead of recycled. |
| narrow ConcurrentHashMap.Traverser.index to short; narrow ConcurrentHashMap.Traverser.baseIndex to short; narrow ConcurrentHashMap.Traverser.baseLimit to short; narrow ConcurrentHashMap.Traverser.baseSize to short | 8 | 40 | 8 | 32 | yes / yes | All four traversal counters become shorts: a 32,767-slot table at most. |

## What this means for the code

- A field is worth narrowing only where the table shows a crossing under the header model the code will run with; under
  the other model the same work may buy nothing.
- Every crossing change with a variant name is listed as a candidate in [hidden decisions](hidden-decisions.md),
  together with the restriction it imposes.
