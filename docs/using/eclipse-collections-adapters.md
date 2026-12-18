# Eclipse Collections adapters

Up: [using the library](README.md).

This page is for a developer whose program is written against Eclipse Collections and who wants its concurrent maps and
sets to be the hash tables of this library. The module `j4work-collections-eclipse` offers twelve classes that
implement the mutable interfaces of Eclipse Collections on top of the maps and sets of
[`j4work-collections`](choosing-a-class.md): the classes are the maps and the sets, not wrappers around them, so a
call of an Eclipse method is one operation of the table with no second object in between. The page lists the classes,
says how to depend on them, names what a class offers beyond the interface and then lists, in the order in which a
program meets them, where an adapter behaves differently from the Eclipse class it stands for. The reasons behind the
shape are on the [design page](../design/eclipse-collections-adapters.md).

## The twelve classes

Each class is a subclass of the published base of the same shape in `j4work-collections`, so everything those
classes document holds here too. The last column is the class of Eclipse Collections that the adapter corresponds to.

| Class | Implements | Eclipse's class of the same shape |
|-------|------------|-----------------------------------|
| `EclipseObjectObjectConcurrentHashMap<K, V>` | `ConcurrentMutableMap` | `ConcurrentHashMap` |
| `EclipseObjectConcurrentHashSet<T>` | `MutableSet` and `Pool` | `UnifiedSet` |
| `EclipseIntObjectConcurrentHashMap<V>` | `MutableIntObjectMap` | `IntObjectHashMap` |
| `EclipseIntIntConcurrentHashMap` | `MutableIntIntMap` | `IntIntHashMap` |
| `EclipseIntLongConcurrentHashMap` | `MutableIntLongMap` | `IntLongHashMap` |
| `EclipseIntDoubleConcurrentHashMap` | `MutableIntDoubleMap` | `IntDoubleHashMap` |
| `EclipseLongObjectConcurrentHashMap<V>` | `MutableLongObjectMap` | `LongObjectHashMap` |
| `EclipseLongIntConcurrentHashMap` | `MutableLongIntMap` | `LongIntHashMap` |
| `EclipseLongLongConcurrentHashMap` | `MutableLongLongMap` | `LongLongHashMap` |
| `EclipseLongDoubleConcurrentHashMap` | `MutableLongDoubleMap` | `LongDoubleHashMap` |
| `EclipseIntConcurrentHashSet` | `MutableIntSet` | `IntHashSet` |
| `EclipseLongConcurrentHashSet` | `MutableLongSet` | `LongHashSet` |

The classes are in four packages that the module exports: `org.j4work.collections.chm.eclipse.generic.map`,
`...generic.set`, `...primitive.map` and `...primitive.set`. The [published API page](published-api-and-stability.md)
says what the promise of stability covers for them.

## Depending on the module

The group id is `org.j4work.collections` and the artifact is `j4work-collections-eclipse`, beside `j4work-collections`,
which it requires. A program on the module path writes

    requires org.j4work.collections.eclipse;

The module requires the API of Eclipse Collections transitively, because every adapter implements an interface of it, so
a program that reads the adapters can name those interfaces without a line of its own. It requires the implementation of
Eclipse Collections without `transitive`: the module uses the wrappers and lazy adapters of the implementation inside,
and no type of the implementation appears in a public or protected signature of the module.

The module is built and tested against Eclipse Collections 13.0.0.

## What a class offers beyond the interface

Every adapter has the constructors of its base: the one without arguments, one with an initial capacity, one with a
`TablePolicy` and one with both. A `TablePolicy` chooses how the table grows and, when asked, that it goes back to its
first length when it is cleared; [variation points](../design/variation-points.md) lists what it can change. The method
`policy()` returns the policy a collection was built with, and the collections that an adapter returns as its own class
carry it on. An adapter also has the constructors that copy a collection of Eclipse (with or without a policy) and the
static factories under the names that Eclipse's class uses: `newMap` for the generic map and for the two object-valued
maps, `newSet` and `newSetWith` for the sets, and `newWithKeysValues` for the maps of primitives. The maps with a
primitive key also have `withKeysValues` for two, three and four pairs, as Eclipse's maps do, and the sets of primitives
have Eclipse's constructor from `int...` or `long...`; as with Eclipse's class, a single `int` argument is read as the
initial capacity, so a set of one element is made with `newSetWith`. The generic set takes the load factor of its `(int,
float)` constructor as the growth load factor of a table policy and rejects a factor outside the range of
`TablePolicy.withGrowthLoadFactor`, which is not the range of `UnifiedSet`. The generic map has four public methods that
are those of Eclipse's `ConcurrentHashMap` and not of its interface: `putIfAbsentGetIfPresent`,
`parallelForEachKeyValue`, `parallelForEachValue` and `putAllInParallel`.

Where a method of Eclipse returns a new collection of its own kind, such as `select` or `collect` on the generic map or
on the generic set, the adapter returns a new adapter of the same class with the same table policy, which can be shared
between threads. The maps and sets of primitives return what Eclipse returns, which is not thread safe (see below).

## Where an adapter differs from Eclipse's class

