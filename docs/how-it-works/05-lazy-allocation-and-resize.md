# 05 Lazy allocation and resize

Up: [How it works](README.md). Previous: [04 Size control](04-size-control.md). Next: [06 Treeify and untreeify](06-treeify-and-untreeify.md).

A new map owns no table. The first insertion allocates it, and one thread wins the right to do so by a compare-and-set
on `sizeControl`; the others wait for it. After that the table grows by doubling, and with the default policy it only
ever grows (a policy with shrink on clear replaces it at a `clear`, see "A clearing transfer reuses it" below). Doubling
is a cooperative job: the thread whose put pushes the count to the threshold allocates a table twice as long and starts
moving buckets, and any writer that runs into a bucket that has already moved joins in. A moved bucket is marked in the
old table by a forwarding node, so a reader that lands on it simply follows it to the next table and is never blocked.
The last thread to leave sweeps the old table once more and publishes the new table in one write.

## What it is

Two small protocols share the field `sizeControl` (chapter 04 explains its encoding; this chapter only says when each
value is written).

In **lazy allocation**, `table` is null until the first insertion. `ConcurrentHashTable.initTable` reads `sizeControl`;
if it says another thread is allocating (negative), the thread yields and reads again, and if not, it tries to
compare-and-set the value to `SIZE_CONTROL_INITIALIZING` (-1). The one thread that wins allocates
`pendingInitialCapacity` slots, publishes the array in `table` and writes the threshold of the new length into
`sizeControl`; the losers find the table non-null the next time they look.

A **resize** starts in one of three places:

- `resizeIfNeeded`, which runs after every add and loops while `count >= sizeControl`. For a default map that is the put
  that makes the count 12, which is the twelfth put (chapter 04).
- `treeifyBin`, when a chain is long enough to be a tree but the table is shorter than `minTreeifyCapacity`
  (64). It does not make a tree; it calls `tryPresize` (chapter 06).
- `tryPresize` itself, which `putAll` calls with the size of the incoming mappings.

Whichever route is taken, the thread that starts the resize is the one whose compare-and-set takes `sizeControl` to the
exclusive value, `SIZE_CONTROL_INITIALIZING`, from the value it read. `ResizeTransfer.start` then reads `table` again:
if it is not the table the thread meant, the thread was slow, and it puts the value it replaced back and leaves.
Otherwise it allocates the next table at twice the length, publishes it in `nextTable`, sets `transferIndex` to the old
length, and only then stores `firstResizerValue(length)`, the first value that lets other threads join, and takes part.
If the allocation fails for lack of memory, `sizeControl` is set to `Integer.MAX_VALUE`, which no count can reach, so no
resize is attempted again; no resizing value was ever shown. The map goes on working with the table it has, and its
chains simply grow longer, as in the JDK.

A thread that joins is counted into `sizeControl` first and then reads `table` and `nextTable`, and works on those: what
it read before its compare-and-set may belong to an older resize of a table of the same length. They cannot change while
it is counted, because only the last resizer to leave publishes the next table.

**A clearing transfer reuses it.** A policy with shrink on clear (chapter 18) makes `clearTable` a resize that moves
nothing, when the table is longer than the policy's initial table length. The clear takes `sizeControl` to the exclusive
value as a start does, reads `table` again, allocates a table of the initial length, and gives every bucket of the old
table the one forwarding node to it: an empty slot by compare-and-set, an occupied one under its lock after counting its
mappings, which are dropped. Then it stores the short table in `table`, stores the threshold of the short table in
`sizeControl`, and subtracts what it counted. No thread joins it: `nextTable` stays null and the value is the exclusive
one, so every start and join path declines. A writer that meets one of its forwarding nodes calls `helpTransfer`, which
joins nothing and returns the short table, and retries there; a reader follows the forwarding node into the short table,
which holds only what was put after the bucket was cleared. A traversal does not follow it: a forwarding node to a table
shorter than the one it stands in marks a cleared bucket, and the traverser reads it as an empty one (chapter
[11](11-traverser-and-weak-consistency.md)). Shrinking is best effort: a clear that finds another resize, or loses the
race for the exclusive value, empties the table it finds and keeps its length.

