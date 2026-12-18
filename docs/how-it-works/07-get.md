# 07 Get

Up: [How it works](README.md). Previous: [06 Treeify and untreeify](06-treeify-and-untreeify.md). Next: [08 Put](08-put.md).

A `get` is a lock-free read. It computes the spread hash of the key, reads the table once, reads one slot, and then
either walks a chain or asks the node in the slot to find the key itself, because a slot can hold a control node. It
never takes a monitor, never allocates, never waits for a writer and never restarts. What it returns is what was visible
at the moment it read each field, which is why a `get` that runs alongside a `put` sees the mapping or does not, and
never sees a half-built node.

## What it is

`ViewlessConcurrentHashMap.get(key)` is one straight path with three exits.

**The reader path.** A reader reads the field `table` first. It is volatile, and the reader reads it exactly once and
keeps the array in a local variable, so that everything after it works on one table even if a resize replaces the field
meanwhile. If the table is null or has length 0 the answer is null. Otherwise the reader computes the index with
`tableIndex(hash, length)` and reads the slot with `TableAccess.nodeAt`, which is an array read with acquire ordering
(chapter 01). A null slot answers null. A node in the slot is read through its own fields: `hash`, which is final, then
`next` and `value`, which are volatile. These are the only reads a lookup makes: `table`, the slot, and then `next` and
`value` of the nodes it walks.

What happens next depends on the sign of `first.hash`, because the hash of a control node is negative (-1, -2 and -3)
and the spread hash of a key never is (chapter 01):

- A **normal hash** means the head is a map node. `valueInChain` walks the chain from it. At each node `matches`
  compares the hash first and calls `equals` only if the hashes are equal (`hasKey` tries identity before `equals`); the
  walk continues through `next` and ends at a match, which returns `value`, or at the end of the chain, which returns
  null. The head is cast to a map node once, at the boundary named `MapNodes.boundary`, and the rest of the walk is
  typed.
- A **negative hash** means a control head, and the head answers by itself: `first.find(hash, key)`. There is no `if` on
  the kind in `get`; each control class overrides `find` (the section below says what each one does).

![Flowchart, top to bottom. Nodes: start: get(key): hash = spreadHash(key.hashCode()); read: read table once (volatile); allocated: table null or empty? (a question); absent: return null; slot: first = nodeAt(table, tableIndex(hash, length)) (acquire); empty: first is null? (a question); sign: first.hash is normal (not negative)? (a question); chain: valueInChain: walk next, hash then equals; control: first.find(hash, key); hit: return value of the match, or null at the end; kind: kind of the control head (a question); forward: follow nextTable, then search that bin; tree: scan the list form or search the tree, by lockState; reserved: return null. Edges: start to read; read to allocated; allocated to absent (yes); allocated to slot (no); slot to empty; empty to absent (yes); empty to sign (no); sign to chain (yes); sign to control (no); chain to hit; control to kind; kind to forward (forwarding node); kind to tree (tree bin); kind to reserved (reservation node); forward to hit; tree to hit.](figures/07-get-steps.svg)

The three control heads, as `get` meets them:

- `ForwardingNode.find` follows `nextTable` to the bin of the new table that the key hashes to, and searches there. It
  does so in a loop, not by recursion: if that bin is itself a forwarding node (the table was resized again) it follows
  that one too, and a control node of another kind answers with its own `find`. A reader therefore never blocks on a
  resize; it is sent to the table that already holds the mapping (chapter 05).
- `ReservationNode.find` returns null. A reservation stands in an empty slot while a `computeIfAbsent`, `compute` or
  `merge` runs the caller's function, so a key that is being computed reads as absent until the function returns
  (chapter 09).
- `TreeBin.find` is the one with a lock to respect. The tree bin keeps its nodes twice: in a red-black tree under
  `root`, and in a list under `first`, linked through `next` (chapter 06). The list form is always complete but is in no
  particular key order, so a reader that scans it looks at every node it meets. The word `lockState` says which form a
  reader may use. For each attempt the reader reads `lockState` once. If `TreeBinLockState.excludesReaders` says that a
  writer holds the lock (`WRITER`) or waits for it (`WAITER`), the reader does not wait: it compares the current list
  node and moves to the next one, and reads `lockState` again at the next attempt. Otherwise it tries to add `READER` to
  the word with a compare-and-set, and if that wins, `searchTreeAsReader` searches the tree from `root` with
  `findTreeNode`. In the `finally` it leaves with `getAndAdd(-READER)`; the last reader out, the one that saw exactly
  `READER | WAITER` (`isLastReaderLeavingWithWaitingWriter`), unparks the `waiter` thread, which is the writer that
  waits to restructure the tree.

