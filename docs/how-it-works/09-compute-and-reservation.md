# 09 Compute and reservation

Up: [How it works](README.md). Previous: [08 Put](08-put.md). Next: [10 Remove and clear](10-remove-and-clear.md).

`computeIfAbsent`, `computeIfPresent`, `compute` and `merge` run a function of the caller's while they hold the lock of
the bucket, so that the read, the function and the write are one atomic step for that key. An occupied bucket has a
first node to lock. An empty one has none, so the map first puts a placeholder into the slot, the reservation node, and
locks that. The function must be short, and it must not touch this map.

## What it is

The four methods have the same skeleton as `put` (chapter 08): a loop that reads the slot, handles an empty slot, a
forwarding node and a locked bucket, and ends in `finishInsertion` or `finishWithoutTreeify`. What is new is the
function that runs inside the locked block, and the one case where there is no node to lock.

**The reader path.** The thread that computes finds its bucket as every thread does: it reads the volatile field `table`
once per attempt, reads the slot with acquire ordering through `nodeAt` (chapter 01), and reads `hash` (final), `next`
and `value` (volatile) of the nodes it walks. A reader of the same bucket reads the same fields; what it meets is the
subject of the next paragraphs. A reservation node is found by its hash, -3, which is negative like every control node,
so `get` calls its `find`, which returns null: a key that is being computed reads as absent (chapter 07).

**An empty slot.** `computeIfAbsent` and `compute` call `reserveBinThenCompute`. The steps, in this order:

1. It creates a `ReservationNode`. It holds no key and no value; its layout is in chapter 02.
2. It does `synchronized (reservation)`: the thread takes the monitor of the node BEFORE the node is visible to anyone.
3. It compare-and-sets the slot from null to the reservation (`compareAndSetNodeAt`). If another thread filled the slot
   first, the compare-and-set loses, the method returns null, and the caller's loop starts again.
4. It calls the caller's function with the key (for `compute` the function is called with the key and null). This runs
   under the monitor of the reservation.
5. In a `finally` it writes the result back into the slot with `setNodeAt`, a release write: the new `MapNode` if the
   function returned a value, null if it returned null or threw. The slot is therefore never left reserved.
6. It returns a `BinUpdate` of the computed value, a `sizeDelta` of 1 or 0, and a `binLength` of 1, and the caller runs
   `finishInsertion`.

While the reservation is in the slot, a reader gets null, as said. Another writer that arrives at this bucket reads the
reservation as the head and does `synchronized (first)`: it blocks on the monitor until the first thread has left the
block. By then the `finally` has replaced the reservation, so the check `first.isSameNodeAs(nodeAt(table, index))` fails
and the writer starts again, now on a real node or on an empty slot. A resize that reaches the bucket does the same,
`synchronized (first)`, and waits for the lock too (chapter 05).

`computeIfPresent` and `merge` are different at an empty slot. `computeIfPresent` returns null: there is nothing to
change, so nothing is reserved. `merge` has no function to run for an absent key (the function remaps an existing
value), so it publishes the node with one compare-and-set and no lock, like `put`, and calls `addCount(1,
EMPTY_BIN_LENGTH)`.

**An occupied slot.** The thread reads the first node. For a forwarding node it calls `helpTransfer`. `computeIfAbsent`
peeks at the head without the lock with `valueIfFirstNodeHasKey`, and returns a present value at once, which is why a
`computeIfAbsent` of a key that is there does not run the function and takes no lock when the key is the first node. In
the other cases the thread does `synchronized (first)`, checks `first.isSameNodeAs(nodeAt(table, index))` (a null answer
means retry), and dispatches on the head, as `put` does:

| Method | Bucket code for a chain | Bucket code for a tree bin | Ends with |
|--------|-------------------------|----------------------------|-----------|
| `computeIfAbsent` | `MapListBin.computeIfAbsent` | `MapTreeBinOps.computeIfAbsent` | `finishInsertion` |
| `computeIfPresent` | `MapListBin.computeIfPresent` | `MapTreeBinOps.computeIfPresent` | `finishWithoutTreeify` |
| `compute` | `MapListBin.compute` | `MapTreeBinOps.compute` | `finishInsertion` |
| `merge` | `MapListBin.merge` | `MapTreeBinOps.merge` | `finishInsertion` |

A reservation node found here, under the lock, is a recursive update, and `rejectReservation` throws.

**The function runs while the bucket lock is held.** Every other writer of this bucket waits for it, and so does a
resize that reaches the bucket. So the function must be short. And it must not touch this map: the Javadoc rule of the
class is "The mapping function must not modify this map during computation".

