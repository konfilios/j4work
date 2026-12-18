// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.Iterator;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The views of the object-valued adapter are live, as those of Eclipse's own map are, with null values among the
 * entries: a write after the view was taken shows in it, {@code keySet()} and {@code values()} write through, and the
 * equality is Eclipse's {@code LongObjectMap} equality in both directions.
 */
class EclipseLongObjectLiveViewsTest {

    private static final long FIRST_KEY = 1;
    private static final long SECOND_KEY = 2;
    private static final long THIRD_KEY = 3;
    @Nullable
    private static final String NOTHING = null;

    private static void assertLive(MutableLongObjectMap<@Nullable String> map) {
        map.put(FIRST_KEY, "a");
        final LazyLongIterable keys = map.keysView();
        final RichIterable<LongObjectPair<@Nullable String>> pairs = map.keyValuesView();
        final Collection<@Nullable String> values = map.values();
        final MutableLongSet keySet = map.keySet();
        map.put(SECOND_KEY, null);
        assertArrayEquals(new long[] {FIRST_KEY, SECOND_KEY}, keys.toSortedArray());
        assertEquals(2, pairs.size());
        assertTrue(pairs.contains(PrimitiveTuples.pair(SECOND_KEY, NOTHING)));
        assertEquals(2, values.size());
        assertTrue(values.contains(null));
        assertTrue(values.contains("a"));
        assertTrue(keySet.contains(SECOND_KEY));
        assertEquals(2, keySet.size());
        map.removeKey(FIRST_KEY);
        assertArrayEquals(new long[] {SECOND_KEY}, keys.toSortedArray());
        assertEquals(1, pairs.size());
        assertFalse(pairs.contains(PrimitiveTuples.pair(FIRST_KEY, "a")));
        assertEquals(1, values.size());
        assertFalse(values.contains("a"));
        assertTrue(values.contains(null));
        assertFalse(keySet.contains(FIRST_KEY));
        map.removeKey(SECOND_KEY);
        assertTrue(values.isEmpty());
        assertTrue(keySet.isEmpty());
        assertEquals(0, keys.size());
    }

    @Test
    void theViewsOfEclipsesOwnMapAreLive() {
        final MutableLongObjectMap<@Nullable String> map = new LongObjectHashMap<>();
        assertLive(map);
    }

    @Test
    void theViewsOfTheAdapterAreLive() {
        final MutableLongObjectMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        assertLive(map);
    }

