package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import java.util.concurrent.atomic.AtomicInteger;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;

/**
 * Which present key a thread works on in the cells that need keys no other thread touches
 * ({@link PrimitiveMapBenchmark#removeThenPut} and {@link PrimitiveMapBenchmark#replaceIfEqual}). The population is cut
 * into {@value #SLICES} slices of the key indexes, slice {@code s} holding the indexes that leave {@code s} when
 * divided by {@value #SLICES}; each thread takes its own slice, in the way {@link NewKeyPosition} does, so no two
 * threads (up to {@value #SLICES}) ever name the same key. Inside its slice a thread walks with a stride that is
 * coprime with the slice length, so it visits every key of the slice once per lap, in a scattered order.
 *
 * <p>{@link #lap()} is the parity of the lap: the value of the key at index {@code i} is {@code i} on even laps and
 * {@code i + 1} on odd ones, because the cell {@code replaceIfEqual} replaces {@code i} by {@code i + 1} on an even lap
 * and {@code i + 1} by {@code i} on an odd one. The expected value is therefore always known, nothing but this thread
 * changes the key, and the old and the new value are never equal.
 *
 * <p>All of this holds only if every worker thread keeps ONE instance of this state for the whole fork, warmup and
 * every iteration, so that its slice and its lap parity survive: a fresh state in the middle of a run would restart the
 * lap parity while the map keeps the values of the old one, and the conditional replace would start to fail. The
 * benchmark methods therefore report what they observe, {@link #replaced} and {@link #removed}, which count a miss
 * without changing the result, and the teardown after every iteration, {@link #checkNoMisses()}, throws when a miss
 * was counted, so that a run in which the assumption broke fails loudly and produces no number.
 */
@State(Scope.Thread)
public class SliceWalk {

    /**
     * The number of slices, which is the largest number of threads with disjoint keys.
     */
    public static final int SLICES = 4;
    private static final int STRIDE = 40_503;
    private static final AtomicInteger NEXT_SLICE = new AtomicInteger();

    private final int slice;
    private final int length;
    private final int stride;
    private int position;
    private int handedOut;
    private int lap;
    private int current;
    private int replaceMisses;
    private int removeMisses;

    /**
     * The slice of the next thread, out of {@value #SLICES}, over the population of the benchmark.
     */
    public SliceWalk() {
        this(NEXT_SLICE.getAndIncrement() % SLICES, ChainPosition.KEYS);
    }

    /**
     * A walk over one slice of a population.
     *
     * @param slice      the slice, in {@code [0, SLICES)}
     * @param population the number of keys, a multiple of {@value #SLICES}
     */
    public SliceWalk(int slice, int population) {
        if (slice < 0 || slice >= SLICES || population % SLICES != 0) {
            throw new IllegalArgumentException("slice " + slice + " of " + SLICES + " over a population of "
                    + population + " must lie in range and divide evenly");
        }
        this.slice = slice;
        this.length = population / SLICES;
        this.stride = STRIDE % length;
        if (greatestCommonDivisor(stride, length) != 1) {
            throw new IllegalArgumentException("the stride " + stride + " is not coprime with the slice length "
                    + length + ", so a lap would not visit every key");
        }
    }

    private static int greatestCommonDivisor(int first, int second) {
        int larger = first;
        int smaller = second;
        while (smaller != 0) {
            final int remainder = larger % smaller;
            larger = smaller;
            smaller = remainder;
        }
        return larger;
    }

    /**
     * Moves to the next key of the slice; a new lap starts after every key of the slice has been visited.
     */
    public void advance() {
        if (handedOut == length) {
            handedOut = 0;
            lap = 1 - lap;
        }
        current = position;
        handedOut++;
        position = (position + stride) % length;
    }

    /**
     * Notes the outcome of a conditional replace of the key {@link #advance()} moved to, and returns it unchanged: a
     * replace that did not happen is a miss.
     */
    public boolean replaced(boolean succeeded) {
        if (!succeeded) {
            replaceMisses++;
        }
        return succeeded;
    }

    /**
     * Notes the value a remove returned for the key {@link #advance()} moved to, and returns it unchanged: a value
     * other than the one expected (the key's index) is a miss.
     */
    public long removed(long expected, long actual) {
        if (actual != expected) {
            removeMisses++;
        }
        return actual;
    }

    /**
     * Fails the run when a miss was counted, after every iteration.
     *
     * @throws IllegalStateException naming the operation and the number of misses
     */
    @TearDown(Level.Iteration)
    public void checkNoMisses() {
        if (replaceMisses != 0) {
            throw new IllegalStateException("replaceIfEqual: " + replaceMisses + " replace(s) did not happen; the "
                    + "per-thread SliceWalk did not live for the whole fork, so the run measured failed replacements");
        }
        if (removeMisses != 0) {
            throw new IllegalStateException("removeThenPut: " + removeMisses + " remove(s) did not return the stored "
                    + "value; the per-thread SliceWalk did not live for the whole fork, or a key was changed");
        }
    }

    /**
     * The index of the key the last {@link #advance()} moved to, in {@code [0, population)}.
     */
    public int index() {
        return current * SLICES + slice;
    }

    /**
     * The parity of the lap of the last {@link #advance()}: 0 or 1.
     */
    public int lap() {
        return lap;
    }
}
