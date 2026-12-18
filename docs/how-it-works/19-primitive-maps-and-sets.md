# 19 Primitive maps and sets

Up: [How it works](README.md). Previous: [18 Tuning](18-tuning.md).

The core, `ConcurrentHashTable`, does not know what an element is; a layer supplies that. This chapter is the anatomy of
the largest layer: ten collections whose keys are `int` or `long` and whose values are objects, `int`, `long` or
`double`, or that have no value and are sets. They are not written by hand: they are generated source files, and
everything they do over the table is what chapters 01 to 15 describe for the object map, minus the one thing a primitive
key makes unnecessary: the tree. The chapter takes the layer apart by its parts, what a node holds, what must stay true,
and how one collection lives.

## What it is

Ten collections for the keys `int` and `long` and the values `object`, `int`, `long` and `double`; the sets have no
value and exist once per key. The primitive maps and sets are generated; the generator is not part of this repository.
The layer runs on the unchanged core. The two axes decide the class names:

| Key | Value `object` | Value `int` | Value `long` | Value `double` | No value |
|-----|----------------|-------------|--------------|----------------|----------|
| `int` | `IntObjectConcurrentHashMap<V>` | `IntIntConcurrentHashMap` | `IntLongConcurrentHashMap` |
`IntDoubleConcurrentHashMap` | `IntConcurrentHashSet` |
| `long` | `LongObjectConcurrentHashMap<V>` | `LongIntConcurrentHashMap` | `LongLongConcurrentHashMap` |
`LongDoubleConcurrentHashMap` | `LongConcurrentHashSet` |

Every collection is built from the same kinds of part: the node of its chain, the list bin that updates one chain under
its lock, and the iterator over keys (and over values, for a map). The node, the list bin and the value iterator are
package-private in the package of the collection, `chm.primitive.map` or `chm.primitive.set`; the key iterator and the
key node that the nodes extend are used by the maps and the sets alike, so they are `public` in the unexported package
`chm.internal.primitive`.

**Each map is two classes.** The class in the first column below is the **binding**, with the public methods this
chapter describes. It extends the **base**, `AbstractIntObjectConcurrentHashMap`, `AbstractIntIntConcurrentHashMap`,
`AbstractIntLongConcurrentHashMap`, `AbstractIntDoubleConcurrentHashMap`, `AbstractLongObjectConcurrentHashMap`,
`AbstractLongIntConcurrentHashMap`, `AbstractLongLongConcurrentHashMap` or `AbstractLongDoubleConcurrentHashMap`, which
owns the table, the chain code and every operation as a `protected` method and declares one public instance method,
`policy()`, which returns the variation points the table was built with. Each public method of a binding is one call of
a protected operation and the conversion of what it returns; the binding adds no field, so a map is the same object it
was. The bases exist so that a binding in another module can implement the interface of another collection framework,
whose methods differ from these by return type. The sets are one class each.

| Collection | Node | List bin | Iterators |
|------------|------|----------|-----------|
| `IntObjectConcurrentHashMap` | `IntObjectNode` | `IntObjectListBin` | `IntKeyIterator`, `IntObjectValueIterator` |
| `IntIntConcurrentHashMap` | `IntIntNode` | `IntIntListBin` | `IntKeyIterator`, `IntIntValueIterator` |
| `IntLongConcurrentHashMap` | `IntLongNode` | `IntLongListBin` | `IntKeyIterator`, `IntLongValueIterator` |
| `IntDoubleConcurrentHashMap` | `IntDoubleNode` | `IntDoubleListBin` | `IntKeyIterator`, `IntDoubleValueIterator` |
| `LongObjectConcurrentHashMap` | `LongObjectNode` | `LongObjectListBin` | `LongKeyIterator`, `LongObjectValueIterator` |
| `LongIntConcurrentHashMap` | `LongIntNode` | `LongIntListBin` | `LongKeyIterator`, `LongIntValueIterator` |
| `LongLongConcurrentHashMap` | `LongLongNode` | `LongLongListBin` | `LongKeyIterator`, `LongLongValueIterator` |
| `LongDoubleConcurrentHashMap` | `LongDoubleNode` | `LongDoubleListBin` | `LongKeyIterator`, `LongDoubleValueIterator` |
| `IntConcurrentHashSet` | `IntSetNode` | `IntSetListBin` | `IntKeyIterator` |
| `LongConcurrentHashSet` | `LongSetNode` | `LongSetListBin` | `LongKeyIterator` |

