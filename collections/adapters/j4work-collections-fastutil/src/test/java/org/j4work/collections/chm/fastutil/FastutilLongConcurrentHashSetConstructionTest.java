// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor and factory of the long set adapter against fastutil's own open hash set: the same elements, a
 * load factor inside the range of the table policy and refused outside it, a null source refused, a repeated element
 * refused by the factories with several elements, the collectors, {@code clone} and {@code ensureCapacity}.
 */
class FastutilLongConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;
    private static final int INITIAL_LENGTH = 64;
    private static final int EXPECTED_SIZE = 1000;

    private static long[] elements() {
        final long[] elements = new long[ELEMENT_COUNT];
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            elements[index] = Long2ObjectEntryData.keyAt(index);
        }
        return elements;
    }

    private static LongOpenHashSet reference() {
        return new LongOpenHashSet(elements());
    }

    private static void assertSameAsReference(FastutilLongConcurrentHashSet set) {
        assertEquals(reference(), set);
        assertEquals(set, reference());
        assertEquals(reference().hashCode(), set.hashCode());
        assertEquals(ELEMENT_COUNT, set.size());
    }

    private static void assertPolicy(FastutilLongConcurrentHashSet set, TablePolicy policy) {
        assertEquals(policy.initialTableLength(), set.policy().initialTableLength());
        assertEquals(policy.growthLoadFactor(), set.policy().growthLoadFactor());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableSets() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final List<FastutilLongConcurrentHashSet> sets = List.of(new FastutilLongConcurrentHashSet(),
                new FastutilLongConcurrentHashSet(ELEMENT_COUNT), new FastutilLongConcurrentHashSet(policy),
                new FastutilLongConcurrentHashSet(ELEMENT_COUNT, policy));
        for (final FastutilLongConcurrentHashSet set : sets) {
            assertTrue(set.isEmpty());
            for (final long element : elements()) {
                assertTrue(set.add(element));
            }
            assertSameAsReference(set);
        }
        assertEquals(policy.initialTableLength(), sets.get(2).policy().initialTableLength());
        assertEquals(policy.initialTableLength(), sets.get(3).policy().initialTableLength());
    }

    @Test
    void theExpectedSizeAndLoadFactorConstructorSetsTheGrowthLoadFactor() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet(ELEMENT_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, set.policy().growthLoadFactor());
        assertTrue(set.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilLongConcurrentHashSet(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilLongConcurrentHashSet(1, 1.5f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilLongConcurrentHashSet(1, Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> new FastutilLongConcurrentHashSet(elements(), 1.5f));
        assertEquals(1.0f, new FastutilLongConcurrentHashSet(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void aNegativeCapacityIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilLongConcurrentHashSet(-1));
    }

    @Test
    void theConstructorsOfAJavaCollectionCopyItsElements() {
        final Set<Long> source = new HashSet<>(reference());
        assertSameAsReference(new FastutilLongConcurrentHashSet(source));
        final FastutilLongConcurrentHashSet withFactor = new FastutilLongConcurrentHashSet(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilLongConcurrentHashSet withPolicy = new FastutilLongConcurrentHashSet(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAFastutilCollectionCopyItsElements() {
        final LongArrayList source = new LongArrayList(elements());
        assertSameAsReference(new FastutilLongConcurrentHashSet(source));
        final FastutilLongConcurrentHashSet withFactor = new FastutilLongConcurrentHashSet(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilLongConcurrentHashSet withPolicy = new FastutilLongConcurrentHashSet(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAnIteratorCopyItsElements() {
        final LongArrayList source = new LongArrayList(elements());
        assertSameAsReference(new FastutilLongConcurrentHashSet(source.iterator()));
        final FastutilLongConcurrentHashSet withFactor =
                new FastutilLongConcurrentHashSet(source.iterator(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        assertPolicy(new FastutilLongConcurrentHashSet(source.iterator(), policy), policy);
        final List<Long> boxed = new ArrayList<>(source);
        assertSameAsReference(new FastutilLongConcurrentHashSet(boxed.iterator()));
        assertSameAsReference(new FastutilLongConcurrentHashSet(boxed.iterator(), LOAD_FACTOR));
        assertSameAsReference(new FastutilLongConcurrentHashSet(boxed.iterator(), policy));
    }

    @Test
    void theArrayConstructorsCopyTheElementsOrASlice() {
        assertSameAsReference(new FastutilLongConcurrentHashSet(elements()));
        final FastutilLongConcurrentHashSet withFactor = new FastutilLongConcurrentHashSet(elements(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilLongConcurrentHashSet withPolicy = new FastutilLongConcurrentHashSet(elements(), policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
        final int offset = 5;
        final int length = 10;
        final LongOpenHashSet slice = new LongOpenHashSet(elements(), offset, length);
        assertEquals(slice, new FastutilLongConcurrentHashSet(elements(), offset, length));
        assertEquals(slice, new FastutilLongConcurrentHashSet(elements(), offset, length, LOAD_FACTOR));
        assertEquals(slice, new FastutilLongConcurrentHashSet(elements(), offset, length, policy));
    }

    @Test
    void anArrayElementGivenTwiceIsHeldOnce() {
        final long element = Long2ObjectEntryData.keyAt(1);
        final FastutilLongConcurrentHashSet set =
                new FastutilLongConcurrentHashSet(new long[] {element, element});
        assertEquals(1, set.size());
    }

    @Test
    void aSliceThatDoesNotFitTheArrayIsRefusedAsFastutilRefusesIt() {
        assertThrows(RuntimeException.class, () -> new LongOpenHashSet(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class, () -> new FastutilLongConcurrentHashSet(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class, () -> new FastutilLongConcurrentHashSet(elements(), 0, -1));
    }

    @Test
    void theFactoriesBuildSetsOfTheGivenElements() {
        final long first = Long2ObjectEntryData.keyAt(1);
        final long second = Long2ObjectEntryData.keyAt(2);
        final long third = Long2ObjectEntryData.keyAt(3);
        assertEquals(LongOpenHashSet.of(), FastutilLongConcurrentHashSet.of());
        assertEquals(LongOpenHashSet.of(first), FastutilLongConcurrentHashSet.of(first));
        assertEquals(LongOpenHashSet.of(first, second), FastutilLongConcurrentHashSet.of(first, second));
        assertEquals(LongOpenHashSet.of(first, second, third),
                FastutilLongConcurrentHashSet.of(first, second, third));
        assertEquals(LongOpenHashSet.of(elements()), FastutilLongConcurrentHashSet.of(elements()));
    }

    @Test
    void theFactoriesWithSeveralElementsRefuseARepeatedElementAsFastutilDoes() {
        final long first = Long2ObjectEntryData.keyAt(1);
        final long second = Long2ObjectEntryData.keyAt(2);
        assertThrows(IllegalArgumentException.class, () -> LongOpenHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilLongConcurrentHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilLongConcurrentHashSet.of(first, second, first));
        assertThrows(IllegalArgumentException.class,
                () -> FastutilLongConcurrentHashSet.of(new long[] {first, second, second}));
    }

    @Test
    void theCollectorsGatherAStreamIntoASet() {
        assertSameAsReference(FastutilLongConcurrentHashSet.toSet(LongStream.of(elements())));
        assertSameAsReference(FastutilLongConcurrentHashSet.toSet(LongStream.of(elements()).parallel()));
        assertSameAsReference(FastutilLongConcurrentHashSet.toSetWithExpectedSize(
                LongStream.of(elements()), ELEMENT_COUNT));
        assertSameAsReference(FastutilLongConcurrentHashSet.toSetWithExpectedSize(
                LongStream.of(elements()).parallel(), EXPECTED_SIZE));
        assertSameAsReference(FastutilLongConcurrentHashSet.toSetWithExpectedSize(
                LongStream.of(elements()), 1));
        assertEquals(LongOpenHashSet.toSet(LongStream.of(elements())),
                FastutilLongConcurrentHashSet.toSet(LongStream.of(elements())));
    }

    @Test
    void cloneCopiesTheElementsAndThePolicyAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet(elements(), policy);
        final FastutilLongConcurrentHashSet copy = set.clone();
        assertEquals(FastutilLongConcurrentHashSet.class, copy.getClass());
        assertEquals(set, copy);
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        copy.add(Long2ObjectEntryData.keyAt(ELEMENT_COUNT + 1));
        assertNotEquals(set, copy);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet(elements());
        set.ensureCapacity(0);
        set.ensureCapacity(100_000);
        assertSameAsReference(set);
    }
}
