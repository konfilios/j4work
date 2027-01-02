# fastutil adapters

Up: [design](README.md).

This page explains why the twenty-two classes of `j4work-collections-fastutil` look the way they do. What they offer and
how they differ from fastutil's own classes is on the [page for users](../using/fastutil-adapters.md); here are the
reasons. Each section is one decision, and each decision is a consequence of one aim: a program written against fastutil
gets this library's collections with no object in between and no promise of fastutil's that is quietly weaker. The
decisions are those of the [Eclipse Collections adapters](eclipse-collections-adapters.md), applied to a different
interface family; where the two modules differ, the section says so. Twelve classes are hash maps and hash sets, two are
sorted sets and eight are sorted maps; the sections up to [the sorted sets](#the-sorted-sets-extend-the-skip-list-base)
that speak of a table, a bucket or a policy are about the hash classes.

## Subclasses of the published bases, not wrappers

A wrapper holds a map of this library and forwards each call. It costs an object per collection and a call per
operation, and it has a second identity: the wrapper and the map it wraps are two objects, so a program can hold the one
and lose track of the other. An adapter is the map. It extends the published base of its shape and implements the
fastutil interface; a set holds no state of its own, and a map holds only its default return value. Each of its methods
is the call of one operation of the base followed by the conversion of the outcome to what the fastutil interface
returns.

The adapters cannot extend the public class of the same shape, for example `IntIntConcurrentHashMap`, and implement the
fastutil interface as well. The two disagree on methods of the same name and parameters: `put(int, int)` of fastutil's
`Int2IntMap` returns the previous value where the library's returns nothing, and `remove(int)` returns the previous
value where the library's returns whether the key was present. A class cannot declare both. The collections are
therefore built in two layers, as [shared core by inheritance](shared-core-by-inheritance.md) describes for the table:
an abstract base that owns the table and implements no collection interface, with its operations named after the entry
they act on, and a binding per interface that adds the public methods of that interface. The library's own class and the
fastutil adapter are two bindings of one base. The bases are published and open to subclassing at the subclasser's own
risk, as every published class is.

## The adapters implement fastutil's interfaces and not the library's own

A program that wants the interfaces of `j4work-collections-api` uses the classes of `j4work-collections`; a
program that wants fastutil's uses the adapters. The reason is the one above, and it is the same as for the Eclipse
adapters: fastutil's interfaces have method names and return types that differ from the library's own, and the same
method cannot have both signatures in one class. A class that tried to implement both families would have to drop
methods of one of them, so each family has its own class. The [primitive interfaces
page](../using/primitive-interfaces.md) lists both.

## Two packages and no module descriptor

The Eclipse module spreads its classes over four packages that it exports, and it has a module descriptor. The fastutil
module has two packages, `org.j4work.collections.chm.fastutil` for the hash classes and
`org.j4work.collections.skiplist.fastutil` for the sorted sets and maps, and no descriptor, only the automatic module
name `org.j4work.collections.fastutil` in its manifest. The reason is how fastutil is published: as two jars,
`fastutil-core` and `fastutil`, with two module names and the same packages. A descriptor would have to name one of
them, which would shut out every module-path user of the other. A jar with only a name reads whichever of the two is
there, and the module depends on `fastutil-core`, which holds every type the twenty-two classes need.

## The stored null

The table of this library holds no null: one lookup could not otherwise tell an absent key from a null value. fastutil's
object-keyed and object-valued classes do hold nulls, and a program that moves to an adapter must not lose them. An
adapter that carries a null therefore stores one marker object in its place, and every way out of the collection turns
the marker back into null: results, the arguments of the functions a caller passes, iterators, views, entries and the
serial form. The marker is never visible to the caller. Because the table then holds either a value or the marker, an
adapter with object values extends its base at the value type `Object`, and one method of the module turns a stored form
back into the caller's own type. The published signatures stay exact: the type parameter is `V extends @Nullable
Object`, so a user chooses whether null values are allowed. See [nullness contracts](nullness-contracts.md).

fastutil's open hash maps treat an entry whose value is null as absent in two of the compute methods, `computeIfPresent`
and `merge`, and as present everywhere else. The adapters do the same, so a program sees the same answers from both.

## The default return value

A fastutil map answers a lookup of an absent key with its default return value, and that value can be set by the caller.
It is part of the interface, so an adapter keeps it as a field of the map and reads it once per call. It is never stored
as an entry: whether a key is present is decided by the table, not by comparing its value with the default. The copy
made by `clone()` keeps the default return value, a map read back from a stream has it, and a map built from another map
starts with the initial one.

## Live views, entries and iterators

`keySet()`, `values()` and the entry set are classes of the module that read the table, so they are live views created
on each call. Their iterators walk the entries, a key and the value the key has at that moment, so a value is one the
map held at some moment, and they never throw `ConcurrentModificationException`. The `remove()` of an iterator removes
the key of the entry last returned whatever its value is by then, in one atomic call. An entry is a snapshot of a key
and its value that writes through on `setValue`; the entry of `fastIterator()` is one object that the iterator resets,
as fastutil documents for its fast iterators.

## Atomicity: one operation of the base per method

A fastutil method that has an operation of the base for it calls that operation and nothing else, so it has the
guarantee of the operation: `put`, `putIfAbsent`, `remove`, `replace`, `addTo` and the compute family of a map, `add`,
`remove` and `contains` of a set, `addOrGet` and `get` of the object set. The methods that are naturally many steps
(`putAll`, `clear`, `addAll`, `removeAll`, `retainAll`, `removeIf`, `replaceAll`) are implemented as a sequence of
atomic steps and say that the whole is not atomic. A function that a caller passes to an atomic method runs under the
lock of the bucket, so it must not write the map: the same rule as the functions of the library's own compute methods.

## Methods that are left out

`trim()` and `trim(int)` are not offered, because shrinking a table while other threads use it would change the resize
protocol of the table; a policy that shrinks on clear (see [shrink on clear](shrink-on-clear.md)) is the way to give
memory back. `ensureCapacity(int)` is offered so that a program written against fastutil's classes compiles, and does
nothing, because the table grows by itself. The classes do not implement fastutil's `Hash` interface, so its constants
are not inherited; `Hash` itself holds them.

## The serial forms

An adapter is `Serializable`. fastutil's classes write themselves in forms of their own, and this library's tables have
a different layout, so the two cannot read each other's streams. Each adapter is written through a proxy class of its
own that records the table policy, the default return value for a map, and the entries, so that a collection read back
has the policy it was written with. The proxy writes a stored null as a real null and never writes the marker. The proxy
is not inherited: a subclass that is to be serializable declares its own, otherwise writing it throws
`NotSerializableException`.

## Equality with fastutil's own collections

fastutil defines equality, the hash code and the text of its open hash classes, and a program that compares a collection
of one library with one of another needs the answer to be the same from both sides. An adapter equals any `Map` that
holds the same entries, or any `Set` of the same size that contains every one of its elements, and has fastutil's hash
code (the sum, over the entries of a map, of the hash code of the key XOR that of the value, a null counting as 0) and
fastutil's text.

## The sorted sets extend the skip list base

`FastutilIntConcurrentSkipListSet` and `FastutilLongConcurrentSkipListSet` extend the published base of the skip list
set of their key, for the reason that the hash adapters extend theirs: the adapter is the set, with no second object and
no state of its own. It cannot extend the library's own set and implement fastutil's interface as well, because
`stream()` of the library's set returns an unboxed stream and `stream()` of a `java.util.Collection` returns a stream of
objects, and one class cannot declare both. The protected operations of the base that take two bounds serve the set, its
views and its iterators alike, so no class of the module walks the nodes of the list.

## A view class of its own

`subSet`, `headSet` and `tailSet` cannot return a range view of the library, because that is a sorted set of the
library's interfaces with inclusive bounds, and fastutil asks for its own sorted set with half-open bounds. The module
therefore has a view class that holds the adapter and two bounds and calls the protected operations of the base with
them. A view of a view cuts the bounds and refuses a range as fastutil's tree sets do, not as the library's views do,
which return an empty view, because a program written against fastutil expects the former.

The view keeps the upper bound exclusive, as it was given, and derives the inclusive bound of the base only when the
range is not empty. An inclusive form cannot say two of the ranges that fastutil can: a range between equal bounds, and
a range that ends before the smallest value of the key type, where subtracting one would arrive at the greatest.

fastutil's abstract classes build some methods, such as `toArray`, from `size()` followed by that many steps of an
iterator, which fails when the set shrinks in between. The view and the set replace those methods with one walk of
whatever is there.

## How the iterator keeps its promise

The iterator moves over a cursor of the set, which steps in both directions. A forward step after a forward step follows
one link, so a plain walk never searches; a step backwards costs a search, because the list is linked in one direction.
Between `hasNext()` and `next()` another thread may remove the element that was found. A program written against an
iterator relies on `next()` succeeding after `hasNext()` returned true, so the iterator keeps the element it found and
returns it. It keeps what `hasNext()` and `hasPrevious()` found apart, so that asking one does not withdraw the promise
of the other.

## A view is serializable

A view of fastutil's tree sets is serializable, so a program may write one, and the adapter's view is serializable too.
It writes the set, through the serial form of the set, and the bounds. The library's own views are not serializable,
since no interface asks them to be. A set is written through a proxy that records its elements and nothing else, as a
list has no table policy.

## What the sorted sets leave out

There is no `pollFirst` and no `pollLast`: fastutil's `LongSortedSet` and `LongRBTreeSet` declare neither, nor do their
`int` counterparts, so no program written against them calls one. An atomic removal of an end is offered under the
names that the JDK has, `removeFirst` and `removeLast`. There is no comparator: the base orders the primitive keys
naturally, and a comparator would cost a call at every comparison of a search, on the path of every operation. There are
no static factories and no collectors, because fastutil's tree sets have none. There is no descending view of the
adapters' own, which fastutil's sorted interfaces do not ask for; on Java 21 and newer `reversed()` is the JDK's general
view over `headSet` and `last`, made for one thread.

## The removal of an end is atomic

From Java 21 `java.util.SortedSet` has the default methods `removeFirst` and `removeLast`, which read an end and then
remove it. On a concurrent set two threads could both be given the same element, so the sets and their views override
both with one atomic poll of the base. The module compiles for Java 17, where `SortedSet` has no such method, so the
compiler does not know that these methods override one and would write them only with the return type `Long` or
`Integer`, which a call through `SortedSet` does not reach. The sets and the views therefore also implement a
package-private generic interface that declares the two methods, which makes the compiler write the bridge methods with
the return type `Object`.

## The sorted maps keep their logic in the view

A sorted map adapter extends the skip list base of its key and value types, as the sorted sets extend theirs, and its
only state of its own is the default return value. fastutil's sorted map interface asks for far more methods than its
sorted set interface, and a range view must offer all of them too. A map and its view cannot share them by inheritance,
because the map extends the skip list base and the view extends fastutil's abstract sorted map. A package-private
interface with default methods would be shared by both, but a method that a public class inherits from such an interface
cannot be called by reflection from another package. Writing them twice would leave two copies to keep equal.

The methods are therefore written once, in the view. The methods with primitive arguments that a program calls most,
such as `get`, `put`, `putIfAbsent`, `remove`, `replace` and `addTo`, are direct calls of the base in the map. For every
other method the map makes a view of its whole range and calls the view, which costs one short-lived object per call.
The boxed methods and the compute methods of the view all rest on one operation that changes the value of one key
atomically, so there is one place that decides what a key outside the range means: it is absent, a function sees it as
absent, and a result that would be stored is refused.

## A function may run more than once

A hash table locks the bucket of a key also when the key is absent, so the hash adapters promise that a function runs at
most once. A skip list has nothing to lock for an absent key, and locking a neighbour would hold up every writer nearby
while a function of the caller runs. The sorted maps compute first and link the new node afterwards. If another thread
entered the key in between, `computeIfAbsent` returns that thread's value and discards its own, and `compute` runs its
function again with the value that is there. The JDK's `ConcurrentSkipListMap` makes the same choice.

The two families of sorted maps differ for a key that is present. A primitive value cannot be exchanged in one step
together with the fact that its entry is still there, so the maps with primitive values lock the entry, and a function
that changes a present value runs once. A reference can: the maps with object values read the object, call the function
and exchange the result for that very object with one compare-and-set, as the JDK's map does. No writer ever waits, and
the price is that `computeIfPresent`, `merge` and `replaceAll` call their function again when another thread was first.
The exchange is from the object that was read and not from an equal one, because an equal object may carry another
state.

## A null value is present or absent as the fastutil class has it

The skip list holds no null, as the hash table holds none, so the maps with object values store a null as a marker
object that they turn back on every way out. Whether a key with a null value is present is a question that fastutil
itself answers in two ways: `computeIfPresent` and `merge` of its open hash map pass over such a key, and its tree map,
which inherits the default methods of the interface, calls the function with a null. Each adapter follows the class it
stands for, so a program that exchanges fastutil's class for the adapter keeps its behaviour. One rule for both families
would be easier to describe and would change what one of the two programs does.

## The ends of a sorted map are atomic

From Java 21 `java.util.SortedMap` has default methods for its ends. `pollFirstEntry` and `pollLastEntry` step an
iterator and remove what it returned, so two threads could both be given the same entry, and `lastEntry` reads the key
and the value at different moments. The maps and their views declare all four with one atomic operation each. The
compiler needs no bridge method here, because `Map.Entry` is the return type in both places. `first()` and `last()` of an
empty entry set throw `NoSuchElementException`: `SortedSet` specifies it, fastutil's linked map does it, and the null
that fastutil's tree map returns would reach a caller as an entry.

There are no `floor`, `ceiling`, `lower` and `higher` methods on the adapters, because no interface of fastutil declares
them; the library's own [sorted maps](../using/sorted-collections.md) have them.

## How the adapters are checked

The adapters for `Int2IntMap` and `Int2ObjectMap`, the hash maps and the sorted maps, run fastutil's own generic tests
of those interfaces, copied unmodified at fastutil's tag 8.5.19, with every capability of the test switched on, so that
a failure is a finding about the adapter and not something the binding hides. fastutil has no such test for the other
kinds that can be run against another class, so each of the twenty-two classes has a differential test that makes the
same random sequence of calls on the adapter and on fastutil's own class and compares the results and the state of both;
for the sorted sets and maps the class of fastutil is its red-black tree, and the same calls are made on the range
views. See the [tests module](../../collections/verification/j4work-collections-chm-fastutil-tests/README.md).

How the adapters are written and read as JSON, and why that needs no artifact, is on the [Jackson support
page](jackson-support.md).
