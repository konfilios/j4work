package org.j4work.collections.benchmarks.subject;

import java.util.List;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntDoubleHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntObjectHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongDoubleHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongIntHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongLongHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;

/**
 * Eclipse Collections: the chained-in-array UnifiedMap and UnifiedSet and the primitive open-addressing ones.
 */
public final class EclipseRows {

    private static final String KEYS = "keys";
    private static final String TABLE = "table";

    private EclipseRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("Eclipse UnifiedMap", Fillers.mapOf(UnifiedMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(2, TABLE)),
                Row.of("Eclipse UnifiedSet", Fillers.collectionOf(UnifiedSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(TABLE)),
                intMap(),
                Row.of("Eclipse IntIntHashMap",
                        Fillers.entriesOf(IntIntHashMap::new,
                                (IntIntHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntIntHashMap.class, IntIntHashMap::clear))
                        .slots(SlotCounters.arrayLength(2, "keysValues"))
                        .timedBy(IntIntMapContainer.eclipse(IntIntHashMap::new)),
                Row.of("Eclipse IntLongHashMap",
                        Fillers.entriesOf(IntLongHashMap::new,
                                (IntLongHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (long) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntLongHashMap.class, IntLongHashMap::clear))
                        .slots(SlotCounters.arrayLength(KEYS))
                        .timedBy(IntLongMapContainer.eclipse(IntLongHashMap::new)),
                Row.of("Eclipse IntDoubleHashMap",
                        Fillers.entriesOf(IntDoubleHashMap::new,
                                (IntDoubleHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (double) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntDoubleHashMap.class, IntDoubleHashMap::clear))
                        .slots(SlotCounters.arrayLength(KEYS))
                        .timedBy(IntDoubleMapContainer.eclipse(IntDoubleHashMap::new)),
                intSet(),
                longMap(),
                Row.of("Eclipse LongIntHashMap",
                        Fillers.entriesOf(LongIntHashMap::new,
                                (LongIntHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (int) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongIntHashMap.class, LongIntHashMap::clear))
                        .slots(SlotCounters.arrayLength(KEYS))
                        .timedBy(LongIntMapContainer.eclipse(LongIntHashMap::new)),
                Row.of("Eclipse LongLongHashMap",
                        Fillers.entriesOf(LongLongHashMap::new,
                                (LongLongHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongLongHashMap.class, LongLongHashMap::clear))
                        .slots(SlotCounters.arrayLength(2, "keysValues"))
                        .timedBy(LongLongMapContainer.eclipse(LongLongHashMap::new)),
                Row.of("Eclipse LongDoubleHashMap",
                        Fillers.entriesOf(LongDoubleHashMap::new,
                                (LongDoubleHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (double) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongDoubleHashMap.class, LongDoubleHashMap::clear))
                        .slots(SlotCounters.arrayLength(KEYS))
                        .timedBy(LongDoubleMapContainer.eclipse(LongDoubleHashMap::new)),
                longSet());
    }

    private static Row intMap() {
        return Row.of("Eclipse IntObjectHashMap",
                keys -> {
                    final IntObjectHashMap<Object> map = new IntObjectHashMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.intKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((IntObjectHashMap<?>) map).clear())
                .slots(SlotCounters.arrayLength(KEYS))
                .timedBy(TimedContainers.ofEclipseIntMap(IntObjectHashMap::new));
    }

    private static Row intSet() {
        return Row.of("Eclipse IntHashSet",
                keys -> {
                    final IntHashSet set = new IntHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.intKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((IntHashSet) set).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofEclipseIntSet(IntHashSet::new));
    }

    private static Row longMap() {
        return Row.of("Eclipse LongObjectHashMap",
                keys -> {
                    final LongObjectHashMap<Object> map = new LongObjectHashMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((LongObjectHashMap<?>) map).clear())
                .slots(SlotCounters.arrayLength(KEYS))
                .timedBy(TimedContainers.ofEclipseLongMap(LongObjectHashMap::new));
    }

    private static Row longSet() {
        return Row.of("Eclipse LongHashSet",
                keys -> {
                    final LongHashSet set = new LongHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.longKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((LongHashSet) set).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofEclipseLongSet(LongHashSet::new));
    }
}
