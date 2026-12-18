# 12 Views and spliterators

Up: [How it works](README.md). Previous: [11 Traverser and weak consistency](11-traverser-and-weak-consistency.md). Next: [13 Bulk operations](13-bulk-operations.md).

`keySet()`, `values()` and `entrySet()` are not collections that hold the mappings: they are small objects that hold the
map and nothing else, so every question asked of a view is answered by the map's table. The same table is walked by
every iterator and every spliterator (chapter 11). A spliterator is a traverser whose range of buckets can be halved,
which is what lets a parallel stream share one map between several threads without copying it. This chapter says what
each view does, what an entry is, how the spliterators split, and what their size estimate means.

## What it is

**The reader path.** Every view and every spliterator reads the same `table` as `get` does: a view calls the map's own
method, `get`, `containsKey`, `remove`, and a spliterator is a traverser, so it reads `table` once when it is created (a
volatile read), each slot with acquire ordering through `nodeAt`, and `next` and `value`, which are volatile (chapters
07 and 11). Nothing in this chapter adds a field that is read in another way.

### The views

`CollectionView` is a sealed abstract class with exactly three subclasses: `ConcurrentHashMapKeySetView` (the keys),
`ValuesView` (the values) and `EntrySetView` (the entries). The only state of a view is the final field `map`. The map
creates each view the first time it is asked and caches it in a field (`keySet`, `values`, `entrySet`), so a second call
returns the same object. The one exception is `keySet(V)`, which returns a new key set view each time.

![Class diagram. Classes: CollectionView (members: +map, +size(), +isEmpty(), +clear()); ConcurrentHashMapKeySetView (members: -value, +getMappedValue(), +add(key)); ValuesView (members: +add(value) throws); EntrySetView (members: +add(entry)). Inheritance: ConcurrentHashMapKeySetView extends CollectionView; ValuesView extends CollectionView; EntrySetView extends CollectionView.](figures/12-view-classes.svg)

What a view does is the map's work:

| Method | Key set view | Values view | Entry set view |
|--------|--------------|-------------|----------------|
| `size`, `isEmpty` | `map.size()`, `map.isEmpty()` | the same | the same |
| `clear` | `map.clear()` | the same | the same |
| `contains` | `map.containsKey(key)` | `map.containsValue(value)`, a full traversal | `map.get(key)`, then equal to the entry's value |
| `remove` | `map.remove(key) != null` | walks its iterator and calls `Iterator.remove` on the first equal value | `map.remove(key, value)` |
| `iterator` | `newKeyIterator()` | `newValueIterator()` | `newEntryIterator()` |
| `spliterator` | `newKeySpliterator()` | `newValueSpliterator()` | `newEntrySpliterator()` |
| `add` | `map.put(key, mapped value, true)`, only if there is a mapped value | throws `UnsupportedOperationException` | `map.put(key, value, false)` |

`size` and `isEmpty` are the map's, so under concurrent updates they are estimates (chapter [14](14-counting.md)).
`toArray` and `toString` iterate once, without a snapshot. `clear`, `removeAll` and `retainAll` are series of single
removals, not one atomic step: a reader that runs alongside can see some mappings gone and others not (chapter 10).

**Which view can add.** The key set view can add if it was made with a mapped value: `keySet(V)` and the static
`newKeySet` make one (`newKeySet` creates a new map and a key set view over it with `Boolean.TRUE` as the mapped value);
`getMappedValue` returns it. `add(key)` is then `put` with `onlyIfAbsent` true: it stores the mapped value only if the
key has no mapping and returns whether it did. The plain `keySet()` has no mapped value, so its `add` throws
`UnsupportedOperationException`: a key alone is not a mapping, and the view does not invent a value. The values view
cannot add at all, for the same reason in the other direction: a value alone has no key. The entry set view can, because
an entry has both: `add(entry)` is `put` of the key and value of the entry, and it replaces an existing value; it
returns true only when the key had no mapping.

**The entries.** An entry returned by an `EntryIterator` or the `forEach` of the entry set, or a spliterator, is a
`MapEntry`: the key and the value copied from the node at the moment the iterator reached it (the value is the volatile
`value` of that moment), and a reference to the map. It does not follow the map afterwards: if the mapping changes, the
entry still holds what it copied, and `equals` compares that snapshot. `setValue(newValue)` rejects null, remembers the
snapshot's value as the previous value, stores the new value in the entry, and writes through to the map with `put`, and
it returns the snapshot's previous value. It does not check that the mapping still exists: if another thread removed it,
the `put` creates it again, and the value it returns may not be the one the map had.

**The enumerations.** `keys()` and `elements()` return the same iterators as `keySet().iterator()` and
`values().iterator()`: `KeyIterator` and `ValueIterator` implement `Enumeration` as well, with `hasMoreElements` and
`nextElement` as other names for `hasNext` and `next`.

