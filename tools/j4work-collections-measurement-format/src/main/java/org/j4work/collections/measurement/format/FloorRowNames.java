package org.j4work.collections.measurement.format;

/**
 * The names of the computed floor rows of the space scorecard. The name is recorded vocabulary: the generator writes
 * it as the {@code name} of the row and the pages find the row again by it, so both sides build it here.
 */
public final class FloorRowNames {

    private FloorRowNames() {
    }

    /**
     * The name of a computed floor row; the one that sits against the specialised rows says so.
     *
     * @param family       the family of the row, such as {@code map} or {@code set}
     * @param holderObject true when the floor's holder is an object, false when it is a reference
     * @param primitive    true when the floor has primitive keys
     * @return the recorded name of the row
     */
    public static String floorName(String family, boolean holderObject, boolean primitive) {
        return "COW floor: " + family + ", " + (holderObject ? "holder object" : "holder reference")
                + (primitive ? ", primitive keys" : "") + " (computed)";
    }
}
