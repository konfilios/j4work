package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The share of the nodes that have an index tower is one in eight, as the skip list is built.
 *
 * <p>How the count measures it: the keys are 0, 2, 4, ... and a search for {@code key + 1} ends, on the lowest index
 * level, at the node of the greatest index whose key is less than {@code key + 1}, or at the head of the list if there
 * is none. A node with a tower is the greatest such node for the search of its own key plus one, so every node with a
 * tower is returned by at least one search; a node without a tower has no index, so no search returns it. The distinct
 * results are therefore the nodes with a tower, plus the head if some search returned it, which the count leaves out.
 * Nothing is removed, so no index of a deleted node can be in the way.
 */
class TowerShareTest {

    private static final int KEYS = 100_000;

    private static final long KEY_STEP = 2L;

    private static final long VALUE = 1L;

    private static final double LOWEST_SHARE = 0.115;

    private static final double HIGHEST_SHARE = 0.135;

    @Test
    void aboutOneNodeInEightHasATower() {
        final LongLongConcurrentSkipListMap structure = new LongLongConcurrentSkipListMap();
        for (int index = 0; index < KEYS; index++) {
            final long key = index * KEY_STEP;
            structure.put(key, VALUE);
        }
        final Set<LongLongMapNode> withTower = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int index = 0; index < KEYS; index++) {
            final LongLongMapNode found = structure.findPredecessor(index * KEY_STEP + 1L);
            assertTrue(found != null, "the structure has been updated, so a predecessor exists");
            if (!(found instanceof LongLongMapHead)) {
                withTower.add(found);
            }
        }
        final double share = (double) withTower.size() / KEYS;
        assertTrue(share > LOWEST_SHARE && share < HIGHEST_SHARE, "share of nodes with a tower: " + share);
        assertEquals(KEYS, structure.size());
    }
}
