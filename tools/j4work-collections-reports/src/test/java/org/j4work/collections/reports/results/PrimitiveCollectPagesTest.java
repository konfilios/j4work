package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * The section "What a stream costs" of the page about the streams of the primitive collections states the headline
 * ratios of two results pages, the cost of collecting into a concurrent map and the cost of a sequential sum against
 * the JDK's boxed stream. Each stated median must be the cell it names in the recorded data, so that a page that states
 * a number the data does not hold, or a data file that moved under the page, fails here.
 */
class PrimitiveCollectPagesTest {

    private static final String COLLECT_STEM = "results-2026-12-11-primitive-collect";
    private static final String SUM_STEM = "results-2026-12-11-primitive-stream-vs-jdk";
    private static final String COLLECTOR_ROW = "primitiveCollector/jdkToConcurrentMap";
    private static final String SUM_ROW = "primitive/jdkBoxed";
    private static final String MEDIAN_COLUMN = "median";
    private static final int SMALL_TABLE = 0;
    private static final int LARGE_TABLE = 1;

    @Test
    void theCollectorMedianAtTenThousandKeysIsTheCellOfTheRunAfterTheChange() throws IOException {
        assertStated("took " + cell(COLLECT_STEM, SMALL_TABLE, COLLECTOR_ROW)
                + " times the time of the JDK's `Collectors.toConcurrentMap` on a boxed stream at 10,000 keys");
    }

    @Test
    void theCollectorMedianAtOneMillionKeysIsTheCellOfTheRunAfterTheChange() throws IOException {
        assertStated("keys and " + cell(COLLECT_STEM, LARGE_TABLE, COLLECTOR_ROW) + " at 1,000,000 ([results]");
    }

    @Test
    void theSumMedianAtTenThousandEntriesIsTheCellOfTheRun() throws IOException {
        assertStated("took " + cell(SUM_STEM, SMALL_TABLE, SUM_ROW)
                + " times the time of the JDK's boxed stream at 10,000 entries");
    }

    @Test
    void theSumMedianAtOneMillionEntriesIsTheCellOfTheRun() throws IOException {
        assertStated("entries and " + cell(SUM_STEM, LARGE_TABLE, SUM_ROW) + " at 1,000,000, a difference");
    }

    @Test
    void theSectionLinksBothResultsPages() throws IOException {
        assertStated("(../measurements/experiments/" + COLLECT_STEM + ".md)");
        assertStated("(../measurements/experiments/" + SUM_STEM + ".md)");
    }

    private static void assertStated(String sentence) throws IOException {
        assertTrue(sectionOfUsingPage().contains(sentence), "the section of the using page states: " + sentence);
    }

    /**
     * The median of one row of a recorded results page, as the page writes it.
     */
    private static String cell(String stem, int tableIndex, String rowLabel) throws IOException {
        final ResultTable table = ResultsFigures.tables(RepositoryRoot.resolve("data", "experiments"), stem)
                .get(tableIndex);
        final int index = table.columns().indexOf(MEDIAN_COLUMN);
        assertTrue(index >= 0, "table " + tableIndex + " has the column " + MEDIAN_COLUMN);
        for (final List<String> row : table.rows()) {
            if (row.get(0).equals(rowLabel)) {
                return row.get(index);
            }
        }
        throw new AssertionError("table " + tableIndex + " has no row " + rowLabel);
    }

    private static String sectionOfUsingPage() throws IOException {
        final String page = Files.readString(RepositoryRoot.docs().resolve("using").resolve("primitive-streams.md"),
                StandardCharsets.UTF_8);
        final int start = page.indexOf("\n## What a stream costs\n");
        assertTrue(start >= 0, "the page has the section What a stream costs");
        return page.substring(start).replace('\n', ' ');
    }
}
