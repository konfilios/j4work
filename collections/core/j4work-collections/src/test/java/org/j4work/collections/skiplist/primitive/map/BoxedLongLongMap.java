// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.LongUnaryOperator;
import java.util.function.LongBinaryOperator;
import org.j4work.function.LongLongConsumer;
import org.j4work.function.LongLongPredicate;
import org.j4work.function.LongLongToLongFunction;
import org.j4work.function.LongLongToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.map.LongLongMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code LongLongMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedLongLongMap implements LongLongMap {

    private final Map<Long, Long> entries = new HashMap<>();

    @Override
    public long getOrDefault(long key, long absentValue) {
        return entries.getOrDefault(key, absentValue);
    }

    @Override
    public OptionalLong find(long key) {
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
    public void put(long key, long value) {
        entries.put(key, value);
    }

    @Override
    public long putOrDefault(long key, long value, long absentValue) {
        final Long previous = entries.put(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean putIfAbsent(long key, long value) {
        return entries.putIfAbsent(key, value) == null;
    }

    @Override
    public long putIfAbsentOrDefault(long key, long value, long absentValue) {
        final Long previous = entries.putIfAbsent(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public void putAll(LongLongMap source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(long[] keys, long[] values) {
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
    public void putAll(Map<? extends Long, ? extends Long> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Long, ? extends Long> entry : source.entrySet()) {
            entries.put(
                    Objects.requireNonNull(entry.getKey(), "source holds a null key"),
                    Objects.requireNonNull(entry.getValue(), "source maps key " + entry.getKey() + " to null"));
        }
    }

    @Override
    public boolean remove(long key) {
        return entries.remove(key) != null;
    }

    @Override
    public long removeOrDefault(long key, long absentValue) {
        final Long previous = entries.remove(key);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean remove(long key, long value) {
        return entries.remove(key, value);
    }

    @Override
    public boolean replace(long key, long value) {
        return entries.replace(key, value) != null;
    }

    @Override
    public long replaceOrDefault(long key, long value, long absentValue) {
        final Long previous = entries.replace(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean replace(long key, long oldValue, long newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    public long computeIfAbsent(long key, LongUnaryOperator mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.applyAsLong(entryKey));
    }

    @Override
    public long merge(long key, long value, LongBinaryOperator remappingFunction) {
        return entries.merge(key, value,
                (oldValue, newValue) -> remappingFunction.applyAsLong(oldValue, newValue));
    }

    @Override
    public long addAndGet(long key, long delta) {
        return entries.merge(key, delta, Long::sum);
    }

    @Override
    public long getAndAdd(long key, long delta) {
        final Long previous = entries.get(key);
        entries.merge(key, delta, Long::sum);
        return previous == null ? 0L : previous;
    }

    @Override
    public long updateValue(long key, long initialIfAbsent, LongLongToLongFunction remappingFunction) {
        final long result = remappingFunction.applyAsLong(key, entries.getOrDefault(key, initialIfAbsent));
        entries.put(key, result);
        return result;
    }

    @Override
    public long compute(long key, long absentValue, LongLongToLongFunction remappingFunction) {
        final long result = remappingFunction.applyAsLong(key, entries.getOrDefault(key, absentValue));
        return settle(key, result, absentValue);
    }

    @Override
    public long computeIfPresent(
            long key, long absentValue, LongLongToLongFunction remappingFunction) {
        if (!entries.containsKey(key)) {
            return absentValue;
        }
        final long result = remappingFunction.applyAsLong(key, entries.get(key));
        return settle(key, result, absentValue);
    }

    @Override
    public OptionalLong computeOptional(
            long key, LongObjectToObjectFunction<OptionalLong, OptionalLong> remappingFunction) {
        final OptionalLong result = remappingFunction.apply(key, find(key));
        if (result.isPresent()) {
            entries.put(key, result.getAsLong());
        } else {
            entries.remove(key);
        }
        return result;
    }

    @Override
    public void forEach(LongLongConsumer action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(LongLongPredicate predicate) {
        for (final Map.Entry<Long, Long> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongLongPredicate filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(LongLongToLongFunction function) {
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
    public <T> Stream<T> stream(LongLongToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof LongLongMap that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> {
            final Long present = entries.get(key);
            return present != null && present.equals(value);
        });
    }

    private long settle(long key, long result, long absentValue) {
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
