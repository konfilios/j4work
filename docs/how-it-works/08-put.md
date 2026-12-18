# 08 Put

Up: [How it works](README.md). Previous: [07 Get](07-get.md). Next: [09 Compute and reservation](09-compute-and-reservation.md).

A `put` has two ways in, and the table decides which. A slot that is empty is filled by one compare-and-set, with no
lock: the node is built first and published by the write that wins. A slot that holds something is changed under the
monitor of its first node, the bucket lock. Whichever way it went, the put ends outside any lock: the count is updated,
and a bucket that has grown long is turned into a tree or the table is grown.

## What it is

`ViewlessConcurrentHashMap.put(key, value)` and `putIfAbsent(key, value)` are the same method, `put(key, value,
onlyIfAbsent)`, with the flag false and true. It is a loop. Each pass reads the slot of the key in the table it has, and
ends in one of six ways.

**The reader path.** A put finds the place to write the way a reader finds an element. It reads the volatile field
`table` once per attempt and keeps it in a local variable, reads the slot with acquire ordering through `nodeAt`
(chapter 01), and then reads `hash` (final), `next` and `value` (volatile) of the nodes it walks. What is different is
what it does with what it found: a reader returns it, a writer changes it, and a writer that changes a bucket first
locks the first node and then checks that the node is still the first node of the slot.

![Flowchart, top to bottom. Nodes: start: put(key, value, onlyIfAbsent): hash = spreadHash(key.hashCode()); read table once; alloc: table null or empty? (a question); init: initTable (chapter 05), read the table again; slot: first = nodeAt(table, index); empty: first is null? (a question); cas: CAS null to a new MapNode, no lock; count0: addCount(1, EMPTY_BIN_LENGTH), return null; forwarding: first is a forwarding node? (a question); help: helpTransfer, continue with the table it returns; peek: onlyIfAbsent and the first node has the key? (a question); present: return the value, no lock; lock: synchronized (first), putInBin; same: first still the first node of the slot? (a question); dispatch: kind of first (a question); list: MapListBin.put: replace in place or append at the end; tree: MapTreeBinOps.put: putTreeVal; reject: rejectReservation throws; finish: after the lock: finishInsertion; treeify: treeifyBin if binLength is at least TREEIFY_THRESHOLD; count: addCount(sizeDelta, binLength) if sizeDelta is not 0, return the previous value. Edges: start to alloc; alloc to init (yes); init to alloc; alloc to slot (no); slot to empty; empty to cas (yes); cas to count0 (won); cas to alloc (lost); empty to forwarding (no); forwarding to help (yes); help to alloc; forwarding to peek (no); peek to present (yes); peek to lock (no); lock to same; same to alloc (no: null BinUpdate); same to dispatch (yes); dispatch to list (map node); dispatch to tree (tree bin); dispatch to reject (reservation); list to finish; tree to finish; finish to treeify; treeify to count.](figures/08-put-steps.svg)

The six ways a pass can end:

- **The table is not allocated.** `isUnallocated` is true, `initTable` allocates it (chapter 05), and the loop starts
  again.
- **The slot is empty.** `compareAndSetNodeAt` tries to install a new `MapNode` in place of null. If it wins, the
  mapping is published and no lock was ever taken; the put then calls `addCount(1, EMPTY_BIN_LENGTH)` and returns null.
  If it loses, another thread filled the slot a moment ago, and the loop starts again and now finds a node.
- **The slot holds a forwarding node.** The bucket has moved. `helpTransfer` joins the resize and returns the table to
  continue on (chapter 05).
- **`putIfAbsent` and the first node has the key.** `valueIfFirstNodeHasKey` compares the hash and the key of the head
  without a lock, and the put returns the present value. Only the head is looked at; a key deeper in the chain is found
  by the locked walk below.
