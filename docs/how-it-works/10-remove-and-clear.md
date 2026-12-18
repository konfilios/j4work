# 10 Remove and clear

Up: [How it works](README.md). Previous: [09 Compute and reservation](09-compute-and-reservation.md). Next: [11 Traverser and weak consistency](11-traverser-and-weak-consistency.md).

A remove is a put that finds the node and takes it out. It locks the first node of the bucket as a put does, but it
changes one pointer and nothing more: it never adds a node, so it never treeifies and never resizes, and a remove never
makes the table shorter. `clear` is the remove of everything: it goes through the table bucket by bucket, locks each
bucket that holds something, sets its slot to null, and adds up what it removed. With the default policy the table keeps
its length; with a policy that shrinks on clear it goes back to its initial table length (below).

## What it is

Four public methods share one implementation, `replaceNode(key, value, expected)`. The `value` is the new value (null
means delete the node) and `expected` is the value the node must have for the change to happen (null means whatever it
has).

| Public method | `value` | `expected` | Returns |
|---------------|---------|------------|---------|
| `remove(key)` | null | null | the removed value, or null |
| `remove(key, value)` | null | the given value | true if a node was removed |
| `replace(key, oldValue, newValue)` | the new value | the old value | true if the value was replaced |
| `replace(key, value)` | the new value | null | the previous value, or null |

**The reader path.** A remove finds the node as a reader does: it reads the volatile field `table` once per attempt,
reads the slot with acquire ordering through `nodeAt` (chapter 01), and walks `next`, which is volatile. What it does
differently is that it walks with a predecessor in hand, and that it locks the first node before it walks, so that the
chain cannot change under it.

![Flowchart, top to bottom. Nodes: start: replaceNode(key, value, expected): read table once; alloc: table unallocated? (a question); none: return null, nothing allocated; slot: first = nodeAt(table, index); empty: first is null? (a question); forwarding: first is a forwarding node? (a question); help: helpTransfer, continue with the table it returns; lock: synchronized (first), replaceInBin; same: first still the first node of the slot? (a question); found: a node has the key and valueMatches(expected, value)? (a question); unchanged: BinUpdate.unchanged, sizeDelta 0; kind: new value null? (a question); replace: write value in place, sizeDelta 0; unlink: unlink the node (list) or removeAndUntreeifyIfSmall (tree), sizeDelta -1; done: return the result; count: after the lock: addCount(-1, NO_RESIZE_CHECK), return the removed value. Edges: start to alloc; alloc to none (yes); alloc to slot (no); slot to empty; empty to none (yes); empty to forwarding (no); forwarding to help (yes); help to alloc; forwarding to lock (no); lock to same; same to alloc (no: null BinUpdate); same to found (yes); found to unchanged (no); found to kind (yes); kind to replace (no); kind to unlink (yes); unchanged to done; replace to done; unlink to count.](figures/10-replace-node-steps.svg)

A pass ends in one of these ways:

- **The table is not allocated, or the slot is empty.** The answer is null. Nothing is allocated: a remove on a new map
  does not make its table.
- **The slot holds a forwarding node.** `helpTransfer` joins the resize and the pass starts again on the table it
  returns (chapter 05).
- **Otherwise the bucket is changed under its lock.** `replaceInBin` does `synchronized (first)` and checks that
  `first.isSameNodeAs(nodeAt(table, index))`; a `null` answer means the slot changed and the pass starts again. Then it
  dispatches on the head:
  - a map node: `MapListBin.replaceOrRemove` walks the chain keeping the predecessor, and on a key match asks
    `valueMatches(expected, current)`. A null `expected` matches anything; otherwise the match is identity first, then
    `equals`. If it does not match, nothing changes. If it matches and the new value is not null, the `value` of the node
    is written in place, which changes no count (`sizeDelta` 0). If the new value is null, `ListBin.unlink` removes the
    node;
  - a tree bin: `MapTreeBinOps.replaceOrRemove` finds the node with `root.findTreeNode`, reading `root` directly: the
    bucket lock is held, and only writers change the tree. A removal calls `removeAndUntreeifyIfSmall`, which unlinks the
    node from the `first` list, asks whether the tree is too thin, and either turns the bin back into a chain or removes
    the node from the tree under the root lock (chapter 06 has the rule);
  - a reservation node: `rejectReservation` throws (chapter 09).
