package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Every constructor and factory of the object set adapter against fastutil's own open hash set: the same elements, a
 * load factor inside the range of the table policy and refused outside it, a null source refused, a null element
 * held, a repeated element refused by the factories with several elements, the collectors, {@code clone},
 * {@code ensureCapacity}, and {@code addOrGet} and {@code get}, which return the instance that the set stores.
 */
class FastutilObjectConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;
    private static final int INITIAL_LENGTH = 64;
    private static final int EXPECTED_SIZE = 1000;

    private static String[] elements() {
        final String[] elements = new String[ELEMENT_COUNT];
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            elements[index] = Int2ObjectEntryData.valueAt(index);
        }
        return elements;
    }

    private static ObjectOpenHashSet<String> reference() {
        return new ObjectOpenHashSet<>(elements());
    }

    private static void assertSameAsReference(FastutilObjectConcurrentHashSet<String> set) {
        assertEquals(reference(), set);
        assertEquals(set, reference());
        assertEquals(reference().hashCode(), set.hashCode());
        assertEquals(ELEMENT_COUNT, set.size());
    }

    private static void assertPolicy(FastutilObjectConcurrentHashSet<?> set, TablePolicy policy) {
        assertEquals(policy.initialTableLength(), set.policy().initialTableLength());
        assertEquals(policy.growthLoadFactor(), set.policy().growthLoadFactor());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableSets() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final List<FastutilObjectConcurrentHashSet<String>> sets = List.of(new FastutilObjectConcurrentHashSet<>(),
                new FastutilObjectConcurrentHashSet<>(ELEMENT_COUNT), new FastutilObjectConcurrentHashSet<>(policy),
                new FastutilObjectConcurrentHashSet<>(ELEMENT_COUNT, policy));
        for (final FastutilObjectConcurrentHashSet<String> set : sets) {
            assertTrue(set.isEmpty());
            for (final String element : elements()) {
                assertTrue(set.add(element));
            }
            assertSameAsReference(set);
        }
        assertEquals(policy.initialTableLength(), sets.get(2).policy().initialTableLength());
        assertEquals(policy.initialTableLength(), sets.get(3).policy().initialTableLength());
    }

    @Test
    void theExpectedSizeAndLoadFactorConstructorSetsTheGrowthLoadFactor() {
        final FastutilObjectConcurrentHashSet<String> set =
                new FastutilObjectConcurrentHashSet<>(ELEMENT_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, set.policy().growthLoadFactor());
        assertTrue(set.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilObjectConcurrentHashSet<String>(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilObjectConcurrentHashSet<String>(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilObjectConcurrentHashSet<String>(1, Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilObjectConcurrentHashSet<>(elements(), 1.5f));
        assertEquals(1.0f, new FastutilObjectConcurrentHashSet<String>(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void aNegativeCapacityIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilObjectConcurrentHashSet<String>(-1));
    }

    @Test
    void theConstructorsOfAJavaCollectionCopyItsElements() {
        final Set<String> source = new HashSet<>(reference());
        assertSameAsReference(new FastutilObjectConcurrentHashSet<>(source));
        final FastutilObjectConcurrentHashSet<String> withFactor =
                new FastutilObjectConcurrentHashSet<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilObjectConcurrentHashSet<String> withPolicy =
                new FastutilObjectConcurrentHashSet<>(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAFastutilCollectionCopyItsElements() {
        final ObjectArrayList<String> source = new ObjectArrayList<>(elements());
        assertSameAsReference(new FastutilObjectConcurrentHashSet<>(source));
        final FastutilObjectConcurrentHashSet<String> withFactor =
                new FastutilObjectConcurrentHashSet<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilObjectConcurrentHashSet<String> withPolicy =
                new FastutilObjectConcurrentHashSet<>(source, policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theConstructorsOfAnIteratorCopyItsElements() {
        final List<String> source = new ArrayList<>(reference());
        assertSameAsReference(new FastutilObjectConcurrentHashSet<>(source.iterator()));
        final FastutilObjectConcurrentHashSet<String> withFactor =
                new FastutilObjectConcurrentHashSet<>(source.iterator(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilObjectConcurrentHashSet<String> withPolicy =
                new FastutilObjectConcurrentHashSet<>(source.iterator(), policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
    }

    @Test
    void theArrayConstructorsCopyTheElementsOrASlice() {
        assertSameAsReference(new FastutilObjectConcurrentHashSet<>(elements()));
        final FastutilObjectConcurrentHashSet<String> withFactor =
                new FastutilObjectConcurrentHashSet<>(elements(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilObjectConcurrentHashSet<String> withPolicy =
                new FastutilObjectConcurrentHashSet<>(elements(), policy);
        assertSameAsReference(withPolicy);
        assertPolicy(withPolicy, policy);
        final int offset = 5;
        final int length = 10;
        final ObjectOpenHashSet<String> slice = new ObjectOpenHashSet<>(elements(), offset, length);
        assertEquals(slice, new FastutilObjectConcurrentHashSet<>(elements(), offset, length));
        assertEquals(slice, new FastutilObjectConcurrentHashSet<>(elements(), offset, length, LOAD_FACTOR));
        assertEquals(slice, new FastutilObjectConcurrentHashSet<>(elements(), offset, length, policy));
    }

    @Test
    void anArrayElementGivenTwiceIsHeldOnce() {
        final String element = Int2ObjectEntryData.valueAt(1);
        final FastutilObjectConcurrentHashSet<String> set =
                new FastutilObjectConcurrentHashSet<>(new String[] {element, element});
        assertEquals(1, set.size());
    }

    @Test
    void aSliceThatDoesNotFitTheArrayIsRefusedAsFastutilRefusesIt() {
        assertThrows(RuntimeException.class, () -> new ObjectOpenHashSet<>(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class,
                () -> new FastutilObjectConcurrentHashSet<>(elements(), ELEMENT_COUNT, 1));
        assertThrows(RuntimeException.class, () -> new FastutilObjectConcurrentHashSet<>(elements(), 0, -1));
    }

    private static void assertHoldsTheNull(FastutilObjectConcurrentHashSet<@Nullable String> set) {
        final ObjectOpenHashSet<@Nullable String> expected = new ObjectOpenHashSet<>();
        expected.add("a");
        expected.add(null);
        expected.add("b");
        assertEquals(expected, set);
        assertEquals(set, expected);
        assertEquals(expected.hashCode(), set.hashCode());
        assertTrue(set.contains(null));
        assertEquals(3, set.size());
    }

    @Test
    void aNullElementIsHeldByEveryKindOfSource() {
        final @Nullable String[] withNull = {"a", null, "b"};
        final List<@Nullable String> list = new ArrayList<>();
        for (final @Nullable String each : withNull) {
            list.add(each);
        }
        final FastutilObjectConcurrentHashSet<@Nullable String> fromArray =
                new FastutilObjectConcurrentHashSet<>(withNull);
        final FastutilObjectConcurrentHashSet<@Nullable String> fromList =
                new FastutilObjectConcurrentHashSet<>(list);
        final FastutilObjectConcurrentHashSet<@Nullable String> fromIterator =
                new FastutilObjectConcurrentHashSet<>(list.iterator());
        final FastutilObjectConcurrentHashSet<@Nullable String> fromFastutil =
                new FastutilObjectConcurrentHashSet<>(new ObjectArrayList<>(list));
        final FastutilObjectConcurrentHashSet<@Nullable String> fromFactory =
                FastutilObjectConcurrentHashSet.of(withNull);
        final FastutilObjectConcurrentHashSet<@Nullable String> three =
                FastutilObjectConcurrentHashSet.of("a", null, "b");
        assertHoldsTheNull(fromArray);
        assertHoldsTheNull(fromList);
        assertHoldsTheNull(fromIterator);
        assertHoldsTheNull(fromFastutil);
        assertHoldsTheNull(fromFactory);
        assertHoldsTheNull(three);
        assertHoldsTheNull(fromArray.clone());
    }

    @Test
    void theFactoriesBuildSetsOfTheGivenElements() {
        final String first = Int2ObjectEntryData.valueAt(1);
        final String second = Int2ObjectEntryData.valueAt(2);
        final String third = Int2ObjectEntryData.valueAt(3);
        assertEquals(ObjectOpenHashSet.of(), FastutilObjectConcurrentHashSet.of());
        assertEquals(ObjectOpenHashSet.of(first), FastutilObjectConcurrentHashSet.of(first));
        assertEquals(ObjectOpenHashSet.of(first, second), FastutilObjectConcurrentHashSet.of(first, second));
        assertEquals(ObjectOpenHashSet.of(first, second, third),
                FastutilObjectConcurrentHashSet.of(first, second, third));
        assertEquals(ObjectOpenHashSet.of(elements()), FastutilObjectConcurrentHashSet.of(elements()));
    }

    @Test
    void theFactoriesWithSeveralElementsRefuseARepeatedElementAsFastutilDoes() {
        final String first = Int2ObjectEntryData.valueAt(1);
        final String second = Int2ObjectEntryData.valueAt(2);
        assertThrows(IllegalArgumentException.class, () -> ObjectOpenHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilObjectConcurrentHashSet.of(first, first));
        assertThrows(IllegalArgumentException.class, () -> FastutilObjectConcurrentHashSet.of(first, second, first));
        assertThrows(IllegalArgumentException.class,
                () -> FastutilObjectConcurrentHashSet.of(new String[] {first, second, second}));
    }

    @Test
    void theCollectorsGatherAStreamIntoASet() {
        assertSameAsReference(Stream.of(elements()).collect(FastutilObjectConcurrentHashSet.toSet()));
        assertSameAsReference(Stream.of(elements()).parallel().collect(FastutilObjectConcurrentHashSet.toSet()));
        assertSameAsReference(Stream.of(elements())
                .collect(FastutilObjectConcurrentHashSet.toSetWithExpectedSize(ELEMENT_COUNT)));
        assertSameAsReference(Stream.of(elements()).parallel()
                .collect(FastutilObjectConcurrentHashSet.toSetWithExpectedSize(EXPECTED_SIZE)));
        assertSameAsReference(Stream.of(elements())
                .collect(FastutilObjectConcurrentHashSet.toSetWithExpectedSize(1)));
        assertEquals(Stream.of(elements()).collect(ObjectOpenHashSet.toSet()),
                Stream.of(elements()).collect(FastutilObjectConcurrentHashSet.toSet()));
    }

    @Test
    void cloneCopiesTheElementsAndThePolicyAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>(elements(), policy);
        final FastutilObjectConcurrentHashSet<String> copy = set.clone();
        assertEquals(FastutilObjectConcurrentHashSet.class, copy.getClass());
        assertEquals(set, copy);
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        copy.add(Int2ObjectEntryData.valueAt(ELEMENT_COUNT + 1));
        assertNotEquals(set, copy);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>(elements());
        set.ensureCapacity(0);
        set.ensureCapacity(100_000);
        assertSameAsReference(set);
    }

    /**
     * A new string instance with the same text on every call, which no literal pool shares.
     */
    private static String textOfTwoInstances() {
        return new StringBuilder("same text").toString();
    }

    @Test
    void addOrGetAndGetReturnTheInstanceThatTheSetStores() {
        final String stored = textOfTwoInstances();
        final String equal = textOfTwoInstances();
        assertNotSame(stored, equal);
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>();
        assertSame(stored, set.addOrGet(stored));
        assertSame(stored, set.addOrGet(equal));
        assertSame(stored, set.get(equal));
        assertEquals(1, set.size());
        assertNull(set.get("other text"));
        assertNull(set.get(Integer.valueOf(1)));
    }

    @Test
    void addOrGetAndGetOfANullElementGiveNull() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        assertNull(set.get(null));
        assertNull(set.addOrGet(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        assertNull(set.addOrGet(null));
        assertNull(set.get(null));
        assertEquals(1, set.size());
    }
}
