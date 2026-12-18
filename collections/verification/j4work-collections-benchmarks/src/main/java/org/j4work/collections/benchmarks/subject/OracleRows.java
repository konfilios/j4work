package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.reference.chm.ConcurrentHashMap;
import java.util.List;

/**
 * The extracted ConcurrentHashMap, the permanent reference oracle of the j4work map.
 */
public final class OracleRows {

    private static final String TABLE = "table";

    private OracleRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("extracted ConcurrentHashMap", Fillers.mapOf(ConcurrentHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("extracted ConcurrentHashMap.newKeySet()", Fillers.collectionOf(ConcurrentHashMap::newKeySet))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)));
    }
}
