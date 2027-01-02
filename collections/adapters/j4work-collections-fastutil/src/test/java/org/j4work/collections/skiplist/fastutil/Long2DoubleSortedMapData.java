// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.UnaryOperator;

/**
 * What the tests of the long to double sorted map adapter share: the values they draw from, the views they run on,
 * and the text form by which they compare entries. The keys are those of {@link LongSortedSetData}.
 */
class Long2DoubleSortedMapData {

    /**
     * A not-a-number of an unusual bit pattern, which every map must keep, and the zeros of both signs, which differ.
     */
    private static final double[] VALUES = {0.0, -0.0, 1.0, 2.0, 3.0, -1.0,
        Double.longBitsToDouble(0x7ff8000000000001L), Double.POSITIVE_INFINITY, 1000.0};
    private static final int PLAIN_RANGE = 5;
    private static final int KEY_MODULUS = 1000;

    private Long2DoubleSortedMapData() {
    }

    static double value(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }

    /**
     * A small exact value, for arithmetic whose result does not depend on the order of the operands.
     */
    static double plainValue(Random random) {
        return random.nextInt(PLAIN_RANGE);
    }

    /**
     * The value that the tests with a value per key give the key.
     */
    static double derivedFrom(long key) {
        return (double) (key % KEY_MODULUS + 1);
    }

    static FastutilLong2DoubleConcurrentSkipListMap derivedMap(long... keys) {
        final FastutilLong2DoubleConcurrentSkipListMap map = new FastutilLong2DoubleConcurrentSkipListMap();
        for (final long key : keys) {
            map.put(key, derivedFrom(key));
        }
        return map;
    }

    /**
     * A tree map with about half of the keys, each with a value drawn from all of them.
     */
    static Long2DoubleRBTreeMap someEntries(Random random) {
        final Long2DoubleRBTreeMap entries = new Long2DoubleRBTreeMap();
        for (final long key : LongSortedSetData.someValues(random)) {
            entries.put(key, value(random));
        }
        return entries;
    }

    /**
     * The views that the same operations run on, the whole map among them, each made the same way on both maps.
     */
    static Map<String, UnaryOperator<Long2DoubleSortedMap>> scopes() {
        final Map<String, UnaryOperator<Long2DoubleSortedMap>> scopes = new LinkedHashMap<>();
        scopes.put("whole map", map -> map);
        scopes.put("sub map", map -> map.subMap((long) -10, (long) 20));
        scopes.put("head map", map -> map.headMap((long) 10));
        scopes.put("tail map", map -> map.tailMap((long) 0));
        scopes.put("view of a view", map -> map.subMap((long) -10, (long) 20).tailMap((long) 0)
                .headMap((long) 15));
        scopes.put("view of a tail view", map -> map.tailMap(Long.MIN_VALUE).headMap(Long.MAX_VALUE));
        scopes.put("tail from the largest", map -> map.tailMap(Long.MAX_VALUE));
        scopes.put("head below the smallest", map -> map.headMap(Long.MIN_VALUE));
        scopes.put("empty sub map", map -> map.subMap((long) 10, (long) 10));
        return scopes;
    }

    /**
     * The view of the given name.
     */
    static UnaryOperator<Long2DoubleSortedMap> scope(String name) {
        final UnaryOperator<Long2DoubleSortedMap> scope = scopes().get(name);
        if (scope == null) {
            throw new IllegalArgumentException("name must be that of a view, but was " + name);
        }
        return scope;
    }

    /**
     * An element of a traversal as text: an entry by its key and value, a double by its bits, so that a not-a-number
     * and the sign of a zero count, and so that an entry object that is used again is compared by what it held.
     */
    static String text(Object element) {
        if (element instanceof Map.Entry<?, ?> entry) {
            return text(entry.getKey()) + "=" + text(entry.getValue());
        }
        if (element instanceof Double number) {
            return Long.toHexString(Double.doubleToRawLongBits(number));
        }
        return element.toString();
    }

    static List<String> drain(Iterator<?> iterator) {
        final List<String> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            seen.add(text(iterator.next()));
        }
        return seen;
    }

    /**
     * What the iterator returns forwards to the end and then backwards to the start.
     */
    static List<String> drainBothWays(BidirectionalIterator<?> iterator) {
        final List<String> seen = drain(iterator);
        while (iterator.hasPrevious()) {
            seen.add(text(iterator.previous()));
        }
        return seen;
    }

    /**
     * The fast iterator over the entries where the entry set has one, as every one of the adapter has; else the plain
     * one, as fastutil's tree map has it.
     */
    static ObjectBidirectionalIterator<Long2DoubleMap.Entry> fastOrPlain(Long2DoubleSortedMap map) {
        if (map.long2DoubleEntrySet() instanceof Long2DoubleSortedMap.FastSortedEntrySet fast) {
            return fast.fastIterator();
        }
        return map.long2DoubleEntrySet().iterator();
    }

    static ObjectBidirectionalIterator<Long2DoubleMap.Entry> fastOrPlain(
            Long2DoubleSortedMap map, Long2DoubleMap.Entry from) {
        if (map.long2DoubleEntrySet() instanceof Long2DoubleSortedMap.FastSortedEntrySet fast) {
            return fast.fastIterator(from);
        }
        return map.long2DoubleEntrySet().iterator(from);
    }

    static List<String> contents(Long2DoubleSortedMap map) {
        return drain(map.long2DoubleEntrySet().iterator());
    }
}
