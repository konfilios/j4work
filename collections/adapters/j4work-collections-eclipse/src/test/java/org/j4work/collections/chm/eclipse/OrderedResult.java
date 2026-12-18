package org.j4work.collections.chm.eclipse;

/**
 * Marks the result of an action whose elements the two maps must return in the same order (the {@code toSorted...}
 * methods); every other result of a hash map is compared without regard to the order of its elements, because the
 * adapter and Eclipse's map iterate in different orders.
 */
public record OrderedResult(Object value) {
}
