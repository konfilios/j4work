# Published API and stability

Up: [using the library](README.md).

This page says which types of the library are published API, what the stability promise covers and what it leaves
out.

## What is published

Published API is every public member of a public type in an exported package of a library module, together with its
documented behaviour.

| Module | Package | Published types |
|--------|---------|-----------------|
| `j4work-function` | `org.j4work.function` | the functional interfaces over a primitive key and a value |
| `j4work-collections-api` | `org.j4work.collections.primitive.map` | the interfaces of the primitive maps, one per combination of key and value and its concurrent sibling, and for each the sorted interface (`SortedIntIntMap`) and its concurrent sibling (`ConcurrentSortedIntIntMap`) |
| | `org.j4work.collections.primitive.set` | the interfaces of the primitive sets, one per key and its concurrent sibling, and for each the sorted interface (`SortedIntSet`) and its concurrent sibling (`ConcurrentSortedIntSet`) |
| `j4work-collections` | `org.j4work.collections.chm` | `TablePolicy` |
| | `...chm.generic.map` | `ViewlessConcurrentHashMap`, `ConcurrentHashMapKeySetView`, `AbstractConcurrentHashMap`, `AbstractJavaUtilConcurrentHashMap` |
| | `...chm.generic.set` | `ObjectConcurrentHashSet`, `AbstractObjectConcurrentHashSet` |
| | `...chm.primitive` | `PrimitiveCollectors` |
| | `...chm.primitive.map` | `IntObjectConcurrentHashMap`, `IntIntConcurrentHashMap`, `IntLongConcurrentHashMap`, `IntDoubleConcurrentHashMap`, `LongObjectConcurrentHashMap`, `LongIntConcurrentHashMap`, `LongLongConcurrentHashMap`, `LongDoubleConcurrentHashMap`, `AbstractIntObjectConcurrentHashMap`, `AbstractIntIntConcurrentHashMap`, `AbstractIntLongConcurrentHashMap`, `AbstractIntDoubleConcurrentHashMap`, `AbstractLongObjectConcurrentHashMap`, `AbstractLongIntConcurrentHashMap`, `AbstractLongLongConcurrentHashMap`, `AbstractLongDoubleConcurrentHashMap` |
| | `...chm.primitive.set` | `IntConcurrentHashSet`, `LongConcurrentHashSet`, `AbstractIntConcurrentHashSet`, `AbstractLongConcurrentHashSet` |
| | `...skiplist.primitive.map` | `IntObjectConcurrentSkipListMap`, `IntIntConcurrentSkipListMap`, `IntLongConcurrentSkipListMap`, `IntDoubleConcurrentSkipListMap`, `LongObjectConcurrentSkipListMap`, `LongIntConcurrentSkipListMap`, `LongLongConcurrentSkipListMap`, `LongDoubleConcurrentSkipListMap`, `AbstractIntObjectConcurrentSkipListMap`, `AbstractIntIntConcurrentSkipListMap`, `AbstractIntLongConcurrentSkipListMap`, `AbstractIntDoubleConcurrentSkipListMap`, `AbstractLongObjectConcurrentSkipListMap`, `AbstractLongIntConcurrentSkipListMap`, `AbstractLongLongConcurrentSkipListMap`, `AbstractLongDoubleConcurrentSkipListMap`, `IntObjectSkipListCursor`, `IntIntSkipListCursor`, `IntLongSkipListCursor`, `IntDoubleSkipListCursor`, `LongObjectSkipListCursor`, `LongIntSkipListCursor`, `LongLongSkipListCursor`, `LongDoubleSkipListCursor` |
| | `...skiplist.primitive.set` | `IntConcurrentSkipListSet`, `LongConcurrentSkipListSet`, `AbstractIntConcurrentSkipListSet`, `AbstractLongConcurrentSkipListSet`, `IntSkipListCursor`, `LongSkipListCursor` |

A cursor of a skip list is a position within a range of keys that steps over the elements or mappings forwards and
backwards, and in a map replaces the value or removes the mapping it has stepped over. It is reached from a subclass of
a skip list base, through the protected `newElementCursor` of a set base or `newEntryCursor` of a map base; no public
method of a collection or of a view hands one out.

