// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.function.BiConsumer;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Supplier;

/**
 * The collector that {@link DoubleCollector#of} and {@link DoubleCollector#ofConcurrent} return: three functions and
 * the kind of collector, each function checked for null when the collector is
 * made, so that a missing one is reported where it was passed and not later in a stream.
 *
 * @param supplier creates an empty result container
 * @param accumulator folds one element into a container
 * @param combiner merges the second container into the first
 * @param concurrent whether one container may be accumulated into by several threads at once
 * @param <R> the type of the result container
 */
record DoubleCollectorParts<R>(Supplier<R> supplier, ObjDoubleConsumer<R> accumulator, BiConsumer<R, R> combiner,
        boolean concurrent) implements DoubleCollector<R> {

    /**
     * Checks the three functions.
     */
    DoubleCollectorParts {
        if (supplier == null) {
            throw new NullPointerException("supplier must not be null");
        }
        if (accumulator == null) {
            throw new NullPointerException("accumulator must not be null");
        }
        if (combiner == null) {
            throw new NullPointerException("combiner must not be null");
        }
    }
}
