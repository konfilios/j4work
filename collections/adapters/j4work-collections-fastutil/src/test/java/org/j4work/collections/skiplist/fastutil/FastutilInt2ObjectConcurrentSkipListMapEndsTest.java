// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

/**
 * The ends of the map, of its views, and of their key sets and entry sets: called through {@code SortedMap} and
 * {@code SortedSet} by several threads, every poll returns a mapping that no other thread gets; one thread at a time
 * they answer as reading an end of fastutil's tree map does; and the entries returned are detached.
 */
class FastutilInt2ObjectConcurrentSkipListMapEndsTest {

    private static final int THREADS = 8;
    private static final int NULL_EVERY = 3;
    private static final int KEY_COUNT = 1000;
    private static final int ROUNDS = 10;
    private static final int SEEDS = 50;
    private static final int VIEW_START = 100;
    private static final int VIEW_END = 900;
    private static final String FROM_21 = "the sequenced collections exist from Java 21";

    private static FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> filled() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(index, valueOfKey(index));
        }
        return map;
    }

    /**
     * The value that the filled map gives the key; every third key has a null value.
     */
    @Nullable
    private static String valueOfKey(int key) {
        return key % NULL_EVERY == 0 ? null : Int2ObjectSortedMapData.derivedFrom(key);
    }

    /**
     * Calls the method once; the result, or null if the target was empty, which a map says by null and a set by an
     * exception.
     */
    @Nullable
    private static Object called(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException thrown) {
            if (thrown.getCause() instanceof NoSuchElementException) {
                return null;
            }
            throw new AssertionError(method.getName() + " threw", thrown.getCause());
        } catch (IllegalAccessException refused) {
            throw new AssertionError(method.getName() + " cannot be called", refused);
        }
    }

    /**
     * Counts the key of a key or of an entry, whose value must be the one of its key.
     */
    private static void count(Object removed, AtomicIntegerArray counts) {
        if (removed instanceof Map.Entry<?, ?> entry) {
            final Integer key = assertInstanceOf(Integer.class, entry.getKey());
            assertEquals(valueOfKey(key.intValue()), entry.getValue());
            counts.incrementAndGet(key.intValue());
        } else {
            counts.incrementAndGet(assertInstanceOf(Integer.class, removed).intValue());
        }
    }

    private static void assertEveryKeyOnce(Method method, UnaryOperator<Int2ObjectSortedMap<@Nullable String>> scope,
            Function<Int2ObjectSortedMap<@Nullable String>, Object> part, int firstKey, int endKey) {
        for (int round = 0; round < ROUNDS; round++) {
            final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
            final Int2ObjectSortedMap<@Nullable String> view = scope.apply(map);
            final Object target = part.apply(view);
            final AtomicIntegerArray counts = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                Object removed = called(method, target);
                while (removed != null) {
                    count(removed, counts);
                    removed = called(method, target);
                }
            });
            for (int index = 0; index < KEY_COUNT; index++) {
                final int expected = index >= firstKey && index < endKey ? 1 : 0;
                assertEquals(expected, counts.get(index), method.getName() + " returned key " + index);
            }
            assertTrue(view.isEmpty());
            assertEquals(KEY_COUNT - (endKey - firstKey), map.size());
        }
    }

    private static void assertEveryKeyOnceOfTheMapAndOfAView(
            Method method, Function<Int2ObjectSortedMap<@Nullable String>, Object> part) {
        assertEveryKeyOnce(method, map -> map, part, 0, KEY_COUNT);
        assertEveryKeyOnce(method, map -> map.subMap(VIEW_START, VIEW_END), part, VIEW_START, VIEW_END);
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentPollsThroughSortedMapReturnEveryMappingOnce() throws NoSuchMethodException {
        for (final String name : List.of("pollFirstEntry", "pollLastEntry")) {
            assertEveryKeyOnceOfTheMapAndOfAView(SortedMap.class.getMethod(name), map -> map);
        }
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemovalsOfTheEndsOfTheKeySetReturnEveryKeyOnce() throws NoSuchMethodException {
        for (final String name : List.of("removeFirst", "removeLast")) {
            assertEveryKeyOnceOfTheMapAndOfAView(SortedSet.class.getMethod(name), map -> map.keySet());
        }
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemovalsOfTheEndsOfTheEntrySetReturnEveryMappingOnce() throws NoSuchMethodException {
        for (final String name : List.of("removeFirst", "removeLast")) {
            assertEveryKeyOnceOfTheMapAndOfAView(
                    SortedSet.class.getMethod(name), map -> map.int2ObjectEntrySet());
        }
    }

    // ---- one thread, against the tree map, on every Java version ----

    private static Map.@Nullable Entry<Integer, @Nullable String> end(
            Int2ObjectSortedMap<@Nullable String> map, boolean first, boolean removes) {
        if (map instanceof FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> whole) {
            if (removes) {
                return first ? whole.pollFirstEntry() : whole.pollLastEntry();
            }
            return first ? whole.firstEntry() : whole.lastEntry();
        }
        final Int2ObjectSortedMapView<@Nullable String> view = viewOf(map);
        if (removes) {
            return first ? view.pollFirstEntry() : view.pollLastEntry();
        }
        return first ? view.firstEntry() : view.lastEntry();
    }

    /**
     * The adapter's view behind the interface; the type system cannot express the value type of the class.
     */
    private static Int2ObjectSortedMapView<@Nullable String> viewOf(Int2ObjectSortedMap<@Nullable String> map) {
        if (map instanceof Int2ObjectSortedMapView<@Nullable String> view) {
            return view;
        }
        throw new AssertionError("the map must be a view of the adapter, but was " + map.getClass());
    }

    private static String expectedEnd(Int2ObjectSortedMap<@Nullable String> reference, boolean first) {
        final int key = first ? reference.firstIntKey() : reference.lastIntKey();
        return Int2ObjectSortedMapData.text(
                new AbstractInt2ObjectMap.BasicEntry<@Nullable String>(key, reference.get(key)));
    }

    private static void takeEndsUntilEmpty(
            Int2ObjectSortedMap<@Nullable String> map,
            Int2ObjectSortedMap<@Nullable String> reference, Random random, String where) {
        while (!reference.isEmpty()) {
            final boolean first = random.nextBoolean();
            final String expected = expectedEnd(reference, first);
            assertEquals(expected, Int2ObjectSortedMapData.text(present(end(map, first, false))), where);
            assertEquals(expected, Int2ObjectSortedMapData.text(present(end(map, first, true))), where);
            reference.remove(first ? reference.firstIntKey() : reference.lastIntKey());
        }
        for (final boolean first : new boolean[] {true, false}) {
            assertNull(end(map, first, false), where);
            assertNull(end(map, first, true), where);
        }
    }

    private static Object present(@Nullable Object value) {
        if (value == null) {
            throw new AssertionError("the map must hold entries");
        }
        return value;
    }

    @Test
    void theEndsAnswerAsReadingAnEndOfTheTreeMapAndRemovingIt() {
        for (final String name : Int2ObjectSortedMapData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                final Random random = new Random(seed);
                final Int2ObjectRBTreeMap<@Nullable String> reference = Int2ObjectSortedMapData.someEntries(random);
                final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                        new FastutilInt2ObjectConcurrentSkipListMap<>(reference);
                final String where = name + ", seed " + seed;
                takeEndsUntilEmpty(Int2ObjectSortedMapData.scope(name).apply(map),
                        Int2ObjectSortedMapData.scope(name).apply(reference), random, where);
                assertEquals(Int2ObjectSortedMapData.contents(reference),
                        Int2ObjectSortedMapData.contents(map), where);
            }
        }
    }

    @Test
    void theEntriesOfTheEndsAreDetached() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        for (final Int2ObjectSortedMap<@Nullable String> target : List.of(map, map.headMap(VIEW_END))) {
            for (final boolean first : new boolean[] {true, false}) {
                for (final boolean removes : new boolean[] {true, false}) {
                    final Map.Entry<Integer, @Nullable String> entry = end(target, first, removes);
                    if (entry == null) {
                        throw new AssertionError("the map must hold entries");
                    }
                    final String value = entry.getValue();
                    assertThrows(UnsupportedOperationException.class, () -> entry.setValue(value));
                }
            }
        }
    }
}
