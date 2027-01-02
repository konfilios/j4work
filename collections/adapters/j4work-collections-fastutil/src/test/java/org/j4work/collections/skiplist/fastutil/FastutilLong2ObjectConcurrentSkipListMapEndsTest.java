// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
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
class FastutilLong2ObjectConcurrentSkipListMapEndsTest {

    private static final int THREADS = 8;
    private static final int NULL_EVERY = 3;
    private static final int KEY_COUNT = 1000;
    private static final int ROUNDS = 10;
    private static final int SEEDS = 50;
    private static final int VIEW_START = 100;
    private static final int VIEW_END = 900;
    private static final String FROM_21 = "the sequenced collections exist from Java 21";

    private static FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> filled() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(index, valueOfKey(index));
        }
        return map;
    }

    /**
     * The value that the filled map gives the key; every third key has a null value.
     */
    @Nullable
    private static String valueOfKey(long key) {
        return key % NULL_EVERY == 0 ? null : Long2ObjectSortedMapData.derivedFrom(key);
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
            final Long key = assertInstanceOf(Long.class, entry.getKey());
            assertEquals(valueOfKey(key.longValue()), entry.getValue());
            counts.incrementAndGet(key.intValue());
        } else {
            counts.incrementAndGet(assertInstanceOf(Long.class, removed).intValue());
        }
    }

    private static void assertEveryKeyOnce(Method method, UnaryOperator<Long2ObjectSortedMap<@Nullable String>> scope,
            Function<Long2ObjectSortedMap<@Nullable String>, Object> part, int firstKey, int endKey) {
        for (int round = 0; round < ROUNDS; round++) {
            final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
            final Long2ObjectSortedMap<@Nullable String> view = scope.apply(map);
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
            Method method, Function<Long2ObjectSortedMap<@Nullable String>, Object> part) {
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
                    SortedSet.class.getMethod(name), map -> map.long2ObjectEntrySet());
        }
    }

    // ---- one thread, against the tree map, on every Java version ----

    private static Map.@Nullable Entry<Long, @Nullable String> end(
            Long2ObjectSortedMap<@Nullable String> map, boolean first, boolean removes) {
        if (map instanceof FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> whole) {
            if (removes) {
                return first ? whole.pollFirstEntry() : whole.pollLastEntry();
            }
            return first ? whole.firstEntry() : whole.lastEntry();
        }
        final Long2ObjectSortedMapView<@Nullable String> view = viewOf(map);
        if (removes) {
            return first ? view.pollFirstEntry() : view.pollLastEntry();
        }
        return first ? view.firstEntry() : view.lastEntry();
    }

    /**
     * The adapter's view behind the interface; the type system cannot express the value type of the class.
     */
    private static Long2ObjectSortedMapView<@Nullable String> viewOf(Long2ObjectSortedMap<@Nullable String> map) {
        if (map instanceof Long2ObjectSortedMapView<@Nullable String> view) {
            return view;
        }
        throw new AssertionError("the map must be a view of the adapter, but was " + map.getClass());
    }

    private static String expectedEnd(Long2ObjectSortedMap<@Nullable String> reference, boolean first) {
        final long key = first ? reference.firstLongKey() : reference.lastLongKey();
        return Long2ObjectSortedMapData.text(
                new AbstractLong2ObjectMap.BasicEntry<@Nullable String>(key, reference.get(key)));
    }

    private static void takeEndsUntilEmpty(
            Long2ObjectSortedMap<@Nullable String> map,
            Long2ObjectSortedMap<@Nullable String> reference, Random random, String where) {
        while (!reference.isEmpty()) {
            final boolean first = random.nextBoolean();
            final String expected = expectedEnd(reference, first);
            assertEquals(expected, Long2ObjectSortedMapData.text(present(end(map, first, false))), where);
            assertEquals(expected, Long2ObjectSortedMapData.text(present(end(map, first, true))), where);
            reference.remove(first ? reference.firstLongKey() : reference.lastLongKey());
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
        for (final String name : Long2ObjectSortedMapData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                final Random random = new Random(seed);
                final Long2ObjectRBTreeMap<@Nullable String> reference = Long2ObjectSortedMapData.someEntries(random);
                final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                        new FastutilLong2ObjectConcurrentSkipListMap<>(reference);
                final String where = name + ", seed " + seed;
                takeEndsUntilEmpty(Long2ObjectSortedMapData.scope(name).apply(map),
                        Long2ObjectSortedMapData.scope(name).apply(reference), random, where);
                assertEquals(Long2ObjectSortedMapData.contents(reference),
                        Long2ObjectSortedMapData.contents(map), where);
            }
        }
    }

    @Test
    void theEntriesOfTheEndsAreDetached() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        for (final Long2ObjectSortedMap<@Nullable String> target : List.of(map, map.headMap(VIEW_END))) {
            for (final boolean first : new boolean[] {true, false}) {
                for (final boolean removes : new boolean[] {true, false}) {
                    final Map.Entry<Long, @Nullable String> entry = end(target, first, removes);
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
