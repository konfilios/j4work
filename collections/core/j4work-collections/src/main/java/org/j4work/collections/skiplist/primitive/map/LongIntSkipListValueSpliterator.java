// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;

/**
 * A spliterator over the values an iterator of a skip list map shows, ascending or descending. It reports
 * {@code ORDERED}, {@code CONCURRENT} and {@code NONNULL} and no size, never {@code DISTINCT}, because the values of a
 * map repeat, and never {@code SORTED}: a primitive stream has no comparator to report, and a descending order is not
 * the natural order. It splits as {@code Spliterators.AbstractIntSpliterator} does, by taking a batch of the
 * entries ahead into an array, which keeps the order of the elements; it does not split by the index.
 */
class LongIntSkipListValueSpliterator extends Spliterators.AbstractIntSpliterator {

    private final PrimitiveIterator.OfInt iterator;

    /**
     * Creates a spliterator that shows what the iterator shows.
     */
    LongIntSkipListValueSpliterator(PrimitiveIterator.OfInt iterator) {
        super(Long.MAX_VALUE,
                Spliterator.ORDERED | Spliterator.CONCURRENT | Spliterator.NONNULL);
        this.iterator = iterator;
    }

    @Override
    public boolean tryAdvance(IntConsumer action) {
        if (!iterator.hasNext()) {
            return false;
        }
        action.accept(iterator.nextInt());
        return true;
    }

    @Override
    public void forEachRemaining(IntConsumer action) {
        iterator.forEachRemaining(action);
    }
}
