# Packages

Up: [contributing](README.md).

Every package of the published tree, by module, with what it holds; a test of the build holds the tables to the source
tree. What is published API and what the stability
promise covers is on [published API and stability](../using/published-api-and-stability.md); the packages of
the hash map module are explained on [package layout](../design/package-layout.md).

## Library

| Module | Package | Holds |
|---|---|---|
| `j4work-collections` | `org.j4work.collections.chm` | `TablePolicy`, the variation points a table is built with. |
| `j4work-collections` | `org.j4work.collections.chm.generic.map` | The generic map `ViewlessConcurrentHashMap`, the key set view, and what only the map uses. |
| `j4work-collections` | `org.j4work.collections.chm.generic.set` | `ObjectConcurrentHashSet` and what only the set uses. |
| `j4work-collections` | `org.j4work.collections.chm.internal.bin` | Not exported. What a bucket holds that the layers share: the control nodes, the tree bin and the list bin update. |
| `j4work-collections` | `org.j4work.collections.chm.internal.collection` | Not exported. `KeySpliterator`, which the map's views and the set share, and `CollectionOps`, the collection algorithms of the views. |
| `j4work-collections` | `org.j4work.collections.chm.internal.primitive` | Not exported. The key nodes and key iterators that the primitive maps and sets share, generated. |
| `j4work-collections` | `org.j4work.collections.chm.internal.table` | Not exported. The shared core: the table class, its nodes, the traverser and the machinery that mutates its state. |
| `j4work-collections` | `org.j4work.collections.chm.primitive` | `PrimitiveCollectors`, the collectors of the primitive maps and sets. |
| `j4work-collections` | `org.j4work.collections.chm.primitive.map` | The eight primitive-keyed maps, generated, with their bases, nodes, list bins and value iterators. |
| `j4work-collections` | `org.j4work.collections.chm.primitive.set` | The two primitive sets, generated, with their bases, nodes and list bins. |
| `j4work-collections` | `org.j4work.collections.skiplist.primitive.map` | The eight concurrent sorted maps with `int` and `long` keys, generated, with their package-private bases, nodes, indexes, iterators and serial forms. |
| `j4work-collections` | `org.j4work.collections.skiplist.primitive.set` | The two concurrent sorted sets, generated, with their package-private bases, nodes, indexes, iterators and serial forms. |
| `j4work-collections-eclipse` | `org.j4work.collections.chm.eclipse.generic.map` | `EclipseObjectObjectConcurrentHashMap`, the generic map as Eclipse Collections' `ConcurrentMutableMap`, with its live wrappers and its serial form. |
| `j4work-collections-eclipse` | `org.j4work.collections.chm.eclipse.generic.set` | `EclipseObjectConcurrentHashSet`, the generic set as Eclipse Collections' `MutableSet` and `Pool`, with its parallel iterable and its serial form. |
| `j4work-collections-eclipse` | `org.j4work.collections.chm.eclipse.internal` | Not exported. The marker of a stored null and the traversals that the adapters of the maps and of the sets share. |
| `j4work-collections-eclipse` | `org.j4work.collections.chm.eclipse.primitive.map` | The eight adapters of the primitive-keyed maps to Eclipse Collections' `Mutable..Map` interfaces, generated, with their views, iterators, live wrappers and serial forms. |
| `j4work-collections-eclipse` | `org.j4work.collections.chm.eclipse.primitive.set` | The two adapters of the primitive sets to Eclipse Collections' `MutableIntSet` and `MutableLongSet`, generated, with their iterators and serial forms. |
| `j4work-collections-eclipse-jackson3` | `org.j4work.collections.eclipse.jackson3` | `J4workCollectionsEclipseModule`, the Jackson 3 module that writes and reads the ten primitive Eclipse Collections adapter classes; the serializers, the deserializers and their providers are package-private. |
| `j4work-collections-eclipse-jackson2` | `org.j4work.collections.eclipse.jackson2` | `J4workCollectionsEclipseModule`, the Jackson 2 module that writes and reads the ten primitive Eclipse Collections adapter classes; the serializers, the deserializers and their providers are package-private. |
| `j4work-collections-fastutil` | `org.j4work.collections.chm.fastutil` | The twelve adapters of the concurrent maps and sets to fastutil's interfaces (`Int2IntMap` and its siblings, `Object2ObjectMap`, `IntSet`, `LongSet`, `ObjectSet`), ten of them generated, with their views, iterators, cursors and serial forms; all the types but the twelve are package-private. |
| `j4work-collections-fastutil` | `org.j4work.collections.skiplist.fastutil` | The ten adapters of the concurrent skip lists: two to fastutil's `IntSortedSet` and `LongSortedSet` and eight to its `Int2IntSortedMap` and siblings, generated, with their range views, iterators, collections and serial forms; all the types but the ten are package-private. |
| `j4work-collections-jackson3` | `org.j4work.collections.jackson3` | `J4workCollectionsModule`, the Jackson 3 module that writes and reads the primitive maps and sets; the serializers, the deserializers and their providers are package-private. |
| `j4work-collections-jackson2` | `org.j4work.collections.jackson2` | `J4workCollectionsModule`, the Jackson 2 module that writes and reads the primitive maps and sets; the serializers, the deserializers and their providers are package-private. |
| `j4work-function` | `org.j4work.function` | The two-argument functional interfaces the JDK lacks, for a primitive key and a value, in the naming scheme of `java.util.function`. |
| `j4work-collections-api` | `org.j4work.collections.primitive.map` | The interfaces of the eight kinds of primitive map (`IntObjectMap<V>`, `LongDoubleMap` and the rest), each in a base and a concurrent form, generated. |
| `j4work-collections-api` | `org.j4work.collections.primitive.set` | The interfaces of the two kinds of primitive set (`IntSet`, `LongSet`), each in a base and a concurrent form, generated. |
| `j4work-collections-api` | `org.j4work.collections.primitive.stream` | The stream types the primitive collections return (`EnhancedIntStream`, `EnhancedLongStream`, `EnhancedDoubleStream`: JDK primitive streams that also accept a collector) and the collector interfaces (`IntCollector<R>` and its siblings), generated; the delegating implementations are package-private. |

