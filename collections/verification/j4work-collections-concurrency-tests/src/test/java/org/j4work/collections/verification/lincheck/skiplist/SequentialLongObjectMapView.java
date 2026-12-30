package org.j4work.collections.verification.lincheck.skiplist;

import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * The sequential specification of {@link LongObjectSkipListMapViewLincheckTest}: a {@link TreeMap} of {@link Long} to
 * {@link String} and the {@code subMap} view of it between the same two inclusive bounds, with the same operations.
 */
public class SequentialLongObjectMapView {
    private final NavigableMap<Long, String> map = new TreeMap<>();
    private final NavigableMap<Long, String> view = map.subMap(
            (long) LongObjectSkipListMapViewLincheckTest.FIRST_KEY, true,
            (long) LongObjectSkipListMapViewLincheckTest.LAST_KEY, true);

    public String put(int key, int value) {
        return map.put((long) key, String.valueOf(value));
    }

    public String remove(int key) {
        return map.remove((long) key);
    }

    public String getOrDefault(int key) {
        return map.getOrDefault((long) key, LongObjectSkipListMapViewLincheckTest.ABSENT);
    }

    public String viewGetOrDefault(int key) {
        return view.getOrDefault((long) key, LongObjectSkipListMapViewLincheckTest.ABSENT);
    }

    public String viewGet(int key) {
        return view.get((long) key);
    }

    public boolean viewContainsKey(int key) {
        return view.containsKey((long) key);
    }

    public String viewPut(int key, int value) {
        return view.put((long) key, String.valueOf(value));
    }

    public String viewPutIfAbsent(int key, int value) {
        return view.putIfAbsent((long) key, String.valueOf(value));
    }

    public String viewRemove(int key) {
        return view.remove((long) key);
    }

    public String viewReplace(int key, int value) {
        return view.replace((long) key, String.valueOf(value));
    }

    public String viewComputeIfPresent(int key) {
        return view.computeIfPresent(
                (long) key, (argument, value) -> LongObjectSkipListMapViewLincheckTest.following(value));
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
