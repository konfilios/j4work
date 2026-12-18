package org.j4work.collections.measurement.format;

import java.util.Map;
import java.util.Set;

/**
 * The operations that an arm of a paired run does not run because its library does not have them. The paired run
 * skips these operations and the results page shows them as not measured, so the one table is read here by both.
 */
public final class UnsupportedOperations {

    /**
     * The map operations an arm does not run because its library has no such operation with the same meaning and no
     * unboxed method for it: Eclipse's {@code IntIntHashMap} has no replace and no merge, fastutil's
     * {@code Int2IntOpenHashMap} has compute only over boxed values, and JCTools' {@code NonBlockingHashMapLong}
     * compares the expected value of {@code replace(key, expected, new)} by identity, so a boxed expected value does
     * not match the stored box and the call reports false. The key is the operation, the value the arms that do not
     * run it.
     */
    public static final Map<String, Set<String>> MAP = Map.of(
            "replace", Set.of("eclipse"), "replaceIfEqual", Set.of("eclipse", "jctoolsLong"),
            "compute", Set.of("fastutil"), "merge", Set.of("eclipse"));

    private UnsupportedOperations() {
    }
}
