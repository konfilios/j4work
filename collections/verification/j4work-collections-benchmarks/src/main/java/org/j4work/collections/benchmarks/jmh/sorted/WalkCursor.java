package org.j4work.collections.benchmarks.jmh.sorted;

import java.util.concurrent.ThreadLocalRandom;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

/**
 * What one thread of {@link SkipListViewWalkBenchmark} keeps: where it is in the walk over the range starts, and the
 * sum its walks add into. The position advances by one on every call, wraps at the number of starts and begins at a
 * random place, so that threads do not walk in step. One per thread, so that threads share neither.
 */
@State(Scope.Thread)
public class WalkCursor {

    int position;
    final WalkSum sum = new WalkSum();

    @Setup
    public void start() {
        position = ThreadLocalRandom.current().nextInt(SkipListViewWalkBenchmark.RANGE_STARTS);
    }

    /**
     * Returns the index to use now and moves on by one, wrapping to zero after the last start.
     *
     * @return the index of the range start to use
     */
    public int next() {
        final int current = position;
        position = current + 1 == SkipListViewWalkBenchmark.RANGE_STARTS ? 0 : current + 1;
        return current;
    }
}
