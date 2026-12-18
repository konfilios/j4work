package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.atomic.AtomicInteger;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

/**
 * The next absent key a thread inserts in {@link IntMapBenchmark#putNew}: each thread walks its own slice of the absent
 * keys, restarted at every iteration (the map is rebuilt then), so no two threads insert the same key.
 */
@State(Scope.Thread)
public class NewKeyPosition {

    private static final int MAX_THREADS = 4;
    private static final AtomicInteger NEXT_SLICE = new AtomicInteger();

    private final int slice = NEXT_SLICE.getAndIncrement() % MAX_THREADS;
    private int position;

    @Setup(Level.Iteration)
    public void restart() {
        position = slice * IntMapBenchmark.NEW_KEYS_PER_ITERATION;
    }

    /**
     * The index of the next absent key, in {@code [0, population)}.
     */
    public int next(int population) {
        return position++ % population;
    }
}
