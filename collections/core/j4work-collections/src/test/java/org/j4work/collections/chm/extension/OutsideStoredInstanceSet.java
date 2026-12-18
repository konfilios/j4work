package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * A subclass of {@link AbstractObjectConcurrentHashSet} written outside its package, for any element type: it exposes
 * the three operations that return the stored instance, so that a test can tell two equal elements apart.
 *
 * @param <E> the element type
 */
public class OutsideStoredInstanceSet<E> extends AbstractObjectConcurrentHashSet<E> {

    /**
     * Creates an empty set with the default table policy.
     */
    public OutsideStoredInstanceSet() {
        super();
    }

    /**
     * Creates an empty set with the given table policy.
     *
     * @param policy the table policy
     */
    public OutsideStoredInstanceSet(final TablePolicy policy) {
        super(policy);
    }

    /**
     * Calls {@code findElement} of the base.
     *
     * @param element the element to look for
     * @return the stored element that equals it, or null
     */
    @Nullable
    public E find(final Object element) {
        return findElement(element);
    }

    /**
     * Calls {@code addElementOrGet} of the base.
     *
     * @param element the element to add
     * @return the stored element that equals it
     */
    public E addOrGet(final E element) {
        return addElementOrGet(element);
    }

    /**
     * Calls {@code removeElementAndGet} of the base.
     *
     * @param element the element to remove
     * @return the element that was stored, or null
     */
    @Nullable
    public E removeAndGet(final Object element) {
        return removeElementAndGet(element);
    }

    /**
     * Calls {@code longElementCount} of the base.
     *
     * @return the number of elements
     */
    public long count() {
        return longElementCount();
    }
}
