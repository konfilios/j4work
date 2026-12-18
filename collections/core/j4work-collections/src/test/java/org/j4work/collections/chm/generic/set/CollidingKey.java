package org.j4work.collections.chm.generic.set;

/**
 * An element that is not comparable and whose hash code the test chooses, so that many of them share a bucket. Two
 * keys with the same id are equal and are different objects.
 */
final class CollidingKey {

    private final int id;
    private final int hash;

    CollidingKey(final int id, final int hash) {
        this.id = id;
        this.hash = hash;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof CollidingKey that && that.id == id;
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
