package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lookups and fits over a space run, shared by every page rendered from it. A cell is named by the row, a shape and a
 * size class; a shape is a shape id such as {@code int-keys-long-values}, or a key kind name such as {@code INT}, which
 * stands for the object-valued shape of those keys.
 */
public final class ScorecardQueries {

    /**
     * Index of the structure bytes in a cell's four numbers.
     */
    public static final int STRUCTURE = 1;
    /**
     * Index of the total bytes in a cell's four numbers.
     */
    public static final int TOTAL = 0;

    private final ScorecardView view;
    private final SpaceRun run;

    public ScorecardQueries(ScorecardView view) {
        this.view = view;
        this.run = view.run();
    }

    /**
     * The run all queries read.
     */
    public SpaceRun run() {
        return run;
    }

    /**
     * The row with this key: the implementation label, a space and the name (as {@link RowMetadata#key()}).
     */
    public SpaceRow row(String key) {
        for (final SpaceRow row : run.rows()) {
            if (key.equals(rowKey(row))) {
                return row;
            }
        }
        throw new IllegalArgumentException("the run has no row with the key " + key);
    }

    /**
     * The key of a row of the run.
     */
    public static String rowKey(SpaceRow row) {
        return RowMetadata.keyOf(row.implementation(), row.name());
    }

    /**
     * The shape id of a shape id or of a key kind name.
     */
    public static String shapeId(String shapeOrKind) {
        for (final KeyKind kind : KeyKind.values()) {
            if (kind.name().equals(shapeOrKind)) {
                return MapShape.keysId(kind);
            }
        }
        return shapeOrKind;
    }

    /**
     * The cell, which must exist: a placeholder naming a missing cell is a defect of the page, not a blank.
     */
    public SpaceCell cell(String rowName, String shape, String sizeClass) {
        final Optional<SpaceCell> cell = row(rowName).cell(shapeId(shape), sizeClass);
        if (cell.isEmpty()) {
            throw new IllegalArgumentException("the run has no cell " + rowName + " / " + shape + " / " + sizeClass);
        }
        return cell.get();
    }

    public long bytes(String rowName, String shape, String sizeClass, String model, int which) {
        return cell(rowName, shape, sizeClass).size(model).number(which);
    }

    /**
     * Bytes of what the row retains after {@code clear()} from the origin; the cell must exist.
     */
    public long clearedBytes(String rowKey, String shape, String origin, String model, int which) {
        final Optional<SpaceCell> cell = row(rowKey).clearedCell(origin, shapeId(shape));
        if (cell.isEmpty()) {
            throw new IllegalArgumentException("the run has no cleared cell " + rowKey + " / " + shape + " / "
                    + origin);
        }
        return cell.get().size(model).number(which);
    }

    /**
     * The entries of a size class.
     */
    public long fill(String sizeClassId) {
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            if (sizeClassId.equals(sizeClass.get("id"))) {
                return (Long) sizeClass.get("fillLevel");
            }
        }
        throw new IllegalArgumentException("no size class " + sizeClassId);
    }

    /**
     * The least-squares line through the bytes of every measured size class with at least one entry.
     */
    public LeastSquares fit(SpaceRow row, String shape, String model, int which) {
        final List<double[]> points = new ArrayList<>();
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            final Optional<SpaceCell> cell = row.cell(shapeId(shape), (String) sizeClass.get("id"));
            final long fill = (Long) sizeClass.get("fillLevel");
            if (cell.isPresent() && fill > 0) {
                points.add(new double[] {fill, cell.get().size(model).number(which)});
            }
        }
        final double[] xs = new double[points.size()];
        final double[] ys = new double[points.size()];
        for (int index = 0; index < xs.length; index++) {
            xs[index] = points.get(index)[0];
            ys[index] = points.get(index)[1];
        }
        return LeastSquares.fit(xs, ys);
    }

    public long instanceSize(String className, String model) {
        final Map<String, Long> sizes = run.instanceSizes().get(className);
        if (sizes == null) {
            throw new IllegalArgumentException("the run has no instance size for " + className);
        }
        return sizes.get(model);
    }
}
