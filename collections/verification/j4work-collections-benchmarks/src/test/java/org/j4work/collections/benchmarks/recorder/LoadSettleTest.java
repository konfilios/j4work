package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.DoubleSupplier;
import org.junit.jupiter.api.Test;

/**
 * The wait before a segment starts, with a scripted load and a sleeper that only records.
 */
class LoadSettleTest {

    private final List<Long> slept = new ArrayList<>();
    private final ByteArrayOutputStream logged = new ByteArrayOutputStream();
    private final PrintStream log = new PrintStream(logged, true, StandardCharsets.UTF_8);

    private static DoubleSupplier readings(double... values) {
        final List<Double> list = new ArrayList<>();
        for (final double value : values) {
            list.add(value);
        }
        final Iterator<Double> iterator = list.iterator();
        final double[] last = {values[values.length - 1]};
        return () -> iterator.hasNext() ? iterator.next() : last[0];
    }

    private String log() {
        return logged.toString(StandardCharsets.UTF_8);
    }

    @Test
    void aHostThatIsAlreadyQuietIsNotWaitedFor() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(0.3), slept::add, 600, log);

        assertEquals(0, outcome.waitedSeconds());
        assertEquals(0.3, outcome.load());
        assertFalse(outcome.expired());
        assertTrue(slept.isEmpty());
        assertTrue(log().contains("waited 0 s, starting at load 0.3"), log());
    }

    @Test
    void theLoadExactlyAtTheQuietLimitIsQuiet() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(1.0), slept::add, 600, log);

        assertEquals(0, outcome.waitedSeconds());
        assertTrue(slept.isEmpty());
    }

    @Test
    void aHostThatBecomesQuietAfterKPollsIsWaitedForKTimesTheInterval() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(2.4, 1.9, 1.3, 0.9), slept::add, 600, log);

        assertEquals(List.of(5L, 5L, 5L), slept);
        assertEquals(15, outcome.waitedSeconds());
        assertEquals(0.9, outcome.load());
        assertFalse(outcome.expired());
        assertTrue(log().contains("waited 15 s, starting at load 0.9"), log());
    }

    @Test
    void theBoundExpiresWithTheLoadStillHighAndTheRunStartsAnywayAndSaysSo() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(3.0), slept::add, 12, log);

        assertEquals(List.of(5L, 5L, 2L), slept, "the last wait is cut to the bound");
        assertEquals(12, outcome.waitedSeconds());
        assertTrue(outcome.expired());
        assertTrue(log().contains("starting anyway"), log());
        assertTrue(log().contains("waited 12 s"), log());
    }

    @Test
    void aHostWithNoLoadAverageIsNotWaitedFor() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(Double.NaN), slept::add, 600, log);

        assertEquals(0, outcome.waitedSeconds());
        assertTrue(Double.isNaN(outcome.load()));
        assertFalse(outcome.expired());
        assertTrue(slept.isEmpty());
        assertTrue(log().contains("no load average"), log());
    }

    @Test
    void aLoadAverageThatVanishesDuringTheWaitEndsTheWait() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(2.0, Double.NaN), slept::add, 600, log);

        assertEquals(List.of(5L), slept);
        assertEquals(5, outcome.waitedSeconds());
        assertFalse(outcome.expired());
    }

    @Test
    void aBoundOfZeroWaitsNotAtAllAtAnyLoad() {
        final LoadSettle.Outcome outcome = LoadSettle.settle(readings(9.0), slept::add, 0, log);

        assertEquals(0, outcome.waitedSeconds());
        assertTrue(slept.isEmpty());
        assertTrue(outcome.expired(), "the load is above the limit and the run starts at it");
    }
}
