package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveMapBenchmark;
import org.j4work.collections.benchmarks.jmh.map.SliceWalk;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The steady-state operations of the primitive-map arms ({@code removeThenPut}, {@code replace},
 * {@code replaceIfEqual}, {@code compute}, {@code merge}) on a populated map of the shape of the benchmark: the key of
 * index {@code i} is {@code i * 7919} and holds {@code i}. Every supported arm is checked on values and on size; the
 * arms that lack an operation are checked against the one declaration the paired run and the page share.
 */
class PrimitiveMapArmTest {

    private static final List<String> IMPLS = List.of("jdk", "j4work", "fastutil", "eclipse", "jdkLong", "j4workLong",
            "jctoolsLong");
    private static final List<String> OPERATIONS =
            List.of("removeThenPut", "replace", "replaceIfEqual", "compute", "merge");
    private static final int KEYS = 1000;
    private static final int SLICE_LENGTH = KEYS / SliceWalk.SLICES;

    private static long key(int index) {
        return index * 7919L;
    }

    private static PrimitiveMapArm populated(String impl) {
        final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 2 * KEYS);
        for (int index = 0; index < KEYS; index++) {
            assertEquals(PrimitiveMapArm.ABSENT, arm.store().applyAsLong(key(index), index), impl);
        }
        assertEquals(KEYS, arm.count().getAsInt(), impl);
        return arm;
    }

    private static void assertEveryValueIs(PrimitiveMapArm arm, String impl, IntUnaryOperator value) {
        for (int index = 0; index < KEYS; index++) {
            assertEquals(value.applyAsInt(index), arm.lookup().applyAsLong(key(index)), impl + " key " + index);
        }
    }

    /**
     * The checks of removeThenPut: the removed value is the stored one, and the map is as it was afterwards.
     */
    private static void checkRemoveThenPut(PrimitiveMapArm arm, String impl) {
        final SliceWalk walk = new SliceWalk(1, KEYS);
        for (int call = 0; call < 2 * SLICE_LENGTH + 7; call++) {
            walk.advance();
            final int index = walk.index();
            assertEquals(index, arm.removeThenPut().applyAsLong(key(index), index), impl + " removed value");
            assertEquals(index, arm.lookup().applyAsLong(key(index)), impl + " put back");
        }
        assertEquals(KEYS, arm.count().getAsInt(), impl + " size after removeThenPut");
        assertEveryValueIs(arm, impl, index -> index);
    }

    @Test
    void anArmLacksAnOperationExactlyWhenTheSharedDeclarationSaysSo() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 16);
            for (final String operation : OPERATIONS) {
                final boolean declared = UnsupportedOperations.MAP.getOrDefault(operation, Set.of())
                        .contains(impl);
                assertEquals(!declared, arm.supports(operation), impl + " on " + operation);
            }
        }
        assertNull(PrimitiveMapArm.create("eclipse", 16).replace());
        assertNull(PrimitiveMapArm.create("fastutil", 16).compute());
        assertNull(PrimitiveMapArm.create("jctoolsLong", 16).replaceIfEqual());
        assertNotNull(PrimitiveMapArm.create("fastutil", 16).merge());
        assertThrows(IllegalArgumentException.class, () -> PrimitiveMapArm.create("jdk", 16).supports("getHit"));
    }

    @Test
    void removeThenPutLeavesTheMapAsItWasInEveryArm() {
        for (final String impl : IMPLS) {
            checkRemoveThenPut(populated(impl), impl);
        }
    }

    @Test
    void theRemoveThenPutCheckCanFailAnArmThatDoesNotPutBackIsCaught() {
        final ConcurrentHashMap<Long, Long> map = new ConcurrentHashMap<>();
        final PrimitiveMapArm forgetful = new PrimitiveMapArm(
                key -> map.getOrDefault(key, PrimitiveMapArm.ABSENT),
                (key, value) -> {
                    final Long previous = map.put(key, value);
                    return previous == null ? PrimitiveMapArm.ABSENT : previous;
                },
                null,
                (key, value) -> {
                    final Long removed = map.remove(key);
                    return removed == null ? PrimitiveMapArm.ABSENT : removed;
                },
                null, null, null, null, map::size, map);
        for (int index = 0; index < KEYS; index++) {
            assertEquals(PrimitiveMapArm.ABSENT, forgetful.store().applyAsLong(key(index), index));
        }

        assertThrows(AssertionError.class, () -> checkRemoveThenPut(forgetful, "forgetful"));
    }

    @Test
    void replaceReplacesTheValueOfAPresentKeyAndNeverEntersAnAbsentOne() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = populated(impl);
            if (!arm.supports("replace")) {
                continue;
            }
            for (int index = 0; index < KEYS; index++) {
                assertEquals(index, arm.replace().applyAsLong(key(index), index + 5000L), impl + " previous value");
            }
            assertEquals(KEYS, arm.count().getAsInt(), impl);
            assertEveryValueIs(arm, impl, index -> index + 5000);
            assertEquals(PrimitiveMapArm.ABSENT, arm.replace().applyAsLong(key(3) + 1, 1), impl + " absent key");
            assertEquals(PrimitiveMapArm.ABSENT, arm.lookup().applyAsLong(key(3) + 1), impl + " not entered");
            assertEquals(KEYS, arm.count().getAsInt(), impl);
            // the shape of the benchmark: the value it already holds
            assertEquals(5003, arm.replace().applyAsLong(key(3), 5003), impl);
            assertEquals(5003, arm.lookup().applyAsLong(key(3)), impl);
        }
    }

    @Test
    void replaceIfEqualSucceedsOnEveryInvocationOfTheWalkAndChangesTheValueByOne() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = populated(impl);
            if (!arm.supports("replaceIfEqual")) {
                continue;
            }
            final SliceWalk walk = new SliceWalk(2, KEYS);
            final int calls = 2 * SLICE_LENGTH + SLICE_LENGTH / 2; // two whole laps and half of a third
            for (int call = 0; call < calls; call++) {
                walk.advance();
                final int index = walk.index();
                final int lap = walk.lap();
                assertTrue(arm.replaceIfEqual().replace(key(index), index + lap, index + 1 - lap),
                        impl + " call " + call + " reports success");
            }
            assertEquals(KEYS, arm.count().getAsInt(), impl);
            // after two whole laps every key of slice 2 holds its index again; the half lap moved half of them to +1
            int movedByOne = 0;
            for (int index = 0; index < KEYS; index++) {
                final long value = arm.lookup().applyAsLong(key(index));
                assertTrue(value == index || (index % SliceWalk.SLICES == 2 && value == index + 1L), impl);
                movedByOne += value == index + 1L ? 1 : 0;
            }
            assertEquals(SLICE_LENGTH / 2, movedByOne, impl + " keys of the half lap");
        }
    }

    @Test
    void replaceIfEqualReportsFailureAndChangesNothingWhenTheExpectedValueIsWrong() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = populated(impl);
            if (!arm.supports("replaceIfEqual")) {
                continue;
            }
            assertFalse(arm.replaceIfEqual().replace(key(9), 10, 99), impl + " wrong expectation");
            assertEquals(9, arm.lookup().applyAsLong(key(9)), impl);
            assertFalse(arm.replaceIfEqual().replace(key(9) + 1, 9, 99), impl + " absent key");
            assertEquals(KEYS, arm.count().getAsInt(), impl);
        }
    }

    @Test
    void computeAddsOneToThePresentValueAndKeepsTheMapAtItsSize() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = populated(impl);
            if (!arm.supports("compute")) {
                continue;
            }
            for (int call = 1; call <= 3; call++) {
                assertEquals(7 + call, arm.compute().applyAsLong(key(7)), impl + " call " + call);
            }
            assertEquals(KEYS, arm.count().getAsInt(), impl);
            assertEveryValueIs(arm, impl, index -> index == 7 ? 10 : index);
        }
    }

    @Test
    void mergeAddsOneToThePresentValueAndKeepsTheMapAtItsSize() {
        for (final String impl : IMPLS) {
            final PrimitiveMapArm arm = populated(impl);
            if (!arm.supports("merge")) {
                continue;
            }
            for (int call = 1; call <= 3; call++) {
                assertEquals(11 + call, arm.merge().applyAsLong(key(11)), impl + " call " + call);
            }
            assertEquals(KEYS, arm.count().getAsInt(), impl);
            assertEveryValueIs(arm, impl, index -> index == 11 ? 14 : index);
        }
    }

    @Test
    void theBenchmarkMethodsKeepTheirContractOnTheRealPopulation() {
        for (final String impl : IMPLS) {
            final PrimitiveMapBenchmark benchmark = new PrimitiveMapBenchmark();
            benchmark.impl = impl;
            benchmark.setUpKeys();
            final PrimitiveMapArm arm = PrimitiveMapArm.create(impl, 16);
            if (arm.supports("replaceIfEqual")) {
                final SliceWalk walk = new SliceWalk(0, ChainPosition.KEYS);
                final int calls = 2 * ChainPosition.KEYS / SliceWalk.SLICES + 10;
                int failures = 0;
                for (int call = 0; call < calls; call++) {
                    failures += benchmark.replaceIfEqual(walk) ? 0 : 1;
                }
                assertEquals(0, failures, impl + ": replaceIfEqual calls that reported failure");
                assertDoesNotThrow(walk::checkNoMisses, impl + ": the walk counted no miss over two laps");
            }
            if (arm.supports("removeThenPut")) {
                final SliceWalk walk = new SliceWalk(3, ChainPosition.KEYS);
                final int calls = ChainPosition.KEYS / SliceWalk.SLICES + 10; // a whole lap and a lap change
                for (int call = 0; call < calls; call++) {
                    final long removed = benchmark.removeThenPut(walk); // the benchmark method advances the walk
                    assertEquals(walk.index(), removed, impl + " removed value");
                }
                assertDoesNotThrow(walk::checkNoMisses, impl + ": the walk counted no miss over a lap");
            }
        }
    }

    @Test
    void theDeclarationOfUnsupportedOperationsNamesRealArmsAndOperations() {
        final Map<String, Set<String>> declared = UnsupportedOperations.MAP;

        assertTrue(OPERATIONS.containsAll(declared.keySet()), declared.keySet().toString());
        for (final Set<String> arms : declared.values()) {
            assertTrue(IMPLS.containsAll(arms), arms.toString());
        }
    }

    @Test
    void theCountersCatchAnArmThatReportsFailureThroughTheSameCallsAsTheBenchmark() {
        final ConcurrentHashMap<Long, Long> map = new ConcurrentHashMap<>();
        final PrimitiveMapArm failing = new PrimitiveMapArm(
                key -> map.getOrDefault(key, PrimitiveMapArm.ABSENT), (key, value) -> PrimitiveMapArm.ABSENT, null,
                (key, value) -> PrimitiveMapArm.ABSENT, null, (key, expected, replacement) -> false, null, null,
                map::size, map);
        final SliceWalk walk = new SliceWalk(0, KEYS);

        walk.advance();
        final int index = walk.index();
        assertFalse(walk.replaced(failing.replaceIfEqual().replace(key(index), index, index + 1)));
        walk.removed(index, failing.removeThenPut().applyAsLong(key(index), index));

        final IllegalStateException failure = assertThrows(IllegalStateException.class, walk::checkNoMisses);
        assertTrue(failure.getMessage().startsWith("replaceIfEqual: 1 "), failure.getMessage());
    }
}
