package org.j4work.collections.benchmarks.subject;

import java.lang.reflect.Array;
import java.util.function.ToLongFunction;

/**
 * Counts the allocated slots of a container's table (dimension A3) by following named fields to an array, read with
 * {@link RawFields} so that no module needs to be opened. {@link #NONE} is the answer for structures with no table.
 */
public final class SlotCounters {

    /**
     * Reported slots when a structure has no slot table to count (trees, linked nodes, bit words).
     */
    public static final long NO_SLOTS = -1;

    /**
     * The counter of a structure with no slot table.
     */
    public static final ToLongFunction<Object> NONE = container -> NO_SLOTS;

    private SlotCounters() {
    }

    /**
     * The length of the array reached by the field path, divided by {@code slotsPerArrayEntry}; 0 if unallocated.
     */
    public static ToLongFunction<Object> arrayLength(int slotsPerArrayEntry, String... path) {
        return container -> lengthAt(container, slotsPerArrayEntry, path);
    }

    /**
     * The length of the array reached by the field path; 0 if unallocated.
     */
    public static ToLongFunction<Object> arrayLength(String... path) {
        return arrayLength(1, path);
    }

    private static long lengthAt(Object container, int slotsPerArrayEntry, String[] path) {
        Object current = container;
        for (final String field : path) {
            if (current == null) {
                return 0;
            }
            current = RawFields.readField(current, field);
        }
        if (current == null) {
            return 0;
        }
        return Array.getLength(current) / slotsPerArrayEntry;
    }
}
