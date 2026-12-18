package org.j4work.collections.benchmarks.subject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.collections.api.block.function.primitive.IntToIntFunction;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap;
import org.j4work.collections.benchmarks.subject.PrimitiveMapArm;
import org.j4work.collections.benchmarks.subject.PrimitiveMapArmProvider;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.measurement.format.UnsupportedOperations;

/**
 * Supplies three arms of the primitive-valued map comparison ({@link PrimitiveMapArm}), all built method for method
 * like the built-in {@code eclipse} arm, so that the arms do the same logical work: {@code adapter}
 * ({@link EclipseIntIntConcurrentHashMap}, the concurrent map behind Eclipse's {@link MutableIntIntMap} interface),
 * {@code adapterDirect} (the same map held by its concrete class) and {@code eclipseSynchronized} (Eclipse's own map
 * wrapped by {@code asSynchronized()}, the thread-safe map Eclipse itself offers). The operations the built-in
 * {@code eclipse} arm leaves out ({@link UnsupportedOperations#MAP}) are left out of all three:
 * {@link #unsupportedOperations()} is that table extended by the three names.
 */
public class EclipseAdapterMapArmProvider implements PrimitiveMapArmProvider {

    /**
     * The arm over the concurrent adapter.
     */
    public static final String ADAPTER = "adapter";

    /**
     * The arm over the concurrent adapter held by its concrete class, so that every call is a call on a class and not
     * on an interface. It exists to tell whether the cost of {@link #ADAPTER} over the built-in {@code j4work} arm is
     * the interface call.
     */
    public static final String ADAPTER_DIRECT = "adapterDirect";

    /**
     * The arm over Eclipse's synchronized map.
     */
    public static final String ECLIPSE_SYNCHRONIZED = "eclipseSynchronized";

    private static final String BUILT_IN_ECLIPSE = "eclipse";
    private static final IntToIntFunction PLUS_ONE = value -> value + 1;

    @Override
    public Map<String, IntFunction<PrimitiveMapArm>> arms() {
        return Map.of(ADAPTER, EclipseAdapterMapArmProvider::adapter,
                ADAPTER_DIRECT, EclipseAdapterMapArmProvider::adapterDirect,
                ECLIPSE_SYNCHRONIZED, EclipseAdapterMapArmProvider::eclipseSynchronized);
    }

    /**
     * The table of the operations an arm does not run, {@link UnsupportedOperations#MAP} with the two arms of this
     * provider added wherever the built-in {@code eclipse} arm is listed, for the paired run to skip them.
     */
    public static Map<String, Set<String>> unsupportedOperations() {
        final Map<String, Set<String>> table = new HashMap<>();
        for (final Map.Entry<String, Set<String>> operation : UnsupportedOperations.MAP.entrySet()) {
            final Set<String> arms = new HashSet<>(operation.getValue());
            if (arms.contains(BUILT_IN_ECLIPSE)) {
                arms.add(ADAPTER);
                arms.add(ADAPTER_DIRECT);
                arms.add(ECLIPSE_SYNCHRONIZED);
            }
            table.put(operation.getKey(), Set.copyOf(arms));
        }
        return Map.copyOf(table);
    }

    private static PrimitiveMapArm adapter(int initialCapacity) {
        return over(new EclipseIntIntConcurrentHashMap(initialCapacity));
    }

    private static PrimitiveMapArm adapterDirect(int initialCapacity) {
        return overAdapter(new EclipseIntIntConcurrentHashMap(initialCapacity));
    }

    private static PrimitiveMapArm eclipseSynchronized(int initialCapacity) {
        return over(new IntIntHashMap(initialCapacity).asSynchronized());
    }

    /**
     * The arm over a map, with the functions of the built-in {@code eclipse} arm, except the store: it is one
     * {@code getAndPut}, the one call of the interface that puts and answers the previous value, so that the arm does
     * one write where the {@code j4work} arm does one and the ratio of the two reads the cost of the adapter.
     */
    private static PrimitiveMapArm over(MutableIntIntMap map) {
        return new PrimitiveMapArm(
                key -> map.getIfAbsent((int) key, (int) PrimitiveMapArm.ABSENT),
                (key, value) -> map.getAndPut((int) key, (int) value, (int) PrimitiveMapArm.ABSENT),
                key -> map.addToValue((int) key, 1),
                (key, value) -> {
                    final int removed = map.removeKeyIfAbsent((int) key, (int) PrimitiveMapArm.ABSENT);
                    map.getAndPut((int) key, (int) value, (int) PrimitiveMapArm.ABSENT); // the put of the fill
                    return removed;
                },
                null, // replace: Eclipse's map has no replace
                null, // replaceIfEqual: no conditional replace either
                key -> map.updateValue((int) key, (int) PrimitiveMapArm.ABSENT, PLUS_ONE),
                null, // merge: no merge
                map::size, map);
    }

    /**
     * The arm of {@link #over(MutableIntIntMap)}, call for call, over the map held by its concrete class. The
     * functions are written out again here, not shared with {@code over}, because sharing them would put the
     * interface type back.
     */
    private static PrimitiveMapArm overAdapter(EclipseIntIntConcurrentHashMap map) {
        return new PrimitiveMapArm(
                key -> map.getIfAbsent((int) key, (int) PrimitiveMapArm.ABSENT),
                (key, value) -> map.getAndPut((int) key, (int) value, (int) PrimitiveMapArm.ABSENT),
                key -> map.addToValue((int) key, 1),
                (key, value) -> {
                    final int removed = map.removeKeyIfAbsent((int) key, (int) PrimitiveMapArm.ABSENT);
                    map.getAndPut((int) key, (int) value, (int) PrimitiveMapArm.ABSENT); // the put of the fill
                    return removed;
                },
                null, // replace: Eclipse's map has no replace
                null, // replaceIfEqual: no conditional replace either
                key -> map.updateValue((int) key, (int) PrimitiveMapArm.ABSENT, PLUS_ONE),
                null, // merge: no merge
                map::size, map);
    }
}