The node classes extend `IntKeyedNode` or `LongKeyedNode`, which extend `ElementNode`, as chapter 02 draws.

**The reader path.** A lookup in this layer is the lookup of every layer. `getOrDefault` on an `IntIntConcurrentHashMap`
computes the hash, reads the volatile field `table` once into a local, and reads the slot of the bucket with acquire
ordering through `TableAccess.nodeAt` (chapter 01 for the table, chapter 15 for the ordering). It then walks the chain
in the private method `nodeOf`: each node is an `IntIntNode`, whose final `hash` and `key` are compared (`==` on the
key, `IntKeyedNode.matches`), and whose volatile `next` leads on; the volatile `value` is read once, from the node found
(chapter 07 is the `get`). If the first thing in the slot is a control node, which only a moving bucket has, that node
answers `find` itself, with the key boxed: the one boxing point of the layer. A set walks the same way in
`IntSetListBin.contains`.

### The surface of a map

The collections do not implement `java.util.Map`, `Set` or `Collection`, and have no boxed overload, because a primitive
collection that did would box without saying so. The API is [designed on its own](../design/primitive-api-design.md);
this is what it is, in three parts.

**The plain surface.** A primitive value cannot be `null`, so it cannot say "absent" on the way out, and the JDK's
`get` has no honest primitive form: there is no `get` on a primitive-valued map, because every library that has one
returns a silent zero for a missing key. Where the JDK returns a value or `null`, a primitive-valued map has two
methods. The boolean form answers the yes-or-no question and costs nothing: `containsKey`, `put`, `putIfAbsent`,
`remove` and `replace` (which return whether the map was changed, or nothing). The sentinel form is named
`<verb>OrDefault` and takes the `absentValue` that stands in for `null` for this one call: `getOrDefault`,
`putOrDefault`, `putIfAbsentOrDefault`, `removeOrDefault` and `replaceOrDefault` return the previous value, or the
`absentValue`. The name is the rule, not an overload, because `replace(key, value, absentValue)` would collide with the
conditional `replace(key, oldValue, newValue)`. `find` returns an `OptionalInt`, `OptionalLong` or `OptionalDouble` and
allocates one per call. `containsValue` scans the whole table; `size`, `isEmpty` and `mappingCount` are the core's count
(chapter 14); `toString`, `equals` and `hashCode` agree with the boxed map's. The object-valued maps
(`IntObjectConcurrentHashMap<V>`) keep the JDK shape instead, with `null` meaning absent, so they have a `get` and no
sentinel form, their `compute` is the JDK's (`null` in for an absent key, `null` out to remove), and a value is never
`null`.

**The compute family, in three tiers.** Every variant is atomic per key and calls its callback exactly once, under the
bin lock, and the callback must not touch the map. The caller chooses what it pays.

- Tier 1 always maps, so it needs no sentinel and costs nothing extra: `computeIfAbsent`, `merge`, `updateValue` (the
  function sees the `initialIfAbsent` for an absent key, and the result is always stored), the counter pair `addAndGet`
  and `getAndAdd`, and the traversals `forEach`, `forEachWhile`, `removeIf` and `replaceAll`, whose callbacks run
  outside the lock.
- Tier 2 can remove, allocates nothing and takes a sentinel for the call: `compute(key, absentValue, function)` hands
the
  callback `absentValue` for an absent key, and a result of `absentValue` removes the mapping or leaves it absent;
  `computeIfPresent` removes the same way. The cost is that a mapping that holds `absentValue` cannot be told from none.
- Tier 3 has complete information and allocates: `computeOptional(key, function)` receives an `OptionalInt` (or the
  `long` and `double` optional) and returns one, empty in for absent and empty out for remove, and `find` is its
  lookup.

The callbacks the JDK lacks, a function of a key and a value, live in `j4work-function`. Their names are
`<Key><Value>Consumer`, `<Key><Value>Predicate` and `<Key><Value>To<Value>Function`, with the type parameters of the
object kind, and one of them extends the JDK interface of the same erased shape where there is one (`IntIntToIntFunction
extends IntBinaryOperator`). A map with a primitive value has a fourth callback, `<Key><Value>ToObjectFunction<R>`,
which `stream(mapper)` takes; a map with object values uses its function `<Key>ObjectToObjectFunction` for that. The 24
of the first three kinds:

| Key and value | Consumer | Predicate | Function |
|---------------|----------|-----------|----------|
| `int`, `object` | `IntObjectConsumer` | `IntObjectPredicate` | `IntObjectToObjectFunction` |
| `int`, `int` | `IntIntConsumer` | `IntIntPredicate` | `IntIntToIntFunction` |
| `int`, `long` | `IntLongConsumer` | `IntLongPredicate` | `IntLongToLongFunction` |
| `int`, `double` | `IntDoubleConsumer` | `IntDoublePredicate` | `IntDoubleToDoubleFunction` |
| `long`, `object` | `LongObjectConsumer` | `LongObjectPredicate` | `LongObjectToObjectFunction` |
| `long`, `int` | `LongIntConsumer` | `LongIntPredicate` | `LongIntToIntFunction` |
| `long`, `long` | `LongLongConsumer` | `LongLongPredicate` | `LongLongToLongFunction` |
| `long`, `double` | `LongDoubleConsumer` | `LongDoublePredicate` | `LongDoubleToDoubleFunction` |

The six functions to an object result are `IntIntToObjectFunction`, `IntLongToObjectFunction`,
`IntDoubleToObjectFunction`, `LongIntToObjectFunction`, `LongLongToObjectFunction` and `LongDoubleToObjectFunction`;
each takes a key and a value and returns an `R` that may be null.

The other callbacks are the JDK's: `computeIfAbsent` takes the JDK function from the key kind to the value kind
(`IntUnaryOperator` for `int` to `int`, `IntToLongFunction` for `int` to `long`), `merge` takes the binary operator of
the value kind (`IntBinaryOperator`), and the tier 3 `computeOptional` is typed with `IntObjectToObjectFunction`, so no
interface for optionals was needed.

### The surface of a set

A set offers what the object set offers, with each collection argument given two overloads, a primitive array and a set
of the interface of its kind (`IntSet`, whatever its class): `addAll`, `removeAll`, `retainAll` and `containsAll`,
beside `add`, `contains` and `remove`. A bulk method returns whether the set changed (`containsAll`: whether every
element is present), as `java.util.Set` does, and not a count. `removeIf`, `forEach` and `forEachWhile` take the JDK's
`IntPredicate` and `IntConsumer`. `iterator` is a `PrimitiveIterator.OfInt` that cannot remove. `toArray` returns an
array of exactly `size` elements, and `toArray(into)` fills `into` and returns it when it is long enough, leaving the
positions after the elements as they were, and returns a new array of exactly the number of elements it found when it is
too short. `retainAll` walks this set and removes, one element at a time under the bucket lock, each element the
argument lacks, so it is weakly consistent: an element another thread adds meanwhile may or may not be examined. A set
has the same constructors as a map and the same `size`, `isEmpty`, `clear`, `toString`, `equals` and `hashCode`, and
`elementCount` where a map has `mappingCount`: the number of elements as a `long`.

### What they do not offer

The primitive maps and sets are tables of their own and not implementations of the `java.util` interfaces, so what
follows is missing on purpose:

- They implement no collection interface of the JDK: not `Map`, `ConcurrentMap`, `Set`, `Collection` or `Iterable`. A
  primitive collection cannot be passed where one of those is expected. They implement the interfaces of the kind
  instead (`ConcurrentIntObjectMap<V>`, `ConcurrentLongSet` and the others, from the module
  `j4work-collections-api`), which declare the same primitive operations ([the
  interfaces](../using/primitive-interfaces.md)). They are `Serializable`, through serial forms as the generic
  collections are: the stream holds the table policy and the entries, and a plain subclass is refused when it is
  written.
- A map has `putAll` and every class has a copy constructor, and both take any implementation of the base interface of
  the kind, not only a class of this library: each mapping or element of the source is put or added one at a time, so a
  copy is not atomic as a whole. The other constructors take a capacity, a table policy, or both.
- Bulk construction and bulk export need no interface of the JDK either. A map is built from two parallel arrays, or
  from a `java.util.Map` of boxes, by a constructor of its own that sizes the table once for the number of entries
  given; `putAll` takes the same two forms and presizes in the same way. A set is built from an array or from a
  `Collection` of boxes, or by the static `of`, and `addAll` takes a `Collection` as well. Each mapping or element is
  entered one at a time, so a concurrent reader sees them arrive one by one, and a null inside a boxed source is
  refused by a `NullPointerException` that names what was null, after the entries before it were entered.
  `keysToArray` and `valuesToArray` of a map each make one weakly consistent walk and return an array of exactly the
  entries that walk met (for an object-valued map, `valuesToArray(into)` follows `Collection.toArray(T[])`). The two
  walks are two, so the arrays are index-aligned only while the map is not modified; `forEach` reads keys with their
  values.
