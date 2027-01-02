# Modules

Up: [contributing](README.md).

This page lists the Maven modules of the repository, says what each is for and what it depends on, and is meant for
anyone who has to find where a piece of the project lives. The modules sit in directories by role: `function/` holds
the functional interfaces, `collections/core/` and `collections/adapters/` hold what a user of the collections depends
on, `collections/serialization/` holds the serializers for Jackson, `collections/reference/` holds the oracle the
library is tested against, `collections/verification/` holds the harnesses that prove and measure the library, and
`tools/` holds the generators of the documentation, and `bom/` holds the bill of materials. Only the types of the
exported packages of the modules of `function/` and `collections/` are published API; the rules are on
[published API and stability](../using/published-api-and-stability.md).

Beside the module directories, the top level holds `bin/`, the scripts of the build and of the measurements; `data/`,
the recorded measurement data that the measurement pages are rendered from, with no code; `checkstyle/`, the Checkstyle
configuration of the build; and `docs/`, the documentation.

## The library

| Module | What it is for | Depends on |
|--------|----------------|------------|
| `j4work-function` | The two-argument functional interfaces the JDK lacks, over a primitive key and a value (`IntObjectConsumer<V>`, `LongLongToLongFunction`, `IntDoublePredicate` and the rest), in the naming scheme of `java.util.function`; generated. JPMS module and package `org.j4work.function`. | JSpecify |
| `j4work-collections-api` | The interfaces of the primitive maps and sets: `IntObjectMap<V>`, `LongDoubleMap`, `IntSet` and the rest, each with a concurrent sibling (`ConcurrentIntObjectMap<V>`) that declares no method and states the guarantees for use by several threads; generated. JPMS module `org.j4work.collections.api`, which exports its `map` and `set` packages. | `j4work-function`, JSpecify |
| `j4work-collections` | The concurrent hash maps and sets: `ViewlessConcurrentHashMap`, `ObjectConcurrentHashSet`, the eight primitive-keyed maps and the two primitive sets, all on one shared hash table core in an unexported package. JPMS module `org.j4work.collections`, which exports `org.j4work.collections.chm` and its `generic.map`, `generic.set`, `primitive.map` and `primitive.set` packages. Its tests hold the JSR166 port that runs the map against the JDK class and the extraction. | `j4work-function`, JSpecify; in tests the reference module, JUnit and JOL |
| `j4work-collections-eclipse` | The Eclipse Collections adapters: the concurrent maps and sets as `MutableMap`, `MutableSet` and the primitive `Mutable..Map` and `Mutable..Set` interfaces of Eclipse Collections; built and tested against Eclipse Collections 13.0.0. JPMS module `org.j4work.collections.eclipse`, which exports its `generic.map`, `generic.set`, `primitive.map` and `primitive.set` packages. | `j4work-collections`, Eclipse Collections (API and implementation), JSpecify; in tests JUnit 5 |
| `j4work-collections-fastutil` | The fastutil adapters: the concurrent primitive maps (keys int and long, values int, long, double and object), the generic map, the three hash sets, the two sorted sets of `int` and `long` elements and the eight sorted maps (keys int and long, values int, long, double and object) as the interfaces of fastutil (`Int2IntMap` and its siblings, `Object2ObjectMap`, `IntSet`, `LongSet`, `ObjectSet`, `IntSortedSet`, `LongSortedSet`, `Int2IntSortedMap` and its siblings); compiled against `fastutil-core`. Automatic module name `org.j4work.collections.fastutil` and no module descriptor, so that it works beside either fastutil jar; its packages are `org.j4work.collections.chm.fastutil` and `org.j4work.collections.skiplist.fastutil`. | `j4work-collections`, `fastutil-core`, JSpecify; in tests JUnit 5 |
| `j4work-collections-eclipse-jackson3` | The module for Jackson 3 that writes and reads the ten primitive Eclipse Collections adapter classes (the maps with keys int and long and values int, long, double and object, and the two primitive sets) as JSON, without boxing: `J4workCollectionsEclipseModule`. It does not depend on Jackson's own Eclipse module and may be registered beside it. JPMS module `org.j4work.collections.eclipse.jackson3`, which exports its one package of the same name; the module is also found by `findAndAddModules()` through a service declaration. | `j4work-collections-eclipse`, `jackson-databind` 3.3.0, JSpecify; in tests JUnit 5, Eclipse Collections and Jackson's Eclipse module |
| `j4work-collections-eclipse-jackson2` | The module for Jackson 2 that writes and reads the ten primitive Eclipse Collections adapter classes (the maps with keys int and long and values int, long, double and object, and the two primitive sets) as JSON, without boxing: `J4workCollectionsEclipseModule`. It does not depend on Jackson's own Eclipse module and may be registered beside it. JPMS module `org.j4work.collections.eclipse.jackson2`, which exports its one package of the same name; the module is also found by `findAndAddModules()` through a service declaration. | `j4work-collections-eclipse`, `jackson-databind` 2.21.9, JSpecify; in tests JUnit 5, Eclipse Collections and Jackson's Eclipse module |
| `j4work-collections-jackson3` | The module for Jackson 3: `J4workCollectionsModule` writes and reads the concurrent primitive maps (keys int and long, values int, long, double and object) as JSON objects and the primitive sets as JSON arrays, without boxing; the generic map and set are left to Jackson's own handling of `Map` and `Set`. JPMS module `org.j4work.collections.jackson3`, which exports its one package of the same name; the module is also found by `findAndAddModules()` through a service declaration. | `j4work-collections`, `jackson-databind` 3.3.0, JSpecify; in tests JUnit 5 |
| `j4work-collections-jackson2` | The module for Jackson 2: `J4workCollectionsModule` writes and reads the concurrent primitive maps (keys int and long, values int, long, double and object) as JSON objects and the primitive sets as JSON arrays, without boxing; the generic map and set are left to Jackson's own handling of `Map` and `Set`. JPMS module `org.j4work.collections.jackson2`, which exports its one package of the same name; the module is also found by `findAndAddModules()` through a service declaration. | `j4work-collections`, `jackson-databind` 2.21.9, JSpecify; in tests JUnit 5 |

