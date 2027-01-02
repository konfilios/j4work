package org.j4work.collections.benchmarks.jmh.sorted;

import it.unimi.dsi.fastutil.longs.Long2LongSortedMap;
import it.unimi.dsi.fastutil.longs.LongSortedSet;

/**
 * The arm {@code fastutilSynchronized}: fastutil's own tree map and tree set behind fastutil's synchronized wrappers.
 * The wrappers lock every call but not an iterator, so a walk holds the lock itself, on the wrapper the view was taken
 * from and not on the view: fastutil's {@code synchronize} methods of sorted maps and sets refer to those of
 * {@code java.util.Collections}, whose documentation names that object (Java SE 21), and fastutil's views pass it on as
 * their lock (source of fastutil 8.5.19).
 */
public class SynchronizedFastutilSortedArm extends FastutilSortedArm {

    private final Long2LongSortedMap mapLock;
    private final LongSortedSet setLock;

    /**
     * Holds the two synchronized wrappers, which must be empty.
     *
     * @param map the synchronized map, which is also the lock of its views
     * @param set the synchronized set, which is also the lock of its views
     */
    public SynchronizedFastutilSortedArm(Long2LongSortedMap map, LongSortedSet set) {
        super(map, set);
        this.mapLock = map;
        this.setLock = set;
    }

    @Override
    public long walkMap(long firstKey, long lastKey) {
        // The lock is held for the whole walk, as the iterator of a synchronized wrapper takes none.
        synchronized (mapLock) {
            return super.walkMap(firstKey, lastKey);
        }
    }

    @Override
    public long walkSet(long firstElement, long lastElement) {
        // The lock is held for the whole walk, as the iterator of a synchronized wrapper takes none.
        synchronized (setLock) {
            return super.walkSet(firstElement, lastElement);
        }
    }
}
