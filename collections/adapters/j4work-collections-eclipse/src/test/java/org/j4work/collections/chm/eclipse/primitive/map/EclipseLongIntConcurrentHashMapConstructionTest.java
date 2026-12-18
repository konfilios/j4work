// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.LongIntMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongIntHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the long-int adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseLongIntConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static LongIntHashMap eclipseSource() {
        final LongIntHashMap source = new LongIntHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(LongIntEntryData.keyAt(index), LongIntEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(LongIntMap expected, LongIntMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final LongIntHashMap source = eclipseSource();
        final EclipseLongIntConcurrentHashMap copy = new EclipseLongIntConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseLongIntConcurrentHashMap source = new EclipseLongIntConcurrentHashMap(eclipseSource());
        final EclipseLongIntConcurrentHashMap copy = new EclipseLongIntConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseLongIntConcurrentHashMap defaulted = new EclipseLongIntConcurrentHashMap(eclipseSource());
        final EclipseLongIntConcurrentHashMap given =
                new EclipseLongIntConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final LongIntHashMap source = eclipseSource();
        final EclipseLongIntConcurrentHashMap copy = new EclipseLongIntConcurrentHashMap(source);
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
        final Constructor<EclipseLongIntConcurrentHashMap> constructor =
                EclipseLongIntConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {LongIntMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {LongIntMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final LongIntHashMap one = LongIntHashMap.newWithKeysValues(1, 10);
        final LongIntHashMap two = LongIntHashMap.newWithKeysValues(1, 10, 2, 20);
        final LongIntHashMap three = LongIntHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final LongIntHashMap four = LongIntHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseLongIntConcurrentHashMap.class,
                EclipseLongIntConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseLongIntConcurrentHashMap.class,
                EclipseLongIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseLongIntConcurrentHashMap.class,
                EclipseLongIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseLongIntConcurrentHashMap.class,
                EclipseLongIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final LongIntHashMap eclipse = LongIntHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseLongIntConcurrentHashMap adapter =
                EclipseLongIntConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final long key1 = LongIntEntryData.keyAt(1);
        final long key2 = LongIntEntryData.keyAt(2);
        final long key3 = LongIntEntryData.keyAt(3);
        final long key4 = LongIntEntryData.keyAt(4);
        final int value1 = LongIntEntryData.valueAt(1);
        final int value2 = LongIntEntryData.valueAt(2);
        final int value3 = LongIntEntryData.valueAt(3);
        final int value4 = LongIntEntryData.valueAt(4);

        final EclipseLongIntConcurrentHashMap adapterTwo = new EclipseLongIntConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new LongIntHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseLongIntConcurrentHashMap adapterThree = new EclipseLongIntConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new LongIntHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseLongIntConcurrentHashMap adapterFour = new EclipseLongIntConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new LongIntHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final long key1 = LongIntEntryData.keyAt(1);
        final long key2 = LongIntEntryData.keyAt(2);
        final int first = LongIntEntryData.valueAt(1);
        final int second = LongIntEntryData.valueAt(2);
        final int last = LongIntEntryData.valueAt(3);
        final LongIntHashMap eclipse =
                new LongIntHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseLongIntConcurrentHashMap adapter =
                new EclipseLongIntConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
