// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

/**
 * The entries that the tests of the Int2Object adapter fill their maps with. A key is an index, which may be
 * negative, multiplied by a large odd number that does not overflow, so that the keys fall into every range of a hash
 * table and not only into its low slots; a value is a text that names its index.
 */
class Int2ObjectEntryData {

    /**
     * A large odd number; an index of at most 200 in magnitude times it stays inside the range of an int.
     */
    private static final int KEY_SPREAD = 10_000_019;
    private static final int KEY_CENTER = 100;

    /**
     * The key of the entry at the index, which may be anything from 0 to 200 (127 for a key of type long); the keys of
     * different indices differ.
     */
    static int keyAt(int index) {
        return (index - KEY_CENTER) * KEY_SPREAD;
    }

    /**
     * The value of the entry at the index.
     */
    static String valueAt(int index) {
        return "value " + index;
    }

    private Int2ObjectEntryData() {
    }
}
