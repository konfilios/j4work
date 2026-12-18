package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.ThreadLocalRandom;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

/**
 * Where a thread is in its walk over the keys of {@link InterfaceCallBenchmark}: the index of the next key, advanced by
 * one on every call and wrapped at the number of keys. One per thread, so that threads do not share a position, and
 * started at a random place, so that threads do not walk in step.
 */
@State(Scope.Thread)
public class KeyCursor {

    private int position;

    @Setup
    public void start() {
        position = ThreadLocalRandom.current().nextInt(InterfaceCallBenchmark.KEYS);
    }

    /**
     * Returns the index to use now and moves on by one, wrapping to zero after the last key.
     *
     * @return the index of the key to use
     */
    public int next() {
        final int current = position;
        position = current + 1 == InterfaceCallBenchmark.KEYS ? 0 : current + 1;
        return current;
    }
}