The **strides**: the old table is not moved by one thread. `transferIndex` counts down from the old length, and a thread
claims a stride of buckets by a compare-and-set that lowers it. `strideFor` is the length divided by
`STRIDES_PER_PROCESSOR` (8) and by the number of processors, and never less than the stride floor (16 in the default
policy). A thread owns the buckets from `bound` up to `index`, and walks them from the top down. Because every thread
starts at the end of what is left and works toward the front, two threads rarely reach for the same bucket, and the
compare-and-set on `transferIndex` is the only place they meet.

For **one bucket**, the thread looks at the bucket under its cursor:

- It is empty: compare-and-set a forwarding node into it. If the compare-and-set loses, a writer has just filled the
  slot, and the thread looks at the bucket again.
- It is already a forwarding node: another thread moved it; skip it.
- Otherwise lock the first node, check that it is still the first node of the slot (a writer may have changed it between
  the read and the lock) and split the bucket. If a reservation node is found, a compute function is changing the table
  from inside itself, and the transfer throws `IllegalStateException` with the message `ListBin.RECURSIVE_UPDATE`.

A split sends each node to one of two buckets of the next table. Because the length is a power of two, the new length is
twice the old one, and the bucket `i` of the old table can only feed the bucket `i` (the low half) and the bucket `i +
oldLength` (the high half) of the new one. The bit that decides is the one that `oldLength` stands for:
`NodeHash.isInLowHalf(hash, oldLength)` is `(hash & oldLength) == 0`.

- A **chain** is split by `splitListBin`. The thread finds the last run, the longest stretch at the end of the chain
  whose nodes all go to the same half, and reuses it as it is, with no copying. The nodes before it are copied one by
  one onto the front of the half they belong to, so the copies of each half end up in reverse order. On average about a
  sixth of the nodes are copied (the Javadoc of `ResizeTransfer`). The figures below show both effects.
- A **tree bin** is split by `splitTreeBin` into two halves, each small enough to be a chain or large enough to stay a
  tree; chapter 06 has the rule.

The two halves are stored in the next table first, and then the forwarding node is written into the old slot
(`publishSplitBin`, release writes). That is the promise a forwarding node makes: whoever sees it in the old table finds
the moved mappings complete in the next one.

A **reader** finds an element in the same way before, during and after a resize: it reads the volatile field `table`
once, and then the slot with acquire ordering (chapter 01). The release writes of `publishSplitBin` are what that
acquire read pairs with, so a reader that sees a forwarding node in the slot also sees the halves in the next table. A
reader changes nothing and waits for nothing, so it has no reason to be counted in `sizeControl`; joining is how a
writer, which cannot go on until its bucket is in the next table, makes the resize finish sooner.

To **join**, a writer that reads a forwarding node while looking for its bucket calls `helpTransfer`. It joins the
resize if the resize is still running, the number of resizers is below `MAX_RESIZERS` (65,535) and the last resizer is
not already leaving (`isResizeFull`), and strides are still unclaimed (`transferIndex > 0`): it compare-and-sets
`sizeControl` up by one and runs a `ResizeTransfer`. Either way it then retries its operation on the next table. A
**reader never joins.** `ForwardingNode.find` follows `nextTable` to the bucket of the same hash, and if that bucket is
itself a forwarding node, because a second resize has moved it again, it follows that one too, in a loop, since such a
chain of forwarding nodes can be long.

To **finish**: when a thread has no stride left, it compare-and-sets `sizeControl` down by one. If its value before the
subtraction was the shifted stamp plus `FIRST_RESIZER_OFFSET` (2), it was the last (`isLastResizerLeaving`) and does not
leave. It sets `finishing` and walks the whole old table once more from the end to the front. The sweep finds every
bucket forwarded, or moves a bucket that another thread skipped because its first read was stale. Only then does
`commitTransfer` write `nextTable = null`, `table = nextTable` and `sizeControl = resizeThreshold(2 * oldLength)`, in
that order. While the last resizer sweeps, `sizeControl` equals the stamp plus `LAST_RESIZER_OFFSET` (1), which
`isResizeFull` reports as full, so no one else can join.

