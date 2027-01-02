// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import org.j4work.collections.chm.fastutil.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the sorted map adapter. This test names the places one by one on a map
 * that holds nulls: each callback, function, iterator, view, entry, end and result is walked and every element passed
 * through {@link StoredNullGuard}, and the bytes of a serialized map are searched for the name of the stand-in's class.
 * The guard is shown to fail on the stand-in itself.
 */
class FastutilInt2ObjectConcurrentSkipListMapMarkerNeverLeaksTest {

    private static final int FIRST = 1;
    private static final int NULL_KEY_ONE = 2;
    private static final int THIRD = 3;
    private static final int NULL_KEY_TWO = 4;
    private static final int END = 5;
    private static final int ENTRIES = 4;

    private static FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> mapWithNulls() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        map.put(FIRST, "a");
        map.put(NULL_KEY_ONE, null);
        map.put(THIRD, "b");
        map.put(NULL_KEY_TWO, null);
        return map;
    }

    private static List<Int2ObjectSortedMap<@Nullable String>> targets() {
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
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(same(map.get(NULL_KEY_ONE)));
            assertNull(same(map.get((Object) Integer.valueOf(NULL_KEY_ONE))));
            assertNull(same(map.getOrDefault(NULL_KEY_ONE, "other")));
            assertNull(same(map.put(NULL_KEY_ONE, null)));
            assertNull(same(map.putIfAbsent(NULL_KEY_ONE, "other")));
            assertNull(same(map.replace(NULL_KEY_ONE, null)));
            assertNull(same(map.remove(NULL_KEY_ONE)));
            assertNull(same(map.remove(Integer.valueOf(NULL_KEY_TWO))));
        }
    }

    @Test
    void noFunctionOfAnyMethodSeesTheStandIn() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            final List<@Nullable String> collected = new ArrayList<>();
            final BiFunction<Integer, @Nullable String, @Nullable String> computing = (key, each) -> same(each);
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> merging =
                    (old, given) -> same(old);
            final BiConsumer<Integer, @Nullable String> consumer = (key, each) -> collected.add(same(each));
            map.forEach(consumer);
            map.replaceAll((key, each) -> same(each));
            map.computeIfPresent(NULL_KEY_ONE, computing);
            map.put(NULL_KEY_ONE, null);
            map.compute(NULL_KEY_ONE, computing);
            map.put(NULL_KEY_ONE, null);
            map.compute(Integer.valueOf(NULL_KEY_ONE), computing);
            map.put(NULL_KEY_ONE, null);
            map.merge(NULL_KEY_ONE, "merged", merging);
            map.put(NULL_KEY_ONE, null);
            map.merge(Integer.valueOf(NULL_KEY_ONE), "merged", merging);
            final IntFunction<@Nullable String> neverCalled = given -> "never called";
            map.computeIfAbsent(NULL_KEY_TWO, neverCalled);
            assertEquals(ENTRIES, collected.size());
        }
    }

    private static void walk(ObjectBidirectionalIterator<Int2ObjectMap.Entry<@Nullable String>> iterator) {
        while (iterator.hasNext()) {
            same(iterator.next().getValue());
        }
        while (iterator.hasPrevious()) {
            same(iterator.previous().getValue());
        }
    }

    @Test
    void noViewIteratorEntryOrStreamReturnsTheStandIn() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            for (final @Nullable String each : map.values()) {
                same(each);
            }
            map.values().stream().forEach(each -> same(each));
            map.values().spliterator().forEachRemaining(each -> same(each));
            for (final Object each : map.values().toArray()) {
                StoredNullGuard.check(each);
            }
            walk(map.int2ObjectEntrySet().iterator());
            walk(Int2ObjectSortedMapData.fastOrPlain(map));
            walk(map.int2ObjectEntrySet().iterator(
                    new AbstractInt2ObjectMap.BasicEntry<@Nullable String>(NULL_KEY_ONE, null)));
            for (final Int2ObjectMap.Entry<@Nullable String> entry : map.int2ObjectEntrySet()) {
                same(entry.setValue(entry.getValue()));
            }
            map.entrySet().stream().forEach(entry -> same(entry.getValue()));
            same(map.int2ObjectEntrySet().first().getValue());
            same(map.int2ObjectEntrySet().last().getValue());
            assertEquals(-1, map.toString().indexOf("StoredNull"));
            assertEquals(-1, map.values().toString().indexOf("StoredNull"));
            assertEquals(-1, map.int2ObjectEntrySet().toString().indexOf("StoredNull"));
        }
    }

    private static void check(Map.@Nullable Entry<Integer, @Nullable String> entry) {
        if (entry == null) {
            throw new AssertionError("the map must hold entries");
        }
        same(entry.getValue());
    }

    @Test
    void noEndReturnsTheStandIn() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map = mapWithNulls();
        map.put(FIRST, null);
        check(map.firstEntry());
        check(map.lastEntry());
        check(map.pollFirstEntry());
        check(map.pollLastEntry());
        same(map.int2ObjectEntrySet().first().getValue());
        assertEquals(2, map.size());
    }

    @Test
    void aCloneAndACopyKeepTheNullsAsNulls() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map = mapWithNulls();
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> copy = map.clone();
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> built =
                new FastutilInt2ObjectConcurrentSkipListMap<>(map);
        for (final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> each : List.of(copy, built)) {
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
