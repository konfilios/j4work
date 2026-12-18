# The primitive collections API: functions, absence, compute, sets

Up: [design](README.md).

The generated primitive layer raises three questions: whether its sources are checked in (they are), which key and
value combinations ship (the ten of chapter [19](../how-it-works/19-primitive-maps-and-sets.md)) and what the API of a
primitive-valued map looks like when `null` is not available to mean "absent" or "remove". This page records the
survey of six libraries that informed the answers and the eight decisions taken.

## The survey

Six libraries were read from their own Javadoc or source (Eclipse Collections 11.1, fastutil 8.5.18, HPPC master,
Agrona master, Koloboke 1.0, Trove 3.0), plus the JDK 21 `java.util.function` package (43 interfaces, none taking two
primitives except the same-type binary operators) and `PrimitiveIterator` (`OfInt`, `OfLong`, `OfDouble` only). What matters here:

- Every library signals absence in-band: `get` returns zero or a per-map default. Agrona alone reserves a `missingValue`
  and refuses to store it. No library returns an optional from a lookup, because `OptionalInt.of` allocates on every hit.
- Three libraries have no JDK-style `compute` family at all (Eclipse, HPPC, Trove); Eclipse offers
  `updateValue(key, initialValueIfAbsent, function)` instead, which always stores. Of the three that do, fastutil removes
  only through a boxed `null`, Koloboke does not document removal, and Agrona removes when the callback returns the
  reserved `missingValue`, which the callback also receives when the key is absent — the only fully primitive,
  remove-capable `compute` in the field.
- No library passes the callback a presence flag; absence is told by an initial-value argument, a sentinel, a boxed
  `null`, or by having separate `computeIfAbsent` / `computeIfPresent` overloads.
- Every library has its own two-argument functional interfaces (Eclipse about 300 functions plus 88 procedures and 98
  predicates, generated from StringTemplate; Koloboke 281 in one package; Agrona 9 hand-written; HPPC procedures and
  predicates only; Trove 72 procedures). Eclipse makes its interface extend the JDK one where one exists
  (`IntIntToIntFunction extends IntBinaryOperator`); Koloboke keeps `IntIntToIntFunction` distinct from
  `IntBinaryOperator` because "its arguments may be of different kinds".
- Counters recur everywhere: Eclipse `addToValue`, Koloboke `addValue(key, addition, initialValue)`, Trove
  `adjustOrPutValue`, HPPC `putOrAdd`, Agrona a separate counter map with `addAndGet`.
- Sets: Eclipse has array overloads of every bulk operation, `removeIf`, and copying set algebra (`union`, `intersect`,
  `difference`, `symmetricDifference`, subset tests); Trove has the array overloads only; Koloboke has `removeIf`,
  `forEachWhile` and cursors; Agrona has set-typed overloads and `difference`. HPPC's bulk operations return counts.

## Decision 1: a shared module for the functional interfaces

The interfaces the JDK lacks live in `j4work-function`, package `org.j4work.function`, mirroring
`java.util.function` in name and style: clean-room, Apache 2, no dependencies, nothing from the hash table in it, so
any container module can require it. The name is specific on purpose; an "api" module would collect every
shared type.

Naming follows Eclipse and Koloboke: `<Key><Value>Consumer`, `<Key><Value>Predicate`, `<Key><Value>To<Value>Function`,
with `Object` and a type parameter for the object kind (`IntObjectConsumer<V>`, `IntObjectToObjectFunction<V, R>`).
Where the JDK has the same erased shape, ours extends it (`IntIntToIntFunction extends IntBinaryOperator`), so a lambda
typed as ours is usable where JDK code expects the JDK type; the Javadoc says the two arguments are a key and a value
and are not interchangeable. The interfaces are generated, because they are exactly a key-by-value product, and only the
kinds the shipped collections use are generated: `int` and `long` keys by `int`, `long`, `double` and `object` values,
24 files. A new kind is one row in the generator.

No primitive optional is added: the JDK's `OptionalInt`, `OptionalLong` and `OptionalDouble` cover the three value kinds.

## Decision 2: the compute family in three tiers

A primitive value cannot be `null` on the way into a callback ("absent") or on the way out ("remove"). The map offers
three tiers, so the caller chooses the cost. Every variant is atomic per key and invokes the callback exactly once under
the bin lock, with the JDK map's rule that the callback must not touch the map.

`forEach`, `forEachWhile`, `removeIf` and `replaceAll` are traversals: their callback runs outside the bin lock, once per
mapping seen, `removeIf` removes through the conditional `remove`, and `replaceAll` retries with the fresh value as the
JDK does, so its function may run more than once for a contended key.

