package org.j4work.collections.benchmarks.cli.paired.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import org.openjdk.jmh.results.RunResult;

/**
 * Prints, for every operation and thread count, the time ratios extracted/jdk, j4work/jdk and
 * j4work/extracted.
 *
 * <p>Scores are average time per operation, so a ratio above 1 means the numerator is slower. The
 * parity expectation is that no cell exceeds {@value #LIMIT_VS_JDK} for either extracted/jdk or j4work/jdk,
 * and no j4work/extracted cell exceeds {@value #LIMIT_VS_EXTRACTED} (un-nesting static classes is
 * bytecode-neutral, so the un-nested code must match the verbatim extraction).
 */
public final class ChmParityTable {

    static final double LIMIT_VS_JDK = 1.05;
    static final double LIMIT_VS_EXTRACTED = 1.02;

    private ChmParityTable() {
    }

    /**
     * The 1-minute load average above which a host is not quiet enough to assess the expectation.
     */
    static final double QUIET_LOAD1 = 3.0;

    /**
     * Returns the 1-minute load average from {@code /proc/loadavg}, or NaN if it cannot be read.
     */
    public static double load1() {
        try {
            String content = Files.readString(Path.of("/proc/loadavg"));
            return Double.parseDouble(content.split("\\s+")[0]);
        } catch (IOException | RuntimeException e) {
            return Double.NaN;
        }
    }

    public static void print(Collection<RunResult> results, double load1Before, double load1After) {
        boolean quiet = load1Before < QUIET_LOAD1 && load1After < QUIET_LOAD1;
        System.out.printf("host load1: before %.2f, after %.2f (quiet host: load1 < %.1f) -> %s%n",
                load1Before, load1After, QUIET_LOAD1,
                quiet ? "gate can be assessed" : "NOT QUIET, gate cannot be assessed");
        // operation -> threads -> impl -> ns/op
        Map<String, Map<Integer, Map<String, Double>>> scores = new TreeMap<>();
        for (RunResult result : results) {
            String operation = result.getParams().getBenchmark().replaceAll(".*\\.", "");
            int threads = result.getParams().getThreads();
            String impl = result.getParams().getParam("impl");
            scores.computeIfAbsent(operation, k -> new TreeMap<>())
                    .computeIfAbsent(threads, k -> new TreeMap<>())
                    .put(impl, result.getPrimaryResult().getScore());
        }
        System.out.printf("%-20s %7s %10s %10s %10s %9s %9s %9s  %s%n",
                "operation", "threads", "jdk ns/op", "extr ns/op", "jk ns/op",
                "extr/jdk", "jk/jdk", "jk/extr",
                "gate: <=" + LIMIT_VS_JDK + " vs jdk, <=" + LIMIT_VS_EXTRACTED + " jk/extr");
        boolean pass = true;
        for (var op : scores.entrySet()) {
            for (var th : op.getValue().entrySet()) {
                Double jdk = th.getValue().get("jdk");
                Double extracted = th.getValue().get("extracted");
                Double j4work = th.getValue().get("j4work");
                boolean ok = true;
                ok &= withinLimit(extracted, jdk, LIMIT_VS_JDK);
                ok &= withinLimit(j4work, jdk, LIMIT_VS_JDK);
                ok &= withinLimit(j4work, extracted, LIMIT_VS_EXTRACTED);
                pass &= ok;
                System.out.printf("%-20s %7d %10s %10s %10s %9s %9s %9s  %s%n",
                        op.getKey(), th.getKey(), score(jdk), score(extracted), score(j4work),
                        ratio(extracted, jdk), ratio(j4work, jdk), ratio(j4work, extracted),
                        ok ? "ok" : "OVER");
            }
        }
        if (!quiet) {
            System.out.println("parity gate: NOT ASSESSED (host not quiet; cells over the gate would be "
                    + (pass ? "none" : "present") + " on this run)");
        } else {
            System.out.println(pass ? "parity gate: PASS" : "parity gate: FAIL");
        }
    }

    private static boolean withinLimit(Double numerator, Double denominator, double limit) {
        return numerator == null || denominator == null || numerator / denominator <= limit;
    }

    private static String score(Double value) {
        return value == null ? "-" : String.format("%.2f", value);
    }

    private static String ratio(Double numerator, Double denominator) {
        return numerator == null || denominator == null ? "-" : String.format("%.3f", numerator / denominator);
    }
}
