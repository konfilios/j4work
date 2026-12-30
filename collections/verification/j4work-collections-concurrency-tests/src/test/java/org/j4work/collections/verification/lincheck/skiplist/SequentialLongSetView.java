package org.j4work.collections.verification.lincheck.skiplist;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * The sequential specification of {@link LongSkipListSetViewLincheckTest}: a {@link TreeSet} of {@link Long} and the
 * {@code subSet} view of it between the same two inclusive bounds, with the same operations.
 */
public class SequentialLongSetView {
    private final NavigableSet<Long> set = new TreeSet<>();
    private final NavigableSet<Long> view = set.subSet(
            (long) LongSkipListSetViewLincheckTest.FIRST_ELEMENT, true,
            (long) LongSkipListSetViewLincheckTest.LAST_ELEMENT, true);

    public boolean add(int element) {
        return set.add((long) element);
    }

    public boolean remove(int element) {
        return set.remove((long) element);
    }

    public boolean contains(int element) {
        return set.contains((long) element);
    }

    public boolean viewAdd(int element) {
        return view.add((long) element);
    }

    public boolean viewRemove(int element) {
        return view.remove((long) element);
    }

    public boolean viewContains(int element) {
        return view.contains((long) element);
    }

    public boolean viewIsEmpty() {
        return view.isEmpty();
    }

    public Long viewFindFirst() {
        return view.isEmpty() ? null : view.first();
    }

    public Long viewFindLast() {
        return view.isEmpty() ? null : view.last();
    }

    public Long viewFindFloor(int element) {
        return view.floor((long) element);
    }

    public Long viewFindCeiling(int element) {
        return view.ceiling((long) element);
    }
}
