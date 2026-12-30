# Primitive skip lists

Up: [design](README.md).

This page explains why the ten sorted collections of `j4work-collections` look the way they do: a concurrent sorted set
of `int` or `long` elements and a concurrent sorted map from `int` or `long` keys to `int`, `long`, `double` or object
values. What they offer, and how to use them, is on the [page for users](../using/sorted-collections.md); here are the
structure, the promises it makes to several threads, and the reasons for what was built and for what was left out. The
measured answer to how they compare with the JDK's `ConcurrentSkipListMap` is in the
[scorecard](../measurements/scorecard/README.md), which has rows for the sorted classes; this page makes no claim about
speed or size beyond what the structure implies.

## Why a skip list that boxes nothing

The JDK's `ConcurrentSkipListMap` stores a boxed key and a boxed value for every entry, and its set is a wrapper around
that map. The aim of these classes is the same as that of the primitive hash tables: the key and the value are fields of
the node, so that no object stands between the entry and the data. A sorted collection keeps its keys in order while
several threads read and write, and it answers the questions an order allows (the least key, the greatest key not above
a given one, a range), which a hash table cannot.

The algorithm is the JDK's, written for primitive keys. The set is its own list and not a wrapper around a map, as
`ObjectConcurrentHashSet` is its own table.

## The structure

A skip list is a sorted, singly linked list of nodes, the base list, and above it towers of index nodes that a search
descends to find the predecessor of a key in logarithmic time.

**The base list.** A node holds the key, for a map the value, and the node that follows. The key never changes. The list
starts at a head node and ends where `next` is null. A node is deleted when the node after it is a marker, a node that
carries no mapping and exists only to be appended behind the dead node; the node and its marker are unlinked together.
The marker stops another thread from inserting a new node behind a node that is being deleted.

**The index.** An index node holds the base node it leads to, the index of the same key one level down, and the next
index on its own level. The tower of one key is the chain of its index nodes through `down`. A search starts at the top
level, moves right while the next index is not beyond the key, drops down a level, and ends on the base list at the node
before the key. The `right` field is written only by compare-and-set, and a search that meets the index of a deleted
node unlinks it.

**How a tower height is drawn.** Not every node has a tower. A new node gets one when the three low bits of a random
`int` are zero, one node in eight. The height of the tower is then read from a random `long`: its bits are read from the
top, and every set bit in a row from the top is one more level, so each level is half as likely as the one below. The
index is sparser than the JDK's, which gives a tower to one node in four, and an index node carries no key of its own;
it reaches the key through the base node it points to.

**The counter.** `size()` reads a `LongAdder` that is created at the first insertion, as in the JDK. An empty collection
holds no head and no counter.

## The deletion mark

The JDK deletes a node in two steps: it sets the value of the node to null with a compare-and-set, which is the moment
the mapping is gone, and then it appends the marker. A primitive value has no null, so the first step needs another
form, and the three kinds of collection take three.

- **A set** has no value to race with. The element is gone when the marker is appended to its node, with one
  compare-and-set on `next`. Insertion, removal and the reads are lock-free.
- **A map to `int`, `long` or `double`** cannot mark the value, and a mark in a second field could be set while another
  thread replaces the value, after which the replacement would be lost and both calls would have reported success. The
  two writes that touch an existing node, replacing its value and deleting it, therefore take the monitor of the node.
  Under it the replacement checks that the node is not deleted, and the removal appends the marker. No write of a value
  follows the marker, and a replacement and a removal of one key can never both succeed. Everything else stays
  lock-free: every read, every insertion of a new key, the index. A reader that has found a node live reads its value
  without the monitor, and that is the last value of the mapping even if the marker arrives meanwhile, because nothing
  is written after it. The hash tables of the library write under the monitor of a bin in the same way.
- **A map to objects** uses the JDK's form. The value field is volatile and nullable, every write of it is a
  compare-and-set, and a mapping is gone at the moment its value becomes null. A thread that meets a node whose value is
  null helps with appending the marker and unlinking before it goes on. The object map has no `synchronized` block,
  because an object value has a null to mark with.

A rejected alternative for the primitive maps is to replace a value by a new node, appended together with a marker in
one compare-and-set. It stays lock-free and costs two allocations for every replacement, on exactly the operations a
counter map runs most (`addAndGet`, `merge`), and the library exists to avoid that garbage. A second rejected
alternative is to pack the mark into the value field: a 64-bit value leaves no bit, and an `int` value would need a
wider field and more bytes per entry for one kind, in exchange for two mechanisms instead of one.

## What is promised to several threads

The interfaces `ConcurrentSortedLongSet` and its siblings state three guarantees on top of those of the concurrent hash
interfaces, and the classes keep exactly these.

