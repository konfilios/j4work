package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Differential test of {@link LongDoubleConcurrentHashMap}: every method of the surface (both forms of each
 * pair, all three tiers of the compute family, the traversals) is applied, in a seeded random sequence, to the map
 * under test and to a {@code ConcurrentHashMap<Long, Double>}, and the results and, periodically, the whole
 * contents must agree.
 * The key ranges reach the paths: a small range (updates and removals of present keys), a wide range (growth and many
 * resizes) and a colliding range (all keys in one bucket, so chains of 40 and removal from the middle of a chain).
 * Values and sentinels come from one small pool, so that a sentinel is often a value the mapping holds. The pool of the
 * double map holds NaN, both zeros and both infinities, as values and as sentinels.
 *
 * <p>This test is hand-written and not generated: the oracle must not share a mechanism with the code it checks.
 */
class LongDoubleConcurrentHashMapDifferentialTest {

    private static final int OPERATIONS = 150_000;
    private static final int CHECK_EVERY = 5_000;
    private static final int OPERATION_KINDS = 28;
    private static final int SMALL_RANGE = 64;
    private static final int COLLIDING_KEYS = 40;
    private static final int KEY_MODULUS = 5;
    private static final int WHOLE_MAP_ONE_IN = 50;
    private static final long SEED = 20_261_109L;
    private static final double[] POOL = {
        Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1.5, -2.5, 3.0,
    };

    private final LongDoubleConcurrentHashMap actual = new LongDoubleConcurrentHashMap();
    private final Map<Long, Double> expected = new ConcurrentHashMap<>();
    private final Random random = new Random(SEED);

    private long nextKey(KeyRange range) {
        return switch (range) {
            case SMALL -> random.nextInt(SMALL_RANGE);
            case WIDE -> random.nextLong();
            case COLLIDING -> {
                final int index = random.nextInt(COLLIDING_KEYS);
                // the key folds to the same bucket in every table below 65536 buckets
                yield index * 4_294_967_296L + index;
            }
        };
    }

    private double nextValue() {
        return POOL[random.nextInt(POOL.length)];
    }

    private static double plus(double first, double second) {
        return first + second;
    }

    /**
     * The key-to-value function of computeIfAbsent.
     */
    private static double valueOfKey(long key) {
        return (double) (key % KEY_MODULUS);
    }

    /**
     * The remapping of the compute family: remove (the sentinel), keep, or add one.
     */
    private static double remap(double old, double sentinel, int mode) {
        return switch (mode) {
            case 0 -> sentinel;
            case 1 -> old;
            default -> plus(old, 1.0);
        };
    }

    private static OptionalDouble optionalOf(Double boxed) {
        return boxed == null ? OptionalDouble.empty() : OptionalDouble.of(boxed);
    }

    private static boolean same(double first, double second) {
        return Double.valueOf(first).equals(Double.valueOf(second));
    }

