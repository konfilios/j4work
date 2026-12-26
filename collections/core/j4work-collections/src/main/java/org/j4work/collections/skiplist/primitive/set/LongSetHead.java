// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

/**
 * The first node of the base list, which holds no element and is never deleted. Its type, and not a reserved key,
 * tells it from a node with an element, because every {@code long} is a possible element.
 */
class LongSetHead extends LongSetNode {

    /**
     * The value of the unused key field of the head.
     */
    private static final long NO_KEY = 0L;

    LongSetHead() {
        super(NO_KEY, null);
    }
}