## The Eclipse Collections adapters

The module `j4work-collections-eclipse` (JPMS name
`org.j4work.collections.chm.eclipse`) publishes twelve classes in four exported packages. They are the
[adapters of Eclipse Collections](eclipse-collections-adapters.md); the same promise holds for them as for the types
above: they change only under semantic versioning, and nothing is removed without a deprecation in an earlier release.
The subclassing rule is the same too: subclassing an adapter is allowed and at the subclasser's own risk, protected
members and behaviour under overriding are outside the promise, and the serial form of an adapter is not inherited by a
subclass. The adapters extend published bases of the table above, so no signature of them names a type of an unexported
package, and none names a type of Eclipse Collections' implementation.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.chm.eclipse.generic.map` | `EclipseObjectObjectConcurrentHashMap` |
| `org.j4work.collections.chm.eclipse.generic.set` | `EclipseObjectConcurrentHashSet` |
| `org.j4work.collections.chm.eclipse.primitive.map` | `EclipseIntObjectConcurrentHashMap`, `EclipseIntIntConcurrentHashMap`, `EclipseIntLongConcurrentHashMap`, `EclipseIntDoubleConcurrentHashMap`, `EclipseLongObjectConcurrentHashMap`, `EclipseLongIntConcurrentHashMap`, `EclipseLongLongConcurrentHashMap`, `EclipseLongDoubleConcurrentHashMap` |
| `org.j4work.collections.chm.eclipse.primitive.set` | `EclipseIntConcurrentHashSet`, `EclipseLongConcurrentHashSet` |

## The fastutil adapters

The module `j4work-collections-fastutil` (automatic module name `org.j4work.collections.fastutil`) publishes twenty
classes in two packages. They are the adapters of the concurrent maps and sets to the interfaces of fastutil; the same
promise holds for them as for the types above: they change only under semantic versioning, and nothing is removed
without a deprecation in an earlier release. The subclassing rule is the same too: subclassing an adapter is allowed and
at the subclasser's own risk, protected members and behaviour under overriding are outside the promise, and the serial
form of an adapter is not inherited by a subclass. The adapters extend published bases of the table above. The module
has no module descriptor, so every public type of its jar is reachable, and the twenty-two classes are the only public
types of the jar; no signature of them names a class of fastutil's implementation, only its interfaces and abstract
types.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.chm.fastutil` | `FastutilInt2ObjectConcurrentHashMap`, `FastutilInt2IntConcurrentHashMap`, `FastutilInt2LongConcurrentHashMap`, `FastutilInt2DoubleConcurrentHashMap`, `FastutilLong2ObjectConcurrentHashMap`, `FastutilLong2IntConcurrentHashMap`, `FastutilLong2LongConcurrentHashMap`, `FastutilLong2DoubleConcurrentHashMap`, `FastutilObject2ObjectConcurrentHashMap`, `FastutilIntConcurrentHashSet`, `FastutilLongConcurrentHashSet`, `FastutilObjectConcurrentHashSet` |
| `org.j4work.collections.skiplist.fastutil` | `FastutilIntConcurrentSkipListSet`, `FastutilLongConcurrentSkipListSet`, `FastutilInt2IntConcurrentSkipListMap`, `FastutilInt2LongConcurrentSkipListMap`, `FastutilInt2DoubleConcurrentSkipListMap`, `FastutilLong2IntConcurrentSkipListMap`, `FastutilLong2LongConcurrentSkipListMap`, `FastutilLong2DoubleConcurrentSkipListMap`, `FastutilInt2ObjectConcurrentSkipListMap`, `FastutilLong2ObjectConcurrentSkipListMap` |

## The Jackson 3 module

The module `j4work-collections-jackson3` (JPMS module `org.j4work.collections.jackson3`) publishes one class,
`J4workCollectionsModule`, in one package. The same promise holds for it as for the types above: it changes only under
semantic versioning, and nothing is removed without a deprecation in an earlier release. The serializers, the
deserializers and their providers are package-private, and no signature of the class names a type of this library
that is not published.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.jackson3` | `J4workCollectionsModule` |

