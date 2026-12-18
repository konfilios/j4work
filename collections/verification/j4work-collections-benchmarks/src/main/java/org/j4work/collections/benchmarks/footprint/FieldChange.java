package org.j4work.collections.benchmarks.footprint;

/**
 * One field of a narrowing rule: dropped (empty {@code newType}) or narrowed to a primitive type.
 *
 * @param key     the field key, see {@link FieldKeys}
 * @param newType the type the field gets, or the empty string if the field is dropped
 */
public record FieldChange(String key, String newType) {

    public boolean isDrop() {
        return newType.isEmpty();
    }

    /**
     * Parses {@code Host.field} (drop) or {@code Host.field:short} (narrow).
     */
    static FieldChange parse(String text) {
        final int colon = text.indexOf(':');
        if (colon < 0) {
            return new FieldChange(text, "");
        }
        return new FieldChange(text.substring(0, colon), text.substring(colon + 1));
    }

    String describe() {
        return isDrop() ? "drop " + key : "narrow " + key + " to " + newType;
    }
}