    private void step(KeyRange range) {
        final long key = nextKey(range);
        final int mode = random.nextInt(3);
        final double value = nextValue();
        final double other = nextValue();
        final double sentinel = nextValue();
        switch (random.nextInt(OPERATION_KINDS)) {
            case 0, 1 -> assertEquals(expected.getOrDefault(key, sentinel), actual.getOrDefault(key, sentinel));
            case 2 -> assertEquals(expected.containsKey(key), actual.containsKey(key));
            case 3 -> assertEquals(expected.containsValue(value), actual.containsValue(value));
            case 4 -> assertEquals(optionalOf(expected.get(key)), actual.find(key));
            case 5, 6 -> {
                expected.put(key, value);
                actual.put(key, value);
            }
            case 7, 8 -> {
                final Double previous = expected.put(key, value);
                assertEquals(previous == null ? sentinel : previous, actual.putOrDefault(key, value, sentinel));
            }
            case 9 -> assertEquals(expected.putIfAbsent(key, value) == null, actual.putIfAbsent(key, value));
            case 10 -> {
                final Double previous = expected.putIfAbsent(key, value);
                assertEquals(previous == null ? sentinel : previous,
                        actual.putIfAbsentOrDefault(key, value, sentinel));
            }
            case 11 -> assertEquals(expected.remove(key) != null, actual.remove(key));
            case 12 -> {
                final Double removed = expected.remove(key);
                assertEquals(removed == null ? sentinel : removed, actual.removeOrDefault(key, sentinel));
            }
            case 13 -> assertEquals(expected.remove(key, value), actual.remove(key, value));
            case 14 -> assertEquals(expected.replace(key, value) != null, actual.replace(key, value));
            case 15 -> {
                final Double previous = expected.replace(key, value);
                assertEquals(previous == null ? sentinel : previous, actual.replaceOrDefault(key, value, sentinel));
            }
            case 16 -> assertEquals(expected.replace(key, value, other), actual.replace(key, value, other));
            case 17 -> assertEquals(expected.computeIfAbsent(key, k -> valueOfKey(k)),
                    actual.computeIfAbsent(key, k -> valueOfKey(k)));
            case 18 -> assertEquals(expected.merge(key, value, (old, added) -> plus(old, added)),
                    actual.merge(key, value, (old, added) -> plus(old, added)));
            case 19 -> assertEquals(expected.compute(key, (k, old) -> remap(old == null ? sentinel : old, sentinel,
                    mode == 0 ? 2 : mode)), actual.updateValue(key, sentinel, (k, old) -> remap(old, sentinel,
                    mode == 0 ? 2 : mode)));
            case 20 -> assertEquals(expected.compute(key, (k, old) -> plus(old == null ? 0.0 : old, value)),
                    actual.addAndGet(key, value));
            case 21 -> {
                final double before = expected.getOrDefault(key, 0.0);
                expected.put(key, plus(before, value));
                assertEquals(before, actual.getAndAdd(key, value));
            }
            case 22, 23 -> {
                final Double result = expected.compute(key, (k, old) -> {
                    final double remapped = remap(old == null ? sentinel : old, sentinel, mode);
                    return same(remapped, sentinel) ? null : remapped;
                });
                assertEquals(result == null ? sentinel : result,
                        actual.compute(key, sentinel, (k, old) -> remap(old, sentinel, mode)));
            }
            case 24, 25 -> {
                final Double result = expected.computeIfPresent(key, (k, old) -> {
                    final double remapped = remap(old, sentinel, mode);
                    return same(remapped, sentinel) ? null : remapped;
                });
                assertEquals(result == null ? sentinel : result,
                        actual.computeIfPresent(key, sentinel, (k, old) -> remap(old, sentinel, mode)));
            }
            case 26 -> {
                final Double result = expected.compute(key, (k, old) -> {
                    final OptionalDouble remapped = remapOptional(optionalOf(old), value, mode);
                    return remapped.isPresent() ? remapped.getAsDouble() : null;
                });
                assertEquals(optionalOf(result),
                        actual.computeOptional(key, (k, old) -> remapOptional(old, value, mode)));
            }
            default -> wholeMapOperation(mode, value, sentinel);
        }
    }

    private static OptionalDouble remapOptional(OptionalDouble old, double value, int mode) {
        return switch (mode) {
            case 0 -> OptionalDouble.empty();
            case 1 -> old;
            default -> OptionalDouble.of(old.isPresent() ? plus(old.getAsDouble(), 1.0) : value);
        };
    }

    /**
     * The rare operations that touch every entry: removeIf, replaceAll, and forEachWhile against a count.
     */
    private void wholeMapOperation(int mode, double value, double sentinel) {
        if (random.nextInt(WHOLE_MAP_ONE_IN) != 0) {
            return;
        }
        switch (mode) {
            case 0 -> {
                final boolean changed = expected.entrySet().removeIf(entry -> entry.getKey() % 2 == 0);
                assertEquals(changed, actual.removeIf((k, v) -> k % 2 == 0));
            }
            case 1 -> {
                expected.replaceAll((k, old) -> remap(old, sentinel, 2));
                actual.replaceAll((k, old) -> remap(old, sentinel, 2));
            }
            default -> {
                final int limit = random.nextInt(SMALL_RANGE) + 1;
                final int[] seen = {0};
                final boolean ranToTheEnd = actual.forEachWhile((k, v) -> ++seen[0] < limit);
                assertEquals(expected.size() < limit, ranToTheEnd);
                assertEquals(Math.min(limit, expected.size()), seen[0]);
            }
        }
    }

