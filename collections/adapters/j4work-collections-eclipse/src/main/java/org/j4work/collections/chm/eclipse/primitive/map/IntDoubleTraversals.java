// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.block.predicate.primitive.IntDoublePredicate;
import org.eclipse.collections.api.map.primitive.IntDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableIntDoubleMap;

/**
 * Operations over the entries of a map, written against the public {@code forEachKeyValue} of an {@code IntDoubleMap},
 * so that they need nothing of the table.
 *
 * <p>Kind: pair class. It works on the entries of a map, so on both types.
 */
class IntDoubleTraversals {

    private IntDoubleTraversals() {
    }

    /**
     * Puts into {@code target} the entries of {@code source} for which the predicate's answer is {@code accept}, and
     * returns the target. The source is read by a weakly consistent traversal, so under concurrent writes the target
     * is a mix of states, not a snapshot.
     */
    static MutableIntDoubleMap copyEntriesWhere(
            IntDoubleMap source, IntDoublePredicate predicate, boolean accept, MutableIntDoubleMap target) {
        source.forEachKeyValue((key, value) -> {
            if (predicate.accept(key, value) == accept) {
                target.put(key, value);
            }
        });
        return target;
    }
}
