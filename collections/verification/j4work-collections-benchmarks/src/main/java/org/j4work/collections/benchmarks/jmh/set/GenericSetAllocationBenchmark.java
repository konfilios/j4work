package org.j4work.collections.benchmarks.jmh.set;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.j4work.collections.benchmarks.subject.StoredInstanceSet;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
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
 * How much an operation on the generic {@link ObjectConcurrentHashSet} allocates, through its boolean operations and
 * through the three stored-instance operations of {@link StoredInstanceSet}. Run it with {@code -prof gc} and read
 * {@code gc.alloc.rate.norm} (bytes per operation): an operation that finds its element in place should allocate
 * nothing, and the remove-then-add pairs should allocate exactly one node (the byte size of a node is read from the
 * measurement of the pair itself).
 *
 * <p>Each set holds 65,536 elements, boxed once and kept in an array, and each operation takes a random one of them.
 * Every write below puts the element back, so the set holds the same elements through the run and every lookup and
 * every addition of a present element finds it. The elements are never boxed inside a benchmark method.
 *
 * <ul>
 *   <li>{@code containsPresent}, {@code addPresent} (which changes nothing) and {@code removeThenAdd}: the boolean
 *       operations of the set; the pair allocates one node;</li>
 *   <li>{@code findPresent}, {@code addOrGetPresent} (which changes nothing) and {@code removeAndGetThenAdd}: the
 *       stored-instance operations; the pair allocates one node.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class GenericSetAllocationBenchmark {

    private static final int ELEMENTS = 65_536;

    ObjectConcurrentHashSet<Integer> set;
    StoredInstanceSet<Integer> stored;
    Integer[] elements;

    @Setup
    public void setUp() {
        elements = new Integer[ELEMENTS];
        set = new ObjectConcurrentHashSet<>(2 * ELEMENTS);
        stored = new StoredInstanceSet<>(2 * ELEMENTS);
        for (int index = 0; index < ELEMENTS; index++) {
            elements[index] = index * 7919;
            set.add(elements[index]);
            stored.add(elements[index]);
        }
    }

    private Integer randomElement() {
        return elements[ThreadLocalRandom.current().nextInt(ELEMENTS)];
    }

    // ---- the boolean operations ----

    @Benchmark
    public boolean containsPresent() {
        return set.contains(randomElement());
    }

    @Benchmark
    public boolean addPresent() {
        return set.add(randomElement());
    }

    @Benchmark
    public boolean removeThenAdd() {
        final Integer element = randomElement();
        final boolean removed = set.remove(element);
        final boolean added = set.add(element);
        return removed && added;
    }

    // ---- the stored-instance operations ----

    @Benchmark
    public Integer findPresent() {
        return stored.findElement(randomElement());
    }

    @Benchmark
    public Integer addOrGetPresent() {
        return stored.addElementOrGet(randomElement());
    }

    @Benchmark
    public Integer removeAndGetThenAdd() {
        final Integer element = randomElement();
        final Integer removed = stored.removeElementAndGet(element);
        final Integer added = stored.addElementOrGet(element);
        return removed == null ? added : removed;
    }
}
