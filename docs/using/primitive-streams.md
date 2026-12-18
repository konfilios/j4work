# Streams of the primitive collections

Up: [using the library](README.md).

The primitive maps and sets give their contents as streams that never box a key, an element or a primitive value. This
page says what the three methods return, what the stream types add to the ones of the JDK, how a map streams its keys
together with its values, how to collect into a primitive collection or a structure of your own without boxing, and
what a stream shows of a collection that changes while it runs. The interfaces that declare the methods are described
in [the interfaces of the primitive collections](primitive-interfaces.md).

## The three methods

A set has `stream()`, which streams its elements. A map has `keyStream()` for its keys and `valueStream()` for its
values. The type of the result follows the type of what is streamed:

| Collection | Method | Result |
|------------|--------|--------|
| `IntSet`, `ConcurrentIntSet` | `stream()` | `EnhancedIntStream` |
| `LongSet`, `ConcurrentLongSet` | `stream()` | `EnhancedLongStream` |
| a map with `int` keys | `keyStream()` | `EnhancedIntStream` |
| a map with `long` keys | `keyStream()` | `EnhancedLongStream` |
| a map with `int`, `long` or `double` values | `valueStream()` | `EnhancedIntStream`, `EnhancedLongStream` or `EnhancedDoubleStream` |
| a map with object values | `valueStream()` | `Stream<V>` of the JDK |

The elements come in the iteration order of the implementation, which for the hash classes is no particular order, and
the stream is sequential until `parallel()` is called on it. The stream is bound to the collection when the method is
called.

```java
IntDoubleConcurrentHashMap prices = new IntDoubleConcurrentHashMap();
prices.put(1, 9.5);
prices.put(2, 7.25);
prices.put(3, 4.0);
double total = prices.valueStream().sum();
int highestKey = prices.keyStream().max().getAsInt();
```

A map with object values has no primitive to avoid boxing for, so its `valueStream()` is the ordinary `Stream<V>`.

## The enhanced stream types

`EnhancedIntStream`, `EnhancedLongStream` and `EnhancedDoubleStream` are the streams `IntStream`, `LongStream` and
`DoubleStream` of the JDK, and can be used wherever those are expected. Two things are added.

An operation that returns a stream returns an enhanced one. `filter`, `map`, `sorted`, `limit`, `parallel` and the rest
of the operations that return the type of the stream itself return the same enhanced type, and `mapToLong`,
`asDoubleStream` and the other operations that change the primitive return the enhanced type of the new primitive. A
chain therefore stays enhanced from the collection to its end, and the added operation is available at the end of it.
`mapToObj` and `boxed` return the `Stream` of the JDK, since an object stream has no enhanced type.

The added operation is `collect(collector)`, which takes an `IntCollector`, `LongCollector` or `DoubleCollector` and
collects without boxing. A collector holds the three parts that the three-argument `collect` of the JDK takes: a
supplier of a container, an accumulator that takes the container and one primitive, and a combiner that merges two
containers. `collect(collector)` is the same as passing the three parts one by one; the collector only lets a recipe be
written once and passed around. A collector is made with `IntCollector.of(supplier, accumulator, combiner)`, and a null
part is refused with a `NullPointerException` that names it.

```java
IntCollector<long[]> sum = IntCollector.of(
        () -> new long[1],
        (box, key) -> { box[0] += key; },
        (left, right) -> { left[0] += right[0]; });
long keySum = prices.keyStream().parallel().collect(sum)[0];
```

`EnhancedIntStream.of(stream)` wraps any `IntStream` in the enhanced type, and returns the stream itself when it already
is one, so that a method can accept any `IntStream` and still collect with a collector. The same holds for the long and
the double types.

## Weak consistency

A stream of a collection of this library is weakly consistent, as its iterators are. It never throws a
`ConcurrentModificationException`. It reflects the collection at some point at or after the call that made it, so an
entry that is present throughout is met exactly once, and an entry added or removed while the stream runs may or may not
be met. A stream obtained before a `put` and consumed after it is therefore valid, and shows the new entry or not.

The stream does not report a size. The spliterator behind it cannot promise how many elements it will meet, because
another thread can change the count while it runs, so `count()` and `toArray()` traverse the collection instead of
reading a number, and the length of an array they return is the number of elements met.

## Parallel use

`parallel()` on one of these streams makes it split. The collection divides its table into ranges of buckets, and the
parts of the stream are handed to the threads of the common pool of the JDK, each part walking its own ranges without
a lock. A parallel stream of a collection that is being modified keeps the guarantee above: every entry that is present
throughout is met exactly once, in whichever part holds its bucket.

A collector used in a parallel stream is called as the JDK's three-argument `collect` is: the supplier is called once
for each part, the accumulator runs for a part on one thread only, and the combiner merges the containers of two parts.
The container must therefore be mutable and need not be thread-safe, and the combiner must merge the second container
into the first.

## Key-value streams

A map can also stream what a function makes of each of its mappings. `stream(mapper)` takes a function of the key and
the value and returns a `Stream` of what the function returns, so a key and its value are read together without a boxed
key, a boxed value or an entry object. For a map with primitive values the function is an `IntDoubleToObjectFunction`
and its siblings for the other kinds, with the parameters `(int key, double value)`, and for an object-valued map it is
`IntObjectToObjectFunction<V, R>` or `LongObjectToObjectFunction<V, R>`, with the parameters `(key, V value)`. The only
object made for a mapping is the one that the function returns.

```java
Stream<String> labels = prices.stream((key, price) -> key + "=" + price);
List<String> sortedLabels = labels.sorted().toList();
```

