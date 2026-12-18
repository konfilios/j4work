package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * What is stated about one JDK baseline row, as expectations that {@code FactsTest} proves against the real class
 * (everything except the two quotation fields) and that {@code FactsMarkdown} prints into
 * docs/measurements/scorecard/scorecard-facts.md. The page therefore cannot disagree with the test.
 *
 * @param rowName                 the name of the row in {@code JdkRows}
 * @param order                   D1: iteration order
 * @param orderChangesOnResize    D2: whether the test shows the relative order of old elements changing on growth
 *                                (only for hash order; false when not tested or not applicable)
 * @param semantics               C3: iteration semantics under modification
 * @param nullKey                 C6: null keys (maps) or null elements (sets, lists) are accepted
 * @param nullValue               C6: null values are accepted (maps only; equals {@code nullKey} otherwise)
 * @param concurrentSizeChecked   C4: {@code size()} is checked against one concurrent writer
 * @param slotsAtOne              A9: allocated slots of the table or array holding one entry; -1 when there is no table
 * @param shrink                  A10: behaviour on {@code clear()}
 * @param interfaces              G1: interfaces the class implements (proved by instanceof)
 * @param notInterfaces           G1: interfaces it does not implement (negative controls)
 * @param serializable            G4
 * @param cloneable               G5
 * @param threadSafety            C1: the class documentation's sentence, markup removed
 * @param concurrencyGuarantee    C2, C5, C7, C10: a class documentation sentence for concurrent classes, or "-"
 */
public record BaselineFact(String rowName, IterationOrder order, boolean orderChangesOnResize,
        IterationSemantics semantics, boolean nullKey, boolean nullValue, boolean concurrentSizeChecked,
        long slotsAtOne, ShrinkPolicy shrink, List<Class<?>> interfaces, List<Class<?>> notInterfaces,
        boolean serializable, boolean cloneable, String threadSafety, String concurrencyGuarantee) {
}
