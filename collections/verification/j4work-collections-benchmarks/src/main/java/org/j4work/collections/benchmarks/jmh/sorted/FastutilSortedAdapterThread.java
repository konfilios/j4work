package org.j4work.collections.benchmarks.jmh.sorted;

import java.util.concurrent.ThreadLocalRandom;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.ThreadParams;

/**
 * Where one thread of {@link FastutilSortedAdapterBenchmark} is. In the random key order it takes every place whose
 * remainder by the number of threads is its own index, so that no two threads ever use the same key. In the range
 * starts it advances by one from a random place, so that threads do not walk in step.
 */
@State(Scope.Thread)
public class FastutilSortedAdapterThread {

    private int threadIndex;
    private int threadCount;
    int keyPosition;
    int startPosition;

    @Setup
    public void start(ThreadParams threads) {
        begin(threads.getThreadIndex(), threads.getThreadCount());
        startPosition = ThreadLocalRandom.current().nextInt(FastutilSortedAdapterBenchmark.RANGE_STARTS);
    }

    /**
     * Takes the places of one thread, from the first of them on.
     *
     * @param index the index of the thread, from zero
     * @param count the number of threads
     */
    void begin(int index, int count) {
        threadIndex = index;
        threadCount = count;
        keyPosition = index;
    }

    /**
     * Returns the place in the key order to use now and moves to the thread's next one, wrapping to its first.
     *
     * @return the place of the key to use
     */
    public int nextKey() {
        final int current = keyPosition;
        final int following = current + threadCount;
        keyPosition = following < FastutilSortedAdapterBenchmark.KEYS ? following : threadIndex;
        return current;
    }

    /**
     * Returns the index of the range start to use now and moves on by one, wrapping to zero after the last start.
     *
     * @return the index of the range start to use
     */
    public int nextStart() {
        final int current = startPosition;
        startPosition = current + 1 == FastutilSortedAdapterBenchmark.RANGE_STARTS ? 0 : current + 1;
        return current;
    }
}
