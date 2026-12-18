package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Differential test of {@link LongObjectConcurrentHashMap}: every method of the non-bulk surface is applied, in a
 * seeded random sequence, to the map under test and to a {@code ConcurrentHashMap<Long, String>}, and the results
 * and, periodically, the whole contents must agree. The key ranges are chosen to reach the paths: a small range
 * (updates and removals of present keys), a wide range (growth and many resizes) and a colliding range (all keys in
 * one bucket, so chains of 40 and removal from the middle of a chain).
 *
 * <p>This test is hand-written and not generated: the oracle must not share a mechanism with the code it checks.
 */
class LongObjectConcurrentHashMapDifferentialTest {

    private static final int OPERATIONS = 150_000;
    private static final int CHECK_EVERY = 5_000;
    private static final int OPERATION_KINDS = 19;
    private static final int WHOLE_MAP_ONE_IN = 50;
    private static final int SMALL_RANGE = 64;
    private static final int COLLIDING_KEYS = 40;
    private static final int VALUE_POOL = 12;
    private static final long SEED = 20_261_108L;

    private final LongObjectConcurrentHashMap<String> actual = new LongObjectConcurrentHashMap<>();
    private final Map<Long, String> expected = new ConcurrentHashMap<>();
    private final Random random = new Random(SEED);

    private long nextKey(KeyRange range) {
        return switch (range) {
            case SMALL -> random.nextInt(SMALL_RANGE);
            case WIDE -> random.nextLong();
            case COLLIDING -> {
                final int index = random.nextInt(COLLIDING_KEYS);
                // key = (i << 32) | i folds to 0 under Long.hashCode, so every such key lands in bucket 0
                yield index * 4_294_967_296L + index;
            }
        };
    }

    /**
     * A value equal to others of its kind but a distinct instance, so that equality is not identity.
     */
    private String nextValue() {
        return new String("v" + random.nextInt(VALUE_POOL));
    }

    private static String remap(long key, String old, int mode) {
        return switch (mode) {
            case 0 -> null;
            case 1 -> old == null ? "n" + key : old;
            default -> old == null ? "a" + key : "b" + old.length();
        };
    }

    private void step(KeyRange range) {
        final long key = nextKey(range);
        final int mode = random.nextInt(3);
        switch (random.nextInt(OPERATION_KINDS)) {
            case 0, 1 -> assertEquals(expected.get(key), actual.get(key));
            case 2 -> assertEquals(expected.getOrDefault(key, "dflt"), actual.getOrDefault(key, "dflt"));
            case 3 -> assertEquals(expected.containsKey(key), actual.containsKey(key));
            case 4 -> {
                final String value = nextValue();
                assertEquals(expected.containsValue(value), actual.containsValue(value));
            }
            case 5, 6, 7 -> {
                final String value = nextValue();
                assertEquals(expected.put(key, value), actual.put(key, value));
            }
            case 8 -> {
                final String value = nextValue();
                assertEquals(expected.putIfAbsent(key, value), actual.putIfAbsent(key, value));
            }
            case 9, 10 -> assertEquals(expected.remove(key), actual.remove(key));
            case 11 -> {
                final String value = nextValue();
                assertEquals(expected.remove(key, value), actual.remove(key, value));
            }
            case 12 -> {
                final String value = nextValue();
                assertEquals(expected.replace(key, value), actual.replace(key, value));
            }
            case 13 -> {
                final String old = nextValue();
                final String value = nextValue();
                assertEquals(expected.replace(key, old, value), actual.replace(key, old, value));
            }
            case 14 -> assertEquals(expected.compute(key, (k, old) -> remap(k, old, mode)),
                    actual.compute(key, (k, old) -> remap(k, old, mode)));
            case 15 -> assertEquals(expected.computeIfAbsent(key, k -> remap(k, null, mode)),
                    actual.computeIfAbsent(key, k -> remap(k, null, mode)));
            case 16 -> assertEquals(expected.computeIfPresent(key, (k, old) -> remap(k, old, mode)),
                    actual.computeIfPresent(key, (k, old) -> remap(k, old, mode)));
            case 17 -> wholeMapOperation(mode);
            default -> {
                final String value = nextValue();
                assertEquals(expected.merge(key, value, (old, added) -> mode == 0 ? null : old + added.length()),
                        actual.merge(key, value, (old, added) -> mode == 0 ? null : old + added.length()));
            }
        }
    }

