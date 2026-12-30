# The interfaces of the primitive collections

Up: [using the library](README.md).

The eight primitive maps and the two primitive sets implement interfaces of their own, published in the module
`j4work-collections-api`. This page says what the interfaces are, which one a variable should be declared as, and
what the other classes of the library do with them.

## Two levels, as in the JDK

Each kind of collection has two interfaces, the shape of `java.util.Map` and `java.util.concurrent.ConcurrentMap`. The
base interface, for example `IntObjectMap<V>`, declares every operation of the kind and promises nothing about use by
several threads. The concurrent interface, `ConcurrentIntObjectMap<V>`, extends the base interface and declares no
method of its own: it states what an implementation guarantees when several threads use it. Every operation on one key
takes effect atomically, a traversal never fails for a change made by another thread and may or may not show it, and
the operations over many entries (`putAll`, `clear`, `equals`, `hashCode`, `toString`, `size`) are not atomic as a
whole. The Javadoc of the concurrent interface holds the complete statement.

Two maps are equal when both implement the same base interface and hold the same keys mapped to equal values, whatever
their classes, and the hash code is the one `java.util.Map` defines, so two implementations with the same content are
equal and hash alike. The same holds for the sets. A primitive map is never equal to a `java.util.Map`, because that
would need the boxing the interfaces exist to avoid.

## Which one to declare

Declare the concurrent interface where the collection is shared by several threads, which is why the collection is
concurrent in the first place, and the base interface where a method only reads or writes a collection that another
method hands it, as one declares `Map` for a parameter and `ConcurrentMap` for a field that threads share:

```java
ConcurrentIntObjectMap<String> names = new IntObjectConcurrentHashMap<>();
ConcurrentLongSet ids = new LongConcurrentHashSet();
```

The classes keep the members that the interfaces leave out: the constructors (including the copy constructor, which
takes any implementation of the base interface), `policy()`, and `mappingCount()` or `elementCount()`, the number of
entries as a `long`. A program that needs one of them declares the class.

The collection arguments of the classes are interfaces too: `putAll` of a map and the four bulk operations of a set
(`addAll`, `removeAll`, `retainAll`, `containsAll`) take any implementation of the base interface of the kind, and so
does the copy constructor.

## Filling and exporting in bulk

A map is filled from two parallel arrays or from a `java.util.Map` of boxes, and a set from an array or from a
`Collection` of boxes, through the constructors of the classes and through `putAll` and `addAll` of the interfaces. A
set class also has `of`, which takes its elements as varargs:

```java
IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap(new int[] {1, 2}, new double[] {9.5, 7.25});
prices.putAll(new int[] {3}, new double[] {4.0});
ConcurrentIntSet ids = IntConcurrentHashSet.of(4, 8, 15);
ids.addAll(List.of(16, 23, 42));
int[] keys = prices.keysToArray();
double[] values = prices.valuesToArray();
```

The table is sized once, for the length of the array or the `size()` of the source, as the copy constructor sizes it.
Each mapping or element is then entered by itself, as by `put` or `add`, so a concurrent reader sees the entries arrive
one by one and the call as a whole is not atomic; a key that occurs twice in the arrays ends with the later value.

A null source is refused with a `NullPointerException` that names the parameter. Arrays of different lengths are refused
with an `IllegalArgumentException` that gives both lengths. A null key, element or value inside a boxed source, and a
null in the value array of an object-valued map, are refused with a `NullPointerException` that says which; the
entries before the offending one are already entered.

`keysToArray` and `valuesToArray` each make one weakly consistent traversal and return an array of exactly the entries
that traversal met; `size()` is only the first estimate of its length. They are two traversals, so the two arrays are
index-aligned only while the map is not modified in between. To read keys together with their values, use `forEach`.
For an object-valued map the values come from `valuesToArray(into)`, which follows `Collection.toArray(T[])`: an array
that is long enough is filled, with a null after the last value if it is longer, and a shorter one is replaced by a new
array of the same runtime type.

## Streams

A map gives its keys as `keyStream()` and its values as `valueStream()`, and a set its elements as `stream()`. Each is
declared on the base interface of the kind, returns an unboxed stream (an object-valued map returns the `Stream<V>` of
the JDK) and is weakly consistent like the iterators. A map also has `stream(mapper)`, which streams what a function
of a key and its value returns, so that both are read together without an entry object. The stream types, the
collectors and the use in parallel are described in [streams of the primitive collections](primitive-streams.md).

## The twenty interfaces

