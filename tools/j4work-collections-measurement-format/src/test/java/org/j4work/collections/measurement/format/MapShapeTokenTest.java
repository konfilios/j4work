package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The token of a map shape in the second part of a time cell: the object-valued shapes keep the tokens the recorded
 * cells carry, the primitive-valued shapes name both kinds, and every token parses back to its shape.
 */
class MapShapeTokenTest {

    private static final String RECORDED_SEGMENT = "data/scorecard/time-raw/maps-int-lookup-t1.jsonl";
    private static final String CELL_FIELD = "\"cell\":\"";
    private static final int RECORDED_IDS_TO_CHECK = 3;

    @Test
    void theObjectValuedShapesKeepTheTokensOfTheRecordedCells() {
        assertEquals("OBJECT", new MapShape(KeyKind.OBJECT, ValueKind.OBJECT).toToken());
        assertEquals("INT", new MapShape(KeyKind.INT, ValueKind.OBJECT).toToken());
        assertEquals("LONG", new MapShape(KeyKind.LONG, ValueKind.OBJECT).toToken());
    }

    @Test
    void thePrimitiveValuedShapesNameBothKinds() {
        final List<String> tokens = new ArrayList<>();
        for (final KeyKind keyKind : new KeyKind[] {KeyKind.INT, KeyKind.LONG}) {
            for (final ValueKind valueKind : new ValueKind[] {ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE}) {
                tokens.add(new MapShape(keyKind, valueKind).toToken());
            }
        }
        assertEquals(List.of("INT-INT", "INT-LONG", "INT-DOUBLE", "LONG-INT", "LONG-LONG", "LONG-DOUBLE"), tokens);
    }

    @Test
    void everyShapeParsesBackFromItsToken() {
        for (final KeyKind keyKind : KeyKind.values()) {
            for (final ValueKind valueKind : ValueKind.values()) {
                if (MapShape.isAllowed(keyKind, valueKind)) {
                    final MapShape shape = new MapShape(keyKind, valueKind);
                    assertEquals(shape, MapShape.fromToken(shape.toToken()), shape.toToken());
                }
            }
        }
    }

    @Test
    void anUnknownTokenIsRefusedAndNamed() {
        for (final String token : new String[] {"", "SHORT", "INT-", "-INT", "INT-OBJECT", "OBJECT-INT", "INT-INT-INT",
            "int"}) {
            final IllegalArgumentException refused =
                    assertThrows(IllegalArgumentException.class, () -> MapShape.fromToken(token), token);
            assertTrue(refused.getMessage().contains("'" + token + "'"), refused.getMessage());
        }
    }

    @Test
    void theIdsOfThreeRecordedCellsAreUnchangedByTheTokenOfTheirShape() throws IOException {
        final Path segment = RepositoryRoot.path().resolve(RECORDED_SEGMENT);
        final List<String> ids = new ArrayList<>();
        try (Stream<String> lines = Files.lines(segment)) {
            lines.filter(line -> line.startsWith("{" + CELL_FIELD)).limit(RECORDED_IDS_TO_CHECK)
                    .forEach(line -> ids.add(line.substring(CELL_FIELD.length() + 1,
                            line.indexOf('"', CELL_FIELD.length() + 1))));
        }
        assertEquals(RECORDED_IDS_TO_CHECK, ids.size());
        for (final String id : ids) {
            final TimeCell cell = TimeCell.parse(id);
            final MapShape shape = MapShape.fromToken(cell.kind());
            assertEquals(id, new TimeCell(cell.row(), shape.toToken(), cell.sizeClass(), cell.operation(),
                    cell.threads()).id());
        }
    }
}
