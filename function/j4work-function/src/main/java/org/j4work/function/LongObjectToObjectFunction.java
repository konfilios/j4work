// Generated; do not edit by hand.

package org.j4work.function;

import org.jspecify.annotations.Nullable;

/**
 * A function from a {@code long} key and
 * an object value to an object result: the JDK has no {@code BiFunction} over a primitive and an object, and boxing the
 * key to use one is what a primitive key exists to avoid. The JDK has no supertype of this shape, so this interface has
 * none.
 * The two arguments are a key and a value; they are not interchangeable.
 *
 * @param <V> the value type
 * @param <R> the result type
 */
@FunctionalInterface
public interface LongObjectToObjectFunction<V extends @Nullable Object, R extends @Nullable Object> {

    /**
     * Applies this function.
     *
     * @param key the key
     * @param value the value
     * @return the result
     */
    R apply(long key, V value);
}
