# 18 Tuning

Up: [How it works](README.md). Previous: [16 Trade-offs](16-trade-offs.md). Next: [19 Primitive maps and sets](19-primitive-maps-and-sets.md).

This chapter says what a user of the map can change, what each change does, and what a user cannot change because the
code fixes it. There are few knobs. Three constructor arguments decide the length of the first table, and only that; a
table policy, passed to a constructor, sets four settings of the table (how long the first table is, when it grows, when
a bucket becomes a tree, whether a clear gives memory back); one argument per bulk call decides how finely the call is
split; a bulk load can presize the table; and a handful of JVM settings decide the quantities that depend on the
machine. Everything else is a constant of the code, and the second half of the chapter classifies every one of them:
what it governs, why it is fixed, and what a different value would cost. The sizing table is built by constructing real
maps with the sample arguments, and the constant table is read from the classes, so neither can say anything the code
does not do, and a new numeric constant fails a test until this chapter classifies it.

## What it is

**The reader path.** No tunable changes it. A lookup reads the volatile field `table` once, reads the slot of its bucket
with acquire ordering through `nodeAt`, and follows `next` and `value`, which are volatile, whatever the constructor
arguments were. What a tunable changes is how often that path meets a tree bin, a forwarding node or a long chain: a
table that is too small for its mappings has long chains and trees, and a table that is resizing has forwarding nodes
(chapters 05, 06 and 07).

### What a user can tune

**`initialCapacity`.** It is the number of mappings the table should hold without growing. The constructor turns it into
the length of the first table, a power of two, and keeps that length in `sizeControl` until the first `put` allocates
the table (chapter 04). A map that is going to hold many mappings and is given its capacity once allocates one table and
never resizes on the way up; a default map grows by doubling from `16` slots (the initial table length of its policy),
and each doubling is a resize (chapter 05). The sizing table below shows what the argument buys. The row for `(100)` is
the map of chapter 04: its pending length is decided at construction and the table is allocated at the first put, and
the timeline in the figures section shows it.

**`loadFactor`.** It is used for exactly one thing: the length of the first table. The constructor divides the capacity
by it, adds one and rounds up to a power of two, in `tableSizeFor`: the pending length is `tableSizeFor((long) (1.0 +
max(initialCapacity, concurrencyLevel) / loadFactor))`, or `MAXIMUM_CAPACITY` when that is too large. After that it is
forgotten. The threshold at which the table grows is not computed from it: `resizeThreshold` of `SizeControl` multiplies
the table length by the growth load factor of the table policy, so with the default policy the threshold is three
quarters of the length whatever was passed. Passing `0.5f` does not keep the table half empty. The row for `(100, 0.5f,
1)` in the sizing table has the same table length and the same threshold as the row for `(100, 0.75f, 1)`, because the
two requests round up to the same power of two, and in every row the threshold is three quarters of the table length,
not a share of `loadFactor`. The constant `DEFAULT_GROWTH_LOAD_FACTOR` is the density that the constructors without that
argument pass. The growth load factor, which the next paragraphs describe, is a different quantity with a different
name.

**`concurrencyLevel`.** It only raises the capacity: the first table gets at least as many buckets as
`concurrencyLevel`, as `max(initialCapacity, concurrencyLevel)` in the formula above (compare the row `(100, 0.75f,
300)` with `(100)`). It exists because the signature does. The JDK's map before Java 8 was built of segments, and the
argument said how many; the signature was kept when the segments went, and it is a sizing hint now. The reference module
of this repository still declares an unused `Segment` class for the serialized form.

### The table policy

A `TablePolicy` is passed to a constructor of the map, the set or one of the primitive maps and sets, and is kept,
unchanged, for the life of the table. `TablePolicy.DEFAULT` sets every setting to what the JDK's class does, and it is
what every constructor without a policy uses, so a program that never mentions a policy gets the JDK's behaviour. The
`with` methods return a new policy and check the whole of it; a value that breaks a rule throws
`IllegalArgumentException` that names the setting and the rule. Nothing about the policy is a run-time setting: the
values are arguments, as `initialCapacity` is, and none is read from a property. The policy changes the cost of the
paths it governs and nothing that a caller can observe through the API: the same mappings are in the map whatever the
policy, and only how the table is shaped differs. The policy is part of the serial form of the map and of the set: a
table that is read back from a stream is built with the policy it was written with, never with the default.