**Nulls.** The generic map rejects a null key and a null value with a `NullPointerException`, where Eclipse's own
`ConcurrentHashMap` stores a null value; a function given to `getIfAbsentPut`, `getIfAbsentPutWithKey`,
`getIfAbsentPutWith`, `updateValue` or `updateValueWith` that returns null fails the same way and leaves the map as it
was. The generic set holds a null element, as `UnifiedSet` does, and `get(null)` of its pool form returns null whether
the set holds a null or not. The two maps with object values hold null values, as Eclipse's maps do: `get` returns null
both for an absent key and for a key whose value is null, `containsKey` tells them apart, and a function of
`getIfAbsentPut` does not run for a key whose value is null. The maps and sets of primitives have no null to hold. A
null that the generic set or an object-valued map carries is stored as a marker object, which never reaches a function,
a result, an iterator or a stream.

**Views and copies.** The `keySet()` and `values()` of the primitive maps, and `keySet()`, `values()` and `entrySet()`
of the generic map, are live views of the map. `asLazy`, `keysView`, `valuesView` and `keyValuesView` are lazy views of
the live map: each traversal walks the map again and shows the writes that happened since the view was taken. What
Eclipse itself returns as an eager collection (`select` and `reject` on the primitive maps, `flipUniqueValues`, bags,
lists, sets, partitions, multimaps, the `to...` methods and `toImmutable`) is a copy: it is filled by one weakly
consistent traversal and is private to the caller, later writes to the original do not show in it, and under concurrent
writes it is a mix of states, not a snapshot. Do not expect a copy to contain exactly the pairs the map held at one
moment. A copy of a primitive collection is a collection that Eclipse builds, not an adapter, and it is not thread safe.

**Atomic methods and the functions they take.** A method that is one operation of the table is atomic for its key: a
read is one lock-free lookup, a write holds the lock of one bucket, and when several threads add or remove the same
element exactly one of them is told it succeeded. The sum of the `addToValue` calls of any number of threads is exact. A
function given to `getIfAbsentPut`, `getIfAbsentPutWithKey`, `getIfAbsentPutWith` or `updateValue` runs at most once,
under the lock of the bucket, so it must be short and must not write the map it was given to. The function of
`updateValues` of the primitive-valued maps runs outside the lock and may run more than once for a key that another
thread writes at the same time. The methods that change many entries, such as `putAll`, `withoutAllKeys` and `removeIf`,
are a sequence of atomic steps and are not atomic as a whole. The methods that traverse the collection are weakly
consistent: they reflect it at some moment during the call, may or may not show a concurrent write and never fail
because the collection changed. `size()` is an estimate while other threads write, and `clear()` is not atomic.

**`asSynchronized` and `asUnmodifiable`.** `asSynchronized()` returns Eclipse's synchronized wrapper around the
collection. The wrapper excludes only the callers of the wrapper, not the threads that use the collection directly, and
every operation of an adapter is safe for any number of threads without it, so the wrapper adds nothing to a program
that uses the adapter alone. `asUnmodifiable()` returns a live read-only view: reads show the collection as it is and
every write, also through the iterators of the view, throws `UnsupportedOperationException`.

**Serialization.** The adapters are `Serializable` and not `Externalizable`: each is written through a serial form of
its own that records the table policy and the entries, and a collection that is read back has the policy it was written
with. For the sets, a stream written by Eclipse's class cannot be read as an adapter, and the other way round. A
subclass of an adapter does not inherit the serial form, and declares its own if it is to be serializable.

**Equality.** An adapter has the equality and the hash code of the Eclipse collection of the same shape, so it equals an
Eclipse map or set that holds the same entries or elements. The maps with primitive keys equal any Eclipse map of the
same interface and are not equal to the class of `j4work-collections` of the same name without `Eclipse`, which is
not an Eclipse interface; that class is not equal to them either, so the equality stays symmetric. The generic map
equals any `java.util.Map` with the same entries and the generic set any `java.util.Set` with the same elements.

**The parallel methods of the generic map.** `parallelForEachKeyValue` and `parallelForEachValue` cut the table into as
many parts as there are procedures and run each part on the executor. They differ from Eclipse's methods in four ways: a
list with one procedure runs on the calling thread and its failure is thrown as it is, an empty list throws
`IllegalArgumentException` where Eclipse throws `IndexOutOfBoundsException`, the parts are ranges of this library's
table, and the call waits for every part after one has failed, where Eclipse stops at the first failure it meets.
`putAllInParallel` works in parallel for any map of the adapter's class and any size when `chunks` is more than one,
where Eclipse does so only for its own map with more than 50000 mappings; it lets the table grow as it fills where
Eclipse sizes it first. The message of a failure names the method that was called. The parallel
iterable of the generic set, `asParallel(ExecutorService, int)`, cuts the table into weakly consistent batches: an
element is in at most one batch, and an element that is present for the whole call is in exactly one.

**What is not offered.** `compact()` and `trimToSize()` of Eclipse's primitive maps and sets, and `trimToSize()` of
`UnifiedSet`, are not offered: shrinking a table while other threads use it would change the resize protocol of the
table. A table that is to give its memory back when it is emptied is built with a policy that shrinks on clear (see
[shrink on clear](../design/shrink-on-clear.md)). `BatchIterable`, which `UnifiedSet` implements, is not offered either:
it is a type of Eclipse's implementation, and no type of the implementation appears in a signature of this module. The
order of the elements of the generic set and of an iteration is that of this library's table, so `getFirst`, `getLast`
and an iteration order differ from `UnifiedSet`'s.

