package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import java.util.HashSet;
import java.util.Set;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link ObjectConcurrentHashSet} against the sequential specification {@link HashSet}: add, remove
 * and contains on a space of 6 elements, by 3 threads of 3 operations each. Model checking runs 30 iterations of 1000
 * invocations; stress testing runs 50 iterations of 5000 invocations, as for the map.
 *
 * <p>{@code size()} is deliberately not one of the concurrent operations. Like the JDK's, it is an estimate while
 * updates are in flight (the count is adjusted after the structural change, so a {@code size()} between the two can
 * disagree with every linearization; Lincheck produced exactly that for this set, and the JDK documents it for its
 * map). What is checked instead is the property that does hold: when the threads have stopped, {@code size()} is the
 * number of elements ({@link #sizeIsExactWhenQuiescent()}, run by Lincheck after the parallel part of every
 * scenario).
 */
@Param(name = "element", gen = IntGen.class, conf = "1:6")
public class ObjectConcurrentHashSetLincheckTest {

    /**
     * The element space: {@code 1..ELEMENTS}, as the {@code element} parameter's generator.
     */
    private static final int ELEMENTS = 6;

    private final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();

    @Operation
    public boolean add(@Param(name = "element") int element) {
        return set.add(element);
    }

    @Operation
    public boolean remove(@Param(name = "element") int element) {
        return set.remove(element);
    }

    @Operation
    public boolean contains(@Param(name = "element") int element) {
        return set.contains(element);
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of elements.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int contained = 0;
        for (int element = 1; element <= ELEMENTS; element++) {
            if (set.contains(element)) {
                contained++;
            }
        }
        if (set.size() != contained) {
            throw new IllegalStateException("size() is " + set.size() + " but " + contained
                    + " elements are in the set");
        }
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialSet.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialSet.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link HashSet} with the same operations.
     */
    public static class SequentialSet {
        private final Set<Integer> set = new HashSet<>();

        public boolean add(int element) {
            return set.add(element);
        }

        public boolean remove(int element) {
            return set.remove(element);
        }

        public boolean contains(int element) {
            return set.contains(element);
        }

    }
}
