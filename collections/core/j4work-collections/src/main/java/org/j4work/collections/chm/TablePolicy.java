package org.j4work.collections.chm;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.Objects;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.jspecify.annotations.Nullable;

/**
 * The immutable set of settings a concurrent hash table is built with, whether it is a map, a set or a primitive
 * collection of this library: how long the first table is, when the table doubles, when a long bucket becomes a tree
 * (or never), and whether a cleared table goes back to its first length. Each setting is a <em>variation point</em>;
 * {@link #DEFAULT} sets every one of them to what the JDK class does, so a table built with it behaves as
 * {@code java.util.concurrent.ConcurrentHashMap} does.
 *
 * <p>A policy is passed to a constructor and kept for the life of the table: the table reads it in the paths it decides
 * (the first allocation, the growth check, the treeify check, the start of a resize, a clear), and nothing changes it
 * afterwards. Every {@code with...} method returns a new policy and leaves the receiver as it was; each validates the
 * whole policy and throws {@link IllegalArgumentException} naming the setting and the rule it broke.
 *
 * <p>Besides the four settings a policy carries three values of the resize and tree code: the untreeify threshold (the
 * most nodes in a half of a split tree bucket that becomes a chain again), the minimum treeify capacity (the smallest
 * table length for which a bucket may become a tree) and the transfer stride (the fewest buckets a thread claims at a
 * time during a resize). They are written with the policy, but they are not settings: {@link #DEFAULT} holds the JDK's
 * values (6, 64 and 16), {@link #withTreeifyThreshold(int)} sets the first two from the threshold it is given, as the
 * method describes, and no other method changes them.
 *
 * <p>The JDK constructor argument {@code loadFactor} is not a variation point and keeps its JDK meaning: it sizes the
 * first table from the requested capacity, and nothing else. The {@linkplain #growthLoadFactor() growth load factor}
 * is the fraction of the table length at which the table doubles, for the whole life of the table. The
 * {@linkplain #initialTableLength() initial table length} is the length of the first table when the constructor was not
 * given a capacity; a capacity that the constructor was given wins over it.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> none; a lookup reads nothing from the policy. The policy is consulted at the treeify
 *       decision, at growth, and at resize; the spread of a key is the fixed {@code NodeHash.spreadHash}.</li>
 *   <li><b>Write path:</b> the treeify threshold decides after how many nodes a long bucket is replaced by a tree;
 *       never treeifying keeps every bucket a chain, so a writer to a long bucket holds its lock for a walk of the
 *       chain and not for a tree descent.</li>
 *   <li><b>Memory:</b> one reference per table to a policy shared by every table built with it; a policy object is
 *       one per policy and a few dozen bytes, so a custom policy costs them once per JVM and not per table. The
 *       initial table length is the memory of the first table: {@link #SMALL} allocates two slots instead of
 *       sixteen.</li>
 *   <li><b>Ordering:</b> immutable, with final fields, so a table that shares it with another thread sees it
 *       completely.</li>
 *   <li><b>Resize behaviour:</b> the growth load factor trades a larger table (and fewer long buckets) for earlier
 *       doublings; the initial table length trades the memory of a table that holds few elements against
 *       the number of doublings on the way to many; shrink on clear trades the memory and the walk of a table that
 *       peaked and was emptied against paying every doubling again when it is refilled.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The initial table length is a power of two, at least {@value #MIN_INITIAL_TABLE_LENGTH} and at most
 *       1,073,741,824 (2^30).</li>
 *   <li>The growth load factor is above {@value #GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM} and at most
 *       {@value #GROWTH_LOAD_FACTOR_MAXIMUM}.</li>
 *   <li>The treeify threshold is at least {@value #MIN_TREEIFY_THRESHOLD} and at most
 *       {@value #MAX_TREEIFY_THRESHOLD}, a quarter of the largest table length; {@link #NEVER_TREEIFY} means that no
 *       bucket ever becomes a tree.</li>
 *   <li>The untreeify threshold is at least 1 and, unless trees never occur, below the treeify threshold.</li>
 *   <li>The minimum treeify capacity is at least {@value #TREEIFY_CAPACITY_PER_THRESHOLD} times the treeify
 *       threshold (when trees never occur, times the smallest treeify threshold).</li>
 *   <li>The transfer stride is at least 1.</li>
 * </ul>
 *
 * <p>A policy is {@link Serializable}. What is written is its seven values: the initial table length, the growth load
 * factor, the treeify threshold, the untreeify threshold, the minimum treeify capacity, the transfer stride and shrink
 * on clear. A policy is read back through the same checks as a new one, so a stream whose values break a rule of the
 * policy is refused with {@link InvalidObjectException} and is never given the default.
 */
