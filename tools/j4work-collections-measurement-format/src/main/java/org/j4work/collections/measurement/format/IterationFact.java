package org.j4work.collections.measurement.format;

/**
 * What an iterator of a row promises when its container is modified, and whether the iteration is in key order: the
 * facts behind the radar chart's categorical axis and the sorted column of its legend.
 *
 * @param rowKey    the row key (the implementation label, a space, the name)
 * @param semantics the promise
 * @param sorted    whether iteration is in key order
 * @param quote     the sentence of the class documentation it rests on, markup removed and nothing else changed; "-"
 *                  for a JDK row, whose fact a test proves ({@code FactsTest})
 * @param source    where the quotation is from
 */
public record IterationFact(String rowKey, IterationSemantics semantics, boolean sorted, String quote,
        String source) {
}
