package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.benchmarks.footprint.JolSize;
import org.j4work.collections.benchmarks.footprint.GraphSize;
import org.j4work.collections.benchmarks.footprint.HeaderModel;
import org.j4work.collections.benchmarks.footprint.ObjectGraphMeter;
import org.j4work.collections.measurement.format.RowMetadataChecks;
import org.j4work.collections.measurement.format.SizeClass;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RowCatalogTest {

    private static final int SMALL = SizeClass.SMALL.fillLevel();

    @Test
    void rowKeysAreUnique() {
        final Set<String> keys = new HashSet<>();

        for (final Row row : RowCatalog.all()) {
            assertTrue(keys.add(row.key()), "duplicate row key " + row.key());
        }
    }

    @Test
    void everyRowBuildsAndAgreesWithJolAtTheSmallClassForEveryKeyKindItSupports() {
        final ObjectGraphMeter meter = new ObjectGraphMeter();

        for (final Row row : RowCatalog.all()) {
            for (final KeyKind kind : row.metadata().kinds()) {
                final Keys keys = row.keys(kind, Math.min(SMALL, row.metadata().maxCount()));
                final Object container = row.builder().apply(keys);
                assertNotNull(container, row.key());
                if (kind != KeyKind.ENUM) {
                    final GraphSize current = meter.measure(container, keys.payloadRoots()).get(HeaderModel.CURRENT);
                    assertEquals(JolSize.totalBytes(container), current.totalBytes(),
                            row.key() + " " + kind);
                }
            }
        }
    }

    @Test
    void theRowsOfTheMapsWithPrimitiveValuesAndTheLongArrayClassesBuildFillAndClearAtOneAndAtSmall() {
        for (final String key : RowMetadataChecks.PRIMITIVE_VALUED_AND_LONG_ARRAY_ROWS) {
            final Row row = RowCatalog.byKey(key);
            final KeyKind kind = row.metadata().kinds().iterator().next();
            for (final int count : List.of(1, SMALL)) {
                final Keys keys = row.keys(kind, count);
                final Object container = row.builder().apply(keys);

                assertTrue(row.slotCounter().applyAsLong(container) >= count, key + " at " + count);
                if (container instanceof Map<?, ?> map) {
                    assertEquals(count, map.size(), key + " at " + count);
                }
                row.clearer().accept(container);
                if (container instanceof Map<?, ?> map) {
                    assertTrue(map.isEmpty(), key + " after the clear");
                }
            }
        }
    }

    @Test
    void theSmallPolicyRowsAreBuiltWithTheSmallPolicyAndHoldTwoSlotsAtOne() {
        for (final String key : List.of("j4work ObjectObjectConcurrentHashMap(SMALL)",
                "j4work ObjectConcurrentHashSet(SMALL)",
                "j4work IntObjectConcurrentHashMap(SMALL)", "j4work LongObjectConcurrentHashMap(SMALL)")) {
            final Row row = RowCatalog.byKey(key);
            final KeyKind kind = row.metadata().kinds().iterator().next();
            final Keys keys = row.keys(kind, 1);
            final Object container = row.builder().apply(keys);

            assertEquals(2, row.slotCounter().applyAsLong(container), key);
            assertEquals("policy initialTableLength = 2", row.metadata().minCapacity(), key);
        }
    }

    @Test
    void theShrinkOnClearRowsGoBackToTheInitialTableLengthAtAClearAndTheirPlainTwinsKeepTheTable() {
        final String[][] pairs = {
            {"j4work ObjectObjectConcurrentHashMap(shrink-on-clear)", "j4work ObjectObjectConcurrentHashMap"},
            {"j4work ViewlessConcurrentHashMap(shrink-on-clear)", "j4work ViewlessConcurrentHashMap"},
            {"j4work ObjectConcurrentHashSet(shrink-on-clear)", "j4work ObjectConcurrentHashSet"},
            {"j4work IntObjectConcurrentHashMap(shrink-on-clear)", "j4work IntObjectConcurrentHashMap"}};
        for (final String[] pair : pairs) {
            final Row shrinking = RowCatalog.byKey(pair[0]);
            final Row plain = RowCatalog.byKey(pair[1]);
            final KeyKind kind = shrinking.metadata().kinds().iterator().next();
            final Keys keys = shrinking.keys(kind, SizeClass.MEDIUM.fillLevel());

            final Object shrunk = shrinking.builder().apply(keys);
            final Object kept = plain.builder().apply(keys);
            final long grown = shrinking.slotCounter().applyAsLong(shrunk);
            shrinking.clearer().accept(shrunk);
            plain.clearer().accept(kept);

            assertTrue(grown > 16, pair[0] + " grew past the initial table length");
            assertEquals(16, shrinking.slotCounter().applyAsLong(shrunk), pair[0]);
            assertEquals(grown, plain.slotCounter().applyAsLong(kept), pair[1] + " keeps its table");
        }
    }

    @Test
    void aClearableRowIsSmallerOrEqualAfterClearThanBefore() {
        final ObjectGraphMeter meter = new ObjectGraphMeter();
        final List<Row> rows = RowCatalog.matching("^JDK (HashMap|TreeMap|ArrayList)$");
        assertEquals(3, rows.size());

        for (final Row row : rows) {
            final Keys keys = Keys.create(KeyKind.OBJECT, SMALL);
            final Object container = row.builder().apply(keys);
            final long before = meter.measure(container, keys.payloadRoots()).get(HeaderModel.CURRENT)
                    .structureBytes();
            row.clearer().accept(container);
            final long after = meter.measure(container, keys.payloadRoots()).get(HeaderModel.CURRENT)
                    .structureBytes();
            assertTrue(after <= before, row.key());
        }
    }
}
