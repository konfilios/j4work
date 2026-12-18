package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.jmh.map.IntMapBenchmark;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.results.format.ResultFormatFactory;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * The JMH parity run of the int-keyed map arms of {@link IntMapBenchmark}: the whole benchmark once per thread count
 * (1 and 4) and one combined JSON file {@code jmh-intmap-result.json} below
 * {@code collections/verification/j4work-collections-benchmarks/target}. The optional argument is a comma-separated
 * list of arms.
 */
public final class IntMapParitySuite implements PairedSuite {

    private static final int[] THREAD_COUNTS = {1, 4};

    @Override
    public String name() {
        return "parity-intmap";
    }

    /**
     * The command {@code parity-intmap} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final Path outDir = Path.of("collections/verification/j4work-collections-benchmarks/target");
        Files.createDirectories(outDir);
        final String[] impls = args.length > 0 ? args[0].split(",") : new String[] {"primitive", "jdk"};
        final List<RunResult> all = new ArrayList<>();
        for (final int threads : THREAD_COUNTS) {
            final Options options = new OptionsBuilder().include(IntMapBenchmark.class.getSimpleName())
                    .param("impl", impls).threads(threads).build();
            all.addAll(new Runner(options).run());
        }
        final Path json = outDir.resolve("jmh-intmap-result.json");
        try (PrintStream out = new PrintStream(Files.newOutputStream(json))) {
            ResultFormatFactory.getInstance(ResultFormatType.JSON, out).writeOut(all);
        }
        System.out.println("jmh result: " + json.toAbsolutePath());
    }
}
