package org.j4work.collections.chm.fastutil.jacksontests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Gate: the section "fastutil adapters" of {@code docs/using/jackson-adapters.md} and the sections of
 * {@code docs/design/jackson-support.md} that concern fastutil state what {@code FastutilAdaptersJsonTest} runs: the
 * twenty-two classes, a plain mapper, the same JSON with Jackson's fastutil module beside them, the last value of a
 * duplicate key and a stored null. That test pins the behaviour; this one ties the sentences of the pages to it. The
 * sentence that an artifact for unboxed reading and writing is not measured has no behaviour to pin, and the test
 * checks that the page says so.
 */
class FastutilPagesJsonTest {

    private static final int CLASSES_OF_THE_MODULE = 22;

    private static final List<String> USING_SENTENCES = List.of(
            "The twenty-two classes of `j4work-collections-fastutil` need no module and no artifact beyond the "
                    + "adapters themselves.",
            "fastutil's interfaces extend `java.util.Map` and `java.util.Set`, so Jackson writes and reads the "
                    + "adapters as it does any map and set, with a plain mapper",
            "A key that occurs twice in the JSON object keeps the last value, and a JSON `null` as the value of an "
                    + "object-valued map is stored, as for fastutil's own `Int2ObjectOpenHashMap`.",
            "Jackson's own fastutil module may be registered beside the adapters: the JSON is the same with or "
                    + "without it.");

    private static final List<String> DESIGN_SENTENCES = List.of(
            "The interfaces of fastutil extend `java.util.Map` and `java.util.Set`.",
            "registering Jackson's fastutil module beside them changes nothing in the JSON",
            "how much faster that is has not been measured, and this page makes no claim about it.",
            "Such an artifact can be added without changing the JSON");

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

    @Test
    void theDesignPageIsLinkedFromTheUsingPageAndFromTheFastutilDesignPage() throws IOException {
        assertTrue(page("docs/using/jackson-adapters.md").contains("(../design/jackson-support.md)"));
        assertTrue(page("docs/design/fastutil-adapters.md").contains("(jackson-support.md)"));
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
