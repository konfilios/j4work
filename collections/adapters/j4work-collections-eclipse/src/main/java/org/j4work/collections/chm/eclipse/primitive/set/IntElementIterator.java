// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.iterator.MutableIntIterator;

/**
 * The {@code MutableIntIterator} that {@code intIterator()} of {@link EclipseIntConcurrentHashSet} returns: it
 * walks the elements of the weakly consistent iterator of the table, and its {@code remove} removes the element last
 * returned by {@code next()}, once per {@code next()}, as {@code java.util.Iterator} says.
 *
 * <p>Kind: element class. It depends on one primitive type only, and takes the removal of an element as a predicate of
 * that type, not the set.
 */
class IntElementIterator implements MutableIntIterator {

    private final IntPredicate removeElement;
    private final PrimitiveIterator.OfInt elements;
    private boolean removable;
    private int lastElement;

    /**
     * Creates an iterator over the elements whose {@code remove} calls {@code removeElement} with the element last
     * returned; the predicate removes the element from the set and answers whether it did.
     */
    IntElementIterator(IntPredicate removeElement, PrimitiveIterator.OfInt elements) {
        this.removeElement = removeElement;
        this.elements = elements;
    }

    @Override
    public boolean hasNext() {
        return elements.hasNext();
    }

    @Override
    public int next() {
        lastElement = elements.nextInt();
        removable = true;
        return lastElement;
    }

    /**
     * Removes the element last returned by {@code next()}; the removal is atomic, and an element that another thread
     * already removed is not an error.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        removeElement.accept(lastElement);
    }
}
