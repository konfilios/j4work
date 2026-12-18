// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

/**
 * The elements that the construction and serialization tests of the long set adapter fill their sets with: elements
 * that exceed what a smaller type could hold, so that a copy or a round trip that narrows an element is seen.
 * Every third element lies beyond the range of an int.
 */
class LongElementData {

    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;

    private LongElementData() {
    }

    /**
     * The element at the index; the elements of different indexes differ.
     */
    static long at(int index) {
        return index * 7L - 100 + (index % BEYOND_INT_ONE_IN == 0 ? BEYOND_INT : 0L);
    }
}