The elements come in the iteration order of the implementation, which for the hash classes is no particular order, and
the stream is sequential until `parallel()` is called on it. Nothing is read from the map when `stream(mapper)` returns:
the function is called during the terminal operation, once for each mapping that the traversal meets, on the thread that
runs that part of the stream and outside any lock of the map. A null that the function returns is an element of the
stream, as it is for `Stream.map`, and a null `mapper` is refused by `stream(mapper)` itself with a
`NullPointerException` that names it. The stream is weakly consistent in the sense of [the section on weak
consistency](#weak-consistency), and it reports neither a size nor `NONNULL` nor `DISTINCT`, since the function may
return the same value or null for different keys.

## Collecting into a primitive collection

The class `PrimitiveCollectors` of the package `org.j4work.collections.chm.primitive` holds the collectors that fill a
primitive set or map: `toIntSet`, `toLongSet`, and for each kind of map a method such as `toIntDoubleMap` or
`toLongObjectMap`. Every method comes in two families, for the two kinds of stream.

For an object stream, such as the `Stream<String>` of a list or the result of `stream(mapper)`, the methods return a
`java.util.stream.Collector`. The functions that they take are those of the JDK, such as `ToIntFunction` and
`ToDoubleFunction`, and they give the key and the value of an element. These collectors are `CONCURRENT` and
`UNORDERED`, so a parallel stream does not give each part a container of its own: all the parts put into one shared
collection, which is safe because the collection is concurrent, and no combiner is called.

```java
List<String> words = List.of("apple", "fig", "kiwi", "plum");
ConcurrentIntSet lengths = words.stream().collect(PrimitiveCollectors.toIntSet(String::length));
```

For an enhanced stream (`keyStream()` of an int-keyed map, `stream()` of a set, or any `EnhancedIntStream`), the methods
take no function of the key, since the element itself is the key, and return an `IntCollector` or a `LongCollector`.
They are used with the `collect(collector)` of [the enhanced stream types](#the-enhanced-stream-types): `toIntSet()`,
and `toIntIntMap(value)`, `toIntLongMap(value)`, `toIntDoubleMap(value)` and `toIntObjectMap(value)`, with the same
four for long keys, where `value` is a function of the element.

These collectors are concurrent: `concurrent()` is true, which they get from `IntCollector.ofConcurrent` and
`LongCollector.ofConcurrent`, the counterparts of `of` for a container that is safe to accumulate into from several
threads at once. A parallel enhanced stream collected with a concurrent collector makes one container with the supplier,
folds every element into it, and does not call the combiner; with a collector made by `of`, each part of a parallel
stream collects into a container of its own, as the JDK's three-argument `collect` does, and the parts are combined at
the end. A duplicate key is refused on a parallel enhanced stream as on an object stream.

```java
ConcurrentIntIntMap squares = prices.keyStream().collect(
        PrimitiveCollectors.toIntIntMap(key -> key * key));
```

The result of every method is declared as the concurrent interface of the kind (`ConcurrentIntSet`,
`ConcurrentIntDoubleMap`, `ConcurrentLongObjectMap<V>` and so on), and the object behind it is the library's own class,
created empty by its constructor without arguments.

A key that occurs twice is an error, as it is for `Collectors.toMap`: the collection fails with an
`IllegalStateException` whose message names the key and both values. This holds also for the collectors of an enhanced
stream, where an element that occurs twice is a duplicate key. The check is made with `putIfAbsent`, so it is atomic
when several threads put into one shared map. A collector of a map that is given a merge function as its last argument
combines the two values of a key with it instead, through `merge` of the map, and never fails for a duplicate. A null
value from the value function of an object-valued map is a `NullPointerException`, since the map holds no null.

```java
ConcurrentIntIntMap wordsOfLength = words.stream().collect(
        PrimitiveCollectors.toIntIntMap(String::length, word -> 1, Integer::sum));
```

The set collectors have no duplicates to refuse: an element that occurs twice is stored once. A null function argument
of any of the methods is a `NullPointerException` that names the parameter, thrown when the method is called.

## What a stream costs

For one sequential pass that only reads, the iterator or `forEach` is the faster form: summing the elements of an
`IntConcurrentHashSet` and the keys and the values of an `IntDoubleConcurrentHashMap` took the sequential stream 1.26 to
1.43 times the time of the loop over the primitive iterator, at 10,000 and at 1,000,000 entries. The stream is the form
for pipeline operations and for a parallel pass, which took 0.17 to 0.27 of the iterator's time on the cores of the
host of that run. The run did not measure a boxed stream, and it did not measure a collection that is modified during
the traversal ([results](../measurements/experiments/results-2026-12-10-primitive-stream.md)).

A second run looked for where the time goes. At 10,000 entries the spliterator of the set, traversed directly, took 1.06
times the iterator's time, beside 1.04 for `forEach`, and it took 1.19 when a stream handed it out. The JDK's own
concurrent set shows the same step, 0.83 directly and 1.01 through a stream, so the cost is that of going through a
stream, not of this library's traversal
([results](../measurements/experiments/results-2026-12-10-primitive-stream-cost.md)).

Collecting a parallel enhanced stream of an `int[]` into an `IntLongConcurrentHashMap` took 1.14 times the time of the
JDK's `Collectors.toConcurrentMap` on a boxed stream at 10,000 keys and 0.88 at 1,000,000
([results](../measurements/experiments/results-2026-12-11-primitive-collect.md)).

A sequential sum over the unboxed stream of an `IntConcurrentHashSet` took 1.02 times the time of the JDK's boxed stream
at 10,000 entries and 0.99 at 1,000,000, a difference that the measurement cannot show
([results](../measurements/experiments/results-2026-12-11-primitive-stream-vs-jdk.md)).
