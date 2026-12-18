package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.j4work.collections.benchmarks.subject.RowFactoryProvider;
import org.j4work.collections.benchmarks.subject.RowFactoryProviders;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The measuring command of the space scorecard:
 * {@code SpaceScorecardTool measure <output-directory> [--skip-huge] [--only <row-key-regex>] [--built-in-rows]}.
 * With {@code --built-in-rows} the rows that other modules on the class path contribute are left out.
 * Measures every row under the header model the running JVM has (compact object headers when the JVM runs with them,
 * the default otherwise), writes the pass file {@code space-pass-<model>.json} into the directory and prints its path
 * and model. {@code SpaceScorecardTool merge} joins the three passes of a run, and {@code SpaceScorecardTool pages}
 * renders the page from the run file. JOL is deterministic, so the run needs no quiet host. See
 * bin/scorecard-space.sh.
 */
public final class SpaceScorecard {

    private SpaceScorecard() {
    }

    /**
     * The command {@code measure} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length == 0) {
            throw new IllegalArgumentException("usage: SpaceScorecardTool measure <output-directory> [--skip-huge] "
                    + "[--only <row-key-regex>] [--built-in-rows]");
        }
        final Path outputDirectory = Path.of(args[0]);
        boolean includeHuge = true;
        String only = ".";
        boolean builtInRowsOnly = false;
        for (int index = 1; index < args.length; index++) {
            if ("--skip-huge".equals(args[index])) {
                includeHuge = false;
            } else if ("--built-in-rows".equals(args[index])) {
                builtInRowsOnly = true;
            } else if ("--only".equals(args[index]) && index + 1 < args.length) {
                only = args[++index];
            } else {
                throw new IllegalArgumentException("unknown argument " + args[index]);
            }
        }
        final List<Row> rows = selectRows(builtInRowsOnly, only, RowFactoryProviders.all());
        final PassModel model = PassModel.of(new HotSpotJvmOptions());
        final ScorecardRun run = new ScorecardRun(includeHuge, only, builtInRowsOnly, model,
                name -> System.err.println("measuring " + name));
        final Map<String, Object> document = run.run(rows);
        Files.createDirectories(outputDirectory);
        final Path file = outputDirectory.resolve("space-pass-" + model.name().toLowerCase(Locale.ROOT) + ".json");
        Files.writeString(file, MiniJson.write(document), StandardCharsets.UTF_8);
        System.out.println(file + " " + model);
    }

    /**
     * The rows to measure: those whose key matches the regular expression, among the built-in rows alone when the
     * option {@code --built-in-rows} is given and among the built-in rows with those of the providers otherwise.
     */
    static List<Row> selectRows(boolean builtInRowsOnly, String only, List<RowFactoryProvider> providers) {
        if (builtInRowsOnly) {
            return RowCatalog.matchingBuiltIn(only);
        }
        return RowCatalog.matchingWithProviders(only, providers);
    }
}
