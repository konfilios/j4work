# 13 Bulk operations

Up: [How it works](README.md). Previous: [12 Views and spliterators](12-views-and-spliterators.md). Next: [14 Counting](14-counting.md).

The map offers three kinds of operation that walk every mapping and may use several threads: `forEach`, `search` and
`reduce`, each in forms for keys, values, entries and (key, value) pairs. Each call builds a tree of tasks over the
buckets of the table. The caller's thread runs the root, the other tasks run in a fork-join pool, and every task walks
its own range of buckets with its own `Traverser` (chapter 11). The call returns when the tree has completed. A
parameter, `parallelismThreshold`, decides how big the tree is, and it can be set so that there is no tree at all. This
chapter says what a task is, how a range is split, what the three kinds do differently, and what the operations promise
about a map that others are changing.

## What it is

There are 31 task classes in `chm.generic.map`, all subclasses of one base, `BulkTask`, which extends the JDK's
`CountedCompleter`. They come in three shapes, and the public method of the map builds the root task of the right class,
with a split control computed by `batchFor`, and calls `invoke()` on it.

| Shape | Example class | Families (classes) | What the shape does |
|-------|---------------|--------------------|---------------------|
| forEach | `ForEachKeyTask` | `ForEach` keys, values, entries, mappings, and the same four with a transformer (8) | applies an action to every element; no result |
| reduce | `ReduceKeysTask` | `Reduce` keys, values, entries (3); `MapReduce` keys, values, entries, mappings, each as an object result and as a double, an int and a long (16) | combines the elements with a reducer; the result is returned |
| search | `SearchKeysTask` | `Search` keys, values, entries, mappings (4) | applies a function until one call returns non-null; that result is returned |

![Class diagram. Classes: CountedCompleter; BulkTask (members: Traverser walker, int batch, canSplit(), splitOff(), lowerLimit(), currentTable(), advance()); ForEachKeyTask (members: action, compute()); ReduceKeysTask (members: reducer, result, forkedRights, compute()); SearchKeysTask (members: searchFunction, result, compute()). Inheritance: BulkTask extends CountedCompleter; ForEachKeyTask extends BulkTask; ReduceKeysTask extends BulkTask; SearchKeysTask extends BulkTask.](figures/13-bulk-task-classes.svg)

The diagram shows one class of each shape; the other 28 repeat these three with another kind of element, another
function type, or a primitive result, and differ in nothing else that this chapter says.

**The reader path.** A bulk operation reads the field `table` once, when the map builds the root task (`tableToWalk`,
chapter 11), and each task reads the slots of its range with acquire ordering through `nodeAt` (chapter 01), then `next`
and `value`, which are volatile, exactly as an iterator does. A tree bin is walked as its list through the volatile
`first`. So the order of reads that finds an element is: `table` (volatile, once), a slot (acquire), `next` and `value`
(volatile). The only new edges are the ones between tasks, the fork that hands a range to another thread and the
completion that hands a result back, and those are the family of chapter 15.

### What a task is

A task owns a range of buckets of the INITIAL table, `[rangeStart, rangeEnd)` of its `Traverser`, and the split control
`batch`. The upstream class repeats the fields and the code of the traverser inside every task, because it has to extend
`CountedCompleter`. Here `BulkTask` holds a `Traverser` instead, in the field `walker`, and `advance()` only calls it,
so the walking logic exists once, as the class comment of `BulkTask` says. The root covers the whole table. A task that
is forked from another is created from the table its parent is reading at that moment, `currentTable()`, which can
already be a later table if a resize has begun, with the length of the initial table, `initialTableLength()`, as its
base size. That is the one thing that keeps the index arithmetic of chapter 11 valid across a resize: the ranges are in
units of the initial table, whatever table a task is reading, and each step of the walk visits the upper halves of a
split bucket together with the bucket.

### How a range is split

The caller chooses `parallelismThreshold`, "the (estimated) number of elements needed for this operation to be executed
in parallel", and `batchFor` turns it into the split control of the root:

| Condition (in this order) | `batchFor` returns |
|---------------------------|--------------------|
| `parallelismThreshold` is `Long.MAX_VALUE` | 0: the caller's thread does everything and no task is forked |
| the estimated size (`sumCount`, chapter 14) is 1 or less, or less than the threshold | 0 |
| the threshold is 0 or less | `maxBatch`, which is the parallelism of the common pool times `BATCH_SLACK` (4) |
| otherwise | the size divided by the threshold, at most `maxBatch` |

