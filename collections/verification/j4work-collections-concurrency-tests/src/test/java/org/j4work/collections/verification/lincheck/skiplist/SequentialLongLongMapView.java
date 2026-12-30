package org.j4work.collections.verification.lincheck.skiplist;

import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * The sequential specification of {@link LongLongSkipListMapViewLincheckTest}: a {@link TreeMap} of {@link Long} to
 * {@link Long} and the {@code subMap} view of it between the same two inclusive bounds, with the same operations.
 */
public class SequentialLongLongMapView {
    private final NavigableMap<Long, Long> map = new TreeMap<>();
    private final NavigableMap<Long, Long> view = map.subMap(
            (long) LongLongSkipListMapViewLincheckTest.FIRST_KEY, true,
            (long) LongLongSkipListMapViewLincheckTest.LAST_KEY, true);

    public void put(int key, int value) {
        map.put((long) key, (long) value);
    }

    public boolean remove(int key) {
        return map.remove((long) key) != null;
    }

    public long getOrDefault(int key) {
        return map.getOrDefault((long) key, LongLongSkipListMapViewLincheckTest.ABSENT);
    }

    public long viewGetOrDefault(int key) {
        return view.getOrDefault((long) key, LongLongSkipListMapViewLincheckTest.ABSENT);
    }

    public Long viewFind(int key) {
        return view.get((long) key);
    }

    public boolean viewContainsKey(int key) {
        return view.containsKey((long) key);
    }

    public void viewPut(int key, int value) {
        view.put((long) key, (long) value);
    }

    public boolean viewPutIfAbsent(int key, int value) {
        return view.putIfAbsent((long) key, (long) value) == null;
    }

    public boolean viewRemove(int key) {
        return view.remove((long) key) != null;
    }

    public boolean viewReplace(int key, int value) {
        return view.replace((long) key, (long) value) != null;
    }

    public long viewComputeIfPresent(int key) {
        final Long computed = view.computeIfPresent(
                (long) key, (argument, value) -> LongLongSkipListMapViewLincheckTest.following(value));
        return computed == null ? LongLongSkipListMapViewLincheckTest.ABSENT : computed;
    }

    public boolean viewIsEmpty() {
        return view.isEmpty();
    }

    public Long viewFindFirstKey() {
        return view.isEmpty() ? null : view.firstKey();
    }

    public Long viewFindLastKey() {
        return view.isEmpty() ? null : view.lastKey();
    }

    public Long viewFindFloorKey(int key) {
        return view.floorKey((long) key);
    }

    public Long viewFindCeilingKey(int key) {
        return view.ceilingKey((long) key);
    }
}