## The Eclipse Collections Jackson 3 module

The module `j4work-collections-eclipse-jackson3` (JPMS module `org.j4work.collections.eclipse.jackson3`)
publishes one class, `J4workCollectionsEclipseModule`, in one package. The same promise holds for it: it changes only
under semantic versioning, and nothing is removed without a deprecation in an earlier release. The serializers, the
deserializers and their providers are package-private, and no signature of the class names a type of this library
that is not published.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.eclipse.jackson3` | `J4workCollectionsEclipseModule` |

## The Jackson 2 module

The module `j4work-collections-jackson2` (JPMS module `org.j4work.collections.jackson2`) publishes one class,
`J4workCollectionsModule`, in one package. The same promise holds for it as for the types above: it changes only under
semantic versioning, and nothing is removed without a deprecation in an earlier release. The serializers, the
deserializers and their providers are package-private, and no signature of the class names a type of this library
that is not published.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.jackson2` | `J4workCollectionsModule` |

## The Eclipse Collections Jackson 2 module

The module `j4work-collections-eclipse-jackson2` (JPMS module `org.j4work.collections.eclipse.jackson2`)
publishes one class, `J4workCollectionsEclipseModule`, in one package. The same promise holds for it: it changes only
under semantic versioning, and nothing is removed without a deprecation in an earlier release. The serializers, the
deserializers and their providers are package-private, and no signature of the class names a type of this library
that is not published.

| Package | Published types |
|---------|-----------------|
| `org.j4work.collections.eclipse.jackson2` | `J4workCollectionsEclipseModule` |

## The promise

Published API changes only under semantic versioning. Nothing is removed without a deprecation in an earlier
release.

The interfaces of the library, that is the primitive maps and sets, the collectors and the enhanced streams, and the
functional interfaces, are published for programs to declare and to call. A minor release may add a method to one of
them. A class of another party that implements one of them then has to add the method before it compiles against the
newer release, and that is at the implementer's own risk, as subclassing a published class is. A functional interface,
which has one abstract method and serves as the type of a lambda, never gets a second abstract method.

Nothing in the published tree carries a label for API that is not yet promised. What is not ready to be promised is
not in an exported package.

## Serialized streams

A stream written by a release 1.x is readable by every later release 1.x. The serial forms the collections are written
through (`ConcurrentHashMapSerialForm`, `ObjectConcurrentHashSetSerialForm`, `TablePolicySerialForm` and, for each of
the ten primitive hash maps and sets, a class named after it such as `IntIntConcurrentHashMapSerialForm`, and for the
ten skip lists such as `IntIntConcurrentSkipListMapSerialForm`) are not public classes, but their names and the names of
their fields are part of that promise, because they are what the stream records.

In a GraalVM native image each class of a stream must be registered; [the page on native images](native-image.md) says
what the jars carry and what the application adds.

## Subclassing

Subclassing a published class is allowed and is at the subclasser's own risk: protected members and behaviour under
overriding are outside the stability promise. This holds for every class, the twenty-three public abstract bases
included. The bases are the classes the collections are built on. Those of the hash collections are public so that the
library's own collections, which live in several packages and modules, can extend them; those of the skip lists are
public so that a class in another module can call the operations that a collection and its range view call. The
protected operations of all of them are not part of the stability promise.

Three things a subclass meets; the first two are stated in the Javadoc of the generic maps and the generic set:

- The copy constructors of the generic maps and the generic set call overridable methods, as the JDK's do: the
  maps' call `putAll`, the set's calls `addAll`. An override runs before the fields of the subclass are initialised.
- The generic maps and the generic set, and the primitive maps and sets, are serialized through a proxy that brings
  back the published class, and the proxy is not inherited. A subclass that is to be serializable declares its own
  serial form; otherwise writing it throws `NotSerializableException`, which names the subclass.
