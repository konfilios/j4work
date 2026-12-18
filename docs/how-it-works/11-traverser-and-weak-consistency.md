# 11 Traverser and weak consistency

Up: [How it works](README.md). Previous: [10 Remove and clear](10-remove-and-clear.md). Next: [12 Views and spliterators](12-views-and-spliterators.md).

An iteration over the map is a `Traverser`: one object that walks the table bucket by bucket, follows each chain, and
holds exactly one node in advance. It takes no lock, allocates nothing per element, and never fails because the map
changed. What it promises in return is weaker than a snapshot: it returns each mapping at most once, in no order the
program can rely on, and a mapping that is added or removed while it runs may or may not be returned. This chapter says
what the traverser is, how `advance()` moves, and what exactly "weakly consistent" means in terms of the fields it
reads.

## What it is

A `Traverser` belongs to one iteration. `KeyIterator`, `ValueIterator` and `EntryIterator` extend it through
`BaseIterator`, and the three spliterators extend it directly (chapter 12). The map creates one from `tableToWalk()`,
which is the current table, or the table with no buckets while the map has none, so an iterator on an empty map needs no
special case: its first `advance()` finds nothing to read and ends.

**The reader path.** An iteration reads the field `table` once, when it is created (`tableToWalk`), and keeps that array
as the table it started on. It reads each slot with acquire ordering through `nodeAt` (chapter 01), and walks `next` and
reads `value`, which are volatile, exactly as `get` does (chapter 07). A tree bin is not entered: the traverser reads
the volatile `first` of the `TreeBin` and walks the list form through `next`, so it never takes the tree lock and never
waits for a tree writer (chapters 06 and 08). The only thing it reads that a `get` does not read is a forwarding node:
that tells it a resize is moving this bucket, and it follows the node to the next table. So the order of reads that
finds an element is: first `table` (volatile, once, at creation), then a slot of it (acquire, through `nodeAt`), then
`next` and `value` of the nodes (volatile).

The traverser keeps its own position in plain fields, because an iterator is for one thread at a time:

- `table` is the table it is reading now. It starts as the initial table and changes only while a forwarding node is
  followed.
- `nextNode` is the node that is already found and not yet returned: the prefetched node. The iterator is exhausted
  exactly when it is null.
- `index` is the bucket of `table` to read next, and `baseIndex` is the bucket of the initial table the walk has
  reached. `baseLimit` is the end of the range, and `baseSize` the length of the initial table, which never changes.
- `savedStates` is a stack of `TableStack` entries, one for each table the traverser left through a forwarding node, and
  `spareStates` is the list of entries it has popped and keeps for reuse.

### What `advance()` does

`advance()` returns the next node and also leaves it in `nextNode`. It first steps along the bin it is in,
`nextNode.next`. Only when that bin has no more nodes does it look for the next bin, in this order:

1. `isExhausted`: nothing is left when `baseIndex` has reached `baseLimit`, or when `index` is outside the table that is
   being read. The answer is then null.
2. It reads the head of the bin with `nodeAt(table, index)`. If it is a `ForwardingNode`, the bucket moved: the
   traverser sets `table` to the `nextTable` of the forwarding node, saves the table it left, its `index` and its length
   with `pushState`, and reads the SAME `index` of the next table.
3. `firstNodeOfBin` turns the head into the first node to return. A chain head is itself that node; a `TreeBin` gives
   its `first`, the head of the list form; anything else, which can only be a reservation node, gives nothing, because
   the key is being computed and is not yet in the map (chapter 09).
4. The traverser moves on, so that the next `advance()` starts at the right place. If a state is saved, `recoverState`
   does it; otherwise `moveToNextBin`. If the bin gave no node, the loop starts again from the new position.

