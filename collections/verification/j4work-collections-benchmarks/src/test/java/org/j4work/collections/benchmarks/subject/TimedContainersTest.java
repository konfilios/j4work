package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Every adapter of the time row set answers like a model of a set of slots, on random operations.
 */
class TimedContainersTest {

    private static final int POPULATION = 64;
    private static final int OPERATIONS = 4_000;

    private static TimedContainer built(Row row, TimeInputData inputData) {
        return TimedContainers.build(row, inputData.present());
    }

    @Test
    void everyRowOfTheTimeRowSetAgreesWithAModelOnRandomOperationsForEveryKeyKind() {
        for (final Row row : TimeRowSetRows.rows()) {
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), POPULATION,
                        shape.valueKind());
                final TimedContainer container = built(row, inputData);
                final boolean[] model = new boolean[POPULATION];
                java.util.Arrays.fill(model, true);
                final Random random = new Random(7);
                final String label = row.key() + " " + shape.toToken();

                for (int step = 0; step < OPERATIONS; step++) {
                    final int slot = random.nextInt(POPULATION);
                    switch (random.nextInt(5)) {
                        case 0 -> assertEquals(model[slot], container.contains(inputData.present(), slot), label);
                        case 1 -> assertFalse(container.contains(inputData.absent(), slot), label);
                        case 2 -> {
                            assertEquals(model[slot], container.remove(inputData.present(), slot), label);
                            model[slot] = false;
                        }
                        case 3 -> {
                            final int previous = container.putExisting(inputData.present(), slot);
                            assertEquals(model[slot] || overwritesAnyKey(row, shape) ? slot : TimedContainer.ABSENT,
                                    previous, label);
                            model[slot] = true;
                        }
                        default -> assertTrue(container.putAndRemove(inputData.absent(), slot), label);
                    }
                }
                int expected = 0;
                for (final boolean held : model) {
                    expected += held ? 1 : 0;
                }
                assertEquals(expected, container.size(), label);
                assertEquals(expected, container.iterateKeys(), label);
                assertEquals(expected == 0, container.isEmpty(), label);
                if (container.isMap()) {
                    assertEquals(expected, container.iterateValues(), label);
                }
            }
        }
    }

    @Test
    void aMapAnswersTheSlotNamedByTheValueAndASetHasNoValues() {
        for (final Row row : TimeRowSetRows.rows()) {
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), POPULATION,
                        shape.valueKind());
                final TimedContainer container = built(row, inputData);
                if (container.isMap()) {
                    for (int slot = 0; slot < POPULATION; slot++) {
                        assertEquals(slot, container.get(inputData.present(), slot), row.key());
                        assertEquals(TimedContainer.ABSENT, container.get(inputData.absent(), slot), row.key());
                    }
                } else {
                    assertThrows(UnsupportedOperationException.class, () -> container.get(inputData.present(), 0));
                }
            }
        }
    }

    @Test
    void buildingFromEmptyAndClearingAndRefillingGiveTheFullContainer() {
        for (final Row row : TimeRowSetRows.rows()) {
            for (final MapShape shape : TimeRowSetRows.shapes(row)) {
                final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), POPULATION,
                        shape.valueKind());
                final TimedContainer grown = TimedContainers.empty(row, shape);

                assertTrue(grown.isEmpty(), row.key());
                assertEquals(POPULATION, grown.fill(inputData.present()), row.key());
                assertEquals(POPULATION, grown.clearAndRefill(inputData.present()), row.key());
                assertTrue(grown.contains(inputData.present(), POPULATION - 1), row.key());
            }
        }
    }

    @Test
    void theExtendedOperationsOfAJavaUtilMapKeepTheSizeAndAnswerLikeTheMap() {
        final Row row = RowCatalog.byKey("JDK ConcurrentHashMap");
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.OBJECT, POPULATION);
        final TimedContainer container = built(row, inputData);

        assertTrue(container.supportsExtended());
        for (int slot = 0; slot < POPULATION; slot++) {
            assertEquals(slot, container.putIfAbsent(inputData.present(), slot));
            assertEquals(slot, container.merge(inputData.present(), slot));
            assertTrue(container.replaceIfEqual(inputData.present(), slot));
            assertTrue(container.removeAndReAdd(inputData.present(), slot));
        }
        assertEquals(POPULATION, container.size());
        assertEquals(POPULATION, container.iterateEntries());
    }

    @Test
    void aPrimitiveKeyedRowWithoutAnAdapterIsRefusedAndNotDrivenThroughTheBoxingInterface() {
        final Row row = RowCatalog.byKey("JCTools NonBlockingSetInt (dense bit set)");
        final TimeInputData inputData = TimeInputData.of(row, KeyKind.INT, 4);

        assertThrows(IllegalArgumentException.class, () -> TimedContainers.build(row, inputData.present()));
    }

    @Test
    void onlyTheRowsWithAnO1SnapshotSupportItAndASnapshotWalksTheEntriesItWasTakenWith() {
        for (final Row row : TimeRowSetRows.rows()) {
            final MapShape shape = TimeRowSetRows.shapes(row).get(0);
            final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), POPULATION, shape.valueKind());
            final TimedContainer container = built(row, inputData);

            assertEquals(row.metadata().snapshotCapable(), container.supportsSnapshot(), row.key());
            if (container.supportsSnapshot()) {
                final Object snapshot = container.snapshot();
                container.remove(inputData.present(), 0);
                container.putAndRemove(inputData.absent(), 1);

                assertEquals(POPULATION, container.iterateSnapshot(snapshot), row.key() + " snapshot is not frozen");
                assertEquals(POPULATION - 1, container.size(), row.key());
            } else {
                assertThrows(UnsupportedOperationException.class, container::snapshot);
            }
        }
        assertTrue(RowMetadataCatalog.byKey("Scala TrieMap").snapshotCapable());
        assertFalse(RowMetadataCatalog.byKey("JDK ConcurrentHashMap").snapshotCapable());
    }

    /**
     * An Eclipse Collections map with primitive values has no {@code put} that answers the previous value: its
     * overwrite writes the key whether it was held or not and answers the slot it wrote.
     */
    private static boolean overwritesAnyKey(Row row, MapShape shape) {
        return row.key().startsWith("Eclipse ") && shape.valueKind().hasPrimitiveForm();
    }
}