The packages of the library modules are listed on [packages](packages.md), and how the packages of
`j4work-collections` divide into exported and unexported ones is explained on
[package layout](../design/package-layout.md).

## The bill of materials

| Module | What it is for | Depends on |
|--------|----------------|------------|
| `j4work-bom` | The bill of materials `org.j4work:j4work-bom`: it manages the version of each of the nine published jars at the version of the release, for import into `dependencyManagement`. It has no parent and no sources, so that it passes on nothing of the dependency management of the build; it is signed and enters the Maven Central bundle through its own profile `release`. It lives in `bom/`. | nothing |

## The reference

| Module | What it is for | Depends on |
|--------|----------------|------------|
| `j4work-collections-chm-readable` | A readable equivalent of the JDK's `ConcurrentHashMap` on the table of `j4work-collections`: package `org.j4work.collections.chm.readable`, JPMS module `org.j4work.collections.chm.readable`. It offers nothing the JDK's class does not and is not published to Maven Central; it exists to be read, to be tested against the original and to be measured against it. | `j4work-collections`, JSpecify; in tests JUnit 5 |
| `j4work-collections-chm-reference` | The OpenJDK `ConcurrentHashMap` extracted verbatim so that it runs outside `java.base`: package `org.j4work.collections.reference.chm`, JPMS module of the same name. It is a test oracle and not API, and it is never refactored. It carries the upstream copy, `UPSTREAM.md` and `LOCAL-MODIFICATIONS.md`; the design is on [reference oracle and local modifications](../design/reference-oracle-and-local-modifications.md). | nothing at compile time |

## Verification and measurement

| Module | What it is for | Depends on |
|--------|----------------|------------|
| `j4work-collections-concurrency-tests` | The Lincheck and jcstress tests, with fixtures that prove the tools can fail. | `j4work-collections`, `-chm-reference`, jcstress; in tests `j4work-collections-eclipse`, Lincheck and JUnit |
| `j4work-collections-chm-eclipse-tests` | Eclipse Collections' own tests of its maps and sets, copied unmodified and run against the adapters; see its [README](../../collections/verification/j4work-collections-chm-eclipse-tests/README.md). | `j4work-collections-eclipse`, Eclipse Collections (API, implementation and testutils), JUnit 5, Hamcrest |
| `j4work-collections-chm-fastutil-tests` | fastutil's own parameterised tests of its int-keyed maps, copied unmodified and run against the adapters; see its [README](../../collections/verification/j4work-collections-chm-fastutil-tests/README.md). | `j4work-collections-fastutil`, `fastutil-core`, JUnit 5 with the vintage engine |
| `j4work-collections-native-tests` | Tests that run on the JVM in every build and, in the profile `native`, as code compiled by GraalVM native-image: a round trip through Java serialization of every class a user can obtain, the streams recorded with release 1.0, and the parts of the collections that depend on the run time; see its [README](../../collections/verification/j4work-collections-native-tests/README.md). | the library modules, Eclipse Collections, `fastutil-core`, JUnit 5 |
| `j4work-collections-benchmarks` | The JMH benchmarks and the JOL footprint measurement, which write the recorded measurement files, and the command-line tools that measure (see [scripts](scripts.md)). It builds one self-contained benchmarks jar. | `j4work-collections-measurement-format`, `j4work-collections`, `j4work-collections-eclipse`, `-chm-reference`, JMH, JOL, fastutil, Eclipse Collections, JCTools, the Scala library |

The `pretask` benchmark arm, `j4work-collections` as it was before the shared core was extracted, lives in the
internal area of the working repository and is not built from this tree.

## The tools

| Module | What it is for | Depends on |
|--------|----------------|------------|
| `j4work-collections-measurement-format` | What a measurement and the pages made from it agree on: the row metadata, the segment plan, the schema ids and the readers and writers of the recorded files. | the JDK only |
| `j4work-collections-reports` | The generators of the evaluation pages, tables and charts and of the benchmark results pages. They read the recorded files and measure nothing. | `j4work-collections-measurement-format` only |

## Licences

`j4work-collections`, `j4work-collections-chm-readable` and `j4work-collections-chm-reference` are licensed under
the GNU General Public License version 2 with the Classpath Exception, because they derive from OpenJDK; their licence
files are in the module directories. Every other module is under the Apache License 2.0. The licence of a contribution
is explained on
[contributing](../../CONTRIBUTING.md).
