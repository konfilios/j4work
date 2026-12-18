package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.AuditedClasses;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NarrowingAuditTest {

    private static final String SET = "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet";
    private static final String MAP = "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap";
    private static final String SET_NODE = "org.j4work.collections.chm.generic.set.SetNode";

    // The audit document is read here through plain maps and lists, as it is written, so that this test depends on
    // what the audit writes and not on the classes that render it (NarrowingAuditMarkdownTest asserts the rendering).

    private static Map<?, ?> audited(Map<?, ?> audit, String className) {
        for (final Object entry : (List<?>) audit.get("classes")) {
            if (className.equals(((Map<?, ?>) entry).get("name"))) {
                return (Map<?, ?>) entry;
            }
        }
        throw new IllegalStateException("class not audited: " + className);
    }

    private static Map<?, ?> candidate(Map<?, ?> audited, String change) {
        for (final Object entry : (List<?>) audited.get("candidates")) {
            if (change.equals(((Map<?, ?>) entry).get("change"))) {
                return (Map<?, ?>) entry;
            }
        }
        throw new IllegalStateException("no candidate " + change);
    }

    private static long saved(Map<?, ?> candidate, String model) {
        return (Long) ((Map<?, ?>) candidate.get("saved")).get(model);
    }

    @Test
    void everyFieldOfEveryAuditedClassIsCoveredAndEveryDescribedClassLaysOutLikeTheRealOne() {
        // run() throws if a field has no rule or if an unchanged description differs from the real layout
        final Map<String, Object> audit = NarrowingAudit.run();

        assertEquals(AuditedClasses.names().size(), ((List<?>) audit.get("classes")).size());
    }

    @Test
    void theAuditIsDeterministic() {
        assertEquals(NarrowingAudit.run().get("runId"), NarrowingAudit.run().get("runId"));
    }

    /**
     * The core holds eight fields since the table policy (the reference {@code policy} took the last free word of the
     * current layout), so under the default header the set is exactly 48 bytes with no padding to give back, and a
     * narrower count only saves a word under compact headers, where the same fields leave 4 bytes of padding.
     */
    @Test
    void anIntCountSavesAWordInTheSetUnderCompactHeadersAndNothingUnderDefaultHeaders() {
        final Map<?, ?> set = audited(NarrowingAudit.run(), SET);

        final Map<?, ?> narrowing = candidate(set, "narrow ConcurrentHashTable.baseCount to int");

        assertEquals(0, saved(narrowing, "CURRENT"));
        assertEquals(8, saved(narrowing, "COMPACT"));
    }

    @Test
    void theMapObjectIsTheOppositeCase() {
        final Map<?, ?> map = audited(NarrowingAudit.run(), MAP);

        final Map<?, ?> narrowing = candidate(map, "narrow ConcurrentHashTable.baseCount to int");

        assertEquals(8, saved(narrowing, "CURRENT"));
        assertEquals(0, saved(narrowing, "COMPACT"));
    }

    @Test
    void droppingAnyFieldOfAnAlignedNodeSavesNothingUnderTheModelThatHasNoPadding() {
        // negative control: SetNode is 24 bytes without padding by default, a 4-byte drop cannot shrink it
        final Map<?, ?> node = audited(NarrowingAudit.run(), SET_NODE);

        final Map<?, ?> hash = candidate(node, "drop HashNode.hash");

        assertEquals(0, saved(hash, "CURRENT"));
        assertEquals(8, saved(hash, "COMPACT"));
    }

    @Test
    void ruleLinesNeedThreeColumnsAndParseDropAndNarrow() {
        final List<NarrowingRule> rules = NarrowingRules.parse("# comment\nA.b+C.d:short\tcost\tvariant\n");

        assertEquals(1, rules.size());
        assertTrue(rules.get(0).changes().get(0).isDrop());
        assertEquals("short", rules.get(0).changes().get(1).newType());
        assertFalse(NarrowingRules.parse("A.b\tNot droppable: key\t\n").get(0).feasible());
    }

    @Test
    void theShippedRulesParse() {
        assertTrue(NarrowingRules.load().size() > 100);
    }
}
