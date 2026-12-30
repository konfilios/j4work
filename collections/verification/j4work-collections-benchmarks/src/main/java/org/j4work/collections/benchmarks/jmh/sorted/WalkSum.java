package org.j4work.collections.benchmarks.jmh.sorted;

import java.util.function.LongConsumer;
import org.j4work.function.LongLongConsumer;
import org.j4work.function.LongObjectConsumer;

/**
 * The action of every walk of {@link SkipListViewWalkBenchmark}: it adds up the keys it is handed, and for a map the
 * values with them. Both arms pass the same instance, so that they differ in how the range is reached and not in what
 * runs for each element.
 */
public class WalkSum implements LongConsumer, LongLongConsumer, LongObjectConsumer<Long> {

    private long total;

    /**
     * Starts a new sum.
     */
    public void reset() {
        total = 0;
    }

    /**
     * Returns what was added since the last {@link #reset()}.
     *
     * @return the sum
     */
    public long total() {
        return total;
    }

    @Override
    public void accept(long element) {
        total += element;
    }

    @Override
    public void accept(long key, long value) {
        total += key + value;
    }

    @Override
    public void accept(long key, Long value) {
        total += key + value.longValue();
    }
}
