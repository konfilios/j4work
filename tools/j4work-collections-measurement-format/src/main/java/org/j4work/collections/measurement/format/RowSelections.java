package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What a catalogue row is selected for. The pages that compare rows ask the catalogue instead of keeping lists of row
 * keys of their own: the time scorecard measures the rows that are {@link #timeScorecard() selected for time}, a radar
 * chart of a family and key kind draws the rows that name that key kind, and a chart of the README draws the rows
 * that hold a place on it.
 *
 * @param timeScorecard whether the row is part of the time scorecard
 * @param radarKinds    the key kinds on whose radar chart (of the row's family) the row is drawn
 * @param readmeSlots   the places the row holds on charts of the README
 */
public record RowSelections(boolean timeScorecard, Set<KeyKind> radarKinds, List<ReadmeSlot> readmeSlots) {

    /**
     * The result of {@link #positionOn} for a chart that does not draw the row.
     */
    public static final int NOT_ON_CHART = -1;

    /**
     * A row that is selected for nothing.
     */
    public static final RowSelections NONE = new RowSelections(false, EnumSet.noneOf(KeyKind.class), List.of());

    /**
     * The selections with their collections copied, so the record cannot be changed through them.
     */
    public RowSelections {
        radarKinds = Collections.unmodifiableSet(radarKinds.isEmpty() ? EnumSet.noneOf(KeyKind.class)
                : EnumSet.copyOf(radarKinds));
        readmeSlots = List.copyOf(readmeSlots);
    }

    /**
     * The same selections, and the time scorecard as well.
     */
    public RowSelections withTimeScorecard() {
        return new RowSelections(true, radarKinds, readmeSlots);
    }

    /**
     * The same selections, and the radar charts of these key kinds as well.
     */
    public RowSelections withRadar(KeyKind... kinds) {
        final Set<KeyKind> merged = EnumSet.noneOf(KeyKind.class);
        merged.addAll(radarKinds);
        merged.addAll(List.of(kinds));
        return new RowSelections(timeScorecard, merged, readmeSlots);
    }

    /**
     * The same selections, and this place on a chart of the README as well.
     */
    public RowSelections withReadme(ReadmeChart chart, int position) {
        final List<ReadmeSlot> merged = new ArrayList<>(readmeSlots);
        merged.add(new ReadmeSlot(chart, position));
        return new RowSelections(timeScorecard, radarKinds, merged);
    }

    /**
     * The place of the row on this chart of the README, or -1 when the row is not on it.
     */
    public int positionOn(ReadmeChart chart) {
        return readmeSlots.stream().filter(slot -> slot.chart() == chart).mapToInt(ReadmeSlot::position).findFirst()
                .orElse(NOT_ON_CHART);
    }
}
