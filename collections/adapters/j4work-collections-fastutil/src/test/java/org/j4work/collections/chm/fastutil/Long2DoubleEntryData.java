// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

/**
 * The entries that the tests of the Long2Double adapter fill their maps with. A key is an index, which may be
 * negative, multiplied by a large odd number that does not overflow, so that the keys fall into every range of a hash
 * table and not only into its low slots. A plain value is small and exact; a special value is, for the type double, a
 * not-a-number, a zero of either sign or an infinity, and for the type long lies beyond the range of an int.
 */
class Long2DoubleEntryData {

    /**
     * A large odd number; an index of at most 127 in magnitude times it stays inside the range of a long.
     */
    private static final long KEY_SPREAD = 36_028_797_018_963_913L;
    private static final int KEY_CENTER = 100;
    private static final double[] SPECIAL_VALUES = {Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY};

    /**
     * The key of the entry at the index, which may be anything from 0 to 200 (127 for a key of type long); the keys of
     * different indices differ.
     */
    static long keyAt(int index) {
        return (index - KEY_CENTER) * KEY_SPREAD;
    }

    /**
     * The value of the entry at the index, one that a narrower type could not hold where the value type is wider.
     */
    static double valueAt(int index) {
        return index % 4 == 0 ? SPECIAL_VALUES[index / 4 % SPECIAL_VALUES.length] : index * 3.0;
    }

    /**
     * A small exact value at the index, with no special case: equal in the adapter and in fastutil's own map under
     * every comparison.
     */
    static double plainValueAt(int index) {
        return index * 3.0;
    }

    /**
     * A value derived from a key, the same each time, for the functions that the tests hand to the maps.
     */
    static double derivedFrom(long key) {
        return plainValueAt(Math.floorMod(key, 97));
    }

    private Long2DoubleEntryData() {
    }
}
