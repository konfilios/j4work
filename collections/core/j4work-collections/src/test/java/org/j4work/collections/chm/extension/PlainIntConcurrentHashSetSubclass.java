package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;

/**
 * A plain subclass of {@link IntConcurrentHashSet} that declares no {@code writeReplace} and so has no serial form:
 * writing it to a stream must fail with a {@code NotSerializableException} that names this class.
 */
public class PlainIntConcurrentHashSetSubclass extends IntConcurrentHashSet {

    private static final long serialVersionUID = 1L;
}
