package org.j4work.collections.measurement.format;

/**
 * The charts of the README that compare catalogue rows. A row holds a {@link ReadmeSlot} on each chart that draws it.
 */
public enum ReadmeChart {
    /**
     * Bytes of a small concurrent map, empty and with one entry.
     */
    SMALL_MAPS,
    /**
     * Time of a lookup in a concurrent map, relative to the JDK's.
     */
    MAP_LOOKUPS,
    /**
     * Bytes of a small concurrent set, empty and with one element.
     */
    SMALL_SETS,
    /**
     * Time of a membership test in a concurrent set, relative to the JDK's.
     */
    SET_CONTAINS,
    /**
     * Bytes per element of a concurrent set, one group per key kind, each beside the JDK's set of that kind.
     */
    SET_BYTES_PER_ELEMENT,
    /**
     * Bytes per entry of a concurrent map with primitive keys and values, each beside the JDK's map over boxed keys and
     * values.
     */
    PRIMITIVE_MAPS,
    /**
     * Bytes per entry of a concurrent map with {@code long} keys and object values, each beside the JDK's map over
     * boxed keys.
     */
    LONG_OBJECT_MAPS
}
