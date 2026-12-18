// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.outside;

import org.eclipse.collections.api.LongIterable;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;

/**
 * A subclass of the long set adapter in a package of its own, as a user of the library writes one: it can reach only
 * what is public or protected, it declares every constructor that it wants, and it declares no serial form, so that
 * writing it must be refused. It overrides nothing.
 */
public class OutsideEclipseLongSetSubclass extends EclipseLongConcurrentHashSet {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty set.
     */
    public OutsideEclipseLongSetSubclass() {
        super();
    }

    /**
     * Creates an empty set for about the given number of elements.
     */
    public OutsideEclipseLongSetSubclass(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set with the given table policy.
     */
    public OutsideEclipseLongSetSubclass(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a set with the elements of the iterable.
     */
    public OutsideEclipseLongSetSubclass(LongIterable elements) {
        super(elements);
    }
}
