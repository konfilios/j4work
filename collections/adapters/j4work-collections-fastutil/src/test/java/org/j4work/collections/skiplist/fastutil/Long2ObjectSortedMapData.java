// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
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
 * What the tests of the long to object sorted map adapter share: the values they draw from, null among them, the
 * views they run on, and the text form by which they compare entries. The keys are those of
 * {@link LongSortedSetData}.
 */
class Long2ObjectSortedMapData {

    private static final String[] VALUES = {"a", "b", "c", "d", "e", ""};
    private static final int NULL_ONE_IN = 5;

    private Long2ObjectSortedMapData() {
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
    static String derivedFrom(long key) {
        return "value " + key;
    }

    static FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> derivedMap(long... keys) {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        for (final long key : keys) {
            map.put(key, derivedFrom(key));
        }
        return map;
    }

    /**
     * A tree map with about half of the keys, each with a value drawn from all of them.
     */
    static Long2ObjectRBTreeMap<@Nullable String> someEntries(Random random) {
        final Long2ObjectRBTreeMap<@Nullable String> entries = new Long2ObjectRBTreeMap<>();
        for (final long key : LongSortedSetData.someValues(random)) {
            entries.put(key, value(random));
        }
        return entries;
    }

    /**
     * The views that the same operations run on, the whole map among them, each made the same way on both maps.
     */
    static Map<String, UnaryOperator<Long2ObjectSortedMap<@Nullable String>>> scopes() {
        final Map<String, UnaryOperator<Long2ObjectSortedMap<@Nullable String>>> scopes = new LinkedHashMap<>();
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
    static UnaryOperator<Long2ObjectSortedMap<@Nullable String>> scope(String name) {
        final UnaryOperator<Long2ObjectSortedMap<@Nullable String>> scope = scopes().get(name);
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
    static ObjectBidirectionalIterator<Long2ObjectMap.Entry<@Nullable String>> fastOrPlain(
            Long2ObjectSortedMap<@Nullable String> map) {
        if (map.long2ObjectEntrySet()
                instanceof Long2ObjectSortedMap.FastSortedEntrySet<@Nullable String> fast) {
            return fast.fastIterator();
        }
        return map.long2ObjectEntrySet().iterator();
    }

    static ObjectBidirectionalIterator<Long2ObjectMap.Entry<@Nullable String>> fastOrPlain(
            Long2ObjectSortedMap<@Nullable String> map, Long2ObjectMap.Entry<@Nullable String> from) {
        if (map.long2ObjectEntrySet()
                instanceof Long2ObjectSortedMap.FastSortedEntrySet<@Nullable String> fast) {
            return fast.fastIterator(from);
        }
        return map.long2ObjectEntrySet().iterator(from);
    }

    static List<String> contents(Long2ObjectSortedMap<@Nullable String> map) {
        return drain(map.long2ObjectEntrySet().iterator());
    }
}
