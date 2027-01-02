package org.j4work.collections.chm.fastutil.jackson2tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Gate: the sentences about the fastutil adapters in the Jackson 2 line, on {@code docs/using/jackson-adapters.md} and
 * on {@code docs/design/jackson-support.md}, state what {@code FastutilAdaptersJsonTest} of this package runs: the
 * twenty-two classes, a plain Jackson 2 mapper, the last value of a duplicate key and a stored null. That test pins the
 * behaviour; this one ties the sentences of the pages to it. The sentence that Jackson's own 2.x datatype modules, as
 * listed at Maven Central when the page was written, include none for fastutil is a fact about someone else's
 * releases and has no behaviour test, on purpose: a class that is missing from a class path would prove nothing about
 * what Jackson publishes. The test checks that the page says it, with the date of the reading. The sentence that an
 * artifact would differ from plain Jackson only in avoiding the boxing, which has not been measured, is pinned for the
 * Jackson 3 line by its twin and is repeated here for the Jackson 2 line.
 */
class FastutilPagesJsonTest {

    private static final int CLASSES_OF_THE_MODULE = 22;

    private static final List<String> USING_SENTENCES = List.of(
            "In the Jackson 2 line the same twenty-two classes need no module either: a plain Jackson 2 mapper writes "
                    + "them as a JSON object or array and reads them back equal, a duplicate key keeps the last "
                    + "value and a JSON `null` is stored.");

    private static final List<String> DESIGN_SENTENCES = List.of(
            "## The Jackson 2 line has no fastutil artifact either",
            "For the same reason as in Jackson 3, the fastutil adapters have no artifact in the Jackson 2 line.",
            "A plain Jackson 2 mapper writes and reads the twenty-two adapters, with the last value "
                    + "of a duplicate key and "
                    + "a stored `null`, so there is nothing that a module of ours has to make work",
            "an artifact would differ from plain Jackson only in avoiding the boxing, which has not been measured.",
            "Jackson's own 2.x datatype modules, as listed at Maven Central when this page was written (December "
                    + "2026), include none for fastutil");

    @Test
    void theTwentyTwoClassesOfThePagesAreThoseOfTheJsonTest() {
        assertEquals(CLASSES_OF_THE_MODULE,
                FastutilAdaptersJsonTest.mapKinds().count() + FastutilAdaptersJsonTest.setKinds().count());
    }

    @Test
    void theSentencesOfThePagesAreThere() throws IOException {
        assertContainsAll(page("docs/using/jackson-adapters.md"), USING_SENTENCES);
        assertContainsAll(page("docs/design/jackson-support.md"), DESIGN_SENTENCES);
    }

    private static void assertContainsAll(String text, List<String> sentences) {
        final String flat = text.replace("\n", " ");
        for (final String sentence : sentences) {
            assertTrue(flat.contains(sentence), "the page lacks: " + sentence);
        }
    }

    private static String page(String relative) throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(), "the system property j4work.repo.root is not set");
        return Files.readString(Path.of(root).resolve(relative));
    }
}