- They have no key, value or entry views (no `keySet`, `values` or `entrySet`). A map is walked with `keyIterator`,
  `valueIterator`, `forEach` and `forEachWhile`, and a set with `iterator`, `forEach` and `forEachWhile`.
  A map also gives its keys as `keyStream` and its values as `valueStream`, a set its elements as `stream`: each is an
  unboxed stream, weakly consistent like the iterators, that splits by ranges of the table when it is made parallel.
  A map also has `stream(mapper)`, a stream of what a function of a key and a value returns for each mapping, with no
  entry object made and, for a primitive value, nothing boxed; the function runs during the terminal operation, outside
  any lock, and a null result is an element.
- The bulk operations of a set (`addAll`, `removeAll`, `retainAll` and `containsAll`) take an array of the element kind
  or any implementation of the set interface (`IntSet`), and no other collection.

## Fields

The twelve generated node classes. A node class has the fields of everything above it, so the table lists only the own
ones, and then what the layouter computes for the current header (12 bytes, 4-byte references) and the compact one (8
bytes): the size, the free bytes after the last field, and the hole inside the object.

| Class | Own fields | Current: size | free tail | hole | Compact: size | free tail | hole |
|-------|-----------|--------------:|----------:|-----:|--------------:|----------:|-----:|
| `IntKeyedNode` | `key` final `int` | 24 | 0 | {{hole
IntKeyedNode current}} | 24 | 4 | 0 |
| `LongKeyedNode` | `key` final `long` | 32 | 0 | {{hole
LongKeyedNode current}} | 24 | 0 | 0 |
| `IntObjectNode<V>` | `value` volatile `V` | 32 | 4 |
0 | 24 | 0 | {{hole IntObjectNode compact}} |
| `IntIntNode` | `value` volatile `int` | 32 | 4 | {{hole
IntIntNode current}} | 24 | 0 | 0 |
| `IntLongNode` | `value` volatile `long` | 32 | 0 | {{hole
IntLongNode current}} | 32 | 0 | 4 |
| `IntDoubleNode` | `value` volatile `double` | 32 | 0 |
0 | 32 | 0 | {{hole IntDoubleNode compact}} |
| `LongObjectNode<V>` | `value` volatile `V` | 32 | 0 |
0 | 32 | 4 | {{hole LongObjectNode compact}} |
| `LongIntNode` | `value` volatile `int` | 32 | 0 | {{hole
LongIntNode current}} | 32 | 4 | 0 |
| `LongLongNode` | `value` volatile `long` | 40 | 0 | {{hole
LongLongNode current}} | 32 | 0 | 0 |
| `LongDoubleNode` | `value` volatile `double` | 40 | 0 |
4 | 32 | 0 | {{hole LongDoubleNode compact}} |
| `IntSetNode` | none | 24 | 0 | 0 |
24 | 4 | 0 |
| `LongSetNode` | none | 32 | 0 | 4 |
24 | 0 | 0 |

`key` is written by the constructor and `value` by the constructor and then by the bin update that replaces it, under
the bin lock, as for a `MapNode` (chapter 02). A node of a value kind is a keyed node and a volatile `value`, nothing
else.

**The holes.** Three are ruled, accepted and pinned per header by `NodeLayoutTest` in `j4work-collections`
([node layout](../contributing/node-layout.md)). `LongKeyedNode` and `LongSetNode` have 4 bytes before `key` under the
current header, and `LongLongNode` and `LongDoubleNode` have the same hole at the same place; `IntLongNode` and
`IntDoubleNode` have 4 bytes before `value` under the compact header. The cause is the same each time: an 8-byte field
must start on an 8-byte boundary, and what precedes it is a header, the 4-byte `hash` and the 4-byte `next`, and, for an
`int` key under the compact header, the key, which ends at an offset that is only 4-aligned. No field of the layer can
fill the gap, since a map node adds nothing else, and HotSpot lays out the fields of a superclass first, so no
reordering is available. An object value is a 4-byte reference and fills the hole, which is why `LongObjectNode` has
none.

