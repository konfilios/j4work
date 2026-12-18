# Eclipse Collections adapters

Up: [design](README.md).

This page explains why the twelve classes of `j4work-collections-eclipse` look the way they do. What they offer and
how they differ from Eclipse's own classes is on the [page for users](../using/eclipse-collections-adapters.md); here
are the reasons. Each section is one decision, and each decision is a consequence of one aim: a program written against
Eclipse Collections gets this library's tables with no object in between and no promise of Eclipse's that is quietly
weaker.

## Subclasses of the published bases, not wrappers

A wrapper holds a map of this library and forwards each call. It costs an object per collection and a call per
operation, and it has a second identity: the wrapper and the map it wraps are two objects, so a program can hold the one
and lose track of the other. An adapter is the map. It extends the published base of its shape and implements the
Eclipse interface, declares no field of its own and forwards to nothing; each of its methods is the call of one
operation of the base followed by the conversion of the outcome to what the Eclipse interface returns.

The adapters cannot extend the public class of the same shape, for example `IntIntConcurrentHashMap`, and implement the
Eclipse interface as well, because the two disagree on methods of the same name and parameters. Eclipse's `remove(int)`
of a primitive map returns nothing and the library's returns whether the key was present; `put`, `putIfAbsent` and
`replace` differ in the same way. A class cannot declare both. The collections are therefore built in two layers, as
[shared core by inheritance](shared-core-by-inheritance.md) describes for the table: an abstract base that owns the
table and implements no collection interface, with its operations protected and named after the entry they act on, and a
binding per interface that adds the public methods of that interface. The library's own class and the Eclipse adapter
are two bindings of one base. The bases are published, in exported packages, and open to subclassing at the subclasser's
own risk, as every published class is; the [published API page](../using/published-api-and-stability.md) says what that
covers.

## No type of Eclipse's implementation in a signature

Eclipse Collections has an API jar, whose interfaces the adapters implement, and an implementation jar, whose classes
the adapters use inside: Eclipse's synchronized and read-only wrappers, its lazy adapters, its tuples and the
collections that a copy is built in. The module requires the API transitively, because a user must be able to name the
interfaces that a class implements, and requires the implementation without `transitive`. The consequence is a rule that
a test of the module holds: no public or protected signature names a type of the implementation, and none names a type
of a package that the module does not export. Everything the adapters return is an interface of the API or a class of
the module.

The rule decides what is not offered. `BatchIterable`, which `UnifiedSet` implements, lives in the implementation, so
the generic set does not implement it; it offers a parallel iterable of its own whose batches are cut from the
spliterator of the table.

## The stored null

The table of this library holds no null: one lookup could not otherwise tell an absent key from a null value. Eclipse's
object-valued maps and `UnifiedSet` do hold nulls, and a program that moves to an adapter must not lose them. An adapter
that carries a null therefore stores one marker object in its place, and every way out of the collection turns the
marker back into null: results, the arguments of the functions a caller passes, iterators, views, copies, the comparison
with another collection and the serial form. The marker is never visible to the caller. Its hash code is 0 and its text
is `null`, which are what Eclipse's collections give a null, so the hash code and the text that the base computes over
the stored forms come out as Eclipse's.

Because the table holds either a value or the marker, an adapter with object values extends the base at the value type
`Object`, and one method of the module turns a stored form back into the caller's own type. That is the only place where
the module needs a cast and a suppression of the null checker, and the published signatures stay exact: the type
parameter is `V extends @Nullable Object`, so a user chooses whether null values are allowed, and a result that is null
only because a key is absent is declared nullable. See [nullness contracts](nullness-contracts.md). The generic map
carries no null at all: it rejects a null key, a null value and a function that returns null, as the map of this library
does, where Eclipse's own `ConcurrentHashMap` stores a null value. That is a difference the user page lists.

## Live views and copies

