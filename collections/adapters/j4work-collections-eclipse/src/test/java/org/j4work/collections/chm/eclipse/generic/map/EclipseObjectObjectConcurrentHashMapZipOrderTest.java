package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.tuple.Pair;
import org.junit.jupiter.api.Test;

/**
 * The two forms of {@code zip} and of {@code zipWithIndex} number and pair the values in the one order in which the
 * map is walked, as Eclipse's own maps do: the form without a target gives the same pairs as the form with one.
 */
class EclipseObjectObjectConcurrentHashMapZipOrderTest {

    private static final int ENTRIES = 40;

    private static EclipseObjectObjectConcurrentHashMap<Integer, String> mapWithDistinctValues() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> map = new EclipseObjectObjectConcurrentHashMap<>();
        for (int key = 0; key < ENTRIES; key++) {
            map.put(key, "value-" + key);
        }
        return map;
    }

    @Test
    void zipWithIndexWithoutATargetNumbersTheValuesAsTheFormWithATargetDoes() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> map = mapWithDistinctValues();
        final MutableSet<Pair<String, Integer>> target = Sets.mutable.empty();
        assertEquals(map.zipWithIndex(target), map.zipWithIndex());
        assertEquals(ENTRIES, map.zipWithIndex().size());
    }

    @Test
    void zipWithoutATargetPairsTheValuesAsTheFormWithATargetDoes() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> map = mapWithDistinctValues();
        final List<Integer> that = Lists.mutable.empty();
        for (int index = 0; index < ENTRIES; index++) {
            that.add(index);
        }
        final MutableBag<Pair<String, Integer>> target = Bags.mutable.empty();
        assertEquals(map.zip(that, target), map.zip(that));
        assertEquals(ENTRIES, map.zip(that).size());
    }
}
