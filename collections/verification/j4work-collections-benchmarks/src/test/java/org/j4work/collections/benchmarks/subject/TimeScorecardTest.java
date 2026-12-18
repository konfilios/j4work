package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.benchmarks.jmh.scorecard.ScorecardChain;
import org.j4work.collections.benchmarks.jmh.scorecard.TimeScorecard;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimedOperation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.openjdk.jmh.annotations.Benchmark;

/**
 * The measured code of the time scorecard run once, without JMH: what each operation answers and leaves behind.
 */
class TimeScorecardTest {

    private static ScorecardChain chainOf(TimeScorecard state) {
        final ScorecardChain chain = new ScorecardChain();
        chain.configure(SizeClass.valueOf(state.sizeClass).fillLevel(), 0);
        return chain;
    }

    @Test
    void theBenchmarkMethodsAreExactlyTheTimedOperations() {
        final Set<String> benchmarks = Arrays.stream(TimeScorecard.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Benchmark.class)).map(Method::getName)
                .collect(Collectors.toSet());

        assertEquals(Arrays.stream(TimedOperation.values()).map(TimedOperation::method).collect(Collectors.toSet()),
                benchmarks);
    }

    @Test
    void everyOperationRunsOnceAgainstAMapRowAndAHashSetRowWithoutJmh() throws Exception {
        for (final String impl : List.of("JDK HashMap", "JDK HashSet")) {
            final TimeScorecard state = new TimeScorecard();
            state.impl = impl;
            state.sizeClass = "TINY";
            state.keyKind = "OBJECT";
            state.valueKind = "OBJECT";
            state.setUp();
            final ScorecardChain chain = chainOf(state);
            state.containsHit(chain);
            state.containsMiss(chain);
            state.putNewChurn(chain);
            state.removeMissing(chain);
            assertEquals(4, state.clearRefill());
            assertEquals(4, state.iterateKeys());
            assertEquals(4, state.size(chain));
            assertFalse(state.isEmpty(chain));
        }
    }

    @Test
    void mapOnlyOperationsRunAgainstAMapRow() {
        final TimeScorecard state = new TimeScorecard();
        state.impl = "JDK ConcurrentHashMap";
        state.sizeClass = "SMALL";
        state.keyKind = "INT";
        state.valueKind = "OBJECT";
        state.setUp();
        final ScorecardChain chain = chainOf(state);

        assertTrue(state.replaceCas(chain));
        state.putExisting(chain);
        state.putIfAbsentHit(chain);
        state.mergeHit(chain);
        assertTrue(state.removeReAdd(chain));
        assertEquals(16, state.iterateEntries());
        assertEquals(16, state.iterateValues());
    }

    private static TimeScorecard stateOf(String impl, String sizeClass, String kind) {
        return stateOf(impl, sizeClass, kind, "OBJECT");
    }

    private static TimeScorecard stateOf(String impl, String sizeClass, String kind, String valueKind) {
        final TimeScorecard state = new TimeScorecard();
        state.impl = impl;
        state.sizeClass = sizeClass;
        state.keyKind = kind;
        state.valueKind = valueKind;
        state.setUp();
        return state;
    }

    @Test
    void aMapHitAnswersItsOwnSlotAndAMissAnswersAbsentOnEveryMapOfTheTimeRowSet() {
        for (final String key : TimeRowSet.mapKeys()) {
            final Row row = RowCatalog.byKey(key);
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                final TimeScorecard state = stateOf(key, "SMALL", shape.keyKind().name(),
                        shape.valueKind().name());
                final ScorecardChain chain = chainOf(state);

                for (int call = 0; call < 40; call++) {
                    final int slot = chain.index;
                    assertEquals(slot, state.getHit(chain), key + " " + shape.toToken());
                    assertEquals(TimedContainer.ABSENT, state.getMiss(chain), key + " " + shape.toToken());
                }
            }
        }
    }

    @Test
    void everyMutatingOperationLeavesTheSizeOfEveryRowOfTheTimeRowSetAsItFoundIt() {
        for (final Row row : TimeRowSetRows.rows()) {
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                final TimeScorecard state = stateOf(row.key(), "MEDIUM", shape.keyKind().name(),
                        shape.valueKind().name());
                final ScorecardChain chain = chainOf(state);
                final String label = row.key() + " " + shape.toToken();

                for (int call = 0; call < 300; call++) {
                    assertTrue(state.putNewChurn(chain), label);
                    state.mixed90To10(chain);
                    if (row.metadata().family().equals("map")) {
                        state.putExisting(chain);
                    }
                }
                assertEquals(256, state.size(chain), label);
                assertEquals(256, state.iterateKeys(), label);
            }
        }
    }

    @Test
    void growFromEmptyBuildsTheWholeContainerAndTheFloorOfTheHarnessAnswersTheSlot() {
        for (final String key : List.of("JDK HashMap", "fastutil IntOpenHashSet",
                "j4work LongObjectConcurrentHashMap")) {
            final Row row = RowCatalog.byKey(key);
            final TimeScorecard state = stateOf(key, "SMALL", row.metadata().kinds().iterator().next().name());
            final ScorecardChain chain = chainOf(state);
            final TimeInputData inputData = TimeInputData.of(row, row.metadata().kinds().iterator().next(), 16);

            assertEquals(row.builder().apply(inputData.present()).getClass(), state.growFromEmpty().getClass(), key);
            assertEquals(16, TimedContainers.build(row, inputData.present()).size(), key);
            assertEquals(chain.index, state.chainOnly(chain), key);
        }
    }

    @Test
    void fourThreadsTakeFourLanesOfKeysAndOneThreadTakesEveryKey() {
        final ScorecardChain[] threads = new ScorecardChain[4];
        for (int thread = 0; thread < threads.length; thread++) {
            threads[thread] = new ScorecardChain();
            threads[thread].configure(SizeClass.MEDIUM.fillLevel(), thread, 4);
        }
        for (int step = 0; step < 500; step++) {
            for (int thread = 0; thread < threads.length; thread++) {
                assertEquals(thread, threads[thread].laneSlot() & 3);
                threads[thread].advance(0);
            }
        }
        final ScorecardChain alone = new ScorecardChain();
        alone.configure(SizeClass.MEDIUM.fillLevel(), 0, 1);
        final java.util.BitSet seen = new java.util.BitSet();
        for (int step = 0; step < 256; step++) {
            seen.set(alone.laneSlot());
            alone.advance(0);
        }
        assertEquals(256, seen.cardinality());
    }

    @Test
    void theSnapshotCellsRunOnTheTrieMapAndAnswerTheEntryCount() {
        final TimeScorecard state = stateOf("Scala TrieMap", "SMALL", "OBJECT");

        assertEquals(16, state.snapshotIterate());
        assertTrue(state.snapshot() != null);
    }
}
