// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;

/**
 * A spliterator over the values an iterator of a skip list map shows, ascending or descending. It reports
 * {@code ORDERED}, {@code CONCURRENT} and {@code NONNULL} and no size, never {@code DISTINCT}, because the values of a
 * map repeat, and never {@code SORTED}: a primitive stream has no comparator to report, and a descending order is not
 * the natural order. It splits as {@code Spliterators.AbstractDoubleSpliterator} does, by taking a batch of the
 * entries ahead into an array, which keeps the order of the elements; it does not split by the index.
 */
class LongDoubleSkipListValueSpliterator extends Spliterators.AbstractDoubleSpliterator {

    private final PrimitiveIterator.OfDouble iterator;

    /**
     * Creates a spliterator that shows what the iterator shows.
     */
    LongDoubleSkipListValueSpliterator(PrimitiveIterator.OfDouble iterator) {
        super(Long.MAX_VALUE,
                Spliterator.ORDERED | Spliterator.CONCURRENT | Spliterator.NONNULL);
        this.iterator = iterator;
    }

    @Override
    public boolean tryAdvance(DoubleConsumer action) {
        if (!iterator.hasNext()) {
            return false;
        }
        action.accept(iterator.nextDouble());
        return true;
    }

    @Override
    public void forEachRemaining(DoubleConsumer action) {
        iterator.forEachRemaining(action);
    }
}