![Class diagram. Classes: Traverser (members: +advance(), +rangeStart(), +rangeEnd(), +canSplitRange(), +splitRange()); BaseIterator (members: +map, +remove()); KeyIterator; ValueIterator; EntryIterator; KeySpliterator (members: -estimate); ValueSpliterator (members: -estimate); EntrySpliterator (members: -estimate). Inheritance: BaseIterator extends Traverser; KeyIterator extends BaseIterator; ValueIterator extends BaseIterator; EntryIterator extends BaseIterator; KeySpliterator extends Traverser; ValueSpliterator extends Traverser; EntrySpliterator extends Traverser.](figures/12-traverser-classes.svg)

### The spliterators

A spliterator is created from the map: `newKeySpliterator`, `newValueSpliterator` and `newEntrySpliterator` read
`mappingCount()` as the estimate, then take `tableToWalk()`, and cover the whole range `[0, length)` of its buckets
(chapter 11). It walks with `advance()`: `tryAdvance` calls `advance()` once and hands the key, value or entry to the
callback, and `forEachRemaining` calls it until it returns null. The entry spliterator builds a `MapEntry` for each.

`trySplit` returns null when `canSplitRange` is false, which is when the range is down to one bucket. Otherwise
`splitRange` halves the range: this spliterator keeps the lower half, and the upper half, from the midpoint to the
former end, goes to a new spliterator of the same kind. The estimate is halved by integer division, and both the
original and the new spliterator get the halved number. The ranges are disjoint and together cover the range the
spliterator had.

The estimate is only an estimate. It starts as the mapping count at creation and is halved with the range, whatever the
mappings are doing: `estimateSize` returns the field and never counts again. It does not look at where the mappings are,
so on an uneven table it is wrong chunk by chunk, as the figure shows.

`characteristics` returns a constant: the key and entry spliterators report `DISTINCT`, `CONCURRENT` and `NONNULL`
(4353, the same `int` in both), and the value spliterator reports `CONCURRENT` and `NONNULL` (4352). Keys are distinct
and entries are distinct (they have distinct keys), but two keys can have equal values, so the values are not
`DISTINCT`. All three are `NONNULL`, because the map holds no null. All three are `CONCURRENT`: the source may be
modified during the traversal without the spliterator throwing, which is the weak consistency of chapter 11. They are
deliberately not `SIZED`: a `SIZED` spliterator promises that `estimateSize` is the exact number of elements, and an
estimate that was read before the walk, over a map that others are changing, cannot promise that. For the same reason
they are not `SUBSIZED`, and they report no order, no sort and no `IMMUTABLE`.

**What it means for a parallel stream.** A parallel stream over a view splits the spliterator and gives the parts to
worker threads. The work is divided by ranges of buckets, not by the number of elements: the first split gives one half
of the table to each side, whatever is in it. A table with its mappings bunched into a few buckets gives very uneven
chunks, and the halved estimate, which says the two halves are equal, does not tell it so. A range of one bucket cannot
be split further, so one bucket that holds a long chain or a tree bin is a unit of work that no split will divide.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `map` of a view | `AbstractJavaUtilConcurrentHashMap` | final | the constructor | once |
| `value` of a key set view (`getMappedValue`) | `V` | plain, private | the constructor, `readObject` | once; null for `keySet()` |
| `keySet`, `values`, `entrySet` of the map | the view types | plain, transient | the first call of each accessor | once per map; the view is the same afterwards |
| `estimate` of a spliterator | `long` | plain, private | the constructor and `trySplit` | at creation and at each split |
| range and position of a spliterator | `baseIndex`, `baseLimit`, `index`, `table` of `Traverser` | plain | `advance()`, `splitRange` | as in chapter 11 |
| `key`, `value`, `map` of a `MapEntry` | `K`, `V`, `AbstractJavaUtilConcurrentHashMap` | `key` and `map` final, `value` plain | the constructor; `setValue` | the copy at creation; `setValue` |

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `CHARACTERISTICS` | `KeySpliterator` | 4353 | `DISTINCT`, `CONCURRENT`, `NONNULL` as one `int` |
| `CHARACTERISTICS` | `EntrySpliterator` | 4353 | the same three |
| `CHARACTERISTICS` | `ValueSpliterator` | 4352 | `CONCURRENT`, `NONNULL` |

## Invariants

1. A view never holds a mapping and never copies: removing through a view removes from the map (`CollectionView`).
2. A view reads the table the map has now: every call goes to the map, or to a new iterator or spliterator of it
   (`CollectionView`, `newKeyIterator`, `newKeySpliterator`).
3. A split never overlaps and the ranges together cover the range that was split (`trySplit`, `splitRange`).
4. The estimate of a spliterator is halved with its range and never recounted (`trySplit`, `estimateSize`).
5. A range of one bucket is not split: `trySplit` returns null (`canSplitRange`).
6. An entry is a snapshot: its key and value do not change when the map does, and only `setValue` changes the entry's
   own value (`MapEntry`).
7. Only a view that has a value to store, the key set view with a mapped value, or both parts of a mapping, the entry
   set view, can add (`mappedValueForAdditions`, `ValuesView.add`).

## Figures

