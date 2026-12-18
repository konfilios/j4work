// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.tuple.primitive.LongDoublePair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * The lazy views of the adapter are live, as those of Eclipse's own map are: a write after the view was taken shows in
 * it. The key set removes by key, and the equality is Eclipse's {@code LongDoubleMap} equality in both directions.
 */
class EclipseLongDoubleLiveViewsTest {

    private static void assertLive(MutableLongDoubleMap map) {
        map.put(1, 10);
        final LazyLongIterable keys = map.keysView();
        final LazyDoubleIterable values = map.asLazy();
        final RichIterable<LongDoublePair> pairs = map.keyValuesView();
        map.put(2, 20);
        assertArrayEquals(new long[] {1, 2}, keys.toSortedArray());
        assertArrayEquals(new double[] {10, 20}, values.toSortedArray());
        assertEquals(2, pairs.size());
        assertTrue(pairs.contains(PrimitiveTuples.pair((long) 2, (double) 20)));
        map.removeKey(1);
        assertArrayEquals(new long[] {2}, keys.toSortedArray());
        assertArrayEquals(new double[] {20}, values.toSortedArray());
        assertEquals(1, pairs.size());
        assertFalse(pairs.contains(PrimitiveTuples.pair((long) 1, (double) 10)));
    }

    @Test
    void theLazyViewsOfEclipsesOwnMapAreLive() {
        assertLive(LongDoubleMaps.mutable.empty());
    }

    @Test
    void theLazyViewsOfTheAdapterAreLive() {
        assertLive(new EclipseLongDoubleConcurrentHashMap());
    }

    @Test
    void removeIfOfTheKeySetRemovesByKeyEvenWhenThePredicateReplacesTheEntry() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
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
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        assertTrue(map.keySet().retainAll(1));
        assertEquals(1, map.size());
        assertEquals(10, map.get(1));
    }

    @Test
    void equalityIsSymmetricWithEclipsesMapAndFalseWithTheLibraryMap() {
        final EclipseLongDoubleConcurrentHashMap adapter = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongDoubleMap eclipse = LongDoubleMaps.mutable.empty();
        final LongDoubleConcurrentHashMap library = new LongDoubleConcurrentHashMap();
        adapter.put(1, 10);
        eclipse.put(1, 10);
        library.put(1, 10);
        assertEquals(adapter, eclipse);
        assertEquals(eclipse, adapter);
        assertFalse(adapter.equals(library));
        assertFalse(library.equals(adapter));
        final EclipseLongDoubleConcurrentHashMap other = new EclipseLongDoubleConcurrentHashMap();
        other.put(1, 10);
        assertEquals(adapter, other);
        other.put(2, 20);
        assertFalse(adapter.equals(other));
        assertFalse(other.equals(adapter));
        assertFalse(adapter.equals("not a map"));
    }

    private static MutableDoubleIterator mapIterator(EclipseLongDoubleConcurrentHashMap map) {
        return map.doubleIterator();
    }

    private static MutableDoubleIterator valuesIterator(EclipseLongDoubleConcurrentHashMap map) {
        return map.values().doubleIterator();
    }

    private static EclipseLongDoubleConcurrentHashMap threeEntries() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 10);
        map.put(3, 30);
        return map;
    }

    private static void assertRemovesTheEntryItLastReturned(
            Function<EclipseLongDoubleConcurrentHashMap, MutableDoubleIterator> iteratorOf) {
        final EclipseLongDoubleConcurrentHashMap map = threeEntries();
        long lastKey = 0;
        final MutableLongIterator keys = map.keySet().longIterator();
        while (keys.hasNext()) {
            lastKey = keys.next();
        }
        final MutableDoubleIterator values = iteratorOf.apply(map);
        while (values.hasNext()) {
            values.next();
        }
        values.remove();
        assertEquals(2, map.size());
        assertFalse(map.containsKey(lastKey), "the entry that the iterator returned last is gone");
        for (long key = 1; key <= 3; key++) {
            if (key != lastKey) {
                assertEquals(key == 3 ? 30 : 10, map.get(key), "the entry of key " + key + " stays");
            }
        }
    }

    private static void assertRefusesARemoveWithoutANext(
            Function<EclipseLongDoubleConcurrentHashMap, MutableDoubleIterator> iteratorOf) {
        final EclipseLongDoubleConcurrentHashMap map = threeEntries();
        final MutableDoubleIterator iterator = iteratorOf.apply(map);
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(2, map.size());
    }

    private static void assertLeavesAnEntryThatChangedMeanwhile(
            Function<EclipseLongDoubleConcurrentHashMap, MutableDoubleIterator> iteratorOf) {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        map.put(1, 10);
        final MutableDoubleIterator iterator = iteratorOf.apply(map);
        iterator.next();
        map.put(1, 11);
        iterator.remove();
        assertEquals(1, map.size());
        assertEquals(11, map.get(1), "the entry that holds another value now is not removed");
        final MutableDoubleIterator second = iteratorOf.apply(map);
        second.next();
        map.removeKey(1);
        second.remove();
        assertEquals(0, map.size());
    }

    @Test
    void theValueIteratorOfTheMapRemovesTheEntryItLastReturned() {
        assertRemovesTheEntryItLastReturned(EclipseLongDoubleLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionRemovesTheEntryItLastReturned() {
        assertRemovesTheEntryItLastReturned(EclipseLongDoubleLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorOfTheMapRefusesARemoveBeforeNextAndASecondRemove() {
        assertRefusesARemoveWithoutANext(EclipseLongDoubleLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionRefusesARemoveBeforeNextAndASecondRemove() {
        assertRefusesARemoveWithoutANext(EclipseLongDoubleLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorOfTheMapLeavesAnEntryThatAnotherWriterChangedOrRemoved() {
        assertLeavesAnEntryThatChangedMeanwhile(EclipseLongDoubleLiveViewsTest::mapIterator);
    }

    @Test
    void theValueIteratorOfTheValuesCollectionLeavesAnEntryThatAnotherWriterChangedOrRemoved() {
        assertLeavesAnEntryThatChangedMeanwhile(EclipseLongDoubleLiveViewsTest::valuesIterator);
    }

    @Test
    void theValueIteratorsOfTheUnmodifiableViewStillRefuseToRemove() {
        final MutableLongDoubleMap view = threeEntries().asUnmodifiable();
        final MutableDoubleIterator iterator = view.doubleIterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        final MutableDoubleIterator ofValues = view.values().doubleIterator();
        ofValues.next();
        assertThrows(UnsupportedOperationException.class, ofValues::remove);
    }
}
