package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.benchmarks.jmh.map.BulkBenchmark;

/**
 * The bulk operations {@link BulkBenchmark} measures, behind one interface so that each arm calls its own class
 * directly (the three {@code ConcurrentHashMap} classes share no type that has these methods). The functions are the
 * same in every arm: cheap and side-effect free.
 */
public abstract class BulkTarget {

    public static BulkTarget create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> new Jdk(initialCapacity);
            case "extracted" -> new Extracted(initialCapacity);
            case "j4work" -> new J4work(initialCapacity);
            default -> throw new IllegalArgumentException("unknown impl: " + impl);
        };
    }

    public abstract void put(Integer key, Integer value);

    public abstract void forEachValue(long threshold);

    public abstract void forEachMapping(long threshold);

    public abstract Integer searchValues(long threshold);

    public abstract long reduceValuesToLong(long threshold);

    public abstract Integer reduceKeys(long threshold);

    /**
     * Never true for the benchmark's non-negative values; reading the value keeps the call from being dropped.
     */
    private static void rejectNegative(Integer value) {
        if (value < 0) {
            throw new IllegalStateException("negative value " + value);
        }
    }

    private static Integer negativeOrNull(Integer value) {
        return value < 0 ? value : null;
    }

    private static final class Jdk extends BulkTarget {
        private final java.util.concurrent.ConcurrentHashMap<Integer, Integer> map;

        Jdk(int capacity) {
            map = new java.util.concurrent.ConcurrentHashMap<>(capacity);
        }

        @Override
        public void put(Integer key, Integer value) {
            map.put(key, value);
        }

        @Override
        public void forEachValue(long threshold) {
            map.forEachValue(threshold, BulkTarget::rejectNegative);
        }

        @Override
        public void forEachMapping(long threshold) {
            map.forEach(threshold, (key, value) -> rejectNegative(value));
        }

        @Override
        public Integer searchValues(long threshold) {
            return map.searchValues(threshold, BulkTarget::negativeOrNull);
        }

        @Override
        public long reduceValuesToLong(long threshold) {
            return map.reduceValuesToLong(threshold, Integer::longValue, 0L, Long::sum);
        }

        @Override
        public Integer reduceKeys(long threshold) {
            return map.reduceKeys(threshold, Math::max);
        }
    }

    private static final class Extracted extends BulkTarget {
        private final org.j4work.collections.reference.chm.ConcurrentHashMap<Integer, Integer> map;

        Extracted(int capacity) {
            map = new org.j4work.collections.reference.chm.ConcurrentHashMap<>(capacity);
        }

        @Override
        public void put(Integer key, Integer value) {
            map.put(key, value);
        }

        @Override
        public void forEachValue(long threshold) {
            map.forEachValue(threshold, BulkTarget::rejectNegative);
        }

        @Override
        public void forEachMapping(long threshold) {
            map.forEach(threshold, (key, value) -> rejectNegative(value));
        }

        @Override
        public Integer searchValues(long threshold) {
            return map.searchValues(threshold, BulkTarget::negativeOrNull);
        }

        @Override
        public long reduceValuesToLong(long threshold) {
            return map.reduceValuesToLong(threshold, Integer::longValue, 0L, Long::sum);
        }

        @Override
        public Integer reduceKeys(long threshold) {
            return map.reduceKeys(threshold, Math::max);
        }
    }

    private static final class J4work extends BulkTarget {
        private final org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap<Integer, Integer> map;

        J4work(int capacity) {
            map = new org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap<>(capacity);
        }

        @Override
        public void put(Integer key, Integer value) {
            map.put(key, value);
        }

        @Override
        public void forEachValue(long threshold) {
            map.forEachValue(threshold, BulkTarget::rejectNegative);
        }

        @Override
        public void forEachMapping(long threshold) {
            map.forEach(threshold, (key, value) -> rejectNegative(value));
        }

        @Override
        public Integer searchValues(long threshold) {
            return map.searchValues(threshold, BulkTarget::negativeOrNull);
        }

        @Override
        public long reduceValuesToLong(long threshold) {
            return map.reduceValuesToLong(threshold, Integer::longValue, 0L, Long::sum);
        }

        @Override
        public Integer reduceKeys(long threshold) {
            return map.reduceKeys(threshold, Math::max);
        }
    }
}
