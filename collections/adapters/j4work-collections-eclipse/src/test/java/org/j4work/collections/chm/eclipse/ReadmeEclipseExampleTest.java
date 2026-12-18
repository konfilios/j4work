package org.j4work.collections.chm.eclipse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import org.junit.jupiter.api.Test;

/**
 * Gate: the two examples of the Eclipse Collections module on the front page of the repository compile, run and do
 * what their comments say.
 *
 * <p>Each example is the text of one test method between its pair of marker comments (a map, a set). The last test
 * reads {@code README.md} under the repository root and requires the java code fences after the heading
 * {@value #HEADING}, up to the next heading of the second level, to be exactly two and to equal the two examples, in
 * order and line for line after the common indentation is removed, so that the page cannot show code that is not
 * compiled.
 */
class ReadmeEclipseExampleTest {

    private static final String README = "README.md";

    private static final String SOURCE =
            "collections/adapters/j4work-collections-eclipse/src/test/java/org/j4work/collections/chm/eclipse/"
                    + "ReadmeEclipseExampleTest.java";

    private static final String HEADING = "### With Eclipse Collections";

    private static final String SECTION_END_PREFIX = "##";

    private static final String MARKER_PREFIX = "// README example ";

    private static final int EXAMPLE_COUNT = 2;

    private static final String JAVA_FENCE_OPENING = "```java";

    private static final String FENCE = "```";

    @Test
    void theExampleOfAMapRunsAndDoesWhatItsCommentsSay() {
        // README example 1: begin
        MutableIntObjectMap<String> names = new EclipseIntObjectConcurrentHashMap<>();
        names.put(7, "seven");
        String seven = names.get(7);                            // "seven", and no Integer was allocated for the key
        String eight = names.getIfAbsentPut(8, () -> "eight");  // the function runs at most once
        // README example 1: end

        assertEquals("seven", seven);
        assertEquals("eight", eight);
        assertEquals("eight", names.get(8));
    }

    @Test
    void theExampleOfASetRunsAndDoesWhatItsCommentsSay() {
        // README example 2: begin
        MutableLongSet ids = new EclipseLongConcurrentHashSet();
        boolean added = ids.add(42L);           // true
        boolean present = ids.contains(42L);    // true
        // README example 2: end

        assertTrue(added);
        assertTrue(present);
    }

    @Test
    void theJavaFencesUnderTheEclipseHeadingOfTheReadmeAreTheTwoExamplesThatTheTestsRun() throws IOException {
        final List<String> page = readLines(README);
        final List<String> source = readLines(SOURCE);
        final List<List<String>> fences = javaFencesAfterHeading(page);

        assertEquals(EXAMPLE_COUNT, fences.size(), "found " + fences.size() + " java code fences under '" + HEADING
                + "' of " + README + ", expected " + EXAMPLE_COUNT);
        for (int number = 1; number <= EXAMPLE_COUNT; number++) {
            final List<String> example = withoutCommonIndentation(linesBetweenMarkers(source, number));
            assertNotEquals(List.of(), example, "example " + number + " between the markers of " + SOURCE
                    + " is empty");
            assertEquals(example, fences.get(number - 1), "java code fence " + number + " under '" + HEADING
                    + "' of " + README + " differs from example " + number + " in " + SOURCE);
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

    private static List<List<String>> javaFencesAfterHeading(final List<String> page) {
        final int heading = page.indexOf(HEADING);
        assertTrue(heading >= 0, README + " has no heading '" + HEADING + "'");
        final List<String> section = sectionAfter(page, heading);
        final List<List<String>> fences = new ArrayList<>();
        int opening = section.indexOf(JAVA_FENCE_OPENING);
        while (opening >= 0) {
            final int closing = section.subList(opening + 1, section.size()).indexOf(FENCE);
            assertTrue(closing >= 0, "a java code fence under '" + HEADING + "' of " + README + " is not closed");
            fences.add(new ArrayList<>(section.subList(opening + 1, opening + 1 + closing)));
            final int resume = opening + 1 + closing + 1;
            final int next = section.subList(resume, section.size()).indexOf(JAVA_FENCE_OPENING);
            opening = next < 0 ? -1 : resume + next;
        }
        return fences;
    }

    private static List<String> sectionAfter(final List<String> page, final int heading) {
        int end = page.size();
        for (int index = heading + 1; index < page.size(); index++) {
            if (page.get(index).startsWith(SECTION_END_PREFIX)) {
                end = index;
                break;
            }
        }
        return page.subList(heading + 1, end);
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
