package org.j4work.collections.reports.readme;

/**
 * One figure that the README text shows: the text as printed, and the cell of the recorded data it comes from.
 *
 * @param text   the figure as printed in the README, a multiple to three significant digits
 * @param source where the value was read: the run, the row and the cell
 */
public record ReadmeFigure(String text, String source) {
}
