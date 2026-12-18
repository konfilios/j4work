// Generated; do not edit by hand.

package org.j4work.function;

import java.util.function.LongBinaryOperator;

/**
 * A function from a {@code long} key and
 * a {@code long} value to a {@code long} result.
 * This interface extends {@code LongBinaryOperator}, which has the same erased method, so a lambda typed as this
 * interface can be passed where the JDK type is expected. Unlike {@code LongBinaryOperator}, its two arguments may
 * be of different kinds: the first is a key and the second a value.
 * The two arguments are a key and a value; they are not interchangeable.
 */
@FunctionalInterface
public interface LongLongToLongFunction extends LongBinaryOperator {

    /**
     * Applies this function.
     *
     * @param key the key
     * @param value the value
     * @return the result
     */
    @Override
    long applyAsLong(long key, long value);
}
