// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.IntToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import org.j4work.function.IntDoubleConsumer;
import org.j4work.function.IntDoublePredicate;
import org.j4work.function.IntDoubleToDoubleFunction;
import org.j4work.function.IntDoubleToObjectFunction;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.EnhancedDoubleStream;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code IntDoubleMap}, for the tests of the contract: a single-threaded map over a
 * {@code java.util.HashMap} of boxes, written without any knowledge of the hash table of the concurrent class. It
 * is the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of
 * the concurrent class (the copy constructor, {@code putAll}, {@code equals}) are tried with.
 */
class BoxedIntDoubleMap implements IntDoubleMap {

    private final Map<Integer, Double> entries = new HashMap<>();

    @Override
    public double getOrDefault(int key, double absentValue) {
        return entries.getOrDefault(key, absentValue);
    }

    @Override
    public OptionalDouble find(int key) {
        if (!entries.containsKey(key)) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(entries.get(key));
    }

    @Override
    public boolean containsValue(double value) {
        return entries.containsValue(value);
    }

    @Override
    public void put(int key, double value) {
        entries.put(key, value);
    }

    @Override
    public double putOrDefault(int key, double value, double absentValue) {
        final Double previous = entries.put(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean putIfAbsent(int key, double value) {
        return entries.putIfAbsent(key, value) == null;
    }

    @Override
    public double putIfAbsentOrDefault(int key, double value, double absentValue) {
        final Double previous = entries.putIfAbsent(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public void putAll(IntDoubleMap source) {
        source.forEach((key, value) -> entries.put(key, value));
    }

    @Override
    public void putAll(int[] keys, double[] values) {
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
    public void putAll(Map<? extends Integer, ? extends Double> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends Double> entry : source.entrySet()) {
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
    public double removeOrDefault(int key, double absentValue) {
        final Double previous = entries.remove(key);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean remove(int key, double value) {
        return entries.remove(key, value);
    }

    @Override
    public boolean replace(int key, double value) {
        return entries.replace(key, value) != null;
    }

    @Override
    public double replaceOrDefault(int key, double value, double absentValue) {
        final Double previous = entries.replace(key, value);
        return previous == null ? absentValue : previous;
    }

    @Override
    public boolean replace(int key, double oldValue, double newValue) {
        return entries.replace(key, oldValue, newValue);
    }

    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mappingFunction) {
        return entries.computeIfAbsent(key, entryKey -> mappingFunction.applyAsDouble(entryKey));
    }

    @Override
    public double merge(int key, double value, DoubleBinaryOperator remappingFunction) {
        return entries.merge(key, value,
                (oldValue, newValue) -> remappingFunction.applyAsDouble(oldValue, newValue));
    }

    @Override
    public double addAndGet(int key, double delta) {
        return entries.merge(key, delta, Double::sum);
    }

    @Override
    public double getAndAdd(int key, double delta) {
        final Double previous = entries.get(key);
        entries.merge(key, delta, Double::sum);
        return previous == null ? 0.0d : previous;
    }

    @Override
    public double updateValue(int key, double initialIfAbsent, IntDoubleToDoubleFunction remappingFunction) {
        final double result = remappingFunction.applyAsDouble(key, entries.getOrDefault(key, initialIfAbsent));
        entries.put(key, result);
        return result;
    }

    @Override
    public double compute(int key, double absentValue, IntDoubleToDoubleFunction remappingFunction) {
        final double result = remappingFunction.applyAsDouble(key, entries.getOrDefault(key, absentValue));
        return settle(key, result, absentValue);
    }

    @Override
    public double computeIfPresent(
            int key, double absentValue, IntDoubleToDoubleFunction remappingFunction) {
        if (!entries.containsKey(key)) {
            return absentValue;
        }
        final double result = remappingFunction.applyAsDouble(key, entries.get(key));
        return settle(key, result, absentValue);
    }

    @Override
    public OptionalDouble computeOptional(
            int key, IntObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction) {
        final OptionalDouble result = remappingFunction.apply(key, find(key));
        if (result.isPresent()) {
            entries.put(key, result.getAsDouble());
        } else {
            entries.remove(key);
        }
        return result;
    }

    @Override
    public void forEach(IntDoubleConsumer action) {
        entries.forEach((entryKey, entryValue) -> action.accept(entryKey, entryValue));
    }

    @Override
    public boolean forEachWhile(IntDoublePredicate predicate) {
        for (final Map.Entry<Integer, Double> entry : entries.entrySet()) {
            if (!predicate.test(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntDoublePredicate filter) {
        return entries.entrySet().removeIf(entry -> filter.test(entry.getKey(), entry.getValue()));
    }

    @Override
    public void replaceAll(IntDoubleToDoubleFunction function) {
        entries.replaceAll((entryKey, entryValue) -> function.applyAsDouble(entryKey, entryValue));
    }

    @Override
    public PrimitiveIterator.OfDouble valueIterator() {
        return entries.values().stream().mapToDouble(Double::doubleValue).iterator();
    }

    @Override
    public EnhancedDoubleStream valueStream() {
        return EnhancedDoubleStream.of(entries.values().stream().mapToDouble(Double::doubleValue));
    }

    @Override
    public <T> Stream<T> stream(IntDoubleToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return entries.entrySet().stream().map(entry -> mapper.apply(entry.getKey(), entry.getValue()));
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof IntDoubleMap that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile((key, value) -> {
            final Double present = entries.get(key);
            return present != null && present.equals(value);
        });
    }

    private double settle(int key, double result, double absentValue) {
        if (result == absentValue) {
            entries.remove(key);
        } else {
            entries.put(key, result);
        }
        return result;
    }

    @Override
    public double[] valuesToArray() {
        return entries.values().stream().mapToDouble(Double::doubleValue).toArray();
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
