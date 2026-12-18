package org.j4work.collections.measurement.format;

import java.util.Arrays;
import java.util.List;

/**
 * The operations of the time scorecard: the name of the benchmark method, the dimension of group B it answers, which
 * families it applies to, whether it belongs, for maps and for sets, to the core set that the core operation group
 * measures, and whether it is also run at four threads. A segment of a run is a list of these, so the benchmark class,
 * the runner and the pages agree on one list ({@code TimedOperationTest} pins that every benchmark method is here and
 * every entry is a method).
 */
public enum TimedOperation {

    GET_HIT("getHit", "B1", Group.LOOKUP, Scope.MAP, Scope.MAP, true),
    GET_MISS("getMiss", "B2", Group.LOOKUP, Scope.MAP, Scope.MAP, false),
    CONTAINS_HIT("containsHit", "B1", Group.LOOKUP, Scope.BOTH, Scope.BOTH, true),
    CONTAINS_MISS("containsMiss", "B2", Group.LOOKUP, Scope.BOTH, Scope.SET, false),
    PUT_NEW_CHURN("putNewChurn", "B3, B5", Group.UPDATE, Scope.BOTH, Scope.BOTH, true),
    PUT_EXISTING("putExisting", "B4", Group.UPDATE, Scope.MAP, Scope.MAP, false),
    GROW_FROM_EMPTY("growFromEmpty", "B3, B14", Group.UPDATE, Scope.BOTH, Scope.BOTH, false),
    MIXED_90_10("mixed90To10", "C9", Group.UPDATE, Scope.BOTH, Scope.BOTH, true),
    REMOVE_RE_ADD("removeReAdd", "B5", Group.UPDATE, Scope.BOTH, Scope.NONE, false),
    REMOVE_MISSING("removeMissing", "B6", Group.UPDATE, Scope.BOTH, Scope.NONE, false),
    PUT_IF_ABSENT_HIT("putIfAbsentHit", "B7", Group.UPDATE, Scope.MAP, Scope.NONE, false),
    MERGE_HIT("mergeHit", "B7", Group.UPDATE, Scope.MAP, Scope.NONE, false),
    REPLACE_COMPARE_AND_SET("replaceCas", "B8", Group.UPDATE, Scope.MAP, Scope.NONE, false),
    CLEAR_REFILL("clearRefill", "B11", Group.UPDATE, Scope.BOTH, Scope.NONE, false),
    SIZE("size", "B9", Group.STRUCTURE, Scope.BOTH, Scope.BOTH, false),
    IS_EMPTY("isEmpty", "B10", Group.STRUCTURE, Scope.BOTH, Scope.BOTH, false),
    ITERATE_KEYS("iterateKeys", "B12", Group.STRUCTURE, Scope.BOTH, Scope.BOTH, false),
    ITERATE_ENTRIES("iterateEntries", "B13", Group.STRUCTURE, Scope.MAP, Scope.NONE, false),
    ITERATE_VALUES("iterateValues", "B13", Group.STRUCTURE, Scope.MAP, Scope.NONE, false),
    SNAPSHOT("snapshot", "B18", Group.STRUCTURE, Scope.MAP, Scope.MAP, false),
    SNAPSHOT_ITERATE("snapshotIterate", "B18", Group.STRUCTURE, Scope.MAP, Scope.MAP, false),
    CHAIN_ONLY("chainOnly", "floor", Group.LOOKUP, Scope.BOTH, Scope.BOTH, false);

    /**
     * The question a page asks of the operation: the unit of a segment of the run.
     */
    public enum Group {
        LOOKUP("lookup"),
        UPDATE("update"),
        STRUCTURE("structure"),
        /**
         * The tail-latency scenarios of {@link TailScenario}; no JMH method belongs to it.
         */
        TAIL("tail");

        private final String id;

        Group(String id) {
            this.id = id;
        }

        /**
         * The word in a segment id.
         */
        public String id() {
            return id;
        }
    }

    /**
     * A set of families: where an operation is defined, and where it belongs to the core operation group.
     */
    public enum Scope {
        NONE,
        MAP,
        SET,
        BOTH;

        boolean covers(String family) {
            return this == BOTH || (this == MAP && "map".equals(family)) || (this == SET && "set".equals(family));
        }
    }

    private final String method;
    private final String dimension;
    private final Group group;
    private final Scope applies;
    private final Scope core;
    private final boolean atFourThreads;

    TimedOperation(String method, String dimension, Group group, Scope applies, Scope core,
            boolean atFourThreads) {
        this.method = method;
        this.dimension = dimension;
        this.group = group;
        this.applies = applies;
        this.core = core;
        this.atFourThreads = atFourThreads;
    }

    /**
     * The name of the benchmark method of {@code TimeScorecard}.
     */
    public String method() {
        return method;
    }

    /**
     * The dimension id or ids of group B and C the operation answers.
     */
    public String dimension() {
        return dimension;
    }

    public Group group() {
        return group;
    }

    /**
     * Whether only the rows with an O(1) snapshot have the cell; the other rows have none, not a failed one.
     */
    public boolean requiresSnapshot() {
        return this == SNAPSHOT || this == SNAPSHOT_ITERATE;
    }

    /**
     * Whether the core operation group measures it for rows of the family ("map" or "set").
     */
    public boolean core(String family) {
        return core.covers(family);
    }

    /**
     * Whether thread-safe rows also run it at four threads.
     */
    public boolean atFourThreads() {
        return atFourThreads;
    }

    /**
     * Whether the operation is defined for rows of the family ("map" or "set").
     */
    public boolean appliesTo(String family) {
        return applies.covers(family);
    }

    /**
     * The operations of the core set for the family and group, in declaration order.
     */
    public static List<TimedOperation> core(String family, Group group) {
        return Arrays.stream(values())
                .filter(operation -> operation.core(family) && operation.group == group && operation.appliesTo(family))
                .toList();
    }
}
