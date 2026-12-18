// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.collections.api.factory.primitive.LongObjectMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * What is ours in the wrappers that {@code asUnmodifiable()} and {@code asSynchronized()} return: the read-only
 * wrapper and the synchronized wrapper of Eclipse, with {@code toImmutable()} copying first, over the map, its key set
 * and its values, with null values among the entries. The methods of Eclipse's wrappers that only forward are
 * Eclipse's to test.
 */
class LiveLongObjectWrappersTest {

    private static final int ITERATIONS = 20000;
    private static final int FIRST_KEY = 1;
    private static final int SECOND_KEY = 2;
    private static final int THIRD_KEY = 3;
    private static final int LAST_KEY = 7;
    private static final String LAST_VALUE = "last";

    private static EclipseLongObjectConcurrentHashMap<@Nullable String> filled() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, "a");
        map.put(SECOND_KEY, null);
        return map;
    }

    @Test
    void theReadOnlyViewIsLiveAndItsToImmutableHasTheContents() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled();
        final MutableLongObjectMap<@Nullable String> view = map.asUnmodifiable();
        map.put(THIRD_KEY, null);
        final MutableLongObjectMap<@Nullable String> expected = LongObjectMaps.mutable.empty();
        expected.put(FIRST_KEY, "a");
        expected.put(SECOND_KEY, null);
        expected.put(THIRD_KEY, null);
        assertEquals(expected, view.toImmutable());
        assertEquals(3, view.size());
        assertTrue(view.containsKey(THIRD_KEY));
        assertNull(view.get(THIRD_KEY));
    }

    @Test
    void theSynchronizedWrapperWritesThroughAndItsToImmutableHasTheContents() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled();
        final MutableLongObjectMap<@Nullable String> wrapper = map.asSynchronized();
        wrapper.put(THIRD_KEY, null);
        assertTrue(map.containsKey(THIRD_KEY));
        assertNull(map.get(THIRD_KEY));
        final ImmutableLongObjectMap<@Nullable String> copy = wrapper.toImmutable();
        assertEquals(map, copy);
        assertEquals(copy, map);
        assertEquals(3, copy.size());
    }

    @Test
    void toImmutableOfTheReadOnlyAndSynchronizedFormsOfTheKeySetHasTheKeys() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled();
        final MutableLongSet keys = map.keySet();
        assertArrayEquals(new long[] {FIRST_KEY, SECOND_KEY}, keys.asUnmodifiable().toImmutable().toSortedArray());
        assertArrayEquals(new long[] {FIRST_KEY, SECOND_KEY}, keys.asSynchronized().toImmutable().toSortedArray());
    }

    @Test
    void theValuesOfTheReadOnlyAndSynchronizedFormsAreLiveAndHoldTheNulls() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled();
        final Collection<@Nullable String> readOnly = map.asUnmodifiable().values();
        final Collection<@Nullable String> synchronizedValues = map.asSynchronized().values();
        map.put(THIRD_KEY, null);
        assertEquals(3, readOnly.size());
        assertEquals(3, synchronizedValues.size());
        assertTrue(readOnly.contains(null));
        assertTrue(synchronizedValues.contains(null));
        assertTrue(readOnly.contains("a"));
        assertTrue(synchronizedValues.contains("a"));
    }

    @Test
    void everyWriteThroughTheReadOnlyFormsThrowsAndLeavesTheMapAsItWas() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled();
        final MutableLongObjectMap<@Nullable String> view = map.asUnmodifiable();
        assertThrows(UnsupportedOperationException.class, () -> view.put(THIRD_KEY, null));
        assertThrows(UnsupportedOperationException.class, () -> view.removeKey(FIRST_KEY));
        assertThrows(UnsupportedOperationException.class, view::clear);
        final MutableLongObjectMap<@Nullable String> nothingToPut = LongObjectMaps.mutable.empty();
        assertThrows(UnsupportedOperationException.class, () -> view.putAll(nothingToPut));
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().asUnmodifiable().remove(FIRST_KEY));
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().asUnmodifiable().add(THIRD_KEY));
        assertThrows(UnsupportedOperationException.class, () -> view.values().remove("a"));
        assertThrows(UnsupportedOperationException.class, () -> view.values().remove(null));
        assertThrows(UnsupportedOperationException.class, () -> view.values().add("c"));
        assertEquals(2, map.size());
        assertEquals("a", map.get(FIRST_KEY));
        assertNull(map.get(SECOND_KEY));
        assertTrue(map.containsKey(SECOND_KEY));
    }

    @Test
    void toImmutableOfTheMapAndItsViewsNeverFailsWhileTheLastEntryIsReplaced() throws InterruptedException {
        assertNeverFailsWhileTheLastEntryIsReplaced(LAST_VALUE);
    }

    @Test
    void toImmutableOfTheMapAndItsViewsNeverFailsWhileTheLastEntryOfANullValueIsReplaced()
            throws InterruptedException {
        assertNeverFailsWhileTheLastEntryIsReplaced(null);
    }

    private static void assertNeverFailsWhileTheLastEntryIsReplaced(@Nullable String lastValue)
            throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(LAST_KEY, lastValue);
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Thread writer = new Thread(() -> {
            for (int round = 0; round < ITERATIONS; round++) {
                map.removeKey(LAST_KEY);
                map.put(LAST_KEY, lastValue);
            }
        });
        final Thread reader = new Thread(() -> {
            try {
                for (int round = 0; round < ITERATIONS; round++) {
                    assertCopyHasZeroOrOneEntry(map.toImmutable(), lastValue);
                    assertCopyHasZeroOrOneEntry(map.asUnmodifiable().toImmutable(), lastValue);
                    assertCopyHasZeroOrOneEntry(map.asSynchronized().toImmutable(), lastValue);
                    assertZeroOrOne(map.keySet().toImmutable().toArray());
                    assertZeroOrOne(map.keySet().asUnmodifiable().toImmutable().toArray());
                    assertZeroOrOne(map.values().toArray());
                }
            } catch (Throwable thrown) {
                failures.add(thrown);
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        assertEquals(0, failures.size(), "a copy failed while the last entry was replaced: " + failures.peek());
    }

    private static void assertCopyHasZeroOrOneEntry(
            ImmutableLongObjectMap<@Nullable String> copy, @Nullable String lastValue) {
        assertZeroOrOne(copy.keysView().toArray());
        assertZeroOrOne(copy.toArray());
        assertTrue(copy.size() <= 1, "more than one entry: " + copy.size());
        if (copy.notEmpty()) {
            assertTrue(copy.containsKey(LAST_KEY));
            assertEquals(lastValue, copy.get(LAST_KEY));
        }
    }

    private static void assertZeroOrOne(long[] keys) {
        assertTrue(keys.length <= 1, "more than one element: " + keys.length);
        if (keys.length == 1) {
            assertEquals(LAST_KEY, keys[0]);
        }
    }

    private static void assertZeroOrOne(@Nullable Object[] values) {
        assertTrue(values.length <= 1, "more than one element: " + values.length);
    }
}
