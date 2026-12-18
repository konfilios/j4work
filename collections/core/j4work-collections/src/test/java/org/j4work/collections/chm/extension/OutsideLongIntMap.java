package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.AbstractLongIntConcurrentHashMap;

/**
 * A subclass of {@link AbstractLongIntConcurrentHashMap} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideLongIntMap extends AbstractLongIntConcurrentHashMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongIntMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public int probe() {
        putEntry(1L, 2, false);
        return findEntryValue(1L, 0);
    }
}
