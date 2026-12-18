package org.j4work.collections.reports.results;

import java.nio.file.Path;
import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.measurement.format.RecordedPages;

/**
 * A place that has results pages, for the tests that gate them: the directory of the pages, with the directory of
 * their charts ({@code figures}) beside them, and the directory of the data files, which holds the transcription of
 * each page and the raw files under {@code raw}.
 *
 * @param pages the directory of the results pages and of their {@code figures} directory
 * @param data  the directory of the transcriptions ({@code <page-stem>.json}) and of the {@code raw} directory
 * @param allRecorded whether every page of the directory is a recorded page; otherwise the public list decides
 */
record ResultsDirectory(Path pages, Path data, boolean allRecorded) {

    /**
     * The place whose data directory is {@code data} beside the pages, as in the internal report directories, whose
     * pages were all recorded.
     */
    static ResultsDirectory withDataBeside(Path pages) {
        return new ResultsDirectory(pages, pages.resolve("data"), true);
    }

    /**
     * The form of the page with this stem.
     */
    PageForm formOf(String stem) {
        return allRecorded ? PageForm.RECORDED : RecordedPages.formOf(stem);
    }
}