![State diagram, top to bottom. States: Claiming: Claiming, read transferIndex and CAS it down by one stride; MovingBucket: Moving bucket, empty / forwarded / split under the lock; Leaving: Leaving, sizeControl lowered by one, others still work; FinishingSweep: Finishing sweep, the last resizer walks the whole old table again; Committed: Committed, table is the next table and sizeControl is the new threshold. Transitions: the start to Claiming; Claiming to MovingBucket (a stride is held and the cursor is inside it); MovingBucket to Claiming (the bucket is done, the cursor moves down); Claiming to Leaving (transferIndex is 0 and other resizers remain); Claiming to FinishingSweep (transferIndex is 0 and this is the last resizer); FinishingSweep to Committed (the cursor passed bucket 0, commitTransfer); Leaving to the end; Committed to the end.](figures/05-transfer-states.svg)

The diagram follows one thread. A thread that joins late claims only the strides that are left; one that joined and
finds `transferIndex` already 0 moves nothing and goes straight to leaving.

![Flowchart, top to bottom. Nodes: cursor: bucket under the cursor; kind: what is in the slot? (a question); cas: CAS a forwarding node into the slot; done: bucket done, cursor moves down; lock: lock the first node, check it is still first; chain: splitListBin: reuse the last run, copy the rest in reverse; tree: splitTreeBin: two halves, chain or tree each; publish: store low half at i and high half at i + oldLength, then the forwarding node at i. Edges: cursor to kind; kind to cas (null); cas to done (won); cas to cursor (lost: a writer filled it); kind to done (forwarding node); kind to lock (chain); kind to lock (tree bin); lock to cursor (changed meanwhile); lock to chain (chain); lock to tree (tree bin); chain to publish; tree to publish; publish to done.](figures/05-transfer-bucket-steps.svg)

![Flowchart, top to bottom. Nodes: meet: a thread reads a forwarding node in slot i of the old table; role: reader or writer? (a question); follow: ForwardingNode.find: read the same hash in nextTable; again: that slot is a forwarding node too? (a question); search: search the bin there, no lock, no join; help: helpTransfer; join: resize running, not full, transferIndex above 0? (a question); run: CAS sizeControl up by one and move strides; retry: retry the operation on the table helpTransfer returned. Edges: meet to role; role to follow (reader (get, contains, a traversal)); follow to again; again to follow (yes: a later resize moved it); again to search (no); role to help (writer (put, remove, compute, clear)); help to join; join to run (yes); join to retry (no); run to retry.](figures/05-forwarding-node-encounter.svg)

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `table` | `HashNode[]` | volatile | `initTable` at allocation; `commitTransfer` at the end of a resize | twice in the life of a table: null to array, array to the doubled array |
| `nextTable` | `HashNode[]` | volatile | `ResizeTransfer.start` sets it, `commitTransfer` clears it | non-null only while a resize runs |
| `transferIndex` | `int` | volatile | `start` sets it to the old length; each resizer lowers it by compare-and-set | once per stride claimed |
| `sizeControl` | `int` | volatile | see chapter 04 | allocation, resize start, each thread joining or leaving, the end of a resize |
| `stride` | `int` | final | the constructor | one instance per thread per resize, not shared |
| `bound` | `int` | plain | `claimStride` | one instance per thread per resize, not shared: the lowest bucket this thread owns |
| `index` | `int` | plain | the cursor | one instance per thread per resize, not shared: the bucket being processed |
| `advance` | `boolean` | plain | `step` and `advanceCursor` | one instance per thread per resize, not shared: whether the cursor must move |
| `finishing` | `boolean` | plain | `finishOrLeave` | one instance per thread per resize, not shared: set by the last resizer for its sweep |
| `forwardingNode` | `ForwardingNode` | final | the constructor | one instance per thread per resize, not shared; layout in chapter 02 |

The last six rows are the fields of a `ResizeTransfer`, the object that is one thread's participation in one resize. The
plain ones among them (`bound`, `index`, `advance`, `finishing`) need no ordering, because nobody else reads them.

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `DEFAULT_TRANSFER_STRIDE` | `TablePolicy` | 16 | fewest buckets a thread claims at a time; a value of the algorithm, not a setting |
| `STRIDES_PER_PROCESSOR` | `ResizeTransfer` | 8 | strides per processor the table is divided into |
| `MAX_RESIZERS` | `SizeControl` | 65,535 | most threads in one resize |
| `DEFAULT_UNTREEIFY_THRESHOLD` | `TablePolicy` | 6 | most nodes in a half of a split tree bin that becomes a chain; follows the treeify threshold (chapter 06) |

## Invariants

1. `table` is null until exactly one thread has won the compare-and-set to `SIZE_CONTROL_INITIALIZING`; that thread
   alone allocates (`initTable`, `allocateInitialTable`).
