// Generated; do not edit by hand.

package org.j4work.function;

import org.jspecify.annotations.Nullable;

/**
 * A function from a {@code long} key and a {@code double} value to an object result, for {@code stream}: the JDK has
 * no {@code BiFunction} over two primitives, and boxing the key and the value to use one is what a primitive map
 * exists to avoid. The JDK has no supertype of this shape, so this interface has none. A map with object values uses
 * {@code LongObjectToObjectFunction} instead. The two arguments are a key and a value; they are not interchangeable.
 *
 * @param <R> the result type
 */
@FunctionalInterface
public interface LongDoubleToObjectFunction<R extends @Nullable Object> {

    /**
     * Applies this function.
     *
     * @param key the key
     * @param value the value of the key
     * @return the result
     */
    R apply(long key, double value);
}
