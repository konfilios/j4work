package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The three views of the object map, on a map that holds a null key and a null value: each is live both ways and holds
 * the nulls, its iterator removes the entry it last returned, its bulk methods work through the map, an entry's
 * {@code setValue} writes through, the fast iterator of the entry set returns the same entry object each time and the
 * plain iterator a new one, adding is refused, and a traversal, a stream, a spliterator, a hash code or a text of a
 * view never throws or shows the stand-in for a null while other threads write and remove.
 */
class FastutilObject2ObjectConcurrentHashMapViewsTest {

    private static final int ENTRY_COUNT = 50;
    private static final int NULL_VALUE_INDEX = 7;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITING_THREADS = 2;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 300;

    /**
     * The key at the index; index 0 is the null key.
     */
    @Nullable
    private static String key(int index) {
        return index == 0 ? null : "key-" + index;
    }

    private static FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> filled() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(key(index), index == NULL_VALUE_INDEX ? null : "value-" + index);
        }
        return map;
    }

    @Test
    void theKeySetIsLiveBothWaysAndHoldsTheNullKey() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        final Set<@Nullable String> keys = map.keySet();
        assertTrue(keys.contains(null));
        assertFalse(keys.contains("added"));
        map.put("added", "value");
        assertTrue(keys.contains("added"));
        assertEquals(ENTRY_COUNT + 1, keys.size());
        assertTrue(keys.contains(key(NULL_VALUE_INDEX)));
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertFalse(keys.remove(null));
        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theValuesCollectionIsLiveBothWaysAndHoldsTheNull() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        final Collection<@Nullable String> values = map.values();
        assertTrue(values.contains(null));
        assertFalse(values.contains("added"));
        map.put("added", "added");
        assertTrue(values.contains("added"));
        assertEquals(ENTRY_COUNT + 1, values.size());
        assertTrue(values.remove("added"));
        assertFalse(map.containsKey("added"));
        assertTrue(values.remove(null));
        assertFalse(map.containsKey(key(NULL_VALUE_INDEX)));
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theEntrySetIsLiveBothWaysAndHoldsTheNullKeyAndTheNullValue() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        final Set<Map.Entry<@Nullable String, @Nullable String>> entries = map.entrySet();
        final Map.Entry<@Nullable String, @Nullable String> entry = new AbstractMap.SimpleEntry<>("added", "added");
        assertFalse(entries.contains(entry));
        map.put("added", "added");
        assertTrue(entries.contains(entry));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>("added", "other")));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<@Nullable String, @Nullable String>(
                key(NULL_VALUE_INDEX), null)));
        assertTrue(entries.contains(
                new AbstractMap.SimpleEntry<@Nullable String, @Nullable String>(null, map.get(null))));
        final Object notAnEntry = "not an entry";
        assertFalse(entries.contains(notAnEntry));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey("added"));
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theBulkMethodsOfTheViewsWorkThroughTheMap() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> keyed = filled();
        assertTrue(keyed.keySet().removeAll(Arrays.asList("key-1", "key-2")));
        assertFalse(keyed.containsKey("key-1"));
        assertTrue(keyed.keySet().retainAll(Arrays.asList("key-3", "key-4")));
        assertEquals(2, keyed.size());
        assertTrue(keyed.keySet().containsAll(Arrays.asList("key-3", "key-4")));
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> valued = filled();
        assertTrue(valued.values().removeIf(value -> value == null));
        assertEquals(ENTRY_COUNT - 1, valued.size());
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> entered = filled();
        assertTrue(entered.entrySet().removeIf(each -> each.getKey() == null));
        assertFalse(entered.containsKey(null));
        assertEquals(ENTRY_COUNT - 1, entered.size());
    }

    @Test
    void addingThroughAViewIsRefused() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        assertThrows(UnsupportedOperationException.class, () -> map.keySet().add("x"));
        assertThrows(UnsupportedOperationException.class, () -> map.values().add("x"));
        assertThrows(UnsupportedOperationException.class,
                () -> map.entrySet().add(new AbstractMap.SimpleEntry<>("x", "y")));
    }

    @Test
    void theIteratorsRemoveTheEntryTheyLastReturned() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> keyed = filled();
        final Iterator<@Nullable String> keys = keyed.keySet().iterator();
        int removedNullKeys = 0;
        while (keys.hasNext()) {
            if (keys.next() == null) {
                keys.remove();
                removedNullKeys++;
            }
        }
        assertEquals(1, removedNullKeys);
        assertEquals(ENTRY_COUNT - 1, keyed.size());
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> valued = filled();
        final Iterator<@Nullable String> values = valued.values().iterator();
        int removedNulls = 0;
        while (values.hasNext()) {
            if (values.next() == null) {
                values.remove();
                removedNulls++;
            }
        }
        assertEquals(1, removedNulls);
        assertEquals(ENTRY_COUNT - 1, valued.size());
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> fast = filled();
        final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> entries =
                fast.object2ObjectEntrySet().fastIterator();
        entries.next();
        entries.remove();
        assertEquals(ENTRY_COUNT - 1, fast.size());
        assertThrows(IllegalStateException.class, entries::remove);
    }

    @Test
    void anIteratorRemovesTheKeyItReturnedWhateverValueTheKeyHasByThen() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.put("only", "first");
        final Iterator<@Nullable String> values = map.values().iterator();
        assertEquals("first", values.next());
        map.put("only", "second");
        values.remove();
        assertFalse(map.containsKey("only"));
    }

    @Test
    void setValueOnAnEntryWritesThroughAndReturnsTheEntrysPreviousValue() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        for (final Object2ObjectMap.Entry<@Nullable String, @Nullable String> entry : map.object2ObjectEntrySet()) {
            final String key = entry.getKey();
            final String before = entry.getValue();
            assertEquals(before, entry.setValue("replaced"));
            assertEquals("replaced", map.get(key));
            assertEquals("replaced", entry.getValue());
        }
        for (final Object2ObjectMap.Entry<@Nullable String, @Nullable String> entry : map.object2ObjectEntrySet()) {
            if (entry.getKey() == null) {
                assertEquals("replaced", entry.setValue(null));
                assertNull(entry.getValue());
            }
        }
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    @Test
    void theFastIteratorReturnsTheSameEntryObjectEachTimeAndThePlainOneANewOne() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> fast =
                map.object2ObjectEntrySet().fastIterator();
        assertSame(fast.next(), fast.next());
        final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> plain =
                map.object2ObjectEntrySet().iterator();
        assertNotSame(plain.next(), plain.next());
    }

    @Test
    void fastForEachHandsTheSameEntryObjectToEveryElementAndShowsEveryEntry() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        final Set<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> seenEntries =
                Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<@Nullable String> seenKeys = new HashSet<>();
        map.object2ObjectEntrySet().fastForEach(entry -> {
            seenEntries.add(entry);
            seenKeys.add(entry.getKey());
            assertEquals(map.get(entry.getKey()), entry.getValue());
        });
        assertEquals(1, seenEntries.size());
        assertEquals(ENTRY_COUNT, seenKeys.size());
    }

    @Test
    void removeAfterSetValueOnAnEntryRemovesTheKeyForTheFastAndThePlainIterator() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> fastMap = filled();
        final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> fast =
                fastMap.object2ObjectEntrySet().fastIterator();
        final Object2ObjectMap.Entry<@Nullable String, @Nullable String> fastEntry = fast.next();
        final @Nullable String fastKey = fastEntry.getKey();
        fastEntry.setValue("replacement");
        fast.remove();
        assertFalse(fastMap.containsKey(fastKey));
        assertEquals(ENTRY_COUNT - 1, fastMap.size());
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> plainMap = filled();
        final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> plain =
                plainMap.object2ObjectEntrySet().iterator();
        final Object2ObjectMap.Entry<@Nullable String, @Nullable String> plainEntry = plain.next();
        final @Nullable String plainKey = plainEntry.getKey();
        plainEntry.setValue("replacement");
        plain.remove();
        assertFalse(plainMap.containsKey(plainKey));
        assertEquals(ENTRY_COUNT - 1, plainMap.size());
    }

    @Test
    void theTextsAndHashCodesOfTheViewsAreThoseOfFastutilsCollections() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.put(null, null);
        assertEquals("{null}", map.keySet().toString());
        assertEquals("{null}", map.values().toString());
        assertEquals("{null=>null}", map.entrySet().toString());
        assertEquals("{null=>null}", map.toString());
        assertEquals(0, map.keySet().hashCode());
        assertEquals(0, map.entrySet().hashCode());
    }

    @Test
    void traversalsAndViewMethodsNeverThrowWhileThreadsWriteAndRemove() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = filled();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
            } else {
                traverse(map);
            }
        });
    }

    private static void write(FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map,
            int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final String key = key((round * 7 + thread) % ENTRY_COUNT);
            if (round % 2 == 0) {
                map.put(key, round % 3 == 0 ? null : "value-" + round % 11);
            } else {
                map.remove(key);
            }
        }
    }

    private static void traverse(FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map) {
        final Set<@Nullable String> universe = new HashSet<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            universe.add(key(index));
        }
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            for (final String key : map.keySet()) {
                assertTrue(universe.contains(StoredNullGuard.check(key)), "a key outside the written ones: " + key);
            }
            for (final String value : map.values()) {
                StoredNullGuard.check(value);
            }
            final ObjectIterator<Object2ObjectMap.Entry<@Nullable String, @Nullable String>> fast =
                    map.object2ObjectEntrySet().fastIterator();
            while (fast.hasNext()) {
                final Object2ObjectMap.Entry<@Nullable String, @Nullable String> entry = fast.next();
                assertTrue(universe.contains(StoredNullGuard.check(entry.getKey())));
                StoredNullGuard.check(entry.getValue());
            }
            callTheOtherViewMethods(map);
        }
    }

    private static void callTheOtherViewMethods(
            FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map) {
        consume(map.keySet().hashCode());
        consume(map.values().toString().length());
        consume(map.object2ObjectEntrySet().hashCode());
        assertTrue(map.keySet().toString().startsWith("{"));
        assertTrue(map.object2ObjectEntrySet().toString().startsWith("{"));
        assertTrue(map.keySet().stream().count() >= 0);
        assertTrue(map.values().stream().count() >= 0);
        assertTrue(map.entrySet().stream().count() >= 0);
        map.values().spliterator().forEachRemaining(value -> StoredNullGuard.check(value));
        map.keySet().spliterator().forEachRemaining(key -> StoredNullGuard.check(key));
        assertFalse(map.toString().contains("StoredNull"));
        consume(map.hashCode());
    }

    /**
     * Takes a result that the test only needs to have been computed without an exception.
     */
    private static void consume(int ignored) {
        assertNotNull(Integer.valueOf(ignored));
    }
}