**Point operations are atomic per key.** The Javadoc of the base classes names a linearization point for each of them:
an insertion of an absent key linearizes at the compare-and-set that links the node; a lookup at the read of the value
of a live node, or at the read that ended the walk when there is none; a replacement at the write of the value under the
monitor; a removal at the compare-and-set that appends the marker, of which exactly one of several removers wins. The
concurrency tests run a removal against a replacement of the same key as a named scenario for each of the three deletion
forms.

**Traversals are ascending and weakly consistent.** Every traversal, array and stream shows the elements in ascending
order, never throws for a change made by another thread, and may or may not show that change.

**The polls remove what they return, and are weaker than linearizable.** `pollFirst` and `pollLast` remove the element
(the mapping) they return, the element was the first (last) of the collection at some moment during the call, and no
other call is handed the same one. A poll is not linearizable, as the polls of the JDK's skip lists are not: it reads
the end node and deletes it afterwards, so another thread can insert a smaller element between the two, and a read made
afterwards may still see the polled element present. For the maps to primitive values the deletion checks, under the
monitor of the node and in the one critical section, that the node is live and still the first (last), so that the key
and the value handed over were the first mapping together. The concurrency tests judge each poll against the table of
results the promise allows, because a sequential specification would fail a correct poll; an execution outside the table
fails the test.

**What is not promised.**

- `size()` is an estimate while other threads update the collection. The count is adjusted after the operation takes
  effect, so a set holding one element can be seen with a size other than one beside a poll and an insertion of that
  element.
- A range operation (`forEach`, `forEachWhile`, the array and the stream of a range, `removeRange`, and the descending
  forms of the first four) sees the elements one at a time while other threads write; its result is a statement about no
  single moment, and it is not atomic as a whole. The bulk operations are not atomic as a whole either.
- A function of the compute family. In the primitive maps it runs once, under the monitor of the node, for a present
  key; for an absent key it runs before the node is linked and outside any monitor, and its result is discarded if
  another thread entered the key meanwhile. In the map to objects there is no monitor, so a function for a present key
  is called again after a lost race, and the class says so. A function must be short and must not touch the map it is
  called on.
- `replaceAll` of the primitive maps runs its function once per mapping under the monitor of the node, where the hash
  maps run it outside any lock and may run it again.

## Ranges, order and the descending walk

A range is given as two arguments, to the operation that needs it or to one of the views, and both bounds are inclusive.
A half-open range of whole numbers cannot include the greatest `long` and has no form for "from here to the end", while
the closed form expresses every range, because `[a, b)` is `[a, b - 1]`. This differs from the half-open default of the
JDK and of fastutil, which is why the parameters are named `firstKey` and `lastKey` and the Javadoc says so. A first
bound above the last throws `IllegalArgumentException` that names both. The code never increases or decreases a bound,
so there is no overflow at the ends of the type.

The list is linked one way. A descending range operation starts at the greatest element not above the last bound, which
is a floor search, and then asks for the greatest element strictly below the one it has just seen, one search per
element, until the element is below the first bound or there is none. There is no backward link and no extra field in a
node. The cost is logarithmic per element and the walk is weakly consistent. The documentation says the cost, so that a
reader who needs a long descending scan can weigh it.

## Views and cursors

A range view, which `range`, `rangeFrom` and `rangeUpTo` return, holds its skip list and two inclusive bounds, and
nothing else. It copies nothing, so a change made through the view or through the collection is seen by both. An
operation on one key or element first asks whether it lies within the bounds and only then calls the operation of the
base. A search for an end or a neighbour is a search of the list from within the bounds, and what it finds outside them
is no answer. A walk, a poll, a count and a removal of everything in the view are the bounded operations of the base,
given those bounds. A range asked of a view is cut to the bounds of that view and becomes a view of the same list, so
views of views do not stack. This is why a view gives the guarantees of the collection itself, and why its `size()`
walks: the list keeps one count for the whole of it and none for a part. `isEmpty()` is the cheap question, one search.

What a view refuses is an insertion outside its bounds. `add`, `put`, `merge` and every other operation that can insert
throw an `IllegalArgumentException` that names the key and the bounds, and one that takes a function throws before it
calls the function. A read of a key outside the bounds has a true answer, that the view holds no such key, and so has a
removal or a replacement. An insertion has none: it could only be dropped, which would lose it, or be made in the
collection, where the view that was asked to make it could not show it.

