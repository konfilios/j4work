package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cuts the matrix of the time row set into segments: for each family, shape, group of operations and thread count
 * the cells of every row of the time row set that supports them. The shapes of a map are its key kinds with object
 * values, then the primitive key kinds with each primitive value kind; the shapes of a set are its key kinds. A row
 * is in a segment when its family is the segment's and it declares the shape. A segment that would exceed one window of
 * the quiet host is split. The cut is a pure function of the catalogue, so the same command line always names the same
 * cells, and a resumed run finds its place again.
 */
public final class TimeSegments {

    /**
     * One window on the quiet host, with a margin: 3.5 of the roughly 4 hours.
     */
    public static final int WINDOW_SECONDS = 3 * 3600 + 1800;

    private static final String MAP = "map";
    private static final String SET = "set";
    private static final KeyKind[] KINDS = {KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG};
    private static final ValueKind[] PRIMITIVE_VALUE_KINDS = {ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE};
    private static final KeyKind[] PRIMITIVE_KEY_KINDS = {KeyKind.INT, KeyKind.LONG};
    private static final int[] THREAD_COUNTS = {1, 4};

    private TimeSegments() {
    }

    /**
     * Every segment of the operation group, restricted to the rows of the filter: the segments keep their ids (a
     * segment the window had split keeps its parts), lose the cells of the other rows, and one left without a cell is
     * dropped.
     */
    public static List<TimeSegment> all(boolean core, int forks, RowFilter filter) {
        if (!filter.active()) {
            return all(core, forks);
        }
        return all(core, forks).stream().map(filter::applyTo).filter(segment -> !segment.cells().isEmpty()).toList();
    }

    /**
     * Every segment of the operation group, with the cost estimated at {@code forks} forks per cell.
     */
    public static List<TimeSegment> all(boolean core, int forks) {
        final List<TimeSegment> segments = new ArrayList<>();
        for (final String family : List.of(MAP, SET)) {
            for (final MapShape shape : shapesOf(family)) {
                for (final TimedOperation.Group group : TimedOperation.Group.values()) {
                    for (final int threads : THREAD_COUNTS) {
                        segments.addAll(split(whole(family, shape, group, threads, core), forks));
                    }
                }
            }
        }
        return segments;
    }

