// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.UnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * What the tests of the int to object sorted map adapter share: the values they draw from, null among them, the
 * views they run on, and the text form by which they compare entries. The keys are those of
 * {@link IntSortedSetData}.
 */
class Int2ObjectSortedMapData {

    private static final String[] VALUES = {"a", "b", "c", "d", "e", ""};
    private static final int NULL_ONE_IN = 5;

    private Int2ObjectSortedMapData() {
    }

    /**
     * A value of a small set, so that matches are met often, and null once in a few draws.
     */
    @Nullable
    static String value(Random random) {
        return random.nextInt(NULL_ONE_IN) == 0 ? null : VALUES[random.nextInt(VALUES.length)];
    }

    /**
     * The value that the tests with a value per key give the key.
     */
    static String derivedFrom(int key) {
        return "value " + key;
    }

    static FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> derivedMap(int... keys) {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        for (final int key : keys) {
            map.put(key, derivedFrom(key));
        }
        return map;
    }

    /**
     * A tree map with about half of the keys, each with a value drawn from all of them.
     */
    static Int2ObjectRBTreeMap<@Nullable String> someEntries(Random random) {
        final Int2ObjectRBTreeMap<@Nullable String> entries = new Int2ObjectRBTreeMap<>();
        for (final int key : IntSortedSetData.someValues(random)) {
            entries.put(key, value(random));
        }
        return entries;
    }

    /**
     * The views that the same operations run on, the whole map among them, each made the same way on both maps.
     */
    static Map<String, UnaryOperator<Int2ObjectSortedMap<@Nullable String>>> scopes() {
        final Map<String, UnaryOperator<Int2ObjectSortedMap<@Nullable String>>> scopes = new LinkedHashMap<>();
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
    static UnaryOperator<Int2ObjectSortedMap<@Nullable String>> scope(String name) {
        final UnaryOperator<Int2ObjectSortedMap<@Nullable String>> scope = scopes().get(name);
        if (scope == null) {
            throw new IllegalArgumentException("name must be that of a view, but was " + name);
        }
        return scope;
    }

    /**
     * An element of a traversal as text, null as {@code null}: an entry by its key and value, so that an entry object
     * that is used again is compared by what it held.
     */
    static String text(@Nullable Object element) {
        if (element instanceof Map.Entry<?, ?> entry) {
            return text(entry.getKey()) + "=" + text(entry.getValue());
        }
        return String.valueOf(element);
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
    static ObjectBidirectionalIterator<Int2ObjectMap.Entry<@Nullable String>> fastOrPlain(
            Int2ObjectSortedMap<@Nullable String> map) {
        if (map.int2ObjectEntrySet()
                instanceof Int2ObjectSortedMap.FastSortedEntrySet<@Nullable String> fast) {
            return fast.fastIterator();
        }
        return map.int2ObjectEntrySet().iterator();
    }

    static ObjectBidirectionalIterator<Int2ObjectMap.Entry<@Nullable String>> fastOrPlain(
            Int2ObjectSortedMap<@Nullable String> map, Int2ObjectMap.Entry<@Nullable String> from) {
        if (map.int2ObjectEntrySet()
                instanceof Int2ObjectSortedMap.FastSortedEntrySet<@Nullable String> fast) {
            return fast.fastIterator(from);
        }
        return map.int2ObjectEntrySet().iterator(from);
    }

    static List<String> contents(Int2ObjectSortedMap<@Nullable String> map) {
        return drain(map.int2ObjectEntrySet().iterator());
    }
}