2. The length of `table` is always a power of two, and a resize doubles it, so the bucket `i` of the old table feeds
   only the buckets `i` and `i + oldLength` of the next (`ResizeTransfer.start`, `NodeHash.isInLowHalf`).
3. A bucket of the old table is moved by one thread at a time and only once: the empty slot is closed with a
   compare-and-set, a non-empty one under its lock with a re-check of the first node (`transferBin`).
4. The mappings of a bucket are in the next table before the forwarding node is in the old one (`publishSplitBin`), so a
   reader that sees the forwarding node finds a complete bucket.
5. Strides are disjoint: `transferIndex` goes down only by a successful compare-and-set, and the winner owns exactly the
   buckets it skipped over (`claimStride`).
6. At most `MAX_RESIZERS` threads are in one resize, and none joins once the last resizer is leaving
   (`SizeControl.isResizeFull`, which reads only the resizer count in `sizeControl`, never a stamp made of a table length
   read earlier).
7. The table is published only after every bucket of the old table is a forwarding node: the last resizer sweeps all of
   it again before `commitTransfer`.
8. No lookup waits for a resize: readers read, and follow forwarding nodes. Only the thread whose compare-and-set
   takes the exclusive value starts a resize (`startOrJoinResize`, `presizeStep`).
9. `table` changes only while one thread holds `sizeControl` exclusively (allocation, a clearing transfer) or in the
   commit of the last counted resizer (`commitTransfer`); the list of every write is in the Javadoc of
   `ConcurrentHashTable`.
10. A thread that has won a compare-and-set on `sizeControl` trusts nothing it read before it: a start reads `table`
    again, a join reads `table` and `nextTable` after it is counted.
11. `sizeControl` holds a resizing value only while `nextTable` and `transferIndex` are published: the next table is
    published under the exclusive value and the resizing value is stored last (`ResizeTransfer.start`).

## Figures

A table in the middle of a resize cannot be generated from a single-threaded run. Forwarding nodes in some slots and two
tables alive at once exist only while threads are inside the resize, so the protocol is drawn by hand above. The layout
of a `ForwardingNode`, its single field `nextTable` and its hash, is in chapter 02. What can be generated is the state
before and after a resize that one thread ran inside one put.

![A table of 16 slots holding 11 mappings. Slot 0 holds a chain of 2 nodes in next order: key 0 (hash 0, value v0), then key 16 (hash 16, value v16). Slot 1 holds one node: key 1 (hash 1, value v1). Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 35 (hash 35, value v35). Slot 5 holds a chain of 2 nodes in next order: key 5 (hash 5, value v5), then key 21 (hash 21, value v21). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 9 holds one node: key 25 (hash 25, value v25). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Empty slots: 2, 4, 6, 8, 10 to 11, 13, 15.](figures/resize-default-before.svg)

A default map with eleven mappings: 16 slots, and the next put is the twelfth.

![A table of 32 slots holding 12 mappings. Slot 0 holds one node: key 0 (hash 0, value v0). Slot 1 holds one node: key 1 (hash 1, value v1). Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 35 (hash 35, value v35). Slot 5 holds one node: key 5 (hash 5, value v5). Slot 7 holds one node: key 7 (hash 7, value v7). Slot 10 holds one node: key 10 (hash 10, value v10). Slot 12 holds one node: key 12 (hash 12, value v12). Slot 14 holds one node: key 14 (hash 14, value v14). Slot 16 holds one node: key 16 (hash 16, value v16). Slot 21 holds one node: key 21 (hash 21, value v21). Slot 25 holds one node: key 25 (hash 25, value v25). Empty slots: 2, 4, 6, 8 to 9, 11, 13, 15, 17 to 20, 22 to 24, 26 to 31.](figures/resize-default-after.svg)

The same map after the twelfth put, the one that ran the resize: 32 slots. Look at the three cases of a split. The keys
0 and 16 shared slot 0 and **separated**: the hash bit worth 16 (the old length) is clear in 0, so it stays in slot 0,
and set in 16, so it moved to slot 16. The keys 5 and 21 did the same, to slots 5 and 21. The keys 3 and 35 shared slot
3 and stayed **whole**: the bit is clear in both, so both are low, the chain is the last run and was reused with no
copying. The key 25 was alone in slot 9 and **moved**, as a single node, to the high half, slot 25, while 1, 7, 10, 12
and 14 stayed in their slots.