**A null result.** What the function returns decides the write. For `computeIfAbsent` a null result adds nothing, and
the mapping stays absent. For `compute`, `computeIfPresent` and `merge`, a null result REMOVES the mapping if there is
one: `remapMatch` calls `ListBin.unlink` in a chain, and `applyRemapped` calls `removeAndUntreeifyIfSmall` in a tree bin
(chapter 10), and the `sizeDelta` is -1. For `compute` of an absent key a null result changes nothing.

**`computeIfPresent` never treeifies.** It never adds a node, so it has no use for the length of the bucket.
`finishWithoutTreeify` records the `sizeDelta` and returns the result, and does not call `treeifyBin`. The other three
can add a node and go through `finishInsertion`.

![Flowchart, top to bottom. Nodes: start: compute family: read table once, read the slot; alloc: table unallocated? (a question); init: initTable, read again; empty: slot is null? (a question); reserve: reserveBinThenCompute: lock a new ReservationNode, CAS it into the slot; absent: return null; cas: CAS a new node, no function, addCount(1); run: run the function, finally put the node or null in the slot; forwarding: forwarding node? (a question); help: helpTransfer, continue; peek: computeIfAbsent and the head has the key? (a question); present: return the present value, no lock; lock: synchronized (first), first still first?; dispatch: dispatch: chain, tree bin, or reservation (throws); function: MapListBin or MapTreeBinOps runs the function under the lock; result: result null? (a question); write: value written in place or a node appended; remove: the mapping is removed: unlink or removeAndUntreeifyIfSmall; finish: finishInsertion (computeIfPresent: finishWithoutTreeify). Edges: start to alloc; alloc to init (yes); init to start; alloc to empty (no); empty to reserve (yes: computeIfAbsent or compute); empty to absent (yes: computeIfPresent); empty to cas (yes: merge); reserve to run; empty to forwarding (no); forwarding to help (yes); forwarding to peek (no); peek to present (yes); peek to lock (no); lock to dispatch; dispatch to function; function to result; result to write (no); result to remove (yes, compute / computeIfPresent / merge); run to finish; write to finish; remove to finish.](figures/09-compute-steps.svg)

**Recursive update.** A function that changes the map from inside a compute breaks the lock protocol, and two cases are
detected and fail with `IllegalStateException` whose message is `ListBin.RECURSIVE_UPDATE`:

- A function that puts into the same bucket. In a chain, `appendComputed` appends the computed node after the walk, and
  first checks that the last node it walked still has no `next`. If the function appended a node of its own meanwhile,
  `last.next` is not null and the method throws. (The check is in the list code; the tree code has no counterpart.)
- A function that computes into the same empty bucket. The thread is already inside the monitor of the reservation, and
  monitors are reentrant, so the inner call is not blocked; it reads the slot, finds the reservation as the head, does
  `synchronized (first)` without waiting, and `rejectReservation` throws. A DIFFERENT thread can never see a reservation
  as the head under the lock, because the `finally` replaces it before the monitor is released.

Not detected: a function that touches ANOTHER bucket of the same map. It runs without any error, and it can wait for a
lock held by a thread that waits for ours, or for a resize that waits for the bucket we hold, which is a deadlock. The
rule is the Javadoc's and the code cannot enforce it: the function must not modify this map.

![State diagram, top to bottom. States: Empty: Empty, the slot is null, readers get null; Reserved: Reserved, the slot holds a ReservationNode, locked by the computing thread, readers get null; Node: Real node, the slot holds the new MapNode, readers get the value. Transitions: the start to Empty; Empty to Reserved (the thread locks a new ReservationNode and compare-and-sets it into the slot); Empty to Empty (the compare-and-set lost, another thread filled the slot, the caller retries); Reserved to Node (the function returned a value, finally sets the node with a release write); Reserved to Empty (the function returned null or threw, finally sets null); Node to the end.](figures/09-reservation-states.svg)

What the generator cannot draw: another thread blocked on the reservation, and the exception paths. The figure below was
captured on one thread, from inside the function.

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| a slot, `table[i]` | `HashNode` | element of an array, `TableAccess` | `compareAndSetNodeAt` null to the reservation; `setNodeAt` (release) in the `finally` | the function starts, the function ends |
| `hash` of a `ReservationNode` | `int` | final | the constructor | once; -3 |
| the monitor of the reservation | | `synchronized` | the computing thread | from before the node is published until the function returns |
| `next` of a node | `ElementNode` | volatile | the thread that holds the bucket lock | a node is appended, or unlinked on a null result |
| `value` of a map node | `V` | volatile | the thread that holds the bucket lock | the function's result is written in place |

