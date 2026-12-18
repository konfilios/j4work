package org.j4work.collections.chm.generic.set;

/**
 * As {@link CollidingKey}, and comparable, so that a tree bucket orders such keys by their ids and not by a tie-break.
 */
final class ComparableCollidingKey implements Comparable<ComparableCollidingKey> {

    private final int id;
    private final int hash;

    ComparableCollidingKey(final int id, final int hash) {
        this.id = id;
        this.hash = hash;
    }

    @Override
    public int compareTo(final ComparableCollidingKey other) {
        return Integer.compare(id, other.id);
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof ComparableCollidingKey that && that.id == id;
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
