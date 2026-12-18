# 04 Size control

Up: [How it works](README.md). Previous: [03 Counter cells](03-counter-cells.md). Next: [05 Lazy allocation and resize](05-lazy-allocation-and-resize.md).

`sizeControl` is one volatile `int` of the table core that does four jobs in turn. Before the table exists it holds the
capacity to allocate. While one thread allocates the table it holds `-1`. Once the table exists it holds the element
count at which the table must grow. While the table is being replaced by one twice as large it holds a negative number
that identifies the resize and counts the threads working on it. Its sign says whether the table is busy, and the
compare-and-set that changes it is the only synchronization the allocation and the start of a resize need. Lookups never
read it.

## What it is

`SizeControl` is the class that decodes the field; `ConcurrentHashTable` holds the field and changes it. The table
itself is chapter 01, the resize that the negative values announce is chapter [05](05-lazy-allocation-and-resize.md). To
find an element a reader never reads `sizeControl`: it reads the volatile field `table` once and then a slot with
acquire ordering (chapter 01).

![State diagram, top to bottom. States: Unallocated: Unallocated, table is null, sizeControl is 0 or the capacity to allocate; Initializing: Initializing, sizeControl is -1; Steady: Steady, table exists, sizeControl is the threshold, zero or more; Resizing: Resizing, sizeControl is below -1, stamp in the high bits and resizers plus one in the low bits. Transitions: the start to Unallocated; Unallocated to Initializing (CAS to -1 wins in initTable); Initializing to Steady (sizeControl set to the threshold of the new table); Steady to Resizing (count reaches the threshold, CAS to the first resizer value); Resizing to Steady (last resizer commits, sizeControl set to the threshold of the doubled table).](figures/04-size-control-states.svg)

## Fields

| Name | Type | Kind | Who writes it | When |
|------|------|------|---------------|------|
| `sizeControl` | `int` | volatile | the constructor (the capacity to allocate); compare-and-set (`compareAndSetSizeControl`) to start an allocation, to start a resize and to add or remove a resizer; a plain write by the thread that owns the allocation or the commit | construction, allocation, each resize start, each helper joining or leaving, each resize end |
| `table` | `HashNode[]` | volatile | see chapter 01 | the length it has decides the threshold |
| `nextTable` | `HashNode[]` | volatile | the resize | non-null only while a resize is running |
| `transferIndex` | `int` | volatile | compare-and-set by each resizing thread | hands out strides of the old table; chapter 05 |
| the count | `long` spread over `baseCount` and the counter cells | volatile | chapter 03 | compared with `sizeControl` after each add |

The constants of the encoding and of the sizing, quoted from the code:

| Constant | Where | Value | Meaning |
|----------|-------|------:|---------|
| `SIZE_CONTROL_INITIALIZING` | `SizeControl` | -1 | one thread holds the table exclusively: it allocates it, or starts a resize or a clearing transfer |
| `RESIZE_STAMP_BITS` | `SizeControl` | 16 | bits of the stamp |
| `RESIZE_STAMP_SHIFT` | `SizeControl` | 16 | left shift that puts the stamp in the high bits |
| `MAX_RESIZERS` | `SizeControl` | 65,535 | most threads in one resize |
| `FIRST_RESIZER_OFFSET` | `SizeControl` | 2 | added to the shifted stamp by the first resizer |
| `LAST_RESIZER_OFFSET` | `SizeControl` | 1 | added to the shifted stamp when only the finisher is left |
| `DEFAULT_GROWTH_LOAD_FACTOR` | `TablePolicy` | 0.75 | the default fraction of the table length at which the table grows |
| `DEFAULT_INITIAL_TABLE_LENGTH` | `TablePolicy` | 16 | the default of the policy field `initialTableLength`: slots allocated when no capacity was asked for |
| `DEFAULT_TREEIFY_THRESHOLD` | `TablePolicy` | 8 | default chain length that asks for a tree |
| `DEFAULT_MIN_TREEIFY_CAPACITY` | `TablePolicy` | 64 | default fewest slots for which a chain becomes a tree |
| `MAXIMUM_CAPACITY` | `ConcurrentHashTable` | 1,073,741,824 | most slots |

## The meanings

