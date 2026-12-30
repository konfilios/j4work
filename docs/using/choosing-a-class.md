# Choosing a class

Up: [using the library](README.md).

This page is for a developer who has to pick a class: it says which class of j4work-collections suits which need, and
when the JDK or another library is the better choice. It repeats nothing that another page does not already prove; each
statement links the page that holds its number. The classes are listed with their packages on
[published API and stability](published-api-and-stability.md).

## Start from the need

**A concurrent map with object keys, and no special need.** Use the JDK's `ConcurrentHashMap`. This library does not
publish a second one: a class that does the same in the same memory and the same time would be nothing new. The
repository holds such a class all the same, `ObjectObjectConcurrentHashMap` in the module
`j4work-collections-chm-readable`, as the readable form of the JDK's algorithm that the
[manual](../how-it-works/README.md) walks through and that the measurements use as the like-for-like comparison.

**Very many maps, each holding few entries.** Use `ViewlessConcurrentHashMap`, a `ConcurrentMap` with the algorithm of
the JDK's class and without cached view objects. The front page gives an empty map of 48 B instead of 64 B (0.75×) and,
for a map with one entry, 200 B against 272 B with the JDK's default table (0.74×) ([front
page](../../README.md#what-it-has-and-what-the-alternatives-have), chart "Heap bytes of a map with object keys, empty
and with one entry"). The row of the chart is `ViewlessConcurrentHashMap(SMALL)`, a policy variant that the
[small-policy page](../measurements/scorecard/space/maps/small-policy.md) of the space scorecard measures. The price is
that the views are built at every call and are not identical across calls ([16
Trade-offs](../how-it-works/16-trade-offs.md#the-trade-offs-the-layers-add)). What a constructor argument changes is on
[18 Tuning](../how-it-works/18-tuning.md).

**A concurrent set.** Use `ObjectConcurrentHashSet`, a `java.util.Set` that is its own hash table. The front page
gives 48 B empty against 104 B for `ConcurrentHashMap.newKeySet()` (0.46×) and 48 B per element against 56 B
(0.86×) ([front page](../../README.md)). Its time against the JDK's key set is on the
[set results](../measurements/experiments/results-2026-11-07-set.md) and the
[time scorecard](../measurements/scorecard/time/README.md).

**`int` or `long` keys, with or without primitive values.** Use one of the eight primitive maps or the two primitive
sets (`IntConcurrentHashSet`, `LongConcurrentHashSet`). No key and no primitive value is boxed: a `long`-to-`long` map
takes 48 B per entry against 88 B for the JDK map with boxed keys and values (0.55×), an `int`-to-`int` map 40 B
against 72 B (0.56×) ([front page](../../README.md)). They implement no `java.util` interface, because a
`Map<Integer, V>` would box every key, so they cannot stand where a `ConcurrentMap` is asked for
([front page](../../README.md#use)); they implement the
[interfaces of the primitive collections](primitive-interfaces.md) instead, which a variable can be declared as.
They do not turn a long chain into a tree, so a hostile key set can make a chain
grow ([16 Trade-offs](../how-it-works/16-trade-offs.md#the-trade-offs-the-layers-add)). The time against the boxed
JDK collections, fastutil, Eclipse Collections and JCTools is on the results pages for
[maps](../measurements/experiments/results-2026-11-primitive-maps.md) and
[sets](../measurements/experiments/results-2026-11-primitive-sets.md); the layer is described in
[19 Primitive maps and sets](../how-it-works/19-primitive-maps-and-sets.md).

**I need the keys in order.** For `int` or `long` keys that must stay in ascending order under concurrent access, use
one of the eight sorted primitive maps or the two sorted primitive sets (`IntConcurrentSkipListMap` and its siblings,
`IntConcurrentSkipListSet`, `LongConcurrentSkipListSet`). They box no key and no primitive value, and they give what a
hash class cannot: the smallest or the greatest key, the nearest key below or above a given one, a range of keys in
ascending or descending order, and a poll of the least or the greatest key. A part of such a collection can also be
handed on as a live view. **I need the smallest key** and **I scan ranges** are the same need: both are answered by the
[sorted collections](sorted-collections.md), which say what several threads see while a range is walked. The order is
the natural ascending order of the key; there is no comparator. For object keys use the JDK's `ConcurrentSkipListMap`
or `ConcurrentSkipListSet`: this library does not publish a skip list with object keys, because it would be an
equivalent of the JDK's class. Where the keys need no order, a hash class is the better choice: a hash class has the
operations of its kind without the ones that need an order. The time and the space of the sorted classes beside the
JDK's skip lists and the hash classes are measured in the [evaluation
framework](../measurements/scorecard/README.md).

## How `ViewlessConcurrentHashMap` differs from `java.util.concurrent.ConcurrentHashMap`

`ViewlessConcurrentHashMap` is a `ConcurrentMap` written to be used where the JDK's class is, and it differs in seven
things.

1. **The views are not cached.** Each call of `keySet()`, `values()` or `entrySet()` builds a new view, so two calls
   return two equal objects that are not the same object, and the map is smaller by the three references that would hold
   them. It is for a program that holds a very large number of small maps; its time beside the other maps is on the
   [lookup page](../measurements/scorecard/time/maps/lookup-object-keys.md).
2. **The names.** The map is `ViewlessConcurrentHashMap`, and the view that the JDK calls the nested
   `ConcurrentHashMap.KeySetView` is the top-level class `ConcurrentHashMapKeySetView`.
3. **No `AbstractMap`.** The class does not extend `java.util.AbstractMap`, so `instanceof AbstractMap` is false; in
   exchange an empty map is 8 bytes smaller ([shared core by inheritance](../design/shared-core-by-inheritance.md)).
4. **`getMap()` of the views** returns a `ConcurrentMap`, where the JDK's returns a `ConcurrentHashMap`.
5. **The table policy.** The class adds `policy()` and the constructors that take a `TablePolicy`
   ([variation points](../design/variation-points.md)).
6. **The serial form.** It is the library's own. A stream written by the JDK's class holds the JDK's class and is read
   back as it, and a stream written by this class holds the library's serial form, which the JDK's class cannot read.
7. **The exceptions** are of the same classes as the JDK's. The message of an `IllegalArgumentException` names the
   parameter and the value that broke it, where the JDK's has none.

Everything else behaves as the JDK's class does. The JSR166 TCK is ported and run on the JDK's class, on this class and
on the readable equivalent in its own module, and the [gates](../contributing/gates.md) page lists it with the
differential tests of the readable equivalent against the verbatim copy of the JDK's class
([reference oracle](../design/reference-oracle-and-local-modifications.md)). What the readable form costs in code is on
[what the readable form costs](../design/what-the-readable-form-costs.md).

## When another library is the better choice

- **A large shared map or set that is read very often.** JCTools' `NonBlockingHashMap` finds a present key faster than
  the JDK map at a million entries in our run (0.74× of the JDK map's time, against 1.00× for ours); for an absent key
  it is slower (1.47×). Its slowest insert during a resize is far shorter than the JDK's and ours
  ([tail latency](../measurements/scorecard/time/maps/tail-object-keys.md)), and its sets are smaller per element
  (40 B against 48 B). It starts at about 1.11 KB per empty container, so it is not for very many small ones
  ([front page](../../README.md#when-to-pick-something-else)).
- **Single-threaded code.** fastutil or Eclipse Collections. Their primitive maps are not thread-safe and are smaller
  per entry than the concurrent maps compared here ([space scorecard](../measurements/scorecard/space/maps/README.md)).
- **Primitive keys that are non-negative `int`s in a set.** JCTools' `NonBlockingSetInt` is a bit set of them
  ([front page](../../README.md#what-it-has-and-what-the-alternatives-have), note 2); its size at a million elements is
  on the [space scorecard of the sets](../measurements/scorecard/space/sets/README.md).

## What every class has in common

The concurrent classes share the trade-off of the JDK's map: a reader never blocks and a writer sometimes does.
`size()` is an estimate while writers run, iteration is weakly consistent, and the functions of the compute family run
under the bucket lock, so a slow function stalls its bucket ([16 Trade-offs](../how-it-works/16-trade-offs.md)).
Published API changes only under semantic versioning, and subclassing a published class is allowed at the subclasser's
own risk ([published API and stability](published-api-and-stability.md#the-promise)). How the space and the time of
every structure compare across size classes and workloads is read through the
[evaluation framework](../measurements/scorecard/README.md).
