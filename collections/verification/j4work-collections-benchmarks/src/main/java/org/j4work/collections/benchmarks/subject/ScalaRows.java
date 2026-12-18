package org.j4work.collections.benchmarks.subject;

import java.util.List;
import scala.collection.concurrent.TrieMap;

/**
 * Scala's concurrent hash trie, used from Java through the library jar alone. A reference row of both scorecards:
 * thread-safe, lock-free, with O(1) snapshots that its own iterator, size and clear are built on. It has a map only,
 * and object keys only: it is a generic structure and boxes primitives like the other generic rows.
 */
public final class ScalaRows {

    private ScalaRows() {
    }

    public static List<Row> all() {
        return List.of(trieMap());
    }

    private static Row trieMap() {
        return Row.of("Scala TrieMap", keys -> {
            final TrieMap<Object, Object> map = new TrieMap<>();
            for (int index = 0; index < keys.count(); index++) {
                map.update(keys.key(index), keys.value(index));
            }
            return map;
        })
                .clearedBy(map -> ((TrieMap<?, ?>) map).clear()).timedBy(TimedContainers.ofTrieMap(TrieMap::new));
    }
}