![Flowchart, top to bottom. Nodes: start: advance(): node = nextNode.next, the rest of the bin; have: node is null? (a question); done: nextNode = node, return it; exhausted: isExhausted: baseIndex at baseLimit, or index outside the table? (a question); finish: nextNode = null, return null; head: head = nodeAt(table, index); forwarding: head is a forwarding node? (a question); push: table = nextTable, pushState, read the same index; first: node = firstNodeOfBin(head): chain head, TreeBin.first, or null; saved: a state is saved? (a question); recover: recoverState: index += state.length, pop while outside; move: moveToNextBin: index += baseSize, baseIndex++ when it leaves the table. Edges: start to have; have to done (no); have to exhausted (yes); exhausted to finish (yes); exhausted to head (no); head to forwarding; forwarding to push (yes); push to exhausted; forwarding to first (no); first to saved; saved to recover (yes); saved to move (no); recover to have; move to have.](figures/11-traverser-advance-steps.svg)

**The order of the bins.** `moveToNextBin` does not add 1 to `index`; it adds `baseSize`, the length of the table the
walk started on. In a table of that length this always leaves the table, so `baseIndex` grows by one and `index` is set
to it: plain ascending slot order. The difference shows only after a resize. Say the walk started on 16 slots and the
bucket 3 has moved to a table of 32. The head of bucket 3 is a forwarding node, so the traverser reads bucket 3 of the
32-slot table, and then `recoverState` adds the saved length, 16, and reads bucket 19, the other half of the split bin
(chapter 05). Only then does it pop back to the 16-slot table and go on with bucket 4. So `index += baseSize` is what
makes the walk visit the two halves of a split bucket together, before it goes on to the next old bucket, and that is
why a mapping is visited at most once even while a resize moves bins underneath: every mapping of the old bucket 3 is in
one of exactly two buckets of the new table, and the walk reads both of them, once, and then never returns to them.

`recoverState` pops the stack one level at a time. After a bucket read in a table reached through a forwarding node, it
adds the saved length to `index`; if the result is still inside the current table, that is the upper half and the walk
stays; if it is outside, the level is popped: `table`, `index` and the length are restored from it, the entry goes to
`spareStates`, and the check is made again at the level below. When no level is left it calls `moveToNextBin`. When an
entry is popped its `table` is set to the table with no buckets, so a table that a resize has finished with is not kept
alive by the spare entries. A deeper stack happens when the walk meets a forwarding node inside a table it reached
through one, which is what two resizes behind the walk look like.

![State diagram, top to bottom. States: Start: Start table, savedStates is null, the walk is plain ascending slot order; One: One level, savedStates holds the table left through one forwarding node; Two: Two levels, the same bucket of the next table was a forwarding node too. Transitions: the start to Start; Start to One (the head of a bucket is a forwarding node, pushState); One to One (index + length is still inside the table, the upper half of the split bin is read); One to Two (the bucket of the next table is a forwarding node too, pushState); Two to One (index + length ran past the table, the top state is popped); One to Start (index + length ran past the table and no state is left, moveToNextBin); Start to the end (isExhausted).](figures/11-traverser-saved-states.svg)

What the generator cannot draw: a traverser that crosses a forwarding node, because that needs two tables alive at the
same time, and the saved-states stack in use. The two diagrams above are hand-drawn for that reason. Everything on the
single table, which is what the figures below show, is read from a real iterator.

**The iterators.** `BaseIterator` extends `Traverser` and calls `advance()` in its constructor, so a new iterator is
already standing one node ahead: `hasNext` is `nextNode != null`. `next()` (in `KeyIterator`, `ValueIterator` and
`EntryIterator`) returns the key, value or entry of the prefetched node, remembers the node as `lastReturned` and calls
`advance()` again to prefetch the next one. The key of a node is final, so the key it returns is the key that was
prefetched. The value is read from the node when `next()` is called, as the volatile `value` of that moment, and an
`EntryIterator` copies key and value into a new `MapEntry` then (chapter 12). `remove()` needs a preceding `next()`, and
what it calls is `map.remove(key)` of the key it last returned: a removal by key through the normal path of chapter 10,
not an unlinking of the node the iterator holds. If another thread has removed or replaced the mapping meanwhile, it
removes whatever is under that key now.

## Weak consistency

