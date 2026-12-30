// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.Collection;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.j4work.collections.primitive.set.LongSet;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.jspecify.annotations.Nullable;

/**
 * A view of the elements of a skip list set from a first element to a last element, both inclusive. It holds the list
 * and the two bounds and copies nothing: every operation works on the elements of the list that lie within the bounds
 * at the moment it is called, and a change made through the view or through the list is seen by both. A view whose
 * first bound is greater than its last is empty and stays empty.
 *
 * <p><b>Concurrency.</b> A view guarantees what its set guarantees. {@code add}, {@code contains} and {@code remove}
 * are atomic per element. {@code pollFirst} and {@code pollLast} remove what they return, and that element was the
 * least or the greatest of the view at some moment during the call. The bulk operations, the range operations,
 * {@code size()} and the traversals are not atomic as a whole: they are weakly consistent and run their callbacks
 * without any lock.
 *
 * <p>A view is not serializable.
 */
class LongSkipListSetView implements ConcurrentSortedLongSet {

    private final AbstractLongConcurrentSkipListSet list;

    private final long firstElement;

    private final long lastElement;

    /**
     * Creates the view of the elements of the list between the bounds; a first bound greater than the last gives an
     * empty view.
     */
    LongSkipListSetView(AbstractLongConcurrentSkipListSet list, long firstElement, long lastElement) {
        this.list = list;
        this.firstElement = firstElement;
        this.lastElement = lastElement;
    }

    // ---- membership ----

    /**
     * {@inheritDoc} An element outside the bounds of this view is not in it.
     */
    @Override
    public boolean contains(long element) {
        return covers(element) && list.containsElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        for (final long element : elements) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            if (!contains(iterator.nextLong())) {
                return false;
            }
        }
        return true;
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the element is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public boolean add(long element) {
        requireCovered(element);
        return list.addElement(element);
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final long element : elements) {
            changed |= add(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= add(iterator.nextLong());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(Collection<? extends Long> elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final Long element : elements) {
            changed |= add(LongConcurrentSkipListSet.elementOf(element));
        }
        return changed;
    }

    // ---- removal ----

    /**
     * {@inheritDoc} An element outside the bounds of this view is not in it, and nothing is removed.
     */
    @Override
    public boolean remove(long element) {
        return covers(element) && list.removeElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final long element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= remove(iterator.nextLong());
        }
        return changed;
    }

