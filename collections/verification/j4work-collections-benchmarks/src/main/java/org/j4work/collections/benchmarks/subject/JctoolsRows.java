package org.j4work.collections.benchmarks.subject;

import java.util.List;
import org.jctools.maps.NonBlockingHashMap;
import org.jctools.maps.NonBlockingHashMapLong;
import org.jctools.maps.NonBlockingHashSet;
import org.jctools.maps.NonBlockingSetInt;

/**
 * JCTools' non-blocking hash structures (Cliff Click's design); slot counting is not attempted for them.
 */
public final class JctoolsRows {

    private JctoolsRows() {
    }

    public static List<Row> all() {
        return List.of(
                Row.of("JCTools NonBlockingHashMap", Fillers.mapOf(NonBlockingHashMap::new))
                        .clearedBy(Fillers.CLEAR_MAP),
                Row.of("JCTools NonBlockingHashSet", Fillers.collectionOf(NonBlockingHashSet::new))
                        .clearedBy(Fillers.CLEAR_COLLECTION),
                longMap(), intSet());
    }

    private static Row longMap() {
        return Row.of("JCTools NonBlockingHashMapLong",
                keys -> {
                    final NonBlockingHashMapLong<Object> map = new NonBlockingHashMapLong<>();
                    for (int index = 0; index < keys.count(); index++) {
                        map.put(keys.longKey(index), keys.value(index));
                    }
                    return map;
                })
                .clearedBy(Fillers.CLEAR_MAP).timedBy(TimedContainers.ofJctoolsLongMap(NonBlockingHashMapLong::new));
    }

    private static Row intSet() {
        return Row.of("JCTools NonBlockingSetInt (dense bit set)",
                keys -> {
                    final NonBlockingSetInt set = new NonBlockingSetInt();
                    for (int index = 0; index < keys.count(); index++) {
                        set.add(index);
                    }
                    return set;
                })
                .clearedBy(Fillers.CLEAR_COLLECTION);
    }
}
