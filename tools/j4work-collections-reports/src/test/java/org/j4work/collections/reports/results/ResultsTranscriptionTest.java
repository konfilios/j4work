package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.j4work.collections.reports.RepositoryRoot;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The results pages were typed from paired runs whose raw JSON is not committed, so the page is the reference. The
 * transcription {@code data/experiments/<page-stem>.json} must equal the tables of its page cell by cell: every
 * number of every transcribed table appears verbatim, in place, in the matching table of the page, and the page has no
 * table the transcription lacks.
 */
class ResultsTranscriptionTest {

    /**
     * The structures that have results pages, as in {@link BenchmarkFiguresTest}.
     */
    private static final List<ResultsDirectory> RESULTS = ResultsDirectories.of(RepositoryRoot.docs(),
            RepositoryRoot.resolve("data"));

    @Test
    void everyTranscribedTableEqualsTheMatchingTableOfItsPageCellByCell() throws IOException {
        for (final ResultsDirectory directory : RESULTS) {
            final List<String> stems = ResultsFigures.pageStems(directory.data());
            assertFalse(stems.isEmpty(), directory.pages() + ": at least one results page is transcribed");
            for (final String stem : stems) {
                final List<ResultTable> transcribed = ResultsFigures.tables(directory.data(), stem);
                final List<String> lines = Files.readAllLines(directory.pages().resolve(stem + ".md"),
                        StandardCharsets.UTF_8);
                final List<MarkdownTables.PageTable> onPage = MarkdownTables.parse(lines);

                assertEquals(onPage.size(), transcribed.size(), stem + ": the page and the transcription have the "
                        + "same number of tables");
                for (int index = 0; index < onPage.size(); index++) {
                    final String where = stem + ", table " + index + " (" + transcribed.get(index).title() + ")";
                    assertEquals(index, transcribed.get(index).index(), where);
                    assertEquals(onPage.get(index).columns(), transcribed.get(index).columns(), where + ": header");
                    assertEquals(onPage.get(index).rows(), transcribed.get(index).rows(), where + ": cells");
                }
            }
        }
    }
}
