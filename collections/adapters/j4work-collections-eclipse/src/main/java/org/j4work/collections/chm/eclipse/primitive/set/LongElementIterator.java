// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.iterator.MutableLongIterator;

/**
 * The {@code MutableLongIterator} that {@code longIterator()} of {@link EclipseLongConcurrentHashSet} returns: it
 * walks the elements of the weakly consistent iterator of the table, and its {@code remove} removes the element last
 * returned by {@code next()}, once per {@code next()}, as {@code java.util.Iterator} says.
 *
 * <p>Kind: element class. It depends on one primitive type only, and takes the removal of an element as a predicate of
 * that type, not the set.
 */
class LongElementIterator implements MutableLongIterator {

    private final LongPredicate removeElement;
    private final PrimitiveIterator.OfLong elements;
    private boolean removable;
    private long lastElement;

    /**
     * Creates an iterator over the elements whose {@code remove} calls {@code removeElement} with the element last
     * returned; the predicate removes the element from the set and answers whether it did.
     */
    LongElementIterator(LongPredicate removeElement, PrimitiveIterator.OfLong elements) {
        this.removeElement = removeElement;
        this.elements = elements;
    }

    @Override
    public boolean hasNext() {
        return elements.hasNext();
    }

    @Override
    public long next() {
        lastElement = elements.nextLong();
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
