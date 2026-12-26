// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

/**
 * The first node of the base list, which holds no key and is never deleted. Its type, and not a reserved key,
 * tells it from a node with a key, because every {@code long} is a possible key.
 */
class LongLongMapHead extends LongLongMapNode {

    /**
     * The value of the unused key field of the head.
     */
    private static final long NO_KEY = 0L;

    /**
     * The value of the unused value field.
     */
    private static final long VALUE_ABSENT = 0L;

    LongLongMapHead() {
        super(NO_KEY, VALUE_ABSENT, null);
    }
}
