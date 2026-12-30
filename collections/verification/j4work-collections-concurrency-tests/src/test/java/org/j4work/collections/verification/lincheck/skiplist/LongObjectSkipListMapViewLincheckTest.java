package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of a range view of the primitive long to object skip list map, together with the map it is a view of,
 * against the sequential specification {@link SequentialLongObjectMapView}.
 *
 * <p>The state is one map and its view {@code range(3, 6)}. The operations on the view are {@code getOrDefault},
 * {@code containsKey}, {@code get}, {@code put} and {@code putIfAbsent} (of keys within the bounds only, because the
 * view rejects any other), {@code remove}, {@code replace}, {@code computeIfPresent} with a pure function,
 * {@code findFirstKey}, {@code findLastKey}, {@code findFloorKey}, {@code findCeilingKey} and {@code isEmpty}; those on
 * the map are {@code put}, {@code remove} and {@code getOrDefault}. The keys are 1 to 8, so there are two on each side
 * of the view, with the values "1", "2" and "3". An absent result is {@code null}, as the map reports it, and an absent
 * key of {@code getOrDefault} is reported as the text "absent". Parameters and budget are those of the test of the map:
 * 3 threads of 3 operations; model checking 30 iterations of 1000 invocations, stress 50 iterations of 5000.
 *
 * <p>{@code size} is left out: the view counts by walking its mappings one at a time, so under concurrent changes no
 * linearization explains the number. The other operations that walk ({@code forEach}, {@code forEachWhile},
 * {@code keysToArray}, {@code valuesToArray}, the iterators, the streams, {@code containsValue}, {@code equals},
 * {@code hashCode}, {@code toString}) are weakly consistent, and {@code clear}, {@code removeIf},
 * {@code replaceAll}, {@code removeRange} and {@code putAll} work mapping by mapping and are not atomic as a
 * whole; all of them are left out for that reason.
 *
 * <p>{@code pollFirst} and {@code pollLast} are left out: a poll is not linearizable in general, as the test of the
 * map says. The polls of a view are gated by the fixed scenarios of
 * {@link LongObjectSkipListMapViewPollScenariosLincheckTest}.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:8")
@Param(name = "inside", gen = IntGen.class, conf = "3:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class LongObjectSkipListMapViewLincheckTest {
    static final int FIRST_KEY = 3;
    static final int LAST_KEY = 6;
    static final String ABSENT = "absent";

    private final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
    private final ConcurrentSortedLongObjectMap<String> view = map.range(FIRST_KEY, LAST_KEY);

    private static Long boxed(OptionalLong result) {
        return result.isPresent() ? result.getAsLong() : null;
    }

    /**
     * The function of {@code computeIfPresent}: the value after the given one, "1" after "3".
     */
    static String following(String value) {
        return String.valueOf(Integer.parseInt(value) % 3 + 1);
    }

    @Operation
    public String put(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.put(key, String.valueOf(value));
    }

    @Operation
    public String remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public String getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public String viewGetOrDefault(@Param(name = "key") int key) {
        return view.getOrDefault(key, ABSENT);
    }

    @Operation
    public String viewGet(@Param(name = "key") int key) {
        return view.get(key);
    }

    @Operation
    public boolean viewContainsKey(@Param(name = "key") int key) {
        return view.containsKey(key);
    }

    @Operation
    public String viewPut(@Param(name = "inside") int key, @Param(name = "value") int value) {
        return view.put(key, String.valueOf(value));
    }

    @Operation
    public String viewPutIfAbsent(@Param(name = "inside") int key, @Param(name = "value") int value) {
        return view.putIfAbsent(key, String.valueOf(value));
    }

    @Operation
    public String viewRemove(@Param(name = "key") int key) {
        return view.remove(key);
    }

    @Operation
    public String viewReplace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return view.replace(key, String.valueOf(value));
    }

    @Operation
    public String viewComputeIfPresent(@Param(name = "key") int key) {
        return view.computeIfPresent(key, (argument, value) -> following(value));
    }

    @Operation
    public boolean viewIsEmpty() {
        return view.isEmpty();
    }

    @Operation
    public Long viewFindFirstKey() {
        return boxed(view.findFirstKey());
    }

    @Operation
    public Long viewFindLastKey() {
        return boxed(view.findLastKey());
    }

    @Operation
    public Long viewFindFloorKey(@Param(name = "key") int key) {
        return boxed(view.findFloorKey(key));
    }

    @Operation
    public Long viewFindCeilingKey(@Param(name = "key") int key) {
        return boxed(view.findCeilingKey(key));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongObjectMapView.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongObjectMapView.class)
                .check(getClass());
    }
}