The value of `maxBatch` depends on the machine, so this page gives its formula and not a number. A threshold of 1
therefore means maximal parallelism, in the words of the class documentation, and `Long.MAX_VALUE` means none.

A task splits while `canSplit()` is true: its `batch` is above 0 and its range has more than one bucket
(`canSplitRange`, chapter 11). One split is `splitOff()`: the task keeps the lower half of its range, halves `batch`
(`batch /= 2`), and returns the end of the range as it was, which is the end of the upper half. The task then creates a
child for the upper half, `[lowerLimit(), upperLimit)`, with its own already halved `batch`, and forks it. So `batch`
bounds the DEPTH of the splitting and not the work of a task: a task whose `batch` has k bits can split k times, and a
split control with k bits gives two to the power k tasks when the range allows it: 3 has two bits and gives four tasks.
The chunks are ranges of buckets, not counts of elements, so a table with its mappings in a few buckets gives uneven
chunks, as chapter 12 says of the spliterators: the split halves buckets, whatever is in them.

![Flowchart, top to bottom. Nodes: start: compute() of a forEach task; split: canSplit(): batch above 0 and more than one bucket? (a question); pend: addToPendingCount(1); off: upperLimit = splitOff(): keep the lower half, halve batch; fork: new task(this, batch, lowerLimit(), upperLimit, currentTable()), fork(); walk: advance() over the kept range, the action on each key; done: propagateCompletion(). Edges: start to split; split to pend (yes); pend to off; off to fork; fork to split; split to walk (no); walk to done.](figures/13-for-each-task-steps.svg)

### The three shapes

The completion of a task tree is done by `CountedCompleter`. Four of its methods matter here, as its documentation
describes them: `addToPendingCount(delta)` atomically adds to the number of children that have not completed;
`propagateCompletion()` is `tryComplete()` without the `onCompletion` call, and decrements the pending count of the
completer chain, completing each ancestor whose count reaches zero; `firstComplete()` returns the task itself if its
pending count is zero and otherwise decrements it and returns null; `nextComplete()` returns the completer of a task
whose own count is zero, or decrements the completer's count and returns null; and `quietlyCompleteRoot()` completes the
root without waiting for the others.

**forEach.** The task adds 1 to its pending count for each task it forks, walks its own range calling the action on each
element, and calls `propagateCompletion()` once. The operation returns when every task has done so, which is why a task
that forgot to would hang the caller. This is the diagram above.

**reduce.** A task forks as above, and also keeps a chain of the tasks it forked in `forkedRights`, each linked to the
one before by `nextForkedRight`. It walks its own range into its `result`, folding each element in with the reducer, and
then merges: `mergeCompletedTasks` walks `firstComplete()` and `nextComplete()` up the completers, and for each task
that is complete it folds the `result` of every task of its `forkedRights` into its own. The result of a reduce is
therefore combined in an order that depends on which task finishes when, so the reducer must be commutative and
associative, "more formally, it should be both associative and commutative", in the words of the documentation. A null
result means "nothing yet", and so null is the implicit basis of the object reductions; the primitive forms take a basis
that must be the identity.

**search.** Every task of one search shares one `AtomicReference`, the `result`. A task checks it before each fork and
before each element and stops when it is not null. The task that finds an element for which the function returns
non-null sets the reference by `compareAndSet` from null, and if it wins it calls `quietlyCompleteRoot()`, which ends
the operation for the caller without waiting for the others. A task that loses the compare-and-set has found a result
that is discarded. So the result is "any" matching element, the first one to be set, and not the first in any order: the
documentation says "Upon success, further element processing is suppressed and the results of any other parallel
invocations of the search function are ignored". A task that stops because it saw a result does not call
`propagateCompletion()`; the winner has completed the root.

### What a bulk operation promises

