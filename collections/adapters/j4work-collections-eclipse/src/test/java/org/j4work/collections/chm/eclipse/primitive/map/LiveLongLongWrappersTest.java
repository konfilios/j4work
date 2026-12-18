// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.primitive.LongLongMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongLongMap;
import org.eclipse.collections.api.map.primitive.MutableLongLongMap;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.junit.jupiter.api.Test;

/**
 * What is ours in the wrappers that {@code asUnmodifiable()} and {@code asSynchronized()} return: the read-only
 * wrapper and the synchronized wrapper of Eclipse, with {@code toImmutable()} copying first, over the map, its key set
 * and its values. The methods of Eclipse's wrappers that only forward are Eclipse's to test.
 */
class LiveLongLongWrappersTest {

    private static final int ITERATIONS = 20000;
    private static final int LAST_KEY = 7;
    private static final int LAST_VALUE = 70;

    private static EclipseLongLongConcurrentHashMap filled() {
        final EclipseLongLongConcurrentHashMap map = new EclipseLongLongConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        return map;
    }

    @Test
    void theReadOnlyViewIsLiveAndItsToImmutableHasTheContents() {
        final EclipseLongLongConcurrentHashMap map = filled();
        final MutableLongLongMap view = map.asUnmodifiable();
        map.put(3, 30);
        final MutableLongLongMap expected = LongLongMaps.mutable.empty();
        expected.put(1, 10);
        expected.put(2, 20);
        expected.put(3, 30);
        assertEquals(expected, view.toImmutable());
        assertEquals(3, view.size());
        assertEquals(30, view.get(3));
    }

    @Test
    void theSynchronizedWrapperWritesThroughAndItsToImmutableHasTheContents() {
        final EclipseLongLongConcurrentHashMap map = filled();
        final MutableLongLongMap wrapper = map.asSynchronized();
        wrapper.put(3, 30);
        assertEquals(30, map.get(3));
        final ImmutableLongLongMap copy = wrapper.toImmutable();
        assertEquals(map, copy);
        assertEquals(3, copy.size());
    }

    @Test
    void toImmutableOfTheReadOnlyAndSynchronizedFormsOfTheKeySetHasTheKeys() {
        final EclipseLongLongConcurrentHashMap map = filled();
        final MutableLongSet keys = map.keySet();
        assertArrayEquals(new long[] {1, 2}, keys.asUnmodifiable().toImmutable().toSortedArray());
        assertArrayEquals(new long[] {1, 2}, keys.asSynchronized().toImmutable().toSortedArray());
    }

    @Test
    void toImmutableOfTheReadOnlyAndSynchronizedFormsOfTheValuesHasTheValues() {
        final EclipseLongLongConcurrentHashMap map = filled();
        final MutableLongCollection values = map.values();
        assertArrayEquals(new long[] {10, 20}, values.asUnmodifiable().toImmutable().toSortedArray());
        assertArrayEquals(new long[] {10, 20}, values.asSynchronized().toImmutable().toSortedArray());
    }

    @Test
    void everyWriteThroughTheReadOnlyFormsThrowsAndLeavesTheMapAsItWas() {
        final EclipseLongLongConcurrentHashMap map = filled();
        final MutableLongLongMap view = map.asUnmodifiable();
        assertThrows(UnsupportedOperationException.class, () -> view.put(3, 30));
        assertThrows(UnsupportedOperationException.class, () -> view.removeKey(1));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertThrows(UnsupportedOperationException.class, () -> view.putAll(LongLongMaps.mutable.empty()));
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().asUnmodifiable().remove(1));
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().asUnmodifiable().add(5));
        assertThrows(UnsupportedOperationException.class, () -> map.values().asUnmodifiable().remove(10));
        assertThrows(UnsupportedOperationException.class, () -> map.values().asUnmodifiable().add(5));
        assertEquals(2, map.size());
        assertEquals(10, map.get(1));
        assertEquals(20, map.get(2));
    }

    @Test
    void toImmutableOfTheMapItsValuesAndItsViewsNeverFailsWhileTheLastEntryIsReplaced() throws InterruptedException {
        final EclipseLongLongConcurrentHashMap map = new EclipseLongLongConcurrentHashMap();
        map.put(LAST_KEY, LAST_VALUE);
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Thread writer = new Thread(() -> {
            for (int round = 0; round < ITERATIONS; round++) {
                map.removeKey(LAST_KEY);
                map.put(LAST_KEY, LAST_VALUE);
            }
        });
        final Thread reader = new Thread(() -> {
            try {
                for (int round = 0; round < ITERATIONS; round++) {
                    assertCopyHasZeroOrOneEntry(map.toImmutable());
                    assertCopyHasZeroOrOneEntry(map.asUnmodifiable().toImmutable());
                    assertCopyHasZeroOrOneEntry(map.asSynchronized().toImmutable());
                    assertZeroOrOne(map.values().toImmutable().toArray(), LAST_VALUE);
                    assertZeroOrOne(map.values().asUnmodifiable().toImmutable().toArray(), LAST_VALUE);
                    assertZeroOrOne(map.keySet().toImmutable().toArray(), LAST_KEY);
                    assertZeroOrOne(map.keySet().asUnmodifiable().toImmutable().toArray(), LAST_KEY);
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

    private static void assertCopyHasZeroOrOneEntry(ImmutableLongLongMap copy) {
        assertZeroOrOne(copy.keysView().toArray(), LAST_KEY);
        assertZeroOrOne(copy.toArray(), LAST_VALUE);
        if (copy.notEmpty()) {
            assertEquals(LAST_VALUE, copy.get(LAST_KEY));
        }
    }

    private static void assertZeroOrOne(long[] elements, long expected) {
        assertTrue(elements.length <= 1, "more than one element: " + elements.length);
        if (elements.length == 1) {
            assertEquals(expected, elements[0]);
        }
    }
}
