# 03 Counter cells

Up: [How it works](README.md). Previous: [02 Node family](02-node-family.md). Next: [04 Size control](04-size-control.md).

The number of elements is not one field that every writer updates. It is a base counter plus, once threads collide on
it, an array of padded counter cells, each updated by compare-and-set by the threads that hash to it. The count is the
base plus the sum of the counter cells. Reading it takes no lock and is not a snapshot, so `size()` is an estimate while
writers are active and exact once they have stopped. Counter cells exist only under contention: a map that one thread
fills never creates one.

## What it is

The counter is a striped adder in the style of the JDK's `LongAdder`. It lives in the shared core: three fields of
`ConcurrentHashTable` (`baseCount`, `counterCellsLock`, `counterCells`) and the classes `CounterCells` (the operations),
`CounterCell` (one slot), `ContendedAdd` with `AddStep` (the slow path), `CounterProbe` (which counter cell a thread
uses) and `CpuCount` (how many counter cells are worth having).

![Flowchart, top to bottom. Nodes: start: add delta (CounterCells.add); nocells: counterCells is null? (a question); base: CAS baseCount succeeds? (a question); done: done: the new total is known; contended: ContendedAdd: slow path, loops until the delta is added; mine: counter cell at this thread's slot exists? (a question); cas: CAS cell.value succeeds? (a question); have: counter cells exist? (a question); create: take counterCellsLock, create 2 counter cells, or fall back on baseCount; empty: slot empty? (a question); fill: take the lock, put a new counter cell in the slot; again: CAS on the counter cell succeeds? (a question); grow: rehash the probe; on a second collision double the counter cells, unless there are as many as processors. Edges: start to nocells; nocells to base (yes); base to done (yes); base to contended (no); nocells to mine (no); mine to cas (yes); cas to done (yes); cas to contended (no); mine to contended (no); contended to have; have to create (no); have to empty (yes); empty to fill (yes); empty to again (no); again to done (yes); again to grow (no); create to done; fill to done; grow to have.](figures/03-counter-add-paths.svg)

The first thing that is added goes to `baseCount` by a compare-and-set, and while that succeeds nothing else is needed.
A failed compare-and-set means another thread was adding at the same moment: that is the signal of contention, and only
then are counter cells created. From then on each thread has a probe, a number that picks its counter cell:
`CounterProbe.slotOf` keeps the low bits of the probe, `(length - 1) & probe`. A thread whose compare-and-set on its own
counter cell fails rehashes its probe so it tries another counter cell, and a thread that fails again doubles the number
of counter cells, so contention is spread out at the price of memory. The counter cells are never more than the number
of processors, rounded up to a power of two.

That is why the count is an estimate: the reads of `baseCount` and of the counter cells happen one after another while
other threads keep adding, so an add can land in a counter cell that was already read, and the total never corresponds
to a single instant. Once no thread is adding, the sum is exact.

To read the count, `CounterCells.sum` reads the volatile field `counterCells` once into a local, then the volatile
`baseCount`, then the volatile `value` of each counter cell in turn, and adds them. Every one of these is a volatile
read; none takes a lock. Finding an element never touches the counter: a lookup starts at `table`, a volatile read, and
then reads a slot with acquire ordering (chapter 01).

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `baseCount` | `long` | volatile | compare-and-set, `CounterCells.compareAndSetBase`; set directly when a table is built off-line | every uncontended add; the fallback of the slow path |
| `counterCellsLock` | `int` | volatile | compare-and-set 0 to 1 (`tryLockCells`), plain write back to 0 (`unlockCells`) | creating or growing the array, or filling an empty slot |
| `counterCells` | `CounterCell[]` | volatile | `ContendedAdd`, under `counterCellsLock` | creation (length 2), each doubling |
| a counter cell, `counterCells[i]` | `CounterCell` | element of an array | `ContendedAdd`, under `counterCellsLock` | when the slot is first used |
| `CounterCell.value` | `long` | volatile | compare-and-set, `CounterCell.compareAndSetValue` | every add that lands on the counter cell |
| `CounterCellLeadingPadding.before0` to `before7` | `long` | plain, never used | nobody | never |
| `CounterCell.after0` to `after7` | `long` | plain, never used | nobody | never |
| the probe of a thread | `int` in a `ThreadLocal` | thread-confined | `CounterProbe.localInit`, `advanceProbe` | the first contended add of a thread, and at each rehash |

The constant that matters: `CounterCells.INITIAL_CELLS_LENGTH` is 2. `CpuCount.AVAILABLE`, the number of processors,
bounds the number of counter cells; it depends on the machine and is read once.

## Invariants

1. Every add lands in exactly one place: `baseCount` or one counter cell. The loop of `ContendedAdd.run` ends only when an
   attempt returns `AddStep.ADDED`, and the other two outcomes mean nothing was added.
2. The count is `baseCount` plus the `value` of every counter cell. `CounterCells.sum` computes it, and `CounterCells.add` returns
   a total only when it is cheap to know, so that the caller can decide whether a resize is due.
3. The array of counter cells is null or has a power-of-two length, and its length never exceeds the number of
   processors rounded up to a power of two. `ContendedAdd.handleCollision` stops growing at `CpuCount.AVAILABLE`.
4. The array is created, doubled, or has an empty slot filled only while `counterCellsLock` is held, taken with
   `CounterCells.tryLockCells`. An increment never takes it: it is a compare-and-set on a counter cell.
5. A counter cell's `value` changes only by compare-and-set (`CounterCell.compareAndSetValue`), so two threads that land on the
   same counter cell cannot lose an update.
6. The `value` of a counter cell is at least 64 bytes from either end of the object, so that two counter cells never
   share a cache line with each other's value. The padding is split over a superclass chain, `CounterCellLeadingPadding` (the eight
   longs before), `CounterCellValueHolder` (the value) and `CounterCell` (the eight after), because the virtual machine
   may reorder the fields of one class but always lays a superclass out before its subclass: only the chain guarantees
   that the value stays between the two blocks. `CounterCellLayoutTest` checks the result with JOL.
