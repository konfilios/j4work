package org.j4work.collections.benchmarks.jmh.sorted;

import java.util.concurrent.TimeUnit;
import org.j4work.collections.primitive.map.ConcurrentSortedLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * What walking a part of a sorted collection costs through a range view ({@code range(first, last)}, then the view's
 * {@code forEach}) instead of through the range operation with the same bounds ({@code forEach(first, last, action)}).
 * Both arms walk the same instances with the same action; each benchmark method is
 * {@code if (viaView) { x.range(first, last).forEach(sum); } else { x.forEach(first, last, sum); }}, so the view is
 * made inside the measured call and is part of its cost. One invocation walks one range and returns the sum of what it
 * saw. Nothing writes during the walks. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class SkipListViewWalkBenchmark {

    /**
     * The number of keys of each collection.
     */
    static final int KEYS = 100_000;

    /**
     * Distance between two consecutive keys; odd, so that the keys are not consecutive.
     */
    static final long KEY_STEP = 7_919;

    /**
     * The number of consecutive keys of the collection that one range holds.
     */
    static final int RANGE_KEYS = 1_000;

    /**
     * The distance from the first key of a range to its last key, both of them in the range.
     */
    static final long RANGE_SPAN = (RANGE_KEYS - 1) * KEY_STEP;

    /**
     * The number of precomputed range starts that a thread walks through.
     */
    static final int RANGE_STARTS = 1_024;

    /**
     * Distance, in keys, between the starts of two successive ranges; a prime, so that the starts are all different
     * and successive invocations walk different parts.
     */
    static final int START_STRIDE = 7_919;

    @Param({"operation", "view"})
    public String impl;

    LongConcurrentSkipListSet set;
    LongLongConcurrentSkipListMap primitiveMap;
    LongObjectConcurrentSkipListMap<Long> objectMap;
    boolean viaView;

    /**
     * The first key of each range; every range holds {@link #RANGE_KEYS} keys.
     */
    long[] rangeStarts;

    /**
     * Fills the three collections with the multiples of {@link #KEY_STEP}; the value of the key of index {@code i} is
     * {@code i}, boxed once here for the object-valued map. Then asks for a collection, so that both arms walk nodes
     * that lie in memory the same way.
     */
    @Setup
    public void setUp() {
        set = new LongConcurrentSkipListSet();
        primitiveMap = new LongLongConcurrentSkipListMap();
        objectMap = new LongObjectConcurrentSkipListMap<>();
        for (int index = 0; index < KEYS; index++) {
            final long key = index * KEY_STEP;
            set.add(key);
            primitiveMap.put(key, index);
            objectMap.put(key, Long.valueOf(index));
        }
        rangeStarts = new long[RANGE_STARTS];
        for (int start = 0; start < RANGE_STARTS; start++) {
            final long firstIndex = (long) start * START_STRIDE % (KEYS - RANGE_KEYS + 1);
            rangeStarts[start] = firstIndex * KEY_STEP;
        }
        // A walk over nodes that a collection has copied next to each other is about three times as fast as one over
        // nodes that still lie between the objects allocated with them. Without this call the first collection comes
        // during the warm-up of the arm that allocates more before it is compiled, and in the other arm not at all, so
        // that the two arms would measure the memory and not the call.
        System.gc();
        viaView = switch (impl) {
            case "operation" -> false;
            case "view" -> true;
            default -> throw new IllegalArgumentException("impl is " + impl + ", expected operation or view");
        };
    }

    @Benchmark
    public long setWalk(WalkCursor cursor) {
        final long firstKey = rangeStarts[cursor.next()];
        final long lastKey = firstKey + RANGE_SPAN;
        final WalkSum sum = cursor.sum;
        sum.reset();
        if (viaView) {
            final ConcurrentSortedLongSet view = set.range(firstKey, lastKey);
            view.forEach(sum);
        } else {
            set.forEach(firstKey, lastKey, sum);
        }
        return sum.total();
    }

    @Benchmark
    public long primitiveMapWalk(WalkCursor cursor) {
        final long firstKey = rangeStarts[cursor.next()];
        final long lastKey = firstKey + RANGE_SPAN;
        final WalkSum sum = cursor.sum;
        sum.reset();
        if (viaView) {
            final ConcurrentSortedLongLongMap view = primitiveMap.range(firstKey, lastKey);
            view.forEach(sum);
        } else {
            primitiveMap.forEach(firstKey, lastKey, sum);
        }
        return sum.total();
    }

    @Benchmark
    public long objectMapWalk(WalkCursor cursor) {
        final long firstKey = rangeStarts[cursor.next()];
        final long lastKey = firstKey + RANGE_SPAN;
        final WalkSum sum = cursor.sum;
        sum.reset();
        if (viaView) {
            final ConcurrentSortedLongObjectMap<Long> view = objectMap.range(firstKey, lastKey);
            view.forEach(sum);
        } else {
            objectMap.forEach(firstKey, lastKey, sum);
        }
        return sum.total();
    }
}
