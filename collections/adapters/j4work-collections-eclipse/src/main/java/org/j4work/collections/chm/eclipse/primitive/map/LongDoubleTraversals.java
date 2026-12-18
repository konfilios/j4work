// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.block.predicate.primitive.LongDoublePredicate;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;

/**
 * Operations over the entries of a map, written against the public {@code forEachKeyValue} of an {@code LongDoubleMap},
 * so that they need nothing of the table.
 *
 * <p>Kind: pair class. It works on the entries of a map, so on both types.
 */
class LongDoubleTraversals {

    private LongDoubleTraversals() {
    }

    /**
     * Puts into {@code target} the entries of {@code source} for which the predicate's answer is {@code accept}, and
     * returns the target. The source is read by a weakly consistent traversal, so under concurrent writes the target
     * is a mix of states, not a snapshot.
     */
    static MutableLongDoubleMap copyEntriesWhere(
            LongDoubleMap source, LongDoublePredicate predicate, boolean accept, MutableLongDoubleMap target) {
        source.forEachKeyValue((key, value) -> {
            if (predicate.accept(key, value) == accept) {
                target.put(key, value);
            }
        });
        return target;
    }
}