7. A probe is never 0 once a thread has one. `CounterProbe.localInit` replaces a zero by 1, and `advanceProbe` is a
   xorshift step, which maps a non-zero number to a non-zero number.

## Figures

The layouts below are computed by the JOL layouter. The `current` strip is the simulated model with a 12-byte header and
4-byte references, and `compact` is the simulated 8-byte header; `NodeLayoutTest` and `CounterCellLayoutTest` in
`j4work-collections` pin the layouts and compare them with the running virtual machine.

![CounterCell under the current layout (12-byte header) is 152 bytes: header at 0 (12 bytes), hole at 12 (4 bytes), padding at 16 (64 bytes), value at 80 (8 bytes), padding at 88 (64 bytes). CounterCell under the compact-header layout (8-byte header) is 144 bytes: header at 0 (8 bytes), padding at 8 (64 bytes), value at 72 (8 bytes), padding at 80 (64 bytes).](figures/layout-counter-cell.svg)

A counter cell. Look at the green padding: 64 bytes before `value` and 64 after, so `value` sits at offset 80 in a
counter cell of 152 bytes under the current layout, and at offset 72 in a counter cell of 144 bytes under compact
headers. Look also at the 4-byte hole at offset 12 under the current layout: the 12-byte header is followed by `long`
fields that must start on an 8-byte boundary, so four bytes are lost there. It costs nothing that matters, because the
padding exists to waste bytes; it is a fact worth knowing when reading the layout. The JDK marks the class `@Contended`
to get the same effect; outside the JDK that annotation is ignored, which is why the padding is written out; what
leaving it out costs is on the page [reference oracle and local
modifications](../design/reference-oracle-and-local-modifications.md).

