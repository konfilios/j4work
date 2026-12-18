package org.j4work.collections.chm.fastutil;

import org.jspecify.annotations.Nullable;

/**
 * A subclass of the object set adapter that declares no serial form of its own, which writing must refuse.
 */
public class PlainFastutilObjectSetSubclass extends FastutilObjectConcurrentHashSet<@Nullable String> {

    private static final long serialVersionUID = 1L;
}