**The write results.** A bucket update runs under a lock and must hand its facts to the code that runs after the lock:
whether the key was there, what its value was, the change of the count and how long the chain was. They are local
variables of the operation method, which holds the bucket lock (the shape of
`java.util.concurrent.ConcurrentHashMap.putVal`); the chain classes hold the walks and what is done at the node found,
and each helper returns one primitive, a node or nothing. The count is recorded after the lock is released. Nothing is
allocated for the result of a write, whether or not the JIT inlines anything. A write that has to tell the interfaces
apart has two forms in the base: the plain name returns `boolean` ("the key was in the map before the call", for a
conditional form "the change was made"), and the `...EntryValue` form returns the value and takes the caller's value for
an absent key. Neither allocates. The two forms are generated from one text. The sentinel computes return the value
only. The object-valued bases return the value, null when absent, from every write.

## Invariants

1. A bucket of this layer is always a chain, and the layer never treeifies. The Javadoc of every list bin says it: "The
   update operations of a `IntIntConcurrentHashMap` on one bucket, which is always a chain: this layer never treeifies."
   The collections call `addCount`, not the core's `finishInsertion`, so a chain of any length stays a chain, and the
table
   grows by the count alone. For an `int` key that is safe: `spreadHash` is `(h ^ (h >>> 16))` with the sign bit masked
   away, and the xor-shift is a bijection on 32-bit ints, so at most two distinct `int` keys can ever share a hash (the
   two that differ only in the sign bit of the spread). A chain of more than two nodes therefore comes only from the
   table's length taking the low bits of the hash, which a resize changes, so nine colliding `int` keys cannot persist
   across resizes. For a `long` key the halves of the two keys are folded by `Long.hashCode`, so unboundedly many keys
   can share one hash, and on purpose; the Javadoc of the `long` collections says they are for keys the caller
   controls. Upheld by
   `IntIntListBin` and its siblings, and by the `finish` method of each collection.
2. A key is compared with `==`, and no `equals` or `hashCode` is called on a key. The hash is
   `NodeHash.spreadHash(Integer.hashCode(key))` for an `int` key and `NodeHash.spreadHash(Long.hashCode(key))` for a
   `long` key, which is the spread of the same hash the boxed map computes for an `Integer` or a `Long`, so the same key
   has the same bucket in both. Upheld by `IntKeyedNode.matches` and `LongKeyedNode.matches`.
3. Every compute variant invokes its callback exactly once, under the bin lock, and the callback must not touch the map.
   A callback that adds a mapping to its own bucket is caught, because the last node of the chain grew, and fails with
   `IllegalStateException` ("Recursive update"). Upheld by the list bins, and by `rejectReservation` of the core, which
   the collection calls on the head of a bucket it has locked.
4. `null` never enters a primitive-valued map and a primitive key is never `null`: "absent" is the caller's
   `absentValue` for one call, an empty optional, or a boolean. The object-valued maps reject a `null` value. Upheld by
   the signatures of the collections, and by `IntObjectNode`, whose value is never `null`.
5. The element of a set is the key of its node: `IntSetNode` and `LongSetNode` add no field to `IntKeyedNode` and
   `LongKeyedNode`, and exist so that every payload class says how it copies itself (the copy methods are abstract) and
   the layer has a final class to cast to at its boundary.
6. The `hashCode` of a set is the sum of `Integer.hashCode` (or `Long.hashCode`) of its elements, which is what the
   boxed `Set` returns, and `equals` holds between any two implementations of the set interface with the same
   elements. Upheld by `IntConcurrentHashSet.hashCode` and `equals`.

## Figures

The figure is generated: an `IntIntConcurrentHashMap` made for 32 entries, which has 64 slots and grows at 48, after
nine inserts of keys that are multiples of 64. Their spread hash is the key itself, so all nine land in slot 0.

![A table of 64 slots holding 9 mappings. Slot 0 holds a chain of 9 nodes in next order: key 0 (hash 0, value 0), then key 64 (hash 64, value 1), then key 128 (hash 128, value 2), then key 192 (hash 192, value 3), then key 256 (hash 256, value 4), then key 320 (hash 320, value 5), then key 384 (hash 384, value 6), then key 448 (hash 448, value 7), then key 512 (hash 512, value 8). Empty slots: 1 to 63.](figures/primitive-chain-stays-a-chain.svg)

Slot 0 holds a chain of nine `IntIntNode`s and no tree bin, and the table has still 64 slots. The object map built the
same way treeified this bucket at the ninth colliding key ([chapter 06](06-treeify-and-untreeify.md)); the primitive map
has only appended.

## Life