- **After the lock.** Only if the bucket lost a mapping, `replaceNode` calls `addCount(sizeDelta, NO_RESIZE_CHECK)`.
  The second argument is -1, a value that tells `addCount` not to look at
  the size control at all. A removal never treeifies, so `binLength` is 0, and it never grows the count, so it never
  resizes. The table is only ever replaced by a longer one (chapter 05); a remove never shrinks it, and only a clear
  under the shrink-on-clear policy does.

**The unlink.** `ListBin.unlink(table, index, predecessor, node)` is the one write of a list removal, and it is a release
or volatile write, so a reader sees the node or does not and never sees a broken chain:

- A node in the middle of a chain: the `next` of its predecessor is set to the `next` of the node (volatile write). A
  reader that has not reached the predecessor skips the node; one that has already read the predecessor's `next` still
  sees the node. The removed node keeps its own `next`, so a reader that stands on it carries on down the chain.
- The first node of a chain: there is no predecessor, so the slot is set to the second node with `setNodeAt` (release
  write). A reader that read the old head finishes the chain through it; one that reads the slot afterwards starts at
  the second node.

**Clear.** `clear()` is `clearTable`, in the shared core, so the set uses it too. It walks the table from index 0 with a
running `delta`, the negative number of mappings removed so far, and looks at the slot under the cursor:

- **Null:** the cursor moves on.
- **A forwarding node:** a resize is moving the table. `helpTransfer` joins it, `clearTable` continues with the table it
  returns and starts again at index 0 of that table. The cursor of the old table does not mean the same thing in the new
  one: the old bucket `i` feeds the buckets `i` and `i + oldLength` of the new table, so no position in the new table
  can be said to be already cleared.
- **Anything else:** `clearBin` locks the first node, checks that it is still the first node of the slot, and if it is
  not returns `BIN_CHANGED`, which makes `clearTable` look at the same index again. Otherwise it counts the mappings
  with `firstMapping` (the chain head; for a tree bin the head `first` of its list form; null for a reservation), sets
  the slot to null with `setNodeAt`, and returns the count, and the cursor moves on.

At the end, if `delta` is not 0, one `addCount(delta, NO_RESIZE_CHECK)` records the total. The bins are cleared one at a
time, each under its own lock, so a reader that runs alongside sees some bins already empty and others not, and a put
that runs alongside may add a mapping to a bin that was cleared a moment ago, and it stays. `clear` is not atomic. It
does not, with the default policy, free or shorten the table: `table` still holds an array of the same length, all null,
and the map is ready for the next put.

**Clear with shrink on clear.** If the policy asks for it and the table is longer than the policy's initial table
length, `clearTable` does not walk the table and null its slots. It runs a clearing transfer instead (chapter 05): it
takes `sizeControl` exclusively, puts one forwarding node to a table of the initial length in every slot of the old
table, counting and dropping the mappings of the occupied ones under their locks, and then makes the short table the
table. The old table is garbage at once, and the next clear, and any iteration, walks the short table. It is best
effort: when the clear cannot take `sizeControl` (another resize, another clear, a lost race) it runs the plain clear
above and the table keeps its length. A table that never grew past the initial length, or was never allocated, is
cleared as above and keeps its array. The price is paid on the next fill, which doubles the table again.

![Flowchart, top to bottom. Nodes: cursor: slot under the cursor, delta so far; kind: what is in the slot? (a question); next: cursor moves to the next index; help: helpTransfer, take the table it returns, cursor back to index 0; lock: clearBin: synchronized (first), first still first?; count: count the mappings (firstMapping), set the slot to null; end: cursor past the last slot? (a question); total: one addCount(delta, NO_RESIZE_CHECK) if delta is not 0. Edges: cursor to kind; kind to next (null); kind to help (forwarding node); kind to lock (anything else); lock to cursor (no: BIN_CHANGED); lock to count (yes); count to next; help to cursor; next to end; end to cursor (no); end to total (yes).](figures/10-clear-steps.svg)

