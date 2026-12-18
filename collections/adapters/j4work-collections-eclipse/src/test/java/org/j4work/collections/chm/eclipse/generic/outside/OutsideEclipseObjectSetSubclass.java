package org.j4work.collections.chm.eclipse.generic.outside;

import java.util.Collection;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * A subclass of the generic set adapter in a package of its own, as a user of the library writes one: it can reach only
 * what is public or protected, it declares every constructor that it wants, and it declares no serial form, so that
 * writing it must be refused. It overrides nothing.
 *
 * @param <T> the type of the elements, which may be null
 */
public class OutsideEclipseObjectSetSubclass<T extends @Nullable Object> extends EclipseObjectConcurrentHashSet<T> {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty set.
     */
    public OutsideEclipseObjectSetSubclass() {
        super();
    }

    /**
     * Creates an empty set for about the given number of elements.
     */
    public OutsideEclipseObjectSetSubclass(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set with the given table policy.
     */
    public OutsideEclipseObjectSetSubclass(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a set with the elements of the collection.
     */
    public OutsideEclipseObjectSetSubclass(Collection<? extends T> elements) {
        super(elements);
    }
}
