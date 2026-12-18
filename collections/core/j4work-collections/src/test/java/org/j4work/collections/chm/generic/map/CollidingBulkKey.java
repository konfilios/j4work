package org.j4work.collections.chm.generic.map;

/**
 * A key for the bulk-operation tests: {@code identifier} tells keys apart, and {@code hashBuckets} decides how many
 * distinct hash codes there are, so that a small number of buckets is shared by many keys and turns into tree bins.
 * Comparable, so that a tree bin orders its nodes instead of falling back to the tie-break.
 */
final class CollidingBulkKey implements Comparable<CollidingBulkKey> {

    private final int identifier;
    private final int hashBuckets;

    CollidingBulkKey(int identifier, int hashBuckets) {
        this.identifier = identifier;
        this.hashBuckets = hashBuckets;
    }

    int identifier() {
        return identifier;
    }

    @Override
    public int hashCode() {
        return identifier % hashBuckets;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof CollidingBulkKey that && that.identifier == identifier;
    }

    @Override
    public int compareTo(CollidingBulkKey other) {
        return Integer.compare(identifier, other.identifier);
    }

    @Override
    public String toString() {
        return "key" + identifier;
    }
}
