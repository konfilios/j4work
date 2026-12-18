package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.set.AbstractLongConcurrentHashSet;

/**
 * A subclass of {@link AbstractLongConcurrentHashSet} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideLongSet extends AbstractLongConcurrentHashSet {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongSet() {
        super();
    }

    /**
     * Calls {@code addElement} and then {@code containsElement} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public boolean probe() {
        addElement(1L);
        return containsElement(1L);
    }
}
