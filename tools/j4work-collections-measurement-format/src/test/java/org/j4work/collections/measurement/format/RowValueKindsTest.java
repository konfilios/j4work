package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The value kinds of the catalogue rows: only a map has them, a primitive one goes with a primitive key kind, and the
 * rows added for the primitive-valued maps and the symmetric gaps are in the catalogue in the order of their
 * siblings.
 */
class RowValueKindsTest {

    private static final List<RowMetadata> CATALOGUE = RowMetadataCatalog.builtIns();
    private static final int CATALOGUE_ROWS_BEFORE_THE_VALUE_KINDS = 71;
    private static final int SKIP_LIST_ROWS = 10;

    @Test
    void everyMapHasValueKindsAndNoSetOrListHasAny() {
        for (final RowMetadata row : CATALOGUE) {
            assertEquals("map".equals(row.family()), !row.valueKinds().isEmpty(), row.key());
        }
    }

    @Test
    void aRowWithPrimitiveValuesHasPrimitiveKeys() {
        for (final RowMetadata row : CATALOGUE) {
            if (row.valueKinds().stream().anyMatch(ValueKind::hasPrimitiveForm)) {
                assertTrue(row.kinds().contains(KeyKind.INT) || row.kinds().contains(KeyKind.LONG), row.key());
            }
        }
    }

    @Test
    void theJdkConcurrentHashMapDeclaresAllFourValueKindsBoxedAndSupportsThemOnlyWithIntAndLongKeys() {
        final RowMetadata row = RowMetadataCatalog.byKey("JDK ConcurrentHashMap");
        assertEquals(EnumSet.allOf(ValueKind.class), row.valueKinds());
        assertTrue(row.supports(KeyKind.INT, ValueKind.DOUBLE, 1));
        assertTrue(row.supports(KeyKind.LONG, ValueKind.LONG, 1));
        assertTrue(row.supports(KeyKind.OBJECT, ValueKind.OBJECT, 1));
        assertFalse(row.supports(KeyKind.OBJECT, ValueKind.INT, 1));
        assertEquals(9, row.shapes().size());
    }

    @Test
    void theJdkConcurrentSkipListMapDeclaresAllFourValueKindsLikeTheJdkConcurrentHashMapAndIsNoRadarRow() {
        final RowMetadata row = RowMetadataCatalog.byKey("JDK ConcurrentSkipListMap");
        assertEquals(EnumSet.allOf(ValueKind.class), row.valueKinds());
        assertTrue(row.supports(KeyKind.INT, ValueKind.DOUBLE, 1));
        assertTrue(row.supports(KeyKind.LONG, ValueKind.LONG, 1));
        assertFalse(row.supports(KeyKind.OBJECT, ValueKind.INT, 1));
        assertEquals(9, row.shapes().size());
        assertTrue(row.selections().timeScorecard());
        for (final MapShape shape : row.shapes()) {
            if (shape.valueKind() != ValueKind.OBJECT) {
                assertFalse(RowMetadataCatalog.radarKeys(shape).contains(row.key()), shape.id());
            }
        }
    }

    @Test
    void aPrimitiveValuedRowSupportsItsOwnShapeAndNoOther() {
        final RowMetadata row = RowMetadataCatalog.byKey("fastutil Int2LongOpenHashMap");
        assertEquals(Set.of(ValueKind.LONG), row.valueKinds());
        assertTrue(row.supports(KeyKind.INT, ValueKind.LONG, 1_000_000));
        assertFalse(row.supports(KeyKind.INT, ValueKind.INT, 1));
        assertFalse(row.supports(KeyKind.INT, ValueKind.OBJECT, 1));
        assertFalse(row.supports(KeyKind.LONG, ValueKind.LONG, 1));
        assertEquals(List.of(new MapShape(KeyKind.INT, ValueKind.LONG)), row.shapes());
    }

    @Test
    void theArrayClassesStopAtTheirCountLimitForAShape() {
        final RowMetadata row = RowMetadataCatalog.byKey("fastutil Long2ObjectArrayMap (linear scan)");
        assertTrue(row.supports(KeyKind.LONG, ValueKind.OBJECT, 256));
        assertFalse(row.supports(KeyKind.LONG, ValueKind.OBJECT, 257));
    }

