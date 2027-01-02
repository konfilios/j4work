package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.j4work.collections.measurement.format.RecordedPages;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * The list of recorded pages against the experiment reports of the public tree: the twenty-one pages that were recorded
 * are the pages of the directory, so a page added later is not silently treated as recorded, and a recorded page
 * cannot fall off the list.
 */
class RecordedPagesListTest {

    private static final Set<String> RECORDED = Set.of(
            "results-2026-11-06-chm",
            "results-2026-11-07-chm-loop-shapes",
            "results-2026-11-07-set-loop-shapes",
            "results-2026-11-07-set",
            "results-2026-11-23-generic-write-allocation",
            "results-2026-12-05-stored-instance",
            "results-2026-12-06-stored-instance-removal",
            "results-2026-12-08-interface-call",
            "results-2026-12-10-primitive-stream",
            "results-2026-12-10-primitive-stream-cost",
            "results-2026-12-11-primitive-collect",
            "results-2026-12-11-primitive-stream-vs-jdk",
            "results-2026-12-05-eclipse-adapters",
            "results-2026-12-08-fastutil-adapters",
            "results-2026-11-open-classes-maps",
            "results-2026-11-open-classes-sets",
            "results-2026-11-primitive-maps",
            "results-2026-11-primitive-sets",
            "results-2026-11-table-policy",
            "results-2026-12-30-skiplist-view-walk",
            "results-2027-01-01-fastutil-sorted-adapters");

    @Test
    void thePublicListHoldsExactlyTheTwentyOneRecordedExperimentPages() {
        assertEquals(new TreeSet<>(RECORDED), new TreeSet<>(RecordedPages.stems()));
    }

    @Test
    void theExperimentReportsOfThePublicTreeAreExactlyTheRecordedPages() throws IOException {
        final Set<String> pages = new TreeSet<>();
        try (Stream<Path> files = Files.list(RepositoryRoot.docs().resolve("measurements").resolve("experiments"))) {
            files.map(file -> file.getFileName().toString())
                    .filter(name -> name.startsWith("results-") && name.endsWith(".md"))
                    .forEach(name -> pages.add(name.substring(0, name.length() - ".md".length())));
        }
        assertEquals(new TreeSet<>(RECORDED), pages,
                "a page that is not listed here and in RecordedPages is in the current form; a listed page is gone");
    }
}
