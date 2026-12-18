// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.eclipse.collections.api.map.primitive.IntObjectMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntObjectHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The copy constructors and the static factories of the int-object adapter, each built from Eclipse's own map and
 * from ours and compared by {@code equals} both ways with the map it must equal. The sources hold null values, which
 * the copies must hold too.
 */
class EclipseIntObjectConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;
    private static final int FIRST_KEY = 5;
    private static final int SECOND_KEY = 6;
    private static final int THIRD_KEY = 7;
    private static final int FOURTH_KEY = 8;

    private static IntObjectHashMap<@Nullable String> eclipseSource() {
        final IntObjectHashMap<@Nullable String> source = new IntObjectHashMap<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            source.put(IntObjectEntryData.keyAt(index), IntObjectEntryData.valueAt(index));
        }
        return source;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(
            IntObjectMap<@Nullable String> expected, IntObjectMap<@Nullable String> actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    private static void assertHoldsTheNulls(IntObjectMap<@Nullable String> copy) {
        final int nullKey = IntObjectEntryData.keyAt(0);
        assertTrue(copy.containsKey(nullKey), "the key of a null value is present");
        assertNull(copy.get(nullKey));
        assertTrue(copy.containsValue(null), "a null value is present");
        assertEquals("value-1", copy.get(IntObjectEntryData.keyAt(1)));
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWaysAndHoldsItsNulls() {
        final IntObjectHashMap<@Nullable String> source = eclipseSource();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> copy =
                new EclipseIntObjectConcurrentHashMap<>(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
        assertHoldsTheNulls(copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWaysAndHoldsItsNulls() {
        final EclipseIntObjectConcurrentHashMap<@Nullable String> source =
                new EclipseIntObjectConcurrentHashMap<>(eclipseSource());
        final EclipseIntObjectConcurrentHashMap<@Nullable String> copy =
                new EclipseIntObjectConcurrentHashMap<>(source);
        assertEqualBothWays(source, copy);
        assertEqualBothWays(eclipseSource(), copy);
        assertHoldsTheNulls(copy);
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> defaulted =
                new EclipseIntObjectConcurrentHashMap<>(eclipseSource());
        final EclipseIntObjectConcurrentHashMap<@Nullable String> given =
                new EclipseIntObjectConcurrentHashMap<>(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
        assertHoldsTheNulls(given);
    }

    @Test
    void theOtherConstructorsMakeEmptyMapsWithTheirPolicy() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> plain =
                new EclipseIntObjectConcurrentHashMap<>();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> sized =
                new EclipseIntObjectConcurrentHashMap<>(ENTRY_COUNT);
        final EclipseIntObjectConcurrentHashMap<@Nullable String> policed =
                new EclipseIntObjectConcurrentHashMap<>(policy);
        final EclipseIntObjectConcurrentHashMap<@Nullable String> both =
                new EclipseIntObjectConcurrentHashMap<>(ENTRY_COUNT, policy);
        assertTrue(plain.isEmpty());
        assertTrue(sized.isEmpty());
        assertTrue(policed.isEmpty());
        assertTrue(both.isEmpty());
        assertEquals(TablePolicy.DEFAULT, plain.policy());
        assertEquals(TablePolicy.DEFAULT, sized.policy());
        assertEquals(policy, policed.policy());
        assertEquals(policy, both.policy());
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final IntObjectHashMap<@Nullable String> source = eclipseSource();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> copy =
                new EclipseIntObjectConcurrentHashMap<>(source);
        source.put(-1_000_000, "source only");
        assertEquals(ENTRY_COUNT, copy.size());
        copy.put(1_000_000, null);
        assertEquals(ENTRY_COUNT + 1, source.size());
        assertEquals(ENTRY_COUNT + 1, copy.size());
        assertFalse(source.containsKey(1_000_000));
        assertFalse(copy.containsKey(-1_000_000));
        assertTrue(copy.containsKey(1_000_000));
    }

    /**
     * Calls the constructor with the given parameter types and arguments by reflection, because the compiler's null
     * checker rejects a literal null for a parameter that does not accept it, and returns what it threw.
     */
    private static Throwable constructionFailure(Class<?>[] parameterTypes, Object[] arguments) throws Exception {
        final Constructor<?> constructor =
                EclipseIntObjectConcurrentHashMap.class.getConstructor(parameterTypes);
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
        final Throwable plain = constructionFailure(new Class<?>[] {IntObjectMap.class}, new Object[] {null});
        assertInstanceOf(NullPointerException.class, plain);
        assertEquals("map must not be null", plain.getMessage());
        final Throwable withPolicy = constructionFailure(new Class<?>[] {IntObjectMap.class, TablePolicy.class},
                new Object[] {null, TablePolicy.DEFAULT});
        assertInstanceOf(NullPointerException.class, withPolicy);
        assertEquals("map must not be null", withPolicy.getMessage());
    }

    @Test
    void newMapReturnsAnEmptyAdapterAndTheCopyFormCopiesLikeTheConstructor() {
        final EclipseIntObjectConcurrentHashMap<@Nullable String> empty =
                EclipseIntObjectConcurrentHashMap.newMap();
        assertTrue(empty.isEmpty());
        final IntObjectHashMap<@Nullable String> source = eclipseSource();
        final EclipseIntObjectConcurrentHashMap<@Nullable String> copy =
                EclipseIntObjectConcurrentHashMap.newMap(source);
        assertEqualBothWays(source, copy);
        assertHoldsTheNulls(copy);
    }

    @Test
    void theFactoriesWithOneToFourPairsReturnTheAdapterAndEqualEclipsesOwnFactoryAlsoWithNulls() {
        final IntObjectHashMap<@Nullable String> one = IntObjectHashMap.newWithKeysValues(FIRST_KEY, null);
        final IntObjectHashMap<@Nullable String> two =
                IntObjectHashMap.newWithKeysValues(FIRST_KEY, "a", SECOND_KEY, null);
        final IntObjectHashMap<@Nullable String> three =
                IntObjectHashMap.newWithKeysValues(FIRST_KEY, "a", SECOND_KEY, null, THIRD_KEY, "c");
        final IntObjectHashMap<@Nullable String> four = IntObjectHashMap.newWithKeysValues(
                FIRST_KEY, null, SECOND_KEY, "b", THIRD_KEY, null, FOURTH_KEY, "d");
        final EclipseIntObjectConcurrentHashMap<@Nullable String> oneBuilt =
                EclipseIntObjectConcurrentHashMap.newWithKeysValues(FIRST_KEY, null);
        final EclipseIntObjectConcurrentHashMap<@Nullable String> twoBuilt =
                EclipseIntObjectConcurrentHashMap.newWithKeysValues(FIRST_KEY, "a", SECOND_KEY, null);
        final EclipseIntObjectConcurrentHashMap<@Nullable String> threeBuilt =
                EclipseIntObjectConcurrentHashMap.newWithKeysValues(
                        FIRST_KEY, "a", SECOND_KEY, null, THIRD_KEY, "c");
        final EclipseIntObjectConcurrentHashMap<@Nullable String> fourBuilt =
                EclipseIntObjectConcurrentHashMap.newWithKeysValues(
                        FIRST_KEY, null, SECOND_KEY, "b", THIRD_KEY, null, FOURTH_KEY, "d");
        assertEquals(EclipseIntObjectConcurrentHashMap.class, oneBuilt.getClass());
        assertEqualBothWays(one, oneBuilt);
        assertEqualBothWays(two, twoBuilt);
        assertEqualBothWays(three, threeBuilt);
        assertEqualBothWays(four, fourBuilt);
        assertEquals(4, fourBuilt.size());
        assertTrue(fourBuilt.containsKey(THIRD_KEY));
    }

    @Test
    void aRepeatedKeyKeepsTheLastValueAsEclipsesFactoryDoes() {
        final IntObjectHashMap<@Nullable String> eclipse =
                IntObjectHashMap.newWithKeysValues(FIRST_KEY, "x", SECOND_KEY, "y", FIRST_KEY, null);
        final EclipseIntObjectConcurrentHashMap<@Nullable String> adapter =
                EclipseIntObjectConcurrentHashMap.newWithKeysValues(
                        FIRST_KEY, "x", SECOND_KEY, "y", FIRST_KEY, null);
        assertNull(eclipse.get(FIRST_KEY));
        assertNull(adapter.get(FIRST_KEY));
        assertTrue(adapter.containsKey(FIRST_KEY));
        assertEquals(2, adapter.size());
        assertEqualBothWays(eclipse, adapter);
    }

    @Test
    void withKeysValuesForTwoThreeAndFourPairsEqualsEclipsesMapAndReturnsTheSameInstance() {
        final int key1 = IntObjectEntryData.keyAt(1);
        final int key2 = IntObjectEntryData.keyAt(2);
        final int key3 = IntObjectEntryData.keyAt(3);
        final int key4 = IntObjectEntryData.keyAt(4);
        final String value1 = "value-1";
        final String value2 = "value-2";
        final String value3 = "value-3";
        final String value4 = "value-4";

        final EclipseIntObjectConcurrentHashMap<@Nullable String> adapterTwo =
                new EclipseIntObjectConcurrentHashMap<>();
        assertSame(adapterTwo, adapterTwo.withKeysValues(key1, value1, key2, value2));
        assertEqualBothWays(
                new IntObjectHashMap<@Nullable String>().withKeysValues(key1, value1, key2, value2), adapterTwo);
        assertEquals(2, adapterTwo.size());

        final EclipseIntObjectConcurrentHashMap<@Nullable String> adapterThree =
                new EclipseIntObjectConcurrentHashMap<>();
        assertSame(adapterThree, adapterThree.withKeysValues(key1, value1, key2, value2, key3, value3));
        assertEqualBothWays(
                new IntObjectHashMap<@Nullable String>().withKeysValues(key1, value1, key2, value2, key3, value3),
                adapterThree);
        assertEquals(3, adapterThree.size());

        final EclipseIntObjectConcurrentHashMap<@Nullable String> adapterFour =
                new EclipseIntObjectConcurrentHashMap<>();
        assertSame(adapterFour, adapterFour.withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4));
        assertEqualBothWays(
                new IntObjectHashMap<@Nullable String>()
                        .withKeysValues(key1, value1, key2, value2, key3, value3, key4, value4),
                adapterFour);
        assertEquals(4, adapterFour.size());
    }

    @Test
    void withKeysValuesKeepsTheLastValueOfARepeatedKeyAsEclipseDoes() {
        final int key1 = IntObjectEntryData.keyAt(1);
        final int key2 = IntObjectEntryData.keyAt(2);
        final IntObjectHashMap<@Nullable String> eclipse = new IntObjectHashMap<>();
        eclipse.withKeysValues(key1, "first", key2, "second", key1, "last");
        final EclipseIntObjectConcurrentHashMap<@Nullable String> adapter = new EclipseIntObjectConcurrentHashMap<>();
        adapter.withKeysValues(key1, "first", key2, "second", key1, "last");
        assertEquals(2, adapter.size());
        assertEquals("last", adapter.get(key1));
        assertEqualBothWays(eclipse, adapter);
    }
}
