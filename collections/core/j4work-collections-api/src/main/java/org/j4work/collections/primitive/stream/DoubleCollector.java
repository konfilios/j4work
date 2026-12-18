// Generated; do not edit by hand.

package org.j4work.collections.primitive.stream;

import java.util.function.BiConsumer;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Supplier;

/**
 * The three functions of a mutable reduction over the elements of a {@code DoubleStream}: a supplier of an empty
 * result container, an accumulator that folds one {@code double} into a container, and a combiner that merges two
 * containers, which a parallel stream needs. They are the arguments of the JDK's three-argument
 * {@code DoubleStream.collect}, kept together so that a reduction can be named, stored and passed on, and so that
 * {@link EnhancedDoubleStream#collect(DoubleCollector)} takes one argument.
 *
 * <p>The functions must meet the contract of the JDK's three-argument {@code collect}: the accumulator and the
 * combiner are associative, non-interfering and stateless, and the combiner folds its second argument into its first.
 *
 * <p>A collector is of one of two kinds. One made by {@link #of} is plain: a parallel stream gives each split its own
 * container and merges the containers with the combiner, as the JDK's three-argument {@code collect} does. One made by
 * {@link #ofConcurrent} is {@linkplain #concurrent() concurrent}: its container is safe to accumulate into from several
 * threads at once, so a parallel stream folds every element into one container and never calls the combiner.
 *
 * @param <R> the type of the result container
 */
public interface DoubleCollector<R> {

    /**
     * Creates a collector from the three functions.
     *
     * @param supplier creates an empty result container
     * @param accumulator folds one element into a container
     * @param combiner merges the second container into the first
     * @param <R> the type of the result container
     * @return a collector that returns these functions
     * @throws NullPointerException if one of the three is null; the message names it
     */
    static <R> DoubleCollector<R> of(Supplier<R> supplier, ObjDoubleConsumer<R> accumulator,
            BiConsumer<R, R> combiner) {
        return new DoubleCollectorParts<>(supplier, accumulator, combiner, false);
    }

    /**
     * Creates a concurrent collector from the three functions: the container made by the supplier may be accumulated
     * into by several threads at once, and the result does not depend on the order of the elements. A parallel stream
     * then folds every element into one container and does not call the combiner. The combiner is still required, for
     * a caller that uses the three functions directly.
     *
     * @param supplier creates an empty result container
     * @param accumulator folds one element into a container, safely from several threads at once
     * @param combiner merges the second container into the first
     * @param <R> the type of the result container
     * @return a concurrent collector that returns these functions
     * @throws NullPointerException if one of the three is null; the message names it
     */
    static <R> DoubleCollector<R> ofConcurrent(Supplier<R> supplier, ObjDoubleConsumer<R> accumulator,
            BiConsumer<R, R> combiner) {
        return new DoubleCollectorParts<>(supplier, accumulator, combiner, true);
    }

    /**
     * Returns the function that creates an empty result container.
     */
    Supplier<R> supplier();

    /**
     * Returns the function that folds one element into a container.
     */
    ObjDoubleConsumer<R> accumulator();

    /**
     * Returns the function that merges the second container into the first.
     */
    BiConsumer<R, R> combiner();

    /**
     * Tells whether one result container may be accumulated into by several threads at once, with a result that does
     * not depend on the order of the elements. A parallel stream then folds every element into one container and does
     * not call the combiner.
     *
     * @return {@code false} unless the collector was made by {@link #ofConcurrent}
     */
    default boolean concurrent() {
        return false;
    }
}
