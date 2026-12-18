package org.j4work.collections.reports.scorecard.space;

/**
 * A cell whose slots or numbers under the default headers differ between the JDK of the standard measurement and the
 * compact JDK: an effect of the JDK release, not of the headers.
 *
 * @param row                the key of the row
 * @param shape              the id of the shape of the cell
 * @param sizeClass          the size class of a filled cell, or an empty string for a cell measured after a clear
 * @param clearedFrom        the size class the container was cleared from, or an empty string for a filled cell
 * @param baselineSlots      the slots of the cell on the JDK of the standard measurement
 * @param standardSlots      the slots of the cell on the compact JDK with the default headers
 * @param baseline           the numbers of the cell on the JDK of the standard measurement
 * @param compactJdkStandard the numbers of the cell on the compact JDK with the default headers
 */
public record SpaceCompactJdkDifference(String row, String shape, String sizeClass, String clearedFrom,
        long baselineSlots, long standardSlots, SpaceSize baseline, SpaceSize compactJdkStandard) {
}
