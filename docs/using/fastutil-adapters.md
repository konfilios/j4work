# fastutil adapters

Up: [using the library](README.md).

This page is for a developer whose program is written against fastutil and who wants its concurrent maps and sets to be
the collections of this library. The module `j4work-collections-fastutil` offers twenty-two classes that implement the
interfaces of fastutil (`Int2IntMap`, `Object2ObjectMap`, `IntSet`, `LongSortedSet` and their siblings) on top of the
maps and sets of [`j4work-collections`](choosing-a-class.md): the classes are the maps and the sets, not wrappers around
them, so no second object stands between a call of a fastutil method and the collection. Twelve classes are hash maps
and hash sets, two are sorted sets and eight are sorted maps, on the library's [skip lists](sorted-collections.md). The
page lists the classes, says how to depend on them, names what a hash class offers beyond the interface, lists where a
hash adapter behaves differently from the fastutil class it stands for and then describes the sorted sets and maps. The
reasons behind the shape are on the [design page](../design/fastutil-adapters.md).

## The twenty-two classes

Each class is a subclass of the published base of the same shape in `j4work-collections`, so everything those
classes document holds here too. The last column is the class of fastutil that the adapter corresponds to. The twelve
hash maps and hash sets are these:

| Class | Implements | fastutil's class of the same shape |
|-------|------------|------------------------------------|
| `FastutilObject2ObjectConcurrentHashMap<K, V>` | `Object2ObjectMap` | `Object2ObjectOpenHashMap` |
| `FastutilObjectConcurrentHashSet<K>` | `ObjectSet` | `ObjectOpenHashSet` |
| `FastutilInt2ObjectConcurrentHashMap<V>` | `Int2ObjectMap` | `Int2ObjectOpenHashMap` |
| `FastutilInt2IntConcurrentHashMap` | `Int2IntMap` | `Int2IntOpenHashMap` |
| `FastutilInt2LongConcurrentHashMap` | `Int2LongMap` | `Int2LongOpenHashMap` |
| `FastutilInt2DoubleConcurrentHashMap` | `Int2DoubleMap` | `Int2DoubleOpenHashMap` |
| `FastutilLong2ObjectConcurrentHashMap<V>` | `Long2ObjectMap` | `Long2ObjectOpenHashMap` |
| `FastutilLong2IntConcurrentHashMap` | `Long2IntMap` | `Long2IntOpenHashMap` |
| `FastutilLong2LongConcurrentHashMap` | `Long2LongMap` | `Long2LongOpenHashMap` |
| `FastutilLong2DoubleConcurrentHashMap` | `Long2DoubleMap` | `Long2DoubleOpenHashMap` |
| `FastutilIntConcurrentHashSet` | `IntSet` | `IntOpenHashSet` |
| `FastutilLongConcurrentHashSet` | `LongSet` | `LongOpenHashSet` |

They are in the package `org.j4work.collections.chm.fastutil`. The two sorted sets are these:

| Class | Implements | fastutil's class of the same shape |
|-------|------------|------------------------------------|
| `FastutilIntConcurrentSkipListSet` | `IntSortedSet` | `IntRBTreeSet` |
| `FastutilLongConcurrentSkipListSet` | `LongSortedSet` | `LongRBTreeSet` |

The eight sorted maps are these:

| Class | Implements | fastutil's class of the same shape |
|-------|------------|------------------------------------|
| `FastutilInt2ObjectConcurrentSkipListMap<V>` | `Int2ObjectSortedMap` | `Int2ObjectRBTreeMap` |
| `FastutilInt2IntConcurrentSkipListMap` | `Int2IntSortedMap` | `Int2IntRBTreeMap` |
| `FastutilInt2LongConcurrentSkipListMap` | `Int2LongSortedMap` | `Int2LongRBTreeMap` |
| `FastutilInt2DoubleConcurrentSkipListMap` | `Int2DoubleSortedMap` | `Int2DoubleRBTreeMap` |
| `FastutilLong2ObjectConcurrentSkipListMap<V>` | `Long2ObjectSortedMap` | `Long2ObjectRBTreeMap` |
| `FastutilLong2IntConcurrentSkipListMap` | `Long2IntSortedMap` | `Long2IntRBTreeMap` |
| `FastutilLong2LongConcurrentSkipListMap` | `Long2LongSortedMap` | `Long2LongRBTreeMap` |
| `FastutilLong2DoubleConcurrentSkipListMap` | `Long2DoubleSortedMap` | `Long2DoubleRBTreeMap` |

