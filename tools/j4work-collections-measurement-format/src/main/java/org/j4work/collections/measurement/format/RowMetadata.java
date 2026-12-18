package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The facts of one row of the scorecard catalogue: which container class it is and what is stated about it, without
 * the means to build it. The pages, the segment plan and the merge read these facts; the measuring side keeps the
 * factories that build the container and looks its facts up here by {@link #key()}.
 *
 * @param implementation who wrote the container: the implementation column of every table
 * @param name           the class as printed, with its constructor-argument suffix where it has one
 * @param family         "map", "set" or "list"
 * @param kinds          the key kinds the row supports
 * @param valueKinds     the value kinds of a map row (empty for a set and a list); a primitive value kind goes only
 *                       with a primitive key kind. A generic map declares every value kind it can hold boxed
 * @param maxCount       the largest entry count the row is measured at (linear-scan structures stop early)
 * @param clearable      whether the row can be cleared, and so has the cleared-from measurements
 * @param threadSafe     whether the structure documents itself as safe for concurrent use, so the time scorecard also
 *                       runs it at four threads
 * @param snapshotCapable whether the structure hands out an O(1) snapshot, so the time scorecard times taking and
 *                       walking one; stated by hand, and a test holds it to the timed adapter's own answer
 * @param lookupObjects  hand-stated: the objects touched by a successful lookup, container and key included
 * @param minCapacity    hand-stated: the constant or parameter that decides the bytes at ONE (dimension A9)
 * @param note           hand-stated remark printed under the table of static facts
 * @param noCounterpart  for a row whose library has no class of the other key kind: "no counterpart for <kind>:
 *                       <reason>", printed by the pages; empty when the row has its twin
 * @param selections     what the row is selected for: the time scorecard, the radar charts, the README charts
 */
public record RowMetadata(Implementation implementation, String name, String family, Set<KeyKind> kinds,
        Set<ValueKind> valueKinds, int maxCount, boolean clearable, boolean threadSafe, boolean snapshotCapable,
        String lookupObjects, String minCapacity, String note, String noCounterpart, RowSelections selections) {

    private static final String MAP = "map";

    /**
     * The row with its kinds copied, so the record cannot be changed through the sets it was given, and the value
     * kinds checked against the family and the key kinds.
     */
    public RowMetadata {
        kinds = Collections.unmodifiableSet(EnumSet.copyOf(kinds));
        valueKinds = Collections.unmodifiableSet(valueKinds.isEmpty() ? EnumSet.noneOf(ValueKind.class)
                : EnumSet.copyOf(valueKinds));
        if (MAP.equals(family) == valueKinds.isEmpty()) {
            throw new IllegalArgumentException("the row " + implementation.label() + " " + name + " is a " + family
                    + " with the value kinds " + valueKinds + ": a map has value kinds, a set and a list have none");
        }
        if (valueKinds.stream().anyMatch(ValueKind::hasPrimitiveForm) && Collections.disjoint(kinds,
                EnumSet.of(KeyKind.INT, KeyKind.LONG))) {
            throw new IllegalArgumentException("the row " + implementation.label() + " " + name
                    + " has primitive values but no int or long keys");
        }
    }

    /**
     * A row of today's form: a map holds object values only, a set or a list no value kind, and the row has no
     * counterpart note and is selected for nothing.
     */
    public RowMetadata(Implementation implementation, String name, String family, Set<KeyKind> kinds,
            int maxCount, boolean clearable, boolean threadSafe, boolean snapshotCapable, String lookupObjects,
            String minCapacity, String note) {
        this(implementation, name, family, kinds, MAP.equals(family) ? EnumSet.of(ValueKind.OBJECT)
                : EnumSet.noneOf(ValueKind.class), maxCount, clearable, threadSafe, snapshotCapable, lookupObjects,
                minCapacity, note, "", RowSelections.NONE);
    }

    /**
     * The same row with these value kinds.
     */
    public RowMetadata withValueKinds(ValueKind... kindsOfValues) {
        return new RowMetadata(implementation, name, family, kinds, EnumSet.copyOf(List.of(kindsOfValues)),
                maxCount, clearable, threadSafe, snapshotCapable, lookupObjects, minCapacity, note, noCounterpart,
                selections);
    }

    /**
     * The same row with this statement that its library has no class of the other key kind.
     */
    public RowMetadata withNoCounterpart(String statement) {
        return new RowMetadata(implementation, name, family, kinds, valueKinds, maxCount, clearable, threadSafe,
                snapshotCapable, lookupObjects, minCapacity, note, statement, selections);
    }

    /**
     * The same row with these selections.
     */
    public RowMetadata withSelections(RowSelections newSelections) {
        return new RowMetadata(implementation, name, family, kinds, valueKinds, maxCount, clearable, threadSafe,
                snapshotCapable, lookupObjects, minCapacity, note, noCounterpart, newSelections);
    }

    /**
     * The unique key of the row: the implementation label, a space, the name. Used to look a row up, not printed.
     */
    public String key() {
        return keyOf(implementation.label(), name);
    }

    /**
     * The key of the row with this implementation label and name.
     */
    public static String keyOf(String implementationLabel, String name) {
        return implementationLabel + " " + name;
    }

    /**
     * Whether the row is a specialised structure that takes int or long keys as primitives.
     */
    public boolean primitiveKeyed() {
        return !kinds.contains(KeyKind.OBJECT) && (kinds.contains(KeyKind.INT) || kinds.contains(KeyKind.LONG));
    }

    /**
     * Whether the row is measured at this key kind and entry count.
     */
    public boolean supports(KeyKind kind, int count) {
        return kinds.contains(kind) && count <= maxCount;
    }

    /**
     * Whether the map row is measured with this key kind and value kind at this entry count: the shape is allowed
     * (primitive values go with primitive keys), the row declares both kinds, and the count is within its limit.
     */
    public boolean supports(KeyKind keyKind, ValueKind valueKind, int count) {
        return MapShape.isAllowed(keyKind, valueKind) && valueKinds.contains(valueKind) && supports(keyKind, count);
    }

    /**
     * The shapes the map row is measured with: every allowed pair of one of its key kinds and one of its value kinds.
     */
    public List<MapShape> shapes() {
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind keyKind : kinds) {
            for (final ValueKind valueKind : valueKinds) {
                if (MapShape.isAllowed(keyKind, valueKind)) {
                    shapes.add(new MapShape(keyKind, valueKind));
                }
            }
        }
        return List.copyOf(shapes);
    }
}
