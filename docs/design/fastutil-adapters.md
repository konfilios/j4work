# fastutil adapters

Up: [design](README.md).

This page explains why the twelve classes of `j4work-collections-fastutil` look the way they do. What they offer and
how they differ from fastutil's own classes is on the [page for users](../using/fastutil-adapters.md); here are the
reasons. Each section is one decision, and each decision is a consequence of one aim: a program written against fastutil
gets this library's tables with no object in between and no promise of fastutil's that is quietly weaker. The decisions
are those of the [Eclipse Collections adapters](eclipse-collections-adapters.md), applied to a different interface
family; where the two modules differ, the section says so.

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

## One package and no module descriptor

The Eclipse module spreads its classes over four packages that it exports, and it has a module descriptor. The fastutil
module has one package, `org.j4work.collections.chm.fastutil`, and no descriptor, only the automatic module name
`org.j4work.collections.fastutil` in its manifest. The reason is how fastutil is published: as two jars,
`fastutil-core` and `fastutil`, with two module names and the same packages. A descriptor would have to name one of
them, which would shut out every module-path user of the other. A jar with only a name reads whichever of the two is
there, and the module depends on `fastutil-core`, which holds every type the twelve classes need.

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

## How the adapters are checked

The adapters for `Int2IntMap` and `Int2ObjectMap` run fastutil's own generic tests of those interfaces, copied
unmodified at fastutil's tag 8.5.19, with every capability of the test switched on, so that a failure is a finding about
the adapter and not something the binding hides. fastutil has no such test for the other kinds, so each of the twelve
classes has a differential test that makes the same random sequence of calls on the adapter and on fastutil's own class
and compares the results and the state of both. See the [tests
module](../../collections/verification/j4work-collections-chm-fastutil-tests/README.md).

How the adapters are written and read as JSON, and why that needs no artifact, is on the [Jackson support
page](jackson-support.md).
