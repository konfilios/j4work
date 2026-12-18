// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.LongLongMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongLongHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the long-long adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseLongLongConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static LongLongHashMap eclipseSource() {
        final LongLongHashMap source = new LongLongHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(LongLongEntryData.keyAt(index), LongLongEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(LongLongMap expected, LongLongMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final LongLongHashMap source = eclipseSource();
        final EclipseLongLongConcurrentHashMap copy = new EclipseLongLongConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseLongLongConcurrentHashMap source = new EclipseLongLongConcurrentHashMap(eclipseSource());
        final EclipseLongLongConcurrentHashMap copy = new EclipseLongLongConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseLongLongConcurrentHashMap defaulted = new EclipseLongLongConcurrentHashMap(eclipseSource());
        final EclipseLongLongConcurrentHashMap given =
                new EclipseLongLongConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final LongLongHashMap source = eclipseSource();
        final EclipseLongLongConcurrentHashMap copy = new EclipseLongLongConcurrentHashMap(source);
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
        final Constructor<EclipseLongLongConcurrentHashMap> constructor =
                EclipseLongLongConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {LongLongMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {LongLongMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final LongLongHashMap one = LongLongHashMap.newWithKeysValues(1, 10);
        final LongLongHashMap two = LongLongHashMap.newWithKeysValues(1, 10, 2, 20);
        final LongLongHashMap three = LongLongHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final LongLongHashMap four = LongLongHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseLongLongConcurrentHashMap.class,
                EclipseLongLongConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseLongLongConcurrentHashMap.class,
                EclipseLongLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseLongLongConcurrentHashMap.class,
                EclipseLongLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseLongLongConcurrentHashMap.class,
                EclipseLongLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final LongLongHashMap eclipse = LongLongHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseLongLongConcurrentHashMap adapter =
                EclipseLongLongConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final long key1 = LongLongEntryData.keyAt(1);
        final long key2 = LongLongEntryData.keyAt(2);
        final long key3 = LongLongEntryData.keyAt(3);
        final long key4 = LongLongEntryData.keyAt(4);
        final long value1 = LongLongEntryData.valueAt(1);
        final long value2 = LongLongEntryData.valueAt(2);
        final long value3 = LongLongEntryData.valueAt(3);
        final long value4 = LongLongEntryData.valueAt(4);

        final EclipseLongLongConcurrentHashMap adapterTwo = new EclipseLongLongConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new LongLongHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseLongLongConcurrentHashMap adapterThree = new EclipseLongLongConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new LongLongHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseLongLongConcurrentHashMap adapterFour = new EclipseLongLongConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new LongLongHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final long key1 = LongLongEntryData.keyAt(1);
        final long key2 = LongLongEntryData.keyAt(2);
        final long first = LongLongEntryData.valueAt(1);
        final long second = LongLongEntryData.valueAt(2);
        final long last = LongLongEntryData.valueAt(3);
        final LongLongHashMap eclipse =
                new LongLongHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseLongLongConcurrentHashMap adapter =
                new EclipseLongLongConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
