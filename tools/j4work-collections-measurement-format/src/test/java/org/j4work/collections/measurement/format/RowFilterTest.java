package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * {@code --rows}: the plan of a filter, its refusals and the name of the raw file of a filtered run.
 */
class RowFilterTest {

    private static final String TRIE = "Scala TrieMap";
    private static final String SCALA = "JDK TreeMap";
    private static final int FORKS = 2;

    private static Set<String> operationsOf(List<TimeSegment> segments, String row, String segmentId) {
        return segments.stream().filter(segment -> segment.id().equals(segmentId))
                .flatMap(segment -> segment.cells().stream()).filter(cell -> cell.row().equals(row))
                .map(TimeCell::operation).collect(Collectors.toCollection(TreeSet::new));
    }

    @Test
    void thePlanOfOneRowHoldsExactlyThatRowsCellsIncludingTheSnapshotCellsOfTheStructureSegment() {
        final RowFilter filter = RowFilter.parse(TRIE);
        final List<TimeSegment> filtered = TimeSegments.all(true, FORKS, filter);
        final List<TimeSegment> whole = TimeSegments.all(true, FORKS);

        assertFalse(filtered.isEmpty());
        for (final TimeSegment segment : filtered) {
            assertTrue(segment.cells().stream().allMatch(cell -> cell.row().equals(TRIE)), segment.id());
        }
        final Set<String> expected = whole.stream().flatMap(segment -> segment.cells().stream())
                .filter(cell -> cell.row().equals(TRIE)).map(TimeCell::id).collect(Collectors.toSet());
        assertEquals(expected, filtered.stream().flatMap(segment -> segment.cells().stream()).map(TimeCell::id)
                .collect(Collectors.toSet()), "no cell of the row is lost and no other is added");
        assertEquals(Set.of("size", "isEmpty", "iterateKeys", "snapshot", "snapshotIterate"),
                operationsOf(filtered, TRIE, "maps-object-structure-t1"));
        assertEquals(operationsOf(whole, TRIE, "maps-object-structure-t1"),
                operationsOf(filtered, TRIE, "maps-object-structure-t1"), "the structure cells of the whole plan");
    }

    @Test
    void theSegmentsKeepTheirIdsAndOnlySegmentsWithACellOfTheRowRemain() {
        final Set<String> wholeIds = TimeSegments.all(true, FORKS).stream().map(TimeSegment::id)
                .collect(Collectors.toSet());
        final List<String> ids = TimeSegments.all(true, FORKS, RowFilter.parse(TRIE)).stream().map(TimeSegment::id)
                .toList();

        assertTrue(wholeIds.containsAll(ids));
        assertEquals(List.of("maps-object-lookup-t1", "maps-object-lookup-t4", "maps-object-update-t1",
                "maps-object-update-t4", "maps-object-structure-t1", "maps-object-tail-t1"), ids);
    }

    @Test
    void theFloorCellOfTheHarnessStaysWithItsOwnRowAndIsNotRepeatedByAFilter() {
        final List<TimeSegment> filtered = TimeSegments.all(true, FORKS, RowFilter.parse(TRIE));

        assertTrue(filtered.stream().flatMap(segment -> segment.cells().stream())
                .noneMatch(cell -> cell.operation().equals("chainOnly")));
        assertEquals(6, TimeSegments.all(true, FORKS, RowFilter.parse("JDK HashMap")).get(0).cells().stream()
                .filter(cell -> cell.operation().equals("chainOnly")).count(), "the row that holds the floor has it");
    }

    @Test
    void severalRowsGiveTheUnionOfTheirCellsInSegmentOrder() {
        final RowFilter both = RowFilter.parse(TRIE + ", " + SCALA);

        assertEquals(List.of(TRIE, SCALA), both.rows());
        final TimeSegment structure = TimeSegments.byId("maps-object-structure-t1", true, FORKS, both);
        assertEquals(Set.of(TRIE, SCALA), structure.cells().stream().map(TimeCell::row).collect(Collectors.toSet()));
        assertEquals(TimeSegments.byId("maps-object-structure-t1", true, FORKS).cells().stream()
                .filter(cell -> cell.row().equals(TRIE) || cell.row().equals(SCALA)).toList(), structure.cells());
    }

    @Test
    void anUnknownRowIsAnErrorThatNamesItAndListsTheValidOnes() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> RowFilter.parse(TRIE + ",j4work NoSuchMap"));

        assertTrue(refused.getMessage().contains("j4work NoSuchMap"), refused.getMessage());
        for (final RowMetadata row : TimeRowSet.rows()) {
            assertTrue(refused.getMessage().contains(row.key()), "lists " + row.key());
        }
        assertThrows(IllegalArgumentException.class, () -> RowFilter.parse(""));
        assertThrows(IllegalArgumentException.class, () -> RowFilter.parse("TrieMap"), "names are exact, not partial");
    }

    @Test
    void aRowThatIsInNoCellOfTheSegmentIsAnErrorWhereTheWholeRunHasNoFilter() {
        final RowFilter setsOnly = RowFilter.parse("JDK HashSet");

        assertThrows(IllegalArgumentException.class, () -> TimeSegments.byId("maps-object-lookup-t1", true, FORKS,
                setsOnly));
        assertEquals(TimeSegments.byId("maps-object-lookup-t1", true, FORKS),
                TimeSegments.byId("maps-object-lookup-t1", true, FORKS, RowFilter.NONE));
    }

    @Test
    void theStemOfAFilteredRunIsTheSegmentIdAndTheDigestOfItsRowsAndTheWholeRunKeepsItsOwn() {
        final RowFilter filter = RowFilter.parse(TRIE);

        assertEquals("maps-object-structure-t1", RowFilter.NONE.stem("maps-object-structure-t1"));
        assertEquals("maps-object-structure-t1--rows-435e90e828cd", filter.stem("maps-object-structure-t1"),
                "the first 12 hex digits of: printf %s 'Scala TrieMap' | sha256sum");
        assertNotEquals(filter.stem("a"), RowFilter.parse(TRIE + "," + SCALA).stem("a"));
    }

    private static String shell(String... command) throws IOException, InterruptedException {
        final Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        final String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, process.waitFor(), output);
        return output;
    }

    @Test
    void aFilteredRunNamesItsFilesByTheDigestOfTheRowsText() throws IOException, InterruptedException {
        for (final String rows : List.of(TRIE, TRIE + "," + SCALA)) {
            final String digest = shell("bash", "-c", "printf %s \"$1\" | sha256sum | cut -c1-12", "bash", rows)
                    .strip();
            assertEquals("seg--rows-" + digest, RowFilter.parse(rows).stem("seg"), rows);
        }
    }
}
