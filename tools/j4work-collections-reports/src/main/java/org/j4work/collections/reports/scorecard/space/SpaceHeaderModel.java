package org.j4work.collections.reports.scorecard.space;

import java.util.List;
import java.util.Optional;

/**
 * A header model of a space run, with the fact whether its sizes were measured on a JVM that runs it or computed by
 * simulation.
 *
 * @param id       {@code CURRENT} or {@code COMPACT}
 * @param label    the words the pages use for the model
 * @param measured whether the sizes of the model were measured on a JVM with those headers
 * @param java     the JDK version the sizes were measured or simulated on
 * @param vendor   the vendor of that JDK, or an empty string where the run does not record it
 * @param flag     the JVM option that selects the headers, or an empty string where none is needed
 * @param notCrossChecked the cells of the model that JOL could not cross-check (empty for schema 6 and for a run that
 *                 lists none)
 * @param standardPass the control pass of the compact JDK with the default headers (empty for {@code CURRENT}, for
 *                 schema 6 and for a run that has none)
 */
public record SpaceHeaderModel(String id, String label, boolean measured, String java, String vendor, String flag,
        List<SpaceNotCrossChecked> notCrossChecked, Optional<SpaceStandardPass> standardPass) {

    /**
     * Whether the sizes of the model were computed by simulation.
     */
    public boolean simulated() {
        return !measured;
    }
}
