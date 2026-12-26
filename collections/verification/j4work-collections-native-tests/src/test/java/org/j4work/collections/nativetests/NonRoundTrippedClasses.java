package org.j4work.collections.nativetests;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The serializable classes of the library modules that the round trip does not write, each with its reason. A serial
 * form is not in this list: it is written and read through the collection that owns it, and the guard recognises it
 * by the end of its name.
 */
class NonRoundTrippedClasses {

    private static final String CHM_MAP_PACKAGE = "org.j4work.collections.chm.generic.map.";

    private static final String ABSTRACT = "abstract class, no instance of its own";

    private static final String TASK = "fork-join task of a bulk operation, never reachable by a user and never stored";

    private static final List<String> TASKS = List.of(
            "BulkTask", "ForEachEntryTask", "ForEachKeyTask", "ForEachMappingTask", "ForEachTransformedEntryTask",
            "ForEachTransformedKeyTask", "ForEachTransformedMappingTask", "ForEachTransformedValueTask",
            "ForEachValueTask", "MapReduceEntriesTask", "MapReduceEntriesToDoubleTask", "MapReduceEntriesToIntTask",
            "MapReduceEntriesToLongTask", "MapReduceKeysTask", "MapReduceKeysToDoubleTask", "MapReduceKeysToIntTask",
            "MapReduceKeysToLongTask", "MapReduceMappingsTask", "MapReduceMappingsToDoubleTask",
            "MapReduceMappingsToIntTask", "MapReduceMappingsToLongTask", "MapReduceValuesTask",
            "MapReduceValuesToDoubleTask", "MapReduceValuesToIntTask", "MapReduceValuesToLongTask",
            "ReduceEntriesTask", "ReduceKeysTask", "ReduceValuesTask", "SearchEntriesTask", "SearchKeysTask",
            "SearchMappingsTask", "SearchValuesTask");

    private NonRoundTrippedClasses() {
    }

    /**
     * Returns the binary name of each excluded class with the reason, in a fixed order.
     */
    static Map<String, String> reasons() {
        final Map<String, String> reasons = new LinkedHashMap<>();
        reasons.put(CHM_MAP_PACKAGE + "AbstractJavaUtilConcurrentHashMap", ABSTRACT);
        reasons.put(CHM_MAP_PACKAGE + "CollectionView", ABSTRACT);
        for (final String task : TASKS) {
            reasons.put(CHM_MAP_PACKAGE + task, TASK);
        }
        reasons.put("org.j4work.collections.chm.internal.table.AddStep",
                "enum of the resize protocol, never reachable by a user and never stored");
        final String outcome =
                "enum of how one attempt on the base list ended, never reachable by a user and never stored";
        reasons.put("org.j4work.collections.skiplist.primitive.set.IntSkipListOutcome", outcome);
        reasons.put("org.j4work.collections.skiplist.primitive.set.LongSkipListOutcome", outcome);
        return reasons;
    }
}