**The initial table length** (`withInitialTableLength`, default `DEFAULT_INITIAL_TABLE_LENGTH`; the preset
`TablePolicy.SMALL` sets it to 2) is the length of the first table of a table that was constructed without a capacity.
Lower allocates less memory for a table that holds few mappings and doubles more often on the way to many; higher is the
other way. The value must be a power of two, at least `MIN_INITIAL_TABLE_LENGTH` and at most `MAX_INITIAL_TABLE_LENGTH`,
which is the largest table length there is (`MAXIMUM_CAPACITY` of the table class; the policy carries the number itself
and a test holds the two together). A capacity that a constructor was given always wins: the policy decides only when
none was requested, so `new ViewlessConcurrentHashMap<>(100, 0.75f, 1, TablePolicy.SMALL)` still allocates the table
that capacity asks for, and so does a capacity of 0, which is a request for two slots (as in the JDK's class). The
preset `TablePolicy.SMALL` is meant for many small tables: the first table has two slots and doubles from there, and
every other setting stays at its JDK default.

**Many small maps.** For a program that holds a very large number of small maps, combine the two answers that exist for
it: build the maps with `TablePolicy.SMALL` for the first table, and use `ViewlessConcurrentHashMap` instead of the
JDK's `ConcurrentHashMap`. It has no field for the three cached views and so is smaller per map. The price is that the
views are built at every call and are not identical across calls (chapter 12), so it suits maps whose views are asked
for rarely or iterated once. It is the same algorithm otherwise, and a choice of class, not a setting: the fields
differ.

**The growth load factor** (`withGrowthLoadFactor`, default `DEFAULT_GROWTH_LOAD_FACTOR`) is the fraction of the table
length at which the table doubles. It is not the `loadFactor` of the constructor, which only sizes the first table: the
growth load factor decides when every later doubling happens. Lower means earlier doublings, a larger table and shorter
chains; higher means a fuller table and longer chains before it grows. The value must be above
`GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM` and at most `GROWTH_LOAD_FACTOR_MAXIMUM`. The threshold is the length times the
factor, rounded up, so that for the default it is the JDK's threshold for every length, also the lengths one and two.

**The treeify threshold** (`withTreeifyThreshold`, `withoutTreeBins`; default `DEFAULT_TREEIFY_THRESHOLD`) decides when
a chain becomes a tree (chapter 06). A lower threshold bounds a long bucket sooner, at the cost of the tree's heavier
nodes and writes; `NEVER_TREEIFY`, which `withoutTreeBins` sets, keeps every bucket a chain, which removes the tree's
code path from the table and gives up the logarithmic bound on a bucket that collisions made long. The threshold is at
least `MIN_TREEIFY_THRESHOLD` and at most `MAX_TREEIFY_THRESHOLD`, or `NEVER_TREEIFY`. Two more values of the tree code
follow the threshold and are not settings: the length at or below which a split half becomes a chain again is the
smaller of 6 and one below the treeify threshold, and the fewest slots for which a chain becomes a tree is the larger of
64 and `TREEIFY_CAPACITY_PER_THRESHOLD` times the treeify threshold, which is the upstream rule written as a derivation.
The primitive maps and sets never make a tree, and ignore the treeify threshold.

**The resize stride** is not a setting. A thread of a resize claims at least
16 buckets at a time, a floor that keeps the threads from meeting on the same memory (chapter 05); a larger table still
gives each thread its share, `STRIDES_PER_PROCESSOR` strides of a processor's part of it. No `TablePolicy` method sets
the floor, and no choice of it changes what a caller can observe.

**Shrink on clear** (`withShrinkOnClear`, default off; no preset sets it) makes a `clear` give a table longer than the
initial table length back: the table is replaced by one of the initial length (chapter 05, the clearing transfer), so
the memory of a peak is released and an iteration or a second clear of the emptied map walks the short table. The trade
is the refill: a map that is cleared and filled to a similar size again pays every doubling again in each cycle, and the
old table is garbage at once. Choose it for tables that peak and then stay small, and for many tables most of which are
emptied, and not for a table reused as a buffer, filled and cleared in a loop. `get`, `put` and `remove` are the same
code either way. Shrinking is best effort under contention (a clear that meets another resize or clear keeps the length)
and certain when the clear runs alone. Build the policy once and keep it in a constant: a policy made per table is an
object per table.

What to expect: the default is the JDK's behaviour; a non-default value is a choice that trades one of the axes of
chapter 16 for another, and which way it goes for a given program is a measurement of that program, not something this
chapter can say.

**`parallelismThreshold`.** It is the argument of every bulk method, `forEach`, `search` and `reduce`, and it decides
how finely the call is split: no tree of tasks at all for `Long.MAX_VALUE`, the finest split for a threshold of at most
zero, and otherwise the size estimate divided by the threshold, capped (chapter 13). The cap is the parallelism of the
common pool times `BATCH_SLACK`, so it is one of the quantities that depend on the machine.

**Presizing a bulk load.** `putAll` calls `tryPresize` with the number of mappings that are coming, and the copy
constructor does the same after recording the default length, so a table that will hold many mappings is allocated once
instead of doubled many times. `tryPresize` asks for `tableSizeFor(size + size / 2 + 1)` slots (chapter 05), and for a
copy constructor never less than the default length. This is a tunable in the sense that a caller chooses between
`putAll` and a loop of `put`.

**The JVM.** Four quantities depend on the machine, and none of them has a value in this chapter, only a formula:

- The processor count, `CpuCount.AVAILABLE`, which is `Runtime.getRuntime().availableProcessors()` read once when the
  class is initialised. It enters in two places: the stride of a resize, which is the table length divided by
  `STRIDES_PER_PROCESSOR` and by the processor count and never less than the stride floor of the policy (chapter 05),
  and with one processor the whole table; and the bound of the counter cells, which stop doubling once there are as
  many as processors, so their number is at most the processor count rounded up to a power of two (chapter 03).
  `availableProcessors` is a JVM answer, and a JVM setting can change it.
- The parallelism of the common pool, which `batchFor` multiplies by `BATCH_SLACK`; it is a setting of the JVM's
  common pool, not of this library.
- The common pool itself: the bulk operations run their forked tasks in it, so a program that starves it slows them.
- The object header. Compact object headers are a choice of the JVM; chapter 02 has the node layouts under both.

### What a user cannot tune

Every other number is a constant of the code. No constant is read from a system property or an environment variable, so
none can be set at run time, and a different value needs a different build. The generated table below lists all of them
with their values (masks are given in decimal), and serial-form identifiers (`serialVersionUID`) are left out of it
because they tune nothing. The groups, with what each one governs and why it is fixed:

**Sizing.** `MAXIMUM_CAPACITY` is the largest table length. The Javadoc says it must be exactly a power of two,
1,073,741,824, "to stay within Java array allocation and indexing bounds for power of two table sizes", so no other
value is possible. `DEFAULT_INITIAL_TABLE_LENGTH` is the default of the policy's initial table length, the length
allocated when the constructor was not given a capacity, a power of two; a larger default costs memory for every small
map and a smaller one costs a resize early, and a policy can set it per table. `DEFAULT_GROWTH_LOAD_FACTOR` is the
default growth load factor of the policy and the default density that the constructors pass into the initial sizing; as
the Javadoc of the constructor says, the `loadFactor` argument affects only the initial table capacity. For a table of
one or two slots the threshold is one and two (the rows `(0)` and `(1)` of the sizing table), because the product of the
length and the factor is rounded up, so the threshold is three quarters of the length exactly from a length of four up.
`SIZE_CONTROL_INITIALIZING` is the value of `sizeControl` while one thread holds the table exclusively, to allocate it
or to start a resize or a clearing transfer (chapters 04 and 05).

**Tree bins.** `DEFAULT_TREEIFY_THRESHOLD` is the default bucket length at which a chain becomes a tree. The upstream
comment says it must be greater than two and "should be at least 8 to mesh with assumptions in tree removal about
conversion back to plain bins upon shrinkage". `DEFAULT_UNTREEIFY_THRESHOLD` is the length at or below which a split
half becomes a chain again; upstream says it "should be less than TREEIFY_THRESHOLD, and at most 6 to mesh with
shrinkage detection under removal". The two differ so that a bucket at the border does not flip between a chain and a
tree on every add and remove (chapter 06). `DEFAULT_MIN_TREEIFY_CAPACITY` is the smallest table length for which a
bucket may become a tree: in a shorter table the table grows instead, and upstream says the value "should be at least 4
* TREEIFY_THRESHOLD to avoid conflicts between resizing and treeification thresholds". Only the treeify threshold is a
setting of the policy; the other two are values of the algorithm that follow it, as described above, and `NEVER_TREEIFY`
is the treeify threshold that no bucket reaches. Two more constants are `binLength` hints, the second argument of
`addCount`, not thresholds: `TREE_BIN_LENGTH` is what a tree bucket reports, any value that is neither empty nor long,
and `COMPUTE_BIN_LENGTH` is what a compute into a tree reports. `EMPTY_BIN_LENGTH` and `NO_RESIZE_CHECK` are the two
named values of the contract.

**Policy bounds.** The rules a `TablePolicy` checks are written as constants, each of them a bound and not a default:
`GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM` and `GROWTH_LOAD_FACTOR_MAXIMUM` bound the growth load factor from below (a
sparser table than a quarter full is not allowed) and above (a table full before it doubles); `MIN_INITIAL_TABLE_LENGTH`
is the shortest first table, one slot; `MIN_TREEIFY_THRESHOLD` is the shortest chain worth a tree;
`MAX_TREEIFY_THRESHOLD` is the longest, a quarter of the longest table, so that four times it is still a table length;
`MIN_UNTREEIFY_THRESHOLD` is the smallest untreeify threshold; `TREEIFY_CAPACITY_PER_THRESHOLD` is the factor of the
upstream rule that the minimum treeify capacity is at least four times the treeify threshold; and `MIN_TRANSFER_STRIDE`
is the smallest stride, one bucket. They are fixed because they state what each setting has to be for the table to work;
a policy outside them is refused when it is built, not discovered when the table misbehaves.

**Resize.** `DEFAULT_TRANSFER_STRIDE` is the fewest buckets a thread claims at a time, "so that resizers do not
fight over memory"; `STRIDES_PER_PROCESSOR` says how many strides each processor's share is divided into. Below that
minimum the resizers would meet on the same memory, which is what it prevents (chapter 05). The rest are the encoding of
`sizeControl` while a resize runs: `RESIZE_STAMP_BITS` is the number of high bits that hold the resize stamp,
`RESIZE_STAMP_SHIFT` moves a stamp into them, `MAX_RESIZERS` is the largest number of threads in one resize, because the
resizer count must fit the low bits, and `FIRST_RESIZER_OFFSET` and `LAST_RESIZER_OFFSET` are added to the shifted stamp
by the thread that starts a resize and by the last one that finishes its sweep (chapters 04 and 05). A different
`RESIZE_STAMP_BITS` would move the boundary between how many resizers fit and how many table lengths a stamp can tell
apart.

**Counting.** `INITIAL_CELLS_LENGTH` is the length of the counter cell array when it is first created, a power of two, and
`LOCK_FREE` and `LOCK_HELD` are the two values of `counterCellsLock`. `TOTAL_UNKNOWN` is the value `Long.MIN_VALUE`, "a
value no count can have", with which `add` says "no total, do not check". The three shifts `XORSHIFT_LEFT_FIRST`,
`XORSHIFT_RIGHT` and `XORSHIFT_LEFT_SECOND` are the triple of a 32-bit xorshift generator that rehashes the probe of a
thread; they are the published triple and a different one would not be a different tuning but a different generator
(chapters 03 and 14).

**Bulk.** `BATCH_SLACK` is the factor of the common pool's parallelism by which a bulk operation may split, "to even out
uneven subtasks": more slack means more and smaller tasks. `FIRST_BUCKET` and `ROOT_RANGE_LIMIT` are not tuning at all:
they are the arguments that a root task is given, the first bucket and a range limit it ignores (chapter 13).

**Encodings.** The remaining constants are bit patterns and sentinels, and they are fixed because other code depends on
their exact values. `HASH_BITS` is the usable bits of a hash, all but the sign bit, and `SPREAD_SHIFT` is the distance
the high half of a hash is shifted down when `NodeHash.spreadHash` spreads it. `FORWARDING_HASH`, `TREE_BIN_HASH` and
`RESERVATION_HASH` are the negative hashes with which a control node says what it is, so that a reader tells one from an
element by its sign (chapters 02 and 07). `UNLOCKED`, `WRITER`, `WAITER` and `READER` are the bits and the increment of
the lock word of a tree bin, and `LAST_READER_WITH_WAITER` is the word the last reader leaving sees while a writer waits
(chapter 15). `BIN_CHANGED` is what `clearBin` returns when the bucket changed between reading and locking it.
`CHARACTERISTICS` is the set of spliterator flags that a key, a value and an entry spliterator report, an `int` of bits
in each (chapter 12). `MAX_ARRAY_SIZE` is the largest array a collection or a view produces, a few slots below
`Integer.MAX_VALUE` "which VMs reserve".

The one constant that is left out of the table is `CpuCount.AVAILABLE`: it is the processor count of the machine, and a
page that printed it would differ from machine to machine.

## Fields

The sizing table. For each sample set of constructor arguments, a map was built through the public constructor and its
`sizeControl` was read before and after the first `put`: the length that is pending until the first put, the length of
the table after it, and the threshold. The map has no thread and only `Integer` keys, so the table is the same on every
run.

| Arguments | `sizeControl` after construction | Table length after the first put | Threshold after the first put |
|-----------|-----|-----|-----|
| `(default)` | 0 | 16 | 12 |
| `(100)` | 256 | 256 | 192 |
| `(100, 0.75f, 1)` | 256 | 256 | 192 |
| `(100, 0.5f, 1)` | 256 | 256 | 192 |
| `(100, 0.75f, 300)` | 512 | 512 | 384 |
| `(0)` | 2 | 2 | 2 |
| `(1)` | 2 | 2 | 2 |
| `(1_000_000)` | 2,097,152 | 2,097,152 | 1,572,864 |

Every fixed numeric constant of the covered classes, generated from the classes. A value shown with commas is grouped
for reading only. The classes are those of the packages `chm`, `chm.generic.map`, `chm.generic.set` and `chm.internal.*`
that `ChmClasses` registers.

| Class | Constant | Value | Visibility |
|-------|----------|-------|------------|
| `AbstractJavaUtilConcurrentHashMap` | `BATCH_SLACK` | 4 | private |
| `AbstractJavaUtilConcurrentHashMap` | `FIRST_BUCKET` | 0 | private |
| `AbstractJavaUtilConcurrentHashMap` | `ROOT_RANGE_LIMIT` | 0 | private |
| `BinUpdate` | `TREE_BIN_LENGTH` | 2 | public |
| `CollectionOps` | `MAX_ARRAY_SIZE` | 2,147,483,639 | public |
| `CollectionView` | `MAX_ARRAY_SIZE` | 2,147,483,639 | package |
| `ConcurrentHashTable` | `BIN_CHANGED` | -1 | private |
| `ConcurrentHashTable` | `EMPTY_BIN_LENGTH` | 0 | protected |
| `ConcurrentHashTable` | `MAXIMUM_CAPACITY` | 1,073,741,824 | package |
| `ConcurrentHashTable` | `NO_RESIZE_CHECK` | -1 | protected |
| `CounterCells` | `INITIAL_CELLS_LENGTH` | 2 | package |
| `CounterCells` | `LOCK_FREE` | 0 | private |
| `CounterCells` | `LOCK_HELD` | 1 | private |
| `CounterCells` | `TOTAL_UNKNOWN` | -9,223,372,036,854,775,808 | package |
| `CounterProbe` | `XORSHIFT_LEFT_FIRST` | 13 | private |
| `CounterProbe` | `XORSHIFT_LEFT_SECOND` | 5 | private |
| `CounterProbe` | `XORSHIFT_RIGHT` | 17 | private |
| `EntrySpliterator` | `CHARACTERISTICS` | 4353 | private |
| `KeySpliterator` | `CHARACTERISTICS` | 4353 | private |
| `MapTreeBinOps` | `COMPUTE_BIN_LENGTH` | 1 | private |
| `NodeHash` | `FORWARDING_HASH` | -1 | public |
| `NodeHash` | `HASH_BITS` | 2,147,483,647 | package |
| `NodeHash` | `RESERVATION_HASH` | -3 | public |
| `NodeHash` | `SPREAD_SHIFT` | 16 | private |
| `NodeHash` | `TREE_BIN_HASH` | -2 | public |
| `ResizeTransfer` | `STRIDES_PER_PROCESSOR` | 8 | private |
| `SizeControl` | `FIRST_RESIZER_OFFSET` | 2 | package |
| `SizeControl` | `LAST_RESIZER_OFFSET` | 1 | package |
| `SizeControl` | `MAX_RESIZERS` | 65,535 | package |
| `SizeControl` | `RESIZE_STAMP_BITS` | 16 | package |
| `SizeControl` | `RESIZE_STAMP_SHIFT` | 16 | package |
| `SizeControl` | `SIZE_CONTROL_INITIALIZING` | -1 | package |
| `TablePolicy` | `DEFAULT_GROWTH_LOAD_FACTOR` | 0.75 | public |
| `TablePolicy` | `DEFAULT_INITIAL_TABLE_LENGTH` | 16 | public |
| `TablePolicy` | `DEFAULT_MIN_TREEIFY_CAPACITY` | 64 | package |
| `TablePolicy` | `DEFAULT_TRANSFER_STRIDE` | 16 | package |
| `TablePolicy` | `DEFAULT_TREEIFY_THRESHOLD` | 8 | public |
| `TablePolicy` | `DEFAULT_UNTREEIFY_THRESHOLD` | 6 | package |
| `TablePolicy` | `GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM` | 0.25 | package |
| `TablePolicy` | `GROWTH_LOAD_FACTOR_MAXIMUM` | 1.0 | package |
| `TablePolicy` | `MAX_INITIAL_TABLE_LENGTH` | 1,073,741,824 | private |
| `TablePolicy` | `MAX_TREEIFY_THRESHOLD` | 268,435,456 | package |
| `TablePolicy` | `MIN_INITIAL_TABLE_LENGTH` | 1 | package |
| `TablePolicy` | `MIN_TRANSFER_STRIDE` | 1 | package |
| `TablePolicy` | `MIN_TREEIFY_THRESHOLD` | 2 | package |
| `TablePolicy` | `MIN_UNTREEIFY_THRESHOLD` | 1 | package |
| `TablePolicy` | `NEVER_TREEIFY` | 2,147,483,647 | public |
| `TablePolicy` | `TREEIFY_CAPACITY_PER_THRESHOLD` | 4 | package |
| `TreeBinLockState` | `LAST_READER_WITH_WAITER` | 6 | private |
| `TreeBinLockState` | `READER` | 4 | package |
| `TreeBinLockState` | `UNLOCKED` | 0 | package |
| `TreeBinLockState` | `WAITER` | 2 | package |
| `TreeBinLockState` | `WRITER` | 1 | package |
| `ValueSpliterator` | `CHARACTERISTICS` | 4352 | private |

## Invariants

1. The table length is always a power of two and at most `MAXIMUM_CAPACITY` (`tableSizeFor`,
   `SizeControl.roundUpToPowerOfTwo`). It is the length the constructor asked for, `DEFAULT_INITIAL_TABLE_LENGTH` when it
   asked for none, or a larger one after a presize or a resize; a small capacity gives a table shorter than the default
   (the rows `(0)` and `(1)` of the sizing table).
2. With the default policy, from a length of four up, the threshold is three quarters of the length, whatever
   `loadFactor` was passed: the threshold is `resizeThreshold`, and `loadFactor` is used for the first length only. For
   lengths one and two it is one and two. With another growth load factor it is that fraction of the length, rounded up.
3. No constant of `j4work-collections` is read from a system property or an environment variable: a search of its sources for
   `System.getProperty` and `getenv` finds none. The only run-time inputs are the constructor arguments, the argument of
   each bulk call, and the processor count and the common pool, which come from the JVM.
4. The untreeify threshold of a policy is below its treeify threshold (unless trees never occur), and its minimum
   treeify capacity is at least four times its treeify threshold; `withTreeifyThreshold` derives both, and
   `DEFAULT_TREEIFY_THRESHOLD`, `DEFAULT_UNTREEIFY_THRESHOLD` and `DEFAULT_MIN_TREEIFY_CAPACITY` satisfy both.
5. Every numeric constant of the covered classes is named in this chapter's own text, in a code mark, and classified;
   the test reads the list from the classes.

## Figures

The sizing table above is the generated figure of this chapter. Besides it, the timeline of chapter 04 shows what the
constructor argument does to `sizeControl` across the first put of a map constructed for a hundred mappings:

![At new map(100): table.length is null, sizeControl is 256, baseCount is 0. At after put 1: table.length is 256, sizeControl is 192, baseCount is 1.](figures/size-control-presized.svg)

## Life

This chapter has no lifecycle. It is a reference: the arguments are given once at construction, and no tunable changes
over the life of the map.

## Where the reference does it differently

The JDK's map has the same arguments with the same effect, and the same fixed constants, but it writes them as bare
numbers inside expressions. Here every constant is named and carries a Javadoc that says what it governs: `BATCH_SLACK`
and `STRIDES_PER_PROCESSOR` are names for numbers the reference writes inline, and the threshold, which the reference
writes as the expression `n - (n >>> 2)`, is the length times the growth load factor of the policy. The processor count
is read in one place, `CpuCount`, instead of at each use, and the sizing field and its states are a class,
`SizeControl`, instead of a bare `int` field with comments.

## What this means for the code

- A new numeric constant in a covered class fails a test of the manual generator until this chapter names it in its own
  text, in a code mark, and puts it in a group above.
- A constant that becomes configurable, read from the constructor or from a property, is a design change, not an edit:
  it is decided against the [mission and principles](../design/mission-and-principles.md), and this chapter changes
  first. The variation points of the table policy are such changes, decided one by one; the
  [inventory of variation points](../design/variation-points.md) says which are exposed and which are not.
- Do not describe the growth threshold as a function of `loadFactor`: it is a function of the growth load factor of the
  policy.
- Do not put a machine-dependent number in a page. Name the quantity and its formula, as this chapter does for the
  processor count.

## Check yourself

1. What does `loadFactor` change, and what does it not change? What decides when the table doubles?
2. What table does `new ViewlessConcurrentHashMap<>(100)` allocate, and when? Which row of the sizing table says so?
3. Why does `concurrencyLevel` still exist, and what does it do?
4. Which quantities depend on the processor count, and where does each enter the code?
5. What bounds the number of counter cells?
6. Why are the tree thresholds 8 and
   6, and not equal?
7. Can any constant be set at run time? Why or why not? Which settings can be chosen per table, and where?
8. Which field would you read first to find an element, and with which memory ordering? Does any tunable change it?

Up: [How it works](README.md). Previous: [16 Trade-offs](16-trade-offs.md). Next: [19 Primitive maps and sets](19-primitive-maps-and-sets.md).