    @Test
    void aMapWithoutValueKindsAndASetWithValueKindsAreRefused() {
        final RowMetadata map = RowMetadataCatalog.byKey("JDK HashMap");
        assertThrows(IllegalArgumentException.class, () -> new RowMetadata(map.implementation(), "x", "map",
                map.kinds(), Set.of(), 1, true, false, false, "-", "-", "", "", RowSelections.NONE));
        assertThrows(IllegalArgumentException.class, () -> new RowMetadata(map.implementation(), "x", "set",
                map.kinds(), Set.of(ValueKind.OBJECT), 1, true, false, false, "-", "-", "", "", RowSelections.NONE));
        assertThrows(IllegalArgumentException.class, () -> new RowMetadata(map.implementation(), "x", "map",
                Set.of(KeyKind.OBJECT), Set.of(ValueKind.INT), 1, true, false, false, "-", "-", "", "",
                RowSelections.NONE));
    }

    @Test
    void theRowsOfTodayStayObjectValued() {
        assertEquals(Set.of(ValueKind.OBJECT), RowMetadataCatalog.byKey("j4work IntObjectConcurrentHashMap")
                .valueKinds());
        assertEquals(Set.of(ValueKind.OBJECT), RowMetadataCatalog.byKey("Eclipse UnifiedMap").valueKinds());
    }

    @Test
    void theNewRowsAreInTheCatalogueEachAfterItsSiblingInTheOrderOfTheKindsInt_Long_Double() {
        final List<String> keys = CATALOGUE.stream().map(RowMetadata::key).toList();
        assertEquals(CATALOGUE_ROWS_BEFORE_THE_VALUE_KINDS
                + RowMetadataChecks.PRIMITIVE_VALUED_AND_LONG_ARRAY_ROWS.size() + SKIP_LIST_ROWS, keys.size());
        assertAfter(keys, "j4work IntObjectConcurrentHashMap(shrink-on-clear)", "j4work IntIntConcurrentHashMap",
                "j4work IntLongConcurrentHashMap", "j4work IntDoubleConcurrentHashMap");
        assertAfter(keys, "fastutil Int2ObjectOpenHashMap", "fastutil Int2IntOpenHashMap",
                "fastutil Int2LongOpenHashMap", "fastutil Int2DoubleOpenHashMap");
        assertAfter(keys, "fastutil Long2ObjectOpenHashMap", "fastutil Long2IntOpenHashMap",
                "fastutil Long2LongOpenHashMap", "fastutil Long2DoubleOpenHashMap");
        assertAfter(keys, "Eclipse IntObjectHashMap", "Eclipse IntIntHashMap", "Eclipse IntLongHashMap",
                "Eclipse IntDoubleHashMap");
        assertAfter(keys, "Eclipse LongObjectHashMap", "Eclipse LongIntHashMap", "Eclipse LongLongHashMap",
                "Eclipse LongDoubleHashMap");
        assertAfter(keys, "fastutil LongOpenHashSet", "fastutil Long2ObjectArrayMap (linear scan)",
                "fastutil LongArraySet (linear scan)");
    }

    private static void assertAfter(List<String> keys, String anchor, String... following) {
        final int at = keys.indexOf(anchor);
        assertTrue(at >= 0, anchor);
        final List<String> expected = List.of(following);
        assertEquals(expected, keys.subList(at + 1, at + 1 + expected.size()), "after " + anchor);
    }

    @Test
    void theRowsWithoutATwinOfTheOtherKeyKindStateItAndNoOtherRowDoes() {
        final List<String> stated = CATALOGUE.stream().filter(row -> !row.noCounterpart().isEmpty())
                .map(RowMetadata::key).toList();
        assertEquals(List.of("JDK BitSet (dense: bit i for entry i)", "JCTools NonBlockingHashMapLong",
                "JCTools NonBlockingSetInt (dense bit set)"), stated);
        assertTrue(RowMetadataCatalog.byKey("JCTools NonBlockingHashMapLong").noCounterpart()
                .startsWith("no counterpart for int keys: "));
    }
}
