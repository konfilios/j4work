// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor and static factory of the int set adapter, each built from Eclipse's own set and from ours and
 * compared by {@code equals} both ways with the set it must equal; the table policy that a constructor keeps; the
 * messages of the arguments that a constructor rejects. How many elements a constructor presizes for cannot be seen
 * through a public method, so that is not tested.
 */
class EclipseIntConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;
    private static final int CAPACITY = 1000;

    private static IntHashSet eclipseSource() {
        final IntHashSet source = new IntHashSet();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            source.add(IntElementData.at(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(IntSet expected, IntSet actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesSetEqualsItBothWays() {
        final IntHashSet source = eclipseSource();
        final EclipseIntConcurrentHashSet copy = new EclipseIntConcurrentHashSet(source);
        assertEquals(ELEMENT_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseIntConcurrentHashSet source = new EclipseIntConcurrentHashSet(eclipseSource());
        final EclipseIntConcurrentHashSet copy = new EclipseIntConcurrentHashSet(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfAnotherKindOfIterableHasItsElements() {
        final IntIterable source = eclipseSource().toSortedList();
        final EclipseIntConcurrentHashSet copy = new EclipseIntConcurrentHashSet(source);
        assertEqualBothWays(eclipseSource(), copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntConcurrentHashSet defaulted = new EclipseIntConcurrentHashSet(eclipseSource());
        final EclipseIntConcurrentHashSet given = new EclipseIntConcurrentHashSet(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void theEmptyConstructorsGiveEmptySetsWithTheDefaultOrTheGivenPolicy() {
        final TablePolicy policy = nonDefaultPolicy();
        assertTrue(new EclipseIntConcurrentHashSet().isEmpty());
        assertTrue(new EclipseIntConcurrentHashSet(CAPACITY).isEmpty());
        assertTrue(new EclipseIntConcurrentHashSet(0).isEmpty());
        assertEquals(TablePolicy.DEFAULT, new EclipseIntConcurrentHashSet().policy());
        assertEquals(TablePolicy.DEFAULT, new EclipseIntConcurrentHashSet(CAPACITY).policy());
        assertEquals(policy, new EclipseIntConcurrentHashSet(policy).policy());
        assertEquals(policy, new EclipseIntConcurrentHashSet(CAPACITY, policy).policy());
        assertTrue(new EclipseIntConcurrentHashSet(policy).isEmpty());
        assertTrue(new EclipseIntConcurrentHashSet(CAPACITY, policy).isEmpty());
    }

    @Test
    void aSetOfASmallCapacityGrowsToHoldMoreElements() {
        final EclipseIntConcurrentHashSet set = new EclipseIntConcurrentHashSet(0);
        final IntHashSet source = eclipseSource();
        source.each(set::add);
        assertEqualBothWays(source, set);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final IntHashSet source = eclipseSource();
        final EclipseIntConcurrentHashSet copy = new EclipseIntConcurrentHashSet(source);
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
                assertThrows(IllegalArgumentException.class, () -> new EclipseIntConcurrentHashSet(-1));
        assertEquals("initialCapacity must not be negative, but was -1", plain.getMessage());
        final IllegalArgumentException withPolicy = assertThrows(IllegalArgumentException.class,
                () -> new EclipseIntConcurrentHashSet(-7, TablePolicy.DEFAULT));
        assertEquals("initialCapacity must not be negative, but was -7", withPolicy.getMessage());
    }

    /**
     * Calls the constructor with the given parameter types and arguments by reflection, because the compiler's null
     * checker rejects a literal null for a parameter that does not accept it, and returns what it threw.
     */
    private static Throwable constructionFailure(Class<?>[] parameterTypes, Object[] arguments) throws Exception {
        final Constructor<EclipseIntConcurrentHashSet> constructor =
                EclipseIntConcurrentHashSet.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {IntIterable.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("elements must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {IntIterable.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("elements must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoryOfElementsReturnsTheAdapterAndEqualsEclipsesOwnFactory() {
        final IntHashSet eclipse = IntHashSet.newSetWith(1, 2, 3, 4);
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSetWith(1, 2, 3, 4);
        assertEqualBothWays(eclipse, adapter);
        assertEquals(4, adapter.size());
        assertEqualBothWays(IntHashSet.newSetWith(), EclipseIntConcurrentHashSet.newSetWith());
        assertEqualBothWays(IntHashSet.newSetWith(9), EclipseIntConcurrentHashSet.newSetWith(9));
    }

    @Test
    void aRepeatedElementIsHeldOnceAsInEclipsesFactory() {
        final IntHashSet eclipse = IntHashSet.newSetWith(5, 6, 5, 5);
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSetWith(5, 6, 5, 5);
        assertEquals(2, eclipse.size());
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void theFactoryOfAnIterableCopiesItAsTheConstructorDoes() {
        final IntHashSet source = eclipseSource();
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSet(source);
        assertEqualBothWays(source, adapter);
        assertEquals(ELEMENT_COUNT, adapter.size());
        source.add(-1_000_000);
        assertFalse(adapter.contains(-1_000_000));
    }

    @Test
    void theVarargsConstructorEqualsEclipsesSetOfTheSameElements() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet(1, 2, 3, 4);
        assertEquals(4, adapter.size());
        assertEqualBothWays(IntHashSet.newSetWith(1, 2, 3, 4), adapter);
        assertEqualBothWays(IntHashSet.newSetWith(), new EclipseIntConcurrentHashSet(new int[0]));
        assertEqualBothWays(IntHashSet.newSetWith(9), new EclipseIntConcurrentHashSet(new int[] {9}));
    }

    @Test
    void theVarargsConstructorHoldsARepeatedElementOnce() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet(5, 6, 5, 5);
        assertEquals(2, adapter.size());
        assertEqualBothWays(IntHashSet.newSetWith(5, 6), adapter);
    }

    @Test
    void aNullArrayIsRejectedByTheVarargsConstructorWithTheParameterNamed() throws Exception {
        final Throwable failure = constructionFailure(new Class<?>[] {int[].class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, failure);
        assertEquals("elements must not be null", failure.getMessage());
    }
}
