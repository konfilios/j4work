package org.j4work.collections.benchmarks.jmh.sorted;

import org.j4work.collections.skiplist.primitive.map.LongLongSkipListCursor;
import org.j4work.collections.skiplist.primitive.set.LongSkipListCursor;

/**
 * The arm {@code j4work}: the library's own skip list map and set. A range walk steps through the cursor that the
 * fastutil adapter's iterators are built on, with the bounds given to the cursor, and makes no view.
 */
public class LibrarySortedArm implements SortedArm {

    private final LongLongCursorMap map = new LongLongCursorMap();
    private final LongCursorSet set = new LongCursorSet();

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
        return map.getOrDefault(key, 0);
    }

    @Override
    public long removeThenPut(long key, long value) {
        final boolean removed = map.remove(key);
        map.put(key, value);
        return removed ? 1 : 0;
    }

    @Override
    public long walkMap(long firstKey, long lastKey) {
        final LongLongSkipListCursor cursor = map.cursor(firstKey, lastKey);
        long sum = 0;
        while (cursor.moveNext()) {
            sum += cursor.key() + cursor.value();
        }
        return sum;
    }

    @Override
    public long walkSet(long firstElement, long lastElement) {
        final LongSkipListCursor cursor = set.cursor(firstElement, lastElement);
        long sum = 0;
        while (cursor.moveNext()) {
            sum += cursor.element();
        }
        return sum;
    }
}
