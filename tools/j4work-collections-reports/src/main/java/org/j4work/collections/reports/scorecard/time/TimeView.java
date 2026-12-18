package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.RunMedian;
import org.j4work.collections.measurement.format.SizeClass;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Typed reading of a merged time scorecard document ({@link TimeScorecardMerge}), for the generators of the pages and
 * the charts. A cell the document has no entry for was in no segment that ran ({@link #cell} answers empty); a cell
 * with a status other than {@code ok} is a gap with its reason. A row that no segment of the run measured has no place
 * on the pages: every cell the document holds for it is a placeholder with the status {@code not-run}, and
 * {@link #pageRowKeys} leaves it out; the document itself keeps the placeholders.
 */
public final class TimeView {

    private static final String NOT_RUN = "not-run";

    private final Map<?, ?> document;

    /**
     * A view of a parsed merged document.
     */
    public TimeView(Object parsed) {
        this.document = (Map<?, ?>) parsed;
        if (!SchemaIds.TIME_SCORECARD.equals(document.get("schema"))) {
            throw new IllegalArgumentException("not a time scorecard document: schema " + document.get("schema"));
        }
    }

    /**
     * One cell of the document.
     *
     * @param status     {@code ok}, {@code failed}, {@code not-applicable}, {@code out-of-memory} or {@code not-run}
     * @param score      nanoseconds (NaN unless ok)
     * @param error      the half-interval JMH reports (NaN when none)
     * @param forkScores the mean of each fork (or each recorded run of a tail cell)
     * @param segment    the id of the segment the cell is from
     * @param reason     why there is no number (empty when ok)
     * @param detail     the extra data of a tail cell, empty for JMH cells
     */
    public record Cell(String status, double score, double error, List<Double> forkScores, String segment,
            String reason, Map<?, ?> detail) {

        public boolean measured() {
            return "ok".equals(status);
        }

        /**
         * The median over the recorded runs of a statistic of a tail cell, by {@link RunMedian}.
         *
         * @param field the key of the per-run array in the detail
         */
        public double runMedian(String field) {
            if (!(detail.get(field) instanceof List<?> runs)) {
                throw new IllegalArgumentException("a tail cell has no per-run array " + field);
            }
            final List<Number> numbers = new ArrayList<>();
            for (final Object run : runs) {
                numbers.add((Number) run);
            }
            return RunMedian.of(numbers);
        }
    }

    public String runId() {
        return (String) document.get("runId");
    }

    /**
     * Whether the data is invented test data, which no page under docs/ may be rendered from.
     */
    public boolean invented() {
        return Boolean.TRUE.equals(document.get("invented"));
    }

    /**
     * The segment documents.
     */
    public List<Map<?, ?>> segments() {
        final List<Map<?, ?>> segments = new ArrayList<>();
        for (final Object segment : (List<?>) document.get("segments")) {
            segments.add((Map<?, ?>) segment);
        }
        return segments;
    }

    /**
     * The reviewed differences between the commits of the run, empty when every file is of one commit's code.
     */
    public List<Map<?, ?>> reviewedDiffs() {
        final List<Map<?, ?>> diffs = new ArrayList<>();
        final Object recorded = document.get("reviewedDiffs");
        if (recorded instanceof List<?> list) {
            for (final Object diff : list) {
                diffs.add((Map<?, ?>) diff);
            }
        }
        return diffs;
    }

    /**
     * Whether the merged file names commits (the internal set); a file of the public set names runs only.
     */
    public boolean namesCommits() {
        return document.get("commits") != null;
    }

    /**
     * The ids of the segments that do not meet the load rule of the time scorecard
     * ({@link org.j4work.collections.measurement.format.LoadRule#ASSESSED_RULE}).
     */
    public List<String> notAssessedSegments() {
        return segments().stream().filter(segment -> !Boolean.TRUE.equals(segment.get("assessed")))
                .filter(segment -> !supersededWhole(segment)).map(segment -> (String) segment.get("segment")).toList();
    }

    /**
     * Whether a later file took over every cell of the segment document: it has cells in {@code superseded} and none
     * it still answers for. Such a segment no longer answers for anything, so its load rule does not count.
     */
    public static boolean supersededWhole(Map<?, ?> segment) {
        if (segment.get("superseded") == null) {
            return false;
        }
        return ((Map<?, ?>) segment.get("cells")).values().stream()
                .noneMatch(count -> ((Number) count).longValue() > 0);
    }

    /**
     * The keys of the rows the document has cells for, in catalogue order.
     */
    public List<String> rowKeys() {
        final List<String> keys = new ArrayList<>();
        for (final Object row : (List<?>) document.get("rows")) {
            keys.add((String) ((Map<?, ?>) row).get("key"));
        }
        return keys;
    }

    /**
     * The keys of the rows that belong on the pages, in catalogue order: the rows of {@link #rowKeys} that have a
     * measured cell, that is a cell with any status but {@code not-run} ({@code ok}, {@code failed},
     * {@code not-applicable}, {@code out-of-memory}). A row whose every cell is a {@code not-run} placeholder was in
     * no segment that measured it and is no row of a page, a chart or a sentence.
     */
    public List<String> pageRowKeys() {
        return rowKeys().stream().filter(this::isOnPages).toList();
    }

    /**
     * Whether the row has at least one cell, of any shape, size class, operation and thread count, whose status is not
     * {@code not-run}.
     */
    public boolean hasMeasuredCell(String rowKey) {
        return document.get("cells") instanceof Map<?, ?> cells && containsMeasuredCell(cells.get(rowKey));
    }

    /**
     * Whether the row has a place on the pages. It has none when the document lists it and every one of its cells is a
     * {@code not-run} placeholder; a row the document does not list at all is not this, and the pages treat it as they
     * always have.
     */
    public boolean isOnPages(String rowKey) {
        return !rowKeys().contains(rowKey) || hasMeasuredCell(rowKey);
    }

    private static boolean containsMeasuredCell(Object node) {
        if (!(node instanceof Map<?, ?> map)) {
            return false;
        }
        if (map.containsKey("status")) {
            return !NOT_RUN.equals(map.get("status"));
        }
        return map.values().stream().anyMatch(TimeView::containsMeasuredCell);
    }

    /**
     * Whether the document has any cell of the row for the key kind.
     */
    public boolean hasKind(String rowKey, KeyKind kind) {
        return hasToken(rowKey, kind.name());
    }

    /**
     * Whether the document has any cell of the row for the shape: the cells of an object-valued shape are under the
     * name of the key kind, those of a primitive-valued shape under the key kind and the value kind
     * ({@link MapShape#toToken()}).
     */
    public boolean hasShape(String rowKey, MapShape shape) {
        return hasToken(rowKey, shape.toToken());
    }

    private boolean hasToken(String rowKey, String token) {
        return document.get("cells") instanceof Map<?, ?> cells && cells.get(rowKey) instanceof Map<?, ?> row
                && row.containsKey(token);
    }

    /**
     * The cell, or empty when it was in no segment of the run.
     */
    public Optional<Cell> cell(String rowKey, KeyKind kind, SizeClass sizeClass, String operation, int threads) {
        return cell(rowKey, kind.name(), sizeClass, operation, threads);
    }

    /**
     * The cell of a shape, or empty when it was in no segment of the run.
     */
    public Optional<Cell> cell(String rowKey, MapShape shape, SizeClass sizeClass, String operation, int threads) {
        return cell(rowKey, shape.toToken(), sizeClass, operation, threads);
    }

    private Optional<Cell> cell(String rowKey, String token, SizeClass sizeClass, String operation, int threads) {
        Object node = document.get("cells");
        for (final String key : new String[] {rowKey, token, sizeClass.name(), operation,
            Integer.toString(threads)}) {
            if (!(node instanceof Map<?, ?> map) || !map.containsKey(key)) {
                return Optional.empty();
            }
            node = map.get(key);
        }
        return Optional.of(parse((Map<?, ?>) node));
    }

    private static Cell parse(Map<?, ?> cell) {
        final List<Double> forks = new ArrayList<>();
        if (cell.get("forkScores") instanceof List<?> scores) {
            for (final Object score : scores) {
                forks.add(((Number) score).doubleValue());
            }
        }
        final Object detail = cell.get("detail");
        return new Cell((String) cell.get("status"), number(cell.get("score")), number(cell.get("error")), forks,
                (String) cell.get("segment"), cell.get("reason") == null ? "" : (String) cell.get("reason"),
                detail instanceof Map<?, ?> map ? map : Map.of());
    }

    private static double number(Object value) {
        return value instanceof Number number ? number.doubleValue() : Double.NaN;
    }
}