What the generator cannot draw: a reader looking at a chain while its node is unlinked, and a `clear` that runs beside a
put or a resize. The tables below are the state before and after, on one thread.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| a slot, `table[i]` | `HashNode` | element of an array, `TableAccess` | `setNodeAt` (release), under the bucket lock | the head of a chain is removed; a tree bin becomes a chain; a bucket is cleared |
| `next` of a node | `ElementNode` | volatile | the thread that holds the bucket lock | the predecessor of a removed node is re-pointed |
| `value` of a map node | `V` | volatile | the thread that holds the bucket lock | a replace in place |
| `first` of a tree bin | `TreeNode` | volatile | the thread that holds the bucket lock | the node is unlinked from the list form |
| `root` of a tree bin | `TreeNode` | plain | the thread that holds the root lock | the node is taken out of the tree |
| the count | `long` | volatile counter cells (chapter 03) | `addCount` | once per remove that removed something, once per clear |

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `NO_RESIZE_CHECK` | `ConcurrentHashTable` | -1 | the `binLength` that tells `addCount` not to check the size control |
| `DEFAULT_UNTREEIFY_THRESHOLD` | `TablePolicy` | 6 | used by a resize split, not by a remove (chapter 06) |

## Invariants

1. A bucket is changed only by a thread that holds the monitor of its first node and has checked that the node is still
   first (`replaceInBin`, `clearBin`).
2. A removal changes one pointer with a volatile or release write, so a concurrent reader never sees a broken chain
   (`ListBin.unlink`).
3. A removed node keeps its own `next`, so a reader standing on it can finish the walk (`ListBin.unlink`).
4. A remove or a clear never treeifies and never starts a resize: it passes `NO_RESIZE_CHECK` to `addCount`
   (`replaceNode`, `clearTable`).
5. A remove never makes the table shorter, and with the default policy neither does a clear: it only nulls slots
   (`clearTable`). Only the clearing transfer of a policy with shrink on clear replaces `table` by a shorter one.
6. A tree bin that has become too thin is replaced by a chain with one release write, and the shape rule decides
   (`removeAndUntreeifyIfSmall`, `isTooSmallForTree`).
7. `clear` restarts at index 0 of the new table when it meets a forwarding node (`clearTable`).

## Figures

![A table of 16 slots holding 3 mappings. Slot 3 holds a chain of 3 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19), then key 35 (hash 35, value v35). Empty slots: 0 to 2, 4 to 15.](figures/remove-chain-middle-before.svg)

A default map with a chain of three in slot 3: the keys 3, 19 and 35 (all 3 modulo 16).

![A table of 16 slots holding 2 mappings. Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 35 (hash 35, value v35). Empty slots: 0 to 2, 4 to 15.](figures/remove-chain-middle-after.svg)

After `remove(19)` the chain is 3, 35 and the count is 2. `replaceOrRemove` walked the chain with a predecessor, found
19 with 3 behind it, and `ListBin.unlink` set the `next` of 3 to 35. The slot still points to 3; only a pointer inside
the chain changed. The node 19 is not touched, so it still points to 35: a reader that was standing on it is not lost.

![A table of 16 slots holding 3 mappings. Slot 3 holds a chain of 3 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19), then key 35 (hash 35, value v35). Empty slots: 0 to 2, 4 to 15.](figures/remove-chain-head-before.svg)

The same chain of three, 3, 19, 35, in a fresh map.

![A table of 16 slots holding 2 mappings. Slot 3 holds a chain of 2 nodes in next order: key 19 (hash 19, value v19), then key 35 (hash 35, value v35). Empty slots: 0 to 2, 4 to 15.](figures/remove-chain-head-after.svg)

After `remove(3)` the chain is 19, 35. There was no predecessor, so `unlink` re-pointed the SLOT to the second node with
`setNodeAt`, a release write. A reader that read the slot before it holds the old head, 3, and reaches 19 through its
`next`; a reader that reads the slot after starts at 19.

