package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimeSegments;
import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.scorecard.space.ShapeSentences;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The pages of a map with primitive values: none from the recorded data, which holds object-valued cells only, and from
 * the invented fixture the six pages of int keys with int values, listing the rows that have cells of that shape and
 * saying in generated sentences what the shape needs said.
 */
class TimePrimitiveValuedPagesTest {

    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");
    private static final MapShape SHAPE = TimeFixture.PRIMITIVE_SHAPE;
    private static final String SHAPE_ID = "int-keys-int-values";
    private static final String ECLIPSE_PUT = "The put of an Eclipse Collections map with primitive values returns no "
            + "previous value, so its overwrite is timed without one.";
    private static final List<String> STEMS = List.of("lookup", "update", "structure", "threads", "tail", "radar");
    private static final Pattern PRIMITIVE_VALUED_NAME = Pattern.compile("-(int|long)-keys-(int|long|double)-values");

    private static String flat(String page) {
        return page.replace("\n", " ");
    }

    private static Path recordedMerge() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            return files.filter(path -> path.getFileName().toString().matches("time-[0-9a-f]{12}\\.json"))
                    .findFirst().orElseThrow();
        }
    }

    private static Path spaceFile() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            return files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow();
        }
    }

    private static Set<String> rowKeysOfShape() {
        final Set<String> keys = new LinkedHashSet<>();
        for (final TimeCell cell : TimeSegments.byId("maps-int-int-lookup-t1", true, 2).cells()) {
            keys.add(cell.row());
        }
        return keys;
    }

    @Test
    void theRecordedDataHasTheSixPagesOfEachOfTheSixPrimitiveValuedShapes() throws IOException {
        final TimeScorecardMarkdown.Site site = TimeScorecardMarkdown.render(
                MiniJson.parse(LegacyNames.read(recordedMerge())), MiniJson.parse(LegacyNames.read(spaceFile())),
                recordedMerge().getFileName().toString(), spaceFile().getFileName().toString());

        for (final String keys : List.of("int", "long")) {
            for (final String values : List.of("int", "long", "double")) {
                for (final String stem : STEMS) {
                    final String name = "maps/" + stem + "-" + keys + "-keys-" + values + "-values.md";
                    assertTrue(site.pages().containsKey(name), name);
                }
            }
        }
        final long primitiveValuedPages = site.pages().keySet().stream()
                .filter(name -> PRIMITIVE_VALUED_NAME.matcher(name).find()).count();
        assertEquals(36, primitiveValuedPages, "six pages for each of the six shapes and no other");
        assertTrue(site.pages().get("maps/README.md").contains("| keys |"), "the index has the table of shapes");
        for (final String name : site.pages().keySet()) {
            assertFalse(name.startsWith("sets/") && PRIMITIVE_VALUED_NAME.matcher(name).find(), name);
        }
    }

    @Test
    void theFixtureHasTheSixPagesAndTheirChartsOfTheShape() throws IOException {
        final TimeScorecardMarkdown.Site site = TimeFixtureGolden.site();

        for (final String stem : STEMS) {
            assertTrue(site.pages().containsKey("maps/" + stem + "-" + SHAPE_ID + ".md"), stem);
        }
        assertTrue(site.charts().containsKey("maps/figures/lookup-" + SHAPE_ID + "-get-hit.svg"));
        assertTrue(site.charts().containsKey("maps/figures/radar-" + SHAPE_ID + "-medium.svg"));
        assertFalse(site.pages().containsKey("maps/lookup-int-keys-long-values.md"),
                "a shape without cells has no page");
        assertFalse(site.pages().containsKey("sets/lookup-" + SHAPE_ID + ".md"), "sets have no primitive values");
    }

    @Test
    void aPageListsExactlyTheRowsThatHaveCellsOfItsShape() throws IOException {
        final Map<String, String> pages = TimeFixtureGolden.site().pages();
        final Set<String> expected = rowKeysOfShape();
        assertFalse(expected.isEmpty());

        for (final String stem : List.of("lookup", "update", "structure")) {
            final String page = pages.get("maps/" + stem + "-" + SHAPE_ID + ".md");
            for (final RowMetadata row : TimeRowSet.rows()) {
                if (!"map".equals(row.family())) {
                    continue;
                }
                final String tableRow = "| " + row.implementation().label() + " | `" + row.name() + "` |";
                assertEquals(expected.contains(row.key()), page.contains(tableRow), stem + ": " + row.key());
            }
        }
    }

    @Test
    void aPageNamesTheGenericAlternativeInTheWordsOfTheSpacePages() throws IOException {
        final List<String> genericKeys = new ArrayList<>();
        for (final String key : rowKeysOfShape()) {
            if (!RowMetadataCatalog.byKey(key).primitiveKeyed()) {
                genericKeys.add(key);
            }
        }
        assertFalse(genericKeys.isEmpty(), "the fixture has the generic row");
        final String sentence = ShapeSentences.genericAlternative(SHAPE, genericKeys);
        assertTrue(sentence.contains("`JDK ConcurrentHashMap` over boxed keys and values"), sentence);

        for (final String stem : STEMS) {
            assertTrue(flat(TimeFixtureGolden.site().pages().get("maps/" + stem + "-" + SHAPE_ID + ".md"))
                    .contains(sentence), stem);
        }
    }

    @Test
    void theEclipsePutSentenceIsOnTheUpdatePageOnlyAndOnlyWithAnEclipseRow() throws IOException {
        final Map<String, String> pages = TimeFixtureGolden.site().pages();
        final boolean eclipse = rowKeysOfShape().stream().map(RowMetadataCatalog::byKey)
                .anyMatch(row -> row.implementation() == Implementation.ECLIPSE && row.primitiveKeyed());
        assertTrue(eclipse, "the fixture has an Eclipse row of the shape");

        for (final String stem : STEMS) {
            assertEquals("update".equals(stem), flat(pages.get("maps/" + stem + "-" + SHAPE_ID + ".md"))
                    .contains(ECLIPSE_PUT), stem);
        }
        for (final String name : pages.keySet()) {
            if (!name.contains(SHAPE_ID)) {
                assertFalse(flat(pages.get(name)).contains(ECLIPSE_PUT), name);
            }
        }
    }

    @Test
    void aPageStatesTheAbsencesOfTheCatalogueForItsKeyKind() throws IOException {
        final List<String> expected = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.all()) {
            if ("map".equals(row.family())) {
                ShapeSentences.absence(row.key(), row.noCounterpart(), KeyKind.INT).ifPresent(expected::add);
            }
        }
        final Map<String, String> pages = TimeFixtureGolden.site().pages();

        for (final String stem : STEMS) {
            final String page = flat(pages.get("maps/" + stem + "-" + SHAPE_ID + ".md"));
            assertEquals(!expected.isEmpty(), page.contains("## Rows that are absent"), stem);
            for (final String sentence : expected) {
                assertTrue(page.contains(sentence), stem + ": " + sentence);
            }
        }
        assertFalse(pages.get("maps/lookup-object-keys.md").contains("Rows that are absent"));
    }

    @Test
    void theFamilyIndexHasTheTableOfKeyKindByValueKindAndLinksTheShapesThatHavePages() throws IOException {
        final Map<String, String> pages = TimeFixtureGolden.site().pages();
        final String index = pages.get("maps/README.md");

        assertTrue(index.contains("| keys | object values | int values | long values | double values |"), index);
        final String intRow = index.lines().filter(line -> line.startsWith("| int keys |")).findFirst().orElseThrow();
        assertTrue(intRow.contains("[lookups](lookup-int-keys-int-values.md)"), intRow);
        assertTrue(intRow.contains("[radar](radar-int-keys-int-values.md)"), intRow);
        assertTrue(intRow.contains("[lookups](lookup-int-keys.md)") == pages.containsKey("maps/lookup-int-keys.md"));
        assertFalse(intRow.contains("long-values.md"), "a shape without pages is not linked");
        assertFalse(pages.get("sets/README.md").contains("| keys |"));
    }

    @Test
    void noPageShowsAShapeTokenAsRawText() throws IOException {
        for (final Map.Entry<String, String> page : TimeFixtureGolden.site().pages().entrySet()) {
            assertFalse(page.getValue().contains("INT-INT"), page.getKey());
        }
    }

    @Test
    void aReMergeOfTheRecordedRawFilesDiffersFromTheRecordedMergeOnlyByTheViewlessAndSkipListCellsThatNoFileAnswers()
            throws IOException {
        final Map<String, Object> remerged = TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(DATA.resolve(
                "time-raw")));
        final Map<String, Map<?, ?>> before = leaves(MiniJson.parse(LegacyNames.read(recordedMerge())));
        final Map<String, Map<?, ?>> after = leaves(MiniJson.parse(MiniJson.write(remerged)));

        for (final Map.Entry<String, Map<?, ?>> cell : before.entrySet()) {
            final Map<?, ?> again = after.get(cell.getKey());
            assertEquals(cell.getValue().get("status"), again == null ? null : again.get("status"), cell.getKey());
            assertEquals(cell.getValue().get("score"), again == null ? null : again.get("score"), cell.getKey());
        }
        for (final Map.Entry<String, Map<?, ?>> cell : after.entrySet()) {
            if (!before.containsKey(cell.getKey())) {
                assertTrue(cell.getKey().startsWith("j4work ViewlessConcurrentHashMap|")
                        || isSkipListCell(cell.getKey()), cell.getKey());
                assertEquals("not-run", cell.getValue().get("status"), cell.getKey());
            }
        }
    }

    /**
     * Whether the id of a cell is one of a skip list row that joined the time scorecard after the recorded run: a
     * primitive skip list of j4work, the JDK skip list set, or the JDK skip list map in a primitive-valued shape (its
     * cells of the object-valued shapes are recorded).
     */
    private static boolean isSkipListCell(String cellId) {
        return cellId.startsWith("JDK ConcurrentSkipListSet|")
                || cellId.startsWith("JDK ConcurrentSkipListMap|") && isPrimitiveValuedToken(cellId)
                || cellId.startsWith("j4work ") && cellId.contains("ConcurrentSkipList");
    }

    /**
     * Whether the shape token of a cell id ({@code row|token|size|operation|threads}) names a primitive-valued shape
     * such as {@code INT-LONG}.
     */
    private static boolean isPrimitiveValuedToken(String cellId) {
        return cellId.split("\\|")[1].contains("-");
    }

    /**
     * The cells of a merged document by their id, {@code row|token|size|operation|threads}.
     */
    private static Map<String, Map<?, ?>> leaves(Object document) {
        final Map<String, Map<?, ?>> cells = new LinkedHashMap<>();
        collect(((Map<?, ?>) document).get("cells"), "", cells);
        return cells;
    }

    private static void collect(Object node, String path, Map<String, Map<?, ?>> cells) {
        final Map<?, ?> map = (Map<?, ?>) node;
        if (map.containsKey("status")) {
            cells.put(path, map);
            return;
        }
        for (final Map.Entry<?, ?> entry : map.entrySet()) {
            collect(entry.getValue(), path.isEmpty() ? (String) entry.getKey() : path + "|" + entry.getKey(), cells);
        }
    }
}
