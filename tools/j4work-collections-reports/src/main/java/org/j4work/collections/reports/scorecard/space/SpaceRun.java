package org.j4work.collections.reports.scorecard.space;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A recorded space run, whichever schema it was written in: rows with cells by map shape and value kinds, and header
 * models that say whether they were measured or simulated.
 *
 * @param runId         the run id, such as {@code space-5f780170e2b6}
 * @param schema        the schema id the file was written in
 * @param jol           the JOL version the sizes were computed with
 * @param hugeIncluded  whether the HUGE size class was measured
 * @param only          the regular expression the run was restricted to, or an empty string for a complete run
 * @param builtInRowsOnly whether the run measured the rows of the built-in catalogue alone, leaving out the rows that
 *                      other modules on the class path contribute; absent in the file means {@code false}, which is
 *                      also what a file written before the field existed gets
 * @param headerModels  the header models, {@code CURRENT} first
 * @param sizeClassIds  the ids of the size classes, in the order of the file
 * @param rows          the rows, in the order of the file
 * @param instanceSizes the size of an instance of each class by class name, then by header model id
 * @param differsOnCompactJdk the cells that differ between the JDK of the standard measurement and the compact JDK
 *                      under the default headers (empty for schema 6)
 * @param instanceSizesDifferOnCompactJdk the classes whose instance size differs between those two JDKs (empty for
 *                      schema 6)
 */
public record SpaceRun(String runId, String schema, String jol, boolean hugeIncluded, String only,
        boolean builtInRowsOnly, List<SpaceHeaderModel> headerModels, List<String> sizeClassIds, List<SpaceRow> rows,
        Map<String, Map<String, Long>> instanceSizes, List<SpaceCompactJdkDifference> differsOnCompactJdk,
        List<SpaceInstanceSizeDifference> instanceSizesDifferOnCompactJdk) {

    /**
     * The header model with the id.
     */
    public SpaceHeaderModel headerModel(String id) {
        return headerModels.stream().filter(model -> model.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("run " + runId + " has no header model " + id));
    }

    /**
     * The row of the implementation and class, empty if the run has none.
     */
    public Optional<SpaceRow> row(String implementation, String name) {
        return rows.stream().filter(row -> row.implementation().equals(implementation) && row.name().equals(name))
                .findFirst();
    }
}
