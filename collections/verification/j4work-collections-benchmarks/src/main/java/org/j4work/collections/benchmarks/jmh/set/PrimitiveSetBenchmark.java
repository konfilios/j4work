package org.j4work.collections.benchmarks.jmh.set;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.subject.PrimitiveSetArm;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Per-operation cost of the primitive sets (see {@link PrimitiveSetArm}) over a 1M-element pre-populated set, in the
 * operations of {@link SetBenchmark}: present elements are 0 to 999,999, absent elements are 1,000,000 to 1,999,999.
 * The arms differ only in the set constructed in {@link #setUp()}.
 *
 * <p>{@code addNew} adds an absent element and removes it again; {@code removePresent} removes a present element and
 * adds it back, so both keep the size and cost one add plus one remove. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveSetBenchmark {

    static final int ELEMENTS = SetBenchmark.ELEMENTS;
    /**
     * Distance between two consecutive elements of a dependent chain; odd and large, so the chain wanders.
     */
    private static final int CHAIN_STEP = 40_503;

    @Param({"jdk", "j4work", "fastutil", "eclipse", "jctools", "jdkLong", "j4workLong"})
    public String impl;

    private PrimitiveSetArm set;

    @Setup
    public void setUp() {
        // Pre-sized for twice the population, so adding never triggers a resize.
        set = PrimitiveSetArm.create(impl, 2 * ELEMENTS);
        for (int element = 0; element < ELEMENTS; element++) {
            if (!set.add().test(element)) {
                throw new IllegalStateException("duplicate element " + element);
            }
        }
    }

    private static int presentElement() {
        return ThreadLocalRandom.current().nextInt(ELEMENTS);
    }

    private static int absentElement() {
        return ELEMENTS + ThreadLocalRandom.current().nextInt(ELEMENTS);
    }

    @Benchmark
    public boolean containsHit() {
        return set.contains().test(presentElement());
    }

    @Benchmark
    public boolean containsMiss() {
        return set.contains().test(absentElement());
    }

    // The ...Dependent operations are the dependent loop shape of SetBenchmark: the next element is computed from the
    // previous answer, a control dependence on the boolean.

    @Benchmark
    public boolean containsHitDependent(ChainPosition chain) {
        final boolean found = set.contains().test(chain.index);
        chain.index = (chain.index + (found ? CHAIN_STEP : CHAIN_STEP + 1)) % ELEMENTS;
        return found;
    }

    @Benchmark
    public boolean containsMissDependent(ChainPosition chain) {
        final boolean found = set.contains().test(ELEMENTS + chain.index);
        chain.index = (chain.index + (found ? CHAIN_STEP + 1 : CHAIN_STEP)) % ELEMENTS;
        return found;
    }

    @Benchmark
    public boolean addExisting() {
        return set.add().test(presentElement());
    }

    @Benchmark
    public boolean addNew() {
        final int element = absentElement();
        final boolean added = set.add().test(element);
        return set.remove().test(element) & added;
    }

    @Benchmark
    public boolean removePresent() {
        final int element = presentElement();
        final boolean removed = set.remove().test(element);
        return set.add().test(element) & removed;
    }
}
