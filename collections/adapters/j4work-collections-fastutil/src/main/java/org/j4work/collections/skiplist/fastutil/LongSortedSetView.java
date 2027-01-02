// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLongSortedSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongIterators;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * A live view of the elements of a {@link FastutilLongConcurrentSkipListSet} from {@code firstElement}, inclusive,
 * to {@code endElement}, exclusive, or without an upper bound; what {@code subSet}, {@code headSet} and
 * {@code tailSet} return. A set without a lower bound has the smallest {@code long} as its first element. The view
 * holds no elements: it reads and writes the set, and its traversals are weakly consistent. {@code size()} walks the
 * elements. A view of a view behaves as in fastutil's {@code LongRBTreeSet}: bounds that reach past the view are cut
 * to it, and a range that lies wholly beyond it, or is inverted after the cut, is rejected.
 *
 * <p>The view is {@code Serializable}, as fastutil's is: what is written is the whole set and the bounds. A view of a
 * set that has no serial form cannot be written.
 */
class LongSortedSetView extends AbstractLongSortedSet implements RemovableEnds<Long>, Serializable {

    private static final long serialVersionUID = 1L;

    private final FastutilLongConcurrentSkipListSet set;

    private final long firstElement;

    /**
     * The exclusive upper bound; it has no meaning when the view is not bounded.
     */
    private final long endElement;

    private final boolean bounded;

    LongSortedSetView(
            FastutilLongConcurrentSkipListSet set, long firstElement, long endElement, boolean bounded) {
        super();
        this.set = set;
        this.firstElement = firstElement;
        this.endElement = endElement;
        this.bounded = bounded;
    }

    // ---- the range ----

    private boolean isRangeEmpty() {
        return bounded && firstElement >= endElement;
    }

    /**
     * Returns the inclusive upper bound. It has a meaning only when the range is not empty, which also keeps the
     * subtraction from passing the smallest value.
     */
    private long lastBound() {
        return bounded ? endElement - 1 : Long.MAX_VALUE;
    }

    private boolean isInRange(long element) {
        return element >= firstElement && (!bounded || element < endElement);
    }

    private String rangeText() {
        return "[" + firstElement + ", " + (bounded ? String.valueOf(endElement) + ")" : "+)");
    }

    // ---- single elements ----

    @Override
    public boolean add(long element) {
        if (!isInRange(element)) {
            throw new IllegalArgumentException("element (" + element + ") is outside the range " + rangeText());
        }
        return set.add(element);
    }

    @Override
    public boolean contains(long element) {
        return isInRange(element) && set.contains(element);
    }

    @Override
    public boolean remove(long element) {
        return isInRange(element) && set.remove(element);
    }

    // ---- size and ends ----

    /**
     * Returns the number of elements in the range, by walking them.
     */
    @Override
    public int size() {
        if (isRangeEmpty()) {
            return 0;
        }
        return FastutilLongConcurrentSkipListSet.countAsInteger(set.countBetween(firstElement, lastBound()));
    }

    @Override
    public boolean isEmpty() {
        return !lowest().isPresent();
    }

    private OptionalLong lowest() {
        if (isRangeEmpty()) {
            return OptionalLong.empty();
        }
        final OptionalLong found = set.ceilingElement(firstElement);
        if (found.isPresent() && found.getAsLong() > lastBound()) {
            return OptionalLong.empty();
        }
        return found;
    }

    private OptionalLong highest() {
        if (isRangeEmpty()) {
            return OptionalLong.empty();
        }
        final OptionalLong found = set.floorElement(lastBound());
        if (found.isPresent() && found.getAsLong() < firstElement) {
            return OptionalLong.empty();
        }
        return found;
    }

    @Override
    public long firstLong() {
        return lowest().orElseThrow(() -> new NoSuchElementException("the set is empty"));
    }

