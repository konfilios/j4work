package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Vector;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * The factories of the JDK 21 baseline rows; their facts are in {@code RowMetadataCatalog}. The slot counters read the
 * table field with {@link RawFields}: the field paths are named in each call and are implementation details of JDK 21.
 */
public final class JdkRows {

    private static final String TABLE = "table";

    private JdkRows() {
    }

    /**
     * All JDK baseline rows: maps, then sets, then lists.
     */
    public static List<Row> all() {
        final List<Row> rows = new ArrayList<>();
        rows.addAll(maps());
        rows.addAll(sets());
        rows.addAll(lists());
        return rows;
    }

    private static List<Row> maps() {
        return List.of(
                Row.of("JDK HashMap", Fillers.mapOf(HashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK HashMap(1)", Fillers.mapOf(() -> new HashMap<>(1)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK LinkedHashMap", Fillers.mapOf(LinkedHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK TreeMap", Fillers.mapOf(TreeMap::new))
                        .clearedBy(Fillers.CLEAR_MAP),
                Row.of("JDK ConcurrentHashMap", Fillers.mapOf(ConcurrentHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK ConcurrentHashMap(1)", Fillers.mapOf(() -> new ConcurrentHashMap<>(1)))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK ConcurrentSkipListMap",
                        Fillers.pinningRandomSeed(Fillers.mapOf(ConcurrentSkipListMap::new)))
                        .clearedBy(Fillers.CLEAR_MAP),
                Row.of("JDK Hashtable", Fillers.mapOf(Hashtable::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                Row.of("JDK Collections.synchronizedMap(HashMap)",
                        Fillers.mapOf(() -> Collections.synchronizedMap(new HashMap<>())))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength("m", TABLE)),
                Row.of("JDK IdentityHashMap", Fillers.mapOf(IdentityHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(2, TABLE)),
                Row.of("JDK WeakHashMap", Fillers.mapOf(WeakHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength(TABLE)),
                enumMap());
    }

    private static Row enumMap() {
        return Row.of("JDK EnumMap", JdkRows::buildEnumMap)
                .clearedBy(Fillers.CLEAR_MAP).slots(SlotCounters.arrayLength("vals"));
    }

    private static Object buildEnumMap(Keys keys) {
        final Map<EnumKey, Object> map = new EnumMap<>(EnumKey.class);
        for (int index = 0; index < keys.count(); index++) {
            map.put((EnumKey) keys.key(index), keys.value(index));
        }
        return map;
    }

    private static List<Row> sets() {
        return List.of(
                Row.of("JDK HashSet", Fillers.collectionOf(HashSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)),
                Row.of("JDK HashSet(1)", Fillers.collectionOf(() -> new HashSet<>(1)))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)),
                Row.of("JDK LinkedHashSet", Fillers.collectionOf(LinkedHashSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)),
                Row.of("JDK TreeSet", Fillers.collectionOf(TreeSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION),
                Row.of("JDK ConcurrentHashMap.newKeySet()", Fillers.collectionOf(ConcurrentHashMap::newKeySet))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("map", TABLE)),
                Row.of("JDK ConcurrentSkipListSet",
                        Fillers.pinningRandomSeed(Fillers.collectionOf(ConcurrentSkipListSet::new)))
                        .clearedBy(Fillers.CLEAR_COLLECTION),
                Row.of("JDK CopyOnWriteArraySet (weak floor: 2-3 objects)",
                        Fillers.collectionOf(CopyOnWriteArraySet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("al", "array")),
                enumSet(),
                bitSet());
    }

    private static Row enumSet() {
        return Row.of("JDK EnumSet", JdkRows::buildEnumSet)
                .clearedBy(Fillers.CLEAR_COLLECTION);
    }

    private static Object buildEnumSet(Keys keys) {
        final Set<EnumKey> set = EnumSet.noneOf(EnumKey.class);
        for (int index = 0; index < keys.count(); index++) {
            set.add((EnumKey) keys.key(index));
        }
        return set;
    }

    private static Row bitSet() {
        return Row.of("JDK BitSet (dense: bit i for entry i)", JdkRows::buildBitSet)
                .clearedBy(bits -> ((BitSet) bits).clear());
    }

    private static Object buildBitSet(Keys keys) {
        final BitSet bits = new BitSet();
        for (int index = 0; index < keys.count(); index++) {
            bits.set(index);
        }
        return bits;
    }

    private static List<Row> lists() {
        return List.of(
                Row.of("JDK ArrayList", Fillers.collectionOf(ArrayList::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("elementData")),
                Row.of("JDK LinkedList", Fillers.collectionOf(LinkedList::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION),
                Row.of("JDK CopyOnWriteArrayList (weak floor: 2-3 objects)",
                        Fillers.collectionOf(CopyOnWriteArrayList::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("array")),
                Row.of("JDK Vector", Fillers.collectionOf(Vector::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION).slots(SlotCounters.arrayLength("elementData")),
                Row.of("JDK ConcurrentLinkedQueue", Fillers.collectionOf(ConcurrentLinkedQueue::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION),
                Row.of("JDK ConcurrentLinkedDeque", Fillers.collectionOf(ConcurrentLinkedDeque::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION));
    }
}
