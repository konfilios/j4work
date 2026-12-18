package org.j4work.collections.chm.primitive;

import static java.util.stream.Collector.Characteristics.CONCURRENT;
import static java.util.stream.Collector.Characteristics.IDENTITY_FINISH;
import static java.util.stream.Collector.Characteristics.UNORDERED;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongFunction;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentLongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.stream.IntCollector;
import org.j4work.collections.primitive.stream.LongCollector;

/**
 * Collectors of the primitive concurrent collections: static factories that collect a stream into a concurrent
 * primitive set ({@code ConcurrentIntSet}, {@code ConcurrentLongSet}) or a concurrent primitive map ({@code
 * ConcurrentIntObjectMap}, {@code ConcurrentLongDoubleMap} and the others), without boxing a key or a primitive value.
 *
 * <p>Each collection has two forms. From an object stream, the factory returns a JDK {@code Collector} with the
 * characteristics {@code CONCURRENT}, {@code UNORDERED} and {@code IDENTITY_FINISH}, built from functions of the
 * element that give the key and the value; a parallel object stream fills one shared collection. From an {@code
 * EnhancedIntStream} or an {@code EnhancedLongStream}, the factory returns an {@code IntCollector} or a {@code
 * LongCollector}, in which the element itself is the key (or the set element); the collector is concurrent, so a
 * parallel enhanced stream accumulates every element into one shared collection and calls no combiner.
 *
 * <p>A key that occurs twice is an error unless a merge function is given: the collection fails with an {@code
 * IllegalStateException} whose message names the key and both values, as {@code Collectors.toMap} does. The collections
 * are the library's own classes, each created empty by its constructor without arguments; the declared result types are
 * the concurrent interfaces.
 */
public class PrimitiveCollectors {

