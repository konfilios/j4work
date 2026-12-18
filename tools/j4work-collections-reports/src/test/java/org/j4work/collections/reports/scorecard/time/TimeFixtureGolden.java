package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * The golden pages and charts that {@code TimeScorecardMarkdownTest} compares byte for byte: the time pages rendered
 * from the merge of the committed fixture ({@link TimeFixture}) and the committed space run. {@link #site()} is the one
 * rendering, used by the test and by {@link #main}, so the regenerated files are what the test compares by
 * construction.
 *
 * <p>Regenerate after {@code TimeFixture <directory>} changed the fixture, from the module directory:
 * {@code TimeFixtureGolden} with no argument writes the files under {@code src/test/resources/time-fixture-golden}.
 * The command that works from the repository root is {@code bin/golden-pages.sh}, which builds the class path and runs
 * this class and {@code SpaceFixtureGolden}. {@code git status} shows what changed and the test then passes.
 */
public final class TimeFixtureGolden {

    /**
     * The pages that are golden.
     */
    public static final List<String> PAGES = List.of("README.md", "maps/README.md", "maps/lookup-object-keys.md",
            "maps/radar-object-keys.md", "maps/lookup-int-keys-int-values.md", "maps/update-int-keys-int-values.md",
            "maps/structure-int-keys-int-values.md", "maps/threads-int-keys-int-values.md",
            "maps/tail-int-keys-int-values.md", "maps/radar-int-keys-int-values.md");

    /**
     * The charts that are golden.
     */
    public static final List<String> CHARTS = List.of("maps/figures/lookup-object-keys-get-hit.svg",
            "maps/figures/radar-object-keys-medium.svg");

    /**
     * The charts of the pages of the one primitive-valued shape of the fixture: all of them, found by their names.
     */
    private static final String SHAPE_ID = TimeFixture.PRIMITIVE_SHAPE.id();

    /**
     * Where the golden files live, relative to the module directory.
     */
    static final Path COMMITTED = Path.of("src", "test", "resources", "time-fixture-golden");

    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");

    private TimeFixtureGolden() {
    }

    /**
     * The committed space run file.
     */
    static Path spaceFile() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            return files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed space run file"));
        }
    }

    /**
     * The time pages and charts of the merged fixture beside the committed space run.
     */
    static TimeScorecardMarkdown.Site site() throws IOException {
        final Path space = spaceFile();
        final Object fixture = MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED))));
        return TimeScorecardMarkdown.render(fixture, MiniJson.parse(LegacyNames.read(space)),
                "time-fixture.json", space.getFileName().toString());
    }

    /**
     * The golden charts of a rendering: {@link #CHARTS} and every chart of the pages of the primitive-valued shape.
     */
    public static List<String> chartNames(TimeScorecardMarkdown.Site site) {
        final List<String> names = new ArrayList<>(CHARTS);
        site.charts().keySet().stream().filter(name -> name.contains(SHAPE_ID)).forEach(names::add);
        return names;
    }

    static void write(Path directory) throws IOException {
        final TimeScorecardMarkdown.Site site = site();
        for (final String page : PAGES) {
            write(directory.resolve(page), site.pages().get(page));
        }
        for (final String chart : chartNames(site)) {
            write(directory.resolve(chart), site.charts().get(chart).svg());
        }
    }

    private static void write(Path file, String text) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }

    /**
     * Writes the golden files; the directory defaults to {@link #COMMITTED}.
     */
    public static void main(String[] args) throws IOException {
        write(args.length > 0 ? Path.of(args[0]) : COMMITTED);
    }
}
