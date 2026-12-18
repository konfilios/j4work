package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.impl.tuple.Tuples;
import org.junit.jupiter.api.Test;

/**
 * What is ours in the wrappers that {@code asUnmodifiable()} and {@code asSynchronized()} of the generic adapter
 * return: {@code toImmutable()} copying first, and the four {@code getIfAbsentPut} forms of the read-only wrapper being
 * one read. The lazy views are live, as those of Eclipse's own map are. The methods of Eclipse's wrappers that only
 * forward are Eclipse's to test.
 */
class LiveMutableMapWrappersTest {

    private static final int ITERATIONS = 20000;
    private static final int LAST_KEY = 7;
    private static final int LAST_VALUE = 70;

    private static EclipseObjectObjectConcurrentHashMap<Integer, Integer> filled() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        map.put(1, 10);
        map.put(2, 20);
        return map;
    }

    @Test
    void getIfAbsentPutOfThePresentKeyReturnsTheValueInEveryFormAndRunsNoFunction() {
        final MutableMap<Integer, Integer> view = filled().asUnmodifiable();
        final AtomicInteger calls = new AtomicInteger();
        assertEquals(10, view.getIfAbsentPut(1, 99));
        assertEquals(10, view.getIfAbsentPut(1, () -> calls.incrementAndGet()));
        assertEquals(10, view.getIfAbsentPutWith(1, (Integer parameter) -> calls.incrementAndGet(), 5));
        assertEquals(10, view.getIfAbsentPutWithKey(1, key -> calls.incrementAndGet()));
        assertEquals(0, calls.get());
    }

    @Test
    void getIfAbsentPutOfAnAbsentKeyThrowsInEveryFormAndChangesNothing() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = filled();
        final MutableMap<Integer, Integer> view = map.asUnmodifiable();
        assertThrows(UnsupportedOperationException.class, () -> view.getIfAbsentPut(3, 99));
        assertThrows(UnsupportedOperationException.class, () -> view.getIfAbsentPut(3, () -> 99));
        assertThrows(UnsupportedOperationException.class,
                () -> view.getIfAbsentPutWith(3, (Integer parameter) -> 99, 5));
        assertThrows(UnsupportedOperationException.class, () -> view.getIfAbsentPutWithKey(3, key -> 99));
        assertEquals(2, map.size());
        assertFalse(map.containsKey(3));
    }

    @Test
    void theReadOnlyViewIsLiveAndItsToImmutableHasTheContents() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = filled();
        final MutableMap<Integer, Integer> view = map.asUnmodifiable();
        map.put(3, 30);
        final ImmutableMap<Integer, Integer> expected = Maps.mutable.with(1, 10, 2, 20, 3, 30).toImmutable();
        assertEquals(expected, view.toImmutable());
        assertEquals(3, view.size());
    }

    @Test
    void theSynchronizedWrapperWritesThroughAndItsToImmutableHasTheContents() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = filled();
        final MutableMap<Integer, Integer> wrapper = map.asSynchronized();
        wrapper.put(3, 30);
        assertEquals(30, map.get(3));
        assertEquals(Maps.mutable.with(1, 10, 2, 20, 3, 30).toImmutable(), wrapper.toImmutable());
    }

    @Test
    void everyWriteThroughTheReadOnlyViewThrowsAndLeavesTheMapAsItWas() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = filled();
        final MutableMap<Integer, Integer> view = map.asUnmodifiable();
        assertThrows(UnsupportedOperationException.class, () -> view.put(3, 30));
        assertThrows(UnsupportedOperationException.class, () -> view.remove(1));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertThrows(UnsupportedOperationException.class, () -> view.putAll(Map.of(3, 30)));
        assertThrows(UnsupportedOperationException.class, () -> view.keySet().remove(1));
        assertThrows(UnsupportedOperationException.class, () -> view.values().remove(10));
        assertThrows(UnsupportedOperationException.class, () -> view.entrySet().clear());
        assertEquals(Map.of(1, 10, 2, 20), map);
    }

    @Test
    void toImmutableOfTheMapAndOfItsViewsNeverFailsWhileTheLastEntryIsReplaced() throws InterruptedException {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        map.put(LAST_KEY, LAST_VALUE);
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Thread writer = new Thread(() -> {
            for (int round = 0; round < ITERATIONS; round++) {
                map.remove(LAST_KEY);
                map.put(LAST_KEY, LAST_VALUE);
            }
        });
        final Thread reader = new Thread(() -> {
            try {
                for (int round = 0; round < ITERATIONS; round++) {
                    assertZeroOrOne(map.toImmutable());
                    assertZeroOrOne(map.asUnmodifiable().toImmutable());
                    assertZeroOrOne(map.asSynchronized().toImmutable());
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

    private static void assertZeroOrOne(ImmutableMap<Integer, Integer> copy) {
        assertTrue(copy.size() <= 1, "more than one entry: " + copy.size());
        if (copy.notEmpty()) {
            assertEquals(LAST_VALUE, copy.get(LAST_KEY));
        }
    }

    private static void assertLive(MutableMap<Integer, Integer> map) {
        map.put(1, 10);
        final RichIterable<Integer> keys = map.keysView();
        final RichIterable<Integer> values = map.valuesView();
        final RichIterable<?> pairs = map.keyValuesView();
        map.put(2, 20);
        assertEquals(2, keys.size());
        assertEquals(2, values.size());
        assertEquals(2, pairs.size());
        assertTrue(pairs.contains(Tuples.pair(2, 20)));
        map.remove(1);
        assertEquals(1, keys.size());
        assertTrue(keys.contains(2));
        assertFalse(pairs.contains(Tuples.pair(1, 10)));
    }

    @Test
    void theLazyViewsOfEclipsesOwnMapAreLive() {
        assertLive(Maps.mutable.empty());
    }

    @Test
    void theLazyViewsOfTheAdapterAreLive() {
        assertLive(new EclipseObjectObjectConcurrentHashMap<>());
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final RichIterable<Integer> lazy = map.asLazy();
        map.put(1, 10);
        assertEquals(1, lazy.size());
    }
}