    /**
     * {@inheritDoc} Only elements of this view are removed, one at a time.
     */
    @Override
    public boolean retainAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        return retainAll(new LongConcurrentSkipListSet(elements));
    }

    /**
     * {@inheritDoc} Only elements of this view are removed, one at a time, so the operation is weakly consistent.
     */
    @Override
    public boolean retainAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        return removeIf(element -> !elements.contains(element));
    }

    /**
     * {@inheritDoc} The predicate runs once per element of this view seen, without any lock.
     */
    @Override
    public boolean removeIf(LongPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = iterator();
        while (iterator.hasNext()) {
            final long element = iterator.nextLong();
            if (filter.test(element)) {
                changed |= list.removeElement(element);
            }
        }
        return changed;
    }

    /**
     * {@inheritDoc} Only the elements of this view are removed, one at a time, so an element another thread adds
     * meanwhile may remain.
     */
    @Override
    public void clear() {
        if (isEmptyRange()) {
            return;
        }
        list.removeElementRange(firstElement, lastElement);
    }

    // ---- size ----

    /**
     * {@inheritDoc} The elements are counted by walking this view, so the cost is linear in their number;
     * {@code isEmpty()} is the cheap question. The result is capped at {@code Integer.MAX_VALUE}.
     */
    @Override
    public int size() {
        if (isEmptyRange()) {
            return 0;
        }
        return Math.toIntExact(Math.min(list.countElements(firstElement, lastElement), Integer.MAX_VALUE));
    }

    /**
     * {@inheritDoc} One search, logarithmic in the number of elements.
     */
    @Override
    public boolean isEmpty() {
        return firstNode() == null;
    }

    // ---- the ends ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findFirst() {
        return AbstractLongConcurrentSkipListSet.optionalOf(firstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLast() {
        return AbstractLongConcurrentSkipListSet.optionalOf(lastNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long firstOrDefault(long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(firstNode(), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long lastOrDefault(long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(lastNode(), absentValue);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalLong findFloor(long element) {
        return AbstractLongConcurrentSkipListSet.optionalOf(floorWithin(element, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalLong findCeiling(long element) {
        return AbstractLongConcurrentSkipListSet.optionalOf(ceilingWithin(element, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalLong findLower(long element) {
        return AbstractLongConcurrentSkipListSet.optionalOf(floorWithin(element, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalLong findHigher(long element) {
        return AbstractLongConcurrentSkipListSet.optionalOf(ceilingWithin(element, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public long floorOrDefault(long element, long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(floorWithin(element, true), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public long ceilingOrDefault(long element, long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(ceilingWithin(element, true), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public long lowerOrDefault(long element, long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(floorWithin(element, false), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public long higherOrDefault(long element, long absentValue) {
        return LongConcurrentSkipListSet.elementOrDefault(ceilingWithin(element, false), absentValue);
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The element removed and returned is the least of this view.
     */
    @Override
    public OptionalLong pollFirst() {
        if (isEmptyRange()) {
            return OptionalLong.empty();
        }
        return list.pollFirstElement(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The element removed and returned is the greatest of this view.
     */
    @Override
    public OptionalLong pollLast() {
        if (isEmptyRange()) {
            return OptionalLong.empty();
        }
        return list.pollLastElement(firstElement, lastElement);
    }

    // ---- traversal ----

    /**
     * {@inheritDoc} The action runs once per element of this view seen, in ascending order, without any lock.
     */
    @Override
    public void forEach(LongConsumer action) {
        Objects.requireNonNull(action, "action");
        LongConcurrentSkipListSet.forEachRemaining(iterator(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element of this view seen, in ascending order, without any lock.
     */
    @Override
    public boolean forEachWhile(LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return LongConcurrentSkipListSet.testWhile(iterator(), predicate);
    }

    /**
     * {@inheritDoc} The iterator is ascending over the elements within the bounds of this view, weakly consistent, and
     * supports {@code remove}.
     */
    @Override
    public PrimitiveIterator.OfLong iterator() {
        if (isEmptyRange()) {
            return emptyIterator();
        }
        return list.newElementIterator(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The stream is ascending over the elements within the bounds of this view and weakly consistent.
     */
    @Override
    public EnhancedLongStream stream() {
        return LongConcurrentSkipListSet.streamOf(spliterator());
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public long[] toArray() {
        return LongConcurrentSkipListSet.collect(iterator(), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] toArray(long[] into) {
        Objects.requireNonNull(into, "into");
        return LongConcurrentSkipListSet.collect(iterator(), into, false);
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEach(long firstElement, long lastElement, LongConsumer action) {
        Objects.requireNonNull(action, "action");
        intersection(firstElement, lastElement).forEach(action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhile(long firstElement, long lastElement, LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return intersection(firstElement, lastElement).forEachWhile(predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public long[] toArray(long firstElement, long lastElement) {
        return intersection(firstElement, lastElement).toArray();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedLongStream stream(long firstElement, long lastElement) {
        return intersection(firstElement, lastElement).stream();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean removeRange(long firstElement, long lastElement) {
        return intersection(firstElement, lastElement).removeElements();
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEachDescending(long firstElement, long lastElement, LongConsumer action) {
        Objects.requireNonNull(action, "action");
        final PrimitiveIterator.OfLong iterator = intersection(firstElement, lastElement).descendingIterator();
        LongConcurrentSkipListSet.forEachRemaining(iterator, action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhileDescending(long firstElement, long lastElement, LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final PrimitiveIterator.OfLong iterator = intersection(firstElement, lastElement).descendingIterator();
        return LongConcurrentSkipListSet.testWhile(iterator, predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public long[] toArrayDescending(long firstElement, long lastElement) {
        final PrimitiveIterator.OfLong iterator = intersection(firstElement, lastElement).descendingIterator();
        return LongConcurrentSkipListSet.collect(iterator, new long[0], true);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedLongStream streamDescending(long firstElement, long lastElement) {
        final PrimitiveIterator.OfLong iterator = intersection(firstElement, lastElement).descendingIterator();
        return LongConcurrentSkipListSet.streamOf(new LongSkipListSpliterator(iterator));
    }

    // ---- views ----

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongSet range(long firstElement, long lastElement) {
        return intersection(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongSet rangeFrom(long firstElement) {
        return cut(firstElement, Long.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongSet rangeUpTo(long lastElement) {
        return cut(Long.MIN_VALUE, lastElement);
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc} The elements are those of this view.
     */
    @Override
    public int hashCode() {
        if (isEmptyRange()) {
            return 0;
        }
        return list.elementsHashCode(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The elements of this view are in ascending order.
     */
    @Override
    public String toString() {
        if (isEmptyRange()) {
            return "[]";
        }
        return list.elementsToString(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The elements are those of this view. Each set is asked for the elements of the other, one at a
     * time, so the result is misleading if either set is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof LongSet that)) {
            return false;
        }
        // The list refuses inverted bounds, and an empty view equals exactly an empty set
        if (isEmptyRange()) {
            return that.isEmpty();
        }
        return list.hasSameElementsAs(firstElement, lastElement, that);
    }

    // ---- the bounds ----

    /**
     * Returns whether the first bound is greater than the last, so that no element can be in this view.
     *
     * <p>A view cut to nothing has such bounds, and the bounded operations of the list throw
     * {@code IllegalArgumentException} for them. So every operation of this view that would call one of them asks
     * this method first.
     */
    private boolean isEmptyRange() {
        return firstElement > lastElement;
    }

    /**
     * Returns whether the element lies within the bounds; no element does when the view is empty by its bounds.
     */
    private boolean covers(long element) {
        return element >= firstElement && element <= lastElement;
    }

    /**
     * Refuses the insertion of an element that this view cannot hold.
     */
    private void requireCovered(long element) {
        if (isEmptyRange()) {
            throw new IllegalArgumentException("element (" + element + ") is outside this view, which is empty");
        }
        if (!covers(element)) {
            throw new IllegalArgumentException("element (" + element + ") is outside the range [" + firstElement + ", "
                    + lastElement + "] of this view");
        }
    }

    /**
     * Returns the view of the part of this view that lies in the asked range, and refuses an inverted asked range.
     */
    private LongSkipListSetView intersection(long otherFirst, long otherLast) {
        AbstractLongConcurrentSkipListSet.requireOrderedBounds(otherFirst, otherLast);
        return cut(otherFirst, otherLast);
    }

    /**
     * Returns the view whose bounds are the greater of the two first bounds and the lesser of the two last ones. When
     * the two ranges do not meet, its first bound is greater than its last, which makes it empty; a view cut from an
     * empty one is empty too, because a cut only narrows.
     */
    private LongSkipListSetView cut(long otherFirst, long otherLast) {
        return new LongSkipListSetView(list, Math.max(firstElement, otherFirst), Math.min(lastElement, otherLast));
    }

    // ---- searches within the bounds ----

    /**
     * Returns the node of the least element of this view, or null if there is none.
     */
    @Nullable
    private LongSetNode firstNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.ceilingNode(firstElement, true));
    }

    /**
     * Returns the node of the greatest element of this view, or null if there is none.
     */
    @Nullable
    private LongSetNode lastNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.floorNode(lastElement, true));
    }

    /**
     * Returns the node of the greatest element of this view that is less than the given one, or equal to it if
     * {@code inclusive}; null if there is none. For an element above the upper bound that is the last node of the view.
     */
    @Nullable
    private LongSetNode floorWithin(long element, boolean inclusive) {
        if (isEmptyRange()) {
            return null;
        }
        if (element > lastElement) {
            return lastNode();
        }
        return withinView(list.floorNode(element, inclusive));
    }

    /**
     * Returns the node of the least element of this view that is greater than the given one, or equal to it if
     * {@code inclusive}; null if there is none. For an element below the lower bound that is the first node of the
     * view.
     */
    @Nullable
    private LongSetNode ceilingWithin(long element, boolean inclusive) {
        if (isEmptyRange()) {
            return null;
        }
        if (element < firstElement) {
            return firstNode();
        }
        return withinView(list.ceilingNode(element, inclusive));
    }

    /**
     * Returns the node if its element lies within the bounds, and null otherwise or for no node.
     */
    @Nullable
    private LongSetNode withinView(@Nullable LongSetNode node) {
        if (node == null || !covers(node.key)) {
            return null;
        }
        return node;
    }

    // ---- walks within the bounds ----

    /**
     * Returns an iterator over no element of the list, for a view that is empty by its bounds.
     */
    private PrimitiveIterator.OfLong emptyIterator() {
        return new LongSkipListIterator(list, null);
    }

    /**
     * Returns a descending iterator over the elements of this view.
     */
    private PrimitiveIterator.OfLong descendingIterator() {
        if (isEmptyRange()) {
            return emptyIterator();
        }
        return list.newDescendingElementIterator(firstElement, lastElement);
    }

    /**
     * Returns an ascending spliterator over the elements of this view.
     */
    private Spliterator.OfLong spliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptyLongSpliterator();
        }
        return list.newElementSpliterator(firstElement, lastElement);
    }

    /**
     * Removes the elements of this view one at a time; returns whether this call removed any.
     */
    private boolean removeElements() {
        if (isEmptyRange()) {
            return false;
        }
        return list.removeElementRange(firstElement, lastElement);
    }
}
