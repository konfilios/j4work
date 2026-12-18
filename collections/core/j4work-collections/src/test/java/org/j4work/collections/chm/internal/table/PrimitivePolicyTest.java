package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.TableAccess;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.junit.Test;

/**
 * The generated primitive maps and sets take a {@link TablePolicy} through their constructors, and use the variation
 * points that apply to them: the growth load factor (and the transfer stride, which the
 * resize reads). The tree thresholds do not apply: a primitive collection never makes a tree. One map
 * ({@link IntIntConcurrentHashMap}) and one set ({@link IntConcurrentHashSet}) stand for the ten, which are
 * generated alike.
 */
public class PrimitivePolicyTest {

    /**
     * The key that shares the hash of the others' low bits and has the high half set, to tell the mixed hash.
     */
    private static final int HIGH_BIT_KEY = (1 << 16) | 3;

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
        return sole;
    }

    private static int chainLength(HashNode first) {
        int length = 0;
        for (HashNode node = first; node != null; node = node.next) {
            length++;
        }
        return length;
    }

    // ---- the map ----

    @Test
    public void theMapKeepsThePolicyItWasBuiltWith() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        assertSame(policy, new IntIntConcurrentHashMap(policy).policy());
        assertSame(policy, new IntIntConcurrentHashMap(10, policy).policy());
        assertSame(TablePolicy.DEFAULT, new IntIntConcurrentHashMap().policy());
        assertSame(TablePolicy.DEFAULT, new IntIntConcurrentHashMap(10).policy());
        assertThrows(NullPointerException.class, () -> new IntIntConcurrentHashMap((TablePolicy) null));
        assertThrows(IllegalArgumentException.class, () -> new IntIntConcurrentHashMap(-1, policy));
    }

    @Test
    public void withoutTreeBinsTwentyCollidingKeysStayAChainInTheMap() {
        final TablePolicy policy = TablePolicy.DEFAULT.withoutTreeBins();
        // capacity 31 at the density 0.75 is 42 slots, rounded up to 64; multiples of 64 all land in slot 0
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(31, policy);
        for (int key = 0; key < 20; key++) {
            map.put(key * 64, key);
        }
        assertEquals(64, map.table.length);
        final HashNode bucket = soleBucket(map.table);
        assertFalse(bucket instanceof TreeBin<?>);
        assertEquals(20, chainLength(bucket));
        assertEquals(20, map.size());
    }

    @Test
    public void aPrimitiveMapWithTheSmallPolicyAllocatesTwoSlotsAndDefaultAllocatesSixteen() {
        final IntObjectConcurrentHashMap<String> small = new IntObjectConcurrentHashMap<>(TablePolicy.SMALL);
        small.put(1, "one");
        assertEquals(2, small.table.length);
        final IntObjectConcurrentHashMap<String> byDefault = new IntObjectConcurrentHashMap<>();
        byDefault.put(1, "one");
        assertEquals(16, byDefault.table.length);
        final IntIntConcurrentHashMap ints = new IntIntConcurrentHashMap(TablePolicy.SMALL);
        ints.put(1, 1);
        assertEquals(2, ints.table.length);
        final IntConcurrentHashSet set = new IntConcurrentHashSet(TablePolicy.SMALL);
        set.add(1);
        assertEquals(2, set.table.length);
        // a requested capacity wins
        final IntObjectConcurrentHashMap<String> sized = new IntObjectConcurrentHashMap<>(100, TablePolicy.SMALL);
        sized.put(1, "one");
        assertEquals(256, sized.table.length);
    }

    @Test
    public void theMapDoublesAtTheGrowthThresholdOfThePolicy() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        final int doublingPut = SizeControl.resizeThreshold(16, policy.growthLoadFactor());
        assertTrue(doublingPut < SizeControl.resizeThreshold(16, TablePolicy.DEFAULT.growthLoadFactor()));
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(policy);
        for (int key = 1; key < doublingPut; key++) {
            map.put(key, key);
            assertEquals(16, map.table.length);
        }
        map.put(doublingPut, doublingPut);
        assertEquals(32, map.table.length);
        for (int key = 1; key <= doublingPut; key++) {
            assertEquals(key, map.getOrDefault(key, -1));
        }
    }

    @Test
    public void theMapSpreadsAKeyByTheMixedHash() {
        final IntIntConcurrentHashMap mixed = new IntIntConcurrentHashMap();
        mixed.put(HIGH_BIT_KEY, 1);
        assertEquals("the slot the mixed hash names", 2, occupiedSlot(mixed.table));
        assertEquals(1, mixed.getOrDefault(HIGH_BIT_KEY, -1));
    }

    // ---- the set ----

    @Test
    public void theSetKeepsThePolicyItWasBuiltWith() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        assertSame(policy, new IntConcurrentHashSet(policy).policy());
        assertSame(policy, new IntConcurrentHashSet(10, policy).policy());
        assertSame(TablePolicy.DEFAULT, new IntConcurrentHashSet().policy());
        assertThrows(NullPointerException.class, () -> new IntConcurrentHashSet((TablePolicy) null));
    }

    @Test
    public void withoutTreeBinsTwentyCollidingElementsStayAChainInTheSet() {
        final TablePolicy policy = TablePolicy.DEFAULT.withoutTreeBins();
        final IntConcurrentHashSet set = new IntConcurrentHashSet(31, policy);
        for (int element = 0; element < 20; element++) {
            assertTrue(set.add(element * 64));
        }
        assertEquals(64, set.table.length);
        final HashNode bucket = soleBucket(set.table);
        assertFalse(bucket instanceof TreeBin<?>);
        assertEquals(20, chainLength(bucket));
        assertEquals(20, set.size());
    }

    @Test
    public void theSetDoublesAtTheGrowthThresholdOfThePolicy() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        final int doublingPut = SizeControl.resizeThreshold(16, policy.growthLoadFactor());
        final IntConcurrentHashSet set = new IntConcurrentHashSet(policy);
        for (int element = 1; element < doublingPut; element++) {
            set.add(element);
            assertEquals(16, set.table.length);
        }
        set.add(doublingPut);
        assertEquals(32, set.table.length);
        for (int element = 1; element <= doublingPut; element++) {
            assertTrue(set.contains(element));
        }
    }

    @Test
    public void theSetSpreadsAnElementByTheMixedHash() {
        final IntConcurrentHashSet mixed = new IntConcurrentHashSet();
        mixed.add(HIGH_BIT_KEY);
        assertEquals("the slot the mixed hash names", 2, occupiedSlot(mixed.table));
        assertTrue(mixed.contains(HIGH_BIT_KEY));
        assertTrue(mixed.remove(HIGH_BIT_KEY));
        assertFalse(mixed.contains(HIGH_BIT_KEY));
    }

    // ---- shrink on clear ----

    @Test
    public void aClearOfAPrimitiveMapReturnsItToTheInitialTableLengthAndItStaysUsable() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(TablePolicy.DEFAULT.withShrinkOnClear(true));
        for (int key = 0; key < 5_000; key++) {
            map.put(key, key + 1);
        }
        assertTrue(map.table.length > 4_096);
        map.clear();
        assertEquals(16, map.table.length);
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        for (int key = 0; key < 5_000; key++) {
            map.put(key, -key);
        }
        assertEquals(5_000, map.size());
        assertEquals(-77, map.getOrDefault(77, 0));
        assertTrue(map.table.length > 4_096);
    }

    @Test
    public void aClearOfAPrimitiveMapWithTheSmallShrinkingPolicyGoesToTwoSlotsAndTheDefaultKeepsTheTable() {
        final IntObjectConcurrentHashMap<String> small = new IntObjectConcurrentHashMap<>(
                TablePolicy.SMALL.withShrinkOnClear(true));
        final IntObjectConcurrentHashMap<String> byDefault = new IntObjectConcurrentHashMap<>();
        for (int key = 0; key < 1_000; key++) {
            small.put(key, "v");
            byDefault.put(key, "v");
        }
        final int kept = byDefault.table.length;
        small.clear();
        byDefault.clear();
        assertEquals(2, small.table.length);
        assertEquals(kept, byDefault.table.length);
    }

    @Test
    public void aClearOfAPrimitiveSetReturnsItToTheInitialTableLengthAndItStaysUsable() {
        final IntConcurrentHashSet set = new IntConcurrentHashSet(TablePolicy.DEFAULT.withShrinkOnClear(true));
        for (int element = 0; element < 5_000; element++) {
            set.add(element);
        }
        set.clear();
        assertEquals(16, set.table.length);
        assertTrue(set.isEmpty());
        for (int element = 0; element < 5_000; element++) {
            assertTrue(set.add(element));
        }
        assertEquals(5_000, set.size());
    }

    @Test
    public void aClearOfAPrimitiveCollectionThatNeverGrewKeepsItsArray() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(TablePolicy.DEFAULT.withShrinkOnClear(true));
        map.clear();
        assertNull(map.table);
        map.put(1, 1);
        final HashNode[] first = map.table;
        map.clear();
        assertSame(first, map.table);
    }

    @Test
    public void theBulkConstructorsSizeTheTableOnceForTheNumberOfEntriesGiven() {
        final int count = 1_000;
        final int[] keys = new int[count];
        final int[] values = new int[count];
        final Map<Integer, Integer> boxedMap = new HashMap<>();
        final List<Integer> boxedElements = new ArrayList<>();
        final IntIntConcurrentHashMap presized = new IntIntConcurrentHashMap(count);
        final IntConcurrentHashSet presizedSet = new IntConcurrentHashSet(count);
        for (int index = 0; index < count; index++) {
            keys[index] = index;
            values[index] = -index;
            boxedMap.put(index, -index);
            boxedElements.add(index);
            presized.put(index, -index);
            presizedSet.add(index);
        }
        final int expectedMapLength = presized.table.length;
        final int expectedSetLength = presizedSet.table.length;
        assertTrue("a table of its own length, not the default", expectedMapLength > 16);

        assertEquals(expectedMapLength, new IntIntConcurrentHashMap(keys, values).table.length);
        assertEquals(expectedMapLength, new IntIntConcurrentHashMap(boxedMap).table.length);
        assertEquals(expectedSetLength, new IntConcurrentHashSet(keys).table.length);
        assertEquals(expectedSetLength, new IntConcurrentHashSet(boxedElements).table.length);
    }
}
