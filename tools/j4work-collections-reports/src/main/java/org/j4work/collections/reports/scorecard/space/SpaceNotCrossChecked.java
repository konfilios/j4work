package org.j4work.collections.reports.scorecard.space;

/**
 * A cell of a space run that the walker measured and JOL could not lay out, so that its second opinion is missing.
 *
 * @param row         the key of the row
 * @param shape       the id of the shape of the cell
 * @param sizeClass   the size class of the cell, or an empty string for a cell measured after a clear
 * @param clearedFrom the size class the container was cleared from, or an empty string for a cell measured as filled
 * @param reason      what JOL could not lay out
 */
public record SpaceNotCrossChecked(String row, String shape, String sizeClass, String clearedFrom, String reason) {
}
