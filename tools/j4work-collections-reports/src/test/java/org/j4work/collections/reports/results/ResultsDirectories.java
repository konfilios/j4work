package org.j4work.collections.reports.results;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The places that have results pages, for the tests that gate them.
 */
final class ResultsDirectories {

    /**
     * The property that names further directories, comma-separated, relative to the module directory. Each is a pages
     * directory with its {@code data} directory beside the pages (the layout of the internal report directories) and
     * holds recorded pages only.
     */
    static final String EXTRA = "j4work.results.directories";

    private ResultsDirectories() {
    }

    /**
     * The public place, with its pages below the documentation root ({@code docs/measurements/experiments}) and its
     * data below the data directory ({@code data/experiments}), then the directories of the property.
     */
    static List<ResultsDirectory> of(Path docs, Path data) {
        final List<ResultsDirectory> directories = new ArrayList<>();
        directories.add(new ResultsDirectory(docs.resolve("measurements").resolve("experiments"),
                data.resolve("experiments"), false));
        final String extra = System.getProperty(EXTRA, "");
        for (final String name : extra.split(",")) {
            if (!name.isBlank()) {
                directories.add(ResultsDirectory.withDataBeside(Path.of(name.strip())));
            }
        }
        return List.copyOf(directories);
    }
}