The guarantee is written once on `ObjectObjectConcurrentHashMap`
([source](../../collections/reference/j4work-collections-chm-readable/src/main/java/org/j4work/collections/chm/readable/ObjectObjectConcurrentHashMap.java),
the readable equivalent of the JDK's map, in the repository's module `j4work-collections-chm-readable`, not in the
published jars) and every iterator and spliterator of the library repeats it. The class description says: "Iterators,
Spliterators and Enumerations return elements reflecting the state of the hash table at some point at or since the
creation of the iterator/enumeration. They do not throw ConcurrentModificationException. However, iterators are designed
to be used by only one thread at a time." The `Traverser` description adds the part that concerns additions: it "may
miss a node added to a bucket after that bucket was visited, which the consistency guarantees allow", and it never
returns a node twice. In terms of the fields of this chapter:

- **No `ConcurrentModificationException` exists.** There is no modification count and nothing to compare it with. The
  traverser reads `table`, a slot, `next` and `value`, each with the ordering of chapter 07, and a read cannot fail
  because a writer changed what it reads next. Nothing in the iteration code can throw it.
- **Each mapping at most once.** A node is returned from `nextNode` only once, because the position only moves forward
  (`baseIndex` only grows), and the stride of `index += baseSize` reads the two halves of a split bucket together, once
  each.
- **A change may or may not be seen.** The traverser reads a bucket at the moment it gets there. A mapping added to a
  bucket that was already passed is missed; one added to a bucket not yet reached is seen. A mapping removed from a
  bucket that was already passed was returned already; one removed before the traverser gets there is not seen. What
  decides it is only where the traverser stood, the next two figures show exactly this.
- **A cleared bucket is skipped, not followed.** A traverser assumes that a forwarding node leads to a longer table:
  it reads the same index there and then the index one old-table-length higher. A clear under the shrink-on-clear
  policy (chapter 05) leaves forwarding nodes to a short table, where that index is out of range and where many old
  buckets share one bucket, so following them would end the walk early or return mappings twice. A forwarding node
  whose table is shorter than the table it stands in therefore reads as an empty bucket, and the traverser moves on in
  the table it is in. A walk that began before the clear still reads every bucket not yet cleared, returns nothing
  twice, and does not return mappings put into the short table after the clear reached their bucket, which weak
  consistency allows. The test is one comparison of two lengths inside the branch that already handles a forwarding
  node, so an ordinary bucket takes the path it took.
- **A removed node keeps its `next`.** Unlinking changes the `next` of the predecessor and never that of the removed
  node (chapter 10), so a traverser that stands on a node when it is removed carries on down the chain. This is why the
  prefetched node is still returned after its mapping is gone.
- **The value is the volatile `value` at the moment it is read**, in `next()`, not at the moment the node was
  prefetched.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `table` | `HashNode[]` | plain, private | the traverser | starts as the initial table; follows a forwarding node and is restored by `recoverState` |
| `nextNode` | `ElementNode` | plain, protected | `advance()` | every step; null once the walk has ended |
| `index` | `int` | plain | `advance()`, `recoverState`, `moveToNextBin` | the bucket of `table` to read next |
| `baseIndex` | `int` | plain, private | `moveToNextBin`; `splitRange` reads it | the bucket of the initial table the walk has reached; only grows |
| `baseLimit` | `int` | plain, private | the constructor and `splitRange` | the end of the range; only falls |
| `baseSize` | `int` | final | the constructor | the length of the initial table |
| `savedStates` | `TableStack` | plain | `pushState`, `recoverState` | one entry per forwarding node followed and not yet recovered |
| `spareStates` | `TableStack` | plain | `pushState`, `recoverState` | popped entries kept for reuse |

The fields of `TableStack` are `length` and `index` (of the table that was left), `table`, and `next` (the entry below,
or in the spare list). All of them are plain: a state belongs to one traversal.

What the traverser reads of the map is not plain. It reads `table` (volatile) when it starts, every slot with acquire
ordering (`nodeAt`), and `next`, `value` and the `first` of a tree bin, which are volatile, as in chapter 07.

## Invariants

1. A mapping is returned at most once by one traverser (`baseIndex` only grows; `index += baseSize` in `moveToNextBin`).
2. A traverser takes no lock and never waits: it reads with acquire and volatile reads only, and it walks a tree bin
   through the list `first`, never through the tree or its lock (`firstNodeOfBin`).
