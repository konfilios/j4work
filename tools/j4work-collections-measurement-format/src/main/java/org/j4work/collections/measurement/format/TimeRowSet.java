package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * The rows the core operation group of the time scorecard measures: the structures a chart can show side by side, with
 * their primitive-keyed siblings for int and long keys. The built-in rows are those the catalogue selects for the time
 * scorecard ({@link RowSelections#timeScorecard()}); the remaining rows of the space scorecard stay in the catalogue
 * and are selected when they get an adapter and a segment, not by a second list elsewhere. Every entry is the
 * {@link RowMetadata#key()} of a catalogue row; rows contributed by a {@link RowMetadataProvider} are merged in.
 */
public final class TimeRowSet {

    private static final List<String> MAPS = withProviders(RowMetadataCatalog.timeScorecardKeys("map"), true);
    private static final List<String> SETS = withProviders(RowMetadataCatalog.timeScorecardKeys("set"), false);

    private TimeRowSet() {
    }

    private static List<String> withProviders(List<String> builtIn, boolean maps) {
        List<String> merged = builtIn;
        for (final RowMetadataProvider provider : RowMetadataProviders.all()) {
            merged = Anchored.merge(merged, maps ? provider.timeRowSetMaps() : provider.timeRowSetSets(),
                    key -> key, "time row set row");
        }
        return merged;
    }

    /**
     * The keys of the map rows.
     */
    public static List<String> mapKeys() {
        return MAPS;
    }

    /**
     * The keys of the set rows.
     */
    public static List<String> setKeys() {
        return SETS;
    }

    /**
     * Every row of the row set, maps first, in catalogue lookup.
     */
    public static List<RowMetadata> rows() {
        return java.util.stream.Stream.concat(MAPS.stream(), SETS.stream()).map(RowMetadataCatalog::byKey).toList();
    }
}
