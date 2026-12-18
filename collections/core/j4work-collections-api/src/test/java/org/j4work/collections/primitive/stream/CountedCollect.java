package org.j4work.collections.primitive.stream;

import java.util.List;

/**
 * One counted collection of the numbers 1 to 10,000 into a queue by an enhanced stream.
 */
@FunctionalInterface
interface CountedCollect {

    /**
     * Collects the numbers with a collector that counts its calls.
     *
     * @param concurrent whether the collector is made by {@code ofConcurrent} and not by {@code of}
     * @param parallel whether the stream is parallel
     * @return the number of supplier calls, the number of combiner calls and the sorted elements of the container
     */
    List<Object> collect(boolean concurrent, boolean parallel);
}
