# Using the collections in a GraalVM native image

Up: [using the library](README.md).

The collections of `j4work-collections`, `j4work-collections-eclipse` and `j4work-collections-fastutil`
run in a GraalVM native image, and the jars need no configuration by the application for the collections themselves.
The classes use no reflection of their own, so everything except Java serialization works without any metadata. This
page says what serialization needs, what stays with the application, and what has been tested.

## Serialization

Java serialization in a native image needs each class of a stream to be registered. Each of the three jars carries that
registration, under `META-INF/native-image/org.j4work.collections/<artifactId>/`:

- `META-INF/native-image/org.j4work.collections/j4work-collections`
- `META-INF/native-image/org.j4work.collections/j4work-collections-eclipse`
- `META-INF/native-image/org.j4work.collections/j4work-collections-fastutil`

Each directory holds two files that name the same classes: `reachability-metadata.json`, in the format of GraalVM for JDK 23
and later, and `serialization-config.json`, in the format of earlier releases. They name every serializable class of the
module and the serializable superclasses of those classes. In the Eclipse Collections adapter they also name three
classes of Eclipse Collections that a stream written from an adapter contains:
`org.eclipse.collections.impl.map.mutable.SynchronizedMapSerializationProxy`, the proxy that a synchronized wrapper
writes in its place, and `org.eclipse.collections.impl.set.mutable.primitive.IntHashSet` and `LongHashSet`, the copies
of their keys that the key set of an `int` or a `long` map writes in its place.

## What the application registers

The classes of the keys, values and elements are the application's to register. That includes JDK classes such as
`String`, `Integer` or `Long` with their superclass `Number`, exactly as for a `java.util.HashMap` in a native image.
The Jackson 3 and Jackson 2 modules need no metadata of their own; their [page](jackson.md) says what stays with the application.
For a map from `String` to `Long` the `reachability-metadata.json` of the application holds:

```json
{
  "reflection": [
    {"type": "java.lang.String", "serializable": true},
    {"type": "java.lang.Long", "serializable": true},
    {"type": "java.lang.Number", "serializable": true}
  ]
}
```

## What has been tested

The module `collections/verification/j4work-collections-native-tests` runs as native code on GraalVM Community 25.0.5.1. It writes
and reads back every serializable class that a user can obtain, reads the streams recorded with release 1.0, and covers
the behaviour that does not involve serialization: growth through resizes, writes from eight threads, tree bins, a
primitive map and set, and `toArray`. The file in the older format is read by that GraalVM too; GraalVM for JDK 17 to 22
itself is not part of the tests.

To run them, point `GRAALVM_HOME` at a GraalVM JDK 25 and run:

    ./mvnw -Pnative -pl :j4work-collections-native-tests -am verify

See also [published API and stability](published-api-and-stability.md) for the promise about serialized streams.
