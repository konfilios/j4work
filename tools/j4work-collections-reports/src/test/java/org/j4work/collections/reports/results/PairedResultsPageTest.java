package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.PairedStatistics;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.reports.results.PairedResultsPage.Arm;
import org.j4work.collections.reports.results.PairedResultsPage.Converted;
import org.j4work.collections.reports.results.PairedResultsPage.Expectation;
import org.j4work.collections.reports.results.PairedResultsPage.Pair;
import org.j4work.collections.reports.results.PairedResultsPage.Suite;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The results page of a paired suite is generated from its raw scores: the fixture has two arms, two operations and
 * two rounds, small enough to compute every cell by hand. When the real raw files are committed (phase 2 of Task
 * #5840) the committed pages must equal their conversion too.
 */
class PairedResultsPageTest {

    private static final Path PAGES = RepositoryRoot.resolve("docs", "measurements", "experiments");
    private static final Path DATA = RepositoryRoot.resolve("data", "experiments");
    private static final Suite FIXTURE = new Suite("results-fixture", "fixture", "Results: fixture", "",
            List.of(new Arm("jdk", Implementation.JDK, "ConcurrentHashMap<Integer,Integer>", false),
                    new Arm("j4work", Implementation.J4WORK, "IntIntConcurrentHashMap", false)),
            List.of(new Pair("j4work", "jdk", "the int map over the boxed JDK map")),
            List.of("getHit", "putNew"),
            List.of(new Expectation("j4work/jdk", List.of("getHit"), 1.00, "at most 1.00 on getHit")), "j4work");

    private static String resource(String name) throws IOException {
        try (InputStream stream = PairedResultsPageTest.class.getResourceAsStream("/paired/" + name)) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Converted convert() throws IOException {
        return PairedResultsPage.convert(FIXTURE, resource("fixture-raw.json"), resource("fixture-header.txt"),
                resource("fixture.template.md"));
    }

    @Test
    void everyCellOfTheFixturePageIsComputedFromTheRawScores() throws IOException {
        // getHit: jdk 10, 20 and j4work 8, 12 give per-round ratios 0.8 and 0.6, median 0.7 (even count: mean)
        // putNew: jdk 100, 50 and j4work 110, 40 give 1.1 and 0.8, median 0.95
        final String page = convert().page();

        assertTrue(page.contains("| getHit | 1 | 0.70 [0.60, 0.80] | ok (<= 1.00) |"), "ratio with expectation");
        assertTrue(page.contains("| putNew | 1 | 0.95 [0.80, 1.10] | - |"), "a cell with no expectation");
        assertTrue(page.contains("| getHit | 1 | 15 [10, 20] | 10 [8.0, 12] |"),
                "median ns per arm: jdk 15.0, j4work 10.0");
        assertTrue(page.contains("| putNew | 1 | 75 [50, 100] | 75 [40, 110] |"), "median ns of putNew");
        final String prose = page.replaceAll("\\s+", " ");
        assertTrue(prose.contains("On `getHit` j4work takes 0.70× of the JDK time, which the table prints as 0.70 "
                + "[0.60, 0.80]."), "placeholders");
        assertTrue(page.contains("pass: 1 of 1 cells"), "the expectation is computed from the data");
        assertTrue(prose.contains("measured 2026-01-02 on a quiet host (load1 0.25 before and 0.30 after); 2 rounds"),
                "the header");
        assertFalse(page.contains("fixturehost"), "the page never names the host");
    }

    @Test
    void theMedianIsWhatPairedRunComputes() {
        final PairedStatistics.Spread spread = PairedStatistics.ratio(List.of(8.0, 12.0, 9.0),
                List.of(10.0, 20.0, 9.0));

        assertEquals(0.8, spread.median(), 1e-12, "odd count: the middle ratio of 0.8, 0.6 and 1.0 sorted");
        assertEquals(0.6, spread.min(), 1e-12);
        assertEquals(1.0, spread.max(), 1e-12);
    }

    @Test
    void thePageAndItsTranscriptionAreTheSameTables() throws IOException {
        final Converted converted = convert();

        final List<ResultTable> transcribed = ResultsJson.read(converted.json());
        final List<MarkdownTables.PageTable> onPage = MarkdownTables.parse(List.of(converted.page().split("\n")));

        assertEquals(onPage.size(), transcribed.size());
        for (int index = 0; index < onPage.size(); index++) {
            assertEquals(onPage.get(index).columns(), transcribed.get(index).columns());
            assertEquals(onPage.get(index).rows(), transcribed.get(index).rows());
            assertEquals(index, transcribed.get(index).index());
        }
        assertEquals(List.of("text", "ratio", "text", "ns"), transcribed.stream().map(ResultTable::kind).toList());
    }

    @Test
    void aRecordedPageKeepsThreeDecimalsOfTheRatioAndOneOfTheScoreAndAnyOtherPageGetsTheCurrentForms()
            throws IOException {
        final Suite recorded = new Suite("results-2026-11-table-policy", FIXTURE.rawPrefix(), FIXTURE.title(), "",
                FIXTURE.arms(), FIXTURE.pairs(), FIXTURE.operations(), FIXTURE.expectations(), FIXTURE.twin());

        final String page = PairedResultsPage.convert(recorded, resource("fixture-raw.json"),
                resource("fixture-header.txt"), resource("fixture.template.md")).page();

        assertTrue(page.contains("| getHit | 1 | 0.700 [0.600, 0.800] | ok (<= 1.00) |"), "recorded ratio");
        assertTrue(page.contains("| getHit | 1 | 15.0 [10.0, 20.0] | 10.0 [8.0, 12.0] |"), "recorded scores");
        assertTrue(page.replaceAll("\\s+", " ").contains("takes 0.700× of the JDK time"), "recorded prose");
    }

    private static String threeRoundsOfGetHit(double... j4workScores) {
        final List<String> lines = new ArrayList<>();
        for (int round = 1; round <= j4workScores.length; round++) {
            lines.add("  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"j4work\", \"round\": " + round
                    + ", \"score\": " + j4workScores[round - 1] + "}");
            lines.add("  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"jdk\", \"round\": " + round
                    + ", \"score\": 1000.0}");
        }
        return "[\n" + String.join(",\n", lines) + "\n]\n";
    }

    private static String gatePage(String stem, double... j4workScores) throws IOException {
        final Suite gated = new Suite(stem, FIXTURE.rawPrefix(), FIXTURE.title(), "", FIXTURE.arms(), FIXTURE.pairs(),
                List.of("getHit"), FIXTURE.expectations(), FIXTURE.twin());
        final String header = resource("fixture-header.txt").replace("rounds: 2", "rounds: 3");
        return PairedResultsPage.convert(gated, threeRoundsOfGetHit(j4workScores), header,
                resource("fixture.template.md")).page();
    }

    @Test
    void besideAGateTheCurrentFormPrintsAThirdDecimalOnlyWhereTwoWouldReadAsTheLimit() throws IOException {
        // jdk is 1000.0 in every round, so the ratios are the j4work scores over 1000: median 1.004 and 0.841
        final String over = gatePage("results-2026-12-gate-fixture", 1000.0, 1004.0, 1010.0);
        final String under = gatePage("results-2026-12-gate-fixture", 800.0, 841.0, 900.0);

        assertTrue(over.contains("| getHit | 1 | 1.004 [1.000, 1.010] | OVER (> 1.00) |"),
                "the median 1.004 over the limit 1.00: three decimals, and the verdict is decided on the exact value");
        assertTrue(under.contains("| getHit | 1 | 0.84 [0.80, 0.90] | ok (<= 1.00) |"),
                "two decimals far from the limit");
    }

    @Test
    void aRecordedPageKeepsThreeDecimalsBesideAGateEverywhere() throws IOException {
        final String page = gatePage("results-2026-11-table-policy", 800.0, 841.0, 900.0);

        assertTrue(page.contains("| getHit | 1 | 0.841 [0.800, 0.900] | ok (<= 1.00) |"), "recorded ratio");
    }

    @Test
    void theChartsAreDrawnForTheRatioAndNanosecondTablesAndReferencedAboveTheirTables() throws IOException {
        final Converted converted = convert();

        assertFalse(converted.charts().isEmpty());
        for (final ChartFile chart : converted.charts()) {
            assertTrue(converted.page().contains(chart.markdown() + "\n"), chart.fileName());
        }
        assertEquals(converted.page(), ResultsFigures.withReferences(converted.page(), FIXTURE.stem(),
                ResultCharts.byTable(FIXTURE.stem(), ResultsJson.read(converted.json()))),
                "the figures step changes nothing: the references are already in place");
    }

    @Test
    void aMissingRoundOrACellMissingAtOneThreadCountFailsAndAnOperationWithNoCellIsLeftOut() throws IOException {
        final String raw = resource("fixture-raw.json");
        final String withoutARound = String.join("\n", raw.lines()
                .filter(line -> !(line.contains("\"getHit\"") && line.contains("\"jdk\"") && line.contains("2,")))
                .toList());
        final String withoutAnOperation = "[\n  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"j4work\", "
                + "\"round\": 1, \"score\": 8.0},\n  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"j4work\", "
                + "\"round\": 2, \"score\": 12.0},\n  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"jdk\", "
                + "\"round\": 1, \"score\": 10.0},\n  {\"operation\": \"getHit\", \"threads\": 1, \"arm\": \"jdk\", "
                + "\"round\": 2, \"score\": 20.0}\n]";

        assertThrows(IllegalArgumentException.class, () -> PairedResultsPage.convert(FIXTURE, withoutARound,
                resource("fixture-header.txt"), resource("fixture.template.md")));
        // an operation with no cell at all was not run: it is left out of the page (the suite has grown since)
        final String leftOut = PairedResultsPage.convert(FIXTURE, withoutAnOperation, resource("fixture-header.txt"),
                "{{pairs}}{{arms-ns}}").page();
        assertFalse(leftOut.contains("putNew"), leftOut);
        assertTrue(leftOut.contains("| getHit | 1 |"), leftOut);
        // but a cell present at one thread count and missing at another is a missing cell
        assertThrows(IllegalArgumentException.class, () -> PairedResultsPage.convert(FIXTURE, withoutAnOperation,
                resource("fixture-header.txt").replace("threads: 1\n", "threads: 1,4\n"), "{{pairs}}"));
    }

    @Test
    void aPlaceholderThatNamesSomethingTheDataLacksFailsTheConversion() throws IOException {
        final String raw = resource("fixture-raw.json");
        final String header = resource("fixture-header.txt");

        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(FIXTURE, raw, header, "{{median j4work/jdk;getMiss;1}}"));
        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(FIXTURE, raw, header, "{{median j4work/jdk;getHit;4}}"));
        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(FIXTURE, raw, header, "{{pairs}}{{cell j4work/jdk;getHit/1;nope}}"));
        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(FIXTURE, raw, header, "{{nothing}}"));
        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(FIXTURE, raw, header.replace("date: 2026-01-02\n", ""), "{{date}}"));
    }

    @Test
    void aCellWhoseRatioIsWithinTheTwinsDeviationFromOneIsNotDistinguishableFromNoise() throws IOException {
        // getHit: j4work/j4work#2 is 8/9 and 12/10, so its largest deviation from 1.0 is 0.2; j4work/jdk is 0.7,
        // 0.3 away: distinguishable. putNew: the twin is 1.1 and 0.889, floor 0.111; j4work/jdk is 0.95, 0.05 away.
        final Converted converted = PairedResultsPage.convert(FIXTURE, resource("fixture-twin-raw.json"),
                resource("fixture-header.txt"), "{{pairs}}{{aa}}{{noise}}\n\n{{range j4work/jdk;*;1}} "
                        + "{{range j4work/jdk;get*;1}}");

        final String page = converted.page().replaceAll("\\s+", " ");
        assertTrue(page.contains("| j4work/jdk | putNew at 1 thread (0.95×, floor 0.11) |"), page);
        assertFalse(page.contains("getHit at 1 thread (0.70"), "a distinguishable cell is not listed");
        assertTrue(page.contains("0.70× to 0.95× 0.70× to 0.70×"), "ranges over * and over a prefix");
        assertTrue(page.contains("| putNew | 0.99 [0.89, 1.10] |"), "the A/A twin table: the mean of 1.1 and 0.889");
    }

    @Test
    void aRecordedTranscriptionIsLeftByteForByteAndAnAbsentOneIsWritten(@TempDir Path directory) throws IOException {
        final Path recorded = directory.resolve("results-recorded.json");
        final Path absent = directory.resolve("results-absent.json");
        final String recordedText = "{\"recorded\": \"under the names of its date\"}\n";
        Files.writeString(recorded, recordedText, StandardCharsets.UTF_8);
        final String json = convert().json();

        PairedResultsPage.writeTranscriptionUnlessRecorded(recorded, json);
        PairedResultsPage.writeTranscriptionUnlessRecorded(absent, json);

        assertEquals(recordedText, Files.readString(recorded, StandardCharsets.UTF_8), "the recorded file is kept");
        assertEquals(json, Files.readString(absent, StandardCharsets.UTF_8), "an absent file is written");
    }

    @Test
    void theRawDirectoryIsNotAPageTranscription(@TempDir Path directory) throws IOException {
        Files.createDirectories(directory.resolve("raw"));
        Files.writeString(directory.resolve("results-x.json"), "{}", StandardCharsets.UTF_8);
        Files.writeString(directory.resolve("raw").resolve("primitive-map-paired-raw.json"), "[]",
                StandardCharsets.UTF_8);

        assertEquals(List.of("results-x"), ResultsFigures.pageStems(directory));
    }

    @Test
    void theCommittedPrimitivePagesAreTheConversionOfTheCommittedRawFiles() throws IOException {
        final Path raw = DATA.resolve("raw");
        Assumptions.assumeTrue(Files.isDirectory(raw) && Files.exists(raw.resolve("primitive-map-paired-raw.json")),
                "the raw paired files are not in this checkout, so there is nothing to convert");
        for (final Suite suite : List.of(PairedResultsPage.maps(), PairedResultsPage.sets())) {
            final Converted converted = PairedResultsPage.convert(suite,
                    Files.readString(raw.resolve(suite.rawPrefix() + "-paired-raw.json"), StandardCharsets.UTF_8),
                    Files.readString(raw.resolve(suite.rawPrefix() + "-header.txt"), StandardCharsets.UTF_8),
                    PairedResultsPage.template(suite));

            assertEquals(Files.readString(PAGES.resolve(suite.stem() + ".md"), StandardCharsets.UTF_8),
                    converted.page(), suite.stem() + ".md");
            // the transcription is a frozen record under the old names: it is read as the current names
            assertEquals(LegacyNames.read(DATA.resolve(suite.stem() + ".json")),
                    converted.json(), suite.stem() + ".json");
        }
    }

    private static final Suite GROWN = new Suite("results-grown", "grown", "Results: grown", "",
            List.of(new Arm("jdk", Implementation.JDK, "ConcurrentHashMap<Integer,Integer>", false),
                    new Arm("j4work", Implementation.J4WORK, "IntIntConcurrentHashMap", false),
                    new Arm("eclipse", Implementation.ECLIPSE, "IntIntHashMap", false)),
            List.of(new Pair("j4work", "jdk", "the int map over the boxed JDK map"),
                    new Pair("j4work", "eclipse", "the int map over Eclipse's map")),
            List.of("getHit", "putNew", "replace"),
            List.of(new Expectation("j4work/jdk", List.of("getHit"), 1.00, "at most 1.00 on getHit")), "j4work",
            Map.of("putNew", Set.of("eclipse")));
    private static final String TABLES = "{{setup}}\n\n{{pairs}}\n\n{{arms-ns}}\n\n{{expectation}}";

    private static String row(String operation, String arm, int round, double score) {
        return String.format("  {\"operation\": \"%s\", \"threads\": 1, \"arm\": \"%s\", \"round\": %d, "
                + "\"score\": %.6f}", operation, arm, round, score);
    }

    /**
     * The raw rows of the fixture (two rounds), plus eclipse on getHit: the operation putNew has no eclipse row.
     */
    private static String grownRaw(String... extraRows) throws IOException {
        final List<String> rows = new ArrayList<>(List.of(
                row("getHit", "j4work", 1, 8), row("getHit", "j4work", 2, 12), row("getHit", "jdk", 1, 10),
                row("getHit", "jdk", 2, 20), row("getHit", "eclipse", 1, 10), row("getHit", "eclipse", 2, 10),
                row("putNew:rebuild=true", "j4work", 1, 110), row("putNew:rebuild=true", "j4work", 2, 40),
                row("putNew:rebuild=true", "jdk", 1, 100), row("putNew:rebuild=true", "jdk", 2, 50)));
        rows.addAll(List.of(extraRows));
        return "[\n" + String.join(",\n", rows) + "\n]\n";
    }

    @Test
    void anOperationOfTheSuiteWithNoDataIsLeftOutOfEveryTableAndAnUnsupportedArmShowsADash() throws IOException {
        final String page = PairedResultsPage.convert(GROWN, grownRaw(), resource("fixture-header.txt"), TABLES)
                .page();

        assertFalse(page.contains("replace"), "no row, in any table, for an operation that was not run");
        assertTrue(page.contains("| putNew | 1 | 75 [50, 100] | 75 [40, 110] | - |"),
                "the arm that does not run the operation is a dash, not a zero");
        assertTrue(page.contains("| getHit | 1 | 15 [10, 20] | 10 [8.0, 12] | 10 [10, 10] |"));
        assertTrue(page.contains("| getHit | 1 | 1.00 [0.80, 1.20] |"),
                "the pair with eclipse has the operation it ran");
        assertEquals(2, page.split("\\| putNew \\| 1 \\|", -1).length - 1,
                "putNew: the pair with jdk and the ns table, and no row for the pair with eclipse");
        assertTrue(page.contains("pass: 1 of 1 cells"));
    }

    @Test
    void aPartlyPresentCellStillFailsTheConversion() throws IOException {
        final String header = resource("fixture-header.txt");
        // the operation replace has jdk and j4work in round 1 only: a supported arm lacks a round (the control)
        final String partlyRounds = grownRaw(row("replace", "j4work", 1, 5), row("replace", "j4work", 2, 5),
                row("replace", "jdk", 1, 5), row("replace", "eclipse", 1, 5), row("replace", "eclipse", 2, 5));
        // putNew where the unsupported arm has data is no reason to fail, a supported arm without data is
        final String missingArm = grownRaw().replace(row("putNew:rebuild=true", "jdk", 1, 100) + ",\n", "")
                .replace(",\n" + row("putNew:rebuild=true", "jdk", 2, 50), "");

        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(GROWN, partlyRounds, header, TABLES));
        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(GROWN, missingArm, header, TABLES));
    }

    @Test
    void aRawCellOfAnOperationTheSuiteDoesNotListFailsTheConversion() throws IOException {
        final String raw = grownRaw(row("getMiss", "j4work", 1, 5), row("getMiss", "j4work", 2, 5));

        assertThrows(IllegalArgumentException.class,
                () -> PairedResultsPage.convert(GROWN, raw, resource("fixture-header.txt"), TABLES));
    }

    @Test
    void aSuiteThatDeclaresNothingHasNoUnsupportedOperations() {
        assertEquals(Map.of(), FIXTURE.unsupported());
        assertEquals(Map.of(), PairedResultsPage.sets().unsupported());
        assertFalse(FIXTURE.isUnsupported("jdk", "getHit"));
        assertTrue(GROWN.isUnsupported("eclipse", "putNew"));
        assertFalse(GROWN.isUnsupported("eclipse", "getHit"));
    }
}
