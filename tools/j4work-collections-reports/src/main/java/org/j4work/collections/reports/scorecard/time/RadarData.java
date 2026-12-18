package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.reports.chart.RadarChart;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.IterationFacts;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.reports.scorecard.space.ScorecardQueries;
import org.j4work.collections.reports.scorecard.space.ScorecardView;
import org.j4work.collections.reports.scorecard.space.SpaceCell;
import org.j4work.collections.reports.scorecard.space.SpaceRow;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the cells of the radar axes for the structures of a row set at a size class, from the merged time document and
 * the space run, and turns them into the radii of a {@link RadarChart}: the exact cell or cells each axis reads are
 * named in {@link RadarAxis#reads()}. A structure that has no value on an axis has a gap, with the reason, never a
 * guess.
 */
public final class RadarData {

    private static final String MODEL = "CURRENT";
    private static final String MIXED = "mixed90To10";
    private static final int FOUR_THREADS = 4;

    private final TimeView time;
    private final ScorecardView spaceView;
    private final ScorecardQueries space;

    public RadarData(TimeView time, Object spaceDocument) {
        this.time = time;
        this.spaceView = new ScorecardView(spaceDocument);
        this.space = new ScorecardQueries(spaceView);
    }

    /**
     * One reading of an axis: a value, or the reason there is none.
     */
    public record Reading(double value, String gap) {

        static Reading of(double value) {
            return new Reading(value, "");
        }

        static Reading missing(String reason) {
            return new Reading(Double.NaN, reason);
        }

        public boolean measured() {
            return !Double.isNaN(value);
        }
    }

    private Reading timed(RowMetadata row, MapShape shape, SizeClass size, String operation, int threads) {
        final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, operation, threads);
        if (cell.isEmpty()) {
            return Reading.missing("not in a segment that ran");
        }
        if (!cell.get().measured()) {
            return Reading.missing(cell.get().status());
        }
        return Reading.of(cell.get().score());
    }

    /**
     * The reading of the axis for the row, kind and size class.
     */
    public Reading reading(RadarAxis axis, RowMetadata row, MapShape shape, SizeClass size) {
        return switch (axis) {
            case LOOKUP -> timed(row, shape, size, "map".equals(row.family()) ? "getHit" : "containsHit", 1);
            case UPDATE -> timed(row, shape, size, "putNewChurn", 1);
            case BYTES -> bytesPerEntry(row, shape, size);
            case RETENTION -> retention(row, shape, size);
            case THREADS -> scaling(row, shape, size);
            case ITERATION -> iteration(row);
            case TAIL -> tail(row, shape, size);
        };
    }

    private Reading bytesPerEntry(RowMetadata row, MapShape shape, SizeClass size) {
        final Optional<SpaceCell> cell;
        try {
            cell = space.row(row.key()).cell(shape.id(), size.name());
        } catch (IllegalArgumentException absent) {
            return Reading.missing("not in the space run");
        }
        if (cell.isEmpty()) {
            return Reading.missing("not measured at this size");
        }
        final int which = shape.keyKind() == KeyKind.OBJECT ? ScorecardQueries.STRUCTURE : ScorecardQueries.TOTAL;
        return Reading.of((double) cell.get().size(MODEL).number(which) / size.fillLevel());
    }

    private Reading retention(RowMetadata row, MapShape shape, SizeClass size) {
        final SpaceRow spaceRow;
        try {
            spaceRow = space.row(row.key());
        } catch (IllegalArgumentException absent) {
            return Reading.missing("not in the space run");
        }
        final String shapeId = shape.id();
        final Optional<SpaceCell> cleared = spaceRow.clearedCell(size.name(), shapeId);
        final Optional<SpaceCell> empty = spaceRow.cell(shapeId, SizeClass.EMPTY.name());
        if (cleared.isEmpty() || empty.isEmpty()) {
            return Reading.missing(row.clearable() ? "no clear() measurement from this size" : "cannot be cleared");
        }
        return Reading.of((double) cleared.get().size(MODEL).structureBytes()
                / empty.get().size(MODEL).structureBytes());
    }

    private Reading scaling(RowMetadata row, MapShape shape, SizeClass size) {
        if (!row.threadSafe()) {
            return Reading.missing("not thread-safe");
        }
        final Reading one = timed(row, shape, size, MIXED, 1);
        final Reading four = timed(row, shape, size, MIXED, FOUR_THREADS);
        if (!one.measured() || !four.measured()) {
            return Reading.missing(one.measured() ? four.gap() : one.gap());
        }
        return Reading.of(FOUR_THREADS * one.value() / four.value());
    }

    private Reading iteration(RowMetadata row) {
        return IterationFacts.of(row).map(fact -> Reading.of(RadarScale.category(fact.semantics())))
                .orElse(Reading.missing("no documented iteration fact"));
    }

    private Reading tail(RowMetadata row, MapShape shape, SizeClass size) {
        if (!TailScenario.GROWTH.sizeClasses().contains(size)) {
            return Reading.missing("not measured at this size");
        }
        return timed(row, shape, size, TailScenario.GROWTH.id(), 1);
    }

    /**
     * The keys of the row set that belong on the pages ({@link TimeView#isOnPages}), in legend order.
     */
    public List<String> pageRowKeys(RadarRowSets rowSet) {
        return rowSet.rowKeys().stream().filter(time::isOnPages).toList();
    }

    /**
     * The chart entries of the row set at the size class, scaled against the best structure of the chart per axis.
     */
    public List<RadarChart.Entry> entries(RadarRowSets rowSet, SizeClass size) {
        final List<RowMetadata> rows = pageRowKeys(rowSet).stream().map(RowMetadataCatalog::byKey).toList();
        final RadarAxis[] axes = RadarAxis.values();
        final Reading[][] readings = new Reading[rows.size()][axes.length];
        final double[] best = new double[axes.length];
        for (int axis = 0; axis < axes.length; axis++) {
            best[axis] = Double.NaN;
            for (int index = 0; index < rows.size(); index++) {
                readings[index][axis] = reading(axes[axis], rows.get(index), rowSet.shape(), size);
                best[axis] = better(best[axis], readings[index][axis], axes[axis]);
            }
        }
        final List<RadarChart.Entry> entries = new ArrayList<>();
        final Map<Implementation, Integer> styles = new EnumMap<>(Implementation.class);
        for (int index = 0; index < rows.size(); index++) {
            final RowMetadata row = rows.get(index);
            final double[] radii = new double[axes.length];
            final boolean[] clamped = new boolean[axes.length];
            final List<String> gaps = new ArrayList<>();
            for (int axis = 0; axis < axes.length; axis++) {
                final Reading reading = readings[index][axis];
                if (!reading.measured()) {
                    radii[axis] = Double.NaN;
                    gaps.add(axes[axis].label() + " (" + reading.gap() + ")");
                } else if (axes[axis].categorical()) {
                    radii[axis] = reading.value();
                } else {
                    radii[axis] = RadarScale.drawn(reading.value(), best[axis], axes[axis].higherIsBetter());
                    clamped[axis] = RadarScale.clamped(reading.value(), best[axis], axes[axis].higherIsBetter());
                }
            }
            final int style = styles.merge(row.implementation(), 1, Integer::sum) - 1;
            entries.add(new RadarChart.Entry(row.key(), row.implementation(), style,
                    IterationFacts.sorted(row) ? "sorted" : "unsorted", radii, clamped, String.join("; ", gaps)));
        }
        return entries;
    }

    private static double better(double best, Reading reading, RadarAxis axis) {
        if (!reading.measured() || axis.categorical()) {
            return best;
        }
        if (Double.isNaN(best)) {
            return reading.value();
        }
        return axis.higherIsBetter() ? Math.max(best, reading.value()) : Math.min(best, reading.value());
    }
}
