package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The selections of the pages are queries of the catalogue and answer what the typed lists of before answered, and no
 * selector keeps a row key of its own.
 */
class RowSelectionsTest {

    private static final List<String> TIME_MAPS = List.of("JDK HashMap", "JDK TreeMap", "JDK ConcurrentHashMap",
            "JDK ConcurrentSkipListMap", "j4work ObjectObjectConcurrentHashMap",
            "j4work ObjectObjectConcurrentHashMap(SMALL)", "j4work ViewlessConcurrentHashMap",
            "j4work IntObjectConcurrentHashMap", "j4work IntIntConcurrentHashMap", "j4work IntLongConcurrentHashMap",
            "j4work IntDoubleConcurrentHashMap", "j4work LongObjectConcurrentHashMap",
            "j4work LongIntConcurrentHashMap", "j4work LongLongConcurrentHashMap",
            "j4work LongDoubleConcurrentHashMap", "j4work IntIntConcurrentSkipListMap",
            "j4work IntLongConcurrentSkipListMap", "j4work IntDoubleConcurrentSkipListMap",
            "j4work IntObjectConcurrentSkipListMap", "j4work LongIntConcurrentSkipListMap",
            "j4work LongLongConcurrentSkipListMap", "j4work LongDoubleConcurrentSkipListMap",
            "j4work LongObjectConcurrentSkipListMap", "fastutil Object2ObjectOpenHashMap",
            "fastutil Int2ObjectOpenHashMap", "fastutil Int2IntOpenHashMap", "fastutil Int2LongOpenHashMap",
            "fastutil Int2DoubleOpenHashMap", "fastutil Long2ObjectOpenHashMap", "fastutil Long2IntOpenHashMap",
            "fastutil Long2LongOpenHashMap", "fastutil Long2DoubleOpenHashMap", "Eclipse UnifiedMap",
            "Eclipse IntObjectHashMap", "Eclipse IntIntHashMap", "Eclipse IntLongHashMap", "Eclipse IntDoubleHashMap",
            "Eclipse LongObjectHashMap", "Eclipse LongIntHashMap", "Eclipse LongLongHashMap",
            "Eclipse LongDoubleHashMap", "JCTools NonBlockingHashMap", "JCTools NonBlockingHashMapLong",
            "Scala TrieMap");
    private static final List<String> TIME_SETS = List.of("JDK HashSet", "JDK TreeSet",
            "JDK ConcurrentHashMap.newKeySet()", "JDK ConcurrentSkipListSet", "j4work ObjectConcurrentHashSet",
            "j4work IntConcurrentHashSet", "j4work LongConcurrentHashSet", "j4work IntConcurrentSkipListSet",
            "j4work LongConcurrentSkipListSet", "fastutil ObjectOpenHashSet", "fastutil IntOpenHashSet",
            "fastutil LongOpenHashSet", "Eclipse UnifiedSet", "Eclipse IntHashSet", "Eclipse LongHashSet",
            "JCTools NonBlockingHashSet");
    private static final int TIME_MAP_COUNT = 44;
    private static final int TIME_SET_COUNT = 16;
    private static final Pattern STRING_LITERAL = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");

    @Test
    void theTimeRowSetIsTheRowsTheCatalogueSelectsAndEqualsTheListsOfBefore() {
        assertEquals(TIME_MAP_COUNT, TimeRowSet.mapKeys().size());
        assertEquals(TIME_SET_COUNT, TimeRowSet.setKeys().size());
        assertEquals(TIME_MAPS, TimeRowSet.mapKeys());
        assertEquals(TIME_SETS, TimeRowSet.setKeys());
        assertEquals(TIME_MAPS, RowMetadataCatalog.timeScorecardKeys("map"));
        assertEquals(TIME_SETS, RowMetadataCatalog.timeScorecardKeys("set"));
    }

