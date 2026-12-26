package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TimeSegmentsTest {

    private static final int FORKS = 2;
    private static final int TOTAL = 8383;
    /**
     * The cells before the Viewless row and the primitive-valued rows were selected.
     */
    private static final int OLD_TOTAL = 4539;
    /**
     * The cells of the Viewless row in the map segments of the three key kinds: 91 for each key kind
     * (18 + 12 + 24 + 12 + 18 + 7).
     */
    private static final int VIEWLESS_CELLS = 273;
    /**
     * Six shapes of 504 cells each: 114 + 48 + 144 + 48 + 108 + 42 for six rows (the JDK hash map, the three libraries,
     * the skip list of j4work and the JDK skip list map).
     */
    private static final int PRIMITIVE_VALUED_CELLS = 3024;
    /**
     * The cells of the skip list rows (the ten of j4work and the JDK set) in the segments of the object-valued shapes.
     */
    private static final int SKIP_LIST_OBJECT_VALUED_CELLS = 547;
    private static final int RECORDED_INT_LOOKUP_CELLS = 222;
    private static final int VIEWLESS_LOOKUP_CELLS = 18;
    private static final int SKIP_LIST_INT_LOOKUP_CELLS = 18;

    @Test
    void noSegmentIsLongerThanOneWindowAtTwoOrThreeForks() {
        for (final int forks : new int[] {FORKS, 3}) {
            for (final boolean core : new boolean[] {true, false}) {
                for (final TimeSegment segment : TimeSegments.all(core, forks)) {
                    assertTrue(segment.estimatedSeconds(forks) <= TimeSegments.WINDOW_SECONDS,
                            segment.id() + " at " + forks + " forks takes " + segment.estimatedSeconds(forks));
                }
            }
        }
    }

    @Test
    void everyCellIsOnceInOneSegmentAndNamesARowShapeAndClassTheRowSupports() {
        final Set<String> seen = new HashSet<>();
        final Set<String> ids = new HashSet<>();
        for (final boolean core : new boolean[] {true, false}) {
            for (final TimeSegment segment : TimeSegments.all(core, FORKS)) {
                assertTrue(ids.add(segment.id()), "duplicate segment id " + segment.id());
                assertFalse(segment.cells().isEmpty(), segment.id());
                for (final TimeCell cell : segment.cells()) {
                    assertTrue(seen.add(cell.id()), "cell in two segments: " + cell.id());
                    assertEquals(cell, TimeCell.parse(cell.id()));
                    final RowMetadata row = RowMetadataCatalog.byKey(cell.row());
                    final MapShape shape = MapShape.fromToken(cell.kind());
                    assertEquals(segment.shape(), shape, cell.id());
                    assertTrue(row.kinds().contains(shape.keyKind()), cell.id());
                    assertTrue(row.family().equals("set") ? shape.valueKind() == ValueKind.OBJECT
                            : row.shapes().contains(shape), cell.id() + " is not a shape of the row");
                    assertTrue(SizeClass.valueOf(cell.sizeClass()).fillLevel() <= row.maxCount(), cell.id());
                    assertEquals(segment.threads(), cell.threads(), cell.id());
                    assertTrue(row.family().equals(segment.family()) || cell.operation().equals("chainOnly"),
                            cell.id());
                }
            }
        }
    }

    @Test
    void fourThreadCellsAreOnlyForThreadSafeRowsAndTheContendedOperations() {
        final List<String> allowed = List.of("getHit", "containsHit", "putNewChurn", "mixed90To10");
        int fourThreadCells = 0;
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            for (final TimeCell cell : segment.cells()) {
                if (cell.threads() == 4) {
                    fourThreadCells++;
                    assertTrue(RowMetadataCatalog.byKey(cell.row()).threadSafe(), cell.id());
                    assertTrue(allowed.contains(cell.operation()), cell.id());
                }
            }
        }
        assertTrue(fourThreadCells > 0);
    }

    @Test
    void theHarnessFloorIsMeasuredOncePerKindAndSizeClassAndNeverAtFourThreads() {
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            final List<TimeCell> floor = segment.cells().stream()
                    .filter(cell -> cell.operation().equals("chainOnly")).toList();
            if (segment.group() == TimedOperation.Group.LOOKUP && segment.threads() == 1) {
                assertEquals(6, floor.size(), segment.id());
            } else {
                assertTrue(floor.isEmpty(), segment.id());
            }
        }
    }

    @Test
    void theSegmentsAndTheirCellCountsArePinned() {
        final List<TimeSegment> segments = TimeSegments.all(true, FORKS);
        final StringBuilder plan = new StringBuilder();
        int total = 0;
        for (final TimeSegment segment : segments) {
            plan.append(segment.id()).append('=').append(segment.cells().size()).append('\n');
            total += segment.cells().size();
        }
        assertEquals("""
            maps-object-lookup-t1=204
            maps-object-lookup-t4=84
            maps-object-update-t1=264
            maps-object-update-t4=84
            maps-object-structure-t1=210
            maps-object-tail-t1=84
            maps-int-lookup-t1=258
            maps-int-lookup-t4=96
            maps-int-update-t1=336
            maps-int-update-t4=96
            maps-int-structure-t1=252
            maps-int-tail-t1=98
            maps-long-lookup-t1=276
            maps-long-lookup-t4=108
            maps-long-update-t1=360
            maps-long-update-t4=108
            maps-long-structure-t1=270
            maps-long-tail-t1=105
            maps-int-int-lookup-t1=114
            maps-int-int-lookup-t4=48
            maps-int-int-update-t1=144
            maps-int-int-update-t4=48
            maps-int-int-structure-t1=108
            maps-int-int-tail-t1=42
            maps-int-long-lookup-t1=114
            maps-int-long-lookup-t4=48
            maps-int-long-update-t1=144
            maps-int-long-update-t4=48
            maps-int-long-structure-t1=108
            maps-int-long-tail-t1=42
            maps-int-double-lookup-t1=114
            maps-int-double-lookup-t4=48
            maps-int-double-update-t1=144
            maps-int-double-update-t4=48
            maps-int-double-structure-t1=108
            maps-int-double-tail-t1=42
            maps-long-int-lookup-t1=114
            maps-long-int-lookup-t4=48
            maps-long-int-update-t1=144
            maps-long-int-update-t4=48
            maps-long-int-structure-t1=108
            maps-long-int-tail-t1=42
            maps-long-long-lookup-t1=114
            maps-long-long-lookup-t4=48
            maps-long-long-update-t1=144
            maps-long-long-update-t4=48
            maps-long-long-structure-t1=108
            maps-long-long-tail-t1=42
            maps-long-double-lookup-t1=114
            maps-long-double-lookup-t4=48
            maps-long-double-update-t1=144
            maps-long-double-update-t4=48
            maps-long-double-structure-t1=108
            maps-long-double-tail-t1=42
            sets-object-lookup-t1=102
            sets-object-lookup-t4=24
            sets-object-update-t1=144
            sets-object-update-t4=48
            sets-object-structure-t1=144
            sets-object-tail-t1=56
            sets-int-lookup-t1=150
            sets-int-lookup-t4=36
            sets-int-update-t1=216
            sets-int-update-t4=72
            sets-int-structure-t1=216
            sets-int-tail-t1=84
            sets-long-lookup-t1=150
            sets-long-lookup-t4=36
            sets-long-update-t1=216
            sets-long-update-t4=72
            sets-long-structure-t1=216
            sets-long-tail-t1=84
            """, plan.toString());
        assertEquals(TOTAL, total);
    }

    /**
     * The segments of the object-valued shapes before the Viewless row, the primitive-valued rows and the skip list
     * rows were selected.
     */
    private static final String BEFORE = """
            maps-object-lookup-t1=186
            maps-object-lookup-t4=72
            maps-object-update-t1=240
            maps-object-update-t4=72
            maps-object-structure-t1=192
            maps-object-tail-t1=77
            maps-int-lookup-t1=222
            maps-int-lookup-t4=72
            maps-int-update-t1=288
            maps-int-update-t4=72
            maps-int-structure-t1=216
            maps-int-tail-t1=84
            maps-long-lookup-t1=240
            maps-long-lookup-t4=84
            maps-long-update-t1=312
            maps-long-update-t4=84
            maps-long-structure-t1=234
            maps-long-tail-t1=91
            sets-object-lookup-t1=90
            sets-object-lookup-t4=18
            sets-object-update-t1=126
            sets-object-update-t4=36
            sets-object-structure-t1=126
            sets-object-tail-t1=49
            sets-int-lookup-t1=126
            sets-int-lookup-t4=24
            sets-int-update-t1=180
            sets-int-update-t4=48
            sets-int-structure-t1=180
            sets-int-tail-t1=70
            sets-long-lookup-t1=126
            sets-long-lookup-t4=24
            sets-long-update-t1=180
            sets-long-update-t4=48
            sets-long-structure-t1=180
            sets-long-tail-t1=70
            """;

    private static final String VIEWLESS = "j4work ViewlessConcurrentHashMap";

    /**
     * Whether the row is one of the skip list rows that joined the time scorecard after the segments of BEFORE were
     * planned: a primitive skip list of j4work, or the JDK skip list set (the JDK skip list map was there before).
     */
    private static boolean isLateSkipListRow(String row) {
        return row.equals("JDK ConcurrentSkipListSet")
                || row.startsWith("j4work ") && row.contains("ConcurrentSkipList");
    }

    @Test
    void withoutTheViewlessRowTheOldSegmentsAreExactlyWhatTheyWereAt4539Cells() {
        final StringBuilder plan = new StringBuilder();
        int total = 0;
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            if (segment.shape().valueKind() != ValueKind.OBJECT) {
                continue;
            }
            final long cells = segment.cells().stream()
                    .filter(cell -> !cell.row().equals(VIEWLESS) && !isLateSkipListRow(cell.row())).count();
            plan.append(segment.id()).append('=').append(cells).append('\n');
            total += (int) cells;
        }
        assertEquals(BEFORE, plan.toString());
        assertEquals(OLD_TOTAL, total);
    }

    @Test
    void theViewlessRowAddsExactlyItsOwnCellsToTheMapSegmentsOfTheThreeKeyKinds() {
        final StringBuilder table = new StringBuilder();
        int added = 0;
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            final long viewless = segment.cells().stream().filter(cell -> cell.row().equals(VIEWLESS)).count();
            if (viewless > 0) {
                final long before = segment.cells().stream().filter(cell -> !cell.row().equals(VIEWLESS)
                        && !isLateSkipListRow(cell.row())).count();
                table.append(segment.id()).append('=').append(before).append('+').append(viewless).append('=')
                        .append(before + viewless).append('\n');
                added += (int) viewless;
                assertEquals(ValueKind.OBJECT, segment.shape().valueKind(), segment.id());
                assertEquals("map", segment.family(), segment.id());
            }
        }
        assertEquals("""
            maps-object-lookup-t1=186+18=204
            maps-object-lookup-t4=72+12=84
            maps-object-update-t1=240+24=264
            maps-object-update-t4=72+12=84
            maps-object-structure-t1=192+18=210
            maps-object-tail-t1=77+7=84
            maps-int-lookup-t1=222+18=240
            maps-int-lookup-t4=72+12=84
            maps-int-update-t1=288+24=312
            maps-int-update-t4=72+12=84
            maps-int-structure-t1=216+18=234
            maps-int-tail-t1=84+7=91
            maps-long-lookup-t1=240+18=258
            maps-long-lookup-t4=84+12=96
            maps-long-update-t1=312+24=336
            maps-long-update-t4=84+12=96
            maps-long-structure-t1=234+18=252
            maps-long-tail-t1=91+7=98
            """, table.toString());
        assertEquals(VIEWLESS_CELLS, added);
        assertEquals(OLD_TOTAL + VIEWLESS_CELLS, TOTAL - PRIMITIVE_VALUED_CELLS - SKIP_LIST_OBJECT_VALUED_CELLS);
    }

    @Test
    void aPrimitiveValuedSegmentHoldsTheCellsOfTheRowsOfItsShapeOnly() {
        int primitiveValuedCells = 0;
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            if (segment.shape().valueKind() == ValueKind.OBJECT) {
                continue;
            }
            final Set<String> rows = new HashSet<>();
            for (final TimeCell cell : segment.cells()) {
                rows.add(cell.row());
                primitiveValuedCells++;
                assertEquals(segment.shape().toToken(), cell.kind(), cell.id());
            }
            assertTrue(timedRowsOf(segment.shape()).containsAll(rows), segment.id());
        }
        assertEquals(PRIMITIVE_VALUED_CELLS, primitiveValuedCells);
    }

    @Test
    void everyCellOfTheRecordedSegmentOfIntKeysIsStillPlannedAndTheViewlessAndSkipListCellsAreTheOnlyNewOnes()
            throws IOException {
        final Path recorded = RepositoryRoot.path().resolve("data/scorecard/time-raw/maps-int-lookup-t1.jsonl");
        final List<TimeCellResult> results = TimeRawFile.read(recorded).cells();
        final TimeSegment planned = TimeSegments.byId("maps-int-lookup-t1", true, FORKS);
        final Set<String> plannedIds = new HashSet<>();
        planned.cells().forEach(cell -> plannedIds.add(cell.id()));
        assertEquals(RECORDED_INT_LOOKUP_CELLS, results.size());
        for (final TimeCellResult result : results) {
            assertTrue(plannedIds.contains(result.cell()), result.cell() + " is recorded and no longer planned");
        }
        final Set<String> recordedIds = new HashSet<>();
        results.forEach(result -> recordedIds.add(result.cell()));
        final List<String> newIds = plannedIds.stream().filter(id -> !recordedIds.contains(id)).toList();
        assertEquals(VIEWLESS_LOOKUP_CELLS + SKIP_LIST_INT_LOOKUP_CELLS, newIds.size());
        for (final String id : newIds) {
            final String row = TimeCell.parse(id).row();
            assertTrue(row.equals(VIEWLESS) || isLateSkipListRow(row), id);
        }
    }

    private static List<String> timedRowsOf(MapShape shape) {
        return RowMetadataCatalog.builtIns().stream()
                .filter(row -> row.selections().timeScorecard() && row.shapes().contains(shape))
                .map(RowMetadata::key).toList();
    }

    /**
     * The tokens of the shapes a row is planned in: the key kinds of a set, the shapes of a map.
     */
    private static List<String> tokensOf(RowMetadata row) {
        if (row.family().equals("set")) {
            return row.kinds().stream().map(KeyKind::name).toList();
        }
        return row.shapes().stream().map(MapShape::toToken).toList();
    }

    private static List<TimeCell> tailCells(boolean snapshotScenarios) {
        return TimeSegments.all(true, FORKS).stream().filter(segment -> segment.group() == TimedOperation.Group.TAIL)
                .flatMap(segment -> segment.cells().stream())
                .filter(cell -> TailScenario.ofId(cell.operation()).requiresSnapshot() == snapshotScenarios)
                .toList();
    }

    @Test
    void theScenariosUnderSnapshotsAreCellsOfTheRowsThatTakeASnapshotOnlyAndOfTheirTailSegment() {
        final List<TimeCell> cells = tailCells(true);

        assertEquals(7, cells.size());
        for (final TimeCell cell : cells) {
            assertTrue(RowMetadataCatalog.byKey(cell.row()).snapshotCapable(), cell.id());
            assertEquals("OBJECT", cell.kind(), cell.id());
            assertEquals(1, cell.threads(), cell.id());
            assertTrue(TailScenario.ofId(cell.operation()).sizeClasses().contains(SizeClass.valueOf(cell.sizeClass())),
                    cell.id());
        }
        assertEquals(Set.of("Scala TrieMap"),
                cells.stream().map(TimeCell::row).collect(java.util.stream.Collectors.toSet()));
        for (final TimeSegment segment : TimeSegments.all(true, FORKS)) {
            final boolean has = segment.cells().stream()
                    .anyMatch(cell -> cell.operation().contains("UnderSnapshots"));
            assertEquals(segment.id().equals("maps-object-tail-t1"), has, segment.id());
        }
        assertEquals(List.of("tailGrowthUnderSnapshots|MEDIUM", "tailGrowthUnderSnapshots|LARGE",
                "tailGrowthUnderSnapshots|HUGE", "tailChurnUnderSnapshots|LARGE", "tailChurnUnderSnapshots|HUGE",
                "tailChurnUnderSnapshots4W|LARGE", "tailChurnUnderSnapshots4W|HUGE"),
                cells.stream().filter(cell -> cell.row().equals("Scala TrieMap"))
                        .map(cell -> cell.operation() + "|" + cell.sizeClass()).toList());
    }

    @Test
    void theCellsOfTheThreeOlderTailScenariosAreExactlyWhatTheyWereBeforeTheNewOnesJoined() {
        final List<String> expected = new ArrayList<>();
        for (final String family : List.of("map", "set")) {
            for (final RowMetadata row : TimeRowSet.rows()) {
                if (!row.family().equals(family)) {
                    continue;
                }
                for (final String token : tokensOf(row)) {
                    for (final TailScenario scenario : List.of(TailScenario.GROWTH, TailScenario.STEADY_LOOKUP,
                            TailScenario.STEADY_CHURN)) {
                        for (final SizeClass size : scenario.sizeClasses()) {
                            expected.add(new TimeCell(row.key(), token, size.name(), scenario.id(), 1).id());
                        }
                    }
                }
            }
        }

        final List<String> planned = tailCells(false).stream().map(TimeCell::id).toList();

        assertEquals(expected.stream().sorted().toList(), planned.stream().sorted().toList());
        final List<String> trieOperations = TimeSegments.byId("maps-object-tail-t1", true, FORKS).cells().stream()
                .filter(cell -> cell.row().equals("Scala TrieMap")).map(TimeCell::operation).toList();
        assertEquals(List.of("tailGrowth", "tailGrowth", "tailGrowth", "tailSteadyLookup", "tailSteadyLookup",
                "tailSteadyChurn", "tailSteadyChurn", "tailGrowthUnderSnapshots", "tailGrowthUnderSnapshots",
                "tailGrowthUnderSnapshots", "tailChurnUnderSnapshots", "tailChurnUnderSnapshots",
                "tailChurnUnderSnapshots4W", "tailChurnUnderSnapshots4W"), trieOperations,
                "within a row the older scenarios keep their place and the new cells follow them");
    }

    @Test
    void aTailCellCostsOneChildJvmWhateverTheForksAndTheNewCellsAddTheirShareToTheTailSegment() {
        final TimeSegment tail = TimeSegments.byId("maps-object-tail-t1", true, FORKS);
        double newCells = 0;
        for (final TimeCell cell : tail.cells()) {
            if (cell.operation().contains("UnderSnapshots")) {
                newCells += TimeSegment.cellCost(cell, FORKS);
                assertEquals(TimeSegment.cellCost(cell, FORKS), TimeSegment.cellCost(cell, 3), cell.id());
            }
        }

        // one row: growth at three classes, churn and four-thread churn at the large and huge class
        final double perRow = 7 * TimeSegment.FORK_SECONDS + 3 * TimeSegment.HUGE_SETUP_SECONDS;
        assertEquals(perRow, newCells);
        assertEquals(78.0, newCells, "7 cells: 7 child JVMs of 9 seconds, 3 of them 5 seconds more");
        assertEquals(tail.estimatedSeconds(FORKS), tail.cells().stream()
                .mapToDouble(cell -> TimeSegment.cellCost(cell, FORKS)).sum());
    }

    @Test
    void anUnknownSegmentNamesTheWayToTheList() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> TimeSegments.byId("nonsense", true, FORKS));

        assertTrue(refused.getMessage().contains("--list"));
        assertEquals("maps-object-lookup-t1", TimeSegments.byId("maps-object-lookup-t1", true, FORKS).id());
    }
}