    private PrimitiveCollectors() {
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntSet}: each element contributes the int
     * that {@code element} gives for it. An int that occurs more than once is stored once.
     *
     * <p>A parallel stream fills one shared set: the collector is {@code CONCURRENT} and {@code UNORDERED}, so the
     * combiner is not called.
     *
     * <p>Example: {@code names.collect(PrimitiveCollectors.toIntSet(String::length))}.
     *
     * @param element gives the int to store for an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntSet}
     * @throws NullPointerException if {@code element} is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntSet> toIntSet(ToIntFunction<? super T> element) {
        Objects.requireNonNull(element, "element");
        return concurrentCollector(IntConcurrentHashSet::new, (set, item) -> set.add(element.applyAsInt(item)),
                PrimitiveCollectors::union);
    }

    /**
     * Collects the elements of an {@code EnhancedIntStream} into a new {@code ConcurrentIntSet}. An element that occurs
     * more than once is stored once. A parallel stream accumulates into one shared set.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntSet())}.
     *
     * @return a collector into a new {@code ConcurrentIntSet}
     */
    public static IntCollector<ConcurrentIntSet> toIntSet() {
        return IntCollector.ofConcurrent(IntConcurrentHashSet::new, ConcurrentIntSet::add,
                PrimitiveCollectors::union);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongSet}: each element contributes the long
     * that {@code element} gives for it. A long that occurs more than once is stored once.
     *
     * <p>A parallel stream fills one shared set: the collector is {@code CONCURRENT} and {@code UNORDERED}, so the
     * combiner is not called.
     *
     * <p>Example: {@code names.collect(PrimitiveCollectors.toLongSet(String::length))}.
     *
     * @param element gives the long to store for an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongSet}
     * @throws NullPointerException if {@code element} is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongSet> toLongSet(ToLongFunction<? super T> element) {
        Objects.requireNonNull(element, "element");
        return concurrentCollector(LongConcurrentHashSet::new, (set, item) -> set.add(element.applyAsLong(item)),
                PrimitiveCollectors::union);
    }

    /**
     * Collects the elements of an {@code EnhancedLongStream} into a new {@code ConcurrentLongSet}. An element that
     * occurs more than once is stored once. A parallel stream accumulates into one shared set.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongSet())}.
     *
     * @return a collector into a new {@code ConcurrentLongSet}
     */
    public static LongCollector<ConcurrentLongSet> toLongSet() {
        return LongCollector.ofConcurrent(LongConcurrentHashSet::new, ConcurrentLongSet::add,
                PrimitiveCollectors::union);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntObjectMap<V>}: each element is mapped to
     * a key by {@code key} and to a value by {@code value}. A null value from {@code value} fails with a {@code
     * NullPointerException}, because the map rejects a null value.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntObjectMap(Person::id, Person::name))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentIntObjectMap<V>}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T, V> Collector<T, ?, ConcurrentIntObjectMap<V>> toIntObjectMap(
            ToIntFunction<? super T> key, Function<? super T, ? extends V> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(IntObjectConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsInt(item), value.apply(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntObjectMap<V>}: each element is mapped to
     * a key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined
     * by {@code merge}, which receives the value already stored and the new one. A null value from {@code value} fails
     * with a {@code NullPointerException}, because the map rejects a null value.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntObjectMap(Person::id, Person::name, String::concat))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentIntObjectMap<V>}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T, V> Collector<T, ?, ConcurrentIntObjectMap<V>> toIntObjectMap(
            ToIntFunction<? super T> key, Function<? super T, ? extends V> value, BinaryOperator<V> merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(IntObjectConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsInt(item), value.apply(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedIntStream} as the keys of a new {@code ConcurrentIntObjectMap<V>}; the
     * value of an element is what {@code value} gives for it. A null value from {@code value} fails with a {@code
     * NullPointerException}, because the map rejects a null value.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntObjectMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentIntObjectMap<V>}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static <V> IntCollector<ConcurrentIntObjectMap<V>> toIntObjectMap(IntFunction<? extends V> value) {
        Objects.requireNonNull(value, "value");
        return IntCollector.ofConcurrent(IntObjectConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.apply(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntIntMap}: each element is mapped to a key
     * by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntIntMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntIntMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntIntMap> toIntIntMap(
            ToIntFunction<? super T> key, ToIntFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(IntIntConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsInt(item), value.applyAsInt(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntIntMap}: each element is mapped to a key
     * by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntIntMap(Person::id, Person::score, Integer::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntIntMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntIntMap> toIntIntMap(
            ToIntFunction<? super T> key, ToIntFunction<? super T> value, IntBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(IntIntConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsInt(item), value.applyAsInt(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedIntStream} as the keys of a new {@code ConcurrentIntIntMap}; the value
     * of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntIntMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentIntIntMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static IntCollector<ConcurrentIntIntMap> toIntIntMap(IntUnaryOperator value) {
        Objects.requireNonNull(value, "value");
        return IntCollector.ofConcurrent(IntIntConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsInt(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntLongMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntLongMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntLongMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntLongMap> toIntLongMap(
            ToIntFunction<? super T> key, ToLongFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(IntLongConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsInt(item), value.applyAsLong(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntLongMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntLongMap(Person::id, Person::score, Long::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntLongMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntLongMap> toIntLongMap(
            ToIntFunction<? super T> key, ToLongFunction<? super T> value, LongBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(IntLongConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsInt(item), value.applyAsLong(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedIntStream} as the keys of a new {@code ConcurrentIntLongMap}; the
     * value of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntLongMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentIntLongMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static IntCollector<ConcurrentIntLongMap> toIntLongMap(IntToLongFunction value) {
        Objects.requireNonNull(value, "value");
        return IntCollector.ofConcurrent(IntLongConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsLong(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntDoubleMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntDoubleMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntDoubleMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntDoubleMap> toIntDoubleMap(
            ToIntFunction<? super T> key, ToDoubleFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(IntDoubleConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsInt(item), value.applyAsDouble(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentIntDoubleMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntDoubleMap(Person::id, Person::score, Double::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentIntDoubleMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentIntDoubleMap> toIntDoubleMap(
            ToIntFunction<? super T> key, ToDoubleFunction<? super T> value, DoubleBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(IntDoubleConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsInt(item), value.applyAsDouble(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedIntStream} as the keys of a new {@code ConcurrentIntDoubleMap}; the
     * value of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toIntDoubleMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentIntDoubleMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static IntCollector<ConcurrentIntDoubleMap> toIntDoubleMap(IntToDoubleFunction value) {
        Objects.requireNonNull(value, "value");
        return IntCollector.ofConcurrent(IntDoubleConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsDouble(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongObjectMap<V>}: each element is mapped
     * to a key by {@code key} and to a value by {@code value}. A null value from {@code value} fails with a {@code
     * NullPointerException}, because the map rejects a null value.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongObjectMap(Person::id, Person::name))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentLongObjectMap<V>}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T, V> Collector<T, ?, ConcurrentLongObjectMap<V>> toLongObjectMap(
            ToLongFunction<? super T> key, Function<? super T, ? extends V> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(LongObjectConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsLong(item), value.apply(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongObjectMap<V>}: each element is mapped
     * to a key by {@code key} and to a value by {@code value}, and the values of elements with the same key are
     * combined by {@code merge}, which receives the value already stored and the new one. A null value from {@code
     * value} fails with a {@code NullPointerException}, because the map rejects a null value.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongObjectMap(Person::id, Person::name,
     * String::concat))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentLongObjectMap<V>}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T, V> Collector<T, ?, ConcurrentLongObjectMap<V>> toLongObjectMap(
            ToLongFunction<? super T> key, Function<? super T, ? extends V> value, BinaryOperator<V> merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(LongObjectConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsLong(item), value.apply(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedLongStream} as the keys of a new {@code ConcurrentLongObjectMap<V>};
     * the value of an element is what {@code value} gives for it. A null value from {@code value} fails with a {@code
     * NullPointerException}, because the map rejects a null value.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongObjectMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @param <V> the type of the values
     * @return a collector into a new {@code ConcurrentLongObjectMap<V>}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static <V> LongCollector<ConcurrentLongObjectMap<V>> toLongObjectMap(LongFunction<? extends V> value) {
        Objects.requireNonNull(value, "value");
        return LongCollector.ofConcurrent(LongObjectConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.apply(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongIntMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongIntMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongIntMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongIntMap> toLongIntMap(
            ToLongFunction<? super T> key, ToIntFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(LongIntConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsLong(item), value.applyAsInt(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongIntMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongIntMap(Person::id, Person::score, Integer::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongIntMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongIntMap> toLongIntMap(
            ToLongFunction<? super T> key, ToIntFunction<? super T> value, IntBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(LongIntConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsLong(item), value.applyAsInt(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedLongStream} as the keys of a new {@code ConcurrentLongIntMap}; the
     * value of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongIntMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentLongIntMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static LongCollector<ConcurrentLongIntMap> toLongIntMap(LongToIntFunction value) {
        Objects.requireNonNull(value, "value");
        return LongCollector.ofConcurrent(LongIntConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsInt(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongLongMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongLongMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongLongMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongLongMap> toLongLongMap(
            ToLongFunction<? super T> key, ToLongFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(LongLongConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsLong(item), value.applyAsLong(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongLongMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongLongMap(Person::id, Person::score, Long::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongLongMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongLongMap> toLongLongMap(
            ToLongFunction<? super T> key, ToLongFunction<? super T> value, LongBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(LongLongConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsLong(item), value.applyAsLong(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedLongStream} as the keys of a new {@code ConcurrentLongLongMap}; the
     * value of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongLongMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentLongLongMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static LongCollector<ConcurrentLongLongMap> toLongLongMap(LongUnaryOperator value) {
        Objects.requireNonNull(value, "value");
        return LongCollector.ofConcurrent(LongLongConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsLong(element)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongDoubleMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}.
     *
     * <p>If two elements give the same key, the collection fails with an {@code IllegalStateException} whose message
     * names the key and both values, in the form of {@code Collectors.toMap}. The duplicate is detected atomically by
     * {@code putIfAbsent}, so it is detected in a parallel stream too. A parallel stream fills one shared map: the
     * collector is {@code CONCURRENT} and {@code UNORDERED}, so the combiner is not called.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongDoubleMap(Person::id, Person::score))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongDoubleMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongDoubleMap> toLongDoubleMap(
            ToLongFunction<? super T> key, ToDoubleFunction<? super T> value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return concurrentCollector(LongDoubleConcurrentHashMap::new,
                (map, item) -> putDistinct(map, key.applyAsLong(item), value.applyAsDouble(item)),
                PrimitiveCollectors::combineDistinct);
    }

    /**
     * Collects the elements of an object stream into a new {@code ConcurrentLongDoubleMap}: each element is mapped to a
     * key by {@code key} and to a value by {@code value}, and the values of elements with the same key are combined by
     * {@code merge}, which receives the value already stored and the new one.
     *
     * <p>The combination is the map's {@code merge}, so it is atomic for one key. A parallel stream fills one shared
     * map in no defined order, so {@code merge} must be associative and commutative.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongDoubleMap(Person::id, Person::score, Double::sum))}.
     *
     * @param key gives the key of an element
     * @param value gives the value of an element
     * @param merge combines the value already stored for a key with a new one
     * @param <T> the type of the elements
     * @return a collector into a new {@code ConcurrentLongDoubleMap}
     * @throws NullPointerException if an argument is null; the message names it
     */
    public static <T> Collector<T, ?, ConcurrentLongDoubleMap> toLongDoubleMap(
            ToLongFunction<? super T> key, ToDoubleFunction<? super T> value, DoubleBinaryOperator merge) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(merge, "merge");
        return concurrentCollector(LongDoubleConcurrentHashMap::new,
                (map, item) -> map.merge(key.applyAsLong(item), value.applyAsDouble(item), merge),
                (target, source) -> combineMerging(target, source, merge));
    }

    /**
     * Collects the elements of an {@code EnhancedLongStream} as the keys of a new {@code ConcurrentLongDoubleMap}; the
     * value of an element is what {@code value} gives for it.
     *
     * <p>An element that occurs twice is a duplicate key: the collection fails with an {@code IllegalStateException}
     * whose message names the key and both values, as {@code Collectors.toMap} does, detected atomically by {@code
     * putIfAbsent}. A parallel stream accumulates into one shared map, and a duplicate key is refused as on an
     * object stream.
     *
     * <p>Example: {@code stream.collect(PrimitiveCollectors.toLongDoubleMap(id -> scores[id]))}.
     *
     * @param value gives the value of an element
     * @return a collector into a new {@code ConcurrentLongDoubleMap}
     * @throws NullPointerException if {@code value} is null; the message names it
     */
    public static LongCollector<ConcurrentLongDoubleMap> toLongDoubleMap(LongToDoubleFunction value) {
        Objects.requireNonNull(value, "value");
        return LongCollector.ofConcurrent(LongDoubleConcurrentHashMap::new,
                (map, element) -> putDistinct(map, element, value.applyAsDouble(element)),
                PrimitiveCollectors::combineDistinct);
    }

    private static <T, R> Collector<T, ?, R> concurrentCollector(Supplier<R> supplier,
            BiConsumer<R, T> accumulator, BinaryOperator<R> combiner) {
        return Collector.of(supplier, accumulator, combiner, CONCURRENT, UNORDERED, IDENTITY_FINISH);
    }

    private static IllegalStateException duplicateKey(Object key, Object previous, Object value) {
        return new IllegalStateException("Duplicate key " + key + " (attempted merging values " + previous
                + " and " + value + ")");
    }

    private static ConcurrentIntSet union(ConcurrentIntSet target, ConcurrentIntSet source) {
        target.addAll(source);
        return target;
    }

    private static ConcurrentLongSet union(ConcurrentLongSet target, ConcurrentLongSet source) {
        target.addAll(source);
        return target;
    }

    private static <V> void putDistinct(ConcurrentIntObjectMap<V> map, int key, V value) {
        final V previous = map.putIfAbsent(key, value);
        if (previous != null) {
            throw duplicateKey(key, previous, value);
        }
    }

    private static <V> ConcurrentIntObjectMap<V> combineDistinct(
            ConcurrentIntObjectMap<V> target, ConcurrentIntObjectMap<V> source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static <V> ConcurrentIntObjectMap<V> combineMerging(
            ConcurrentIntObjectMap<V> target, ConcurrentIntObjectMap<V> source, BinaryOperator<V> merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentIntIntMap map, int key, int value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentIntIntMap combineDistinct(
            ConcurrentIntIntMap target, ConcurrentIntIntMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentIntIntMap combineMerging(
            ConcurrentIntIntMap target, ConcurrentIntIntMap source, IntBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentIntLongMap map, int key, long value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentIntLongMap combineDistinct(
            ConcurrentIntLongMap target, ConcurrentIntLongMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentIntLongMap combineMerging(
            ConcurrentIntLongMap target, ConcurrentIntLongMap source, LongBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentIntDoubleMap map, int key, double value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentIntDoubleMap combineDistinct(
            ConcurrentIntDoubleMap target, ConcurrentIntDoubleMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentIntDoubleMap combineMerging(
            ConcurrentIntDoubleMap target, ConcurrentIntDoubleMap source, DoubleBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static <V> void putDistinct(ConcurrentLongObjectMap<V> map, long key, V value) {
        final V previous = map.putIfAbsent(key, value);
        if (previous != null) {
            throw duplicateKey(key, previous, value);
        }
    }

    private static <V> ConcurrentLongObjectMap<V> combineDistinct(
            ConcurrentLongObjectMap<V> target, ConcurrentLongObjectMap<V> source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static <V> ConcurrentLongObjectMap<V> combineMerging(
            ConcurrentLongObjectMap<V> target, ConcurrentLongObjectMap<V> source, BinaryOperator<V> merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentLongIntMap map, long key, int value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentLongIntMap combineDistinct(
            ConcurrentLongIntMap target, ConcurrentLongIntMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentLongIntMap combineMerging(
            ConcurrentLongIntMap target, ConcurrentLongIntMap source, IntBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentLongLongMap map, long key, long value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentLongLongMap combineDistinct(
            ConcurrentLongLongMap target, ConcurrentLongLongMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentLongLongMap combineMerging(
            ConcurrentLongLongMap target, ConcurrentLongLongMap source, LongBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }

    private static void putDistinct(ConcurrentLongDoubleMap map, long key, double value) {
        if (!map.putIfAbsent(key, value)) {
            throw duplicateKey(key, map.getOrDefault(key, value), value);
        }
    }

    private static ConcurrentLongDoubleMap combineDistinct(
            ConcurrentLongDoubleMap target, ConcurrentLongDoubleMap source) {
        source.forEach((key, value) -> putDistinct(target, key, value));
        return target;
    }

    private static ConcurrentLongDoubleMap combineMerging(
            ConcurrentLongDoubleMap target, ConcurrentLongDoubleMap source, DoubleBinaryOperator merge) {
        source.forEach((key, value) -> target.merge(key, value, merge));
        return target;
    }
}
