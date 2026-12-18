package org.j4work.collections.chm.generic.set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.NodeLayoutTest;
import org.j4work.collections.chm.SharedPolicyBytes;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.junit.Test;
import org.openjdk.jol.info.ClassLayout;

/**
 * The memory the shared core buys for a set: a set node is 24 bytes (header, hash, key, next) against a map node's
 * 32 under the current header (node sizes are pinned by {@link NodeLayoutTest}), an empty set is a single object of at
 * most 64 bytes, and from one element up an {@link ObjectConcurrentHashSet} is smaller than the key-set view of a
 * {@link ViewlessConcurrentHashMap} that holds the same elements.
 *
 * <p>The per-node saving of 8 bytes exists only under the current object header. Under compact headers a set node and
 * a map node are both 24 bytes (see {@link NodeLayoutTest}), so there the set saves only the key-set view objects.
 * The sizes come from the layout gate's pinned constants.
 */
public class SetFootprintTest {

    private static final long SET_NODE_BYTES = NodeLayoutTest.SET_NODE_CURRENT_BYTES;
    private static final long MAP_NODE_BYTES = NodeLayoutTest.MAP_NODE_CURRENT_BYTES;
    private static final long EMPTY_SET_LIMIT_BYTES = 64;

    @Test
    public void anEmptySetIsOneObjectOfAtMostSixtyFourBytes() {
        ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        long instance = ClassLayout.parseClass(ObjectConcurrentHashSet.class).instanceSize();
        // a policy is one per policy, shared by every table built with it, not owned by the set
        long total = SharedPolicyBytes.totalWithoutPolicy(set);
        assertTrue("instance size " + instance, instance <= EMPTY_SET_LIMIT_BYTES);
        assertEquals("an empty set owns nothing but itself", instance, total);
    }

    @Test
    public void aSetIsSmallerThanTheKeySetViewOfAMapAtEverySize() {
        for (int elements : new int[] {0, 1, 4, 16, 1000}) {
            ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
            java.util.Set<Integer> keySet = ViewlessConcurrentHashMap.newKeySet();
            for (int element = 0; element < elements; element++) {
                set.add(element);
                keySet.add(element);
            }
            long setBytes = SharedPolicyBytes.totalWithoutPolicy(set);
            long keySetBytes = SharedPolicyBytes.totalWithoutPolicy(keySet);
            assertTrue("at " + elements + " elements: set " + setBytes + " bytes, key set " + keySetBytes,
                    setBytes < keySetBytes);
            // the boxed elements are the same objects in both, so the difference is the table machinery alone
            assertTrue("at " + elements + " elements the saving is at least a node's 8 bytes each",
                    keySetBytes - setBytes >= (MAP_NODE_BYTES - SET_NODE_BYTES) * elements);
        }
    }
}
