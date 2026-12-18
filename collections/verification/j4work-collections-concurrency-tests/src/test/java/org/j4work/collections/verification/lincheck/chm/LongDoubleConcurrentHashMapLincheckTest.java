package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.function.LongDoubleToDoubleFunction;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleBinaryOperator;
import java.util.function.LongToDoubleFunction;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link LongDoubleConcurrentHashMap} against a {@link HashMap} specification, for every
 * single-key public method, on 6 keys and 3 values (the same spaces as the other classes of this package; the keys
 * and values are generated as {@code int} and widened). The table is as small as the policy allows (two slots, growth
 * at half full, a transfer stride of one), so the six keys share buckets and every chain, forwarding and resize path
 * is met, including removal of the first node and of a later node of a chain. The functions are fixed constants and
 * every value is a small whole number, so the sums and steps are exact. Values stored by the operations are never
 * {@code -1.0}, the absent value the "or default" forms are given. 3 threads of 3 operations each; model checking 30
 * iterations of 1000 invocations, stress 50 iterations of 5000, as for the other classes.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class LongDoubleConcurrentHashMapLincheckTest {

    private static final double ABSENT = -1.0;
    private static final double SEVEN = 7.0;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final LongToDoubleFunction KEY_PLUS_TEN = key -> key + 10.0;
    private static final DoubleBinaryOperator SUM = (first, second) -> first + second;
    private static final LongDoubleToDoubleFunction STEP = (key, value) -> step(value);
    private static final LongDoubleToDoubleFunction INCREMENT = (key, value) -> value + 1.0;

    private final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap(1, SMALLEST);

    /**
     * The remapping of the compute operations: absent (the sentinel) becomes 7, 7 removes, others count up.
     */
    private static double step(double value) {
        if (value == ABSENT) {
            return SEVEN;
        }
        return value == SEVEN ? ABSENT : value + 1.0;
    }

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public double putOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public double putIfAbsentOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsentOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public double removeOrDefault(@Param(name = "key") int key) {
        return map.removeOrDefault(key, ABSENT);
    }

    @Operation
    public boolean removeIfEqual(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, value);
    }

    @Operation
    public boolean replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, value);
    }

    @Operation
    public double replaceOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replaceOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean replaceIfEqual(@Param(name = "key") int key, @Param(name = "value") int expected,
            @Param(name = "value") int value) {
        return map.replace(key, expected, value);
    }

    @Operation
    public double getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public double computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, KEY_PLUS_TEN);
    }

    @Operation
    public double merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, SUM);
    }

    @Operation
    public double addAndGet(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addAndGet(key, delta);
    }

    @Operation
    public double getAndAdd(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.getAndAdd(key, delta);
    }

    @Operation
    public double updateValue(@Param(name = "key") int key) {
        return map.updateValue(key, 0.0, INCREMENT);
    }

    @Operation
    public double compute(@Param(name = "key") int key) {
        return map.compute(key, ABSENT, STEP);
    }

    @Operation
    public double computeIfPresent(@Param(name = "key") int key) {
        return map.computeIfPresent(key, ABSENT, STEP);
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
        if (map.mappingCount() != held) {
            throw new IllegalStateException("mappingCount() is " + map.mappingCount() + " but " + held
                    + " keys are held");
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
        private final Map<Long, Double> map = new HashMap<>();

        public void put(int key, int value) {
            map.put((long) key, (double) value);
        }

        public double putOrDefault(int key, int value) {
            final Double previous = map.put((long) key, (double) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean putIfAbsent(int key, int value) {
            return map.putIfAbsent((long) key, (double) value) == null;
        }

        public double putIfAbsentOrDefault(int key, int value) {
            final Double previous = map.putIfAbsent((long) key, (double) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean remove(int key) {
            return map.remove((long) key) != null;
        }

        public double removeOrDefault(int key) {
            final Double previous = map.remove((long) key);
            return previous == null ? ABSENT : previous;
        }

        public boolean removeIfEqual(int key, int value) {
            return map.remove((long) key, (double) value);
        }

        public boolean replace(int key, int value) {
            return map.replace((long) key, (double) value) != null;
        }

        public double replaceOrDefault(int key, int value) {
            final Double previous = map.replace((long) key, (double) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean replaceIfEqual(int key, int expected, int value) {
            return map.replace((long) key, (double) expected, (double) value);
        }

        public double getOrDefault(int key) {
            return map.getOrDefault((long) key, ABSENT);
        }

        public boolean containsKey(int key) {
            return map.containsKey((long) key);
        }

        public double computeIfAbsent(int key) {
            return map.computeIfAbsent((long) key, k -> k + 10.0);
        }

        public double merge(int key, int value) {
            return map.merge((long) key, (double) value, (first, second) -> first + second);
        }

        public double addAndGet(int key, int delta) {
            return map.merge((long) key, (double) delta, (first, second) -> first + second);
        }

        public double getAndAdd(int key, int delta) {
            final Double previous = map.get((long) key);
            map.merge((long) key, (double) delta, (first, second) -> first + second);
            return previous == null ? 0.0 : previous;
        }

        public double updateValue(int key) {
            final double updated = map.getOrDefault((long) key, 0.0) + 1.0;
            map.put((long) key, updated);
            return updated;
        }

        public double compute(int key) {
            final double result = step(map.getOrDefault((long) key, ABSENT));
            if (result == ABSENT) {
                map.remove((long) key);
            } else {
                map.put((long) key, result);
            }
            return result;
        }

        public double computeIfPresent(int key) {
            final Double present = map.get((long) key);
            if (present == null) {
                return ABSENT;
            }
            final double result = step(present);
            if (result == ABSENT) {
                map.remove((long) key);
            } else {
                map.put((long) key, result);
            }
            return result;
        }
    }
}
