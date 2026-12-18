# 06 Treeify and untreeify

Up: [How it works](README.md). Previous: [05 Lazy allocation and resize](05-lazy-allocation-and-resize.md). Next: [07 Get](07-get.md).

A bucket is a chain until it is long, then a tree, then a chain again when it is small. The first change is made by
`treeifyBin` after an add that found a bucket already 8 nodes long, and it makes a tree only if the table has at least
64 slots; in a shorter table the remedy for a crowded bucket is to grow the table. The way back has two routes with two
different rules. A remove turns the bin into a chain when the shape of the tree has become too thin. A resize turns each
half of a split tree bin into a chain when it holds at most 6 nodes. Both copy the nodes, and both install the new bin
with one release write.

## What it is

For this chapter, a **tree bin** is all this: a `TreeBin` stands in the slot in place of the chain. It holds no key and
no value. It holds `root`, the root of the red-black tree of `TreeNode`s, and `first`, the head of the same nodes in the
order they were inserted, linked through `next`. A reader that cannot enter the tree because a writer holds the tree
lock walks that `next` list instead, so the list is always complete. The layouts are in chapter 02; how the tree is
searched, balanced and locked belongs to chapters 07 and 08 ([07 get](07-get.md) and [08 put](08-put.md)), and this
chapter does not explain it.

A reader finds an element in a tree bin the way it finds one anywhere: it reads the volatile field `table` once, then
the slot with acquire ordering (chapter 01). Treeifying and untreeifying change what it finds in the slot, a chain or a
`TreeBin`, and each change is one release write of a fully built bin into the slot, so what the reader sees is always a
whole bin.

To **treeify**, `ConcurrentHashTable.finishInsertion` calls `treeifyBin` after an add whose walk passed 8 or more nodes:
a chain of 8 nodes plus the new one makes nine. Then:

- If the table is shorter than `minTreeifyCapacity`, no tree is made. `treeifyBin` calls `tryPresize(2 * length)`.
  `tryPresize` does not simply double: it turns the size it is given into a target capacity `tableSizeFor(size + size/2
  + 1)` and starts a resize, and another, while `sizeControl` (the threshold of the table it has now) is below the
  target. The table below shows the case of a table of 16 slots. The resize itself is chapter 05.
- Otherwise the thread locks the first node of the bucket, checks that it is still the first node of the slot, and
  replaces the slot by `TreeBin.treeifying(first)`. That copies every node of the chain as a `TreeNode`, in order, and
  the `TreeBin` constructor inserts them into a red-black tree one by one.

For a table of 16 slots the size given is 32 and the target is 64. One put runs three resizes, because each new table's
threshold is still below the target until the third:

| Table length | Threshold (`sizeControl`) | Below the target? | Next step |
|-------------:|--------------------------:|-------------------|-----------|
| 16 | 12 | yes | resize to 32 |
| 32 | 24 | yes | resize to 64 |
| 64 | 48 | yes | resize to 128 |
| 128 | 96 | no | stop |

![Flowchart, top to bottom. Nodes: add: an add walked the bin; len: nodes walked at least TREEIFY_THRESHOLD? (a question); keep: the bin stays a chain; cap: table shorter than MIN_TREEIFY_CAPACITY? (a question); grow: tryPresize(2 x length): resize until the threshold reaches the target; lock: lock the first node, check it is still first; tree: slot becomes TreeBin.treeifying(first). Edges: add to len; len to keep (no); len to cap (yes); cap to grow (yes); cap to lock (no); lock to tree.](figures/06-treeify-decision.svg)

To **untreeify by remove**: a map layer's remove ends in `TreeBin.removeAndUntreeifyIfSmall`. It first unlinks the node
from the `next` list, then asks `isTooSmallForTree`, a rule about the shape of the tree and not about a count: the bin
is too small if `root` is null, or `root.right` is null, or `root.left` is null, or `root.left.left` is null. The
question is asked of the tree as it stands before the node is taken out of it. If the answer is yes the tree is left
alone, and `ListBin.untreeify(first)` copies the `next` list into a plain chain, which replaces the `TreeBin` in the
slot with one release write; a reader already inside the old bin finishes there and sees consistent data. If the answer
is no, the node is removed from the tree and the tree is rebalanced.

To **untreeify by split**, `ResizeTransfer.splitTreeBin` walks the `next` list of the tree bin once, copies each node
into the low or the high chain of the two halves by the bit `oldLength` (`NodeHash.isInLowHalf`, chapter 05), and counts
the chains as it goes. For each half `halfOf` decides:

