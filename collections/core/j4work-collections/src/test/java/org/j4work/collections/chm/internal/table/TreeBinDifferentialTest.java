package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.TableAccess;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.generic.map.MapSibling;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * Drives tree bins (keys that all share one hash code) with random operations and compares every result
 * with {@link HashMap}, then checks the red-black properties of every tree in the table. A second test
 * has readers search a tree while a writer rebalances it.
 */
@RunWith(Parameterized.class)
public class TreeBinDifferentialTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public TreeBinDifferentialTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    /**
     * A key that collides with every other and is comparable, so the tree orders by compareTo.
     */
    private static final class ComparableKey implements Comparable<ComparableKey> {
        private final int id;

        ComparableKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 7;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof ComparableKey that && that.id == id;
        }

        @Override
        public int compareTo(ComparableKey other) {
            return Integer.compare(id, other.id);
        }
    }

    /**
     * A key that collides with every other and cannot be ordered, so the tree falls back to the tie-break.
     */
    private static final class OpaqueKey {
        private final int id;

        OpaqueKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 7;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof OpaqueKey that && that.id == id;
        }
    }

    private interface KeyFactory {
        Object key(int id);
    }

    @Test
    public void comparableCollidingKeysBehaveLikeAHashMap() {
        runRandomOperations(ComparableKey::new, 1L, 400, 60_000);
    }

    @Test
    public void opaqueCollidingKeysBehaveLikeAHashMap() {
        runRandomOperations(OpaqueKey::new, 2L, 300, 40_000);
    }

    @Test
    public void mixedKeyTypesInOneBinBehaveLikeAHashMap() {
        runRandomOperations(id -> id % 2 == 0 ? new ComparableKey(id) : new OpaqueKey(id), 3L, 300, 40_000);
    }

    private void runRandomOperations(KeyFactory keys, long seed, int keySpace, int operations) {
        Random random = new Random(seed);
        ConcurrentMap<Object, Integer> map = sibling.create();
        Map<Object, Integer> model = new HashMap<>();
        boolean sawTree = false;
        for (int step = 0; step < operations; step++) {
            Object key = keys.key(random.nextInt(keySpace));
            int value = random.nextInt();
            switch (random.nextInt(6)) {
                case 0 -> assertEquals(model.put(key, value), map.put(key, value));
                case 1 -> assertEquals(model.remove(key), map.remove(key));
                case 2 -> assertEquals(model.get(key), map.get(key));
                case 3 -> assertEquals(model.putIfAbsent(key, value), map.putIfAbsent(key, value));
                case 4 -> assertEquals(model.merge(key, value, Integer::sum), map.merge(key, value, Integer::sum));
                default -> assertEquals(
                        model.computeIfPresent(key, (k, v) -> v % 3 == 0 ? null : v + 1),
                        map.computeIfPresent(key, (k, v) -> v % 3 == 0 ? null : v + 1));
            }
            if (step % 500 == 0) {
                assertEquals(model, map);
                sawTree |= checkAllTrees(map);
            }
        }
        assertEquals(model, map);
        assertEquals(model.size(), map.size());
        sawTree |= checkAllTrees(map);
        assertTrue("the test never produced a tree bin, so it proves nothing about trees", sawTree);
    }

    /**
     * Checks every tree bin of the table; returns whether there was at least one.
     */
    private static boolean checkAllTrees(ConcurrentMap<Object, Integer> map) {
        boolean sawTree = false;
        HashNode[] table = TableProbe.table(map);
        if (table == null) {
            return false;
        }
        for (int index = 0; index < table.length; index++) {
            if (TableAccess.nodeAt(table, index) instanceof TreeBin<?> bin) {
                sawTree = true;
                assertTrue("tree invariants (links, order, colours)", TreeBin.checkInvariants(bin.root));
                assertTrue("the root is black", !bin.root.red);
                blackHeight(bin.root);
                assertNotNull(bin.first);
                assertNull(bin.first.prev);
            }
        }
        return sawTree;
    }

    /**
     * Returns the black height of the subtree; fails if a red node has a red child or heights differ.
     */
    private static int blackHeight(TreeNode<?> node) {
        if (node == null) {
            return 1;
        }
        if (node.red) {
            assertTrue("red node with a red left child", node.left == null || !node.left.red);
            assertTrue("red node with a red right child", node.right == null || !node.right.red);
        }
        int left = blackHeight(node.left);
        int right = blackHeight(node.right);
        assertEquals("black heights differ", left, right);
        return left + (node.red ? 0 : 1);
    }

    /**
     * What the tree-node Javadocs state: a bucket becomes a tree when an insertion appends to a list of
     * eight, so with the ninth colliding element, never with the eighth. (The table is presized to the minimum
     * treeify capacity, because a shorter table is resized instead of treeified.)
     */
    @Test
    public void mapBucketBecomesATreeWithTheNinthCollidingKey() {
        ConcurrentMap<Object, Integer> map =
                sibling.create(TableTuning.minTreeifyCapacity(TablePolicy.DEFAULT) * 2);
        assertTrue(TableProbe.table(map) == null
                || TableProbe.table(map).length >= TableTuning.minTreeifyCapacity(TablePolicy.DEFAULT));
        for (int id = 1; id <= TablePolicy.DEFAULT_TREEIFY_THRESHOLD; id++) {
            map.put(new ComparableKey(id), id);
            assertTrue("a list at " + id + " keys", !(soleBucket(TableProbe.table(map)) instanceof TreeBin<?>));
        }
        map.put(new ComparableKey(TablePolicy.DEFAULT_TREEIFY_THRESHOLD + 1), 0);
        assertTrue("a tree at " + (TablePolicy.DEFAULT_TREEIFY_THRESHOLD + 1) + " keys",
                soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);
    }

    /**
     * The same for the set: a tree with the ninth colliding element.
     */
    @Test
    public void setBucketBecomesATreeWithTheNinthCollidingElement() {
        ObjectConcurrentHashSet<Object> set =
                new ObjectConcurrentHashSet<>(TableTuning.minTreeifyCapacity(TablePolicy.DEFAULT) * 2);
        for (int id = 1; id <= TablePolicy.DEFAULT_TREEIFY_THRESHOLD; id++) {
            set.add(new ComparableKey(id));
            assertTrue("a list at " + id + " elements", !(soleBucket(TableProbe.table(set)) instanceof TreeBin<?>));
        }
        set.add(new ComparableKey(TablePolicy.DEFAULT_TREEIFY_THRESHOLD + 1));
        assertTrue("a tree at " + (TablePolicy.DEFAULT_TREEIFY_THRESHOLD + 1) + " elements",
                soleBucket(TableProbe.table(set)) instanceof TreeBin<?>);
    }

    /**
     * The one non-empty bucket of a table into which only colliding keys went.
     */
    private static HashNode soleBucket(HashNode[] table) {
        HashNode sole = null;
        for (int index = 0; index < table.length; index++) {
            HashNode node = TableAccess.nodeAt(table, index);
            if (node != null) {
                assertNull("more than one non-empty bucket", sole);
                sole = node;
            }
        }
        assertNotNull("no non-empty bucket", sole);
        return sole;
    }

    @Test
    public void readersFindStableKeysWhileAWriterRebalancesTheTree() throws InterruptedException {
        ConcurrentMap<Object, Integer> map = sibling.create();
        int stable = 100;
        for (int id = 0; id < stable; id++) {
            map.put(new ComparableKey(id), id);
        }
        AtomicBoolean stop = new AtomicBoolean();
        AtomicInteger failures = new AtomicInteger();
        Thread[] readers = new Thread[4];
        for (int reader = 0; reader < readers.length; reader++) {
            readers[reader] = new Thread(() -> {
                Random random = new Random();
                while (!stop.get()) {
                    int id = random.nextInt(stable);
                    Integer found = map.get(new ComparableKey(id));
                    if (found == null || found != id) {
                        failures.incrementAndGet();
                    }
                }
            });
            readers[reader].start();
        }
        Random random = new Random(4L);
        for (int round = 0; round < 200_000; round++) {
            ComparableKey churn = new ComparableKey(stable + random.nextInt(200));
            if (random.nextBoolean()) {
                map.put(churn, round);
            } else {
                map.remove(churn);
            }
        }
        stop.set(true);
        for (Thread reader : readers) {
            reader.join();
        }
        assertEquals("a reader missed a key that was never removed", 0, failures.get());
    }
}
