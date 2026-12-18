// Generated; do not edit by hand.

package org.j4work.function;

/**
 * An action on a {@code int} key and
 * a {@code int} value that returns no result, for {@code forEach}: the JDK has no two-argument consumer over two
 * primitives, so this interface has no JDK supertype.
 * The two arguments are a key and a value; they are not interchangeable.
 */
@FunctionalInterface
public interface IntIntConsumer {

    /**
     * Performs this action.
     *
     * @param key the key
     * @param value the value of the key
     */
    void accept(int key, int value);
}
