package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The constructors and the static factories of the set: each builds an empty or a filled set of the class itself, the
 * collection forms copy and share nothing with their source, the load-factor forms take the factor as the growth load
 * factor of the table policy and reject, with the message of the policy, what the policy rejects (which is not what
 * {@code UnifiedSet} rejects), a negative capacity and a null source are rejected with the parameter named, and
 * {@code clone()} and {@code newEmpty()} keep the table policy.
 */
class EclipseObjectConcurrentHashSetConstructionTest {

    private static final int ELEMENT_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;
    private static final float ACCEPTED_FACTOR = 0.5f;
    private static final String FACTOR_MESSAGE_START = "growthLoadFactor must be above 0.25 and at most 1.0, but was ";
    private static final String CAPACITY_MESSAGE = "initialCapacity must not be negative, but was -1";

    private static List<@Nullable Integer> sourceElements() {
        final List<@Nullable Integer> elements = Lists.mutable.empty();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            elements.add(element);
        }
        elements.add(null);
        return elements;
    }

    private static TablePolicy nonDefaultPolicy() {
        return TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
    }

    private static void assertEqualBothWays(Set<@Nullable Integer> expected, Set<@Nullable Integer> actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    private static Throwable reflectedFailureOf(Executable call) {
        final InvocationTargetException failure = assertThrows(InvocationTargetException.class, call);
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError("the call failed without a cause");
        }
        return cause;
    }

    @Test
    void everyConstructorBuildsAnEmptySetOrACopyOfTheClassItself() {
        assertTrue(new EclipseObjectConcurrentHashSet<String>().isEmpty());
        assertTrue(new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT).isEmpty());
        assertTrue(new EclipseObjectConcurrentHashSet<String>(0).isEmpty());
        assertTrue(new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, ACCEPTED_FACTOR).isEmpty());
        assertTrue(new EclipseObjectConcurrentHashSet<String>(TablePolicy.DEFAULT).isEmpty());
        assertTrue(new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, nonDefaultPolicy()).isEmpty());
        final EclipseObjectConcurrentHashSet<@Nullable Integer> copy =
                new EclipseObjectConcurrentHashSet<>(sourceElements());
        assertEquals(ELEMENT_COUNT + 1, copy.size());
        assertTrue(copy.contains(null));
    }

    @Test
    void aPresizedSetTakesTheElementsItWasSizedForAndEqualsTheOneThatGrewByItself() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> presized =
                new EclipseObjectConcurrentHashSet<>(ELEMENT_COUNT + 1);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> grown = new EclipseObjectConcurrentHashSet<>();
        presized.addAll(sourceElements());
        grown.addAll(sourceElements());
        assertEquals(ELEMENT_COUNT + 1, presized.size());
        assertEqualBothWays(grown, presized);
    }

    @Test
    void theCopyConstructorsEqualTheirSourceBothWaysWhetherItIsOursOrEclipsesOrTheJdks() {
        final List<@Nullable Integer> elements = sourceElements();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> ours =
                new EclipseObjectConcurrentHashSet<>(elements);
        final List<Set<@Nullable Integer>> sources =
                List.of(UnifiedSet.newSet(elements), new HashSet<>(elements), ours);
        for (Set<@Nullable Integer> source : sources) {
            final EclipseObjectConcurrentHashSet<@Nullable Integer> copy =
                    new EclipseObjectConcurrentHashSet<>(source);
            assertEqualBothWays(source, copy);
            assertEquals(TablePolicy.DEFAULT, copy.policy());
        }
        assertEqualBothWays(ours, new EclipseObjectConcurrentHashSet<>(elements));
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> defaulted =
                new EclipseObjectConcurrentHashSet<>(sourceElements());
        final EclipseObjectConcurrentHashSet<@Nullable Integer> given =
                new EclipseObjectConcurrentHashSet<>(sourceElements(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(defaulted, given);
        assertEquals(policy, new EclipseObjectConcurrentHashSet<String>(policy).policy());
        assertEquals(policy, new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, policy).policy());
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> source =
                new EclipseObjectConcurrentHashSet<>(sourceElements());
        final EclipseObjectConcurrentHashSet<@Nullable Integer> copy = new EclipseObjectConcurrentHashSet<>(source);
        source.add(-1);
        assertEquals(ELEMENT_COUNT + 1, copy.size());
        assertFalse(copy.contains(-1));
        copy.add(-2);
        assertEquals(ELEMENT_COUNT + 2, source.size());
        assertFalse(source.contains(-2));
    }

    @Test
    void theFactoriesReturnTheClassItselfAndMatchTheirConstructors() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> empty = EclipseObjectConcurrentHashSet.newSet();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> sized =
                EclipseObjectConcurrentHashSet.newSet(ELEMENT_COUNT);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> factored =
                EclipseObjectConcurrentHashSet.newSet(ELEMENT_COUNT, ACCEPTED_FACTOR);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> copied =
                EclipseObjectConcurrentHashSet.newSet(sourceElements());
        for (EclipseObjectConcurrentHashSet<@Nullable Integer> set : List.of(empty, sized, factored, copied)) {
            assertEquals(EclipseObjectConcurrentHashSet.class, set.getClass());
        }
        assertTrue(empty.isEmpty());
        assertTrue(sized.isEmpty());
        assertTrue(factored.isEmpty());
        assertEquals(TablePolicy.DEFAULT, empty.policy());
        assertEquals(TablePolicy.DEFAULT, sized.policy());
        assertEqualBothWays(UnifiedSet.newSet(sourceElements()), copied);
    }

    @Test
    void newSetWithHoldsItsElementsAndEqualsUnifiedSetsBothWays() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> none = EclipseObjectConcurrentHashSet.newSetWith();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> several =
                EclipseObjectConcurrentHashSet.newSetWith(1, 2, 3);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> withNull =
                EclipseObjectConcurrentHashSet.newSetWith(1, null, 3);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> duplicates =
                EclipseObjectConcurrentHashSet.newSetWith(4, 5, 4, null, 5, null);
        for (EclipseObjectConcurrentHashSet<@Nullable Integer> set : List.of(none, several, withNull, duplicates)) {
            assertEquals(EclipseObjectConcurrentHashSet.class, set.getClass());
        }
        assertTrue(none.isEmpty());
        assertEquals(3, several.size());
        assertEquals(3, withNull.size());
        assertEquals(3, duplicates.size());
        assertEqualBothWays(UnifiedSet.<@Nullable Integer>newSetWith(), none);
        assertEqualBothWays(UnifiedSet.<@Nullable Integer>newSetWith(1, 2, 3), several);
        assertEqualBothWays(UnifiedSet.<@Nullable Integer>newSetWith(1, null, 3), withNull);
        assertEqualBothWays(UnifiedSet.<@Nullable Integer>newSetWith(4, 5, 4, null, 5, null), duplicates);
    }

    @Test
    void theFactoryOfAnIterableTakesACollectionARichIterableThatIsNoCollectionAndAPlainIterable() {
        final List<@Nullable Integer> elements = sourceElements();
        final Iterable<@Nullable Integer> plain = () -> elements.iterator();
        final MutableList<@Nullable Integer> list = Lists.mutable.withAll(elements);
        final Iterable<@Nullable Integer> lazy = list.asLazy();
        final Set<@Nullable Integer> expected = new HashSet<>(elements);
        assertFalse(lazy instanceof Collection);
        assertEqualBothWays(expected, EclipseObjectConcurrentHashSet.newSet(elements));
        assertEqualBothWays(expected, EclipseObjectConcurrentHashSet.newSet(lazy));
        assertEqualBothWays(expected, EclipseObjectConcurrentHashSet.newSet(plain));
    }

    @Test
    void aLoadFactorTheTablePolicyAcceptsIsItsGrowthLoadFactor() {
        final TablePolicy expected = TablePolicy.DEFAULT.withGrowthLoadFactor(ACCEPTED_FACTOR);
        assertEquals(ACCEPTED_FACTOR, expected.growthLoadFactor());
        assertEquals(expected, new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, ACCEPTED_FACTOR).policy());
        assertEquals(expected, EclipseObjectConcurrentHashSet.newSet(ELEMENT_COUNT, ACCEPTED_FACTOR).policy());
        assertEquals(1.0f, new EclipseObjectConcurrentHashSet<String>(0, 1.0f).policy().growthLoadFactor());
        assertEquals(TablePolicy.DEFAULT, new EclipseObjectConcurrentHashSet<String>(0, 0.75f).policy());
    }

    @Test
    void aLoadFactorOfOneQuarterOrZeroIsRejectedWithTheMessageOfThePolicyAlthoughUnifiedSetTakesTheQuarter() {
        assertTrue(new UnifiedSet<String>(ELEMENT_COUNT, 0.25f).isEmpty());
        final IllegalArgumentException quarterByConstructor = assertThrows(IllegalArgumentException.class,
                () -> new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, 0.25f));
        final IllegalArgumentException quarterByFactory = assertThrows(IllegalArgumentException.class,
                () -> EclipseObjectConcurrentHashSet.newSet(ELEMENT_COUNT, 0.25f));
        final IllegalArgumentException zeroByConstructor = assertThrows(IllegalArgumentException.class,
                () -> new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, 0.0f));
        final IllegalArgumentException zeroByFactory = assertThrows(IllegalArgumentException.class,
                () -> EclipseObjectConcurrentHashSet.newSet(ELEMENT_COUNT, 0.0f));
        final IllegalArgumentException aboveOne = assertThrows(IllegalArgumentException.class,
                () -> new EclipseObjectConcurrentHashSet<String>(ELEMENT_COUNT, 1.5f));
        assertEquals(FACTOR_MESSAGE_START + "0.25", quarterByConstructor.getMessage());
        assertEquals(FACTOR_MESSAGE_START + "0.25", quarterByFactory.getMessage());
        assertEquals(FACTOR_MESSAGE_START + "0.0", zeroByConstructor.getMessage());
        assertEquals(FACTOR_MESSAGE_START + "0.0", zeroByFactory.getMessage());
        assertEquals(FACTOR_MESSAGE_START + "1.5", aboveOne.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new UnifiedSet<String>(ELEMENT_COUNT, 0.0f));
    }

    @Test
    void aNegativeCapacityIsRejectedWithTheParameterNamedByEveryForm() {
        final List<Executable> forms = List.of(
                () -> new EclipseObjectConcurrentHashSet<String>(-1),
                () -> new EclipseObjectConcurrentHashSet<String>(-1, ACCEPTED_FACTOR),
                () -> new EclipseObjectConcurrentHashSet<String>(-1, TablePolicy.DEFAULT),
                () -> EclipseObjectConcurrentHashSet.newSet(-1),
                () -> EclipseObjectConcurrentHashSet.newSet(-1, ACCEPTED_FACTOR));
        for (Executable form : forms) {
            final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, form);
            assertEquals(CAPACITY_MESSAGE, failure.getMessage());
        }
    }

    /**
     * Calls the constructors and the factory with a null source by reflection, because the compiler's null checker
     * rejects a literal null for a parameter that does not accept it.
     */
    @Test
    void aNullSourceIsRejectedWithTheParameterNamed() throws Exception {
        final Class<?> adapter = EclipseObjectConcurrentHashSet.class;
        final Constructor<?> plain = adapter.getConstructor(Collection.class);
        final Constructor<?> withPolicy = adapter.getConstructor(Collection.class, TablePolicy.class);
        final Method factory = adapter.getMethod("newSet", Iterable.class);
        final Throwable plainFailure = reflectedFailureOf(() -> plain.newInstance(new Object[] {null}));
        final Throwable policyFailure = reflectedFailureOf(() -> withPolicy.newInstance(null, TablePolicy.DEFAULT));
        final Throwable factoryFailure = reflectedFailureOf(() -> factory.invoke(null, new Object[] {null}));
        assertInstanceOf(NullPointerException.class, plainFailure);
        assertInstanceOf(NullPointerException.class, policyFailure);
        assertInstanceOf(NullPointerException.class, factoryFailure);
        assertEquals("collection must not be null", plainFailure.getMessage());
        assertEquals("collection must not be null", policyFailure.getMessage());
        assertEquals("source must not be null", factoryFailure.getMessage());
    }

    @Test
    void aNullPolicyIsRejectedWithTheParameterNamedByTheCopyConstructor() throws Exception {
        final Constructor<?> withPolicy =
                EclipseObjectConcurrentHashSet.class.getConstructor(Collection.class, TablePolicy.class);
        final Throwable failure = reflectedFailureOf(() -> withPolicy.newInstance(sourceElements(), null));
        assertInstanceOf(NullPointerException.class, failure);
        assertEquals("policy", failure.getMessage());
    }

    @Test
    void cloneIsACopyThatKeepsThePolicyAndNewEmptyIsAnEmptySetWithThatPolicy() {
        final TablePolicy policy = nonDefaultPolicy();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set =
                new EclipseObjectConcurrentHashSet<>(sourceElements(), policy);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> clone = set.clone();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> empty = set.newEmpty();
        final EclipseObjectConcurrentHashSet<@Nullable Integer> emptySized = set.newEmpty(ELEMENT_COUNT);
        assertNotSame(set, clone);
        assertNotSame(set, empty);
        assertEquals(EclipseObjectConcurrentHashSet.class, clone.getClass());
        assertEquals(EclipseObjectConcurrentHashSet.class, empty.getClass());
        assertEquals(EclipseObjectConcurrentHashSet.class, emptySized.getClass());
        assertEquals(policy, clone.policy());
        assertEquals(policy, empty.policy());
        assertEquals(policy, emptySized.policy());
        assertEqualBothWays(set, clone);
        assertTrue(empty.isEmpty());
        assertTrue(emptySized.isEmpty());
        clone.add(-1);
        clone.remove(null);
        empty.add(-2);
        assertEquals(ELEMENT_COUNT + 1, set.size());
        assertFalse(set.contains(-1));
        assertTrue(set.contains(null));
        assertFalse(set.contains(-2));
    }

    @Test
    void aSourceWithNullAmongItsElementsIsCopiedWithTheNull() {
        final List<@Nullable Integer> source = Arrays.asList(1, null, 3);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> copy = new EclipseObjectConcurrentHashSet<>(source);
        assertEquals(3, copy.size());
        assertTrue(copy.contains(null));
        assertEquals(new HashSet<>(Arrays.asList(1, null, 3)), copy);
    }
}
