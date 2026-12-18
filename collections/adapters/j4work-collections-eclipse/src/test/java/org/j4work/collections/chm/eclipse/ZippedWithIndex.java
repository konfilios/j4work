package org.j4work.collections.chm.eclipse;

/**
 * Marks the result of {@code zipWithIndex}: pairs of an element and its index. Which element gets which index depends
 * on the iteration order of the map, which differs between the adapter and Eclipse's map, so the pairing is not
 * compared; the kind of the result, the elements and the indexes are.
 */
public record ZippedWithIndex(Object value) {
}
