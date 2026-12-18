package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.benchmarks.subject.Keys;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.j4work.collections.benchmarks.subject.TimeInputData;
import org.j4work.collections.benchmarks.subject.TimedContainer;
import org.j4work.collections.benchmarks.subject.TimedContainers;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnderSnapshotsRunTest {

    private static final List<String> TRIE_ROWS = List.of("Scala TrieMap");
    private static final int POPULATION = 256;
    private static final int OPERATIONS = 3_000;

    /**
     * A container that behaves as the real one except where a test makes it fail.
     */
    private static final class Flaky extends TimedContainer {
        private final TimedContainer real;
        private final String failIn;
        private final String failInThread;
        private final int callsBeforeFailing;
        private int calls;

        Flaky(TimedContainer real, String failIn, String failInThread, int callsBeforeFailing) {
            this.real = real;
            this.failIn = failIn;
            this.failInThread = failInThread;
            this.callsBeforeFailing = callsBeforeFailing;
        }

        private void maybeFail(String operation) {
            if (operation.equals(failIn) && Thread.currentThread().getName().startsWith(failInThread)
                    && calls++ >= callsBeforeFailing) {
                throw new UnsupportedOperationException(operation + " refused");
            }
        }

        @Override
        public Object snapshot() {
            maybeFail("snapshot");
            return real.snapshot();
        }

        @Override
        public boolean putAndRemove(Keys absent, int slot) {
            maybeFail("putAndRemove");
            return real.putAndRemove(absent, slot);
        }

        @Override
        public int putExisting(Keys present, int slot) {
            maybeFail("putExisting");
            return real.putExisting(present, slot);
        }

        @Override
        public boolean isMap() {
            return real.isMap();
        }

        @Override
        public boolean contains(Keys keys, int slot) {
            return real.contains(keys, slot);
        }

        @Override
        public int get(Keys keys, int slot) {
            return real.get(keys, slot);
        }

        @Override
        public boolean remove(Keys keys, int slot) {
            return real.remove(keys, slot);
        }

        @Override
        public int size() {
            return real.size();
        }

        @Override
        public boolean isEmpty() {
            return real.isEmpty();
        }

        @Override
        public int iterateKeys() {
            return real.iterateKeys();
        }

        @Override
        public int iterateValues() {
            return real.iterateValues();
        }

        @Override
        public int fill(Keys present) {
            return real.fill(present);
        }

        @Override
        public int clearAndRefill(Keys present) {
            return real.clearAndRefill(present);
        }

        @Override
        public boolean supportsSnapshot() {
            return true;
        }
    }

    private static TimedContainer container(Row row, TimeInputData inputData, TailScenario scenario) {
        return scenario.growth() ? TimedContainers.empty(row, KeyKind.OBJECT)
                : TimedContainers.build(row, inputData.present());
    }

    private static List<Thread> companionsAlive() {
        return Thread.getAllStackTraces().keySet().stream()
                .filter(thread -> thread.getName().startsWith("tail-companion-") && thread.isAlive()).toList();
    }

    @Test
    void everySnapshotScenarioOnEveryTrieRowTimesItsOperationsTakesSnapshotsAndLeavesNoThreadBehind() {
        for (final String key : TRIE_ROWS) {
            final Row row = RowCatalog.byKey(key);
            final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, POPULATION);
            for (final TailScenario scenario : TailScenario.values()) {
                if (!scenario.requiresSnapshot()) {
                    continue;
                }
                final TimedContainer container = container(row, inputData, scenario);
                final int operations = scenario.growth() ? POPULATION : OPERATIONS;

                final TailLatencyRun.Run run = UnderSnapshotsRun.run(scenario, container, inputData, POPULATION,
                        operations, new long[operations]);

                final String what = key + " " + scenario.id();
                final SnapshotReport report = run.snapshots();
                assertTrue(report.count() >= 1, what);
                assertTrue(report.p50() <= report.p99() && report.p99() <= report.p999()
                        && report.p999() <= report.max() && report.max() > 0, what);
                assertTrue(run.timed().max() >= run.timed().p50() && run.timed().p50() > 0, what);
                assertEquals(POPULATION, container.size(), what + ": every put and every pair left the container as "
                        + "the plain scenario does, the writers' keys disjoint from the timed thread's");
                if (scenario.writers() > 0) {
                    assertTrue(report.writerOperations() >= scenario.writers(), what);
                } else {
                    assertEquals(0, report.writerOperations(), what);
                }
                assertEquals(List.of(), companionsAlive(), what + ": every other thread is joined inside the run");
            }
        }
    }

    @Test
    void anExceptionInTheSnapshotterFailsTheRunWithItsOwnCause() {
        final Row row = RowCatalog.byKey(TRIE_ROWS.get(0));
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, POPULATION);
        final TimedContainer container = new Flaky(TimedContainers.build(row, inputData.present()), "snapshot",
                "tail-companion-0", 0);

        final IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> UnderSnapshotsRun.run(TailScenario.CHURN_UNDER_SNAPSHOTS, container, inputData, POPULATION,
                        20_000, new long[20_000]));

        assertTrue(failure.getMessage().contains("tail-companion-0"), failure.getMessage());
        assertEquals("snapshot refused", failure.getCause().getMessage());
        assertEquals(List.of(), companionsAlive());
    }

    @Test
    void anExceptionInAnUntimedWriterFailsTheRunToo() {
        final Row row = RowCatalog.byKey(TRIE_ROWS.get(0));
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, POPULATION);
        final TimedContainer container = new Flaky(TimedContainers.build(row, inputData.present()), "putAndRemove",
                "tail-companion-2", 0);

        final IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> UnderSnapshotsRun.run(TailScenario.CHURN_UNDER_SNAPSHOTS_4W, container, inputData, POPULATION,
                        20_000, new long[20_000]));

        assertTrue(failure.getMessage().contains("tail-companion-2"), failure.getMessage());
        assertEquals(List.of(), companionsAlive());
    }

    @Test
    void anExceptionInTheTimedThreadPropagatesAndTheOtherThreadsAreJoined() {
        final Row row = RowCatalog.byKey(TRIE_ROWS.get(0));
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, POPULATION);
        final TimedContainer container = new Flaky(TimedContainers.empty(row, KeyKind.OBJECT), "putExisting",
                Thread.currentThread().getName(), 5);

        final UnsupportedOperationException failure = assertThrows(UnsupportedOperationException.class,
                () -> UnderSnapshotsRun.run(TailScenario.GROWTH_UNDER_SNAPSHOTS, container, inputData, POPULATION,
                        POPULATION, new long[POPULATION]));

        assertEquals("putExisting refused", failure.getMessage());
        assertEquals(List.of(), companionsAlive());
        assertFalse(failure.getSuppressed().length > 0, "a failure of the timed thread is not buried under another");
    }
}
