package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.reports.scorecard.space.ScorecardQueries;
import org.j4work.collections.reports.scorecard.space.ScorecardView;
import org.j4work.collections.reports.scorecard.space.SpaceCell;
import org.j4work.collections.reports.scorecard.space.SpaceRow;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The bytes-per-entry and the retention axes of the radar of a primitive-valued shape read the space cells of that
 * shape, not those of the object-valued shape with the same key kind: the readings are recomputed here from the cells
 * of the shape {@code int-keys-int-values} of the committed space run, and the cells of {@code int-keys} that a wrong
 * reading would use are shown to be absent for the rows with primitive values (the generic row holds the same numbers
 * in both shapes, its values being boxed either way).
 */
class RadarDataShapeTest {

    private static final String MODEL = "CURRENT";
    private static final String SHAPE_ID = TimeFixture.PRIMITIVE_SHAPE.id();
    private static final String OBJECT_VALUED_SHAPE_ID = "int-keys";
    private static final SizeClass SIZE = SizeClass.MEDIUM;
    private static final List<String> ROWS = List.of("j4work IntIntConcurrentHashMap", "JDK ConcurrentHashMap",
            "fastutil Int2IntOpenHashMap", "Eclipse IntIntHashMap");
    private static final double EXACT = 1e-12;

    private static RadarData radar;
    private static ScorecardQueries space;

    @BeforeAll
    static void readTheFixtureAndTheSpaceRun() throws IOException {
        final Object timeDocument = MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED))));
        final Object spaceDocument = MiniJson.parse(LegacyNames.read(TimeFixtureGolden.spaceFile()));
        radar = new RadarData(new TimeView(timeDocument), spaceDocument);
        space = new ScorecardQueries(new ScorecardView(spaceDocument));
    }

    private static SpaceCell cell(String rowKey, String shapeId) {
        return space.row(rowKey).cell(shapeId, SIZE.name()).orElseThrow();
    }

    private static double bytesPerEntry(String rowKey, String shapeId) {
        return (double) cell(rowKey, shapeId).size(MODEL).number(ScorecardQueries.TOTAL) / SIZE.fillLevel();
    }

    private static double retention(String rowKey, String shapeId) {
        final SpaceRow row = space.row(rowKey);
        final SpaceCell cleared = row.clearedCell(SIZE.name(), shapeId).orElseThrow();
        final SpaceCell empty = row.cell(shapeId, SizeClass.EMPTY.name()).orElseThrow();
        return (double) cleared.size(MODEL).structureBytes() / empty.size(MODEL).structureBytes();
    }

    private static double reading(RadarAxis axis, String rowKey) {
        final RowMetadata row = RowMetadataCatalog.byKey(rowKey);
        final RadarData.Reading reading = radar.reading(axis, row, TimeFixture.PRIMITIVE_SHAPE, SIZE);
        assertTrue(reading.measured(), rowKey + ": " + reading.gap());
        return reading.value();
    }

    @Test
    void theBytesPerEntryOfTheShapeAreThoseOfTheCellsOfTheShape() {
        for (final String rowKey : ROWS) {
            assertEquals(bytesPerEntry(rowKey, SHAPE_ID), reading(RadarAxis.BYTES, rowKey), EXACT, rowKey);
        }
    }

    @Test
    void theRetentionOfTheShapeIsThatOfTheCellsOfTheShape() {
        for (final String rowKey : ROWS) {
            assertEquals(retention(rowKey, SHAPE_ID), reading(RadarAxis.RETENTION, rowKey), EXACT, rowKey);
        }
    }

    @Test
    void aRowWithPrimitiveValuesHasNoCellOfTheObjectValuedShapeSoAReadingOfThatShapeWouldBeAGap() {
        for (final String rowKey : ROWS) {
            final SpaceRow row = space.row(rowKey);
            final boolean primitiveValued = RowMetadataCatalog.byKey(rowKey).primitiveKeyed();
            assertEquals(!primitiveValued, row.cell(OBJECT_VALUED_SHAPE_ID, SIZE.name()).isPresent(), rowKey);
            assertEquals(!primitiveValued, row.clearedCell(SIZE.name(), OBJECT_VALUED_SHAPE_ID).isPresent(), rowKey);
        }
    }
}
