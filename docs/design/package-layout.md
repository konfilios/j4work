# Package layout

Up: [design](README.md).

This page describes how the types of `j4work-collections` are divided among packages, what the module exports,
the rule that decides where a type goes, what a collection built on the shared hash table may rely on, and why the
layout has this shape. It is meant for a contributor who adds a type or a package and for a reader who wants to know
why the exported packages are named as they are. The modules of the repository are on
[modules](../contributing/modules.md), and the table of every package with what it holds is on
[packages](../contributing/packages.md).

## What the module exports

The module `org.j4work.collections` exports six packages and nothing else:

- `org.j4work.collections.chm` holds `TablePolicy`, the variation points a table is built with (see
  [variation points](variation-points.md)), and no other type.
- `org.j4work.collections.chm.generic.map` holds `ViewlessConcurrentHashMap`,
  `ConcurrentHashMapKeySetView` and the two public bases `AbstractJavaUtilConcurrentHashMap` and
  `AbstractConcurrentHashMap`.
- `org.j4work.collections.chm.generic.set` holds `ObjectConcurrentHashSet` and its public base
  `AbstractObjectConcurrentHashSet`.
- `org.j4work.collections.chm.primitive` holds `PrimitiveCollectors`, the one class of static factories that collect
  a stream into a primitive set or map, and no other type.
- `org.j4work.collections.chm.primitive.map` holds the eight generated primitive-keyed maps, of which
  `IntObjectConcurrentHashMap` is one, and their eight public bases, of which `AbstractIntObjectConcurrentHashMap` is
  one.
- `org.j4work.collections.chm.primitive.set` holds the two generated primitive sets, `IntConcurrentHashSet` and
  `LongConcurrentHashSet`, and their public bases.

Four packages below `chm.internal` are not exported: `table`, `bin`, `collection` and `primitive`. The module requires
`org.j4work.function` as `transitive`, because the callbacks of the primitive maps come from it and appear
in their signatures, and it requires the annotations of JSpecify as `static
transitive`, because the exported types carry them and javac's `exports` lint wants them readable by whoever reads the
module. The collection algorithms that the views of the map and the set share are in `chm.internal.collection`. The
reference module `j4work-collections-chm-reference` exports only `org.j4work.collections.reference.chm`; it is a test
oracle and not API.

An exported package holds nothing but its API and what only it uses. The public types are the ones listed above; every
other type of an exported package is package-private. In `chm.generic.map` those are the table class of the package, the
views other than the key set view, the iterators and spliterators, the nodes of the map and the bulk-task classes; in
`chm.generic.set` the table class of the package, its nodes, bucket updates and iterator; in the two primitive
packages the table class of the package, the nodes of the collections, list bins and value iterators.

## What the unexported packages hold

`chm.internal.table` holds the shared core, 18 types. The table class `ConcurrentHashTable` is its centre. Seven of the
types are public, because the exported packages extend or name them: `ConcurrentHashTable`, `HashNode`, `ElementNode`,
`KeyedNode`, `TreeNode`, `BinUpdate` and `Traverser`. The other eleven are package-private and are the machinery that
mutates the state of the core: the resize transfer, the size control, the counter cells with their padding and probe,
the contended add, the processor count and the traversal stack.

`chm.internal.bin` holds what a bucket holds that both layers share, 11 types: the control nodes `ForwardingNode`,
`ReservationNode` and `TreeBin`, `TreeBinLockState`, `TreeNodeChain`, `RedBlackBalancing`, `ListBin`, `KeyOrdering`,
`KeyedNodes`, and the two stateless helpers `NodeHash` and `TableAccess`.

`chm.internal.collection` holds `KeySpliterator`, the spliterator over the keys that the views of the map and the set
share. `chm.internal.primitive` holds what the primitive maps and the primitive sets share,
generated: the key nodes `IntKeyedNode` and `LongKeyedNode` and the key iterators `IntKeyIterator` and
`LongKeyIterator`.

## The placement rule

A type goes to the narrowest place that every user of it can reach:

- A type used by the core only is package-private in `chm.internal.table`.
- A type used by one layer only (the generic map, the generic set, the primitive maps or the primitive sets) is
  package-private in the package of that layer, exported or not.
- A type used by more than one package that is not API is `public` in
  `chm.internal.bin`, `chm.internal.collection` or, for what the primitive maps and sets share,
  `chm.internal.primitive`.
- An abstract base that the published collections of one package extend is public in that package and extends a
  package-private table class of the same package, which extends `ConcurrentHashTable`. A published class is never a
  direct subclass of a public class of an unexported package.

Java has no friend packages, so on a type of an unexported package `public` means visible to the other packages of this
module, and the module boundary is the privacy. Every public type of an unexported package carries a Javadoc that starts
with "Internal — not API."; a package-private type needs none. The reason for the last bullet is on [published API and
stability](../using/published-api-and-stability.md): a published class may not extend a public class of an unexported
package, because the `exports` lint rejects it and a public method declared in such a class cannot be invoked by
reflection from another module, while a package-private base in the same exported package works under every lint.

