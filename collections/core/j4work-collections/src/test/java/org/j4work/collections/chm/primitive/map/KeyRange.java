package org.j4work.collections.chm.primitive.map;

/**
 * The key ranges of the differential tests of the primitive maps and sets, chosen to reach different paths. Public
 * because the tests of {@code chm.primitive.set} use it too.
 */
public enum KeyRange {
    /**
     * Sixty-four keys from zero: updates and removals of present keys, small tables.
     */
    SMALL,
    /**
     * Any key: growth through many resizes.
     */
    WIDE,
    /**
     * Forty keys that share one bucket: long chains, removal from the middle of a chain.
     */
    COLLIDING
}