![ConcurrentHashTable under the current layout (12-byte header) is 48 bytes: header at 0 (12 bytes), sizeControl at 12 (4 bytes), baseCount at 16 (8 bytes), transferIndex at 24 (4 bytes), counterCellsLock at 28 (4 bytes), table at 32 (4 bytes), nextTable at 36 (4 bytes), counterCells at 40 (4 bytes), policy at 44 (4 bytes). ConcurrentHashTable under the compact-header layout (8-byte header) is 48 bytes: header at 0 (8 bytes), baseCount at 8 (8 bytes), sizeControl at 16 (4 bytes), transferIndex at 20 (4 bytes), counterCellsLock at 24 (4 bytes), table at 28 (4 bytes), nextTable at 32 (4 bytes), counterCells at 36 (4 bytes), policy at 40 (4 bytes), free at 44 (4 bytes). ObjectObjectConcurrentHashMap under the current layout (12-byte header) is 64 bytes: header at 0 (12 bytes), sizeControl at 12 (4 bytes), baseCount at 16 (8 bytes), transferIndex at 24 (4 bytes), counterCellsLock at 28 (4 bytes), table at 32 (4 bytes), nextTable at 36 (4 bytes), counterCells at 40 (4 bytes), policy at 44 (4 bytes), keySet at 48 (4 bytes), values at 52 (4 bytes), entrySet at 56 (4 bytes), free at 60 (4 bytes). ObjectObjectConcurrentHashMap under the compact-header layout (8-byte header) is 56 bytes: header at 0 (8 bytes), baseCount at 8 (8 bytes), sizeControl at 16 (4 bytes), transferIndex at 20 (4 bytes), counterCellsLock at 24 (4 bytes), table at 28 (4 bytes), nextTable at 32 (4 bytes), counterCells at 36 (4 bytes), policy at 40 (4 bytes), keySet at 44 (4 bytes), values at 48 (4 bytes), entrySet at 52 (4 bytes). ObjectConcurrentHashSet under the current layout (12-byte header) is 48 bytes: header at 0 (12 bytes), sizeControl at 12 (4 bytes), baseCount at 16 (8 bytes), transferIndex at 24 (4 bytes), counterCellsLock at 28 (4 bytes), table at 32 (4 bytes), nextTable at 36 (4 bytes), counterCells at 40 (4 bytes), policy at 44 (4 bytes). ObjectConcurrentHashSet under the compact-header layout (8-byte header) is 48 bytes: header at 0 (8 bytes), baseCount at 8 (8 bytes), sizeControl at 16 (4 bytes), transferIndex at 20 (4 bytes), counterCellsLock at 24 (4 bytes), table at 28 (4 bytes), nextTable at 32 (4 bytes), counterCells at 36 (4 bytes), policy at 40 (4 bytes), free at 44 (4 bytes).](figures/layout-table-owners.svg)

The objects that own a table. Look at the volatile fields of `ObjectConcurrentHashSet` that make up the counter:
`baseCount`, a `long`, at offset 16, `counterCellsLock`, an `int`, at offset 28, and `counterCells`, one reference, at
offset 40; the table itself is a reference at offset
32. A set is 48 bytes under the
current layout. The map `ObjectObjectConcurrentHashMap`
([source](../../collections/reference/j4work-collections-chm-readable/src/main/java/org/j4work/collections/chm/readable/ObjectObjectConcurrentHashMap.java),
the readable equivalent of the JDK's map, in the repository's module `j4work-collections-chm-readable`, not in the
published jars) is 64 bytes: it has the same fields plus the three references to its views (`keySet`, `values` and
`entrySet`).

Counter cells themselves, and a thread that loses a compare-and-set, cannot be produced on one thread: the generator
builds every map single-threaded, so the counter cells in this chapter are described by the diagram and by the byte
layout, not by a drawn state.

## Where the reference does it differently

The JDK keeps the per-thread probe in a field of `Thread`, which only `java.base` can reach; here it is a `ThreadLocal`
holding an `int` array, slower to read and paid only on the contended path. The JDK pads the counter cell with
`@Contended`; here the padding is explicit. The algorithm is otherwise that of `LongAdder` and the JDK's
`ConcurrentHashMap` counter.

## Life

At first there are no counter cells, and the count lives in `baseCount`. Contention creates two counter cells;
collisions double them up to the processor count; they are never removed. A resize does not touch them: the count is a
property of the map, not of a table. `clear` adds a negative delta like any removal. The count is compared with the
threshold of chapter 04 to decide when to resize, and chapter [14](14-counting.md) describes the whole protocol.

## What this means for the code

- Treat `sumCount()` as an estimate. A caller that needs an exact number must have no writers, and a layer clamps the
  result into the range of its own `size()` because the sum can be transiently negative.
- Never add to `baseCount` or a counter cell except through `CounterCells`; the compare-and-set protocol and the lock are
  there for a reason.
- Do not reorder the fields of the counter cell classes or merge the two padding superclasses: the hierarchy is what
  keeps `value` in the middle.
- A counter cell is 144 to 152 bytes. Do not make counter cells eager.

## Check yourself

1. Where does the count live when no two threads ever collide, and how is it updated?
2. What makes the code create the array of counter cells, and how many counter cells does it start with?
3. How does a thread pick its counter cell, and what does it do when its compare-and-set on that counter cell fails?
4. What limits the number of counter cells?
5. Why is `size()` only an estimate while threads are adding?
6. Why is there padding on both sides of `value`, and why are the padding fields in two separate superclasses?
7. What is the 4-byte hole at offset 12 in the counter cell under the current layout?
8. What does `counterCellsLock` protect, and does an increment take it?

Up: [How it works](README.md). Previous: [02 Node family](02-node-family.md). Next: [04 Size control](04-size-control.md).
