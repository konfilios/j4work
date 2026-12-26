// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

/**
 * The first node of the base list, which holds no key and is never deleted. Its type, and not a reserved key,
 * tells it from a node with a key, because every {@code int} is a possible key.
 */
class IntLongMapHead extends IntLongMapNode {

    /**
     * The value of the unused key field of the head.
     */
    private static final int NO_KEY = 0;

    /**
     * The value of the unused value field.
     */
    private static final long VALUE_ABSENT = 0L;

    IntLongMapHead() {
        super(NO_KEY, VALUE_ABSENT, null);
    }
}
