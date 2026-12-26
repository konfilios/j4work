// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * The deletion mark of the base list. It is appended behind the node that is being deleted, so that nothing can be
 * inserted behind that node afterwards; the node and its marker are unlinked together. A marker carries no mapping: its
 * {@code key} and {@code value} are not to be read.
 */
class LongDoubleMapMarker extends LongDoubleMapNode {

    /**
     * The value of the unused key field of a marker.
     */
    private static final long NO_KEY = 0L;

    /**
     * The value of the unused value field.
     */
    private static final double VALUE_ABSENT = 0.0d;

    LongDoubleMapMarker(@Nullable LongDoubleMapNode next) {
        super(NO_KEY, VALUE_ABSENT, next);
    }
}
