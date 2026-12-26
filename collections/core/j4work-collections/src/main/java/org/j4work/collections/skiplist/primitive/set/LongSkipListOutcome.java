// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

/**
 * How one attempt of a modification on the base list ended.
 */
enum LongSkipListOutcome {

    /**
     * The list was changed: the element was inserted, or removed.
     */
    CHANGED,

    /**
     * The list needed no change: the element was already present, or was not there to remove.
     */
    UNCHANGED,

    /**
     * The attempt met a node that is being deleted and must start again from a fresh predecessor.
     */
    RETRY
}
