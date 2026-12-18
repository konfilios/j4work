package org.j4work.collections.nativetests;

import org.jspecify.annotations.Nullable;

/**
 * A comparable key whose hash code is the same for every instance, so that a map puts all of them in one bin and turns
 * the bin into a tree, ordered by {@link Comparable}.
 */
class CollidingKey implements Comparable<CollidingKey> {

    private final int index;

    CollidingKey(final int index) {
        this.index = index;
    }

    @Override
    public int compareTo(final CollidingKey other) {
        return Integer.compare(index, other.index);
    }

    @Override
    public boolean equals(@Nullable final Object other) {
        return other instanceof CollidingKey key && key.index == index;
    }

    @Override
    public int hashCode() {
        return 1;
    }
}