![A table of 64 slots holding 47 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Slot 1 holds a chain of 7 nodes in next order: key 1 (hash 1, value v1), then key 65 (hash 65, value v65), then key 129 (hash 129, value v129), then key 193 (hash 193, value v193), then key 257 (hash 257, value v257), then key 321 (hash 321, value v321), then key 385 (hash 385, value v385). Slot 2 holds a chain of 7 nodes in next order: key 2 (hash 2, value v2), then key 66 (hash 66, value v66), then key 130 (hash 130, value v130), then key 194 (hash 194, value v194), then key 258 (hash 258, value v258), then key 322 (hash 322, value v322), then key 386 (hash 386, value v386). Slot 3 holds a chain of 7 nodes in next order: key 3 (hash 3, value v3), then key 67 (hash 67, value v67), then key 131 (hash 131, value v131), then key 195 (hash 195, value v195), then key 259 (hash 259, value v259), then key 323 (hash 323, value v323), then key 387 (hash 387, value v387). Slot 4 holds a chain of 7 nodes in next order: key 4 (hash 4, value v4), then key 68 (hash 68, value v68), then key 132 (hash 132, value v132), then key 196 (hash 196, value v196), then key 260 (hash 260, value v260), then key 324 (hash 324, value v324), then key 388 (hash 388, value v388). Slot 5 holds a chain of 7 nodes in next order: key 5 (hash 5, value v5), then key 69 (hash 69, value v69), then key 133 (hash 133, value v133), then key 197 (hash 197, value v197), then key 261 (hash 261, value v261), then key 325 (hash 325, value v325), then key 389 (hash 389, value v389). Slot 6 holds a chain of 3 nodes in next order: key 6 (hash 6, value v6), then key 70 (hash 70, value v70), then key 134 (hash 134, value v134). Empty slots: 7 to 63.](figures/tree-split-before.svg)

A larger map, 64 slots and 47 mappings, one put below its threshold. Slots 1 to 5 hold chains of seven, slot 6 a chain
of three, and slot 0 is a tree bin; chapter 06 reads the tree.

![A table of 128 slots holding 48 mappings. Slot 0 holds a chain of 5 nodes in next order: key 0 (hash 0, value v0), then key 128 (hash 128, value v128), then key 256 (hash 256, value v256), then key 384 (hash 384, value v384), then key 512 (hash 512, value v512). Slot 1 holds a chain of 4 nodes in next order: key 257 (hash 257, value v257), then key 129 (hash 129, value v129), then key 1 (hash 1, value v1), then key 385 (hash 385, value v385). Slot 2 holds a chain of 4 nodes in next order: key 258 (hash 258, value v258), then key 130 (hash 130, value v130), then key 2 (hash 2, value v2), then key 386 (hash 386, value v386). Slot 3 holds a chain of 4 nodes in next order: key 259 (hash 259, value v259), then key 131 (hash 131, value v131), then key 3 (hash 3, value v3), then key 387 (hash 387, value v387). Slot 4 holds a chain of 4 nodes in next order: key 260 (hash 260, value v260), then key 132 (hash 132, value v132), then key 4 (hash 4, value v4), then key 388 (hash 388, value v388). Slot 5 holds a chain of 4 nodes in next order: key 261 (hash 261, value v261), then key 133 (hash 133, value v133), then key 5 (hash 5, value v5), then key 389 (hash 389, value v389). Slot 6 holds a chain of 2 nodes in next order: key 134 (hash 134, value v134), then key 6 (hash 6, value v6). Slot 64 holds a chain of 4 nodes in next order: key 64 (hash 64, value v64), then key 192 (hash 192, value v192), then key 320 (hash 320, value v320), then key 448 (hash 448, value v448). Slot 65 holds a chain of 3 nodes in next order: key 321 (hash 321, value v321), then key 193 (hash 193, value v193), then key 65 (hash 65, value v65). Slot 66 holds a chain of 3 nodes in next order: key 322 (hash 322, value v322), then key 194 (hash 194, value v194), then key 66 (hash 66, value v66). Slot 67 holds a chain of 3 nodes in next order: key 323 (hash 323, value v323), then key 195 (hash 195, value v195), then key 67 (hash 67, value v67). Slot 68 holds a chain of 3 nodes in next order: key 324 (hash 324, value v324), then key 196 (hash 196, value v196), then key 68 (hash 68, value v68). Slot 69 holds a chain of 3 nodes in next order: key 325 (hash 325, value v325), then key 197 (hash 197, value v197), then key 69 (hash 69, value v69). Slot 70 holds a chain of 2 nodes in next order: key 70 (hash 70, value v70), then key 198 (hash 198, value v198). Empty slots: 7 to 63, 71 to 127.](figures/tree-split-after.svg)