    @Test
    void removeIfOfTheKeySetRemovesByKeyEvenWhenThePredicateReplacesTheEntry() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, "a");
        map.put(SECOND_KEY, null);
        final boolean changed = map.keySet().removeIf(key -> {
            map.removeKey(key);
            map.put(key, null);
            return true;
        });
        assertTrue(changed);
        assertEquals(0, map.size());
    }

    @Test
    void retainAllOfTheKeySetKeepsOnlyTheGivenKeysAndTheirNulls() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, null);
        map.put(SECOND_KEY, "b");
        assertTrue(map.keySet().retainAll(FIRST_KEY));
        assertEquals(1, map.size());
        assertTrue(map.containsKey(FIRST_KEY));
        assertNull(map.get(FIRST_KEY));
    }

    @Test
    void removingThroughTheKeySetRemovesAnEntryWhoseValueIsNull() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, null);
        map.put(SECOND_KEY, "b");
        assertTrue(map.keySet().remove(FIRST_KEY));
        assertFalse(map.containsKey(FIRST_KEY));
        assertEquals(1, map.size());
    }

    private static void fillWithTwoNulls(MutableLongObjectMap<@Nullable String> map) {
        map.put(FIRST_KEY, null);
        map.put(SECOND_KEY, "b");
        map.put(THIRD_KEY, null);
    }

    @Test
    void removingNullThroughTheValuesCollectionRemovesOneEntryWithANullPerCallAsEclipsesOwnDoes() {
        final MutableLongObjectMap<@Nullable String> eclipse = new LongObjectHashMap<>();
        final MutableLongObjectMap<@Nullable String> adapter = new EclipseLongObjectConcurrentHashMap<>();
        fillWithTwoNulls(eclipse);
        fillWithTwoNulls(adapter);
        for (int call = 0; call < 3; call++) {
            assertEquals(eclipse.values().remove(null), adapter.values().remove(null), "call " + call);
            assertEquals(eclipse.size(), adapter.size(), "size after call " + call);
            assertEquals(eclipse, adapter, "contents after call " + call);
        }
        assertEquals(1, adapter.size());
        assertFalse(adapter.containsValue(null));
        assertEquals("b", adapter.get(SECOND_KEY));
    }

    @Test
    void theValuesIteratorRemovesTheEntryItLastReturnedAlsoWhenItsValueIsNull() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, null);
        map.put(SECOND_KEY, "b");
        map.put(THIRD_KEY, null);
        final Iterator<@Nullable String> values = map.values().iterator();
        while (values.hasNext()) {
            if (values.next() == null) {
                values.remove();
            }
        }
        assertEquals(1, map.size());
        assertFalse(map.containsKey(FIRST_KEY));
        assertFalse(map.containsKey(THIRD_KEY));
        assertEquals("b", map.get(SECOND_KEY));
    }

    @Test
    void theValuesIteratorRemovesTheEntryItLastReturnedNotAnEarlierEntryWithAnEqualValue() {
        final long[] keys = {FIRST_KEY, SECOND_KEY, THIRD_KEY};
        final String[] instances = new String[keys.length];
        final EclipseLongObjectConcurrentHashMap<String> map = new EclipseLongObjectConcurrentHashMap<>();
        for (int index = 0; index < keys.length; index++) {
            instances[index] = new StringBuilder("x").toString();
            map.put(keys[index], instances[index]);
        }
        final Iterator<String> values = map.values().iterator();
        String returned;
        do {
            returned = values.next();
        } while (values.hasNext());
        values.remove();
        assertEquals(keys.length - 1, map.size());
        for (int index = 0; index < keys.length; index++) {
            if (instances[index] == returned) {
                assertFalse(map.containsKey(keys[index]), "the entry that the iterator returned last is gone");
            } else {
                assertSame(instances[index], map.get(keys[index]), "the instance under key " + keys[index]);
            }
        }
    }

    @Test
    void equalityIsSymmetricWithEclipsesMapAndFalseWithTheLibraryMap() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                new EclipseLongObjectConcurrentHashMap<>();
        final LongObjectHashMap<@Nullable String> eclipse = new LongObjectHashMap<>();
        final LongObjectConcurrentHashMap<String> library = new LongObjectConcurrentHashMap<>();
        adapter.put(FIRST_KEY, "a");
        adapter.put(SECOND_KEY, null);
        eclipse.put(FIRST_KEY, "a");
        eclipse.put(SECOND_KEY, null);
        library.put(FIRST_KEY, "a");
        assertEquals(adapter, eclipse);
        assertEquals(eclipse, adapter);
        assertEquals(eclipse.hashCode(), adapter.hashCode());
        assertFalse(adapter.equals(library));
        assertFalse(library.equals(adapter));
        final EclipseLongObjectConcurrentHashMap<@Nullable String> other =
                new EclipseLongObjectConcurrentHashMap<>();
        other.put(FIRST_KEY, "a");
        other.put(SECOND_KEY, null);
        assertEquals(adapter, other);
        other.put(THIRD_KEY, null);
        assertFalse(adapter.equals(other));
        assertFalse(other.equals(adapter));
        assertFalse(adapter.equals("not a map"));
    }

    @Test
    void aNullValueIsNotEqualToAnAbsentKeyInEitherDirection() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> withNull =
                new EclipseLongObjectConcurrentHashMap<>();
        final LongObjectHashMap<@Nullable String> eclipseWithout = new LongObjectHashMap<>();
        withNull.put(FIRST_KEY, null);
        assertFalse(withNull.equals(eclipseWithout));
        assertFalse(eclipseWithout.equals(withNull));
        eclipseWithout.put(FIRST_KEY, null);
        assertEquals(withNull, eclipseWithout);
    }
}
