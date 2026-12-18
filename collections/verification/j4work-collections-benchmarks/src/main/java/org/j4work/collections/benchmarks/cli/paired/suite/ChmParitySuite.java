package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.ChmParityTable;
import org.j4work.collections.benchmarks.jmh.map.ChmBenchmark;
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
 * The JMH parity run of the three map arms of {@link ChmBenchmark}: the whole benchmark once per thread count (1, 4
 * and 8), one combined JSON file {@code jmh-chm-result.json} below
 * {@code collections/verification/j4work-collections-benchmarks/target}, and the parity table. The optional argument is
 * a comma-separated list of arms.
 */
public final class ChmParitySuite implements PairedSuite {

    private static final int[] THREAD_COUNTS = {1, 4, 8};

    @Override
    public String name() {
        return "parity-chm";
    }

    /**
     * The command {@code parity-chm} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        double load1Before = ChmParityTable.load1();
        Path outDir = Path.of("collections/verification/j4work-collections-benchmarks/target");
        Files.createDirectories(outDir);
        // Optional first argument: comma-separated implementations, e.g. "jdk" (default: all three).
        String[] impls = args.length > 0 ? args[0].split(",") : new String[] {"jdk", "extracted", "j4work"};
        List<RunResult> all = new ArrayList<>();
        for (int threads : THREAD_COUNTS) {
            Options options = new OptionsBuilder()
                    .include("\\." + ChmBenchmark.class.getSimpleName() + "\\.")
                    .param("impl", impls)
                    .threads(threads)
                    .build();
            all.addAll(new Runner(options).run());
        }
        Path json = outDir.resolve("jmh-chm-result.json");
        try (PrintStream out = new PrintStream(Files.newOutputStream(json))) {
            ResultFormatFactory.getInstance(ResultFormatType.JSON, out).writeOut(all);
        }
        System.out.println("jmh result: " + json.toAbsolutePath());
        ChmParityTable.print(all, load1Before, ChmParityTable.load1());
    }
}