![Flowchart, top to bottom. Nodes: half: one half of a split tree bin; small: length at most UNTREEIFY_THRESHOLD? (a question); chain: a plain chain: ListBin.untreeify of the half (an empty half is a null slot); other: is the other half empty? (a question); reuse: the old TreeBin is reused as it is; newtree: a new TreeBin built from the half. Edges: half to small; small to chain (yes); small to other (no); other to reuse (yes); other to newtree (no).](figures/06-split-tree-halves.svg)

The two rules differ because the two operations know different things. A split has just walked the whole list and has
the length of each half in hand, so it can compare a count with `untreeifyThreshold` for nothing. A remove knows one
thing cheaply, the shape of the tree around its root, and the shape test needs no count. `untreeifyThreshold` (6) is
below `treeifyThreshold` (8) so that a bin does not flip between chain and tree on every add and remove at the border.
The two tree values follow the treeify threshold of the policy: with a lower threshold the untreeify threshold is one
below it when that is smaller than 6, and the minimum treeify capacity is four times it when that is larger than 64.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `root` | `TreeNode` | plain | the `TreeBin` constructor; the balancing of an add or remove, under the tree lock | tree built, rotation, removal |
| `first` | `TreeNode` | volatile | the constructor; the unlink on remove; adds | the head of the `next` list that readers can walk |
| `table` | `HashNode[]` | volatile | see chapter 05 | a table too short to treeify is replaced by a longer one |

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `DEFAULT_TREEIFY_THRESHOLD` | `TablePolicy` | 8 | length of the chain that asks for a tree |
| `DEFAULT_UNTREEIFY_THRESHOLD` | `TablePolicy` | 6 | most nodes in a split half that becomes a chain; follows the treeify threshold |
| `DEFAULT_MIN_TREEIFY_CAPACITY` | `TablePolicy` | 64 | fewest slots for which a chain becomes a tree; follows the treeify threshold |

## Invariants

1. A chain becomes a tree only in a table of at least `minTreeifyCapacity` slots; in a shorter table the thread asks
   for a larger table (`treeifyBin`).
2. The tree is built, and the slot is replaced, by a thread holding the lock of the bucket's first node after checking
   it is still first (`treeifyBin`).
3. Every node of a tree bin is in the tree and in the `next` list that starts at `first`, so a reader that walks the
   list sees every mapping, whatever the writer is doing to the tree (`TreeBin`).
4. A bin returns to a chain by a copy installed with one release write: `ListBin.untreeify` copies the list, and the old
   bin is left intact for the readers still in it (`removeAndUntreeifyIfSmall`, `halfOf`).
5. A remove untreeifies by the shape of the tree, `isTooSmallForTree`, and a split by the length of a half,
   `untreeifyThreshold`; the two never mix.
6. A half of a split tree bin is reused as the old `TreeBin` only if the other half is empty, so that no node is in two
   bins (`halfOf`).
7. The bit that sends a node to the low or the high half is the one of `oldLength`, the same as for chains (chapter 05).

## Figures

![A table of 16 slots holding 8 mappings. Slot 0 holds a chain of 8 nodes in next order: key 0 (hash 0, value v0), then key 16 (hash 16, value v16), then key 32 (hash 32, value v32), then key 48 (hash 48, value v48), then key 64 (hash 64, value v64), then key 80 (hash 80, value v80), then key 96 (hash 96, value v96), then key 112 (hash 112, value v112). Empty slots: 1 to 15.](figures/treeify-small-table-before.svg)

A default map with eight keys that all land in slot 0: a chain of eight. The next colliding key is the ninth.

![A table of 128 slots holding 9 mappings. Slot 0 holds a chain of 2 nodes in next order: key 0 (hash 0, value v0), then key 128 (hash 128, value v128). Slot 16 holds one node: key 16 (hash 16, value v16). Slot 32 holds one node: key 32 (hash 32, value v32). Slot 48 holds one node: key 48 (hash 48, value v48). Slot 64 holds one node: key 64 (hash 64, value v64). Slot 80 holds one node: key 80 (hash 80, value v80). Slot 96 holds one node: key 96 (hash 96, value v96). Slot 112 holds one node: key 112 (hash 112, value v112). Empty slots: 1 to 15, 17 to 31, 33 to 47, 49 to 63, 65 to 79, 81 to 95, 97 to 111, 113 to 127.](figures/treeify-small-table-after.svg)

