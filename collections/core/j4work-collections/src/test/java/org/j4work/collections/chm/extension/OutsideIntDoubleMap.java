package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.AbstractIntDoubleConcurrentHashMap;

/**
 * A subclass of {@link AbstractIntDoubleConcurrentHashMap} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideIntDoubleMap extends AbstractIntDoubleConcurrentHashMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntDoubleMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public double probe() {
        putEntry(1, 2.5, false);
        return findEntryValue(1, 0.0);
    }
}
