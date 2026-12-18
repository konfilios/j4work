package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.collections.impl.map.mutable.ConcurrentHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The copy constructors and the static factories of the generic adapter, each built from Eclipse's own map and from
 * ours and compared by {@code equals} both ways.
 */
class EclipseObjectObjectConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 300;
    private static final int NON_DEFAULT_LENGTH = 64;

    private static ConcurrentHashMap<String, Integer> eclipseSource() {
        final ConcurrentHashMap<String, Integer> source = new ConcurrentHashMap<>();
        for (int count = 0; count < ENTRY_COUNT; count++) {
            source.put("key" + count, count);
        }
        return source;
    }

    private static void assertEqualBothWays(Map<String, Integer> expected, Map<String, Integer> actual) {
        assertEquals(expected, actual);
        assertEquals(actual, expected);
        assertEquals(expected.hashCode(), actual.hashCode());
    }

    @Test
    void theCopyOfEclipsesMapEqualsItBothWays() {
        final ConcurrentHashMap<String, Integer> source = eclipseSource();
        final EclipseObjectObjectConcurrentHashMap<String, Integer> copy =
                new EclipseObjectObjectConcurrentHashMap<>(source);
        assertEquals(ENTRY_COUNT, copy.size());
        assertEqualBothWays(source, copy);
    }

    @Test
    void theCopyOfOurOwnAdapterEqualsItBothWays() {
        final EclipseObjectObjectConcurrentHashMap<String, Integer> source =
                new EclipseObjectObjectConcurrentHashMap<>(eclipseSource());
        assertEqualBothWays(source, new EclipseObjectObjectConcurrentHashMap<>(source));
    }

    @Test
    void theDefaultCopyUsesTheDefaultPolicyAndThePolicyFormKeepsTheGivenOne() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(NON_DEFAULT_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final EclipseObjectObjectConcurrentHashMap<String, Integer> defaulted =
                new EclipseObjectObjectConcurrentHashMap<>(eclipseSource());
        final EclipseObjectObjectConcurrentHashMap<String, Integer> given =
                new EclipseObjectObjectConcurrentHashMap<>(eclipseSource(), policy);
        assertEquals(TablePolicy.DEFAULT, defaulted.policy());
        assertEquals(policy, given.policy());
        assertEqualBothWays(eclipseSource(), given);
    }

    @Test
    void aCopyIsIndependentOfItsSourceInBothDirections() {
        final ConcurrentHashMap<String, Integer> source = eclipseSource();
        final EclipseObjectObjectConcurrentHashMap<String, Integer> copy =
                new EclipseObjectObjectConcurrentHashMap<>(source);
        source.put("added to the source", 1);
        assertEquals(ENTRY_COUNT, copy.size());
        copy.put("added to the copy", 2);
        assertEquals(ENTRY_COUNT + 1, source.size());
        assertFalse(source.containsKey("added to the copy"));
        assertFalse(copy.containsKey("added to the source"));
    }

    private static Throwable failureOf(Executable call) {
        final InvocationTargetException failure = assertThrows(InvocationTargetException.class, call);
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError("the constructor failed without a cause");
        }
        return cause;
    }

    /**
     * Calls the constructor and the factory with a null source by reflection, because the compiler's null checker
     * rejects a literal null for a parameter that does not accept it.
     */
    @Test
    void aNullSourceIsRejectedWithTheParameterNamed() throws Exception {
        final Class<?> adapter = EclipseObjectObjectConcurrentHashMap.class;
        final Constructor<?> plain = adapter.getConstructor(Map.class);
        final Constructor<?> withPolicy =
                adapter.getConstructor(Map.class, TablePolicy.class);
        final Method factory = adapter.getMethod("newMap", Map.class);
        final Throwable plainFailure = failureOf(() -> plain.newInstance(new Object[] {null}));
        final Throwable policyFailure = failureOf(() -> withPolicy.newInstance(null, TablePolicy.DEFAULT));
        final Throwable factoryFailure = failureOf(() -> factory.invoke(null, new Object[] {null}));
        for (Throwable failure : List.of(plainFailure, policyFailure, factoryFailure)) {
            assertInstanceOf(NullPointerException.class, failure);
            assertEquals("map must not be null", failure.getMessage());
        }
    }

    @Test
    void aSourceWithANullKeyOrANullValueIsRejected() {
        final Map<String, Integer> nullKey = new HashMap<>();
        nullKey.put(null, 1);
        final Map<String, Integer> nullValue = new HashMap<>();
        nullValue.put("key", null);
        assertThrows(NullPointerException.class, () -> new EclipseObjectObjectConcurrentHashMap<>(nullKey));
        assertThrows(NullPointerException.class, () -> new EclipseObjectObjectConcurrentHashMap<>(nullValue));
        assertThrows(NullPointerException.class, () -> EclipseObjectObjectConcurrentHashMap.newMap(nullKey));
        assertThrows(NullPointerException.class, () -> EclipseObjectObjectConcurrentHashMap.newMap(nullValue));
    }

    @Test
    void theFactoriesReturnTheAdapterAndMatchEclipsesOwnFactories() {
        final EclipseObjectObjectConcurrentHashMap<String, Integer> empty =
                EclipseObjectObjectConcurrentHashMap.newMap();
        final EclipseObjectObjectConcurrentHashMap<String, Integer> sized =
                EclipseObjectObjectConcurrentHashMap.newMap(ENTRY_COUNT);
        final EclipseObjectObjectConcurrentHashMap<String, Integer> copied =
                EclipseObjectObjectConcurrentHashMap.newMap(eclipseSource());
        assertEquals(EclipseObjectObjectConcurrentHashMap.class, empty.getClass());
        assertEquals(EclipseObjectObjectConcurrentHashMap.class, sized.getClass());
        assertEquals(EclipseObjectObjectConcurrentHashMap.class, copied.getClass());
        assertEqualBothWays(ConcurrentHashMap.<String, Integer>newMap(), empty);
        assertEqualBothWays(ConcurrentHashMap.<String, Integer>newMap(ENTRY_COUNT), sized);
        assertEqualBothWays(ConcurrentHashMap.newMap(eclipseSource()), copied);
    }
}