**Construction.** The first two constructors are the object map's: one without an argument, and one with an
`initialCapacity`. Two more take a `TablePolicy`: the policy alone, and an `initialCapacity` with the policy (the first
table is sized for the capacity at the growth load factor of the policy). All of them call a constructor of the core,
which computes the length of the first table and keeps it in `sizeControl`, and keeps the policy in the field `policy`;
the table is allocated lazily (chapter 04). The policy reaches the collection in three places: the length of the first
table when no capacity was given is the initial table length of the policy (a given capacity wins), the hash of a key is
the spread of its hash code, and the growth threshold is the growth load factor of the policy. The tree thresholds of
the policy are ignored: this collection never makes a tree.

**The first put.** `put` reads `table`, finds it unallocated and calls `initTable`, then reads the slot. An empty slot
takes the new `IntIntNode` by a compare-and-set, with no lock, and the collection reports the change to the count with
`addCount` and `EMPTY_BIN_LENGTH`. A slot with a chain is locked on its first node, which is then re-checked, and the
chain code of `IntIntListBin` walks the chain, either replaces the value or appends a node, and reports what it found in
local variables of `putEntry`. The count is recorded after the lock is released, from those locals (chapters 08 and 14).

**Growth.** When `addCount` finds the count at the threshold, the core resizes. It moves the `IntKeyedNode`s through
`ForwardingNode` exactly as chapter 05 describes for any node, copying them with `copyWithNext`; nothing in this layer
changes for a resize, and a thread that meets a forwarding node in its slot calls `helpTransfer`.

**Iteration.** `keyIterator` is an `IntKeyIterator`, which extends `Traverser` and implements `PrimitiveIterator.OfInt`,
and `valueIterator` is the iterator of the value kind, an `IntIntValueIterator` for an `int` value: each is weakly
consistent as in chapter 11, never throws `ConcurrentModificationException`, cannot remove, and returns the primitive
from the node without boxing it. (The iterator of an object-valued map returns the value, an object, as it is.)

**clear.** `clear` is `clearTable` of the core: every bucket under its lock, the removals recorded in the count (chapter
10).

## Where the reference does it differently

The JDK has no primitive-keyed concurrent map at all: a `ConcurrentHashMap<Integer, V>` boxes every key, and keeps the
box alive in its node. The libraries that do offer primitive maps, fastutil and Eclipse Collections, use open addressing
with key and value arrays and no node per entry. That has no per-entry allocation, but it also has no bin to lock, so
none of their maps is a concurrent map of this shape, with a lock-free read path and a lock per bucket.

This manual draws no measurement. The primitive maps and the primitive sets are measured against the boxed JDK
collections, fastutil, Eclipse Collections and JCTools on the results pages for
[maps](../measurements/experiments/results-2026-11-primitive-maps.md) and
[sets](../measurements/experiments/results-2026-11-primitive-sets.md).

## What this means for the code

- The classes of this layer are generated and the generator is not part of this repository: a change is proposed in the
  generated file (see `CONTRIBUTING.md`) and carried into the generator.
- The nodes, value iterators and list bins are package-private and carry no annotation, because nothing outside the
  package may name them; what the maps and the sets share (key nodes, key iterators) is `public` in
  `chm.internal.primitive` ([package layout](../design/package-layout.md)). The eight bindings
  are the only public types of `chm.primitive.map` and the two sets the only public types of `chm.primitive.set`; the
  bases are public and abstract. The only public instance method a base declares is `policy()`,
  and none of its methods is abstract; `PrimitiveMapBasesShapeTest` fails otherwise.
- The chain code of a collection never calls `finishInsertion`. A change that makes it do so makes this layer treeify,
  which it has no node classes for.
- A callback type is looked for in the JDK first, then in `j4work-function`; a new one is added to that
  module, never a class here. A test of the manual generator fails until this chapter names every public method of the
  ten collections and every one of the 30 interfaces.

## Check yourself

1. Why does `IntIntConcurrentHashMap` have no `get`, and what are its two replacements?
2. Along which two axes are the ten collections named, and what does a set lack that a map has?
3. What happens to a bucket that holds nine colliding keys in this layer, and why is that no hazard for an `int` key?
4. Where are the facts of a write kept between the lock and the count, and what are the two forms of `putEntry`?
5. Which function hashes an `int` key and which a `long` key, and what is compared when a chain is walked?
6. Where is the hole of a `long` key, how many bytes does it have under the current header, and why can it not be
filled?
7. What are the three tiers of the compute family, and which one allocates?
8. What does `toArray(into)` return when `into` is too short, and why is `retainAll` weakly consistent?

Up: [How it works](README.md). Previous: [18 Tuning](18-tuning.md).
