package org.j4work.collections.reports.scorecard.space;

import java.util.Map;

/**
 * One measured cell: a row, a shape and a size class.
 *
 * @param slots   the slots of the structure, or -1 where the structure has none
 * @param byModel the sizes under each header model that was measured, by model id ({@code CURRENT}, {@code COMPACT})
 */
public record SpaceCell(long slots, Map<String, SpaceSize> byModel) {

    /**
     * The sizes under the header model.
     */
    public SpaceSize size(String modelId) {
        final SpaceSize size = byModel.get(modelId);
        if (size == null) {
            throw new IllegalArgumentException("a cell has no sizes under the header model " + modelId
                    + "; it has " + byModel.keySet());
        }
        return size;
    }
}
