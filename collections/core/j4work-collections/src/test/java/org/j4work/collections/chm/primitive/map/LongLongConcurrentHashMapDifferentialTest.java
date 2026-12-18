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
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Differential test of {@link LongLongConcurrentHashMap}: every method of the surface (both forms of each
 * pair, all three tiers of the compute family, the traversals) is applied, in a seeded random sequence, to the map
 * under test and to a {@code ConcurrentHashMap<Long, Long>}, and the results and, periodically, the whole
 * contents must agree.
 * The key ranges reach the paths: a small range (updates and removals of present keys), a wide range (growth and many
 * resizes) and a colliding range (all keys in one bucket, so chains of 40 and removal from the middle of a chain).
 * Values and sentinels come from one small pool, so that a sentinel is often a value the mapping holds.
 *
 * <p>This test is hand-written and not generated: the oracle must not share a mechanism with the code it checks.
 */
class LongLongConcurrentHashMapDifferentialTest {

    private static final int OPERATIONS = 150_000;
    private static final int CHECK_EVERY = 5_000;
    private static final int OPERATION_KINDS = 28;
    private static final int SMALL_RANGE = 64;
    private static final int COLLIDING_KEYS = 40;
    private static final int KEY_MODULUS = 5;
    private static final int WHOLE_MAP_ONE_IN = 50;
    private static final long SEED = 20_261_109L;
    private static final int VALUE_POOL = 12;

    private final LongLongConcurrentHashMap actual = new LongLongConcurrentHashMap();
    private final Map<Long, Long> expected = new ConcurrentHashMap<>();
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

    private long nextValue() {
        return random.nextInt(VALUE_POOL) - 3;
    }

    private static long plus(long first, long second) {
        return first + second;
    }

    /**
     * The key-to-value function of computeIfAbsent.
     */
    private static long valueOfKey(long key) {
        return (long) (key % KEY_MODULUS);
    }

    /**
     * The remapping of the compute family: remove (the sentinel), keep, or add one.
     */
    private static long remap(long old, long sentinel, int mode) {
        return switch (mode) {
            case 0 -> sentinel;
            case 1 -> old;
            default -> plus(old, 1L);
        };
    }

    private static OptionalLong optionalOf(Long boxed) {
        return boxed == null ? OptionalLong.empty() : OptionalLong.of(boxed);
    }

    private static boolean same(long first, long second) {
        return Long.valueOf(first).equals(Long.valueOf(second));
    }

