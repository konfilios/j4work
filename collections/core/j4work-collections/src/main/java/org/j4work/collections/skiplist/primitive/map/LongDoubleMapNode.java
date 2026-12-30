// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * A node of the base list of a skip list from {@code long} keys to {@code double} values: the key, the value and the
 * node that follows. A node is deleted when the node after it is a marker ({@link LongDoubleMapMarker}), and a marker
 * is appended only while holding the monitor of the node it deletes.
 *
 * <p>The key never changes. The {@code value} is volatile and written only while holding the monitor of this
 * node, by a thread that has checked under that monitor that the node is not deleted; so no write of the value
 * follows the appending of the marker, and a reader that has found the node live reads the last value of the
 * mapping, whether or not the marker arrives meanwhile. The {@code next} field is volatile, so that a walk of
 * the base list never reuses a stale read; it is written only by compare-and-set, through the variable handle of
 * {@code AbstractLongDoubleConcurrentSkipListMap}.
 */
class LongDoubleMapNode {

    /**
     * The key; of no meaning in a head ({@link LongDoubleMapHead}) or a marker ({@link LongDoubleMapMarker}).
     */
    final long key;

    /**
     * The value of the mapping; of no meaning in a head or a marker.
     */
    volatile double value;

    /**
     * The node that follows this one, or null at the end of the list.
     */
    @Nullable
    volatile LongDoubleMapNode next;

    LongDoubleMapNode(long key, double value, @Nullable LongDoubleMapNode next) {
        this.key = key;
        this.value = value;
        this.next = next;
    }
}