- **Tier 1, always-mapping, no sentinel.** `computeIfAbsent(key, keyToValue)` with the JDK's `IntToLongFunction` and
  kin; `merge(key, value, LongBinaryOperator)` returning the new value; `updateValue(key, initialIfAbsent,
  (key, old) -> new)` (the general read-modify-write, named after Eclipse's `updateValue`, whose function takes the value alone; here it
  takes the key and the value; the function sees `initialIfAbsent` for an absent key and the result is always
  stored); `addAndGet(key, delta)` and `getAndAdd(key, delta)` (the
  counter, named after `AtomicLongArray`); `replaceAll((key, value) -> value)`; `removeIf((key, value) -> boolean)`;
  `forEach`; `forEachWhile((key, value) -> boolean)` for early exit.
- **Tier 2, remove-capable, zero allocation, a caller-chosen sentinel.** `compute(key, absentValue, (key, old) -> new)`:
  the callback receives `absentValue` when the key is absent, and returning `absentValue` removes the mapping or leaves
  it absent. `computeIfPresent(key, absentValue, (key, old) -> new)`: returning `absentValue` removes. This is Agrona's
  design with the sentinel moved from the map to the call, so no value is ever unstorable; the one limit, stated in the
  Javadoc, is that a mapping holding `absentValue` is indistinguishable from absence inside the callback. For `double`
  the comparison is by bit pattern, so `NaN` is a usable sentinel.
- **Tier 3, complete information, allocates.** `computeOptional(key, (key, OptionalLong old) -> OptionalLong)`: empty in means
  absent, empty out means remove, typed with `IntObjectToObjectFunction` so no new interface is needed; and
  `find(key)` returning `OptionalLong` beside `getOrDefault` and `containsKey`. Both carry a Javadoc line naming the
  allocation per call.

## Decision 3: the plain surface, a boolean form and a sentinel form

Where the JDK returns a value or `null`, the primitive map has two methods: the boolean form answers the yes-or-no
question for free, the sentinel form returns the previous value with the caller's `absentValue` standing in for `null`,
as in tier 2.

| JDK | boolean form | sentinel form |
|---|---|---|
| `V get(k)` | `containsKey(k)` | `getOrDefault(k, absentValue)` |
| `V put(k, v)` | `void put(k, v)` | `putOrDefault(k, v, absentValue)` → previous |
| `V putIfAbsent(k, v)` | `putIfAbsent(k, v)` → inserted | `putIfAbsentOrDefault(k, v, absentValue)` → previous |
| `V remove(k)` | `remove(k)` → removed | `removeOrDefault(k, absentValue)` → removed value |
| `V replace(k, v)` | `replace(k, v)` → was present | `replaceOrDefault(k, v, absentValue)` → previous |
| `boolean remove(k, v)`, `boolean replace(k, old, new)` | unchanged | |

The sentinel form of every method is named `<verb>OrDefault`, because the three-argument `replace` would otherwise
collide with the conditional `replace(k, old, new)` (and `remove(k, absentValue)` with `remove(k, v)`): the erased
signatures are the same, so the one rule is a name, not an overload. This is the one adjustment made at build time.

There is no bare `get(key)`: every surveyed `get` returns a silent zero for a missing key, and that is the trap this
layer does not ship. `remove(k, v)` matches a value and `removeOrDefault(k, absentValue)` returns one; for `double`
the match is by bit pattern, and each Javadoc names its sibling. The object-valued maps keep their JDK signatures,
since `null` serves them, and gain the tier 1 additions that do not depend on the value type: `removeIf`, `replaceAll`,
`forEachWhile`.

## Decision 4: the primitive sets

