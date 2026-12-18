package org.j4work.collections.benchmarks.subject;

/**
 * A conditional replace over primitives: replaces the value of a key by {@code replacement} when it is
 * {@code expected}, and reports whether it did (the {@code replace(key, oldValue, newValue)} of a map).
 */
@FunctionalInterface
public interface ConditionalReplace {

    /**
     * Replaces the value of the key when it is {@code expected}.
     *
     * @param key         the key
     * @param expected    the value the key must hold for the replacement to happen
     * @param replacement the new value
     * @return whether the replacement happened
     */
    boolean replace(long key, long expected, long replacement);
}
