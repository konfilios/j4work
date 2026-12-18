package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.function.IntObjectToObjectFunction;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link IntObjectConcurrentHashMap} against a {@link HashMap} specification, for every single-key
 * public method, on 6 keys and 3 values, with the table as small as the policy allows so that the keys share buckets
 * (see {@link IntIntConcurrentHashMapLincheckTest}). The functions are fixed constants; a function that returns null
 * removes the mapping. 3 threads of 3 operations each; model checking 30 iterations of 1000 invocations, stress 50
 * iterations of 5000, as for the other classes.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class IntObjectConcurrentHashMapLincheckTest {

    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final IntFunction<Integer> KEY_PLUS_TEN = key -> key + 10;
    private static final BiFunction<Integer, Integer, Integer> SUM = (first, second) -> first + second;
    private static final IntObjectToObjectFunction<Integer, Integer> STEP =
            (key, value) -> value == null ? Integer.valueOf(7) : (value == 7 ? null : Integer.valueOf(value + 1));

    private final IntObjectConcurrentHashMap<Integer> map = new IntObjectConcurrentHashMap<>(1, SMALLEST);

    @Operation
    public Integer put(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.put(key, value);
    }

    @Operation
    public Integer putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public Integer remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean removeIfEqual(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, value);
    }

    @Operation
    public Integer replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, value);
    }

    @Operation
    public boolean replaceIfEqual(@Param(name = "key") int key, @Param(name = "value") int expected,
            @Param(name = "value") int value) {
        return map.replace(key, expected, value);
    }

    @Operation
    public Integer get(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public Integer computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, KEY_PLUS_TEN);
    }

    @Operation
    public Integer merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, SUM);
    }

    @Operation
    public Integer compute(@Param(name = "key") int key) {
        return map.compute(key, STEP);
    }

    @Operation
    public Integer computeIfPresent(@Param(name = "key") int key) {
        return map.computeIfPresent(key, STEP);
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of keys held.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int held = 0;
        for (int key = 1; key <= 6; key++) {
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

        public Integer put(int key, int value) {
            return map.put(key, value);
        }

        public Integer putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, value);
        }

        public Integer remove(int key) {
            return map.remove(key);
        }

        public boolean removeIfEqual(int key, int value) {
            return map.remove(key, value);
        }

        public Integer replace(int key, int value) {
            return map.replace(key, value);
        }

        public boolean replaceIfEqual(int key, int expected, int value) {
            return map.replace(key, expected, value);
        }

        public Integer get(int key) {
            return map.get(key);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }

        public Integer computeIfAbsent(int key) {
            return map.computeIfAbsent(key, k -> k + 10);
        }

        public Integer merge(int key, int value) {
            return map.merge(key, value, (first, second) -> first + second);
        }

        public Integer compute(int key) {
            return map.compute(key, (k, value) -> value == null ? Integer.valueOf(7)
                    : (value == 7 ? null : Integer.valueOf(value + 1)));
        }

        public Integer computeIfPresent(int key) {
            return map.computeIfPresent(key, (k, value) -> value == 7 ? null : Integer.valueOf(value + 1));
        }
    }
}
