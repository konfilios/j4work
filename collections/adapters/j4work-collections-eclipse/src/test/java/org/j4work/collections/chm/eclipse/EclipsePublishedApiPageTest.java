package org.j4work.collections.chm.eclipse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Gate: the page that says what is published names exactly the twelve adapters and the four exported packages of this
 * module.
 *
 * <p>The page {@code docs/using/published-api-and-stability.md} has a section "The Eclipse Collections adapters" with
 * a table of two columns. The first cell of each row is a backticked package name and the last cell holds the
 * backticked simple names of the types of that package. This test compares the package names with
 * {@link EclipsePublishedApi#EXPORTED_PACKAGES} and the type names with the simple names of
 * {@link EclipsePublishedApi#ADAPTERS}, in both directions, and the message names each one that the page lacks and
 * each name it has too many.
 */
class EclipsePublishedApiPageTest {

    private static final String PAGE = "docs/using/published-api-and-stability.md";

    private static final String SECTION_HEADING = "## The Eclipse Collections adapters";

    private static final Pattern BACKTICKED_NAME = Pattern.compile("`([A-Za-z][A-Za-z0-9.]*)`");

    @Test
    void theTableOfTheSectionNamesExactlyTheTwelveAdapters() throws IOException {
        final Set<String> expected = new TreeSet<>();
        for (final Class<?> type : EclipsePublishedApi.ADAPTERS) {
            expected.add(type.getSimpleName());
        }
        final Set<String> named = new TreeSet<>();
        for (final List<String> cells : rowsOfTheSection(readPage())) {
            named.addAll(backtickedNames(cells.get(cells.size() - 1)));
        }

        assertEquals(Set.of(), difference(expected, named), "adapters that the page does not name");
        assertEquals(Set.of(), difference(named, expected), "names on the page that are not adapters");
    }

    @Test
    void theTableOfTheSectionNamesExactlyTheFourExportedPackages() throws IOException {
        final Set<String> named = new TreeSet<>();
        for (final List<String> cells : rowsOfTheSection(readPage())) {
            named.addAll(backtickedNames(cells.get(0)));
        }

        assertEquals(Set.of(), difference(EclipsePublishedApi.EXPORTED_PACKAGES, named),
                "exported packages that the page does not name");
        assertEquals(Set.of(), difference(named, EclipsePublishedApi.EXPORTED_PACKAGES),
                "packages on the page that the module does not export");
    }

    private static Set<String> difference(Set<String> from, Set<String> minus) {
        final Set<String> result = new TreeSet<>(from);
        result.removeAll(minus);
        return result;
    }

    private static List<String> readPage() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Files.readAllLines(Path.of(root).resolve(PAGE));
    }

    /**
     * The cells of each data row of the tables under the heading of the section, without the header row and the
     * separator row.
     */
    private static List<List<String>> rowsOfTheSection(List<String> lines) {
        final List<List<String>> rows = new ArrayList<>();
        boolean inSection = false;
        for (final String line : lines) {
            if (line.startsWith("## ")) {
                inSection = line.equals(SECTION_HEADING);
            } else if (inSection && line.startsWith("|") && line.contains("`")) {
                rows.add(cellsOf(line));
            }
        }
        assertFalse(rows.isEmpty(), "the section '" + SECTION_HEADING + "' of " + PAGE + " has no table row");
        return rows;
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