- **The bucket is changed under its lock.** `putInBin` does `synchronized (first)` and then checks that
  `first.isSameNodeAs(nodeAt(table, index))`. A `null` answer means the slot was changed between the read and the lock
  (the first node was removed, the chain became a tree, or a resize forwarded the bucket) and the put reads the table
  again. Otherwise it dispatches on the kind of the head:
  - a map node: `MapListBin.put` walks the chain from the head. If a node has the key, its `value` is replaced in place,
    or left if the flag says only if absent. If not, a new `MapNode` is appended at the END of the chain, through the
    `next` of the last node. It counts the nodes it walked in `visited`;
  - a tree bin: `MapTreeBinOps.put` calls `TreeBin.putTreeVal`, described below;
  - a reservation node: `rejectReservation` throws `IllegalStateException`, because only the thread that is computing
    into this bucket can see one here (chapter 09).
- **After the lock.** The put has left the `synchronized` block and now calls `finishInsertion(table, index, update)`.
  It treeifies if `update.binLength()` is at least `treeifyThreshold` (8,
  chapter 06) and, if `sizeDelta` is not 0, calls `addCount(sizeDelta, binLength)`, which may start a resize (chapters
  03, 04 and 05). Nothing that can block or run long is done while the bucket lock is held.

**`BinUpdate`.** The bucket code runs under a lock and cannot do the finishing there, so it returns a record with three
facts, and the put reads them after the lock is released. `result` is what the call returns to the user: the previous
value, or null. `sizeDelta` is the change of the number of mappings, -1, 0 or +1; `addCount` consumes it. `binLength` is
the number of nodes the update walked (`visited`), for a tree bin the constant `BinUpdate.TREE_BIN_LENGTH` (2), and
`finishInsertion` consumes it to decide on `treeifyBin` and on the resize check. A `null` where a `BinUpdate` is
expected is a different thing: it says that the bucket lock found a changed slot, and the caller retries from the table.

**The tree bin.** The bucket lock of a tree bin is the monitor of the `TreeBin` itself, taken by `synchronized (first)`
like any other; it excludes other writers. The tree has a second lock, the root lock, which is the word `lockState`. It
excludes readers, and it is taken only around the part of an insertion that rotates nodes. `putTreeVal` first descends
and either finds the key, which replaces the value as in a chain, or links the new node in `linkNewNode`. That method
puts the new node at the FRONT of the `first` list, ahead of the old first node, and as a leaf of the tree. If the
parent is black the leaf is simply red and nothing else is needed, so the root lock is not taken. If the parent is red
the tree must be rebalanced, and `lockRoot` takes the lock: a compare-and-set of `lockState` from `UNLOCKED` to
`WRITER`. If readers are inside the tree the compare-and-set fails and `contendedLock` loops: it sets `WAITER` in the
word, registers the thread in `waiter` and parks; the last reader to leave unparks it (chapter 07), and it takes the
lock. `balanceInsertion` runs, and `unlockRoot` stores `UNLOCKED`. A reader that arrives while the lock is held or
awaited does not wait; it scans the `first` list, which is complete throughout.

![State diagram, top to bottom. States: Free: Free, lockState is 0; Inside: Readers inside, lockState counts READER (4) for each of them; Waiting: Waiting, WAITER (2) is set, this writer is registered in waiter and parked; Held: Held, WRITER (1) is set, this writer rebalances. Transitions: the start to Free; Free to Held (lockRoot, compare-and-set UNLOCKED to WRITER); Inside to Waiting (contendedLock sets WAITER, registers as waiter, parks); Waiting to Held (the last reader out unparks the waiter, which sets WRITER); Held to Free (unlockRoot stores UNLOCKED).](figures/08-tree-bin-write-lock-states.svg)

The diagram is the lock word as the writer sees it. A writer is always alone here, because the bucket lock already
excludes the other writers; the only thing it can wait for is readers. The readers' side of the same word is chapter 07.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| a slot, `table[i]` | `HashNode` | element of an array, `TableAccess` | `compareAndSetNodeAt` for an empty slot; `setNodeAt` under the lock | an insertion into an empty slot; a change of the first node |
| `next` of a node | `ElementNode` | volatile | the thread that holds the bucket lock | a node is appended at the end of a chain |
| `value` of a map node | `V` | volatile | the thread that holds the bucket lock | a put of a key that is present |
| `first` of a tree bin | `TreeNode` | volatile | the thread that holds the bucket lock, in `linkNewNode` | a new node is linked at the front of the list form |
| `root` of a tree bin | `TreeNode` | plain | the thread that holds the root lock | a rebalance after an insertion |
| `lockState` of a tree bin | `int` | volatile | `lockRoot`, `contendedLock`, `unlockRoot`; readers by `getAndAdd` | the root lock is taken or released |
| `waiter` of a tree bin | `Thread` | volatile | a writer that must wait for the readers | a writer parks, then clears it |

