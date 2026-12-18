package org.j4work.collections.benchmarks.jmh.set;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.subject.StoredInstanceArm;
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
 * Per-operation cost of the stored-instance operations of the generic set (see {@link StoredInstanceArm}) over a
 * 1M-element pre-populated set, in the shapes of {@link SetBenchmark}: the same population (boxed once, the elements
 * {@code 0} to {@code 999,999}), the same absent elements (one million above), the same pre-sizing for twice the
 * population, the same independent random index for the plain operations and the same dependent chain. The arms
 * ({@code jdk}, {@code set}, {@code stored}) differ only in how they answer the stored instance.
 *
 * <p>{@link #findHitDependent} uses what a boolean answer cannot give: the instance found is the stored element, and
 * the next index is computed from its value, so the next lookup waits for the data of the previous one (a data
 * dependence). {@link #findMissDependent} has the shape of {@code containsMissDependent} of {@link SetBenchmark}: the
 * next index depends on the answer by control only.
 *
 * <p>{@link #addNew} adds an absent element and removes it again, {@link #removePresent} removes a present element and
 * adds it back, exactly as in {@link SetBenchmark}, so both keep the size and cost one add plus one remove.
 * {@link #addPresent} asks for an element that is present and changes nothing. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class StoredInstanceBenchmark {

    static final int ELEMENTS = SetBenchmark.ELEMENTS;
    /**
     * Distance between two consecutive elements of a dependent chain; odd and large, so the chain wanders.
     */
    private static final int CHAIN_STEP = 40_503;

    @Param({"jdk", "set", "stored"})
    public String impl;

    private StoredInstanceArm arm;
    /**
     * Boxed once, so the benchmarks measure the set and not autoboxing; the value of element {@code i} is {@code i}.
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
        arm = StoredInstanceArm.create(impl, 2 * ELEMENTS);
        for (final Integer element : presentElements) {
            final Integer stored = arm.addOrGet().apply(element);
            if (!stored.equals(element)) {
                throw new IllegalStateException("the arm answered " + stored + " for the element " + element);
            }
        }
    }

    private Integer presentElement() {
        return presentElements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    private Integer absentElement() {
        return absentElements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    @Benchmark
    public Integer findHit() {
        return arm.find().apply(presentElement());
    }

    @Benchmark
    public Integer findMiss() {
        return arm.find().apply(absentElement());
    }

    /**
     * Dependent shape with a data dependence: the value of the instance found computes the next index.
     */
    @Benchmark
    public Integer findHitDependent(ChainPosition chain) {
        final Integer found = arm.find().apply(presentElements[chain.index]);
        chain.index = (found + CHAIN_STEP) % ELEMENTS;
        return found;
    }

    /**
     * Dependent shape of {@code containsMissDependent}: the next index depends on the answer by control.
     */
    @Benchmark
    public Integer findMissDependent(ChainPosition chain) {
        final Integer found = arm.find().apply(absentElements[chain.index]);
        chain.index = (chain.index + (found == null ? CHAIN_STEP : CHAIN_STEP + 1)) % ELEMENTS;
        return found;
    }

    @Benchmark
    public Integer addPresent() {
        return arm.addOrGet().apply(presentElement());
    }

    @Benchmark
    public Integer addNew() {
        final Integer element = absentElement();
        final Integer added = arm.addOrGet().apply(element);
        final Integer removed = arm.removeAndGet().apply(element);
        return removed == null ? added : removed;
    }

    @Benchmark
    public Integer removePresent() {
        final Integer element = presentElement();
        final Integer removed = arm.removeAndGet().apply(element);
        final Integer added = arm.addOrGet().apply(element);
        return removed == null ? added : removed;
    }
}