Bulk operations are weakly consistent as the traverser is (chapter 11), and the class documentation says what that means
for them: "The result of any bulk operation reflects the composition of these per-element relations (but is not
necessarily atomic with respect to the map as a whole unless it is somehow known to be quiescent)." The operations never
change the map themselves; what they call can. The documentation asks that functions passed to a bulk operation "should
not depend on any ordering, or on any other objects or values that may transiently change while computation is in
progress; and except for forEach actions, should ideally be side-effect-free". A function that modifies the map the
operation walks is not forbidden by the code of the bulk tasks, but the compute methods have the explicit rule that the
function must not modify the map during computation, and a function that blocks holds a thread of the pool.

A mapping cannot be seen twice by one operation. A key hashes to one bucket of the initial table, and that bucket, with
its upper halves after a resize, lies in the range of exactly one task, whose traverser returns each node at most once.

## Fields

| Name | Class | Type | Kind | Who writes it | Ordering |
|------|-------|------|------|---------------|----------|
| `walker` | `BulkTask` | `Traverser` | final, transient | the constructor | the fields of the traverser are plain: one task, one thread (chapter 11) |
| `batch` | `BulkTask` | `int` | plain | the constructor, `splitOff` | read and written by the thread that runs the task |
| `action`, `reducer`, `searchFunction` and the other functions | the task classes | functions | final, transient | the constructor | handed to a forked task by `fork()`, which is the edge |
| `result` | reduce tasks | the result type | plain, transient | `compute`, `mergeForkedRights` | a child's `result` is read by the parent's merge after the child completed: the completion of `CountedCompleter` is the happens-before edge, chapter 15 |
| `forkedRights` | reduce tasks | the task type | plain | `compute`, `mergeForkedRights` | written by the forking task before the fork, read by the merging thread after the completions |
| `nextForkedRight` | reduce tasks | the task type | final | the constructor | as above |
| `result` | search tasks | `AtomicReference` | final reference, one shared by all tasks | `compareAndSet` from null, once | atomic: set at most once, seen by every other task's check |

The constants of the operation: `FIRST_BUCKET` is 0, the first bucket a root task starts from, `ROOT_RANGE_LIMIT` is 0,
the limit passed to a root, which ignores it and covers the whole table, and `BATCH_SLACK` is 4.

## Invariants

1. A task and the tasks forked from it cover disjoint ranges of the buckets of the initial table, and together the range
   the task started with (`splitOff` keeps the lower half, the child takes the upper).
2. `batch` is halved at every split, and a task with `batch` of 0 does not split (`splitOff`, `canSplit`).
3. The root covers the whole table, including a table with no buckets, which gives it a range it cannot split
   (`BulkTask` constructor, `tableToWalk`).
4. Every task calls `propagateCompletion()` exactly once, after its own range is done, and the operation returns when
   all have (`ForEachKeyTask.compute`); in a search, a task that stops on seeing a result leaves the completion to the
   winner (`SearchKeysTask.searchOwnRange`).
5. The shared result of a search is set at most once, by compare-and-set from null (`SearchKeysTask.searchOwnRange`).
6. A reduce merges the results of the tasks it forked only after they have completed (`firstComplete`, `nextComplete`).
7. A bulk operation never changes the map by itself: the tasks only read.

## Figures

![A table of 16 buckets split by a bulk task. A task created for buckets 0 to 16 with batch 3 ends with batch 0 and walks 0 to 4. A task created for buckets 8 to 16 with batch 1 ends with batch 0 and walks 8 to 12. A task created for buckets 12 to 16 with batch 0 ends with batch 0 and walks 12 to 16. A task created for buckets 4 to 8 with batch 0 ends with batch 0 and walks 4 to 8.](figures/bulk-range-tree.svg)

A map of 16 slots with the keys 0 to 10, and a root task with a split control of 3. The figure draws each task as a box
as wide as the range it was created for, one row per level of the fork tree, in the colour of a list node because the
legend has no entry for a task. The tree was built by calling the same steps as `compute` makes before it walks,
`canSplit`, `splitOff`, `lowerLimit`, `currentTable` and the constructor, and no task was run or forked, so the picture
does not depend on a thread pool. The root, created for buckets 0 to 16 with a `batch` of 3, splits twice. The first
split halves `batch` to 1 and forks a task for 8 to 16, created with a `batch` of 1; that task splits once, to a `batch`
of 0, and forks a task for 12 to 16. The second split of the root halves `batch` to 0 and forks a task for 4 to 8,
created with a `batch` of 0. The root keeps 0 to 4. Four tasks therefore walk four ranges of four buckets: 0 to 4, 4 to
8, 8 to 12 and 12 to 16. They are disjoint, they cover the table, and the keys each one's own traverser returns are the
keys of its slots: 0 to 3, 4 to 7, 8 to 10, and none for the last one, because the slots 11 to 15 are empty. That is
what uneven chunks look like: the work is split by buckets, so the task for 12 to 16 has nothing to do while the task
for 8 to 12 has three keys. A root created with a `batch` of 0 does not split at all.

