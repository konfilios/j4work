package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.AbstractLongDoubleConcurrentHashMap;

/**
 * A subclass of {@link AbstractLongDoubleConcurrentHashMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideLongDoubleMap extends AbstractLongDoubleConcurrentHashMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongDoubleMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public double probe() {
        putEntry(1L, 2.5, false);
        return findEntryValue(1L, 0.0);
    }
}
