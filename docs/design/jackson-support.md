# Jackson support

Up: [design](README.md).

This page answers one question: what the Jackson support of the library covers, what it leaves out, and why. The
support is for Jackson 3 (`tools.jackson`, built and tested against `jackson-databind` 3.3.0) and for Jackson 2
(`com.fasterxml.jackson`, built against `jackson-databind` 2.21.9). How to use it is on the
[page for users](../using/jackson.md) and the [page of the adapters](../using/jackson-adapters.md); here are the
reasons. Each section is one choice, with its reason and, where
there is one, the observation behind it. The choices differ between the library's own collections, the adapters for
Eclipse Collections and the adapters for fastutil, because the three differ in what Jackson already does with them.

## Our own primitive maps and sets have a module

The primitive maps and sets of the library, such as `IntLongConcurrentHashMap` and `IntConcurrentHashSet`, implement the
interfaces of the library and no interface of the JDK: a map with `int` keys is not a `java.util.Map`, because that
interface would box every key. Jackson therefore finds nothing in them that it knows as a map or a collection and treats
them as beans. The module `j4work-collections-jackson3` writes them as a JSON object or array and reads them back,
and it does so without boxing a key, an element or a primitive value, which is the reason for the collections to exist.

## A sorted type is read into a sorted object

A caller who names a sorted interface or a skip list class, such as `SortedIntLongMap` or `IntConcurrentSkipListSet`,
expects an object that keeps its keys in order, and a hash class would give him one that does not. The modules therefore
read a sorted target into the skip list class of its kind, and the JSON is written in ascending key order, which is the
iteration order of the skip list. A target is matched by its exact class, as for the hash family: a subclass or another
implementation of a sorted interface is not read, because the class that is constructed would not be the type that was
asked for. The plain interfaces keep reading into the hash classes, so that adding the skip list changes no existing
input.

## The object map and the object set have no serializers of ours

The map with object keys, the map with object keys that has no views and the set of objects are a `java.util.Map` and a
`java.util.Set`. Jackson already writes and reads those, and a second implementation of the same thing could only
differ from it. The JSON is the same with and without the module, and a key that occurs twice keeps the last value, as
it does for a `java.util.HashMap`.

## A duplicate key: refused by our maps, the last value wins in the adapters

Our own primitive maps refuse a key that occurs twice in the JSON object. Keeping one of two values in silence loses
data, and the collectors of the library refuse a duplicate key for the same reason (see [streams of the primitive
collections](../using/primitive-streams.md)). A set accepts an element that occurs twice, because nothing is lost.

The adapters for Eclipse Collections and for fastutil keep the last value instead, and they store a JSON `null` as the
value of an object-valued map. An adapter follows the library it adapts: Jackson's Eclipse Collections module reads a
duplicate key into one of Eclipse's own maps with the last value winning, and Jackson reads it so into one of fastutil's
own maps, so replacing `IntLongHashMap` by `EclipseIntLongConcurrentHashMap` or `Int2ObjectOpenHashMap` by
`FastutilInt2ObjectConcurrentHashMap` must not change what an input means. The same holds for a stored `null`. The
adapters differ from the library's own maps here on purpose, and the page for users says so.

## The Eclipse Collections adapters need an artifact

Jackson's own Eclipse Collections module (`jackson-datatype-eclipse-collections`, version 3.3.0) handles the classes of
Eclipse Collections, and the adapters are written to implement Eclipse's interfaces in full. It still does not read
them, for reasons that lie in how that module is built and that follow from the shape of Eclipse's interfaces: the
primitive interfaces of Eclipse Collections, such as `MutableIntLongMap` and `MutableIntSet`, do not extend
`java.util.Map` or `java.util.Set`, so Jackson's own handling of maps and sets does not apply to them either.

What that module does is this. `EclipseCollectionsSerializers` chooses a serializer by interface: any class that is a
`PrimitiveIterable` of Eclipse's, or a `MapIterable`, gets one, so the adapters are written correctly. For reading,
`EclipseCollectionsDeserializers` looks up the type that is asked for in a fixed list of Eclipse's interfaces and
classes. For a concrete class that is not on the list it applies `ImplementationTypes.isEclipseImplementationClass`,
which accepts a class only if it is not an interface and its name begins with `org.eclipse.collections.`; the comment
there says that other implementations are left to the standard handling of Jackson. The adapters are in the package
`org.j4work.collections.chm.eclipse`, so they fall to that standard handling, which treats a class as a bean.

A bean has a constructor without arguments and no properties that a JSON object of keys could set, and Jackson ignores
the unknown properties by default. A primitive adapter map is therefore read from `{"1":10,"2":20}` as an empty map and
no error is reported, and a primitive adapter set read from `[1,2]` is refused with a `MismatchedInputException`,
because a bean is not read from an array. Written without Jackson's module, a primitive-valued adapter map is a bean
with the property `empty`, `{"empty":false}`, which is also what Eclipse's own classes give without the module.

This is a property of that module and of its version, and not a defect of the adapters. The artifact
`j4work-collections-eclipse-jackson3` reads the adapters and writes them, so that they round trip.

## The Eclipse artifact writes and reads on its own

