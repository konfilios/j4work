package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.benchmarks.subject.PrimitiveMapArm;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.junit.jupiter.api.Test;

/**
 * The arms {@code adapter}, {@code adapterDirect} and {@code eclipseSynchronized} reach the primitive map comparison
 * through the provider registered as a service, and do the same logical work as the built-in {@code j4work} arm on
 * the same sequence.
 */
class EclipseAdapterMapArmProviderTest {

    private static final List<String> ARMS = List.of("adapter", "adapterDirect", "eclipseSynchronized");
    private static final int KEYS = 1000;

    private static long key(int index) {
        return index * 7919L;
    }

    private static PrimitiveMapArm populated(String impl) {
        final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 2 * KEYS);
        for (int index = 0; index < KEYS; index++) {
            assertEquals(PrimitiveMapArm.ABSENT, arm.store().applyAsLong(key(index), index), impl);
        }
        return arm;
    }

    @Test
    void eachArmStoresAndFindsAValueThroughTheRegisteredProvider() {
        for (final String impl : ARMS) {
            final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 16);
            assertEquals(PrimitiveMapArm.ABSENT, arm.lookup().applyAsLong(7), impl + " absent before the put");
            assertEquals(PrimitiveMapArm.ABSENT, arm.store().applyAsLong(7, 70), impl + " previous of a new key");
            assertEquals(70, arm.lookup().applyAsLong(7), impl);
            assertEquals(70, arm.store().applyAsLong(7, 71), impl + " previous of an old key");
            assertEquals(1, arm.count().getAsInt(), impl);
        }
    }

    @Test
    void theProviderListsThreeArms() {
        assertEquals(Set.copyOf(ARMS), new EclipseAdapterMapArmProvider().arms().keySet());
    }

    @Test
    void theRootsAreTheAdapterAndAnEclipseMapThatIsNotTheAdapter() {
        assertTrue(PrimitiveMapArm.create("adapter", 16).root() instanceof EclipseIntIntConcurrentHashMap);
        assertTrue(PrimitiveMapArm.create("adapterDirect", 16).root() instanceof EclipseIntIntConcurrentHashMap);
        assertFalse(PrimitiveMapArm.create("eclipseSynchronized", 16).root()
                instanceof EclipseIntIntConcurrentHashMap);
    }

    @Test
    void everySupportedOperationGivesTheResultsOfTheJ4workArmOnTheSameSequence() {
        for (final String impl : ARMS) {
            final PrimitiveMapArm reference = populated("j4work");
            final PrimitiveMapArm arm = populated(impl);
            for (int index = 0; index < KEYS; index += 3) {
                final long present = key(index);
                final long absent = present + 1;
                assertEquals(reference.lookup().applyAsLong(present), arm.lookup().applyAsLong(present), impl);
                assertEquals(reference.lookup().applyAsLong(absent), arm.lookup().applyAsLong(absent), impl);
                assertEquals(reference.increment().applyAsLong(present), arm.increment().applyAsLong(present), impl);
                assertEquals(reference.compute().applyAsLong(present), arm.compute().applyAsLong(present), impl);
                assertEquals(reference.removeThenPut().applyAsLong(present, index + 1L),
                        arm.removeThenPut().applyAsLong(present, index + 1L), impl + " removed value");
                assertEquals(reference.store().applyAsLong(absent, index), arm.store().applyAsLong(absent, index),
                        impl + " previous value of a new key");
                assertEquals(reference.lookup().applyAsLong(present), arm.lookup().applyAsLong(present), impl);
            }
            assertEquals(reference.count().getAsInt(), arm.count().getAsInt(), impl);
            for (int index = 0; index < KEYS; index++) {
                assertEquals(reference.lookup().applyAsLong(key(index)), arm.lookup().applyAsLong(key(index)),
                        impl + " key " + index);
            }
        }
    }

    @Test
    void theOperationsTheBuiltInEclipseArmLacksAreLackedByBothArmsAndNamedInTheTable() {
        final Map<String, Set<String>> table = EclipseAdapterMapArmProvider.unsupportedOperations();
        final PrimitiveMapArm builtIn = PrimitiveMapArm.create("eclipse", 16);
        for (final String impl : ARMS) {
            final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 16);
            assertNull(arm.replace(), impl);
            assertNull(arm.replaceIfEqual(), impl);
            assertNull(arm.merge(), impl);
            assertNotNull(arm.compute(), impl);
            assertNotNull(arm.removeThenPut(), impl);
            assertEquals(builtIn.replace() == null, arm.replace() == null, impl);
            assertEquals(builtIn.replaceIfEqual() == null, arm.replaceIfEqual() == null, impl);
            assertEquals(builtIn.merge() == null, arm.merge() == null, impl);
            for (final String operation : List.of("replace", "replaceIfEqual", "merge")) {
                assertTrue(table.get(operation).contains(impl), impl + " is listed as lacking " + operation);
            }
            for (final String operation : List.of("compute", "removeThenPut")) {
                assertFalse(table.getOrDefault(operation, Set.of()).contains(impl), impl + " runs " + operation);
            }
        }
    }

    @Test
    void theTableKeepsEveryEntryOfTheSharedDeclaration() {
        final Map<String, Set<String>> table = EclipseAdapterMapArmProvider.unsupportedOperations();
        for (final Map.Entry<String, Set<String>> declared : UnsupportedOperations.MAP.entrySet()) {
            assertTrue(table.get(declared.getKey()).containsAll(declared.getValue()), declared.getKey());
        }
    }
}
