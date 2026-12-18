package org.j4work.collections.benchmarks.jmh.set;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.j4work.collections.benchmarks.jmh.ChainPosition;
import java.util.Set;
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
 * Per-operation cost of the concurrent sets over a 1M-element pre-populated set. The arms differ only in the set
 * constructed in {@link #setUp()}: {@code jdk} (the JDK's {@code ConcurrentHashMap.newKeySet()}), {@code keyset}
 * (j4work's {@code ObjectObjectConcurrentHashMap.newKeySet()}) and {@code set} ({@link ObjectConcurrentHashSet}).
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
public class SetBenchmark {

    static final int ELEMENTS = 1_000_000;
    /**
     * Distance between two consecutive elements of a dependent chain; odd and large, so the chain wanders.
     */
    private static final int CHAIN_STEP = 40_503;

    @Param({"jdk", "keyset", "set"})
    public String impl;

    private Set<Integer> set;
    /**
     * Boxed once, so the benchmarks measure the set and not autoboxing.
     */
    private Integer[] presentElements;
    private Integer[] absentElements;

    @Setup
    public void setUp() {
        presentElements = new Integer[ELEMENTS];
        absentElements = new Integer[ELEMENTS];
        for (int i = 0; i < ELEMENTS; i++) {
            presentElements[i] = i;
            absentElements[i] = ELEMENTS + i;
        }
        // Pre-sized for twice the population, so adding never triggers a resize.
        set = create(impl, 2 * ELEMENTS);
        for (Integer element : presentElements) {
            set.add(element);
        }
    }

    private static Set<Integer> create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> java.util.concurrent.ConcurrentHashMap.newKeySet(initialCapacity);
            case "keyset" ->
                    org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap.newKeySet(initialCapacity);
            case "set" -> new ObjectConcurrentHashSet<>(initialCapacity);
            default -> throw new IllegalArgumentException("unknown impl: " + impl);
        };
    }

    private Integer presentElement() {
        return presentElements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    private Integer absentElement() {
        return absentElements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    @Benchmark
    public boolean containsHit() {
        return set.contains(presentElement());
    }

    @Benchmark
    public boolean containsMiss() {
        return set.contains(absentElement());
    }

    // The ...Dependent operations are the dependent loop shape of ChmBenchmark: the next element is computed from the
    // previous answer. A set returns only a boolean, so the dependence is a control dependence on the answer (the CPU
    // may speculate through it); the shape still replaces the independent random index of the tight operations.

    @Benchmark
    public boolean containsHitDependent(ChainPosition chain) {
        final boolean found = set.contains(presentElements[chain.index]);
        chain.index = (chain.index + (found ? CHAIN_STEP : CHAIN_STEP + 1)) % ELEMENTS;
        return found;
    }

    @Benchmark
    public boolean containsMissDependent(ChainPosition chain) {
        final boolean found = set.contains(absentElements[chain.index]);
        chain.index = (chain.index + (found ? CHAIN_STEP + 1 : CHAIN_STEP)) % ELEMENTS;
        return found;
    }

    @Benchmark
    public boolean addExisting() {
        return set.add(presentElement());
    }

    @Benchmark
    public boolean addNew() {
        Integer element = absentElement();
        set.add(element);
        return set.remove(element);
    }

    @Benchmark
    public boolean removePresent() {
        Integer element = presentElement();
        boolean removed = set.remove(element);
        set.add(element);
        return removed;
    }
}
