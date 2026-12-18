// Generated; do not edit by hand.

package org.j4work.function;

/**
 * A function from a {@code int} key and
 * a {@code double} value to a {@code double} result.
 * The JDK has no function of this shape, so this interface has no JDK supertype.
 * The two arguments are a key and a value; they are not interchangeable.
 */
@FunctionalInterface
public interface IntDoubleToDoubleFunction {

    /**
     * Applies this function.
     *
     * @param key the key
     * @param value the value
     * @return the result
     */
    double applyAsDouble(int key, double value);
}
