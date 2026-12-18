package org.j4work.collections.benchmarks.recorder;

import org.j4work.collections.benchmarks.subject.TimedContainer;
import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;
import java.util.function.LongSupplier;

/**
 * One step of the snapshotter thread of a tail scenario: take a snapshot of the container, drop it, park for
 * {@link #PERIOD_NANOS}. The snapshot is timed with the clock alone, around the call to {@link
 * TimedContainer#snapshot()}; the park is outside it. Only the snapshotter thread calls {@link #run()}; the samples are
 * read after that thread was joined.
 */
final class Snapshotter implements Runnable {

    /**
     * The pause between the end of one snapshot and the start of the next, nanoseconds: one millisecond.
     */
    static final long PERIOD_NANOS = 1_000_000L;

    private static final int INITIAL_CAPACITY = 1024;

    private final TimedContainer container;
    private final LongSupplier clock;
    private long[] latencies = new long[INITIAL_CAPACITY];
    private int taken;

    Snapshotter(TimedContainer container, LongSupplier clock) {
        this.container = container;
        this.clock = clock;
    }

    @Override
    public void run() {
        final long start = clock.getAsLong();
        container.snapshot();
        final long latency = clock.getAsLong() - start;
        if (taken == latencies.length) {
            latencies = Arrays.copyOf(latencies, taken * 2);
        }
        latencies[taken++] = latency;
        LockSupport.parkNanos(PERIOD_NANOS);
    }

    /**
     * The latencies of the snapshots taken so far, ascending.
     */
    long[] sortedLatencies() {
        final long[] sorted = Arrays.copyOf(latencies, taken);
        Arrays.sort(sorted);
        return sorted;
    }
}
