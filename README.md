# j4work

[![Build](https://github.com/konfilios/j4work/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/konfilios/j4work/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/org.j4work.collections/j4work-collections)](https://central.sonatype.com/artifact/org.j4work.collections/j4work-collections)
[![Javadoc](https://javadoc.io/badge2/org.j4work.collections/j4work-collections/javadoc.svg)](https://javadoc.io/doc/org.j4work.collections/j4work-collections)
[![Licence](https://img.shields.io/badge/licence-Apache--2.0%20and%20GPL--2.0%20with%20Classpath%20Exception-blue)](#licence)

Java libraries for programs that care about throughput and memory, released together under one version. The
repository holds two families. **collections** (`org.j4work.collections`) is the concurrent hash maps and sets
described on this page. **function** (`org.j4work.function`) is the functional interfaces they are written
against, a jar of its own that other code can use without the collections.

Concurrent hash maps and sets for Java with a low memory footprint: primitive-keyed (`int`, `long`) concurrent maps and
sets without boxing, a concurrent `Set` that is not a map in disguise, and a `ConcurrentMap` that stays small when a
program has very many of them. Same concurrency design as `java.util.concurrent.ConcurrentHashMap` (lock-free reads, a
lock per bucket on writes, concurrent resize), held to the JDK's own tests of that class.

- **Primitive keys and values, concurrent, no boxing.** A `long`-to-`long` map takes 48 B per entry against 88 B for
  the JDK map with boxed keys and values (0.55×); an `int`-to-`int` map 40 B against 72 B (0.56×).
- **A concurrent set that is its own hash table.** `ObjectConcurrentHashSet` is a `java.util.Set`: 48 B empty against
  104 B for `ConcurrentHashMap.newKeySet()` (0.46×), and 48 B per element against 56 B (0.86×) at a million Integer elements, keys included.
- **Small containers that stay small.** For programs with very many maps or sets that hold few entries: an empty map of
  48 B instead of 64 B (0.75×), and a table sized for the entries it holds (200 B for a map with one entry, against
  272 B with the JDK's default table, 0.74×; `new ConcurrentHashMap<>(1)` gives the JDK map 216 B).
- **Nothing that the JDK already gives you.** The jars hold no second `ConcurrentHashMap`. For a plain concurrent map
  with object keys, use the JDK's. The repository does hold a readable equivalent of it,
  `ObjectObjectConcurrentHashMap`, in a module of its own that is not among the published jars: it has exactly the
  memory of the JDK map and close to its time (chart below), and it exists to be read, to be tested against the
  original and to be measured against it.

## Getting started

The library needs Java 17 or newer. Besides its own jars it brings only the annotations jar of JSpecify, which Maven
resolves by itself. It is on Maven Central, and the
dependency is

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections</artifactId>
  <version>1.3.0</version>
</dependency>
```

or, with Gradle,

```kotlin
implementation("org.j4work.collections:j4work-collections:1.3.0")
```

It brings the interfaces of the primitive maps and sets (`j4work-collections-api`) and their functional
interfaces (`j4work-function`) with it. The classes:

- `ViewlessConcurrentHashMap<K, V>`: a `ConcurrentMap` with the algorithm of the JDK's `ConcurrentHashMap` and without
  cached view objects, for very many small maps. For a plain concurrent map, use the JDK's class.
- `ObjectConcurrentHashSet<E>`: a concurrent `Set` that is its own hash table, with 24-byte nodes.
- Eight primitive-keyed maps (`int` and `long` keys; object, `int`, `long` and `double` values) and two primitive
  sets (`IntConcurrentHashSet`, `LongConcurrentHashSet`).
- Ten concurrent sorted collections, skip lists that box nothing: sets of `int` and `long` elements and maps from `int`
  and `long` keys to `int`, `long`, `double` and object values. They keep their keys in ascending order, answer
  first, last, floor, ceiling and range questions and take the least or greatest entry out in one call; see
  [sorted collections](docs/using/sorted-collections.md).

A map with primitive keys takes and returns the primitives:

```java
ConcurrentIntObjectMap<String> names = new IntObjectConcurrentHashMap<>();
names.put(7, "seven");
String seven = names.get(7);            // "seven", and no Integer was allocated for the key
```

A set of primitives does the same:

```java
ConcurrentLongSet ids = new LongConcurrentHashSet();
boolean added = ids.add(42L);           // true
boolean present = ids.contains(42L);    // true, and no Long was allocated
```

The page [getting started](docs/using/getting-started.md) goes on from here, and
[choosing a class](docs/using/choosing-a-class.md) says which class suits which need.
The Javadoc of every artifact is on [javadoc.io](https://javadoc.io/doc/org.j4work.collections/j4work-collections).

## Artifacts

The modules, with group id `org.j4work.collections`, except `j4work-function`, whose group id is
`org.j4work.function`:

| Artifact | Holds | Add it when |
|----------|-------|-------------|
| `j4work-collections` | the maps and the sets | always: it is the library |
| `j4work-function` | the functional interfaces of the primitive maps | they come with `j4work-collections` |
| `j4work-collections-api` | the interfaces of the primitive maps and sets | they come with `j4work-collections` |
| `j4work-collections-eclipse` | the maps and the sets as the mutable interfaces of Eclipse Collections | the program uses Eclipse Collections interfaces |
| `j4work-collections-fastutil` | the maps and the sets as the interfaces of fastutil | the program uses fastutil interfaces |
| `j4work-collections-jackson3` | a module for Jackson 3 that writes and reads the primitive maps and sets as JSON | JSON of the primitive maps and sets with Jackson 3 |
| `j4work-collections-eclipse-jackson3` | a module for Jackson 3 that writes and reads the primitive Eclipse Collections adapters as JSON | JSON of the Eclipse Collections adapters with Jackson 3 |
| `j4work-collections-jackson2` | a module for Jackson 2 that writes and reads the primitive maps and sets as JSON | JSON of the primitive maps and sets with Jackson 2 |
| `j4work-collections-eclipse-jackson2` | a module for Jackson 2 that writes and reads the primitive Eclipse Collections adapters as JSON | JSON of the Eclipse Collections adapters with Jackson 2 |

The repository also holds the module `j4work-collections-chm-readable`, with the readable equivalent of the JDK's
`ConcurrentHashMap`; it is part of the build and it is not published.

### With Eclipse Collections

The module `j4work-collections-eclipse` has the group id `org.j4work.collections`, and it requires
`j4work-collections`. Its maps and sets implement the mutable interfaces of Eclipse Collections, so a program
written against those interfaces can use them where it asks for one:

```java
MutableIntObjectMap<String> names = new EclipseIntObjectConcurrentHashMap<>();
names.put(7, "seven");
String seven = names.get(7);                            // "seven", and no Integer was allocated for the key
String eight = names.getIfAbsentPut(8, () -> "eight");  // the function runs at most once
```

A set, the same way:

```java
MutableLongSet ids = new EclipseLongConcurrentHashSet();
boolean added = ids.add(42L);           // true
boolean present = ids.contains(42L);    // true
```

The twelve classes are listed on the page of the [Eclipse Collections adapters](docs/using/eclipse-collections-adapters.md).

### With fastutil

The module `j4work-collections-fastutil` has the group id `org.j4work.collections`, and it requires
`j4work-collections` and `fastutil-core`. Its maps and sets implement the interfaces of fastutil, so a program
written against those interfaces can use them where it asks for one:

```java
Int2ObjectMap<String> names = new FastutilInt2ObjectConcurrentHashMap<>();
names.put(7, "seven");
String seven = names.get(7);                        // "seven", and no Integer was allocated for the key
String absent = names.putIfAbsent(8, "eight");   // null: the key was absent, and it is now mapped
```

A set, the same way:

```java
LongSet ids = new FastutilLongConcurrentHashSet();
boolean added = ids.add(42L);           // true
boolean present = ids.contains(42L);    // true
```

The module also has the sorted sets `FastutilIntConcurrentSkipListSet` and `FastutilLongConcurrentSkipListSet`, which
implement `IntSortedSet` and `LongSortedSet`, and eight sorted maps such as `FastutilLong2LongConcurrentSkipListMap`,
which implement `Long2LongSortedMap` and its siblings. The twenty-two classes, and what to depend on when the program
already has the full fastutil jar, are on the page of the [fastutil adapters](docs/using/fastutil-adapters.md).

## At a glance

These charts compare concurrent data structures only: the JDK's `ConcurrentHashMap`, JCTools and j4work. Libraries whose
maps are not thread-safe (fastutil, Eclipse Collections' primitive maps) are smaller per entry and are not shown here;
the full comparisons, with every size and every library, are in the [space
scorecard](docs/measurements/scorecard/space/README.md) and the [time scorecard](docs/measurements/scorecard/time/README.md). The
sizes and the times are measured on JDK 21; the method is on [this page](docs/measurements/method.md). Sizes are in
bytes, the same on every machine, and a tick on a bar of a size chart marks the same structure measured on JDK 25 with
compact object headers (`-XX:+UseCompactObjectHeaders`). Times are single-threaded and shown as multiples of the JDK's
time in the same cell, because absolute times depend on the machine.

![Bytes per entry at 1.05M entries, keys and values included, measured with JOL in run space-30f6471502b0: long keys and long values: JDK ConcurrentHashMap&lt;Long,Long&gt; 88 B, j4work LongLongConcurrentHashMap 48 B; int keys and int values: JDK ConcurrentHashMap&lt;Integer,Integer&gt; 72 B, j4work IntIntConcurrentHashMap 40 B. A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](docs/readme/figures/readme-bytes-per-entry-primitive-maps.svg)

Lower is better. The JDK map boxes every key and every value; the j4work maps store them as primitives.

![Bytes per entry at 1.05M entries, keys and values included (the values are separate objects, one per entry; the JDK's map boxes the Long keys), measured with JOL in run space-30f6471502b0: long keys and object values: JDK ConcurrentHashMap&lt;Long,Object&gt; 80 B, j4work LongObjectConcurrentHashMap 56 B, JCTools NonBlockingHashMapLong 40 B. A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](docs/readme/figures/readme-bytes-per-entry-long-object-maps.svg)

Lower is better. For a map with `long` keys and object values (a `Map<Long, V>`), `LongObjectConcurrentHashMap` takes
56 B per entry against 80 B for the JDK's map with boxed `Long` keys (0.70×). JCTools' `NonBlockingHashMapLong` takes
40 B (0.50× of the JDK map) and is the smallest of the three.

![Bytes per element at 1.05M entries, elements included (boxed Integer elements in the generic sets, boxed Integer or Long elements in the JDK's set where it is drawn beside the primitive sets), measured with JOL in run space-30f6471502b0: sets of Integer elements: JDK ConcurrentHashMap.newKeySet() 56 B, JCTools NonBlockingHashSet 40 B, j4work ObjectConcurrentHashSet 48 B; sets of int elements: JDK ConcurrentHashMap.newKeySet()&lt;Integer&gt; 56 B, j4work IntConcurrentHashSet 32 B; sets of long elements: JDK ConcurrentHashMap.newKeySet()&lt;Long&gt; 64 B, j4work LongConcurrentHashSet 40 B. A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](docs/readme/figures/readme-bytes-per-element-sets.svg)

Lower is better. The JDK's `newKeySet()` keeps a map behind the set; `ObjectConcurrentHashSet` is its own table. JCTools'
`NonBlockingHashSet` holds objects, so it is drawn for the Integer elements only.

![Heap bytes of a map with object keys, empty and with one entry, measured with JOL in run space-30f6471502b0: empty: JDK ConcurrentHashMap 64 B, JCTools NonBlockingHashMap 1.11 KB, j4work ViewlessConcurrentHashMap(SMALL) 48 B; one entry: JDK ConcurrentHashMap 272 B, JCTools NonBlockingHashMap 1.21 KB, j4work ViewlessConcurrentHashMap(SMALL) 200 B. A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](docs/readme/figures/readme-bytes-small-maps.svg)

Lower is better. A program with very many small maps pays this per map.

![Heap bytes of a set of int keys (boxed Integer elements for the object sets), empty and with one element, measured with JOL in run space-30f6471502b0: empty: JDK ConcurrentHashMap.newKeySet() 104 B, JCTools NonBlockingHashSet 1.13 KB, j4work ObjectConcurrentHashSet 48 B, j4work IntConcurrentHashSet 48 B; one element: JDK ConcurrentHashMap.newKeySet() 232 B, JCTools NonBlockingHashSet 1.18 KB, j4work ObjectConcurrentHashSet 168 B, j4work IntConcurrentHashSet 152 B. A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](docs/readme/figures/readme-bytes-small-sets.svg)

Lower is better. The same for sets.

![Time of get in a map with object keys, one thread, as a multiple of the time of the JDK's ConcurrentHashMap in the same cell, from the time run time-5de3cc3283b2: key present, 65.5K entries: JDK ConcurrentHashMap 1.00×, JCTools NonBlockingHashMap 0.64×, j4work ObjectObjectConcurrentHashMap 1.10×; key absent, 65.5K entries: JDK ConcurrentHashMap 1.00×, JCTools NonBlockingHashMap 1.68×, j4work ObjectObjectConcurrentHashMap 0.79×; key present, 1.05M entries: JDK ConcurrentHashMap 1.00×, JCTools NonBlockingHashMap 0.74×, j4work ObjectObjectConcurrentHashMap 1.00×; key absent, 1.05M entries: JDK ConcurrentHashMap 1.00×, JCTools NonBlockingHashMap 1.47×, j4work ObjectObjectConcurrentHashMap 0.75×.](docs/readme/figures/readme-time-map-lookups.svg)

Lower is faster; the line is the JDK's `ConcurrentHashMap` at 1.00. Of the primitive-keyed maps, only the lookups of
`long` keys with object values are shown, in the next chart: the lookups of `int` keys with object values did not meet
the quiet-host rule of the [method](docs/measurements/method.md) and will be added after a new run.

In the charts, `ObjectObjectConcurrentHashMap` is the readable equivalent, from the repository's module
`j4work-collections-chm-readable`; it is not in the published jars.

![Time of get in a map with long keys and object values, one thread, as a multiple of the time of the JDK's ConcurrentHashMap with boxed Long keys in the same cell, from the time run time-5de3cc3283b2: key present, 65.5K entries: JDK ConcurrentHashMap 1.00×, j4work LongObjectConcurrentHashMap 0.81×, JCTools NonBlockingHashMapLong 0.69×; key absent, 65.5K entries: JDK ConcurrentHashMap 1.00×, j4work LongObjectConcurrentHashMap 0.36×, JCTools NonBlockingHashMapLong 1.77×; key present, 1.05M entries: JDK ConcurrentHashMap 1.00×, j4work LongObjectConcurrentHashMap 0.89×, JCTools NonBlockingHashMapLong 0.63×; key absent, 1.05M entries: JDK ConcurrentHashMap 1.00×, j4work LongObjectConcurrentHashMap 0.46×, JCTools NonBlockingHashMapLong 0.70×.](docs/readme/figures/readme-time-long-object-map-lookups.svg)

Lower is faster; the line is the JDK's `ConcurrentHashMap` with boxed `Long` keys at 1.00. A present key is found
faster by JCTools' `NonBlockingHashMapLong` at both sizes (0.69× of the JDK map's time at the smaller size,
0.63× at the larger) and by `LongObjectConcurrentHashMap` (0.81× and 0.89×). An absent key is found
faster by `LongObjectConcurrentHashMap` at both sizes (0.36× and 0.46×); JCTools' map is slower than the JDK map at the
smaller size (1.77×) and faster at the larger (0.70×).

![Time of contains in a set of int keys (boxed Integer elements for the object sets), one thread, 1.05M elements, as a multiple of the time of the JDK's ConcurrentHashMap.newKeySet() in the same cell, from the time run time-5de3cc3283b2: element present, 1.05M entries: JDK ConcurrentHashMap.newKeySet() 1.00×, JCTools NonBlockingHashSet 0.70×, j4work ObjectConcurrentHashSet 0.73×, j4work IntConcurrentHashSet 0.49×; element absent, 1.05M entries: JDK ConcurrentHashMap.newKeySet() 1.00×, JCTools NonBlockingHashSet 1.01×, j4work ObjectConcurrentHashSet 0.60×, j4work IntConcurrentHashSet 0.29×.](docs/readme/figures/readme-time-set-contains.svg)

Lower is faster; the line is the JDK's `ConcurrentHashMap.newKeySet()` at 1.00.

## What it has and what the alternatives have

| | j4work CHM | JDK CHM | JCTools | Eclipse Collections | fastutil |
|---|---|---|---|---|---|
| Concurrent map, object keys | ✅ | ✅ | ✅ | ✅ | ❌ |
| Concurrent map, primitive keys without boxing | ✅ | ❌ | ◐ ¹ | ❌ | ❌ |
| Concurrent map, primitive values without boxing | ✅ | ❌ | ❌ | ❌ | ❌ |
| Concurrent hash set of primitives | ✅ | ❌ | ◐ ² | ❌ | ❌ |
| Concurrent object set that is not a map underneath | ✅ | ❌ | ❌ | ❌ | ❌ |
| Implements `ConcurrentMap` / `Set` | ✅ | ✅ | ✅ | ✅ | ❌ |
| Atomic `compute` and `merge` of its own | ✅ | ✅ | ❌ ³ | ✅ | ❌ |
| Small-table configuration for very many small maps | ✅ | ◐ ⁴ | ❌ | ❌ | ❌ |
| No `Unsafe` | ✅ | ❌ | ❌ | ✅ ⁵ | ✅ |
| Non-concurrent primitive maps and sets | ❌ | ❌ | ❌ | ✅ | ✅ |

Notes: ¹ `long` keys only (`NonBlockingHashMapLong`). ² `NonBlockingSetInt`, a bit set of non-negative `int`s.
³ inherits the retrying default methods of `ConcurrentMap`. ⁴ through the initial-capacity constructor argument.
⁵ its `ConcurrentHashMap`; a second variant, `ConcurrentHashMapUnsafe`, uses it. The last row is why single-threaded
code should use fastutil or Eclipse Collections.

Compared: JCTools 4.0.7, Eclipse Collections 13.0.0, fastutil 8.5.19, JDK 21; read from their sources.

## When to pick something else

If another library suits your program better, use it. What we measured:

| Use case | Go to | Why |
|---|---|---|
| A large shared map or set that is read very often | JCTools `NonBlockingHashMap` | Finds a present key faster than the JDK map at a million entries (0.74× of its time, against 1.00× for ours), but an absent key is slower (1.47×). Its slowest insert during a resize is far shorter than the JDK's and ours ([tail latency](docs/measurements/scorecard/time/maps/tail-object-keys.md)), and its sets are smaller per element (40 B against 48 B). It starts at about 1.11 KB per empty container, so it is not for very many small ones. |
| Single-threaded code | fastutil or Eclipse Collections | Their primitive maps are not thread-safe and are smaller per entry than the concurrent maps compared here ([int keys and int values](docs/measurements/scorecard/space/maps/int-keys-int-values.md)). |
| Object keys and no memory pressure | The JDK's `ConcurrentHashMap` | It is fine, and this library publishes no equivalent of it. |

## Reproduce it

Every figure and every chart above is rendered by `bin/readme.sh` from two committed data files, and no number in the
text is typed:

- The space data: [space](data/scorecard/space-30f6471502b0.json).
- The time data: [time](data/scorecard/time-5de3cc3283b2.json).
- The memory is measured again by `bin/scorecard-space.sh` (JOL, deterministic, JDK 21 and JDK 25).
- The times are measured again by the segments of the [time scorecard](docs/measurements/scorecard/README.md), merged
  by `bin/scorecard-time.sh`, on a quiet machine ([method](docs/measurements/method.md)).
- Absolute times depend on the machine; the ratios are what we expect to hold. If yours differ, please open an issue.

## Versioning and compatibility

The latest release is `1.3.0`. Releases follow semantic versioning: a published type or method is not removed or changed
incompatibly without a deprecation in an earlier release. What is published API and what the promise covers is on
the page [published API and stability](docs/using/published-api-and-stability.md). The jars run on Java 17 and
newer; the build compiles with JDK 21 and runs the tests of `j4work-collections` and
`j4work-function` on Java 17 and on Java 21.

## Documentation

- [Getting started](docs/using/getting-started.md): the dependency and a first program.
- [Javadoc](https://javadoc.io/doc/org.j4work.collections/j4work-collections) of every artifact, on javadoc.io.
- [Documentation index](docs/README.md): design decisions, rules, benchmark method and results.
- [Reference manual of the map and the set](docs/how-it-works/README.md), by anatomy, with generated figures.
  The implementation is the JDK's algorithm rewritten as small documented classes; the manual walks through it.
- [Packages](docs/contributing/packages.md) and the [glossary](docs/glossary.md).
- [Eclipse Collections adapters](docs/using/eclipse-collections-adapters.md): the twelve classes that implement the
  mutable interfaces of Eclipse Collections on the library's tables, and where they differ from Eclipse's own.
- [fastutil adapters](docs/using/fastutil-adapters.md): the twenty-two classes that implement the interfaces of fastutil
  on the library's hash tables and skip lists, and where they differ from fastutil's own.

## Build from source

    ./mvnw verify

builds every module and runs every test, the concurrency tests included. It needs JDK 21, a JDK 17 at `JAVA17_HOME`
for the second test run of the library modules, and `unzip` for the Maven wrapper. Details and the other commands:
[building](docs/contributing/building.md) and [scripts](docs/contributing/scripts.md).

## Questions and problems

Questions, defects and requests go to the [issue tracker](https://github.com/konfilios/j4work/issues).
If a measurement of yours differs from a ratio on this page, that is a defect of the page: please report it with
the command you ran.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## Licence

Apache License 2.0 (`LICENSE`) for everything except `j4work-collections`, its reference copy of the OpenJDK
class and the readable equivalent of that class, which are GNU GPL version 2 with the Classpath Exception
(`collections/core/j4work-collections/LICENSE`, `collections/reference/j4work-collections-chm-reference/LICENSE` and
`collections/reference/j4work-collections-chm-readable/LICENSE`), and the copies of Eclipse Collections' own tests under
`collections/verification/j4work-collections-chm-eclipse-tests/upstream` and the concrete test class beside them, which are Eclipse
Public License v1.0 or Eclipse Distribution License v1.0 as Eclipse Collections is
(`collections/verification/j4work-collections-chm-eclipse-tests/upstream/LICENSE-EPL-1.0.txt` and `LICENSE-EDL-1.0.txt`); the copies
of fastutil's own tests under `collections/verification/j4work-collections-chm-fastutil-tests/upstream` keep fastutil's Apache
License 2.0 (`collections/verification/j4work-collections-chm-fastutil-tests/upstream/LICENSE-2.0`).
