package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.MiniJson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * The golden pages that {@code ScorecardMarkdownTest} compares byte for byte: the space pages rendered from the
 * committed fixture run {@code src/test/resources/scorecard/fixture-run.json}. {@link #site()} is the one rendering,
 * used by the test and by {@link #main}, so the regenerated files are what the test compares by construction.
 *
 * <p>Regenerate after the fixture run or a space page changed, from the repository root, with {@code
 * bin/golden-pages.sh}: it builds the class path and runs this class from the module directory with no argument, which
 * writes the pages under {@code src/test/resources/scorecard/site}. {@code git status} shows what changed and the test
 * then passes.
 */
public final class SpaceFixtureGolden {

    /**
     * The name the fixture run is rendered under.
     */
    static final String DATA_FILE = "space-fixture.json";

    /**
     * Where the golden pages live, relative to the module directory.
     */
    static final Path COMMITTED = Path.of("src", "test", "resources", "scorecard", "site");

    private static final String FIXTURE_RUN = "/scorecard/fixture-run.json";

    private SpaceFixtureGolden() {
    }

    /**
     * The space pages of the fixture run.
     */
    static ScorecardMarkdown.Site site() throws IOException {
        try (InputStream stream = SpaceFixtureGolden.class.getResourceAsStream(FIXTURE_RUN)) {
            if (stream == null) {
                throw new IllegalStateException("test resource " + FIXTURE_RUN + " is missing");
            }
            return ScorecardMarkdown.render(MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8)),
                    DATA_FILE);
        }
    }

    static void write(Path directory) throws IOException {
        for (final Map.Entry<String, String> page : site().pages().entrySet()) {
            final Path file = directory.resolve(page.getKey());
            Files.createDirectories(file.getParent());
            Files.writeString(file, page.getValue(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Writes the golden pages; the directory defaults to {@link #COMMITTED}.
     */
    public static void main(String[] args) throws IOException {
        write(args.length > 0 ? Path.of(args[0]) : COMMITTED);
    }
}
