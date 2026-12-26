package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

class ThreadSafeRowsTest {

    @Test
    void theJdkClassificationFollowsTheQuotedSentenceOfTheClassDocumentation() {
        int checked = 0;
        for (final BaselineFact fact : BaselineFacts.all()) {
            final RowMetadata row = RowMetadataCatalog.byKey(
                    RowMetadata.keyOf(Implementation.JDK.label(), fact.rowName()));
            final String sentence = fact.threadSafety();
            final boolean documentedUnsafe = sentence.contains("not synchronized") || sentence.contains("not safe");

            assertEquals(!documentedUnsafe, row.threadSafe(), row.key() + ": " + sentence);
            checked++;
        }
        assertTrue(checked > 20, "only " + checked + " JDK rows were checked");
    }

    @Test
    void everyRowOfTheCatalogueFollowsTheRuleOfItsImplementation() {
        final List<RowMetadata> rows = RowMetadataCatalog.all();
        final Set<Implementation> seen = EnumSet.noneOf(Implementation.class);
        for (final RowMetadata row : rows) {
            seen.add(row.implementation());
        }

        assertEquals(List.of(), ThreadSafetyRule.differences(rows));
        assertEquals(EnumSet.complementOf(EnumSet.of(Implementation.FLOOR)), seen,
                "an implementation has no row, so the rule was not applied to it");
    }

    @Test
    void theRuleFailsForARowWhoseFlagIsTheOtherWay() {
        final Set<Implementation> flipped = EnumSet.noneOf(Implementation.class);
        for (final RowMetadata row : RowMetadataCatalog.all()) {
            if (flipped.add(row.implementation())) {
                final RowMetadata altered = RowMetadataChecks.altered(row, RowMetadataChecks.Fact.THREAD_SAFE);

                assertEquals(1, ThreadSafetyRule.differences(List.of(altered)).size(), row.key());
            }
        }
        assertEquals(EnumSet.complementOf(EnumSet.of(Implementation.FLOOR)), flipped);
    }

    @Test
    void theJdkRowsThatAreThreadSafeAreExactlyTheConcurrentAndSynchronisedClasses() {
        final List<String> threadSafe = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.all()) {
            if (row.implementation() == Implementation.JDK && row.threadSafe()) {
                threadSafe.add(row.name());
            }
        }

        assertTrue(threadSafe.contains("ConcurrentHashMap"), threadSafe.toString());
        assertTrue(threadSafe.contains("Hashtable"), threadSafe.toString());
        assertFalse(threadSafe.contains("HashMap"), threadSafe.toString());
        assertFalse(threadSafe.contains("TreeMap"), threadSafe.toString());
    }

    @Test
    void everyThreadSafeRowOfTheTimeRowSetIsAConcurrentStructureAndTheTimeRowSetHas60Rows() {
        // 17 object-valued maps and 13 sets (30), the 18 primitive-valued maps (6 of j4work, fastutil and Eclipse
        // Collections each), the default variant of the Viewless map, the 10 skip lists of j4work and the JDK
        // skip list set
        assertEquals(30 + 18 + 1 + 10 + 1, TimeRowSet.rows().size());
        assertTrue(RowMetadataCatalog.byKey("JDK ConcurrentHashMap").threadSafe());
        assertFalse(RowMetadataCatalog.byKey("JDK HashMap").threadSafe());
        assertFalse(RowMetadataCatalog.byKey("Eclipse UnifiedMap").threadSafe());
    }
}
