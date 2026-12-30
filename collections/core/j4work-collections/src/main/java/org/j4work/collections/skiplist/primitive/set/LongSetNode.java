// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import org.jspecify.annotations.Nullable;

/**
 * A node of the base list of a skip list of {@code long} elements: the element and the node that follows it. A node is
 * deleted when the node after it is a marker ({@link LongSetMarker}); a set has no value to race with, so that one
 * compare-and-set on {@code next} is the moment the element is gone.
 *
 * <p>The element of a node never changes. The {@code next} field is written only by compare-and-set, through the
 * variable handle of {@code AbstractLongConcurrentSkipListSet}.
 */
class LongSetNode {

    /**
     * The element; of no meaning in a head ({@link LongSetHead}) or a marker ({@link LongSetMarker}).
     */
    final long key;

    /**
     * The node that follows this one, or null at the end of the list.
     */
    @Nullable
    LongSetNode next;

    LongSetNode(long key, @Nullable LongSetNode next) {
        this.key = key;
        this.next = next;
    }
}
