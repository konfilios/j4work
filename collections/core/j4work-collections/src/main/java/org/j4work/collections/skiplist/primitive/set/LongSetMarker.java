// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import org.jspecify.annotations.Nullable;

/**
 * The deletion mark of the base list. It is appended behind the node that is being deleted, so that nothing can be
 * inserted behind that node afterwards; the node and its marker are unlinked together. A marker carries no element: its
 * {@code key} is not to be read.
 */
class LongSetMarker extends LongSetNode {

    /**
     * The value of the unused key field of a marker.
     */
    private static final long NO_KEY = 0L;

    LongSetMarker(@Nullable LongSetNode next) {
        super(NO_KEY, next);
    }
}