After the put of the key 128 the table has 128 slots and nine mappings, and there is no tree. The put found a chain of
eight in a table of 16 slots, so `treeifyBin` asked for `tryPresize(32)`, the target was 64, and the table doubled three
times, 16 to 32 to 64 to 128. Slot 0 still holds a chain, now only 0 and 128: the other keys, multiples of 16, went to
the slots 16, 32, ... 112 on the way. A chain that long would be a tree in a table with 64 slots or more.

![A table of 64 slots holding 47 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Slot 1 holds a chain of 7 nodes in next order: key 1 (hash 1, value v1), then key 65 (hash 65, value v65), then key 129 (hash 129, value v129), then key 193 (hash 193, value v193), then key 257 (hash 257, value v257), then key 321 (hash 321, value v321), then key 385 (hash 385, value v385). Slot 2 holds a chain of 7 nodes in next order: key 2 (hash 2, value v2), then key 66 (hash 66, value v66), then key 130 (hash 130, value v130), then key 194 (hash 194, value v194), then key 258 (hash 258, value v258), then key 322 (hash 322, value v322), then key 386 (hash 386, value v386). Slot 3 holds a chain of 7 nodes in next order: key 3 (hash 3, value v3), then key 67 (hash 67, value v67), then key 131 (hash 131, value v131), then key 195 (hash 195, value v195), then key 259 (hash 259, value v259), then key 323 (hash 323, value v323), then key 387 (hash 387, value v387). Slot 4 holds a chain of 7 nodes in next order: key 4 (hash 4, value v4), then key 68 (hash 68, value v68), then key 132 (hash 132, value v132), then key 196 (hash 196, value v196), then key 260 (hash 260, value v260), then key 324 (hash 324, value v324), then key 388 (hash 388, value v388). Slot 5 holds a chain of 7 nodes in next order: key 5 (hash 5, value v5), then key 69 (hash 69, value v69), then key 133 (hash 133, value v133), then key 197 (hash 197, value v197), then key 261 (hash 261, value v261), then key 325 (hash 325, value v325), then key 389 (hash 389, value v389). Slot 6 holds a chain of 3 nodes in next order: key 6 (hash 6, value v6), then key 70 (hash 70, value v70), then key 134 (hash 134, value v134). Empty slots: 7 to 63.](figures/tree-split-before.svg)

A 64-slot map with 47 mappings, one put below its threshold. Slot 0 is a tree bin of nine nodes, the keys 0, 64, ...
512, all in the slot because 64 divides them. Its `first` list is 0, 64, 128, ... in the order they were put.

![A table of 128 slots holding 48 mappings. Slot 0 holds a chain of 5 nodes in next order: key 0 (hash 0, value v0), then key 128 (hash 128, value v128), then key 256 (hash 256, value v256), then key 384 (hash 384, value v384), then key 512 (hash 512, value v512). Slot 1 holds a chain of 4 nodes in next order: key 257 (hash 257, value v257), then key 129 (hash 129, value v129), then key 1 (hash 1, value v1), then key 385 (hash 385, value v385). Slot 2 holds a chain of 4 nodes in next order: key 258 (hash 258, value v258), then key 130 (hash 130, value v130), then key 2 (hash 2, value v2), then key 386 (hash 386, value v386). Slot 3 holds a chain of 4 nodes in next order: key 259 (hash 259, value v259), then key 131 (hash 131, value v131), then key 3 (hash 3, value v3), then key 387 (hash 387, value v387). Slot 4 holds a chain of 4 nodes in next order: key 260 (hash 260, value v260), then key 132 (hash 132, value v132), then key 4 (hash 4, value v4), then key 388 (hash 388, value v388). Slot 5 holds a chain of 4 nodes in next order: key 261 (hash 261, value v261), then key 133 (hash 133, value v133), then key 5 (hash 5, value v5), then key 389 (hash 389, value v389). Slot 6 holds a chain of 2 nodes in next order: key 134 (hash 134, value v134), then key 6 (hash 6, value v6). Slot 64 holds a chain of 4 nodes in next order: key 64 (hash 64, value v64), then key 192 (hash 192, value v192), then key 320 (hash 320, value v320), then key 448 (hash 448, value v448). Slot 65 holds a chain of 3 nodes in next order: key 321 (hash 321, value v321), then key 193 (hash 193, value v193), then key 65 (hash 65, value v65). Slot 66 holds a chain of 3 nodes in next order: key 322 (hash 322, value v322), then key 194 (hash 194, value v194), then key 66 (hash 66, value v66). Slot 67 holds a chain of 3 nodes in next order: key 323 (hash 323, value v323), then key 195 (hash 195, value v195), then key 67 (hash 67, value v67). Slot 68 holds a chain of 3 nodes in next order: key 324 (hash 324, value v324), then key 196 (hash 196, value v196), then key 68 (hash 68, value v68). Slot 69 holds a chain of 3 nodes in next order: key 325 (hash 325, value v325), then key 197 (hash 197, value v197), then key 69 (hash 69, value v69). Slot 70 holds a chain of 2 nodes in next order: key 70 (hash 70, value v70), then key 198 (hash 198, value v198). Empty slots: 7 to 63, 71 to 127.](figures/tree-split-after.svg)

