package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;

/**
 * A plain subclass of {@link LongConcurrentHashSet} that declares no {@code writeReplace} and so has no serial form:
 * writing it to a stream must fail with a {@code NotSerializableException} that names this class.
 */
public class PlainLongConcurrentHashSetSubclass extends LongConcurrentHashSet {

    private static final long serialVersionUID = 1L;
}
