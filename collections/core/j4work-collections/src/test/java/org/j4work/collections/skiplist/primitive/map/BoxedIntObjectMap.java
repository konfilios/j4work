// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Iterator;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import org.j4work.function.IntObjectConsumer;
import org.j4work.function.IntObjectPredicate;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code IntObjectMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedIntObjectMap<V> implements IntObjectMap<V> {

    @Override
    public V[] valuesToArray(V[] into) {
        return entries.values().toArray(into);
    }

    private final Map<Integer, V> entries = new HashMap<>();

    @Override
    @Nullable
    public V get(int key) {
        return entries.get(key);
    }

    @Override
    @Nullable
    public V getOrDefault(int key, @Nullable V defaultValue) {
        return entries.getOrDefault(key, defaultValue);
    }

    @Override
    public boolean containsValue(Object value) {
        return entries.containsValue(value);
    }

    @Override
    @Nullable
    public V put(int key, V value) {
        return entries.put(key, value);
    }

    @Override
    @Nullable
    public V putIfAbsent(int key, V value) {
        return entries.putIfAbsent(key, value);
    }

    @Override
    public void putAll(IntObjectMap<? extends V> source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(int[] keys, V[] values) {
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
    public void putAll(Map<? extends Integer, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            entries.put(
                    Objects.requireNonNull(entry.getKey(), "source holds a null key"),
                    Objects.requireNonNull(entry.getValue(), "source maps key " + entry.getKey() + " to null"));
        }
    }

    @Override
    @Nullable
    public V remove(int key) {
        return entries.remove(key);
    }

    @Override
    public boolean remove(int key, Object value) {
        return entries.remove(key, value);
    }

    @Override
    @Nullable
    public V replace(int key, V value) {
        return entries.replace(key, value);
    }

    @Override
    public boolean replace(int key, V oldValue, V newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    @Nullable
    public V computeIfAbsent(int key, IntFunction<? extends V> mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.apply(entryKey));
    }

    @Override
    @Nullable
    public V computeIfPresent(
            int key, IntObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        return entries.computeIfPresent(key,
                (entryKey, entryValue) -> remappingFunction.apply(entryKey, entryValue));
    }

    @Override
    @Nullable
    public V compute(
            int key, IntObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return entries.compute(key, (entryKey, entryValue) -> remappingFunction.apply(entryKey, entryValue));
    }

    @Override
    @Nullable
    public V merge(int key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return entries.merge(key, value, remappingFunction);
    }

    @Override
    public void forEach(IntObjectConsumer<? super V> action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(IntObjectPredicate<? super V> predicate) {
        for (final Map.Entry<Integer, V> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntObjectPredicate<? super V> filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(IntObjectToObjectFunction<? super V, ? extends V> function) {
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
    public <T> Stream<T> stream(IntObjectToObjectFunction<? super V, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof IntObjectMap<?> that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> value.equals(entries.get(key)));
    }

    @Override
    public boolean containsKey(int key) {
        return entries.containsKey(key);
    }

    @Override
    public int[] keysToArray() {
        return entries.keySet().stream().mapToInt(Integer::intValue).toArray();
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
    public PrimitiveIterator.OfInt keyIterator() {
        return entries.keySet().stream().mapToInt(Integer::intValue).iterator();
    }

    @Override
    public EnhancedIntStream keyStream() {
        return EnhancedIntStream.of(entries.keySet().stream().mapToInt(Integer::intValue));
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