    private void assertSameContents() {
        assertEquals(expected.size(), actual.size());
        assertEquals(expected.size(), actual.mappingCount());
        assertEquals(expected.isEmpty(), actual.isEmpty());
        assertEquals(expected.hashCode(), actual.hashCode());
        final Map<Long, Double> seen = new HashMap<>();
        actual.forEach((key, value) -> assertTrue(seen.put(key, value) == null, "forEach visited " + key + " twice"));
        assertEquals(expected, seen);
        final Set<Long> keys = new HashSet<>();
        final PrimitiveIterator.OfLong keyIterator = actual.keyIterator();
        while (keyIterator.hasNext()) {
            assertTrue(keys.add(keyIterator.nextLong()), "key iterator repeated a key");
        }
        assertEquals(expected.keySet(), keys);
        final List<Double> values = new ArrayList<>();
        final PrimitiveIterator.OfDouble valueIterator = actual.valueIterator();
        while (valueIterator.hasNext()) {
            values.add(valueIterator.nextDouble());
        }
        final List<Double> expectedValues = new ArrayList<>(expected.values());
        Collections.sort(values);
        Collections.sort(expectedValues);
        assertEquals(expectedValues, values);
        if (expected.size() <= SMALL_RANGE) {
            assertEquals(entryStrings(expected.toString()), entryStrings(actual.toString()));
        }
    }

    private static Set<String> entryStrings(String mapText) {
        final String inner = mapText.substring(1, mapText.length() - 1);
        return inner.isEmpty() ? Set.of() : new HashSet<>(List.of(inner.split(", ")));
    }

    private void runSequence(KeyRange range) {
        for (int operation = 1; operation <= OPERATIONS; operation++) {
            step(range);
            if (operation % CHECK_EVERY == 0) {
                assertSameContents();
            }
        }
        assertSameContents();
        actual.clear();
        expected.clear();
        assertSameContents();
        assertEquals(0, actual.size());
    }

    @Test
    void smallKeyRangeAgreesWithTheBoxedMap() {
        runSequence(KeyRange.SMALL);
    }

    @Test
    void wideKeyRangeAgreesWithTheBoxedMapThroughManyResizes() {
        runSequence(KeyRange.WIDE);
    }

    @Test
    void collidingKeysShareOneBucketAndAgreeWithTheBoxedMap() {
        runSequence(KeyRange.COLLIDING);
    }

    @Test
    void growingFromTinyToLargeKeepsEveryEntry() {
        final LongDoubleConcurrentHashMap grown = new LongDoubleConcurrentHashMap(1);
        final int count = 200_000;
        for (int key = 0; key < count; key++) {
            grown.put(key * 31, valueOfKey(key));
        }
        assertEquals(count, grown.size());
        for (int key = 0; key < count; key++) {
            assertTrue(same(valueOfKey(key), grown.getOrDefault(key * 31, 0.0)));
            assertTrue(grown.containsKey(key * 31));
        }
        assertFalse(grown.containsKey(1));
    }

    @Test
    void equalMapsAreEqualAndDifferentOnesAreNot() {
        final LongDoubleConcurrentHashMap first = new LongDoubleConcurrentHashMap();
        final LongDoubleConcurrentHashMap second = new LongDoubleConcurrentHashMap(4);
        for (int key = 0; key < 100; key++) {
            first.put(key, valueOfKey(key));
        }
        for (int key = 99; key >= 0; key--) {
            second.put(key, valueOfKey(key));
        }
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.put(5, plus(valueOfKey(5), 1.0));
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        second.put(5, valueOfKey(5));
        second.put(1_000, 0.0);
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        assertFalse(first.equals(new ConcurrentHashMap<>(Map.of(1, 1))));
        assertFalse(first.equals(null));
        assertEquals("{}", new LongDoubleConcurrentHashMap().toString());
    }

    @Test
    void iteratorsReportTheirEndAndCannotRemove() {
        actual.put(3, 1.0);
        final PrimitiveIterator.OfLong keys = actual.keyIterator();
        assertEquals(3, keys.nextLong());
        assertFalse(keys.hasNext());
        assertThrows(NoSuchElementException.class, keys::nextLong);
        final PrimitiveIterator.OfDouble values = actual.valueIterator();
        assertTrue(same(1.0, values.nextDouble()));
        assertThrows(UnsupportedOperationException.class, values::remove);
        assertThrows(NoSuchElementException.class, values::nextDouble);
        assertFalse(new LongDoubleConcurrentHashMap().keyIterator().hasNext());
        assertFalse(new LongDoubleConcurrentHashMap().valueIterator().hasNext());
    }

