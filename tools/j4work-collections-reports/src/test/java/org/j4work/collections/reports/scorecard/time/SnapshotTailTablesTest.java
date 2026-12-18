package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.ValueKind;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The section "Writes while snapshots are taken" of the tail page, from the invented fixture.
 */
class SnapshotTailTablesTest {

    private static final MapShape OBJECT_SHAPE = new MapShape(KeyKind.OBJECT, ValueKind.OBJECT);
    private static final String HEADING = "### Writes while snapshots are taken";

    private static TimeView view;

    private static List<RowMetadata> mapRows() {
        return TimeRowSet.rows().stream()
                .filter(row -> row.family().equals("map") && row.kinds().contains(KeyKind.OBJECT)).toList();
    }

    private static TimeView fixture() throws IOException {
        if (view == null) {
            view = new TimeView(MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                    TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED)))));
        }
        return view;
    }

    @Test
    void theSectionHasOneTableForEachScenarioWithTheRowsThatTakeSnapshotsOnly() throws IOException {
        final List<String> lines = new SnapshotTailTables(fixture()).section(mapRows(), OBJECT_SHAPE);
        final String text = String.join("\n", lines);

        assertEquals(HEADING, lines.get(0));
        assertEquals(List.of("#### Growing while snapshots are taken",
                "#### An insert and remove pair while snapshots are taken", "#### The same with 3 more writers"),
                lines.stream().filter(line -> line.startsWith("#### ")).toList());
        assertTrue(text.contains("parks for 1.0 ms"), text);
        assertTrue(text.contains("processor only when the host has fewer free cores than threads"), text);
        final List<String> rowLines = lines.stream().filter(line -> line.startsWith("| ") && line.contains("`"))
                .toList();
        assertEquals(7, rowLines.size());
        assertTrue(rowLines.stream().allMatch(line -> line.contains("`TrieMap`")),
                "only the rows with a snapshot have these cells");
    }

    @Test
    void theSnapshotCountAndTheSnapshotterLatencyAreShownAndTheWriterOperationsOfTheFourWriterTableOnly()
            throws IOException {
        final List<String> lines = new SnapshotTailTables(fixture()).section(mapRows(), OBJECT_SHAPE);

        final List<String> headers = lines.stream().filter(line -> line.startsWith("| implementation")).toList();
        assertEquals(3, headers.size());
        for (final String header : headers) {
            assertTrue(header.contains("| snapshots | snapshot p50 | snapshot p99 | snapshot p99.9 | "
                    + "slowest snapshot |"), header);
        }
        assertFalse(headers.get(0).contains("writer operations"));
        assertFalse(headers.get(1).contains("writer operations"));
        assertTrue(headers.get(2).endsWith("| writer operations |"), headers.get(2));
        final String scalaGrowthLarge = lines.stream().filter(line -> line.contains("`TrieMap`")
                && line.contains("| LARGE |")).findFirst().orElseThrow();
        assertTrue(scalaGrowthLarge.contains("| 216 |"), "the invented count of the middle run: " + scalaGrowthLarge);
    }

    @Test
    void aPageWithoutCellsOfTheScenariosHasNoSection() throws IOException {
        final List<RowMetadata> setRows = TimeRowSet.rows().stream().filter(row -> row.family().equals("map")
                && !row.snapshotCapable()).toList();

        assertEquals(List.of(), new SnapshotTailTables(fixture()).section(setRows, OBJECT_SHAPE));
    }

    @Test
    void theTailPageOfObjectKeyMapsCarriesTheSectionAndThePagesOfSetsDoNot() throws IOException {
        final var site = TimeFixtureGolden.site();

        final String maps = site.pages().get("maps/tail-object-keys.md");
        assertTrue(maps.contains(HEADING), "the maps' tail page has the section");
        assertTrue(maps.indexOf(HEADING) > maps.indexOf("An insert and remove pair on a full container"),
                "after the tables of the older scenarios");
        assertTrue(site.pages().get("sets/tail-object-keys.md") != null
                && !site.pages().get("sets/tail-object-keys.md").contains("snapshots are taken"));
    }
}
