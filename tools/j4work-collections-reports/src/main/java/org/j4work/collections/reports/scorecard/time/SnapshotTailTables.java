package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TailDetailKeys;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RunMedian;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The section "Writes while snapshots are taken" of a tail page: for each scenario under snapshots, one table with the
 * timed thread's percentiles and what the other threads did, for the rows that have such cells. The statistic of the
 * score column is the one of the scenario's namesake without snapshots, so the page reads the two side by side. Every
 * figure is the median over the recorded runs of that statistic ({@link RunMedian}).
 */
public final class SnapshotTailTables {

    private static final String TITLE = "Writes while snapshots are taken";

    private final TimeView time;

    public SnapshotTailTables(TimeView time) {
        this.time = time;
    }

    /**
     * The lines of the section, empty when no row has a measured cell of a scenario under snapshots.
     */
    public List<String> section(List<RowMetadata> rows, MapShape shape) {
        final List<String> tables = new ArrayList<>();
        for (final TailScenario scenario : TailScenario.values()) {
            if (scenario.snapshotter()) {
                tables.addAll(table(scenario, rows, shape));
            }
        }
        if (tables.isEmpty()) {
            return List.of();
        }
        final List<String> lines = new ArrayList<>();
        lines.add("### " + TITLE);
        lines.add("");
        lines.add("A structure with an O(1) snapshot hands one out by freezing what it holds, and the next write has "
                + "to copy the path it changes. So what does a write cost while a reader keeps taking snapshots? "
                + "These cells time what their namesakes above time, with a **snapshotter** thread beside the timed "
                + "one: it takes a snapshot of the same container, drops it, parks for " + period(rows, shape)
                + " and repeats. The four-writer scenario adds three untimed writers that churn the container on "
                + "keys of their own. All the threads are running before the first timed operation and are joined "
                + "after the last. The score is the same statistic as without snapshots (the slowest put while "
                + "growing, the 99.9th percentile of an insert and remove pair), so the tables above and these read "
                + "side by side. Every figure is the median over the recorded runs of that statistic. The loop is "
                + "closed, as above. The snapshotter competes with the timed thread for a "
                + "processor only when the host has fewer free cores than threads.");
        lines.add("");
        lines.addAll(tables);
        return lines;
    }

    private List<String> table(TailScenario scenario, List<RowMetadata> rows, MapShape shape) {
        final List<String> body = new ArrayList<>();
        for (final RowMetadata row : rows) {
            for (final SizeClass size : scenario.sizeClasses()) {
                final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, scenario.id(), 1);
                if (cell.isPresent() && cell.get().measured()) {
                    body.add(line(row, size, scenario, cell.get()));
                }
            }
        }
        if (body.isEmpty()) {
            return List.of();
        }
        final boolean writers = scenario.writers() > 0;
        final List<String> lines = new ArrayList<>();
        lines.add("#### " + heading(scenario));
        lines.add("");
        lines.add("| implementation | class | size | p50 | p99 | p99.9 | slowest | snapshots | snapshot p50 | "
                + "snapshot p99 | snapshot p99.9 | slowest snapshot |" + (writers ? " writer operations |" : ""));
        lines.add("|---|---|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|" + (writers ? "--:|" : ""));
        lines.addAll(body);
        lines.add("");
        return lines;
    }

    private static String heading(TailScenario scenario) {
        if (scenario.growth()) {
            return "Growing while snapshots are taken";
        }
        return scenario.writers() == 0 ? "An insert and remove pair while snapshots are taken"
                : "The same with " + scenario.writers() + " more writers";
    }

    private static String line(RowMetadata row, SizeClass size, TailScenario scenario, TimeView.Cell cell) {
        final String score = Unit.NANOSECONDS.format(cell.score());
        final String p999 = scenario.growth() ? nanoseconds(cell, TailDetailKeys.P999) : score;
        final String slowest = scenario.growth() ? score : nanoseconds(cell, TailDetailKeys.MAX);
        final StringBuilder line = new StringBuilder("| " + row.implementation().label() + " | `" + row.name()
                + "` | " + size.name() + " | " + nanoseconds(cell, TailDetailKeys.P50) + " | "
                + nanoseconds(cell, TailDetailKeys.P99) + " | " + p999 + " | " + slowest + " | "
                + Unit.COUNT.format(cell.runMedian(TailDetailKeys.SNAPSHOT_COUNT)) + " | "
                + nanoseconds(cell, TailDetailKeys.SNAPSHOT_P50) + " | "
                + nanoseconds(cell, TailDetailKeys.SNAPSHOT_P99) + " | "
                + nanoseconds(cell, TailDetailKeys.SNAPSHOT_P999) + " | "
                + nanoseconds(cell, TailDetailKeys.SNAPSHOT_MAX) + " |");
        if (scenario.writers() > 0) {
            line.append(' ').append(Unit.COUNT.format(cell.runMedian(TailDetailKeys.WRITER_OPERATIONS))).append(" |");
        }
        return line.toString();
    }

    private static String nanoseconds(TimeView.Cell cell, String key) {
        return Unit.NANOSECONDS.format(cell.runMedian(key));
    }

    /**
     * The pause between two snapshots as the first cell of the page recorded it.
     */
    private String period(List<RowMetadata> rows, MapShape shape) {
        for (final TailScenario scenario : TailScenario.values()) {
            for (final RowMetadata row : rows) {
                for (final SizeClass size : scenario.sizeClasses()) {
                    final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, scenario.id(), 1);
                    if (scenario.snapshotter() && cell.isPresent() && cell.get().measured()
                            && cell.get().detail().get(TailDetailKeys.SNAPSHOT_PERIOD_NS)
                                    instanceof Number nanoseconds) {
                        return Unit.NANOSECONDS.format(nanoseconds.doubleValue());
                    }
                }
            }
        }
        return "a fixed period";
    }
}
