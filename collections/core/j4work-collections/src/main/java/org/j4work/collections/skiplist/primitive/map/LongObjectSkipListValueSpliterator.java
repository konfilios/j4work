// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;

/**
 * A spliterator over the values an iterator of a skip list map shows, ascending or descending. It reports
 * {@code ORDERED}, {@code CONCURRENT} and {@code NONNULL} and no size, never {@code DISTINCT}, because the values of a
 * map repeat, and never {@code SORTED}, because the order of the keys is not an order of the values. It splits as
 * {@code Spliterators.AbstractSpliterator} does, by taking a batch of the entries ahead into an array, which keeps
 * the order of the elements; it does not split by the index.
 *
 * @param <V> the value type
 */
class LongObjectSkipListValueSpliterator<V> extends Spliterators.AbstractSpliterator<V> {

    private final Iterator<V> iterator;

    /**
     * Creates a spliterator that shows what the iterator shows.
     */
    LongObjectSkipListValueSpliterator(Iterator<V> iterator) {
        super(Long.MAX_VALUE,
                Spliterator.ORDERED | Spliterator.CONCURRENT | Spliterator.NONNULL);
        this.iterator = iterator;
    }

    @Override
    public boolean tryAdvance(Consumer<? super V> action) {
        if (!iterator.hasNext()) {
            return false;
        }
        action.accept(iterator.next());
        return true;
    }

    @Override
    public void forEachRemaining(Consumer<? super V> action) {
        iterator.forEachRemaining(action);
    }
}