The record that carries the outcome of an update out of the locked block:

| Component | Type | Written by | Consumed by |
|-----------|------|------------|-------------|
| `result` | the value type | `MapListBin.put`, `MapTreeBinOps.put` | the caller of `put` |
| `sizeDelta` | `int` | the bucket code: 0 for a replace, +1 for an insertion | `addCount`, through `finishInsertion` |
| `binLength` | `int` | the bucket code: nodes walked, or `TREE_BIN_LENGTH` | `finishInsertion`: `treeifyBin`, then `addCount`'s resize check |

## Invariants

1. A new node is published to an empty slot by one compare-and-set; a put into an empty slot takes no lock (`put`,
   `compareAndSetNodeAt`).
2. A bucket is changed only by a thread that holds the monitor of its first node and has checked, under that monitor,
   that the node is still the first node of the slot (`putInBin`, `isSameNodeAs`).
3. A new node is appended at the end of a chain, and the nodes already there are not moved (`MapListBin.put`).
4. A new node is linked at the front of the `first` list of a tree bin, so that list is not in the order of the keys
   (`TreeBin.linkNewNode`).
5. The root lock is held only while nodes are rotated, and readers never wait for it (`lockRoot`, `unlockRoot`,
   `TreeBin.find`).
6. The bucket lock is released before the count is updated and before a bucket is treeified (`finishInsertion` is called
   after `putInBin` returns).
7. `sizeDelta` is exactly the change in the number of mappings: 0 for a replace and +1 for an insertion (`BinUpdate`).

## Figures

![A table of 16 slots holding 9 mappings. Slot 0 holds one node: key 0 (hash 0, value v0). Slot 2 holds one node: key 2 (hash 2, value v2). Slot 5 holds a chain of 3 nodes in next order: key 5 (hash 5, value v5), then key 21 (hash 21, value v21), then key 37 (hash 37, value v37). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 9 holds one node: key 9 (hash 9, value v9). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Empty slots: 1, 3 to 4, 6, 8, 10 to 11, 13, 15.](figures/put-empty-slot-before.svg)

The sparse table of chapter 01: 16 slots, nine mappings, slot 4 empty. The put of the key 4 will hash to the empty slot.

![A table of 16 slots holding 10 mappings. Slot 0 holds one node: key 0 (hash 0, value v0). Slot 2 holds one node: key 2 (hash 2, value v2). Slot 4 holds one node: key 4 (hash 4, value v4). Slot 5 holds a chain of 3 nodes in next order: key 5 (hash 5, value v5), then key 21 (hash 21, value v21), then key 37 (hash 37, value v37). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 9 holds one node: key 9 (hash 9, value v9). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Empty slots: 1, 3, 6, 8, 10 to 11, 13, 15.](figures/put-empty-slot-after.svg)

Slot 4 holds one node and there are ten mappings. The put read the slot, found null, built a `MapNode` and published it
with one compare-and-set. No lock was taken, so no other thread was ever excluded. What still had to happen after the
write is the count: `addCount(1, EMPTY_BIN_LENGTH)` follows the compare-and-set, outside any lock.

![A table of 16 slots holding 2 mappings. Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19). Empty slots: 0 to 2, 4 to 15.](figures/put-chain-append-before.svg)

A default map with two keys, 3 and 19, that both land in slot 3 (they are 3 modulo 16): a chain of two.

![A table of 16 slots holding 3 mappings. Slot 3 holds a chain of 3 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19), then key 35 (hash 35, value v35). Empty slots: 0 to 2, 4 to 15.](figures/put-chain-append-after.svg)