public final class TablePolicy implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The default growth load factor: the table doubles when it holds three fourths as many elements as it has
     * buckets. The JDK's value, fixed there.
     */
    public static final float DEFAULT_GROWTH_LOAD_FACTOR = 0.75f;

    /**
     * The default initial table length: the length of the first table of a table that was not given a capacity. The
     * JDK's value.
     */
    public static final int DEFAULT_INITIAL_TABLE_LENGTH = 16;

    /**
     * The default treeify threshold: a bucket that already holds this many nodes when another is added becomes a tree
     * (if the table is long enough). The JDK's value; the upstream source says it should be at least 8 to mesh with
     * the assumptions of tree removal about converting back to a chain.
     */
    public static final int DEFAULT_TREEIFY_THRESHOLD = 8;

    /**
     * The treeify threshold that no bucket reaches: no bucket ever becomes a tree, whatever its length and the
     * length of the table.
     */
    public static final int NEVER_TREEIFY = Integer.MAX_VALUE;

    /**
     * The default untreeify threshold: when a resize splits a tree bucket, a half of at most this many nodes becomes a
     * chain again. The JDK's value, below the default treeify threshold so that a bucket does not flip between chain
     * and tree on every add and remove.
     */
    static final int DEFAULT_UNTREEIFY_THRESHOLD = 6;

    /**
     * The default minimum treeify capacity: the smallest table length for which a bucket may become a tree (a shorter
     * table grows instead). The JDK's value, at least four times the default treeify threshold to avoid conflicts
     * between resizing and treeification.
     */
    static final int DEFAULT_MIN_TREEIFY_CAPACITY = 64;

    /**
     * The default transfer stride: the fewest buckets a thread claims at a time during a resize, so that resizing
     * threads do not fight over the same memory. The JDK's value.
     */
    static final int DEFAULT_TRANSFER_STRIDE = 16;

    /**
     * The default for shrink on clear: a table keeps its longest length when it is cleared. The JDK's behaviour.
     */
    static final boolean DEFAULT_SHRINK_ON_CLEAR = false;

    /**
     * The growth load factor must be above this value (excluded): a quarter full is the sparsest table allowed.
     */
    static final float GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM = 0.25f;

    /**
     * The growth load factor must be at most this value (included): a table that is full before it doubles.
     */
    static final float GROWTH_LOAD_FACTOR_MAXIMUM = 1.0f;

    /**
     * The smallest initial table length: a single slot.
     */
    static final int MIN_INITIAL_TABLE_LENGTH = 1;

    /**
     * The largest initial table length: 2^30. It equals the largest capacity of the table class, and a test holds the
     * two together.
     */
    private static final int MAX_INITIAL_TABLE_LENGTH = 1_073_741_824;

    /**
     * The smallest treeify threshold: a bucket of two nodes is the shortest chain worth a tree.
     */
    static final int MIN_TREEIFY_THRESHOLD = 2;

    /**
     * The minimum treeify capacity must be at least this many times the treeify threshold, the upstream comment's
     * rule, which avoids conflicts between resizing and treeification.
     */
    static final int TREEIFY_CAPACITY_PER_THRESHOLD = 4;

    /**
     * The largest treeify threshold other than {@link #NEVER_TREEIFY}: four times it is the largest table length, so
     * above it no table could ever hold a tree.
     */
    static final int MAX_TREEIFY_THRESHOLD = MAX_INITIAL_TABLE_LENGTH / TREEIFY_CAPACITY_PER_THRESHOLD;

    /**
     * The smallest untreeify threshold: a half of one node is a chain.
     */
    static final int MIN_UNTREEIFY_THRESHOLD = 1;

    /**
     * The smallest transfer stride: one bucket.
     */
    static final int MIN_TRANSFER_STRIDE = 1;

    static {
        // before DEFAULT is built, so that a reader that finds no access installed only has to touch this class
        TableTuning.install(new TablePolicyTuning());
    }

    /**
     * The policy every JDK-compatible table uses: every variation point at its JDK default.
     */
    public static final TablePolicy DEFAULT = new TablePolicy(DEFAULT_INITIAL_TABLE_LENGTH, DEFAULT_GROWTH_LOAD_FACTOR,
            DEFAULT_TREEIFY_THRESHOLD, DEFAULT_UNTREEIFY_THRESHOLD, DEFAULT_MIN_TREEIFY_CAPACITY,
            DEFAULT_TRANSFER_STRIDE, DEFAULT_SHRINK_ON_CLEAR);

    /**
     * The policy for many small tables: the first table has two slots and doubles from there; every other variation
     * point is at its JDK default.
     */
    public static final TablePolicy SMALL = DEFAULT.withInitialTableLength(2);

    private final int initialTableLength;
    private final float growthLoadFactor;
    private final int treeifyThreshold;
    private final int untreeifyThreshold;
    private final int minTreeifyCapacity;
    private final int transferStride;
    private final boolean shrinkOnClear;

    private TablePolicy(int initialTableLength, float growthLoadFactor, int treeifyThreshold, int untreeifyThreshold,
            int minTreeifyCapacity, int transferStride, boolean shrinkOnClear) {
        // the rules are checked here, so that no instance exists that breaks one: every with method builds through it
        requireInitialTableLength(initialTableLength);
        requireGrowthLoadFactor(growthLoadFactor);
        requireTreeThresholds(treeifyThreshold, untreeifyThreshold, minTreeifyCapacity);
        if (transferStride < MIN_TRANSFER_STRIDE) {
            throw new IllegalArgumentException(
                    "transferStride must be at least " + MIN_TRANSFER_STRIDE + ", but was " + transferStride);
        }
        this.initialTableLength = initialTableLength;
        this.growthLoadFactor = growthLoadFactor;
        this.treeifyThreshold = treeifyThreshold;
        this.untreeifyThreshold = untreeifyThreshold;
        this.minTreeifyCapacity = minTreeifyCapacity;
        this.transferStride = transferStride;
        this.shrinkOnClear = shrinkOnClear;
    }

    /**
     * Replaces this policy by its serial form when it is written, so that the values are checked when they are read.
     */
    private Object writeReplace() {
        return new TablePolicySerialForm(this);
    }

    /**
     * Refuses a stream of this class itself: a policy is read only through its serial form, which checks the values.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("a table policy is read through its serial form");
    }

    private static void requireInitialTableLength(int length) {
        final boolean inRange = length >= MIN_INITIAL_TABLE_LENGTH && length <= MAX_INITIAL_TABLE_LENGTH;
        if (!inRange || Integer.bitCount(length) != 1) {
            throw new IllegalArgumentException("initialTableLength must be a power of two from "
                    + MIN_INITIAL_TABLE_LENGTH + " to " + MAX_INITIAL_TABLE_LENGTH + ", but was " + length);
        }
    }

    private static void requireGrowthLoadFactor(float factor) {
        // written as a negated conjunction so that NaN, for which every comparison is false, is rejected too
        if (!(factor > GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM && factor <= GROWTH_LOAD_FACTOR_MAXIMUM)) {
            throw new IllegalArgumentException("growthLoadFactor must be above " + GROWTH_LOAD_FACTOR_EXCLUSIVE_MINIMUM
                    + " and at most " + GROWTH_LOAD_FACTOR_MAXIMUM + ", but was " + factor);
        }
    }

    private static void requireTreeifyThreshold(int treeify) {
        if (treeify < MIN_TREEIFY_THRESHOLD) {
            throw new IllegalArgumentException("treeifyThreshold must be at least " + MIN_TREEIFY_THRESHOLD
                    + " and at most " + MAX_TREEIFY_THRESHOLD + " or NEVER_TREEIFY, but was " + treeify);
        }
        if (treeify > MAX_TREEIFY_THRESHOLD && treeify != NEVER_TREEIFY) {
            throw new IllegalArgumentException("treeifyThreshold must be at least " + MIN_TREEIFY_THRESHOLD
                    + " and at most " + MAX_TREEIFY_THRESHOLD + " or NEVER_TREEIFY, but was " + treeify);
        }
    }

    private static void requireTreeThresholds(int treeify, int untreeify, int minCapacity) {
        requireTreeifyThreshold(treeify);
        if (untreeify < MIN_UNTREEIFY_THRESHOLD) {
            throw new IllegalArgumentException(
                    "untreeifyThreshold must be at least " + MIN_UNTREEIFY_THRESHOLD + ", but was " + untreeify);
        }
        if (treeify != NEVER_TREEIFY && untreeify >= treeify) {
            throw new IllegalArgumentException(
                    "untreeifyThreshold must be below treeifyThreshold (" + treeify + "), but was " + untreeify);
        }
        // the bound on the treeify threshold keeps this product within an int
        final int requiredCapacity = TREEIFY_CAPACITY_PER_THRESHOLD
                * (treeify == NEVER_TREEIFY ? MIN_TREEIFY_THRESHOLD : treeify);
        if (minCapacity < requiredCapacity) {
            throw new IllegalArgumentException("minTreeifyCapacity must be at least " + TREEIFY_CAPACITY_PER_THRESHOLD
                    + " times the treeify threshold, " + requiredCapacity + " here, but was " + minCapacity);
        }
    }

    /**
     * Returns the untreeify threshold that goes with a treeify threshold: the default, or one below the treeify
     * threshold when that is smaller, so that a half of a split bucket never becomes a chain again only to be treeified
     * by the next add.
     */
    private static int untreeifyThresholdFor(int treeifyThreshold) {
        return Math.min(DEFAULT_UNTREEIFY_THRESHOLD, treeifyThreshold - 1);
    }

    /**
     * Returns the minimum treeify capacity that goes with a treeify threshold: the default, or the least capacity the
     * rule of the policy allows when that is larger. Where trees never occur it is the default.
     */
    private static int minTreeifyCapacityFor(int treeifyThreshold) {
        if (treeifyThreshold == NEVER_TREEIFY) {
            return DEFAULT_MIN_TREEIFY_CAPACITY;
        }
        return Math.max(DEFAULT_MIN_TREEIFY_CAPACITY, TREEIFY_CAPACITY_PER_THRESHOLD * treeifyThreshold);
    }

    /**
     * Returns a policy like this one with the given initial table length: the length of the first table of a table
     * that was not given a capacity, doubling from there. Lower is less memory for a table that holds few elements
     * and one more doubling for each halving; higher is the other way. A capacity that a constructor was given wins
     * over this length: the policy decides only when no capacity was requested.
     *
     * @param length a power of two, at least 1 and at most 1,073,741,824 (2^30)
     * @throws IllegalArgumentException if the length is not a power of two in that range
     */
    public TablePolicy withInitialTableLength(int length) {
        return new TablePolicy(length, growthLoadFactor, treeifyThreshold, untreeifyThreshold, minTreeifyCapacity,
                transferStride, shrinkOnClear);
    }

    /**
     * Returns a policy like this one with the given growth load factor: the table doubles when its element count
     * reaches this fraction of its length. Lower means earlier doublings and sparser buckets, a larger table for
     * shorter chains; 1.0 lets a table fill before it doubles.
     *
     * @param factor above 0.25 and at most 1.0
     * @throws IllegalArgumentException if the factor is outside that range or is NaN
     */
    public TablePolicy withGrowthLoadFactor(float factor) {
        return new TablePolicy(initialTableLength, factor, treeifyThreshold, untreeifyThreshold, minTreeifyCapacity,
                transferStride, shrinkOnClear);
    }

    /**
     * Returns a policy like this one with the given treeify threshold: a bucket that holds this many nodes when
     * another is added becomes a tree. Lower trades a node's extra weight and a tree's heavier writes for shorter
     * worst-case lookups in a long bucket. The policy also gets the untreeify threshold and the minimum treeify
     * capacity that go with the threshold, whatever this policy held: the untreeify threshold is the smaller of 6 and
     * one below the threshold, the minimum treeify capacity is the larger of 64 and four times the threshold, and for
     * {@link #NEVER_TREEIFY} they are 6 and 64.
     *
     * @param threshold from 2 to 268,435,456 (2^28), or {@link #NEVER_TREEIFY}, which is the same as
     *     {@link #withoutTreeBins()}
     * @throws IllegalArgumentException if the threshold is outside that range
     */
    public TablePolicy withTreeifyThreshold(int threshold) {
        requireTreeifyThreshold(threshold);
        return withTreeThresholds(threshold, untreeifyThresholdFor(threshold), minTreeifyCapacityFor(threshold));
    }

    /**
     * Returns a policy like this one in which no bucket ever becomes a tree: every bucket stays a chain, whatever its
     * length. Saves the tree bin's code path and weight, and gives up the logarithmic bound on a bucket that
     * collisions made long.
     */
    public TablePolicy withoutTreeBins() {
        return withTreeifyThreshold(NEVER_TREEIFY);
    }

    /**
     * Returns a policy like this one with the three values of the tree code set together and the whole policy checked
     * once. It is reached from the serial form and from the tuning access of the table, not from users.
     */
    TablePolicy withTreeThresholds(int treeifyThreshold, int untreeifyThreshold, int minTreeifyCapacity) {
        return new TablePolicy(initialTableLength, growthLoadFactor, treeifyThreshold, untreeifyThreshold,
                minTreeifyCapacity, transferStride, shrinkOnClear);
    }

    /**
     * Returns a policy like this one with the given transfer stride: the fewest buckets a thread claims at a time
     * while the table is resized. It is reached from the serial form and from the tuning access of the table, not
     * from users.
     */
    TablePolicy withTransferStride(int stride) {
        return new TablePolicy(initialTableLength, growthLoadFactor, treeifyThreshold, untreeifyThreshold,
                minTreeifyCapacity, stride, shrinkOnClear);
    }

    /**
     * Returns a policy like this one that, when {@code shrink} is true, gives a table back its first length when it is
     * cleared: {@code clear()} replaces a table longer than the {@linkplain #initialTableLength() initial table length}
     * by a table of that length, so the memory of a peak is released and iterating or clearing the emptied table walks
     * the short table. The price is that a table that is cleared and refilled to a similar size pays every doubling
     * again in each cycle, and that the old table is garbage at once; {@code get}, {@code put} and {@code remove} are
     * unchanged. It is for tables that peak and then stay small, and for many tables most of which are emptied, and not
     * for a table reused as a buffer, filled and cleared in a loop. Shrinking is best effort under contention: a clear
     * that meets a resize in progress, or another clear, empties the table and keeps its length this time; a clear that
     * runs alone shrinks. The default keeps the length, as the JDK does.
     *
     * <p>Build a policy once and keep it in a constant: a policy made per table is an object per table.
     *
     * @param shrink whether a clear returns the table to the initial table length
     */
    public TablePolicy withShrinkOnClear(boolean shrink) {
        return new TablePolicy(initialTableLength, growthLoadFactor, treeifyThreshold, untreeifyThreshold,
                minTreeifyCapacity, transferStride, shrink);
    }

    /**
     * Returns the length of the first table of a table that was not given a capacity; a capacity that a constructor
     * was given wins over it.
     */
    public int initialTableLength() {
        return initialTableLength;
    }

    /**
     * Returns the fraction of the table length at which the table doubles.
     */
    public float growthLoadFactor() {
        return growthLoadFactor;
    }

    /**
     * Returns the number of nodes a bucket holds when another is added that makes it a tree; {@link #NEVER_TREEIFY}
     * if trees never occur, see {@link #treeBins()}.
     */
    public int treeifyThreshold() {
        return treeifyThreshold;
    }

    /**
     * Returns whether a bucket can become a tree: false exactly when the treeify threshold is never reached.
     */
    public boolean treeBins() {
        return treeifyThreshold != NEVER_TREEIFY;
    }

    /**
     * Returns the most nodes in a half of a split tree bucket that becomes a chain again.
     */
    int untreeifyThreshold() {
        return untreeifyThreshold;
    }

    /**
     * Returns the smallest table length for which a bucket may become a tree.
     */
    int minTreeifyCapacity() {
        return minTreeifyCapacity;
    }

    /**
     * Returns the fewest buckets a thread claims at a time while the table is resized.
     */
    int transferStride() {
        return transferStride;
    }

    /**
     * Returns whether {@code clear()} returns a table longer than the initial table length to that length; false
     * unless {@link #withShrinkOnClear(boolean)} said true.
     */
    public boolean shrinkOnClear() {
        return shrinkOnClear;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TablePolicy that)) {
            return false;
        }
        return initialTableLength == that.initialTableLength && hasSameGrowth(that) && hasSameTreeThresholds(that)
                && transferStride == that.transferStride && shrinkOnClear == that.shrinkOnClear;
    }

    private boolean hasSameGrowth(TablePolicy that) {
        // Float.compare, as Float.equals does: NaN cannot occur here, and 0.0 and -0.0 are both out of range
        return Float.compare(growthLoadFactor, that.growthLoadFactor) == 0;
    }

    private boolean hasSameTreeThresholds(TablePolicy that) {
        return treeifyThreshold == that.treeifyThreshold && untreeifyThreshold == that.untreeifyThreshold
                && minTreeifyCapacity == that.minTreeifyCapacity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(initialTableLength, growthLoadFactor, treeifyThreshold, untreeifyThreshold,
                minTreeifyCapacity, transferStride, shrinkOnClear);
    }

    @Override
    public String toString() {
        return "TablePolicy[initialTableLength=" + initialTableLength + ", growthLoadFactor=" + growthLoadFactor
                + ", treeifyThreshold=" + treeifyThreshold
                + ", untreeifyThreshold=" + untreeifyThreshold + ", minTreeifyCapacity=" + minTreeifyCapacity
                + ", transferStride=" + transferStride + ", shrinkOnClear=" + shrinkOnClear + "]";
    }
}
