// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.Collection;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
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
class IntSkipListSetView implements ConcurrentSortedIntSet {

    private final AbstractIntConcurrentSkipListSet list;

    private final int firstElement;

    private final int lastElement;

    /**
     * Creates the view of the elements of the list between the bounds; a first bound greater than the last gives an
     * empty view.
     */
    IntSkipListSetView(AbstractIntConcurrentSkipListSet list, int firstElement, int lastElement) {
        this.list = list;
        this.firstElement = firstElement;
        this.lastElement = lastElement;
    }

    // ---- membership ----

    /**
     * {@inheritDoc} An element outside the bounds of this view is not in it.
     */
    @Override
    public boolean contains(int element) {
        return covers(element) && list.containsElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        for (final int element : elements) {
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
    public boolean containsAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            if (!contains(iterator.nextInt())) {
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
    public boolean add(int element) {
        requireCovered(element);
        return list.addElement(element);
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final int element : elements) {
            changed |= add(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= add(iterator.nextInt());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations. An element outside the bounds of this view ends the call
     * with an {@code IllegalArgumentException}; the elements before it have been added.
     */
    @Override
    public boolean addAll(Collection<? extends Integer> elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final Integer element : elements) {
            changed |= add(IntConcurrentSkipListSet.elementOf(element));
        }
        return changed;
    }

    // ---- removal ----

    /**
     * {@inheritDoc} An element outside the bounds of this view is not in it, and nothing is removed.
     */
    @Override
    public boolean remove(int element) {
        return covers(element) && list.removeElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final int element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= remove(iterator.nextInt());
        }
        return changed;
    }

    /**
     * {@inheritDoc} Only elements of this view are removed, one at a time.
     */
    @Override
    public boolean retainAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        return retainAll(new IntConcurrentSkipListSet(elements));
    }

    /**
     * {@inheritDoc} Only elements of this view are removed, one at a time, so the operation is weakly consistent.
     */
    @Override
    public boolean retainAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        return removeIf(element -> !elements.contains(element));
    }

    /**
     * {@inheritDoc} The predicate runs once per element of this view seen, without any lock.
     */
    @Override
    public boolean removeIf(IntPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = iterator();
        while (iterator.hasNext()) {
            final int element = iterator.nextInt();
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
    public OptionalInt findFirst() {
        return AbstractIntConcurrentSkipListSet.optionalOf(firstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findLast() {
        return AbstractIntConcurrentSkipListSet.optionalOf(lastNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int firstOrDefault(int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(firstNode(), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int lastOrDefault(int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(lastNode(), absentValue);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalInt findFloor(int element) {
        return AbstractIntConcurrentSkipListSet.optionalOf(floorWithin(element, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalInt findCeiling(int element) {
        return AbstractIntConcurrentSkipListSet.optionalOf(ceilingWithin(element, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalInt findLower(int element) {
        return AbstractIntConcurrentSkipListSet.optionalOf(floorWithin(element, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public OptionalInt findHigher(int element) {
        return AbstractIntConcurrentSkipListSet.optionalOf(ceilingWithin(element, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public int floorOrDefault(int element, int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(floorWithin(element, true), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public int ceilingOrDefault(int element, int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(ceilingWithin(element, true), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public int lowerOrDefault(int element, int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(floorWithin(element, false), absentValue);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the elements of this view only.
     */
    @Override
    public int higherOrDefault(int element, int absentValue) {
        return IntConcurrentSkipListSet.elementOrDefault(ceilingWithin(element, false), absentValue);
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The element removed and returned is the least of this view.
     */
    @Override
    public OptionalInt pollFirst() {
        if (isEmptyRange()) {
            return OptionalInt.empty();
        }
        return list.pollFirstElement(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The element removed and returned is the greatest of this view.
     */
    @Override
    public OptionalInt pollLast() {
        if (isEmptyRange()) {
            return OptionalInt.empty();
        }
        return list.pollLastElement(firstElement, lastElement);
    }

    // ---- traversal ----

    /**
     * {@inheritDoc} The action runs once per element of this view seen, in ascending order, without any lock.
     */
    @Override
    public void forEach(IntConsumer action) {
        Objects.requireNonNull(action, "action");
        IntConcurrentSkipListSet.forEachRemaining(iterator(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element of this view seen, in ascending order, without any lock.
     */
    @Override
    public boolean forEachWhile(IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return IntConcurrentSkipListSet.testWhile(iterator(), predicate);
    }

    /**
     * {@inheritDoc} The iterator is ascending over the elements within the bounds of this view, weakly consistent, and
     * supports {@code remove}.
     */
    @Override
    public PrimitiveIterator.OfInt iterator() {
        if (isEmptyRange()) {
            return emptyIterator();
        }
        return list.newElementIterator(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The stream is ascending over the elements within the bounds of this view and weakly consistent.
     */
    @Override
    public EnhancedIntStream stream() {
        return IntConcurrentSkipListSet.streamOf(spliterator());
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public int[] toArray() {
        return IntConcurrentSkipListSet.collect(iterator(), new int[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] toArray(int[] into) {
        Objects.requireNonNull(into, "into");
        return IntConcurrentSkipListSet.collect(iterator(), into, false);
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEach(int firstElement, int lastElement, IntConsumer action) {
        Objects.requireNonNull(action, "action");
        intersection(firstElement, lastElement).forEach(action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhile(int firstElement, int lastElement, IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return intersection(firstElement, lastElement).forEachWhile(predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public int[] toArray(int firstElement, int lastElement) {
        return intersection(firstElement, lastElement).toArray();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedIntStream stream(int firstElement, int lastElement) {
        return intersection(firstElement, lastElement).stream();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean removeRange(int firstElement, int lastElement) {
        return intersection(firstElement, lastElement).removeElements();
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEachDescending(int firstElement, int lastElement, IntConsumer action) {
        Objects.requireNonNull(action, "action");
        final PrimitiveIterator.OfInt iterator = intersection(firstElement, lastElement).descendingIterator();
        IntConcurrentSkipListSet.forEachRemaining(iterator, action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhileDescending(int firstElement, int lastElement, IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final PrimitiveIterator.OfInt iterator = intersection(firstElement, lastElement).descendingIterator();
        return IntConcurrentSkipListSet.testWhile(iterator, predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public int[] toArrayDescending(int firstElement, int lastElement) {
        final PrimitiveIterator.OfInt iterator = intersection(firstElement, lastElement).descendingIterator();
        return IntConcurrentSkipListSet.collect(iterator, new int[0], true);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedIntStream streamDescending(int firstElement, int lastElement) {
        final PrimitiveIterator.OfInt iterator = intersection(firstElement, lastElement).descendingIterator();
        return IntConcurrentSkipListSet.streamOf(new IntSkipListSpliterator(iterator));
    }

    // ---- views ----

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntSet range(int firstElement, int lastElement) {
        return intersection(firstElement, lastElement);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntSet rangeFrom(int firstElement) {
        return cut(firstElement, Integer.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntSet rangeUpTo(int lastElement) {
        return cut(Integer.MIN_VALUE, lastElement);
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
        if (!(other instanceof IntSet that)) {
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
    private boolean covers(int element) {
        return element >= firstElement && element <= lastElement;
    }

    /**
     * Refuses the insertion of an element that this view cannot hold.
     */
    private void requireCovered(int element) {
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
    private IntSkipListSetView intersection(int otherFirst, int otherLast) {
        AbstractIntConcurrentSkipListSet.requireOrderedBounds(otherFirst, otherLast);
        return cut(otherFirst, otherLast);
    }

    /**
     * Returns the view whose bounds are the greater of the two first bounds and the lesser of the two last ones. When
     * the two ranges do not meet, its first bound is greater than its last, which makes it empty; a view cut from an
     * empty one is empty too, because a cut only narrows.
     */
    private IntSkipListSetView cut(int otherFirst, int otherLast) {
        return new IntSkipListSetView(list, Math.max(firstElement, otherFirst), Math.min(lastElement, otherLast));
    }

    // ---- searches within the bounds ----

    /**
     * Returns the node of the least element of this view, or null if there is none.
     */
    @Nullable
    private IntSetNode firstNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.ceilingNode(firstElement, true));
    }

    /**
     * Returns the node of the greatest element of this view, or null if there is none.
     */
    @Nullable
    private IntSetNode lastNode() {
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
    private IntSetNode floorWithin(int element, boolean inclusive) {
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
    private IntSetNode ceilingWithin(int element, boolean inclusive) {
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
    private IntSetNode withinView(@Nullable IntSetNode node) {
        if (node == null || !covers(node.key)) {
            return null;
        }
        return node;
    }

    // ---- walks within the bounds ----

    /**
     * Returns an iterator over no element of the list, for a view that is empty by its bounds.
     */
    private PrimitiveIterator.OfInt emptyIterator() {
        return new IntSkipListIterator(list, null);
    }

    /**
     * Returns a descending iterator over the elements of this view.
     */
    private PrimitiveIterator.OfInt descendingIterator() {
        if (isEmptyRange()) {
            return emptyIterator();
        }
        return list.newDescendingElementIterator(firstElement, lastElement);
    }

    /**
     * Returns an ascending spliterator over the elements of this view.
     */
    private Spliterator.OfInt spliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptyIntSpliterator();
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
