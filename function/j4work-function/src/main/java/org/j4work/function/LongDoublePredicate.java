// Generated; do not edit by hand.

package org.j4work.function;

/**
 * A condition on a {@code long} key and
 * a {@code double} value, for {@code removeIf} and {@code forEachWhile}: the JDK has no two-argument predicate over
 * two primitives, so this interface has no JDK supertype.
 * The two arguments are a key and a value; they are not interchangeable.
 */
@FunctionalInterface
public interface LongDoublePredicate {

    /**
     * Evaluates this condition.
     *
     * @param key the key
     * @param value the value of the key
     * @return whether the key and value satisfy the condition
     */
    boolean test(long key, double value);
}
