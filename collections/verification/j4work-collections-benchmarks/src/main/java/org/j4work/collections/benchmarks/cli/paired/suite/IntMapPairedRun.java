package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.IntMapBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the int-keyed map arms of {@link IntMapBenchmark}. There is
 * no expectation: the ratios are the numbers the templating decision needs: primitive/jdk, primitiveLong/jdkLong (the
 * generated long map against the boxed JDK map) and fastutil/primitive (the non-concurrent floor, single thread
 * only). The parity expectation of the generated map against the hand-written prototype it replaced (at most 1.05 in
 * every cell) was run once, before the prototype was deleted; see the results page.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code primitive,jdk,fastutil}; {@code -} keeps the default), benchmark methods (default all;
 * {@code -} keeps the default), and {@code aa} to add an A/A control (a second fork of {@code primitive}). The arm
 * {@code fastutil} is not thread-safe and is dropped from every cell with more than one thread.
 */
public final class IntMapPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {
        "getHit", "getHitDependent", "getMiss", "getMissDependent", "putOverwrite", "putNew:rebuild=true"};

    @Override
    public String name() {
        return "intmap";
    }

    /**
     * The command {@code intmap} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final String threadList = args.length > 1 ? args[1] : "1,4";
        final int[] threadCounts = Arrays.stream(threadList.split(",")).mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args, "primitive,jdk,fastutil"), args, "primitive");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(IntMapBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.reported("primitive", "jdk"),
                PairedRun.Ratio.reported("primitiveLong", "jdkLong"),
                PairedRun.Ratio.reported("fastutil", "primitive"),
                PairedRun.Ratio.reported("primitive", "primitive#2")), "intmap-paired.txt", "");
    }
}
