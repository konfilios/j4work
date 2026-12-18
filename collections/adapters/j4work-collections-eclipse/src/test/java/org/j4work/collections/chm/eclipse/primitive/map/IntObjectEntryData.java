// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * The entries that the construction and serialization tests of the Int-object adapter fill their maps with: keys
 * that exceed what a smaller type could hold, so that a copy or a round trip that narrows a key is seen, and strings
 * as values with a null in one entry out of {@value #NULL_ONE_IN}, so that a copy or a round trip that loses a null or
 * turns it into something else is seen. For a key of type long every third key lies beyond the range of an int.
 */
class IntObjectEntryData {

    /**
     * Every entry whose index is divisible by this number holds a null.
     */
    static final int NULL_ONE_IN = 6;


    /**
     * The key of the entry at the index; for a key of type long every third key lies beyond the range of an int.
     */
    static int keyAt(int index) {
        return index * 7 - 100;
    }

    /**
     * The value of the entry at the index: null for every sixth entry, else a string that names the index.
     */
    @Nullable
    static String valueAt(int index) {
        return index % NULL_ONE_IN == 0 ? null : "value-" + index;
    }

    private IntObjectEntryData() {
    }
}
