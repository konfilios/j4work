package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;

/**
 * What a live view needs of the map behind it besides its iterator: the size, the two emptiness questions and the
 * clearing. They are the same for every key type and value type, so the views of all element types take them in this
 * one record instead of the map, which keeps a view independent of the types of the map.
 *
 * <p>Kind: type-free helper, written by hand, not rendered from a template.
 *
 * @param sizeSource answers the size of the map
 * @param emptySource answers whether the map is empty
 * @param notEmptySource answers whether the map is not empty
 * @param clearAction removes every entry of the map
 */
record ViewBacking(
        IntSupplier sizeSource, BooleanSupplier emptySource, BooleanSupplier notEmptySource, Runnable clearAction) {

    int size() {
        return sizeSource.getAsInt();
    }

    boolean isEmpty() {
        return emptySource.getAsBoolean();
    }

    boolean notEmpty() {
        return notEmptySource.getAsBoolean();
    }

    void clear() {
        clearAction.run();
    }
}
