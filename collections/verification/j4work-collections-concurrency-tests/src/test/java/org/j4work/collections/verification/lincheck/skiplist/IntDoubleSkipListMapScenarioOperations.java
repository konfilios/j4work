package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalDouble;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;

/**
 * The operations of the fixed Lincheck scenarios of the primitive int to double skip list map. A poll returns the pair
 * as the text {@code (key,value)} with the value as a double ({@code (4,1.0)}), or null if the map was empty;
 * {@code find} returns null for an absent key. The operations with NaN and zero in their names are the ones of the
 * value equality scenarios: the expected or the stored value is that constant.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:9")
@Param(name = "value", gen = IntGen.class, conf = "1:7")
public abstract class IntDoubleSkipListMapScenarioOperations {
    /**
     * The absent-value argument of {@code removeValue}; no scenario uses it as a value.
     */
    private static final double NO_VALUE = Double.NEGATIVE_INFINITY;

    private final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();

    private static String pair(int key, double value) {
        return "(" + key + "," + value + ")";
    }

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, (double) value);
    }

    @Operation
    public Double find(@Param(name = "key") int key) {
        final OptionalDouble found = map.find(key);
        return found.isPresent() ? found.getAsDouble() : null;
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public Double removeValue(@Param(name = "key") int key) {
        final double removed = map.removeOrDefault(key, NO_VALUE);
        return removed == NO_VALUE ? null : removed;
    }

    @Operation
    public boolean removeExpected(@Param(name = "key") int key, @Param(name = "value") int value) {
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
    public double merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, (double) value, Double::sum);
    }

    @Operation
    public void putNaN(@Param(name = "key") int key) {
        map.put(key, Double.NaN);
    }

    @Operation
    public void putZero(@Param(name = "key") int key) {
        map.put(key, 0.0);
    }

    @Operation
    public void putNegativeZero(@Param(name = "key") int key) {
        map.put(key, -0.0);
    }

    @Operation
    public boolean removeNaN(@Param(name = "key") int key) {
        return map.remove(key, Double.NaN);
    }

    @Operation
    public boolean removeNegativeZero(@Param(name = "key") int key) {
        return map.remove(key, -0.0);
    }

    @Operation
    public boolean replaceNaN(@Param(name = "key") int key, @Param(name = "value") int newValue) {
        return map.replace(key, Double.NaN, (double) newValue);
    }

    @Operation
    public boolean replaceZero(@Param(name = "key") int key, @Param(name = "value") int newValue) {
        return map.replace(key, 0.0, (double) newValue);
    }

    @Operation
    public boolean replaceNegativeZero(@Param(name = "key") int key, @Param(name = "value") int newValue) {
        return map.replace(key, -0.0, (double) newValue);
    }

    @Operation
    public String pollFirst() {
        final int[] takenKey = new int[1];
        final double[] takenValue = new double[1];
        final boolean polled = map.pollFirst((key, value) -> {
            takenKey[0] = key;
            takenValue[0] = value;
        });
        return polled ? pair(takenKey[0], takenValue[0]) : null;
    }

    @Operation
    public String pollLast() {
        final int[] takenKey = new int[1];
        final double[] takenValue = new double[1];
        final boolean polled = map.pollLast((key, value) -> {
            takenKey[0] = key;
            takenValue[0] = value;
        });
        return polled ? pair(takenKey[0], takenValue[0]) : null;
    }
}
