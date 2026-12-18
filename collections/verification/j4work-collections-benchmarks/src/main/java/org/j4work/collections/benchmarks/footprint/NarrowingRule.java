package org.j4work.collections.benchmarks.footprint;

import java.util.List;

/**
 * A candidate change to a class's fields and the restriction it imposes, from {@code narrowing-rules.tsv}.
 *
 * @param changes     the fields dropped or narrowed together
 * @param restriction what the change takes away, in words
 * @param variant     the name of the variant this change defines, or the empty string
 */
public record NarrowingRule(List<FieldChange> changes, String restriction, String variant) {

    private static final String NOT_DROPPABLE = "Not droppable";

    /**
     * False for a field the structure cannot do without: the sizes after dropping it would mean nothing.
     */
    boolean feasible() {
        return !restriction.startsWith(NOT_DROPPABLE);
    }

    String description() {
        return String.join("; ", changes.stream().map(FieldChange::describe).toList());
    }
}
