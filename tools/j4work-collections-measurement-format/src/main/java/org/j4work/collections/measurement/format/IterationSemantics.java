package org.j4work.collections.measurement.format;

/**
 * Dimension C3: what an iterator promises when its container is structurally modified during the iteration.
 */
public enum IterationSemantics {
    FAIL_FAST("fail-fast: throws ConcurrentModificationException, best effort"),
    WEAKLY_CONSISTENT("weakly consistent: never throws, may or may not show the modification"),
    SNAPSHOT("snapshot: never throws, never shows the modification");

    private final String label;

    IterationSemantics(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
