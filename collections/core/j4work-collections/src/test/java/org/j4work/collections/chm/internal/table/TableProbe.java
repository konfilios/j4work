package org.j4work.collections.chm.internal.table;

import org.j4work.collections.chm.TablePolicy;

/**
 * Reads the state of the table class from a collection that is typed by what a consumer can name: the layer that the
 * two maps share is package-private in its own package, so a test of this package holds a map as a
 * {@code java.util.concurrent.ConcurrentMap} and reads the fields of its core through this class.
 */
final class TableProbe {

    private TableProbe() {
    }

    /**
     * The core of a collection that is built on it.
     */
    static ConcurrentHashTable core(Object collection) {
        return (ConcurrentHashTable) collection;
    }

    /**
     * The current table of the collection, null before the first insertion.
     */
    static HashNode[] table(Object collection) {
        return core(collection).table;
    }

    /**
     * The table policy the collection was built with.
     */
    static TablePolicy policy(Object collection) {
        return core(collection).policy;
    }

    /**
     * The number of mappings, as {@code mappingCount()} of a map says it.
     */
    static long mappingCount(Object collection) {
        return Math.max(core(collection).sumCount(), 0L);
    }
}
