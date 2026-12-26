package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.ValueKind;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Every map row that has a timed adapter builds and answers for every shape it supports; for the primitive-valued
 * shapes that is each of the six time containers over a real map of each library (j4work, fastutil, Eclipse
 * Collections) and the generic row over boxed values: lookups of present and absent keys, put and remove, replacement,
 * iteration, fill, and clear and refill, at a tiny and at a small population.
 */
class PrimitiveValuedTimedRowsTest {

    private static final int TINY = 3;
    private static final int SMALL = 64;
    private static final int PRIMITIVE_VALUED_ROWS = 24;
    private static final String MAP_FAMILY = "map";
    private static final String ECLIPSE_PREFIX = "Eclipse ";

    /**
     * The map rows that are timed today (the time row set) and the primitive-valued rows, which have an adapter but are
     * not selected yet.
     */
    private static List<Row> mapRowsWithATimedAdapter() {
        final List<Row> rows = new ArrayList<>();
        for (final Row row : TimeRowSetRows.rows()) {
            if (MAP_FAMILY.equals(row.metadata().family())) {
                rows.add(row);
            }
        }
        for (final Row row : RowCatalog.builtIn()) {
            if (primitiveValuedRow(row) && !rows.contains(row)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static boolean primitiveValuedRow(Row row) {
        return row.metadata().valueKinds().stream().anyMatch(ValueKind::hasPrimitiveForm)
                && row.metadata().primitiveKeyed();
    }

    @Test
    void theTwentyFourPrimitiveValuedRowsAllHaveATimedAdapter() {
        int rows = 0;
        for (final Row row : RowCatalog.builtIn()) {
            if (primitiveValuedRow(row)) {
                assertTrue(row.timedFactory() != null, row.key() + " has no timed adapter");
                rows++;
            }
        }
        assertEquals(PRIMITIVE_VALUED_ROWS, rows);
    }

    @Test
    void everyRowWithATimedAdapterBuildsAndAnswersForEveryShapeItSupports() {
        int shapesChecked = 0;
        for (final Row row : mapRowsWithATimedAdapter()) {
            for (final MapShape shape : row.metadata().shapes()) {
                if (shape.keyKind() == KeyKind.ENUM) {
                    continue;
                }
                for (final int population : new int[] {TINY, SMALL}) {
                    if (row.metadata().supports(shape.keyKind(), shape.valueKind(), population)) {
                        checkRow(row, shape, population);
                        shapesChecked++;
                    }
                }
            }
        }
        assertTrue(shapesChecked > PRIMITIVE_VALUED_ROWS, "shapes checked: " + shapesChecked);
    }

    private static void checkRow(Row row, MapShape shape, int population) {
        final String label = row.key() + " " + shape.toToken() + " " + population;
        final KeyKind kind = shape.keyKind();
        final TimeInputData inputData = TimeInputData.of(row, kind, population, shape.valueKind());
        final TimedContainer container = TimedContainers.build(row, inputData.present());
        assertTrue(container.isMap(), label);
        assertEquals(population, container.size(), label);
        assertFalse(container.isEmpty(), label);
        assertEquals(population, container.iterateKeys(), label);
        assertEquals(population, container.iterateValues(), label);
        for (int slot = 0; slot < population; slot++) {
            assertTrue(container.contains(inputData.present(), slot), label);
            assertFalse(container.contains(inputData.absent(), slot), label);
            assertEquals(slot, container.get(inputData.present(), slot), label);
            assertEquals(TimedContainer.ABSENT, container.get(inputData.absent(), slot), label);
        }
        checkWrites(row, shape, population, container, inputData);
    }

    private static void checkWrites(Row row, MapShape shape, int population, TimedContainer container,
            TimeInputData inputData) {
        final String label = row.key() + " " + shape.toToken() + " " + population;
        for (int slot = 0; slot < population; slot++) {
            assertTrue(container.putAndRemove(inputData.absent(), slot), label);
            assertEquals(population, container.size(), label);
        }
        assertTrue(container.remove(inputData.present(), 0), label);
        assertFalse(container.remove(inputData.present(), 0), label);
        assertFalse(container.contains(inputData.present(), 0), label);
        assertEquals(TimedContainer.ABSENT, container.get(inputData.present(), 0), label);
        assertEquals(population - 1, container.size(), label);
        assertEquals(population - 1, container.iterateKeys(), label);
        assertEquals(population - 1, container.iterateValues(), label);
        if (overwritesWithoutPreviousValue(row, shape)) {
            assertEquals(1, container.putExisting(inputData.present(), 1), label);
            assertEquals(population - 1, container.size(), label);
            assertEquals(1, container.get(inputData.present(), 1), label);
            assertEquals(0, container.putExisting(inputData.present(), 0), label);
            assertEquals(population, container.size(), label);
        } else {
            assertEquals(1, container.putExisting(inputData.present(), 1), label);
            assertEquals(TimedContainer.ABSENT, container.putExisting(inputData.present(), 0), label);
            assertEquals(population, container.size(), label);
        }
        assertEquals(population, container.clearAndRefill(inputData.present()), label);
        assertEquals(population, container.iterateKeys(), label);
        for (int slot = 0; slot < population; slot++) {
            assertEquals(slot, container.get(inputData.present(), slot), label);
        }
    }

    /**
     * An Eclipse Collections map with primitive values has no {@code put} that answers the previous value: its
     * overwrite answers the slot of the value it wrote, and writes a key that is absent as well.
     */
    private static boolean overwritesWithoutPreviousValue(Row row, MapShape shape) {
        return row.key().startsWith(ECLIPSE_PREFIX) && shape.valueKind().hasPrimitiveForm();
    }
}
