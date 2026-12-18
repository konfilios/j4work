package org.j4work.collections.reports.scorecard.space;

import java.util.List;

/**
 * The control pass of a compact header model: the compact JDK measured with the default headers, which separates what
 * the JDK release changed from what the compact headers change.
 *
 * @param java            the JDK version of the pass
 * @param vendor          the vendor of that JDK
 * @param notCrossChecked the cells of the pass that JOL could not cross-check
 */
public record SpaceStandardPass(String java, String vendor, List<SpaceNotCrossChecked> notCrossChecked) {
}
