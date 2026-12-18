package org.j4work.collections.benchmarks.footprint;

/**
 * The four running sums of {@link GraphSize} as a long array, so the walker's inner loop allocates nothing.
 */
final class GraphSizeFields {

    static final int COUNT = 4;
    private static final int TOTAL_BYTES = 0;
    private static final int STRUCTURE_BYTES = 1;
    private static final int TOTAL_OBJECTS = 2;
    private static final int STRUCTURE_OBJECTS = 3;

    private GraphSizeFields() {
    }

    static void add(long[] sum, long bytes, boolean inPayload) {
        sum[TOTAL_BYTES] += bytes;
        sum[TOTAL_OBJECTS]++;
        if (!inPayload) {
            sum[STRUCTURE_BYTES] += bytes;
            sum[STRUCTURE_OBJECTS]++;
        }
    }

    static GraphSize toRecord(long[] sum) {
        return new GraphSize(sum[TOTAL_BYTES], sum[STRUCTURE_BYTES], sum[TOTAL_OBJECTS], sum[STRUCTURE_OBJECTS]);
    }
}
