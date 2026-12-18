// Generated; do not edit by hand.

package org.j4work.function;

import org.jspecify.annotations.Nullable;

/**
 * An action on a {@code long} key and
 * an object value that returns no result, for {@code forEach}: the JDK has no {@code BiConsumer} over a primitive and
 * an object. The JDK's {@code ObjLongConsumer} takes its two arguments the other way round, the object first, so it
 * cannot stand in for this interface, and this one has no JDK supertype.
 * The two arguments are a key and a value; they are not interchangeable.
 *
 * @param <V> the value type
 */
@FunctionalInterface
public interface LongObjectConsumer<V extends @Nullable Object> {

    /**
     * Performs this action.
     *
     * @param key the key
     * @param value the value of the key
     */
    void accept(long key, V value);
}