![A table of 64 slots holding 13 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Slot 1 holds a chain of 3 nodes in next order: key 1 (hash 1, value v1), then key 65 (hash 65, value v65), then key 129 (hash 129, value v129). Slot 2 holds one node: key 2 (hash 2, value v2). Empty slots: 3 to 63.](figures/lookup-shapes.svg)

All three views walk this same table. This is the map of chapter 07: a tree bin of nine in slot 0, a chain of three in
slot 1, one node in slot 2, empty slots after it. A key iterator over it yields the keys of the tree bin in the order of
its `first` list, 0, 64, ..., 512, then the three keys of slot 1, 1, 65 and 129, then the key of slot 2; a value
iterator yields the values in that same order, and an entry iterator the pairs. The views differ in what they hand out,
not in what they walk.

![At created: original rangeStart is 0, original rangeEnd is 16, original estimate is 11, split-off rangeStart is none, split-off rangeEnd is none, split-off estimate is none. At trySplit 1: original rangeStart is 0, original rangeEnd is 8, original estimate is 5, split-off rangeStart is 8, split-off rangeEnd is 16, split-off estimate is 5. At trySplit 2: original rangeStart is 0, original rangeEnd is 4, original estimate is 2, split-off rangeStart is 4, split-off rangeEnd is 8, split-off estimate is 2. At trySplit 3: original rangeStart is 0, original rangeEnd is 2, original estimate is 1, split-off rangeStart is 2, split-off rangeEnd is 4, split-off estimate is 1.](figures/spliterator-split.svg)

A key spliterator over a 16-slot map that holds the keys 0 to 10, one in each of the first eleven slots. It is created
with the range [0, 16) and the estimate 11, the mapping count. Each `trySplit` on it keeps the lower half and returns
the upper half: after the first the original has [0, 8) and the new one has [8, 16); after the second the original has
[0, 4) and the new one [4, 8); after the third the original has [0, 2) and the new one [2, 4). The estimates are halved
by integer division, 11 to 5, 5 to 2, 2 to 1, and each new spliterator gets the same number as the original has at that
moment: 5, 2 and 1. The estimate does not know where the keys are. The lower range [0, 2) carries the estimate 1, and it
holds the keys 0 and 1; the first split-off range [8, 16) carries 5, and it holds the keys 8, 9 and 10. A spliterator
whose range is one bucket returns null from `trySplit`, and the four final spliterators together return each of the keys
0 to 10 exactly once.

## Life

A view is created on first use and lives as long as its map: in `ObjectObjectConcurrentHashMap`
([source](../../collections/reference/j4work-collections-chm-readable/src/main/java/org/j4work/collections/chm/readable/ObjectObjectConcurrentHashMap.java),
the readable equivalent of the JDK's map, in the repository's module `j4work-collections-chm-readable`, not in the
published jars) it is cached in a field of the map and has no life of its own. `ViewlessConcurrentHashMap`, the sibling
on the same map layer, has no field for it: it builds a new view on every call, and the view lives as long as whoever
holds it. Two calls of `keySet()` then return equal but not identical sets (the same holds for `entrySet()`), and two
calls of `values()` return two distinct collections that are not equal either, since a collection has no `equals` of its
own; each view, kept or made later, shows the map as it is. A spliterator is created, split some number of times, and
consumed once; each split makes a new spliterator, and the original shrinks. Nothing is returned to a pool. An entry
lives as long as whoever holds it, and does not keep the mapping alive in the map: it holds a copy of the key and value,
and a reference to the map.

## Where the reference does it differently

The decisions are the JDK's. `CollectionView` is sealed, so the three views are a closed set. The iterators and
spliterators sit on `Traverser` and use its range accessors, `rangeStart`, `rangeEnd`, `canSplitRange` and `splitRange`
(chapter 11), instead of reading its fields; `trySplit` is therefore the same few lines in the three classes, with the
characteristics constant of each named once.

## What this means for the code

- Do not copy a view to be safe: it is not a copy, and a copy of it is a second iteration with the same weak
  consistency. Use it as a window on the map.
- `keySet().add(key)` throws; use `keySet(value)` or `newKeySet()` for a set that can be added to.
- `entry.setValue(v)` is a `put`: it can re-create a mapping that was removed. Do not use it as a compare-and-set.
- Iterators and spliterators walk through `Traverser`, so a clear under the shrink-on-clear policy does not disturb
  them: a bucket the clear has reached reads as empty, and no mapping is returned twice (chapter 11).
- Do not rely on the estimate of a spliterator to balance work; it is the mapping count halved at each split.
- A new view or spliterator must use `Traverser` for its walk and its range, and must not report `SIZED`.

## Check yourself

1. Which view can `add`, and why can the others not?
2. What does `entrySet().iterator().next().setValue(v)` do to the map?
3. How does a spliterator split, and what is its estimate after two splits?
4. Which characteristics are reported, and which are deliberately not?
5. What does `keys()` return?
6. Why does a view never need to be copied, and what does `values().remove(value)` remove?
7. What does a parallel stream over a map divide, and what can go wrong with it?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [11 Traverser and weak consistency](11-traverser-and-weak-consistency.md). Next: [13 Bulk operations](13-bulk-operations.md).
