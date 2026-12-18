package org.j4work.collections.reports.scorecard.space;

/**
 * A row of the recorded footprint data and the row and shape of the space run that holds the same structure.
 *
 * @param group           the id of the group of the footprint file
 * @param implementation  the implementation of the footprint row, as the footprint file reads after {@code
 *                        LegacyNames}
 * @param name            the name of the footprint row, as the footprint file reads after {@code LegacyNames}
 * @param spaceImplementation the implementation of the row of the space run
 * @param spaceName       the name of the row of the space run
 * @param shapeId         the id of the shape of the cells of the space run
 */
record FootprintPair(String group, String implementation, String name, String spaceImplementation,
        String spaceName, String shapeId) {
}
