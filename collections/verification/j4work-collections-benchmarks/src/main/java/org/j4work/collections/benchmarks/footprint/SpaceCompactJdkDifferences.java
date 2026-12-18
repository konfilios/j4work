package org.j4work.collections.benchmarks.footprint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a JDK release changed, as the run file records it: the cells and the instance sizes of the baseline pass (the
 * JDK of the standard measurement) that differ from the standard pass of the compact JDK. The two passes have the same
 * rows, shapes and size classes (see {@link SpacePassDifference#firstStructural}); a difference is a change of the
 * JDK's implementation, not of the headers, and is recorded where the run is merged, never refused.
 */
final class SpaceCompactJdkDifferences {

    private static final String CELLS = "cells";
    private static final String CLEARED = "cleared";
    private static final String MODELS = "models";
    private static final String SLOTS = "slots";
    private static final String CURRENT = PassModel.CURRENT.name();

    private SpaceCompactJdkDifferences() {
    }

    /**
     * The cells, filled and cleared, whose slots or numbers differ between the baseline and the standard pass of the
     * compact JDK, in row order.
     */
    static List<Object> cells(Map<?, ?> baseline, Map<?, ?> standard) {
        final List<Object> differences = new ArrayList<>();
        final List<?> baselineRows = (List<?>) baseline.get("rows");
        final List<?> standardRows = (List<?>) standard.get("rows");
        for (int index = 0; index < baselineRows.size(); index++) {
            final Map<?, ?> baselineRow = (Map<?, ?>) baselineRows.get(index);
            final Map<?, ?> standardRow = (Map<?, ?>) standardRows.get(index);
            final String rowKey = baselineRow.get("implementation") + " " + baselineRow.get("name");
            filledCells(rowKey, baselineRow, standardRow, differences);
            clearedCells(rowKey, baselineRow, standardRow, differences);
        }
        return differences;
    }

    private static void filledCells(String rowKey, Map<?, ?> baselineRow, Map<?, ?> standardRow,
            List<Object> differences) {
        final Map<?, ?> standardShapes = (Map<?, ?>) standardRow.get(CELLS);
        for (final Map.Entry<?, ?> shape : ((Map<?, ?>) baselineRow.get(CELLS)).entrySet()) {
            final Map<?, ?> standardCells = (Map<?, ?>) standardShapes.get(shape.getKey());
            for (final Map.Entry<?, ?> size : ((Map<?, ?>) shape.getValue()).entrySet()) {
                addIfDifferent(differences, rowKey, shape.getKey(), "sizeClass", size.getKey(), size.getValue(),
                        standardCells.get(size.getKey()));
            }
        }
    }

    private static void clearedCells(String rowKey, Map<?, ?> baselineRow, Map<?, ?> standardRow,
            List<Object> differences) {
        final Map<?, ?> standardOrigins = (Map<?, ?>) standardRow.get(CLEARED);
        if (standardOrigins == null) {
            return;
        }
        for (final Map.Entry<?, ?> origin : ((Map<?, ?>) baselineRow.get(CLEARED)).entrySet()) {
            final Map<?, ?> standardShapes = (Map<?, ?>) standardOrigins.get(origin.getKey());
            for (final Map.Entry<?, ?> shape : ((Map<?, ?>) origin.getValue()).entrySet()) {
                addIfDifferent(differences, rowKey, shape.getKey(), "clearedFrom", origin.getKey(), shape.getValue(),
                        standardShapes.get(shape.getKey()));
            }
        }
    }

    private static void addIfDifferent(List<Object> differences, Object rowKey, Object shape, String originField,
            Object origin, Object baselineCell, Object standardCell) {
        final Map<?, ?> baseline = (Map<?, ?>) baselineCell;
        final Map<?, ?> standard = (Map<?, ?>) standardCell;
        final Object baselineNumbers = ((Map<?, ?>) baseline.get(MODELS)).get(CURRENT);
        final Object standardNumbers = ((Map<?, ?>) standard.get(MODELS)).get(CURRENT);
        if (baseline.get(SLOTS).equals(standard.get(SLOTS)) && baselineNumbers.equals(standardNumbers)) {
            return;
        }
        final Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("row", rowKey);
        entry.put("shape", shape);
        entry.put(originField, origin);
        entry.put(SLOTS, List.of(baseline.get(SLOTS), standard.get(SLOTS)));
        entry.put("baseline", baselineNumbers);
        entry.put("compactJdkStandard", standardNumbers);
        differences.add(entry);
    }

    /**
     * The classes whose instance size differs between the baseline and the standard pass of the compact JDK.
     */
    static List<Object> instanceSizes(Map<?, ?> baseline, Map<?, ?> standard) {
        final List<Object> differences = new ArrayList<>();
        final Map<?, ?> standardSizes = (Map<?, ?>) standard.get(SpacePassFields.INSTANCE_SIZES);
        for (final Map.Entry<?, ?> entry : ((Map<?, ?>) baseline.get(SpacePassFields.INSTANCE_SIZES)).entrySet()) {
            final Object baselineSize = ((Map<?, ?>) entry.getValue()).get(CURRENT);
            final Object standardSize = ((Map<?, ?>) standardSizes.get(entry.getKey())).get(CURRENT);
            if (!baselineSize.equals(standardSize)) {
                final Map<String, Object> difference = new LinkedHashMap<>();
                difference.put("class", entry.getKey());
                difference.put("baseline", baselineSize);
                difference.put("compactJdkStandard", standardSize);
                differences.add(difference);
            }
        }
        return differences;
    }
}