The iterators go one way, and those of a map hand out keys or values. A class that implements an interface of another
library with iterators that step both ways and entries that write through needs more: a position it can step from in
either direction, with the key and the value of one mapping together. Looking up the value of a key that an iterator
returned would be a second search, and could pair the key with a value from another moment. The cursor of a skip list
(`LongSkipListCursor`, `LongLongSkipListCursor` and their siblings) is that position. It is kept as a boundary key and
a side, before or after that key, and not as a node, so it stays defined whatever happens to the list. `moveNext` and
`movePrevious` step over the element or the mapping after or before the position. The cursor also remembers the node it
stepped over and follows its link while the node is live; once that node has been deleted, the next step searches from
the boundary. A map's cursor reads the value as it steps, and when the node it found has been deleted before that read,
it looks again from the position, which has not moved. A step back that cannot use the remembered node is a search, for
the reason that each element of a [descending range](#ranges-order-and-the-descending-walk) costs one.

A map's cursor can also write. `replaceValue` writes the node of the current mapping without a search, and looks the key
up only when that node has been deleted, so it replaces the value of the current key if the map holds a mapping of that
key at that moment. `remove`, which the cursor of a set has too, removes the current key or element by one search, as
every removal does, and leaves the position where it is, so the walk can go on in either direction. A cursor is weakly
consistent. It never throws for a change made by another thread, it meets exactly once what stays within the bounds for
a whole walk in one direction, and it may or may not meet what is added or removed meanwhile. The cursor itself is for
one thread: its position is its own state, which nothing synchronizes.

A cursor is reached only from a subclass of a base, through the protected `newElementCursor` of a set and
`newEntryCursor` of a map, which take the two bounds; no public method of the ten collections hands one out. It serves
adapters and other extensions of the bases, while code that uses the ten classes has iterators, views and the range
operations. A public method that returns a cursor can be added without breaking a program that uses the classes.

## What is left out, and why

**No comparator.** The order is the natural ascending order of the primitive key. A comparator on primitives would cost
a call per comparison on the hot path of every search. Descending order is covered by the descending range operations.

**No object keys.** A skip list with object keys would be an equivalent of the JDK's class. Per entry it could save
nothing, because the node and the index are the same size, and an equivalent of a JDK class is not what the library
publishes.

**No `subMap`, `headMap`, `tailMap` and `descendingMap`: three `range` views instead.** Every sorted map and set has
`range`, `rangeFrom` and `rangeUpTo`, which return a live view typed as the sorted interface of the collection, so that
a part of it can be handed to code that knows nothing of bounds. Both bounds are inclusive, and the names are not the
JDK's because `subMap(a, b)` means a half-open range. A view keeps no counter, so its `size()` walks it, as the views of
the JDK's class do. A range asked of a view is cut to the bounds of that view. There is still no descending view: the
descending range operations exist, and a descending view would double the view and iterator classes for a walk that
costs a search per element.

**No entry objects, and no `java.util.Map` or `java.util.Set`.** Absence is never an exception, a boxed null or an entry
object: an operation returns an optional or takes the key to return when there is none, and a poll hands the key and the
value to a consumer. The classes implement the library's own primitive interfaces, which the sorted interfaces extend
without changing them, as [the primitive API design](primitive-api-design.md) describes.

**No Eclipse Collections adapter for the sorted classes.** An Eclipse `MutableLongSet` over a skip list would only
duplicate the hash adapter without the order.

**No sharing of code with the hash tables.** The nodes of a hash table carry a hash and belong to a bin, and the table,
the traverser and the resize have no counterpart in a skip list, so the algorithms share no line. What is shared is the
vocabulary: the bases of the skip lists have the shape of the hash bases, with protected operations named after the
entry they act on and a public class that is a set of one-line methods, so that a binding to an interface, an adapter or
a serial form is written the same way for both structures. The contract tests of the primitive interfaces are rendered
once per implementation, so a skip list runs the tests the hash classes run, and adds its own for order.

**The bases are public.** `AbstractLongConcurrentSkipListSet`, `AbstractLongLongConcurrentSkipListMap` and the other
eight are public abstract classes in the exported packages of their collections. The collection, its range view and an
adapter in another module all need the same walks over the list, and public bases let each of them call one set of
bounded operations instead of walking the list by itself. A walk takes two inclusive bounds, and the whole list is the
range from the least to the greatest value of the key type, so no operation exists twice. No protected operation hands
out a node, an index or a marker, or takes one: a caller sees keys, values, iterators and spliterators, and the links of
the list stay inside the package, where a subclass cannot break them. The bases have no superclass.

## Equality of values, serialization

Two `double` values are the same when `Double.doubleToLongBits` gives the same bits, as in the hash tables, so a `NaN`
equals itself and `0.0` differs from `-0.0`; every comparison of a value with another goes through one method. A map to
objects compares values with `equals`.

The classes are serializable through a proxy, as the hash classes are. The set writes each element as a `true` and the
element, in ascending order, then a `false`; the map writes each mapping as a `true`, the key and the value, in
ascending order of the keys, then a `false`. There is no count, because a skip list has nothing to size. A reader
refuses a stream whose keys do not ascend strictly, because the form promises the order and a reader that trusts it can
build the list in one pass. The write is one weakly consistent walk of the base list. The proxy is not inherited, so a
subclass that is to be serializable declares its own serial form.
