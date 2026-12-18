# Shrink on clear: the clearing transfer

Up: [design](README.md).

Without the policy a table is only ever replaced by a longer one. A map that once held a million entries keeps a table
of two million slots after `clear()`, and an iteration or a second `clear()` of the emptied map still walks every slot.
This page describes the first shrinking member of [variation point 2](variation-points.md): a table that goes back to
its first length when it is cleared. Shrinking on removal is a different protocol and is not on this page.

## The trade

| | never (default) | shrink on clear |
|---|---|---|
| Memory after a peak | the largest table is kept | the table returns to the initial table length |
| Iteration and `clear()` of the emptied table | walk the largest table | walk the initial table |
| Clear, then refill to a similar size | free: the table already fits | every doubling is paid again, each cycle |
| Garbage at a clear | none | the old table, at once |
| `get`, `put`, `remove` | unchanged | unchanged |

The third row is why the default stays never: a table that is reused as a buffer, filled and cleared in a loop, loses.
The policy is for tables that peak and then stay small, and for many tables most of which are emptied.

## The form: a policy field

`TablePolicy.shrinkOnClear`, a boolean, default false, set by `withShrinkOnClear(boolean)`. It is read once, at the
start of `clearTable`, which is a cold path, so by the mechanism rule of [variation points](variation-points.md) it
may be a policy value. It adds no field to a table: the table holds one policy reference whatever the policy says. A
class is kept for variations that change the fields of the object or the code of a hot path; this one changes
neither, and as a policy it reaches the generic map, the viewless map, the set and the primitive collections
together, and composes with the other policy values.

`TablePolicy.SMALL` does not set it. Whether it should is decided from the retention rows and the refill benchmark.

## Why a table cannot simply be swapped

`clearTable` empties one bucket at a time under that bucket's lock. If it then stored a short table in `table`, a
`put` that had read the old table and landed in a bucket already emptied would insert into a table nobody reads: a
lost insert. The one safe way to replace a table is the way a resize does it: every bucket of the old table ends as a
forwarding node, so a writer that arrives late is sent on.

## The clearing transfer

A clearing transfer is a resize that moves nothing. With `old` the current table and `initial` the policy's initial
table length:

1. **When.** Only if the policy asks for it and `old` is longer than `initial`. Otherwise the plain clear runs.
2. **Claim.** Read `sizeControl`, then `table`, then compare-and-set `sizeControl` from the value read to the
   exclusive value, then read `table` again. If `sizeControl` was already busy or the compare-and-set fails, the
   clear does not wait: it runs the plain clear, which helps a growth it meets, and the table is not shortened this
   time. If the second read is not the table of the first, the claim was won on a stale reading: put back the value
   read and run the plain clear (see "What shrinking breaks"). Shrinking is best effort under contention and
   certain when the clear runs alone.
3. **Exclusive.** No thread joins a clearing transfer: it holds the exclusive value for its whole length, and
   `nextTable` stays null. Every existing start or join path declines; the code names each of those paths.
4. **Buckets.** Allocate the short table and one forwarding node to it. For each index of `old`: an empty slot is
   changed to the forwarding node by compare-and-set; an occupied one is locked, checked to be still the head,
   counted, and replaced by the forwarding node. Nothing is copied.
5. **Commit.** Store the short table in `table`, then release `sizeControl` with the resize threshold of the short
   table. Then subtract the mappings counted, without a resize check, as the plain clear does. The release is in a
   `finally`: if the short table could not be allocated, nothing was touched and `sizeControl` goes back to the value
   the claim replaced.

During the transfer a `get` that meets the forwarding node looks in the short table; a writer that meets it retries
on the short table. A key can never be in both tables: a writer starts from `table`, which is still `old`, and
reaches the short table only through the forwarding node of its bucket, which is stored when that bucket's mappings
are dropped. Writers that fill the short table before the commit may leave it over its threshold; the next counted
insert after the commit starts the growth, as after any resize that lags.

