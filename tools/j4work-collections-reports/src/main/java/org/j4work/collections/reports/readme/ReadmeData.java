package org.j4work.collections.reports.readme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.OptionalLong;
import java.util.stream.Stream;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.reports.scorecard.space.ScorecardQueries;
import org.j4work.collections.reports.scorecard.space.ScorecardView;
import org.j4work.collections.reports.scorecard.space.SpaceSize;
import org.j4work.collections.reports.scorecard.time.TimeView;

/**
 * The two recorded data files the README is rendered from, read through the route of the existing pages: the file
 * text goes through {@link LegacyNames#read} (the files hold the names from before the rename) and then through
 * {@code MiniJson}. Nothing is measured and nothing is written. Every lookup names the row and the cell and fails when
 * the data does not have it, so a README figure cannot silently come from a neighbouring row.
 */
public final class ReadmeData {

    private static final String SPACE_PREFIX = "space-";
    private static final String TIME_PREFIX = "time-";
    private static final String SCORECARD_DATA = "scorecard";
    private static final String MODEL = "CURRENT";
    private static final String COMPACT = "COMPACT";

    private final ScorecardQueries space;
    private final TimeView time;
    private final String spaceRunId;
    private final String timeRunId;

    /**
     * Reads the one space run and the one time run below the {@code data} directory, both in {@code scorecard}.
     */
    public ReadmeData(Path data) throws IOException {
        final Object spaceDocument = parse(onlyFile(data.resolve(SCORECARD_DATA), SPACE_PREFIX));
        final Object timeDocument = parse(onlyFile(data.resolve(SCORECARD_DATA), TIME_PREFIX));
        final ScorecardView spaceView = new ScorecardView(spaceDocument);
        this.space = new ScorecardQueries(spaceView);
        this.time = new TimeView(timeDocument);
        this.spaceRunId = spaceView.text("runId");
        this.timeRunId = time.runId();
        if (time.invented()) {
            throw new IllegalStateException("the time run " + timeRunId + " holds invented test data");
        }
    }

    private static Object parse(Path file) throws IOException {
        return MiniJson.parse(LegacyNames.read(file));
    }

    private static Path onlyFile(Path directory, String prefix) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            final List<Path> found = files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith(prefix))
                    .filter(path -> path.getFileName().toString().endsWith(".json")).toList();
            if (found.size() != 1) {
                throw new IllegalStateException("expected exactly one " + prefix + "*.json in " + directory
                        + ", found " + found);
            }
            return found.get(0);
        }
    }

    /**
     * The run id of the space run, such as {@code space-5f780170e2b6}.
     */
    public String spaceRunId() {
        return spaceRunId;
    }

    /**
     * The run id of the time run, such as {@code time-69fe37d88ae0}.
     */
    public String timeRunId() {
        return timeRunId;
    }

    /**
     * The total bytes of a space run cell under the default header model.
     *
     * @param rowKey the implementation label, a space and the row name, such as {@code JCTools NonBlockingHashSet}
     */
    public long spaceBytes(String rowKey, KeyKind kind, SizeClass sizeClass) {
        return space.bytes(rowKey, kind.name(), sizeClass.name(), MODEL, ScorecardQueries.TOTAL);
    }

    /**
     * The total bytes of a space run cell of a shape, under the default headers.
     *
     * @param shapeId the id of the shape, such as {@code long-keys-long-values}
     */
    public long spaceBytes(String rowKey, String shapeId, SizeClass sizeClass) {
        return space.bytes(rowKey, shapeId, sizeClass.name(), MODEL, ScorecardQueries.TOTAL);
    }

    /**
     * The total bytes of the same cell on the JDK with compact object headers, empty where the run has none.
     */
    public OptionalLong spaceCompactBytes(String rowKey, String shapeId, SizeClass sizeClass) {
        final SpaceSize compact = space.cell(rowKey, shapeId, sizeClass.name()).byModel().get(COMPACT);
        if (compact == null || compact.totalBytes() < 0) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(compact.totalBytes());
    }

    /**
     * Whether the run holds the cell of the row in the shape.
     */
    public boolean hasSpaceCell(String rowKey, String shapeId, SizeClass sizeClass) {
        return space.row(rowKey).cell(shapeId, sizeClass.name()).isPresent();
    }

    /**
     * The measured cell of the time run for one thread. A time is never read from a segment that the run lists as not
     * assessed under the load rule, because a README figure must not rest on a run that did not meet it.
     *
     * @throws IllegalStateException when the segment of the cell is not assessed, naming the segment
     * @throws IllegalArgumentException when the cell is missing or has no number
     */
    public ReadmeTimeValue timeCell(String rowKey, KeyKind kind, SizeClass sizeClass, String operation) {
        final TimeView.Cell cell = time.cell(rowKey, kind, sizeClass, operation, 1).orElseThrow(
                () -> new IllegalArgumentException("the time run has no cell " + rowKey + " / " + kind + " / "
                        + sizeClass + " / " + operation));
        if (!cell.measured()) {
            throw new IllegalArgumentException("the time cell " + rowKey + " / " + kind + " / " + sizeClass + " / "
                    + operation + " has status " + cell.status());
        }
        if (time.notAssessedSegments().contains(cell.segment())) {
            throw new IllegalStateException("the segment " + cell.segment() + " of the time cell " + rowKey + " / "
                    + kind + " / " + sizeClass + " / " + operation + " is not assessed under the load rule: no "
                    + "figure is drawn from it");
        }
        return new ReadmeTimeValue(cell.score(), cell.segment());
    }
}