3. The traverser allocates nothing per element: the only allocation is a `TableStack` when a forwarding node is first
   met, and popped entries are recycled through `spareStates` (`pushState`, `recoverState`).
4. A tree bin is iterated as its list: the order of the `first` list, not key order and not tree order
   (`firstNodeOfBin`).
5. A reservation yields nothing (`firstNodeOfBin`), and a forwarding node is followed, never returned (`advance`),
   unless it leads to a table shorter than the one it stands in: that marks a cleared bucket (`isClearedBucket`), which
   reads as an empty one and is not followed.
6. `nextNode` is null exactly when the walk has ended (`advance`; `BaseIterator.hasNext`).
7. `Iterator.remove` removes by key through the map, never by unlinking the node held (`BaseIterator.remove`).

## Figures

![At created: index is 4, baseIndex is 4, nextNode key is 3. At next() -> 3: index is 4, baseIndex is 4, nextNode key is 19. At next() -> 19: index is 6, baseIndex is 6, nextNode key is 5. At next() -> 5: index is 10, baseIndex is 10, nextNode key is 9. At next() -> 9: index is 16, baseIndex is 16, nextNode key is none.](figures/traverser-order.svg)

A default map with the keys put in the order 9, 3, 19, 5: the slot 3 holds the chain 3, 19, and the slots 5 and 9 one
node each. The put order differs from the yield order on purpose. The iterator yields 3, 19, 5, 9: the buckets in
ascending slot order, and a chain in `next` order. What it yields says nothing about when the keys were put. The figure
shows an iterator after its creation and after each `next()`. A new iterator has already looked ahead: `nextNode` is 3,
and `index` and `baseIndex` are 4, because `index` is one past the bucket just read, slot 3, and in a table of the
initial length the two are always equal. The first `next()` returns 3 and prefetches 19, which is in the same bucket, so
the position does not move: still 4. The second returns 19 and prefetches 5, so the walk reads slot 4 and slot 5, and
the index is 6. The third returns 5 and prefetches 9: index 10. The fourth returns 9; nothing is left, and the walk has
read slots 10 to 15 and ended: `baseIndex` is 16, the end of the table, and `nextNode` is none.

![At created: index is 1, baseIndex is 1, nextNode key is 576. At -> 576: index is 1, baseIndex is 1, nextNode key is 0. At -> 0: index is 1, baseIndex is 1, nextNode key is 64. At -> 64: index is 1, baseIndex is 1, nextNode key is 128. At -> 128: index is 1, baseIndex is 1, nextNode key is 192. At -> 192: index is 1, baseIndex is 1, nextNode key is 256. At -> 256: index is 1, baseIndex is 1, nextNode key is 320. At -> 320: index is 1, baseIndex is 1, nextNode key is 384. At -> 384: index is 1, baseIndex is 1, nextNode key is 448. At -> 448: index is 1, baseIndex is 1, nextNode key is 512. At -> 512: index is 64, baseIndex is 64, nextNode key is none.](figures/traverser-tree-bin.svg)

The tree bin of chapter 08: ten keys in slot 0 of a 64-slot table, key 576 the last one put. The iterator yields 576, 0,
64, ..., 512. That is the order of the `first` list: chapter 08 shows that a new tree node is linked at the front of the
list, so the newest key comes first, and the rest follows in the order the nine keys were put. It is not key order and
not the order of the tree. Both `index` and `baseIndex` stay at 1 for the whole bin, because the traverser is still
inside the list of slot 0: it has read slot 0 once, and the next bucket to read is slot 1. Only the last `next()` moves
them: after 512 the walk reads the sixty-three empty slots and ends, at 64. The tree, its root and its lock state are
not touched by any of this.

![At created: index is 4, baseIndex is 4, nextNode key is 3. At next() -> 3: index is 4, baseIndex is 4, nextNode key is 19. At map.remove(19): index is 4, baseIndex is 4, nextNode key is 19. At next() -> 19: index is 4, baseIndex is 4, nextNode key is 35. At next() -> 35: index is 16, baseIndex is 16, nextNode key is none. At exhausted: index is 16, baseIndex is 16, nextNode key is none.](figures/iterator-prefetch.svg)

