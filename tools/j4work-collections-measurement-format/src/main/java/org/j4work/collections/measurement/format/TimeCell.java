package org.j4work.collections.measurement.format;



/**
 * One cell of the time scorecard: a row, a key kind, a size class, an operation and a thread count. Its {@link #id()}
 * is the key the raw files and the merged file use.
 *
 * @param row       the {@code RowMetadata.key()}
 * @param kind      the {@link KeyKind} name
 * @param sizeClass the {@link SizeClass} name
 * @param operation the {@link TimedOperation#method()}
 * @param threads   1 or 4
 */
public record TimeCell(String row, String kind, String sizeClass, String operation, int threads) {

    private static final String SEPARATOR = "|";
    private static final int PARTS = 5;

    /**
     * The cell's key: {@code row|kind|class|operation|threads}.
     */
    public String id() {
        return row + SEPARATOR + kind + SEPARATOR + sizeClass + SEPARATOR + operation + SEPARATOR + threads;
    }

    /**
     * The cell with this key.
     */
    public static TimeCell parse(String id) {
        final String[] parts = id.split("\\|", -1);
        if (parts.length != PARTS) {
            throw new IllegalArgumentException("not a cell key: " + id);
        }
        return new TimeCell(parts[0], parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
    }
}
