// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * The deletion mark of the base list. It is appended behind the node that is being deleted, so that nothing can be
 * inserted behind that node afterwards; the node and its marker are unlinked together. A marker carries no mapping: its
 * {@code key} and {@code value} are not to be read.
 */
class IntIntMapMarker extends IntIntMapNode {

    /**
     * The value of the unused key field of a marker.
     */
    private static final int NO_KEY = 0;

    /**
     * The value of the unused value field.
     */
    private static final int VALUE_ABSENT = 0;

    IntIntMapMarker(@Nullable IntIntMapNode next) {
        super(NO_KEY, VALUE_ABSENT, next);
    }
}