    @Test
    void aFunctionThatThrowsLeavesTheBucketUsable() {
        assertThrows(IllegalArgumentException.class, () -> actual.computeIfAbsent(5, key -> {
            throw new IllegalArgumentException("boom");
        }));
        assertFalse(actual.containsKey(5));
        assertThrows(IllegalArgumentException.class, () -> actual.updateValue(5, 0.0, (key, old) -> {
            throw new IllegalArgumentException("boom");
        }));
        assertThrows(IllegalArgumentException.class, () -> actual.computeOptional(5, (key, old) -> {
            throw new IllegalArgumentException("boom");
        }));
        assertFalse(actual.containsKey(5));
        actual.put(5, 1.0);
        assertTrue(same(1.0, actual.getOrDefault(5, 0.0)));
    }

    @Test
    void aFunctionThatUpdatesTheMapItIsRunningInIsRejected() {
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(0, key -> {
            actual.putIfAbsent(0, 1.0);
            return 1.0;
        }));
        assertFalse(actual.containsKey(0));
        actual.put(1, 1.0);
        // 17 and 33 share bucket 1 with key 1 in the default table of 16: the function appends to the chain
        // that computeIfAbsent is walking
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(17, key -> {
            actual.put(33, 1.0);
            return 1.0;
        }));
        assertFalse(actual.containsKey(17));
    }

    @Test
    void forEachWhileStopsWhereThePredicateSaysAndRemoveIfReportsChange() {
        for (int key = 0; key < 10; key++) {
            actual.put(key, valueOfKey(key));
        }
        final int[] seen = {0};
        assertFalse(actual.forEachWhile((key, value) -> ++seen[0] < 4));
        assertEquals(4, seen[0]);
        assertTrue(actual.forEachWhile((key, value) -> true));
        assertTrue(actual.removeIf((key, value) -> key < 5));
        assertEquals(5, actual.size());
        assertFalse(actual.removeIf((key, value) -> key < 5));
        assertTrue(actual.forEachWhile((key, value) -> key >= 5));
    }

    @Test
    void doubleValuesAreComparedByBitPatternAndNaNIsAUsableSentinel() {
        actual.put(1, Double.NaN);
        assertTrue(actual.containsValue(Double.NaN));
        assertFalse(actual.remove(1, 0.0));
        assertTrue(actual.remove(1, Double.NaN));
        actual.put(2, 0.0);
        assertFalse(actual.containsValue(-0.0));
        assertFalse(actual.remove(2, -0.0));
        assertFalse(actual.replace(2, -0.0, 1.0));
        assertTrue(actual.replace(2, 0.0, -0.0));
        assertEquals(Double.doubleToLongBits(-0.0), Double.doubleToLongBits(actual.getOrDefault(2, 5.0)));
        // NaN as the sentinel: the function sees NaN for an absent key, and returning NaN removes the mapping
        final double[] seen = new double[1];
        assertEquals(4.5, actual.compute(3, Double.NaN, (key, old) -> {
            seen[0] = old;
            return 4.5;
        }));
        assertTrue(Double.isNaN(seen[0]));
        assertTrue(Double.isNaN(actual.compute(3, Double.NaN, (key, old) -> Double.NaN)));
        assertFalse(actual.containsKey(3));
        // an absent key counts as +0.0, so adding -0.0 to it stores +0.0
        assertEquals(Double.doubleToLongBits(0.0), Double.doubleToLongBits(actual.addAndGet(4, -0.0)));
        assertEquals(Double.doubleToLongBits(0.0), Double.doubleToLongBits(actual.getOrDefault(4, 7.0)));
        assertEquals(Double.POSITIVE_INFINITY, actual.merge(5, Double.POSITIVE_INFINITY, Double::sum));
        assertEquals(Double.POSITIVE_INFINITY, actual.merge(5, 1.0, Double::sum));
    }
}
