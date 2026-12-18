package org.j4work.collections.chm.eclipse.generic.set;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;

/**
 * A set that counts how many times a traversal of its table is started, so that a test can hold that a method walks
 * the table once. It overrides the one protected method of the base that every traversal of the adapter goes through.
 *
 * @param <T> the type of the elements, which may be null
 */
class ElementIteratorCountingSet<T extends @Nullable Object> extends EclipseObjectConcurrentHashSet<T> {

    private static final long serialVersionUID = 1L;

    private final AtomicInteger iteratorCount = new AtomicInteger();

    /**
     * Returns how many iterators over the table were made since the last reset.
     */
    int iteratorCount() {
        return iteratorCount.get();
    }

    void resetIteratorCount() {
        iteratorCount.set(0);
    }

    @Override
    protected Iterator<Object> newElementIterator() {
        iteratorCount.incrementAndGet();
        return super.newElementIterator();
    }
}
