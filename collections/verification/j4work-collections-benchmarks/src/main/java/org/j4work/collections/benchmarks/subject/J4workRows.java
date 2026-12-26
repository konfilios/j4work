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
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import java.util.List;

/**
 * The j4work rows: the readable ObjectObjectConcurrentHashMap, its viewless sibling, its key set view and
 * ObjectConcurrentHashSet, and the specialised classes of the key kinds the scorecard measures: the int and long keyed
 * maps with object, int, long and double values, and the int and long sets, and the ten primitive skip list classes
 * of the same key and value kinds. The primitive-valued maps are built with the default policy only.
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
                longSet(),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work IntIntConcurrentSkipListMap",
                        Fillers.entriesOf(IntIntConcurrentSkipListMap::new,
                                (IntIntConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntIntConcurrentSkipListMap.class,
                                IntIntConcurrentSkipListMap::clear))
                        .timedBy(IntIntMapContainer.j4workSkipList(IntIntConcurrentSkipListMap::new))),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work IntLongConcurrentSkipListMap",
                        Fillers.entriesOf(IntLongConcurrentSkipListMap::new,
                                (IntLongConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (long) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntLongConcurrentSkipListMap.class,
                                IntLongConcurrentSkipListMap::clear))
                        .timedBy(IntLongMapContainer.j4workSkipList(IntLongConcurrentSkipListMap::new))),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work IntDoubleConcurrentSkipListMap",
                        Fillers.entriesOf(IntDoubleConcurrentSkipListMap::new,
                                (IntDoubleConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (double) keys.intKey(index))))
                        .clearedBy(Fillers.clearerOf(IntDoubleConcurrentSkipListMap.class,
                                IntDoubleConcurrentSkipListMap::clear))
                        .timedBy(IntDoubleMapContainer.j4workSkipList(IntDoubleConcurrentSkipListMap::new))),
                intObjectSkipListMap(),
                intSkipListSet(),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work LongIntConcurrentSkipListMap",
                        Fillers.entriesOf(LongIntConcurrentSkipListMap::new,
                                (LongIntConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (int) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongIntConcurrentSkipListMap.class,
                                LongIntConcurrentSkipListMap::clear))
                        .timedBy(LongIntMapContainer.j4workSkipList(LongIntConcurrentSkipListMap::new))),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work LongLongConcurrentSkipListMap",
                        Fillers.entriesOf(LongLongConcurrentSkipListMap::new,
                                (LongLongConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongLongConcurrentSkipListMap.class,
                                LongLongConcurrentSkipListMap::clear))
                        .timedBy(LongLongMapContainer.j4workSkipList(LongLongConcurrentSkipListMap::new))),
                Fillers.pinningPrimaryRandomSeed(Row.of("j4work LongDoubleConcurrentSkipListMap",
                        Fillers.entriesOf(LongDoubleConcurrentSkipListMap::new,
                                (LongDoubleConcurrentSkipListMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (double) keys.longKey(index))))
                        .clearedBy(Fillers.clearerOf(LongDoubleConcurrentSkipListMap.class,
                                LongDoubleConcurrentSkipListMap::clear))
                        .timedBy(LongDoubleMapContainer.j4workSkipList(LongDoubleConcurrentSkipListMap::new))),
                longObjectSkipListMap(),
                longSkipListSet());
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

    private static Row intObjectSkipListMap() {
        return Fillers.pinningPrimaryRandomSeed(Row.of("j4work IntObjectConcurrentSkipListMap",
                keys -> {
                    final IntObjectConcurrentSkipListMap<Object> map = new IntObjectConcurrentSkipListMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.intKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((IntObjectConcurrentSkipListMap<?>) map).clear())
                .timedBy(TimedContainers.ofJ4workIntSkipListMap(IntObjectConcurrentSkipListMap::new)));
    }

    private static Row intSkipListSet() {
        return Fillers.pinningPrimaryRandomSeed(Row.of("j4work IntConcurrentSkipListSet",
                keys -> {
                    final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.intKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((IntConcurrentSkipListSet) set).clear())
                .timedBy(TimedContainers.ofJ4workIntSkipListSet(IntConcurrentSkipListSet::new)));
    }

    private static Row longObjectSkipListMap() {
        return Fillers.pinningPrimaryRandomSeed(Row.of("j4work LongObjectConcurrentSkipListMap",
                keys -> {
                    final LongObjectConcurrentSkipListMap<Object> map = new LongObjectConcurrentSkipListMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(map -> ((LongObjectConcurrentSkipListMap<?>) map).clear())
                .timedBy(TimedContainers.ofJ4workLongSkipListMap(LongObjectConcurrentSkipListMap::new)));
    }

    private static Row longSkipListSet() {
        return Fillers.pinningPrimaryRandomSeed(Row.of("j4work LongConcurrentSkipListSet",
                keys -> {
                    final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.longKey(index));
                    }
                    return set;
                })
                .clearedBy(set -> ((LongConcurrentSkipListSet) set).clear())
                .timedBy(TimedContainers.ofJ4workLongSkipListSet(LongConcurrentSkipListSet::new)));
    }
}
