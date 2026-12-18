package org.j4work.collections.reports.cli.cost;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.j4work.collections.reports.cost.ClassFacts;
import org.j4work.collections.reports.cost.ClassFileReader;
import org.j4work.collections.reports.cost.CostCountsJson;
import org.j4work.collections.reports.cost.CostCountsPage;
import org.j4work.collections.reports.cost.CostScopes;
import org.j4work.collections.reports.cost.ScopeCounter;
import org.j4work.collections.reports.cost.ScopeCounts;
import org.j4work.collections.reports.cost.ScopeRule;
import org.j4work.collections.reports.cost.SourceLineCounter;

/**
 * The {@code cost} tool: counts the classes, methods, constructors and code lines of the scopes of
 * {@link CostScopes} and writes them to one data file and to the generated page of the counts:
 * {@code CostCountTool <repository root> <data file> <page file>}.
 *
 * <p>The classes are read from the compiled {@code target/classes} directory of each module, so the modules are built
 * first ({@code bin/cost-counts.sh} does that). Counted are the types and methods the source declared: a synthetic
 * class, an anonymous class, a module descriptor and a {@code package-info} are not types; a synthetic method, a bridge
 * method, a lambda body (synthetic), a static initialiser and an inherited method are not methods; a constructor is
 * counted under {@code constructors} and not under {@code methods}. The four visibilities sum to {@code methods}. A
 * code line is a source line with a character other than white space left once the comments are taken out (see
 * {@link SourceLineCounter}).
 */
public final class CostCountTool {

    private static final String CLASS_DIRECTORY = "target/classes";
    private static final String CLASS_SUFFIX = ".class";

    private CostCountTool() {
    }

    /**
     * Writes the data file.
     *
     * @param args the repository root, the data file and the page file
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException("usage: CostCountTool <repository root> <data file> <page file>; got "
                    + args.length + " arguments");
        }
        final List<ScopeCounts> counts = countAll(Path.of(args[0]));
        write(Path.of(args[1]), CostCountsJson.render(counts));
        write(Path.of(args[2]), CostCountsPage.render(counts));
    }

    private static void write(Path output, String text) throws IOException {
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, text);
    }

    /**
     * Counts every scope of {@link CostScopes#all()} below the repository root.
     */
    public static List<ScopeCounts> countAll(Path repositoryRoot) {
        final Map<String, List<ClassFacts>> classesPerModule = new LinkedHashMap<>();
        final List<ScopeCounts> counts = new ArrayList<>();
        for (final ScopeRule rule : CostScopes.all()) {
            final List<ClassFacts> classes = classesPerModule.computeIfAbsent(rule.module(),
                    module -> readClasses(repositoryRoot.resolve(module).resolve(CLASS_DIRECTORY)));
            counts.add(ScopeCounter.count(repositoryRoot, rule, classes));
        }
        return counts;
    }

    private static List<ClassFacts> readClasses(Path classDirectory) {
        if (!Files.isDirectory(classDirectory)) {
            throw new IllegalStateException("no compiled classes at " + classDirectory + "; build the module first");
        }
        try (Stream<Path> files = Files.walk(classDirectory)) {
            return files.filter(file -> file.toString().endsWith(CLASS_SUFFIX)).sorted().map(CostCountTool::read)
                    .toList();
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot walk " + classDirectory, exception);
        }
    }

    private static ClassFacts read(Path file) {
        try {
            return ClassFileReader.read(file.toString(), Files.readAllBytes(file));
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot read " + file, exception);
        }
    }
}
