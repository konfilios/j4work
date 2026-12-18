// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

/**
 * The elements that the construction and serialization tests of the int set adapter fill their sets with: elements
 * that exceed what a smaller type could hold, so that a copy or a round trip that narrows an element is seen.
 */
class IntElementData {


    private IntElementData() {
    }

    /**
     * The element at the index; the elements of different indexes differ.
     */
    static int at(int index) {
        return index * 7 - 100;
    }
}
