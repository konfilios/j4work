package org.j4work.collections.benchmarks.jmh.sorted;

import it.unimi.dsi.fastutil.longs.Long2LongRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2LongSortedMaps;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSortedSets;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.j4work.collections.skiplist.fastutil.FastutilLong2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLongConcurrentSkipListSet;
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
 * What the fastutil sorted adapters cost. The arm {@code fastutilSortedAdapter} is
 * {@code FastutilLong2LongConcurrentSkipListMap} and {@code FastutilLongConcurrentSkipListSet}, held by fastutil's
 * {@code Long2LongSortedMap} and {@code LongSortedSet}; {@code j4work} is the library's own skip list map and set; and
 * {@code fastutilSynchronized} is fastutil's own tree map and tree set behind its synchronized wrappers.
 *
 * <p>In the two range walks the ratio of the adapter to {@code j4work} is everything the adapter adds over the walk it
 * is built on, the view included: the fastutil arms make their view inside the measured call and step through its
 * iterator, and {@code j4work} steps through the cursor with the same bounds and makes no view. A user of the library's
 * own classes walks a range with {@code forEach} of the range view, which is not what is compared here.
 *
 * <p>Each thread works on keys of its own, so that a removal is never met by another thread and the size stays the
 * same. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class FastutilSortedAdapterBenchmark {

    /**
     * The number of keys of the map and of the set.
     */
    static final int KEYS = 100_000;

    /**
     * Distance between two consecutive keys; odd, so that the keys are not consecutive.
     */
    static final long KEY_STEP = 7_919;

    /**
     * What the value of a key is above the key, so that no value is the zero that stands for an absent key.
     */
    static final long VALUE_OFFSET = 1;

    /**
     * The number of consecutive keys that one range holds.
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
     * The seed of the key order and of the range starts, so that every fork and every arm sees the same ones.
     */
    private static final long SEED = 20_260_101;

    @Param({"j4work", "fastutilSortedAdapter", "fastutilSynchronized"})
    public String impl;

    SortedArm arm;

    /**
     * Every key once, in random order.
     */
    long[] presentKeys;

    /**
     * For each place of the order a key that is absent and lies between two present keys.
     */
    long[] absentKeys;

    /**
     * The first key of each range; every range holds {@link #RANGE_KEYS} keys.
     */
    long[] rangeStarts;

    /**
     * Fills the map and the set of the arm with the multiples of {@link #KEY_STEP} and precomputes the keys and the
     * range starts. Then asks for a collection, so that every arm walks nodes that lie in memory the same way.
     */
    @Setup
    public void setUp() {
        arm = switch (impl) {
            case "j4work" -> new LibrarySortedArm();
            case "fastutilSortedAdapter" -> new FastutilSortedArm(new FastutilLong2LongConcurrentSkipListMap(),
                    new FastutilLongConcurrentSkipListSet());
            case "fastutilSynchronized" -> new SynchronizedFastutilSortedArm(
                    Long2LongSortedMaps.synchronize(new Long2LongRBTreeMap()),
                    LongSortedSets.synchronize(new LongRBTreeSet()));
            default -> throw new IllegalArgumentException(
                    "impl is " + impl + ", expected j4work, fastutilSortedAdapter or fastutilSynchronized");
        };
        for (int index = 0; index < KEYS; index++) {
            final long key = index * KEY_STEP;
            arm.put(key, key + VALUE_OFFSET);
            arm.add(key);
        }
        final Random random = new Random(SEED);
        fillKeys(random);
        rangeStarts = new long[RANGE_STARTS];
        for (int start = 0; start < RANGE_STARTS; start++) {
            rangeStarts[start] = random.nextInt(KEYS - RANGE_KEYS + 1) * KEY_STEP;
        }
        // A walk over nodes that a collection has copied next to each other is about three times as fast as one over
        // nodes that still lie between the objects allocated with them. Without this call the first collection comes
        // during the warm-up of the arm that allocates more before it is compiled, and in the other arm not at all, so
        // that the two arms would measure the memory and not the call.
        System.gc();
    }

    private void fillKeys(Random random) {
        presentKeys = new long[KEYS];
        for (int index = 0; index < KEYS; index++) {
            presentKeys[index] = index * KEY_STEP;
        }
        for (int index = KEYS - 1; index > 0; index--) {
            final int other = random.nextInt(index + 1);
            final long key = presentKeys[index];
            presentKeys[index] = presentKeys[other];
            presentKeys[other] = key;
        }
        final long lastGapStart = (KEYS - 2) * KEY_STEP;
        absentKeys = new long[KEYS];
        for (int index = 0; index < KEYS; index++) {
            absentKeys[index] = Math.min(presentKeys[index], lastGapStart) + KEY_STEP / 2;
        }
    }

    @Benchmark
    public long mapGetHit(FastutilSortedAdapterThread thread) {
        return arm.get(presentKeys[thread.nextKey()]);
    }

    @Benchmark
    public long mapGetMiss(FastutilSortedAdapterThread thread) {
        return arm.get(absentKeys[thread.nextKey()]);
    }

    @Benchmark
    public long mapRemoveThenPut(FastutilSortedAdapterThread thread) {
        final long key = presentKeys[thread.nextKey()];
        return arm.removeThenPut(key, key + VALUE_OFFSET);
    }

    @Benchmark
    public long mapRangeWalk(FastutilSortedAdapterThread thread) {
        final long firstKey = rangeStarts[thread.nextStart()];
        return arm.walkMap(firstKey, firstKey + RANGE_SPAN);
    }

    @Benchmark
    public long setRangeWalk(FastutilSortedAdapterThread thread) {
        final long firstElement = rangeStarts[thread.nextStart()];
        return arm.walkSet(firstElement, firstElement + RANGE_SPAN);
    }
}