![A table of 64 slots holding 8 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 64 is black, left child none, right child 128; key 128 is red, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 64, 128, 192, 256, 320, 384, 448, 512. Empty slots: 1 to 63.](figures/untreeify-remove-before.svg)

The tree bin of chapter 06 after the removal of the key 0: eight nodes, still a tree bin. The next removal is the one
below.

![A table of 64 slots holding 7 mappings. Slot 0 holds a chain of 7 nodes in next order: key 128 (hash 128, value v128), then key 192 (hash 192, value v192), then key 256 (hash 256, value v256), then key 320 (hash 320, value v320), then key 384 (hash 384, value v384), then key 448 (hash 448, value v448), then key 512 (hash 512, value v512). Empty slots: 1 to 63.](figures/untreeify-remove-after.svg)

After the removal of the key 64 the bin is a chain of seven. `removeAndUntreeifyIfSmall` unlinked the node from the
list, found the tree too thin by the shape rule, and replaced the `TreeBin` in the slot by a chain of copies with one
release write. The rule and the numbers are in chapter 06; this removal is the one that applied it.

![A table of 16 slots holding 9 mappings. Slot 0 holds one node: key 0 (hash 0, value v0). Slot 2 holds one node: key 2 (hash 2, value v2). Slot 5 holds a chain of 3 nodes in next order: key 5 (hash 5, value v5), then key 21 (hash 21, value v21), then key 37 (hash 37, value v37). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 9 holds one node: key 9 (hash 9, value v9). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Empty slots: 1, 3 to 4, 6, 8, 10 to 11, 13, 15.](figures/clear-before.svg)

The sparse table of chapter 01: 16 slots, nine mappings, seven buckets in use.

![A table of 16 slots holding 0 mappings. Empty slots: 0 to 15.](figures/clear-after.svg)

After `clear()` on a map with the default policy every slot is empty, the count is 0, and the table still has 16 slots.
`clearTable` locked each of the seven non-empty buckets in turn, counted its mappings (nine in all, as `delta`), set the
slot to null and added `-9` to the count once at the end. The array was not replaced and not shortened.

## Life

Nothing in a remove or a clear has a life of its own. What they do to the table is permanent in one direction: a bucket
loses nodes, a tree bin may become a chain, a slot becomes null. Only a put adds, and only a resize replaces the table.
A map that was full and is cleared keeps the long table it grew, unless its policy shrinks on clear; no remove shortens
it.

## Where the reference does it differently

The decisions are the JDK's. `valueMatches` names the match rule that the JDK writes inline in `replaceNode` (`ev == cv
|| (cv != null && cv.equals(ev))`). The bucket code is in `MapListBin.replaceOrRemove` and
`MapTreeBinOps.replaceOrRemove`, which return a `BinUpdate`, instead of a 60-line method that keeps `oldVal` and a flag
in locals. `clearBin` returns the count of one bucket, or `BIN_CHANGED`, where the JDK's `clear` has an inline loop with
a flag that says whether to move on. `ListBin.unlink` is the single place where a chain loses a node.

## What this means for the code

- A new removal path passes `NO_RESIZE_CHECK` to `addCount` and reports `sizeDelta` -1 through `BinUpdate`; it never
  calls `treeifyBin`.
- Unlink with one write, and leave the removed node's `next` alone: readers may be standing on it.
- Do not assume that `clear` empties the map atomically or that `size()` is 0 after it while other threads put.
- Do not shorten the table in a removal: a shrinking path would need the whole forwarding protocol of chapter 05, as the
  clearing transfer of a clear does.

## Check yourself

1. Why can a remove never resize the table?
2. What can a reader see while the middle node of a chain is being removed, and why is it never a broken chain?
3. What does `clear` do when it meets a forwarding node, and why does it start again at index 0?
4. Does `clear` free the table? What is its length afterwards, with the default policy and with shrink on clear?
5. Which four public methods share `replaceNode`, and what distinguishes them?
6. What does `valueMatches` return when `expected` is null, and what when it is not?
7. What is written when the first node of a chain is removed, and what when a middle node is?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [09 Compute and reservation](09-compute-and-reservation.md). Next: [11 Traverser and weak consistency](11-traverser-and-weak-consistency.md).
