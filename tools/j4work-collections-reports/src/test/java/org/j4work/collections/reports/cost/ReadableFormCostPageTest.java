package org.j4work.collections.reports.cost;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * Every number that the page {@code docs/design/what-the-readable-form-costs.md} quotes from the counts is computed
 * from the data file here, written the way the page writes it, and has to stand in the text of the page. The table of
 * the counts is not on that page; the generated page holds it.
 */
class ReadableFormCostPageTest {

    private static final Path PAGE = Path.of("docs", "design", "what-the-readable-form-costs.md");
    private static final List<String> GENERIC_MAP_SCOPES = List.of("generic-map", "table", "bin", "shared");

    private static String page() throws IOException {
        return Files.readString(RepositoryRoot.resolve(PAGE.toString())).replaceAll("\\s+", " ");
    }

    private static int sum(List<String> scopes, String column) throws IOException {
        int sum = 0;
        for (final String scope : scopes) {
            sum += CostCountsFile.number(scope, column);
        }
        return sum;
    }

    private static String ratio(int numerator, int denominator) {
        return String.format(Locale.ROOT, "%.1f", (double) numerator / denominator);
    }

    private static String size(int classes, int methods, int codeLines) {
        return CostCountsPage.exact(classes) + " classes and " + CostCountsPage.exact(methods) + " methods in "
                + CostCountsPage.exact(codeLines) + " code lines";
    }

    private static void assertQuoted(String page, String fragment) {
        assertTrue(page.contains(fragment), PAGE + " does not carry \"" + fragment + "\"; the data file says so");
    }

    @Test
    void theJdkClassAndTheGenericMapAreQuotedAsTheDataFileHasThem() throws IOException {
        final String page = page();
        assertQuoted(page, size(CostCountsFile.number("jdk", "classes"), CostCountsFile.number("jdk", "methods"),
                CostCountsFile.number("jdk", "codeLines")));
        assertQuoted(page, size(sum(GENERIC_MAP_SCOPES, "classes"), sum(GENERIC_MAP_SCOPES, "methods"),
                sum(GENERIC_MAP_SCOPES, "codeLines")));
    }

    @Test
    void theRatiosOfTheGenericMapToTheJdkClassAreQuotedAsComputed() throws IOException {
        final String lines = ratio(sum(GENERIC_MAP_SCOPES, "codeLines"), CostCountsFile.number("jdk", "codeLines"));
        final String methods = ratio(sum(GENERIC_MAP_SCOPES, "methods"), CostCountsFile.number("jdk", "methods"));
        assertQuoted(page(), lines + " times the code lines and " + methods + " times the methods");
    }

    @Test
    void theOtherQuotedCountsAreQuotedAsTheDataFileHasThem() throws IOException {
        final String page = page();
        final int primitiveClasses = sum(List.of("primitive-map", "primitive-set"), "classes");
        assertQuoted(page, "the primitive maps and sets are " + CostCountsPage.exact(primitiveClasses) + " classes");
        assertQuoted(page, CostCountsPage.exact(CostCountsFile.number("eclipse-module", "public"))
                + " public methods");
        assertQuoted(page, CostCountsPage.exact(CostCountsFile.number("chm-module", "protected"))
                + " protected methods");
    }

    @Test
    void thePageLinksTheGeneratedCountsPage() throws IOException {
        assertQuoted(page(), "(readable-form-counts.md)");
    }
}