The exports are enforced only on the module path. A consumer that puts the jar on the class path, as the tests and the
JSR166 port of the module do with the module path switched off, sees every public class, the internal ones included.
Nothing in `chm.internal` is supported API, and the segment `internal`, the annotation and the Javadoc line say so.

## What a collection may rely on

A collection is a layer on the shared core. Everything a layer needs from the core is `protected` in
`ConcurrentHashTable` or in one of the types its signatures name: `HashNode`, `ElementNode`, `KeyedNode`, `TreeNode`,
`BinUpdate`, `Traverser` and `TablePolicy`. All of them are in `chm.internal.table`
except `TablePolicy`, which is the one type of the core's surface that is published, in `chm`. The core is in an
unexported package, so its protected surface is not published API; the reading order of the hooks and the reasons for
each are on [shared core by inheritance](shared-core-by-inheritance.md).

The chain of supertypes of the generic map shows how the layers are stacked. `ViewlessConcurrentHashMap` extends
`AbstractJavaUtilConcurrentHashMap`, the `java.util` layer with the `Map` surface, the views, the bulk operations and
the serial form. That class extends `AbstractConcurrentHashMap`, the generic base, which extends the package-private
`GenericMapTable`, which extends `ConcurrentHashTable`. Both bases are public in `chm.generic.map`.
`ObjectObjectConcurrentHashMap`, the readable equivalent of the JDK's class in the module
`j4work-collections-chm-readable`, is a sibling of it on the same layer; it caches its views instead of building them
per call. `ObjectConcurrentHashSet` extends the public `AbstractObjectConcurrentHashSet`, which
extends the package-private `GenericSetTable`, and the primitive collections extend generated public bases in the same
way. `ViewlessConcurrentHashMap` does not extend `java.util.AbstractMap`; the cost and the benefit of that one
difference from the JDK's class are on [shared core by inheritance](shared-core-by-inheritance.md).

## Two axes in the package names

A collection is placed on two axes, and both are in the package name in this order. The first is the kind, `generic` or
`primitive`. A generic collection is type-parameterised and stores references; a primitive collection is specialised
for a key type and, for a map, a value type. The kind decides the API family: the generic map implements
`java.util.concurrent.ConcurrentMap`, while a primitive map does not implement a `java.util` interface (see
[primitive API design](primitive-api-design.md)). The second axis is the collection family, `map` or `set`, which
decides what a node holds and which collections exist.

The kind comes before the collection family because the kind decides more: the API family, the callbacks
(`j4work-function` for the primitive kind, `java.util.function` for the generic one), the node family
(`KeyedNode` against `IntKeyedNode`) and the source (the primitive kind is generated, the generic kind is written).
Two packages that differ only in collection family share more code than two that differ only in kind, so the family
is the inner split. There is no package `chm.generic`, and `chm.primitive` holds the one class of collectors and nothing of the maps or
sets: Java packages do not nest, and a segment that holds no type is a folder, not a package.

The measurement pages use the same two words. "Object keys" and "int keys" name a key kind, a property of a
measurement ([measurement presentation](../contributing/measurement-presentation.md)), while generic and primitive
name the kind of an implementation, so a row of an "int keys" page is "generic, boxed" or "primitive".

## Alternatives that were weighed

- **The core exported from `chm`.** It was not chosen because only the collections and `TablePolicy` are published,
  and a core in an exported package would make its whole protected surface part of the published API. With the core
  and its types in `chm.internal.table`, that surface is not API.
- **Public abstract bases in an unexported package.** They were not chosen because a published class may not extend a
  public class of an unexported package (see the placement rule).
- **The kind first at the root** (`collections.generic.chm.map`, `collections.primitive.chm.map`). It was not chosen
  because it makes the kind the top-level split and the structure the second, which matches the API families but not
  the code: the two kinds of one structure share a core, a module and a build, and the two structures of one kind
  share only an interface. The module boundary is the structure, so the package root is too.
- **One package per kind, with no split by collection family** (`chm.generic` and `chm.primitive`). It was not chosen
  because one package then holds the maps and the sets together, mostly package-private, with no way to say which
  type belongs to which family.
- **A rule by the number of users of a type, and a package of its own for the bulk tasks.** It was not chosen because
  it forced the nodes of the map into `chm.internal.bin`, away from the one layer that uses them; the placement rule
  keeps the bulk tasks and the nodes of the map in `chm.generic.map`.

## What this means for the code

A new class is package-private in the one exported package that uses it, and it is `public` in `chm.internal.*` only
when two packages need it. A new type goes to the package its kind and collection family name; when two families of
one kind need it, it goes to `chm.internal.primitive`, and when both kinds need it, to `chm.internal.bin` or
`chm.internal.collection`. Exporting a package is a decision that changes the published API, and an internal type
becomes API one type at a time (see [published API and stability](../using/published-api-and-stability.md)). A type of
an unexported package is never named in the signature of an exported type, because `-Xlint:exports` is on with
`-Werror` and stops the build.

Further reading: the arguments for building the layers on the core by inheritance are on
[shared core by inheritance](shared-core-by-inheritance.md), and the package boundary is also treated on
[un-nesting and the package boundary](un-nesting-and-package-boundary.md).
