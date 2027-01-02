// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.j4work.collections.chm.fastutil.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the sorted map adapter. This test names the places one by one on a map
 * that holds nulls: each callback, function, iterator, view, entry, end and result is walked and every element passed
 * through {@link StoredNullGuard}, and the bytes of a serialized map are searched for the name of the stand-in's class.
 * The guard is shown to fail on the stand-in itself.
 */
class FastutilLong2ObjectConcurrentSkipListMapMarkerNeverLeaksTest {

    private static final long FIRST = 1;
    private static final long NULL_KEY_ONE = 2;
    private static final long THIRD = 3;
    private static final long NULL_KEY_TWO = 4;
    private static final long END = 5;
    private static final int ENTRIES = 4;

    private static FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> mapWithNulls() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        map.put(FIRST, "a");
        map.put(NULL_KEY_ONE, null);
        map.put(THIRD, "b");
        map.put(NULL_KEY_TWO, null);
        return map;
    }

    private static List<Long2ObjectSortedMap<@Nullable String>> targets() {
        return List.of(mapWithNulls(), mapWithNulls().headMap(END));
    }

    @Nullable
    private static String same(@Nullable String each) {
        return StoredNullGuard.check(each);
    }

    @Test
    void theGuardFailsOnTheStandInItself() {
        final Object standIn = StoredNull.stored(null);
        assertThrows(AssertionError.class, () -> StoredNullGuard.check(standIn));
    }

    @Test
    void theNullsComeBackAsNullsFromEveryRead() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(same(map.get(NULL_KEY_ONE)));
            assertNull(same(map.get((Object) Long.valueOf(NULL_KEY_ONE))));
            assertNull(same(map.getOrDefault(NULL_KEY_ONE, "other")));
            assertNull(same(map.put(NULL_KEY_ONE, null)));
            assertNull(same(map.putIfAbsent(NULL_KEY_ONE, "other")));
            assertNull(same(map.replace(NULL_KEY_ONE, null)));
            assertNull(same(map.remove(NULL_KEY_ONE)));
            assertNull(same(map.remove(Long.valueOf(NULL_KEY_TWO))));
        }
    }

    @Test
    void noFunctionOfAnyMethodSeesTheStandIn() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            final List<@Nullable String> collected = new ArrayList<>();
            final BiFunction<Long, @Nullable String, @Nullable String> computing = (key, each) -> same(each);
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> merging =
                    (old, given) -> same(old);
            final BiConsumer<Long, @Nullable String> consumer = (key, each) -> collected.add(same(each));
            map.forEach(consumer);
            map.replaceAll((key, each) -> same(each));
            map.computeIfPresent(NULL_KEY_ONE, computing);
            map.put(NULL_KEY_ONE, null);
            map.compute(NULL_KEY_ONE, computing);
            map.put(NULL_KEY_ONE, null);
            map.compute(Long.valueOf(NULL_KEY_ONE), computing);
            map.put(NULL_KEY_ONE, null);
            map.merge(NULL_KEY_ONE, "merged", merging);
            map.put(NULL_KEY_ONE, null);
            map.merge(Long.valueOf(NULL_KEY_ONE), "merged", merging);
            final LongFunction<@Nullable String> neverCalled = given -> "never called";
            map.computeIfAbsent(NULL_KEY_TWO, neverCalled);
            assertEquals(ENTRIES, collected.size());
        }
    }

    private static void walk(ObjectBidirectionalIterator<Long2ObjectMap.Entry<@Nullable String>> iterator) {
        while (iterator.hasNext()) {
            same(iterator.next().getValue());
        }
        while (iterator.hasPrevious()) {
            same(iterator.previous().getValue());
        }
    }

    @Test
    void noViewIteratorEntryOrStreamReturnsTheStandIn() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            for (final @Nullable String each : map.values()) {
                same(each);
            }
            map.values().stream().forEach(each -> same(each));
            map.values().spliterator().forEachRemaining(each -> same(each));
            for (final Object each : map.values().toArray()) {
                StoredNullGuard.check(each);
            }
            walk(map.long2ObjectEntrySet().iterator());
            walk(Long2ObjectSortedMapData.fastOrPlain(map));
            walk(map.long2ObjectEntrySet().iterator(
                    new AbstractLong2ObjectMap.BasicEntry<@Nullable String>(NULL_KEY_ONE, null)));
            for (final Long2ObjectMap.Entry<@Nullable String> entry : map.long2ObjectEntrySet()) {
                same(entry.setValue(entry.getValue()));
            }
            map.entrySet().stream().forEach(entry -> same(entry.getValue()));
            same(map.long2ObjectEntrySet().first().getValue());
            same(map.long2ObjectEntrySet().last().getValue());
            assertEquals(-1, map.toString().indexOf("StoredNull"));
            assertEquals(-1, map.values().toString().indexOf("StoredNull"));
            assertEquals(-1, map.long2ObjectEntrySet().toString().indexOf("StoredNull"));
        }
    }

    private static void check(Map.@Nullable Entry<Long, @Nullable String> entry) {
        if (entry == null) {
            throw new AssertionError("the map must hold entries");
        }
        same(entry.getValue());
    }

    @Test
    void noEndReturnsTheStandIn() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = mapWithNulls();
        map.put(FIRST, null);
        check(map.firstEntry());
        check(map.lastEntry());
        check(map.pollFirstEntry());
        check(map.pollLastEntry());
        same(map.long2ObjectEntrySet().first().getValue());
        assertEquals(2, map.size());
    }

    @Test
    void aCloneAndACopyKeepTheNullsAsNulls() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = mapWithNulls();
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> copy = map.clone();
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> built =
                new FastutilLong2ObjectConcurrentSkipListMap<>(map);
        for (final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> each : List.of(copy, built)) {
            assertEquals(map, each);
            assertNull(each.get(NULL_KEY_ONE));
            assertTrue(each.containsKey(NULL_KEY_ONE));
        }
    }

    @Test
    void theBytesOfASerializedMapNeverNameTheStandIn() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(mapWithNulls());
        }
        StoredNullGuard.checkBytes(bytes.toByteArray());
    }
}
