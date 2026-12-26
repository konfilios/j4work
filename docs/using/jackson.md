# Jackson 3 and Jackson 2 modules

Up: [using the library](README.md).

This page is for a developer who writes the concurrent primitive maps and sets of this library as JSON with Jackson 3 or
Jackson 2 and reads them back. The sections describe the Jackson 3 module; the section "Jackson 2" says what the Jackson
2 line has in common with it and where it differs. The module `j4work-collections-jackson3` writes a map with `int`
or `long` keys as a JSON object and a set of `int` or `long` elements as a JSON array, and it does so without boxing a
key, an element or a primitive value. It covers eight maps and two sets: the keys `int` and `long`, each with the values
`int`, `long`, `double` and object, and the two sets, each as the plain kind and as the sorted kind of the skip list.
The module is built and tested against `jackson-databind` 3.3.0.
The adapters for Eclipse Collections and for fastutil are written and read as well; [the page of the
adapters](jackson-adapters.md) says how.

## Depending on the module and registering it

The group id is `org.j4work.collections` and the artifact is `j4work-collections-jackson3`, beside `j4work-collections`,
which it requires, and `jackson-databind`, which it exposes to its users (the Java module
`org.j4work.collections.jackson3` requires `tools.jackson.databind` transitively):

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections-jackson3</artifactId>
  <version>${j4work.version}</version>
