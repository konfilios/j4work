package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link EclipseIntIntConcurrentHashMap}, the map behind Eclipse's {@code MutableIntIntMap}, against
 * a {@link HashMap} specification, for the methods of the interface that map to one operation of the base and that the
 * class documents as atomic: {@code put}, {@code get}, {@code getIfAbsent}, {@code removeKey}, {@code addToValue},
 * {@code getIfAbsentPut} with a value and {@code containsKey}. The keys are 6 and the values 3, as for the other
 * classes of this package, and a stored value is never {@code 0}, the value {@code get} answers for an absent key, nor
 * {@code -1}, the value {@code getIfAbsent} is given. The table is as small as the policy allows (two slots, growth at
 * half full, a transfer stride of one), so the six keys share buckets and every chain, forwarding and resize path is
 * met. 3 threads of 3 operations each; model checking 30 iterations of 1000 invocations, stress 50 iterations of 5000,
 * as for the other classes.
 *
 * <p>{@code size()} is not a concurrent operation: it is an estimate while other threads write, as the class
 * documents. It is checked to be exact once the threads have stopped ({@link #sizeIsExactWhenQuiescent()}).
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class EclipseIntIntConcurrentHashMapLincheckTest {

    private static final int ABSENT = -1;
    private static final int KEYS = 6;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);

    private final EclipseIntIntConcurrentHashMap map = new EclipseIntIntConcurrentHashMap(1, SMALLEST);

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public int get(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public int getIfAbsent(@Param(name = "key") int key) {
        return map.getIfAbsent(key, ABSENT);
    }

    @Operation
    public void removeKey(@Param(name = "key") int key) {
        map.removeKey(key);
    }

    @Operation
    public int addToValue(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addToValue(key, delta);
    }

    @Operation
    public int getIfAbsentPut(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.getIfAbsentPut(key, value);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of keys held.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int held = 0;
        for (int key = 1; key <= KEYS; key++) {
            if (map.containsKey(key)) {
                held++;
            }
        }
        if (map.size() != held) {
            throw new IllegalStateException("size() is " + map.size() + " but " + held + " keys are held");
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
     * The sequential specification: a plain {@link HashMap}, with the same operations.
     */
    public static class Sequential {
        private final Map<Integer, Integer> map = new HashMap<>();

        public void put(int key, int value) {
            map.put(key, value);
        }

        public int get(int key) {
            return map.getOrDefault(key, 0);
        }

        public int getIfAbsent(int key) {
            return map.getOrDefault(key, ABSENT);
        }

        public void removeKey(int key) {
            map.remove(key);
        }

        public int addToValue(int key, int delta) {
            return map.merge(key, delta, (first, second) -> first + second);
        }

        public int getIfAbsentPut(int key, int value) {
            return map.computeIfAbsent(key, ignored -> value);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }
    }
}
