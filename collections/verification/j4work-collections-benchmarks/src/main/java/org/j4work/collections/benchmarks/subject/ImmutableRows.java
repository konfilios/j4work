package org.j4work.collections.benchmarks.subject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The JDK's immutable copies: built once from the keys, never written again (profile P6, write once).
 */
public final class ImmutableRows {

    private ImmutableRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("JDK Map.copyOf (immutable)", ImmutableRows::copyOfMap),
                Row.of("JDK Set.copyOf (immutable)", ImmutableRows::copyOfSet));
    }

    private static Object copyOfMap(Keys keys) {
        final Map<Object, Object> source = new HashMap<>();
        for (int index = 0; index < keys.count(); index++) {
            source.put(keys.key(index), keys.value(index));
        }
        return Map.copyOf(source);
    }

    private static Object copyOfSet(Keys keys) {
        final Set<Object> source = new HashSet<>();
        for (int index = 0; index < keys.count(); index++) {
            source.add(keys.key(index));
        }
        return Set.copyOf(source);
    }
}
