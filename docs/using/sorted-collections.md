# Sorted collections

Up: [using the library](README.md).

This page is for a developer who wants a map or a set of `int` or `long` keys that stays in ascending key order while
several threads read and write it: the smallest key, the nearest key to a given one, a range of keys, or the removal of
the least key. The library has ten such classes, skip lists that box no key and no primitive value. They have the same
primitive shape as the [hash classes](primitive-interfaces.md) and add what an order makes possible. If the keys need no
order, a hash class is the better choice; [choosing a class](choosing-a-class.md) says when. The reasons behind the
shape are on the [design page](../design/primitive-skip-lists.md).

## The ten classes

The classes are in the module `j4work-collections`, the maps in the package
`org.j4work.collections.skiplist.primitive.map` and the sets in `org.j4work.collections.skiplist.primitive.set`. Their
interfaces are in the module `j4work-collections-api`, in the packages `org.j4work.collections.primitive.map` and
`org.j4work.collections.primitive.set`, beside the interfaces of the hash classes.

| Class | Key | Value | Sorted interface | Concurrent sorted interface |
|-------|-----|-------|------------------|-----------------------------|
| `IntObjectConcurrentSkipListMap<V>` | `int` | object | `SortedIntObjectMap<V>` | `ConcurrentSortedIntObjectMap<V>` |
| `IntIntConcurrentSkipListMap` | `int` | `int` | `SortedIntIntMap` | `ConcurrentSortedIntIntMap` |
| `IntLongConcurrentSkipListMap` | `int` | `long` | `SortedIntLongMap` | `ConcurrentSortedIntLongMap` |
| `IntDoubleConcurrentSkipListMap` | `int` | `double` | `SortedIntDoubleMap` | `ConcurrentSortedIntDoubleMap` |
| `LongObjectConcurrentSkipListMap<V>` | `long` | object | `SortedLongObjectMap<V>` | `ConcurrentSortedLongObjectMap<V>` |
| `LongIntConcurrentSkipListMap` | `long` | `int` | `SortedLongIntMap` | `ConcurrentSortedLongIntMap` |
| `LongLongConcurrentSkipListMap` | `long` | `long` | `SortedLongLongMap` | `ConcurrentSortedLongLongMap` |
| `LongDoubleConcurrentSkipListMap` | `long` | `double` | `SortedLongDoubleMap` | `ConcurrentSortedLongDoubleMap` |
| `IntConcurrentSkipListSet` | `int` | none | `SortedIntSet` | `ConcurrentSortedIntSet` |
| `LongConcurrentSkipListSet` | `long` | none | `SortedLongSet` | `ConcurrentSortedLongSet` |

Like the hash classes, they implement no `java.util` interface and have no boxed overload, because a `Map<Integer, V>`
would box every key. The skip list class and the hash class of the same kind implement the same plain interface
(`IntIntMap`, `LongSet`, and so on), so code written against that interface runs on either.

## Two interface levels

The sorted interfaces follow the two levels of the [primitive interfaces](primitive-interfaces.md). `SortedIntIntMap`
extends `IntIntMap` and declares what needs an order. `ConcurrentSortedIntIntMap` extends both `SortedIntIntMap` and
`ConcurrentIntIntMap`, declares no method, and states what the implementation guarantees to several threads.

On top of the ordinary operations of the plain interface, a sorted interface declares:

- **The ends.** `findFirstKey` and `findLastKey` return an `OptionalInt` (`OptionalLong` for `long` keys), and
  `firstKeyOrDefault(absentKey)` and `lastKeyOrDefault(absentKey)` return the key given as the argument when the map is
  empty. A set has `findFirst`, `findLast`, `firstOrDefault(absentValue)` and `lastOrDefault(absentValue)`.
- **Neighbours.** `findFloorKey`, `findCeilingKey`, `findLowerKey` and `findHigherKey` return the greatest key at most
  the given one, the least key at least the given one, the greatest key below it and the least key above it, and
  `floorKeyOrDefault`, `ceilingKeyOrDefault`, `lowerKeyOrDefault` and `higherKeyOrDefault` do the same with a key of
  the caller's choice standing for "none". A set has `findFloor`, `findCeiling`, `findLower`, `findHigher` and the four
  `...OrDefault` forms, named `floorOrDefault` and so on.
- **Ranges.** `forEach(firstKey, lastKey, action)`, `forEachWhile(firstKey, lastKey, predicate)`,
  `keysToArray(firstKey, lastKey)`, `keyStream(firstKey, lastKey)` and `removeRange(firstKey, lastKey)`. A set has
  `forEach`, `forEachWhile`, `toArray`, `stream` and `removeRange` with two bounds. **Both bounds are inclusive**, which
  differs from the half-open range of the JDK's `subMap`: for whole numbers the half-open range `[a, b)` is
  `[a, b - 1]`, and the closed form can include the greatest `int` or `long` and say "from here to the end", which the
  half-open form cannot. A range whose first key is greater than its last key is refused with an
  `IllegalArgumentException`; equal bounds give the range of that one key.
