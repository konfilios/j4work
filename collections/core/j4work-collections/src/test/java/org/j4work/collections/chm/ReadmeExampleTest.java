package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.junit.jupiter.api.Test;

/**
 * Gate: the four examples of the front page of the repository and of the page "getting started" compile, run and do
 * what their comments say.
 *
 * <p>Each example is the text of one test method between its pair of marker comments (a map with object keys, a set of
 * objects, a map with primitive keys, a set of primitives). One test reads {@code README.md} under the repository root
 * and requires the java code fences before the heading {@value #ECLIPSE_HEADING} to be exactly two and to equal
 * examples 3 and 4, in that order; another reads {@code docs/using/getting-started.md} and requires its java code
 * fences to be exactly four and to equal examples 3, 4, 2 and 1, in that order. The comparison is line for line after
 * the common indentation is removed, so that the pages cannot show code that is not compiled.
 */
class ReadmeExampleTest {

    private static final String README = "README.md";

    private static final String GETTING_STARTED = "docs/using/getting-started.md";

    private static final String SOURCE =
            "collections/core/j4work-collections/src/test/java/org/j4work/collections/chm/ReadmeExampleTest.java";

    private static final String ECLIPSE_HEADING = "### With Eclipse Collections";

    private static final String MARKER_PREFIX = "// README example ";

    private static final List<Integer> README_EXAMPLES = List.of(3, 4);

    private static final List<Integer> GETTING_STARTED_EXAMPLES = List.of(3, 4, 2, 1);

    private static final String JAVA_FENCE_OPENING = "```java";

    private static final String FENCE = "```";

    @Test
    void theExampleOfAMapWithObjectKeysRunsAndDoesWhatItsCommentsSay() {
        // README example 1: begin
        ConcurrentMap<String, Integer> counts = new ViewlessConcurrentHashMap<>();
        counts.merge("a", 1, Integer::sum);
        Integer count = counts.get("a");        // 1
        // README example 1: end

        assertEquals(Integer.valueOf(1), count);
    }

    @Test
    void theExampleOfASetOfObjectsRunsAndDoesWhatItsCommentsSay() {
        // README example 2: begin
        Set<String> seen = new ObjectConcurrentHashSet<>();
        boolean first = seen.add("a");          // true
        boolean again = seen.add("a");          // false
        // README example 2: end

        assertTrue(first);
        assertFalse(again);
    }

    @Test
    void theExampleOfAMapWithPrimitiveKeysRunsAndDoesWhatItsCommentsSay() {
        // README example 3: begin
        ConcurrentIntObjectMap<String> names = new IntObjectConcurrentHashMap<>();
        names.put(7, "seven");
        String seven = names.get(7);            // "seven", and no Integer was allocated for the key
        // README example 3: end

        assertEquals("seven", seven);
    }

    @Test
    void theExampleOfASetOfPrimitivesRunsAndDoesWhatItsCommentsSay() {
        // README example 4: begin
        ConcurrentLongSet ids = new LongConcurrentHashSet();
        boolean added = ids.add(42L);           // true
        boolean present = ids.contains(42L);    // true, and no Long was allocated
        // README example 4: end

        assertTrue(added);
        assertTrue(present);
    }

    @Test
    void theJavaFencesBeforeTheEclipseHeadingOfTheReadmeAreExamplesThreeAndFour() throws IOException {
        final List<String> page = readLines(README);
        final int heading = page.indexOf(ECLIPSE_HEADING);
        assertTrue(heading >= 0, README + " has no heading '" + ECLIPSE_HEADING + "'");

        assertFencesAreExamples(README, javaFences(page.subList(0, heading)), README_EXAMPLES);
    }

    @Test
    void theJavaFencesOfTheGettingStartedPageAreExamplesThreeFourTwoAndOne() throws IOException {
        final List<String> page = readLines(GETTING_STARTED);

        assertFencesAreExamples(GETTING_STARTED, javaFences(page), GETTING_STARTED_EXAMPLES);
    }

    private static void assertFencesAreExamples(final String pagePath, final List<List<String>> fences,
            final List<Integer> exampleNumbers) throws IOException {
        final List<String> source = readLines(SOURCE);

        assertEquals(exampleNumbers.size(), fences.size(), "found " + fences.size() + " java code fences in "
                + pagePath + ", expected " + exampleNumbers.size());
        for (int position = 0; position < exampleNumbers.size(); position++) {
            final int number = exampleNumbers.get(position);
            final List<String> example = withoutCommonIndentation(linesBetweenMarkers(source, number));
            assertNotEquals(List.of(), example, "example " + number + " between the markers of " + SOURCE
                    + " is empty");
            assertEquals(example, fences.get(position), "java code fence " + (position + 1) + " of " + pagePath
                    + " differs from example " + number + " in " + SOURCE);
        }
    }

    private static List<String> readLines(final String relativePath) throws IOException {
        final String root = System.getProperty("j4work.repo.root");
        assertFalse(root == null || root.isBlank(),
                "the system property j4work.repo.root is not set; the surefire configuration of the root pom sets it");
        return Files.readAllLines(Path.of(root).resolve(relativePath));
    }

    private static List<String> linesBetweenMarkers(final List<String> source, final int number) {
        final String beginMarker = MARKER_PREFIX + number + ": begin";
        final String endMarker = MARKER_PREFIX + number + ": end";
        final int begin = indexOfTrimmedLine(source, beginMarker);
        final int end = indexOfTrimmedLine(source, endMarker);
        assertTrue(begin < end, "the marker '" + beginMarker + "' must come before the marker '" + endMarker + "'");
        return new ArrayList<>(source.subList(begin + 1, end));
    }

    private static int indexOfTrimmedLine(final List<String> lines, final String wanted) {
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).trim().equals(wanted)) {
                return index;
            }
        }
        throw new AssertionError("no line '" + wanted + "' in " + SOURCE);
    }

    private static List<List<String>> javaFences(final List<String> lines) {
        final List<List<String>> fences = new ArrayList<>();
        int opening = lines.indexOf(JAVA_FENCE_OPENING);
        while (opening >= 0) {
            final int closing = lines.subList(opening + 1, lines.size()).indexOf(FENCE);
            assertTrue(closing >= 0, "a java code fence is not closed");
            fences.add(new ArrayList<>(lines.subList(opening + 1, opening + 1 + closing)));
            final int next = lines.subList(opening + 1 + closing + 1, lines.size()).indexOf(JAVA_FENCE_OPENING);
            opening = next < 0 ? -1 : opening + 1 + closing + 1 + next;
        }
        return fences;
    }

    private static List<String> withoutCommonIndentation(final List<String> lines) {
        int smallestIndent = Integer.MAX_VALUE;
        for (final String line : lines) {
            if (!line.isBlank()) {
                smallestIndent = Math.min(smallestIndent, line.length() - line.stripLeading().length());
            }
        }
        final List<String> result = new ArrayList<>();
        for (final String line : lines) {
            result.add(line.isBlank() ? "" : line.substring(smallestIndent));
        }
        return result;
    }
}
