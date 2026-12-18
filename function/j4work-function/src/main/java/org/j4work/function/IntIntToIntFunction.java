// Generated; do not edit by hand.

package org.j4work.function;

import java.util.function.IntBinaryOperator;

/**
 * A function from a {@code int} key and
 * a {@code int} value to a {@code int} result.
 * This interface extends {@code IntBinaryOperator}, which has the same erased method, so a lambda typed as this
 * interface can be passed where the JDK type is expected. Unlike {@code IntBinaryOperator}, its two arguments may
 * be of different kinds: the first is a key and the second a value.
 * The two arguments are a key and a value; they are not interchangeable.
 */
@FunctionalInterface
public interface IntIntToIntFunction extends IntBinaryOperator {

    /**
     * Applies this function.
     *
     * @param key the key
     * @param value the value
     * @return the result
     */
    @Override
    int applyAsInt(int key, int value);
}
