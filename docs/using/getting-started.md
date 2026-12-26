# Getting started

Up: [using the library](README.md).

This page takes you from nothing to a running program: what you need, the dependency, which artifact suits which need,
and a first program of four short examples. Which class to choose for a given need is on
[choosing a class](choosing-a-class.md).

## What you need

Java 17 or newer. The jars have no dependency besides each other and the annotations jar of JSpecify, which Maven and
Gradle resolve by themselves.

## The dependency

The library is on Maven Central, and the dependency is

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections</artifactId>
  <version>1.1.0</version>
</dependency>
```

or, with Gradle,

```kotlin
implementation("org.j4work.collections:j4work-collections:1.1.0")
```

It brings two more jars with it: `j4work-collections-api`, the interfaces of the primitive maps and sets, and
`j4work-function`, their functional interfaces.

The Javadoc of every artifact is on [javadoc.io](https://javadoc.io/doc/org.j4work.collections/j4work-collections).

## One version for all the artifacts

A program that uses several artifacts writes their version once by importing the bill of materials,
`org.j4work:j4work-bom`, which lists every published jar at the version of the release:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.j4work</groupId>
      <artifactId>j4work-bom</artifactId>
      <version>1.1.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

A dependency then needs no version:

```xml
<dependency>
  <groupId>org.j4work.collections</groupId>
  <artifactId>j4work-collections</artifactId>
</dependency>
```

The bill of materials manages only the jars of this project and nothing of other libraries.

## Which artifact for which need

The artifacts have the group id `org.j4work.collections`, except `j4work-function`, whose group id is
`org.j4work.function`. The first row is the one every
program needs; the others are added for one purpose each, and the linked page gives the dependency to write.

| Artifact | Add it when | Page |
|----------|-------------|------|
| `j4work-collections` | always: it is the library | this page |
| `j4work-function` | never by itself: it comes with `j4work-collections` | [interfaces](primitive-interfaces.md) |
| `j4work-collections-api` | never by itself: it comes with `j4work-collections` | [interfaces](primitive-interfaces.md) |
| `j4work-collections-eclipse` | the program uses the interfaces of Eclipse Collections | [Eclipse Collections adapters](eclipse-collections-adapters.md) |
| `j4work-collections-fastutil` | the program uses the interfaces of fastutil | [fastutil adapters](fastutil-adapters.md) |
| `j4work-collections-jackson3` | JSON of the primitive maps and sets with Jackson 3 | [Jackson modules](jackson.md) |
| `j4work-collections-jackson2` | the same with Jackson 2 | [Jackson modules](jackson.md) |
| `j4work-collections-eclipse-jackson3` | JSON of the Eclipse Collections adapters with Jackson 3 | [Jackson modules of the adapters](jackson-adapters.md) |
| `j4work-collections-eclipse-jackson2` | the same with Jackson 2 | [Jackson modules of the adapters](jackson-adapters.md) |

## A first program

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

A set of objects is a `java.util.Set`:

```java
Set<String> seen = new ObjectConcurrentHashSet<>();
boolean first = seen.add("a");          // true
boolean again = seen.add("a");          // false
```

A map with object keys is a `java.util.concurrent.ConcurrentMap`:

```java
ConcurrentMap<String, Integer> counts = new ViewlessConcurrentHashMap<>();
counts.merge("a", 1, Integer::sum);
Integer count = counts.get("a");        // 1
```

That map is for programs with very many small maps. A program with a few large maps should use the JDK's
`ConcurrentHashMap`, which this library does not duplicate; [choosing a class](choosing-a-class.md) says why.

## Declare the interface, construct the class

`ViewlessConcurrentHashMap` implements `java.util.concurrent.ConcurrentMap`, and
`ObjectConcurrentHashSet` implements `java.util.Set`: each can stand wherever the interface is asked for. The primitive
maps and sets implement no `java.util` interface, because a `Map<Integer, V>` would box every key; they implement the
interfaces of `j4work-collections-api` (`IntObjectMap`, `ConcurrentLongSet` and the others), which have methods
that take and return primitives. A lookup through a variable of the interface type measured 1.03 to 1.08 of the
same lookup through the class, see [what a call through an interface
costs](../measurements/experiments/results-2026-12-08-interface-call.md). Which interface to declare, and which classes
implement it, is on [the interfaces of the primitive collections](primitive-interfaces.md).

## Where to go next

- [Choosing a class](choosing-a-class.md): which class suits which need.
- [Sorted collections](sorted-collections.md): the skip list maps and sets that keep `int` and `long` keys in order.
- [Tuning](../how-it-works/18-tuning.md): what a constructor argument changes.
- [Eclipse Collections adapters](eclipse-collections-adapters.md) and [fastutil adapters](fastutil-adapters.md): the
  classes for programs written against those libraries.
- [Jackson modules](jackson.md): JSON of the primitive maps and sets.
- [GraalVM native image](native-image.md): what serialization needs in a native image.
- [Published API and stability](published-api-and-stability.md): what the promise covers.