The sorted sets and maps are in the package `org.j4work.collections.skiplist.fastutil`. All twenty-two classes are
`Serializable` and `Cloneable`.

## Depending on the module

The group id is `org.j4work.collections` and the artifact is `j4work-collections-fastutil`, beside `j4work-collections`,
which it requires. The module compiles against `it.unimi.dsi:fastutil-core` (version 8.5.19), which is its dependency,
so a program that has nothing of fastutil yet writes

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections-fastutil</artifactId>
  <version>${j4work.version}</version>
</dependency>
```

and receives `fastutil-core` with it. A program that already has the full jar `it.unimi.dsi:fastutil` excludes
`fastutil-core` from the dependency, so that the two jars, which hold the same packages, are not both on the class path:

```xml
<dependency>
  <groupId>it.unimi.dsi</groupId>
  <artifactId>fastutil</artifactId>
  <version>${fastutil.version}</version>
</dependency>
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections-fastutil</artifactId>
  <version>${j4work.version}</version>
  <exclusions>
    <exclusion>
      <groupId>it.unimi.dsi</groupId>
      <artifactId>fastutil-core</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

The module has no module descriptor, only the module name `org.j4work.collections.fastutil`, so on the module path
it reads whichever of the two fastutil jars is there; the [design
page](../design/fastutil-adapters.md#two-packages-and-no-module-descriptor) gives the reason.

## What a hash class offers beyond the interface

This section and the next one are about the twelve hash classes. Every hash adapter has the constructors of its base:
the one without arguments, one with an initial capacity, one with a `TablePolicy` and one with both. A `TablePolicy`
chooses how the table grows and, when asked, that it goes back to its first length when it is cleared; [variation
points](../design/variation-points.md) lists what it can change. The method `policy()` returns the policy a collection
was built with. An adapter also has the constructors of fastutil's open hash classes: from a map or a collection of the
same shape (each with or without a load factor or a policy), from two parallel arrays for the maps, and from an array,
an iterator or a collection for the sets. A load factor is the growth load factor of a table policy.

`ensureCapacity(int)` is offered on every hash class, as on fastutil's open hash classes, and does nothing: the table grows
by itself. `clone()` returns a new collection of the same class with the same policy and entries.

The six maps with primitive values (`Int2IntMap`, `Int2LongMap`, `Int2DoubleMap` and their long-keyed counterparts) have
`addTo(key, increment)`, which is one atomic operation; the sum of the increments of any number of threads is exact.

The three hash sets have the static factories `of(...)` of fastutil's classes, with none, one, two, three or many elements,
and the collectors `toSet(...)` and `toSetWithExpectedSize(...)` (for the two primitive sets they take an `IntStream` or
a `LongStream`; for the object set `toSet()` is a `Collector`). As in fastutil, a factory with several elements rejects
a repeated element with `IllegalArgumentException`.

`FastutilObjectConcurrentHashSet` also has `addOrGet(element)` and `get(element)`, the two methods of fastutil's
`ObjectOpenHashSet` that return the instance the set stores, which may be an equal object other than the argument. Each
is one atomic operation; `get(null)` returns null whether the set holds a null element or not, as it does in fastutil.

## Where a hash adapter differs from fastutil's class

**Nulls.** The maps with object values (the two with primitive keys and the generic one) hold null values, and the
generic map and the generic set hold a null key or element, as fastutil's classes do; the table of this library holds no
null, so a null is stored as a marker object that never reaches a function, a result, an iterator, a view or a serial
form. Where fastutil's open hash map treats an entry with a null value as absent (`computeIfPresent` and `merge`), so
does the adapter. The maps and the sets of primitives have no null to hold.

**The default return value.** As in fastutil, a lookup of a key that is not in a map returns the default return value,
which is zero (null for object values) at creation and is set by `defaultReturnValue(value)`. The adapter keeps it in a
field of the map: a copy made by `clone()` keeps it, a map read back from a stream has it, and a map built by a
constructor that takes another map has the initial one. "Present" always means that the key is in the table, never that
its value differs from the default return value.

**Atomic methods and the functions they take.** A method that fastutil builds from a lookup followed by a write is one
operation of the table: a read is one lock-free lookup, a write holds the lock of one bucket, `putIfAbsent` has exactly
one winner per key, and the sum of the `addTo` calls of any number of threads is exact. The functions passed to
`computeIfAbsent`, `computeIfPresent`, `compute` and `merge` run at most once, under the lock of the bucket, so they
must be short and must not write the map they were given. The methods that change many entries (`putAll`, `clear`,
`replaceAll`, `addAll`, `removeAll`, `retainAll`, `removeIf`) are a sequence of atomic steps and are not atomic as a
whole. The methods that traverse the collection (`containsValue`, `equals`, `hashCode`, `toString`, `forEach`,
`toArray`, the streams and the iterators) are weakly consistent: they reflect the collection at some moment during the
call, may or may not show a concurrent write and never throw `ConcurrentModificationException`. `size()` is an estimate
while other threads write.

**Views and iterators.** `keySet()`, `values()` and the entry set (`int2IntEntrySet()` and its siblings) are live views
of the map, created on each call. Their iterators are weakly consistent, and `remove()` of an iterator removes the key
of the entry last returned, whatever its value is by then, in one atomic call. An entry that an iterator returns stays
valid after the iterator has moved on; the entry of `fastIterator()` is one object that the iterator resets for each
element, as fastutil documents. `setValue` of an entry writes through to the map. The spliterators do not claim to know
the size, because it changes while other threads write.

**What is not offered, and what differs in kind.** `trim()` and `trim(int)` are not offered, because the table has no
concurrent shrink; a table that is to give its memory back when it is emptied is built with a policy that shrinks on
clear (see [shrink on clear](../design/shrink-on-clear.md)). The classes do not implement fastutil's `Hash`, so its
constants are not inherited; use `Hash` itself. The load factor of the constructors that take one has the range of
`TablePolicy.withGrowthLoadFactor` and not the range of fastutil. The order of the entries and of an iteration is that
of this library's table, not fastutil's. `clone()` is made by one weakly consistent traversal and so is not an atomic
snapshot.

**Serialization.** The adapters are `Serializable` through a serial form of their own that records the table policy, the
default return value (for a map) and the entries; a collection that is read back has the policy it was written with. The
serial form is not the one of fastutil's open hash classes, and a stream of one cannot be read as the other. A subclass
of an adapter does not inherit the serial form, and declares its own if it is to be serializable.

**Equality and text.** An adapter has the equality, the hash code and the text of fastutil's open hash classes: a map
equals any `Map` that holds the same entries and a set any `Set` of the same size that contains every one of its
elements, and the text is `{key=>value, key=>value}` for a map and `{element, element}` for a set.

## The sorted sets

`FastutilIntConcurrentSkipListSet` and `FastutilLongConcurrentSkipListSet` are concurrent skip lists, so they keep
their elements in ascending order while several threads read and write them. They have the constructors of fastutil's
tree sets that take no comparator: the one without arguments, and those from a collection, a fastutil collection, an
iterator, a fastutil iterator, an array and a part of an array. Like the tree sets, they have no static factories and no
collectors. A table policy and a capacity do not apply to a list. The following differs from `IntRBTreeSet` and
`LongRBTreeSet`.

**Order.** The order is the natural order of the elements, and there is no other: no constructor takes a comparator and
`comparator()` returns null. A set built from a source that is sorted by a comparator is in natural order.

**What several threads see.** `add`, `contains`, `remove` and `rem` are each one atomic operation: when any number of
threads add the same element exactly one `add` returns true, and likewise for `remove`. `addAll`, `containsAll`,
`removeAll`, `retainAll`, `removeIf` and `clear` are a sequence of such steps and are not atomic as a whole. Traversals,
`equals`, `hashCode`, `toString`, `clone()` and the streams are weakly consistent and never throw
`ConcurrentModificationException`. `size()` is an estimate while other threads write.

**Iterators.** `iterator()` and `iterator(fromElement)` walk in both directions. A plain walk forwards follows one link
for each element, and each step backwards costs a search of logarithmic time. The element that `hasNext()` or
`hasPrevious()` promised is returned by the following call, also when another thread has removed it meanwhile.
`remove()` removes the element returned last and does nothing if another thread removed it first. The spliterator
reports the elements as ordered, sorted and distinct and does not claim to know the size.

**Range views.** `subSet`, `headSet` and `tailSet` return live views with fastutil's half-open bounds: the first bound
belongs to the view and the second does not. A view holds no elements and keeps no count, so its `size()` walks the
elements in its range, while `isEmpty()`, `firstLong()` and `lastLong()` (`firstInt()` and `lastInt()` for `int`) are
one search each. `add` of an element outside the range throws `IllegalArgumentException`, and `contains` and `remove`
answer false. A view of a view behaves as in fastutil's tree sets: bounds that reach past the view are cut to it, and a
range that lies wholly beyond it, or is inverted after the cut, throws `IllegalArgumentException`.

**Removing an end.** `removeFirst()` and `removeLast()`, on a set and on each of its views, remove and return the
least or the greatest element in one atomic operation, so that an element is given to one caller only, also when
several threads remove the same end. They return the element as an object, `Long` or `Integer`, and throw
`NoSuchElementException` when there is no element. From Java 21 they are the methods of those names of `SortedSet`.

**What is not offered.** The sets have no `pollFirst` and no `pollLast`, and they declare no descending view of their
own. On Java 21 and newer `reversed()` is the JDK's general view over `headSet` and `last`, made for one thread. The
atomic removal of an end is `removeFirst` and `removeLast`. The library's own [sorted sets](sorted-collections.md) have
the polls and descending range operations.

**Serialization.** A set is written through a serial form of its own that records its elements, in a form that is not
that of fastutil's tree sets. A subclass does not inherit it, and declares its own if it is to be serializable. A view
is serializable, as fastutil's is: the stream holds the whole set and the bounds. A view of a set that has no serial
form cannot be written.

**Equality and text.** As in fastutil, a set or a view equals any `Set` of the same size that contains every one of its
elements, its hash code is the sum of the hash codes of the elements, and its text is `{element, element}`. `clone()` of
a set returns a new set of the adapter class, made by one weakly consistent traversal and so not an atomic snapshot.

## The sorted maps

The eight sorted maps are concurrent skip lists as well and keep their entries in ascending order of the keys. They have
the constructors of fastutil's tree maps that take no comparator: the one without arguments, and those from a map, a
fastutil map and two parallel arrays. What is said above of the sorted sets about the order, the iterators, the
half-open range views and views of views holds for the maps, for their key sets and for their entry sets. The following
is particular to the maps, compared with `Int2IntRBTreeMap` and its siblings.

**What several threads see.** Each method that reads or writes one key is one atomic operation, also those that fastutil
builds from a lookup followed by a write: `putIfAbsent` has one winner per key, and the increments of any number of
threads that call `addTo`, `merge` or `compute` are all counted. The boxed methods of `java.util.Map` are held to the
same. `putAll`, `replaceAll` and `clear` are a sequence of such steps and are not atomic as a whole.

**The functions a caller passes.** The hash adapters run a function at most once. A skip list has no bucket to lock for
a key that is absent, so a sorted map computes the value of an absent key first and enters it afterwards. The function
of `computeIfAbsent` therefore runs outside any lock, several threads may run theirs for the same key at the same time,
and one result is entered and returned to all of them. The function of `compute` may run again with the value that
another thread entered in between. In the six maps with primitive values the functions of `computeIfPresent`, `merge`
and `replaceAll` run at most once for a key, under the lock of its entry. The two maps with object values take no lock
at all: they exchange the value they have read for the result, so these functions too run again when another thread
wrote the key in between. A function should have no side effects, should be short and must not write the map.

**The default return value** belongs to the map and is written with it. A range view starts with the default return
value that its map has at that moment, also a view of a view, and from then on has its own. Bounds that do not narrow a
view return the view itself, with the default return value that it has. Both are as in fastutil.

**A key outside a view** is absent there: `get` gives the default return value, `remove` removes nothing, and a function
is called as for an absent key. Only a store is refused, with `IllegalArgumentException`.

**The ends.** `firstEntry()`, `lastEntry()`, `pollFirstEntry()` and `pollLastEntry()`, on a map and on each of its
views, return an entry that is detached from the map, or null when there is none. A poll removes the entry in one atomic
operation, so that an entry is given to one caller only. `removeFirst()` and `removeLast()` of the key set and of the
entry set are the same polls. From Java 21 they are the methods of those names of `SortedMap` and `SortedSet`. `first()`
and `last()` of an empty entry set throw `NoSuchElementException`, as `SortedSet` asks, where fastutil's tree map
returns null.

**Entries.** An entry that an iterator or `first()` and `last()` of the entry set return holds the key and the value of
that moment. Its `setValue` puts the value into the map, also when the key was removed meanwhile. The iterators of
`fastIterator()`, which the views have as well, return one entry object again and again.

**Values of type `double`** are compared by their bits everywhere, so a not-a-number is found and 0.0 and -0.0 are two
values. fastutil's `containsValue` distinguishes them as well, but `rem` of its `values()` compares with `==`, which
never finds a not-a-number and takes the two zeros for one. The hash adapters compare as the sorted maps do.

**Null values.** The two maps with object values hold null values, as fastutil's do, and no marker of the library ever
reaches a caller. The methods with a primitive key count a key with a null value as present, as those of fastutil's tree
maps do: `putIfAbsent` leaves the null in place, and `computeIfPresent` and `merge` call their function with a null old
value. The hash adapters leave such a key out in these two methods, because fastutil's open hash maps do. The methods of
`java.util.Map` with a boxed key follow that interface in both families: there a null value counts as absent.

## Which class to use

The figures of this paragraph are of the hash adapters. Where a collection is used by several threads, the adapter is
the better choice. At four threads the int-int adapter takes 0.08 to 0.37 of the time of fastutil's own map behind its
synchronized wrapper. Where one thread uses the collection, fastutil's own open hash map behind its wrapper is faster on
most writes, and for a map that one thread uses fastutil's own class is the better choice. A call through the interface
`Int2IntMap` costs up to 1.08 of a call on the class on a lookup of a missing key. The [results
page](../measurements/experiments/results-2026-12-08-fastutil-adapters.md) has the runs, the cells and the method.

For the sorted adapters, measured on the long-to-long map and the long set, the choice goes the same way. Where several
threads use the collection, the adapter is the better choice: at four threads its lookups and remove-then-put take 0.11
to 0.24 of the time of fastutil's own tree behind its synchronized wrapper. Where one thread uses the collection,
fastutil's own tree classes are the better choice: on those operations the adapter takes 1.31 to 1.79 times as long, and
on a walk of a range of the map 1.17 times, while a walk of a range of the set is faster on the adapter (0.66). Walking
a range of the map through the adapter costs about 3 ns per entry more than the library's own cursor at one thread and
about 2 ns at four. The [results
page](../measurements/experiments/results-2027-01-01-fastutil-sorted-adapters.md) has the runs, the cells and the
method.

## fastutil's own tests

The adapters for `Int2IntMap` and `Int2ObjectMap` pass fastutil's own generic tests of those two interfaces
(`Int2IntMapGenericTest` and `Int2ObjectMapGenericTest`), copied unmodified from fastutil's tag 8.5.19 and run against
the adapters with every capability of the test switched on; the module
[`j4work-collections-chm-fastutil-tests`](../../collections/verification/j4work-collections-chm-fastutil-tests/README.md) holds
them. fastutil has no such test for the other kinds that can be run against another class, so those are covered by
differential tests of this library, which run the same operations on the adapter and on fastutil's own class.
