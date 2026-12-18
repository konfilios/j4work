package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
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
class EclipseObjectObjectConcurrentHashMapOncePerValueTest {

    private static final int[] VALUES = {1, 2, 2, 3, 3, 3};

    private static EclipseObjectObjectConcurrentHashMap<Integer, Integer> mapWithDuplicateValues() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        for (int key = 0; key < VALUES.length; key++) {
            map.put(key, VALUES[key]);
        }
        return map;
    }

    private static List<Integer> walkOrder(EclipseObjectObjectConcurrentHashMap<Integer, Integer> map) {
        final List<Integer> order = new ArrayList<>();
        order.addAll(map.values());
        return order;
    }

    @Test
    void partitionAsksThePredicateOncePerValueAndKeepsEveryOccurrence() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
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
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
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
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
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
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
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
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
        assertEquals(Bags.mutable.with(1, 2, 2, 3, 3, 3), map.selectInstancesOf(Integer.class));
        assertEquals(Bags.mutable.empty(), map.selectInstancesOf(String.class));
    }

    @Test
    void minByAndMaxByAskTheFunctionOncePerValue() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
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
    void minAndMaxByAComparatorCompareEachLaterValueWithTheBestSoFar() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = mapWithDuplicateValues();
        final List<Integer> walk = walkOrder(map);
        final List<Integer> minSeen = new ArrayList<>();
        map.min((each, best) -> {
            if (minSeen.isEmpty()) {
                minSeen.add(best);
            }
            minSeen.add(each);
            return 0;
        });
        assertEquals(walk, minSeen);
        final List<Integer> maxSeen = new ArrayList<>();
        map.max((each, best) -> {
            if (maxSeen.isEmpty()) {
                maxSeen.add(best);
            }
            maxSeen.add(each);
            return 0;
        });
        assertEquals(walk, maxSeen);
    }
}
