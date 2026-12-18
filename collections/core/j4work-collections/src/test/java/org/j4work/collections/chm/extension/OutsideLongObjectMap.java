package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.AbstractLongObjectConcurrentHashMap;

/**
 * A subclass of {@link AbstractLongObjectConcurrentHashMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideLongObjectMap extends AbstractLongObjectConcurrentHashMap<String> {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongObjectMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public String probe() {
        putEntry(1L, "one", false);
        return findEntryValue(1L);
    }
}
