package org.j4work.collections.benchmarks.jmh.set;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * How much an operation on an existing element allocates when it is called through the Eclipse Collections adapter of
 * each set shape: {@link EclipseIntConcurrentHashSet} and {@link EclipseObjectConcurrentHashSet}, the second also as
 * Eclipse's {@code Pool}. Run it with {@code -prof gc} and read {@code gc.alloc.rate.norm} (bytes per operation): an
 * operation that finds its element in place should allocate nothing, and the remove-then-add pairs should allocate
 * exactly one node (the byte size of a node is read from the measurement of the pair itself).
 *
 * <p>Each set holds 65,536 elements, pre-computed in an array (the object set holds them boxed once), and each
 * operation takes a random one of them. Every write below puts the element back, so the set holds the same elements
 * through the run. No element is boxed inside a benchmark method.
 *
 * <ul>
 *   <li>{@code intContains}, {@code intAddPresent} (which changes nothing) and {@code intRemoveThenAdd}: the int set;
 *       the pair allocates one node;</li>
 *   <li>{@code objectContains}, {@code objectAddPresent} and {@code objectRemoveThenAdd}: the object set through its
 *       set operations;</li>
 *   <li>{@code objectGet}, {@code objectPutPresent} (which changes nothing) and
 *       {@code objectRemoveFromPoolThenPut}: the same object set through the operations of a {@code Pool}, which
 *       answer the stored instance; the pair allocates one node.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class EclipseSetAdapterAllocationBenchmark {

    private static final int ELEMENTS = 65_536;

    EclipseIntConcurrentHashSet intSet;
    EclipseObjectConcurrentHashSet<Integer> objectSet;
    int[] elements;
    Integer[] boxedElements;

    @Setup
    public void setUp() {
        elements = new int[ELEMENTS];
        boxedElements = new Integer[ELEMENTS];
        intSet = new EclipseIntConcurrentHashSet(2 * ELEMENTS);
        objectSet = new EclipseObjectConcurrentHashSet<>(2 * ELEMENTS);
        for (int index = 0; index < ELEMENTS; index++) {
            elements[index] = index * 7919;
            boxedElements[index] = elements[index];
            intSet.add(elements[index]);
            objectSet.add(boxedElements[index]);
        }
    }

    private int randomElement() {
        return elements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    private Integer randomBoxedElement() {
        return boxedElements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    // ---- the int set ----

    @Benchmark
    public boolean intContains() {
        return intSet.contains(randomElement());
    }

    @Benchmark
    public boolean intAddPresent() {
        return intSet.add(randomElement());
    }

    @Benchmark
    public boolean intRemoveThenAdd() {
        final int element = randomElement();
        final boolean removed = intSet.remove(element);
        final boolean added = intSet.add(element);
        return removed && added;
    }

    // ---- the object set, through its set operations ----

    @Benchmark
    public boolean objectContains() {
        return objectSet.contains(randomBoxedElement());
    }

    @Benchmark
    public boolean objectAddPresent() {
        return objectSet.add(randomBoxedElement());
    }

    @Benchmark
    public boolean objectRemoveThenAdd() {
        final Integer element = randomBoxedElement();
        final boolean removed = objectSet.remove(element);
        final boolean added = objectSet.add(element);
        return removed && added;
    }

    // ---- the object set, through the operations of a pool ----

    @Benchmark
    public Integer objectGet() {
        return objectSet.get(randomBoxedElement());
    }

    @Benchmark
    public Integer objectPutPresent() {
        return objectSet.put(randomBoxedElement());
    }

    @Benchmark
    public Integer objectRemoveFromPoolThenPut() {
        final Integer element = randomBoxedElement();
        final Integer removed = objectSet.removeFromPool(element);
        final Integer put = objectSet.put(element);
        return removed == null ? put : removed;
    }
}
