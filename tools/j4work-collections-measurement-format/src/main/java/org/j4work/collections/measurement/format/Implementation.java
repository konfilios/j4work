package org.j4work.collections.measurement.format;

/**
 * Who wrote the container that a row measures. The label is the exact name printed in the implementation column of
 * every table; the colour is the bar colour of every chart (docs/contributing/measurement-presentation.md). {@link
 * #FLOOR} is not a library: it marks the computed copy-on-write floor rows of the space scorecard, which are
 * arithmetic and not built structures.
 */
public enum Implementation {
    JDK("JDK", "#6b7280"),
    J4WORK("j4work", "#2563eb"),
    EXTRACTED("extracted", "#9ca3af"),
    ECLIPSE("Eclipse", "#16a34a"),
    FASTUTIL("fastutil", "#d97706"),
    JCTOOLS("JCTools", "#7c3aed"),
    SCALA("Scala", "#dc2626"),
    FLOOR("floor", "#111827");

    private final String label;
    private final String colour;

    Implementation(String label, String colour) {
        this.label = label;
        this.colour = colour;
    }

    /**
     * The name printed in tables and legends.
     */
    public String label() {
        return label;
    }

    /**
     * The bar colour, a lower-case {@code #rrggbb} string.
     */
    public String colour() {
        return colour;
    }

    /**
     * The implementation whose label is exactly this text.
     */
    public static Implementation ofLabel(String text) {
        for (final Implementation implementation : values()) {
            if (implementation.label.equals(text)) {
                return implementation;
            }
        }
        throw new IllegalArgumentException("no implementation labelled " + text);
    }
}
