# Jackson modules of the adapters

Up: [using the library](README.md).

This page is for a developer who writes the adapters for Eclipse Collections and for fastutil as JSON with Jackson 3 or
Jackson 2 and reads them back. The Eclipse adapters have an artifact for each line, and the fastutil adapters need none.
The primitive maps and sets of the library, the two Jackson lines and their versions are on the page of the
[primitive collections](jackson.md); the reasons for what is built and what is left out are on the
[design page](../design/jackson-support.md).

## Eclipse Collections adapters

The ten concurrent hash classes of `j4work-collections-eclipse` that have an `int` or a `long` key are written and
read by a second artifact, `j4work-collections-eclipse-jackson3`. It requires the adapters and `jackson-databind`,
so one dependency is enough:

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections-eclipse-jackson3</artifactId>
  <version>${j4work.version}</version>
</dependency>
```

It has one public class, `J4workCollectionsEclipseModule`, which is registered in the two ways of the [module of the
primitive collections](jackson.md):

```java
JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();
```

or by discovery with `findAndAddModules()`. Two instances of the module register once.

The ten classes, each with the JSON of one entry:

| Class | Keys and values | JSON |
|-------|-----------------|------|
| `EclipseIntIntConcurrentHashMap` | `int` to `int` | `{"1":10}` |
| `EclipseIntLongConcurrentHashMap` | `int` to `long` | `{"1":10}` |
| `EclipseIntDoubleConcurrentHashMap` | `int` to `double` | `{"1":1.5}` |
| `EclipseIntObjectConcurrentHashMap<String>` | `int` to object | `{"1":"one"}` |
| `EclipseLongIntConcurrentHashMap` | `long` to `int` | `{"10000000000":1}` |
| `EclipseLongLongConcurrentHashMap` | `long` to `long` | `{"10000000000":10}` |
| `EclipseLongDoubleConcurrentHashMap` | `long` to `double` | `{"10000000000":1.5}` |
| `EclipseLongObjectConcurrentHashMap<String>` | `long` to object | `{"10000000000":"one"}` |
| `EclipseIntConcurrentHashSet` | `int` elements | `[1]` |
| `EclipseLongConcurrentHashSet` | `long` elements | `[10000000000]` |

The shape is the one of the maps and sets of the [other page](jackson.md), and it is also the shape that Jackson's own
Eclipse Collections module writes for the maps and sets of Eclipse Collections, so both modules can be registered with
one mapper, in either order. Jackson's module keeps the classes and interfaces of Eclipse Collections itself, and this
one keeps these ten classes. A class is written when it is one of the ten or a subclass of one, and read only when
exactly that class is asked for. The table policy is not part of the JSON.

A key that occurs twice in the JSON object keeps the last value, and a JSON `null` as the value of an object-valued map
is stored. This is what Jackson's module does for the maps of Eclipse Collections, and it differs on purpose from the
primitive maps of this library, which refuse a duplicate key and never store a null. The setting for the nulls of the
content (`SKIP`, `AS_EMPTY`, `FAIL`) applies to a null value as for any map of Jackson. A set accepts an element that
occurs twice in the array. Keys, values and the other rules of reading are those of the section on reading of the [other
page](jackson.md).

The two generic adapters, `EclipseObjectObjectConcurrentHashMap` and `EclipseObjectConcurrentHashSet`, need no module:
they are a `java.util.Map` and a `java.util.Set`, which Jackson writes and reads as it does any other.

Without this module, Jackson reads one of the ten classes as a bean. A primitive map is read as an empty map and no
error is reported, so `{"1":10,"2":20}` read into `EclipseIntLongConcurrentHashMap` gives a map of size 0, and a
primitive set read from `[1,2]` is refused. This holds also when only Jackson's own Eclipse Collections module is
registered, and a primitive map is written as `{"empty":false}`. The [design page](../design/jackson-support.md) says
why.

That is the behaviour of Jackson 3. Jackson 2 refuses where Jackson 3 reads an empty map, because it fails on an
unknown property by default: `{"1":10,"2":20}` read into `EclipseIntLongConcurrentHashMap` throws an
`UnrecognizedPropertyException`, with a plain mapper and with only Jackson's own Eclipse Collections module. A primitive
set read from `[1,2]` is refused with a `MismatchedInputException`, and a primitive map is written as `{"empty":false}`,
as in Jackson 3. Jackson's module for 2.x reads the interfaces of Eclipse Collections, such as `MutableIntLongMap`, and
refuses their concrete classes, such as `IntLongHashMap`. With the Jackson 2 artifact this module and Jackson's own can
be registered with one mapper in either order, as with Jackson 3.

## fastutil adapters

The twenty-two classes of `j4work-collections-fastutil` need no module and no artifact beyond the adapters themselves.
fastutil's interfaces extend `java.util.Map` and `java.util.Set`, so Jackson writes and reads the adapters as it does
any map and set, with a plain mapper, and the keys and values are boxed on the way. A map is a JSON object and a set is
a JSON array, and a class is read back into itself and equal to what was written.

A key that occurs twice in the JSON object keeps the last value, and a JSON `null` as the value of an object-valued map
is stored, as for fastutil's own `Int2ObjectOpenHashMap`. Jackson's own fastutil module may be registered beside the
adapters: the JSON is the same with or without it. The [design page](../design/jackson-support.md) gives the reasons,
including why there is no artifact that would write and read these classes without boxing.

In the Jackson 2 line the same twenty-two classes need no module either: a plain Jackson 2 mapper writes them as a JSON
object or array and reads them back equal, a duplicate key keeps the last value and a JSON `null` is stored.

## In a GraalVM native image

The Eclipse artifact needs no reachability metadata. With GraalVM Community 25 the ten Eclipse adapter classes round
trip through JSON with `J4workCollectionsEclipseModule`, found by `findAndAddModules()` as well, and the twenty-two
fastutil adapter classes round trip with a plain mapper; neither needed reachability metadata from the jars of the
library.

The Jackson 2 artifacts need none either. The natively compiled tests round trip our own kinds with
`J4workCollectionsModule` and the ten Eclipse adapter classes with `J4workCollectionsEclipseModule`, both found by
`findAndAddModules()`, and the twenty-two fastutil classes with a plain Jackson 2 mapper, with no metadata from the jars
of the library.