- **Descending traversal.** The range operations have a descending form whose name ends in `Descending`:
  `forEachDescending`, `forEachWhileDescending`, `keysToArrayDescending` and `keyStreamDescending` (for a set
  `toArrayDescending` and `streamDescending`). They take the same two bounds in the same order, `firstKey` first, and
  walk from the last key down to the first. Each element costs one search of O(log n), because the list is linked in
  one direction. Every other traversal is ascending.
- **Polls.** `pollFirst(consumer)` and `pollLast(consumer)` of a map remove the mapping of the least or the greatest
  key, give its key and its value to the consumer, and return whether there was a mapping. A set's `pollFirst()` and
  `pollLast()` return an `OptionalInt` (`OptionalLong`).

Absence is never an exception, never a boxed null and never an entry object: a method returns an optional, or takes the
key to return when there is none. No view of a part of the collection exists; a range is two arguments to the operation
that needs it.

## What several threads see

Every operation on one key is atomic, as for the hash classes. The concurrent sorted interfaces add three statements:

- **Traversals are ascending and weakly consistent.** A traversal, an array or a stream shows the mappings in ascending
  key order, never throws for a change made by another thread, and may or may not show that change. The descending
  forms promise that no element is seen twice and that the elements come in strictly descending order.
- **The polls remove what they hand over.** The mapping handed to the consumer was the first (last) mapping of the map
  at some moment during the call, and no other call is handed the same mapping. That is a statement about a moment
  during the call: when the call returns, another thread may already have inserted a smaller key. For a set, the
  element returned was the first (last) element at some moment during the call.
- **A range operation is not atomic as a whole.** `forEach`, `forEachWhile`, `keysToArray`, `keyStream` and
  `removeRange` over a range, and the descending forms of the first four, see the mappings one at a time while other
  threads write, so their result is a statement about no single moment. The same holds for the bulk operations
  inherited from the plain interface.

`size()` is an estimate while other threads write, as for every concurrent collection of the library. A poll of a map
removes the mapping before the consumer sees it, and calls the consumer outside any lock. How the classes keep these
promises is on the [design page](../design/primitive-skip-lists.md).

## Order, nulls and comparators

The order is the natural ascending order of the primitive key, and nothing else: there is no comparator and no way to
ask for a different order. A comparator over primitives would cost a call on every comparison of a search, which is the
hot path of every operation, and the descending operations cover the one other order that a program usually wants. A
program that needs another order of its keys can map them to keys that sort the way it wants.

A key and an element are primitives, so there is no null among them. A primitive value of a map cannot be null either.
The map to objects refuses a null value, and a null function, with a `NullPointerException` before anything changes,
so a null result of `get`, `put`, `remove` or `replace` means that the key had no mapping. A map to `double` compares
two values as the hash classes do, by `Double.doubleToLongBits`, so `NaN` equals itself and `0.0` differs from `-0.0`.

## A first program

```java
import java.util.OptionalInt;
import org.j4work.collections.primitive.map.ConcurrentSortedIntIntMap;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;

ConcurrentSortedIntIntMap stockByPrice = new IntIntConcurrentSkipListMap();
stockByPrice.put(100, 5);
stockByPrice.put(250, 2);
stockByPrice.put(180, 9);

OptionalInt cheapest = stockByPrice.findFirstKey();          // OptionalInt[100]
OptionalInt atLeast150 = stockByPrice.findCeilingKey(150);   // OptionalInt[180]
int below50 = stockByPrice.floorKeyOrDefault(50, -1);        // -1: no key is at most 50

stockByPrice.forEach(100, 200, (price, stock) -> System.out.println(price + " -> " + stock)); // 100, then 180
int[] pricesDescending = stockByPrice.keysToArrayDescending(0, 1_000);                           // 250, 180, 100

boolean polled = stockByPrice.pollFirst((price, stock) -> System.out.println("sold " + stock + " at " + price));
stockByPrice.removeRange(150, 300);                          // removes 180 and 250

ConcurrentSortedLongSet deadlines = LongConcurrentSkipListSet.of(30L, 10L, 20L);
long next = deadlines.pollFirst().orElse(-1L);               // 10, removed from the set
```

## Iteration, serialization and Jackson

The key and value iterators and the streams of a skip list are ascending and weakly consistent. A skip list is
`Serializable`: a map writes its mappings in ascending key order and a set its elements in ascending order, with no
count, and a reader refuses a stream whose keys do not ascend strictly. The skip list classes write through a serial
form that a subclass does not inherit, so a subclass that is to be serializable declares its own.
The JSON of the primitive maps and sets is described on the [Jackson modules](jackson.md) page.

## What is measured

The space and the time of the sorted classes, beside the JDK's `ConcurrentSkipListMap` and `ConcurrentSkipListSet`, are
measured in the [scorecards](../measurements/scorecard/README.md); this page states no figure, so that the numbers stay
in one place.