What the generated run shows of weak consistency, first run. The chain 3, 19, 35 is in slot 3. The iterator is created
and prefetches 3. `next()` returns 3 and prefetches 19. Then the MAP, not the iterator, removes 19. The next `next()`
still returns 19, because `nextNode` already pointed at that node, and the removed node kept its `next`, so the iterator
prefetches 35 through it. The following `next()` returns 35, and then the iterator is exhausted: 3, 19, 35. And
`map.get(19)` is null after the remove, so the iterator returned a key that the map no longer holds.

![At created: index is 4, baseIndex is 4, nextNode key is 3. At next() -> 3: index is 4, baseIndex is 4, nextNode key is 19. At map.remove(35): index is 4, baseIndex is 4, nextNode key is 19. At next() -> 19: index is 16, baseIndex is 16, nextNode key is none. At exhausted: index is 16, baseIndex is 16, nextNode key is none.](figures/iterator-prefetch-miss.svg)

Second run, same chain. The iterator is created, `next()` returns 3 and prefetches 19, and now the map removes 35, which
the iterator has not prefetched. The iterator returns 19, finds no node after it, and is exhausted: 3, 19. The key 35 is
never returned, and `map.get(35)` is null, as in the first run. The two runs do the same thing to the map, a removal of
a key of the same chain, and differ only in where the traverser stood: a removed key is returned when the traverser had
already found it, and not returned when it had not. Nothing else decides it, and that is the whole of weak consistency
for a removal.

Step through this in the [interactive player](interactive/index.html).

## Life

A traverser lives from the creation of the iterator to its last `advance()`: it is not reset or reused. It starts one
node ahead, moves forward only, and ends when `nextNode` is null; after that it is a small object nobody references.
While it is alive it holds the initial table through `baseSize` and `table`, so a resize does not free that table until
the traverser has left it (`recoverState` clears the reference it popped). An iterator that is not finished keeps one
table and at most one `TableStack` per forwarding hop alive, and nothing else.

## Where the reference does it differently

The decisions are the JDK's. `advance` is split into named steps: `isExhausted`, `firstNodeOfBin`, `moveToNextBin`,
`pushState` and `recoverState`, where upstream has one loop with the same cases inline. The range accessors,
`rangeStart`, `rangeEnd`, `canSplitRange` and `splitRange`, are public methods here, because the spliterators of the map
and the bulk tasks live in other packages and may not read the fields; upstream reads them directly.

## What this means for the code

- Never rely on an order. The order is slot order and chain order and changes with the table length and with the order
  of the puts within a chain.
- Do not size, count or snapshot through an iterator: it is not a snapshot, and two iterations over the same map can
  return different mappings if the map changes between or during them.
- A mapping removed while you iterate can still arrive, once, if the iterator had already found it. Code that must not
  act on a removed mapping has to check the map when it acts (`get`, or `computeIfPresent`), not trust the iterator.
- A new kind of iterator or spliterator extends `Traverser`, moves only through `advance()`, and narrows its range only
  through `splitRange()`. It must treat what `advance()` returns as read-only.
- `Iterator.remove` is a removal by key: it can remove a mapping that has been replaced since, and it does not tell you.

## Check yourself

1. In what order does a traverser visit the bins of a table, and why does `moveToNextBin` add `baseSize` to `index`
   instead of 1?
2. What does the traverser do at a forwarding node, and why does it read the same `index` of the next table first?
3. What does it yield for a tree bin, and does it take the tree lock?
4. A key is removed from the map after the iterator has prefetched it. Is it returned? And a key removed before the
   iterator reached it?
5. Why does no `ConcurrentModificationException` exist in this iteration?
6. What does `Iterator.remove` actually call?
7. What is `TableStack` for, and how does the traverser avoid allocating one on every hop?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [10 Remove and clear](10-remove-and-clear.md). Next: [12 Views and spliterators](12-views-and-spliterators.md).