| Value of `sizeControl` | Table | Meaning | Decoded by |
|------------------------|-------|---------|------------|
| 0 | null | allocate the initial table length of the policy, 16 slots for the default policy | `pendingInitialCapacity` |
| above 0 | null | allocate this many slots, a power of two | `pendingInitialCapacity` |
| -1 | null | one thread owns the allocation | `isInitializing` |
| -1 | exists | one thread holds the table exclusively and is starting a resize or a clearing transfer (chapter 05); no thread can join it | `isInitializing`, `isResizeFull` |
| 0 or more | exists | the count at which to grow: the length times the growth load factor of the table's policy (`length - length / 4` for the default) | `resizeThreshold` |
| below -1 | exists | a resize: high bits the stamp of the old length, low bits the number of threads plus one | `isResizing` |

The threshold is the one place where `sizeControl` meets a variation point: `resizeThreshold(length, growthLoadFactor)`
multiplies the table length by the growth load factor of the table's `TablePolicy` and rounds up, and every line that
stores a threshold (the allocation, the end of a resize, a presize, a table built off-line) passes the factor it reads
from the `policy` field. With `TablePolicy.DEFAULT` the result is `length - length / 4` for every table length, the
JDK's threshold. Chapter 18 says what the factor trades.

A negative value always means someone is initializing or resizing (`isTableBusy`). During a resize the high 16 bits hold
`resizeStamp(length)` shifted by 16 and the low 16 bits hold the number of resizing threads plus one. The stamp is the
number of leading zeros of the old table length with its top stamp bit set, so shifted into place it is always negative,
and it is a function of the length, so a thread that read a stale negative value cannot join the wrong resize: its
compare-and-set fails.

For a table of 16 slots: `resizeStamp(16)` is 32,795, and shifted it is
-2,145,714,176. The value the first resizer installs, `firstResizerValue(16)`, is
-2,145,714,174: the shifted stamp plus 2, which
stands for one resizing thread (the thread count is stored plus one). Each helper that joins adds one; each thread that
runs out of work subtracts one. The thread that finds the value equal to the shifted stamp plus 2 before its subtraction
is the last, and commits.

## From a requested capacity to a table length

A requested capacity is turned into a table length in two steps. The constructor divides it by the `loadFactor` argument
(0.75 when the constructor has none; it is not the growth load factor of the policy, which only decides when the table
doubles, see chapter 18) and adds one, so that the table can hold the requested number of mappings without growing: a
capacity of 100 becomes 134. `ConcurrentHashTable.tableSizeFor` then rounds up to a power of two, at most
`MAXIMUM_CAPACITY`: 134 becomes 256. That length is stored in `sizeControl`, and the first insertion allocates a table
of it. The threshold of a table of that length is 192, so a map built for 100 mappings holds them with room to spare.

A constructor that was given no capacity stores nothing: `sizeControl` stays 0, and the first insertion allocates the
`initialTableLength` of the table's policy, which is 16 for `TablePolicy.DEFAULT` and 2 for `TablePolicy.SMALL`.
`pendingInitialCapacity` takes the policy's length as its second argument and returns it only when `sizeControl` is 0. A
requested capacity always wins over the policy: a constructor that was given a capacity, 0 included, has stored a length
of its own, and the policy's length is not used. A capacity of 0 is a request, sized to two slots by the rule above, as
in the JDK's class.

## Invariants

1. A negative `sizeControl` means the table is being allocated or replaced, and a non-negative one means it is not.
   `SizeControl.isTableBusy` is the test, and every allocation and every resize start goes through a compare-and-set on
   the field.
2. `sizeControl` is exactly `SIZE_CONTROL_INITIALIZING` while one thread holds the table exclusively (it allocates, or
   it starts a resize or a clearing transfer), and below it during a resize.
   `SizeControl.isInitializing` and `isResizing` say which, and `ConcurrentHashTable.initTable` makes exactly one
   racing thread the owner by winning the compare-and-set.
3. While a resize runs, the high bits are the stamp of the old table's length and the low bits are the number of
   threads plus one. `SizeControl.firstResizerValue` builds the first value and `isLastResizerLeaving` recognises the
   last.
4. Every resizing value is negative, because the stamp has its top stamp bit set. `SizeControl.resizeStamp` ORs that bit
   in.
