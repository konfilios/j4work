// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.outside;

import org.eclipse.collections.api.IntIterable;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;

/**
 * A subclass of the int set adapter in a package of its own, as a user of the library writes one: it can reach only
 * what is public or protected, it declares every constructor that it wants, and it declares no serial form, so that
 * writing it must be refused. It overrides nothing.
 */
public class OutsideEclipseIntSetSubclass extends EclipseIntConcurrentHashSet {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty set.
     */
    public OutsideEclipseIntSetSubclass() {
        super();
    }

    /**
     * Creates an empty set for about the given number of elements.
     */
    public OutsideEclipseIntSetSubclass(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set with the given table policy.
     */
    public OutsideEclipseIntSetSubclass(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a set with the elements of the iterable.
     */
    public OutsideEclipseIntSetSubclass(IntIterable elements) {
        super(elements);
    }
}
