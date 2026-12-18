package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Gate: the page {@code docs/using/native-image.md} states the GraalVM version of the native tests, the metadata
 * directory of each of the three jars, who registers the classes of keys and values, and the command that runs the
 * native tests.
 *
 * <p>Each statement is pinned to a constant here, so that the page cannot drift from what was tested.
 */
class NativeImagePageTest {

    private static final String PAGE = "docs/using/native-image.md";

    private static final String VERSION_SENTENCE = "runs as native code on GraalVM Community 25.0.5.1.";

    private static final String METADATA_DIRECTORY = "META-INF/native-image/org.j4work.collections/";

    private static final List<String> ARTIFACT_IDS = List.of(
            "j4work-collections",
            "j4work-collections-eclipse",
            "j4work-collections-fastutil");

    private static final String APPLICATION_STATEMENT =
            "The classes of the keys, values and elements are the application's to register.";

    private static final String COMMAND = "./mvnw -Pnative -pl :j4work-collections-native-tests -am verify";

    @Test
    void thePageNamesTheGraalVmVersionOfTheNativeTests() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(VERSION_SENTENCE),
                "the page lacks the sentence: " + VERSION_SENTENCE);
    }

    @Test
    void thePageNamesTheMetadataDirectoryOfEveryJar() throws IOException {
        final String text = pageText();

        for (final String artifactId : ARTIFACT_IDS) {
            final String directory = METADATA_DIRECTORY + artifactId;
            assertTrue(text.contains("`" + directory + "`"), "the page lacks the directory: " + directory);
        }
    }

    @Test
    void thePageStatesThatTheApplicationRegistersTheClassesOfKeysAndValues() throws IOException {
        assertTrue(pageText().replace("\n", " ").contains(APPLICATION_STATEMENT),
                "the page lacks the statement: " + APPLICATION_STATEMENT);
    }

    @Test
    void thePageGivesTheCommandThatRunsTheNativeTests() throws IOException {
        assertTrue(pageText().contains(COMMAND), "the page lacks the command: " + COMMAND);
    }

    private static String pageText() throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Files.readString(Path.of(root).resolve(PAGE));
    }
}
