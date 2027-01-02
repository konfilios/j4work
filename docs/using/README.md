# Using the library

Up: [documentation](../README.md).

This area is for a developer who wants to use j4work-collections in a program: which class fits which need, and what
the library promises about its API. The manual chapters and the scorecard that back the advice are listed below as
further reading.

| Page | What it answers |
|------|-----------------|
| [Getting started](getting-started.md) | How to get from nothing to a running program: the dependency, which artifact for which need, and a first program of four short examples. |
| [Choosing a class](choosing-a-class.md) | Which class of the library suits which need, and when the JDK or another library is the better choice. |
| [Sorted collections](sorted-collections.md) | The ten skip list maps and sets of `int` and `long` keys: the operations an order adds (ends, neighbours of a key, ranges, descending traversal, polls), what several threads see, the natural order of the key and the interfaces that state it. |
| [Published API and stability](published-api-and-stability.md) | Which types are published, what the stability promise covers, the subclassing rule, the three remaining `final`s and the gates. |
| [The interfaces of the primitive collections](primitive-interfaces.md) | The two levels of interfaces of the primitive maps and sets, which one to declare, and which classes implement them. |
| [Streams of the primitive collections](primitive-streams.md) | The unboxed streams that a primitive map or set gives, the enhanced stream types and their collectors, and what a stream shows of a collection that changes. |
| [fastutil adapters](fastutil-adapters.md) | The twenty-two classes that implement the interfaces of fastutil on this library's hash tables and skip lists, how to depend on them (with or without the full fastutil jar) and where they differ from fastutil's own classes. |
| [Eclipse Collections adapters](eclipse-collections-adapters.md) | The twelve classes that implement the mutable interfaces of Eclipse Collections on this library's tables, how to depend on them and where they differ from Eclipse's own classes. |
| [Jackson modules](jackson.md) | How to write and read the primitive maps and sets as JSON with Jackson 3 and Jackson 2: the artifacts of both lines, registering the module, the JSON shape of each kind, how keys, values and nulls are read, and what a duplicate key does. |
| [Jackson modules of the adapters](jackson-adapters.md) | How to write and read the adapters for Eclipse Collections and for fastutil as JSON with Jackson 3 and Jackson 2: the artifacts, what is read without them, and the native image. |
| [GraalVM native image](native-image.md) | What serialization needs in a native image, what the jars carry, what the application registers and what has been tested. |

Further reading:

| Page | What it answers |
|------|-----------------|
| [16 Trade-offs](../how-it-works/16-trade-offs.md) | What each class costs and buys on seven axes. |
| [18 Tuning](../how-it-works/18-tuning.md) | What a constructor argument and `parallelismThreshold` change, and what the code fixes. |
| [19 Primitive maps and sets](../how-it-works/19-primitive-maps-and-sets.md) | The primitive maps and sets. |
| [Evaluation framework](../measurements/scorecard/README.md) | How to read the space and time scorecards that compare every structure across size classes and workloads. |
