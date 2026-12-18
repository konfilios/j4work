package org.j4work.collections.benchmarks.cli.paired.suite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.ChmBenchmark;
import org.j4work.collections.benchmarks.jmh.map.ChmLookupDiagBenchmark;
import org.junit.jupiter.api.Test;
import org.openjdk.jmh.annotations.Param;

/**
 * The public {@code chm} suite runs only the arms that the public tree builds: {@code j4work}, {@code jdk} and
 * {@code extracted}. The frozen {@code pretask} arm lives in the internal area.
 */
class ChmPairedRunTest {

    @Test
    void theDefaultArmsAreTheThreeThatThePublicTreeBuilds() {
        assertEquals(List.of("j4work", "jdk", "extracted"),
                PairedRun.armsArgument(new String[] {"3", "1", "-"}, ChmPairedRun.DEFAULT_ARMS));
    }

    @Test
    void everyRatioIsReportedAndNoneIsGated() {
        for (final PairedRun.Ratio ratio : ChmPairedRun.ratios()) {
            assertTrue(Double.isNaN(ratio.limitOneThread()), ratio.numerator() + "/" + ratio.denominator());
            assertTrue(Double.isNaN(ratio.limitManyThreads()), ratio.numerator() + "/" + ratio.denominator());
        }
    }

    @Test
    void noBenchmarkOfTheSuiteNamesThePretaskArm() throws NoSuchFieldException {
        for (final Class<?> benchmark : List.of(ChmBenchmark.class, ChmLookupDiagBenchmark.class)) {
            final String[] arms = benchmark.getField("impl").getAnnotation(Param.class).value();
            assertFalse(Arrays.asList(arms).contains("pretask"),
                    benchmark.getSimpleName() + " " + Arrays.toString(arms));
        }
    }
}
