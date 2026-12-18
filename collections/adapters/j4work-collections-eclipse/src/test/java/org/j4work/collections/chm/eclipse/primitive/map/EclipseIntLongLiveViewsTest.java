// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.primitive.IntLongMaps;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.api.tuple.primitive.IntLongPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * The lazy views of the adapter are live, as those of Eclipse's own map are: a write after the view was taken shows in
 * it. The key set removes by key, and the equality is Eclipse's {@code IntLongMap} equality in both directions.
 */
class EclipseIntLongLiveViewsTest {

    private static void assertLive(MutableIntLongMap map) {
        map.put(1, 10);
        final LazyIntIterable keys = map.keysView();
        final LazyLongIterable values = map.asLazy();
        final RichIterable<IntLongPair> pairs = map.keyValuesView();
        map.put(2, 20);
        assertArrayEquals(new int[] {1, 2}, keys.toSortedArray());
        assertArrayEquals(new long[] {10, 20}, values.toSortedArray());
        assertEquals(2, pairs.size());
        assertTrue(pairs.contains(PrimitiveTuples.pair((int) 2, (long) 20)));
        map.removeKey(1);
        assertArrayEquals(new int[] {2}, keys.toSortedArray());
        assertArrayEquals(new long[] {20}, values.toSortedArray());
        assertEquals(1, pairs.size());
        assertFalse(pairs.contains(PrimitiveTuples.pair((int) 1, (long) 10)));
    }

    @Test
    void theLazyViewsOfEclipsesOwnMapAreLive() {
        assertLive(IntLongMaps.mutable.empty());
    }

    @Test
    void theLazyViewsOfTheAdapterAreLive() {
        assertLive(new EclipseIntLongConcurrentHashMap());
    }

    @Test
    void removeIfOfTheKeySetRemovesByKeyEvenWhenThePredicateReplacesTheEntry() {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        final boolean changed = map.keySet().removeIf(key -> {
            map.removeKey(key);
            map.put(key, 99);
            return true;
        });
        assertTrue(changed);
        assertEquals(0, map.size());
    }

    @Test
    void retainAllOfTheKeySetKeepsOnlyTheGivenKeys() {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        assertTrue(map.keySet().retainAll(1));
        assertEquals(1, map.size());
        assertEquals(10, map.get(1));
    }

    @Test
    void equalityIsSymmetricWithEclipsesMapAndFalseWithTheLibraryMap() {
        final EclipseIntLongConcurrentHashMap adapter = new EclipseIntLongConcurrentHashMap();
        final MutableIntLongMap eclipse = IntLongMaps.mutable.empty();
        final IntLongConcurrentHashMap library = new IntLongConcurrentHashMap();
        adapter.put(1, 10);
        eclipse.put(1, 10);
        library.put(1, 10);
        assertEquals(adapter, eclipse);
        assertEquals(eclipse, adapter);
        assertFalse(adapter.equals(library));
        assertFalse(library.equals(adapter));
        final EclipseIntLongConcurrentHashMap other = new EclipseIntLongConcurrentHashMap();
        other.put(1, 10);
        assertEquals(adapter, other);
        other.put(2, 20);
        assertFalse(adapter.equals(other));
        assertFalse(other.equals(adapter));
        assertFalse(adapter.equals("not a map"));
    }

    private static MutableLongIterator mapIterator(EclipseIntLongConcurrentHashMap map) {
        return map.longIterator();
    }

    private static MutableLongIterator valuesIterator(EclipseIntLongConcurrentHashMap map) {
        return map.values().longIterator();
    }

    private static EclipseIntLongConcurrentHashMap threeEntries() {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 10);
        map.put(3, 30);
        return map;
    }

    private static void assertRemovesTheEntryItLastReturned(
            Function<EclipseIntLongConcurrentHashMap, MutableLongIterator> iteratorOf) {
        final EclipseIntLongConcurrentHashMap map = threeEntries();
        int lastKey = 0;
        final MutableIntIterator keys = map.keySet().intIterator();
        while (keys.hasNext()) {
            lastKey = keys.next();
        }
        final MutableLongIterator values = iteratorOf.apply(map);
        while (values.hasNext()) {
            values.next();
        }
        values.remove();
        assertEquals(2, map.size());
        assertFalse(map.containsKey(lastKey), "the entry that the iterator returned last is gone");
        for (int key = 1; key <= 3; key++) {
            if (key != lastKey) {
                assertEquals(key == 3 ? 30 : 10, map.get(key), "the entry of key " + key + " stays");
            }
        }
    }

    private static void assertRefusesARemoveWithoutANext(
            Function<EclipseIntLongConcurrentHashMap, MutableLongIterator> iteratorOf) {
        final EclipseIntLongConcurrentHashMap map = threeEntries();
        final MutableLongIterator iterator = iteratorOf.apply(map);
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(2, map.size());
    }

    private static void assertLeavesAnEntryThatChangedMeanwhile(
            Function<EclipseIntLongConcurrentHashMap, MutableLongIterator> iteratorOf) {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 10);
        final MutableLongIterator iterator = iteratorOf.apply(map);
        iterator.next();
        map.put(1, 11);
        iterator.remove();
        assertEquals(1, map.size());
        assertEquals(11, map.get(1), "the entry that holds another value now is not removed");
        final MutableLongIterator second = iteratorOf.apply(map);
        second.next();
        map.removeKey(1);
        second.remove();
        assertEquals(0, map.size());
    }

    @Test
    void theValueIteratorOfTheMapRemovesTheEntryItLastReturned() {
        assertRemovesTheEntryItLastReturned(EclipseIntLongLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionRemovesTheEntryItLastReturned() {
        assertRemovesTheEntryItLastReturned(EclipseIntLongLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorOfTheMapRefusesARemoveBeforeNextAndASecondRemove() {
        assertRefusesARemoveWithoutANext(EclipseIntLongLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionRefusesARemoveBeforeNextAndASecondRemove() {
        assertRefusesARemoveWithoutANext(EclipseIntLongLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorOfTheMapLeavesAnEntryThatAnotherWriterChangedOrRemoved() {
        assertLeavesAnEntryThatChangedMeanwhile(EclipseIntLongLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionLeavesAnEntryThatAnotherWriterChangedOrRemoved() {
        assertLeavesAnEntryThatChangedMeanwhile(EclipseIntLongLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorsOfTheUnmodifiableViewStillRefuseToRemove() {
        final MutableIntLongMap view = threeEntries().asUnmodifiable();
        final MutableLongIterator iterator = view.longIterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        final MutableLongIterator ofValues = view.values().longIterator();
        ofValues.next();
        assertThrows(UnsupportedOperationException.class, ofValues::remove);
    }
}
