package org.j4work.collections.measurement.format;

/**
 * The schema ids of the recorded data files and the two recorded key names (the operation group of a raw time file
 * and the input data of a space run). A recorder writes the id into the file and a reader checks it, so the spelling
 * lives here once.
 */
public final class SchemaIds {

    /**
     * The raw file of one segment run of the time scorecard.
     */
    public static final String TIME_RAW = "j4work-collections-time-raw-1";
    /**
     * The merged file of the time scorecard.
     */
    public static final String TIME_SCORECARD = "j4work-collections-time-scorecard-1";
    /**
     * The recorded space scorecard.
     */
    public static final String SPACE_SCORECARD = "j4work-collections-space-scorecard-6";
    /**
     * One measuring pass of the space scorecard, under the one header model of the JVM that ran it.
     */
    public static final String SPACE_PASS = "j4work-collections-space-pass-1";
    /**
     * The space scorecard merged from two passes, one per header model, both measured; cells are keyed by shape id.
     */
    public static final String SPACE_SCORECARD_MEASURED = "j4work-collections-space-scorecard-7";
    /**
     * The recorded footprint report.
     */
    public static final String FOOTPRINT = "j4work-collections-footprint-2";
    /**
     * The recorded narrowing audit.
     */
    public static final String NARROWING_AUDIT = "j4work-collections-narrowing-audit-1";
    /**
     * The transcription of a paired-results page.
     */
    public static final String RESULTS_TRANSCRIPTION = "j4work-collections-results-transcription-1";

    /**
     * The key under which the header of a raw file records the operation group ({@code core} or {@code extended}).
     * The key keeps the name it had when the committed raw files were written, {@code tranche}: it is still written
     * under that name so that new raw files merge with the old ones, and every reader reads it under that name.
     */
    public static final String OPERATION_GROUP_KEY = "tranche";

    /**
     * The key under which the description of the input data is recorded in a space run and read from it. The key keeps
     * the name it had when the committed space runs were written, {@code material}: it is still written under that
     * name and every reader reads it under that name.
     */
    public static final String INPUT_DATA_KEY = "material";

    private SchemaIds() {
    }
}
