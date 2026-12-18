package org.j4work.collections.measurement.format;

/**
 * Dimension D1: the order in which iteration visits the elements.
 */
public enum IterationOrder {
    HASH("unspecified (hash order)"),
    INSERTION("insertion order"),
    SORTED("sorted (natural ordering)"),
    ORDINAL("enum declaration order");

    private final String label;

    IterationOrder(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
