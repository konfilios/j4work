// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.IntDoubleMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntDoubleHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the int-double adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseIntDoubleConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static IntDoubleHashMap eclipseSource() {
        final IntDoubleHashMap source = new IntDoubleHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(IntDoubleEntryData.keyAt(index), IntDoubleEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(IntDoubleMap expected, IntDoubleMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final IntDoubleHashMap source = eclipseSource();
        final EclipseIntDoubleConcurrentHashMap copy = new EclipseIntDoubleConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseIntDoubleConcurrentHashMap source = new EclipseIntDoubleConcurrentHashMap(eclipseSource());
        final EclipseIntDoubleConcurrentHashMap copy = new EclipseIntDoubleConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntDoubleConcurrentHashMap defaulted = new EclipseIntDoubleConcurrentHashMap(eclipseSource());
        final EclipseIntDoubleConcurrentHashMap given =
                new EclipseIntDoubleConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final IntDoubleHashMap source = eclipseSource();
        final EclipseIntDoubleConcurrentHashMap copy = new EclipseIntDoubleConcurrentHashMap(source);
        source.put(-1_000_000, 1);
        assertEquals(ENTRY_COUNT, copy.size());
        copy.put(1_000_000, 2);
        assertEquals(ENTRY_COUNT + 1, source.size());
        assertEquals(ENTRY_COUNT + 1, copy.size());
        assertFalse(source.containsKey(1_000_000));
        assertFalse(copy.containsKey(-1_000_000));
    }

    /**
     * Calls the constructor with the given parameter types and arguments by reflection, because the compiler's null
     * checker rejects a literal null for a parameter that does not accept it, and returns what it threw.
     */
    private static Throwable constructionFailure(Class<?>[] parameterTypes, Object[] arguments) throws Exception {
        final Constructor<EclipseIntDoubleConcurrentHashMap> constructor =
                EclipseIntDoubleConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {IntDoubleMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {IntDoubleMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final IntDoubleHashMap one = IntDoubleHashMap.newWithKeysValues(1, 10);
        final IntDoubleHashMap two = IntDoubleHashMap.newWithKeysValues(1, 10, 2, 20);
        final IntDoubleHashMap three = IntDoubleHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final IntDoubleHashMap four = IntDoubleHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseIntDoubleConcurrentHashMap.class,
                EclipseIntDoubleConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseIntDoubleConcurrentHashMap.class,
                EclipseIntDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseIntDoubleConcurrentHashMap.class,
                EclipseIntDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseIntDoubleConcurrentHashMap.class,
                EclipseIntDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final IntDoubleHashMap eclipse = IntDoubleHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseIntDoubleConcurrentHashMap adapter =
                EclipseIntDoubleConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final int key1 = IntDoubleEntryData.keyAt(1);
        final int key2 = IntDoubleEntryData.keyAt(2);
        final int key3 = IntDoubleEntryData.keyAt(3);
        final int key4 = IntDoubleEntryData.keyAt(4);
        final double value1 = IntDoubleEntryData.valueAt(1);
        final double value2 = IntDoubleEntryData.valueAt(2);
        final double value3 = IntDoubleEntryData.valueAt(3);
        final double value4 = IntDoubleEntryData.valueAt(4);

        final EclipseIntDoubleConcurrentHashMap adapterTwo = new EclipseIntDoubleConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new IntDoubleHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseIntDoubleConcurrentHashMap adapterThree = new EclipseIntDoubleConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new IntDoubleHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseIntDoubleConcurrentHashMap adapterFour = new EclipseIntDoubleConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new IntDoubleHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final int key1 = IntDoubleEntryData.keyAt(1);
        final int key2 = IntDoubleEntryData.keyAt(2);
        final double first = IntDoubleEntryData.valueAt(1);
        final double second = IntDoubleEntryData.valueAt(2);
        final double last = IntDoubleEntryData.valueAt(3);
        final IntDoubleHashMap eclipse =
                new IntDoubleHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseIntDoubleConcurrentHashMap adapter =
                new EclipseIntDoubleConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