Three more public methods are the same path. `containsKey(key)` is `get(key) != null`, which is exact because a mapping
never holds a null value. `getOrDefault(key, defaultValue)` returns the default when `get` returns null.

**Weak consistency.** A `get` takes no snapshot. Each read it makes sees the latest write that is visible to it, and
that is all. A `get` that overlaps a `put` of the same key returns the previous mapping or the new one, and a `get` that
overlaps a `remove` returns the value or null; it never returns a node that is half built, because a node is published
by a volatile or release write after its constructor has run. Chapter [15](15-memory-model.md) lists every write and
read and the happens-before edge between them.

What the generator cannot draw: a reader parked inside the tree bin protocol (readers never park; only a writer does), a
writer waiting for the readers to leave, and a forwarding node met by a `get`. All three exist only while several
threads are inside the map, and the generator builds every map on one thread. The state diagram below shows the first
two from the reader's side, and the flowchart above shows the third.

![State diagram, top to bottom. States: Free: Free, lockState is 0, a reader enters the tree; Inside: Readers inside, lockState is READER (4) per reader, another may enter; Held: Writer holds, WRITER (1) is set, a reader scans the list form; Draining: Writer waits, WAITER (2) is set, a reader scans the list form. Transitions: the start to Free; Free to Inside (a reader adds READER with a compare-and-set); Inside to Inside (a reader enters or leaves, the count changes by READER); Inside to Free (the last reader leaves with getAndAdd(-READER)); Free to Held (a writer sets WRITER); Inside to Draining (a writer sets WAITER and parks); Draining to Held (the last reader leaves and unparks the waiter, the writer sets WRITER); Held to Free (the writer stores UNLOCKED).](figures/07-tree-bin-read-lock-states.svg)

The diagram is the lock word as the reader sees it. The reader's rule is the same in every state: if `WRITER` or
`WAITER` is set, scan the list; otherwise enter. The writer's side of the same word is chapter 08.

## Fields

| Name | Type | Kind and read ordering | Who writes it | When |
|------|------|------------------------|---------------|------|
| `table` | `HashNode[]` | volatile, read once per `get` | the core (chapter 01) | allocation, the end of a resize |
| a slot, `table[i]` | `HashNode` | acquire, through `TableAccess.nodeAt` | `compareAndSetNodeAt`, `setNodeAt` | an insertion into an empty slot, a change of the first node |
| `hash` of a node | `int` | final; its sign says map node or control head | the node constructor | once |
| `next` of a node | `ElementNode` | volatile | the thread that holds the bin lock | append, unlink |
| `value` of a map node | `V` | volatile | the thread that holds the bin lock; a `put` of an existing key | replace in place |
| `lockState` of a tree bin | `int` | volatile, read once per attempt; changed by compare-and-set and `getAndAdd` | readers (`READER`), the writer (`WRITER`, `WAITER`) | a reader enters or leaves; a writer restructures the tree |
| `first` of a tree bin | `TreeNode` | volatile | the writer, under the bucket lock | the head of the list form |
| `root` of a tree bin | `TreeNode` | plain; read after the reader's compare-and-set on `lockState` | the writer, under the root lock | rotation, insertion, removal |
| `waiter` of a tree bin | `Thread` | volatile | the waiting writer | a writer parks, then clears it |

The bits of `lockState`, quoted from the code:

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `UNLOCKED` | `TreeBinLockState` | 0 | no writer, no waiting writer, no reader |
| `WRITER` | `TreeBinLockState` | 1 | a writer holds the root lock |
| `WAITER` | `TreeBinLockState` | 2 | a writer waits for the readers to leave |
| `READER` | `TreeBinLockState` | 4 | added by each reader inside, so the count is the word divided by 4 |

## Invariants

1. A `get` reads `table` exactly once and works on that array only (`get`).
2. A `get` takes no lock and makes no write to the map, except that a reader of a tree bin adds and subtracts `READER`
   in `lockState` (`get`, `TreeBin.find`).
