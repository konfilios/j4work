// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

/**
 * The entries that the construction and serialization tests of the LongDouble adapter fill their maps with: keys and
 * values that exceed what a smaller type could hold, so that a copy or a round trip that narrows a key or a value is
 * seen. For a key of type long every third key lies beyond the range of an int; for a value of type long every other
 * value does; for a value of type double every fourth value is a NaN, a zero of either sign or an infinity.
 */
class LongDoubleEntryData {

    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;
    private static final double[] SPECIAL_VALUES = {Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY};

    /**
     * The key of the entry at the index; for a key of type long every third key lies beyond the range of an int.
     */
    static long keyAt(int index) {
        return index * 7L - 100 + (index % BEYOND_INT_ONE_IN == 0 ? BEYOND_INT : 0L);
    }

    /**
     * The value of the entry at the index; for a value of type long every other value lies beyond the range of an int,
     * and for a value of type double every fourth is a NaN, a zero or an infinity.
     */
    static double valueAt(int index) {
        return index % 4 == 0 ? SPECIAL_VALUES[index / 4 % SPECIAL_VALUES.length] : index * 3.0;
    }

    private LongDoubleEntryData() {
    }
}