After the put of the key 35, which is also 3 modulo 16, the chain is 3, 19, 35. The put read slot 3 and found a node, so
it locked that node, 3, checked that it was still first, and `MapListBin.put` walked the chain with `visited` as the
count: it compared 3, then 19, found no match, and set the `next` of the last node, 19, to the new node. The new node is
LAST, not first, and the nodes already in the chain are untouched, so a reader that stands on 19 sees the new node by
reading `next`. The put returns null, `sizeDelta` is +1 and `binLength` is 2, far from the threshold.

![A table of 64 slots holding 9 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Empty slots: 1 to 63.](figures/put-tree-insert-before.svg)

The tree bin of nine in slot 0 of a table of 64 slots, as in chapter 06. In the tree, 448 is black, and its children 384
and 512 are both red. The new key 576 will go to the right of 512.

![A table of 64 slots holding 10 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is black, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is black, left child 256, right child 448; key 384 is black, left child none, right child none; key 448 is red, left child 384, right child 512; key 512 is black, left child none, right child 576; key 576 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 576, 0, 64, 128, 192, 256, 320, 384, 448, 512. Empty slots: 1 to 63.](figures/put-tree-insert-after.svg)

After the put of the key 576 the bin is a tree bin of ten, still a tree bin and still 64 slots: the count, ten, is far
below the resize threshold of 48. The put found the `TreeBin` in the slot, locked it, and `putTreeVal` linked a new red
leaf under 512. The parent was red, so the tree had to be rebalanced: `lockRoot` took the root lock for the rotation,
and the figure shows its result. 384 and 512 are black now, 448 is red, and the root is still 192. Read the key order
under "the nodes are also linked through next": 576 comes FIRST, before 0. A new node is put at the front of the `first`
list, not at the end as in a chain, so the list form is in no key order, and a reader that scans it must look at every
node.

## Life

A put has no state that outlives its call, but the slot it writes goes through the same shapes as ever: empty, a chain
by the first put, a tree bin after a chain of 8 nodes is exceeded. The loop never keeps what it read: after a lost
compare-and-set, a changed head or a forwarding node it reads the slot of the key in the table again, and if the table
changed, in the new one.

## Where the reference does it differently

The decisions are the JDK's; the form is not. In the JDK, `putVal` is one method of about a hundred lines that mutates
local variables (`binCount`, `oldVal`) inside the `synchronized` block and tests the kind of the head with `fh >= 0`.
Here the bucket code lives in `MapListBin` and `MapTreeBinOps` and returns a `BinUpdate`, so the locked block is
`putInBin` and the loop only reads a record. `finishInsertion` is the one place that treeifies and counts, for the map
and for the set. The peek of `putIfAbsent` is named `valueIfFirstNodeHasKey`. The root lock is named in `lockRoot`,
`contendedLock` and `unlockRoot`, and its bits in `TreeBinLockState`.

## What this means for the code

- Keep the work under the bucket lock short and local to the bucket: no resizing, no counting, no treeifying, and no
  call into user code (chapter 09 shows the one operation where user code runs inside the lock).
- Whatever the bucket code decides, it reports through `BinUpdate`: a wrong `sizeDelta` makes `size()` drift forever,
  and a wrong `binLength` hides a long chain.
- After `synchronized (first)`, check that the first node is still first. Skipping the check writes into a bucket that a
  remove or a resize has already replaced.
- Never rely on the order of the nodes of a tree bin: a chain appends at the end, a tree bin links at the front of its
  list, and a rebalance may change the colours and the shape of the tree.

## Check yourself

1. Which `put` needs no lock, and what still has to happen after it?
2. What does the check after `synchronized (first)` protect against?
3. Where is a new node placed in a chain, and where in the list form of a tree bin?
4. What is the difference between the bucket lock and the root lock of a tree bin, and who does each one exclude?
5. Which three facts does `BinUpdate` carry, and who consumes each of them?
6. What does a null `BinUpdate` mean, and what does the put do about it?
7. In the figure of the tree insert, why did the put take the root lock?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [07 Get](07-get.md). Next: [09 Compute and reservation](09-compute-and-reservation.md).