The same map after the 48th put: 128 slots. Look at slot 1. Before the resize its chain was 1, 65, 129, 193, 257, 321,
385. The bit 64 is clear in 1, 129, 257 and 385, which are low, and set in 65, 193 and 321, which are high. The last run
is the single node 385, because 321 is high and 385 is low again. It is reused as it is. The nodes before it that belong
to the low half, 1, 129 and 257, are copied and each is put in front of what the low half already holds, so the low half
reads 257, 129, 1, 385: the order of the copies is reversed. The high half has no reused run, because the reused run is
the low node 385. All three high nodes are copies, each put in front of the last, so slot 65 reads 321, 193, 65,
reversed again. Slot 6 shows the same with a last run in the high half: it was 6, 70, 134, 198, and the last run is 198,
so the high half is 70, 198 and the low half reads 134, 6. A reader never notices the reversal, because the order of a
chain carries no meaning.

Step through this in the [interactive player](interactive/index.html), or type your own keys.

## Where the reference does it differently

One thing: the per-thread state of the JDK's `transfer` method, its stride, bound, index, `advance` and `finishing`
flags and the forwarding node, are locals of a method of about 200 lines, and here they are the fields of a
`ResizeTransfer` object whose methods name the steps (`advanceCursor`, `claimStride`, `step`, `finishOrLeave`,
`transferBin`, `splitListBin`, `publishSplitBin`), and `SizeControl` names the tests on `sizeControl` that the JDK
writes inline. The protocol, the arithmetic and the order of the writes of a resize are the JDK's, with three deliberate
differences that exist because a table can shrink and so reach the same length twice, which returns the same value of
`sizeControl` for a different table: a start takes the exclusive value first and publishes the resizing value last, a
join works on the tables it reads after it is counted, and fullness is decided from the resizer count alone (invariants
9 to 11; the reasoning is in the design page on shrink on clear). The reference module stays verbatim.

## Life

A table is allocated once, when the first mapping is put. After that, each resize runs from the put that makes the count
reach the threshold to the commit of the next table, and in between the old table and the next table are both alive: the
old one filling with forwarding nodes from its last slot to its first, the next one filling with the moved buckets.
Writers to buckets that have not moved yet go on working on the old table, each under its own bucket lock, and the
resize waits for that lock when it reaches the bucket. Writers to moved buckets help and then work on the next table. At
the commit, the old table becomes unreachable and is collected, and `sizeControl` holds the threshold of the new length.
A resize only doubles; the one path that makes a table shorter is the clearing transfer of a policy with shrink on
clear, above.

## What this means for the code

- Treat `table` as something that can be replaced between any two reads: read it once into a local per attempt, and
  after `helpTransfer` retry on the table it returns, never on the one you had.
- Never look for a mapping by assuming that the slot you read is the final home of a hash: a forwarding node means "look
  in `nextTable`", and `ForwardingNode.find` is the way.
- A change to the split must keep the order of the two writes in `publishSplitBin`: halves first, forwarding node last.
- A change to the constants (stride, resizers) changes the work split between threads, not the result; the invariants
  above do not mention them.
- Do not copy a bucket's order into a test: a resize reverses the copied nodes of a chain.

## Check yourself

1. At which put does a default map resize, and why in that put and not the next one?
2. Why are readers never blocked by a resize, and why do they never join it?
3. What does a forwarding node promise about the order of two writes, and who makes it true?
4. How does a thread claim a stride, in which direction does the claim move, and why does that rarely cause contention?
5. Who commits the new table, and what is the final sweep for?
6. A bucket is split. What are its two halves, which bit decides which node goes to which, and which nodes of a chain
   are copied?
7. What happens when the memory for the next table cannot be allocated, and what does the map do afterwards?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [04 Size control](04-size-control.md). Next: [06 Treeify and untreeify](06-treeify-and-untreeify.md).
