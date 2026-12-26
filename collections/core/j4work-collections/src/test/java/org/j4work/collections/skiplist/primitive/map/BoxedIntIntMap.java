// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.IntUnaryOperator;
import java.util.function.IntBinaryOperator;
import org.j4work.function.IntIntConsumer;
import org.j4work.function.IntIntPredicate;
import org.j4work.function.IntIntToIntFunction;
import org.j4work.function.IntIntToObjectFunction;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.map.IntIntMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code IntIntMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedIntIntMap implements IntIntMap {

    private final Map<Integer, Integer> entries = new HashMap<>();

    @Override
    public int getOrDefault(int key, int absentValue) {
        return entries.getOrDefault(key, absentValue);
    }

    @Override
    public OptionalInt find(int key) {
        if (!entries.containsKey(key)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(entries.get(key));
    }

    @Override
    public boolean containsValue(int value) {
        return entries.containsValue(value);
    }

    @Override
    public void put(int key, int value) {
        entries.put(key, value);
    }

    @Override
    public int putOrDefault(int key, int value, int absentValue) {
        final Integer previous = entries.put(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean putIfAbsent(int key, int value) {
        return entries.putIfAbsent(key, value) == null;
    }

    @Override
    public int putIfAbsentOrDefault(int key, int value, int absentValue) {
        final Integer previous = entries.putIfAbsent(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public void putAll(IntIntMap source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(int[] keys, int[] values) {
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
    public void putAll(Map<? extends Integer, ? extends Integer> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends Integer> entry : source.entrySet()) {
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
    public int removeOrDefault(int key, int absentValue) {
        final Integer previous = entries.remove(key);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean remove(int key, int value) {
        return entries.remove(key, value);
    }

    @Override
    public boolean replace(int key, int value) {
        return entries.replace(key, value) != null;
    }

    @Override
    public int replaceOrDefault(int key, int value, int absentValue) {
        final Integer previous = entries.replace(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean replace(int key, int oldValue, int newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    public int computeIfAbsent(int key, IntUnaryOperator mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.applyAsInt(entryKey));
    }

    @Override
    public int merge(int key, int value, IntBinaryOperator remappingFunction) {
        return entries.merge(key, value,
                (oldValue, newValue) -> remappingFunction.applyAsInt(oldValue, newValue));
    }

    @Override
    public int addAndGet(int key, int delta) {
        return entries.merge(key, delta, Integer::sum);
    }

    @Override
    public int getAndAdd(int key, int delta) {
        final Integer previous = entries.get(key);
        entries.merge(key, delta, Integer::sum);
        return previous == null ? 0 : previous;
    }

    @Override
    public int updateValue(int key, int initialIfAbsent, IntIntToIntFunction remappingFunction) {
        final int result = remappingFunction.applyAsInt(key, entries.getOrDefault(key, initialIfAbsent));
        entries.put(key, result);
        return result;
    }

    @Override
    public int compute(int key, int absentValue, IntIntToIntFunction remappingFunction) {
        final int result = remappingFunction.applyAsInt(key, entries.getOrDefault(key, absentValue));
        return settle(key, result, absentValue);
    }

    @Override
    public int computeIfPresent(
            int key, int absentValue, IntIntToIntFunction remappingFunction) {
        if (!entries.containsKey(key)) {
            return absentValue;
        }
        final int result = remappingFunction.applyAsInt(key, entries.get(key));
        return settle(key, result, absentValue);
    }

    @Override
    public OptionalInt computeOptional(
            int key, IntObjectToObjectFunction<OptionalInt, OptionalInt> remappingFunction) {
        final OptionalInt result = remappingFunction.apply(key, find(key));
        if (result.isPresent()) {
            entries.put(key, result.getAsInt());
        } else {
            entries.remove(key);
        }
        return result;
    }

    @Override
    public void forEach(IntIntConsumer action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(IntIntPredicate predicate) {
        for (final Map.Entry<Integer, Integer> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntIntPredicate filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(IntIntToIntFunction function) {
        entries.replaceAll((entryKey, entryValue) -> function.applyAsInt(entryKey, entryValue));
    }

    @Override
    public PrimitiveIterator.OfInt valueIterator() {
        return entries.values().stream().mapToInt(Integer::intValue).iterator();
    }

    @Override
    public EnhancedIntStream valueStream() {
        return EnhancedIntStream.of(entries.values().stream().mapToInt(Integer::intValue));
    }

    @Override
    public <T> Stream<T> stream(IntIntToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof IntIntMap that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> {
            final Integer present = entries.get(key);
            return present != null && present.equals(value);
        });
    }

    private int settle(int key, int result, int absentValue) {
        if (result == absentValue) {
            entries.remove(key);
        } else {
            entries.put(key, result);
        }
        return result;
    }

    @Override
    public int[] valuesToArray() {
        return entries.values().stream().mapToInt(Integer::intValue).toArray();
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
