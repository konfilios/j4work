# j4work-collections-chm-eclipse-tests

Up: [modules](../../docs/contributing/modules.md).

This module runs the tests that Eclipse Collections wrote for its own `ConcurrentHashMap` against the object-to-object
adapter `EclipseObjectObjectConcurrentHashMap` of `j4work-collections-eclipse`. Eclipse tests that map with a chain
of abstract JUnit 5 classes (`MapIterableTestCase`, `MutableMapIterableTestCase`, `MutableMapTestCase` and
`ConcurrentHashMapTestCase`); here the chain is compiled unmodified from `upstream/java`, in its original packages, and
one concrete class, `EclipseObjectObjectConcurrentHashMapTest`, supplies the maps. [`UPSTREAM.md`](UPSTREAM.md) records where each
copy comes from and its sha256.
The generic set adapter `EclipseObjectConcurrentHashSet` is tested the same way, with Eclipse's set chain (see "The
generic set" below).

## The rule for overrides

The concrete class overrides an inherited test only where Eclipse's own concrete class `ConcurrentHashMapTest` does, or
`ConcurrentMutableHashMapTest`, the test of Eclipse's concurrent map built on `java.util.concurrent.ConcurrentHashMap`,
which like the adapter rejects null values. The body is the same apart from the name of the class under test, and each
override cites the class and the lines it repeats. Eclipse's concrete class is not copied: it tests Eclipse's class
through its static factories and through operations only that class has. No test is disabled, no assumption is made
and the pom excludes nothing. A test of the chain that fails against the adapter is a finding about the adapter.

The rendered primitive map test classes under `src/test/generated/eclipse` include Eclipse's concrete
`IntObjectHashMapTest` and `LongObjectHashMapTest`. They are present because the abstract object-valued classes name
them, and they run as Eclipse wrote them, against Eclipse's own maps. The same holds for Eclipse's
`IntObjectHashMapValuesTest` and `LongObjectHashMapValuesTest`, which are rendered there for the same reason: the
classes under `src/test/generated/derived` are derived from them, with the package, the name of the map class and one
import changed, to run against the adapters.

The concrete classes for the eight primitive-keyed adapters are rendered from templates by the project's code
generator into `src/test/generated/j4work`; the templates and the generator are not part of the published tree, which
holds the rendered classes: one class per adapter for
the map chain, and one per adapter for each view of the map (`KeySetTest`, `ValuesTest` for the six primitive-valued
adapters, `KeysViewTest`, `KeyValuesViewTest`), extending Eclipse's abstract view test cases. A view class supplies the
factories of Eclipse's concrete test of that view and repeats every test that Eclipse's class overrides, with a comment
naming the template and its lines; an override that Eclipse leaves without `@Test` and that asserts something gets
`@Test` here.

The two adapters of the primitive sets, `EclipseIntConcurrentHashSet` and `EclipseLongConcurrentHashSet`, are tested by
the classes `EclipseIntConcurrentHashSetTest` and `EclipseLongConcurrentHashSetTest`, rendered from one template into
the package `org.j4work.collections.chm.eclipse.tests.primitive.set` of `src/test/generated/j4work`. Each extends
Eclipse's `AbstractIntSetTestCase` (`AbstractLongSetTestCase`), supplies the factories of Eclipse's concrete
`IntHashSetTest` with the adapter, and repeats the one inherited test that class overrides, `newCollection`, with a
comment naming the template and its lines. Of the tests that Eclipse's class adds, those that use only the public
operations of a set (the negative capacity, the slot and collision tests, the zero-to-thirty-one test and
`iterator_remove`) are copied with the adapter in place of `IntHashSet`. The tests that read the private fields of
Eclipse's table (`table`, `zeroToThirtyOne`, `occupiedWithData`, `occupiedWithSentinels`) are not copied, nor is
`classIsNonInstantiable`, which tests Eclipse's factory class and no set at all.

## The generic set

The adapter `EclipseObjectConcurrentHashSet` is tested with the chain of abstract classes that Eclipse's `UnifiedSetTest`
extends: `AbstractMutableSetTestCase`, `AbstractCollectionTestCase` and `AbstractRichIterableTestCase`, with the helper
`ThrowingAppendable`, compiled unmodified from `upstream/java`. The concrete class `EclipseObjectConcurrentHashSetTest`
stands in for `UnifiedSetTest`, which is not copied. It supplies `newWith` as that class does and repeats every
inherited test that `UnifiedSetTest` overrides, and every test that it adds, with the same body, under one change: where
the body builds the set under test through a constructor or static factory of `UnifiedSet`, it uses the member of the
adapter with the same name and parameters; a `UnifiedSet` that is only the value to compare with stays. Each repeated
member cites the lines it repeats. The three tests that need what the adapter does not have (the private table of
`UnifiedSet`, `BatchIterable` and `trimToSize()`) are not repeated, and the class Javadoc names them. Several of the
repeated tests assert the order of the elements inside a collision chain of `UnifiedSet`; they are repeated as written.
Nothing is disabled, no assumption is made and the pom excludes nothing, so a test of the chain that fails against the
adapter is a finding about the adapter.

## The trait suite

Eclipse keeps a second, hand-written suite in its module `unit-tests-java8`: interfaces in `org.eclipse.collections.test`
whose default methods are the tests. It covers the generic map and the generic set; it has no tests for the primitive
maps, the primitive sets or the views of a map. The thirteen interfaces that `MutableMapTestCase` and
`NoDetectOptionalNullTestCase` need, and the ten that `MutableSetTestCase` needs, are compiled unmodified from
`upstream/java/org/eclipse/collections/test`. The concrete class `EclipseObjectObjectConcurrentHashMapTraitTest`
supplies the map. It stands in for Eclipse's `ConcurrentMutableHashMapTest`, whose map, like the adapter, is built on
`java.util.concurrent.ConcurrentHashMap` and rejects null keys and values, and it repeats that class member for member
with the adapter's factory. The concrete class `EclipseObjectConcurrentHashSetTraitTest` supplies the set. It stands in
for Eclipse's `UnifiedSetTest` of that suite, which has one member, `newWith`, repeated here with the adapter's factory.
Like Eclipse's classes, neither overrides a test, and nothing is disabled. The suite needs `hamcrest-library` 1.3,
which the pom declares in test scope.

## The unsigned Eclipse jar

The published `eclipse-collections` jar is signed, and the copies compiled here live in Eclipse's own packages, so
the JVM would refuse the mixed signers of one package. The build therefore unpacks that one jar without its signature
files (`META-INF/*.SF`, `*.RSA`, `*.DSA`, `*.EC`) into `target/eclipse-unsigned` and puts that directory on the test
class path in place of the jar. The class files are the published ones; nothing else of the jar changes.

## Licence

The files under `upstream/` and the concrete test class are made available under the Eclipse Public License v1.0 or the
Eclipse Distribution License v1.0, as Eclipse Collections is: see `upstream/LICENSE-EPL-1.0.txt`,
`upstream/LICENSE-EDL-1.0.txt` and [`upstream/NOTICE.md`](upstream/NOTICE.md).

## Checking the copies

`bin/check-upstream.sh <this directory>` needs no build: it fails if a file under `upstream/` differs from the hash in `UPSTREAM.md`, if
a row names a missing file or if a file has no row. Run it after any change below `upstream/`. The tests run with the
module's own build, for example `./mvnw -pl :j4work-collections-chm-eclipse-tests -am verify` from the repository root.
