package org.j4work.collections.measurement.format;

/**
 * Dimension A10, as observed after filling a container with 1,000 entries and calling {@code clear()}.
 */
public enum ShrinkPolicy {
    KEEPS_TABLE("never shrinks: clear() keeps the table or array at its grown size"),
    RELEASES_ALL("shrinks on clear: back to the size of a never-written container"),
    KEEPS_RESIDUE("shrinks on clear except for a small fixed residue of structure");

    private final String label;

    ShrinkPolicy(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