</dependency>
```

The module has one public class, `J4workCollectionsModule`. A mapper gets it explicitly:

```java
JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();
```

or by discovery, because the jar declares the module as a service on the class path and in its module descriptor:

```java
JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();
```

Two instances of the module register once.

## Jackson 2

The packages `com.fasterxml.jackson` have two artifacts of their own, with the same classes, the same rules of reading
and the same JSON as the artifacts above, so the other sections of this page hold for both lines:

| | Jackson 3 | Jackson 2 |
|---|---|---|
| Packages of Jackson | `tools.jackson` | `com.fasterxml.jackson` |
| Artifact of the primitive maps and sets | `j4work-collections-jackson3` | `j4work-collections-jackson2` |
| Artifact of the Eclipse adapters | `j4work-collections-eclipse-jackson3` | `j4work-collections-eclipse-jackson2` |
| Built and tested against | `jackson-databind` 3.3.0 | `jackson-databind` 2.21.9 |

The group id is `org.j4work.collections`. The public classes keep their names, `J4workCollectionsModule` and
`J4workCollectionsEclipseModule`, in the packages `org.j4work.collections.jackson2` and
`org.j4work.collections.eclipse.jackson2`, which are also the names of the Java modules. A mapper gets a module in
the two ways shown above, with the `JsonMapper` of `com.fasterxml.jackson.databind.json`.

Both lines write the same JSON text for each kind of the table of the shape below and of the table of the Eclipse
adapters. Jackson 2 reports an input that a module refuses as an `IOException`, which is checked, where Jackson 3
throws the unchecked `JacksonException`; the rules by which an input is refused are the same.

The Jackson 2 modules are built against the 2.21 line of `jackson-databind`, the long-term-support line of Jackson 2,
with 2.21.9. The tests of the fastutil adapters and of the native image also run against Jackson 2.23.0.

## What is written and what is read

A collection is written when its class implements one of the interfaces of the primitive collections, so any
implementation of `IntLongMap`, `LongSet` or their siblings is written, also one that is not from this library.

A plain collection is read only when the type that is asked for is exactly one of three types of its kind: the interface
(`IntLongMap`), the concurrent interface (`ConcurrentIntLongMap`) or the concurrent hash class
(`IntLongConcurrentHashMap`). Whichever of the three is asked for, the collection that is built is the concurrent hash
class, made with its constructor without arguments. A subclass of that class, or another implementation, is not read by
this module. The sets are read the same way, into `IntConcurrentHashSet` and `LongConcurrentHashSet`.

A sorted target is read into the skip list class of its kind. The types that are asked for exactly are the sorted
interface (`SortedIntLongMap`), the concurrent sorted interface (`ConcurrentSortedIntLongMap`) and the skip list class
(`IntLongConcurrentSkipListMap`), and the collection that is built is the skip list class, made with its constructor
without arguments. The sets are read into `IntConcurrentSkipListSet` and `LongConcurrentSkipListSet`, and the object
maps into `IntObjectConcurrentSkipListMap` and `LongObjectConcurrentSkipListMap`. The skip list iterates in ascending
key order, so a skip list is written with its keys or elements in ascending order, whatever the order in which they were
added. The plain interfaces keep reading into the hash classes.

The table policy of a collection is not part of the JSON. A collection that is read has the default policy, and one that
is written loses its own.

## The JSON shape

A map is a JSON object whose field names are the keys, and a set is a JSON array. Each kind with one entry:

| Kind | JSON |
|------|------|
| `IntIntMap` | `{"1":10}` |
| `IntLongMap` | `{"1":10}` |
| `IntDoubleMap` | `{"1":1.5}` |
| `IntObjectMap<String>` | `{"1":"one"}` |
| `LongIntMap` | `{"10000000000":1}` |
| `LongLongMap` | `{"10000000000":10}` |
| `LongDoubleMap` | `{"10000000000":1.5}` |
| `LongObjectMap<String>` | `{"10000000000":"one"}` |
| `IntSet` | `[1]` |
| `LongSet` | `[10000000000]` |

The order of the entries of a hash collection is the order of its table, which is not stable, so a program that compares
JSON text compares it as a tree. The entries of a skip list are in ascending key order. A `double` value that is not a
number, or infinite, is written as a string, as Jackson writes it for a `double` field, and is read back from that
string: `{"1":"NaN"}`.

## Reading

A map is read from a JSON object and a set from a JSON array; any other token is refused. A field name that is not a
number of the key type, or is empty, or is out of range for it, is a problem of the key and goes through the problem
handlers of the mapper, as it does for the key of a `java.util.Map<Integer, ...>`: with none that supplies a key, the
input is refused. A key written beyond the range of `int` is thus refused by an `int` map and accepted by a `long` map.

A primitive value is read exactly as a field of that primitive type is, so the coercion settings of the mapper apply,
and so does what the mapper does with a JSON `null` for a primitive field. A value out of range is refused.

An element of a set is read the same way. A set accepts an element that occurs twice in the array, because nothing is
lost by it.

### A key that occurs twice

A key that occurs twice in the JSON object is refused, and the message names the key and the type. Two field names that
parse to the same number are the same key: `{"1":10,"01":20}` is refused.

### Values that are objects

The value of an object map is read by the deserializer that Jackson has for the value type, with the type information of
that type if it is polymorphic, so a record, a class and a type with `@JsonTypeInfo` all work as map values.

A map holds no null value, so a JSON `null` is never stored as one. How it is read follows the setting for the nulls of
the content, which a field sets with `@JsonSetter(contentNulls = ...)` and a mapper sets as a default:

- with `SKIP` the entry is left out;
- with `AS_EMPTY` the empty value of the value type is stored;
- with `FAIL` the input is refused at once;
- otherwise the null value of the value deserializer is stored, and if that deserializer has none, which is the usual
  case, the input is refused and the message names the key.

## Updating an existing collection

A collection that already exists can be updated, with `mapper.readerForUpdating(existing)` or a field marked
`@JsonMerge`. The input is read into a new collection by the rules above, so that a duplicate key inside the input is
still refused, and then added to the existing one. A key that is in both takes the value of the input. The existing
collection can be of any implementation of the interface.

## Maps and sets of objects

The map with object keys, the map with object keys that has no views and the set of objects are not handled by this
module: they implement `java.util.Map` and `java.util.Set`, and Jackson handles them as it handles those. With or
without the module registered the JSON is the same. They differ from the maps of this page in one respect: a key that
occurs twice in the input is not refused, and the last value is kept.

## A collection that is being changed

A collection is written with its `forEach`, which is weakly consistent like its iterators (see [streams of the primitive
collections](primitive-streams.md)). A collection that other threads change while it is written gives a view in which
every entry that is written was in the collection at some moment of the write, and the JSON is well formed.


## In a GraalVM native image

The module needs no reachability metadata of its own, and no class of it is serialized. The value classes of an object
map are the application's to register, as for any use of Jackson in a native image; see
[GraalVM native image](native-image.md). The page of the [adapters](jackson-adapters.md) says the same of the other
artifacts.