    /**
     * The rare operations that touch every entry: removeIf, replaceAll, and forEachWhile against a count.
     */
    private void wholeMapOperation(int mode) {
        if (random.nextInt(WHOLE_MAP_ONE_IN) != 0) {
            return;
        }
        switch (mode) {
            case 0 -> {
                final boolean changed = expected.entrySet().removeIf(entry -> entry.getKey() % 2 == 0);
                assertEquals(changed, actual.removeIf((key, value) -> key % 2 == 0));
            }
            case 1 -> {
                expected.replaceAll((key, old) -> old.length() > VALUE_POOL ? "v" : old + "x");
                actual.replaceAll((key, old) -> old.length() > VALUE_POOL ? "v" : old + "x");
            }
            default -> {
                final int limit = random.nextInt(SMALL_RANGE) + 1;
                final int[] seen = {0};
                final boolean ranToTheEnd = actual.forEachWhile((key, value) -> ++seen[0] < limit);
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
        final Map<Long, String> seen = new HashMap<>();
        actual.forEach((key, value) -> assertNull(seen.put(key, value), "forEach visited " + key + " twice"));
        assertEquals(expected, seen);
        final Set<Long> keys = new HashSet<>();
        final PrimitiveIterator.OfLong keyIterator = actual.keyIterator();
        while (keyIterator.hasNext()) {
            assertTrue(keys.add(keyIterator.nextLong()), "key iterator repeated a key");
        }
        assertEquals(expected.keySet(), keys);
        final List<String> values = new ArrayList<>();
        final Iterator<String> valueIterator = actual.valueIterator();
        while (valueIterator.hasNext()) {
            values.add(valueIterator.next());
        }
        final List<String> expectedValues = new ArrayList<>(expected.values());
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
        final LongObjectConcurrentHashMap<String> grown = new LongObjectConcurrentHashMap<>(1);
        final int count = 200_000;
        for (int key = 0; key < count; key++) {
            assertNull(grown.put(key * 31L, "v" + key));
        }
        assertEquals(count, grown.size());
        for (int key = 0; key < count; key++) {
            assertEquals("v" + key, grown.get(key * 31L));
        }
        assertNull(grown.get(1));
    }

    @Test
    void equalMapsAreEqualAndDifferentOnesAreNot() {
        final LongObjectConcurrentHashMap<String> first = new LongObjectConcurrentHashMap<>();
        final LongObjectConcurrentHashMap<String> second = new LongObjectConcurrentHashMap<>(4);
        for (int key = 0; key < 100; key++) {
            first.put(key, "v" + key);
        }
        for (int key = 99; key >= 0; key--) {
            second.put(key, new String("v" + key));
        }
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.put(5, "other");
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        second.put(5, "v5");
        second.put(1_000, "extra");
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        assertFalse(first.equals(new ConcurrentHashMap<>(Map.of(1L, "v1"))));
        assertFalse(first.equals(null));
        assertEquals("{}", new LongObjectConcurrentHashMap<String>().toString());
    }

    @Test
    void nullValuesAreRejectedAndNullFunctionResultsRemove() {
        assertThrows(NullPointerException.class, () -> actual.put(1, null));
        assertThrows(NullPointerException.class, () -> actual.putIfAbsent(1, null));
        assertThrows(NullPointerException.class, () -> actual.replace(1, null));
        assertThrows(NullPointerException.class, () -> actual.replace(1, "a", null));
        assertThrows(NullPointerException.class, () -> actual.merge(1, null, (old, added) -> old));
        assertThrows(NullPointerException.class, () -> actual.containsValue(null));
        actual.put(7, "seven");
        assertNull(actual.compute(7, (key, old) -> null));
        assertFalse(actual.containsKey(7));
        assertEquals(0, actual.size());
    }

    @Test
    void iteratorsReportTheirEndAndCannotRemove() {
        actual.put(3, "three");
        final PrimitiveIterator.OfLong keys = actual.keyIterator();
        assertEquals(3, keys.nextLong());
        assertFalse(keys.hasNext());
        assertThrows(NoSuchElementException.class, keys::nextLong);
        final Iterator<String> values = actual.valueIterator();
        assertEquals("three", values.next());
        assertThrows(UnsupportedOperationException.class, values::remove);
        assertThrows(NoSuchElementException.class, values::next);
        assertFalse(new LongObjectConcurrentHashMap<String>().keyIterator().hasNext());
    }

    @Test
    void aFunctionThatThrowsLeavesTheBucketUsable() {
        assertThrows(IllegalArgumentException.class, () -> actual.computeIfAbsent(5, key -> {
            throw new IllegalArgumentException("boom");
        }));
        assertFalse(actual.containsKey(5));
        assertNull(actual.put(5, "five"));
        assertEquals("five", actual.get(5));
    }

    @Test
    void aFunctionThatUpdatesTheMapItIsRunningInIsRejected() {
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(0, key -> actual.putIfAbsent(0, "x")));
        assertFalse(actual.containsKey(0));
        actual.put(1, "one");
        // 17 and 33 share bucket 1 with key 1 in the default table of 16: the function appends to the chain
        // that computeIfAbsent is walking
        assertThrows(IllegalStateException.class, () -> actual.computeIfAbsent(17, key -> {
            actual.put(33, "again");
            return "computed";
        }));
        assertFalse(actual.containsKey(17));
    }

    @Test
    void forEachWhileStopsWhereThePredicateSaysAndRemoveIfReportsChange() {
        assertTrue(actual.forEachWhile((key, value) -> false), "an empty map runs to the end");
        assertFalse(actual.removeIf((key, value) -> true));
        for (int key = 0; key < 20; key++) {
            actual.put(key, "v" + key);
        }
        for (final int limit : new int[] {1, 7, 20}) {
            final int[] seen = {0};
            assertFalse(actual.forEachWhile((key, value) -> ++seen[0] < limit));
            assertEquals(limit, seen[0], "the predicate was called after it said stop");
        }
        assertTrue(actual.forEachWhile((key, value) -> true));
        assertTrue(actual.removeIf((key, value) -> key >= 10 && value.startsWith("v")));
        assertEquals(10, actual.size());
        assertFalse(actual.removeIf((key, value) -> key >= 10));
    }

    @Test
    void replaceAllReplacesEveryValueAndRejectsANullResult() {
        for (int key = 0; key < 20; key++) {
            actual.put(key, "v" + key);
        }
        actual.replaceAll((key, old) -> old + "!");
        for (int key = 0; key < 20; key++) {
            assertEquals("v" + key + "!", actual.get(key));
        }
        assertEquals(20, actual.size());
        assertThrows(NullPointerException.class, () -> actual.replaceAll((key, old) -> null));
    }
}
