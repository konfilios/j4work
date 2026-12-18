package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * The section "What a stream costs" of the page about the streams of the primitive collections states two ranges of
 * measured ratios. Each range must be the lowest and the highest median of its column over every cell of the recorded
 * results page, so that a page that states a number the data does not hold, or a data file that moved under the page,
 * fails here. Its second paragraph states five medians of single cells of the page about where the cost of a sequential
 * stream goes, and each of them must be the cell it names.
 */
class PrimitiveStreamsCostPageTest {

    private static final String RESULTS_STEM = "results-2026-12-10-primitive-stream";
    private static final String COST_STEM = "results-2026-12-10-primitive-stream-cost";
    private static final String STREAM_COLUMN = "stream/iterator";
    private static final String PARALLEL_COLUMN = "parallelStream/iterator";

    @Test
    void theSequentialStreamRangeOfTheUsingPageIsTheRangeOfTheRecordedMedians() throws IOException {
        assertTrue(sectionOfUsingPage().contains(range(STREAM_COLUMN) + " times the time"),
                "the stated range of " + STREAM_COLUMN + " is " + range(STREAM_COLUMN));
    }

    @Test
    void theParallelStreamRangeOfTheUsingPageIsTheRangeOfTheRecordedMedians() throws IOException {
        assertTrue(sectionOfUsingPage().contains(range(PARALLEL_COLUMN) + " of the iterator's time"),
                "the stated range of " + PARALLEL_COLUMN + " is " + range(PARALLEL_COLUMN));
    }

    @Test
    void theSectionLinksTheResultsPageItStatesNumbersFrom() throws IOException {
        assertTrue(sectionOfUsingPage().contains("(../measurements/experiments/" + RESULTS_STEM + ".md)"));
    }

    @Test
    void theDirectSpliteratorMedianOfTheUsingPageIsTheCellOfTheSecondRun() throws IOException {
        assertStated("took " + cellMedian(2, "setSum", "directSpliterator/iterator") + " times the iterator's time");
    }

    @Test
    void theForEachMedianOfTheUsingPageIsTheCellOfTheSecondRun() throws IOException {
        assertStated("beside " + cellMedian(2, "setSum", "forEach/iterator") + " for `forEach`");
    }

    @Test
    void theSpliteratorMedianThroughAStreamOfTheUsingPageIsTheCellOfTheSecondRun() throws IOException {
        assertStated("and it took " + cellMedian(2, "setSum", "spliterator/iterator") + " when a stream handed it out");
    }

    @Test
    void theDirectMedianOfTheJdkSetOfTheUsingPageIsTheCellOfTheFirstRun() throws IOException {
        assertStated(cellMedian(0, "jdkSetSum", "spliterator/iterator") + " directly");
    }

    @Test
    void theStreamMedianOfTheJdkSetOfTheUsingPageIsTheCellOfTheFirstRun() throws IOException {
        assertStated("and " + cellMedian(0, "jdkSetSum", "streamForEach/iterator") + " through a stream");
    }

    @Test
    void theSectionLinksTheCostResultsPageItStatesNumbersFrom() throws IOException {
        assertStated("(../measurements/experiments/" + COST_STEM + ".md)");
    }

    private static void assertStated(String sentence) throws IOException {
        assertTrue(sectionOfUsingPage().contains(sentence), "the section of the using page states: " + sentence);
    }

    /**
     * The median of one cell of the recorded results page of the cost of a stream, as the page writes it.
     */
    private static String cellMedian(int tableIndex, String operation, String column) throws IOException {
        final ResultTable table = ResultsFigures.tables(RepositoryRoot.resolve("data", "experiments"), COST_STEM)
                .get(tableIndex);
        final int index = table.columns().indexOf(column);
        assertTrue(index >= 0, "table " + tableIndex + " has the column " + column);
        for (final List<String> row : table.rows()) {
            if (row.get(0).equals(operation)) {
                return row.get(index).substring(0, row.get(index).indexOf(' '));
            }
        }
        throw new AssertionError("table " + tableIndex + " has no row " + operation);
    }

    private static String sectionOfUsingPage() throws IOException {
        final String page = Files.readString(RepositoryRoot.docs().resolve("using").resolve("primitive-streams.md"),
                StandardCharsets.UTF_8);
        final int start = page.indexOf("\n## What a stream costs\n");
        assertTrue(start >= 0, "the page has the section What a stream costs");
        return page.substring(start).replace('\n', ' ');
    }

    /**
     * The lowest and the highest median of the column over the rows of every table, as the page writes them.
     */
    private static String range(String column) throws IOException {
        final DoubleSummaryStatistics medians = new DoubleSummaryStatistics();
        for (final ResultTable table : ResultsFigures.tables(RepositoryRoot.resolve("data", "experiments"),
                RESULTS_STEM)) {
            final int index = table.columns().indexOf(column);
            assertTrue(index >= 0, "table " + table.index() + " has the column " + column);
            for (final List<String> row : table.rows()) {
                medians.accept(Double.parseDouble(row.get(index).substring(0, row.get(index).indexOf(' '))));
            }
        }
        return String.format(Locale.ROOT, "%.2f to %.2f", medians.getMin(), medians.getMax());
    }
}