The keys are `int` and `long`, the values are objects (the type parameter `V`), `int`, `long` and `double`; the sets
have no value. All interfaces are in the module `j4work-collections-api`, the maps in the package
`org.j4work.collections.primitive.map` and the sets in `org.j4work.collections.primitive.set`.

| Kind | Base interface | Concurrent interface | Class |
|------|----------------|----------------------|-------|
| `int` to object | `IntObjectMap<V>` | `ConcurrentIntObjectMap<V>` | `IntObjectConcurrentHashMap<V>` |
| `int` to `int` | `IntIntMap` | `ConcurrentIntIntMap` | `IntIntConcurrentHashMap` |
| `int` to `long` | `IntLongMap` | `ConcurrentIntLongMap` | `IntLongConcurrentHashMap` |
| `int` to `double` | `IntDoubleMap` | `ConcurrentIntDoubleMap` | `IntDoubleConcurrentHashMap` |
| `long` to object | `LongObjectMap<V>` | `ConcurrentLongObjectMap<V>` | `LongObjectConcurrentHashMap<V>` |
| `long` to `int` | `LongIntMap` | `ConcurrentLongIntMap` | `LongIntConcurrentHashMap` |
| `long` to `long` | `LongLongMap` | `ConcurrentLongLongMap` | `LongLongConcurrentHashMap` |
| `long` to `double` | `LongDoubleMap` | `ConcurrentLongDoubleMap` | `LongDoubleConcurrentHashMap` |
| set of `int` | `IntSet` | `ConcurrentIntSet` | `IntConcurrentHashSet` |
| set of `long` | `LongSet` | `ConcurrentLongSet` | `LongConcurrentHashSet` |

## The sorted interfaces

Each of the ten base interfaces has a sorted extension, in two levels, in the same module and the same packages.
`SortedIntIntMap` extends `IntIntMap` and declares the operations that need an order (the ends, the neighbours of a key,
polls, ranges, ascending and descending, and views); `ConcurrentSortedIntIntMap` extends `SortedIntIntMap` and
`ConcurrentIntIntMap`, declares no method of its own and adds the guarantees of an ordered traversal and of the two
polls. The names follow the kind: `SortedIntObjectMap<V>`, `ConcurrentSortedLongSet` and so on, ten sorted and ten
concurrent sorted interfaces. They are implemented by the ten skip list classes; the hash classes implement the plain
and the concurrent interface only. A variable that needs an ordered collection declares the concurrent sorted interface,
as a shared hash collection declares the concurrent one, and a method that only reads declares the plain sorted one.
[Sorted collections](sorted-collections.md) lists the operations and the guarantees. Every sorted map and set has live
views of a range, `range`, `rangeFrom` and `rangeUpTo`, and each concurrent sorted interface redeclares these three
with its own type.

## What does not implement them

The Eclipse Collections adapters of the module `j4work-collections-eclipse` implement the mutable interfaces of
Eclipse Collections, whose method names and return types differ from these, and the same method cannot have both
signatures in one class. A program that wants Eclipse's interfaces uses the adapters, and one that wants these uses the
classes of `j4work-collections` ([the adapters](eclipse-collections-adapters.md)). The fastutil adapters of the
module `j4work-collections-fastutil` stand in the same relation to the interfaces of fastutil (`Int2IntMap`,
`IntSet` and their siblings): `put(int, int)` of fastutil's `Int2IntMap` returns the previous value where `IntIntMap`'s
returns nothing, and `remove(int)` returns the previous value where `IntIntMap`'s returns whether the key was present
([the fastutil adapters](fastutil-adapters.md)). The generic classes (`ViewlessConcurrentHashMap`,
`ObjectConcurrentHashSet`) implement the interfaces of `java.util`, as before.

## What a call through an interface costs

A call through the interface type is measurably slower than the same call through the class, by a fraction of a
nanosecond. Declared as `ConcurrentIntObjectMap`, `get` has a median of 1.03 of the class at 1 thread (1.01 to 1.06
over nine rounds) and 1.04 at 4 threads (1.01 to 1.05), and `contains` of a `ConcurrentIntSet` 1.08 (1.02 to 1.14) and
1.07 (1.00 to 1.10), while a second run of the class against itself has its median within 0.01 of 1.00; `put` is not
separable from the noise at 1 thread. These are the smallest operations on a collection that fits in the cache, and the
run loaded one implementation of each interface, so it does not say what a call site costs that sees several. Declare
the interface, which is what lets a program change the implementation; a loop whose whole work is such a lookup and
that needs the last few percent can declare the class
([results](../measurements/experiments/results-2026-12-08-interface-call.md)).
