package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.chm.fastutil.FastutilInt2IntConcurrentHashMap;
import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.junit.jupiter.api.Test;

/**
 * The arms {@code fastutilAdapter}, {@code fastutilAdapterDirect} and {@code fastutilSynchronized} reach the primitive
 * map comparison through the provider registered as a service, and do the same logical work as the built-in
 * {@code j4work} arm on the same sequence.
 */
class FastutilAdapterMapArmProviderTest {

    private static final List<String> ARMS = List.of("fastutilAdapter", "fastutilAdapterDirect",
            "fastutilSynchronized");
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
        assertEquals(Set.copyOf(ARMS), new FastutilAdapterMapArmProvider().arms().keySet());
    }

    @Test
    void theRootsAreTheAdapterAndAFastutilMapThatIsNotTheAdapter() {
        assertTrue(PrimitiveMapArm.create("fastutilAdapter", 16).root() instanceof FastutilInt2IntConcurrentHashMap);
        assertTrue(PrimitiveMapArm.create("fastutilAdapterDirect", 16).root()
                instanceof FastutilInt2IntConcurrentHashMap);
        assertFalse(PrimitiveMapArm.create("fastutilSynchronized", 16).root()
                instanceof FastutilInt2IntConcurrentHashMap);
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
                assertEquals(reference.merge().applyAsLong(present), arm.merge().applyAsLong(present), impl);
                assertEquals(reference.replace().applyAsLong(present, index + 5L),
                        arm.replace().applyAsLong(present, index + 5L), impl + " replaced value");
                assertEquals(reference.replaceIfEqual().replace(present, index + 5L, index + 6L),
                        arm.replaceIfEqual().replace(present, index + 5L, index + 6L), impl + " conditional replace");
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
    void theOperationsTheBuiltInFastutilArmLacksAreLackedByEveryArmAndNamedInTheTable() {
        final Map<String, Set<String>> table = FastutilAdapterMapArmProvider.unsupportedOperations();
        final PrimitiveMapArm builtIn = PrimitiveMapArm.create("fastutil", 16);
        for (final String impl : ARMS) {
            final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 16);
            assertNull(arm.compute(), impl);
            assertNotNull(arm.replace(), impl);
            assertNotNull(arm.replaceIfEqual(), impl);
            assertNotNull(arm.merge(), impl);
            assertNotNull(arm.removeThenPut(), impl);
            assertEquals(builtIn.compute() == null, arm.compute() == null, impl);
            assertTrue(table.get("compute").contains(impl), impl + " is listed as lacking compute");
            for (final String operation : List.of("replace", "replaceIfEqual", "merge", "removeThenPut")) {
                assertFalse(table.getOrDefault(operation, Set.of()).contains(impl), impl + " runs " + operation);
            }
        }
    }

    @Test
    void theTableKeepsEveryEntryOfTheSharedDeclaration() {
        final Map<String, Set<String>> table = FastutilAdapterMapArmProvider.unsupportedOperations();
        for (final Map.Entry<String, Set<String>> declared : UnsupportedOperations.MAP.entrySet()) {
            assertTrue(table.get(declared.getKey()).containsAll(declared.getValue()), declared.getKey());
        }
    }
}
