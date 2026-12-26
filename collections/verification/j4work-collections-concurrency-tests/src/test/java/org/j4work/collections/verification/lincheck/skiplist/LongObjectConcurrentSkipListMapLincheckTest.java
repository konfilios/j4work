package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import java.util.TreeMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of the primitive long to object skip list map, with {@link String} values, against the sequential
 * specification {@link TreeMap} of {@link Long} to {@link String}.
 *
 * <p>The operations are {@code put}, {@code putIfAbsent}, {@code get}, {@code getOrDefault}, {@code containsKey},
 * {@code remove} (by key and by key and value), {@code replace} (two forms), {@code merge} with the larger of two
 * values, {@code computeIfAbsent} with a pure function, {@code findFirstKey}, {@code findLastKey},
 * {@code findFloorKey} and {@code findCeilingKey}, over 6 keys and the 3 values "1", "2" and "3"; an absent result is
 * {@code null}, as the map reports it, and an absent key of {@code getOrDefault} is reported as the text "absent".
 * Every function given to the map is pure, because under a lost race the map may call it again. Budget as in the test
 * of the long to long map: 3 threads of 3 operations; model checking 30 iterations of 1000 invocations, stress 50
 * iterations of 5000.
 *
 * <p>{@code addAndGet} and {@code getAndAdd} of the long to long test are left out: the map to objects has no
 * arithmetic on a value. {@code size} and the range operations are left out for the reasons given in the test of the
 * long to long map. {@code pollFirst} and {@code pollLast} are left out, as there: a poll is not linearizable in
 * general; the fixed scenarios of {@link LongObjectConcurrentSkipListMapScenariosLincheckTest} check the poll against a
 * table of the results its promise allows.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class LongObjectConcurrentSkipListMapLincheckTest {

    private static final String ABSENT = "absent";

    private final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();

    private static Long boxed(OptionalLong result) {
        return result.isPresent() ? result.getAsLong() : null;
    }

    private static String larger(String first, String second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    private static String valueOfKey(long key) {
        return String.valueOf(key % 3 + 1);
    }

    @Operation
    public String put(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.put(key, String.valueOf(value));
    }

    @Operation
    public String putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, String.valueOf(value));
    }

    @Operation
    public String get(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public String getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public String remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean removeValue(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, String.valueOf(value));
    }

    @Operation
    public String replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, String.valueOf(value));
    }

    @Operation
    public boolean replaceExpected(@Param(name = "key") int key, @Param(name = "value") int oldValue,
            @Param(name = "value") int newValue) {
        return map.replace(key, String.valueOf(oldValue), String.valueOf(newValue));
    }

    @Operation
    public String merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, String.valueOf(value), LongObjectConcurrentSkipListMapLincheckTest::larger);
    }

    @Operation
    public String computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, LongObjectConcurrentSkipListMapLincheckTest::valueOfKey);
    }

    @Operation
    public Long findFirstKey() {
        return boxed(map.findFirstKey());
    }

    @Operation
    public Long findLastKey() {
        return boxed(map.findLastKey());
    }

    @Operation
    public Long findFloorKey(@Param(name = "key") int key) {
        return boxed(map.findFloorKey(key));
    }

    @Operation
    public Long findCeilingKey(@Param(name = "key") int key) {
        return boxed(map.findCeilingKey(key));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongStringMap.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongStringMap.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link TreeMap} of {@link Long} to {@link String} with the same
     * operations.
     */
    public static class SequentialLongStringMap {
        private final TreeMap<Long, String> map = new TreeMap<>();

        public String put(int key, int value) {
            return map.put((long) key, String.valueOf(value));
        }

        public String putIfAbsent(int key, int value) {
            return map.putIfAbsent((long) key, String.valueOf(value));
        }

        public String get(int key) {
            return map.get((long) key);
        }

        public String getOrDefault(int key) {
            return map.getOrDefault((long) key, ABSENT);
        }

        public boolean containsKey(int key) {
            return map.containsKey((long) key);
        }

        public String remove(int key) {
            return map.remove((long) key);
        }

        public boolean removeValue(int key, int value) {
            return map.remove((long) key, String.valueOf(value));
        }

        public String replace(int key, int value) {
            return map.replace((long) key, String.valueOf(value));
        }

        public boolean replaceExpected(int key, int oldValue, int newValue) {
            return map.replace((long) key, String.valueOf(oldValue), String.valueOf(newValue));
        }

        public String merge(int key, int value) {
            return map.merge((long) key, String.valueOf(value), LongObjectConcurrentSkipListMapLincheckTest::larger);
        }

        public String computeIfAbsent(int key) {
            return map.computeIfAbsent((long) key, LongObjectConcurrentSkipListMapLincheckTest::valueOfKey);
        }

        public Long findFirstKey() {
            return map.isEmpty() ? null : map.firstKey();
        }

        public Long findLastKey() {
            return map.isEmpty() ? null : map.lastKey();
        }

        public Long findFloorKey(int key) {
            return map.floorKey((long) key);
        }

        public Long findCeilingKey(int key) {
            return map.ceilingKey((long) key);
        }
    }
}
