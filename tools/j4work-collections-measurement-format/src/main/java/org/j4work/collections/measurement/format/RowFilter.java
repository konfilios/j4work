package org.j4work.collections.measurement.format;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The rows a run of one segment is restricted to, from {@code --rows "<name>[,<name>...]"}: exact
 * {@code RowMetadata.key()}s of the time row set, separated by commas. A filtered run measures only those rows'
 * cells of the segment, so a row that joins the time row set later is measured alone, at its own commit, and merged
 * with the complete run's raw file afterwards ({@code TimeScorecardMerge}). The raw file of a filtered run cannot be
 * taken for the complete run's: its name carries a digest of the argument and its header lists the rows.
 *
 * @param rows the row keys, in the order given; empty for a run of every row
 * @param text the argument as it was written, which names the raw file; empty when there is no filter
 */
public record RowFilter(List<String> rows, String text) {

    /**
     * The run of every row of the segment.
     */
    public static final RowFilter NONE = new RowFilter(List.of(), "");

    private static final String SEPARATOR = ",";
    private static final int DIGEST_DIGITS = 12;

    /**
     * The filter of the argument: null is {@link #NONE}; an unknown name is an error that lists the valid ones.
     */
    public static RowFilter parse(String argument) {
        if (argument == null) {
            return NONE;
        }
        final Set<String> valid = new LinkedHashSet<>(TimeRowSet.mapKeys());
        valid.addAll(TimeRowSet.setKeys());
        final Set<String> names = new LinkedHashSet<>();
        for (final String raw : argument.split(SEPARATOR, -1)) {
            final String name = raw.strip();
            if (!valid.contains(name)) {
                throw new IllegalArgumentException("--rows names \"" + name + "\", which is not a row of the time "
                        + "row set; the rows are: " + String.join("; ", valid));
            }
            names.add(name);
        }
        return new RowFilter(List.copyOf(names), argument);
    }

    /**
     * Whether the run is restricted.
     */
    public boolean active() {
        return !rows.isEmpty();
    }

    /**
     * Whether the cell is of one of the rows, or the run is not restricted.
     */
    public boolean keeps(TimeCell cell) {
        return !active() || rows.contains(cell.row());
    }

    /**
     * The segment without the cells of the other rows; the segment itself when the run is not restricted.
     */
    public TimeSegment applyTo(TimeSegment segment) {
        if (!active()) {
            return segment;
        }
        return new TimeSegment(segment.id(), segment.family(), segment.shape(), segment.group(), segment.threads(),
                segment.core(), segment.cells().stream().filter(this::keeps).toList());
    }

    /**
     * The name of the raw file and the log, without the extension: the segment id, and for a filtered run
     * {@code --rows-<12 hex>}, the digest of the argument as written, so that the file is found
     * with {@code sha256sum} alone.
     */
    public String stem(String segmentId) {
        return active() ? segmentId + "--rows-" + digest(text) : segmentId;
    }

    /**
     * The rows as the header of a raw file lists them.
     */
    public List<Object> headerRows() {
        return new ArrayList<Object>(rows);
    }

    private static String digest(String text) {
        try {
            final byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes).substring(0, DIGEST_DIGITS);
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is required by the JDK specification, but missing", missing);
        }
    }
}
