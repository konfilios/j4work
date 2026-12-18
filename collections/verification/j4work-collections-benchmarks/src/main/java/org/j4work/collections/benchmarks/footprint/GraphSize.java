package org.j4work.collections.benchmarks.footprint;

/**
 * The deep size of one container under one header model.
 *
 * @param totalBytes       everything reachable from the container, keys and values included
 * @param structureBytes   the same without the key and value objects (and whatever only they reach)
 * @param totalObjects     number of objects behind {@code totalBytes}
 * @param structureObjects number of objects behind {@code structureBytes}
 */
public record GraphSize(long totalBytes, long structureBytes, long totalObjects, long structureObjects) {
}
