// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.IntToLongFunction;
import java.util.function.LongBinaryOperator;
import org.j4work.function.IntLongConsumer;
import org.j4work.function.IntLongPredicate;
import org.j4work.function.IntLongToLongFunction;
import org.j4work.function.IntLongToObjectFunction;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.map.IntLongMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code IntLongMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedIntLongMap implements IntLongMap {

    private final Map<Integer, Long> entries = new HashMap<>();

    @Override
    public long getOrDefault(int key, long absentValue) {
        return entries.getOrDefault(key, absentValue);
    }

    @Override
    public OptionalLong find(int key) {
        if (!entries.containsKey(key)) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(entries.get(key));
    }

    @Override
    public boolean containsValue(long value) {
        return entries.containsValue(value);
    }

    @Override
    public void put(int key, long value) {
        entries.put(key, value);
    }

    @Override
    public long putOrDefault(int key, long value, long absentValue) {
        final Long previous = entries.put(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean putIfAbsent(int key, long value) {
        return entries.putIfAbsent(key, value) == null;
    }

    @Override
    public long putIfAbsentOrDefault(int key, long value, long absentValue) {
        final Long previous = entries.putIfAbsent(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public void putAll(IntLongMap source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(int[] keys, long[] values) {
        Objects.requireNonNull(keys, "keys");
        Objects.requireNonNull(values, "values");
        if (keys.length != values.length) {
            throw new IllegalArgumentException(
                    "keys and values differ in length: keys has " + keys.length + ", values has " + values.length);
        }
        for (int index = 0; index < keys.length; index++) {
            entries.put(keys[index], values[index]);
        }
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends Long> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends Long> entry : source.entrySet()) {
            entries.put(
                    Objects.requireNonNull(entry.getKey(), "source holds a null key"),
                    Objects.requireNonNull(entry.getValue(), "source maps key " + entry.getKey() + " to null"));
        }
    }

    @Override
    public boolean remove(int key) {
        return entries.remove(key) != null;
    }

    @Override
    public long removeOrDefault(int key, long absentValue) {
        final Long previous = entries.remove(key);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean remove(int key, long value) {
        return entries.remove(key, value);
    }

    @Override
    public boolean replace(int key, long value) {
        return entries.replace(key, value) != null;
    }

    @Override
    public long replaceOrDefault(int key, long value, long absentValue) {
        final Long previous = entries.replace(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean replace(int key, long oldValue, long newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    public long computeIfAbsent(int key, IntToLongFunction mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.applyAsLong(entryKey));
    }

    @Override
    public long merge(int key, long value, LongBinaryOperator remappingFunction) {
        return entries.merge(key, value,
                (oldValue, newValue) -> remappingFunction.applyAsLong(oldValue, newValue));
    }

    @Override
    public long addAndGet(int key, long delta) {
        return entries.merge(key, delta, Long::sum);
    }

    @Override
    public long getAndAdd(int key, long delta) {
        final Long previous = entries.get(key);
        entries.merge(key, delta, Long::sum);
        return previous == null ? 0L : previous;
    }

    @Override
    public long updateValue(int key, long initialIfAbsent, IntLongToLongFunction remappingFunction) {
        final long result = remappingFunction.applyAsLong(key, entries.getOrDefault(key, initialIfAbsent));
        entries.put(key, result);
        return result;
    }

    @Override
    public long compute(int key, long absentValue, IntLongToLongFunction remappingFunction) {
        final long result = remappingFunction.applyAsLong(key, entries.getOrDefault(key, absentValue));
        return settle(key, result, absentValue);
    }

    @Override
    public long computeIfPresent(
            int key, long absentValue, IntLongToLongFunction remappingFunction) {
        if (!entries.containsKey(key)) {
            return absentValue;
        }
        final long result = remappingFunction.applyAsLong(key, entries.get(key));
        return settle(key, result, absentValue);
    }

    @Override
    public OptionalLong computeOptional(
            int key, IntObjectToObjectFunction<OptionalLong, OptionalLong> remappingFunction) {
        final OptionalLong result = remappingFunction.apply(key, find(key));
        if (result.isPresent()) {
            entries.put(key, result.getAsLong());
        } else {
            entries.remove(key);
        }
        return result;
    }

    @Override
    public void forEach(IntLongConsumer action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(IntLongPredicate predicate) {
        for (final Map.Entry<Integer, Long> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(IntLongToLongFunction function) {
        entries.replaceAll((entryKey, entryValue) -> function.applyAsLong(entryKey, entryValue));
    }

    @Override
    public PrimitiveIterator.OfLong valueIterator() {
        return entries.values().stream().mapToLong(Long::longValue).iterator();
    }

    @Override
    public EnhancedLongStream valueStream() {
        return EnhancedLongStream.of(entries.values().stream().mapToLong(Long::longValue));
    }

    @Override
    public <T> Stream<T> stream(IntLongToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof IntLongMap that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> {
            final Long present = entries.get(key);
            return present != null && present.equals(value);
        });
    }

    private long settle(int key, long result, long absentValue) {
        if (result == absentValue) {
            entries.remove(key);
        } else {
            entries.put(key, result);
        }
        return result;
    }

    @Override
    public long[] valuesToArray() {
        return entries.values().stream().mapToLong(Long::longValue).toArray();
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
