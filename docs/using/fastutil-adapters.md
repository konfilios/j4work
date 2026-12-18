# fastutil adapters

Up: [using the library](README.md).

This page is for a developer whose program is written against fastutil and who wants its concurrent maps and sets to be
the hash tables of this library. The module `j4work-collections-fastutil` offers twelve classes that implement the
interfaces of fastutil (`Int2IntMap`, `Object2ObjectMap`, `IntSet` and their siblings) on top of the maps and sets of
[`j4work-collections`](choosing-a-class.md): the classes are the maps and the sets, not wrappers around them, so a
call of a fastutil method is one operation of the table with no second object in between. The page lists the classes,
says how to depend on them, names what a class offers beyond the interface and then lists where an adapter behaves
differently from the fastutil class it stands for. The reasons behind the shape are on the [design
page](../design/fastutil-adapters.md).

## The twelve classes

Each class is a subclass of the published base of the same shape in `j4work-collections`, so everything those
classes document holds here too. The last column is the class of fastutil that the adapter corresponds to.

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

All twelve are in the one package `org.j4work.collections.chm.fastutil`. Each is `Serializable` and `Cloneable`.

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
page](../design/fastutil-adapters.md#one-package-and-no-module-descriptor) gives the reason.

## What a class offers beyond the interface

Every adapter has the constructors of its base: the one without arguments, one with an initial capacity, one with a
`TablePolicy` and one with both. A `TablePolicy` chooses how the table grows and, when asked, that it goes back to its
first length when it is cleared; [variation points](../design/variation-points.md) lists what it can change. The method
`policy()` returns the policy a collection was built with. An adapter also has the constructors of fastutil's open hash
classes: from a map or a collection of the same shape (each with or without a load factor or a policy), from two
parallel arrays for the maps, and from an array, an iterator or a collection for the sets. A load factor is the growth
load factor of a table policy.

`ensureCapacity(int)` is offered on every class, as on fastutil's open hash classes, and does nothing: the table grows
by itself. `clone()` returns a new collection of the same class with the same policy and entries.

The six maps with primitive values (`Int2IntMap`, `Int2LongMap`, `Int2DoubleMap` and their long-keyed counterparts) have
`addTo(key, increment)`, which is one atomic operation; the sum of the increments of any number of threads is exact.

The three sets have the static factories `of(...)` of fastutil's classes, with none, one, two, three or many elements,
and the collectors `toSet(...)` and `toSetWithExpectedSize(...)` (for the two primitive sets they take an `IntStream` or
a `LongStream`; for the object set `toSet()` is a `Collector`). As in fastutil, a factory with several elements rejects
a repeated element with `IllegalArgumentException`.

`FastutilObjectConcurrentHashSet` also has `addOrGet(element)` and `get(element)`, the two methods of fastutil's
`ObjectOpenHashSet` that return the instance the set stores, which may be an equal object other than the argument. Each
is one atomic operation; `get(null)` returns null whether the set holds a null element or not, as it does in fastutil.

## Where an adapter differs from fastutil's class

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

## Which class to use

Where a collection is used by several threads, the adapter is the better choice. At four threads the int-int adapter
takes 0.08 to 0.37 of the time of fastutil's own map behind its synchronized wrapper. Where one thread uses the
collection, fastutil's own open hash map behind its wrapper is faster on most writes, and for a map that one thread uses
fastutil's own class is the better choice. A call through the interface `Int2IntMap` costs up to 1.08 of a call on the
class on a lookup of a missing key. The [results
page](../measurements/experiments/results-2026-12-08-fastutil-adapters.md) has the runs, the cells and the method.

## fastutil's own tests

The adapters for `Int2IntMap` and `Int2ObjectMap` pass fastutil's own generic tests of those two interfaces
(`Int2IntMapGenericTest` and `Int2ObjectMapGenericTest`), copied unmodified from fastutil's tag 8.5.19 and run against
the adapters with every capability of the test switched on; the module
[`j4work-collections-chm-fastutil-tests`](../../collections/verification/j4work-collections-chm-fastutil-tests/README.md) holds
them. fastutil has no such test for the other kinds, so those are covered by differential tests of this library, which
run the same operations on the adapter and on fastutil's own class.
