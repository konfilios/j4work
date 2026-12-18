package org.j4work.collections.chm.eclipse.internal;

import java.util.Iterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the values of an object-valued map that the traversals of the {@code RichIterable} surface use: it
 * walks the weakly consistent value iterator of the table and hands out each stored form as the value it stands for,
 * the marker of a null value as null. {@code remove} throws {@code UnsupportedOperationException}.
 *
 * <p>Kind: type-free helper, written by hand, not rendered from a template.
 *
 * @param <V> the value type
 */
public class UnmaskedValueIterator<V extends @Nullable Object> implements Iterator<V> {

    private final Iterator<Object> stored;

    public UnmaskedValueIterator(Iterator<Object> stored) {
        this.stored = stored;
    }

    @Override
    public boolean hasNext() {
        return stored.hasNext();
    }

    @Override
    public V next() {
        return StoredNull.value(stored.next());
    }
}
