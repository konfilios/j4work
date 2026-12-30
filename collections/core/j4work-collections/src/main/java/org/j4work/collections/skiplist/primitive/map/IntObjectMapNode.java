// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * A node of the base list of a skip list from {@code int} keys to objects: the key, the value and the node that
 * follows. A node is deleted when its value is null; the node after a deleted node is then a marker
 * ({@link IntObjectMapMarker}), appended by whoever unlinks it.
 *
 * <p>The key never changes. The {@code value} is volatile and written only by compare-and-set, through the
 * variable handle of {@code AbstractIntObjectConcurrentSkipListMap}, from the value that was read: so a
 * replacement and a removal of one key can never both succeed, and no monitor is taken. The {@code next} field
 * is volatile, so that a walk of the base list never reuses a stale read; it is written only by compare-and-set,
 * through the same class.
 *
 * @param <V> the value type; a stored value is never null
 */
class IntObjectMapNode<V> {

    /**
     * The key; of no meaning in a head ({@link IntObjectMapHead}) or a marker ({@link IntObjectMapMarker}).
     */
    final int key;

    /**
     * The value of the mapping, or null if the mapping is deleted; null in a head or a marker.
     */
    @Nullable
    volatile V value;

    /**
     * The node that follows this one, or null at the end of the list.
     */
    @Nullable
    volatile IntObjectMapNode<V> next;

    IntObjectMapNode(int key, @Nullable V value, @Nullable IntObjectMapNode<V> next) {
        this.key = key;
        this.value = value;
        this.next = next;
    }
}
