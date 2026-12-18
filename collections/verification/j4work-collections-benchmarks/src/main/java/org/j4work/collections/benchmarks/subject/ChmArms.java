package org.j4work.collections.benchmarks.subject;

import java.util.concurrent.ConcurrentMap;

/**
 * The ConcurrentHashMap arms a benchmark can run against: {@code jdk}
 * ({@code java.util.concurrent}), {@code extracted} (the verbatim extraction in
 * {@code ...collections.reference.chm}) and {@code j4work} (the readable code in {@code ...collections.chm}).
 */
public final class ChmArms {

    private ChmArms() {
    }

    public static <K, V> ConcurrentMap<K, V> create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> new java.util.concurrent.ConcurrentHashMap<>(initialCapacity);
            case "extracted" -> new org.j4work.collections.reference.chm.ConcurrentHashMap<>(initialCapacity);
            case "j4work" ->
                    new org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap<>(initialCapacity);
            default -> throw new IllegalArgumentException("unknown impl: " + impl);
        };
    }
}
