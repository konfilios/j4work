// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor and factory of the int set adapter against fastutil's own open hash set: the same elements, a
 * load factor inside the range of the table policy and refused outside it, a null source refused, a repeated element
 * refused by the factories with several elements, the collectors, {@code clone} and {@code ensureCapacity}.
 */
class FastutilIntConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;
    private static final int INITIAL_LENGTH = 64;
    private static final int EXPECTED_SIZE = 1000;

    private static int[] elements() {
        final int[] elements = new int[ELEMENT_COUNT];
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            elements[index] = Int2ObjectEntryData.keyAt(index);
        }
        return elements;
    }

    private static IntOpenHashSet reference() {
        return new IntOpenHashSet(elements());
    }

    private static void assertSameAsReference(FastutilIntConcurrentHashSet set) {
        assertEquals(reference(), set);
        assertEquals(set, reference());
        assertEquals(reference().hashCode(), set.hashCode());
        assertEquals(ELEMENT_COUNT, set.size());
    }

    private static void assertPolicy(FastutilIntConcurrentHashSet set, TablePolicy policy) {
        assertEquals(policy.initialTableLength(), set.policy().initialTableLength());
        assertEquals(policy.growthLoadFactor(), set.policy().growthLoadFactor());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableSets() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final List<FastutilIntConcurrentHashSet> sets = List.of(new FastutilIntConcurrentHashSet(),
                new FastutilIntConcurrentHashSet(ELEMENT_COUNT), new FastutilIntConcurrentHashSet(policy),
                new FastutilIntConcurrentHashSet(ELEMENT_COUNT, policy));
        for (final FastutilIntConcurrentHashSet set : sets) {
            assertTrue(set.isEmpty());
            for (final int element : elements()) {
                assertTrue(set.add(element));
            }
            assertSameAsReference(set);
        }
        assertEquals(policy.initialTableLength(), sets.get(2).policy().initialTableLength());
        assertEquals(policy.initialTableLength(), sets.get(3).policy().initialTableLength());
    }

    @Test
    void theExpectedSizeAndLoadFactorConstructorSetsTheGrowthLoadFactor() {
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet(ELEMENT_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, set.policy().growthLoadFactor());
        assertTrue(set.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilIntConcurrentHashSet(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilIntConcurrentHashSet(1, 1.5f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilIntConcurrentHashSet(1, Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> new FastutilIntConcurrentHashSet(elements(), 1.5f));
        assertEquals(1.0f, new FastutilIntConcurrentHashSet(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void aNegativeCapacityIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilIntConcurrentHashSet(-1));
    }

    @Test
    void theConstructorsOfAJavaCollectionCopyItsElements() {
        final Set<Integer> source = new HashSet<>(reference());
        assertSameAsReference(new FastutilIntConcurrentHashSet(source));
        final FastutilIntConcurrentHashSet withFactor = new FastutilIntConcurrentHashSet(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilIntConcurrentHashSet withPolicy = new FastutilIntConcurrentHashSet(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAFastutilCollectionCopyItsElements() {
        final IntArrayList source = new IntArrayList(elements());
        assertSameAsReference(new FastutilIntConcurrentHashSet(source));
        final FastutilIntConcurrentHashSet withFactor = new FastutilIntConcurrentHashSet(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilIntConcurrentHashSet withPolicy = new FastutilIntConcurrentHashSet(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAnIteratorCopyItsElements() {
        final IntArrayList source = new IntArrayList(elements());
        assertSameAsReference(new FastutilIntConcurrentHashSet(source.iterator()));
        final FastutilIntConcurrentHashSet withFactor =
                new FastutilIntConcurrentHashSet(source.iterator(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        assertPolicy(new FastutilIntConcurrentHashSet(source.iterator(), policy), policy);
        final List<Integer> boxed = new ArrayList<>(source);
        assertSameAsReference(new FastutilIntConcurrentHashSet(boxed.iterator()));
        assertSameAsReference(new FastutilIntConcurrentHashSet(boxed.iterator(), LOAD_FACTOR));
        assertSameAsReference(new FastutilIntConcurrentHashSet(boxed.iterator(), policy));
    }

    @Test
    void theArrayConstructorsCopyTheElementsOrASlice() {
        assertSameAsReference(new FastutilIntConcurrentHashSet(elements()));
        final FastutilIntConcurrentHashSet withFactor = new FastutilIntConcurrentHashSet(elements(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilIntConcurrentHashSet withPolicy = new FastutilIntConcurrentHashSet(elements(), policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
        final int offset = 5;
        final int length = 10;
        final IntOpenHashSet slice = new IntOpenHashSet(elements(), offset, length);
        assertEquals(slice, new FastutilIntConcurrentHashSet(elements(), offset, length));
        assertEquals(slice, new FastutilIntConcurrentHashSet(elements(), offset, length, LOAD_FACTOR));
        assertEquals(slice, new FastutilIntConcurrentHashSet(elements(), offset, length, policy));
    }

    @Test
    void anArrayElementGivenTwiceIsHeldOnce() {
        final int element = Int2ObjectEntryData.keyAt(1);
        final FastutilIntConcurrentHashSet set =
                new FastutilIntConcurrentHashSet(new int[] {element, element});
        assertEquals(1, set.size());
    }

    @Test
    void aSliceThatDoesNotFitTheArrayIsRefusedAsFastutilRefusesIt() {
        assertThrows(RuntimeException.class, () -> new IntOpenHashSet(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class, () -> new FastutilIntConcurrentHashSet(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class, () -> new FastutilIntConcurrentHashSet(elements(), 0, -1));
    }

    @Test
    void theFactoriesBuildSetsOfTheGivenElements() {
        final int first = Int2ObjectEntryData.keyAt(1);
        final int second = Int2ObjectEntryData.keyAt(2);
        final int third = Int2ObjectEntryData.keyAt(3);
        assertEquals(IntOpenHashSet.of(), FastutilIntConcurrentHashSet.of());
        assertEquals(IntOpenHashSet.of(first), FastutilIntConcurrentHashSet.of(first));
        assertEquals(IntOpenHashSet.of(first, second), FastutilIntConcurrentHashSet.of(first, second));
        assertEquals(IntOpenHashSet.of(first, second, third),
                FastutilIntConcurrentHashSet.of(first, second, third));
        assertEquals(IntOpenHashSet.of(elements()), FastutilIntConcurrentHashSet.of(elements()));
    }

    @Test
    void theFactoriesWithSeveralElementsRefuseARepeatedElementAsFastutilDoes() {
        final int first = Int2ObjectEntryData.keyAt(1);
        final int second = Int2ObjectEntryData.keyAt(2);
        assertThrows(IllegalArgumentException.class, () -> IntOpenHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilIntConcurrentHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilIntConcurrentHashSet.of(first, second, first));
        assertThrows(IllegalArgumentException.class,
                () -> FastutilIntConcurrentHashSet.of(new int[] {first, second, second}));
    }

    @Test
    void theCollectorsGatherAStreamIntoASet() {
        assertSameAsReference(FastutilIntConcurrentHashSet.toSet(IntStream.of(elements())));
        assertSameAsReference(FastutilIntConcurrentHashSet.toSet(IntStream.of(elements()).parallel()));
        assertSameAsReference(FastutilIntConcurrentHashSet.toSetWithExpectedSize(
                IntStream.of(elements()), ELEMENT_COUNT));
        assertSameAsReference(FastutilIntConcurrentHashSet.toSetWithExpectedSize(
                IntStream.of(elements()).parallel(), EXPECTED_SIZE));
        assertSameAsReference(FastutilIntConcurrentHashSet.toSetWithExpectedSize(
                IntStream.of(elements()), 1));
        assertEquals(IntOpenHashSet.toSet(IntStream.of(elements())),
                FastutilIntConcurrentHashSet.toSet(IntStream.of(elements())));
    }

    @Test
    void cloneCopiesTheElementsAndThePolicyAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet(elements(), policy);
        final FastutilIntConcurrentHashSet copy = set.clone();
        assertEquals(FastutilIntConcurrentHashSet.class, copy.getClass());
        assertEquals(set, copy);
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        copy.add(Int2ObjectEntryData.keyAt(ELEMENT_COUNT + 1));
        assertNotEquals(set, copy);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet(elements());
        set.ensureCapacity(0);
        set.ensureCapacity(100_000);
        assertSameAsReference(set);
    }
}
