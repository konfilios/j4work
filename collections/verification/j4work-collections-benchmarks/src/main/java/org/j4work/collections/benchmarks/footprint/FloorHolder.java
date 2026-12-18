package org.j4work.collections.benchmarks.footprint;

/**
 * The one-reference holder object of the computed copy-on-write floor: its size is taken from JOL.
 */
final class FloorHolder {

    private final Object array;

    FloorHolder(Object array) {
        this.array = array;
    }

    Object array() {
        return array;
    }
}
