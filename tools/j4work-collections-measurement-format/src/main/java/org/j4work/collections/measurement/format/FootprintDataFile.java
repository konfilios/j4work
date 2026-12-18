package org.j4work.collections.measurement.format;

/**
 * How the footprint data file is named: the prefix {@link #NAME_PREFIX} of its file name
 * ({@code footprint-<run id>.json}), kept in the data directory {@code data/footprint}. The test that holds the file
 * equal to the space run finds the one file by its prefix.
 */
public final class FootprintDataFile {

    /**
     * The start of the name of a footprint data file; the rest of the name is the run id.
     */
    public static final String NAME_PREFIX = "footprint-";

    private FootprintDataFile() {
    }
}