`ReservationNode` holds no field of its own; its layout is in chapter 02. `BinUpdate` (chapter 08) carries the result
out of the locked block: for a computation into an empty slot it is the computed value, 1 or 0, and 1 as `binLength`.

## Invariants

1. A reservation is locked before it is published, so no other thread can hold its monitor first
   (`reserveBinThenCompute`).
2. The slot never stays reserved: the `finally` replaces the reservation with the real node or with null, even when the
   function throws (`reserveBinThenCompute`).
3. A reader that finds a reservation gets null; a writer that finds one blocks on its monitor and then starts again
   (`ReservationNode.find`, `putInBin` and its siblings).
4. The function of a compute runs while the monitor of the bucket is held (`reserveBinThenCompute`, `MapListBin`,
   `MapTreeBinOps`).
5. A null result removes a mapping in `compute`, `computeIfPresent` and `merge`, and adds nothing in `computeIfAbsent`
   (`remapMatch`, `applyRemapped`, `appendComputed`).
6. `computeIfPresent` never treeifies: it ends in `finishWithoutTreeify` (`computeIfPresent`).
7. A function that puts into its own bucket fails with `ListBin.RECURSIVE_UPDATE` (`appendComputed`,
   `rejectReservation`).

## Figures

![A table of 16 slots holding 2 mappings. Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19). Slot 5 holds a reservation node. Empty slots: 0 to 2, 4, 6 to 15.](figures/compute-reservation-during.svg)

A 16-slot map with the keys 3 and 19 (a chain of two in slot 3), captured from INSIDE the function of
`computeIfAbsent(5, function)`. Slot 5 holds a reservation node and the neighbours are untouched. There are still two
mappings: `addCount` runs after the function returns. The state was captured by the function itself, with the
generator's own reflective reader of the table. A public method of the map, `get` or `size`, would not do here: a call
of a modifying method from inside the function would throw the recursive update. That is the reason the generator reads
fields and does not call methods.

![A table of 16 slots holding 3 mappings. Slot 3 holds a chain of 2 nodes in next order: key 3 (hash 3, value v3), then key 19 (hash 19, value v19). Slot 5 holds one node: key 5 (hash 5, value v5). Empty slots: 0 to 2, 4, 6 to 15.](figures/compute-reservation-after.svg)

The call has returned. Slot 5 holds a chain of one, the real node, and there are three mappings. The reservation was
replaced by one release write in the `finally`, and `finishInsertion` added 1 to the count.

## Life

A reservation lives for the length of one function call. It is created before the function, it is the only thing in the
slot while the function runs, and it is garbage as soon as the `finally` has run. It is never in a table that is
published after a resize, because a resize cannot move a bucket whose lock is held, and it cannot take that lock until
the function is over.

## Where the reference does it differently

The decisions are the JDK's. `reserveBinThenCompute` isolates the reservation protocol in one method: in the JDK the
same sequence (reserve, lock, compute, finally) is written out inside both `computeIfAbsent` and `compute`. The compute
family shares one shape: each method has an `...InBin` method that holds the lock and dispatches, and the bucket code is
in `MapListBin` and `MapTreeBinOps`, which return a `BinUpdate`. The name `finishWithoutTreeify` says why
`computeIfPresent` differs from the others.

## What this means for the code

- A function given to a compute method must be short, must not block, and must not read or write this map, or call
  anything that does. It runs under the lock of its bucket.
- Do not use a compute method to hold a lock around work that does not belong to the key: the bucket's other keys wait.
- A new compute-style operation on an empty slot reserves the slot, locks the reservation before publishing it, and
  replaces it in a `finally`. Never publish a reservation first and lock it afterwards.
- Treat the recursive-update exceptions as a bug in the caller; they are detected only in the two cases above.

## Check yourself

1. Why does an empty bucket need a reservation at all?
2. What does a concurrent `get` of the key under computation return, and why?
3. Why must the function be short, and what must it not do?
4. How is a recursive update detected, in both of the detected cases? Which case is not detected?
5. Why does `computeIfPresent` never treeify?
6. What does a null result mean for each of `computeIfAbsent`, `computeIfPresent`, `compute` and `merge`?
7. What happens to a reservation when the function throws?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [08 Put](08-put.md). Next: [10 Remove and clear](10-remove-and-clear.md).
