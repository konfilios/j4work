package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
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
 * Linearizability of {@link IntConcurrentHashSet} against a {@link HashSet} specification: add, remove and contains on
 * 6 elements, with the table as small as the policy allows so that the elements share buckets. 3 threads of 3
 * operations each; model checking 30 iterations of 1000 invocations, stress 50 iterations of 5000, as for the other
 * classes. After the parallel part of every scenario the size is exact.
 */
@Param(name = "element", gen = IntGen.class, conf = "1:6")
public class IntConcurrentHashSetLincheckTest {

    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);

    private final IntConcurrentHashSet set = new IntConcurrentHashSet(1, SMALLEST);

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
        for (int element = 1; element <= 6; element++) {
            if (set.contains(element)) {
                contained++;
            }
        }
        if (set.size() != contained) {
            throw new IllegalStateException("size() is " + set.size() + " but " + contained + " elements are held");
        }
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link HashSet} with the same operations.
     */
    public static class Sequential {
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
