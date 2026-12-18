package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.AbstractLongLongConcurrentHashMap;

/**
 * A subclass of {@link AbstractLongLongConcurrentHashMap} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideLongLongMap extends AbstractLongLongConcurrentHashMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongLongMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public long probe() {
        putEntry(1L, 2L, false);
        return findEntryValue(1L, 0L);
    }
}
