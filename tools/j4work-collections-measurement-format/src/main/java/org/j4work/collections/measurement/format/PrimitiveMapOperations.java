package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * The operations of the paired run of the primitive maps, in the order of its results page. The measuring side runs
 * them and the reading side has a row for each of them, so the one list is read here by both.
 */
public final class PrimitiveMapOperations {

    /**
     * The benchmark methods of the primitive-map suite, without a parameter suffix, in page order.
     */
    public static final List<String> NAMES = List.of("getHit", "getHitDependent", "getMiss", "getMissDependent",
            "putOverwrite", "putNew", "addAndGet", "removeThenPut", "replace", "replaceIfEqual", "compute", "merge");

    private PrimitiveMapOperations() {
    }
}
