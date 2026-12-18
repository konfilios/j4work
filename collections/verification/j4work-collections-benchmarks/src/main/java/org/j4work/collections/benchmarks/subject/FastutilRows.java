package org.j4work.collections.benchmarks.subject;

import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectArrayMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.List;

/**
 * fastutil open-addressing and array-backed rows, for the int and long keys with object, int, long and double
 * values. The array-backed structures scan linearly, so they are measured only up to MEDIUM.
 */
public final class FastutilRows {

    private static final String KEY = "key";

    private FastutilRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("fastutil Object2ObjectOpenHashMap", Fillers.mapOf(Object2ObjectOpenHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY)),
                Row.of("fastutil ObjectOpenHashSet", Fillers.collectionOf(ObjectOpenHashSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength(KEY)),
                Row.of("fastutil Object2ObjectArrayMap (linear scan)", Fillers.mapOf(Object2ObjectArrayMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength("key")),
                Row.of("fastutil ObjectArraySet (linear scan)", Fillers.collectionOf(ObjectArraySet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("a")),
                intMap(),
                Row.of("fastutil Int2IntOpenHashMap",
                        Fillers.entriesOf(Int2IntOpenHashMap::new,
                                (Int2IntOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), keys.intKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(IntIntMapContainer.fastutil(Int2IntOpenHashMap::new)),
                Row.of("fastutil Int2LongOpenHashMap",
                        Fillers.entriesOf(Int2LongOpenHashMap::new,
                                (Int2LongOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (long) keys.intKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(IntLongMapContainer.fastutil(Int2LongOpenHashMap::new)),
                Row.of("fastutil Int2DoubleOpenHashMap",
                        Fillers.entriesOf(Int2DoubleOpenHashMap::new,
                                (Int2DoubleOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.intKey(index), (double) keys.intKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(IntDoubleMapContainer.fastutil(Int2DoubleOpenHashMap::new)),
                intSet(), intArrayMap(), intArraySet(),
                longMap(),
                Row.of("fastutil Long2IntOpenHashMap",
                        Fillers.entriesOf(Long2IntOpenHashMap::new,
                                (Long2IntOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (int) keys.longKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(LongIntMapContainer.fastutil(Long2IntOpenHashMap::new)),
                Row.of("fastutil Long2LongOpenHashMap",
                        Fillers.entriesOf(Long2LongOpenHashMap::new,
                                (Long2LongOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), keys.longKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(LongLongMapContainer.fastutil(Long2LongOpenHashMap::new)),
                Row.of("fastutil Long2DoubleOpenHashMap",
                        Fillers.entriesOf(Long2DoubleOpenHashMap::new,
                                (Long2DoubleOpenHashMap map, Keys keys, int index) ->
                                        map.put(keys.longKey(index), (double) keys.longKey(index))))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY))
                        .timedBy(LongDoubleMapContainer.fastutil(Long2DoubleOpenHashMap::new)),
                longSet(), longArrayMap(), longArraySet());
    }

    private static Row intMap() {
        return Row.of("fastutil Int2ObjectOpenHashMap",
                keys -> {
                    final Int2ObjectOpenHashMap<Object> map = new Int2ObjectOpenHashMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.intKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(Fillers.CLEAR_MAP)
                .slots(SlotCounters.arrayLength(KEY))
                .timedBy(TimedContainers.ofFastutilIntMap(Int2ObjectOpenHashMap::new));
    }

    private static Row intSet() {
        return Row.of("fastutil IntOpenHashSet",
                keys -> {
                    final IntOpenHashSet set = new IntOpenHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.intKey(index));
                    }
                    return set;
                })
                .clearedBy(Fillers.CLEAR_COLLECTION)
                .slots(SlotCounters.arrayLength(KEY))
                .timedBy(TimedContainers.ofFastutilIntSet(IntOpenHashSet::new));
    }

    private static Row intArrayMap() {
        return Row.of("fastutil Int2ObjectArrayMap (linear scan)",
                keys -> {
                    final Int2ObjectArrayMap<Object> map = new Int2ObjectArrayMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.intKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY));
    }

    private static Row intArraySet() {
        return Row.of("fastutil IntArraySet (linear scan)",
                keys -> {
                    final IntArraySet set = new IntArraySet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.intKey(index));
                    }
                    return set;
                })
                .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("a"));
    }

    private static Row longMap() {
        return Row.of("fastutil Long2ObjectOpenHashMap",
                keys -> {
                    final Long2ObjectOpenHashMap<Object> map = new Long2ObjectOpenHashMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(Fillers.CLEAR_MAP)
                .slots(SlotCounters.arrayLength(KEY))
                .timedBy(TimedContainers.ofFastutilLongMap(Long2ObjectOpenHashMap::new));
    }

    private static Row longSet() {
        return Row.of("fastutil LongOpenHashSet",
                keys -> {
                    final LongOpenHashSet set = new LongOpenHashSet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.longKey(index));
                    }
                    return set;
                })
                .clearedBy(Fillers.CLEAR_COLLECTION)
                .slots(SlotCounters.arrayLength(KEY))
                .timedBy(TimedContainers.ofFastutilLongSet(LongOpenHashSet::new));
    }

    private static Row longArrayMap() {
        return Row.of("fastutil Long2ObjectArrayMap (linear scan)",
                keys -> {
                    final Long2ObjectArrayMap<Object> map = new Long2ObjectArrayMap<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(KEY));
    }

    private static Row longArraySet() {
        return Row.of("fastutil LongArraySet (linear scan)",
                keys -> {
                    final LongArraySet set = new LongArraySet();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(keys.longKey(index));
                    }
                    return set;
                })
                .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("a"));
    }
}