Everything the object set does, with each collection argument replaced by two overloads, a primitive array and a set of
the same interface: `add`, `contains`, `remove`; `addAll`, `removeAll`, `retainAll`, `containsAll` over `int[]` and
`IntSet`; `removeIf(IntPredicate)`; `forEach(IntConsumer)` and `forEachWhile(IntPredicate)`;
`PrimitiveIterator.OfInt iterator()`; `int[] toArray()` and `toArray(int[])`; `size`, `isEmpty`, `clear`, `equals`,
`hashCode` (equal to the boxed set's), `toString`. Bulk operations return "changed or not" like `java.util.Set`, not
counts. Set algebra (`union`, `intersect`, `difference`, `symmetricDifference`, subset tests) is deferred to the item
that settles weakly consistent copies for the maps' views and bulk operations, so the semantics are decided once. The
sets need nothing from `j4work-function`: `IntPredicate` and `IntConsumer` are the JDK's.

The rules that go beyond the decision: a set is not generic, does not
implement `java.util.Set`, has no boxed overload and has the two constructors of the maps (the default and an initial
capacity), and, since the table policy ([12](variation-points.md)), the two that take a `TablePolicy` (the policy
alone, and an initial capacity with the policy, which sizes the first table at the policy's growth load factor);
`toArray(int[] into)` fills and returns `into` when it is long enough (the positions after the elements are left as they
were, there being no terminator to write) and returns a new array of exactly the element count when it is too short, the
rule of Eclipse's primitive sets; the iterator is the maps' key iterator and cannot remove; `retainAll` walks this set
and removes, element by element, what the argument lacks (an array argument is first entered into a set of its own, so
the cost stays linear), so it is weakly consistent against concurrent adds, as the object set's is; `equals` holds
between any two implementations of the set interface with the same elements.
The generated layer is described in chapter [19](../how-it-works/19-primitive-maps-and-sets.md) and measured on the
[primitive maps](../measurements/experiments/results-2026-11-primitive-maps.md) and
[primitive sets](../measurements/experiments/results-2026-11-primitive-sets.md) results pages.

## Decision 5: interfaces of the kinds

Each kind of primitive collection has two interfaces, as the JDK has `Map` and `ConcurrentMap`: the base interface
(`IntObjectMap<V>`, `LongDoubleMap`, `IntSet`) declares every operation of the kind, and the concurrent interface
(`ConcurrentIntObjectMap<V>`) extends it, declares no method and states the guarantees of use by several threads: one
key is atomic, a traversal is weakly consistent, the operations over many entries are not atomic as a whole. The
eight maps and two sets give twenty interfaces. They live in a module of their own, `j4work-collections-api`,
which depends on the functional interfaces alone, so that a program can declare the types without the hash tables.

No interface has a `default` method, so that a class never inherits a body it did not write, and no read-only
super-interface exists: a collection that cannot be changed is not a kind of its own here. The interfaces are generated
from templates, as the classes are, and a test holds the committed files to their rendering. The Javadoc of an interface
describes the kind and never the hash table. Because no interface has a default method, a method added in a later
release is abstract, and the library accepts that cost for outside implementers rather than ship bodies a class did not
write; the [stability page](../using/published-api-and-stability.md) states the promise.

What stays on the classes is what the interfaces cannot say without naming the table: the constructors, `policy()`, and
`mappingCount()` or `elementCount()`. The collection arguments are interfaces: `putAll` of a map and the four bulk
operations of a set take any implementation, and every class has a copy constructor from the base interface of its kind.
`equals` and `hashCode` are defined on the interface as `java.util.Map` and `java.util.Set` define them, so two
implementations with the same content are equal in both directions and hash alike. The Eclipse Collections adapters do
not implement these interfaces, because Eclipse's interfaces have the same method names with other return types.

## Decision 6: bulk construction and array exports

A collection is built or filled from data that already exists in a few ways: parallel arrays, a boxed `java.util.Map`
or `Collection`, or the varargs of a set. Each map interface declares `putAll(keys, values)` and `putAll(Map)`, each set
interface `addAll(Collection)`, and every class has the matching constructors; the two sets also have `of`. A
constructor passes the length of the source to the base constructor, as the copy constructor does, and `putAll` and
`addAll` presize the table with it first, so that the table is sized once. A form with a table policy and a map `of` are
left out: the first multiplies the constructors, and the second would hide that a map takes two arrays.

The entries are entered one at a time, with no new atomic operation, because the table has none that spans entries;
the Javadoc of the classes says that readers see the entries arrive one by one. The interfaces promise less: the
operation is not atomic as a whole and a reader may see the entries arrive one by one, which leaves an implementation
that enters them at once free to say so. A null found while entering ends the call at that entry, and the entries
before it stay, which costs no extra pass over the source to check it first.

The exports are `keysToArray` and `valuesToArray` (for an object-valued map `valuesToArray(into)`, the contract of
`Collection.toArray(T[])`). Each makes one weakly consistent traversal and returns exactly what it met, using the growth
rule of the sets' `toArray`, kept in one place, since `size()` can only be the first estimate. A map has no single
traversal that returns both arrays, so the two are index-aligned only while the map is unmodified, and the Javadoc names
`forEach` for reading keys with their values.

## Decision 7: unboxed streams

A stream of the keys, the values or the elements is the one operation that the JDK offers a map and a set and the
primitive interfaces had no counterpart for. A `Stream<Integer>` would box every element, so each collection gives a
primitive stream: `stream()` on a set, `keyStream()` and `valueStream()` on a map, each declared on the base interface
and returning the enhanced type of the primitive (an object-valued map returns `Stream<V>`, which has nothing to avoid
boxing). The concurrent interfaces declare nothing of their own.

The result is an enhanced interface that extends the JDK stream, not a stream type of our own and not a stream of entry
objects. Extending the JDK type means every existing consumer of an `IntStream` accepts it, and the only addition is
`collect(collector)`, which takes the three parts of the three-argument `collect` as one value. Every operation that
returns a stream is overridden to return the enhanced type, so a chain stays enhanced to its end; a test compares the
interface with the JDK's by reflection, so that an operation of a later release of the JDK is reported and not
forgotten. The classes behind the interfaces are hidden: the package exports six interfaces and nothing else. A stream
of entry objects is not offered, because it would allocate an object for each mapping. A map instead has
`stream(mapper)`, which takes a function of the key and the value and streams what the function returns, so both are
read together and the only object made for a mapping is the one the function returns. The function is called during the
terminal operation, outside any lock, and a null result is an element; the stream is not `SIZED`, `NONNULL` or
`DISTINCT`. A form of the function that returns a primitive is not offered.

The spliterator is never `SIZED`. The size of the collection is only an estimate while other threads write, and a
spliterator that claimed to be `SIZED` would promise `toArray` an exact length that a concurrent update can break. It
reports `CONCURRENT`, and `DISTINCT` and `NONNULL` for keys and elements, since a table holds a key once. The estimate
is the size at the call, and halves at each split. A split hands a part of the table's buckets to the new spliterator
and keeps the rest, so the parts cover the table without overlap.

## Decision 8: collectors into the primitive collections

A stream of boxed elements or of an enhanced stream is collected into a primitive set or map by the factories of one
class, `PrimitiveCollectors`, in the package `org.j4work.collections.chm.primitive`. Each factory comes in two forms:
a JDK `Collector` for an object stream, built from the functions of the JDK that give the key and the value, and an
`IntCollector` or `LongCollector` for an enhanced stream, where the element is the key.

The declared result type is the concurrent interface of the kind (`ConcurrentIntDoubleMap`, not the class). A collector
of the first form is `CONCURRENT`, so a parallel stream puts into one shared collection and the collection has to be
safe for that; naming the concurrent interface says so in the signature and leaves the class free to change. The class
behind it is created empty by its constructor without arguments.

A key that occurs twice throws an `IllegalStateException` naming the key and both values, as `Collectors.toMap` does,
and the same holds for the collectors of an enhanced stream, where an element that occurs twice is a duplicate key. A
silent overwrite would lose a value without a trace, and anyone who wants one wins by giving a merge function. The
check is made with `putIfAbsent` and the merge with `merge`, both atomic on one key, so the rule holds when several
threads put into one map. The combiner of a collector of the second form applies the same rule to the mappings of the
second container. The collectors of the second form are made by
`ofConcurrent`, which marks the container as safe for several threads, so that a parallel enhanced stream folds every
element into one container and calls no combiner, where a three-argument `collect` would build a container per split
and merge every entry.

The factories are one class of the module of the classes, not static methods of the interfaces, because they create
the library's own classes, which the module of the interfaces does not know. They are written by hand, since the
generator renders one file per kind and these are one class over all kinds, and a test holds the class complete by
reflection. No collector class is declared: each collector is made with `Collector.of`, `IntCollector.of` or
`LongCollector.of`.

## The public surface is a binding

The methods this page defines are the public surface of one class per combination, and they are not declared on the
class that owns the table. Each primitive map is an abstract base,
`AbstractIntIntConcurrentHashMap` and its seven siblings, with no public instance method and every operation a
`protected` method named after the entry it acts on (`putEntry`, `removeEntry`, `computeEntry`, `addToEntry`), and a
binding, `IntIntConcurrentHashMap` and its siblings, whose public methods are exactly the ones above: each is one call
of a protected operation and the conversion of its outcome. The signatures, the contracts and the behaviour are
those of this page; the code is split so that another binding can sit on the same base with the signatures of
another collection framework. The binding also makes the collection serializable, through a serial form that writes
the table policy and then the entries.

## What this means for the code

- A callback type is looked for in the JDK first, then in `j4work-function`; a new one is a template there, never a
  class in a collection module.
- "Absent" is never a value of the map's own choosing: it is the caller's `absentValue` for one call, or an empty
  optional in the allocating tier.
- A method that would return `null` in the JDK exists twice, boolean and sentinel, and never once with a silent zero.
