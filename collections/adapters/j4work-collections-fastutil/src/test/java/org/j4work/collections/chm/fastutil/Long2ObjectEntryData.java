// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

/**
 * The entries that the tests of the Long2Object adapter fill their maps with. A key is an index, which may be
 * negative, multiplied by a large odd number that does not overflow, so that the keys fall into every range of a hash
 * table and not only into its low slots; a value is a text that names its index.
 */
class Long2ObjectEntryData {

    /**
     * A large odd number; an index of at most 127 in magnitude times it stays inside the range of a long.
     */
    private static final long KEY_SPREAD = 36_028_797_018_963_913L;
    private static final int KEY_CENTER = 100;

    /**
     * The key of the entry at the index, which may be anything from 0 to 200 (127 for a key of type long); the keys of
     * different indices differ.
     */
    static long keyAt(int index) {
        return (index - KEY_CENTER) * KEY_SPREAD;
    }

    /**
     * The value of the entry at the index.
     */
    static String valueAt(int index) {
        return "value " + index;
    }

    private Long2ObjectEntryData() {
    }
}