    @Test
    void theRadarRowsOfAPrimitiveValuedShapeAreItsTimedHashRowsAndAtMostFour() {
        for (final KeyKind keyKind : new KeyKind[] {KeyKind.INT, KeyKind.LONG}) {
            for (final ValueKind valueKind : new ValueKind[] {ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE}) {
                final MapShape shape = new MapShape(keyKind, valueKind);
                final String type = keyKind.name().charAt(0) + keyKind.name().substring(1).toLowerCase(Locale.ROOT);
                final String value = valueKind.name().charAt(0)
                        + valueKind.name().substring(1).toLowerCase(Locale.ROOT);
                assertEquals(List.of("JDK ConcurrentHashMap", "j4work " + type + value + "ConcurrentHashMap",
                        "fastutil " + type + "2" + value + "OpenHashMap", "Eclipse " + type + value + "HashMap"),
                        RowMetadataCatalog.radarKeys(shape), shape.id());
            }
        }
    }

    @Test
    void theViewlessMapIsTimedInItsDefaultVariantOnlyAndHasNoRadarOfItsOwnYet() {
        final List<String> viewless = RowMetadataCatalog.builtIns().stream()
                .filter(row -> row.name().startsWith("ViewlessConcurrentHashMap"))
                .filter(row -> row.selections().timeScorecard()).map(RowMetadata::key).toList();
        assertEquals(List.of("j4work ViewlessConcurrentHashMap"), viewless);
        assertTrue(RowMetadataCatalog.byKey("j4work ViewlessConcurrentHashMap").selections().radarKinds().isEmpty());
    }

    @Test
    void theRadarRowsOfEachFamilyAndKeyKindEqualTheListsOfBefore() {
        assertEquals(List.of("JDK HashMap", "JDK ConcurrentHashMap", "j4work ObjectObjectConcurrentHashMap",
                "j4work ObjectObjectConcurrentHashMap(SMALL)", "fastutil Object2ObjectOpenHashMap",
                "Eclipse UnifiedMap", "JCTools NonBlockingHashMap", "Scala TrieMap"),
                RowMetadataCatalog.radarKeys("map", KeyKind.OBJECT));
        assertEquals(List.of("JDK HashMap", "JDK ConcurrentHashMap", "j4work ObjectObjectConcurrentHashMap",
                "j4work IntObjectConcurrentHashMap", "fastutil Int2ObjectOpenHashMap", "Eclipse IntObjectHashMap",
                "JCTools NonBlockingHashMap"), RowMetadataCatalog.radarKeys("map", KeyKind.INT));
        assertEquals(List.of("JDK HashMap", "JDK ConcurrentHashMap", "j4work ObjectObjectConcurrentHashMap",
                "j4work LongObjectConcurrentHashMap", "fastutil Long2ObjectOpenHashMap", "Eclipse LongObjectHashMap",
                "JCTools NonBlockingHashMapLong"), RowMetadataCatalog.radarKeys("map", KeyKind.LONG));
        assertEquals(List.of("JDK HashSet", "JDK ConcurrentHashMap.newKeySet()", "j4work ObjectConcurrentHashSet",
                "fastutil ObjectOpenHashSet", "Eclipse UnifiedSet", "JCTools NonBlockingHashSet"),
                RowMetadataCatalog.radarKeys("set", KeyKind.OBJECT));
        assertEquals(List.of("JDK HashSet", "JDK ConcurrentHashMap.newKeySet()", "j4work IntConcurrentHashSet",
                "fastutil IntOpenHashSet", "Eclipse IntHashSet", "JCTools NonBlockingHashSet"),
                RowMetadataCatalog.radarKeys("set", KeyKind.INT));
        assertEquals(List.of("JDK HashSet", "JDK ConcurrentHashMap.newKeySet()", "j4work LongConcurrentHashSet",
                "fastutil LongOpenHashSet", "Eclipse LongHashSet", "JCTools NonBlockingHashSet"),
                RowMetadataCatalog.radarKeys("set", KeyKind.LONG));
    }

