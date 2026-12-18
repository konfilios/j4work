package org.j4work.collections.chm.eclipse.generic.set;

import java.util.Iterator;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.jspecify.annotations.Nullable;

/**
 * The iterator of {@link EclipseObjectConcurrentHashSet}: it walks the weakly consistent element iterator of the base
 * and hands out each stored form as the element it stands for, the marker of a null element as null. It reflects the
 * set at some moment at or after its creation, may or may not show an element added later and never fails because the
 * set changed.
 *
 * <p>{@code remove()} forwards to the {@code remove()} of the base iterator, which removes the element last returned
 * with one atomic removal of the table: exactly that element, once, and with no effect if another thread removed it
 * first. The base iterator throws {@code IllegalStateException} for a {@code remove()} before the first {@code next()}
 * and for a second {@code remove()} without a {@code next()} between, and {@code NoSuchElementException} for a
 * {@code next()} past the end, so this class adds none of the three checks.
 *
 * <p>Kind: hand-written helper of the set adapter, not rendered from a template.
 *
 * @param <T> the element type
 */
class UnmaskedElementIterator<T extends @Nullable Object> implements Iterator<T> {

    private final Iterator<Object> stored;

    UnmaskedElementIterator(Iterator<Object> stored) {
        this.stored = stored;
    }

    @Override
    public boolean hasNext() {
        return stored.hasNext();
    }

    @Override
    public T next() {
        return StoredNull.value(stored.next());
    }

    @Override
    public void remove() {
        stored.remove();
    }
}