    @Override
    public long lastLong() {
        return highest().orElseThrow(() -> new NoSuchElementException("the set is empty"));
    }

    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    // ---- the removal of an end: one atomic poll of the base ----

    /**
     * Removes and returns the lowest element of the range in one atomic operation.
     *
     * @throws NoSuchElementException if the range holds no element
     */
    @Override
    public Long removeFirst() {
        final OptionalLong removed =
                isRangeEmpty() ? OptionalLong.empty() : set.pollFirstBetween(firstElement, lastBound());
        return FastutilLongConcurrentSkipListSet.removedElement(removed);
    }

    /**
     * Removes and returns the highest element of the range in one atomic operation.
     *
     * @throws NoSuchElementException if the range holds no element
     */
    @Override
    public Long removeLast() {
        final OptionalLong removed =
                isRangeEmpty() ? OptionalLong.empty() : set.pollLastBetween(firstElement, lastBound());
        return FastutilLongConcurrentSkipListSet.removedElement(removed);
    }

    // ---- views of this view ----

    @Override
    public LongSortedSet subSet(long fromElement, long toElement) {
        final long newFirst = Math.max(fromElement, firstElement);
        final long newEnd = cutEnd(toElement);
        requireInside(newFirst, newEnd);
        return new LongSortedSetView(set, newFirst, newEnd, true);
    }

    @Override
    public LongSortedSet headSet(long toElement) {
        final long newEnd = cutEnd(toElement);
        requireInside(firstElement, newEnd);
        return new LongSortedSetView(set, firstElement, newEnd, true);
    }

    @Override
    public LongSortedSet tailSet(long fromElement) {
        final long newFirst = Math.max(fromElement, firstElement);
        if (bounded) {
            requireInside(newFirst, endElement);
        }
        return new LongSortedSetView(set, newFirst, endElement, bounded);
    }

    private long cutEnd(long toElement) {
        return bounded ? Math.min(toElement, endElement) : toElement;
    }

    private void requireInside(long newFirst, long newEnd) {
        if (newFirst > newEnd) {
            throw new IllegalArgumentException("the start (" + newFirst + ") is greater than the end (" + newEnd
                    + ") within the range " + rangeText());
        }
    }

    // ---- traversals: weakly consistent ----

    @Override
    public LongBidirectionalIterator iterator() {
        return iteratorFrom(firstElement, false);
    }

    @Override
    public LongBidirectionalIterator iterator(long fromElement) {
        return iteratorFrom(fromElement, true);
    }

    private LongBidirectionalIterator iteratorFrom(long gapElement, boolean afterGapElement) {
        if (isRangeEmpty()) {
            return LongIterators.EMPTY_ITERATOR;
        }
        return set.iteratorBetween(firstElement, lastBound(), gapElement, afterGapElement);
    }

    @Override
    public LongSpliterator spliterator() {
        return FastutilLongConcurrentSkipListSet.spliteratorOver(iterator());
    }

    // The methods below replace those that fastutil builds from size() followed by that many steps of an iterator,
    // which fail when the set shrinks meanwhile.

    @Override
    public long[] toLongArray() {
        return new LongArrayList(iterator()).toLongArray();
    }

    @Override
    public long[] toArray(long[] target) {
        return FastutilLongConcurrentSkipListSet.copiedInto(toLongArray(), target);
    }

    @Override
    public Object[] toArray() {
        return new ArrayList<>(new LongArrayList(iterator())).toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new LongArrayList(iterator())).toArray(target);
    }

    // ---- equals, hashCode, toString ----

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Set<?> that) || that.size() != size()) {
            return false;
        }
        if (that instanceof LongCollection typed) {
            return containsAll(typed);
        }
        return containsAll(that);
    }

    @Override
    public int hashCode() {
        if (isRangeEmpty()) {
            return 0;
        }
        return set.hashCodeBetween(firstElement, lastBound());
    }

    @Override
    public String toString() {
        return FastutilLongConcurrentSkipListSet.textOf(iterator());
    }
}
