package org.j4work.collections.benchmarks.jmh.scorecard;

import org.j4work.collections.measurement.format.SizeClass;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.infra.ThreadParams;

/**
 * Where a thread is in a dependent lookup chain of the time scorecard: the index of the next key, computed from the
 * result of the previous operation so that the time is one operation's latency and not the overlap of several (the
 * discipline of {@code ChmBenchmark}, see docs/measurements/method.md). One per thread.
 *
 * <p>Every fill level of a size class is a power of two, so the index wraps with a mask and the measured path holds
 * no integer division (which at the small classes costs as much as the operation). Thread {@code n} starts at
 * {@code n} times {@link #START_STRIDE}, so several threads do not walk the same keys
 * in step.
 */
@State(Scope.Thread)
public class ScorecardChain {

    /**
     * Distance between two consecutive keys of a chain; odd and large, so the chain wanders over the container.
     */
    static final int STEP = 40_503;

    /**
     * Distance between the start indices of two threads.
     */
    static final int START_STRIDE = 251;

    /**
     * Index of the next key in {@code [0, population)}.
     */
    public int index;

    private int mask;
    private int laneClear = -1;
    private int lane;

    /**
     * Places this thread at its own start index; the population is the {@code sizeClass} of the benchmark.
     */
    @Setup
    public void setUp(ThreadParams threads, BenchmarkParams params) {
        configure(SizeClass.valueOf(params.getParam("sizeClass")).fillLevel(), threads.getThreadIndex(),
                threads.getThreadCount());
    }

    /**
     * Sets the population (a power of two) and the thread's start index; also used by tests without JMH.
     */
    public void configure(int population, int threadIndex) {
        configure(population, threadIndex, 1);
    }

    /**
     * As above, for {@code threadCount} threads (one or a power of two): {@link #laneSlot()} then keeps the threads
     * apart, thread {@code n} on the slots whose number is {@code n} modulo the thread count.
     */
    public void configure(int population, int threadIndex, int threadCount) {
        if (Integer.bitCount(population) != 1 || Integer.bitCount(threadCount) != 1) {
            throw new IllegalArgumentException("population " + population + " and thread count " + threadCount
                    + " must be powers of two");
        }
        mask = population - 1;
        index = (threadIndex * START_STRIDE) & mask;
        laneClear = ~(threadCount - 1);
        lane = threadIndex & (threadCount - 1);
    }

    /**
     * The slot of the current index in this thread's own lane: with one thread the index itself, with four the index
     * with its two low bits replaced by the thread's lane, so threads that remove and re-add keys never take a key
     * from one another. When the population is smaller than the thread count the lanes fold onto the same slots.
     */
    public int laneSlot() {
        return ((index & laneClear) | lane) & mask;
    }

    /**
     * Advances the chain; {@code outcome} is derived from the previous result, so the next index depends on it.
     */
    public int advance(int outcome) {
        index = (index + STEP + outcome) & mask;
        return index;
    }
}