    /**
     * The shapes of the segments of a family: the key kinds with object values, and for a map the primitive key kinds
     * with each primitive value kind.
     */
    static List<MapShape> shapesOf(String family) {
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind kind : KINDS) {
            shapes.add(new MapShape(kind, ValueKind.OBJECT));
        }
        if (MAP.equals(family)) {
            for (final KeyKind keyKind : PRIMITIVE_KEY_KINDS) {
                for (final ValueKind valueKind : PRIMITIVE_VALUE_KINDS) {
                    shapes.add(new MapShape(keyKind, valueKind));
                }
            }
        }
        return List.copyOf(shapes);
    }

    private static boolean takesPart(RowMetadata row, String family, MapShape shape) {
        if (!row.family().equals(family) || !row.kinds().contains(shape.keyKind())) {
            return false;
        }
        return !MAP.equals(family) || row.valueKinds().contains(shape.valueKind());
    }

    /**
     * The segment with this id, or an error naming the ids that exist.
     */
    public static TimeSegment byId(String id, boolean core, int forks) {
        for (final TimeSegment segment : all(core, forks)) {
            if (segment.id().equals(id)) {
                return segment;
            }
        }
        throw new IllegalArgumentException("no segment " + id + "; run with --list to see them");
    }

    /**
     * The segment with this id restricted to the rows of the filter; it must keep at least one cell.
     */
    public static TimeSegment byId(String id, boolean core, int forks, RowFilter filter) {
        final TimeSegment restricted = filter.applyTo(byId(id, core, forks));
        if (restricted.cells().isEmpty()) {
            throw new IllegalArgumentException("the segment " + id + " has no cell of the rows " + filter.rows()
                    + "; run with --list --rows to see the segments that have");
        }
        return restricted;
    }

    private static String idOf(String family, MapShape shape, TimedOperation.Group group, int threads, boolean core) {
        final String values = shape.valueKind() == ValueKind.OBJECT ? ""
                : "-" + shape.valueKind().name().toLowerCase(Locale.ROOT);
        return family + "s-" + shape.keyKind().name().toLowerCase(Locale.ROOT) + values + "-" + group.id()
                + (core ? "" : "-ext") + "-t" + threads;
    }

    private static TimeSegment whole(String family, MapShape shape, TimedOperation.Group group, int threads,
            boolean core) {
        if (group == TimedOperation.Group.TAIL) {
            return tail(family, shape, threads, core);
        }
        final List<TimedOperation> operations = operations(family, group, threads, core);
        final List<TimeCell> cells = new ArrayList<>();
        boolean floorTaken = false;
        for (final RowMetadata row : TimeRowSet.rows()) {
            if (!takesPart(row, family, shape) || (threads > 1 && !row.threadSafe())) {
                continue;
            }
            for (final SizeClass sizeClass : SizeClass.values()) {
                if (sizeClass.fillLevel() == 0 || sizeClass.fillLevel() > row.maxCount()) {
                    continue;
                }
                for (final TimedOperation operation : operations) {
                    if (operation == TimedOperation.CHAIN_ONLY && floorTaken) {
                        continue;
                    }
                    if (operation.requiresSnapshot() && !row.snapshotCapable()) {
                        continue;
                    }
                    cells.add(new TimeCell(row.key(), shape.toToken(), sizeClass.name(), operation.method(), threads));
                }
            }
            floorTaken = true;
        }
        return new TimeSegment(idOf(family, shape, group, threads, core), family, shape, group, threads, core, cells);
    }

    /**
     * The tail-latency cells: a one-thread matter of the core operation group; every other combination has none. The
     * scenarios under snapshots are cells of the rows that take a snapshot only, the other rows have no such cell.
     */
    private static TimeSegment tail(String family, MapShape shape, int threads, boolean core) {
        final List<TimeCell> cells = new ArrayList<>();
        if (threads == 1 && core) {
            for (final RowMetadata row : TimeRowSet.rows()) {
                if (!takesPart(row, family, shape)) {
                    continue;
                }
                final boolean takesSnapshots = row.snapshotCapable();
                for (final TailScenario scenario : TailScenario.values()) {
                    if (scenario.requiresSnapshot() && !takesSnapshots) {
                        continue;
                    }
                    for (final SizeClass sizeClass : scenario.sizeClasses()) {
                        cells.add(new TimeCell(row.key(), shape.toToken(), sizeClass.name(), scenario.id(), threads));
                    }
                }
            }
        }
        return new TimeSegment(idOf(family, shape, TimedOperation.Group.TAIL, threads, core), family, shape,
                TimedOperation.Group.TAIL, threads, core, cells);
    }

    /**
     * The floor cell of the harness does not depend on the row (it reads only the keys), so it is measured at
     * the first row only; every other operation is measured for every row.
     */
    private static List<TimedOperation> operations(String family, TimedOperation.Group group, int threads,
            boolean core) {
        final List<TimedOperation> operations = new ArrayList<>();
        for (final TimedOperation operation : TimedOperation.values()) {
            final boolean wanted = operation.group() == group && operation.appliesTo(family)
                    && operation.core(family) == core && (threads == 1 || operation.atFourThreads());
            if (wanted && !(threads > 1 && operation == TimedOperation.CHAIN_ONLY)) {
                operations.add(operation);
            }
        }
        return operations;
    }

    private static List<TimeSegment> split(TimeSegment whole, int forks) {
        if (whole.cells().isEmpty()) {
            return List.of();
        }
        final List<List<TimeCell>> parts = new ArrayList<>();
        List<TimeCell> current = new ArrayList<>();
        double seconds = 0;
        for (final TimeCell cell : whole.cells()) {
            final double cost = TimeSegment.cellCost(cell, forks);
            if (seconds + cost > WINDOW_SECONDS && !current.isEmpty()) {
                parts.add(current);
                current = new ArrayList<>();
                seconds = 0;
            }
            current.add(cell);
            seconds += cost;
        }
        parts.add(current);
        if (parts.size() == 1) {
            return List.of(whole);
        }
        final List<TimeSegment> segments = new ArrayList<>();
        for (int part = 0; part < parts.size(); part++) {
            segments.add(new TimeSegment(whole.id() + "-" + (part + 1), whole.family(), whole.shape(), whole.group(),
                    whole.threads(), whole.core(), parts.get(part)));
        }
        return segments;
    }
}
