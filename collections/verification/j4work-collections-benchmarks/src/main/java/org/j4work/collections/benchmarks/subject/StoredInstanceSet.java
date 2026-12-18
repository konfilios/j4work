package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;

/**
 * An {@link ObjectConcurrentHashSet} that makes its three stored-instance operations callable from a benchmark:
 * {@code findElement}, {@code addElementOrGet} and {@code removeElementAndGet}, which are protected in the set. Each
 * method forwards to the operation of the same name and does nothing else.
 */
public class StoredInstanceSet<E> extends ObjectConcurrentHashSet<E> {

    private static final long serialVersionUID = 1L;

    /**
     * A set pre-sized for the given number of elements.
     */
    public StoredInstanceSet(int initialCapacity) {
        super(initialCapacity);
    }

    @Override
    public E findElement(Object element) {
        return super.findElement(element);
    }

    @Override
    public E addElementOrGet(E element) {
        return super.addElementOrGet(element);
    }

    @Override
    public E removeElementAndGet(Object element) {
        return super.removeElementAndGet(element);
    }
}