5. At most `MAX_RESIZERS` threads join one resize, so the count cannot overflow into the stamp. `SizeControl.isResizeFull`
   stops a join, from the resizer count alone: it is true for every value that is not a resizing value, and for the
   maximum count and the finisher-only value.
6. When a table exists and no resize runs, `sizeControl` is `resizeThreshold(table.length, growthLoadFactor)`. `initTable`
   writes it when the table is allocated and `ConcurrentHashTable.commitTransfer` writes the threshold of
   `oldLength * 2` when a resize ends.
7. While the table does not exist, `sizeControl` is the capacity to allocate, a power of two, or 0 for the default.
   `ConcurrentHashTable.tableSizeFor` guarantees the power of two.
8. A resize is started only when the count has reached the threshold. `ConcurrentHashTable.resizeIfNeeded` loops while
   `count >= sizeControl`, so the test is "reached", not "exceeded".

## Figures

![At new map: table.length is null, sizeControl is 0, baseCount is 0. At after put 1: table.length is 16, sizeControl is 12, baseCount is 1. At after put 11: table.length is 16, sizeControl is 12, baseCount is 11. At after put 12: table.length is 32, sizeControl is 24, baseCount is 12. At after put 13: table.length is 32, sizeControl is 24, baseCount is 13.](figures/size-control-default.svg)

A default map across its first resize. Look at the columns from left to right. A new map has no table and `sizeControl`
0. The first put allocates 16 slots and sets `sizeControl` to the threshold of 16. Eleven mappings change nothing. The
put of the twelfth mapping makes the count 12, which is the threshold, so the resize runs inside that put: the table
becomes 32 slots and `sizeControl` becomes the threshold of 32. The thirteenth put changes only the count. The box marks
every value that differs from the column before it.

![At new map(100): table.length is null, sizeControl is 256, baseCount is 0. At after put 1: table.length is 256, sizeControl is 192, baseCount is 1.](figures/size-control-presized.svg)

A map built for 100 mappings. The constructor has already decided the table length and stored it in `sizeControl`, which
is why the first column shows 256 beside a table that is still null. The first put allocates the table and replaces the
capacity with the threshold.

The resize itself, with its forwarding nodes and strides, cannot be drawn from a single-threaded run; it is chapter 05.

## Where the reference does it differently

The encoding and the arithmetic are those of the JDK class. What differs is that they are decoded in one class,
`SizeControl`, with a named function for every test the JDK writes inline as a comparison, and that the rounding to a
power of two is named `roundUpToPowerOfTwo` behind `tableSizeFor`.

## Life

`sizeControl` changes at four moments: construction, allocation, the start of a resize with each helper that joins or
leaves it, and the end of a resize. Between those it does not change, however many mappings are added: the count moves
and `sizeControl` stays. Chapter 05 follows the third and fourth moments; chapter 03 supplies the count that is compared
with it.

## What this means for the code

- Read `sizeControl` once into a local per decision, as the code does, and decide on the local: the field is volatile and
  changes under you.
- Never compare it with a constant by hand. Ask `SizeControl` (`isTableBusy`, `isResizing`, `resizeThreshold`) so the
  meaning of each value stays in one place.
- Test the count with "at or above the threshold": the resize starts in the put that makes the count equal to the
  threshold, which for the default table is the twelfth put.
- A new structure that sizes its own table must use `tableSizeFor` and `resizeThreshold`, not its own arithmetic.

## Check yourself

1. What does `sizeControl` hold in a new default map, and what after the first put?
2. What does a negative `sizeControl` mean, and how do you tell an allocation from a resize?
3. How is the threshold of a table computed, and at which put does the 16-slot table of a default map double? Why that
   put and not the next?
4. A map is constructed for 100 mappings. How long is its table before the first put and after it, and what is
   `sizeControl` at each moment? Why 256?
5. During a resize, what do the high and the low bits of `sizeControl` hold?
6. How many threads can take part in one resize, and what stops more?
7. What are `DEFAULT_TREEIFY_THRESHOLD` and `DEFAULT_MIN_TREEIFY_CAPACITY`?
8. Which field would you read first to find an element, and with which memory ordering? Does a lookup read `sizeControl`?

Up: [How it works](README.md). Previous: [03 Counter cells](03-counter-cells.md). Next: [05 Lazy allocation and resize](05-lazy-allocation-and-resize.md).
