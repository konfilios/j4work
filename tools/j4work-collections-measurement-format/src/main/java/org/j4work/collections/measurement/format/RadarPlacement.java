package org.j4work.collections.measurement.format;

/**
 * A row key added to the radar row set of a family and key kind, after the key {@code after} of that row set.
 *
 * @param family the family of the row set, "map" or "set"
 * @param kind   the key kind of the row set
 * @param after  the key it follows, or null for the end
 * @param rowKey the row key (the implementation label, a space, the name) added
 */
public record RadarPlacement(String family, KeyKind kind, String after, String rowKey) {
}
