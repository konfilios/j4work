package org.j4work.collections.benchmarks.recorder;

import java.io.PrintStream;
import java.util.concurrent.TimeUnit;
import java.util.function.DoubleSupplier;
import java.util.function.LongConsumer;
import org.j4work.collections.measurement.format.LoadRule;

/**
 * The wait before a time segment starts: the host's one-minute load is polled every {@link #POLL_SECONDS} seconds
 * until it is at most {@link LoadRule#QUIET_LOAD_BEFORE}, or until the bound is spent, so that the load the segment
 * starts at, which the load rule of the pages reads, is not the previous segment's own decaying load. The reader of
 * the load and the sleeper are injected, so that the wait is tested without real sleeping.
 */
public final class LoadSettle {

    /**
     * Seconds between two readings of the load.
     */
    static final long POLL_SECONDS = 5;

    private LoadSettle() {
    }

    /**
     * How the wait ended.
     *
     * @param waitedSeconds the seconds waited, at most the bound
     * @param load          the one-minute load at the end of the wait, NaN where there is no load average
     * @param expired       whether the bound was spent with the load still above the quiet limit
     */
    public record Outcome(long waitedSeconds, double load, boolean expired) {
    }

    /**
     * Waits until the load is at most the quiet limit, for at most {@code maxSeconds}; a bound of zero or less waits
     * not at all, and a host with no load average (NaN) is not waited for. One line of the log says how long it
     * waited and the load it started at.
     */
    public static Outcome settle(DoubleSupplier loadReader, LongConsumer sleeper, long maxSeconds, PrintStream log) {
        double load = loadReader.getAsDouble();
        long waited = 0;
        while (!Double.isNaN(load) && load > LoadRule.QUIET_LOAD_BEFORE && waited < maxSeconds) {
            final long step = Math.min(POLL_SECONDS, maxSeconds - waited);
            sleeper.accept(step);
            waited += step;
            load = loadReader.getAsDouble();
        }
        final boolean expired = !Double.isNaN(load) && load > LoadRule.QUIET_LOAD_BEFORE;
        log.println(describe(waited, load, expired, maxSeconds));
        return new Outcome(waited, load, expired);
    }

    private static String describe(long waited, double load, boolean expired, long maxSeconds) {
        if (Double.isNaN(load)) {
            return "settle: no load average on this host, not waiting";
        }
        if (expired) {
            return "settle: waited " + waited + " s (the bound is " + maxSeconds + " s) and the load is still "
                    + load + ", above " + LoadRule.QUIET_LOAD_BEFORE + "; starting anyway";
        }
        return "settle: waited " + waited + " s, starting at load " + load;
    }

    /**
     * Sleeps for real; an interruption ends the run, it is not a reason to skip the wait.
     */
    public static void sleepSeconds(long seconds) {
        try {
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for the host load to settle", interrupted);
        }
    }
}
