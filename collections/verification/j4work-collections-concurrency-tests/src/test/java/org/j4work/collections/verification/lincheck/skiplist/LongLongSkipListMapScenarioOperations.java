package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;

/**
 * The operations of the fixed Lincheck scenarios of the primitive long to long skip list map. A poll returns the pair
 * as the text {@code (key,value)}, or null if the map was empty; {@code find} returns null for an absent key.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:9")
@Param(name = "value", gen = IntGen.class, conf = "1:7")
public abstract class LongLongSkipListMapScenarioOperations {
    /**
     * The absent-value argument of {@code removeValue}; no scenario uses it as a value.
     */
    private static final long NO_VALUE = Long.MIN_VALUE;

    private final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();

    private static String pair(long[] taken) {
        return "(" + taken[0] + "," + taken[1] + ")";
    }

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public Long find(@Param(name = "key") int key) {
        final OptionalLong found = map.find(key);
        return found.isPresent() ? found.getAsLong() : null;
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public Long removeValue(@Param(name = "key") int key) {
        final long removed = map.removeOrDefault(key, NO_VALUE);
        return removed == NO_VALUE ? null : removed;
    }

    @Operation
    public boolean removeExpected(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, value);
    }

    @Operation
    public boolean replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, value);
    }

    @Operation
    public boolean replaceExpected(@Param(name = "key") int key, @Param(name = "value") int oldValue,
            @Param(name = "value") int newValue) {
        return map.replace(key, oldValue, newValue);
    }

    @Operation
    public long addAndGet(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addAndGet(key, delta);
    }

    @Operation
    public long merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, Long::sum);
    }

    @Operation
    public String pollFirst() {
        final long[] taken = new long[2];
        final boolean polled = map.pollFirst((key, value) -> {
            taken[0] = key;
            taken[1] = value;
        });
        return polled ? pair(taken) : null;
    }

    @Operation
    public String pollLast() {
        final long[] taken = new long[2];
        final boolean polled = map.pollLast((key, value) -> {
            taken[0] = key;
            taken[1] = value;
        });
        return polled ? pair(taken) : null;
    }
}
