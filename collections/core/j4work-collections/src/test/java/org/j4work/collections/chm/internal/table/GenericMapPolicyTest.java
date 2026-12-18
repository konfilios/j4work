package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.TableAccess;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.generic.map.MapSibling;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * Each variation point of {@link TablePolicy} changes what the map does at the line that obeys it: the treeify
 * thresholds decide when a colliding bucket is a tree, the growth load factor when the table doubles, the transfer
 * stride how a resize is shared, the untreeify threshold what a split tree bucket becomes. The map is read through the
 * protected surface of the core (the same package), with no reflection.
 */
@RunWith(Parameterized.class)
public class GenericMapPolicyTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public GenericMapPolicyTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    /**
     * A key whose hash code is given and that is comparable, so that a tree bucket orders by compareTo.
     */
    private static final class HashedKey implements Comparable<HashedKey> {
        private final int hashCode;
        private final int id;

        HashedKey(int hashCode, int id) {
            this.hashCode = hashCode;
            this.id = id;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof HashedKey that && that.id == id && that.hashCode == hashCode;
        }

        @Override
        public int compareTo(HashedKey other) {
            return Integer.compare(id, other.id);
        }
    }

    /**
     * Reads {@code sizeControl}, which belongs to the core's package and is not inherited by a layer's package.
     */
    private static int sizeControlOf(Object map) {
        return TableProbe.core(map).sizeControl;
    }

    /**
     * Every key shares one hash code, so that all of them are in one bucket.
     */
    private static HashedKey colliding(int id) {
        return new HashedKey(7, id);
    }

    /**
     * The first slot that is not empty; the test puts only into one bucket when it uses this.
     */
    private static int occupiedSlot(HashNode[] table) {
        for (int index = 0; index < table.length; index++) {
            if (TableAccess.nodeAt(table, index) != null) {
                return index;
            }
        }
        throw new AssertionError("every slot is empty");
    }

    private static HashNode soleBucket(HashNode[] table) {
        HashNode sole = null;
        for (int index = 0; index < table.length; index++) {
            final HashNode node = TableAccess.nodeAt(table, index);
            if (node != null) {
                assertNull("more than one non-empty bucket", sole);
                sole = node;
            }
        }
        assertNotNull("no non-empty bucket", sole);
        return sole;
    }

    private static int chainLength(HashNode first) {
        int length = 0;
        for (HashNode node = first; node != null; node = node.next) {
            length++;
        }
        return length;
    }

    /**
     * A map whose first table has 64 slots, so that it is long enough for any tree thresholds below.
     */
    private ConcurrentMap<HashedKey, Integer> mapOf64Slots(TablePolicy policy) {
        // capacity 31 at the JDK density 0.75 asks for 1 + 31 / 0.75 = 42 slots, which is rounded up to 64
        return sibling.create(31, 0.75f, 1, policy);
    }

    // ---- the policy is kept ----

    @Test
    public void theMapKeepsThePolicyItWasBuiltWith() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        assertSame(policy, TableProbe.policy(sibling.<String, String>create(policy)));
        assertSame(policy, TableProbe.policy(sibling.<String, String>create(10, 0.75f, 1, policy)));
        assertSame(TablePolicy.DEFAULT, TableProbe.policy(sibling.<String, String>create()));
        assertSame(TablePolicy.DEFAULT, TableProbe.policy(sibling.<String, String>create(10)));
        assertSame(TablePolicy.DEFAULT, TableProbe.policy(sibling.<String, String>create(10, 0.75f, 1)));
        assertSame(TablePolicy.DEFAULT, TableProbe.policy(sibling.<String, String>create(Map.of("a", "b"))));
    }

    @Test
    public void theCapacityAndPolicyConstructorHoldsThePolicyAndRefusesWhatTheOthersRefuse() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        assertSame(policy, TableProbe.policy(sibling.<String, String>create(0, policy)));
        assertSame(policy, TableProbe.policy(sibling.<String, String>create(10, policy)));
        assertSame(policy, TableProbe.policy(sibling.<String, String>create(Integer.MAX_VALUE, policy)));
        assertThrows(IllegalArgumentException.class, () -> sibling.<String, String>create(-1, policy));
        final NullPointerException refused =
                assertThrows(NullPointerException.class, () -> sibling.<String, String>create(1, null));
        assertEquals("policy", refused.getMessage());
    }

    @Test
    public void aMapRefusesANullPolicyAndKeepsTheOtherArgumentChecks() {
        assertThrows(NullPointerException.class, () -> sibling.<String, String>create((TablePolicy) null));
        assertThrows(NullPointerException.class,
                () -> sibling.<String, String>create(1, 0.75f, 1, null));
        final TablePolicy policy = TablePolicy.DEFAULT;
        assertThrows(IllegalArgumentException.class, () -> sibling.<String, String>create(-1, 0.75f, 1, policy));
        assertThrows(IllegalArgumentException.class, () -> sibling.<String, String>create(1, 0.0f, 1, policy));
        assertThrows(IllegalArgumentException.class, () -> sibling.<String, String>create(1, 0.75f, 0, policy));
    }

    @Test
    public void theLoadFactorOfTheConstructorSizesTheFirstTableAndTheGrowthLoadFactorDoesNot() {
        final ConcurrentMap<Integer, Integer> withDefault = sibling.create(100, 0.75f, 1);
        final ConcurrentMap<Integer, Integer> withPolicy = sibling.create(100, 0.75f, 1,
                TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f));
        assertEquals("the first table is sized by the constructor's load factor alone", sizeControlOf(withDefault),
                sizeControlOf(withPolicy));
        withDefault.put(1, 1);
        withPolicy.put(1, 1);
        assertEquals(256, TableProbe.table(withDefault).length);
        assertEquals(256, TableProbe.table(withPolicy).length);
        assertEquals(192, sizeControlOf(withDefault));
        assertEquals("the threshold is the growth load factor of the policy", 128, sizeControlOf(withPolicy));
    }

    // ---- the initial table length ----

    @Test
    public void aMapWithTheSmallPolicyAllocatesTwoSlotsOnTheFirstPutAndDoublesAtTheThreshold() {
        final ConcurrentMap<Integer, Integer> map = sibling.create(TablePolicy.SMALL);
        assertNull("allocated on the first insertion, not at construction", TableProbe.table(map));
        assertEquals("the pending length is the policy's", 0, sizeControlOf(map));
        map.put(1, 1);
        assertEquals(2, TableProbe.table(map).length);
        // the threshold of a two-slot table at the default growth load factor, by the function the table uses
        final int threshold = SizeControl.resizeThreshold(2, TablePolicy.SMALL.growthLoadFactor());
        assertEquals(threshold, sizeControlOf(map));
        int key = 1;
        while (TableProbe.table(map).length == 2) {
            key++;
            map.put(key, key);
            assertTrue("doubles no later than the threshold", key <= threshold);
        }
        assertEquals("the table doubled exactly when the count reached the threshold", threshold, key);
        assertEquals(4, TableProbe.table(map).length);
        for (int present = 1; present <= key; present++) {
            assertEquals(Integer.valueOf(present), map.get(present));
        }
    }

    @Test
    public void aMapWithTheSmallPolicyDoublesFromTwoWithoutLosingAMapping() {
        final ConcurrentMap<Integer, Integer> map = sibling.create(TablePolicy.SMALL);
        int previousLength = 0;
        for (int key = 1; key <= 1000; key++) {
            map.put(key, key);
            final int length = TableProbe.table(map).length;
            assertTrue("a length is a power of two", Integer.bitCount(length) == 1);
            assertTrue("only doublings: " + previousLength + " to " + length,
                    previousLength == 0 || length == previousLength || length == previousLength * 2);
            previousLength = length;
        }
        assertEquals(1000, map.size());
        assertEquals(1000, map.keySet().size());
    }

    @Test
    public void theDefaultPolicyStillAllocatesSixteenSlotsOnTheFirstPut() {
        final ConcurrentMap<Integer, Integer> map = sibling.create();
        map.put(1, 1);
        assertEquals(16, TableProbe.table(map).length);
        final ConcurrentMap<Integer, Integer> withPolicy = sibling.create(TablePolicy.DEFAULT);
        withPolicy.put(1, 1);
        assertEquals(16, TableProbe.table(withPolicy).length);
        final ConcurrentMap<Integer, Integer> copy = sibling.create(Map.of(1, 1));
        assertEquals("a copy starts from the default length before it presizes", 16, TableProbe.table(copy).length);
    }

    @Test
    public void aLongerInitialTableLengthAllocatesThatManySlots() {
        final ConcurrentMap<Integer, Integer> map = sibling.create(
                TablePolicy.DEFAULT.withInitialTableLength(64));
        map.put(1, 1);
        assertEquals(64, TableProbe.table(map).length);
        assertEquals(48, sizeControlOf(map));
    }

    @Test
    public void aRequestedCapacityWinsOverTheInitialTableLengthOfThePolicy() {
        // the capacity 100 at the density 0.75 is a 256-slot table, whatever the policy says
        final ConcurrentMap<Integer, Integer> sized =
                sibling.create(100, 0.75f, 1, TablePolicy.SMALL);
        sized.put(1, 1);
        assertEquals(256, TableProbe.table(sized).length);
        // a requested capacity of zero is a request: the constructor sizes it (two slots, by the JDK's rule) and
        // the policy's length is not used, as before the policy had the field
        final ConcurrentMap<Integer, Integer> zero = sibling.create(0, 0.75f, 1,
                TablePolicy.DEFAULT.withInitialTableLength(64));
        zero.put(1, 1);
        assertEquals(2, TableProbe.table(zero).length);
        final ConcurrentMap<Integer, Integer> zeroOfTheJdkConstructor = sibling.create(0);
        zeroOfTheJdkConstructor.put(1, 1);
        assertEquals(2, TableProbe.table(zeroOfTheJdkConstructor).length);
    }

    // ---- the tree thresholds ----

    /**
     * Twenty colliding keys in a 64-slot table stay a chain when trees never occur.
     */
    private void assertTwentyCollidingKeysStayAChain(TablePolicy policy) {
        final ConcurrentMap<HashedKey, Integer> map = mapOf64Slots(policy);
        for (int id = 1; id <= 20; id++) {
            map.put(colliding(id), id);
        }
        assertEquals("no resize: the bucket is crowded but the table is not full", 64, TableProbe.table(map).length);
        final HashNode bucket = soleBucket(TableProbe.table(map));
        assertFalse("a tree bin where trees must never occur", bucket instanceof TreeBin<?>);
        assertEquals("one chain of every key", 20, chainLength(bucket));
        assertEquals(20, map.size());
    }

    @Test
    public void withoutTreeBinsTwentyCollidingKeysStayAChain() {
        assertTwentyCollidingKeysStayAChain(TablePolicy.DEFAULT.withoutTreeBins());
    }

    @Test
    public void theDefaultPolicyMakesATreeOfTheSameTwentyKeys() {
        final ConcurrentMap<HashedKey, Integer> map = mapOf64Slots(TablePolicy.DEFAULT);
        for (int id = 1; id <= 20; id++) {
            map.put(colliding(id), id);
        }
        assertTrue("with the default policy the bucket is a tree",
                soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);
    }

    @Test
    public void lowThresholdsMakeATreeAtTheFifthCollidingKeyAndRemovalsMakeAChainAgain() {
        // untreeify below treeify, and the minimum capacity of four times the treeify threshold: the 16 of the rule
        final TablePolicy policy = TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 4, 2, 16);
        final ConcurrentMap<HashedKey, Integer> map = sibling.create(11, 0.75f, 1, policy);
        for (int id = 1; id <= policy.treeifyThreshold(); id++) {
            map.put(colliding(id), id);
            assertFalse("a chain at " + id + " keys", soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);
        }
        assertEquals("the table is exactly as long as the minimum treeify capacity",
                TableTuning.minTreeifyCapacity(policy), TableProbe.table(map).length);
        map.put(colliding(policy.treeifyThreshold() + 1), 0);
        assertTrue("a tree at the key after the threshold", soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);

        int removals = 0;
        int id = policy.treeifyThreshold() + 1;
        while (soleBucket(TableProbe.table(map)) instanceof TreeBin<?>) {
            assertNotNull(map.remove(colliding(id--)));
            removals++;
            assertTrue("a tree bin that is never untreeified", id > 0);
        }
        assertFalse(soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);
        assertEquals("every remaining key is in the chain", id, chainLength(soleBucket(TableProbe.table(map))));
        assertTrue("some removal made it a chain", removals > 0);
        // and a chain that grows past the threshold becomes a tree again
        int added = 0;
        while (!(soleBucket(TableProbe.table(map)) instanceof TreeBin<?>)) {
            map.put(colliding(100 + added), 100 + added);
            added++;
            assertTrue("a chain that never becomes a tree", added < 10);
        }
    }

    /**
     * Six keys in one bucket of a 16-slot table make a tree; a resize splits it into two halves of three. A half of
     * at most the untreeify threshold becomes a chain, a larger one stays a tree: the same keys, two policies.
     */
    private HashNode[] tableAfterSplittingASixKeyTree(int untreeifyThreshold) {
        final TablePolicy policy = TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 4, untreeifyThreshold, 16);
        final ConcurrentMap<HashedKey, Integer> map = sibling.create(11, 0.75f, 1, policy);
        // all six land in slot 5 of 16 and, with the bit worth 16, three go to slot 5 and three to slot 21 of 32
        final int[] hashCodes = {5, 5 + 32, 5 + 64, 5 + 16, 5 + 48, 5 + 80};
        int id = 0;
        for (final int hashCode : hashCodes) {
            map.put(new HashedKey(hashCode, id++), id);
        }
        assertTrue("six keys in one bucket are a tree",
                TableAccess.nodeAt(TableProbe.table(map), 5) instanceof TreeBin<?>);
        // six more keys elsewhere bring the count to the threshold of 12 and so double the table
        for (final int hashCode : new int[] {0, 1, 2, 3, 4, 6}) {
            map.put(new HashedKey(hashCode, id++), id);
        }
        assertEquals("the table doubled", 32, TableProbe.table(map).length);
        assertEquals(12, map.size());
        return TableProbe.table(map);
    }

    @Test
    public void theUntreeifyThresholdDecidesWhatASplitHalfBecomes() {
        final HashNode[] lowThreshold = tableAfterSplittingASixKeyTree(1);
        assertTrue("three nodes are above 1: a tree", TableAccess.nodeAt(lowThreshold, 5) instanceof TreeBin<?>);
        assertTrue("three nodes are above 1: a tree", TableAccess.nodeAt(lowThreshold, 21) instanceof TreeBin<?>);

        final HashNode[] highThreshold = tableAfterSplittingASixKeyTree(3);
        assertFalse("three nodes are at most 3: a chain", TableAccess.nodeAt(highThreshold, 5) instanceof TreeBin<?>);
        assertFalse("three nodes are at most 3: a chain", TableAccess.nodeAt(highThreshold, 21) instanceof TreeBin<?>);
        assertEquals(3, chainLength(TableAccess.nodeAt(highThreshold, 5)));
        assertEquals(3, chainLength(TableAccess.nodeAt(highThreshold, 21)));
    }

    // ---- the growth load factor ----

    /**
     * The number of puts after which a default-sized table has doubled, by the policy's own formula.
     */
    private static int putsUntilTheFirstDoubling(TablePolicy policy) {
        return SizeControl.resizeThreshold(16, policy.growthLoadFactor());
    }

    private void assertFirstDoublingAtPut(TablePolicy policy, int expectedPut) {
        final ConcurrentMap<Integer, Integer> map = sibling.create(policy);
        for (int key = 1; key < expectedPut; key++) {
            map.put(key, key);
            assertEquals("still 16 slots after " + key + " puts", 16, TableProbe.table(map).length);
        }
        map.put(expectedPut, expectedPut);
        assertEquals("32 slots after " + expectedPut + " puts", 32, TableProbe.table(map).length);
        assertEquals(expectedPut, map.size());
    }

    @Test
    public void aLowerGrowthLoadFactorDoublesTheTableEarlier() {
        final TablePolicy half = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        final int halfPut = putsUntilTheFirstDoubling(half);
        final int defaultPut = putsUntilTheFirstDoubling(TablePolicy.DEFAULT);
        assertTrue("0.5 doubles before 0.75 does: " + halfPut + " against " + defaultPut, halfPut < defaultPut);
        assertFirstDoublingAtPut(half, halfPut);
        assertFirstDoublingAtPut(TablePolicy.DEFAULT, defaultPut);
    }

    @Test
    public void aHigherGrowthLoadFactorDoublesTheTableLater() {
        final TablePolicy full = TablePolicy.DEFAULT.withGrowthLoadFactor(1.0f);
        assertEquals(16, putsUntilTheFirstDoubling(full));
        assertFirstDoublingAtPut(full, 16);
    }

    @Test
    public void theGrowthThresholdIsKeptAcrossTheResize() {
        final TablePolicy half = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        final ConcurrentMap<Integer, Integer> map = sibling.create(half);
        for (int key = 1; key <= 100; key++) {
            map.put(key, key);
            assertTrue("never above the policy's fill at " + key + " keys",
                    map.size() <= TableProbe.table(map).length / 2 + 1);
        }
        assertEquals("threshold of the current table", SizeControl.resizeThreshold(TableProbe.table(map).length, 0.5f),
                sizeControlOf(map));
    }

    // ---- the transfer stride ----

    @Test
    public void aResizeWithAStrideOfOneMovesEveryMapping() {
        final TablePolicy policy = TableTuning.withTransferStride(TablePolicy.DEFAULT, 1);
        // capacity 767 at the density 0.75 asks for 1,023 slots, rounded up to 1,024; the threshold is 768
        final ConcurrentMap<Integer, Integer> map = sibling.create(767, 0.75f, 1, policy);
        final Map<Integer, Integer> expected = new HashMap<>();
        for (int key = 0; key < 767; key++) {
            map.put(key, -key);
            expected.put(key, -key);
        }
        assertEquals(1_024, TableProbe.table(map).length);
        map.put(767, -767);
        expected.put(767, -767);
        assertEquals("the resize ran inside the put", 2_048, TableProbe.table(map).length);
        assertEquals(expected, map);
        assertEquals(expected.size(), map.size());
    }

    @Test
    public void threadsSharingAResizeWithAStrideOfOneLoseNothing() throws InterruptedException {
        final TablePolicy policy = TableTuning.withTransferStride(TablePolicy.DEFAULT, 1).withGrowthLoadFactor(0.5f);
        final ConcurrentMap<Integer, Integer> map = sibling.create(1, 0.75f, 1, policy);
        final int threads = 4;
        final int perThread = 5_000;
        final List<Thread> workers = new ArrayList<>();
        for (int worker = 0; worker < threads; worker++) {
            final int offset = worker * perThread;
            final Thread thread = new Thread(() -> {
                for (int key = offset; key < offset + perThread; key++) {
                    map.put(key, key);
                }
            });
            workers.add(thread);
            thread.start();
        }
        for (final Thread worker : workers) {
            worker.join();
        }
        assertEquals(threads * perThread, map.size());
        for (int key = 0; key < threads * perThread; key++) {
            assertEquals(Integer.valueOf(key), map.get(key));
        }
        // there is no assertion that the count stays below the threshold of the final table, on purpose: under
        // contention a put may skip the check of the threshold (as in the JDK), so a resize can lag the count and
        // such an assertion fails now and then whatever the policy; that the resizes ran at all is what this test needs
        assertTrue("the table grew from its first two slots", TableProbe.table(map).length > 1_024);
    }

    /**
     * The policy of the Lincheck configuration of {@code j4work-collections-concurrency-tests} (every threshold at
     * the smallest value its rules allow, on a table that starts with two slots): the six keys that test uses make
     * the table grow, so the configuration does explore resizes at its small sizes.
     */
    @Test
    public void theLincheckPolicyMakesSixKeysGrowATwoSlotTable() {
        final TablePolicy policy = TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 2, 1, 8).withGrowthLoadFactor(0.5f), 1);
        final ConcurrentMap<Integer, Integer> map = sibling.create(1, 0.75f, 1, policy);
        assertEquals("the first table, pending", 2, sizeControlOf(map));
        for (int key = 1; key <= 6; key++) {
            map.put(key, key);
        }
        assertTrue("the table grew from two slots to at least eight: " + TableProbe.table(map).length,
                TableProbe.table(map).length >= 8);
        for (int key = 1; key <= 6; key++) {
            assertEquals(Integer.valueOf(key), map.get(key));
        }
    }

    // ---- all of it together, against the JDK's map ----

    /**
     * An id's hash code: ids share a hash code with four others, so buckets fill and become trees.
     */
    private static HashedKey sharedHash(int id) {
        return new HashedKey(id % 5 + 16 * (id % 3), id);
    }

    @Test
    public void aPolicyWithLowThresholdsBehavesLikeAHashMapAndKeepsValidTrees() {
        final TablePolicy policy = TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 2, 1, 8).withGrowthLoadFactor(0.5f), 1);
        final ConcurrentMap<HashedKey, Integer> map = sibling.create(1, 0.75f, 1, policy);
        final Map<HashedKey, Integer> model = new HashMap<>();
        final Random random = new Random(5852L);
        boolean sawTree = false;
        for (int step = 0; step < 20_000; step++) {
            final HashedKey key = sharedHash(random.nextInt(300));
            final int value = random.nextInt(1_000);
            switch (random.nextInt(3)) {
                case 0 -> assertEquals(model.put(key, value), map.put(key, value));
                case 1 -> assertEquals(model.remove(key), map.remove(key));
                default -> assertEquals(model.get(key), map.get(key));
            }
            if (step % 500 == 0) {
                assertEquals(model, map);
                sawTree |= checkEveryTree(TableProbe.table(map));
            }
        }
        assertEquals(model, map);
        assertEquals(model.size(), map.size());
        assertTrue("the run never produced a tree bin", sawTree | checkEveryTree(TableProbe.table(map)));
    }

    /**
     * Checks the invariants of every tree bin of the table; returns whether there was at least one.
     */
    private static boolean checkEveryTree(HashNode[] table) {
        boolean sawTree = false;
        for (int index = 0; table != null && index < table.length; index++) {
            if (TableAccess.nodeAt(table, index) instanceof TreeBin<?> bin) {
                sawTree = true;
                assertTrue("tree invariants (links, order, colours)", TreeBin.checkInvariants(bin.root));
            }
        }
        return sawTree;
    }

    // ---- shrink on clear ----

    private static final TablePolicy SHRINKING = TablePolicy.DEFAULT.withShrinkOnClear(true);
    private static final TablePolicy SMALL_SHRINKING = TablePolicy.SMALL.withShrinkOnClear(true);

    /**
     * Puts keys until the table has grown through several doublings.
     */
    private static void growPast(ConcurrentMap<Integer, String> map, int length) {
        int key = 0;
        while (TableProbe.table(map) == null || TableProbe.table(map).length < length) {
            map.put(key, "v" + key);
            key++;
        }
    }

    private static void assertFullyUsable(ConcurrentMap<Integer, String> map, int initialLength) {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(0, TableProbe.mappingCount(map));
        assertFalse(map.keySet().iterator().hasNext());
        assertNull(map.get(1));
        assertNull(map.remove(1));
        for (int key = 0; key < 5_000; key++) {
            assertNull(map.put(key, "w" + key));
        }
        assertTrue("grows again", TableProbe.table(map).length > initialLength);
        assertEquals(5_000, map.size());
        int seen = 0;
        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            assertEquals("w" + entry.getKey(), entry.getValue());
            seen++;
        }
        assertEquals(5_000, seen);
        assertEquals("w77", map.remove(77));
        assertEquals(4_999, map.size());
    }

    @Test
    public void aClearReturnsAGrownTableToTheInitialTableLength() {
        final ConcurrentMap<Integer, String> map = sibling.create(SHRINKING);
        growPast(map, 4_096);
        map.clear();
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, TableProbe.table(map).length);
        assertEquals(SizeControl.resizeThreshold(16, 0.75f), sizeControlOf(map));
        assertFullyUsable(map, TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH);
    }

    @Test
    public void aClearWithTheSmallPolicyAndShrinkingReturnsTheTableToTwoSlots() {
        final ConcurrentMap<Integer, String> map = sibling.create(SMALL_SHRINKING);
        growPast(map, 1_024);
        map.clear();
        assertEquals(2, TableProbe.table(map).length);
        assertFullyUsable(map, 2);
    }

    @Test
    public void aClearOfAMapWithTheDefaultPolicyKeepsTheLongTable() {
        final ConcurrentMap<Integer, String> map = sibling.create();
        growPast(map, 4_096);
        final int length = TableProbe.table(map).length;
        map.clear();
        assertEquals("today's behaviour, pinned", length, TableProbe.table(map).length);
        assertTrue(map.isEmpty());
    }

    @Test
    public void aClearOfATableThatNeverGrewKeepsTheSameArray() {
        final ConcurrentMap<Integer, String> map = sibling.create(SHRINKING);
        map.put(1, "one");
        final HashNode[] first = TableProbe.table(map);
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, first.length);
        map.clear();
        assertSame("no new table is allocated at the initial length", first, TableProbe.table(map));
        assertTrue(map.isEmpty());
    }

    @Test
    public void aClearOfAMapThatWasNeverAllocatedLeavesItUnallocated() {
        final ConcurrentMap<Integer, String> map = sibling.create(SHRINKING);
        map.clear();
        assertNull(TableProbe.table(map));
        map.put(1, "one");
        assertEquals("one", map.get(1));
    }

    @Test
    public void aTableSizedByTheConstructorShrinksToTheInitialTableLengthAtTheFirstClear() {
        final ConcurrentMap<Integer, String> map = sibling.create(1_000, 0.75f, 1, SHRINKING);
        map.put(1, "one");
        assertTrue(TableProbe.table(map).length > TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH);
        map.clear();
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, TableProbe.table(map).length);
    }

    @Test
    public void aClearShrinksAfterTheTableHasShrunkAndGrownAgainSeveralTimes() {
        final ConcurrentMap<Integer, String> map = sibling.create(SMALL_SHRINKING);
        for (int round = 0; round < 6; round++) {
            growPast(map, 256);
            final int size = map.size();
            assertTrue(size > 0);
            map.clear();
            assertEquals(2, TableProbe.table(map).length);
            assertEquals(0, map.size());
            assertTrue(map.isEmpty());
        }
    }

    @Test
    public void aTreeBinIsClearedAndTheTableShrinks() {
        final ConcurrentMap<HashedKey, Integer> map = sibling.create(
                TablePolicy.DEFAULT.withShrinkOnClear(true));
        for (int id = 0; id < 4_096; id++) {
            map.put(new HashedKey(id, id), id);
        }
        for (int id = 0; id < 40; id++) {
            map.put(colliding(id), id);
        }
        boolean sawTree = false;
        for (int index = 0; index < TableProbe.table(map).length; index++) {
            sawTree |= TableAccess.nodeAt(TableProbe.table(map), index) instanceof TreeBin<?>;
        }
        assertTrue("the setup produced a tree bin", sawTree);
        map.clear();
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, TableProbe.table(map).length);
        assertTrue(map.isEmpty());
        assertNull(map.get(colliding(3)));
        map.put(colliding(3), 3);
        assertEquals(Integer.valueOf(3), map.get(colliding(3)));
        assertEquals(1, map.size());
    }
}
