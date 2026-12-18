# j4work-collections-native-tests

Tests of the collection modules that run twice: on the JVM in every build, and as native code in the profile `native`.
The module is not published.

## What the tests cover

- `SerializationRoundTripTest` writes one instance of every serializable class that a user can obtain through the
  public API of `j4work-collections`, `-chm-eclipse` and `-chm-fastutil` (the collections, the table policy, the key
  set, values and entry set views, the live read-only and synchronized wrappers of the Eclipse adapters and their key
  sets), reads it back and compares. Native image reads a serializable class from a stream only when its metadata
  names it, so a class missing from the metadata of a module fails here with the class named.
- `RecordedStreamsTest` reads the streams recorded with release 1.0. They are the files under
  `serial-streams/1.0` of the `j4work-collections` test resources, which this module reads from there, so that
  reading is tested apart from writing.
- `CollectionsWorkTest` covers what depends on the run time and is not serialization: growth through resizes, writes
  from eight threads, tree bins, a primitive map and set, and `toArray(T[])`.
- `JacksonRoundTripTest` writes every kind that the Jackson 3 module covers as JSON and reads it back, with a mapper
  that finds the module through `findAndAddModules()`. The module and the library jars carry no metadata for it; the one
  value class of the test, `JacksonValue`, has its entry in the `reachability-metadata.json` of this module.
- `EclipseJacksonRoundTripTest` reads the ten Eclipse Collections adapter classes of the Jackson 3 module of the Eclipse
  adapters from JSON, writes them back and reads them again, with a mapper that finds that module through
  `findAndAddModules()`. The module and the library jars carry no metadata for it.
- `FastutilJacksonRoundTripTest` does the same for the twelve fastutil adapter classes with a plain Jackson mapper and
  no module, because the adapters implement fastutil's interfaces, which extend the JDK's map and set.
- `SerializableClassesGuardTest` holds the list of the round trip equal to a scan of the compiled classes: every
  serializable class is either written, a serial form (covered through its owner) or named with its reason in
  `NonRoundTrippedClasses`. A scan needs the class path, so the test is disabled in a native image
  (`@DisabledInNativeImage`).

The `reflection` entries of the `reachability-metadata.json` in the test resources of this module name the JDK classes
that the tests use as keys, values and elements (`String`, `Integer`, `Long`, `Double`, `Boolean` and their
superclass `Number`). They are the application's part, as for any native image that serializes such classes, and not
the library's.

## Running the native tests

`GRAALVM_HOME` must point at a GraalVM JDK 25 or later, and Maven runs on a JDK 21 as in every build:

    ./mvnw -Pnative -pl :j4work-collections-native-tests -am verify

Without `-Pnative` the module needs no GraalVM.