## What shrinking breaks: a value of `sizeControl` can come back

The resize protocol as inherited has a thread read `sizeControl` and `table`, win a compare-and-set on `sizeControl`,
and then act on the table it read before. That is safe only while a value of `sizeControl` never returns for a
different table. With tables that only grow it never does: the threshold rises with every table, and the resize stamp
is a function of the length. A table that shrinks and grows again reaches the same length twice, so the same
threshold and the same stamp return for a different table. A thread that stalled between its reads and its
compare-and-set can then win on the old reading:

- **A stale start.** It starts a resize of the old table. Every bucket there is a forwarding node, so nothing moves,
  and the commit publishes an empty table over the live one. Every mapping is lost.
- **A stale join.** It is counted into the live resize but claims strides for the old table, and if it is the last
  to leave it commits the old next table.

Three rules close this. They apply to every table, with or without the policy, because the code is shared; for a
table that never shrinks they change nothing that can be observed.

1. **`table` changes only under the exclusive value of `sizeControl` or by the last counted resizer.** The exclusive
   value is the one that guards the first allocation. No thread can join it: a join is a compare-and-set from a
   resizing value.
2. **A thread that has won a compare-and-set on `sizeControl` trusts nothing it read before.**
   - A start (of a growth, of a presize, of a clearing transfer) wins the exclusive value first, then reads `table`
     again. If it is not the table it meant, it puts back the value it read and leaves; its caller reads the state
     again. Putting back is safe: the holder is alone, and the value it replaced was the live one.
   - A join is counted first, then reads `table` and `nextTable`, and works on those. They cannot change while it
     is counted, because only the last resizer to leave commits. A join that was aimed at an older resize therefore
     helps the live one, which is harmless.
3. **`sizeControl` holds a resizing value only while `nextTable` and `transferIndex` are published.** A growth
   allocates and publishes its next table under the exclusive value and only then stores the resizing value that
   lets others join. So a counted resizer always finds a next table. If the allocation fails, `sizeControl` is
   poisoned from the exclusive value, as before, and no resizing value was ever shown.

Whether a resize accepts another thread is read from `sizeControl` alone, from its resizer count, not by comparing
it with a stamp made from a table length the thread read earlier.

## Traversal across a shorter table

A traverser assumes that a forwarding node leads to a longer table: it reads the same index there and then the index
one old-table-length higher. Followed into a shorter table, that index is out of range and the traversal would end
with buckets of the old table unread.

The rule: **a forwarding node whose table is shorter than the table it stands in means "this bucket was cleared"**. A
traverser treats it as an empty bucket and moves on in the table it is in. It does not follow it. So a traversal
that started before the clear still reads every bucket of the old table not yet cleared, returns no mapping twice,
and does not return mappings inserted into the short table after the clear reached their bucket, which weak
consistency allows. The test is a comparison of two lengths inside the branch that already handles a forwarding node,
so the path of an ordinary bucket is unchanged.

A lookup through the forwarding node needs no change: it indexes the next table by that table's own length.

## Not chosen

- **A subclass `ShrinkingConcurrentHashMap`.** It would hold only the switch: the mechanism is in the shared core
  whichever way it is turned on. It would add a class beside every collection and could not be combined with another
  variation.
- **Waiting for a growth to end, then shrinking.** A clear that blocks on another thread's resize; best effort is
  simpler to state and to test.
- **Shrinking to the capacity the constructor asked for.** That number is not kept after the first allocation. The
  policy's initial table length is the one value every table has.
- **Following the forwarding node in a traversal.** Many old buckets share one short bucket, so mappings would be
  returned more than once.

## Evidence

- [Variation points](variation-points.md), point 2.
- [Manual 05](../how-it-works/05-lazy-allocation-and-resize.md): the forwarding protocol this reuses.
- [Manual 10](../how-it-works/10-remove-and-clear.md): the clear as it is without the policy.
