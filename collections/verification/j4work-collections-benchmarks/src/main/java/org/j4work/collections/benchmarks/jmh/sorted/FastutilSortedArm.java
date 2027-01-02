package org.j4work.collections.benchmarks.jmh.sorted;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongSortedMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * A sorted map and a sorted set held by fastutil's interfaces: the arm {@code fastutilSortedAdapter}, and the base of
 * the arm {@code fastutilSynchronized}. A range walk makes the view ({@code subMap}, {@code subSet}, whose upper bound
 * is exclusive) and steps through its iterator.
 */
public class FastutilSortedArm implements SortedArm {

    private final Long2LongSortedMap map;
    private final LongSortedSet set;

    /**
     * Holds the two collections, which must be empty.
     *
     * @param map the map of the arm
     * @param set the set of the arm
     */
    public FastutilSortedArm(Long2LongSortedMap map, LongSortedSet set) {
        this.map = map;
        this.set = set;
    }

    @Override
    public void put(long key, long value) {
        map.put(key, value);
    }

    @Override
    public void add(long element) {
        set.add(element);
    }

    @Override
    public int mapSize() {
        return map.size();
    }

    @Override
    public int setSize() {
        return set.size();
    }

    @Override
    public long get(long key) {
        return map.get(key);
    }

    @Override
    public long removeThenPut(long key, long value) {
        final long previous = map.remove(key);
        map.put(key, value);
        return previous;
    }

    @Override
    public long walkMap(long firstKey, long lastKey) {
        final Long2LongSortedMap view = map.subMap(firstKey, lastKey + 1);
        // fastutil's helper takes the fast iterator where the entry set offers one, which the adapter's does and the
        // synchronized wrapper's does not. It costs the adapter arm one type check per walk.
        final ObjectIterator<Long2LongMap.Entry> entries = Long2LongMaps.fastIterator(view);
        long sum = 0;
        while (entries.hasNext()) {
            final Long2LongMap.Entry entry = entries.next();
            sum += entry.getLongKey() + entry.getLongValue();
        }
        return sum;
    }

    @Override
    public long walkSet(long firstElement, long lastElement) {
        final LongBidirectionalIterator elements = set.subSet(firstElement, lastElement + 1).iterator();
        long sum = 0;
        while (elements.hasNext()) {
            sum += elements.nextLong();
        }
        return sum;
    }
}