    @Test
    void theReadmeChartsDrawTheBarsOfBeforeInTheirOrder() {
        assertEquals(List.of("JDK ConcurrentHashMap", "JCTools NonBlockingHashMap",
                "j4work ViewlessConcurrentHashMap(SMALL)"), readmeKeys(ReadmeChart.SMALL_MAPS));
        assertEquals(List.of("JDK ConcurrentHashMap", "JCTools NonBlockingHashMap",
                "j4work ObjectObjectConcurrentHashMap"), readmeKeys(ReadmeChart.MAP_LOOKUPS));
        final List<String> sets = List.of("JDK ConcurrentHashMap.newKeySet()", "JCTools NonBlockingHashSet",
                "j4work ObjectConcurrentHashSet", "j4work IntConcurrentHashSet");
        assertEquals(sets, readmeKeys(ReadmeChart.SMALL_SETS));
        assertEquals(sets, readmeKeys(ReadmeChart.SET_CONTAINS));
        assertEquals(List.of("JDK ConcurrentHashMap.newKeySet()", "JCTools NonBlockingHashSet",
                "j4work ObjectConcurrentHashSet", "j4work IntConcurrentHashSet", "j4work LongConcurrentHashSet"),
                readmeKeys(ReadmeChart.SET_BYTES_PER_ELEMENT));
        assertEquals(List.of("JDK ConcurrentHashMap", "j4work IntIntConcurrentHashMap",
                "j4work LongLongConcurrentHashMap"), readmeKeys(ReadmeChart.PRIMITIVE_MAPS));
        assertEquals(List.of("JDK ConcurrentHashMap", "j4work LongObjectConcurrentHashMap",
                "JCTools NonBlockingHashMapLong"), readmeKeys(ReadmeChart.LONG_OBJECT_MAPS));
    }

    private static List<String> readmeKeys(ReadmeChart chart) {
        return RowMetadataCatalog.readmeRows(chart).stream().map(RowMetadata::key).toList();
    }

    @Test
    void everySelectionIsASubsetOfTheCatalogueAndTheRadarRowsAreRowsOfTheTimeScorecard() {
        final Set<String> catalogue = new HashSet<>();
        RowMetadataCatalog.all().forEach(row -> catalogue.add(row.key()));
        final Set<String> time = new HashSet<>(TimeRowSet.mapKeys());
        time.addAll(TimeRowSet.setKeys());
        for (final RowMetadata row : RowMetadataCatalog.all()) {
            if (!row.selections().radarKinds().isEmpty()) {
                assertTrue(time.contains(row.key()), row.key() + " is on a radar chart without being timed");
            }
        }
        assertTrue(catalogue.containsAll(time));
        for (final ReadmeChart chart : ReadmeChart.values()) {
            for (final String key : readmeKeys(chart)) {
                assertTrue(catalogue.contains(key), key);
            }
        }
    }

    @Test
    void thePositionsOnAReadmeChartStartAtOneAndAreUnique() {
        for (final ReadmeChart chart : ReadmeChart.values()) {
            final List<RowMetadata> rows = RowMetadataCatalog.readmeRows(chart);
            assertFalse(rows.isEmpty(), chart.name());
            for (int index = 0; index < rows.size(); index++) {
                assertEquals(index + 1, rows.get(index).selections().positionOn(chart), chart.name());
            }
        }
    }

    @Test
    void noSelectorHoldsATypedRowKeyOfItsOwn() throws IOException {
        final Set<String> keys = new HashSet<>();
        RowMetadataCatalog.all().forEach(row -> keys.add(row.key()));
        final List<Path> selectors = List.of(
                RepositoryRoot.resolve("tools", "j4work-collections-measurement-format", "src", "main", "java",
                        "org", "j4work", "collections", "measurement", "format", "TimeRowSet.java"),
                RepositoryRoot.resolve("tools", "j4work-collections-reports", "src", "main", "java", "org", "j4work",
                        "collections", "reports", "scorecard", "time", "RadarRowSets.java"),
                RepositoryRoot.resolve("tools", "j4work-collections-reports", "src", "main", "java", "org", "j4work",
                        "collections", "reports", "readme", "ReadmeCharts.java"));
        for (final Path selector : selectors) {
            assertTrue(Files.isRegularFile(selector), selector.toString());
            assertEquals(List.of(), typedRowKeys(Files.readString(selector), keys), selector.getFileName().toString());
        }
    }

    @Test
    void theScanFindsATypedRowKeyInASource() {
        final String source = "private static final String KEY = \"JDK HashMap\"; // and \"not a key\"";
        assertEquals(List.of("JDK HashMap"), typedRowKeys(source, Set.of("JDK HashMap", "JDK TreeMap")));
    }

    private static List<String> typedRowKeys(String source, Set<String> rowKeys) {
        final List<String> found = new ArrayList<>();
        final Matcher literals = STRING_LITERAL.matcher(source);
        while (literals.find()) {
            if (rowKeys.contains(literals.group(1))) {
                found.add(literals.group(1));
            }
        }
        return found;
    }
}
