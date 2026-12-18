// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.IntLongMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the int-long adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseIntLongConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static IntLongHashMap eclipseSource() {
        final IntLongHashMap source = new IntLongHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(IntLongEntryData.keyAt(index), IntLongEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(IntLongMap expected, IntLongMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final IntLongHashMap source = eclipseSource();
        final EclipseIntLongConcurrentHashMap copy = new EclipseIntLongConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseIntLongConcurrentHashMap source = new EclipseIntLongConcurrentHashMap(eclipseSource());
        final EclipseIntLongConcurrentHashMap copy = new EclipseIntLongConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntLongConcurrentHashMap defaulted = new EclipseIntLongConcurrentHashMap(eclipseSource());
        final EclipseIntLongConcurrentHashMap given =
                new EclipseIntLongConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final IntLongHashMap source = eclipseSource();
        final EclipseIntLongConcurrentHashMap copy = new EclipseIntLongConcurrentHashMap(source);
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
        final Constructor<EclipseIntLongConcurrentHashMap> constructor =
                EclipseIntLongConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {IntLongMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {IntLongMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final IntLongHashMap one = IntLongHashMap.newWithKeysValues(1, 10);
        final IntLongHashMap two = IntLongHashMap.newWithKeysValues(1, 10, 2, 20);
        final IntLongHashMap three = IntLongHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final IntLongHashMap four = IntLongHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseIntLongConcurrentHashMap.class,
                EclipseIntLongConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseIntLongConcurrentHashMap.class,
                EclipseIntLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseIntLongConcurrentHashMap.class,
                EclipseIntLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseIntLongConcurrentHashMap.class,
                EclipseIntLongConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final IntLongHashMap eclipse = IntLongHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseIntLongConcurrentHashMap adapter =
                EclipseIntLongConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final int key1 = IntLongEntryData.keyAt(1);
        final int key2 = IntLongEntryData.keyAt(2);
        final int key3 = IntLongEntryData.keyAt(3);
        final int key4 = IntLongEntryData.keyAt(4);
        final long value1 = IntLongEntryData.valueAt(1);
        final long value2 = IntLongEntryData.valueAt(2);
        final long value3 = IntLongEntryData.valueAt(3);
        final long value4 = IntLongEntryData.valueAt(4);

        final EclipseIntLongConcurrentHashMap adapterTwo = new EclipseIntLongConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new IntLongHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseIntLongConcurrentHashMap adapterThree = new EclipseIntLongConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new IntLongHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseIntLongConcurrentHashMap adapterFour = new EclipseIntLongConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new IntLongHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final int key1 = IntLongEntryData.keyAt(1);
        final int key2 = IntLongEntryData.keyAt(2);
        final long first = IntLongEntryData.valueAt(1);
        final long second = IntLongEntryData.valueAt(2);
        final long last = IntLongEntryData.valueAt(3);
        final IntLongHashMap eclipse =
                new IntLongHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseIntLongConcurrentHashMap adapter =
                new EclipseIntLongConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
