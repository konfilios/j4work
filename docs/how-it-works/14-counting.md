# 14 Counting

Up: [How it works](README.md). Previous: [13 Bulk operations](13-bulk-operations.md). Next: [15 Memory model](15-memory-model.md).

Every successful insertion and every successful removal changes the number of mappings by one, and the code that records
the change is a single method, `addCount(delta, binLength)`. It adds the delta to the striped counter of chapter 03,
and, when the caller allows it and the total is cheap to know, compares the total with the `sizeControl` of chapter 04
and starts or joins a resize. The hint `binLength` is what lets one method serve a put that may need a bigger table and
a removal that never does. Three public methods read the count, `size()`, `isEmpty()` and `mappingCount()`, and none of
them is exact while writers are active. This chapter follows the count from the write that changes it to the readers
that report it, and does not repeat what chapters 03 and 04 say about the counter cells and the field.

## What it is

The count belongs to the shared core, `ConcurrentHashTable`, so a map and a set count in exactly the same way. Its state
is three fields (`baseCount`, `counterCells`, `counterCellsLock`, chapter 03) and the threshold it is compared with is a
fourth (`sizeControl`, chapter 04). The operations are `CounterCells.add` and `CounterCells.sum`, which change and read
the counter cells, and `addCount` with its helpers `resizeIfNeeded` and `startOrJoinResize`, which decide about the
table.

**The reader path.** The count is not on the path that finds an element. A `get` reads the field `table` once
(volatile), reads a slot with acquire ordering through `nodeAt`, and then reads `next` and `value` (volatile), exactly
as chapter 07 says, and it never reads `baseCount`, a counter cell or `sizeControl`. The converse holds too: reading the
count reads no slot and no node, so no ordering is established between a count and the mappings it counts. That is the
whole reason for the word "estimate" in this chapter.

### Who counts

Every successful change of the number of mappings ends in one call of `addCount`:

- An insertion into an empty slot, by the compare-and-set of chapter 08, calls `addCount(1, EMPTY_BIN_LENGTH)` itself,
  because no bin lock was taken and no `BinUpdate` exists. `EMPTY_BIN_LENGTH`
  is 0.
- An insertion or removal under a bin lock returns a `BinUpdate` that carries `sizeDelta` (+1, -1 or 0) and `binLength`
  (the number of nodes visited in a chain, 2 for a tree bin). The layer hands it to
  `finishInsertion` after it has released the lock. `finishInsertion` first asks for a tree if `binLength` is at
  least 8 (chapter 06), and then calls `addCount(sizeDelta, binLength)`
  unless `sizeDelta` is 0. The `BinUpdate` documentation states the contract: `sizeDelta` "must be exactly the change of
  the number of elements the update made, or the count drifts".
- `remove`, `replace` and the other methods that end in `replaceNode`, and `clearTable`, call
  `addCount(delta, NO_RESIZE_CHECK)` themselves (chapter 10); `clearTable` makes one call for the whole table, with the
  negative number of mappings it removed. `NO_RESIZE_CHECK` is -1.
- A put into a map that is being built, `putAll` and the copy constructors, call `tryPresize` first to give the table
  its length, and then count each mapping as any put does. `tryPresize` changes `sizeControl` and the table, never the
  count.
- Deserialization builds a table off-line, and `publishDetachedTable` writes the number of mappings it placed straight
  into `baseCount`: `baseCount = elementCount`. It is a plain write because nobody else can see the object yet. No
  `addCount` runs, so nothing checks the threshold: the table was built with the length `detachedTableLengthFor` gave
  for that number, and `sizeControl` is set to the threshold of that length in the same method.

### The `binLength` hint

`addCount` reads `binLength` as a hint about how much work to spend on the table, and three ranges of it mean three
different things:

| `binLength` | Name or source | What `addCount` does with the table |
|-------------|----------------|-------------------------------------|
| below 0 | `NO_RESIZE_CHECK` | counts, and never looks at the table: the total is not even asked for |
| 0 or 1 | an empty slot (`EMPTY_BIN_LENGTH`), or a bin of one node | checks only if the add gave the total for free, that is, if the compare-and-set on `baseCount` succeeded |
| above 1 | a bin of two or more nodes, or a tree bin | `wantsTotal`: the caller has already paid for a long chain, so reading every counter cell is worth it, and the check is made even when the add landed in a counter cell |

The reason for the middle range is cost. Reading the total with `sumCount` visits every counter cell, and under
contention that is the cost the counter cells were created to avoid. A put into an empty slot is the common case and
learns nothing about the table, so it checks only when it is free. A put that walked a chain of two or more nodes is the
signal the hint names: the table is crowded, so the total is worth reading.

### The two steps

![Flowchart, top to bottom. Nodes: start: addCount(delta, binLength): wantsTotal = binLength above 1; cellsnull: counterCells is null? (a question); base: CAS on baseCount succeeds? (a question); known: the total is known: the new baseCount; mine: this thread's counter cell exists and its CAS succeeds? (a question); want: wantsTotal? (a question); sum: total = the sum of the base and every counter cell; unknown: TOTAL_UNKNOWN; contended: ContendedAdd.run adds the delta, then TOTAL_UNKNOWN; hint: binLength is 0 or more? (a question); resize: resizeIfNeeded(total); skip: count only, the table is not looked at. Edges: start to cellsnull; cellsnull to base (yes); base to known (yes); base to mine (no); cellsnull to mine (no); mine to want (yes); want to sum (yes); want to unknown (no); mine to contended (no); known to hint; sum to hint; hint to resize (yes); hint to skip (no); unknown to skip; contended to skip.](figures/14-add-count-steps.svg)

`CounterCells.add` does the first step and returns the new total or `TOTAL_UNKNOWN`. When `counterCells` is null it
tries one compare-and-set on `baseCount`; success means the total is the new base, known at no cost. Failure, or the
existence of counter cells, sends it to `addToCell`: one compare-and-set on the counter cell of this thread (its choice
by the probe is chapter 03), and on success the total is `sum` if the caller said `wantsTotal` and `TOTAL_UNKNOWN` if
not. If the counter cell does not exist or the compare-and-set fails, `ContendedAdd` runs until the delta has been added
and the answer is `TOTAL_UNKNOWN`. `TOTAL_UNKNOWN` is -9,223,372,036,854,775,808, the smallest `long`, a value no count
can have. For the caller it means exactly one thing: "do not compare with the threshold".

`addCount` then does the second step only if `binLength` is not negative and the total is known. `resizeIfNeeded` loops
while the count is at least `sizeControl`. Each turn reads the table, stops if there is none yet or it has reached the
maximum length, and calls `startOrJoinResize`: with `sizeControl` not busy it competes by compare-and-set to become the
first resizer (chapter 04) and runs the transfer (chapter 05); with a resize already running it joins it, unless the
resize is full or has nothing left to hand out. A negative `sizeControl` is smaller than every count, so while a resize
runs every checking add enters the loop, and is either one more helper or leaves at once. After a turn the loop sums the
counter cells again and reads `sizeControl` again, because, in the words of the code, "resizes can lag additions": more
adds may have landed during the transfer, and the new table may already be at its threshold.

### The three readers

All three read `sumCount()`, which is `CounterCells.sum`: the volatile `counterCells` once, then `baseCount`, then the
`value` of every counter cell in turn. It is not a snapshot, and it costs as much as there are counter cells. The three
readers differ in what they make of the number:

- `size()` is `countAsInt(sumCount())`: it saturates at both ends. A map with more mappings than an `int` holds reports
  the largest `int`, and a transiently negative sum reports 0.
- `isEmpty()` is `sumCount() <= 0`, not `== 0`. The sum can be negative for a moment when a removal is counted before
  the insertion it removes: the two counts land in different counter cells, and a reader that visits the counter cell
  with the removal before the counter cell with the insertion sees minus one. The `CounterCells` documentation says the
  sum "can be transiently negative when a removal is counted before its insertion", and `<= 0` is how a reader treats
  that as empty and not as an error.
- `mappingCount()` is `Math.max(sumCount(), 0L)`: a `long`, never negative. Its documentation says it "should be used
  instead of size because a map of this class may contain more mappings than can be represented as an int",
  and that the value is an estimate. It is the right call for a map that may be large, because the clamp of `size()`
  hides how large. `ObjectConcurrentHashSet` has `size()` and `isEmpty()` with the same bodies, and `elementCount()`
  where a map has `mappingCount()`: the same `Math.max(sumCount(), 0L)`, named for what a set holds.

The sum is exact once every writer has returned from its call, because by then every delta has been added to the base or
to a counter cell and nothing is in flight.

### What `computeIfPresent` shows

Which methods can reach the resize check is not the same as which methods change the count, and the code has an
asymmetry worth knowing. `remove`, `replaceNode` and `clearTable` always pass `NO_RESIZE_CHECK`. The compute family does
not: `compute`, `computeIfPresent` and `merge` end in `finishInsertion` or `finishWithoutTreeify` with the `BinUpdate`
their bin code made, and when the function returns null the bin code unlinks the node and reports `sizeDelta` -1 with
the number of nodes it visited as `binLength`, which is 1 or more. Such a removal therefore reaches `resizeIfNeeded`
with the count after the removal. It can start a resize only if that count is still at or above `sizeControl`, which
means a resize was already due and had lagged: a removal never raises the count. Two cases that look alike do not count
at all. `computeIfPresent` at an empty slot returns null from the method, before any bin code runs and before
`finishWithoutTreeify`; and `finishWithoutTreeify` calls `addCount` only when `sizeDelta` is not 0, so a call that
changed nothing never reaches the check, whatever its `binLength`.

## Fields

| Name | Type | Kind | Who writes it | Ordering |
|------|------|------|---------------|----------|
| `baseCount` | `long` | volatile | compare-and-set in `CounterCells.compareAndSetBase`; a plain write in `publishDetachedTable` | read once per `sum`, volatile; chapter 03 |
| `counterCells` | `CounterCell[]` | volatile | `ContendedAdd`, under `counterCellsLock` | read once per `add` and per `sum`, volatile; chapter 03 |
| `counterCellsLock` | `int` | volatile | compare-and-set 0 to 1, write back to 0 | only the slow path; chapter 03 |
| a counter cell's `value` | `long` | volatile | compare-and-set | read by `sum` and by the add that owns the counter cell; chapter 03 |
| `sizeControl` | `int` | volatile | chapter 04 | read once per turn of `resizeIfNeeded`; the threshold the count is compared with |
| `table` | `HashNode[]` | volatile | chapter 05 | read once per turn of `resizeIfNeeded`, to know whether the table exists and its length |

The constants of the protocol, quoted from the code:

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `NO_RESIZE_CHECK` | `ConcurrentHashTable` | -1 | `binLength` that counts and never checks |
| `EMPTY_BIN_LENGTH` | `ConcurrentHashTable` | 0 | `binLength` of an insertion into an empty slot |
| `TREE_BIN_LENGTH` | `BinUpdate` | 2 | `binLength` a tree bin reports: neither empty nor long |
| `DEFAULT_TREEIFY_THRESHOLD` | `TablePolicy` | 8 | `binLength` from which `finishInsertion` asks for a tree |
| `TOTAL_UNKNOWN` | `CounterCells` | -9,223,372,036,854,775,808 | the answer of `add` that says "no total, do not check" |
| `INITIAL_CELLS_LENGTH` | `CounterCells` | 2 | counter cells created by the first contended add |

## Invariants

1. The count changes exactly once per successful structural change: one `addCount` for an insertion, a removal or a
   clear, with `sizeDelta` equal to the change (`BinUpdate`; `finishInsertion`; `replaceNode`; `clearTable`).
2. A removal never shrinks the table: `remove`, `replaceNode` and `clearTable` pass `NO_RESIZE_CHECK`, and the only
   thing in the core that replaces a table with a smaller one is the clearing transfer of a policy with shrink on clear
   (chapter 05), which subtracts what it counted once, with `NO_RESIZE_CHECK`, after it has published the short table.
3. Once every writer has returned, `sumCount()` is the exact number of mappings (every delta is in the base or a counter cell).
4. A reader never blocks a writer and a writer never blocks a reader: `sum` reads volatile fields and takes no lock, and
   the only lock of the counter, `counterCellsLock`, is taken by writers that create or grow counter cells, never by an
   increment.
5. `TOTAL_UNKNOWN` is never compared with the threshold: `addCount` checks the table only when the total is known
   (`binLength >= 0 && total != TOTAL_UNKNOWN`).
6. A resize is started only while the count is at or above `sizeControl` (`resizeIfNeeded`), and the count is read again
   after every transfer.

## Figures

![At new map: baseCount is 0, sizeControl is 0, table.length is null. At put 0: baseCount is 1, sizeControl is 12, table.length is 16. At put 1: baseCount is 2, sizeControl is 12, table.length is 16. At put 2: baseCount is 3, sizeControl is 12, table.length is 16. At put 3: baseCount is 4, sizeControl is 12, table.length is 16. At put 4: baseCount is 5, sizeControl is 12, table.length is 16. At put 5: baseCount is 6, sizeControl is 12, table.length is 16. At put 6: baseCount is 7, sizeControl is 12, table.length is 16. At put 7: baseCount is 8, sizeControl is 12, table.length is 16. At put 8: baseCount is 9, sizeControl is 12, table.length is 16. At put 9: baseCount is 10, sizeControl is 12, table.length is 16. At put 10: baseCount is 11, sizeControl is 12, table.length is 16. At put 11: baseCount is 12, sizeControl is 24, table.length is 32. At put 12: baseCount is 13, sizeControl is 24, table.length is 32.](figures/count-and-threshold.svg)

A default map is filled with the keys 0 to 12, thirteen puts, and the figure shows three fields after the constructor
and after each put. The first column is a map with no table: `baseCount` is 0, `sizeControl` is 0, which in this state
is the capacity to allocate, and 0 means the default (chapter 04), and `table.length` is null. The first put allocates
the table, so the next column reads 16 slots and a `sizeControl` of 12, the threshold of 16 slots, with a `baseCount` of
1. From there `baseCount` climbs by one with every put and nothing else moves. The put of key 11 is the twelfth: it
makes the count equal the threshold, 12, and `addCount` finds `count >= sizeControl`. In that same call, before the put
returns, the table is replaced by one of 32 slots and `sizeControl` becomes 24, the threshold of 32. The put of key 12
shows the new state with a count of 13. One thread built the map, so the base counter took every add, and no counter
cell exists.

![At 13 mappings: baseCount is 13, sizeControl is 24, table.length is 32. At remove 0: baseCount is 12, sizeControl is 24, table.length is 32. At remove 1: baseCount is 11, sizeControl is 24, table.length is 32. At remove 2: baseCount is 10, sizeControl is 24, table.length is 32. At remove 3: baseCount is 9, sizeControl is 24, table.length is 32. At remove 4: baseCount is 8, sizeControl is 24, table.length is 32. At remove 5: baseCount is 7, sizeControl is 24, table.length is 32. At remove 6: baseCount is 6, sizeControl is 24, table.length is 32. At remove 7: baseCount is 5, sizeControl is 24, table.length is 32. At remove 8: baseCount is 4, sizeControl is 24, table.length is 32. At remove 9: baseCount is 3, sizeControl is 24, table.length is 32. At remove 10: baseCount is 2, sizeControl is 24, table.length is 32. At remove 11: baseCount is 1, sizeControl is 24, table.length is 32. At remove 12: baseCount is 0, sizeControl is 24, table.length is 32.](figures/count-remove-no-shrink.svg)

The same map, emptied key by key, from 13 mappings. `baseCount` falls by one with every removal and reaches 0 at the
removal of key 12. `table.length` stays 32 and `sizeControl` stays 24 in every column: the removals pass
`NO_RESIZE_CHECK`, so the table is never looked at, and no code of the core makes a table smaller. A map that has grown
and then emptied keeps the memory of its largest table. The next put into it finds 32 slots and a threshold of 24.

The counter cells themselves cannot be drawn as a state, because one thread never creates them (chapter 03). Their byte
layout is that chapter's figure, shown here again because every contended add writes into one of these objects:

![CounterCell under the current layout (12-byte header) is 152 bytes: header at 0 (12 bytes), hole at 12 (4 bytes), padding at 16 (64 bytes), value at 80 (8 bytes), padding at 88 (64 bytes). CounterCell under the compact-header layout (8-byte header) is 144 bytes: header at 0 (8 bytes), padding at 8 (64 bytes), value at 72 (8 bytes), padding at 80 (64 bytes).](figures/layout-counter-cell.svg)

## Life

The count of a map has one life, and the table has another that it follows. A new map has a count of 0 and no table. The
first put allocates the table; each put adds one to `baseCount`. When the count reaches the threshold the table doubles
and the threshold doubles with it, and this repeats as the map fills. If threads collide, counter cells appear and the
count spreads over them; the sum is the same number. Removals lower the count and leave the table and the threshold
where they are, so a map that was filled and emptied has a count of 0, a large table and a high threshold, and it grows
again only after it has been filled to the same threshold. `clear` is one removal of many mappings: one `addCount` with
the whole negative delta. A deserialized map has its count written once, `baseCount = elementCount`, and its table
already at the length for it.

## Where the reference does it differently

The decisions are the JDK's. The hint that upstream calls `check` is named `binLength` here, with its three ranges
documented where `addCount` is declared and in the table above; the JDK documents it in one line, "if <0, don't check
resize, if <= 1 only check if uncontended". The constants `NO_RESIZE_CHECK` and `EMPTY_BIN_LENGTH` give the two most
used values a name, where upstream passes the numbers -1 and 0. The `BinUpdate` record carries `sizeDelta` and
`binLength` out of the locked bin, where upstream computes them in the same method that holds the lock. `CounterCells`
is a class of operations on the fields of the table, not an object, so a map pays no extra reference for its counter.
The `resizeIfNeeded` loop and `startOrJoinResize` are `addCount`'s loop split into two named methods. `size()` calls
`countAsInt`, which saturates with two guard clauses, where upstream writes two conditional expressions.

## What this means for the code

- Never change a count except through `addCount`, and never pass a `sizeDelta` that is not the true change: the count
  would drift and nothing would notice, because no code recounts.
- A new operation that removes mappings passes `NO_RESIZE_CHECK`; one that adds them passes the length of the bin it
  visited, or `EMPTY_BIN_LENGTH` when it placed a node into an empty slot by compare-and-set.
- Treat `size()` as an estimate while any writer runs, and use `mappingCount()` when the map may be large. An exact
  number needs no writers.
- Do not read the count to decide whether a mapping is there. The count and the mappings are written at different
  moments and nothing orders them; `get` and `containsKey` are the only reliable answers, and each is stale as soon as
  it returns.
- A map does not shrink by default. Code that fills a map once and empties it keeps the largest table alive; build the
  map with a policy that shrinks on clear (chapter 18), or create a new map, to get a small one.

## Check yourself

1. What does `size()` return while writers are active, and why does `mappingCount()` exist next to it?
2. Why does removing every mapping leave the table at its grown length?
3. What does `NO_RESIZE_CHECK` do, and which operations pass it?
4. Which values of `binLength` skip the resize check, and why do 0 and 1 skip it only some of the time?
5. Why does `isEmpty()` test `<= 0` and not `== 0`?
6. What does `TOTAL_UNKNOWN` mean for the caller of `CounterCells.add`?
7. Can a call of `computeIfPresent` reach the resize check? Say which calls can, which cannot, and whether one can start
   a resize.
8. Which field would you read first to find an element, and with which memory ordering? Is the count read on that path?

Up: [How it works](README.md). Previous: [13 Bulk operations](13-bulk-operations.md). Next: [15 Memory model](15-memory-model.md).
