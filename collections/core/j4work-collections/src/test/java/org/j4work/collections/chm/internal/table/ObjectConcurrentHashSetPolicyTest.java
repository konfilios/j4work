package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.junit.Test;

/**
 * The initial table length of {@link TablePolicy} in the set: the first table has the length the policy names, a
 * requested capacity wins over it, and the default policy still gives the JDK's sixteen slots.
 */
public class ObjectConcurrentHashSetPolicyTest {

    @Test
    public void aSetWithTheSmallPolicyAllocatesTwoSlotsOnTheFirstAddAndDoublesAtTheThreshold() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>(TablePolicy.SMALL);
        assertNull("allocated on the first insertion, not at construction", set.table);
        assertTrue(set.add(1));
        assertEquals(2, set.table.length);
        final int threshold = SizeControl.resizeThreshold(2, TablePolicy.SMALL.growthLoadFactor());
        int element = 1;
        while (set.table.length == 2) {
            element++;
            assertTrue(set.add(element));
            assertTrue("doubles no later than the threshold", element <= threshold);
        }
        assertEquals(threshold, element);
        assertEquals(4, set.table.length);
        for (int present = 1; present <= element; present++) {
            assertTrue(set.contains(present));
        }
    }

    @Test
    public void theDefaultPolicyStillAllocatesSixteenSlotsOnTheFirstAdd() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        set.add(1);
        assertEquals(16, set.table.length);
        final ObjectConcurrentHashSet<Integer> copy = new ObjectConcurrentHashSet<>(java.util.List.of(1));
        assertEquals("a copy starts from the default length before it presizes", 16, copy.table.length);
    }

    @Test
    public void theCapacityAndPolicyConstructorHoldsThePolicyAndRefusesWhatTheOthersRefuse() {
        final TablePolicy policy = TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f);
        assertSame(policy, new ObjectConcurrentHashSet<Integer>(0, policy).policy());
        assertSame(policy, new ObjectConcurrentHashSet<Integer>(10, policy).policy());
        assertSame(policy, new ObjectConcurrentHashSet<Integer>(Integer.MAX_VALUE, policy).policy());
        assertThrows(IllegalArgumentException.class, () -> new ObjectConcurrentHashSet<Integer>(-1, policy));
        final NullPointerException refused =
                assertThrows(NullPointerException.class, () -> new ObjectConcurrentHashSet<Integer>(1, null));
        assertEquals("policy", refused.getMessage());
    }

    @Test
    public void aRequestedCapacityWinsOverTheInitialTableLengthOfThePolicy() {
        final ObjectConcurrentHashSet<Integer> sized = new ObjectConcurrentHashSet<>(100, 0.75f, 1, TablePolicy.SMALL);
        sized.add(1);
        assertEquals(256, sized.table.length);
    }

    @Test
    public void aClearOfAGrownSetReturnsItToTheInitialTableLengthAndTheSetStaysUsable() {
        final ObjectConcurrentHashSet<Integer> set =
                new ObjectConcurrentHashSet<>(TablePolicy.DEFAULT.withShrinkOnClear(true));
        for (int element = 0; element < 5_000; element++) {
            set.add(element);
        }
        assertTrue(set.table.length > 4_096);
        set.clear();
        assertEquals(16, set.table.length);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.iterator().hasNext());
        for (int element = 0; element < 5_000; element++) {
            assertTrue(set.add(element));
        }
        assertEquals(5_000, set.size());
        assertTrue(set.remove(7));
        assertFalse(set.contains(7));
    }

    @Test
    public void aClearOfASetWithTheDefaultPolicyKeepsTheLongTable() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        for (int element = 0; element < 5_000; element++) {
            set.add(element);
        }
        final int length = set.table.length;
        set.clear();
        assertEquals(length, set.table.length);
    }

    @Test
    public void aClearOfASetThatNeverGrewKeepsItsArrayAndOfAnUnallocatedSetKeepsItUnallocated() {
        final ObjectConcurrentHashSet<Integer> never =
                new ObjectConcurrentHashSet<>(TablePolicy.DEFAULT.withShrinkOnClear(true));
        never.clear();
        assertNull(never.table);
        never.add(1);
        final HashNode[] first = never.table;
        never.clear();
        assertSame(first, never.table);
        final ObjectConcurrentHashSet<Integer> small =
                new ObjectConcurrentHashSet<>(TablePolicy.SMALL.withShrinkOnClear(true));
        for (int element = 0; element < 200; element++) {
            small.add(element);
        }
        small.clear();
        assertEquals(2, small.table.length);
    }
}
