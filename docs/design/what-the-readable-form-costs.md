# What the readable form costs

Up: [design](README.md).

This page answers one question: what the library's form of the generic map costs against
`java.util.concurrent.ConcurrentHashMap`, and why that cost is paid. The cost is measured in classes, methods and lines
of code, not in time or memory; those are on the [measurement pages](../measurements/README.md). The counts of every
scope are on the generated page [counts of the readable form](readable-form-counts.md), which `bin/cost-counts.sh`
writes from `data/cost/cost-counts.json`. This page quotes only the few numbers its argument needs, and a test of the
repository fails when one of them differs from the data file.

## The counts

The JDK's class and its nested types are 55 classes and 242 methods in 4,291 code lines. The generic map of this
library, taken as the four scopes `generic-map`, `table`, `bin` and `shared` of the counts page, is 91 classes and 613
methods in 7,177 code lines. That is 1.7 times the code lines and 2.5 times the methods. The `shared` scope also serves
the set, so the figure for the map alone is a little lower than it reads. The generic map counted here is
`ViewlessConcurrentHashMap`; the readable equivalent with cached views, `ObjectObjectConcurrentHashMap` of the module
`j4work-collections-chm-readable`, is one more class on the same bases and is not in these scopes.

The counting rules are on the counts page: constructors have a column of their own, and nothing the compiler made is
counted. The command `bin/cost-counts.sh` repeats the count. A change of the library moves the exact figures; the
argument rests on the ratios.

## Where the extra methods of the generic map are

There are three reasons, and the data does not split the difference between them, so none of them carries a number.

The JDK's source is one file in which more than fifty nested types sit inside `ConcurrentHashMap`. Here every type is a file of its
own ([un-nesting and the package boundary](un-nesting-and-package-boundary.md)), and the logic of the table is cut
into named classes (`ConcurrentHashTable`, `ResizeTransfer`, `Traverser`, `SizeControl`, `CounterCells`, `TreeBin` and
`RedBlackBalancing`) so that no method exceeds the complexity caps of the [readability
rules](../contributing/readability-rules.md). The worst methods of the JDK's source reach a cyclomatic complexity of
39 and a length of 133 lines; here no method is longer than 60 lines or more complex than 10, so what was one method
is several, each with a name, and the count of methods grows with the number of names.

The second reason is the protected layer of `AbstractConcurrentHashMap`. It offers more operations than any one map
interface has methods, so that the adapters for [Eclipse Collections](eclipse-collections-adapters.md) and for
[fastutil](fastutil-adapters.md) can be subclasses of the map, with one-line methods, and not wrappers that hold a map
and forward to it. The operations exist once, in the base, and not once in each binding.

The third is a second map class, `ViewlessConcurrentHashMap`. It is the same map without the three fields that cache
its views, which makes the map object smaller by those references. It is for a program that holds a very large number
of small maps and asks for a view rarely; the other map keeps the cached views for a program that asks for them in a
hot loop. Both sit on the same layer, so the second class adds little code, but it is a class with its own constructors.

## What the primitive collections add

Eight primitive maps and two primitive sets are generated from templates, one class for each combination of key type
and value type, so their classes and methods multiply by construction: the primitive maps and sets are 76 classes. A
maintainer edits the templates; the generated classes are in the published tree and the templates are not.

## Why the Eclipse module is the largest

The Eclipse module declares 1,868 public methods, more than any other module. They are the methods that the mutable
interfaces of Eclipse Collections ask for, most of them a short binding to an operation of the base, and an adapter
that offered less would not be a drop-in for code written against those interfaces.

## The protected surface

The classes of the chm module declare 387 protected methods. Subclassing a published class is allowed, at the
subclasser's own risk: a protected member and the behaviour of an overriding method carry no promise of stability (see
[published API and stability](../using/published-api-and-stability.md)). The members are protected and not
package-private because the adapters are subclasses that live in other modules, and a package-private member could not
be reached from there.

## What was left out, and why

**The map is not an `AbstractMap`.** The table has to be the superclass, so that its seven fields sit in the map object
itself, and Java has single inheritance. `AbstractMap` contributes nothing to a concurrent map, since every method it
offers is overridden, and leaving it out makes an empty map 8 bytes smaller than the JDK's, 56 against 64
([shared core by inheritance](shared-core-by-inheritance.md)). The cost is that `map instanceof AbstractMap` is false.

**The generic base has no "for each while" and no comparison of its entries with another map's.** No binding of the
library uses them on the generic side, so the base does not carry them. The primitive-valued bases declare both,
because the primitive maps and their adapters call them.

**The primitive-valued bases return a value only from the unconditional writes.** The remove and the replace that take
no expected value come in a form that returns the previous value, because that value is news to the caller. The
conditional forms, by key and expected value, return a boolean only: when such a write succeeds, the value it replaced
is the one the caller passed in.

**The adapters' iterators, entries and cursors are classes of their own.** The library has no nested classes, not even
in an adapter, so that every type has a name, a place in the tree and its own documentation. An iterator of an adapter
is a file one can read on its own.

**There is no single-threaded primitive map or set, and no port of `HashMap` or `HashSet` to primitives.** A port of the
JDK's `HashMap` keeps a node per entry, as this library's concurrent maps do. In the concurrent map the node is what
makes lock-free reads and per-bin locking possible, and it costs 40 bytes per entry for an `int` key and an `int` value.
Without concurrency the node buys nothing. [Fastutil's](../measurements/scorecard/space/maps/int-keys-int-values.md)
`Int2IntOpenHashMap` and Eclipse Collections' `IntIntHashMap` store keys and values in flat arrays at 16 bytes per
entry in the same measurement, so single-threaded code is better served by those libraries, as the
[README](../../README.md) recommends.

## Next

What a user has to know when moving from the JDK's class to `ViewlessConcurrentHashMap` is a short list on [how it
differs from
`ConcurrentHashMap`](../using/choosing-a-class.md#how-viewlessconcurrenthashmap-differs-from-javautilconcurrentconcurrenthashmap).