A rule decides every case: an operation returns a live view where Eclipse's own class returns a view that follows the
collection, and a copy where Eclipse's class returns an eager collection.

The live ones are `keySet()` and `values()`, which are classes of the library that read the table, and the lazy views
`asLazy`, `keysView`, `valuesView` and `keyValuesView`, which are Eclipse's lazy adapters over the collection: each
traversal walks the table again and is weakly consistent, as every traversal of the library's tables is. The copies are
what Eclipse builds through a factory: `select` and `reject`, the bags, lists, sets, partitions and multimaps,
`flipUniqueValues`, `toImmutable` and the rest. A copy is filled by one weakly consistent traversal. It is private to
the caller, and it is not a snapshot: a traversal under concurrent writes shows a mix of states, so a copy can hold
pairs that the map never held together, and `flipUniqueValues` can miss or invent a duplicate value. `toImmutable` is a
copy for the same reason: Eclipse's factory reads the size and then the entries, which is not safe against writers, so
the read-only and synchronized wrappers of the adapters copy first. Each is a small class of the module over Eclipse's
own wrapper that overrides that one method. A wrapper excludes only the callers of the wrapper, and an adapter is safe
without one.

A copy that a method of the generic map or the generic set returns as the same kind (`select` with two arguments,
`collect`, `union`, `zip` and others) is an adapter with the table policy of the original. A copy of a primitive
collection is a collection that Eclipse builds, so it is not thread safe and the user decides whether to share it.

## Atomicity: one operation of the base per method

An Eclipse method that has an operation of the base for it calls that operation and nothing else, so it has the
guarantee of the operation: `add` and `remove` of a set, `put`, `addToValue`, `getIfAbsentPut` and `updateValue` of a
map, `get`, `put` and `removeFromPool` of the pool form of the generic set. The operations that return more than one
fact in the interfaces of other frameworks come in three forms in the base (a boolean, the value with a default for an
absent key, and a record with both), so that the adapter needs no second lookup to answer. The defaults of the
`ConcurrentMap` interface (`computeIfAbsent`, `computeIfPresent`, `compute` and `replaceAll`) are served by the atomic
methods of the base of the generic map, not by retry loops. The methods of Eclipse that are naturally many steps
(`putAll`, `removeAll`, `retainAll`, `removeIf`, the `with` and `without` forms) are implemented as a sequence of atomic
steps and say that the whole is not atomic. A function that a caller passes to an atomic method runs under the lock of
the bucket, so it must not write the map: the same rule as the functions of the library's own compute methods.

## The serial forms

An adapter is `Serializable` and not `Externalizable`. Eclipse's classes write themselves in forms of their own, and
this library's tables have a different layout, so the two cannot read each other's streams. Each adapter is written
through a proxy class of its own that records the table policy and the entries, so that a collection read back has the
policy it was written with. The proxy of a map with object values writes a stored null as a real null and never writes
the marker. The proxy is not inherited: a subclass that is to be serializable declares its own, otherwise writing it
throws `NotSerializableException`. The key set of a primitive map is written as a copy of its keys, a set that does not
follow the map, as Eclipse's own key set is.

## Equality with Eclipse's own collections

Eclipse defines equality for each of its interfaces, and a program that compares a collection of one library with one of
another needs the answer to be the same from both sides. An adapter has the equality and the hash code of the Eclipse
interface that it implements: a primitive map equals every map of the same Eclipse interface with the same entries, and
the hash code is Eclipse's, in which a null value counts as 0; the generic map and the generic set have the equality of
`java.util.Map` and `java.util.Set`, which is also Eclipse's. The library's own class of the same shape does not
implement the Eclipse interface, so it is not equal to the adapter, and the adapter is not equal to it: that keeps
equality symmetric. A comparison between two adapters takes a fast path through the entries of the base.

How the adapters are written and read as JSON, and why that needs an artifact of its own, is on the [Jackson support
page](jackson-support.md).
