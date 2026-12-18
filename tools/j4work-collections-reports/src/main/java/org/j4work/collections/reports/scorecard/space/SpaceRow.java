package org.j4work.collections.reports.scorecard.space;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.j4work.collections.measurement.format.ValueKind;

/**
 * A row of a space run: its catalogue facts and its cells by shape id and size class.
 *
 * @param implementation the library of the row
 * @param name           the class of the row
 * @param family         {@code map}, {@code set} or {@code list}
 * @param computed       whether the row is a computed floor, not a measured class
 * @param primitiveKeys  whether the row takes int or long keys as primitives
 * @param lookupObjects  what a lookup touches, in the words of the pages
 * @param valueKinds     the value kinds the row has; {@code OBJECT} alone for a set, a list and a map of today
 * @param minCapacity    the capacity of an empty structure, in the words of the pages
 * @param note           a note of the page, possibly empty
 * @param noCounterpart  why the row exists for one key kind only, or an empty string
 * @param cells          the cells by shape id (such as {@code object-keys}), then by size class id
 * @param cleared        the cells after {@code clear()} by origin size class id, then by shape id
 */
public record SpaceRow(String implementation, String name, String family, boolean computed, boolean primitiveKeys,
        String lookupObjects, Set<ValueKind> valueKinds, String minCapacity, String note, String noCounterpart,
        Map<String, Map<String, SpaceCell>> cells, Map<String, Map<String, SpaceCell>> cleared) {

    /**
     * The shape ids the row has cells for.
     */
    public Set<String> shapeIds() {
        return cells.keySet();
    }

    /**
     * The cell of the shape and size class, empty if it was not measured.
     */
    public Optional<SpaceCell> cell(String shapeId, String sizeClassId) {
        return Optional.ofNullable(cells.get(shapeId)).map(bySize -> bySize.get(sizeClassId));
    }

    /**
     * What the row retains after {@code clear()} from the origin size class, empty if it was not measured.
     */
    public Optional<SpaceCell> clearedCell(String originId, String shapeId) {
        return Optional.ofNullable(cleared.get(originId)).map(byShape -> byShape.get(shapeId));
    }
}
