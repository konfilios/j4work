package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Gate: the page that says what is published names exactly the types the other gates of the published API hold.
 *
 * <p>The page {@code docs/using/published-api-and-stability.md} has a table under the heading "What is
 * published". The rows of the hash map module (the row that starts with the module name and the rows after it that
 * leave the module cell empty) carry the published types of the eight exported packages as backticked simple names in
 * their last cell. This test compares those names with the simple names of {@link PublishedApi#ALL}, in both
 * directions, and the message names each type that the page lacks and each name it has too many.
 */
class PublishedApiPageTest {

    private static final String PAGE = "docs/using/published-api-and-stability.md";

    private static final String SECTION_HEADING = "## What is published";

    private static final String MODULE_CELL = "`j4work-collections`";

    private static final String MINOR_RELEASE_SENTENCE = "A minor release may add a method to one of them.";

    private static final Pattern BACKTICKED_NAME = Pattern.compile("`([A-Za-z][A-Za-z0-9]*)`");

    @Test
    void theTableOfThePageNamesExactlyThePublishedTypesOfTheHashMapModule() throws IOException {
        final Set<String> expected = new TreeSet<>();
        for (final Class<?> type : PublishedApi.ALL) {
            expected.add(type.getSimpleName());
        }
        final Set<String> named = namesInTheRowsOfTheHashMapModule(readPage());

        final Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(named);
        final Set<String> extra = new TreeSet<>(named);
        extra.removeAll(expected);

        assertEquals(Set.of(), missing, "published types that the page does not name: " + missing);
        assertEquals(Set.of(), extra, "names on the page that are not published types: " + extra);
    }

    @Test
    void thePromiseSaysThatAMinorReleaseMayAddAMethodToAnInterface() throws IOException {
        final String text = String.join(" ", readPage()).replaceAll("\\s+", " ");

        assertTrue(text.contains(MINOR_RELEASE_SENTENCE),
                "the section The promise of the page must say: " + MINOR_RELEASE_SENTENCE);
    }

    private static List<String> readPage() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Files.readAllLines(Path.of(root).resolve(PAGE));
    }

    /**
     * The names in the last cell of the module's rows of the table under the heading, in any order.
     */
    private static Set<String> namesInTheRowsOfTheHashMapModule(List<String> lines) {
        final Set<String> names = new TreeSet<>();
        boolean inSection = false;
        boolean inModuleRows = false;
        for (final String line : lines) {
            if (line.startsWith("## ")) {
                inSection = line.equals(SECTION_HEADING);
                inModuleRows = false;
            } else if (inSection && line.startsWith("|")) {
                final List<String> cells = cellsOf(line);
                inModuleRows = startsOrContinuesTheModule(cells, inModuleRows);
                if (inModuleRows) {
                    names.addAll(backtickedNames(cells.get(cells.size() - 1)));
                }
            }
        }
        return names;
    }

    private static boolean startsOrContinuesTheModule(List<String> cells, boolean inModuleRows) {
        final String moduleCell = cells.get(0);
        if (moduleCell.equals(MODULE_CELL)) {
            return true;
        }
        return inModuleRows && moduleCell.isEmpty();
    }

    private static List<String> cellsOf(String row) {
        final String inner = row.substring(1, row.lastIndexOf('|'));
        return Arrays.stream(inner.split("\\|", -1)).map(String::strip).toList();
    }

    private static Set<String> backtickedNames(String cell) {
        final Set<String> names = new TreeSet<>();
        final Matcher matcher = BACKTICKED_NAME.matcher(cell);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return names;
    }
}
