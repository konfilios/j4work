package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The rule that decides which rows the time scorecard drives from several threads at once, held here and nowhere
 * else: the flag {@link RowMetadata#threadSafe()} is the one source in the main code, and this class is what the tests
 * hold it to. The libraries that publish concurrent structures (j4work, the extracted copy, JCTools, Scala) are
 * thread-safe; fastutil and Eclipse Collections document none of theirs as thread-safe; of the JDK rows exactly those
 * whose name starts with one of the concurrent or synchronised classes below are. The JDK rows are checked once more,
 * against the sentence of the class documentation, by {@code ThreadSafeRowsTest}.
 *
 * <p>Public so that the test of the incubator module, which has its own rows, can hold them to the same rule.
 */
public final class ThreadSafetyRule {

    private static final List<String> JDK_PREFIXES = List.of("ConcurrentHashMap", "ConcurrentSkipList", "Hashtable",
            "Collections.synchronizedMap", "CopyOnWrite", "Vector", "ConcurrentLinked", "Map.copyOf", "Set.copyOf");

    private ThreadSafetyRule() {
    }

    /**
     * Whether the rule says this row is thread-safe. A switch expression over every implementation: a new
     * implementation does not compile until the rule says what it publishes.
     */
    public static boolean expected(RowMetadata row) {
        return switch (row.implementation()) {
            case J4WORK, EXTRACTED, JCTOOLS, SCALA -> true;
            case JDK -> JDK_PREFIXES.stream().anyMatch(row.name()::startsWith);
            case ECLIPSE, FASTUTIL, FLOOR -> false;
        };
    }

    /**
     * The rows whose flag differs from the rule, one line each; empty when every row follows it.
     */
    public static List<String> differences(Collection<RowMetadata> rows) {
        final List<String> differences = new ArrayList<>();
        for (final RowMetadata row : rows) {
            if (row.threadSafe() != expected(row)) {
                differences.add(row.key() + ": the flag is " + row.threadSafe() + ", the rule says " + expected(row));
            }
        }
        return differences;
    }
}