3. A slot is read with acquire ordering, so a node found in it is fully built (`nodeAt`).
4. A reader never waits for a writer: when `WRITER` or `WAITER` is set it scans the list form of the tree bin, which is
   always complete (`TreeBin.find`, `excludesReaders`).
5. Every reader that adds `READER` takes it away again, in a `finally`, and the last one out wakes a waiting writer
   (`searchTreeAsReader`, `wakeWaitingWriter`).
6. A control head answers `find` itself, and a reservation node answers null (`ReservationNode.find`).
7. A `ForwardingNode` is followed iteratively to the table that holds the mapping (`ForwardingNode.find`).

## Figures

![A table of 64 slots holding 13 mappings. Slot 0 holds a tree-bin head whose root is the node with key 192. The tree, node by node: key 0 is black, left child none, right child none; key 64 is red, left child 0, right child 128; key 128 is black, left child none, right child none; key 192 is black, left child 64, right child 320; key 256 is black, left child none, right child none; key 320 is red, left child 256, right child 448; key 384 is red, left child none, right child none; key 448 is black, left child 384, right child 512; key 512 is red, left child none, right child none. The nodes are also linked through next, starting at the head's first, in the order of keys 0, 64, 128, 192, 256, 320, 384, 448, 512. Slot 1 holds a chain of 3 nodes in next order: key 1 (hash 1, value v1), then key 65 (hash 65, value v65), then key 129 (hash 129, value v129). Slot 2 holds one node: key 2 (hash 2, value v2). Empty slots: 3 to 63.](figures/lookup-shapes.svg)

One table of 64 slots with 13 mappings, built to show every shape a `get` meets when no other thread is running. A
lookup of the key 0 hashes to slot 0, a tree bin. `first.hash` is negative, so `get` calls `TreeBin.find`. Nobody holds
the lock, so the reader adds `READER` to `lockState`, searches the tree from the root, the node with key 192, goes left
to 64 and again to 0, and leaves with `getAndAdd(-READER)`. A lookup of the key 129 hashes to slot 1, a chain of three:
the hash is normal, so `valueInChain` compares the keys 1 and 65 (the hashes differ, so `equals` is never called) and
returns the value of the third node. A lookup of the key 2 finds one node in slot 2 and returns its value. A lookup of
any key of slot 3 to 63, say the key 3, finds a null slot and returns null without reading a node.

Step through this in the [interactive player](interactive/index.html).

## Life

A `get` has no life of its own: it reads whatever the map is at that moment. What changes under it is the slot. A slot
that was null can be filled by a compare-and-set, a chain can be replaced by a tree bin or the other way round with one
release write (chapter 06), a bucket can be replaced by a forwarding node when the resize moves it (chapter 05), and an
empty slot can hold a reservation for the length of one function call (chapter 09). A reader that read the slot before
the change finishes on the bin it read, and that bin is still consistent: a replaced chain is left intact.

## Where the reference does it differently

The decisions are the JDK's. The dispatch on the head is different in form: the JDK's `get` tests `eh < 0` and calls
`find` through a cast. Here every control class overrides `find`, so `get` has one polymorphic call, and the cast of a
normal head to a map node is named `MapNodes.boundary`, so the one place where the typing of a chain starts is a name.
The tests of the lock word are named in `TreeBinLockState` (`excludesReaders`, `isLastReaderLeavingWithWaitingWriter`)
instead of being written inline as bit masks.

## What this means for the code

- Do not add a lock, an allocation or a retry loop to the read path. A reader that must wait for a writer breaks the
  rule that readers never block.
- Read `table` once and use the local variable. A second read can return another table, and the index computed from the
  first length is wrong for it.
- A new kind of bin overrides `find` and returns the mapping or null without blocking; `get` does not change.
- Never rely on a `get` to be atomic with anything else: it sees the map as it is when it reads, and a `containsKey` and
  a `get` in a row can disagree.

## Check yourself

1. What does a negative hash in the head of a slot mean to `get`, and who finds the key then?
2. Why does `get` never block, even while a writer holds the lock of a tree bin?
3. What does a `get` of a key that a `computeIfAbsent` is computing return, and why?
4. Which reads does a lookup of the third node of a chain make, in order, and with which ordering each?
5. What happens when a `get` meets a forwarding node?
6. In the figure, which nodes does a lookup of the key 129 compare, and in which order?
7. Which thread unparks a waiting writer, and when?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [06 Treeify and untreeify](06-treeify-and-untreeify.md). Next: [08 Put](08-put.md).
