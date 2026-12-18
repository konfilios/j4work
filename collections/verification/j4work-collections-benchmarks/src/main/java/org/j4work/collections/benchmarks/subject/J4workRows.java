package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import java.util.List;

/**
 * The j4work rows: the readable ObjectObjectConcurrentHashMap, its viewless sibling, its key set view and
 * ObjectConcurrentHashSet, and the specialised classes of the key kinds the scorecard measures: the int and long keyed
 * maps with object, int, long and double values, and the int and long sets. The primitive-valued maps are built with
 * the default policy only.
 */
public final class J4workRows {

    private static final String TABLE = "table";

    /**
     * The default policy with shrink on clear: the rows that show what a clear leaves behind when a table shrinks.
     */
    private static final TablePolicy SHRINKING = TablePolicy.DEFAULT.withShrinkOnClear(true);

    private J4workRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("j4work ObjectObjectConcurrentHashMap", Fillers.mapOf(ObjectObjectConcurrentHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectObjectConcurrentHashMap(1)", Fillers.mapOf(() ->
                        new ObjectObjectConcurrentHashMap<>(1)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectObjectConcurrentHashMap(SMALL)",
                        Fillers.mapOf(() -> new ObjectObjectConcurrentHashMap<>(TablePolicy.SMALL)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectObjectConcurrentHashMap(shrink-on-clear)",
                        Fillers.mapOf(() -> new ObjectObjectConcurrentHashMap<>(SHRINKING)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ViewlessConcurrentHashMap", Fillers.mapOf(ViewlessConcurrentHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ViewlessConcurrentHashMap(SMALL)",
                        Fillers.mapOf(() -> new ViewlessConcurrentHashMap<>(TablePolicy.SMALL)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ViewlessConcurrentHashMap(shrink-on-clear)",
                        Fillers.mapOf(() -> new ViewlessConcurrentHashMap<>(SHRINKING)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectObjectConcurrentHashMap.newKeySet()",
                        Fillers.collectionOf(ObjectObjectConcurrentHashMap::newKeySet))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)),
                Row.of("j4work ObjectConcurrentHashSet", Fillers.collectionOf(ObjectConcurrentHashSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectConcurrentHashSet(1)", Fillers.collectionOf(() ->
                        new ObjectConcurrentHashSet<>(1)))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectConcurrentHashSet(SMALL)",
                        Fillers.collectionOf(() -> new ObjectConcurrentHashSet<>(TablePolicy.SMALL)))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("j4work ObjectConcurrentHashSet(shrink-on-clear)",
                        Fillers.collectionOf(() -> new ObjectConcurrentHashSet<>(SHRINKING)))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(TABLE)),
                intObjectMap(TablePolicy.DEFAULT, "IntObjectConcurrentHashMap"),
                intObjectMap(TablePolicy.SMALL, "IntObjectConcurrentHashMap(SMALL)"),
                intObjectMap(SHRINKING, "IntObjectConcurrentHashMap(shrink-on-clear)"),
                Row.of("j4work IntIntConcurrentHashMap",
                        Fillers.entriesOf(IntIntConcurrentHashMap::new,
                                (IntIntConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntIntConcurrentHashMap.class, IntIntConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(IntIntMapContainer.j4work(IntIntConcurrentHashMap::new)),
                Row.of("j4work IntLongConcurrentHashMap",
                        Fillers.entriesOf(IntLongConcurrentHashMap::new,
                                (IntLongConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (long) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntLongConcurrentHashMap.class,
                                IntLongConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(IntLongMapContainer.j4work(IntLongConcurrentHashMap::new)),
                Row.of("j4work IntDoubleConcurrentHashMap",
                        Fillers.entriesOf(IntDoubleConcurrentHashMap::new,
                                (IntDoubleConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (double) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntDoubleConcurrentHashMap.class,
                                IntDoubleConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(IntDoubleMapContainer.j4work(IntDoubleConcurrentHashMap::new)),
                intSet(),
                longObjectMap(TablePolicy.DEFAULT, "LongObjectConcurrentHashMap"),
                longObjectMap(TablePolicy.SMALL, "LongObjectConcurrentHashMap(SMALL)"),
                Row.of("j4work LongIntConcurrentHashMap",
                        Fillers.entriesOf(LongIntConcurrentHashMap::new,
                                (LongIntConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (int) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongIntConcurrentHashMap.class, LongIntConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(LongIntMapContainer.j4work(LongIntConcurrentHashMap::new)),
                Row.of("j4work LongLongConcurrentHashMap",
                        Fillers.entriesOf(LongLongConcurrentHashMap::new,
                                (LongLongConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongLongConcurrentHashMap.class,
                                LongLongConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(LongLongMapContainer.j4work(LongLongConcurrentHashMap::new)),
                Row.of("j4work LongDoubleConcurrentHashMap",
                        Fillers.entriesOf(LongDoubleConcurrentHashMap::new,
                                (LongDoubleConcurrentHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (double) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongDoubleConcurrentHashMap.class,
                                LongDoubleConcurrentHashMap::clear))
                        .slots(SlotCounters.arrayLength(TABLE))
                        .timedBy(LongDoubleMapContainer.j4work(LongDoubleConcurrentHashMap::new)),
                longSet());
    }

    private static Row intObjectMap(TablePolicy policy, String name) {
        return Row.of("j4work " + name,
                keys -> {
                    final IntObjectConcurrentHashMap<Object> map = new IntObjectConcurrentHashMap<>(policy);
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.intKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((IntObjectConcurrentHashMap<?>) map).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofJ4workIntMap(() -> new IntObjectConcurrentHashMap<>(policy)));
    }

    private static Row intSet() {
        return Row.of("j4work IntConcurrentHashSet",
                keys -> {
                    final IntConcurrentHashSet set = new IntConcurrentHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.intKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((IntConcurrentHashSet) set).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofJ4workIntSet(IntConcurrentHashSet::new));
    }

    private static Row longObjectMap(TablePolicy policy, String name) {
        return Row.of("j4work " + name,
                keys -> {
                    final LongObjectConcurrentHashMap<Object> map = new LongObjectConcurrentHashMap<>(policy);
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((LongObjectConcurrentHashMap<?>) map).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofJ4workLongMap(() -> new LongObjectConcurrentHashMap<>(policy)));
    }

    private static Row longSet() {
        return Row.of("j4work LongConcurrentHashSet",
                keys -> {
                    final LongConcurrentHashSet set = new LongConcurrentHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.longKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((LongConcurrentHashSet) set).clear())
                .slots(SlotCounters.arrayLength(TABLE))
                .timedBy(TimedContainers.ofJ4workLongSet(LongConcurrentHashSet::new));
    }
}