## Reference

| Module | Package | Holds |
|---|---|---|
| `j4work-collections-chm-readable` | `org.j4work.collections.chm.readable` | `ObjectObjectConcurrentHashMap`, a readable equivalent of the JDK's `ConcurrentHashMap` on the table of the hash map module, with its serial form: for reading, for tests against the original and for measurement. |
| `j4work-collections-chm-reference` | `org.j4work.collections.reference.chm` | The OpenJDK `ConcurrentHashMap` extracted verbatim: the reference oracle of the tests. |

## Tools

The classes of these modules are the harness's own. They are public so that the build and the other packages of
the harness can use them, and they carry no compatibility promise: they change with the harness.

| Module | Package | Holds |
|---|---|---|
| `j4work-collections-measurement-format` | `org.j4work.collections.measurement.format` | What a measurement and the pages made from it agree on: the row metadata, the segment plan, the schema ids and the readers and writers of the recorded files. |
| `j4work-collections-reports` | `org.j4work.collections.reports` | The shared helper that wraps the prose of the generated pages at the column limit of the documentation. |
| `j4work-collections-reports` | `org.j4work.collections.reports.chart` | The charts: bars, lines and radar charts drawn as SVG from numbers. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cli.cost` | The program that counts the classes, methods and code lines of the readable form of the map and of the modules, and writes the data file of the counts. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cli.readme` | The program that renders the README and its charts from the template and the recorded data files. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cli.results` | The programs that render the paired-results pages and their figures. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cli.spacescorecard` | The programs that render the space scorecard pages and its audits. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cli.timescorecard` | The programs that merge the raw segment files of the time scorecard and render its pages. |
| `j4work-collections-reports` | `org.j4work.collections.reports.cost` | The scopes of the cost counts, the reader of compiled class files, the code-line rule and the writer of the counts. |
| `j4work-collections-reports` | `org.j4work.collections.reports.readme` | The figures and charts of the README, read from the recorded data files, and the render of its template. |
| `j4work-collections-reports` | `org.j4work.collections.reports.results` | The pages of the paired-results tables, rendered from the recorded files. |
| `j4work-collections-reports` | `org.j4work.collections.reports.scorecard.space` | The pages of the space scorecard, rendered from the recorded space file. |
| `j4work-collections-reports` | `org.j4work.collections.reports.scorecard.time` | The pages and charts of the time scorecard, rendered from the recorded time file. |

## Verification

The classes of these modules are the harness's own. They are public so that the build and the other packages of
the harness can use them, and they carry no compatibility promise: they change with the harness.

| Module | Package | Holds |
|---|---|---|
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.paired` | The programs of the paired runs, one main class per benchmark suite. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.paired.engine` | The engine the programs of the paired runs share. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.paired.suite` | The paired suites of the `paired` tool, one class per benchmark suite. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.spacescorecard` | The program that records the space scorecard. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.timescorecard` | The program that records one segment of the time scorecard and the runners of its cells. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.cli.timescorecard.segment` | The runner of one segment of the time scorecard and the runners of its cells. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.footprint` | The footprint measurement: object graphs, layouts, narrowing and the space scorecard run. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.jmh` | The JMH benchmark classes and the helpers they share. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.jmh.map` | The JMH benchmark classes of the map family and their state helpers. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.jmh.scorecard` | The JMH benchmark classes of the time scorecard. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.jmh.set` | The JMH benchmark classes of the set family. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.jmh.sorted` | The JMH benchmark classes of the sorted collections and their state helpers. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.recorder` | The recorders of the time scorecard: tail latency, snapshots, load settling and the companion threads. |
| `j4work-collections-benchmarks` | `org.j4work.collections.benchmarks.subject` | The things that are measured: the rows (the factories that build the containers), the arms and the timed containers. |
| `j4work-collections-concurrency-tests` | `org.j4work.collections.verification.jcstress.chm` | The jcstress tests of the hash map and the set, and the set and the element type that the stored-instance tests of the set share with the Lincheck tests. |
## Notes

### org.j4work.function

The names follow Eclipse Collections and Koloboke: `<Key><Value>Consumer`, `<Key><Value>Predicate` and
`<Key><Value>To<Value>Function`, with `Object` and a type parameter for the object kind (`IntObjectConsumer<V>`,
`IntObjectToObjectFunction<V, R>`). Where the JDK has an interface with the same erased method, ours extends it
(`IntIntToIntFunction extends IntBinaryOperator`), so a lambda typed as ours is usable where JDK code expects the JDK
type; the two arguments are a key and a value and are not interchangeable.

Every type variable declared here has the bound `extends @Nullable Object` (the JSpecify idiom of the annotated JDK),
so the interface itself pins no nullness and a use site states it through the type argument, for example
`IntObjectToObjectFunction<@Nullable V, ? extends @Nullable V>`; a plain `IntObjectConsumer<String>` is a consumer of
non-null strings.

Every interface is generated, for the kinds the shipped collections use; the generator is not part of this repository.
The reasoning is in [primitive API design](../design/primitive-api-design.md).
