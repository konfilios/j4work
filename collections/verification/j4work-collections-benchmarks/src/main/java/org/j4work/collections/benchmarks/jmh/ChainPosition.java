package org.j4work.collections.benchmarks.jmh;

import org.j4work.collections.benchmarks.jmh.map.ChmBenchmark;
import java.util.concurrent.ThreadLocalRandom;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

/**
 * Where a thread is in a <em>dependent</em> lookup chain: the index of the key to look up next, which the benchmark
 * computes from the result of the previous lookup (see {@code ChmBenchmark.getHitDependent} and the other
 * {@code ...Dependent} operations). One per thread, so that threads do not share a chain.
 */
@State(Scope.Thread)
public class ChainPosition {

    /**
     * The population of the benchmarks that run a chain: one million keys. The one place that states it.
     */
    public static final int KEYS = 1_000_000;

    /**
     * Index of the next key, in {@code [0, population)}; both benchmarks use a population of one million.
     */
    public int index;

    @Setup
    public void start() {
        index = ThreadLocalRandom.current().nextInt(KEYS);
    }
}