The 48th put resized the table to 128 slots. The tree bin was split by the bit 64: 0, 128, 256, 384 and 512 have it
clear and went to slot 0, five nodes; 64, 192, 320 and 448 have it set and went to slot 64, four nodes. Both halves are
at most `untreeifyThreshold` long, so both are plain chains and neither is a tree. Read the order in slots 0 and 64: it
is the order of the `next` list of the tree bin, not reversed. That is the difference from the chains of chapter 05:
`splitTreeBin` walks the list from `first`, appends each copy to the end of its half and copies all of them, so no run
is reused and nothing is reversed.

![A table of 64 slots holding 8 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 64 is black, left child none, right child 128; key 128 is red, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 64, 128, 192, 256, 320, 384, 448, 512. Empty slots: 1 to 63.](figures/untreeify-remove-before.svg)

The same nine-node tree bin after the removal of the key 0: eight nodes, still a tree bin. The root is 192 and its left
child is 64, which has no left child any more.

![A table of 64 slots holding 7 mappings. Slot 0 holds a chain of 7 nodes in next order: key 128 (hash 128, value v128), then key 192 (hash 192, value v192), then key 256 (hash 256, value v256), then key 320 (hash 320, value v320), then key 384 (hash 384, value v384), then key 448 (hash 448, value v448), then key 512 (hash 512, value v512). Empty slots: 1 to 63.](figures/untreeify-remove-after.svg)

After the removal of the key 64, the second remove, the bin is a plain chain of seven nodes: 128, 192, ... 512, in list
order. The second remove is the one that made the tree shallow: when it asked `isTooSmallForTree` the root's left child,
64, had no left child (the key 0 was gone), so the answer was yes. The rule is the shape of the tree, not a count, and
the count at that moment, seven, is only what the shape happened to leave.

Step through this in the [interactive player](interactive/index.html), or type your own keys.

## Where the reference does it differently

The decisions are the JDK's. What differs is that they are named and separated: `finishInsertion` decides to treeify,
`treeifyBin` carries it out, `TreeBin.treeifying` and `ListBin.untreeify` build the new bin, `halfOf` is the split
decision (an inline sequence of conditions in the JDK's `transfer`), and `isTooSmallForTree` names the shape rule.

## Life

A bin is a chain from its first node. It becomes a tree bin at the add that finds it 8 long, if the table is long
enough, and stays a tree bin through adds, removes and rotations. It becomes a chain again at a remove that finds the
tree too thin, or at a resize that leaves a half of at most 6 nodes. A tree bin whose resize leaves a half above that,
and the other half non-empty, becomes two tree bins. Nothing treeifies a bin while it is being moved by a resize or is a
forwarding node: the `instanceof` check of `treeifyBin` fails and the call returns.

## What this means for the code

- Never assume that a long chain becomes a tree. In a table shorter than `minTreeifyCapacity` the table grows instead,
  possibly by several doublings in one put.
- Do not count nodes to decide whether a tree is small. Ask `isTooSmallForTree` on removal, and compare the count of a
  half with `untreeifyThreshold` on a split.
- A test that checks the shape after removals must derive the expected shape from the code, as `ScenarioShapeTest` does
  with the number of keys left when the bin becomes a chain, because a change to the tree code moves it.
- Copy, then install: a bin that changes kind is replaced by a new object in one release write; never edit a chain into
  a tree in place.

## Check yourself

1. How many slots does a default map have after its ninth colliding key, and why not 32?
2. What are the two routes from a tree bin back to a chain, and what does each one look at to decide?
3. Why can the rule of a split use a count while the rule of a remove looks at the shape?
4. Which bit decides which half a node goes to when a tree bin is split, and where does the half end up?
5. Why can a tree bin that a resize splits come back as two chains?
6. In a table of 64 slots, what happens at the ninth key of a bucket, and what is created?
7. In the nine-node tree of the figures, which remove made the bin a chain, and what was the rule that said so?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [05 Lazy allocation and resize](05-lazy-allocation-and-resize.md). Next: [07 Get](07-get.md).
