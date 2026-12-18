package org.j4work.collections.benchmarks.jmh.map;

import java.util.Spliterator;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;

/**
 * An {@link IntConcurrentHashSet} that hands out the spliterator over its elements. It exists so that the benchmark can
 * traverse the spliterator of the set without a stream, and so tell the cost of the traversal from the cost of
 * obtaining the spliterator through a stream.
 */
public class SpliteratorExposingIntSet extends IntConcurrentHashSet {

    /**
     * An empty set sized for the given number of elements.
     *
     * @param initialCapacity the number of elements the set is sized for
     */
    public SpliteratorExposingIntSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * The spliterator over the elements, the one the stream of the set is built on.
     *
     * @return a new spliterator positioned before the first element
     */
    public Spliterator.OfInt elementSpliterator() {
        return newElementSpliterator();
    }
}
