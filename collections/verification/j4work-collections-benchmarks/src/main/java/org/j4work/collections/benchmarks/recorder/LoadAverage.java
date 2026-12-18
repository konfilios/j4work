package org.j4work.collections.benchmarks.recorder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The one-minute load average of the host, read by the load rule of the time scorecard
 * ({@link org.j4work.collections.measurement.format.LoadRule#ASSESSED_RULE}) and by the wait before a
 * segment ({@link LoadSettle}).
 */
public final class LoadAverage {

    private LoadAverage() {
    }

    /**
     * The first field of {@code /proc/loadavg}, or NaN where there is none.
     */
    public static double load1() {
        try {
            return Double.parseDouble(Files.readString(Path.of("/proc/loadavg")).split("\\s+")[0]);
        } catch (IOException | RuntimeException unreadable) {
            return Double.NaN;
        }
    }
}
