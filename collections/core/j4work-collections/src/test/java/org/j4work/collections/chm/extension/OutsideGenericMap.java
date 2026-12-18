package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.generic.map.AbstractConcurrentHashMap;

/**
 * A subclass of {@link AbstractConcurrentHashMap} written outside its package: it proves that the base can be extended
 * from a package that is not its own.
 */
public class OutsideGenericMap extends AbstractConcurrentHashMap<String, Integer> {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideGenericMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public Integer probe() {
        putEntry("one", 1, false);
        return findEntryValue("one");
    }
}
