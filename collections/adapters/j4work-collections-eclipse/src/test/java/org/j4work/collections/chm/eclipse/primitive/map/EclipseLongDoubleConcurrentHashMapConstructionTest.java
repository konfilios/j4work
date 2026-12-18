// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongDoubleHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the long-double adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseLongDoubleConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static LongDoubleHashMap eclipseSource() {
        final LongDoubleHashMap source = new LongDoubleHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(LongDoubleEntryData.keyAt(index), LongDoubleEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(LongDoubleMap expected, LongDoubleMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final LongDoubleHashMap source = eclipseSource();
        final EclipseLongDoubleConcurrentHashMap copy = new EclipseLongDoubleConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseLongDoubleConcurrentHashMap source = new EclipseLongDoubleConcurrentHashMap(eclipseSource());
        final EclipseLongDoubleConcurrentHashMap copy = new EclipseLongDoubleConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseLongDoubleConcurrentHashMap defaulted = new EclipseLongDoubleConcurrentHashMap(eclipseSource());
        final EclipseLongDoubleConcurrentHashMap given =
                new EclipseLongDoubleConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final LongDoubleHashMap source = eclipseSource();
        final EclipseLongDoubleConcurrentHashMap copy = new EclipseLongDoubleConcurrentHashMap(source);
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
        final Constructor<EclipseLongDoubleConcurrentHashMap> constructor =
                EclipseLongDoubleConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {LongDoubleMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {LongDoubleMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final LongDoubleHashMap one = LongDoubleHashMap.newWithKeysValues(1, 10);
        final LongDoubleHashMap two = LongDoubleHashMap.newWithKeysValues(1, 10, 2, 20);
        final LongDoubleHashMap three = LongDoubleHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final LongDoubleHashMap four = LongDoubleHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class,
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class,
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class,
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class,
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final LongDoubleHashMap eclipse = LongDoubleHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseLongDoubleConcurrentHashMap adapter =
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final long key1 = LongDoubleEntryData.keyAt(1);
        final long key2 = LongDoubleEntryData.keyAt(2);
        final long key3 = LongDoubleEntryData.keyAt(3);
        final long key4 = LongDoubleEntryData.keyAt(4);
        final double value1 = LongDoubleEntryData.valueAt(1);
        final double value2 = LongDoubleEntryData.valueAt(2);
        final double value3 = LongDoubleEntryData.valueAt(3);
        final double value4 = LongDoubleEntryData.valueAt(4);

        final EclipseLongDoubleConcurrentHashMap adapterTwo = new EclipseLongDoubleConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new LongDoubleHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseLongDoubleConcurrentHashMap adapterThree = new EclipseLongDoubleConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new LongDoubleHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseLongDoubleConcurrentHashMap adapterFour = new EclipseLongDoubleConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new LongDoubleHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final long key1 = LongDoubleEntryData.keyAt(1);
        final long key2 = LongDoubleEntryData.keyAt(2);
        final double first = LongDoubleEntryData.valueAt(1);
        final double second = LongDoubleEntryData.valueAt(2);
        final double last = LongDoubleEntryData.valueAt(3);
        final LongDoubleHashMap eclipse =
                new LongDoubleHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseLongDoubleConcurrentHashMap adapter =
                new EclipseLongDoubleConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
