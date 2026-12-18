// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.api.partition.bag.PartitionMutableBag;
import org.junit.jupiter.api.Test;

/**
 * An operation that takes a function or a predicate of the caller hands it every value once, in the order in which the
 * map is walked, so that a value that occurs under several keys is handed over once per key, as Eclipse's own maps do;
 * the result holds every occurrence.
 */
class EclipseLongObjectConcurrentHashMapOncePerValueTest {

    private static final int[] VALUES = {1, 2, 2, 3, 3, 3};

    private static EclipseLongObjectConcurrentHashMap<Integer> mapWithDuplicateValues() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = new EclipseLongObjectConcurrentHashMap<>();
        for (int key = 0; key < VALUES.length; key++) {
            map.put((long) key, VALUES[key]);
        }
        return map;
    }

    private static List<Integer> walkOrder(EclipseLongObjectConcurrentHashMap<Integer> map) {
        final List<Integer> order = new ArrayList<>();
        order.addAll(map.values());
        return order;
    }

    @Test
    void partitionAsksThePredicateOncePerValueAndKeepsEveryOccurrence() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> asked = new ArrayList<>();
        final PartitionMutableBag<Integer> partition = map.partition(each -> {
            asked.add(each);
            return each > 1;
        });
        assertEquals(walkOrder(map), asked);
        assertEquals(Bags.mutable.with(2, 2, 3, 3, 3), partition.getSelected());
        assertEquals(Bags.mutable.with(1), partition.getRejected());
    }

    @Test
    void partitionWithAsksThePredicateOncePerValueAndKeepsEveryOccurrence() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> asked = new ArrayList<>();
        final PartitionMutableBag<Integer> partition = map.partitionWith((each, limit) -> {
            asked.add(each);
            return each > limit;
        }, 1);
        assertEquals(walkOrder(map), asked);
        assertEquals(Bags.mutable.with(2, 2, 3, 3, 3), partition.getSelected());
        assertEquals(Bags.mutable.with(1), partition.getRejected());
    }

    @Test
    void groupByAsksTheFunctionOncePerValueAndKeepsEveryOccurrence() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> asked = new ArrayList<>();
        final MutableBagMultimap<Boolean, Integer> groups = map.groupBy(each -> {
            asked.add(each);
            return each > 1;
        });
        assertEquals(walkOrder(map), asked);
        assertEquals(Bags.mutable.with(2, 2, 3, 3, 3), groups.get(true));
        assertEquals(Bags.mutable.with(1), groups.get(false));
    }

    @Test
    void groupByEachAsksTheFunctionOncePerValueAndKeepsEveryOccurrence() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> asked = new ArrayList<>();
        final MutableBagMultimap<Integer, Integer> groups = map.groupByEach(each -> {
            asked.add(each);
            return Lists.immutable.with(each, each + 10);
        });
        assertEquals(walkOrder(map), asked);
        assertEquals(Bags.mutable.with(3, 3, 3), groups.get(3));
        assertEquals(Bags.mutable.with(3, 3, 3), groups.get(13));
        assertEquals(Bags.mutable.with(1), groups.get(1));
    }

    @Test
    void selectInstancesOfKeepsEveryOccurrence() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        assertEquals(Bags.mutable.with(1, 2, 2, 3, 3, 3), map.selectInstancesOf(Integer.class));
        assertEquals(Bags.mutable.empty(), map.selectInstancesOf(String.class));
    }

    @Test
    void minByAndMaxByAskTheFunctionOncePerValue() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> askedByMin = new ArrayList<>();
        assertEquals(Integer.valueOf(1), map.minBy(each -> {
            askedByMin.add(each);
            return each;
        }));
        assertEquals(walkOrder(map), askedByMin);
        final List<Integer> askedByMax = new ArrayList<>();
        assertEquals(Integer.valueOf(3), map.maxBy(each -> {
            askedByMax.add(each);
            return each;
        }));
        assertEquals(walkOrder(map), askedByMax);
    }

    @Test
    void minAndMaxByAComparatorCompareTheBestSoFarWithEachLaterValue() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final List<Integer> walk = walkOrder(map);
        final List<Integer> minBestSeen = new ArrayList<>();
        final List<Integer> minEachSeen = new ArrayList<>();
        map.min((best, each) -> {
            minBestSeen.add(best);
            minEachSeen.add(each);
            return 0;
        });
        assertEquals(Collections.nCopies(walk.size() - 1, walk.get(0)), minBestSeen);
        assertEquals(walk.subList(1, walk.size()), minEachSeen);
        final List<Integer> maxBestSeen = new ArrayList<>();
        final List<Integer> maxEachSeen = new ArrayList<>();
        map.max((best, each) -> {
            maxBestSeen.add(best);
            maxEachSeen.add(each);
            return 0;
        });
        assertEquals(minBestSeen, maxBestSeen);
        assertEquals(walk.subList(1, walk.size()), maxEachSeen);
    }

    @Test
    void minAndMaxByAComparatorKeepTheFirstOfEqualValues() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        final Integer first = walkOrder(map).get(0);
        assertEquals(first, map.min((best, each) -> 0));
        assertEquals(first, map.max((best, each) -> 0));
    }

    @Test
    void minAndMaxByAComparatorPickTheSmallestAndTheLargest() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = mapWithDuplicateValues();
        assertEquals(Integer.valueOf(1), map.min(Integer::compare));
        assertEquals(Integer.valueOf(3), map.max(Integer::compare));
        assertEquals(Integer.valueOf(3), map.min(Comparator.reverseOrder()));
        assertEquals(Integer.valueOf(1), map.max(Comparator.reverseOrder()));
    }

    @Test
    void minAndMaxOfAnEmptyMapThrowNoSuchElementException() {
        final EclipseLongObjectConcurrentHashMap<Integer> map = new EclipseLongObjectConcurrentHashMap<>();
        assertThrows(NoSuchElementException.class, () -> map.min(Integer::compare));
        assertThrows(NoSuchElementException.class, () -> map.max(Integer::compare));
        assertThrows(NoSuchElementException.class, () -> map.min());
        assertThrows(NoSuchElementException.class, () -> map.max());
    }
}
