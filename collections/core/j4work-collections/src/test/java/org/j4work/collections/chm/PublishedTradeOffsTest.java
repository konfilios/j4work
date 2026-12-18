package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Gate: no Trade-offs block of a published type has a heading that only says "n/a".
 *
 * <p>A class that owns a structure or a protocol writes the headings that apply to it and leaves the others out. This
 * test reads the source of each of the types of {@link PublishedApi#ALL}, takes the Javadoc comment directly above the
 * type declaration and fails for every list item whose text after the bold heading is "n/a", with or without a full
 * stop and in any case. The failure names the type and the heading.
 */
class PublishedTradeOffsTest {

    private static final String MAIN_SOURCES = "collections/core/j4work-collections/src/main/java/";

    private static final String COMMENT_START = "/**";

    private static final String COMMENT_END = "*/";

    private static final Pattern EMPTY_HEADING = Pattern.compile(
            "<li>\\s*<b>([^<]+?)</b>\\s*n/a\\.?\\s*</li>", Pattern.CASE_INSENSITIVE);

    @Test
    void noPublishedTypeHasATradeOffsHeadingThatOnlySaysNotApplicable() throws IOException {
        final Path root = repositoryRoot();
        final List<String> violations = new ArrayList<>();
        for (final Class<?> type : PublishedApi.ALL) {
            final Path file = root.resolve(MAIN_SOURCES + type.getName().replace('.', '/') + ".java");
            final String comment = commentAboveTheDeclaration(Files.readString(file), type.getSimpleName());
            for (final String heading : emptyHeadingsOf(comment)) {
                violations.add(type.getSimpleName() + ": the heading '" + heading + "' only says n/a");
            }
        }
        assertTrue(violations.isEmpty(), violations.size() + " headings of published types only say n/a:\n"
                + String.join("\n", violations));
    }

    @Test
    void theScanFindsAHeadingThatOnlySaysNotApplicableInAnyCaseAndWithOrWithoutAFullStop() {
        final String comment = "<ul>\n <li><b>size():</b> n/a.</li>\n <li><b>Ordering:</b> N/A</li>\n"
                + " <li><b>Memory:</b> n/a (none).</li>\n <li><b>Read path:</b> a lookup.</li>\n</ul>";

        assertEquals(List.of("size():", "Ordering:"), emptyHeadingsOf(comment));
    }

    private static List<String> emptyHeadingsOf(String comment) {
        final List<String> headings = new ArrayList<>();
        final Matcher matcher = EMPTY_HEADING.matcher(comment);
        while (matcher.find()) {
            headings.add(matcher.group(1).strip());
        }
        return headings;
    }

    /**
     * The Javadoc comment that ends last before the declaration of the type: the text from its opening to its end.
     */
    private static String commentAboveTheDeclaration(String source, String simpleName) {
        final Pattern declaration = Pattern.compile(
                "^(?:public |protected |abstract |final |sealed )*(?:class|interface|enum|record) "
                        + Pattern.quote(simpleName) + "\\b", Pattern.MULTILINE);
        final Matcher matcher = declaration.matcher(source);
        assertTrue(matcher.find(), "no declaration of " + simpleName + " found in its source");
        final int commentEnd = source.lastIndexOf(COMMENT_END, matcher.start());
        final int commentStart = source.lastIndexOf(COMMENT_START, commentEnd);
        assertFalse(commentEnd < 0 || commentStart < 0, "no Javadoc comment above the declaration of " + simpleName);
        return source.substring(commentStart, commentEnd);
    }

    private static Path repositoryRoot() {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Path.of(root);
    }
}
