// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongObjectBiConsumer;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.LongFunction;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the adapter. This test names the places one by one on a map that holds
 * nulls: each callback, function, iterator, view, entry and result is walked and every element passed through
 * {@link StoredNullGuard}, and the bytes of a serialized map are searched for the name of the stand-in's class. The
 * guard is shown to fail on the stand-in itself.
 */
class FastutilLong2ObjectConcurrentHashMapMarkerNeverLeaksTest {

    private static final int FIRST = 1;
    private static final int NULL_ENTRY = 2;
    private static final int THIRD = 3;
    private static final int SECOND_NULL_ENTRY = 4;
    private static final int ENTRIES = 4;
    private static final int ABSENT_INDEX = 50;

    private static FastutilLong2ObjectConcurrentHashMap<@Nullable String> mapWithNulls() {
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentHashMap<>();
        map.put(Long2ObjectEntryData.keyAt(FIRST), "a");
        map.put(Long2ObjectEntryData.keyAt(NULL_ENTRY), null);
        map.put(Long2ObjectEntryData.keyAt(THIRD), "b");
        map.put(Long2ObjectEntryData.keyAt(SECOND_NULL_ENTRY), null);
        return map;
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
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final long nullKey = Long2ObjectEntryData.keyAt(NULL_ENTRY);
        assertNull(map.get(nullKey));
        assertNull(map.get((Object) Long.valueOf(nullKey)));
        assertNull(map.getOrDefault(nullKey, "other"));
        assertTrue(map.containsKey(nullKey));
        assertTrue(map.containsValue(null));
        map.defaultReturnValue("the default");
        assertEquals("the default", map.get(Long2ObjectEntryData.keyAt(ABSENT_INDEX)));
        map.defaultReturnValue(null);
        assertNull(map.defaultReturnValue());
    }

    @Test
    void noFunctionOfAnyMethodSeesTheStandIn() {
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final List<@Nullable String> collected = new ArrayList<>();
        final long nullKey = Long2ObjectEntryData.keyAt(NULL_ENTRY);
        final LongObjectBiConsumer<@Nullable String> typedConsumer = (key, each) -> collected.add(same(each));
        final BiConsumer<Long, @Nullable String> boxedConsumer = (key, each) -> collected.add(same(each));
        map.forEach(typedConsumer);
        map.forEach(boxedConsumer);
        map.computeIfPresent(nullKey, (key, each) -> same(each));
        map.compute(nullKey, (key, each) -> same(each));
        map.merge(nullKey, "merged", (old, given) -> same(old));
        map.replaceAll((key, each) -> same(each));
        final LongFunction<@Nullable String> neverCalled = given -> "never called";
        map.computeIfAbsent(nullKey, neverCalled);
        assertEquals(ENTRIES * 2, collected.size());
    }

    @Test
    void noViewIteratorEntryOrStreamReturnsTheStandIn() {
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        for (final @Nullable String each : map.values()) {
            same(each);
        }
        final Iterator<@Nullable String> values = map.values().iterator();
        while (values.hasNext()) {
            same(values.next());
        }
        map.values().stream().forEach(each -> same(each));
        map.values().spliterator().forEachRemaining(each -> same(each));
        for (final Long2ObjectMap.Entry<@Nullable String> entry : map.long2ObjectEntrySet()) {
            same(entry.getValue());
            same(entry.setValue(entry.getValue()));
        }
        final ObjectIterator<Long2ObjectMap.Entry<@Nullable String>> fast =
                map.long2ObjectEntrySet().fastIterator();
        while (fast.hasNext()) {
            same(fast.next().getValue());
        }
        map.entrySet().stream().forEach(entry -> same(entry.getValue()));
        assertEquals(-1, map.toString().indexOf("StoredNull"));
        assertEquals(-1, map.values().toString().indexOf("StoredNull"));
        assertEquals(-1, map.long2ObjectEntrySet().toString().indexOf("StoredNull"));
        assertEquals(ENTRIES, map.values().size());
    }

    @Test
    void aCloneAndACopyKeepTheNullsAsNulls() {
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map = mapWithNulls();
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> copy = map.clone();
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> built =
                new FastutilLong2ObjectConcurrentHashMap<>(map);
        for (final FastutilLong2ObjectConcurrentHashMap<@Nullable String> each : List.of(copy, built)) {
            assertEquals(map, each);
            assertNull(each.get(Long2ObjectEntryData.keyAt(NULL_ENTRY)));
            assertTrue(each.containsKey(Long2ObjectEntryData.keyAt(NULL_ENTRY)));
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
