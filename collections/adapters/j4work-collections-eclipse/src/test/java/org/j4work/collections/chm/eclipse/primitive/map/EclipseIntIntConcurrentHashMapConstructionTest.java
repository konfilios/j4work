// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.IntIntMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the int-int adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways with the map it must equal.
 */
class EclipseIntIntConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static IntIntHashMap eclipseSource() {
        final IntIntHashMap source = new IntIntHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(IntIntEntryData.keyAt(index), IntIntEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(IntIntMap expected, IntIntMap actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final IntIntHashMap source = eclipseSource();
        final EclipseIntIntConcurrentHashMap copy = new EclipseIntIntConcurrentHashMap(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseIntIntConcurrentHashMap source = new EclipseIntIntConcurrentHashMap(eclipseSource());
        final EclipseIntIntConcurrentHashMap copy = new EclipseIntIntConcurrentHashMap(source);
        assertEqualBothWays(source, copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntIntConcurrentHashMap defaulted = new EclipseIntIntConcurrentHashMap(eclipseSource());
        final EclipseIntIntConcurrentHashMap given =
                new EclipseIntIntConcurrentHashMap(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final IntIntHashMap source = eclipseSource();
        final EclipseIntIntConcurrentHashMap copy = new EclipseIntIntConcurrentHashMap(source);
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
        final Constructor<EclipseIntIntConcurrentHashMap> constructor =
                EclipseIntIntConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {IntIntMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {IntIntMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactory() {
        final IntIntHashMap one = IntIntHashMap.newWithKeysValues(1, 10);
        final IntIntHashMap two = IntIntHashMap.newWithKeysValues(1, 10, 2, 20);
        final IntIntHashMap three = IntIntHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30);
        final IntIntHashMap four = IntIntHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        assertEqualBothWays(one, assertInstanceOf(EclipseIntIntConcurrentHashMap.class,
                EclipseIntIntConcurrentHashMap.newWithKeysValues(1, 10)));
        assertEqualBothWays(two, assertInstanceOf(EclipseIntIntConcurrentHashMap.class,
                EclipseIntIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20)));
        assertEqualBothWays(three, assertInstanceOf(EclipseIntIntConcurrentHashMap.class,
                EclipseIntIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30)));
        assertEqualBothWays(four, assertInstanceOf(EclipseIntIntConcurrentHashMap.class,
                EclipseIntIntConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40)));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final IntIntHashMap eclipse = IntIntHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        final EclipseIntIntConcurrentHashMap adapter =
                EclipseIntIntConcurrentHashMap.newWithKeysValues(5, 1, 6, 2, 5, 3);
        assertEquals(3, eclipse.get(5));
        assertEquals(3, adapter.get(5));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final int key1 = IntIntEntryData.keyAt(1);
        final int key2 = IntIntEntryData.keyAt(2);
        final int key3 = IntIntEntryData.keyAt(3);
        final int key4 = IntIntEntryData.keyAt(4);
        final int value1 = IntIntEntryData.valueAt(1);
        final int value2 = IntIntEntryData.valueAt(2);
        final int value3 = IntIntEntryData.valueAt(3);
        final int value4 = IntIntEntryData.valueAt(4);

        final EclipseIntIntConcurrentHashMap adapterTwo = new EclipseIntIntConcurrentHashMap();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(new IntIntHashMap().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseIntIntConcurrentHashMap adapterThree = new EclipseIntIntConcurrentHashMap();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new IntIntHashMap().withKeysValues(key1, value1, key2, value2, key3, value3), adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseIntIntConcurrentHashMap adapterFour = new EclipseIntIntConcurrentHashMap();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new IntIntHashMap().withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final int key1 = IntIntEntryData.keyAt(1);
        final int key2 = IntIntEntryData.keyAt(2);
        final int first = IntIntEntryData.valueAt(1);
        final int second = IntIntEntryData.valueAt(2);
        final int last = IntIntEntryData.valueAt(3);
        final IntIntHashMap eclipse =
                new IntIntHashMap().withKeysValues(key1, first, key2, second, key1, last);
        final EclipseIntIntConcurrentHashMap adapter =
                new EclipseIntIntConcurrentHashMap().withKeysValues(key1, first, key2, second, key1, last);
        assertEquals(2, adapter.size());
        assertEquals(last, adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
