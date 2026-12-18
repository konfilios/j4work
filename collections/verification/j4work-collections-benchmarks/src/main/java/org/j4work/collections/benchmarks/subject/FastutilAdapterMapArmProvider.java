package org.j4work.collections.benchmarks.subject;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import org.j4work.collections.chm.fastutil.FastutilInt2IntConcurrentHashMap;
import org.j4work.collections.measurement.format.UnsupportedOperations;

/**
 * Supplies three arms of the primitive-valued map comparison ({@link PrimitiveMapArm}), all built method for method
 * like the built-in {@code fastutil} arm, so that the arms do the same logical work: {@code fastutilAdapter}
 * ({@link FastutilInt2IntConcurrentHashMap}, the concurrent map behind fastutil's {@link Int2IntMap} interface),
 * {@code fastutilAdapterDirect} (the same map held by its concrete class) and {@code fastutilSynchronized}
 * (fastutil's own {@link Int2IntOpenHashMap} behind {@link Int2IntMaps#synchronize}, the thread-safe map fastutil
 * itself offers). The arms held by the interface type count with {@code mergeInt(key, 1, sum)}, the one call of the
 * interface that adds to a value, so that the adapter and the synchronized map are compared on the same call; the
 * arm held by its class counts with {@code addTo}. The operations the built-in {@code fastutil} arm leaves out
 * ({@link UnsupportedOperations#MAP}) are left out of all three: {@link #unsupportedOperations()} is that table
 * extended by the three names.
 */
public class FastutilAdapterMapArmProvider implements PrimitiveMapArmProvider {

    /**
     * The arm over the concurrent adapter held by fastutil's interface type.
     */
    public static final String FASTUTIL_ADAPTER = "fastutilAdapter";

    /**
     * The arm over the concurrent adapter held by its concrete class, so that every call is a call on a class and not
     * on an interface. It exists to tell whether the cost of {@link #FASTUTIL_ADAPTER} over the built-in
     * {@code j4work} arm is the interface call.
     */
    public static final String FASTUTIL_ADAPTER_DIRECT = "fastutilAdapterDirect";

    /**
     * The arm over fastutil's synchronized map.
     */
    public static final String FASTUTIL_SYNCHRONIZED = "fastutilSynchronized";

    private static final String BUILT_IN_FASTUTIL = "fastutil";
    private static final int ABSENT = (int) PrimitiveMapArm.ABSENT;
    private static final IntBinaryOperator SUM = Integer::sum;

    @Override
    public Map<String, IntFunction<PrimitiveMapArm>> arms() {
        return Map.of(FASTUTIL_ADAPTER, FastutilAdapterMapArmProvider::fastutilAdapter,
                FASTUTIL_ADAPTER_DIRECT, FastutilAdapterMapArmProvider::fastutilAdapterDirect,
                FASTUTIL_SYNCHRONIZED, FastutilAdapterMapArmProvider::fastutilSynchronized);
    }

    /**
     * The table of the operations an arm does not run, {@link UnsupportedOperations#MAP} with the three arms of this
     * provider added wherever the built-in {@code fastutil} arm is listed, for the paired run to skip them.
     */
    public static Map<String, Set<String>> unsupportedOperations() {
        final Map<String, Set<String>> table = new HashMap<>();
        for (final Map.Entry<String, Set<String>> operation : UnsupportedOperations.MAP.entrySet()) {
            final Set<String> arms = new HashSet<>(operation.getValue());
            if (arms.contains(BUILT_IN_FASTUTIL)) {
                arms.add(FASTUTIL_ADAPTER);
                arms.add(FASTUTIL_ADAPTER_DIRECT);
                arms.add(FASTUTIL_SYNCHRONIZED);
            }
            table.put(operation.getKey(), Set.copyOf(arms));
        }
        return Map.copyOf(table);
    }

    private static PrimitiveMapArm fastutilAdapter(int initialCapacity) {
        final FastutilInt2IntConcurrentHashMap map = new FastutilInt2IntConcurrentHashMap(initialCapacity);
        map.defaultReturnValue(ABSENT);
        return over(map);
    }

    private static PrimitiveMapArm fastutilAdapterDirect(int initialCapacity) {
        final FastutilInt2IntConcurrentHashMap map = new FastutilInt2IntConcurrentHashMap(initialCapacity);
        map.defaultReturnValue(ABSENT);
        return overAdapter(map);
    }

    private static PrimitiveMapArm fastutilSynchronized(int initialCapacity) {
        final Int2IntOpenHashMap inner = new Int2IntOpenHashMap(initialCapacity);
        inner.defaultReturnValue(ABSENT);
        return over(Int2IntMaps.synchronize(inner));
    }

    /**
     * The arm over a map held by fastutil's interface type, with the functions of the built-in {@code fastutil} arm,
     * except the counter: it is {@code mergeInt}, which the interface has and {@code addTo} it has not.
     */
    private static PrimitiveMapArm over(Int2IntMap map) {
        return new PrimitiveMapArm(
                key -> map.get((int) key),
                (key, value) -> map.put((int) key, (int) value),
                key -> map.mergeInt((int) key, 1, SUM),
                (key, value) -> {
                    final int removed = map.remove((int) key);
                    map.put((int) key, (int) value);
                    return removed;
                },
                (key, value) -> map.replace((int) key, (int) value),
                (key, expected, replacement) -> map.replace((int) key, (int) expected, (int) replacement),
                null, // compute: fastutil's compute takes boxed values only
                key -> map.mergeInt((int) key, 1, SUM), map::size, map);
    }

    /**
     * The arm of {@link #over(Int2IntMap)}, call for call, over the map held by its concrete class, except the counter,
     * which is {@code addTo}. The functions are written out again here, not shared with {@code over}, because sharing
     * them would put the interface type back.
     */
    private static PrimitiveMapArm overAdapter(FastutilInt2IntConcurrentHashMap map) {
        return new PrimitiveMapArm(
                key -> map.get((int) key),
                (key, value) -> map.put((int) key, (int) value),
                key -> map.addTo((int) key, 1) + 1,
                (key, value) -> {
                    final int removed = map.remove((int) key);
                    map.put((int) key, (int) value);
                    return removed;
                },
                (key, value) -> map.replace((int) key, (int) value),
                (key, expected, replacement) -> map.replace((int) key, (int) expected, (int) replacement),
                null, // compute: fastutil's compute takes boxed values only
                key -> map.mergeInt((int) key, 1, SUM), map::size, map);
    }
}
