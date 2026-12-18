package org.j4work.collections.benchmarks.footprint;

import java.util.Set;

/**
 * The names of the fields of a pass document that the merge reads or sets aside.
 */
final class SpacePassFields {

    static final String SCHEMA = "schema";
    static final String MODEL = "model";
    /**
     * Whether the pass measured the rows of the built-in catalogue alone; a field of the run, not of the JVM.
     */
    static final String BUILT_IN_ROWS_ONLY = "builtInRowsOnly";
    static final String JAVA = "java";
    static final String VENDOR = "vendor";
    static final String INSTANCE_SIZES = "instanceSizes";
    /**
     * The cells of a pass that JOL could not cross-check; the merge moves each pass's list to its header model.
     */
    static final String NOT_CROSS_CHECKED = "notCrossChecked";
    /**
     * The fields that describe the JVM of a pass: they differ between the two passes by design.
     */
    static final Set<String> DESCRIBES_THE_JVM = Set.of(MODEL, JAVA, VENDOR, NOT_CROSS_CHECKED);

    private SpacePassFields() {
    }
}
