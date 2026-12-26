// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

/**
 * The first node of the base list, which holds no element and is never deleted. Its type, and not a reserved key,
 * tells it from a node with an element, because every {@code int} is a possible element.
 */
class IntSetHead extends IntSetNode {

    /**
     * The value of the unused key field of the head.
     */
    private static final int NO_KEY = 0;

    IntSetHead() {
        super(NO_KEY, null);
    }
}