    private void step(KeyRange range) {
        final long key = nextKey(range);
        final int mode = random.nextInt(3);
        final long value = nextValue();
        final long other = nextValue();
        final long sentinel = nextValue();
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
                final Long previous = expected.put(key, value);
                assertEquals(previous == null ? sentinel : previous, actual.putOrDefault(key, value, sentinel));
            }
            case 9 -> assertEquals(expected.putIfAbsent(key, value) == null, actual.putIfAbsent(key, value));
            case 10 -> {
                final Long previous = expected.putIfAbsent(key, value);
                assertEquals(previous == null ? sentinel : previous,
                        actual.putIfAbsentOrDefault(key, value, sentinel));
            }
            case 11 -> assertEquals(expected.remove(key) != null, actual.remove(key));
            case 12 -> {
                final Long removed = expected.remove(key);
                assertEquals(removed == null ? sentinel : removed, actual.removeOrDefault(key, sentinel));
            }
            case 13 -> assertEquals(expected.remove(key, value), actual.remove(key, value));
            case 14 -> assertEquals(expected.replace(key, value) != null, actual.replace(key, value));
            case 15 -> {
                final Long previous = expected.replace(key, value);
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
            case 20 -> assertEquals(expected.compute(key, (k, old) -> plus(old == null ? 0L : old, value)),
                    actual.addAndGet(key, value));
            case 21 -> {
                final long before = expected.getOrDefault(key, 0L);
                expected.put(key, plus(before, value));
                assertEquals(before, actual.getAndAdd(key, value));
            }
            case 22, 23 -> {
                final Long result = expected.compute(key, (k, old) -> {
                    final long remapped = remap(old == null ? sentinel : old, sentinel, mode);
                    return same(remapped, sentinel) ? null : remapped;
                });
                assertEquals(result == null ? sentinel : result,
                        actual.compute(key, sentinel, (k, old) -> remap(old, sentinel, mode)));
            }
            case 24, 25 -> {
                final Long result = expected.computeIfPresent(key, (k, old) -> {
                    final long remapped = remap(old, sentinel, mode);
                    return same(remapped, sentinel) ? null : remapped;
                });
                assertEquals(result == null ? sentinel : result,
                        actual.computeIfPresent(key, sentinel, (k, old) -> remap(old, sentinel, mode)));
            }
            case 26 -> {
                final Long result = expected.compute(key, (k, old) -> {
                    final OptionalLong remapped = remapOptional(optionalOf(old), value, mode);
                    return remapped.isPresent() ? remapped.getAsLong() : null;
                });
                assertEquals(optionalOf(result),
                        actual.computeOptional(key, (k, old) -> remapOptional(old, value, mode)));
            }
            default -> wholeMapOperation(mode, value, sentinel);
        }
    }

    private static OptionalLong remapOptional(OptionalLong old, long value, int mode) {
        return switch (mode) {
            case 0 -> OptionalLong.empty();
            case 1 -> old;
            default -> OptionalLong.of(old.isPresent() ? plus(old.getAsLong(), 1L) : value);
        };
    }

    /**
     * The rare operations that touch every entry: removeIf, replaceAll, and forEachWhile against a count.
     */
    private void wholeMapOperation(int mode, long value, long sentinel) {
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
        final Map<Long, Long> seen = new HashMap<>();
        actual.forEach((key, value) -> assertTrue(seen.put(key, value) == null, "forEach visited " + key + " twice"));
        assertEquals(expected, seen);
        final Set<Long> keys = new HashSet<>();
        final PrimitiveIterator.OfLong keyIterator = actual.keyIterator();
        while (keyIterator.hasNext()) {
            assertTrue(keys.add(keyIterator.nextLong()), "key iterator repeated a key");
        }
        assertEquals(expected.keySet(), keys);
        final List<Long> values = new ArrayList<>();
        final PrimitiveIterator.OfLong valueIterator = actual.valueIterator();
        while (valueIterator.hasNext()) {
            values.add(valueIterator.nextLong());
        }
        final List<Long> expectedValues = new ArrayList<>(expected.values());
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
        final LongLongConcurrentHashMap grown = new LongLongConcurrentHashMap(1);
        final int count = 200_000;
        for (int key = 0; key < count; key++) {
            grown.put(key * 31, valueOfKey(key));
        }
        assertEquals(count, grown.size());
        for (int key = 0; key < count; key++) {
            assertTrue(same(valueOfKey(key), grown.getOrDefault(key * 31, 0L)));
            assertTrue(grown.containsKey(key * 31));
        }
        assertFalse(grown.containsKey(1));
    }

    @Test
    void equalMapsAreEqualAndDifferentOnesAreNot() {
        final LongLongConcurrentHashMap first = new LongLongConcurrentHashMap();
        final LongLongConcurrentHashMap second = new LongLongConcurrentHashMap(4);
        for (int key = 0; key < 100; key++) {
            first.put(key, valueOfKey(key));
        }
        for (int key = 99; key >= 0; key--) {
            second.put(key, valueOfKey(key));
        }
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.put(5, plus(valueOfKey(5), 1L));
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        second.put(5, valueOfKey(5));
        second.put(1_000, 0L);
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        assertFalse(first.equals(new ConcurrentHashMap<>(Map.of(1, 1))));
        assertFalse(first.equals(null));
        assertEquals("{}", new LongLongConcurrentHashMap().toString());
    }

    @Test
    void iteratorsReportTheirEndAndCannotRemove() {
        actual.put(3, 1L);
        final PrimitiveIterator.OfLong keys = actual.keyIterator();
        assertEquals(3, keys.nextLong());
        assertFalse(keys.hasNext());
        assertThrows(NoSuchElementException.class, keys::nextLong);
        final PrimitiveIterator.OfLong values = actual.valueIterator();
        assertTrue(same(1L, values.nextLong()));
        assertThrows(UnsupportedOperationException.class, values::remove);
        assertThrows(NoSuchElementException.class, values::nextLong);
        assertFalse(new LongLongConcurrentHashMap().keyIterator().hasNext());
        assertFalse(new LongLongConcurrentHashMap().valueIterator().hasNext());
    }

    @Test
    void aFunctionThatThrowsLeavesTheBucketUsable() {
        assertThrows(IllegalArgumentException.class, () -> actual.computeIfAbsent(5, key -> {
            throw new IllegalArgumentException("boom");
        }));
        assertFalse(actual.containsKey(5));
        assertThrows(IllegalArgumentException.class, () -> actual.updateValue(5, 0L, (key, old) -> {
            throw new IllegalArgumentException("boom");
        }));
        assertThrows(IllegalArgumentException.class, () -> actual.computeOptional(5, (key, old) -> {
            throw new IllegalArgumentException("boom");
        }));
        assertFalse(actual.containsKey(5));
        actual.put(5, 1L);
        assertTrue(same(1L, actual.getOrDefault(5, 0L)));
    }

    @Test
    void aFunctionThatUpdatesTheMapItIsRunningInIsRejected() {
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(0, key -> {
            actual.putIfAbsent(0, 1L);
            return 1L;
        }));
        assertFalse(actual.containsKey(0));
        actual.put(1, 1L);
        // 17 and 33 share bucket 1 with key 1 in the default table of 16: the function appends to the chain
        // that computeIfAbsent is walking
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(17, key -> {
            actual.put(33, 1L);
            return 1L;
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
}