![At created: original rangeStart is 0, original rangeEnd is 16, original estimate is 11, split-off rangeStart is none, split-off rangeEnd is none, split-off estimate is none. At trySplit 1: original rangeStart is 0, original rangeEnd is 8, original estimate is 5, split-off rangeStart is 8, split-off rangeEnd is 16, split-off estimate is 5. At trySplit 2: original rangeStart is 0, original rangeEnd is 4, original estimate is 2, split-off rangeStart is 4, split-off rangeEnd is 8, split-off estimate is 2. At trySplit 3: original rangeStart is 0, original rangeEnd is 2, original estimate is 1, split-off rangeStart is 2, split-off rangeEnd is 4, split-off estimate is 1.](figures/spliterator-split.svg)

The figure of chapter 12, shown again because a spliterator and a bulk task halve a range with the same `splitRange`:
the one that splits keeps the lower half, and the new one starts at the midpoint.

## Life

A call starts with `parallelismThreshold`. `batchFor` reads the estimate of the size and returns the split control. The
map reads `tableToWalk()` once and builds the root task. `invoke()` runs `compute()` on the caller's thread: the root
splits and forks children, and each fork starts in the pool the caller runs in if it is a pool thread, and otherwise in
the common pool. The root walks its own range. The children do the same with their halves. As each task finishes its
walk, the completion count of its completer falls, and the last one completes the root. A reduce merges on the way up; a
search ends when one task completes the root. `invoke()` then returns the result of the root, `null` for a forEach. The
task objects are not kept: they are garbage after the call.

## Where the reference does it differently

The decisions are the JDK's. `BulkTask` holds a `Traverser`, `walker`, where upstream repeats the traverser's fields and
its `advance()` in the task, which is the one structural difference, and the reason the class comment gives. The split
is four named methods, `canSplit`, `splitOff`, `lowerLimit` and `currentTable`, where upstream writes it as one `for`
loop with assignments in its condition and arguments (`batch >>>= 1, baseLimit = h`). `batchFor` is a method with one
`return` per case, and `BATCH_SLACK`, `FIRST_BUCKET` and `ROOT_RANGE_LIMIT` are named constants where upstream writes
`<< 2` and two zeros. The reduce merge is a private method, `mergeCompletedTasks`, called at the end of `compute`.

## What this means for the code

- Pass `Long.MAX_VALUE` to keep a bulk operation on the calling thread, and a small positive number to get parallelism
  on a map that is big enough; measure before you choose in between.
- The function you pass runs on several threads at once for a forEach, a reduce or a search: it must be thread-safe and
  must not depend on an order. A reducer must be commutative and associative.
- Do not expect a search to return the first match in any order, or the same match twice.
- Do not modify the map from inside a function you passed, and do not block: a pool thread is held for as long as you
  hold it.
- A new task class extends `BulkTask`, splits with the four methods, and must call `propagateCompletion()` once, or the
  call never returns.
- An uneven table gives uneven work; the number of tasks does not tell you how the elements are shared out.

## Check yourself

1. What does `parallelismThreshold = Long.MAX_VALUE` do?
2. What does `batch` bound, and how many times can a task with a `batch` of 3 split?
3. In what units is the work split, and why can the chunks be uneven?
4. After a resize has begun, what does the traverser of a newly forked task start from, and with what base size?
5. Two tasks of a search both find a matching element. Which result is returned, and how is it chosen?
6. What happens if a task of a forEach forgets `propagateCompletion()`?
7. Can a bulk operation see a mapping twice? Why or why not?
8. Which field would you read first to find an element, and with which memory ordering?

Up: [How it works](README.md). Previous: [12 Views and spliterators](12-views-and-spliterators.md). Next: [14 Counting](14-counting.md).
