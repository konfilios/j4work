// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Iterator;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.j4work.function.LongObjectConsumer;
import org.j4work.function.LongObjectPredicate;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code LongObjectMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedLongObjectMap<V> implements LongObjectMap<V> {

    @Override
    public V[] valuesToArray(V[] into) {
        return entries.values().toArray(into);
    }

    private final Map<Long, V> entries = new HashMap<>();

    @Override
    @Nullable
    public V get(long key) {
        return entries.get(key);
    }

    @Override
    @Nullable
    public V getOrDefault(long key, @Nullable V defaultValue) {
        return entries.getOrDefault(key, defaultValue);
    }

    @Override
    public boolean containsValue(Object value) {
        return entries.containsValue(value);
    }

    @Override
    @Nullable
    public V put(long key, V value) {
        return entries.put(key, value);
    }

    @Override
    @Nullable
    public V putIfAbsent(long key, V value) {
        return entries.putIfAbsent(key, value);
    }

    @Override
    public void putAll(LongObjectMap<? extends V> source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(long[] keys, V[] values) {
        Objects.requireNonNull(keys, "keys");
        Objects.requireNonNull(values, "values");
        if (keys.length != values.length) {
            throw new IllegalArgumentException(
                    "keys and values differ in length: keys has " + keys.length + ", values has " + values.length);
        }
        for (int index = 0; index < keys.length; index++) {
            entries.put(
                    keys[index],
                    Objects.requireNonNull(
                            values[index], "values[" + index + "] is null, the value of key " + keys[index]));
        }
    }

    @Override
    public void putAll(Map<? extends Long, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Long, ? extends V> entry : source.entrySet()) {
            entries.put(
                    Objects.requireNonNull(entry.getKey(), "source holds a null key"),
                    Objects.requireNonNull(entry.getValue(), "source maps key " + entry.getKey() + " to null"));
        }
    }

    @Override
    @Nullable
    public V remove(long key) {
        return entries.remove(key);
    }

    @Override
    public boolean remove(long key, Object value) {
        return entries.remove(key, value);
    }

    @Override
    @Nullable
    public V replace(long key, V value) {
        return entries.replace(key, value);
    }

    @Override
    public boolean replace(long key, V oldValue, V newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    @Nullable
    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.apply(entryKey));
    }

    @Override
    @Nullable
    public V computeIfPresent(
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        return entries.computeIfPresent(key,
                (entryKey, entryValue) -> remappingFunction.apply(entryKey, entryValue));
    }

    @Override
    @Nullable
    public V compute(
            long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return entries.compute(key, (entryKey, entryValue) -> remappingFunction.apply(entryKey, entryValue));
    }

    @Override
    @Nullable
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return entries.merge(key, value, remappingFunction);
    }

    @Override
    public void forEach(LongObjectConsumer<? super V> action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(LongObjectPredicate<? super V> predicate) {
        for (final Map.Entry<Long, V> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongObjectPredicate<? super V> filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(LongObjectToObjectFunction<? super V, ? extends V> function) {
        entries.replaceAll((entryKey, entryValue) -> function.apply(entryKey, entryValue));
    }

    @Override
    public Iterator<V> valueIterator() {
        return entries.values().iterator();
    }

    @Override
    public Stream<V> valueStream() {
        return entries.values().stream();
    }

    @Override
    public <T> Stream<T> stream(LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof LongObjectMap<?> that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> value.equals(entries.get(key)));
    }

    @Override
    public boolean containsKey(long key) {
        return entries.containsKey(key);
    }

    @Override
    public long[] keysToArray() {
        return entries.keySet().stream().mapToLong(Long::longValue).toArray();
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    @Override
    public void clear() {
        entries.clear();
    }

    @Override
    public PrimitiveIterator.OfLong keyIterator() {
        return entries.keySet().stream().mapToLong(Long::longValue).iterator();
    }

    @Override
    public EnhancedLongStream keyStream() {
        return EnhancedLongStream.of(entries.keySet().stream().mapToLong(Long::longValue));
    }

    @Override
    public int hashCode() {
        return entries.hashCode();
    }

    @Override
    public String toString() {
        return entries.toString();
    }
}