- The protected members a subclass of a hash base inherits come from the classes the collections are built on, and the
  signatures of some of them name types of packages the module does not export.

## `final`

A class or a method that a subclasser can meet is `final` only with a recorded reason. Three remain:

| `final` | Reason |
|---------|--------|
| `TablePolicy` | an immutable configuration value: a subclass could break the immutability |
| `ConcurrentHashMapKeySetView` | a permitted subclass of a sealed class, with no constructor a subclass could call |
| `startWithDefaultTableSize()` of the table class | called from constructors: an override would run before the subclass is initialised |

Every other published class is open, and so are the protected operations of the classes they are built on. Whether
opening them costs time was decided by a comparison of the compiled methods and a paired benchmark; the runs are on
the results pages for the [maps](../measurements/experiments/results-2026-11-open-classes-maps.md) and the
[sets](../measurements/experiments/results-2026-11-open-classes-sets.md).

## What is not published

- The packages below `chm.internal`: the table class `ConcurrentHashTable`, its nodes, `BinUpdate`, `Traverser` and the
  bucket machinery. Their types are public where the packages of the module need to see
  each other, the module does not export them.
- The table class of each package that holds hash bases (`GenericMapTable`, `GenericSetTable`, `PrimitiveMapTable`
  and `PrimitiveSetTable`). Each is package-private and sits between `ConcurrentHashTable` and the public bases of its
  package, the shape of `StringBuilder` and `AbstractStringBuilder`.

The bases of the hash collections extend a package-private table class and not a public class of an unexported
package for two reasons. The compiler's `exports` lint rejects a published class that extends a public class of an
unexported package, and a public method declared in such a class cannot be invoked by reflection from another module.
With a package-private superclass the compiler generates a bridge in the published class for every non-final public
method it inherits, and reflection works. A `public final` method would get no bridge, so no public method of a base is
`final`.

The exports are enforced only on the module path. A consumer that puts the jar on the class path can reach every
public class, the internal ones included; nothing there is supported. See
[package layout](../design/package-layout.md).

## The gates

Seven tests of the hash map module hold this page to the code:

- `PublishedApiSurfaceTest`: the exported packages hold exactly the intended public types; no published signature names
  a type of an unexported package or a non-public type (the public and protected members a type declares and the public
  ones it inherits); the direct superclass of a published type is `Object`, another published type or a non-public class
  of its own package; every public field and method of a published type, inherited ones included, is declared by a
  published type or by a type outside the module.
- `PublishedApiReflectionTest`: every public method of a published class is declared by a public class of an
  exported package and can be accessed by reflection; the methods every collection has are invoked.
- `PublishedFinalsTest`: every `final` on the surface a subclasser can meet is listed with its reason, and the list
  holds nothing that no longer exists.
- `TablePolicyPublishedMembersTest`: the public fields and methods of `TablePolicy` are exactly its four settings, their
  defaults and the methods of a value, and the class has no public constructor.
- `PublishedApiPageTest`: the table of this page names exactly the public types of the eight exported packages.
- `PublishedTradeOffsTest`: the Trade-offs block in the Javadoc of a published type has no heading whose text is only
  "n/a"; a class writes the headings that apply to it and leaves the others out.
- `SerialStreamsTest`: the streams recorded with release 1.0, one for each serializable class, are read back with
  their content, class and table policy, and the directory of recorded streams holds exactly the expected files.

The adapter module has its own gates for its section of this page: `EclipsePublishedApiSurfaceTest` and
`EclipsePublishedApiReflectionTest` hold the surface of the twelve adapters as the first two tests above hold the
core's, and `EclipsePublishedApiPageTest` holds the table of the section "The Eclipse Collections adapters" to exactly
the twelve types and the four exported packages.

The fastutil module has the same gates: `FastutilPublishedApiSurfaceTest` and `FastutilPublishedApiReflectionTest` hold
the surface of its twenty-two adapters, `FastutilPublishedFinalsTest` the `final` rule above, and
`FastutilPublishedApiPageTest` holds the table of the section "The fastutil adapters" to exactly the twenty-two types
and the two packages.
