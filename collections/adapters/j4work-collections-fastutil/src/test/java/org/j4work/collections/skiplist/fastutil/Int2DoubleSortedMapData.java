// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.UnaryOperator;

/**
 * What the tests of the int to double sorted map adapter share: the values they draw from, the views they run on,
 * and the text form by which they compare entries. The keys are those of {@link IntSortedSetData}.
 */
class Int2DoubleSortedMapData {

    /**
     * A not-a-number of an unusual bit pattern, which every map must keep, and the zeros of both signs, which differ.
     */
    private static final double[] VALUES = {0.0, -0.0, 1.0, 2.0, 3.0, -1.0,
        Double.longBitsToDouble(0x7ff8000000000001L), Double.POSITIVE_INFINITY, 1000.0};
    private static final int PLAIN_RANGE = 5;
    private static final int KEY_MODULUS = 1000;

    private Int2DoubleSortedMapData() {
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
    static double derivedFrom(int key) {
        return (double) (key % KEY_MODULUS + 1);
    }

    static FastutilInt2DoubleConcurrentSkipListMap derivedMap(int... keys) {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        for (final int key : keys) {
            map.put(key, derivedFrom(key));
        }
        return map;
    }

    /**
     * A tree map with about half of the keys, each with a value drawn from all of them.
     */
    static Int2DoubleRBTreeMap someEntries(Random random) {
        final Int2DoubleRBTreeMap entries = new Int2DoubleRBTreeMap();
        for (final int key : IntSortedSetData.someValues(random)) {
            entries.put(key, value(random));
        }
        return entries;
    }

    /**
     * The views that the same operations run on, the whole map among them, each made the same way on both maps.
     */
    static Map<String, UnaryOperator<Int2DoubleSortedMap>> scopes() {
        final Map<String, UnaryOperator<Int2DoubleSortedMap>> scopes = new LinkedHashMap<>();
        scopes.put("whole map", map -> map);
        scopes.put("sub map", map -> map.subMap((int) -10, (int) 20));
        scopes.put("head map", map -> map.headMap((int) 10));
        scopes.put("tail map", map -> map.tailMap((int) 0));
        scopes.put("view of a view", map -> map.subMap((int) -10, (int) 20).tailMap((int) 0)
                .headMap((int) 15));
        scopes.put("view of a tail view", map -> map.tailMap(Integer.MIN_VALUE).headMap(Integer.MAX_VALUE));
        scopes.put("tail from the largest", map -> map.tailMap(Integer.MAX_VALUE));
        scopes.put("head below the smallest", map -> map.headMap(Integer.MIN_VALUE));
        scopes.put("empty sub map", map -> map.subMap((int) 10, (int) 10));
        return scopes;
    }

    /**
     * The view of the given name.
     */
    static UnaryOperator<Int2DoubleSortedMap> scope(String name) {
        final UnaryOperator<Int2DoubleSortedMap> scope = scopes().get(name);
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
    static ObjectBidirectionalIterator<Int2DoubleMap.Entry> fastOrPlain(Int2DoubleSortedMap map) {
        if (map.int2DoubleEntrySet() instanceof Int2DoubleSortedMap.FastSortedEntrySet fast) {
            return fast.fastIterator();
        }
        return map.int2DoubleEntrySet().iterator();
    }

    static ObjectBidirectionalIterator<Int2DoubleMap.Entry> fastOrPlain(
            Int2DoubleSortedMap map, Int2DoubleMap.Entry from) {
        if (map.int2DoubleEntrySet() instanceof Int2DoubleSortedMap.FastSortedEntrySet fast) {
            return fast.fastIterator(from);
        }
        return map.int2DoubleEntrySet().iterator(from);
    }

    static List<String> contents(Int2DoubleSortedMap map) {
        return drain(map.int2DoubleEntrySet().iterator());
    }
}