The artifact does not depend on Jackson's Eclipse Collections module. A user who needs only the adapters adds one
dependency and no other, and the artifact keeps working if that module changes. It claims only the ten concrete
adapter classes with a primitive key, the maps and the sets, and it never claims an interface or a class of Eclipse
Collections. Both modules can therefore be registered with one mapper, in either order: Jackson's module keeps what is
Eclipse's, this one keeps what is ours, and the JSON that the two write for an adapter is the same. The two generic
adapters, `EclipseObjectObjectConcurrentHashMap` and `EclipseObjectConcurrentHashSet`, are a `java.util.Map` and a
`java.util.Set` and are left to Jackson.

## The fastutil adapters have no artifact

The interfaces of fastutil extend `java.util.Map` and `java.util.Set`. Jackson therefore writes and reads the twenty-two
adapters of `j4work-collections-fastutil` as it does any map and set, with a plain mapper and with no module, and
registering Jackson's fastutil module beside them changes nothing in the JSON. The keys and the values are boxed on the
way.

An artifact could write and read these classes without boxing, as the artifact for the Eclipse adapters does. It would
differ from plain Jackson only in avoiding the boxing: how much faster that is has not been measured, and this page
makes no claim about it. Such an artifact can be added without changing the JSON, so nothing that a user writes today
would have to change.

## What a read matches, and what the JSON leaves out

A collection is read only when the type that is asked for is exactly one of the types that the module names; for the
Eclipse adapters that is exactly the concrete class. A subclass is not read, because the class that is constructed is
the one that is asked for, with its constructor without arguments, and a subclass may not have one or may mean something
else by it. A collection is written by matching its type, so a subclass of a supported class is written as its parent
is: writing needs no constructor and no knowledge of what the subclass adds.

The table policy of a collection is not part of the JSON. The policy says how one instance sizes its table in one
process; it is not content, and leaving it out keeps the JSON that of any map or set, which another program, or another
map class, can read. A collection that is read has the default policy. A reader that wants another one constructs the
collection with that policy and reads into it with `readerForUpdating`.

## Which Jackson

The Jackson support is for Jackson 3, the packages `tools.jackson`, in the version 3.3.0 against which it is built and
tested, and for Jackson 2, the packages `com.fasterxml.jackson`, in the sections below. The artifacts are
`j4work-collections-jackson3` for the primitive maps and sets of the library and
`j4work-collections-eclipse-jackson3` for the Eclipse adapters. The fastutil adapters have no artifact of their own,
for the reason above.

## Two artifacts for each line of Jackson

The Jackson 2 line has its own two artifacts, `j4work-collections-jackson2` and
`j4work-collections-eclipse-jackson2`, beside the two of Jackson 3, and an artifact serves one line. One artifact
with both lines inside would put the packages of both lines on the class path of every user, who has one of them, and
the two lines share `jackson-annotations`, so that a class path with both is the place where their versions have to
agree. With one artifact for each line, a user adds the one that names the Jackson that the application already has, and
the artifact requires no class of the other line. The classes keep their names in both lines, `J4workCollectionsModule`
and `J4workCollectionsEclipseModule`, so that the registration of a module reads the same in both lines apart from its
import, and the JSON that the two lines write is the same text.

## The Jackson 2 modules are built against 2.21

The two modules of the Jackson 2 line are built and tested against `jackson-databind` 2.21.9, and not against the
newest line. Jackson promises a module only for its own minor line and tries to keep it working with the next, so a
module built against the newest line gives the user of an older line nothing to rely on, while one built against
2.21 is the one for that line. 2.21 is the long-term-support line of Jackson 2. That the modules also run against a
newer line is tested, not promised: the round trips of the fastutil adapters and of the native image run with Jackson
2.23.0.

## The Jackson 2 line has no fastutil artifact either

For the same reason as in Jackson 3, the fastutil adapters have no artifact in the Jackson 2 line. A plain Jackson 2
mapper writes and reads the twenty-two adapters, with the last value of a duplicate key and a stored `null`, so there is
nothing that a module of ours has to make work, and an artifact would differ from plain Jackson only in avoiding the
boxing, which has not been measured. Jackson's own 2.x datatype modules, as listed at Maven Central when this page was
written (December 2026), include none for fastutil, so there is no module of Jackson to register beside the adapters
either.

## What differs between the two lines without our module

Two things differ. Where Jackson 3 reads a primitive adapter map from `{"1":10,"2":20}` as an empty map, Jackson 2
refuses the input with an `UnrecognizedPropertyException`, because Jackson 2 fails on an unknown property by default
and Jackson 3 does not. And Jackson's Eclipse Collections module of the 2.x line reads the interfaces of Eclipse
Collections only: it reads `MutableIntLongMap` and refuses the concrete class `IntLongHashMap`. Neither is a defect of
the adapters, because Eclipse's own `IntLongHashMap` is refused in the same way. A primitive adapter set read from
`[1,2]` and a primitive adapter map written without a module are the same in both lines: the set is refused with a
`MismatchedInputException` and the map is written as `{"empty":false}`.

## A mapper with one of our modules is not serializable

The mapper of Jackson 2 is `Serializable`. A mapper with either of our two modules registered is not: writing it to an
`ObjectOutputStream` throws a `NotSerializableException` that names the class of the module's deserializer lookup. The
same holds for a mapper with only Jackson's own Eclipse Collections module, and we leave it so. A mapper is
configuration that is built where it is needed and is not passed on as a stream, and our Eclipse module does as the
module of Jackson that it stands beside. Making the lookup classes serializable would put a serialized form on classes
that exist only to be looked up.