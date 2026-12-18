// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor and static factory of the long set adapter, each built from Eclipse's own set and from ours and
 * compared by {@code equals} both ways with the set it must equal; the table policy that a constructor keeps; the
 * messages of the arguments that a constructor rejects. How many elements a constructor presizes for cannot be seen
 * through a public method, so that is not tested.
 */
class EclipseLongConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;
    private static final int CAPACITY = 1000;

    private static LongHashSet eclipseSource() {
        final LongHashSet source = new LongHashSet();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            source.add(LongElementData.at(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(LongSet expected, LongSet actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesSetEqualsItBothWays() {
        final LongHashSet source = eclipseSource();
        final EclipseLongConcurrentHashSet copy = new EclipseLongConcurrentHashSet(source);
        assertEquals(ELEMENT_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseLongConcurrentHashSet source = new EclipseLongConcurrentHashSet(eclipseSource());
        final EclipseLongConcurrentHashSet copy = new EclipseLongConcurrentHashSet(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfAnotherKindOfIterableHasItsElements() {
        final LongIterable source = eclipseSource().toSortedList();
        final EclipseLongConcurrentHashSet copy = new EclipseLongConcurrentHashSet(source);
        assertEqualBothWays(eclipseSource(), copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseLongConcurrentHashSet defaulted = new EclipseLongConcurrentHashSet(eclipseSource());
        final EclipseLongConcurrentHashSet given = new EclipseLongConcurrentHashSet(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void theEmptyConstructorsGiveEmptySetsWithTheDefaultOrTheGivenPolicy() {
        final TablePolicy policy = nonDefaultPolicy();
        assertTrue(new EclipseLongConcurrentHashSet().isEmpty());
        assertTrue(new EclipseLongConcurrentHashSet(CAPACITY).isEmpty());
        assertTrue(new EclipseLongConcurrentHashSet(0).isEmpty());
        assertEquals(TablePolicy.DEFAULT, new EclipseLongConcurrentHashSet().policy());
        assertEquals(TablePolicy.DEFAULT, new EclipseLongConcurrentHashSet(CAPACITY).policy());
        assertEquals(policy, new EclipseLongConcurrentHashSet(policy).policy());
        assertEquals(policy, new EclipseLongConcurrentHashSet(CAPACITY, policy).policy());
        assertTrue(new EclipseLongConcurrentHashSet(policy).isEmpty());
        assertTrue(new EclipseLongConcurrentHashSet(CAPACITY, policy).isEmpty());
    }

    @Test
    void aSetOfASmallCapacityGrowsToHoldMoreElements() {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet(0);
        final LongHashSet source = eclipseSource();
        source.each(set::add);
        assertEqualBothWays(source, set);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final LongHashSet source = eclipseSource();
        final EclipseLongConcurrentHashSet copy = new EclipseLongConcurrentHashSet(source);
        source.add(-1_000_000);
        assertEquals(ELEMENT_COUNT, copy.size());
        copy.add(1_000_000);
        assertEquals(ELEMENT_COUNT + 1, source.size());
        assertEquals(ELEMENT_COUNT + 1, copy.size());
        assertFalse(source.contains(1_000_000));
        assertFalse(copy.contains(-1_000_000));
    }

    @Test
    void aNegativeCapacityIsRejectedWithTheParameterTheConstraintAndTheValue() {
        final IllegalArgumentException plain =
                assertThrows(IllegalArgumentException.class, () -> new EclipseLongConcurrentHashSet(-1));
        assertEquals("initialCapacity must not be negative, but was -1", plain.getMessage());
        final IllegalArgumentException withPolicy = assertThrows(IllegalArgumentException.class,
                () -> new EclipseLongConcurrentHashSet(-7, TablePolicy.DEFAULT));
        assertEquals("initialCapacity must not be negative, but was -7", withPolicy.getMessage());
    }

    /**
     * Calls the constructor with the given parameter types and arguments by reflection, because the compiler's null
     * checker rejects a literal null for a parameter that does not accept it, and returns what it threw.
     */
    private static Throwable constructionFailure(Class<?>[] parameterTypes, Object[] arguments) throws Exception {
        final Constructor<EclipseLongConcurrentHashSet> constructor =
                EclipseLongConcurrentHashSet.class.getConstructor(parameterTypes);
        final InvocationTargetException failure =
                assertThrows(InvocationTargetException.class, () -> constructor.newInstance(arguments));
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError("the constructor failed without a cause");
        }
        return cause;
    }

    @Test
    void aNullSourceIsRejectedWithTheParameterNamed() throws Exception {
        final Throwable plain = constructionFailure(new Class<?>[] {LongIterable.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("elements must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {LongIterable.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("elements must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoryOfElementsReturnsTheAdapterAndEqualsEclipsesOwnFactory() {
        final LongHashSet eclipse = LongHashSet.newSetWith(1, 2, 3, 4);
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSetWith(1, 2, 3, 4);
        assertEqualBothWays(eclipse, adapter);
        assertEquals(4, adapter.size());
        assertEqualBothWays(LongHashSet.newSetWith(), EclipseLongConcurrentHashSet.newSetWith());
        assertEqualBothWays(LongHashSet.newSetWith(9), EclipseLongConcurrentHashSet.newSetWith(9));
    }

    @Test
    void aRepeatedElementIsHeldOnceAsInEclipsesFactory() {
        final LongHashSet eclipse = LongHashSet.newSetWith(5, 6, 5, 5);
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSetWith(5, 6, 5, 5);
        assertEquals(2, eclipse.size());
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void theFactoryOfAnIterableCopiesItAsTheConstructorDoes() {
        final LongHashSet source = eclipseSource();
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSet(source);
        assertEqualBothWays(source, adapter);
        assertEquals(ELEMENT_COUNT, adapter.size());
        source.add(-1_000_000);
        assertFalse(adapter.contains(-1_000_000));
    }

    @Test
    void theVarargsConstructorEqualsEclipsesSetOfTheSameElements() {
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet(1, 2, 3, 4);
        assertEquals(4, adapter.size());
        assertEqualBothWays(LongHashSet.newSetWith(1, 2, 3, 4), adapter);
        assertEqualBothWays(LongHashSet.newSetWith(), new EclipseLongConcurrentHashSet(new long[0]));
        assertEqualBothWays(LongHashSet.newSetWith(9), new EclipseLongConcurrentHashSet(new long[] {9}));
    }

    @Test
    void theVarargsConstructorHoldsARepeatedElementOnce() {
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet(5, 6, 5, 5);
        assertEquals(2, adapter.size());
        assertEqualBothWays(LongHashSet.newSetWith(5, 6), adapter);
    }

    @Test
    void aNullArrayIsRejectedByTheVarargsConstructorWithTheParameterNamed() throws Exception {
        final Throwable failure = constructionFailure(new Class<?>[] {long[].class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, failure);
        assertEquals("elements must not be null", failure.getMessage());
    }
}
