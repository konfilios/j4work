package org.j4work.collections.reports.readme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * The figures of the README against the numbers of the committed data files, and the flag of a time cell whose
 * segment is not assessed under the load rule.
 */
class ReadmeFiguresTest {

    private static final long MILLION = 1_048_576L;

    private static ReadmeData data() throws IOException {
        return new ReadmeData(RepositoryRoot.resolve("data"));
    }

    private static ReadmeFigures figures() throws IOException {
        return new ReadmeFigures(data());
    }

    @Test
    void theMemoryFiguresAreTheNumbersOfTheRecordedRuns() throws IOException {
        final ReadmeFigures figures = figures();

        assertEquals("48 B", figures.get("long-long-per-entry").text());
        assertEquals("88 B", figures.get("jdk-long-long-per-entry").text());
        assertEquals("0.55×", figures.get("long-long-ratio").text());
        assertEquals("48 B", figures.get("set-empty").text());
        assertEquals("104 B", figures.get("jdk-set-empty").text());
        assertEquals("48 B", figures.get("set-per-element").text());
        assertEquals("56 B", figures.get("jdk-set-per-element").text());
        assertEquals("40 B", figures.get("jctools-set-per-element").text());
        assertEquals("48 B", figures.get("viewless-empty").text());
        assertEquals("64 B", figures.get("jdk-map-empty").text());
        assertEquals("200 B", figures.get("small-map-one").text());
        assertEquals("216 B", figures.get("jdk-sized-map-one").text());
        assertEquals("40 B", figures.get("int-int-per-entry").text());
        assertEquals("72 B", figures.get("jdk-int-int-per-entry").text());
        assertEquals("0.56×", figures.get("int-int-ratio").text());
        assertEquals("272 B", figures.get("jdk-map-one").text());
        assertEquals("1.11 KB", figures.get("jctools-map-empty").text());
        assertEquals("56 B", figures.get("long-object-per-entry").text());
        assertEquals("80 B", figures.get("jdk-long-object-per-entry").text());
        assertEquals("0.70×", figures.get("long-object-ratio").text());
        assertEquals("40 B", figures.get("jctools-long-object-per-entry").text());
        assertEquals("0.50×", figures.get("jctools-long-object-ratio").text());
    }

    @Test
    void theGenericMapHasTheMemoryOfTheJdkMapAtEverySizeClass() throws IOException {
        final ReadmeData data = data();

        for (final SizeClass sizeClass : SizeClass.values()) {
            assertEquals(data.spaceBytes("JDK ConcurrentHashMap", KeyKind.OBJECT, sizeClass),
                    data.spaceBytes("j4work ObjectObjectConcurrentHashMap", KeyKind.OBJECT, sizeClass),
                    sizeClass.name());
        }
    }

    @Test
    void anObjectValuedPrimitiveMapSavesTheKeyBoxOnly() throws IOException {
        final ReadmeData data = data();
        final long generic = data.spaceBytes("j4work ObjectObjectConcurrentHashMap", KeyKind.INT, SizeClass.HUGE);
        final long primitive = data.spaceBytes("j4work IntObjectConcurrentHashMap", KeyKind.INT, SizeClass.HUGE);
        final long integerBox = 16;

        assertEquals(integerBox, (generic - primitive) / MILLION, "the difference per entry is one Integer box");
    }

    @Test
    void aFigureNamesItsSourceCell() throws IOException {
        final String source = figures().get("jctools-set-per-element").source();

        assertTrue(source.contains("space-c9db66c731cd") && source.contains("JCTools NonBlockingHashSet")
                && source.contains("int-keys HUGE"), source);
    }

    @Test
    void theTimeFiguresAreRatiosAgainstTheJdkInAssessedSegments() throws IOException {
        final ReadmeFigures figures = figures();

        assertEquals("0.74×", figures.get("jctools-get-hit-huge-ratio").text());
        assertEquals("1.47×", figures.get("jctools-get-miss-huge-ratio").text());
        assertEquals("1.00×", figures.get("ours-get-hit-huge-ratio").text());
    }

    @Test
    void theLongObjectLookupFiguresAreRatiosAgainstTheJdkMapWithBoxedKeys() throws IOException {
        final ReadmeFigures figures = figures();

        assertEquals("0.81×", figures.get("long-get-hit-large-ours-ratio").text());
        assertEquals("0.89×", figures.get("long-get-hit-huge-ours-ratio").text());
        assertEquals("0.69×", figures.get("long-get-hit-large-jctools-ratio").text());
        assertEquals("0.63×", figures.get("long-get-hit-huge-jctools-ratio").text());
        assertEquals("0.36×", figures.get("long-get-miss-large-ours-ratio").text());
        assertEquals("0.46×", figures.get("long-get-miss-huge-ours-ratio").text());
        assertEquals("1.77×", figures.get("long-get-miss-large-jctools-ratio").text());
        assertEquals("0.70×", figures.get("long-get-miss-huge-jctools-ratio").text());
    }

    @Test
    void theMemoryRatiosAreOursOverTheJdks() throws IOException {
        final ReadmeFigures figures = figures();

        assertEquals("0.46×", figures.get("set-empty-ratio").text());
        assertEquals("0.86×", figures.get("set-per-element-ratio").text());
        assertEquals("0.75×", figures.get("map-empty-ratio").text());
        assertEquals("0.74×", figures.get("small-map-one-ratio").text());
    }

    @Test
    void aTimeFromASegmentThatIsNotAssessedIsRefusedAndTheSegmentIsNamed() throws IOException {
        final ReadmeFigures figures = figures();

        final IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> figures.timeRatio("x", "j4work IntObjectConcurrentHashMap", "JDK ConcurrentHashMap",
                        KeyKind.INT, SizeClass.HUGE, "getHit"));
        assertTrue(failure.getMessage().contains("maps-int-lookup-t1"), failure.getMessage());
        assertTrue(failure.getMessage().contains("not assessed"), failure.getMessage());
    }

    @Test
    void aMissingCellFailsAndNamesTheRow() throws IOException {
        final ReadmeFigures figures = figures();

        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> figures.timeRatio("x", "JDK ConcurrentHashMap", "JDK ConcurrentHashMap", KeyKind.ENUM,
                        SizeClass.HUGE, "getHit"));
        assertTrue(failure.getMessage().contains("JDK ConcurrentHashMap"), failure.getMessage());
    }

    @Test
    void aFigureNameCannotBeDefinedTwice() throws IOException {
        final ReadmeFigures figures = figures();

        assertThrows(IllegalArgumentException.class, () -> figures.timeRatio("long-long-per-entry",
                "JDK ConcurrentHashMap.newKeySet()", "JDK ConcurrentHashMap.newKeySet()", KeyKind.INT,
                SizeClass.HUGE, "containsHit"));
    }
}
