package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.TreeMap;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of the primitive int to double skip list map against the sequential specification {@link TreeMap} of
 * {@link Integer} to {@link Double}.
 *
 * <p>The operations are {@code put}, {@code putIfAbsent}, {@code getOrDefault}, {@code find}, {@code remove} (by key
 * and by key and value), {@code replace} (two forms), {@code addAndGet}, {@code getAndAdd}, {@code merge} with
 * addition, {@code computeIfAbsent} with a pure function, {@code containsKey}, {@code findFirstKey},
 * {@code findLastKey}, {@code findFloorKey} and {@code findCeilingKey}, over 6 keys and 3 values; an absent result is
 * mapped to {@code null}. Every function given to the map is pure, because under a lost race the map may call it
 * again. Budget as in the set test: 3 threads of 3 operations; model checking 30 iterations of 1000 invocations,
 * stress 50 iterations of 5000.
 *
 * <p>{@code size} is left out: the count is adjusted after an operation has taken effect, so a concurrent
 * {@code size} may read a number no linearization explains (see the test of the set). The range operations are left
 * out: they act one mapping at a time and are documented as not atomic as a whole.
 *
 * <p>{@code pollFirst} and {@code pollLast} are left out: a poll is not linearizable in general. Seen with the poll
 * of an earlier version: {@code put(4, 2)}; then one thread's {@code pollFirst} returned the pair (4, 1) while another
 * thread ran {@code computeIfAbsent(1)} and then {@code put(4, 1)}. The poll had found node 4 first, was switched out,
 * the other thread inserted key 1 and replaced the value of key 4, and the poll then removed node 4. The pair (4, 1)
 * was never the first mapping: when key 4 held 1, key 1 was already in the map. What a poll guarantees is that the
 * mapping handed over was the first (last) mapping at some moment during the call and that no other call is handed it;
 * the fixed scenarios of {@link IntDoubleConcurrentSkipListMapPollScenariosLincheckTest} check that, each judged
 * against a table of the results that promise allows. The Lincheck tests of the JDK-derived skip lists leave the polls
 * out for the same reason.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class IntDoubleConcurrentSkipListMapLincheckTest {

    private static final double ABSENT = -1.0;

    private final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();

    private static Double boxed(OptionalDouble result) {
        return result.isPresent() ? result.getAsDouble() : null;
    }

    private static Integer boxed(OptionalInt result) {
        return result.isPresent() ? result.getAsInt() : null;
    }

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, (double) value);
    }

    @Operation
    public boolean putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, (double) value);
    }

    @Operation
    public double getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public Double find(@Param(name = "key") int key) {
        return boxed(map.find(key));
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean removeValue(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, (double) value);
    }

    @Operation
    public boolean replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, (double) value);
    }

    @Operation
    public boolean replaceExpected(@Param(name = "key") int key, @Param(name = "value") int oldValue,
            @Param(name = "value") int newValue) {
        return map.replace(key, (double) oldValue, (double) newValue);
    }

    @Operation
    public double addAndGet(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addAndGet(key, (double) delta);
    }

    @Operation
    public double getAndAdd(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.getAndAdd(key, (double) delta);
    }

    @Operation
    public double merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, (double) value, Double::sum);
    }

    @Operation
    public double computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, argument -> argument * 10.0 + 7.0);
    }

    @Operation
    public Integer findFirstKey() {
        return boxed(map.findFirstKey());
    }

    @Operation
    public Integer findLastKey() {
        return boxed(map.findLastKey());
    }

    @Operation
    public Integer findFloorKey(@Param(name = "key") int key) {
        return boxed(map.findFloorKey(key));
    }

    @Operation
    public Integer findCeilingKey(@Param(name = "key") int key) {
        return boxed(map.findCeilingKey(key));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialIntDoubleMap.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialIntDoubleMap.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link TreeMap} of {@link Integer} to {@link Double} with the same
     * operations, and the operations with a NaN or a zero of the fixed scenarios of
     * {@link IntDoubleConcurrentSkipListMapRemovalScenariosLincheckTest}. The values of a {@link TreeMap} are boxed
     * and {@link Double#equals} compares the bit patterns (a NaN equals itself, 0.0 differs from -0.0), which is the
     * value equality of the skip list map.
     */
    public static class SequentialIntDoubleMap {
        private final TreeMap<Integer, Double> map = new TreeMap<>();

        public void put(int key, int value) {
            map.put(key, (double) value);
        }

        public boolean putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, (double) value) == null;
        }

        public double getOrDefault(int key) {
            return map.getOrDefault(key, -1.0);
        }

        public Double find(int key) {
            return map.get(key);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }

        public boolean remove(int key) {
            return map.remove(key) != null;
        }

        public boolean removeValue(int key, int value) {
            return map.remove(key, (double) value);
        }

        public Double removeValue(int key) {
            return map.remove(key);
        }

        public boolean removeExpected(int key, int value) {
            return map.remove(key, (double) value);
        }

        public boolean replace(int key, int value) {
            return map.replace(key, (double) value) != null;
        }

        public boolean replaceExpected(int key, int oldValue, int newValue) {
            return map.replace(key, (double) oldValue, (double) newValue);
        }

        public double addAndGet(int key, int delta) {
            return map.merge(key, (double) delta, Double::sum);
        }

        public double getAndAdd(int key, int delta) {
            final Double before = map.get(key);
            map.merge(key, (double) delta, Double::sum);
            return before == null ? 0.0 : before;
        }

        public double merge(int key, int value) {
            return map.merge(key, (double) value, Double::sum);
        }

        public double computeIfAbsent(int key) {
            return map.computeIfAbsent(key, argument -> argument * 10.0 + 7.0);
        }

        public Integer findFirstKey() {
            return map.isEmpty() ? null : map.firstKey();
        }

        public Integer findLastKey() {
            return map.isEmpty() ? null : map.lastKey();
        }

        public Integer findFloorKey(int key) {
            return map.floorKey(key);
        }

        public Integer findCeilingKey(int key) {
            return map.ceilingKey(key);
        }

        public void putNaN(int key) {
            map.put(key, Double.NaN);
        }

        public void putZero(int key) {
            map.put(key, 0.0);
        }

        public void putNegativeZero(int key) {
            map.put(key, -0.0);
        }

        public boolean removeNaN(int key) {
            return map.remove(key, Double.NaN);
        }

        public boolean removeNegativeZero(int key) {
            return map.remove(key, -0.0);
        }

        public boolean replaceNaN(int key, int newValue) {
            return map.replace(key, Double.NaN, (double) newValue);
        }

        public boolean replaceZero(int key, int newValue) {
            return map.replace(key, 0.0, (double) newValue);
        }

        public boolean replaceNegativeZero(int key, int newValue) {
            return map.replace(key, -0.0, (double) newValue);
        }
    }
}
