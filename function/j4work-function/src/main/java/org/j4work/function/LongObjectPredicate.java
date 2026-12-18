// Generated; do not edit by hand.

package org.j4work.function;

import org.jspecify.annotations.Nullable;

/**
 * A condition on a {@code long} key and
 * an object value, for {@code removeIf} and {@code forEachWhile}: the JDK has no {@code BiPredicate} over a primitive
 * and an object (a {@code BiPredicate} would box the key), so this interface has no JDK supertype.
 * The two arguments are a key and a value; they are not interchangeable.
 *
 * @param <V> the value type
 */
@FunctionalInterface
public interface LongObjectPredicate<V extends @Nullable Object> {

    /**
     * Evaluates this condition.
     *
     * @param key the key
     * @param value the value of the key
     * @return whether the key and value satisfy the condition
     */
    boolean test(long key, V value);
}
